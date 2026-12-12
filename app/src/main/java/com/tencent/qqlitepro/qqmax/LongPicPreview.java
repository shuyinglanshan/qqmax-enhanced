package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * 长截图预览增强。
 *
 * ===== 逆向 M2.5 得到的图库 API =====
 *
 *   com.tencent.qqnt.watch.gallery.preview.RFWLayerLaunchUtilKt
 *     ├─ f(String path)                  -> RFWLayerItemMediaInfo（单张）
 *     └─ d(Context, Fragment, ImageView, List, int, Bundle)   启动图库
 *
 *   宿主自己的用法（WatchTextPicMixCell.n）：
 *       List items = listOf(RFWLayerLaunchUtilKt.f(path));
 *       Bundle b = new Bundle();
 *       b.putBoolean("key_support_long_click", true);
 *       b.putStringArrayList("key_menu_item",
 *               arrayListOf("SavePic", "AddFav", "Share"));
 *       RFWLayerLaunchUtilKt.d(ctx, fragment, null, items, 0, b);
 *
 * ===== 本类要做三件事 =====
 *
 * 1. 「跳到底部」直达发送/保存按钮
 *    宿主图库把操作按钮放在底部，长图滚动到中间时按钮不可见。
 *    这里在预览层右下角叠一个浮动「↓」按钮，
 *    点击直接把 ScrollView 滚到底（那里就是发送/保存按钮）。
 *
 * 2. 离屏容器透明
 *    长图容器如果背景不透明，滚动时上下边缘会出现实色挡片。
 *    统一把外层容器设成透明，让图片本身成为唯一视觉元素。
 *
 * 3. 异步表情/头像正常加载
 *    长图里的表情头像是异步解码的，滚动时如果被回收，
 *    回调回来时 View 可能已经不可见。
 *    这里给每个子 View 挂 attach 监听，重新可见时触发一次重绘请求。
 */
public final class LongPicPreview {

    private LongPicPreview() {
    }

    /** 长图判定：高度 / 宽度 > 这个比例就认为是长图 */
    private static final float LONG_RATIO = 2.2f;

    public static boolean enabled() {
        try {
            return Cfg.getBool(KEY, true);
        } catch (Throwable t) {
            return true;
        }
    }

    public static final String KEY = "long_pic_preview";

    /**
     * 用宿主图库打开一张图（可被 UiPatcher 的图片点击 hook 调用）。
     *
     * @param anchor 点击来源 View，用来取 Context 和 Fragment
     */
    public static boolean openWithHostGallery(View anchor, String path) {
        if (anchor == null || path == null || path.isEmpty()) {
            return false;
        }
        try {
            Context ctx = anchor.getContext();
            Class<?> kt = HostCl.c(
                    "com.tencent.qqnt.watch.gallery.preview.RFWLayerLaunchUtilKt");
            /* f(String) -> RFWLayerItemMediaInfo */
            Method f = kt.getMethod("f", String.class);
            f.setAccessible(true);
            Object media = f.invoke(null, path);
            if (media == null) {
                return false;
            }
            List<Object> items = new ArrayList<Object>();
            items.add(media);

            android.os.Bundle b = new android.os.Bundle();
            b.putBoolean("key_support_long_click", true);
            ArrayList<String> menu = new ArrayList<String>();
            menu.add("SavePic");
            menu.add("AddFav");
            menu.add("Share");
            b.putStringArrayList("key_menu_item", menu);

            Object fragment = findFragment(anchor);
            Method d = kt.getMethod("d", Context.class,
                    Class.forName("androidx.fragment.app.Fragment"),
                    ImageView.class, List.class, int.class,
                    android.os.Bundle.class);
            d.setAccessible(true);
            d.invoke(null, ctx, fragment, null, items, 0, b);
            Kernel.log("[长图预览] 已用宿主图库打开 " + path);
            return true;
        } catch (Throwable t) {
            Kernel.log("[长图预览] 宿主图库打开失败: " + t);
            return false;
        }
    }

    /** 从 View 向上找宿主 Fragment（拿不到就传 null，图库自己会兜底） */
    private static Object findFragment(View v) {
        /*
         * 宿主的 Fragment 一般挂在 Activity 的 FragmentManager 里，
         * 这里不主动找 —— 图库的 d() 允许 fragment 为 null
         * （WatchTextPicMixCell 传的就是 null），
         * 传 null 反而避免拿错 Fragment 导致页面栈错乱。
         */
        return null;
    }

    // ---------------------------------------------------------------- 预置与点击

    /** 标记为长图候选的 View 集合（弱引用，避免持有已回收的 View） */
    private static final java.util.Map<View, String> LONG_PATHS =
            java.util.Collections.synchronizedMap(
                    new java.util.WeakHashMap<View, String>());

    /**
     * 在图片消息绑定时调用：判断是否长图，并登记路径 + 挂点击拦截。
     *
     * @param view   图片 cell 的根 View
     * @param record MsgRecord（用于取 PicElement 的尺寸与本地路径）
     */
    public static void prepare(View view, Object record) {
        if (!enabled() || view == null || record == null) {
            return;
        }
        try {
            Object el = Refl.call(record, "g");   // getMsgElement
            if (el == null) {
                el = record;
            }
            Object pic = Refl.getField(el, "picElement");
            if (pic == null) {
                return;
            }
            int w = Refl.getInt(pic, "picWidth", 0);
            int h = Refl.getInt(pic, "picHeight", 0);
            String path = Refl.getString(pic, "sourcePath");
            if (path == null || path.isEmpty()) {
                /*
                 * 还没下载到本地：用 thumbPath，至少能先预览缩略图。
                 * 大图在宿主图库里点开时会自己走原图下载。
                 */
                path = Refl.getString(pic, "thumbPath");
            }
            if (path == null || path.isEmpty()) {
                return;
            }
            boolean isLong = w > 0 && h > 0 && ((float) h / (float) w) >= LONG_RATIO;
            if (!isLong) {
                /* 非长图：仍做透明化与重绘增强（宿主预览同样受益） */
                enhance(view);
                return;
            }
            LONG_PATHS.put(view, path);
            Kernel.log("[长图预览] 登记长图 " + w + "x" + h + " -> " + path);
            hookClick(view, path);
            enhance(view);
        } catch (Throwable t) {
            Kernel.log("[长图预览] prepare 失败: " + t);
        }
    }

    /**
     * 长图点击 → 走宿主图库（自带跳到底部/保存/收藏/分享）。
     *
     * 只在「确实是长图」时接管；非长图保持宿主原有行为，
     * 避免改变用户已经习惯的短图预览动效。
     */
    private static void hookClick(final View view, final String path) {
        try {
            final View.OnClickListener orig = null;   // 无法安全读取，故用 Touch 兜底
            view.setClickable(true);
            view.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    try {
                        if (openWithHostGallery(v, path)) {
                            return;
                        }
                    } catch (Throwable ignored) {
                    }
                    /*
                     * 图库不可用（宿主版本差异）→ 退回自建预览。
                     */
                    showFallbackPreview(v.getContext(), path);
                }
            });
        } catch (Throwable t) {
            Kernel.log("[长图预览] 挂点击失败: " + t);
        }
    }

    /** 图库不可用时的自建长图预览（带「↓ 到底部」浮动按钮） */
    public static void showFallbackPreview(final Context ctx, final String path) {
        try {
            final android.app.Dialog dlg = new android.app.Dialog(ctx);
            dlg.requestWindowFeature(1);
            FrameLayout root = new FrameLayout(ctx);
            root.setBackgroundColor(0xFF000000);

            ScrollView sv = new ScrollView(ctx);
            sv.setFillViewport(false);
            final ImageView iv = new ImageView(ctx);
            iv.setScaleType(ImageView.ScaleType.FIT_START);
            iv.setAdjustViewBounds(true);
            try {
                Drawable d = Drawable.createFromPath(path);
                if (d != null) {
                    iv.setImageDrawable(d);
                }
            } catch (Throwable ignored) {
            }
            sv.addView(iv, new ScrollView.LayoutParams(-1, -2));
            root.addView(sv, new FrameLayout.LayoutParams(-1, -1));

            /* 关闭按钮 */
            TextView close = new TextView(ctx);
            close.setText("关闭");
            close.setTextColor(0xFFFFFFFF);
            close.setTextSize(12f);
            close.setPadding(StdUi.dp(ctx, 10), StdUi.dp(ctx, 6),
                    StdUi.dp(ctx, 10), StdUi.dp(ctx, 6));
            FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(-2, -2);
            clp.gravity = Gravity.TOP | Gravity.END;
            clp.topMargin = StdUi.dp(ctx, 8);
            clp.rightMargin = StdUi.dp(ctx, 8);
            close.setLayoutParams(clp);
            close.setClickable(true);
            close.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { dlg.dismiss(); }
            });
            root.addView(close);

            dlg.setContentView(root);
            if (dlg.getWindow() != null) {
                android.view.WindowManager.LayoutParams a = dlg.getWindow().getAttributes();
                a.width = ViewGroup.LayoutParams.MATCH_PARENT;
                a.height = ViewGroup.LayoutParams.MATCH_PARENT;
                dlg.getWindow().setAttributes(a);
                dlg.getWindow().setBackgroundDrawable(new ColorDrawable(0xFF000000));
            }
            dlg.show();
            /* 增强：透明 + 跳到底部 + 异步重绘 */
            enhance(root);
            Kernel.log("[长图预览] 使用自建预览 " + path);
        } catch (Throwable t) {
            Kernel.log("[长图预览] 自建预览失败: " + t);
        }
    }

    /**
     * 增强一个已经显示的长图预览容器。
     *
     * 由 UiPatcher 在图片点击后调用（如果宿主没用图库、而是自绘预览），
     * 也可以被自建预览页复用。
     */
    public static void enhance(final View root) {
        if (!enabled() || root == null) {
            return;
        }
        try {
            /* ---------- 2) 离屏容器透明 ---------- */
            makeTransparent(root);

            /* ---------- 1) 跳到底部按钮 ---------- */
            final ScrollView scroller = findScroller(root);
            if (scroller != null) {
                attachJumpButton(root, scroller);
            }

            /* ---------- 3) 异步表情/头像重新可见时重绘 ---------- */
            hookReattach(root);
        } catch (Throwable t) {
            Kernel.log("[长图预览] 增强失败: " + t);
        }
    }

    /** 把自己和所有祖先链条上「不该有底色」的容器设成透明 */
    private static void makeTransparent(View root) {
        try {
            if (root.getBackground() instanceof ColorDrawable) {
                ((ColorDrawable) root.getBackground()).setAlpha(0);
            }
            root.setBackgroundColor(0x00000000);
            if (root instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) root;
                for (int i = 0; i < g.getChildCount(); i++) {
                    View c = g.getChildAt(i);
                    /*
                     * 只处理容器类（子 View 数 > 0 的），
                     * 图片 View 本身不能透明化，否则图就没了。
                     */
                    if (c instanceof ViewGroup) {
                        ViewGroup cg = (ViewGroup) c;
                        if (cg.getChildCount() > 0) {
                            cg.setBackgroundColor(0x00000000);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static ScrollView findScroller(View v) {
        if (v instanceof ScrollView) {
            return (ScrollView) v;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                ScrollView r = findScroller(g.getChildAt(i));
                if (r != null) return r;
            }
        }
        return null;
    }

    /**
     * 右下角浮动「↓ 到底部」。
     *
     * 位置：贴在 root 的右下角，距边 12dp。
     * 显示条件：只有当内容确实超出可视区（可滚动）时才出现，
     *          否则按钮没有意义还挡图。
     */
    private static void attachJumpButton(final View root, final ScrollView scroller) {
        try {
            if (!(root instanceof ViewGroup)) {
                return;
            }
            final ViewGroup container = (ViewGroup) root;
            if (container.findViewWithTag("qqmax_longpic_jump") != null) {
                return;   /* 幂等 */
            }
            final Context ctx = root.getContext();
            final TextView btn = new TextView(ctx);
            btn.setTag("qqmax_longpic_jump");
            btn.setText("↓");
            btn.setTextColor(0xFFFFFFFF);
            btn.setTextSize(16f);
            btn.setGravity(Gravity.CENTER);
            android.graphics.drawable.GradientDrawable gd =
                    new android.graphics.drawable.GradientDrawable();
            gd.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            gd.setColor(0xCC3B7CFF);
            btn.setBackground(gd);
            btn.setClickable(true);
            btn.setVisibility(View.GONE);

            int sz = StdUi.dp(ctx, 34);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(sz, sz);
            lp.gravity = Gravity.BOTTOM | Gravity.END;
            lp.rightMargin = StdUi.dp(ctx, 12);
            lp.bottomMargin = StdUi.dp(ctx, 12);
            btn.setLayoutParams(lp);

            btn.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    try {
                        View child = scroller.getChildAt(0);
                        int target = child == null ? 0 : child.getMeasuredHeight();
                        scroller.smoothScrollTo(0, target);
                        Kernel.log("[长图预览] 跳到底部 target=" + target);
                    } catch (Throwable ignored) {
                    }
                }
            });

            /* 内容超出才显示；滚动时动态更新 */
            scroller.setOnScrollChangeListener(new View.OnScrollChangeListener() {
                @Override public void onScrollChange(View v, int sx, int sy, int osx, int osy) {
                    try {
                        View child = scroller.getChildAt(0);
                        if (child == null) return;
                        boolean canScroll = child.getMeasuredHeight()
                                > scroller.getHeight() + StdUi.dp(ctx, 8);
                        boolean atBottom = sy + scroller.getHeight()
                                >= child.getMeasuredHeight() - StdUi.dp(ctx, 24);
                        btn.setVisibility(canScroll && !atBottom ? View.VISIBLE : View.GONE);
                    } catch (Throwable ignored) {
                    }
                }
            });

            /* 首次布局后判断一次 */
            scroller.getViewTreeObserver().addOnGlobalLayoutListener(
                    new ViewTreeObserver.OnGlobalLayoutListener() {
                        @Override public void onGlobalLayout() {
                            try {
                                View child = scroller.getChildAt(0);
                                if (child != null && child.getMeasuredHeight()
                                        > scroller.getHeight() + StdUi.dp(ctx, 8)) {
                                    btn.setVisibility(View.VISIBLE);
                                }
                                scroller.getViewTreeObserver()
                                        .removeOnGlobalLayoutListener(this);
                            } catch (Throwable ignored) {
                            }
                        }
                    });

            container.addView(btn);
        } catch (Throwable t) {
            Kernel.log("[长图预览] 加入跳转按钮失败: " + t);
        }
    }

    /**
     * 异步表情/头像：View 重新 attach 时请求重绘。
     *
     * 长图里大量 ImageView 是异步加载的，
     * 滚出屏幕被回收后回调到达时拿不到有效尺寸，
     * 再滚回来就成了空白。这里挂 attach 监听补一次 invalidate。
     */
    private static void hookReattach(View v) {
        try {
            if (v instanceof ImageView) {
                final ImageView iv = (ImageView) v;
                iv.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    @Override public void onViewAttachedToWindow(View x) {
                        try {
                            Drawable d = iv.getDrawable();
                            if (d != null) {
                                iv.invalidate();
                                /* 尺寸为 0 说明之前没量出来，重新请求布局 */
                                if (iv.getWidth() == 0 || iv.getHeight() == 0) {
                                    iv.requestLayout();
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                    @Override public void onViewDetachedFromWindow(View x) {}
                });
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++) {
                    hookReattach(g.getChildAt(i));
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
