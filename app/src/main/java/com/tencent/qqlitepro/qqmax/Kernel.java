package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;

/**
 * Module-build replacement for the built-in Kernel helper. The built-in
 * links the host's kernel API interfaces at compile time; the module
 * build reaches the same services reflectively through the host
 * ClassLoader:
 *   groupApi()    — com.tencent.qqnt.msg.KernelServiceUtil.b()
 *                   (the host's IGroupService)
 *   nativeGroup() — groupApi() as impl.GroupService -> getService()
 *                   (the host's IKernelGroupService)
 * Callbacks (IOperateCallback / IKickMemberOperateCallback) are host
 * interfaces, so results are delivered through dynamic proxies.
 */
public final class Kernel {
    private Kernel() {}

    public static final String TAG = "QQMaxPort";

    /**
     * 统一日志出口。
     *
     * ===== 这里以前有个大坑（收尾修复）=====
     * 原实现是：
     *     Log.i(TAG, msg);      // TAG = "QQMaxPort"
     * 也就是**只往 logcat 打**，不写模块自己的日志文件。
     *
     * 而模块的日志文件（/sdcard/QQMax增强/logs/qqmax_*.log）是由
     * com.tencent.qqlitepro.util.Log 写的（xlog 方法）。
     *
     * 结果：qqmax/ 目录下 48 个文件、329 处 Kernel.log 的调用
     * （会话搜索、图片预览、群等级、表情面板、本地收藏……几乎全部新功能）
     * 在日志文件里**一个字都看不到**，排查时误以为"功能没装"，
     * 实际上是日志没落地。
     *
     * 现在改成同时写两处：
     *   1) util.Log.i  → 落到 /sdcard/QQMax增强/logs/（带时间戳，可回看）
     *   2) android.util.Log.i → 保留 logcat 实时输出（开发时方便）
     */
    public static void log(String msg) {
        try {
            com.tencent.qqlitepro.util.Log.i(msg);
        } catch (Throwable ignored) {
        }
        try {
            android.util.Log.i(TAG, msg);
        } catch (Throwable ignored) {
        }
    }

    public static void toast(final Context ctx, final String msg) {
        if (ctx == null) return;
        Runnable r = new Runnable() {
            @Override public void run() {
                try { Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show(); } catch (Throwable ignored) {}
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) r.run();
        else new Handler(Looper.getMainLooper()).post(r);
    }

    // ---------- reflective kernel services ----------

    private static Object invoke(Method m, Object receiver, Object... args) throws Throwable {
        try {
            return m.invoke(receiver, args);
        } catch (InvocationTargetException e) {
            throw e.getCause() != null ? e.getCause() : e;
        }
    }

    private static Method pub(Class<?> cls, String name, Class<?>... params) throws Throwable {
        Method m = cls.getMethod(name, params);
        m.setAccessible(true);
        return m;
    }

    /** The host's IGroupService instance (as Object), or null. */
    public static Object groupApi() {
        try {
            Class<?> util = HostCl.c("com.tencent.qqnt.msg.KernelServiceUtil");
            return invoke(pub(util, "b"), null);
        } catch (Throwable t) {
            log("groupApi failed: " + t);
            return null;
        }
    }

    /** The host's IKernelGroupService instance (as Object), or null. */
    public static Object nativeGroup() {
        try {
            Object svc = groupApi();
            if (svc == null) return null;
            if (!svc.getClass().getName().equals(
                    "com.tencent.qqnt.kernel.api.impl.GroupService")) return null;
            Object nativeSvc = invoke(pub(svc.getClass(), "getService"), svc);
            if (nativeSvc != null && nativeSvc.getClass().getName().contains(
                    "IKernelGroupService")) {
                // getService() may return a wrapper; accept any object
                // whose class exposes setGroupShutUp.
            }
            return nativeSvc;
        } catch (Throwable t) {
            log("nativeGroup failed: " + t);
            return null;
        }
    }

    /**
     * The session's group service via KernelServiceUtil.g() ->
     * IQQNTWrapperSession.getGroupService() — the exact route
     * M2.6's CurrentMemberInfo uses to reach getMemberExtInfo
     * (trio2 alignment; nativeGroup() stays as the fallback).
     * Returns the IKernelGroupService (as Object), or null.
     */
    public static Object sessionGroup() {
        try {
            Class<?> util = HostCl.c("com.tencent.qqnt.msg.KernelServiceUtil");
            Object session = invoke(pub(util, "g"), null);
            if (session == null) return null;
            return invoke(pub(session.getClass(), "getGroupService"), session);
        } catch (Throwable t) {
            log("sessionGroup failed: " + t);
            return null;
        }
    }

    /** The host's IMsgService instance (as Object), or null. */
    public static Object msgApi() {
        try {
            Class<?> util = HostCl.c("com.tencent.qqnt.msg.KernelServiceUtil");
            return invoke(pub(util, "c"), null);
        } catch (Throwable t) {
            log("msgApi failed: " + t);
            return null;
        }
    }

    /** Result callback for (int, String) host operate callbacks. */
    public interface OpResult {
        void onResult(int code, String msg);
    }

    /**
     * Builds a dynamic proxy implementing the host callback interface
     * (loaded through the host ClassLoader) that forwards the first
     * (int, String) result call to the given handler. Extra callback
     * methods get benign defaults.
     */
    public static Object opCallback(Class<?> iface, final OpResult handler) {
        return Proxy.newProxyInstance(iface.getClassLoader(),
                new Class<?>[]{iface}, new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        if ("onResult".equals(method.getName()) && args != null
                                && args.length >= 2 && args[0] instanceof Number) {
                            try {
                                handler.onResult(((Number) args[0]).intValue(),
                                        args[1] != null ? String.valueOf(args[1]) : "");
                            } catch (Throwable ignored) {}
                            return null;
                        }
                        Class<?> rt = method.getReturnType();
                        if (rt == boolean.class) return Boolean.FALSE;
                        if (rt == int.class) return Integer.valueOf(0);
                        if (rt == long.class) return Long.valueOf(0L);
                        return null;
                    }
                });
    }

    /** Finds a method by name and parameter count on a host class hierarchy. */
    public static Method findMethod(Class<?> cls, String name, int paramCount) {
        Class<?> c = cls;
        while (c != null) {
            for (Method m : c.getDeclaredMethods()) {
                if (m.getName().equals(name) && m.getParameterTypes().length == paramCount) {
                    m.setAccessible(true);
                    return m;
                }
            }
            c = c.getSuperclass();
        }
        // interface methods (services are often interfaces)
        for (Class<?> iface : allInterfaces(cls)) {
            for (Method m : iface.getMethods()) {
                if (m.getName().equals(name) && m.getParameterTypes().length == paramCount) {
                    m.setAccessible(true);
                    return m;
                }
            }
        }
        return null;
    }

    private static java.util.List<Class<?>> allInterfaces(Class<?> cls) {
        java.util.List<Class<?>> out = new ArrayList<Class<?>>();
        Class<?> c = cls;
        while (c != null) {
            for (Class<?> i : c.getInterfaces()) {
                if (!out.contains(i)) out.add(i);
            }
            c = c.getSuperclass();
        }
        return out;
    }

    /** Invokes a host method reflectively, unwrapping the real cause. */
    public static Object call(Method m, Object receiver, Object... args) throws Throwable {
        return invoke(m, receiver, args);
    }
}
