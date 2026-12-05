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

    public static void show(final Context ctx, String title, String hint, String initial,
                            boolean multi, boolean numeric, final OnOk onOk) {
        try {
            final Dialog dialog = new Dialog(ctx);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

            LinearLayout card = new LinearLayout(ctx);
            card.setOrientation(LinearLayout.VERTICAL);
            int pad = dp(ctx, 20);
            card.setPadding(pad, pad, pad, dp(ctx, 14));
            card.setBackground(rounded(CARD, dp(ctx, 24)));

            TextView t = new TextView(ctx);
            t.setText(title);
            t.setTextColor(M3x.TEXT);
            t.setTextSize(18);
            t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            card.addView(t);

            final EditText et = new EditText(ctx);
            et.setText(initial == null ? "" : initial);
            if (hint != null) et.setHint(hint);
            et.setHintTextColor(GRAY);
            et.setTextColor(Color.WHITE);
            et.setTextSize(16);
            et.setBackground(rounded(FIELD, dp(ctx, 16)));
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
                    fixedHeight ? dp(ctx, 200) : ViewGroup.LayoutParams.WRAP_CONTENT);
            etLp.topMargin = dp(ctx, 14);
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
        tv.setTextSize(17);
        int hp = dp(ctx, 16);
        tv.setPadding(hp, dp(ctx, 10), hp, dp(ctx, 10));
        tv.setClickable(true);
        if (color == BLUE) {
            // M3Button FILLED: primary bg, white text, radius 16.
            tv.setTextColor(Color.WHITE);
            tv.setBackground(rounded(M3x.PRIMARY, dp(ctx, 16)));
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
