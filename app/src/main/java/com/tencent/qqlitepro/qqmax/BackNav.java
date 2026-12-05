package com.tencent.qqlitepro.qqmax;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import java.util.WeakHashMap;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

/**
 * Back navigation insurance for the module's own pages (backnav
 * round, lan's request).
 *
 * On some devices the system edge-swipe (left-edge back gesture)
 * does nothing inside the module's pages, stranding the user.
 * Every module-owned page therefore gets TWO extra ways back,
 * both funnelled through this one class:
 *
 *  1. A right-swipe gesture: a horizontal swipe from left to
 *     right across the content area (displacement beyond 25% of
 *     the screen width, horizontally dominant) performs the
 *     page's back action. Implemented once, as the observing
 *     SwipeLayout wrapper for the module's Dialog pages and as
 *     an Activity.dispatchTouchEvent hook for the settings-shell
 *     pages (which live inside the host SettingsActivity and are
 *     rendered by the author's SettingsInjector into a ViewGroup
 *     we do not own).
 *  2. A visible button in the page's title area: a left-pointing
 *     chevron labelled "back" on EVERY page (uifix round: lan
 *     asked for the close cross / "exit" wording to be removed
 *     module-wide — the top-level pages keep the exact same
 *     action, the host activity's onBackPressed(), only the
 *     glyph and label changed). The button calls the exact same
 *     back action as the gesture - for shell pages that is the
 *     host activity's onBackPressed(), i.e. the system back
 *     path itself, so it works even when the gesture system
 *     does not.
 *
 * Yield rules (a gesture that starts on an interactive
 * horizontal control is never treated as back): the deepest
 * view under the DOWN point - and every ancestor up to the
 * observed root - is checked; the gesture yields when any of
 * them is a SeekBar, can scroll horizontally, or is a
 * ViewPager. Vertical scrolling never triggers (horizontal
 * dominance is required) and the chat page's left-swipe reply
 * is a different direction on a host page this class never
 * observes.
 *
 * Everything is failure-isolated: a page whose gesture attach
 * throws keeps its button, and a page whose button attach
 * throws still opens exactly as before.
 */
public final class BackNav {
    private BackNav() {}

    /** Icon blue for the back/close glyph (lan-specified). */
    public static final int GLYPH_COLOR = 0xFF7AA5F8;
    /** Tag marking a view as a BackNav top bar (M3x.skinSettingsList
     *  keeps tagged children outside the M3 cards, like a header). */
    static final String BAR_TAG = "qqmax125_backbar";
    /** Tag marking the settings-shell page root (renderMenu /
     *  buildFang group) while the shell gesture hook is armed.
     *  Package-visible (fbtype round): HeaderGuard needs the
     *  marker value to recognise stale shell groups on the live
     *  page's ancestor chain. As a compile-time constant it is
     *  inlined at use sites, so HeaderGuard carries no runtime
     *  dependency on this class. */
    static final String SHELL_TAG = "qqmax125_backnav_shell";

    // ------------------------------------------------------------ tracker

    /** One gesture stream's state. Shared by SwipeLayout and
     *  the shell Activity hook so both surfaces behave alike. */
    static final class Tracker {
        float downX;
        float downY;
        boolean tracking;
        boolean yielded;
        boolean consuming;

        void onDown(float x, float y, boolean yield) {
            downX = x;
            downY = y;
            tracking = true;
            yielded = yield;
            consuming = false;
        }

        /** Returns true exactly once: the MOVE that crosses the
         *  back threshold. */
        boolean onMove(float x, float y, Context ctx) {
            if (!tracking || yielded || consuming) return false;
            float dx = x - downX;
            float dy = y - downY;
            int width = ctx.getResources().getDisplayMetrics().widthPixels;
            int thresh = Math.max(width / 4, dp(ctx, 60));
            if (dx > thresh && Math.abs(dx) > 2f * Math.abs(dy)) {
                consuming = true;
                tracking = false;
                return true;
            }
            return false;
        }

        void onEnd() {
            tracking = false;
            consuming = false;
        }
    }

    static int dp(Context ctx, float f) {
        return (int) (f * ctx.getResources().getDisplayMetrics().density + 0.5f);
    }

    // ------------------------------------------------------------ yield hit-test

    /**
     * True when a touch starting at (x, y) inside root lands on
     * something the right-swipe must yield to: a SeekBar, a
     * horizontally scrollable view, or a ViewPager (checked on
     * the deepest hit view and every ancestor up to root).
     */
    public static boolean isYieldPoint(View root, float x, float y) {
        try {
            View v = deepestHit(root, x, y);
            while (v != null) {
                if (v instanceof SeekBar) return true;
                String cn = v.getClass().getName();
                if (cn.contains("ViewPager")) return true;
                try {
                    if (v.canScrollHorizontally(-1)
                            || v.canScrollHorizontally(1)) return true;
                } catch (Throwable ignored) {}
                if (v == root) break;
                android.view.ViewParent p = v.getParent();
                v = p instanceof View ? (View) p : null;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static View deepestHit(View v, float x, float y) {
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                View c = vg.getChildAt(i);
                if (c.getVisibility() != View.VISIBLE) continue;
                float cx = x + vg.getScrollX() - c.getLeft();
                float cy = y + vg.getScrollY() - c.getTop();
                if (cx >= 0 && cy >= 0
                        && cx < c.getWidth() && cy < c.getHeight()) {
                    return deepestHit(c, cx, cy);
                }
            }
        }
        return v;
    }

    // ------------------------------------------------------------ dialog wrapper

    /**
     * FrameLayout that observes every touch stream passing
     * through it (children are never starved: observation happens
     * in dispatchTouchEvent and events flow on untouched until
     * the back threshold is crossed; at that point the children
     * receive a synthetic CANCEL and the rest of the stream is
     * consumed here).
     */
    public static final class SwipeLayout extends FrameLayout {
        private final Tracker tracker = new Tracker();
        private final Runnable back;

        public SwipeLayout(Context ctx, Runnable back) {
            super(ctx);
            this.back = back;
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent ev) {
            try {
                int act = ev.getActionMasked();
                if (act == MotionEvent.ACTION_DOWN) {
                    tracker.onDown(ev.getX(), ev.getY(),
                            isYieldPoint(this, ev.getX(), ev.getY()));
                } else if (act == MotionEvent.ACTION_MOVE) {
                    if (tracker.onMove(ev.getX(), ev.getY(), getContext())) {
                        // Settle the children's pressed state, then
                        // run the back action; the rest of this
                        // stream is consumed below.
                        try {
                            MotionEvent cancel = MotionEvent.obtain(ev);
                            cancel.setAction(MotionEvent.ACTION_CANCEL);
                            super.dispatchTouchEvent(cancel);
                            cancel.recycle();
                        } catch (Throwable ignored) {}
                        if (back != null) back.run();
                        return true;
                    }
                    if (tracker.consuming) return true;
                } else if (act == MotionEvent.ACTION_UP
                        || act == MotionEvent.ACTION_CANCEL) {
                    boolean was = tracker.consuming;
                    tracker.onEnd();
                    if (was) return true;
                }
            } catch (Throwable ignored) {}
            return super.dispatchTouchEvent(ev);
        }
    }

    /** Wraps a Dialog page's content view with the right-swipe
     *  back gesture. On any failure returns the content itself,
     *  so the page opens exactly as before. */
    public static View wrap(Context ctx, View content, Runnable back) {
        try {
            SwipeLayout layout = new SwipeLayout(ctx, back);
            layout.addView(content, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            return layout;
        } catch (Throwable t) {
            Kernel.log("[BackNav] wrap failed (page opens as-is): " + t);
            return content;
        }
    }

    // ------------------------------------------------------------ buttons / bars

    /** The back glyph button: 48dp square touch target, glyph
     *  in the icon blue, M3 press feedback. Always the back
     *  chevron (U+2039) — the {@code close} parameter is kept
     *  for call-site compatibility but no longer changes the
     *  glyph (uifix round: no more close crosses anywhere). */
    public static TextView glyphButton(Context ctx, boolean close,
                                       View.OnClickListener click) {
        TextView b = new TextView(ctx);
        b.setText("‹");
        b.setTextColor(GLYPH_COLOR);
        b.setTextSize(20);
        b.setGravity(android.view.Gravity.CENTER);
        b.setIncludeFontPadding(false);
        /* 32dp 触控区（原 48dp 在手表上过大），与 1.2.4 的返回行一致 */
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                dp(ctx, 32), dp(ctx, 32));
        b.setLayoutParams(lp);
        b.setClickable(true);
        if (click != null) b.setOnClickListener(click);
        /*
         * 按维护要求：新功能页不要额外的按压反馈，
         * 与 1.2.4 原有页面保持一致（原有行没有 Ripple/震动）。
         */
        return b;
    }

    /**
     * Centered-title bar for the module's Dialog pages: glyph
     * button on the left, the page title centered (M3x page
     * title spec, 20sp), a 48dp spacer on the right to keep the
     * title optically centered.
     */
    /**
     * 统一页面标题栏（**无返回按钮**，按维护要求）。
     *
     * ===== 变更说明 =====
     *
     * 原实现分两代：
     *   1) 初版：M3x 的「标题 20sp + 48dp 箭头按钮」，在 160dp 宽的手表屏上
     *      明显偏大，一行几乎占满宽度；
     *   2) 上一轮：标题降到 14sp、按钮缩到 32dp —— 但仍然**带一个返回箭头**。
     *
     * 现在按需求：
     *   - 去掉返回箭头按钮（返回统一走系统返回键 / 右滑手势，
     *     由 BackNav.wrap(...) 里的 SwipeLayout 与宿主 onBackPressed 处理）；
     *   - 标题字号对齐原版设置界面（SettingsInjector.navRow）的 16sp；
     *   - 右侧保留一个「关闭」文字按钮（仅当 close=true），
     *     与主菜单右上角「通知」按钮同一位置、同一字号量级。
     *
     * @param close  true 时右对齐显示「关闭」，点击触发 back
     * @param back   关闭动作；为 null 时点「关闭」只 dismiss 当前窗口
     */
    public static View titleBar(Context ctx, String title, boolean close,
                                final Runnable back) {
        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(android.view.Gravity.CENTER_VERTICAL);
        bar.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        bar.setPadding(dp(ctx, 20), dp(ctx, 14), dp(ctx, 12), dp(ctx, 10));

        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextColor(0xFFF2F3F5);
        t.setTextSize(16);
        t.setMaxLines(1);
        t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        bar.addView(t, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (close) {
            TextView c = new TextView(ctx);
            c.setText("关闭");
            c.setTextColor(GLYPH_COLOR);
            c.setTextSize(13);
            c.setGravity(android.view.Gravity.CENTER);
            c.setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 10), dp(ctx, 6));
            c.setClickable(true);
            c.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (back != null) {
                        back.run();
                        return;
                    }
                    /*
                     * 没给回调时，退回到「关掉自己所在的窗口」：
                     * Context 与 Dialog 没有继承关系，不能直接强转，
                     * 改为从 View 的 WindowToken 找 WindowManager 无意义，
                     * 这里用最简单可靠的方式 —— 移除整棵视图树的根内容。
                     */
                    try {
                        View root = v.getRootView();
                        if (root instanceof ViewGroup) {
                            ((ViewGroup) root).removeAllViews();
                        }
                    } catch (Throwable ignored) {
                    }
                }
            });
            bar.addView(c);
        } else {
            /* 保持标题左对齐、右侧留白与有按钮时等高，避免页面跳动 */
            View spacer = new View(ctx);
            spacer.setLayoutParams(new LinearLayout.LayoutParams(
                    dp(ctx, 4), dp(ctx, 4)));
            bar.addView(spacer);
        }
        return bar;
    }

    /**
     * 设置外壳页（模块主菜单 / 基础设置）顶部的「‹ 返回」条。
     *
     * ===== 已按需求删除（返回按钮移除）=====
     *
     * 原实现：46dp 高的整条可点区域，左边 26sp 的「‹」+ 15sp 的「返回」，
     * 点击调用 pressBack(ctx)。它出现在模块主菜单和基础设置页最上方，
     * 与宿主自身的标题栏叠在一起，占掉近 1/6 屏高。
     *
     * 现在：返回统一交给
     *   - 系统返回键（宿主的 onBackPressed 会被模块 interceptBack 接管）
     *   - 右滑手势（BackNav.wrap 里的 SwipeLayout）
     * 本方法保留为空实现，仅为不破坏既有调用点（HomeRows / BasicRows）。
     * 返回 null 表示"没有渲染任何东西"，调用方用 addView 前需判空。
     */
    public static View topBar(final Context ctx, boolean home) {
        return null;
    }

    /** True when a BackNav top bar is already inside the group. */
    public static boolean hasBar(View root) {
        if (root == null) return false;
        if (BAR_TAG.equals(root.getTag())) return true;
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (hasBar(vg.getChildAt(i))) return true;
            }
        }
        return false;
    }

    // ------------------------------------------------- idempotence / self-heal

    /** Groups the shell-page injectors (HomeRows / BasicRows)
     *  have already injected into. The marker lives in this map,
     *  NOT on the view itself: the group's single tag slot is
     *  taken by SHELL_TAG (arm), and a subtree-only scan can miss
     *  a bar that ended up at a wrapper level - the two failure
     *  modes behind the stacked home-page header/bar bug (the
     *  shell re-renders into a group nested inside the previous
     *  page tree, so each re-entry wrapped one more
     *  header + exit-bar pair around the live page). */
    private static final WeakHashMap<View, Boolean> INJECTED =
            new WeakHashMap<View, Boolean>();

    public static void markInjected(View group) {
        try {
            if (group != null) INJECTED.put(group, Boolean.TRUE);
        } catch (Throwable ignored) {}
    }

    public static boolean isInjected(View group) {
        try {
            return group != null && INJECTED.containsKey(group);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Self-healing prune for the stacked shell header/bar bug.
     * Walks from the live page group up through its ancestors;
     * at every level, any child subtree that is NOT on the path
     * down to the live group but still contains a BackNav top
     * bar is a stale fragment of an earlier render (a top bar
     * only ever exists inside a shell page we injected into) and
     * is removed whole - stale header, stale bar and stale rows
     * go together. The live path child is never touched, and
     * host UI contains no BAR_TAG, so nothing foreign can match.
     * Returns how many stale fragments were removed.
     */
    public static int pruneStaleShell(ViewGroup group) {
        int removed = 0;
        try {
            if (group == null) return 0;
            View childOnPath = group;
            ViewParent p = group.getParent();
            int hops = 0;
            while (p instanceof ViewGroup && hops++ < 12) {
                ViewGroup parent = (ViewGroup) p;
                for (int i = parent.getChildCount() - 1; i >= 0; i--) {
                    View child = parent.getChildAt(i);
                    if (child == childOnPath) continue;
                    if (hasBar(child)) {
                        parent.removeViewAt(i);
                        removed++;
                    }
                }
                childOnPath = parent;
                p = parent.getParent();
            }
            if (removed > 0) {
                Kernel.log("[BackNav] pruned " + removed
                        + " stale shell fragment(s)");
            }
        } catch (Throwable t) {
            Kernel.log("[BackNav] prune failed: " + t);
        }
        return removed;
    }

    /** Keeps the first (topmost) BackNav top bar in the subtree
     *  and removes any later duplicates. Belt-and-braces on top
     *  of the hasBar insertion guard, run after every shell-page
     *  injection and re-skin. */
    public static int dedupeBars(ViewGroup group) {
        int removed = 0;
        try {
            if (group == null) return 0;
            java.util.ArrayList<View> bars =
                    new java.util.ArrayList<View>();
            collectBars(group, bars);
            for (int i = 1; i < bars.size(); i++) {
                ViewParent p = bars.get(i).getParent();
                if (p instanceof ViewGroup) {
                    ((ViewGroup) p).removeView(bars.get(i));
                    removed++;
                }
            }
            if (removed > 0) {
                Kernel.log("[BackNav] removed " + removed
                        + " duplicate bar(s)");
            }
        } catch (Throwable t) {
            Kernel.log("[BackNav] dedupe failed: " + t);
        }
        return removed;
    }

    private static void collectBars(View v, java.util.List<View> out) {
        if (v == null) return;
        if (BAR_TAG.equals(v.getTag())) {
            out.add(v);
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectBars(vg.getChildAt(i), out);
            }
        }
    }

    /** The shell pages' back action: the host activity's own
     *  onBackPressed() (the author's shell hooks it to navigate
     *  between its pages and to leave settings from the home
     *  page). Falls back to finish() when the call itself fails. */
    public static void pressBack(Context ctx) {
        Activity a = activityOf(ctx);
        if (a == null) return;
        try {
            a.onBackPressed();
            return;
        } catch (Throwable t) {
            Kernel.log("[BackNav] onBackPressed failed: " + t);
        }
        try { a.finish(); } catch (Throwable ignored) {}
    }

    public static Activity activityOf(Context ctx) {
        Context c = ctx;
        int hops = 0;
        while (c != null && hops++ < 12) {
            if (c instanceof Activity) return (Activity) c;
            if (c instanceof ContextWrapper) {
                c = ((ContextWrapper) c).getBaseContext();
            } else {
                break;
            }
        }
        return null;
    }

    // ------------------------------------------------------------ shell gesture hook

    private static final WeakHashMap<Activity, Tracker> TRACKERS =
            new WeakHashMap<Activity, Tracker>();
    private static boolean installed;

    /**
     * Arms the shell gesture for one rendered shell page: tags
     * the page root (the dispatch hook only fires while the tag
     * is present in the activity's decor tree) and registers the
     * hosting activity. Cheap and idempotent; called from the
     * HomeRows / BasicRows render hooks on every render.
     */
    public static void arm(Context ctx, ViewGroup group) {
        try {
            if (group != null) group.setTag(SHELL_TAG);
            Activity a = activityOf(ctx);
            if (a != null && !TRACKERS.containsKey(a)) {
                TRACKERS.put(a, new Tracker());
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Hooks Activity.dispatchTouchEvent once. The hook is a
     * pure observer for every activity except one that arm()
     * registered AND whose decor still contains a tagged shell
     * page; there, a right-swipe performs onBackPressed() and
     * the rest of that stream is consumed. Dialog windows are
     * separate windows and never reach this hook - the Dialog
     * pages carry their own SwipeLayout instead.
     */
    public static synchronized void install() {
        if (installed) return;
        installed = true;
        try {
            java.lang.reflect.Method dispatch = Activity.class
                    .getDeclaredMethod("dispatchTouchEvent", MotionEvent.class);
            XposedBridge.hookMethod(dispatch,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            try {
                                if (!(param.thisObject instanceof Activity)) return;
                                Activity a = (Activity) param.thisObject;
                                Tracker t = TRACKERS.get(a);
                                if (t == null) return;
                                if (param.args == null || param.args.length == 0
                                        || !(param.args[0] instanceof MotionEvent)) {
                                    return;
                                }
                                MotionEvent ev = (MotionEvent) param.args[0];
                                int act = ev.getActionMasked();
                                if (act == MotionEvent.ACTION_DOWN) {
                                    View decor = null;
                                    try {
                                        if (a.getWindow() != null) {
                                            decor = a.getWindow().getDecorView();
                                        }
                                    } catch (Throwable ignored) {}
                                    if (decor == null
                                            || !findTag(decor, SHELL_TAG, 0)) {
                                        // Shell page no longer on
                                        // screen: disarm for good.
                                        TRACKERS.remove(a);
                                        return;
                                    }
                                    t.onDown(ev.getX(), ev.getY(),
                                            isYieldPoint(decor,
                                                    ev.getX(), ev.getY()));
                                } else if (act == MotionEvent.ACTION_MOVE) {
                                    if (t.onMove(ev.getX(), ev.getY(), a)) {
                                        param.setResult(Boolean.TRUE);
                                        pressBack(a);
                                    } else if (t.consuming) {
                                        param.setResult(Boolean.TRUE);
                                    }
                                } else if (act == MotionEvent.ACTION_UP
                                        || act == MotionEvent.ACTION_CANCEL) {
                                    boolean was = t.consuming;
                                    t.onEnd();
                                    if (was) param.setResult(Boolean.TRUE);
                                }
                            } catch (Throwable ignored) {}
                        }
                    });
            Kernel.log("[BackNav] shell swipe-back hook installed");
        } catch (Throwable t) {
            installed = false;
            Kernel.log("[BackNav] shell hook failed (buttons still work): " + t);
        }
    }

    private static boolean findTag(View v, Object tag, int depth) {
        if (v == null || depth > 40) return false;
        if (tag.equals(v.getTag())) return true;
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (findTag(vg.getChildAt(i), tag, depth + 1)) return true;
            }
        }
        return false;
    }
}
