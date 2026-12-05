package com.tencent.qqlitepro.qqmax;

import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

/**
 * Image crown zoom — 1:1 port of M2.6's
 * momoi.mod.qqpro.hook.enhance.WearImageControls (miuiX round).
 *
 * M2.6 installs from inside RFWMatrixImageView
 * .onAttachedToWindow(); the module hooks the same method and
 * runs the same install: a WeakHashMap-guarded one-time install
 * per view that sets the content description and attaches a
 * generic-motion listener (rotary encoder scroll axis) and a
 * key listener (stem/volume-style keys, ±0.15 steps).
 *
 * zoom(view, factor): target = currentScale * exp(factor),
 * coerced into [minimumScale, maximumScale], applied through
 * PhotoViewAttacher.l(scale, centreX, centreY, false).
 * Rotary factor: coerceIn(axis * 0.12, -0.7, 0.7).
 *
 * Module adaptation: M2.6 SETS the listeners (its host build
 * owns the view); we chain — a pre-existing generic-motion or
 * key listener is kept and receives whatever we do not consume,
 * so nothing else that uses this view can regress.
 * Switch: crown_zoom (default on, M2.6's crownZoom default).
 */
public final class CrownZoom {
    private CrownZoom() {}

    public static final String KEY = "crown_zoom";

    public static boolean enabled() {
        try { return Cfg.getBool(KEY, true); }
        catch (Throwable t) { return true; }
    }

    private static final Set<View> INSTALLED = Collections.synchronizedSet(
            Collections.newSetFromMap(new WeakHashMap<View, Boolean>()));

    public static void install(ClassLoader cl) {
        Class<?> cls;
        try {
            cls = HostCl.c(
                    "com.tencent.richframework.widget.matrix.RFWMatrixImageView");
        } catch (Throwable t) {
            Kernel.log("[表冠缩放] RFWMatrixImageView 未找到: " + t);
            return;
        }
        Method m = Kernel.findMethod(cls, "onAttachedToWindow", 0);
        if (m == null) {
            Kernel.log("[表冠缩放] onAttachedToWindow 未找到");
            return;
        }
        XposedBridge.hookMethod(m, new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam p) {
                try {
                    if (p.thisObject instanceof View) {
                        installOn((View) p.thisObject);
                    }
                } catch (Throwable t) {
                    Kernel.log("[表冠缩放] install 异常: " + t);
                }
            }
        });
        Kernel.log("[表冠缩放] WearImageControls 移植已装载");
    }

    private static void installOn(final View view) {
        if (!INSTALLED.add(view)) return;
        try { view.setContentDescription("图片，旋转表冠缩放"); }
        catch (Throwable ignored) {}
        final View.OnGenericMotionListener prevMotion =
                getGenericMotionListener(view);
        view.setOnGenericMotionListener(new View.OnGenericMotionListener() {
            @Override public boolean onGenericMotion(View v, MotionEvent e) {
                if (handle(view, e)) return true;
                return prevMotion != null && prevMotion.onGenericMotion(v, e);
            }
        });
        final View.OnKeyListener prevKey = getKeyListener(view);
        view.setOnKeyListener(new View.OnKeyListener() {
            @Override public boolean onKey(View v, int keyCode, KeyEvent e) {
                if (onKeyZoom(view, keyCode, e)) return true;
                return prevKey != null && prevKey.onKey(v, keyCode, e);
            }
        });
    }

    /** M2.6 handle(): rotary scroll axis -> zoom. */
    static boolean handle(View view, MotionEvent event) {
        if (!enabled()) return false;
        if (event.getAction() != MotionEvent.ACTION_SCROLL) return false;
        if (!event.isFromSource(0x400000)) return false; // SOURCE_ROTARY_ENCODER
        float axis = event.getAxisValue(26); // AXIS_SCROLL
        if (Float.isInfinite(axis) || Float.isNaN(axis) || axis == 0f) {
            return false;
        }
        float factor = axis * 0.12f;
        if (factor < -0.7f) factor = -0.7f;
        if (factor > 0.7f) factor = 0.7f;
        return zoom(view, factor);
    }

    /** M2.6 key branch: ACTION_DOWN only; {69, 81, 156} zoom
     *  in, {70, 157} zoom out, step 0.15. */
    static boolean onKeyZoom(View view, int keyCode, KeyEvent event) {
        if (!enabled()) return false;
        if (event.getAction() != KeyEvent.ACTION_DOWN) return false;
        if (keyCode == 69 || keyCode == 81 || keyCode == 156) {
            return zoom(view, 0.15f);
        }
        if (keyCode == 70 || keyCode == 157) {
            return zoom(view, -0.15f);
        }
        return false;
    }

    /** M2.6 zoom(): exponential step through the attacher. */
    static boolean zoom(View view, float factor) {
        try {
            Method gMin = Kernel.findMethod(view.getClass(), "getMinimumScale", 0);
            Method gMax = Kernel.findMethod(view.getClass(), "getMaximumScale", 0);
            Method gScale = Kernel.findMethod(view.getClass(), "getScale", 0);
            Method gAtt = Kernel.findMethod(view.getClass(), "getAttacher", 0);
            if (gMin == null || gMax == null || gScale == null || gAtt == null) {
                return false;
            }
            float min = ((Number) Kernel.call(gMin, view)).floatValue();
            float max = ((Number) Kernel.call(gMax, view)).floatValue();
            float cur = ((Number) Kernel.call(gScale, view)).floatValue();
            if (Float.isInfinite(min) || Float.isNaN(min)
                    || Float.isInfinite(max) || Float.isNaN(max)
                    || Float.isInfinite(cur) || Float.isNaN(cur)) return false;
            Object drawable = Kernel.call(
                    Kernel.findMethod(view.getClass(), "getDrawable", 0), view);
            if (drawable == null) return false;
            Object attacher = Kernel.call(gAtt, view);
            if (attacher == null) return false;
            float target = (float) (cur * Math.exp(factor));
            if (target < min) target = min;
            if (target > max) target = max;
            Method setScale = null;
            Class<?> c = attacher.getClass();
            while (c != null && setScale == null) {
                for (Method mm : c.getDeclaredMethods()) {
                    Class<?>[] pt = mm.getParameterTypes();
                    if (mm.getName().equals("l") && pt.length == 4
                            && pt[0] == float.class && pt[1] == float.class
                            && pt[2] == float.class
                            && pt[3] == boolean.class) {
                        setScale = mm;
                        break;
                    }
                }
                if (setScale == null) c = c.getSuperclass();
            }
            if (setScale == null) return false;
            setScale.setAccessible(true);
            Kernel.call(setScale, attacher, Float.valueOf(target),
                    Float.valueOf(view.getWidth() / 2f),
                    Float.valueOf(view.getHeight() / 2f), Boolean.FALSE);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    // The framework keeps the listeners in private fields; read
    // them reflectively for chaining (best effort — null when
    // unreadable, in which case we behave exactly like M2.6).
    private static View.OnGenericMotionListener getGenericMotionListener(View v) {
        try {
            Object li = listenerInfo(v);
            if (li == null) return null;
            java.lang.reflect.Field f = Refl.findField(
                    li.getClass(), "mOnGenericMotionListener");
            if (f == null) return null;
            Object o = f.get(li);
            return o instanceof View.OnGenericMotionListener
                    ? (View.OnGenericMotionListener) o : null;
        } catch (Throwable t) { return null; }
    }

    private static View.OnKeyListener getKeyListener(View v) {
        try {
            Object li = listenerInfo(v);
            if (li == null) return null;
            java.lang.reflect.Field f = Refl.findField(
                    li.getClass(), "mOnKeyListener");
            if (f == null) return null;
            Object o = f.get(li);
            return o instanceof View.OnKeyListener
                    ? (View.OnKeyListener) o : null;
        } catch (Throwable t) { return null; }
    }

    private static Object listenerInfo(View v) {
        try {
            Method m = View.class.getDeclaredMethod("getListenerInfo");
            m.setAccessible(true);
            return m.invoke(v);
        } catch (Throwable t) { return null; }
    }
}
