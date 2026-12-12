package com.tencent.qqlitepro.qqmax;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.Spanned;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

/**
 * Feature: preview-before-send for manually picked images, with
 * full multi-image semantics.
 *
 * Mount point (chosen after tracing the host + module pick chains):
 * the module's own MediaPickerHook.onPicked(Object, Intent) — the
 * single entry every system-picker result flows through after the
 * user picks files in a chat (MenuFrame 「相册」 cell -> system picker
 * -> onActivityResult -> MediaPickerHook.handleResult -> onPicked).
 *
 * Multi-image data flow (verified against MediaPickerHook smali):
 * the pick intent is built with EXTRA_ALLOW_MULTIPLE=true
 * (buildPickIntent), so one pick action returns ONE Intent whose
 * ClipData carries every chosen Uri; handleResult calls onPicked
 * exactly once per pick action with that whole list — there are no
 * per-file callbacks to aggregate. pickedUris() below mirrors
 * MediaPickerHook.pickedUris: ClipData first, single data Uri as
 * fallback. All files of the batch therefore enter ONE preview.
 * If a further batch still arrives while a preview is open (the
 * picker re-entered before the preview was dismissed), it is
 * appended to the open preview session instead of stacking a
 * second dialog or being direct-sent sight unseen.
 *
 * Preview semantics: big image area shows one file at a time
 * (sampled decode, previous bitmap recycled — only the current
 * big image plus 160px thumbnails are ever in memory); the
 * thumbnail strip switches the current image; 「删除本张」 removes
 * the current file from the batch (it will not be sent; removing
 * the last one is equivalent to cancel); the send button always
 * shows the live count, 「发送 (N)」. Send walks the batch IN
 * ORDER, one QqKernel send per file (createContact +
 * createPicElement/createVideoElement + sendMsg — the module's
 * own chain, same as a single-image send), a failure on one file
 * never swallows the rest, and the final Toast summarises
 * sent / failed / timed-out counts. Cancel sends nothing.
 *
 * Note: the original flow has no "go back and pick more" step —
 * the system picker closes when it returns — so the preview does
 * not offer one either; the append path above is the only way a
 * batch can grow, and it is automatic.
 *
 * Mixed text+image caliber (traced from MediaPickerHook's own
 * code, jadx): the ORIGINAL onPicked never sends picked images
 * directly when the input box is usable. It builds the elements,
 * splits videos out (videos always go straight to resolveAndSend),
 * and calls previewImages(menuObj, imageElements), which STAGES
 * the images into the input box: first choice is momoi's
 * InlineInput — an ImageTag span wrapping each MsgElement,
 * inserted as a "[图片]" token at the cursor of the input
 * EditText, coexisting with whatever text the user already typed;
 * fallback is moye's IMEOperation.extraMsg + openIME(). Only when
 * both stagings fail do the images fall through to a direct
 * sendElements(). The staged tags and the typed text are consumed
 * together, once, when the user presses the host send key — that
 * is the host's图文 composition, one combined message.
 *
 * The earlier takeover broke that caliber: it swallowed onPicked
 * and direct-sent pure image elements, so text typed in the box
 * was left behind and sent separately. This build restores it:
 * at preview-confirm time the input box is inspected (main
 * thread, InlineInput spans minus ImageTag ranges); when pending
 * user text exists — or the box state cannot be read — the
 * confirm hands the surviving image elements back to the
 * module's own previewImages() staging (same fallbacks, same
 * direct-send last resort) and the text is never touched by us;
 * videos keep their original direct-send route. Only when the
 * box is KNOWN empty does the preview keep its direct-send
 * behavior. Cancel stages and sends nothing, so pending text
 * trivially survives a cancelled preview untouched.
 *
 * Scope discipline: ONLY the manual system-picker path passes
 * through onPicked. Pseudo-media sending (UiPatcher/FakeImage file
 * chain), timed messages, keyword/AI replies, group broadcast and
 * the camera path (CameraSendKt via WatchAIOFragment) never call
 * onPicked and are untouched.
 *
 * Prerequisite chain (uifix round diagnosis): onPicked is the
 * AUTHOR's system-picker return point, reached only when the
 * author's own 「切换媒体选择器」 switch (basic-settings
 * 「媒体选择器」 section, Config key "system_media_picker",
 * default on) is ON: only then does restyleCell take over the
 * chat panel's 「相册」 cell, launch the system picker and route
 * the result through handleResult (request code 0x5f31,
 * RESULT_OK, 10-minute window, sHandlingResult latch) into
 * onPicked. With that switch OFF the module keeps its native
 * picker, whose picks send directly on tap and NEVER reach
 * this hook — the exact "点了图片直接发送、没有预览" symptom lan
 * reported. Our own layer (key, install, hook signature) was
 * verified byte-for-byte against the shipped dex in the uifix
 * round; the silent failure mode was UPSTREAM of us. This
 * build therefore logs the chain state at install time and
 * logs every takeOver gate outcome, so one logcat excerpt
 * settles which link is dead.
 */
public final class PicPreview {
    private PicPreview() {}

    public static final String KEY_ENABLED = "image_preview_before_send";

    private static final AtomicBoolean SHOWING = new AtomicBoolean(false);
    private static volatile PreviewSession currentSession;
    private static boolean installed;

    /**
     * Foreground activity, tracked via an Activity.onResume hook —
     * the reliable way to obtain a dialog-capable context in the
     * host process (the ActivityThread.mActivities reflection below
     * is only a fallback; hidden-API restrictions can defeat it).
     */
    private static volatile WeakReference<Activity> topActivityRef;
    /** install 时还拿不到 Context，等首个 onResume 再补依赖开关 */
    private static volatile boolean sNeedFixDependency = false;

    public static synchronized void install() {
        if (installed) return;
        installed = true;
        /*
         * ===== 依赖补齐（收尾修复）=====
         *
         * 本功能只能拦截「作者的媒体选择器」这条链路，而那条链路由
         * 基础设置里的「切换媒体选择器」(Config.systemMediaPickerEnabled)
         * 控制。该开关默认关闭，关着的时候选图直接走系统原生选择器，
         * 我们的 onPicked 永远不会被调用 —— 用户侧表现就是
         * 「图片预览发送没效果」。
         *
         * 之前只在「用户手动点开关」时提示/自动开启，但：
         *   · 老用户早就把 image_preview_before_send 打开了，
         *     不会再经过 setter，所以永远补不上依赖；
         *   · 每次启动日志都是
         *     「作者「切换媒体选择器」=关 … 预览不会触发」
         *
         * 因此在安装时直接补齐一次（用户既然开了预览就是需要它）。
         */
        try {
            /*
             * 没有现成的全局 Context，用前台 Activity 的 applicationContext；
             * 若此时还没有 Activity（install 早于首个 onResume），
             * 就把补齐动作推迟到第一次拿到 Activity 时执行。
             */
            android.content.Context app = null;
            WeakReference<Activity> ref = topActivityRef;
            Activity act = ref == null ? null : ref.get();
            if (act != null) {
                app = act.getApplicationContext();
                if (app == null) app = act;
            }
            if (app != null) {
                if (Boolean.FALSE.equals(authorPickerEnabled(app))) {
                    com.tencent.qqlitepro.util.Config
                            .setSystemMediaPickerEnabled(app, true);
                    Kernel.log("[图片预览] 已自动开启依赖开关「切换媒体选择器」");
                }
            } else {
                sNeedFixDependency = true;
            }
        } catch (Throwable t) {
            Kernel.log("[图片预览] 依赖开关补齐失败（可手动开启）: " + t);
        }
        try {
            Class<?> mph = Class.forName(
                    "com.tencent.qqlitepro.hook.MediaPickerHook", false,
                    PicPreview.class.getClassLoader());
            Method m = mph.getDeclaredMethod("onPicked", Object.class, Intent.class);
            m.setAccessible(true);
            XposedBridge.hookMethod(m, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    try {
                        if (takeOver(param)) param.setResult(null);
                    } catch (Throwable t) {
                        Kernel.log("[图片预览] before-hook failed: " + t);
                    }
                }
            });
            Kernel.log("QQMax125: hooked MediaPickerHook.onPicked (pic preview)");
        } catch (Throwable t) {
            installed = false;
            Kernel.log("QQMax125: pic preview mount unavailable: " + t);
        }
        // Chain-state line (uifix round): one logcat line that
        // says whether the whole feature can possibly fire —
        // our switch, the author's picker switch, and whether
        // the author's picker hook itself is patched in. When
        // lan reports "no preview", this line plus the takeOver
        // trigger lines below identify the dead link.
        try {
            Context app = Cfg.getAppContext();
            Boolean author = app != null ? authorPickerEnabled(app) : null;
            Boolean patched = pickerPatched();
            Kernel.log("[图片预览] 已安装 | 本功能开关="
                    + (Cfg.getBool(KEY_ENABLED, true) ? "开" : "关")
                    + "，作者「切换媒体选择器」="
                    + (author == null ? "未知" : author.booleanValue() ? "开" : "关")
                    + "，作者选择器hook="
                    + (patched == null ? "未知" : patched.booleanValue() ? "已装" : "未装")
                    + (Boolean.FALSE.equals(author)
                            ? "（未开启时选图走原生选择器，预览不会触发）" : ""));
        } catch (Throwable t) {
            Kernel.log("[图片预览] 链路状态读取失败: " + t);
        }
        try {
            Method onResume = Activity.class.getDeclaredMethod("onResume");
            onResume.setAccessible(true);
            XposedBridge.hookMethod(onResume, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (param.thisObject instanceof Activity) {
                        topActivityRef = new WeakReference<Activity>(
                                (Activity) param.thisObject);
                        if (sNeedFixDependency) {
                            sNeedFixDependency = false;
                            try {
                                Activity a = (Activity) param.thisObject;
                                android.content.Context app = a.getApplicationContext();
                                if (app == null) app = a;
                                if (Boolean.FALSE.equals(authorPickerEnabled(app))) {
                                    com.tencent.qqlitepro.util.Config
                                            .setSystemMediaPickerEnabled(app, true);
                                    Kernel.log("[图片预览] 已自动开启依赖开关"
                                            + "「切换媒体选择器」（延迟补齐）");
                                }
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                }
            });
            Kernel.log("[图片预览] 前台 Activity 追踪已挂载");
        } catch (Throwable t) {
            Kernel.log("[图片预览] 前台 Activity 追踪挂载失败: " + t);
        }
    }

    // ---------- takeover ----------

    /** @return true when we took the result over (original must be swallowed). */
    private static boolean takeOver(XC_MethodHook.MethodHookParam param) {
        // Trigger line (uifix round): proves the interception
        // point was REACHED at all. Absence of this line after a
        // pick means the author's picker chain never delivered
        // (see the class javadoc's prerequisite chain); presence
        // plus a 放行 line below names the exact gate that let
        // the pick through. Before this round the key-off and
        // no-URI gates released silently, leaving no evidence.
        Kernel.log("[图片预览] onPicked 已触发（拦截点到达）");
        if (!Cfg.getBool(KEY_ENABLED, true)) {
            Kernel.log("[图片预览] 放行：本功能开关为关（image_preview_before_send=false）");
            return false;
        }
        Object menuObj = param.args != null && param.args.length > 0 ? param.args[0] : null;
        Object arg1 = param.args != null && param.args.length > 1 ? param.args[1] : null;
        if (!(arg1 instanceof Intent)) {
            Kernel.log("[图片预览] 放行：回传参数不是 Intent（"
                    + (arg1 == null ? "null" : arg1.getClass().getName()) + "）");
            return false;
        }
        final List<Uri> uris = pickedUris((Intent) arg1);
        if (uris.isEmpty()) {
            Kernel.log("[图片预览] 放行：回传 Intent 里没有文件 URI（ClipData 与 data 均为空）");
            return false;
        }

        Class<?> mph;
        try {
            mph = Class.forName("com.tencent.qqlitepro.hook.MediaPickerHook",
                    false, PicPreview.class.getClassLoader());
        } catch (Throwable t) {
            return false;
        }
        int chatType = getStaticInt(mph, "sChatType", -1);
        String peerUid = getStaticString(mph, "sPeerUid", "");
        if (chatType <= 0 || peerUid.length() == 0) {
            // Same fallback the module itself uses: current contact.
            String[] resolved = readCurrentContact();
            if (resolved != null) {
                try { chatType = Integer.parseInt(resolved[0]); } catch (Throwable ignored) {}
                peerUid = resolved[1];
            }
        }
        if (chatType <= 0 || peerUid == null || peerUid.length() == 0) {
            // Cannot determine the conversation: let the module's own
            // flow run (it has further fallbacks) instead of eating
            // the user's pick.
            Kernel.log("[图片预览] no conversation resolved, leaving original flow");
            return false;
        }
        // The preview is a Dialog: it MUST be shown from an Activity
        // context (an application context dies in Dialog.show() with
        // BadTokenException). Resolve a real Activity through several
        // channels; if none is available, do NOT swallow the pick —
        // log the reason and let the module's original flow run.
        Activity act = resolveActivity(menuObj);
        if (act == null) {
            Kernel.log("[图片预览] 无法获得可用的 Activity 上下文"
                    + "（菜单对象/结果宿主/前台追踪/ActivityThread 四通道均失败），"
                    + "已放行模块原流程");
            return false;
        }
        Context ctx = act;
        Cfg.setAppContext(ctx);
        // handleResult() latched sHandlingResult=true before calling
        // onPicked and the original onPicked is what resets it; since
        // we swallow the original, reset it here or every later pick
        // inside the 10-minute window would be dropped upstream.
        setStaticBool(mph, "sHandlingResult", false);

        final Context fctx = ctx;
        final int fChatType = chatType;
        final String fPeerUid = peerUid;
        final Object fMenuObj = menuObj;
        new Thread(new Runnable() {
            @Override public void run() { prepare(fctx, uris, fChatType, fPeerUid, fMenuObj); }
        }, "qqmax125-pic-preview").start();
        Kernel.log("[图片预览] took over pick of " + uris.size()
                + " file(s), chatType=" + chatType);
        return true;
    }

    private static void prepare(Context ctx, List<Uri> uris, int chatType, String peerUid,
                                final Object menuObj) {
        final ArrayList<File> files = new ArrayList<File>();
        final ArrayList<Boolean> videos = new ArrayList<Boolean>();
        for (Uri uri : uris) {
            try {
                File f = copyToPrivate(ctx, uri);
                if (f == null) continue;
                files.add(f);
                videos.add(Boolean.valueOf(isVideo(ctx, uri, f)));
            } catch (Throwable t) {
                Kernel.log("[图片预览] copy failed: " + t);
            }
        }
        if (files.isEmpty()) {
            Kernel.toast(ctx, "未读取到所选文件");
            return;
        }
        final Context fctx = ctx;
        final int fChatType = chatType;
        final String fPeerUid = peerUid;
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override public void run() {
                PreviewSession session = currentSession;
                if (session != null && SHOWING.get()) {
                    // A preview is already open: fold this batch
                    // into it instead of stacking a second dialog
                    // or direct-sending unseen files.
                    session.appendBatch(files, videos, fChatType, fPeerUid);
                    return;
                }
                if (!SHOWING.compareAndSet(false, true)) {
                    // Showing flag set but no live session (should
                    // not happen): fall back to a direct send rather
                    // than eating the pick.
                    Kernel.log("[图片预览] preview busy without session, direct-sending batch");
                    sendEach(fctx, files, videos, fChatType, fPeerUid);
                    return;
                }
                try {
                    Kernel.log("[图片预览] 开始构建预览，文件数=" + files.size()
                            + "，上下文=" + fctx.getClass().getName());
                    showPreview(fctx, files, videos, fChatType, fPeerUid, menuObj);
                    Kernel.log("[图片预览] 预览已显示");
                } catch (Throwable t) {
                    SHOWING.set(false);
                    Kernel.log("[图片预览] 预览打开失败: " + stackString(t));
                    Kernel.toast(fctx, "预览打开失败，已取消发送");
                }
            }
        });
    }

    // ---------- preview session / UI ----------

    /** Mutable state of one open preview. Main-thread confined after creation. */
    private static final class PreviewSession {
        final Context ctx;
        final ArrayList<File> files;
        final ArrayList<Boolean> videos;
        final int chatType;
        final String peerUid;
        /** Menu object from onPicked — the staging entry needs it. */
        final Object menuObj;
        Dialog dialog;
        TextView header;
        TextView sendBtn;
        LinearLayout thumbs;
        View thumbsScroller;
        FrameLayoutHolder holder;
        int current;
        final ArrayList<Bitmap> thumbBitmaps = new ArrayList<Bitmap>();

        PreviewSession(Context ctx, ArrayList<File> files, ArrayList<Boolean> videos,
                       int chatType, String peerUid, Object menuObj) {
            this.ctx = ctx;
            this.files = files;
            this.videos = videos;
            this.chatType = chatType;
            this.peerUid = peerUid;
            this.menuObj = menuObj;
        }

        void render() {
            int i = current;
            header.setText("预览 " + (i + 1) + " / " + files.size()
                    + " · " + files.get(i).getName());
            sendBtn.setText("发送 (" + files.size() + ")");
            holder.show(ctx, files.get(i), videos.get(i).booleanValue());
            for (int k = 0; k < thumbs.getChildCount(); k++) {
                View t = thumbs.getChildAt(k);
                t.setBackground(k == i
                        ? ring(DarkInput.BLUE) : ring(Color.TRANSPARENT));
            }
            thumbsScroller.setVisibility(
                    files.size() > 1 ? View.VISIBLE : View.GONE);
        }

        void buildThumbs() {
            for (Bitmap b : thumbBitmaps) {
                try { b.recycle(); } catch (Throwable ignored) {}
            }
            thumbBitmaps.clear();
            thumbs.removeAllViews();
            for (int i = 0; i < files.size(); i++) {
                final int idx = i;
                ImageView th = new ImageView(ctx);
                th.setScaleType(ImageView.ScaleType.CENTER_CROP);
                int sz = DarkInput.dp(ctx, 52);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(sz, sz);
                lp.leftMargin = DarkInput.dp(ctx, 4);
                lp.rightMargin = DarkInput.dp(ctx, 4);
                lp.topMargin = DarkInput.dp(ctx, 6);
                lp.bottomMargin = DarkInput.dp(ctx, 2);
                th.setLayoutParams(lp);
                if (videos.get(i).booleanValue()) {
                    th.setImageDrawable(new ColorDrawable(M3x.CARD_HIGH));
                } else {
                    Bitmap b = decodeSampled(files.get(i), 160);
                    if (b != null) {
                        thumbBitmaps.add(b);
                        th.setImageBitmap(b);
                    }
                }
                th.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        // The thumbnail strip is rebuilt on removal,
                        // so resolve the index live instead of
                        // trusting the build-time one.
                        int at = thumbs.indexOfChild(v);
                        if (at >= 0 && at < files.size()) {
                            current = at;
                            render();
                        }
                    }
                });
                thumbs.addView(th);
            }
        }

        /** Removes the current file from the batch; it will not be sent. */
        void removeCurrent() {
            if (files.isEmpty()) return;
            File removed = files.remove(current);
            videos.remove(current);
            Kernel.log("[图片预览] 已从预览移除: " + removed.getName()
                    + "，剩余 " + files.size() + " 张");
            if (files.isEmpty()) {
                dialog.dismiss();
                Kernel.toast(ctx, "已取消发送");
                return;
            }
            if (current >= files.size()) current = files.size() - 1;
            buildThumbs();
            render();
        }

        /** Folds a later pick batch into this open preview. */
        void appendBatch(ArrayList<File> moreFiles, ArrayList<Boolean> moreVideos,
                         int otherChatType, String otherPeerUid) {
            if (otherChatType != chatType || !peerUid.equals(otherPeerUid)) {
                Kernel.log("[图片预览] 追加批次会话不一致 ("
                        + otherChatType + "/" + otherPeerUid + " vs "
                        + chatType + "/" + peerUid + ")，仍并入当前预览");
            }
            files.addAll(moreFiles);
            videos.addAll(moreVideos);
            buildThumbs();
            render();
            Kernel.toast(ctx, "已追加 " + moreFiles.size()
                    + " 张到预览，共 " + files.size() + " 张");
            Kernel.log("[图片预览] 批次已并入当前预览，共 " + files.size() + " 张");
        }

        void recycleThumbs() {
            for (Bitmap b : thumbBitmaps) {
                try { b.recycle(); } catch (Throwable ignored) {}
            }
            thumbBitmaps.clear();
        }
    }

    private static void showPreview(final Context ctx, final ArrayList<File> files,
                                    final ArrayList<Boolean> videos,
                                    final int chatType, final String peerUid,
                                    final Object menuObj) {
        final PreviewSession session =
                new PreviewSession(ctx, files, videos, chatType, peerUid, menuObj);
        final Dialog dialog = new Dialog(ctx);
        session.dialog = dialog;
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(M3x.SURFACE);

        session.header = new TextView(ctx);
        session.header.setTextColor(Color.WHITE);
        session.header.setTextSize(15);
        session.header.setGravity(Gravity.CENTER);
        session.header.setPadding(0, DarkInput.dp(ctx, 10), 0, DarkInput.dp(ctx, 6));
        root.addView(session.header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        session.holder = new FrameLayoutHolder(ctx);
        root.addView(session.holder.frame, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

        session.thumbs = new LinearLayout(ctx);
        session.thumbs.setOrientation(LinearLayout.HORIZONTAL);
        session.thumbs.setGravity(Gravity.CENTER);
        HorizontalScrollView hsv = new HorizontalScrollView(ctx);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.addView(session.thumbs);
        session.thumbsScroller = hsv;
        root.addView(hsv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setPadding(DarkInput.dp(ctx, 12), DarkInput.dp(ctx, 8),
                DarkInput.dp(ctx, 12), DarkInput.dp(ctx, 12));
        TextView cancel = barButton(ctx, "取消", DarkInput.GRAY);
        TextView remove = barButton(ctx, "删除本张", DarkInput.GRAY);
        session.sendBtn = barButton(ctx, "发送", DarkInput.BLUE);
        bar.addView(cancel, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        bar.addView(remove, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        bar.addView(session.sendBtn, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        root.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                dialog.dismiss();
                Kernel.toast(ctx, "已取消发送");
            }
        });
        remove.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                session.removeCurrent();
            }
        });
        session.sendBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                // Snapshot the batch: the dialog (and its session)
                // goes away, the send walks the snapshot in order.
                final ArrayList<File> sendFiles = new ArrayList<File>(session.files);
                final ArrayList<Boolean> sendVideos = new ArrayList<Boolean>(session.videos);
                // Route decision on the main thread: whether the
                // input box holds pending user text is UI state.
                // 1 = has text, 0 = known empty, -1 = unreadable.
                final int pending = pendingTextState();
                final Object fMenuObj = session.menuObj;
                dialog.dismiss();
                if (pending == 0) {
                    // Known-empty input box: keep the established
                    // direct-send behavior for pure image batches.
                    new Thread(new Runnable() {
                        @Override public void run() {
                            sendEach(ctx, sendFiles, sendVideos, chatType, peerUid);
                        }
                    }, "qqmax125-pic-send").start();
                } else {
                    // Pending text (or unreadable box): restore the
                    // host's original caliber — stage the images
                    // into the input box so they compose with the
                    // text at the host send key. The text itself is
                    // never read-modified or consumed by us.
                    Kernel.log(pending > 0
                            ? "[图文混发] 输入框有待发文字 → 确认后走原口径暂存"
                            : "[图文混发] 输入框状态不可读 → 按原口径先试暂存");
                    new Thread(new Runnable() {
                        @Override public void run() {
                            stageBatch(ctx, fMenuObj, sendFiles, sendVideos,
                                    chatType, peerUid);
                        }
                    }, "qqmax125-pic-stage").start();
                }
            }
        });
        dialog.setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
            @Override public void onDismiss(android.content.DialogInterface d) {
                SHOWING.set(false);
                if (currentSession == session) currentSession = null;
                session.holder.recycle();
                session.recycleThumbs();
            }
        });

        dialog.setContentView(root);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(M3x.SURFACE));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
        }
        currentSession = session;
        session.buildThumbs();
        session.render();
        Kernel.log("[图片预览] 视图构建完成，对话框即将显示，文件数=" + files.size());
        dialog.show();
    }

    /** Exception type + message + top stack frames, for the module log. */
    private static String stackString(Throwable t) {
        StringBuilder sb = new StringBuilder();
        sb.append(t);
        StackTraceElement[] st = t.getStackTrace();
        int n = Math.min(st.length, 10);
        for (int i = 0; i < n; i++) {
            sb.append("\n    at ").append(st[i]);
        }
        if (t.getCause() != null && t.getCause() != t) {
            sb.append("\n  caused by: ").append(t.getCause());
        }
        return sb.toString();
    }

    /** Center area swapping between an ImageView and a video placeholder. */
    private static final class FrameLayoutHolder {
        final android.widget.FrameLayout frame;
        private ImageView image;
        private TextView label;
        private Bitmap shown;

        FrameLayoutHolder(Context ctx) {
            frame = new android.widget.FrameLayout(ctx);
            image = new ImageView(ctx);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            frame.addView(image, new android.widget.FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            label = new TextView(ctx);
            label.setTextColor(Color.WHITE);
            label.setTextSize(15);
            label.setGravity(Gravity.CENTER);
            label.setVisibility(View.GONE);
            frame.addView(label, new android.widget.FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
        }

        void show(Context ctx, File f, boolean video) {
            recycle();
            if (video) {
                image.setVisibility(View.GONE);
                label.setVisibility(View.VISIBLE);
                label.setText("视频文件\n" + f.getName());
                return;
            }
            label.setVisibility(View.GONE);
            image.setVisibility(View.VISIBLE);
            shown = decodeSampled(f, 1024);
            if (shown != null) image.setImageBitmap(shown);
            else {
                image.setImageDrawable(null);
                label.setVisibility(View.VISIBLE);
                label.setText("无法预览此图片\n" + f.getName());
            }
        }

        void recycle() {
            if (shown != null) {
                try { shown.recycle(); } catch (Throwable ignored) {}
                shown = null;
            }
        }
    }

    private static TextView barButton(Context ctx, String text, int color) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(17);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(0, DarkInput.dp(ctx, 12), 0, DarkInput.dp(ctx, 12));
        tv.setClickable(true);
        return tv;
    }

    private static GradientDrawable ring(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(Color.TRANSPARENT);
        d.setStroke(3, color);
        d.setCornerRadius(6);
        return d;
    }

    // ---------- send (the module's own chain, one message per file) ----------

    /**
     * Sends the batch in selection order, one sendMsg per file —
     * the same QqKernel chain a single-image send uses. A failure
     * (or timeout) on one file is logged and counted, never aborts
     * the rest; the closing Toast summarises the outcome counts.
     */
    private static void sendEach(Context ctx, ArrayList<File> files,
                                 ArrayList<Boolean> videos, int chatType, String peerUid) {
        Object contact;
        try {
            contact = Qk.createContact(chatType, peerUid);
        } catch (Throwable t) {
            contact = null;
        }
        if (contact == null) {
            Kernel.log("[图片预览] sendEach: createContact 失败，整批取消");
            Kernel.toast(ctx, "无法获取当前会话，发送取消");
            return;
        }
        int total = files.size();
        int ok = 0, failed = 0, timedOut = 0;
        for (int i = 0; i < total; i++) {
            File f = files.get(i);
            boolean video = videos.get(i).booleanValue();
            try {
                Object el = video
                        ? Qk.createVideoElement(f.getAbsolutePath())
                        : Qk.createPicElement(f.getAbsolutePath());
                if (el == null) {
                    failed++;
                    Kernel.log("[图片预览] 发送第 " + (i + 1) + "/" + total
                            + " 张 " + f.getName() + " → 元素构建失败");
                    continue;
                }
                ArrayList<Object> one = new ArrayList<Object>();
                one.add(el);
                Qk.SendOutcome r = Qk.sendMsg(contact, one, 30000L);
                if (r.invoked && r.code == 0) {
                    ok++;
                    Kernel.log("[图片预览] 发送第 " + (i + 1) + "/" + total
                            + " 张 " + f.getName() + " → 成功");
                } else if (r.invoked && r.timeout) {
                    timedOut++;
                    Kernel.log("[图片预览] 发送第 " + (i + 1) + "/" + total
                            + " 张 " + f.getName() + " → 超时未确认");
                } else {
                    failed++;
                    Kernel.log("[图片预览] 发送第 " + (i + 1) + "/" + total
                            + " 张 " + f.getName() + " → 失败 code=" + r.code
                            + " msg=" + r.msg);
                }
            } catch (Throwable t) {
                failed++;
                Kernel.log("[图片预览] 发送第 " + (i + 1) + "/" + total
                        + " 张 " + f.getName() + " → 异常: " + t);
            }
        }
        Kernel.log("[图片预览] 批量发送完成: 共 " + total + " 张, 成功 " + ok
                + ", 失败 " + failed + ", 超时未确认 " + timedOut);
        String summary;
        if (failed == 0 && timedOut == 0) {
            summary = total > 1 ? "已发送 " + total + " 张" : "已发送";
        } else {
            StringBuilder sb = new StringBuilder();
            if (ok > 0) sb.append("已发送 ").append(ok).append(" 张");
            if (failed > 0) {
                if (sb.length() > 0) sb.append("，");
                sb.append("失败 ").append(failed).append(" 张");
            }
            if (timedOut > 0) {
                if (sb.length() > 0) sb.append("，");
                sb.append(timedOut).append(" 张超时未确认（请看会话确认）");
            }
            summary = sb.toString();
        }
        Kernel.toast(ctx, summary);
    }

    // ---------- mixed text+image: restore the original staging caliber ----------

    /**
     * Whether the host input box currently holds pending USER text.
     * Reads momoi's InlineInput EditText and subtracts the ranges
     * covered by ImageTag spans (staged "[图片]" tokens are media,
     * not text). Main-thread only (UI state).
     *
     * @return 1 = pending text present, 0 = known empty (or only
     *         staged media tokens), -1 = state unreadable
     */
    private static int pendingTextState() {
        try {
            Class<?> cls = HostCl.c("momoi.mod.qqpro.hook.InlineInput");
            if (cls == null) return -1;
            Object inst = cls.getField("INSTANCE").get(null);
            if (inst == null) return -1;
            Object ready = cls.getMethod("isReady").invoke(inst);
            if (!Boolean.TRUE.equals(ready)) return -1;
            Method etM = cls.getDeclaredMethod("editText");
            etM.setAccessible(true);
            Object et = etM.invoke(inst);
            if (et == null) return -1;
            Object text = et.getClass().getMethod("getText").invoke(et);
            if (!(text instanceof CharSequence)) return -1;
            CharSequence cs = (CharSequence) text;
            if (cs.length() == 0) return 0;
            if (!(cs instanceof Spanned)) {
                return cs.toString().trim().length() > 0 ? 1 : 0;
            }
            Spanned sp = (Spanned) cs;
            boolean[] covered = new boolean[sp.length()];
            Object[] spans = sp.getSpans(0, sp.length(), Object.class);
            if (spans != null) {
                for (Object s : spans) {
                    if (s == null) continue;
                    if (!"momoi.mod.qqpro.lib.ImageTag"
                            .equals(s.getClass().getName())) continue;
                    int a = sp.getSpanStart(s);
                    int b = sp.getSpanEnd(s);
                    for (int i = Math.max(0, a); i < Math.min(covered.length, b); i++) {
                        covered[i] = true;
                    }
                }
            }
            StringBuilder rest = new StringBuilder();
            for (int i = 0; i < sp.length(); i++) {
                if (!covered[i]) rest.append(sp.charAt(i));
            }
            return rest.toString().trim().length() > 0 ? 1 : 0;
        } catch (Throwable t) {
            Kernel.log("[图文混发] 输入框状态读取失败: " + t);
            return -1;
        }
    }

    /**
     * The original onPicked caliber for a confirmed batch, mirroring
     * MediaPickerHook.lambda$onPicked$5: image elements are STAGED
     * into the input box via the module's own previewImages()
     * (InlineInput tags, IMEOperation fallback, direct send as the
     * last resort — all inside that one call), videos are always
     * direct-sent. Runs on a worker thread; the staging call itself
     * is bounced to the main thread because it edits the EditText.
     * The input text is never modified or consumed here: it leaves
     * the box only when the user presses the host send key, exactly
     * as in the unstolen flow.
     */
    private static void stageBatch(Context ctx, Object menuObj,
                                   ArrayList<File> files, ArrayList<Boolean> videos,
                                   int chatType, String peerUid) {
        ArrayList<File> imageFiles = new ArrayList<File>();
        ArrayList<File> videoFiles = new ArrayList<File>();
        for (int i = 0; i < files.size(); i++) {
            if (videos.get(i).booleanValue()) videoFiles.add(files.get(i));
            else imageFiles.add(files.get(i));
        }
        if (!imageFiles.isEmpty()) {
            ArrayList<Object> elements = new ArrayList<Object>();
            ArrayList<File> builtFiles = new ArrayList<File>();
            for (File f : imageFiles) {
                Object el = Qk.createPicElement(f.getAbsolutePath());
                if (el != null) {
                    elements.add(el);
                    builtFiles.add(f);
                } else {
                    Kernel.log("[图文混发] 元素构建失败，跳过: " + f.getName());
                }
            }
            if (elements.isEmpty()) {
                Kernel.toast(ctx, "未读取到所选文件");
            } else if (callPreviewImages(menuObj, elements)) {
                Kernel.log("[图文混发] 已暂存 " + elements.size()
                        + " 张到输入框（标签形态），待发文字未动");
                Kernel.toast(ctx, "图片已放入输入框，点发送键与文字一起发出");
            } else {
                // The original flow's own last resort: staging
                // failed on both channels, send the images directly.
                Kernel.log("[图文混发] 暂存失败 → 图片改走直接发送（原流程兜底）");
                ArrayList<Boolean> flags = new ArrayList<Boolean>();
                for (int i = 0; i < builtFiles.size(); i++) flags.add(Boolean.FALSE);
                sendEach(ctx, builtFiles, flags, chatType, peerUid);
            }
        }
        if (!videoFiles.isEmpty()) {
            ArrayList<Boolean> flags = new ArrayList<Boolean>();
            for (int i = 0; i < videoFiles.size(); i++) flags.add(Boolean.TRUE);
            sendEach(ctx, videoFiles, flags, chatType, peerUid);
        }
    }

    /**
     * Invokes MediaPickerHook.previewImages(menuObj, elements) on
     * the main thread (it mutates the input EditText; the original
     * flow also called it from a main-thread runnable) and waits
     * for its verdict. False on any failure or timeout.
     */
    private static boolean callPreviewImages(final Object menuObj,
                                             final ArrayList<Object> elements) {
        final CountDownLatch latch = new CountDownLatch(1);
        final boolean[] result = new boolean[1];
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override public void run() {
                try {
                    Class<?> mph = Class.forName(
                            "com.tencent.qqlitepro.hook.MediaPickerHook", false,
                            PicPreview.class.getClassLoader());
                    Method m = null;
                    for (Method mm : mph.getDeclaredMethods()) {
                        if (mm.getName().equals("previewImages")
                                && mm.getParameterTypes().length == 2) {
                            m = mm;
                            break;
                        }
                    }
                    if (m == null) {
                        Kernel.log("[图文混发] previewImages 方法未找到");
                        return;
                    }
                    m.setAccessible(true);
                    Object r = m.invoke(null, menuObj, elements);
                    result[0] = Boolean.TRUE.equals(r);
                } catch (Throwable t) {
                    Kernel.log("[图文混发] previewImages 调用失败: " + t);
                } finally {
                    latch.countDown();
                }
            }
        });
        try {
            if (!latch.await(10, TimeUnit.SECONDS)) {
                Kernel.log("[图文混发] previewImages 主线程调用超时");
                return false;
            }
        } catch (InterruptedException e) {
            return false;
        }
        return result[0];
    }

    // ---------- file plumbing (mirrors MediaPickerHook) ----------

    private static List<Uri> pickedUris(Intent intent) {
        ArrayList<Uri> out = new ArrayList<Uri>();
        ClipData cd = intent.getClipData();
        if (cd != null) {
            for (int i = 0; i < cd.getItemCount(); i++) {
                Uri u = cd.getItemAt(i).getUri();
                if (u != null) out.add(u);
            }
        }
        if (out.isEmpty() && intent.getData() != null) out.add(intent.getData());
        return out;
    }

    private static File copyToPrivate(Context context, Uri uri) {
        InputStream in = null;
        FileOutputStream out = null;
        try {
            in = "file".equals(uri.getScheme())
                    ? new FileInputStream(new File(uri.getPath()))
                    : context.getContentResolver().openInputStream(uri);
            if (in == null) return null;
            File dir = new File(context.getFilesDir(), "media_pick");
            if (!dir.exists() && !dir.mkdirs()) return null;
            File target = new File(dir, "preview_" + System.currentTimeMillis()
                    + "_" + Math.abs(uri.hashCode()) + "." + guessExtension(context, uri));
            out = new FileOutputStream(target);
            byte[] buf = new byte[8192];
            int r;
            while ((r = in.read(buf)) > 0) out.write(buf, 0, r);
            out.flush();
            return target;
        } catch (Throwable t) {
            Kernel.log("[图片预览] copyToPrivate failed: " + t);
            return null;
        } finally {
            try { if (in != null) in.close(); } catch (Throwable ignored) {}
            try { if (out != null) out.close(); } catch (Throwable ignored) {}
        }
    }

    private static boolean isVideo(Context context, Uri uri, File file) {
        try {
            String type = context.getContentResolver().getType(uri);
            if (type != null && type.length() > 0) return type.startsWith("video/");
        } catch (Throwable ignored) {}
        String n = file.getName().toLowerCase();
        return n.endsWith(".mp4") || n.endsWith(".3gp") || n.endsWith(".webm")
                || n.endsWith(".mkv") || n.endsWith(".mov") || n.endsWith(".avi");
    }

    private static String guessExtension(Context context, Uri uri) {
        try {
            String type = context.getContentResolver().getType(uri);
            if (type != null) {
                int slash = type.indexOf('/');
                if (slash > 0 && slash < type.length() - 1) {
                    String sub = type.substring(slash + 1).toLowerCase();
                    int semi = sub.indexOf(';');
                    if (semi > 0) sub = sub.substring(0, semi);
                    if (sub.length() > 0 && sub.matches("[a-z0-9]{1,5}")) {
                        return "jpeg".equals(sub) ? "jpg" : sub;
                    }
                }
            }
        } catch (Throwable ignored) {}
        try {
            String seg = uri.getLastPathSegment();
            if (seg != null) {
                int dot = seg.lastIndexOf('.');
                if (dot > 0 && dot < seg.length() - 1) {
                    String ext = seg.substring(dot + 1).toLowerCase();
                    if (ext.matches("[a-z0-9]{1,5}")) return ext;
                }
            }
        } catch (Throwable ignored) {}
        return "jpg";
    }

    /** Sampled decode so a multi-MB photo never OOMs the watch. */
    private static Bitmap decodeSampled(File f, int maxDim) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(f.getAbsolutePath(), bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            int sample = 1;
            int w = bounds.outWidth, h = bounds.outHeight;
            while (w / sample > maxDim || h / sample > maxDim) sample *= 2;
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inSampleSize = sample;
            o.inPreferredConfig = Bitmap.Config.RGB_565;
            return BitmapFactory.decodeFile(f.getAbsolutePath(), o);
        } catch (Throwable t) {
            Kernel.log("[图片预览] decode failed: " + t);
            return null;
        }
    }

    // ---------- reflection helpers ----------

    /**
     * Resolve a usable Activity for the preview dialog, trying in
     * order: (1) the menu object's own getContext(), (2) the module
     * picker's own resultHost(menuObj) — the object the module itself
     * uses to launch the system picker, (3) the foreground activity
     * tracked by the onResume hook, (4) ActivityThread reflection.
     * Returns null when every channel fails; the caller then leaves
     * the original flow alone instead of eating the pick.
     */
    private static Activity resolveActivity(Object menuObj) {
        if (menuObj != null) {
            try {
                // Declared-method walk (uifix round): the public
                // getMethod() search missed a non-public
                // getContext() on the menu object; the author's
                // own invoke() helper searches declared methods
                // up the hierarchy, so mirror that here.
                Method m = findDeclaredNoArg(menuObj.getClass(), "getContext");
                if (m != null) {
                    Object v = m.invoke(menuObj);
                    Activity a = unwrapActivity(v);
                    if (a != null) return a;
                }
            } catch (Throwable ignored) {}
            if (menuObj instanceof View) {
                Activity a = unwrapActivity(((View) menuObj).getContext());
                if (a != null) return a;
            }
            try {
                Class<?> mph = Class.forName(
                        "com.tencent.qqlitepro.hook.MediaPickerHook", false,
                        PicPreview.class.getClassLoader());
                Method rh = null;
                for (Method mm : mph.getDeclaredMethods()) {
                    if (mm.getName().equals("resultHost")
                            && mm.getParameterTypes().length == 1) {
                        rh = mm;
                        break;
                    }
                }
                if (rh != null) {
                    rh.setAccessible(true);
                    Object host = rh.invoke(null, menuObj);
                    Activity a = activityFromHost(host);
                    if (a != null) return a;
                }
            } catch (Throwable t) {
                Kernel.log("[图片预览] resultHost 通道失败: " + t);
            }
        }
        WeakReference<Activity> ref = topActivityRef;
        if (ref != null) {
            Activity a = ref.get();
            if (a != null && !a.isFinishing()) return a;
        }
        Context c = topActivity();
        if (c instanceof Activity && !((Activity) c).isFinishing()) {
            return (Activity) c;
        }
        return null;
    }

    /** Unwrap a Context(Wrapper) chain down to its Activity, if any. */
    private static Activity unwrapActivity(Object ctx) {
        Object cur = ctx;
        while (cur instanceof ContextWrapper) {
            if (cur instanceof Activity) {
                Activity a = (Activity) cur;
                return a.isFinishing() ? null : a;
            }
            cur = ((ContextWrapper) cur).getBaseContext();
        }
        return null;
    }

    /** resultHost may hand back an Activity, a Fragment or a View. */
    private static Activity activityFromHost(Object host) {
        if (host == null) return null;
        if (host instanceof Activity) {
            Activity a = (Activity) host;
            return a.isFinishing() ? null : a;
        }
        if (host instanceof View) return unwrapActivity(((View) host).getContext());
        try {
            Method g = host.getClass().getMethod("getActivity");
            Object v = g.invoke(host);
            if (v instanceof Activity && !((Activity) v).isFinishing()) {
                return (Activity) v;
            }
        } catch (Throwable ignored) {}
        try {
            Method g = host.getClass().getMethod("getContext");
            Object v = g.invoke(host);
            return unwrapActivity(v);
        } catch (Throwable ignored) {}
        return null;
    }

    private static Context topActivity() {
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Object thread = at.getMethod("currentActivityThread").invoke(null);
            Field f = at.getDeclaredField("mActivities");
            f.setAccessible(true);
            java.util.Map<?, ?> map = (java.util.Map<?, ?>) f.get(thread);
            if (map != null) {
                for (Object rec : map.values()) {
                    Field pf = rec.getClass().getDeclaredField("paused");
                    pf.setAccessible(true);
                    if (!pf.getBoolean(rec)) {
                        Field af = rec.getClass().getDeclaredField("activity");
                        af.setAccessible(true);
                        Object a = af.get(rec);
                        if (a instanceof Activity) return (Context) a;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    /** @return {chatType, peerUid} from the host's CurrentContactKt, or null. */
    private static String[] readCurrentContact() {
        try {
            Class<?> kt = HostCl.c("momoi.mod.qqpro.hook.action.CurrentContactKt");
            for (Method m : kt.getDeclaredMethods()) {
                if (m.getName().equals("getCurrentContact")
                        && m.getParameterTypes().length == 0) {
                    m.setAccessible(true);
                    Object contact = m.invoke(null);
                    if (contact == null) return null;
                    int ct = Refl.getInt(contact, "chatType", 0);
                    String uid = Refl.getString(contact, "peerUid");
                    if (ct > 0 && uid != null && uid.length() > 0) {
                        return new String[]{String.valueOf(ct), uid};
                    }
                    return null;
                }
            }
        } catch (Throwable t) {
            Kernel.log("[图片预览] readCurrentContact failed: " + t);
        }
        return null;
    }

    /** Finds a no-arg method by name, walking superclasses with
     *  getDeclaredMethod (the author's own invoke() search
     *  order). Returns it already made accessible, or null. */
    private static Method findDeclaredNoArg(Class<?> cls, String name) {
        Class<?> c = cls;
        int hops = 0;
        while (c != null && hops++ < 8) {
            try {
                Method m = c.getDeclaredMethod(name);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException e) {
                c = c.getSuperclass();
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    /**
     * The author's 「切换媒体选择器」 state (Config key
     * "system_media_picker"), read reflectively from the
     * author's own Config class. TRUE/FALSE when readable,
     * null when the state cannot be determined. Used by the
     * install-time chain-state line and by the basic-settings
     * toggle hint — never written by us.
     */
    public static Boolean authorPickerEnabled(Context ctx) {
        try {
            if (ctx == null) return null;
            Class<?> cfg = Class.forName("com.tencent.qqlitepro.util.Config",
                    false, PicPreview.class.getClassLoader());
            Method m = cfg.getMethod("systemMediaPickerEnabled", Context.class);
            Object v = m.invoke(null, ctx);
            return v instanceof Boolean ? (Boolean) v : null;
        } catch (Throwable t) {
            return null;
        }
    }

    /** Whether the author's MediaPickerHook.patch() has run
     *  (its own isInstalled()). Null when unreadable. */
    private static Boolean pickerPatched() {
        try {
            Class<?> mph = Class.forName(
                    "com.tencent.qqlitepro.hook.MediaPickerHook", false,
                    PicPreview.class.getClassLoader());
            Object v = mph.getMethod("isInstalled").invoke(null);
            return v instanceof Boolean ? (Boolean) v : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static int getStaticInt(Class<?> cls, String name, int def) {
        try {
            Field f = cls.getDeclaredField(name);
            f.setAccessible(true);
            return f.getInt(null);
        } catch (Throwable t) {
            return def;
        }
    }

    private static String getStaticString(Class<?> cls, String name, String def) {
        try {
            Field f = cls.getDeclaredField(name);
            f.setAccessible(true);
            Object v = f.get(null);
            return v == null ? def : String.valueOf(v);
        } catch (Throwable t) {
            return def;
        }
    }

    private static void setStaticBool(Class<?> cls, String name, boolean v) {
        try {
            Field f = cls.getDeclaredField(name);
            f.setAccessible(true);
            f.setBoolean(null, v);
        } catch (Throwable ignored) {}
    }
}
