package com.tencent.qqlitepro.qqmax;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * QQ-account (host login) multi-account switching, ported from the
 * recipe WearQQ Next 1.8.3 uses on the newer watch host (its lh6
 * coroutine), re-checked line by line against THIS host's framework
 * signatures (work/smali2 + work/smali3):
 *
 *   MsfSdkUtils.addSimpleAccount(String)            — static, String API
 *   MsfSdkUtils.updateSimpleAccount(String, boolean)
 *   MsfSdkUtils.getLoginedAccountList()             — List<SimpleAccount>
 *   MsfSdkUtils.delSimpleAccount(String)
 *   SimpleAccount.getUin() / setUin(String)
 *   SimpleAccount.setLoginProcess(String)
 *   SimpleAccount.setAttribute(String, String) / getAttribute(String, String)
 *   SimpleAccount.isLogined()
 *   MobileQQ.getMobileQQ()                          — static singleton
 *   MobileQQ.setLastLoginUin(String)
 *   MobileQQ.setSortAccountList(List)
 *   MobileQQ.createNewRuntime(SimpleAccount, boolean, boolean, int, String)
 *   MobileQQ.peekAppRuntime() -> AppRuntime.getCurrentAccountUin()
 *
 * The host's MsfSdkUtils account store is file based (u_<uin>_t/_f
 * marker files): addSimpleAccount creates the marker when missing,
 * updateSimpleAccount(uin, true) flips it to the logged-in state.
 * Nothing here stores or reads tickets — the switch only re-points
 * the framework's own account store and asks MobileQQ to build a new
 * runtime for the target account, exactly like lh6 does:
 *
 *   addSimpleAccount(uin); updateSimpleAccount(uin, true);
 *   list = getLoginedAccountList(); target = find-or-append(list, uin);
 *   target.setLoginProcess(pkg); target.setAttribute("_isLogined","true");
 *   target.setAttribute("_loginedProcess", pkg);
 *   target.setAttribute("_loginTime", String.valueOf(now));
 *   mqq.setLastLoginUin(uin); mqq.setSortAccountList(list);
 *   mqq.createNewRuntime(target, true, true, 1, null);
 *   then poll AppRuntime.getCurrentAccountUin() until it flips.
 *
 * Everything is reflective (the mod dex has no compile-time link to
 * mqq.app / MsfSdkUtils) and every step is wrapped so a failure is
 * reported to the caller instead of crashing the host.
 */
public final class AccountSwitcher {
    private AccountSwitcher() {}

    /** Progress callbacks; always invoked on the switch worker thread. */
    public interface Progress {
        void onProgress(String text);
        void onDone(boolean ok, String message);
    }

    /** One row of the host's logged-in account store. */
    public static final class AccountInfo {
        /** The host SimpleAccount instance. */
        public final Object account;
        public final String uin;
        /** The store's logged-in flag for this account. */
        public final boolean logined;
        /** _loginTime attribute, epoch millis (0 when unknown). */
        public final long loginTime;

        AccountInfo(Object account, String uin, boolean logined, long loginTime) {
            this.account = account;
            this.uin = uin;
            this.logined = logined;
            this.loginTime = loginTime;
        }
    }

    private static final String PKG_FALLBACK = "com.tencent.qqlite";

    // ---------- reflection plumbing ----------

    private static Class<?> msfUtils() throws Throwable {
        return HostCl.c("com.tencent.mobileqq.msf.sdk.MsfSdkUtils");
    }

    private static Class<?> mobileQQClass() throws Throwable {
        return HostCl.c("mqq.app.MobileQQ");
    }

    private static Class<?> simpleAccountClass() throws Throwable {
        return HostCl.c("com.tencent.qphone.base.remote.SimpleAccount");
    }

    private static Method pub(Class<?> cls, String name, Class<?>... params) throws Throwable {
        Method m = cls.getMethod(name, params);
        m.setAccessible(true);
        return m;
    }

    /** Invokes and unwraps InvocationTargetException so callers see the real cause. */
    private static Object invoke(Method m, Object receiver, Object... args) throws Throwable {
        try {
            return m.invoke(receiver, args);
        } catch (InvocationTargetException e) {
            throw e.getCause() != null ? e.getCause() : e;
        }
    }

    private static String describe(Throwable t) {
        String msg = t.getMessage();
        return t.getClass().getSimpleName() + (msg != null && msg.length() > 0 ? ": " + msg : "");
    }

    // ---------- account store ----------

    /**
     * All accounts in the host's logged-in store, de-duplicated by uin
     * (the store merges several on-disk generations; a logged-in entry
     * wins over a stale logged-out one for the same uin).
     */
    public static List<AccountInfo> listAccounts() throws Throwable {
        Object raw = invoke(pub(msfUtils(), "getLoginedAccountList"), null);
        Map<String, AccountInfo> byUin = new LinkedHashMap<String, AccountInfo>();
        if (raw instanceof List) {
            for (Object acc : (List<?>) raw) {
                if (acc == null) continue;
                String uin = accountUin(acc);
                if (uin == null || uin.length() == 0) continue;
                boolean logined = accountLogined(acc);
                long lt = 0;
                try { lt = Long.parseLong(accountAttr(acc, "_loginTime", "0")); }
                catch (Throwable ignored) {}
                AccountInfo prev = byUin.get(uin);
                if (prev == null || (logined && !prev.logined)) {
                    byUin.put(uin, new AccountInfo(acc, uin, logined, lt));
                }
            }
        }
        return new ArrayList<AccountInfo>(byUin.values());
    }

    /** Removes one account's login record from the host store. */
    public static void deleteAccount(String uin) throws Throwable {
        invoke(pub(msfUtils(), "delSimpleAccount", String.class), null, uin);
        StageLog.s("AccountSwitcher deleted account ****" + WebAccounts.tail4(uin));
    }

    private static String accountUin(Object acc) {
        try {
            Object v = invoke(pub(acc.getClass(), "getUin"), acc);
            if (v instanceof String && ((String) v).length() > 0) return (String) v;
        } catch (Throwable ignored) {}
        String a = accountAttr(acc, "_uin", "");
        return a != null && a.length() > 0 ? a : null;
    }

    private static boolean accountLogined(Object acc) {
        try {
            Object v = invoke(pub(acc.getClass(), "isLogined"), acc);
            if (v instanceof Boolean) return ((Boolean) v).booleanValue();
        } catch (Throwable ignored) {}
        return "true".equals(accountAttr(acc, "_isLogined", ""));
    }

    private static String accountAttr(Object acc, String key, String def) {
        try {
            Object v = invoke(pub(acc.getClass(), "getAttribute",
                    String.class, String.class), acc, key, def);
            return v instanceof String ? (String) v : def;
        } catch (Throwable ignored) {
            return def;
        }
    }

    // ---------- current account ----------

    private static Object mobileQQ() throws Throwable {
        Class<?> cls = mobileQQClass();
        try {
            Object v = invoke(pub(cls, "getMobileQQ"), null);
            if (v != null) return v;
        } catch (Throwable ignored) {}
        return cls.getField("sMobileQQ").get(null);
    }

    /** The uin the live AppRuntime is running as; "" when unavailable. */
    public static String currentUin() {
        try {
            Object mqq = mobileQQ();
            if (mqq == null) return "";
            Object rt = invoke(pub(mqq.getClass(), "peekAppRuntime"), mqq);
            if (rt == null) return "";
            Object u = invoke(pub(rt.getClass(), "getCurrentAccountUin"), rt);
            return u instanceof String ? (String) u : "";
        } catch (Throwable t) {
            return "";
        }
    }

    private static String packageName(Object mqq) {
        try {
            Object v = invoke(pub(mqq.getClass(), "getPackageName"), mqq);
            if (v instanceof String && ((String) v).length() > 0) return (String) v;
        } catch (Throwable ignored) {}
        return PKG_FALLBACK;
    }

    // ---------- switching ----------

    /** Starts the switch on a worker thread; callbacks fire on that thread. */
    public static void switchTo(final AccountInfo target, final Progress cb) {
        new Thread(new Runnable() {
            @Override public void run() { doSwitch(target, cb); }
        }, "qqmax-acct-switch").start();
    }

    private static void doSwitch(AccountInfo target, Progress cb) {
        final String uin = target.uin;
        try {
            StageLog.s("AccountSwitcher switch begin ****" + WebAccounts.tail4(uin));
            progress(cb, "正在切换到账号 " + uin + " …");

            Object mqq = mobileQQ();
            if (mqq == null) {
                done(cb, false, "切换失败：MobileQQ 未就绪");
                return;
            }
            String pkg = packageName(mqq);

            // 1) Mark the account logged-in in the framework store.
            //    lh6 wraps exactly these two calls in a failure-tolerant
            //    block and proceeds either way; do the same.
            try {
                Class<?> msf = msfUtils();
                invoke(pub(msf, "addSimpleAccount", String.class), null, uin);
                invoke(pub(msf, "updateSimpleAccount", String.class, boolean.class),
                        null, uin, Boolean.TRUE);
                StageLog.s("AccountSwitcher store marked logined");
            } catch (Throwable t) {
                StageLog.s("AccountSwitcher store mark failed: " + describe(t));
            }

            // 2) Fresh account list; find the target in it (fall back to
            //    the caller's instance, then to a brand-new record).
            List<Object> sorted = new ArrayList<Object>();
            Object targetAcc = null;
            try {
                Object raw = invoke(pub(msfUtils(), "getLoginedAccountList"), null);
                if (raw instanceof List) {
                    for (Object acc : (List<?>) raw) {
                        if (acc == null) continue;
                        sorted.add(acc);
                        if (targetAcc == null && uin.equals(accountUin(acc))) {
                            targetAcc = acc;
                        }
                    }
                }
            } catch (Throwable t) {
                StageLog.s("AccountSwitcher list reload failed: " + describe(t));
            }
            if (targetAcc == null) targetAcc = target.account;
            if (targetAcc == null) {
                targetAcc = simpleAccountClass()
                        .getDeclaredConstructor().newInstance();
                invoke(pub(targetAcc.getClass(), "setUin", String.class), targetAcc, uin);
            }
            if (!sorted.contains(targetAcc)) sorted.add(targetAcc);

            // 3) The lh6 attribute recipe on the target record.
            Class<?> accCls = targetAcc.getClass();
            invoke(pub(accCls, "setLoginProcess", String.class), targetAcc, pkg);
            invoke(pub(accCls, "setAttribute", String.class, String.class),
                    targetAcc, "_isLogined", "true");
            invoke(pub(accCls, "setAttribute", String.class, String.class),
                    targetAcc, "_loginedProcess", pkg);
            invoke(pub(accCls, "setAttribute", String.class, String.class),
                    targetAcc, "_loginTime",
                    String.valueOf(System.currentTimeMillis()));
            StageLog.s("AccountSwitcher attributes set");

            // 4) Point the framework at the target and build its runtime.
            Class<?> mqqCls = mqq.getClass();
            invoke(pub(mqqCls, "setLastLoginUin", String.class), mqq, uin);
            invoke(pub(mqqCls, "setSortAccountList", List.class), mqq, sorted);
            progress(cb, "正在启动目标账号运行时 …");
            invoke(pub(mqqCls, "createNewRuntime", simpleAccountClass(),
                            boolean.class, boolean.class, int.class, String.class),
                    mqq, targetAcc, Boolean.TRUE, Boolean.TRUE,
                    Integer.valueOf(1), null);
            StageLog.s("AccountSwitcher createNewRuntime returned");

            // 5) Poll until the live runtime reports the target uin.
            progress(cb, "等待目标账号运行时 …");
            long deadline = System.currentTimeMillis() + 20000;
            while (System.currentTimeMillis() < deadline) {
                if (uin.equals(currentUin())) {
                    StageLog.s("AccountSwitcher switch ok ****" + WebAccounts.tail4(uin));
                    done(cb, true, "已切换到账号 " + uin);
                    return;
                }
                try { Thread.sleep(300); } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    done(cb, false, "切换被中断");
                    return;
                }
            }
            String now = currentUin();
            StageLog.s("AccountSwitcher switch timeout, current="
                    + (now.length() == 0 ? "?" : "****" + WebAccounts.tail4(now)));
            done(cb, false, "切换未完成：等待超时，当前仍是账号 "
                    + (now.length() == 0 ? "未知" : now));
        } catch (Throwable t) {
            StageLog.s("AccountSwitcher switch failed: " + describe(t));
            done(cb, false, "切换失败：" + describe(t));
        }
    }

    // ---------- add account: the host's own login page ----------

    /** R.id.nav_host_fragment in the host's resources. */
    private static final int NAV_HOST_VIEW_ID = 0x7e0905a1;

    private static Activity unwrapActivity(Context ctx) {
        Context c = ctx;
        for (int i = 0; i < 12 && c != null; i++) {
            if (c instanceof Activity) return (Activity) c;
            if (c instanceof ContextWrapper) {
                c = ((ContextWrapper) c).getBaseContext();
            } else {
                return null;
            }
        }
        return null;
    }

    /**
     * Opens the host's login graph on the main NavController, replaying
     * exactly what MainActivity does for kick intents (MainActivity.smali
     * ~1620): WatchPicElementExtKt.a0(activity, R.id.nav_host_fragment)
     * -> QRoute.api(ILoginApi).getNavGraphId() -> NavController.n(id, null),
     * where n(int, Bundle) is this build's setGraph (verified in
     * androidx/navigation/NavController.smali: it inflates the graph,
     * pops the old one and installs the new one).
     *
     * While an account is logged in, the graph's start destination
     * (LoginEntryPointFragment) sees the first stored account logined
     * and routes to the "qq_login_without_state" page — the host's
     * fresh-login page — so a NEW account can be logged in without
     * logging the current one out; on success its SimpleAccount lands
     * in the MSF store automatically and the login flow navigates to
     * the main page as the new account.
     *
     * Returns false (UI untouched) when any step is unavailable, e.g.
     * the current context does not belong to the nav-host activity.
     */
    public static boolean openLoginPage(Context ctx) {
        try {
            Activity act = unwrapActivity(ctx);
            if (act == null) {
                StageLog.s("AccountSwitcher openLoginPage: no activity in ctx");
                return false;
            }
            Class<?> ext = HostCl.c("WatchPicElementExtKt");
            Method a0 = ext.getMethod("a0", Activity.class, int.class);
            Object nav = invoke(a0, null, act, Integer.valueOf(NAV_HOST_VIEW_ID));
            if (nav == null) {
                StageLog.s("AccountSwitcher openLoginPage: no NavController");
                return false;
            }
            Class<?> loginApiCls =
                    HostCl.c("com.tencent.qqnt.account.login.api.ILoginApi");
            Class<?> qroute = HostCl.c("com.tencent.mobileqq.qroute.QRoute");
            Object api = invoke(qroute.getMethod("api", Class.class), null, loginApiCls);
            if (api == null) {
                StageLog.s("AccountSwitcher openLoginPage: no ILoginApi");
                return false;
            }
            Object gid = invoke(loginApiCls.getMethod("getNavGraphId"), api);
            if (!(gid instanceof Integer)) return false;
            Method setGraph = nav.getClass().getMethod("n", int.class, Bundle.class);
            invoke(setGraph, nav, gid, null);
            StageLog.s("AccountSwitcher login graph opened");
            return true;
        } catch (Throwable t) {
            StageLog.s("AccountSwitcher openLoginPage failed: " + describe(t));
            return false;
        }
    }

    /**
     * The host's own logout: AppRuntime.logout(true) — the exact call
     * the self page's 退出帐号 confirm makes
     * (SelfLogoutFragment$onCreate$2.smali). The account's record
     * stays in the MSF store, so it can be switched back to later.
     */
    public static boolean hostLogout() {
        try {
            Object mqq = mobileQQ();
            if (mqq == null) return false;
            Object rt = invoke(pub(mqq.getClass(), "peekAppRuntime"), mqq);
            if (rt == null) return false;
            invoke(pub(rt.getClass(), "logout", boolean.class), rt, Boolean.TRUE);
            StageLog.s("AccountSwitcher host logout done");
            return true;
        } catch (Throwable t) {
            StageLog.s("AccountSwitcher host logout failed: " + describe(t));
            return false;
        }
    }

    // ---------- process restart ----------

    /**
     * Schedules a relaunch of the app through AlarmManager ~1.6s from
     * now, then kills this process after a short delay so the status
     * line / toast can render first. A cold start rebuilds every page
     * (conversation list included) for whatever account the framework
     * store then points at — the old host UI does not follow a bare
     * runtime switch on its own. Returns false when the relaunch
     * could not be scheduled (caller should ask for a manual restart);
     * in that case the process is left running.
     */
    public static boolean restartApp(Context ctx) {
        try {
            if (ctx == null) return false;
            Context app = ctx.getApplicationContext();
            if (app == null) app = ctx;
            PackageManager pm = app.getPackageManager();
            Intent intent = pm != null
                    ? pm.getLaunchIntentForPackage(PKG_FALLBACK) : null;
            if (intent == null) {
                // JumpActivity is the LAUNCHER entry; address it directly.
                intent = new Intent(Intent.ACTION_MAIN);
                intent.setClassName(PKG_FALLBACK,
                        "com.tencent.qqnt.watch.app.JumpActivity");
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            PendingIntent pi = PendingIntent.getActivity(app, 0x2468, intent,
                    PendingIntent.FLAG_CANCEL_CURRENT
                            | PendingIntent.FLAG_IMMUTABLE);
            AlarmManager am =
                    (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return false;
            long at = System.currentTimeMillis() + 1600;
            try {
                am.setExact(AlarmManager.RTC_WAKEUP, at, pi);
            } catch (Throwable t) {
                am.set(AlarmManager.RTC_WAKEUP, at, pi);
            }
            StageLog.s("AccountSwitcher restart scheduled");
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override public void run() {
                    try { Process.killProcess(Process.myPid()); }
                    catch (Throwable ignored) {}
                }
            }, 600);
            return true;
        } catch (Throwable t) {
            StageLog.s("AccountSwitcher restart failed: " + describe(t));
            return false;
        }
    }

    private static void progress(Progress cb, String text) {
        if (cb == null) return;
        try { cb.onProgress(text); } catch (Throwable ignored) {}
    }

    private static void done(Progress cb, boolean ok, String message) {
        if (cb == null) return;
        try { cb.onDone(ok, message); } catch (Throwable ignored) {}
    }
}
