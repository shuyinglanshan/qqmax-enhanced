package com.tencent.qqlitepro.skin;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;

import com.tencent.qqlitepro.util.Log;

import java.lang.reflect.Method;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

/**
 * 聊天页「长按消息菜单」M3 风格改版。
 *
 * ============================ 来源与依据 ============================
 *
 * 参考自协作者移植线的 2.0.0（ChatMenuSkin），但**重新独立验证**了宿主侧：
 *
 *   // 反编译宿主 M2.5 classes4.dex
 *   .class public final Lmomoi/mod/qqpro/hook/style/LongPressMenu;
 *   .method public final build(
 *       Lcom/tencent/watch/aio_impl/ui/menu/AIOLongClickMenuFragment;
 *       Landroid/view/LayoutInflater;
 *       Lcom/tencent/qqnt/kernel/nativeinterface/MsgRecord;
 *       Lcom/tencent/watch/aio_impl/data/WatchAIOMsgItem;
 *       Landroidx/fragment/app/FragmentManager;
 *       Z)Landroid/view/View;
 *
 * 返回 View，正是菜单根容器 —— after-hook 它即可整体改写样式。
 *
 * ============================ 改版内容 ============================
 *
 *   容器：surfaceContainer #242424，圆角 22dp，1dp 描边 #404040，
 *         clipToOutline，关闭垂直滚动条
 *   行  ：扁平化（去卡片背景、去外边距），M3 ripple + 0.96 按压缩放，
 *         padding 18/12dp，图标 22dp + 图标到文字 16dp
 *   文字：15sp 粗体；危险项（原本就是红色系的）用 M3 error #F12522，
 *         其余用 onSurface #F2F2F2
 *
 * ============================ 安全性 ============================
 *
 * - 只在**菜单打开时**执行一次（不在 cell / render 热路径）
 * - 连续失败 3 次自动停用，避免反复抛异常拖慢菜单
 * - 所有反射/样式操作包在 try 里，失败保留宿主原样
 */
public final class ChatMenuSkin {

    private static final String TAG = "长按菜单改版";

    /* ---- M3 设计 token（与 M3x 对齐） ---- */
    private static final int CARD = 0xFF242424;
    private static final int OUTLINE = 0xFF404040;
    private static final int TEXT = 0xFFF2F2F2;
    private static final int ERROR = 0xFFF12522;
    private static final int RIPPLE = 0x1FFFFFFF;

    private static volatile boolean sInstalled = false;
    private static volatile int sFailures = 0;
    private static volatile boolean sLoggedOnce = false;
    /** 连续失败上限：超过就永久停用，避免拖累菜单 */
    private static final int MAX_FAILURES = 3;

    private ChatMenuSkin() {
    }

    /** 是否启用（读配置，5s 缓存） */
    private static volatile boolean sEnabledCache = true;
    private static volatile long sEnabledAt = 0L;

    private static boolean enabled() {
        long now = android.os.SystemClock.uptimeMillis();
        if (now - sEnabledAt < 5000L) {
            return sEnabledCache;
        }
        try {
            android.content.Context c =
                    com.tencent.qqlitepro.cache.MsgCache.appContext();
            sEnabledCache = c == null
                    || com.tencent.qqlitepro.util.Config.chatMenuSkinEnabled(c);
        } catch (Throwable t) {
            sEnabledCache = true;
        }
        sEnabledAt = now;
        return sEnabledCache;
    }

    public static void install(final ClassLoader hostCl) {
        if (sInstalled) {
            return;
        }
        sInstalled = true;
        try {
            Class<?> cls = Class.forName(
                    "momoi.mod.qqpro.hook.style.LongPressMenu", false, hostCl);
            /* 找 build 方法：返回 View 且参数最多（真实构建入口） */
            Method build = null;
            for (Method m : cls.getDeclaredMethods()) {
                if (!"build".equals(m.getName())) {
                    continue;
                }
                if (!View.class.isAssignableFrom(m.getReturnType())) {
                    continue;
                }
                if (build == null
                        || m.getParameterTypes().length
                        > build.getParameterTypes().length) {
                    build = m;
                }
            }
            if (build == null) {
                sInstalled = false;
                Log.w(TAG + ": LongPressMenu.build 未找到，菜单改版未装");
                return;
            }
            build.setAccessible(true);
            XposedBridge.hookMethod(build, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        if (!enabled() || sFailures >= MAX_FAILURES) {
                            return;
                        }
                        Object r = param.getResult();
                        if (r instanceof View) {
                            restyle((View) r);
                        }
                    } catch (Throwable t) {
                        sFailures++;
                        Log.w(TAG + ": 改制异常(" + sFailures + "): " + t);
                    }
                }
            });
            Log.i(TAG + ": 已 hook LongPressMenu.build（"
                    + build.getParameterTypes().length + " 参）");
        } catch (Throwable t) {
            sInstalled = false;
            Log.w(TAG + ": 装载失败 " + t);
        }
    }

    /* ==================== 样式改写 ==================== */

    private static void restyle(View root) {
        Context ctx = root.getContext();
        if (ctx == null) {
            return;
        }
        /* ① 容器：22dp 圆角 + 1dp 描边 */
        if (root instanceof ViewGroup) {
            GradientDrawable card = new GradientDrawable();
            card.setColor(CARD);
            card.setCornerRadius(dp(ctx, 22));
            card.setStroke(Math.max(1, dp(ctx, 1)), OUTLINE);
            root.setBackground(card);
            try {
                ((ViewGroup) root).setClipToOutline(true);
            } catch (Throwable ignored) {
            }
        }
        /* ② 关滚动条 */
        ScrollView sv = findScroll(root, 0);
        if (sv != null) {
            try {
                sv.setVerticalScrollBarEnabled(false);
            } catch (Throwable ignored) {
            }
        }
        /* ③ 逐行扁平化 */
        ViewGroup rows = findRowsParent(root, 0);
        if (rows != null) {
            for (int i = 0; i < rows.getChildCount(); i++) {
                try {
                    restyleRow(rows.getChildAt(i));
                } catch (Throwable ignored) {
                }
            }
        }
        if (!sLoggedOnce) {
            sLoggedOnce = true;
            Log.i(TAG + ": 长按菜单已改版（22dp 圆角 + 描边 + 扁平行 + 粗体）");
        }
    }

    private static void restyleRow(View row) {
        if (row == null) {
            return;
        }
        Context ctx = row.getContext();
        if (ctx == null) {
            return;
        }
        /* 去外边距 */
        try {
            ViewGroup.LayoutParams lp = row.getLayoutParams();
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                mlp.setMargins(0, 0, 0, 0);
                row.setLayoutParams(mlp);
            }
        } catch (Throwable ignored) {
        }
        /* ripple 背景（去掉每行的卡片底色） */
        try {
            row.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(RIPPLE), null, null));
        } catch (Throwable ignored) {
        }
        row.setPadding(dp(ctx, 18), dp(ctx, 12), dp(ctx, 18), dp(ctx, 12));
        pressFeedback(row, 0.96f);

        if (!(row instanceof ViewGroup)) {
            if (row instanceof TextView) {
                styleText((TextView) row);
            }
            return;
        }
        ViewGroup vg = (ViewGroup) row;
        boolean hasIcon = false;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            if (child instanceof ImageView) {
                hasIcon = true;
                try {
                    ViewGroup.LayoutParams ilp = child.getLayoutParams();
                    if (ilp != null) {
                        ilp.width = dp(ctx, 22);
                        ilp.height = dp(ctx, 22);
                        child.setLayoutParams(ilp);
                    }
                } catch (Throwable ignored) {
                }
            } else if (child instanceof TextView) {
                TextView tv = (TextView) child;
                styleText(tv);
                if (hasIcon) {
                    try {
                        ViewGroup.LayoutParams tlp = tv.getLayoutParams();
                        if (tlp instanceof ViewGroup.MarginLayoutParams) {
                            ViewGroup.MarginLayoutParams mlp =
                                    (ViewGroup.MarginLayoutParams) tlp;
                            mlp.setMarginStart(dp(ctx, 16));
                            tv.setLayoutParams(mlp);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
    }

    /** 15sp 粗体；原本偏红的（删除/举报等）用 M3 error 色 */
    private static void styleText(TextView tv) {
        try {
            tv.setTextSize(15);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            int c = tv.getCurrentTextColor();
            boolean reddish = Color.red(c) > 150
                    && Color.red(c) - Color.green(c) > 40
                    && Color.red(c) - Color.blue(c) > 40;
            tv.setTextColor(reddish ? ERROR : TEXT);
        } catch (Throwable ignored) {
        }
    }

    /** 按压缩放反馈 */
    private static void pressFeedback(final View v, final float scale) {
        try {
            v.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View view, MotionEvent e) {
                    try {
                        int a = e.getAction();
                        if (a == MotionEvent.ACTION_DOWN) {
                            view.animate().scaleX(scale).scaleY(scale)
                                    .setDuration(90).start();
                        } else if (a == MotionEvent.ACTION_UP
                                || a == MotionEvent.ACTION_CANCEL) {
                            view.animate().scaleX(1f).scaleY(1f)
                                    .setDuration(160).start();
                        }
                    } catch (Throwable ignored) {
                    }
                    return false;
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static ScrollView findScroll(View v, int depth) {
        if (v == null || depth > 4) {
            return null;
        }
        if (v instanceof ScrollView) {
            return (ScrollView) v;
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                ScrollView r = findScroll(vg.getChildAt(i), depth + 1);
                if (r != null) {
                    return r;
                }
            }
        }
        return null;
    }

    private static ViewGroup findRowsParent(View v, int depth) {
        ScrollView sv = findScroll(v, 0);
        if (sv != null && sv.getChildCount() > 0
                && sv.getChildAt(0) instanceof ViewGroup) {
            return (ViewGroup) sv.getChildAt(0);
        }
        if (v instanceof ViewGroup && depth <= 3) {
            ViewGroup vg = (ViewGroup) v;
            if (vg.getChildCount() >= 2) {
                return vg;
            }
            for (int i = 0; i < vg.getChildCount(); i++) {
                ViewGroup r = findRowsParent(vg.getChildAt(i), depth + 1);
                if (r != null) {
                    return r;
                }
            }
        }
        return null;
    }

    private static int dp(Context ctx, float v) {
        return (int) (v * ctx.getResources().getDisplayMetrics().density + 0.5f);
    }
}
