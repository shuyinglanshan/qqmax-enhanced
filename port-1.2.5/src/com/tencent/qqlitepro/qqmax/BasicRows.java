package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

/**
 * The port's own switches INSIDE the module's basic-settings
 * page (trio round). lan looked for 「图片预览再发送」 inside
 * 基础设置 and could not find it: the level-web round had put
 * the toggle rows on the module HOME page instead. The switches
 * now live in both places, reading and writing the SAME config
 * keys (Cfg / qqlite_settings.json), so the two surfaces can
 * never disagree — each surface re-reads the key when its page
 * is built.
 *
 * Mount: after-hook SettingsInjector.buildFang(Context,
 * ViewGroup) — the builder of the basic-settings page
 * (openPage page=1). Rows are produced by the page's OWN
 * private builders (section / addDivider / switchRow) invoked
 * reflectively, so they are pixel-identical to the page's
 * native switch rows, real Switch widget included. The
 * ThConsumer callback is a java.lang.reflect.Proxy over the
 * page's package-private callback interface. If any of that
 * reflection fails on a future host build, the fallback builds
 * the same-spec rows by hand (same colours / sizes copied from
 * SettingsInjector's switchRowState).
 */
public final class BasicRows {
    private BasicRows() {}

    private static final String SECTION_TITLE = "QQMax 增强";
    private static final String TITLE_PIC = "图片预览再发送";
    private static final String SUB_PIC = "选图后先全屏预览确认再发送；关闭走原版发送流程";
    private static final String TITLE_BADGE = "群等级徽章";
    private static final String SUB_BADGE = "群聊名牌旁常驻显示成员 LV 等级";
    private static final String TITLE_HAPTIC = "长按触觉反馈";
    private static final String SUB_HAPTIC = "长按消息弹出菜单时震动一下";
    private static final String TITLE_SIX = "系统表情六列";
    private static final String SUB_SIX = "系统表情面板改为六列，并补齐全部系统表情";
    private static final String TITLE_FAV = "收藏表情最近排序";
    private static final String SUB_FAV = "收藏表情按最近使用排序，新收藏自动靠前";

    // SettingsInjector palette (fallback rows only).
    private static final int ACCENT = -12878593;
    private static final int SURFACE_CONTAINER = -14606554;
    private static final int TITLE_COLOR = -855051;
    private static final int SUB_COLOR = -6643546;

    private static boolean installed;

    public static synchronized void install() {
        if (installed) return;
        installed = true;
        try {
            Class<?> si = Class.forName(
                    "com.tencent.qqlitepro.hook.SettingsInjector", false,
                    BasicRows.class.getClassLoader());
            Method buildFang = null;
            for (Method m : si.getDeclaredMethods()) {
                if (m.getName().equals("buildFang")
                        && m.getParameterTypes().length == 2) {
                    buildFang = m;
                    break;
                }
            }
            if (buildFang == null) {
                Kernel.log("[基础设置] buildFang 未找到，开关行未装");
                return;
            }
            buildFang.setAccessible(true);
            XposedBridge.hookMethod(buildFang, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        Context ctx = (Context) param.args[0];
                        ViewGroup root = (ViewGroup) param.args[1];
                        if (ctx != null && root != null) appendRows(ctx, root);
                    } catch (Throwable t) {
                        Kernel.log("[基础设置] 开关行注入异常: " + t);
                    }
                }
            });
            Kernel.log("[基础设置] 开关行 hook 已装 (buildFang)");
        } catch (Throwable t) {
            installed = false;
            Kernel.log("[基础设置] 开关行 hook 装载失败: " + t);
        }
    }

    private static void appendRows(Context ctx, ViewGroup root) {
        if (findText(root, SECTION_TITLE) != null) return; // already here
        if (tryNativeRows(ctx, root)) {
            Kernel.log("[基础设置] 开关行已注入（原生规格）");
            return;
        }
        Kernel.log("[基础设置] 原生 switchRow 不可用，改用同规格手工行");
        buildFallbackRows(ctx, root);
        Kernel.log("[基础设置] 开关行已注入（手工规格）");
    }

    /** Rows built by SettingsInjector's own section/addDivider/
     *  switchRow — visually indistinguishable from native rows. */
    private static boolean tryNativeRows(final Context ctx, ViewGroup root) {
        try {
            ClassLoader cl = BasicRows.class.getClassLoader();
            Class<?> si = Class.forName(
                    "com.tencent.qqlitepro.hook.SettingsInjector", false, cl);
            Class<?> thClass = Class.forName(
                    "com.tencent.qqlitepro.hook.SettingsInjector$ThConsumer",
                    false, cl);
            Method section = declared(si, "section",
                    Context.class, String.class);
            Method addDivider = declared(si, "addDivider", ViewGroup.class);
            Method switchRow = declared(si, "switchRow",
                    Context.class, String.class, String.class,
                    boolean.class, thClass);
            if (section == null || switchRow == null) return false;

            View sec = (View) section.invoke(null, ctx, SECTION_TITLE);
            root.addView(sec);
            View pic = (View) switchRow.invoke(null, ctx, TITLE_PIC, SUB_PIC,
                    Cfg.getBool(PicPreview.KEY_ENABLED, true),
                    consumer(ctx, thClass, PicPreview.KEY_ENABLED, TITLE_PIC));
            root.addView(pic);
            if (addDivider != null) addDivider.invoke(null, root);
            View badge = (View) switchRow.invoke(null, ctx, TITLE_BADGE,
                    SUB_BADGE, Cfg.getBool(GroupLevelBadge.KEY, true),
                    consumer(ctx, thClass, GroupLevelBadge.KEY, TITLE_BADGE));
            root.addView(badge);
            if (addDivider != null) addDivider.invoke(null, root);
            View haptic = (View) switchRow.invoke(null, ctx, TITLE_HAPTIC,
                    SUB_HAPTIC, Cfg.getBool(Haptics.KEY, true),
                    consumer(ctx, thClass, Haptics.KEY, TITLE_HAPTIC));
            root.addView(haptic);
            if (addDivider != null) addDivider.invoke(null, root);
            View six = (View) switchRow.invoke(null, ctx, TITLE_SIX,
                    SUB_SIX, Cfg.getBool(EmotionPanel.KEY_SIX, true),
                    consumer(ctx, thClass, EmotionPanel.KEY_SIX, TITLE_SIX));
            root.addView(six);
            if (addDivider != null) addDivider.invoke(null, root);
            View fav = (View) switchRow.invoke(null, ctx, TITLE_FAV,
                    SUB_FAV, Cfg.getBool(EmotionPanel.KEY_FAV, true),
                    consumer(ctx, thClass, EmotionPanel.KEY_FAV, TITLE_FAV));
            root.addView(fav);
            return true;
        } catch (Throwable t) {
            Kernel.log("[基础设置] 原生行构建失败: " + t);
            return false;
        }
    }

    /** Proxy over the page's package-private ThConsumer. */
    private static Object consumer(final Context ctx, Class<?> thClass,
                                   final String key, final String label) {
        InvocationHandler h = new InvocationHandler() {
            @Override public Object invoke(Object proxy, Method method,
                                           Object[] args) {
                if ("accept".equals(method.getName())
                        && args != null && args.length == 1
                        && args[0] instanceof Boolean) {
                    applyToggle(ctx, key, label,
                            ((Boolean) args[0]).booleanValue());
                }
                return null;
            }
        };
        return Proxy.newProxyInstance(thClass.getClassLoader(),
                new Class<?>[]{thClass}, h);
    }

    // ------------------------------------------------------------ fallback

    private static void buildFallbackRows(Context ctx, ViewGroup root) {
        TextView sec = new TextView(ctx);
        sec.setText(SECTION_TITLE);
        sec.setTextColor(ACCENT);
        sec.setTextSize(14);
        sec.setPadding(dp(ctx, 20), dp(ctx, 14), dp(ctx, 20), dp(ctx, 6));
        root.addView(sec);
        root.addView(fallbackSwitchRow(ctx, TITLE_PIC, SUB_PIC,
                PicPreview.KEY_ENABLED));
        root.addView(fallbackSwitchRow(ctx, TITLE_BADGE, SUB_BADGE,
                GroupLevelBadge.KEY));
        root.addView(fallbackSwitchRow(ctx, TITLE_HAPTIC, SUB_HAPTIC,
                Haptics.KEY));
        root.addView(fallbackSwitchRow(ctx, TITLE_SIX, SUB_SIX,
                EmotionPanel.KEY_SIX));
        root.addView(fallbackSwitchRow(ctx, TITLE_FAV, SUB_FAV,
                EmotionPanel.KEY_FAV));
    }

    private static View fallbackSwitchRow(final Context ctx, String title,
                                          String sub, final String key) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(SURFACE_CONTAINER);
        bg.setCornerRadius(dp(ctx, 14));
        row.setBackground(bg);
        row.setPadding(dp(ctx, 12), dp(ctx, 12), dp(ctx, 12), dp(ctx, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(ctx, 12);
        lp.rightMargin = dp(ctx, 12);
        lp.bottomMargin = dp(ctx, 6);
        row.setLayoutParams(lp);

        LinearLayout texts = new LinearLayout(ctx);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextColor(TITLE_COLOR);
        t.setTextSize(15);
        t.setPadding(0, 0, dp(ctx, 8), 0);
        texts.addView(t);
        TextView s = new TextView(ctx);
        s.setText(sub);
        s.setTextColor(SUB_COLOR);
        s.setTextSize(11);
        texts.addView(s);
        row.addView(texts);

        Switch sw = new Switch(ctx);
        sw.setChecked(Cfg.getBool(key, true));
        sw.setOnCheckedChangeListener(
                new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(
                            CompoundButton button, boolean checked) {
                        applyToggle(ctx, key, title, checked);
                    }
                });
        row.addView(sw);
        return row;
    }

    // ------------------------------------------------------------ shared

    private static void applyToggle(Context ctx, String key, String label,
                                    boolean value) {
        try {
            HashMap<String, Object> patch = new HashMap<String, Object>();
            patch.put(key, Boolean.valueOf(value));
            Cfg.saveAll(patch);
            Kernel.log("[基础设置] 开关 " + label + " -> " + value
                    + " (key=" + key + ")");
            Kernel.toast(ctx, label + (value ? "：已开启" : "：已关闭"));
        } catch (Throwable t) {
            Kernel.log("[基础设置] 开关保存失败 " + label + ": " + t);
            Kernel.toast(ctx, "保存失败：" + t.getMessage());
        }
    }

    private static Method declared(Class<?> cls, String name,
                                   Class<?>... params) {
        try {
            Method m = cls.getDeclaredMethod(name, params);
            m.setAccessible(true);
            return m;
        } catch (Throwable t) {
            return null;
        }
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

    private static int dp(Context ctx, float f) {
        return (int) (f * ctx.getResources().getDisplayMetrics().density + 0.5f);
    }
}
