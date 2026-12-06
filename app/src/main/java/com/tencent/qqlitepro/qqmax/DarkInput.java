package com.tencent.qqlitepro.qqmax;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Dark rounded-card input dialog in the host settings style (lan's
 * screenshots 3/4), replacing the light system AlertDialog whose white
 * background clashed with the dark UI (his screenshots 1/2).
 */
public final class DarkInput {
    private DarkInput() {}

    public interface OnOk {
        void onOk(String text);
    }

    // miuiX round: M2.6 M3 tokens (see M3x) — dialog card
    // #242424 radius 24dp, field raised #434343 radius 16dp,
    // primary #277AF7, secondary text #80FFFFFF.
    static final int CARD = M3x.CARD;
    static final int FIELD = M3x.CARD_HIGH;
    static final int BLUE = M3x.PRIMARY;
    static final int GRAY = M3x.SUB;

    public static GradientDrawable rounded(int color, int radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radiusPx);
        return d;
    }

    /**
     * 多行输入框的高度：按屏幕高度动态算，保证「取消/保存」按钮始终可见。
     *
     * 修复「发布群公告界面没有按钮只有输入框」：
     * 原实现写死 200dp。表盘只有 468px（约 180dp @2.6x），
     * 200dp 的输入框 + 20dp*2 卡片内边距 + 16sp 标题 + 按钮，
     * 总高远超一屏，按钮被挤出屏幕外 —— 用户只看到输入框。
     *
     * 现在按「屏幕高度 - 其它元素占用」计算，并留 20dp 余量。
     */
    private static int calcMultiEditHeight(Context ctx) {
        try {
            int screenH = ctx.getResources().getDisplayMetrics().heightPixels;
            int cardPad = dp(ctx, 20) * 2;      /* 卡片上下内边距 */
            int title = dp(ctx, 22);            /* 标题行 */
            int btn = dp(ctx, 40);              /* 按钮行 + 外边距 */
            int margin = dp(ctx, 12);           /* 输入框上边距 */
            int spare = dp(ctx, 20);            /* 安全余量 */
            int h = screenH - cardPad - title - btn - margin - spare;
            /* 下限保证可用，上限不超 200dp */
            int min = dp(ctx, 72);
            int max = dp(ctx, 200);
            if (h < min) h = min;
            if (h > max) h = max;
            return h;
        } catch (Throwable t) {
            return dp(ctx, 90);
        }
    }

    public static void show(final Context ctx, String title, String hint, String initial,
                            boolean multi, boolean numeric, final OnOk onOk) {
        try {
            final Dialog dialog = new Dialog(ctx);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

            LinearLayout card = new LinearLayout(ctx);
            card.setOrientation(LinearLayout.VERTICAL);
            int pad = dp(ctx, 20);
            card.setPadding(pad, pad, pad, dp(ctx, 14));
            card.setBackground(rounded(CARD, dp(ctx, 14)));

            TextView t = new TextView(ctx);
            t.setText(title);
            t.setTextColor(M3x.TEXT);
            t.setTextSize(16);
            t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            card.addView(t);

            final EditText et = new EditText(ctx);
            et.setText(initial == null ? "" : initial);
            if (hint != null) et.setHint(hint);
            et.setHintTextColor(GRAY);
            et.setTextColor(Color.WHITE);
            et.setTextSize(14);
            et.setBackground(rounded(FIELD, dp(ctx, 10)));
            int ep = dp(ctx, 12);
            et.setPadding(ep, ep, ep, ep);
            boolean fixedHeight = false;
            if (numeric) {
                et.setInputType(InputType.TYPE_CLASS_NUMBER);
                et.setSingleLine(true);
            } else if (multi) {
                et.setSingleLine(false);
                et.setMinLines(4);
                // Fixed height + internal scroll: a long paste (e.g. a full
                // cookie) must not push the Save button off the screen.
                et.setGravity(android.view.Gravity.TOP);
                et.setVerticalScrollBarEnabled(true);
                fixedHeight = true;
            } else {
                et.setSingleLine(true);
            }
            LinearLayout.LayoutParams etLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    fixedHeight ? calcMultiEditHeight(ctx) : ViewGroup.LayoutParams.WRAP_CONTENT);
            etLp.topMargin = dp(ctx, 12);
            card.addView(et, etLp);

            LinearLayout buttons = new LinearLayout(ctx);
            buttons.setOrientation(LinearLayout.HORIZONTAL);
            buttons.setGravity(android.view.Gravity.END);
            TextView cancel = button(ctx, "取消", GRAY);
            cancel.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { dialog.dismiss(); }
            });
            TextView ok = button(ctx, "保存", BLUE);
            ok.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    dialog.dismiss();
                    if (onOk != null) onOk.onOk(et.getText().toString());
                }
            });
            buttons.addView(cancel);
            buttons.addView(ok);
            LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bLp.topMargin = dp(ctx, 10);
            card.addView(buttons, bLp);

            dialog.setContentView(card);
            Window w = dialog.getWindow();
            if (w != null) {
                w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(
                        Color.TRANSPARENT));
                w.setLayout((int) (ctx.getResources().getDisplayMetrics().widthPixels * 0.92),
                        ViewGroup.LayoutParams.WRAP_CONTENT);
            }
            dialog.show();
        } catch (Throwable t) {
            Kernel.log("DarkInput failed: " + t);
        }
    }

    private static TextView button(Context ctx, String text, int color) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(13);
        int hp = dp(ctx, 16);
        tv.setPadding(hp, dp(ctx, 10), hp, dp(ctx, 10));
        tv.setClickable(true);
        if (color == BLUE) {
            // M3Button FILLED: primary bg, white text, radius 16.
            tv.setTextColor(Color.WHITE);
            tv.setBackground(rounded(M3x.PRIMARY, dp(ctx, 9)));
            tv.setMinWidth(dp(ctx, 58));
            tv.setGravity(android.view.Gravity.CENTER);
        } else {
            tv.setTextColor(color);
        }
        return tv;
    }

    static int dp(Context ctx, int v) {
        return (int) (v * ctx.getResources().getDisplayMetrics().density + 0.5f);
    }
}
