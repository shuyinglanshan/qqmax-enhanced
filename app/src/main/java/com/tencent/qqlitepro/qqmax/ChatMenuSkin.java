package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.reflect.Method;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

/**
 * Chat-page M3 restyle, B1 item (chatstyle round): M2.6's
 * restyled message long-press menu.
 *
 * What the full-chain audit found (research/chat-ui-m26.md):
 * the chat page's M3 look in M2.6 — titlebar black-to-clear
 * gradient, bubble colours #242424 / #277AF7 at 10dp radius,
 * reply blocks, inline input bar — is momoi's OWN layer and
 * already ships in this host (M2.5 line) with identical values;
 * there is nothing to port for those surfaces, and re-hooking
 * the bubble path would only stack per-cell work on the host's
 * hottest render loop. The one M2.6 chat visual the host does
 * NOT have is the long-press menu restyle
 * (momoi.hook.style.LongPressMenu, M2.6 form):
 *   container: surfaceContainer #242424, corner radius 22dp,
 *              1dp outline stroke #404040, clipToOutline,
 *              vertical scrollbar off;
 *   rows:      flat (no per-row card background, no margins),
 *              M3 ripple + 0.96 press feedback, padding 18/12dp,
 *              icon 22dp with 16dp icon-to-text spacing,
 *              text 15sp BOLD, onSurface for normal items,
 *              error #F12522 for destructive items.
 * The host HAS LongPressMenu.build(...) (M2.5 form), so the
 * module after-hooks it and restyles the returned view tree
 * once per menu opening — a menu-open-frequency operation,
 * never on a cell/render path. Switch: chat_menu_skin
 * (default on, module basic-settings); three restyle failures
 * disable it for the process.
 */
public final class ChatMenuSkin {
    private ChatMenuSkin() {}

    public static final String KEY = "chat_menu_skin";
    private static final int OUTLINE = 0xFF404040;

    private static boolean installed;
    private static int failures;
    private static boolean loggedOnce;

    public static boolean enabled() {
        return Cfg.getBool(KEY, true);
    }

    public static synchronized void install(ClassLoader cl) {
        if (installed) return;
        installed = true;
        try {
            Class<?> cls = HostCl.c("momoi.mod.qqpro.hook.style.LongPressMenu");
            Method build = null;
            for (Method m : cls.getDeclaredMethods()) {
                if (!m.getName().equals("build")) continue;
                if (!View.class.isAssignableFrom(m.getReturnType())) continue;
                if (build == null
                        || m.getParameterTypes().length
                                > build.getParameterTypes().length) {
                    build = m;
                }
            }
            if (build == null) {
                installed = false;
                Kernel.log("[聊天界面] LongPressMenu.build 未找到，菜单改版未装");
                return;
            }
            build.setAccessible(true);
            XposedBridge.hookMethod(build, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    try {
                        if (!enabled() || failures >= 3) return;
                        Object r = p.getResult();
                        if (r instanceof View) restyle((View) r);
                    } catch (Throwable t) {
                        failures++;
                        Kernel.log("[聊天界面] 菜单改制异常(" + failures + "): " + t);
                    }
                }
            });
            Kernel.log("[聊天界面] 长按菜单改版 hook 已装 (LongPressMenu.build)");
        } catch (Throwable t) {
            installed = false;
            Kernel.log("[聊天界面] 菜单改版装载失败: " + t);
        }
    }

    private static void restyle(View root) {
        Context ctx = root.getContext();
        if (root instanceof ViewGroup) {
            GradientDrawable card = new GradientDrawable();
            card.setColor(M3x.CARD);
            card.setCornerRadius(M3x.dp(ctx, 22));
            card.setStroke(Math.max(1, M3x.dp(ctx, 1)), OUTLINE);
            root.setBackground(card);
            ((ViewGroup) root).setClipToOutline(true);
        }
        ScrollView sv = findScroll(root, 0);
        if (sv != null) sv.setVerticalScrollBarEnabled(false);
        ViewGroup rows = findRowsParent(root, 0);
        if (rows != null) {
            for (int i = 0; i < rows.getChildCount(); i++) {
                restyleRow(rows.getChildAt(i));
            }
            /*
             * 「增强模块设置」快捷入口已改到**左滑手势**
             * （见 SwipeSettingsOverlay），不再放进长按菜单，
             * 避免同一功能出现两个入口。
             */
        }
        if (!loggedOnce) {
            loggedOnce = true;
            Kernel.log("[聊天界面] 长按菜单已按 M2.6 改版改制"
                    + "（22dp 圆角 + 描边 + 扁平行 + 粗体）");
        }
    }

    private static void restyleRow(View row) {
        Context ctx = row.getContext();
        ViewGroup.LayoutParams lp = row.getLayoutParams();
        if (lp instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams mlp =
                    (ViewGroup.MarginLayoutParams) lp;
            mlp.setMargins(0, 0, 0, 0);
            row.setLayoutParams(mlp);
        }
        row.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3x.RIPPLE), null, null));
        row.setPadding(M3x.dp(ctx, 18), M3x.dp(ctx, 12),
                M3x.dp(ctx, 18), M3x.dp(ctx, 12));
        M3x.pressFeedback(row, 0.96f);
        if (!(row instanceof ViewGroup)) {
            if (row instanceof TextView) styleText((TextView) row);
            return;
        }
        ViewGroup vg = (ViewGroup) row;
        boolean hasIcon = false;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            if (child instanceof ImageView) {
                hasIcon = true;
                ViewGroup.LayoutParams ilp = child.getLayoutParams();
                if (ilp != null) {
                    ilp.width = M3x.dp(ctx, 22);
                    ilp.height = M3x.dp(ctx, 22);
                    child.setLayoutParams(ilp);
                }
            } else if (child instanceof TextView) {
                TextView tv = (TextView) child;
                styleText(tv);
                if (hasIcon) {
                    ViewGroup.LayoutParams tlp = tv.getLayoutParams();
                    if (tlp instanceof ViewGroup.MarginLayoutParams) {
                        ViewGroup.MarginLayoutParams mlp =
                                (ViewGroup.MarginLayoutParams) tlp;
                        mlp.setMarginStart(M3x.dp(ctx, 16));
                        tv.setLayoutParams(mlp);
                    }
                }
            }
        }
    }

    /** 15sp bold; destructive items (already reddish in the
     *  host's own colouring) go to the M3 error colour, the rest
     *  to onSurface. */
    private static void styleText(TextView tv) {
        tv.setTextSize(15);
        tv.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        int c = tv.getCurrentTextColor();
        boolean reddish = Color.red(c) > 150
                && Color.red(c) - Color.green(c) > 40
                && Color.red(c) - Color.blue(c) > 40;
        tv.setTextColor(reddish ? M3x.ERROR : M3x.TEXT);
    }

    private static ScrollView findScroll(View v, int depth) {
        if (v == null || depth > 4) return null;
        if (v instanceof ScrollView) return (ScrollView) v;
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                ScrollView r = findScroll(vg.getChildAt(i), depth + 1);
                if (r != null) return r;
            }
        }
        return null;
    }

    /** The rows' parent: the ScrollView's content when present,
     *  else the deepest vertical group holding at least two
     *  row-like children. */
    private static ViewGroup findRowsParent(View v, int depth) {        ScrollView sv = findScroll(v, 0);
        if (sv != null && sv.getChildCount() > 0
                && sv.getChildAt(0) instanceof ViewGroup) {
            return (ViewGroup) sv.getChildAt(0);
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            if (vg.getChildCount() >= 2) return vg;
            for (int i = 0; i < vg.getChildCount(); i++) {
                ViewGroup r = findRowsParent(vg.getChildAt(i), depth + 1);
                if (r != null) return r;
            }
        }
        return null;
    }
}
