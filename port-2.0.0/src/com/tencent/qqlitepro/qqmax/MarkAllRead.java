package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Mark everything read (M2.6-sync port of M2.6's MarkAllReadItem).
 *
 * M2.6 puts a 「全部标为已读」 item in the conversation-list menu:
 * after a confirm dialog it calls the kernel message service's
 * setAllC2CAndGroupMsgRead(callback) — one call that marks every
 * C2C and group conversation read — and toasts the result. The
 * module exposes the same call from its home page (there is no
 * module-side conversation-list menu to hang it on): a
 * 「全部标为已读」 row -> the module's standard DarkConfirm ->
 * the same kernel call through Kernel.msgApi(), with the
 * (int, String) result proxied back to a toast. Read-state only;
 * nothing is deleted, mirroring M2.6's own confirm copy.
 */
public final class MarkAllRead {
    private MarkAllRead() {}

    public static void ask(final Context ctx) {
        DarkConfirm.show(ctx, "全部标为已读",
                "将全部单聊和群聊标为已读？", "全部标为已读", false,
                new DarkConfirm.OnConfirm() {
                    @Override public void onConfirm() {
                        doMarkAll(ctx);
                    }
                });
    }

    private static void doMarkAll(final Context ctx) {
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    Object svc = Kernel.msgApi();
                    if (svc == null) {
                        postToast(ctx, "全部标为已读失败：消息服务不可用");
                        return;
                    }
                    Method m = Kernel.findMethod(svc.getClass(),
                            "setAllC2CAndGroupMsgRead", 1);
                    if (m == null) {
                        postToast(ctx, "全部标为已读失败：宿主无此接口");
                        return;
                    }
                    Class<?> cbType = m.getParameterTypes()[0];
                    final boolean[] answered = new boolean[1];
                    Object cb = Proxy.newProxyInstance(
                            cbType.getClassLoader(),
                            new Class<?>[]{cbType},
                            new InvocationHandler() {
                                @Override
                                public Object invoke(Object proxy,
                                                     Method method,
                                                     Object[] args) {
                                    if (args != null && args.length >= 1
                                            && args[0] instanceof Number
                                            && !answered[0]) {
                                        answered[0] = true;
                                        int code = ((Number) args[0])
                                                .intValue();
                                        String msg = args.length >= 2
                                                && args[1] != null
                                                ? String.valueOf(args[1]) : "";
                                        Kernel.log("[全部已读] result code="
                                                + code + " msg=" + msg);
                                        if (code == 0) {
                                            postToast(ctx, "已全部标为已读");
                                        } else {
                                            postToast(ctx,
                                                    "全部标为已读失败（code="
                                                    + code + "）");
                                        }
                                    }
                                    Class<?> rt = method.getReturnType();
                                    if (rt == boolean.class) {
                                        return Boolean.FALSE;
                                    }
                                    if (rt == int.class) {
                                        return Integer.valueOf(0);
                                    }
                                    if (rt == long.class) {
                                        return Long.valueOf(0L);
                                    }
                                    return null;
                                }
                            });
                    m.invoke(svc, cb);
                    // The callback is the source of truth; if the
                    // host never calls back, say so instead of
                    // silently pretending success.
                    Thread.sleep(6000L);
                    if (!answered[0]) {
                        postToast(ctx, "已发送全部标已读请求（无回调）");
                    }
                } catch (Throwable t) {
                    Kernel.log("[全部已读] failed: " + t);
                    postToast(ctx, "全部标为已读失败：" + t);
                }
            }
        }, "qqmax-mark-all-read").start();
    }

    private static void postToast(final Context ctx, final String msg) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override public void run() { Kernel.toast(ctx, msg); }
        });
    }
}
