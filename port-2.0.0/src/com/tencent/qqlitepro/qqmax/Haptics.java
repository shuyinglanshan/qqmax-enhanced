package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;

import java.lang.reflect.Method;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

/**
 * M2.6 port: long-press haptic feedback (its `long_press_haptics`
 * toggle). Whenever momoi's long-press message menu is built —
 * i.e. the user has just long-pressed a message — fire one short
 * vibration tick. The hook target is the exact method MenuRow
 * already hooks (LongPressMenu.build), so the tick lands at the
 * same moment the menu appears, for every message type.
 *
 * Switch: 基础设置「QQMax 增强」— key {@link #KEY}, default on.
 */
public final class Haptics {
    private Haptics() {}

    public static final String KEY = "long_press_haptics";

    private static boolean installed;

    public static synchronized void install(ClassLoader cl) {
        if (installed) return;
        installed = true;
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
                installed = false;
                Kernel.log("[触觉反馈] LongPressMenu.build 未找到，放弃");
                return;
            }
            XposedBridge.hookMethod(target, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        if (!Cfg.getBool(KEY, true)) return;
                        Object r = param.getResult();
                        Context ctx = (r instanceof View)
                                ? ((View) r).getContext()
                                : Cfg.getAppContext();
                        vibrate(ctx);
                    } catch (Throwable t) {
                        Kernel.log("[触觉反馈] 触发异常: " + t);
                    }
                }
            });
            Kernel.log("[触觉反馈] hook 已装 (LongPressMenu.build)");
        } catch (Throwable t) {
            installed = false;
            Kernel.log("[触觉反馈] 装载失败: " + t);
        }
    }

    private static void vibrate(Context ctx) {
        if (ctx == null) return;
        try {
            Object svc = ctx.getSystemService(Context.VIBRATOR_SERVICE);
            if (!(svc instanceof Vibrator)) return;
            Vibrator v = (Vibrator) svc;
            if (!v.hasVibrator()) return;
            if (Build.VERSION.SDK_INT >= 26) {
                v.vibrate(VibrationEffect.createOneShot(
                        25L, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                v.vibrate(25L);
            }
        } catch (Throwable t) {
            Kernel.log("[触觉反馈] 震动失败: " + t);
        }
    }
}
