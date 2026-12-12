package com.tencent.qqlitepro.qqmax;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 临时会话列表（自建界面）。
 *
 * 模块维护着一份「临时会话」登记表（QqKernel.sTempChatKnown）：
 * 陌生人第一次发消息时会记录 uid / 昵称 / 预览 / 未读 / 时间。
 * 宿主自己不会把这类会话稳定地放进列表，所以这里提供一个
 * 独立页面把它们全部列出来，点卡片直接进宿主聊天界面。
 *
 * 数据来源：QqKernel.tempChatSnapshot()
 *   Object[]{ peerUid(String), nick(String), preview(String),
 *             unread(Integer), msgTime(Long) }
 *
 * 版面沿用原版设置页规格（标题 16sp / 副标题 12sp / 20dp 边距）。
 */
public final class TempChatPage {

    private TempChatPage() {
    }

    /*
     * ===== 从聊天页返回时回到本页（需求）=====
     *
     * 现象：在临时会话列表里点一张卡片 → 进入宿主聊天界面 →
     * 按返回键 / 右滑返回 → 落到了宿主的「个人设置」页，
     * 而不是回到刚才的临时会话列表。
     *
     * 原因：聊天页是宿主 MainActivity 里的 AIO Fragment，
     * 而本页是挂在 SettingsActivity 上的 Dialog。
     * 早在点卡片时 Dialog 就被 dismiss 了，
     * 所以聊天页 popBackStack 之后，栈里剩下的是设置页。
     *
     * 解决办法（最小侵入）：
     *   1) 点卡片时记下「用户是从临时会话列表进来的」（sPendingReturn=true）
     *   2) EntryHooks 里 hook WatchAIOFragment.onPause，
     *      发现该标记为真就说明正在离开聊天页
     *   3) 延迟一小会儿（等宿主把 AIO 彻底移除）后重新 show() 本页
     *   4) 标记用完即清，避免从别的入口进聊天也触发
     *
     * 用 WeakReference 存 Context：设置页可能已被销毁，
     * 强引用会泄漏，弱引用拿不到时退回 Application Context 也能弹。
     */
    /** 是否处于「从临时会话进入聊天」的返回流程中 */
    private static volatile boolean sPendingReturn = false;
    /** 记录发起跳转时的 Context，用于返回时重开本页 */
    private static volatile java.lang.ref.WeakReference<Context> sHostCtx = null;
    /** 防止 onPause 被连续调用导致重开多次 */
    private static volatile boolean sReturning = false;

    /** EntryHooks 在 AIO onPause 时调用：若需要则重开本页 */
    public static void onLeaveChatPage() {
        if (!sPendingReturn || sReturning) {
            return;
        }
        /*
         * onPause 也会在「应用切到后台 / 息屏 / 来电」时触发，
         * 那些场景不该弹临时会话列表。
         * 用 Activity 是否还在前台来区分：
         *   isHostForeground() 用的是宿主自己的进程重要级判断，
         *   切后台时会返回 false。
         */
        try {
            if (!com.tencent.qqlitepro.hook.SettingsInjector
                    .isHostForegroundPublic()) {
                Kernel.log("[临时会话] 应用已切后台，跳过返回重开");
                return;
            }
        } catch (Throwable ignored) {
        }
        sReturning = true;
        sPendingReturn = false;
        Context ctx = null;
        java.lang.ref.WeakReference<Context> ref = sHostCtx;
        if (ref != null) {
            ctx = ref.get();
        }
        if (ctx == null) {
            ctx = com.tencent.qqlitepro.util.Ctx.get();
        }
        if (ctx == null) {
            sReturning = false;
            Kernel.log("[临时会话] 返回重开失败：拿不到 Context");
            return;
        }
        final Context use = ctx;
        /*
         * 延迟重开：onPause 发生时宿主的 popBackStack 还没走完，
         * 立刻 show 会被紧接着的页面切换盖住。
         * 350ms 是实测能稳定压过动画的值。
         */
        new android.os.Handler(android.os.Looper.getMainLooper())
                .postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            Kernel.log("[临时会话] 从聊天页返回，重新打开临时会话列表");
                            show(use);
                        } catch (Throwable t) {
                            Kernel.log("[临时会话] 返回重开异常: " + t);
                        } finally {
                            sReturning = false;
                        }
                    }
                }, 350L);
    }

    /** 用户主动关闭本页（或从设置页离开）时清掉待返回标记 */
    public static void cancelPendingReturn() {
        sPendingReturn = false;
    }

    public static void show(final Context ctx) {
        try {
            sHostCtx = new java.lang.ref.WeakReference<Context>(ctx);
        } catch (Throwable ignored) {
        }
        final Dialog dialog = new Dialog(ctx);
        dialog.requestWindowFeature(1);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(StdUi.BG);

        /* 标题栏 */
        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(StdUi.dp(ctx, 20), StdUi.dp(ctx, 14),
                StdUi.dp(ctx, 12), StdUi.dp(ctx, 10));
        TextView title = new TextView(ctx);
        title.setText("临时会话");
        title.setTextColor(StdUi.TITLE);
        title.setTextSize(16f);
        bar.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView close = new TextView(ctx);
        close.setText("关闭");
        close.setTextColor(StdUi.ACCENT);
        close.setTextSize(13f);
        close.setGravity(Gravity.CENTER);
        close.setPadding(StdUi.dp(ctx, 10), StdUi.dp(ctx, 6),
                StdUi.dp(ctx, 10), StdUi.dp(ctx, 6));
        close.setClickable(true);
        close.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                /* 用户主动关闭：清掉待返回标记，避免误触发重开 */
                cancelPendingReturn();
                dialog.dismiss();
            }
        });
        bar.addView(close);
        root.addView(bar);

        ScrollView sv = new ScrollView(ctx);
        sv.setFillViewport(true);
        final LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(StdUi.dp(ctx, 20), 0, StdUi.dp(ctx, 20), StdUi.dp(ctx, 12));
        sv.addView(body, new LinearLayout.LayoutParams(-1, -2));
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

        dialog.setContentView(root);
        if (dialog.getWindow() != null) {
            WindowManager.LayoutParams a = dialog.getWindow().getAttributes();
            a.width = ViewGroup.LayoutParams.MATCH_PARENT;
            a.height = ViewGroup.LayoutParams.MATCH_PARENT;
            dialog.getWindow().setAttributes(a);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(StdUi.BG));
        }
        dialog.show();

        render(ctx, body, dialog);
    }

    private static void render(final Context ctx, LinearLayout body, final Dialog dialog) {
        body.removeAllViews();
        List<Object[]> snap;
        try {
            snap = com.tencent.qqlitepro.http.QqKernel.tempChatSnapshot();
        } catch (Throwable t) {
            body.addView(hint(ctx, "读取临时会话失败：" + t));
            return;
        }
        if (snap == null || snap.isEmpty()) {
            body.addView(hint(ctx, "暂无临时会话\n\n当陌生人给你发消息时，会自动出现在这里"));
            return;
        }
        body.addView(hint(ctx, "共 " + snap.size() + " 个临时会话"));
        for (Object[] e : snap) {
            if (e == null || e.length < 5) continue;
            body.addView(card(ctx, e, dialog));
        }
    }

    private static View card(final Context ctx, final Object[] e, final Dialog dialog) {
        final String uid = String.valueOf(e[0]);
        String nick = e[1] == null ? "" : String.valueOf(e[1]);
        String preview = e[2] == null ? "" : String.valueOf(e[2]);
        /*
         * ===== 快照结构（务必与 QqKernel.tempChatSnapshot 的 out.add 顺序一致）=====
         *
         *   [0] uid      String
         *   [1] nick     String
         *   [2] preview  String
         *   [3] unread   Integer
         *   [4] time     Long
         *   [5] uin      Long      ← 宿主 AIO 用它查头像/昵称
         *   [6] chatType Integer
         *
         * 上一版这里把 [5]/[6] 读反了（[5] 当 chatType、[6] 当 uin），
         * 于是日志里出现 "chatType=90"、"chatType=100" 这种异常值，
         * 而 uin 永远是 0 —— 直接导致「聊天界面不显示头像、真实昵称」。
         *
         * 下面用类型判断而不是固定下标，这样两种顺序都能正确读出，
         * 老版本残留的快照也不会崩。
         */
        int unread = e[3] instanceof Integer ? ((Integer) e[3]).intValue() : 0;
        long time = e[4] instanceof Long ? ((Long) e[4]).longValue() : 0L;

        /* 按类型取值，不依赖位置，避免再次错位 */
        long tmpUin = 0L;
        int tmpChatType = 1;
        for (int i = 5; i < e.length; i++) {
            Object o = e[i];
            if (o instanceof Long) {
                if (tmpUin == 0L) tmpUin = ((Long) o).longValue();
            } else if (o instanceof Integer) {
                int val = ((Integer) o).intValue();
                /*
                 * chatType 合法范围很小（0~20 左右），
                 * 而 uin 一定远大于它；用这个区分同类型混淆的情况。
                 */
                if (val >= 0 && val <= 100 && tmpChatType == 1) {
                    tmpChatType = val;
                }
            }
        }
        final long uin = tmpUin;
        final int chatType = tmpChatType;

        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(StdUi.CARD);
        bg.setCornerRadius(StdUi.dp(ctx, 12));
        row.setBackground(bg);
        row.setPadding(StdUi.dp(ctx, 10), StdUi.dp(ctx, 10),
                StdUi.dp(ctx, 10), StdUi.dp(ctx, 10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = StdUi.dp(ctx, 6);
        row.setLayoutParams(lp);

        /* 头像占位：用昵称首字，避免依赖网络 */
        TextView avatar = new TextView(ctx);
        avatar.setText(firstChar(nick.isEmpty() ? uid : nick));
        avatar.setTextColor(StdUi.TITLE);
        avatar.setTextSize(16f);
        avatar.setGravity(Gravity.CENTER);
        GradientDrawable abg = new GradientDrawable();
        abg.setColor(colorOf(uid));
        abg.setShape(GradientDrawable.OVAL);
        avatar.setBackground(abg);
        row.addView(avatar, new LinearLayout.LayoutParams(
                StdUi.dp(ctx, 40), StdUi.dp(ctx, 40)));

        LinearLayout mid = new LinearLayout(ctx);
        mid.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, -2, 1f);
        mlp.leftMargin = StdUi.dp(ctx, 8);
        row.addView(mid, mlp);

        TextView name = new TextView(ctx);
        name.setText(nick.isEmpty() ? uid : nick);
        name.setTextColor(StdUi.TITLE);
        name.setTextSize(14f);
        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        mid.addView(name);

        TextView sub = new TextView(ctx);
        String t = time > 0 ? new SimpleDateFormat("MM-dd HH:mm", Locale.CHINA)
                .format(new Date(time)) : "";
        sub.setText(preview.isEmpty() ? (t.isEmpty() ? "（无预览）" : t)
                : (t.isEmpty() ? preview : preview + "  ·  " + t));
        sub.setTextColor(StdUi.HINT);
        sub.setTextSize(11f);
        sub.setSingleLine(true);
        sub.setEllipsize(android.text.TextUtils.TruncateAt.END);
        mid.addView(sub);

        /* 未读角标 */
        if (unread > 0) {
            TextView badge = new TextView(ctx);
            badge.setText(unread > 99 ? "99+" : String.valueOf(unread));
            badge.setTextColor(0xFFFFFFFF);
            badge.setTextSize(11f);
            badge.setGravity(Gravity.CENTER);
            GradientDrawable bbg = new GradientDrawable();
            bbg.setColor(0xFFFF5A5F);
            bbg.setCornerRadius(StdUi.dp(ctx, 9));
            badge.setBackground(bbg);
            badge.setPadding(StdUi.dp(ctx, 5), 0, StdUi.dp(ctx, 5), 0);
            row.addView(badge, new LinearLayout.LayoutParams(-2, StdUi.dp(ctx, 18)));
        }

        row.setClickable(true);
        /*
         * 传昵称进去（原来是 openChat(ctx, uid, chatType, dialog)，只给 uid）。
         *
         * 后果：openChatByUid 里 showNick 退化成 peerUid，
         * 于是宿主聊天页顶部显示的是 u_xCM3IYic_zshKa-kBc0Z9Q 这种串，
         * 而不是真实昵称 —— 这就是「聊天界面不显示真实昵称」的直接原因。
         */
        final String nickForChat = nick;
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openChat(ctx, uid, nickForChat, chatType, uin, dialog);
            }
        });
        return row;
    }

    /** 进入宿主聊天界面 */
    private static void openChat(Context ctx, String uid, String nick,
                                 int chatType, long uin, Dialog dialog) {
        try {
            /*
             * 用 peerUid + chatType + **真实昵称** 导航。
             *
             * 两次教训：
             *   1) chatType 固定传 0 → 宿主定位不到会话，点了没反应
             *   2) nick 传 null → showNick 退化成 uid，
             *      聊天页顶部显示 u_xxx 而不是昵称
             *
             * chatType 来自登记表的 [4]，nick 来自 [1]。
             */
            int useType = chatType > 0 ? chatType : 1;
            String useNick = (nick == null || nick.trim().isEmpty())
                    ? null : nick.trim();
            /*
             * 先置「返回时重开本页」标记再跳转：
             * 跳转是异步的（startActivity），
             * 若等 ok==true 再置，onPause 可能已经先到。
             */
            sPendingReturn = true;
            sReturning = false;
            boolean ok = com.tencent.qqlitepro.http.QqKernel
                    .openChatByUid(ctx, uid, useNick, useType, uin);
            Kernel.log("[临时会话] 点击 uid=" + uid + " nick=" + useNick
                    + " uin=" + uin + " chatType=" + useType
                    + " -> " + (ok ? "已发起跳转" : "失败"));
            if (ok) {
                dialog.dismiss();
            } else {
                sPendingReturn = false;
                Kernel.toast(ctx, "无法打开该会话（可能已被清理）");
            }
        } catch (Throwable t) {
            Kernel.log("[临时会话] 打开会话失败: " + t);
            Kernel.toast(ctx, "打开会话失败");
        }
    }

    private static String firstChar(String s) {
        if (s == null || s.isEmpty()) return "?";
        return s.substring(0, 1);
    }

    /** 由 uid 稳定地取一个头像底色 */
    private static int colorOf(String uid) {
        int[] palette = {0xFF3B7CFF, 0xFF4CAF50, 0xFFFF9800,
                0xFF9C27B0, 0xFF00BCD4, 0xFFE91E63};
        int h = uid == null ? 0 : uid.hashCode();
        return palette[Math.abs(h) % palette.length];
    }

    private static TextView hint(Context ctx, String s) {
        TextView t = new TextView(ctx);
        t.setText(s);
        t.setTextColor(StdUi.HINT);
        t.setTextSize(12f);
        t.setLineSpacing(StdUi.dp(ctx, 2), 1f);
        t.setPadding(0, StdUi.dp(ctx, 8), 0, StdUi.dp(ctx, 4));
        return t;
    }
}
