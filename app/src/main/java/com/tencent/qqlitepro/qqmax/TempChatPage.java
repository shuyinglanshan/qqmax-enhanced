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

    public static void show(final Context ctx) {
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
            @Override public void onClick(View v) { dialog.dismiss(); }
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
        int unread = e[3] instanceof Integer ? ((Integer) e[3]).intValue() : 0;
        long time = e[4] instanceof Long ? ((Long) e[4]).longValue() : 0L;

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
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openChat(ctx, uid, dialog);
            }
        });
        return row;
    }

    /** 进入宿主聊天界面 */
    private static void openChat(Context ctx, String uid, Dialog dialog) {
        try {
            /*
             * 直接用 peerUid 导航。
             *
             * 旧实现先取 uin 再调 openChatByUin，但临时会话的 uin 常为 0，
             * openChatByUin 在 uin<=0 时直接返回 false，
             * 表现为「点了卡片没反应」。peerUid 才是这类会话的可靠标识。
             */
            boolean ok = com.tencent.qqlitepro.http.QqKernel
                    .openChatByUid(ctx, uid, null, 0);
            if (ok) {
                dialog.dismiss();
            } else {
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
