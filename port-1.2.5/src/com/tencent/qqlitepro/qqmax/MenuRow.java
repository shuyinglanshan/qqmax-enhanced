package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.reflect.Method;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

/**
 * Shared long-press menu row injector (M2.6-sync).
 *
 * EmojiReact proved the mount: after-hook momoi's
 * LongPressMenu.build(fragment, ..., record, ...) and append a
 * row to the menu's rows container (the ScrollView's first
 * child), retrying on a delayed schedule because the native rows
 * arrive asynchronously. RepeatSend and LocalFavs both need the
 * exact same mount, so it lives here once: each feature registers
 * a label + handler; every registration hooks build() separately
 * (Xposed allows several hooks on one method) and dedupes by its
 * own label text.
 */
public final class MenuRow {
    private MenuRow() {}

    public interface OnPick {
        /** Runs synchronously on the main thread inside the click,
         *  BEFORE the menu is dismissed (see tryInject). */
        void onPick(Context ctx, Object record);
    }

    private static final long[] RETRY_DELAYS = {60, 180, 360, 600, 1000, 1600};

    public static void install(ClassLoader cl, final String tag,
                               final String label, final String glyph,
                               final OnPick handler) {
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
                Kernel.log("[" + tag + "] LongPressMenu.build not found");
                return;
            }
            XposedBridge.hookMethod(target, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        onMenuBuilt(param, tag, label, glyph, handler);
                    } catch (Throwable t) {
                        Kernel.log("[" + tag + "] menu hook failed: " + t);
                    }
                }
            });
            Kernel.log("[" + tag + "] hooked LongPressMenu.build");
        } catch (Throwable t) {
            Kernel.log("[" + tag + "] install failed: " + t);
        }
    }

    private static void onMenuBuilt(XC_MethodHook.MethodHookParam param,
                                    final String tag, final String label,
                                    final String glyph, final OnPick handler) {
        if (param.args == null || param.args.length < 3) return;
        Object result = param.getResult();
        if (!(result instanceof View)) return;
        final View menuView = (View) result;
        final Object record = param.args[2];
        if (record == null) return;
        final Object fragment = param.args[0];
        if (tryInject(menuView, tag, label, glyph, handler, record, fragment)) {
            return;
        }
        for (final long delay : RETRY_DELAYS) {
            menuView.postDelayed(new Runnable() {
                @Override public void run() {
                    try {
                        if (!menuView.isAttachedToWindow()) return;
                        tryInject(menuView, tag, label, glyph, handler,
                                record, fragment);
                    } catch (Throwable ignored) {}
                }
            }, delay);
        }
    }

    private static boolean tryInject(final View menuView, final String tag,
                                     final String label, final String glyph,
                                     final OnPick handler, final Object record,
                                     final Object fragment) {
        ViewGroup container = findRowsContainer(menuView);
        if (container == null) return false;
        if (findText(menuView, label) != null) return true;
        final Context ctx = menuView.getContext();
        if (ctx == null) return false;
        LinearLayout row = buildRow(ctx, label, glyph);
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                // Trio round — the "click does nothing" fix. The old
                // code dismissed the menu FIRST and then v.post()ed
                // the handler: once dismiss() detaches the menu
                // view, a posted runnable is stranded in the view's
                // RunQueue and may never execute (no toast, no
                // dialog, no log — a perfectly silent dead click).
                // The host's own rows do the opposite: momoi's
                // rowFor runs the action synchronously and only
                // then dismisses. Mirror that order, and make any
                // handler failure VISIBLE (log + toast), never
                // silently swallowed.
                Kernel.log("[长按菜单] 点击「" + label + "」 tag=" + tag);
                Context c = v.getContext();
                if (c == null) c = ctx;
                try {
                    handler.onPick(c, record);
                } catch (Throwable t) {
                    Kernel.log("[长按菜单] 「" + label + "」处理异常: " + t);
                    Kernel.toast(c, "操作失败：" + t.getMessage());
                }
                dismissMenu(fragment, tag);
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
        Kernel.log("[" + tag + "] row injected");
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

    /** Row visuals mirror the module's own injected menu rows. */
    private static LinearLayout buildRow(Context ctx, String label,
                                         String glyph) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(ctx, 18), dp(ctx, 12), dp(ctx, 18), dp(ctx, 12));
        row.setClickable(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(-2145115100);
        bg.setCornerRadius(dp(ctx, 14));
        row.setBackground(new RippleDrawable(
                ColorStateList.valueOf(872415231), bg, bg));
        TextView g = new TextView(ctx);
        g.setText(glyph);
        g.setTextSize(17);
        row.addView(g, new LinearLayout.LayoutParams(dp(ctx, 22), dp(ctx, 22)));
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(15);
        tv.setIncludeFontPadding(false);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        tp.leftMargin = dp(ctx, 12);
        row.addView(tv, tp);
        return row;
    }

    private static void dismissMenu(Object fragment, String tag) {
        if (fragment == null) return;
        try {
            Method m = fragment.getClass().getMethod("dismiss");
            m.setAccessible(true);
            m.invoke(fragment);
        } catch (Throwable t) {
            Kernel.log("[" + tag + "] dismiss menu failed: " + t);
        }
    }

    private static int dp(Context ctx, float f) {
        return (int) (f * ctx.getResources().getDisplayMetrics().density + 0.5f);
    }
}
