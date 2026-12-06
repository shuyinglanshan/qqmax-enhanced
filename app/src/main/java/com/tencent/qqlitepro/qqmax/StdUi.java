package com.tencent.qqlitepro.qqmax;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.reflect.Method;

/**
 * 统一 UI 组件（与「原版其他设置界面」逐项对齐）。
 *
 * ================== 为什么需要这个类 ==================
 *
 * 2.0.0 移植过来的页面（AccountPage / LocalFavs / MarkAllRead /
 * GroupAssistant / GroupInvite / WebLoginUI 等）各自实现了标题栏与行样式：
 *
 *   AccountPage.header()   标题 22sp、箭头 34sp、自建 cardShell
 *   GroupAssistant/Invite  BackNav.titleBar + M3x.rounded(CARD,24)
 *   LocalFavs              BackNav.titleBar + 自建卡片
 *
 * 而 1.2.4 的原版设置界面（模块主菜单）是：
 *   标题 16sp / 副标题 12sp / 箭头 22sp / 行内边距 20dp×16dp
 *   —— 定义在 SettingsInjector.navRow(Context, String, String, int)
 *
 * 两者字号差 6sp、行高差 30%+，放在一起非常突兀，
 * 而且作者原版行**没有** Ripple/缩放反馈（是我上一轮特意关掉的），
 * 移植页面却带着 Ripple，手感也不一致。
 *
 * 本类把「原版行」通过反射直接借用过来，保证像素级一致，
 * 同时提供统一的标题栏、页面外壳与开关行。
 *
 * ================== 设计约束 ==================
 *
 * 1. 不复制作者的样式参数，而是**调用**作者的 navRow，
 *    这样以后作者改字号/间距，这里自动跟随。
 * 2. 所有尺寸走 dp()，适配 416x468 / density 416 的手表屏。
 * 3. 不带任何按压反馈（与原版一致）。
 */
public final class StdUi {

    /* ---------- 色板：与 M3x / SettingsInjector 的 TITLE/SUB/HINT 一致 ---------- */
    public static final int TITLE = 0xFFF2F3F5;
    public static final int SUB = 0xFF9AA0A6;
    public static final int HINT = 0xFF8A8F98;
    public static final int BG = 0xFF111316;
    public static final int CARD = 0xFF1A1C1F;
    public static final int ACCENT = 0xFF3B7CFF;
    public static final int OK = 0xFF4CAF50;
    public static final int WARN = 0xFFFF5A5F;
    public static final int DIVIDER = 0xFF2A2D31;

    private StdUi() {
    }

    public static int dp(Context ctx, float v) {
        return M3x.dp(ctx, v);
    }

    /* ============================================================
     *  行组件
     * ============================================================ */

    /**
     * 原版导航行（点击进入下一页）。
     *
     * 直接反射调用 SettingsInjector.navRow(ctx, title, sub, -1)，
     * 拿到与原版主菜单**完全一样**的 View，然后替换点击回调。
     *
     * @param pageId 传 -1 表示不交给模块 openPage() 分发，
     *               由调用方自己 setOnClickListener
     */
    public static View navRow(Context ctx, String title, String sub,
                              View.OnClickListener click) {
        try {
            Class<?> si = Class.forName(
                    "com.tencent.qqlitepro.hook.SettingsInjector", false,
                    StdUi.class.getClassLoader());
            Method m = si.getDeclaredMethod("navRow",
                    Context.class, String.class, String.class, int.class);
            m.setAccessible(true);
            View v = (View) m.invoke(null, ctx, title, sub, Integer.valueOf(-1));
            if (v != null) {
                v.setClickable(true);
                v.setOnClickListener(click);
                return v;
            }
        } catch (Throwable t) {
            Kernel.log("StdUi.navRow 反射失败，回退自建: " + t);
        }
        return fallbackNavRow(ctx, title, sub, click);
    }

    /** 反射不可用时的兜底：按原版参数手写一份 */
    private static View fallbackNavRow(Context ctx, String title, String sub,
                                       View.OnClickListener click) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(ctx, 20), dp(ctx, 16), dp(ctx, 20), dp(ctx, 16));
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout texts = new LinearLayout(ctx);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));

        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextColor(TITLE);
        t.setTextSize(16f);
        texts.addView(t);

        TextView s = new TextView(ctx);
        s.setText(sub);
        s.setTextColor(SUB);
        s.setTextSize(12f);
        texts.addView(s);

        row.addView(texts);

        TextView arrow = new TextView(ctx);
        arrow.setText("›");
        arrow.setTextColor(HINT);
        arrow.setTextSize(22f);
        arrow.setGravity(Gravity.CENTER);
        row.addView(arrow);

        row.setClickable(true);
        row.setOnClickListener(click);
        return row;
    }

    /**
     * 原版开关行。
     *
     * 作者主菜单的 switchRow 签名是
     *   switchRow(Context, String title, String sub, boolean checked, OnCheckedChangeListener)
     * 但它是 private，且内部依赖作者的 CompoundButton 缓存数组。
     * 这里直接调用 M3x.switchRow —— 主菜单「基础设置」页用的就是它，
     * 已是原版视觉。
     */
    public static View switchRow(Context ctx, String title, String sub,
                                 boolean checked, M3x.OnToggle l) {
        return M3x.switchRow(ctx, title, sub, checked, l);
    }

    /**
     * 分组标题 —— 与原版 SettingsInjector.section 完全一致。
     *
     * 原版真值（反编译确认）：
     *   text(context, str, ACCENT, 14.0f, 8388611)
     *   setPadding(20dp, 14dp, 20dp, 6dp)
     *
     * 注意：是 **14sp + ACCENT 蓝**，不是 12sp 灰。
     * 之前统一时误改成 HINT 灰，与主菜单的蓝色分组标题不一致。
     */
    public static TextView section(Context ctx, String text) {
        TextView t = new TextView(ctx);
        t.setText(text);
        t.setTextColor(ACCENT);
        t.setTextSize(14f);
        t.setIncludeFontPadding(false);
        t.setPadding(dp(ctx, 20), dp(ctx, 14), dp(ctx, 20), dp(ctx, 6));
        return t;
    }

    /** 说明性文字（多行小字） */
    public static TextView note(Context ctx, String text) {
        TextView t = new TextView(ctx);
        t.setText(text);
        t.setTextColor(HINT);
        t.setTextSize(12f);
        t.setIncludeFontPadding(false);
        t.setLineSpacing(dp(ctx, 2), 1f);
        t.setPadding(dp(ctx, 20), dp(ctx, 6), dp(ctx, 20), dp(ctx, 6));
        return t;
    }


    /**
     * 原版自绘开关（SettingsInjector.createSwitch）。
     *
     * 系统 Switch 在不同 ROM 上外观差异大，原版用的是自绘控件，
     * 这里直接反射借用，保证与主菜单里的开关一模一样。
     */
    public static android.widget.CompoundButton createSwitch(Context ctx) {
        try {
            Class<?> si = Class.forName(
                    "com.tencent.qqlitepro.hook.SettingsInjector", false,
                    StdUi.class.getClassLoader());
            java.lang.reflect.Method m = si.getDeclaredMethod("createSwitch", Context.class);
            m.setAccessible(true);
            Object v = m.invoke(null, ctx);
            if (v instanceof android.widget.CompoundButton) {
                return (android.widget.CompoundButton) v;
            }
        } catch (Throwable t) {
            Kernel.log("StdUi.createSwitch 反射失败，回退系统 Switch: " + t);
        }
        return new android.widget.Switch(ctx);
    }

    /**
     * 原版开关行（switchRowState）：
     *   背景 CARD 圆角 14dp，外边距 左右12/下6，内边距 12dp
     *   主标题 15sp，副标题 11sp
     */
    public static View switchRow(Context ctx, String title, String sub,
                                 boolean checked, OnToggleCb cb) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setColor(CARD);
        bg.setCornerRadius(dp(ctx, 14));
        row.setBackground(bg);
        row.setPadding(dp(ctx, 12), dp(ctx, 12), dp(ctx, 12), dp(ctx, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.leftMargin = dp(ctx, 12);
        lp.rightMargin = dp(ctx, 12);
        lp.bottomMargin = dp(ctx, 6);
        row.setLayoutParams(lp);

        LinearLayout texts = new LinearLayout(ctx);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));

        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextColor(TITLE);
        t.setTextSize(15f);
        t.setIncludeFontPadding(false);
        t.setPadding(0, 0, dp(ctx, 8), 0);
        texts.addView(t);

        TextView s2 = new TextView(ctx);
        s2.setText(sub);
        s2.setTextColor(SUB);
        s2.setTextSize(11f);
        s2.setIncludeFontPadding(false);
        texts.addView(s2);

        row.addView(texts);

        android.widget.CompoundButton sw = createSwitch(ctx);
        sw.setChecked(checked);
        if (cb != null) {
            final OnToggleCb c = cb;
            sw.setOnCheckedChangeListener(
                    new android.widget.CompoundButton.OnCheckedChangeListener() {
                        @Override
                        public void onCheckedChanged(android.widget.CompoundButton b,
                                                     boolean isChecked) {
                            c.onToggle(isChecked);
                        }
                    });
        }
        row.addView(sw);
        return row;
    }

    /** 开关回调 */
    public interface OnToggleCb {
        void onToggle(boolean now);
    }

    /** 分割线 */
    public static View divider(Context ctx) {
        View v = new View(ctx);
        v.setBackgroundColor(DIVIDER);
        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, Math.max(1, dp(ctx, 1)));
        lp.leftMargin = dp(ctx, 20);
        lp.rightMargin = dp(ctx, 20);
        v.setLayoutParams(lp);
        return v;
    }

    /* ============================================================
     *  页面外壳
     * ============================================================ */

    /**
     * 统一标题栏（**无返回按钮**）。
     *
     * 与原版主菜单顶部一致：
     *   左：标题 16sp TITLE
     *   右：可选的「关闭」文字按钮 13sp ACCENT
     *
     * 注意：按需求**不再提供返回箭头**，
     * 返回统一走系统返回键 / 右滑手势（BackNav 已处理）。
     */
    public static View titleBar(Context ctx, String title, final Dialog dialog) {
        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(ctx, 20), dp(ctx, 14), dp(ctx, 12), dp(ctx, 10));

        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextColor(TITLE);
        t.setTextSize(16f);
        bar.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));

        if (dialog != null) {
            TextView close = new TextView(ctx);
            close.setText("关闭");
            close.setTextColor(ACCENT);
            close.setTextSize(13f);
            close.setGravity(Gravity.CENTER);
            close.setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 10), dp(ctx, 6));
            close.setClickable(true);
            close.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        dialog.dismiss();
                    } catch (Throwable ignored) {
                    }
                }
            });
            bar.addView(close);
        }
        return bar;
    }

    /**
     * 创建一个标准全屏 Dialog 页面。
     *
     * @param title  标题
     * @param body   调用方往里 addView 内容（已被包进 ScrollView）
     * @return 已配置好窗口参数、可直接 show() 的 Dialog
     */
    public static Dialog page(Context ctx, String title, LinearLayout body) {
        Dialog dialog = new Dialog(ctx);
        dialog.requestWindowFeature(1);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(ctx, 4), dp(ctx, 4), dp(ctx, 4), dp(ctx, 4));

        root.addView(titleBar(ctx, title, dialog));

        ScrollView sv = new ScrollView(ctx);
        sv.setFillViewport(true);
        sv.addView(body, new LinearLayout.LayoutParams(-1, -2));
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

        dialog.setContentView(root);
        if (dialog.getWindow() != null) {
            android.view.WindowManager.LayoutParams a = dialog.getWindow().getAttributes();
            a.width = ViewGroup.LayoutParams.MATCH_PARENT;
            a.height = ViewGroup.LayoutParams.MATCH_PARENT;
            dialog.getWindow().setAttributes(a);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(BG));
        }
        return dialog;
    }

    /** 新建一个纵向内容容器（作为 page 的 body） */
    public static LinearLayout body(Context ctx) {
        LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(0, 0, 0, dp(ctx, 12));
        return body;
    }

    /** 内容卡片（与 M3x.CARD 一致，圆角 12dp） */
    public static LinearLayout card(Context ctx) {
        LinearLayout c = new LinearLayout(ctx);
        c.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(CARD);
        bg.setCornerRadius(dp(ctx, 12));
        c.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.leftMargin = dp(ctx, 8);
        lp.rightMargin = dp(ctx, 8);
        lp.topMargin = dp(ctx, 4);
        c.setLayoutParams(lp);
        return c;
    }

    /** 小胶囊按钮（用于行内操作） */
    public static TextView pill(Context ctx, String text, int color,
                                View.OnClickListener click) {
        TextView t = new TextView(ctx);
        t.setText(text);
        t.setTextColor(color);
        t.setTextSize(12f);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 10), dp(ctx, 6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor((color & 0x00FFFFFF) | 0x29000000);   // 16% alpha
        bg.setCornerRadius(dp(ctx, 9));
        t.setBackground(bg);
        t.setClickable(true);
        t.setOnClickListener(click);
        return t;
    }
}
