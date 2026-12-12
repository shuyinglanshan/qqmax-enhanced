package com.tencent.qqlitepro.qqmax;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * 未读数修正（显示修复，不计新增）。
 *
 * ===== 问题 =====
 *
 * 临时会话的未读数是模块**自己数**的：
 *   QqKernel.sTempChatUnread  一张 uid -> count 的表，
 *   靠「新消息到达就 +1」累加，靠「进会话就清零」复位。
 *
 * 这套算法在下面几种情况下会和真实状态脱节：
 *   1) 消息从 PC / 平板端读了 → 本机不知道，数字还挂着
 *   2) 进程被杀期间收到的消息 → 重启后计数从 0 开始，显示偏少
 *   3) 多设备同时在线 → 两边各数一份，加起来不等于真实值
 *   4) 撤回 / 删除消息 → 计数不减
 *
 * 表现就是用户说的「未读数不对」。
 *
 * ===== 修正思路 =====
 *
 * 内核有权威的未读来源（逆向 M2.5 得到）：
 *
 *   IKernelRecentContactService
 *     ├─ getMsgUnreadCount()  -> HashMap<String, Integer>   uid -> 真实未读
 *     ├─ clearMsgUnreadCount(String peerUid, IOperateCallback)
 *     └─ getUnreadDetailsInfos(IKernelRecentGetContactUnreadDetailsCallback)
 *
 * 所以策略是「以内核为准，自己的表只做兜底」：
 *
 *   tempChatUnread(uid) 的返回值改为：
 *     ① 内核 HashMap 里有这个 uid → 用内核的值
 *     ② 内核没有（临时会话可能不在内核最近列表里）→ 用本地表
 *     ③ 两边都没有 → 0
 *
 * 另外提供 syncFromKernel()：进会话列表时调一次，
 * 把内核里有的 uid 全部覆盖进本地表，纠正历史误差。
 *
 * ===== 为什么不去改内核的未读 =====
 *
 * 需求明确是「显示修复，不计新增」—— 也就是只修正**我们看到并显示**的数字，
 * 不改动宿主自己的未读状态（那会影响红点、通知、排序，风险大且不是需求）。
 */
public final class UnreadFixer {

    private UnreadFixer() {
    }

    public static final String KEY = "unread_fix";

    /** 内核未读快照缓存：uid -> count */
    private static volatile Map<String, Integer> sKernelUnread = null;
    /** 上次拉取时间 */
    private static volatile long sLastPullAt = 0L;
    /** 缓存有效期：5 秒内不重复问内核 */
    private static final long CACHE_MS = 5000L;

    public static boolean enabled() {
        try {
            return Cfg.getBool(KEY, true);
        } catch (Throwable t) {
            return true;
        }
    }

    /**
     * 取某会话的「修正后未读数」。
     *
     * 这是对外唯一入口；QqKernel.tempChatUnread 会调它。
     *
     * @param localCount 本地表里数出来的值（兜底用）
     */
    public static int corrected(String peerUid, int localCount) {
        if (!enabled() || peerUid == null || peerUid.isEmpty()) {
            return localCount;
        }
        try {
            Map<String, Integer> k = kernelUnread();
            if (k == null || k.isEmpty()) {
                return localCount;
            }
            /*
             * 内核的 key 可能是 peerUid，也可能是 "chatType_peerUid" 这类复合键。
             * 依次尝试几种形态。
             */
            Integer v = k.get(peerUid);
            if (v == null) {
                v = k.get(peerUid.trim());
            }
            if (v == null) {
                /* 复合键扫描：只要后缀匹配就算 */
                for (Map.Entry<String, Integer> e : k.entrySet()) {
                    String key = e.getKey();
                    if (key != null && (key.endsWith(peerUid)
                            || key.endsWith("_" + peerUid))) {
                        v = e.getValue();
                        break;
                    }
                }
            }
            if (v == null) {
                /*
                 * 内核里没有这条会话 → 说明它不是内核管理的普通会话，
                 * 很可能是真正的「临时会话」，本地计数才是唯一来源。
                 */
                return localCount;
            }
            int kv = v.intValue();
            /*
             * 取较大值：内核刚收到消息但本地还没 +1 时，
             * 用内核值避免「显示 0 其实有 1 条」；
             * 反过来本地有而内核为 0（已读同步延迟）时，
             * 保留本地值避免数字突然跳掉。
             */
            return Math.max(kv, localCount);
        } catch (Throwable t) {
            Kernel.log("[未读修正] corrected 失败: " + t);
            return localCount;
        }
    }

    /** 强制刷新内核未读缓存（进列表、收到消息时调） */
    public static void invalidate() {
        sLastPullAt = 0L;
        sKernelUnread = null;
    }

    /**
     * 把内核未读同步进本地表（纠正历史误差）。
     *
     * @return 同步了多少条
     */
    public static int syncFromKernel() {
        if (!enabled()) {
            return 0;
        }
        try {
            Map<String, Integer> k = kernelUnread();
            if (k == null || k.isEmpty()) {
                return 0;
            }
            int n = 0;
            for (Map.Entry<String, Integer> e : k.entrySet()) {
                String uid = e.getKey();
                if (uid == null || uid.isEmpty()) {
                    continue;
                }
                /* 复合键取最后一段 */
                int us = uid.lastIndexOf('_');
                if (us > 0 && us < uid.length() - 1) {
                    String tail = uid.substring(us + 1);
                    if (tail.length() > 4) {
                        uid = tail;
                    }
                }
                int cnt = e.getValue() == null ? 0 : e.getValue().intValue();
                if (cnt >= 0) {
                    com.tencent.qqlitepro.http.QqKernel
                            .setTempChatUnreadRaw(uid, cnt);
                    n++;
                }
            }
            Kernel.log("[未读修正] 已从内核同步 " + n + " 条未读");
            return n;
        } catch (Throwable t) {
            Kernel.log("[未读修正] syncFromKernel 失败: " + t);
            return 0;
        }
    }

    /** 取内核未读 HashMap（带 5 秒缓存） */
    @SuppressWarnings("unchecked")
    private static Map<String, Integer> kernelUnread() {
        long now = System.currentTimeMillis();
        Map<String, Integer> cached = sKernelUnread;
        if (cached != null && now - sLastPullAt < CACHE_MS) {
            return cached;
        }
        try {
            Object svc = recentContactService();
            if (svc == null) {
                return cached;
            }
            Method m = null;
            for (Method mm : svc.getClass().getMethods()) {
                if ("getMsgUnreadCount".equals(mm.getName())
                        && mm.getParameterTypes().length == 0) {
                    m = mm;
                    break;
                }
            }
            if (m == null) {
                Kernel.log("[未读修正] 内核缺少 getMsgUnreadCount");
                return cached;
            }
            m.setAccessible(true);
            Object r = m.invoke(svc);
            Map<String, Integer> out = new HashMap<String, Integer>();
            if (r instanceof Map) {
                for (Map.Entry<?, ?> e : ((Map<?, ?>) r).entrySet()) {
                    if (e.getKey() == null) {
                        continue;
                    }
                    Object val = e.getValue();
                    if (val instanceof Number) {
                        out.put(String.valueOf(e.getKey()),
                                Integer.valueOf(((Number) val).intValue()));
                    }
                }
            }
            sKernelUnread = out;
            sLastPullAt = now;
            return out;
        } catch (Throwable t) {
            Kernel.log("[未读修正] 拉取内核未读失败: " + t);
            return cached;
        }
    }

    /** 取 IKernelRecentContactService */
    private static Object recentContactService() {
        try {
            Class<?> util = com.tencent.qqlitepro.http.QqKernel
                    .cls("com.tencent.qqnt.msg.KernelServiceUtil");
            if (util == null) {
                return null;
            }
            /*
             * KernelServiceUtil 里取会话服务的方法被混淆成单字母，
             * 按返回类型匹配最稳：返回类型名里带 RecentContactService。
             */
            for (Method m : util.getDeclaredMethods()) {
                if (!java.lang.reflect.Modifier.isStatic(m.getModifiers())
                        || m.getParameterTypes().length != 0) {
                    continue;
                }
                String rt = m.getReturnType().getName();
                if (rt.contains("RecentContactService")) {
                    m.setAccessible(true);
                    Object v = m.invoke(null);
                    if (v != null) {
                        return v;
                    }
                }
            }
            /* 退一步：走 session */
            for (Method m : util.getDeclaredMethods()) {
                if (!java.lang.reflect.Modifier.isStatic(m.getModifiers())
                        || m.getParameterTypes().length != 0) {
                    continue;
                }
                if (!m.getReturnType().getName().contains("Session")) {
                    continue;
                }
                m.setAccessible(true);
                Object session = m.invoke(null);
                if (session == null) {
                    continue;
                }
                for (Method sm : session.getClass().getMethods()) {
                    if (sm.getParameterTypes().length == 0
                            && sm.getReturnType().getName()
                                    .contains("RecentContactService")) {
                        sm.setAccessible(true);
                        Object v = sm.invoke(session);
                        if (v != null) {
                            return v;
                        }
                    }
                }
            }
        } catch (Throwable t) {
            Kernel.log("[未读修正] 取会话服务失败: " + t);
        }
        return null;
    }

    /** 主动清某个会话的内核未读（进会话时调） */
    public static void clearKernelUnread(String peerUid) {
        if (!enabled() || peerUid == null || peerUid.isEmpty()) {
            return;
        }
        try {
            Object svc = recentContactService();
            if (svc == null) {
                return;
            }
            Method m = null;
            for (Method mm : svc.getClass().getMethods()) {
                if ("clearMsgUnreadCount".equals(mm.getName())
                        && mm.getParameterTypes().length == 2) {
                    m = mm;
                    break;
                }
            }
            if (m == null) {
                return;
            }
            Class<?> cbCls = m.getParameterTypes()[1];
            Object cb = java.lang.reflect.Proxy.newProxyInstance(
                    cbCls.getClassLoader(), new Class<?>[]{cbCls},
                    new java.lang.reflect.InvocationHandler() {
                        @Override public Object invoke(Object proxy, Method method, Object[] a) {
                            Class<?> rt = method.getReturnType();
                            if (rt == boolean.class) return Boolean.FALSE;
                            if (rt == int.class) return Integer.valueOf(0);
                            if (rt == long.class) return Long.valueOf(0L);
                            return null;
                        }
                    });
            m.setAccessible(true);
            m.invoke(svc, peerUid, cb);
            invalidate();
            Kernel.log("[未读修正] 已清内核未读 uid=" + peerUid);
        } catch (Throwable t) {
            Kernel.log("[未读修正] 清内核未读失败: " + t);
        }
    }
}
