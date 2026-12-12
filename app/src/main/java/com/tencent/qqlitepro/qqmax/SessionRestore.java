package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.content.SharedPreferences;

import java.lang.reflect.Method;

/**
 * 会话恢复：记住离开时会话，系统重建后回到原聊天页。
 *
 * ===== 场景 =====
 *
 * 手表 ROM 内存紧张，后台的 QQ 经常被系统杀掉。
 * 用户重新打开 QQ 后，落点是会话列表首页 ——
 * 而他刚才正在某个聊天里打字。这个功能就是把这一层补回来。
 *
 * ===== 实现 =====
 *
 * 1) 记录「离开时的会话」
 *    用宿主的 momoi.mod.qqpro.hook.action.CurrentContactKt.getCurrentContact()
 *    取当前 Contact（含 chatType / peerUid / peerUin），
 *    在 WatchAIOFragment.onPause 时写进 SharedPreferences。
 *    带一个时间戳：超过 maxAgeMs（默认 30 分钟）就不再恢复，
 *    否则用户隔一晚上打开会突然跳进昨天的聊天，很突兀。
 *
 * 2) 判断「是不是系统重建」
 *    区分两种冷启动：
 *      a) 用户主动点图标 → 正常落首页，不该跳
 *      b) 系统杀进程后用户点「最近任务」恢复 → 应该回原聊天
 *
 *    实际很难精确区分。这里用更朴素的判据：
 *      进程启动后，如果用户**没有主动操作**（没点过会话列表），
 *      且记录的会话还在有效期内 → 恢复它。
 *    为了不打扰，恢复只做一次，且恢复后立刻清标记。
 *
 * 3) 恢复动作
 *    复用 QqKernel.openChatByUid（走 MainActivity.onNewIntent 那条链路），
 *    与临时会话点卡片进聊天是同一套，已验证可用。
 *
 * ===== 为什么不用 Activity 的 savedInstanceState =====
 *
 * 宿主 MainActivity 的 onCreate 里没有把 AIO 参数写进 savedState
 * （逆向确认：onCreate 只做 showSplashView + navController.n(main)），
 * 所以系统重建时拿不到「用户原来在哪个会话」。
 * 只能我们自己落盘记。
 */
public final class SessionRestore {

    private SessionRestore() {
    }

    public static final String KEY = "session_restore";

    private static final String PREF = "qqmax_session_restore";
    private static final String K_UID = "last_peer_uid";
    private static final String K_UIN = "last_peer_uin";
    private static final String K_TYPE = "last_chat_type";
    private static final String K_NAME = "last_peer_name";
    private static final String K_TIME = "last_at";

    /** 超过这个时长就不再恢复（避免隔夜跳转） */
    private static final long MAX_AGE_MS = 30L * 60L * 1000L;

    /** 本次进程是否已经尝试过恢复（每个进程只恢复一次） */
    private static volatile boolean sRestoreTried = false;
    /** 用户是否已经主动操作过（点过列表 / 发过消息） */
    private static volatile boolean sUserActed = false;

    public static boolean enabled() {
        try {
            return Cfg.getBool(KEY, true);
        } catch (Throwable t) {
            return true;
        }
    }

    /** 用户主动操作了 → 取消恢复意图 */
    public static void markUserActed() {
        sUserActed = true;
    }

    /**
     * 记录当前会话（在 WatchAIOFragment.onPause 时调）。
     *
     * 注意：onPause 也会在「切后台」时触发，这正是我们想要的 ——
     * 切后台后被系统杀掉，下次打开就该回到这里。
     */
    public static void rememberCurrentChat() {
        if (!enabled()) {
            return;
        }
        try {
            Context ctx = com.tencent.qqlitepro.util.Ctx.get();
            if (ctx == null) {
                return;
            }
            Object contact = currentContact();
            if (contact == null) {
                return;
            }
            String uid = Refl.getString(contact, "peerUid");
            if (uid == null || uid.trim().isEmpty()) {
                return;
            }
            int type = Refl.getInt(contact, "chatType", 0);
            if (type <= 0) {
                type = 1;
            }
            long uin = Refl.getLong(contact, "peerUin", 0L);
            String name = Refl.getString(contact, "peerName");

            SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
            SharedPreferences.Editor e = sp.edit();
            e.putString(K_UID, uid);
            e.putLong(K_UIN, uin);
            e.putInt(K_TYPE, type);
            e.putString(K_NAME, name == null ? "" : name);
            e.putLong(K_TIME, System.currentTimeMillis());
            e.apply();
            Kernel.log("[会话恢复] 记住 uid=" + uid + " type=" + type
                    + " uin=" + uin + " name=" + name);
        } catch (Throwable t) {
            Kernel.log("[会话恢复] remember 失败: " + t);
        }
    }

    /**
     * 尝试恢复（在宿主列表就绪后调一次）。
     *
     * @return true 表示发起了跳转
     */
    public static boolean tryRestore() {
        if (!enabled() || sRestoreTried) {
            return false;
        }
        sRestoreTried = true;
        if (sUserActed) {
            Kernel.log("[会话恢复] 用户已主动操作，跳过恢复");
            return false;
        }
        try {
            Context ctx = com.tencent.qqlitepro.util.Ctx.get();
            if (ctx == null) {
                return false;
            }
            SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
            String uid = sp.getString(K_UID, "");
            long at = sp.getLong(K_TIME, 0L);
            if (uid == null || uid.isEmpty() || at <= 0L) {
                return false;
            }
            long age = System.currentTimeMillis() - at;
            if (age > MAX_AGE_MS) {
                Kernel.log("[会话恢复] 记录已过期（" + (age / 1000L) + "s），跳过");
                clear(ctx);
                return false;
            }
            long uin = sp.getLong(K_UIN, 0L);
            int type = sp.getInt(K_TYPE, 1);
            String name = sp.getString(K_NAME, "");
            Kernel.log("[会话恢复] 恢复 uid=" + uid + " type=" + type
                    + " uin=" + uin + " 距今=" + (age / 1000L) + "s");
            /*
             * 清掉标记，避免反复跳 ——
             * 一次性消费，恢复失败也不重试。
             */
            clear(ctx);
            boolean ok = com.tencent.qqlitepro.http.QqKernel
                    .openChatByUid(ctx, uid, name, type, uin);
            Kernel.log("[会话恢复] 跳转结果=" + ok);
            return ok;
        } catch (Throwable t) {
            Kernel.log("[会话恢复] restore 失败: " + t);
            return false;
        }
    }

    private static void clear(Context ctx) {
        try {
            ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                    .edit().clear().apply();
        } catch (Throwable ignored) {
        }
    }

    /** 取宿主当前会话 Contact */
    private static Object currentContact() {
        try {
            Class<?> cck = HostCl.c(
                    "momoi.mod.qqpro.hook.action.CurrentContactKt");
            Method get = cck.getDeclaredMethod("getCurrentContact");
            get.setAccessible(true);
            return get.invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }
}
