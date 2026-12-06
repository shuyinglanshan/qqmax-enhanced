package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

/**
 * 查看表情回应 (view who reacted to a message, and with what).
 * Read-only: this feature never sends or cancels a reaction.
 *
 * Data sources, verified against this host build's smali:
 *  1. The message record itself — MsgRecord.emojiLikesList :
 *     ArrayList<MsgEmojiLikes>, each with emojiId (String),
 *     emojiType (long), likesCnt (long), isClicked (boolean,
 *     = the signed-in account reacted with this emoji). This is
 *     the per-emoji summary and is always available locally.
 *  2. The reactor list per emoji — IMsgService
 *     .getMsgEmojiLikesList(Contact, long msgSeq, String emojiId,
 *     long emojiType, String cookie, boolean bForward, int number,
 *     IGProGetMsgEmojiLikesListCallback)
 *     -> onGetMsgEmojiLikesList(int code, String msg,
 *        ArrayList<EmojiLikesUserInfo> users, String cookie, ...)
 *     EmojiLikesUserInfo carries nickName / tinyId / headUrl.
 *     (Parameter names cookie/bForward/number are taken from the
 *     interface's Kotlin metadata in the host dex.) The Contact is
 *     built exactly like the host's own AIOEmoReplyApiNtImpl does:
 *     new Contact(record.chatType, record.peerUid, "").
 *     The service instance comes from KernelServiceUtil.c() — the
 *     same util whose b() already backs Kernel.groupApi().
 *
 * Granularity honesty: if the list call fails or times out for an
 * emoji, that emoji is shown with its count only and the dialog
 * says so; names are never invented. Emoji glyphs: emojiType 2 is
 * a unicode code point and renders as the emoji itself; emojiType
 * 1 is a QQ system face (numeric face id) whose image lives in
 * the host's face resources, so it is labelled textually.
 *
 * Entry point: the message long-press menu. We after-hook the
 * same momoi LongPressMenu.build(...) mount the module's own
 * UiPatcher uses (args[0] = menu fragment with dismiss(),
 * args[2] = the MsgRecord) and append a 「查看表情回应」 row to
 * the menu's rows container (ScrollView's first child), retrying
 * on the same delayed schedule UiPatcher uses because the native
 * rows are added asynchronously.
 *
 * miuiX round (M2.6 alignment): M2.6 itself has no separate
 * reaction viewer — its MessageFeatures only renders the chips
 * from the record's emojiLikesList, and the per-emoji reactor
 * list is the host's own surface backed by this same kernel
 * call (AIOEmoReplyApiNtImpl -> IMsgService.getMsgEmojiLikesList).
 * This viewer therefore keeps exactly that data logic — local
 * emojiLikesList (filtered to likesCnt > 0, M2.6's render rule)
 * for the summary, the kernel call for names — and the bind-time
 * snapshot remains as the fallback for the menu record instance
 * that arrives without its list (a module-form divergence M2.6,
 * compiled into its host, never faces). Read-only throughout:
 * no send/cancel path exists in this class.
 */
public final class EmojiReact {
    private EmojiReact() {}

    private static final String ROW_LABEL = "查看表情回应";
    private static final long[] RETRY_DELAYS = {60, 180, 360, 600, 1000, 1600};
    private static volatile long lastSnapFailLogAt;
    /** Per-emoji reactor lists are fetched for at most this many. */
    private static final int MAX_DETAIL_EMOJIS = 6;

    // ---------- install ----------

    public static void install(ClassLoader cl) {
        try {
            Class<?> menu = HostCl.c("momoi.mod.qqpro.hook.style.LongPressMenu");
            Method target = null;
            for (Method m : menu.getDeclaredMethods()) {
                if (m.getName().equals("build")
                        && View.class.isAssignableFrom(m.getReturnType())
                        && m.getParameterTypes().length >= 4) {
                    target = m;
                    break;
                }
            }
            if (target == null) {
                Kernel.log("[表情回应] LongPressMenu.build not found");
                return;
            }
            XposedBridge.hookMethod(target, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        onMenuBuilt(param);
                    } catch (Throwable t) {
                        Kernel.log("[表情回应] menu hook failed: " + t);
                    }
                }
            });
            Kernel.log("[表情回应] hooked LongPressMenu.build -> " + target);
        } catch (Throwable t) {
            Kernel.log("[表情回应] install failed: " + t);
        }
    }

    // ---------- snapshot of one message's reactions ----------

    private static final class LikeEntry {
        String emojiId;
        long emojiType;
        long count;
        boolean clickedByMe;
        /** Reactor nicknames; null until fetched (or on failure). */
        List<String> names;
        boolean namesFailed;
    }

    private static final class Target {
        int chatType;
        String peerUid;
        long msgSeq;
        final List<LikeEntry> likes = new ArrayList<LikeEntry>();
    }

    private static Target snapshot(Object record) {
        long msgSeq = Refl.getLong(record, "msgSeq", 0L);
        String peerUid = Refl.getString(record, "peerUid");
        if (msgSeq <= 0 || peerUid == null || peerUid.length() == 0) {
            // Diagnose why this record is unusable — the trio-era
            // code returned here silently, before ANY retry was
            // scheduled, so one unready record killed the row for
            // that whole menu (the other module rows have no such
            // pre-gate and kept working). Throttled: the retry
            // loop re-takes the snapshot on every attempt.
            long now = System.currentTimeMillis();
            if (now - lastSnapFailLogAt > 5000L) {
                lastSnapFailLogAt = now;
                Kernel.log("[表情回应] snapshot 失败 record="
                        + record.getClass().getName()
                        + " msgSeq=" + msgSeq + " peerUid=" + peerUid);
            }
            return null;
        }
        Target t = new Target();
        t.chatType = Refl.getInt(record, "chatType", 0);
        t.peerUid = peerUid;
        t.msgSeq = msgSeq;
        Object list = Refl.getField(record, "emojiLikesList");
        if (list instanceof List) {
            for (Object item : (List<?>) list) {
                if (item == null) continue;
                LikeEntry e = new LikeEntry();
                e.emojiId = Refl.getString(item, "emojiId");
                if (e.emojiId == null) continue;
                e.emojiType = Refl.getLong(item, "emojiType", 0L);
                e.count = Refl.getLong(item, "likesCnt", 0L);
                // M2.6 MessageFeatures.render semantics: only
                // likesCnt > 0 entries exist as reactions.
                if (e.count <= 0) continue;
                e.clickedByMe = Boolean.TRUE.equals(
                        Refl.getField(item, "isClicked"));
                t.likes.add(e);
            }
        }
        // trio2: the menu record and the cell-bind record are
        // different MsgRecord instances for the same message, and
        // the menu one can carry an EMPTY emojiLikesList while the
        // bound one — the data the chips under the bubble render —
        // has the likes. The viewer must show what the user sees:
        // when the menu record has nothing, fall back to the likes
        // ReactionChips captured at bind time for this message.
        if (t.likes.isEmpty()) {
            long msgId = Refl.getLong(record, "msgId", 0L);
            java.util.List<ReactionChips.LikeSnap> bound =
                    ReactionChips.bindLikes(peerUid, msgSeq, msgId);
            if (bound != null && !bound.isEmpty()) {
                for (ReactionChips.LikeSnap s : bound) {
                    LikeEntry e = new LikeEntry();
                    e.emojiId = s.emojiId;
                    if (e.emojiId == null) continue;
                    if (s.count <= 0) continue; // M2.6 render filter
                    e.emojiType = s.emojiType;
                    e.count = s.count;
                    e.clickedByMe = s.clickedByMe;
                    t.likes.add(e);
                }
                Kernel.log("[表情回应] 查看器数据来源=气泡绑定记录 msgSeq="
                        + msgSeq + " likes=" + t.likes.size());
            }
        }
        return t;
    }

    // ---------- menu row ----------

    private static void onMenuBuilt(XC_MethodHook.MethodHookParam param) {
        if (param.args == null || param.args.length < 3) {
            Kernel.log("[表情回应] 菜单回调参数不足 args="
                    + (param.args == null ? -1 : param.args.length));
            return;
        }
        Object result = param.getResult();
        if (!(result instanceof View)) {
            Kernel.log("[表情回应] 菜单回调结果不是 View: " + result);
            return;
        }
        final View menuView = (View) result;
        final Object record = param.args[2];
        if (record == null) {
            Kernel.log("[表情回应] 菜单回调 record 为空");
            return;
        }
        final Object fragment = param.args[0];
        // REGRESSION FIX: the snapshot used to be taken ONCE,
        // before the retry loop, and a null snapshot returned
        // without scheduling ANY retry — while the sibling rows
        // (收藏/连续发送, MenuRow) only need the container and
        // record, so they appeared even when this row could not.
        // The snapshot is now re-taken inside every attempt.
        final boolean[] loggedGate = new boolean[1];
        if (tryInject(menuView, record, fragment, loggedGate)) return;
        for (final long delay : RETRY_DELAYS) {
            menuView.postDelayed(new Runnable() {
                @Override public void run() {
                    try {
                        if (!menuView.isAttachedToWindow()) return;
                        tryInject(menuView, record, fragment, loggedGate);
                    } catch (Throwable ignored) {}
                }
            }, delay);
        }
    }

    private static boolean tryInject(final View menuView, final Object record,
                                     final Object fragment,
                                     final boolean[] loggedGate) {
        final Target target = snapshot(record);
        if (target == null) return false;
        ViewGroup container = findRowsContainer(menuView);
        if (container == null) {
            if (!loggedGate[0]) {
                loggedGate[0] = true;
                Kernel.log("[表情回应] 菜单容器未找到（将重试）");
            }
            return false;
        }
        if (findText(menuView, ROW_LABEL) != null) return true;
        final Context ctx = menuView.getContext();
        if (ctx == null) return false;
        LinearLayout row = buildRow(ctx);
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                // Same dispatch-order fix as MenuRow (trio round):
                // run the action synchronously first, dismiss after.
                // The old dismiss-then-v.post order could strand
                // the runnable on the detached menu view.
                Kernel.log("[长按菜单] 点击「查看表情回应」");
                Context c = v.getContext();
                if (c == null) c = ctx;
                try {
                    showDetail(c, target);
                } catch (Throwable t) {
                    Kernel.log("[长按菜单] 「查看表情回应」处理异常: " + t);
                    Kernel.toast(c, "查看表情回应失败：" + t.getMessage());
                }
                dismissMenu(fragment);
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(ctx, 10);
        lp.rightMargin = dp(ctx, 10);
        lp.topMargin = dp(ctx, 3);
        lp.bottomMargin = dp(ctx, 3);
        container.addView(row, lp);
        Kernel.log("[表情回应] row injected, msgSeq=" + target.msgSeq
                + " likes=" + target.likes.size());
        return true;
    }

    /** Same container hunt the module's UiPatcher uses. */
    private static ViewGroup findRowsContainer(View view) {
        if (view == null) return null;
        if (view instanceof ScrollView) {
            ScrollView sv = (ScrollView) view;
            if (sv.getChildCount() > 0 && sv.getChildAt(0) instanceof ViewGroup) {
                return (ViewGroup) sv.getChildAt(0);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                ViewGroup found = findRowsContainer(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static TextView findText(View view, String label) {
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            if (text != null && label.equals(text.toString())) {
                return (TextView) view;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                TextView found = findText(vg.getChildAt(i), label);
                if (found != null) return found;
            }
        }
        return null;
    }

    /**
     * 「查看表情回应」菜单行。
     *
     * 尺寸与原版长按菜单行一致（15sp 标题 / 20×16dp 内边距 / 无 Ripple）：
     * 原来的 17sp + 18dp 内边距 + 22dp 图标在 160dp 表盘上明显偏大，
     * 文字会被挤到换行甚至裁掉（用户反馈「按钮过大显示不全」）。
     */
    private static LinearLayout buildRow(Context ctx) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(ctx, 20), dp(ctx, 16), dp(ctx, 20), dp(ctx, 16));
        row.setClickable(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(M3x.CARD);
        bg.setCornerRadius(dp(ctx, 12));
        row.setBackground(bg);

        TextView glyph = new TextView(ctx);
        glyph.setText("🙂");
        glyph.setTextSize(14);
        glyph.setIncludeFontPadding(false);
        row.addView(glyph, new LinearLayout.LayoutParams(
                dp(ctx, 18), dp(ctx, 18)));

        TextView tv = new TextView(ctx);
        tv.setText(ROW_LABEL);
        tv.setTextColor(M3x.TEXT);
        tv.setTextSize(15);
        tv.setIncludeFontPadding(false);
        tv.setSingleLine(true);
        tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        tp.leftMargin = dp(ctx, 10);
        row.addView(tv, tp);
        return row;
    }

    private static void dismissMenu(Object fragment) {
        if (fragment == null) return;
        try {
            Method m = fragment.getClass().getMethod("dismiss");
            m.setAccessible(true);
            m.invoke(fragment);
        } catch (Throwable t) {
            Kernel.log("[表情回应] dismiss menu failed: " + t);
        }
    }

    // ---------- detail ----------

    private static void showDetail(final Context ctx, final Target target) {
        if (target.likes.isEmpty()) {
            Kernel.toast(ctx, "暂无表情回应");
            return;
        }
        Kernel.toast(ctx, "正在加载…");
        new Thread(new Runnable() {
            @Override public void run() {
                int fetched = 0;
                for (LikeEntry e : target.likes) {
                    if (fetched >= MAX_DETAIL_EMOJIS) break;
                    fetchNames(target, e);
                    fetched++;
                }
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override public void run() {
                        showDetailList(ctx, target);
                    }
                });
            }
        }, "qqmax-emoji-likes").start();
    }

    /**
     * 表情回应明细（列表式界面）。
     *
     * 旧实现把所有内容拼成一大段文本塞进 DarkConfirm.showInfo，
     * 结果：
     *   - 文字堆在一起、换行混乱，表盘上要滚很久
     *   - 「（含我）」「响应者名单未取到…」等说明过长
     *   - 无法区分"哪个表情 / 几个人 / 都是谁"
     *
     * 现在改为每个表情一张卡片：
     *   [😀 12 人]
     *   张三、李四、王五 等12人
     * 只保留必要信息，长名单自动截断。
     */
    private static void showDetailList(final Context ctx, final Target target) {
        final android.app.Dialog dialog = new android.app.Dialog(ctx);
        dialog.requestWindowFeature(1);
        dialog.setCanceledOnTouchOutside(true);

        android.widget.LinearLayout root = new android.widget.LinearLayout(ctx);
        root.setOrientation(android.widget.LinearLayout.VERTICAL);
        root.setBackgroundColor(StdUi.BG);

        /* 标题栏 */
        android.widget.LinearLayout bar = new android.widget.LinearLayout(ctx);
        bar.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        bar.setGravity(android.view.Gravity.CENTER_VERTICAL);
        bar.setPadding(StdUi.dp(ctx, 20), StdUi.dp(ctx, 14),
                StdUi.dp(ctx, 12), StdUi.dp(ctx, 10));
        android.widget.TextView title = new android.widget.TextView(ctx);
        title.setText("表情回应");
        title.setTextColor(StdUi.TITLE);
        title.setTextSize(16f);
        bar.addView(title, new android.widget.LinearLayout.LayoutParams(0, -2, 1f));
        android.widget.TextView close = new android.widget.TextView(ctx);
        close.setText("关闭");
        close.setTextColor(StdUi.ACCENT);
        close.setTextSize(13f);
        close.setGravity(android.view.Gravity.CENTER);
        close.setPadding(StdUi.dp(ctx, 10), StdUi.dp(ctx, 6),
                StdUi.dp(ctx, 10), StdUi.dp(ctx, 6));
        close.setClickable(true);
        close.setOnClickListener(new android.view.View.OnClickListener() {
            @Override public void onClick(android.view.View v) { dialog.dismiss(); }
        });
        bar.addView(close);
        root.addView(bar);

        android.widget.ScrollView sv = new android.widget.ScrollView(ctx);
        sv.setFillViewport(true);
        android.widget.LinearLayout body = new android.widget.LinearLayout(ctx);
        body.setOrientation(android.widget.LinearLayout.VERTICAL);
        body.setPadding(StdUi.dp(ctx, 20), 0, StdUi.dp(ctx, 20), StdUi.dp(ctx, 12));
        sv.addView(body, new android.widget.LinearLayout.LayoutParams(-1, -2));
        root.addView(sv, new android.widget.LinearLayout.LayoutParams(-1, 0, 1f));

        /* 每个表情一张卡片 */
        for (int i = 0; i < target.likes.size(); i++) {
            LikeEntry e = target.likes.get(i);
            android.widget.LinearLayout card = new android.widget.LinearLayout(ctx);
            card.setOrientation(android.widget.LinearLayout.VERTICAL);
            android.graphics.drawable.GradientDrawable bg =
                    new android.graphics.drawable.GradientDrawable();
            bg.setColor(StdUi.CARD);
            bg.setCornerRadius(StdUi.dp(ctx, 12));
            card.setBackground(bg);
            int pad = StdUi.dp(ctx, 10);
            card.setPadding(pad, pad, pad, pad);
            android.widget.LinearLayout.LayoutParams clp =
                    new android.widget.LinearLayout.LayoutParams(-1, -2);
            if (i > 0) clp.topMargin = StdUi.dp(ctx, 6);
            card.setLayoutParams(clp);

            /* 第一行：表情 + 人数 */
            android.widget.TextView head = new android.widget.TextView(ctx);
            String cnt = e.count + " 人";
            head.setText(glyphOf(e) + "  " + cnt + (e.clickedByMe ? "  · 含我" : ""));
            head.setTextColor(StdUi.TITLE);
            head.setTextSize(15f);
            head.setSingleLine(true);
            card.addView(head);

            /* 第二行：名单（过长截断） */
            if (i < MAX_DETAIL_EMOJIS) {
                String namesLine = null;
                if (e.names != null && !e.names.isEmpty()) {
                    StringBuilder sb = new StringBuilder();
                    int max = Math.min(e.names.size(), 8);
                    for (int j = 0; j < max; j++) {
                        if (j > 0) sb.append("、");
                        sb.append(e.names.get(j));
                    }
                    if (e.count > max) {
                        sb.append(" 等 ").append(e.count).append(" 人");
                    }
                    namesLine = sb.toString();
                } else if (e.namesFailed) {
                    namesLine = "名单未取到";
                }
                if (namesLine != null) {
                    android.widget.TextView sub = new android.widget.TextView(ctx);
                    sub.setText(namesLine);
                    sub.setTextColor(StdUi.HINT);
                    sub.setTextSize(11f);
                    sub.setMaxLines(2);
                    sub.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    sub.setPadding(0, StdUi.dp(ctx, 4), 0, 0);
                    card.addView(sub);
                }
            } else {
                android.widget.TextView sub = new android.widget.TextView(ctx);
                sub.setText("未拉取名单");
                sub.setTextColor(StdUi.HINT);
                sub.setTextSize(11f);
                sub.setPadding(0, StdUi.dp(ctx, 4), 0, 0);
                card.addView(sub);
            }
            body.addView(card);
        }

        dialog.setContentView(root);
        if (dialog.getWindow() != null) {
            android.view.WindowManager.LayoutParams a = dialog.getWindow().getAttributes();
            a.width = -1;
            a.height = -1;
            dialog.getWindow().setAttributes(a);
            dialog.getWindow().setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(StdUi.BG));
        }
        dialog.show();
    }

    private static String render(Target target) {
        StringBuilder sb = new StringBuilder();
        boolean anyNamesFailed = false;
        boolean truncated = false;
        for (int i = 0; i < target.likes.size(); i++) {
            LikeEntry e = target.likes.get(i);
            if (i > 0) sb.append("\n\n");
            sb.append(glyphOf(e)).append(" · ").append(e.count).append(" 人");
            if (e.clickedByMe) sb.append("（含我）");
            if (i >= MAX_DETAIL_EMOJIS) {
                truncated = true;
                continue;
            }
            if (e.names != null && !e.names.isEmpty()) {
                sb.append("\n");
                for (int j = 0; j < e.names.size(); j++) {
                    if (j > 0) sb.append("、");
                    sb.append(e.names.get(j));
                }
                if (e.count > e.names.size()) {
                    sb.append(" 等").append(e.count).append("人");
                }
            } else if (e.namesFailed) {
                anyNamesFailed = true;
                sb.append("\n（回应者名单未取到，仅显示人数）");
            }
        }
        if (truncated) {
            sb.append("\n\n（仅前 ").append(MAX_DETAIL_EMOJIS)
                    .append(" 个表情拉取了名单，其余仅显示人数）");
        } else if (anyNamesFailed) {
            sb.append("\n\n（名单以服务器返回为准，取不到时只显示人数）");
        }
        return sb.toString();
    }

    /** Display form of one reaction emoji. */
    private static String glyphOf(LikeEntry e) {
        if (e.emojiType == 2L) {
            try {
                int cp = Integer.parseInt(e.emojiId.trim());
                if (cp > 0 && cp <= 0x10FFFF) {
                    return new String(Character.toChars(cp));
                }
            } catch (Throwable ignored) {}
            return "表情 " + e.emojiId;
        }
        if (e.emojiType == 1L) {
            // QQ system face: its image lives in the host's face
            // resources; from the module we can only label it.
            return "系统表情 " + e.emojiId;
        }
        return "表情 " + e.emojiId + "（type=" + e.emojiType + "）";
    }

    /**
     * Fills e.names from getMsgEmojiLikesList (blocking; call off
     * the main thread). Any failure leaves names null and sets
     * namesFailed — the caller then shows the count only.
     */
    private static void fetchNames(Target target, final LikeEntry e) {
        try {
            Object svc = Kernel.msgApi();
            if (svc == null) {
                e.namesFailed = true;
                return;
            }
            Method m = Kernel.findMethod(svc.getClass(),
                    "getMsgEmojiLikesList", 8);
            if (m == null || !signatureOk(m)) {
                Kernel.log("[表情回应] getMsgEmojiLikesList signature mismatch: "
                        + (m == null ? "not found" : m.toString()));
                e.namesFailed = true;
                return;
            }
            Class<?> contactCls = HostCl.c(
                    "com.tencent.qqnt.kernel.nativeinterface.Contact");
            Constructor<?> ctor = contactCls.getDeclaredConstructor(
                    int.class, String.class, String.class);
            ctor.setAccessible(true);
            Object contact = ctor.newInstance(Integer.valueOf(target.chatType),
                    target.peerUid, "");
            Class<?> cbType = m.getParameterTypes()[7];
            final Object[] usersBox = new Object[1];
            final int[] codeBox = new int[]{-1};
            final CountDownLatch latch = new CountDownLatch(1);
            Object cb = Proxy.newProxyInstance(cbType.getClassLoader(),
                    new Class<?>[]{cbType}, new InvocationHandler() {
                        @Override public Object invoke(Object proxy, Method method,
                                                       Object[] a) {
                            try {
                                if ("onGetMsgEmojiLikesList".equals(
                                        method.getName()) && a != null
                                        && a.length >= 3
                                        && a[0] instanceof Number) {
                                    codeBox[0] = ((Number) a[0]).intValue();
                                    if (a[2] instanceof List) {
                                        usersBox[0] = a[2];
                                    }
                                }
                            } catch (Throwable ignored) {}
                            latch.countDown();
                            Class<?> rt = method.getReturnType();
                            if (rt == boolean.class) return Boolean.FALSE;
                            if (rt == int.class) return Integer.valueOf(0);
                            if (rt == long.class) return Long.valueOf(0L);
                            return null;
                        }
                    });
            Kernel.call(m, svc, contact, Long.valueOf(target.msgSeq), e.emojiId,
                    Long.valueOf(e.emojiType), "", Boolean.TRUE,
                    Integer.valueOf(100), cb);
            if (!latch.await(6, TimeUnit.SECONDS)) {
                Kernel.log("[表情回应] list timeout, emojiId=" + e.emojiId);
                e.namesFailed = true;
                return;
            }
            if (codeBox[0] != 0) {
                Kernel.log("[表情回应] list failed code=" + codeBox[0]
                        + " emojiId=" + e.emojiId);
                e.namesFailed = true;
                return;
            }
            List<String> names = new ArrayList<String>();
            Object users = usersBox[0];
            if (users instanceof List) {
                for (Object u : (List<?>) users) {
                    if (u == null) continue;
                    String nick = Refl.getString(u, "nickName");
                    if (nick == null || nick.length() == 0) {
                        long tinyId = Refl.getLong(u, "tinyId", 0L);
                        nick = tinyId > 0 ? ("QQ " + tinyId) : null;
                    }
                    if (nick != null) names.add(nick);
                }
            }
            e.names = names;
            Kernel.log("[表情回应] emojiId=" + e.emojiId + " names="
                    + names.size() + " count=" + e.count);
            // trio2: a successful-but-EMPTY roster for an emoji the
            // local record says has responders is not a roster —
            // mark it so the dialog annotates "名单未取到，仅显示
            // 人数" instead of silently showing the bare count.
            if (names.isEmpty() && e.count > 0) {
                Kernel.log("[表情回应] 名单为空但人数=" + e.count
                        + "，按未取到名单标注 emojiId=" + e.emojiId);
                e.names = null;
                e.namesFailed = true;
            }
        } catch (Throwable t) {
            Kernel.log("[表情回应] fetchNames failed: " + t);
            e.namesFailed = true;
        }
    }

    private static boolean signatureOk(Method m) {
        Class<?>[] p = m.getParameterTypes();
        return p.length == 8
                && p[0].getName().endsWith("Contact")
                && p[1] == long.class
                && p[2] == String.class
                && p[3] == long.class
                && p[4] == String.class
                && p[5] == boolean.class
                && p[6] == int.class
                && p[7].getName().contains("IGProGetMsgEmojiLikesListCallback");
    }

    private static int dp(Context ctx, int v) {
        return (int) (v * ctx.getResources().getDisplayMetrics().density + 0.5f);
    }
}
