package com.tencent.qqlitepro.qqmax;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * 本地删除即时生效（NoEviction）。
 *
 * ===== 需求理解 =====
 *
 * 「本地删除」= 只从本机删掉这条消息，不通知服务器、不影响对方。
 * 「即时生效」= 删完列表里立刻消失，不用退出重进。
 * 「NoEviction」= 不能因为列表刷新 / View 复用 / 缓存淘汰，
 *                让已删的消息又冒出来。
 *
 * ===== 三个必须一起做的点 =====
 *
 * 1) 调内核删除
 *    IKernelMsgService.deleteMsg(Contact, ArrayList<Long> msgIds, IOperateCallback)
 *    —— 逆向 M2.5 确认的签名。
 *    只传要删的 msgId，内核会从本地 DB 移除。
 *
 * 2) 删掉模块自己的镜像
 *    MsgCache.mem / recalled / origElements 里都挂着这条消息，
 *    不清的话：
 *      · 防撤回逻辑还认得它 → 可能被「还原」回来
 *      · 长按菜单还能从缓存里取到内容
 *    这就是「删了又冒出来」的主要来源。
 *
 * 3) 记住已删集合（NoEviction 的核心）
 *    宿主的 RecyclerView 会复用 item，重进会话时会重新 bind 历史消息。
 *    如果只是删了 DB 但列表还在内存里，滚动回来仍会显示。
 *    所以维护一个 deletedIds 集合：
 *      · 删除时加入
 *      · 绑定消息时（UiPatcher 的 bind hook）见到就跳过渲染
 *      · 集合有上限（默认 2000）并按插入顺序淘汰，防止无限增长
 */
public final class LocalDelete {

    private LocalDelete() {
    }

    public static final String KEY = "local_delete";

    /** 已删 msgId 上限。超出后按插入顺序淘汰最旧的（避免 OOM） */
    private static final int MAX_DELETED = 2000;

    /**
     * 已删除的 msgId。
     *
     * 用 LinkedHashSet 而不是 HashSet：
     * 需要「按插入顺序淘汰最旧」的能力来保证内存有界。
     * 注意这不是「缓存淘汰已删记录」（那会导致消息复活），
     * 而是淘汰**最久远**的删除记录 —— 那些消息早已不可能被重刷到。
     */
    private static final Set<Long> DELETED = new java.util.LinkedHashSet<Long>() {
        @Override
        public boolean add(Long v) {
            boolean r = super.add(v);
            while (size() > MAX_DELETED) {
                java.util.Iterator<Long> it = iterator();
                if (it.hasNext()) {
                    it.next();
                    it.remove();
                } else {
                    break;
                }
            }
            return r;
        }
    };

    public static boolean enabled() {
        try {
            return Cfg.getBool(KEY, true);
        } catch (Throwable t) {
            return true;
        }
    }

    /** 这条消息是否已被本地删除（渲染时用来拦截） */
    public static boolean isDeleted(long msgId) {
        if (!enabled() || msgId <= 0) {
            return false;
        }
        synchronized (DELETED) {
            return DELETED.contains(Long.valueOf(msgId));
        }
    }

    /**
     * 本地删除一条消息。
     *
     * @param peerUid  会话 uid
     * @param chatType 1 单聊 / 2 群聊
     * @param peerUin  群号或好友 uin
     * @param msgId    要删的消息 id
     * @return true 表示成功
     */
    public static boolean delete(String peerUid, int chatType, long peerUin, long msgId) {
        if (!enabled()) {
            return false;
        }
        if (msgId <= 0) {
            return false;
        }
        /* 1) 先登记，保证就算后面内核调用失败，渲染层也不再显示它 */
        synchronized (DELETED) {
            DELETED.add(Long.valueOf(msgId));
        }
        /* 2) 清模块镜像（防撤回 / 收藏 / 菜单都从这里取） */
        purgeMirror(msgId);
        /* 3) 调内核删除 */
        boolean ok = deleteByKernel(peerUid, chatType, peerUin, msgId);
        Kernel.log("[本地删除] msgId=" + msgId + " 内核=" + (ok ? "成功" : "失败(已拦截渲染)"));
        return ok;
    }

    /** 批量删除 */
    public static int deleteBatch(String peerUid, int chatType, long peerUin,
                                  java.util.Collection<Long> msgIds) {
        if (!enabled() || msgIds == null || msgIds.isEmpty()) {
            return 0;
        }
        int ok = 0;
        for (Long id : msgIds) {
            if (id == null) {
                continue;
            }
            if (delete(peerUid, chatType, peerUin, id.longValue())) {
                ok++;
            }
        }
        return ok;
    }

    /** 清掉模块自己的镜像与缓存，防止「删了又被还原」 */
    private static void purgeMirror(long msgId) {
        try {
            String key = String.valueOf(msgId);
            com.tencent.qqlitepro.cache.MsgCache cache =
                    com.tencent.qqlitepro.cache.MsgCache.get();
            cache.forget(key);
            Kernel.log("[本地删除] 已清镜像 " + key);
        } catch (Throwable t) {
            Kernel.log("[本地删除] 清镜像失败: " + t);
        }
    }

    /** 真正调内核删 */
    private static boolean deleteByKernel(String peerUid, int chatType,
                                          long peerUin, long msgId) {
        try {
            Object svc = com.tencent.qqlitepro.http.QqKernel.nativeKernelMsgService();
            if (svc == null) {
                svc = com.tencent.qqlitepro.http.QqKernel.kernelMsgService();
            }
            if (svc == null) {
                return false;
            }
            Class<?> cc = com.tencent.qqlitepro.http.QqKernel
                    .cls("com.tencent.qqnt.kernel.nativeinterface.Contact");
            if (cc == null) {
                return false;
            }
            Object contact = cc.newInstance();
            com.tencent.qqlitepro.http.QqKernel.safeSetIntField(contact, "chatType", chatType);
            com.tencent.qqlitepro.http.QqKernel.safeSetLongField(contact, "peerUin", peerUin);
            com.tencent.qqlitepro.http.QqKernel.safeSetLongField(contact, "peerId", peerUin);
            try {
                de.robv.android.xposed.XposedHelpers.setObjectField(contact, "peerUid",
                        peerUid == null ? "" : peerUid);
                de.robv.android.xposed.XposedHelpers.setObjectField(contact, "guildId", "");
            } catch (Throwable ignored) {
            }

            ArrayList<Long> ids = new ArrayList<Long>();
            ids.add(Long.valueOf(msgId));

            Method target = null;
            for (Method m : svc.getClass().getMethods()) {
                if ("deleteMsg".equals(m.getName())
                        && m.getParameterTypes().length == 3
                        && m.getParameterTypes()[0] == cc) {
                    target = m;
                    break;
                }
            }
            if (target == null) {
                Kernel.log("[本地删除] 内核缺少 deleteMsg");
                return false;
            }
            Class<?> cbCls = target.getParameterTypes()[2];
            Object cb = java.lang.reflect.Proxy.newProxyInstance(
                    cbCls.getClassLoader(), new Class<?>[]{cbCls},
                    new java.lang.reflect.InvocationHandler() {
                        @Override public Object invoke(Object proxy, Method method, Object[] a) {
                            try {
                                if ("onResult".equals(method.getName())
                                        && a != null && a.length >= 2) {
                                    Kernel.log("[本地删除] 内核回调 code=" + a[0]
                                            + " msg=" + a[1]);
                                }
                            } catch (Throwable ignored) {
                            }
                            Class<?> rt = method.getReturnType();
                            if (rt == boolean.class) return Boolean.FALSE;
                            if (rt == int.class) return Integer.valueOf(0);
                            if (rt == long.class) return Long.valueOf(0L);
                            return null;
                        }
                    });
            target.setAccessible(true);
            target.invoke(svc, contact, ids, cb);
            return true;
        } catch (Throwable t) {
            Kernel.log("[本地删除] 内核删除失败: " + t);
            return false;
        }
    }

    /** 测试用 / 恢复用：清掉删除标记 */
    public static void forget(long msgId) {
        synchronized (DELETED) {
            DELETED.remove(Long.valueOf(msgId));
        }
    }

    /** 当前已记录多少条删除 */
    public static int deletedCount() {
        synchronized (DELETED) {
            return DELETED.size();
        }
    }
}
