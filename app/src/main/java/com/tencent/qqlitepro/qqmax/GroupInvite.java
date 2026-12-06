package com.tencent.qqlitepro.qqmax;

import android.app.Dialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Group invite / join-request handling — port of M2.6's
 * momoi.mod.qqpro.hook.group.GroupInviteApi (miuiX round).
 *
 * Data layer (1:1): the service is the host IGroupService —
 * KernelServiceUtil.b(), the module's existing Kernel.groupApi()
 * route. A fetch registers an IKernelGroupListener through the
 * service's obfuscated add-listener method (found by signature:
 * one parameter whose type is IKernelGroupListener — M2.6 calls
 * it m), then calls getSingleScreenNotifies(false, 0, 14,
 * IOperateCallback). The list itself arrives on the listener's
 * onGroupSingleScreenNotifies(boolean doubt, long nextStartSeq,
 * ArrayList<GroupNotifyMsg>) — THREE parameters, list last
 * (verified in both the M2.6 original and this host's dex,
 * research/invite-chain.md); a 10 s timeout fails the fetch.
 * Pending invites are filtered exactly like M2.6's
 * isPendingInvite: type INVITEDBYMEMBER or
 * INVITEDNEEDADMINISTRATORPASS, status KUNHANDLE, groupCode > 0.
 * The listener is removed through the matching remove method
 * (M2.6's u) when the fetch finishes.
 *
 * TIMEOUT BUG (chatstyle round): the first port's Proxy matched
 * the callback as (seq, ArrayList) — args.length == 2 with the
 * list at args[1]. The real callback is 3-arg, so every list
 * the kernel delivered was silently dropped by the handler and
 * every fetch ran into the 10 s timeout even though invites
 * existed. Fixed below; the fetch log now also records the raw
 * list size and each item's type/status so "really empty" and
 * "filtered out" are distinguishable at a glance.
 *
 * Operate (1:1): GroupNotifyOperateMsg{operateType = KAGREE /
 * KREFUSE, targetMsg = GroupNotifyTargetMsg{seq, type,
 * groupCode, postscript = ""}} via
 * service.operateSysNotify(false, msg, IOperateCallback).
 * This is the kernel's public group-service surface — no SSO
 * command is hand-rolled, so the -10122 product wall that blocks
 * the kernel mute does not apply here (the server's callback
 * still decides, and is surfaced verbatim).
 *
 * UI: module's own M3 panel (the M2.6 Panel's host-Activity
 * shell cannot exist in module form); entry is a home row.
 */
public final class GroupInvite {
    private GroupInvite() {}

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final int FETCH_COUNT = 14;
    private static final long TIMEOUT_MS = 10000L;

    // ------------------------------------------------ fetch

    private interface FetchDone {
        void onDone(List<Object> pending, String error);
    }

    private static final class FetchSession {
        Object svc;
        Object listener;
        Method addMethod;
        Method removeMethod;
        final AtomicBoolean done = new AtomicBoolean(false);
        FetchDone cb;
        final Runnable timeout = new Runnable() {
            @Override public void run() {
                Kernel.log("[群邀请] 拉取超时：请求已发出，"
                        + TIMEOUT_MS + "ms 内列表未到达（请求失败类，"
                        + "与「真没有」区分看 [群邀请] 收到通知列表 日志）");
                finish(null, "加载超时，请重试");
            }
        };

        void finish(List<Object> pending, String error) {
            if (!done.compareAndSet(false, true)) return;
            MAIN.removeCallbacks(timeout);
            try {
                if (removeMethod != null && listener != null) {
                    Kernel.call(removeMethod, svc, listener);
                }
            } catch (Throwable ignored) {}
            final List<Object> p = pending;
            final String e = error;
            MAIN.post(new Runnable() {
                @Override public void run() { cb.onDone(p, e); }
            });
        }
    }

    private static void fetch(final FetchDone cb) {
        final FetchSession s = new FetchSession();
        s.cb = cb;
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    Object svc = Kernel.groupApi();
                    if (svc == null) {
                        s.finish(null, "群服务暂不可用");
                        return;
                    }
                    s.svc = svc;
                    // Listener add/remove: 1-arg methods whose
                    // parameter type is IKernelGroupListener.
                    Class<?> c = svc.getClass();
                    java.util.Set<Class<?>> seen =
                            new java.util.HashSet<Class<?>>();
                    while (c != null) {
                        collectListenerMethods(c, s);
                        for (Class<?> itf : c.getInterfaces()) {
                            if (seen.add(itf)) {
                                collectListenerMethods(itf, s);
                            }
                        }
                        c = c.getSuperclass();
                    }
                    if (s.addMethod == null) {
                        s.finish(null, "宿主群服务没有通知监听接口");
                        return;
                    }
                    Class<?> listenerType =
                            s.addMethod.getParameterTypes()[0];
                    s.listener = Proxy.newProxyInstance(
                            listenerType.getClassLoader(),
                            new Class<?>[]{listenerType},
                            new InvocationHandler() {
                                @Override
                                public Object invoke(Object proxy, Method m,
                                                     Object[] args) {
                                    if ("onGroupSingleScreenNotifies"
                                            .equals(m.getName())
                                            && args != null && args.length >= 1) {
                                        // Real signature (host + M2.6):
                                        // (boolean doubt, long
                                        // nextStartSeq, ArrayList) —
                                        // take the List argument
                                        // wherever it sits instead of
                                        // hard-coding an index.
                                        List<?> raw = null;
                                        for (Object a : args) {
                                            if (a instanceof List) {
                                                raw = (List<?>) a;
                                            }
                                        }
                                        if (raw != null) {
                                            ArrayList<Object> pending =
                                                    new ArrayList<Object>();
                                            StringBuilder kinds =
                                                    new StringBuilder();
                                            for (Object msg : raw) {
                                                Object tp = Refl.getField(
                                                        msg, "type");
                                                Object st = Refl.getField(
                                                        msg, "status");
                                                if (kinds.length() > 0) {
                                                    kinds.append(", ");
                                                }
                                                kinds.append(tp).append('/')
                                                        .append(st);
                                                if (isPendingInvite(msg)) {
                                                    pending.add(msg);
                                                }
                                            }
                                            Kernel.log("[群邀请] 收到通知列表 raw="
                                                    + raw.size() + " pending="
                                                    + pending.size()
                                                    + " 明细=[" + kinds + "]");
                                            s.finish(pending, null);
                                        } else {
                                            Kernel.log("[群邀请] onGroupSingleScreenNotifies "
                                                    + "到达但无 List 参数 argc="
                                                    + args.length);
                                        }
                                    }
                                    Class<?> rt = m.getReturnType();
                                    if (rt == boolean.class) return Boolean.FALSE;
                                    if (rt == int.class) return Integer.valueOf(0);
                                    if (rt == long.class) return Long.valueOf(0L);
                                    return null;
                                }
                            });
                    MAIN.postDelayed(s.timeout, TIMEOUT_MS);
                    Kernel.call(s.addMethod, svc, s.listener);
                    Method get = Kernel.findMethod(svc.getClass(),
                            "getSingleScreenNotifies", 4);
                    if (get == null) {
                        s.finish(null, "宿主没有 getSingleScreenNotifies");
                        return;
                    }
                    Class<?> cbType = get.getParameterTypes()[3];
                    Object ocb = Kernel.opCallback(cbType,
                            new Kernel.OpResult() {
                                @Override public void onResult(int code,
                                                               String msg) {
                                    Kernel.log("[群邀请] fetch code=" + code
                                            + " msg=" + msg);
                                    if (code != 0) {
                                        s.finish(null, "读取邀请失败（" + code
                                                + "）：" + (msg == null ? "" : msg));
                                    }
                                }
                            });
                    Kernel.call(get, svc, Boolean.FALSE, Long.valueOf(0L),
                            Integer.valueOf(FETCH_COUNT), ocb);
                } catch (Throwable t) {
                    Kernel.log("[群邀请] fetch 异常: " + t);
                    s.finish(null, "读取邀请失败：" + t.getMessage());
                }
            }
        }, "qqmax125-group-invite").start();
    }

    // Filled by collectListenerMethods (add/remove kept on the
    // session because the pair must come from the same class).
    private static void collectListenerMethods(Class<?> c,
                                               FetchSession s) {
        for (Method m : c.getDeclaredMethods()) {
            Class<?>[] pt = m.getParameterTypes();
            if (pt.length != 1) continue;
            if (!pt[0].getName().contains("IKernelGroupListener")) continue;
            // The add method is the one M2.6 calls m; the remove
            // is u. Obfuscated single letters cannot be told apart
            // by name reliably — M2.6's pair in the host interface
            // is (m = add, u = remove); we take both candidates
            // and prefer exactly those names when present.
            if (m.getName().equals("m")) s.addMethod = m;
            else if (m.getName().equals("u")) s.removeMethod = m;
            else if (s.addMethod == null) s.addMethod = m;
            else if (s.removeMethod == null) s.removeMethod = m;
        }
    }

    /** M2.6 GroupInvitePageKt.isPendingInvite. */
    private static boolean isPendingInvite(Object msg) {
        if (msg == null) return false;
        Object type = Refl.getField(msg, "type");
        Object status = Refl.getField(msg, "status");
        if (type == null || status == null) return false;
        String t = String.valueOf(type);
        if (!t.contains("INVITEDBYMEMBER")
                && !t.contains("INVITEDNEEDADMINISTRATORPASS")) return false;
        if (!String.valueOf(status).contains("KUNHANDLE")) return false;
        Object group = Refl.getField(msg, "group");
        long gc = group == null ? 0 : Refl.getLong(group, "groupCode", 0);
        return gc > 0;
    }

    // ------------------------------------------------ operate

    private static void operate(final Context ctx, final Object msg,
                                final boolean agree) {
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    Object svc = Kernel.groupApi();
                    if (svc == null) {
                        Kernel.toast(ctx, "群服务暂不可用");
                        return;
                    }
                    ClassLoader hcl = svc.getClass().getClassLoader();
                    Object group = Refl.getField(msg, "group");
                    long gc = group == null ? 0
                            : Refl.getLong(group, "groupCode", 0);
                    Class<?> targetCls = Class.forName(
                            "com.tencent.qqnt.kernel.nativeinterface.GroupNotifyTargetMsg",
                            false, hcl);
                    Object target = targetCls.getConstructor().newInstance();
                    Refl.setField(target, "seq",
                            Long.valueOf(Refl.getLong(msg, "seq", 0)));
                    Refl.setField(target, "type", Refl.getField(msg, "type"));
                    Refl.setField(target, "groupCode", Long.valueOf(gc));
                    Refl.setField(target, "postscript", "");
                    Class<?> opCls = Class.forName(
                            "com.tencent.qqnt.kernel.nativeinterface.GroupNotifyOperateMsg",
                            false, hcl);
                    Object op = opCls.getConstructor().newInstance();
                    Refl.setField(op, "operateType",
                            enumConstant(hcl,
                                    "com.tencent.qqnt.kernel.nativeinterface.GroupNotifyOperateType",
                                    agree ? "KAGREE" : "KREFUSE"));
                    Refl.setField(op, "targetMsg", target);
                    Method m = Kernel.findMethod(svc.getClass(),
                            "operateSysNotify", 3);
                    if (m == null) {
                        Kernel.toast(ctx, "宿主没有 operateSysNotify");
                        return;
                    }
                    Class<?> cbType = m.getParameterTypes()[2];
                    Object ocb = Kernel.opCallback(cbType,
                            new Kernel.OpResult() {
                                @Override public void onResult(int code,
                                                               String msg2) {
                                    Kernel.log("[群邀请] operate code=" + code
                                            + " msg=" + msg2);
                                    if (code == 0) {
                                        Kernel.toast(ctx, agree
                                                ? "已同意入群申请" : "已拒绝入群申请");
                                    } else {
                                        Kernel.toast(ctx, "处理失败(" + code + ")："
                                                + (msg2 == null ? "" : msg2));
                                    }
                                }
                            });
                    Kernel.call(m, svc, Boolean.FALSE, op, ocb);
                } catch (Throwable t) {
                    Kernel.log("[群邀请] operate 异常: " + t);
                    Kernel.toast(ctx, "处理失败：" + t.getMessage());
                }
            }
        }, "qqmax125-group-invite-op").start();
    }

    private static Object enumConstant(ClassLoader hcl, String clsName,
                                       String name) throws Exception {
        Class<?> cls = Class.forName(clsName, false, hcl);
        for (Object c : cls.getEnumConstants()) {
            if (name.equals(String.valueOf(c))) return c;
        }
        return null;
    }

    // ------------------------------------------------ panel

    public static void show(final Context ctx) {
        final Dialog dialog = new Dialog(ctx);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        /*
         * 版面统一：改为原版设置页结构
         *   标题栏 20/14/12/10dp，列表左右 20dp，用 weight 占满高度
         * 并去掉底部重复的「关闭」—— 标题栏右上角已有「关闭」，
         * 原版任何设置页都只有一个关闭入口。
         */
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(StdUi.BG);
        root.addView(BackNav.titleBar(ctx, "群邀请处理", true,
                new Runnable() {
                    @Override public void run() { dialog.dismiss(); }
                }));
        final LinearLayout listBox = new LinearLayout(ctx);
        listBox.setOrientation(LinearLayout.VERTICAL);
        listBox.setPadding(StdUi.dp(ctx, 20), 0, StdUi.dp(ctx, 20), StdUi.dp(ctx, 8));
        ScrollView sv = new ScrollView(ctx);
        sv.setFillViewport(true);
        sv.addView(listBox, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams svLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        root.addView(sv, svLp);
        dialog.setContentView(BackNav.wrap(ctx, root, new Runnable() {
            @Override public void run() { dialog.dismiss(); }
        }));

        /* 全屏显示：不设置会让 Dialog 按内容自适应，只占一小块 */
        if (dialog.getWindow() != null) {
            android.view.WindowManager.LayoutParams wlp =
                    dialog.getWindow().getAttributes();
            wlp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            wlp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            dialog.getWindow().setAttributes(wlp);
            dialog.getWindow().setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(StdUi.BG));
        }
        dialog.show();
        setLoading(listBox, ctx, "正在读取…");
        fetch(new FetchDone() {
            @Override public void onDone(List<Object> pending, String error) {
                renderList(ctx, listBox, pending, error, dialog);
            }
        });
    }

    private static void setLoading(LinearLayout box, Context ctx, String s) {
        box.removeAllViews();
        box.addView(M3x.text(ctx, s, M3x.SUB, 14));
    }

    private static void renderList(final Context ctx, LinearLayout box,
                                   List<Object> pending, String error,
                                   final Dialog dialog) {
        box.removeAllViews();
        if (error != null) {
            box.addView(M3x.text(ctx, error, M3x.SUB, 14));
            return;
        }
        if (pending == null || pending.isEmpty()) {
            box.addView(M3x.text(ctx, "暂无待处理的入群邀请/申请", M3x.SUB, 14));
            return;
        }
        for (final Object msg : pending) {
            box.addView(inviteCard(ctx, msg, dialog));
        }
    }

    private static View inviteCard(final Context ctx, final Object msg,
                                   final Dialog dialog) {
        LinearLayout card = M3x.card(ctx);
        card.setPadding(M3x.dp(ctx, 14), M3x.dp(ctx, 12),
                M3x.dp(ctx, 14), M3x.dp(ctx, 12));
        Object group = Refl.getField(msg, "group");
        String gname = group == null ? "" : Refl.getString(group, "groupName");
        long gc = group == null ? 0 : Refl.getLong(group, "groupCode", 0);
        String who = userName(msg);
        String post = Refl.getString(msg, "postscript");
        TextView t = M3x.text(ctx,
                (who.length() > 0 ? who + " 申请加入 " : "入群申请：")
                        + (gname == null || gname.length() == 0
                                ? String.valueOf(gc) : gname),
                M3x.TEXT, 15);
        card.addView(t);
        if (post != null && post.length() > 0) {
            TextView s = M3x.text(ctx, "附言：" + post, M3x.SUB, 12);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = M3x.dp(ctx, 4);
            card.addView(s, lp);
        }
        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setPadding(0, M3x.dp(ctx, 10), 0, 0);
        bar.addView(actionText(ctx, "同意", true, new View.OnClickListener() {
            @Override public void onClick(View v) {
                operate(ctx, msg, true);
                dialog.dismiss();
            }
        }));
        bar.addView(actionText(ctx, "拒绝", false, new View.OnClickListener() {
            @Override public void onClick(View v) {
                operate(ctx, msg, false);
                dialog.dismiss();
            }
        }));
        card.addView(bar);
        return card;
    }

    private static String userName(Object msg) {
        Object u2 = Refl.getField(msg, "user2");
        Object u1 = Refl.getField(msg, "user1");
        String n = u2 == null ? null : Refl.getString(u2, "nickName");
        if (n == null || n.length() == 0) {
            n = u1 == null ? null : Refl.getString(u1, "nickName");
        }
        return n == null ? "" : n;
    }

    private static TextView actionText(Context ctx, String text,
                                       boolean primary,
                                       View.OnClickListener l) {
        TextView b = M3x.text(ctx, text,
                primary ? M3x.PRIMARY : M3x.ERROR, 14);
        b.setClickable(true);
        b.setPadding(M3x.dp(ctx, 10), M3x.dp(ctx, 6),
                M3x.dp(ctx, 10), M3x.dp(ctx, 6));
        b.setOnClickListener(l);
        return b;
    }
}
