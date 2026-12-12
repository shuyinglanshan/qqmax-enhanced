package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * 消息气泡入口页（需求：气泡界面支持调整气泡大小和文字大小）。
 *
 * 原来点「消息气泡」直接进气泡商店（BubbleStorePage），
 * 那里只有「选主题 / 下载 / 恢复默认」，没有尺寸相关的调节。
 *
 * 这个页面把气泡相关的两件事分开：
 *   ① 气泡商店   —— 换皮肤（主题包）
 *   ② 气泡尺寸   —— 调宽度 / 文字大小 / 内边距
 *
 * 用户点「消息气泡」先到这里，再选具体要做什么。
 */
public final class BubbleHub {

    private BubbleHub() {
    }

    public static void show(final Context ctx) {
        final android.app.Dialog dialog = new android.app.Dialog(ctx);
        dialog.requestWindowFeature(1);

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(StdUi.BG);

        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(StdUi.dp(ctx, 16), StdUi.dp(ctx, 12),
                StdUi.dp(ctx, 10), StdUi.dp(ctx, 8));
        TextView title = new TextView(ctx);
        title.setText("消息气泡");
        title.setTextColor(StdUi.TITLE);
        title.setTextSize(16f);
        bar.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView close = new TextView(ctx);
        close.setText("关闭");
        close.setTextColor(StdUi.ACCENT);
        close.setTextSize(12f);
        close.setGravity(Gravity.CENTER);
        close.setPadding(StdUi.dp(ctx, 8), StdUi.dp(ctx, 4),
                StdUi.dp(ctx, 8), StdUi.dp(ctx, 4));
        close.setClickable(true);
        close.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        bar.addView(close);
        root.addView(bar);

        /*
         * 内容放到 ScrollView 里：手表屏高度只有 ~468px，
         * 而这里有三行尺寸摘要 + 三个功能入口 + 两个说明块，
         * 直接 addView 到 root 会超出屏幕且无法滚动
         * （实测「气泡尺寸」入口被截在屏幕外点不到）。
         */
        android.widget.ScrollView sv = new android.widget.ScrollView(ctx);
        sv.setFillViewport(true);
        LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(StdUi.dp(ctx, 16), 0, StdUi.dp(ctx, 16), StdUi.dp(ctx, 16));
        sv.addView(body, new LinearLayout.LayoutParams(-1, -2));
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

        /* 当前尺寸摘要 */
        body.addView(StdUi.section(ctx, "当前尺寸"));
        body.addView(kv(ctx, "气泡宽度", com.tencent.qqlitepro.qqmax
                .BubbleTuning.widthPct() + "%"));
        int sp = com.tencent.qqlitepro.qqmax.BubbleTuning.textSp();
        body.addView(kv(ctx, "文字大小", sp == 0 ? "跟随宿主" : (sp + "sp")));
        int pad = com.tencent.qqlitepro.qqmax.BubbleTuning.padDp();
        body.addView(kv(ctx, "内边距", pad == 0 ? "自适应" : (pad + "dp")));

        /* 入口 */
        body.addView(StdUi.section(ctx, "功能"));
        body.addView(entry(ctx, "气泡商店", "浏览 / 下载 / 应用主题包", "🎨",
                new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        try {
                            com.tencent.qqlitepro.bubble.BubbleStorePage.show(ctx);
                        } catch (Throwable t) {
                            Kernel.toast(ctx, "打开气泡商店失败：" + t.getMessage());
                        }
                    }
                }));
        body.addView(entry(ctx, "气泡尺寸", "调整宽度 / 文字大小 / 内边距", "📐",
                new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        com.tencent.qqlitepro.qqmax.BubbleTuning.show(ctx);
                    }
                }));
        body.addView(entry(ctx, "恢复默认尺寸", "宽度 100% / 字号跟随宿主 / 自适应内边距", "↺",
                new Runnable() {
                    @Override public void run() {
                        com.tencent.qqlitepro.qqmax.BubbleTuning.save(100, 0, 0);
                        Kernel.toast(ctx, "已恢复默认尺寸");
                        dialog.dismiss();
                    }
                }));

        dialog.setContentView(BackNav.wrap(ctx, root, new Runnable() {
            @Override public void run() { dialog.dismiss(); }
        }));
        if (dialog.getWindow() != null) {
            android.view.WindowManager.LayoutParams a = dialog.getWindow().getAttributes();
            a.width = ViewGroup.LayoutParams.MATCH_PARENT;
            a.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            dialog.getWindow().setAttributes(a);
            dialog.getWindow().setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(StdUi.BG));
        }
        dialog.show();
    }

    private static View kv(Context ctx, String k, String v) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, StdUi.dp(ctx, 4), 0, StdUi.dp(ctx, 4));
        TextView kt = new TextView(ctx);
        kt.setText(k);
        kt.setTextColor(StdUi.HINT);
        kt.setTextSize(12f);
        row.addView(kt, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView vt = new TextView(ctx);
        vt.setText(v);
        vt.setTextColor(StdUi.ACCENT);
        vt.setTextSize(12f);
        row.addView(vt);
        return row;
    }

    private static View entry(Context ctx, String title, String sub, String glyph,
                              final Runnable onClick) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(StdUi.CARD);
        bg.setCornerRadius(StdUi.dp(ctx, 10));
        row.setBackground(bg);
        row.setPadding(StdUi.dp(ctx, 10), StdUi.dp(ctx, 9),
                StdUi.dp(ctx, 10), StdUi.dp(ctx, 9));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = StdUi.dp(ctx, 6);
        row.setLayoutParams(lp);

        TextView g = new TextView(ctx);
        g.setText(glyph);
        g.setTextSize(15f);
        g.setGravity(Gravity.CENTER);
        row.addView(g, new LinearLayout.LayoutParams(StdUi.dp(ctx, 26), -2));

        LinearLayout mid = new LinearLayout(ctx);
        mid.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, -2, 1f);
        mlp.leftMargin = StdUi.dp(ctx, 6);
        row.addView(mid, mlp);

        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextColor(StdUi.TITLE);
        t.setTextSize(13f);
        mid.addView(t);

        TextView s = new TextView(ctx);
        s.setText(sub);
        s.setTextColor(StdUi.HINT);
        s.setTextSize(10f);
        s.setLineSpacing(0, 1.15f);
        mid.addView(s);

        TextView arrow = new TextView(ctx);
        arrow.setText("›");
        arrow.setTextColor(StdUi.HINT);
        arrow.setTextSize(16f);
        row.addView(arrow);

        row.setClickable(true);
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onClick.run(); }
        });
        return row;
    }
}
