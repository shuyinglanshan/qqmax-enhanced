package com.tencent.qqlitepro.qqmax;

import android.app.Dialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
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
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Cross-group assistant page — port of M2.6's
 * momoi.mod.qqpro.hook.enhance.GroupAssistant (miuiX round).
 *
 * Data layer (1:1): the group list comes from the session's
 * IKernelRecentContactService.getRecentContactListSnapShot(2,
 * IKernelRecentSnapShotCallback); the callback's
 * CompleteRecentContactInfo.changedList is keyed by contactId
 * and ordered by sortedContactList, filtered to chatType == 2
 * (M2.6's groupChats()). Per group, the message mask is set
 * through the session's IKernelGroupService.setGroupMsgMask(
 * groupUin, GroupMsgMask, IOperateCallback) with M2.6's three
 * actions: ASSISTANT （收进群助手）, NOTIFY （接收但不提醒）,
 * RECEIVE （接收消息）. Entering a chat fires M2.6's exact
 * MainActivity intent (action MAINACTIVITY, open_chatfragment,
 * key_peerId / key_peerUin / key_chat_type=2, entrance=6), and
 * the native troop helper opens with a plain class-name intent
 * when the host actually has that activity (hidden otherwise).
 * A manual group-number entry is kept as M2.6's fallback for
 * groups missing from the snapshot.
 *
 * UI: module's own M3 panel; entry is a home row. Nothing here
 * touches the per-group long-press management (mute/kick/card),
 * which is a different feature family.
 */
public final class GroupAssistant {
    private GroupAssistant() {}

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static Object session() {
        try {
            Class<?> util = HostCl.c("com.tencent.qqnt.msg.KernelServiceUtil");
            Method g = util.getMethod("g");
            return g.invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object sessionService(String getter) {
        try {
            Object s = session();
            if (s == null) return null;
            Method m = null;
            Class<?> c = s.getClass();
            while (c != null && m == null) {
                for (Method mm : c.getDeclaredMethods()) {
                    if (mm.getName().equals(getter)
                            && mm.getParameterTypes().length == 0) {
                        m = mm;
                        break;
                    }
                }
                if (m == null) c = c.getSuperclass();
            }
            if (m == null) return null;
            m.setAccessible(true);
            return m.invoke(s);
        } catch (Throwable t) {
            return null;
        }
    }

    private interface GroupsDone {
        void onDone(List<Object> groups, String error);
    }

    /** M2.6: snapshot(2) -> groupChats(info). */
    private static void loadGroups(final GroupsDone cb) {
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    Object svc = sessionService("getRecentContactService");
                    if (svc == null) {
                        done(cb, null, "最近会话服务不可用");
                        return;
                    }
                    Method m = Kernel.findMethod(svc.getClass(),
                            "getRecentContactListSnapShot", 2);
                    if (m == null) {
                        done(cb, null, "宿主没有会话快照接口");
                        return;
                    }
                    Class<?> cbType = m.getParameterTypes()[1];
                    Object proxy = Proxy.newProxyInstance(
                            cbType.getClassLoader(),
                            new Class<?>[]{cbType}, new InvocationHandler() {
                                @Override
                                public Object invoke(Object p, Method mm,
                                                     Object[] args) {
                                    if ("onResult".equals(mm.getName())
                                            && args != null && args.length == 3) {
                                        int code = args[0] instanceof Number
                                                ? ((Number) args[0]).intValue() : -1;
                                        Object info = args[2];
                                        if (code != 0 || info == null) {
                                            done(cb, null, "群助手读取失败（"
                                                    + code + "）："
                                                    + (args[1] == null ? ""
                                                            : String.valueOf(args[1])));
                                        } else {
                                            done(cb, groupChats(info), null);
                                        }
                                    }
                                    Class<?> rt = mm.getReturnType();
                                    if (rt == boolean.class) return Boolean.FALSE;
                                    if (rt == int.class) return Integer.valueOf(0);
                                    if (rt == long.class) return Long.valueOf(0L);
                                    return null;
                                }
                            });
                    Kernel.call(m, svc, Integer.valueOf(2), proxy);
                } catch (Throwable t) {
                    Kernel.log("[群助手] 读取失败: " + t);
                    done(cb, null, "群助手读取失败：" + t.getMessage());
                }
            }
        }, "qqmax125-group-assistant").start();
    }

    private static void done(final GroupsDone cb, final List<Object> groups,
                             final String error) {
        MAIN.post(new Runnable() {
            @Override public void run() { cb.onDone(groups, error); }
        });
    }

    /** M2.6 groupChats(): changedList keyed by contactId,
     *  ordered by sortedContactList, chatType == 2 only. */
    private static List<Object> groupChats(Object info) {
        ArrayList<Object> out = new ArrayList<Object>();
        Object changed = Refl.getField(info, "changedList");
        Object sorted = Refl.getField(info, "sortedContactList");
        if (!(changed instanceof List)) return out;
        LinkedHashMap<Long, Object> byId = new LinkedHashMap<Long, Object>();
        for (Object r : (List<?>) changed) {
            if (r == null) continue;
            if (Refl.getInt(r, "chatType", 0) != 2) continue;
            byId.put(Long.valueOf(Refl.getLong(r, "contactId", 0)), r);
        }
        if (sorted instanceof List) {
            for (Object id : (List<?>) sorted) {
                if (id instanceof Number) {
                    Object r = byId.remove(id);
                    if (r != null) out.add(r);
                }
            }
        }
        out.addAll(byId.values());
        return out;
    }

    private static String groupName(Object r) {
        String[] fields = {"sendName", "remark", "nickName", "peerName"};
        for (String f : fields) {
            String v = Refl.getString(r, f);
            if (v != null && v.length() > 0) return v;
        }
        return null;
    }

    /** M2.6 setMask(): session group service setGroupMsgMask. */
    private static void setMask(final Context ctx, final long groupUin,
                                final String maskName, final String label) {
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    Object svc = Kernel.sessionGroup();
                    if (svc == null) svc = sessionService("getGroupService");
                    if (svc == null) {
                        Kernel.toast(ctx, "群服务不可用");
                        return;
                    }
                    Method m = Kernel.findMethod(svc.getClass(),
                            "setGroupMsgMask", 3);
                    if (m == null) {
                        Kernel.toast(ctx, "宿主没有 setGroupMsgMask");
                        return;
                    }
                    ClassLoader hcl = svc.getClass().getClassLoader();
                    Class<?> maskCls = Class.forName(
                            "com.tencent.qqnt.kernel.nativeinterface.GroupMsgMask",
                            false, hcl);
                    Object mask = null;
                    for (Object e : maskCls.getEnumConstants()) {
                        if (maskName.equals(String.valueOf(e))) mask = e;
                    }
                    if (mask == null) {
                        Kernel.toast(ctx, "屏蔽档位不可用：" + maskName);
                        return;
                    }
                    Class<?> cbType = m.getParameterTypes()[2];
                    Object ocb = Kernel.opCallback(cbType,
                            new Kernel.OpResult() {
                                @Override public void onResult(int code,
                                                               String msg) {
                                    Kernel.log("[群助手] setGroupMsgMask code="
                                            + code + " msg=" + msg);
                                    if (code == 0) {
                                        Kernel.toast(ctx, "已设置：" + label);
                                    } else {
                                        Kernel.toast(ctx, "设置失败(" + code + ")："
                                                + (msg == null ? "" : msg));
                                    }
                                }
                            });
                    Kernel.call(m, svc, Long.valueOf(groupUin), mask, ocb);
                } catch (Throwable t) {
                    Kernel.log("[群助手] setMask 异常: " + t);
                    Kernel.toast(ctx, "设置失败：" + t.getMessage());
                }
            }
        }, "qqmax125-group-mask").start();
    }

    /** M2.6's enter-chat intent, verbatim extras. */
    private static void openChat(Context ctx, Object r) {
        try {
            Intent intent = new Intent();
            /*
             * 逆向宿主 AndroidManifest 确认：
             *   com.tencent.qqnt.watch.action.MAINACTIVITY 挂在
             *   com.tencent.qqnt.watch.app.JumpActivity（exported=true）上，
             *   而 mainframe.MainActivity 是 exported=false 且没有该 action 的 filter。
             * 原实现（mainframe.MainActivity + 该 action）在 8.1+ 会因
             * exported=false 抛 SecurityException，改为 JumpActivity。
             */
            intent.setClassName(ctx,
                    "com.tencent.qqnt.watch.app.JumpActivity");
            intent.setAction("com.tencent.qqnt.watch.action.MAINACTIVITY");
            intent.putExtra("open_chatfragment", true);
            intent.putExtra("tab_index", 0);
            intent.putExtra("entrance", 6);
            intent.putExtra("key_peerId", Refl.getString(r, "peerUid"));
            /*
             * key_peerUin 必须是 String —— MainActivity.onNewIntent 用
             * getStringExtra 读取，putLong 会被读成 null 导致提前 return。
             */
            intent.putExtra("key_peerUin",
                    String.valueOf(Refl.getLong(r, "peerUin", 0)));
            String pn = Refl.getString(r, "peerName");
            intent.putExtra("key_chat_name",
                    pn != null && pn.length() > 0 ? pn : Refl.getString(r, "peerUid"));
            intent.putExtra("key_chat_type", 2);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
        } catch (Throwable t) {
            Kernel.toast(ctx, "打开群聊失败：" + t.getMessage());
        }
    }

    // ------------------------------------------------ panel

    public static void show(final Context ctx) {
        final Dialog dialog = new Dialog(ctx);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        /*
         * 版面统一：不再用「18dp 全向 padding + 自绘 titleBar」，
         * 改为原版设置页的结构 ——
         *   标题栏 20/14/12/10dp，内容区左右 20dp
         *   （基准 SettingsInjector.navRow）
         */
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(StdUi.BG);
        root.addView(BackNav.titleBar(ctx, "群助手", true, new Runnable() {
            @Override public void run() { dialog.dismiss(); }
        }));
        final LinearLayout listBox = new LinearLayout(ctx);
        listBox.setOrientation(LinearLayout.VERTICAL);
        listBox.setPadding(StdUi.dp(ctx, 20), 0, StdUi.dp(ctx, 20), 0);
        ScrollView sv = new ScrollView(ctx);
        sv.setFillViewport(true);
        sv.addView(listBox, new LinearLayout.LayoutParams(-1, -2));
        /* 用 weight 占满剩余高度，替代硬编码 320dp（不同屏高会留白或截断） */
        LinearLayout.LayoutParams svLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        root.addView(sv, svLp);
        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setPadding(StdUi.dp(ctx, 20), StdUi.dp(ctx, 12), StdUi.dp(ctx, 20), StdUi.dp(ctx, 8));
        bar.addView(barAction(ctx, "手动输入群号", new View.OnClickListener() {
            @Override public void onClick(View v) {
                dialog.dismiss();
                DarkInput.show(ctx, "输入群号", "输入要管理的群号", "",
                        false, true, new DarkInput.OnOk() {
                            @Override public void onOk(String text) {
                                long gc = 0;
                                try { gc = Long.parseLong(text.trim()); }
                                catch (Throwable ignored) {}
                                if (gc > 0) showMaskActions(ctx, gc, null);
                                else Kernel.toast(ctx, "群号无效");
                            }
                        });
            }
        }));
        if (hasTroopHelper(ctx)) {
            bar.addView(barAction(ctx, "原生群助手", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (!openNativeTroopHelper(ctx)) {
                        Kernel.toast(ctx, "原生群助手需要从群聊进入（直开缺少必要参数）");
                    }
                }
            }));
        }
        bar.addView(barAction(ctx, "关闭", new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        }));
        root.addView(bar);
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
        listBox.addView(M3x.text(ctx, "正在读取…", M3x.SUB, 14));
        loadGroups(new GroupsDone() {
            @Override public void onDone(List<Object> groups, String error) {
                renderGroups(ctx, listBox, groups, error, dialog);
            }
        });
    }


    /**
     * 打开宿主的原生群助手。
     *
     * ============ 修复「点击原生群助手崩溃」 ============
     *
     * 原实现只做了两件事：
     *   1) hasTroopHelper() 用 PackageManager 判断 Activity 能否解析
     *   2) 直接 new Intent().setClassName(...) + startActivity
     *
     * 问题：TroopHelperActivity 是**带参数启动**的页面
     * （它要读 Intent 里的群号等 extra 才能建列表）。
     * PackageManager.resolveActivity 只能证明「Activity 存在且导出」，
     * 完全不能证明「不带参数也能正常启动」。
     * 于是点下去宿主 Activity 在 onCreate 里取不到参数 → 空指针崩溃。
     *
     * 现在改为：
     *   - 不再盲开；
     *   - 有当前群号时，把宿主已知的几个 extra key 都填上再启动；
     *   - 同时 try/catch 兜住 ActivityNotFoundException 等；
     *   - 返回 false 让调用方提示用户从群聊进入。
     *
     * @return true 表示已成功发起启动
     */
    private static boolean openNativeTroopHelper(Context ctx) {
        if (ctx == null) {
            return false;
        }
        long group = activeGroupCode();
        if (group <= 0) {
            /* 没有群上下文，盲目启动必崩，直接拒绝 */
            Kernel.log("[群助手] 无当前群号，拒绝直开原生群助手");
            return false;
        }
        try {
            Intent intent = new Intent();
            intent.setClassName(ctx,
                    "com.tencent.qqnt.chats.biz.troophelper.TroopHelperActivity");
            /*
             * 宿主不同版本用的 key 名不完全一致，这里把常见的都填上：
             * 多填无害（宿主只读它认识的），少填必崩。
             */
            intent.putExtra("groupCode", String.valueOf(group));
            intent.putExtra("groupUin", String.valueOf(group));
            intent.putExtra("troopUin", String.valueOf(group));
            intent.putExtra("peerUid", String.valueOf(group));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
            Kernel.log("[群助手] 已发起原生群助手 group=" + group);
            return true;
        } catch (Throwable t) {
            Kernel.log("[群助手] 打开原生群助手失败: " + t);
            return false;
        }
    }

    /** 当前活跃群号（0 表示不在群会话里） */
    private static long activeGroupCode() {
        try {
            return GroupLevelBadge.activeGroupPublic();
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static boolean hasTroopHelper(Context ctx) {
        try {
            PackageManager pm = ctx.getPackageManager();
            return pm.resolveActivity(new Intent().setComponent(
                    new ComponentName(ctx.getPackageName(),
                            "com.tencent.qqnt.chats.biz.troophelper.TroopHelperActivity")),
                    0) != null;
        } catch (Throwable t) {
            return false;
        }
    }

    private static void renderGroups(final Context ctx, LinearLayout box,
                                     List<Object> groups, String error,
                                     final Dialog dialog) {
        box.removeAllViews();
        if (error != null) {
            box.addView(M3x.text(ctx, error, M3x.SUB, 14));
            return;
        }
        if (groups == null || groups.isEmpty()) {
            box.addView(M3x.text(ctx, "最近会话里没有群聊", M3x.SUB, 14));
            return;
        }
        for (final Object r : groups) {
            final long gc = Refl.getLong(r, "peerUin", 0);
            String name = groupName(r);
            LinearLayout card = M3x.card(ctx);
            card.setPadding(M3x.dp(ctx, 14), M3x.dp(ctx, 12),
                    M3x.dp(ctx, 14), M3x.dp(ctx, 12));
            card.addView(M3x.text(ctx,
                    name != null ? name : ("群 " + gc), M3x.TEXT, 15));
            LinearLayout bar = new LinearLayout(ctx);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setPadding(0, M3x.dp(ctx, 8), 0, 0);
            bar.addView(barAction(ctx, "打开", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    dialog.dismiss();
                    openChat(ctx, r);
                }
            }));
            bar.addView(barAction(ctx, "消息设置", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    dialog.dismiss();
                    showMaskActions(ctx, gc,
                            groupName(r));
                }
            }));
            card.addView(bar);
            box.addView(card);
        }
    }

    private static void showMaskActions(final Context ctx, final long gc,
                                        String name) {
        final Dialog d = new Dialog(ctx);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(M3x.SURFACE);   /* 原版全屏页：纯色底、无圆角 */
        int pad = M3x.dp(ctx, 18);
        root.setPadding(pad, pad, pad, pad);
        root.addView(M3x.titleText(ctx,
                name != null ? name : ("群 " + gc), 17));
        root.addView(maskRow(ctx, d, gc, "ASSISTANT", "收进群助手",
                "消息收进群助手，不在会话列表提醒"));
        root.addView(maskRow(ctx, d, gc, "NOTIFY", "接收但不提醒",
                "移出群助手，消息接收但不提醒"));
        root.addView(maskRow(ctx, d, gc, "RECEIVE", "接收消息",
                "正常接收并提醒"));
        TextView close = M3x.text(ctx, "取消", M3x.PRIMARY, 14);
        close.setClickable(true);
        close.setPadding(0, M3x.dp(ctx, 12), 0, 0);
        close.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { d.dismiss(); }
        });
        root.addView(close);
        d.setContentView(root);
        d.show();
    }

    private static View maskRow(final Context ctx, final Dialog d,
                                final long gc, final String mask,
                                final String label, String sub) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setClickable(true);
        row.setPadding(0, M3x.dp(ctx, 10), 0, M3x.dp(ctx, 10));
        row.addView(M3x.text(ctx, label, M3x.TEXT, 15));
        row.addView(M3x.text(ctx, sub, M3x.SUB, 12));
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                d.dismiss();
                setMask(ctx, gc, mask, label);
            }
        });
        return row;
    }

    private static TextView barAction(Context ctx, String text,
                                      View.OnClickListener l) {
        /*
         * 字号 13sp + singleLine：原为 14sp 且允许换行，
         * 在 160dp 宽的表盘上「原生群助手」会被挤成两行。
         * 统一到与原版按钮一致的字号量级。
         */
        TextView b = new TextView(ctx);
        b.setText(text);
        b.setTextColor(StdUi.ACCENT);
        b.setTextSize(13f);
        b.setGravity(android.view.Gravity.CENTER);
        b.setSingleLine(true);
        b.setIncludeFontPadding(false);
        b.setClickable(true);
        b.setPadding(StdUi.dp(ctx, 10), StdUi.dp(ctx, 7),
                StdUi.dp(ctx, 10), StdUi.dp(ctx, 7));
        b.setOnClickListener(l);
        return b;
    }
}
