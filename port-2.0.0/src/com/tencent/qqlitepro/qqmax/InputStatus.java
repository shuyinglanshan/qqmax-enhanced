package com.tencent.qqlitepro.qqmax;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

/**
 * Peer typing indicator — port of M2.6's
 * momoi.mod.qqpro.hook.enhance.InputStatus (miuiX round).
 *
 * Data layer (1:1 semantics): an IKernelMsgListener registered
 * on the session's IKernelMsgService receives
 * onInputStatusPush(InputStatusInfo); accept() drops pushes
 * from the signed-in account itself, takes the trimmed
 * statusText (40 chars max, "对方正在输入…" when blank), computes
 * the TTL as showTime ?: interval (seconds when < 1000), coerced
 * to [1000, 5000] ms with a 4000 ms default, and stores entries
 * keyed chatType:from:to in a 16-entry map (earliest-expiring
 * evicted). A tick runnable publishes on expiry (+50 ms slack).
 * Observers match an entry when the chatType agrees and either
 * its from or to equals the observed peerUid / peerUin; the
 * visible text is the matching entry with the LATEST expiry.
 * Account changes drop all entries and re-register.
 *
 * Rendering: M2.6's only observe() caller is its own patched
 * RichTitlebar.build, which swaps the title bar's subtitle
 * TextView text while a status is live and restores the saved
 * original afterwards. The module after-hooks the host's
 * RichTitlebar.build(Fragment, ViewGroup, int) — present at the
 * same call sites in this host — and binds an observer to the
 * subtitle TextView in the built tree (the non-title TextView
 * with the largest text size; the original text is saved on
 * first swap and restored when the status clears, and the
 * observer is dropped when the view detaches).
 * Switch: input_status (default on).
 *
 * CHATSTYLE ROUND — the "both directions wrong" retest was
 * audited against M2.6 and the host dex/native truth
 * (research/input-status-chain.md). Headline: the protocol has
 * NO stop push (native aio_input_state carries interval /
 * timeout only; eventType is the activity KIND — 1 typing,
 * 3 recording — not an on/off switch), so expiry is the only
 * clear path and the TTL chain itself was sound. The real
 * porting defects were around it, all fixed below:
 *  D1 unregister() passed the listener Proxy to
 *     removeKernelMsgListener(long) — the host method takes the
 *     long HANDLE returned by addKernelMsgListener. The old
 *     code discarded the handle and its remove call always
 *     threw (swallowed): the listener was NEVER removed, so a
 *     stale listener kept feeding pushes after account switches
 *     and observer teardown. Handle now stored and used.
 *  D3 accept() had lost M2.6's account gate (isLogin &&
 *     currentUin == boundUin); restored — with D1 this was the
 *     main false-display channel.
 *  D4 the self-uid filter read a class-load-frozen snapshot
 *     (SelfContactKt) plus a never-expiring local cache; it now
 *     reads AppRuntime.getCurrentUid() fresh per push, like
 *     M2.6. (from/to are Uids despite the Uin field names —
 *     native proto kStrFromUid/kStrToUid — so the uid leg is
 *     the one that matters.)
 *  D6 the observed peer came from the mutable global
 *     CurrentContactKt singleton at after-hook time; it now
 *     comes from the titlebar Fragment's OWN arguments
 *     (key_bundle_peer_id / key_bundle_chat_type — M2.6's
 *     source), with the singleton as fallback, and peerUin is
 *     looked up in momoi's RecentContacts cache
 *     (RecentContactInfo.peerUin) like M2.6 instead of reading
 *     a peerUin field Contact does not have (it was always 0).
 *  D5 registration had no readiness gate; a failed attempt now
 *     retries on a timer instead of waiting for the next
 *     observe, and D8 publish() schedules its next tick from a
 *     finally block with all delivery on the main thread.
 *  Logging: every push is logged with its raw fields (M2.6 did
 *     the same), plus bind / match / clear-reason lines, so the
 *     next field report can be settled from one screenshot.
 */
public final class InputStatus {
    private InputStatus() {}

    public static final String KEY = "input_status";

    public static boolean enabled() {
        try { return Cfg.getBool(KEY, true); }
        catch (Throwable t) { return true; }
    }

    private static final long DEFAULT_TTL_MS = 4000L;
    private static final long MIN_TTL_MS = 1000L;
    private static final long MAX_TTL_MS = 5000L;
    private static final int MAX_ENTRIES = 16;
    private static final long TICK_SLACK_MS = 50L;
    private static final String FALLBACK_TEXT = "对方正在输入…";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final class Entry {
        int chatType;
        String from;
        String to;
        String text;
        long expiresAt;
    }

    private static final ConcurrentHashMap<String, Entry> ENTRIES =
            new ConcurrentHashMap<String, Entry>();

    public interface Callback {
        /** text == null means "no live status — restore". */
        void onText(String text);
    }

    private static final class Observer {
        int chatType;
        String peerUid;
        String peerUin;
        Callback cb;
        String last;
        boolean delivered;
    }

    private static final CopyOnWriteArrayList<Observer> OBSERVERS =
            new CopyOnWriteArrayList<Observer>();

    private static final Runnable TICK = new Runnable() {
        @Override public void run() { publish(); }
    };

    // ------------------------------------------------ data layer

    private static volatile boolean registered;
    private static volatile String boundUin = "";
    private static Object listenerProxy;
    private static Object msgService;
    /** The long handle returned by addKernelMsgListener —
     *  removeKernelMsgListener takes THIS, not the listener
     *  (D1). -1 = none held. */
    private static volatile long listenerHandle = -1;
    private static int registerRetries;

    private static final Runnable REGISTER_RETRY = new Runnable() {
        @Override public void run() { ensureRegistered(); }
    };

    private static void scheduleRegisterRetry() {
        if (registered || registerRetries >= 10) return;
        registerRetries++;
        Kernel.log("[输入状态] 注册未成，3 秒后重试 (" + registerRetries + "/10)");
        MAIN.removeCallbacks(REGISTER_RETRY);
        MAIN.postDelayed(REGISTER_RETRY, 3000L);
    }

    private static void ensureRegistered() {
        String cur = AccountSwitcher.currentUin();
        if (cur == null) cur = "";
        if (registered && !cur.equals(boundUin)) {
            // Account changed: M2.6 drops everything and
            // re-registers against the new runtime.
            Kernel.log("[输入状态] 账号已切换，重置监听");
            ENTRIES.clear();
            unregister();
        }
        if (registered) return;
        try {
            // Readiness gate (D5): M2.6 waits for the kernel
            // service to report isInit(); when it exists and
            // says no, retry shortly instead of registering
            // against a half-ready proxy.
            try {
                Class<?> util0 = HostCl.c("com.tencent.qqnt.msg.KernelServiceUtil");
                Object ks = util0.getMethod("f").invoke(null);
                if (ks != null) {
                    Method isInit = Kernel.findMethod(ks.getClass(), "isInit", 0);
                    if (isInit != null) {
                        Object v = Kernel.call(isInit, ks);
                        if (Boolean.FALSE.equals(v)) {
                            Kernel.log("[输入状态] 内核未就绪 (isInit=false)");
                            scheduleRegisterRetry();
                            return;
                        }
                    }
                }
            } catch (Throwable ignored) {}
            Class<?> util = HostCl.c("com.tencent.qqnt.msg.KernelServiceUtil");
            Method g = util.getMethod("g");
            Object session = g.invoke(null);
            if (session == null) { scheduleRegisterRetry(); return; }
            Method gms = null;
            Class<?> c = session.getClass();
            while (c != null && gms == null) {
                for (Method mm : c.getDeclaredMethods()) {
                    if (mm.getName().equals("getMsgService")
                            && mm.getParameterTypes().length == 0) {
                        gms = mm;
                        break;
                    }
                }
                if (gms == null) c = c.getSuperclass();
            }
            if (gms == null) { scheduleRegisterRetry(); return; }
            gms.setAccessible(true);
            Object svc = gms.invoke(session);
            if (svc == null) { scheduleRegisterRetry(); return; }
            Method add = Kernel.findMethod(svc.getClass(),
                    "addKernelMsgListener", 1);
            if (add == null) {
                Kernel.log("[输入状态] addKernelMsgListener 未找到");
                return;
            }
            Class<?> listenerType = add.getParameterTypes()[0];
            listenerProxy = Proxy.newProxyInstance(
                    listenerType.getClassLoader(),
                    new Class<?>[]{listenerType}, new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method,
                                             Object[] args) {
                            // Identity methods must behave (D7):
                            // host registries key listeners by
                            // hashCode in places.
                            if ("hashCode".equals(method.getName())) {
                                return Integer.valueOf(
                                        System.identityHashCode(proxy));
                            }
                            if ("equals".equals(method.getName())) {
                                return Boolean.valueOf(args != null
                                        && args.length == 1
                                        && args[0] == proxy);
                            }
                            if ("toString".equals(method.getName())) {
                                return "QQMax125InputStatusListener";
                            }
                            if ("onInputStatusPush".equals(method.getName())
                                    && args != null && args.length == 1
                                    && args[0] != null) {
                                final Object info = args[0];
                                MAIN.post(new Runnable() {
                                    @Override public void run() {
                                        accept(info);
                                    }
                                });
                            }
                            Class<?> rt = method.getReturnType();
                            if (rt == boolean.class) return Boolean.FALSE;
                            if (rt == int.class) return Integer.valueOf(0);
                            if (rt == long.class) return Long.valueOf(0L);
                            return null;
                        }
                    });
            Object handle = Kernel.call(add, svc, listenerProxy);
            listenerHandle = handle instanceof Number
                    ? ((Number) handle).longValue() : -1;
            msgService = svc;
            boundUin = cur;
            registered = true;
            registerRetries = 0;
            Kernel.log("[输入状态] 监听已注册 handle=" + listenerHandle
                    + " uin=" + cur);
        } catch (Throwable t) {
            Kernel.log("[输入状态] 注册监听失败: " + t);
            scheduleRegisterRetry();
        }
    }

    private static void unregister() {
        try {
            if (msgService != null && listenerHandle != -1) {
                Method rm = Kernel.findMethod(msgService.getClass(),
                        "removeKernelMsgListener", 1);
                if (rm != null) {
                    // (long) handle — NOT the listener object (D1).
                    Kernel.call(rm, msgService,
                            Long.valueOf(listenerHandle));
                    Kernel.log("[输入状态] 监听已注销 handle=" + listenerHandle);
                }
            }
        } catch (Throwable t) {
            Kernel.log("[输入状态] 注销监听失败: " + t);
        }
        msgService = null;
        listenerProxy = null;
        listenerHandle = -1;
        registered = false;
    }

    /** M2.6: accept(InputStatusInfo) — plus the account gate
     *  (D3) and fresh self-uid read (D4) the first port dropped,
     *  and the full-field push log M2.6 always had (D17). Runs
     *  on the main thread (the listener posts here). */
    private static void accept(Object info) {
        try {
            if (!enabled()) return;
            int chatType = Refl.getInt(info, "chatType", 0);
            int eventType = Refl.getInt(info, "eventType", 0);
            String from = strField(info, "fromUin");
            String to = strField(info, "toUin");
            String rawText = strField(info, "statusText");
            Kernel.log("[输入状态] push chatType=" + chatType
                    + " eventType=" + eventType + " from=" + from
                    + " to=" + to + " interval="
                    + Refl.getLong(info, "interval", 0) + " showTime="
                    + Refl.getLong(info, "showTime", 0) + " text=" + rawText);
            // Account gate (M2.6): only pushes for the account
            // the listener was registered under count.
            String curUin = AccountSwitcher.currentUin();
            if (curUin != null && curUin.length() > 0
                    && boundUin.length() > 0 && !curUin.equals(boundUin)) {
                Kernel.log("[输入状态] 丢弃：账号门 cur=" + curUin
                        + " bound=" + boundUin);
                return;
            }
            // Self filter: uin leg (dead for C2C uids, kept for
            // group-shaped ids) + uid leg read FRESH from the
            // runtime (D4) — from/to carry Uids (kStrFromUid).
            if (from.length() > 0 && curUin != null
                    && from.equals(curUin)) {
                Kernel.log("[输入状态] 丢弃：自身推送 (uin 命中) from=" + from);
                return;
            }
            String selfUid = currentUidFresh();
            if (from.length() > 0 && selfUid.length() > 0
                    && from.equals(selfUid)) {
                Kernel.log("[输入状态] 丢弃：自身推送 (uid 命中) from=" + from);
                return;
            }
            String raw = rawText;
            String text = raw.trim();
            if (text.length() > 40) text = text.substring(0, 40);
            if (text.length() == 0) text = FALLBACK_TEXT;
            long ttl = ttlMs(info);
            Entry e = new Entry();
            e.chatType = chatType;
            e.from = from;
            e.to = to;
            e.text = text;
            e.expiresAt = SystemClock.elapsedRealtime() + ttl;
            ENTRIES.put(chatType + ":" + from + ":" + to, e);
            while (ENTRIES.size() > MAX_ENTRIES) {
                String worstKey = null;
                long worst = Long.MAX_VALUE;
                for (Map.Entry<String, Entry> en : ENTRIES.entrySet()) {
                    if (en.getValue().expiresAt < worst) {
                        worst = en.getValue().expiresAt;
                        worstKey = en.getKey();
                    }
                }
                if (worstKey == null) break;
                ENTRIES.remove(worstKey);
            }
            publish();
        } catch (Throwable t) {
            Kernel.log("[输入状态] accept 失败: " + t);
        }
    }

    /** M2.6: ttlMs(info) — showTime ?: interval, seconds when
     *  < 1000, coerced to [1000, 5000], default 4000. */
    private static long ttlMs(Object info) {
        long showTime = Refl.getLong(info, "showTime", 0);
        long interval = Refl.getLong(info, "interval", 0);
        long j = showTime > 0 ? showTime : (interval > 0 ? interval : 0);
        if (j <= 0) return DEFAULT_TTL_MS;
        if (j < 1000) j *= 1000;
        if (j < MIN_TTL_MS) j = MIN_TTL_MS;
        if (j > MAX_TTL_MS) j = MAX_TTL_MS;
        return j;
    }

    private static String strField(Object o, String name) {
        String v = Refl.getString(o, name);
        return v == null ? "" : v;
    }

    /**
     * The signed-in account's uid, read FRESH from the app
     * runtime on every push (M2.6: peekAppRuntime()
     * .getCurrentUid()). The first port compared against
     * SelfContactKt's peerUid — a value frozen when that class
     * was loaded, behind a never-expiring local cache (D4).
     * The SelfContact read remains only as a fallback when the
     * runtime call is unavailable.
     */
    private static String currentUidFresh() {
        try {
            Class<?> mq = HostCl.c("mqq.app.MobileQQ");
            Object rt = mq.getMethod("peekAppRuntime").invoke(null);
            if (rt != null) {
                Method m = rt.getClass().getMethod("getCurrentUid");
                Object v = m.invoke(rt);
                if (v != null && String.valueOf(v).length() > 0) {
                    return String.valueOf(v);
                }
            }
        } catch (Throwable ignored) {}
        try {
            Class<?> kt = Class.forName(
                    "momoi.mod.qqpro.hook.action.SelfContactKt",
                    false, HostCl.get());
            Object contact = kt.getMethod("getSelfContact").invoke(null);
            if (contact != null) {
                String v = Refl.getString(contact, "peerUid");
                if (v != null) return v;
            }
        } catch (Throwable ignored) {}
        return "";
    }

    /**
     * M2.6's peerUin source: momoi's RecentContacts cache —
     * RecentContacts.getMap()[peerId].raw.peerUin
     * (RecentContactInfo.peerUin:long). The first port read a
     * peerUin field on Contact, which does not exist in either
     * host build, so the value was always 0 (D2). Best-effort:
     * any failure yields 0 and the uid leg carries the match
     * (from/to are Uids — see the class header).
     */
    private static long recentPeerUin(String peerId) {
        try {
            Class<?> rc = Class.forName(
                    "momoi.mod.qqpro.hook.action.RecentContacts",
                    false, HostCl.get());
            Object instance = null;
            try {
                java.lang.reflect.Field f = rc.getField("INSTANCE");
                instance = f.get(null);
            } catch (Throwable ignored) {}
            if (instance == null) return 0;
            Method getMap = rc.getMethod("getMap");
            Object map = getMap.invoke(instance);
            if (!(map instanceof Map)) return 0;
            Object data = ((Map<?, ?>) map).get(peerId);
            if (data == null) return 0;
            Object raw = Refl.getField(data, "raw");
            if (raw == null) return 0;
            return Refl.getLong(raw, "peerUin", 0);
        } catch (Throwable t) {
            return 0;
        }
    }

    // ------------------------------------------------ observers

    /** M2.6: observe(chatType, peerUid, peerUin, callback);
     *  returns the unregister action. */
    public static Runnable observe(int chatType, String peerUid,
                                   long peerUin, Callback cb) {
        final Observer o = new Observer();
        o.chatType = chatType;
        o.peerUid = peerUid == null ? "" : peerUid;
        o.peerUin = peerUin > 0 ? String.valueOf(peerUin) : "";
        o.cb = cb;
        OBSERVERS.add(o);
        ensureRegistered();
        MAIN.post(new Runnable() {
            @Override public void run() { publishOne(o); }
        });
        return new Runnable() {
            @Override public void run() {
                OBSERVERS.remove(o);
                if (OBSERVERS.isEmpty()) {
                    ENTRIES.clear();
                    unregister();
                }
            }
        };
    }

    /** M2.6: matches(entry, target). */
    private static boolean matches(Entry e, Observer o) {
        if (o.chatType != 0 && e.chatType != 0 && o.chatType != e.chatType) {
            return false;
        }
        if (o.peerUid.length() == 0 && o.peerUin.length() == 0) return false;
        if (o.peerUid.length() > 0
                && (o.peerUid.equals(e.from) || o.peerUid.equals(e.to))) {
            return true;
        }
        return o.peerUin.length() > 0
                && (o.peerUin.equals(e.from) || o.peerUin.equals(e.to));
    }

    /** M2.6: currentText(target, now) — latest-expiring match. */
    private static String currentText(Observer o, long now) {
        Entry best = null;
        for (Entry e : ENTRIES.values()) {
            if (e.expiresAt <= now) continue;
            if (!matches(e, o)) continue;
            if (best == null || e.expiresAt > best.expiresAt) best = e;
        }
        return best == null ? null : best.text;
    }

    private static void publish() {
        long now = SystemClock.elapsedRealtime();
        try {
            // Account-change sweep (M2.6 dropOnAccountChange,
            // D15): a publish under a different account than the
            // listener's drops everything and re-registers.
            String cur = AccountSwitcher.currentUin();
            if (cur != null && cur.length() > 0 && boundUin.length() > 0
                    && !cur.equals(boundUin)) {
                Kernel.log("[输入状态] publish 时发现账号已切换 ("
                        + boundUin + " -> " + cur + ")，清条目重注册");
                ENTRIES.clear();
                for (Observer o : OBSERVERS) publishOne(o, now);
                unregister();
                ensureRegistered();
                return;
            }
            // Expire dead entries, then notify changed observers.
            Iterator<Map.Entry<String, Entry>> it =
                    ENTRIES.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<String, Entry> en = it.next();
                if (en.getValue().expiresAt <= now) {
                    Kernel.log("[输入状态] 清除 条目到期 key=" + en.getKey()
                            + " text=" + en.getValue().text);
                    it.remove();
                }
            }
            for (Observer o : OBSERVERS) publishOne(o, now);
        } finally {
            // The next tick must be scheduled even if a notify
            // above threw (D8) — a broken chain leaves a stale
            // "typing" on screen forever.
            scheduleNext(now);
        }
    }

    private static void publishOne(Observer o) {
        publishOne(o, SystemClock.elapsedRealtime());
    }

    private static void publishOne(Observer o, long now) {
        final String text = currentText(o, now);
        if (o.delivered && (text == null ? o.last == null
                : text.equals(o.last))) return;
        o.delivered = true;
        o.last = text;
        if (text != null) {
            Kernel.log("[输入状态] 显示 peer=" + o.peerUid + "/" + o.peerUin
                    + " chatType=" + o.chatType + " text=" + text);
        } else {
            Kernel.log("[输入状态] 清除 显示恢复 peer=" + o.peerUid + "/"
                    + o.peerUin + "（无存活条目）");
        }
        try { o.cb.onText(text); }
        catch (Throwable t) {
            Kernel.log("[输入状态] observer 异常: " + t);
        }
    }

    private static void scheduleNext(long now) {
        MAIN.removeCallbacks(TICK);
        long next = Long.MAX_VALUE;
        for (Entry e : ENTRIES.values()) {
            if (e.expiresAt > now && e.expiresAt < next) next = e.expiresAt;
        }
        if (next != Long.MAX_VALUE) {
            MAIN.postDelayed(TICK, Math.max(0, next - now) + TICK_SLACK_MS);
        }
    }

    // ------------------------------------------------ rendering

    private static final WeakHashMap<TextView, Runnable> BOUND =
            new WeakHashMap<TextView, Runnable>();
    private static final WeakHashMap<TextView, CharSequence> ORIGINALS =
            new WeakHashMap<TextView, CharSequence>();

    public static void install(ClassLoader cl) {
        try {
            Class<?> cls = HostCl.c("momoi.mod.qqpro.hook.RichTitlebar");
            Method build = null;
            for (Method m : cls.getDeclaredMethods()) {
                Class<?>[] pt = m.getParameterTypes();
                if (m.getName().equals("build") && pt.length == 3
                        && ViewGroup.class.isAssignableFrom(pt[1])) {
                    build = m;
                    break;
                }
            }
            if (build == null) {
                Kernel.log("[输入状态] RichTitlebar.build 未找到，渲染层未装");
                return;
            }
            XposedBridge.hookMethod(build, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    try {
                        if (!enabled()) return;
                        if (p.args != null && p.args.length >= 2
                                && p.args[1] instanceof ViewGroup) {
                            bindTitlebar((ViewGroup) p.args[1],
                                    p.args.length >= 1 ? p.args[0] : null);
                        }
                    } catch (Throwable t) {
                        Kernel.log("[输入状态] bind 异常: " + t);
                    }
                }
            });
            Kernel.log("[输入状态] InputStatus 移植已装载");
        } catch (Throwable t) {
            Kernel.log("[输入状态] install 失败: " + t);
        }
    }

    private static void bindTitlebar(final ViewGroup parent,
                                     Object fragment) {
        // Peer identity: M2.6 reads the titlebar Fragment's OWN
        // arguments (key_bundle_peer_id / key_bundle_chat_type) —
        // the conversation this title bar belongs to. The first
        // port read the mutable global CurrentContactKt
        // singleton at after-hook time instead (D6): if that
        // snapshot still held the PREVIOUS conversation, the
        // observer bound to the wrong peer — the old peer's
        // pushes lit this title bar (false display) while the
        // real peer's never matched (missed display). The
        // singleton remains only as a fallback.
        int chatType = 0;
        String peerUid = "";
        long peerUin = 0;
        String source = "";
        try {
            if (fragment != null) {
                Method ga = fragment.getClass().getMethod("getArguments");
                Object args = ga.invoke(fragment);
                if (args instanceof android.os.Bundle) {
                    android.os.Bundle b = (android.os.Bundle) args;
                    Object pid = b.getString("key_bundle_peer_id");
                    if (pid != null && String.valueOf(pid).length() > 0) {
                        peerUid = String.valueOf(pid);
                    }
                    chatType = b.getInt("key_bundle_chat_type", 0);
                    if (peerUid.length() > 0) source = "Fragment参数";
                }
            }
        } catch (Throwable ignored) {}
        if (peerUid.length() == 0) {
            try {
                Class<?> kt = Class.forName(
                        "momoi.mod.qqpro.hook.action.CurrentContactKt",
                        false, HostCl.get());
                Object contact = kt.getMethod("getCurrentContact").invoke(null);
                if (contact != null) {
                    chatType = Refl.getInt(contact, "chatType", 0);
                    String v = Refl.getString(contact, "peerUid");
                    if (v != null) peerUid = v;
                    if (peerUid.length() > 0) source = "CurrentContact回退";
                }
            } catch (Throwable ignored) {}
        }
        if (peerUid.length() > 0) {
            peerUin = recentPeerUin(peerUid);
        }
        // The data layer registers even when this title bar has
        // no findable subtitle (D14 decoupling): receiving pushes
        // must not depend on the render target being identified.
        ensureRegistered();
        if (peerUid.length() == 0 && peerUin <= 0) {
            Kernel.log("[输入状态] 绑定失败：peer 为空 (来源=" + source + ")");
            return;
        }
        final TextView subtitle = findSubtitle(parent);
        Kernel.log("[输入状态] 绑定会话 chatType=" + chatType
                + " peerUid=" + peerUid + " peerUin=" + peerUin
                + " 来源=" + source + " 副标题=" + (subtitle != null ? "已找到" : "未找到"));
        if (subtitle == null) return;
        Runnable old = BOUND.remove(subtitle);
        if (old != null) old.run();
        final int fChatType = chatType;
        final String fPeerUid = peerUid;
        final long fPeerUin = peerUin;
        Runnable unreg = observe(fChatType, fPeerUid, fPeerUin,
                new Callback() {
                    @Override public void onText(final String text) {
                        MAIN.post(new Runnable() {
                            @Override public void run() {
                                applySubtitle(subtitle, text);
                            }
                        });
                    }
                });
        BOUND.put(subtitle, unreg);
        subtitle.addOnAttachStateChangeListener(
                new View.OnAttachStateChangeListener() {
                    @Override public void onViewAttachedToWindow(View v) {}
                    @Override public void onViewDetachedFromWindow(View v) {
                        Runnable u = BOUND.remove(subtitle);
                        if (u != null) u.run();
                        ORIGINALS.remove(subtitle);
                    }
                });
    }

    private static void applySubtitle(TextView tv, String text) {
        try {
            if (text != null) {
                if (!ORIGINALS.containsKey(tv)) {
                    ORIGINALS.put(tv, tv.getText());
                }
                tv.setText(text);
            } else {
                CharSequence orig = ORIGINALS.get(tv);
                if (orig != null) tv.setText(orig);
            }
        } catch (Throwable ignored) {}
    }

    /**
     * The subtitle is the non-title TextView with the largest
     * text size in the built title bar tree (the title itself is
     * the largest). Fewer than two TextViews — or a tie we cannot
     * break — means we cannot identify it confidently and this
     * build is skipped.
     */
    private static TextView findSubtitle(ViewGroup parent) {
        ArrayList<TextView> all = new ArrayList<TextView>();
        collectTextViews(parent, all, 0);
        if (all.size() < 2) return null;
        TextView title = null;
        float titleSize = -1;
        for (TextView tv : all) {
            float s = tv.getTextSize();
            if (s > titleSize) { titleSize = s; title = tv; }
        }
        TextView sub = null;
        float subSize = -1;
        for (TextView tv : all) {
            if (tv == title) continue;
            float s = tv.getTextSize();
            if (s > subSize) { subSize = s; sub = tv; }
        }
        return sub;
    }

    private static void collectTextViews(View v, ArrayList<TextView> out,
                                         int depth) {
        if (v == null || depth > 8 || out.size() > 40) return;
        if (v instanceof TextView) out.add((TextView) v);
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectTextViews(vg.getChildAt(i), out, depth + 1);
            }
        }
    }
}
