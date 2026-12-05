package com.tencent.qqlitepro.qqmax;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Dark rounded-card confirmation dialog in the host settings style,
 * companion to DarkInput. Used for destructive group operations
 * (dismiss / quit / batch actions).
 */
public final class DarkConfirm {
    private DarkConfirm() {}

    public interface OnConfirm {
        void onConfirm();
    }

    public static void show(final Context ctx, String title, String message,
                            String confirmText, boolean danger, final OnConfirm onConfirm) {
        try {
            final Dialog dialog = new Dialog(ctx);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

            LinearLayout card = new LinearLayout(ctx);
            card.setOrientation(LinearLayout.VERTICAL);
            int pad = DarkInput.dp(ctx, 20);
            card.setPadding(pad, pad, pad, DarkInput.dp(ctx, 14));
            card.setBackground(DarkInput.rounded(DarkInput.CARD, DarkInput.dp(ctx, 24)));

            TextView t = new TextView(ctx);
            t.setText(title);
            t.setTextColor(M3x.TEXT);
            t.setTextSize(18);
            t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            card.addView(t);

            if (message != null && message.length() > 0) {
                TextView m = new TextView(ctx);
                m.setText(message);
                m.setTextColor(DarkInput.GRAY);
                m.setTextSize(15);
                m.setLineSpacing(0, 1.3f);
                LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                mLp.topMargin = DarkInput.dp(ctx, 10);
                if (message.length() > 200) {
                    // xi2.7.12: long messages (e.g. the file-detail text)
                    // previously overflowed the 412x502 watch screen —
                    // the window grew past the display, pushing the
                    // tail of the text AND the buttons off-screen, so
                    // appended sections were invisible (lan's 2.7.11
                    // fake-media block never appeared). Cap the message
                    // area and make it scroll; buttons stay reachable.
                    android.widget.ScrollView sv = new android.widget.ScrollView(ctx);
                    sv.addView(m);
                    int maxH = (int) (ctx.getResources().getDisplayMetrics().heightPixels * 0.52f);
                    LinearLayout.LayoutParams svLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, maxH);
                    svLp.topMargin = DarkInput.dp(ctx, 10);
                    card.addView(sv, svLp);
                } else {
                    card.addView(m, mLp);
                }
            }

            LinearLayout buttons = new LinearLayout(ctx);
            buttons.setOrientation(LinearLayout.HORIZONTAL);
            buttons.setGravity(android.view.Gravity.END);
            TextView cancel = btn(ctx, "取消", DarkInput.GRAY);
            cancel.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { dialog.dismiss(); }
            });
            TextView ok = btn(ctx, confirmText,
                    danger ? M3x.ERROR : DarkInput.BLUE);
            ok.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    dialog.dismiss();
                    if (onConfirm != null) onConfirm.onConfirm();
                }
            });
            buttons.addView(cancel);
            buttons.addView(ok);
            LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bLp.topMargin = DarkInput.dp(ctx, 10);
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
            Kernel.log("DarkConfirm failed: " + t);
        }
    }

    /** Single-button info dialog (batch result summary etc.). */
    public static void showInfo(final Context ctx, String title, String message) {
        show(ctx, title, message, "知道了", false, null);
    }

    private static TextView btn(Context ctx, String text, int color) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(17);
        int hp = DarkInput.dp(ctx, 16);
        tv.setPadding(hp, DarkInput.dp(ctx, 10), hp, DarkInput.dp(ctx, 10));
        tv.setClickable(true);
        if (color == DarkInput.BLUE || color == M3x.ERROR) {
            // M3Button FILLED / ERROR: coloured bg, white text.
            tv.setTextColor(Color.WHITE);
            tv.setBackground(DarkInput.rounded(color, DarkInput.dp(ctx, 16)));
            tv.setMinWidth(DarkInput.dp(ctx, 58));
            tv.setGravity(android.view.Gravity.CENTER);
        } else {
            tv.setTextColor(color);
        }
        return tv;
    }
}
