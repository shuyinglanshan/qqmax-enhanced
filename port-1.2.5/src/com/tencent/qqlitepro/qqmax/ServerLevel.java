package com.tencent.qqlitepro.qqmax;

import android.os.Handler;
import android.os.Looper;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Group member level, SINGLE SOURCE (1.2.5 server-level rework).
 *
 * lan's order: delete the whole multi-source apparatus (web
 * overlay, kernel local fallback, persisted confirmed cache,
 * LV1 trust rules, confirmation sweep) and use the server value
 * directly. This class is the entire replacement:
 *
 *  - The ONLY data source is the kernel extension interface
 *    IKernelGroupService.getMemberExtInfo, queried with a
 *    MemberExtInfoFilter asking for the memberLevelInfo block
 *    (the server's own per-member level / point / activeDay /
 *    specialTitle — the same record the phone client's member
 *    profile renders, no CK needed).
 *  - Whatever the server returns is what the badge and the
 *    detail dialog show. No max-merging, no compensation, no
 *    second source. If the server returns nothing for a member,
 *    there is NO level: no badge, and the dialog says
 *    「服务器未返回等级」.
 *  - The only state kept is a thin in-memory cache (results of
 *    this process, keyed by group + uin, plus the uid->uin
 *    mapping taught by callers that hold both) so a group visit
 *    does not re-ask for the same members on every cell bind.
 *    Nothing is persisted; a process restart clears everything.
 *  - Fetch triggers: entering a group / binding a message asks
 *    once for the members seen so far (ensureFetch); opening
 *    the long-press detail asks once more for that member
 *    (fetchUins, forced).
 *
 * REGRESSION REWORK (this round): the first shipped version of
 * this class could die permanently and silently on the first
 * transient failure, which presented as "no badge anywhere":
 *  - extUnavailable was a PERMANENT latch: one cold-start miss
 *    (kernel group service not ready at the first cell bind)
 *    disabled the ext source for the whole process. It is now
 *    a 60s cooldown, and only structural absence (no service /
 *    no method / no callback) engages it — timeouts and server
 *    error codes never latch anything.
 *  - Members were marked "asked" BEFORE the call, so a failed
 *    or timed-out batch was never retried by ensureFetch.
 *    Members are now marked asked only after a code==0
 *    callback; failures stay retryable (15s per-group throttle
 *    against hammering).
 *  - A callback arriving after the pump's 10s wait was thrown
 *    away. The callback now writes parsed results into the
 *    cache itself, whenever it arrives.
 *  - Every stage logs under [群等级]: trigger, request sent,
 *    callback raw code/count, per-item values, cache writes —
 *    one logcat excerpt settles any future dispute about which
 *    stage broke.
 *
 * TRIO2 REWORK: the ext service is now reached the way M2.6
 * reaches it (session route Kernel.sessionGroup() primary,
 * nativeGroup() fallback — the parse layer and the request
 * recipe were re-verified field by field against M2.6's
 * structures and were already identical); every ext answer is
 * also kept RAW per group (level-0 rows included) with the
 * pipeline state, and MemberLevel's dialog prints it via
 * diag() — lan's screenshot of the dialog now settles what
 * the server returned, no logcat needed. Opening a group
 * conversation primes the cache (primeGroup: member identity
 * enumeration + full ext fetch) instead of waiting for new
 * message cells to bind.
 */
public final class ServerLevel {
    private ServerLevel() {}

    /** One server answer for one member. */
    public static final class Item {
        public long uin;
        public int level;        // server memberLevelInfo.level (> 0)
        public long point = -1;  // server memberLevelInfo.point
        public String title;     // specialTitle, may be null
        public String nick;      // nickName, may be null
    }

    private static final class GroupData {
        final HashMap<Long, Item> results = new HashMap<Long, Item>();
        final HashMap<String, Long> uidToUin = new HashMap<String, Long>();
        final LinkedHashSet<Long> known = new LinkedHashSet<Long>();
        final HashSet<Long> asked = new HashSet<Long>();
        final LinkedHashSet<Long> pending = new LinkedHashSet<Long>();
        final ArrayList<Runnable> waiters = new ArrayList<Runnable>();
        boolean fetching;
        long lastFailAt;
        // ---- trio2 diagnostics (shown in the detail dialog so a
        // screenshot settles the ext question without logcat) ----
        /** Every row of the latest ext answers, INCLUDING level 0
         *  rows that results[] deliberately drops. */
        final HashMap<Long, Item> raw = new HashMap<Long, Item>();
        /** 0 = never asked, 1 = request sent awaiting callback,
         *  2 = last callback code==0, 3 = last callback error,
         *  4 = last request timed out (a late callback upgrades
         *  this to 2 when it lands). */
        int extState;
        int lastCode = -1;
        int lastRows = -1;
        long lastPrimeAt;
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ConcurrentHashMap<Long, GroupData> GROUPS =
            new ConcurrentHashMap<Long, GroupData>();
    private static final long TIMEOUT_MS = 10000L;
    private static final int BATCH = 50;
    /** Structural-absence cooldown (service/method missing). */
    private static final long EXT_BACKOFF_MS = 60000L;
    /** After a failed batch, ensureFetch waits this long before
     *  re-asking the same group (forced fetches ignore it). */
    private static final long FAIL_THROTTLE_MS = 15000L;
    private static volatile long extBackoffUntil;
    private static final AtomicBoolean LEGACY_CLEANED =
            new AtomicBoolean(false);

    // ------------------------------------------------------------ identity

    /** Teaches the cache a uid<->uin pair (callers that hold a
     *  MemberInfo / menu target know both) and registers the uin
     *  as a known member of the group worth asking about. */
    public static void noteIdentity(long groupCode, String uid, long uin) {
        if (groupCode <= 0 || uin <= 0) return;
        GroupData d = groupData(groupCode);
        synchronized (d) {
            if (uid != null && uid.length() > 0) d.uidToUin.put(uid, uin);
            d.known.add(uin);
        }
    }

    // -------------------------------------------------------------- lookup

    /** The server's answer for this member, or null when the
     *  server has not returned a level for them (yet / at all). */
    public static Item itemFor(long groupCode, String uid, long uin) {
        if (groupCode <= 0) return null;
        GroupData d = GROUPS.get(groupCode);
        if (d == null) return null;
        synchronized (d) {
            long u = uin;
            if (u <= 0 && uid != null && uid.length() > 0) {
                Long mapped = d.uidToUin.get(uid);
                if (mapped != null) u = mapped.longValue();
            }
            if (u <= 0) return null;
            Item it = d.results.get(u);
            return (it != null && it.level > 0) ? it : null;
        }
    }

    /** Convenience for the long-press menu label. */
    public static Integer levelFor(long groupCode, String uid, long uin) {
        Item it = itemFor(groupCode, uid, uin);
        return it == null ? null : Integer.valueOf(it.level);
    }

    // -------------------------------------------------------------- fetch

    /** Asks the server about every known member of this group
     *  that has not been asked yet this session. onDone (may be
     *  null) runs on the main thread once the queue settles. */
    public static void ensureFetch(long groupCode, Runnable onDone) {
        if (groupCode <= 0) {
            if (onDone != null) MAIN.post(onDone);
            return;
        }
        GroupData d = groupData(groupCode);
        ArrayList<Long> want = new ArrayList<Long>();
        int knownSize;
        synchronized (d) {
            knownSize = d.known.size();
            for (Long u : d.known) {
                if (!d.asked.contains(u)) want.add(u);
            }
        }
        if (!want.isEmpty()) {
            Kernel.log("[群等级] 触发查询 group=" + groupCode
                    + " 已知成员=" + knownSize + " 待问=" + want.size());
        }
        requestFetch(groupCode, want, onDone, false);
    }

    /** Asks the server about the given uins even if they were
     *  asked before (the detail dialog's one re-ask). onDone
     *  (may be null) runs on the main thread once settled. */
    public static void fetchUins(long groupCode, List<Long> uins,
                                 Runnable onDone) {
        if (groupCode <= 0 || uins == null || uins.isEmpty()) {
            if (onDone != null) MAIN.post(onDone);
            return;
        }
        Kernel.log("[群等级] 强制查询 group=" + groupCode
                + " 人数=" + uins.size());
        requestFetch(groupCode, new ArrayList<Long>(uins), onDone, true);
    }

    // ------------------------------------------------- trio2: prime

    /**
     * Conversation-open trigger (trio2): opening a group chat now
     * primes the level cache explicitly instead of relying on new
     * message cells binding — with old messages on screen nothing
     * bound, nothing was asked, and no badge could appear. The
     * prime enumerates the group's members through the api layer
     * (IGroupService.getAllMemberList) for IDENTITY ONLY (uid/uin
     * pairs — the memberLevel field of those records is never
     * read; the level still comes exclusively from the ext server
     * answer), then ensureFetch asks the ext interface about all
     * of them. Throttled to once a minute per group; enumeration
     * failure degrades to ensureFetch over already-known members.
     */
    public static void primeGroup(final long groupCode) {
        if (groupCode <= 0) return;
        GroupData d = groupData(groupCode);
        long now = System.currentTimeMillis();
        synchronized (d) {
            if (now - d.lastPrimeAt < 60000L) return;
            d.lastPrimeAt = now;
        }
        Kernel.log("[群等级] 打开会话触发全量拉取 group=" + groupCode);
        new Thread(new Runnable() {
            @Override public void run() {
                enumerateIdentities(groupCode);
                ensureFetch(groupCode, null);
            }
        }, "qqmax-serverlevel-prime").start();
    }

    private static void enumerateIdentities(final long groupCode) {
        try {
            Object api = Kernel.groupApi();
            if (api == null) {
                Kernel.log("[群等级] prime 枚举不可用：groupApi 为空 group="
                        + groupCode);
                return;
            }
            Method all = Kernel.findMethod(api.getClass(),
                    "getAllMemberList", 3);
            if (all == null) {
                Kernel.log("[群等级] prime 枚举不可用：无 getAllMemberList group="
                        + groupCode);
                return;
            }
            Class<?>[] pts = all.getParameterTypes();
            Class<?> cbType = pts[pts.length - 1];
            final Object latch = new Object();
            final boolean[] done = new boolean[1];
            final Object[] resultBox = new Object[1];
            Object cb = Proxy.newProxyInstance(cbType.getClassLoader(),
                    new Class<?>[]{cbType}, new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method,
                                             Object[] args) {
                            if (args != null && args.length >= 3) {
                                resultBox[0] = args[2];
                            }
                            synchronized (latch) {
                                done[0] = true;
                                latch.notifyAll();
                            }
                            Class<?> rt = method.getReturnType();
                            if (rt == boolean.class) return Boolean.FALSE;
                            if (rt == int.class) return Integer.valueOf(0);
                            if (rt == long.class) return Long.valueOf(0L);
                            return null;
                        }
                    });
            all.invoke(api, Long.valueOf(groupCode), Boolean.TRUE, cb);
            synchronized (latch) {
                long end = System.currentTimeMillis() + 15000L;
                while (!done[0]) {
                    long left = end - System.currentTimeMillis();
                    if (left <= 0) break;
                    try { latch.wait(left); }
                    catch (InterruptedException e) { break; }
                }
            }
            Object infos = resultBox[0] == null ? null
                    : Refl.getField(resultBox[0], "infos");
            if (!(infos instanceof List)) {
                Kernel.log("[群等级] prime 枚举无结果 group=" + groupCode
                        + " done=" + done[0]);
                return;
            }
            int n = 0;
            for (Object mi : (List<?>) infos) {
                if (mi == null) continue;
                String uid = Refl.getString(mi, "uid");
                long uin = Refl.getLong(mi, "uin", 0);
                if (uin > 0) {
                    noteIdentity(groupCode, uid, uin);
                    n++;
                }
            }
            Kernel.log("[群等级] prime 枚举完成 group=" + groupCode
                    + " 成员=" + n + "（仅身份，等级仍只问 ext）");
        } catch (Throwable t) {
            Kernel.log("[群等级] prime 枚举异常 group=" + groupCode + ": " + t);
        }
    }

    // ------------------------------------------------- trio2: diag

    /**
     * Human-readable ext diagnostics for one member, rendered
     * into the long-press detail dialog: the raw level/point/
     * title the server actually returned for them, or the exact
     * pipeline state (never asked / awaiting callback / timed
     * out / error code / member absent from the answer). One
     * screenshot of the dialog settles what the server said —
     * no logcat needed.
     */
    public static String diag(long groupCode, String uid, long uin) {
        GroupData d = GROUPS.get(groupCode);
        if (d == null) {
            return "ext 诊断：尚未向服务器查询过该群（未触发）";
        }
        long u = uin;
        int state;
        int code;
        int rows;
        Item raw;
        synchronized (d) {
            if (u <= 0 && uid != null && uid.length() > 0) {
                Long mapped = d.uidToUin.get(uid);
                if (mapped != null) u = mapped.longValue();
            }
            state = d.extState;
            code = d.lastCode;
            rows = d.lastRows;
            raw = u > 0 ? d.raw.get(u) : null;
        }
        String head;
        switch (state) {
            case 1:
                head = "ext 诊断：已发出请求，正在等服务器回调";
                break;
            case 2:
                head = "ext 诊断：服务器已回调 code=0"
                        + (rows >= 0 ? "，最近一次返回 " + rows + " 人" : "");
                break;
            case 3:
                head = "ext 诊断：服务器回调异常 code=" + code;
                break;
            case 4:
                head = "ext 诊断：请求已发出但服务器未回调（超时）；"
                        + "迟到的回调会自动写入";
                break;
            default:
                head = "ext 诊断：尚未向服务器查询过该群（未触发）";
                break;
        }
        if (state != 2) return head;
        if (u <= 0) return head + "\n该成员：uid 无法对应到 QQ 号，未查";
        if (raw == null) {
            return head + "\n该成员：服务器返回名单里没有他"
                    + "（ext 没有给出该成员的等级行）";
        }
        StringBuilder sb = new StringBuilder(head);
        sb.append("\n该成员原始值：level=").append(raw.level)
          .append("，point=").append(raw.point < 0 ? "（无）"
                  : String.valueOf(raw.point))
          .append("，头衔=").append(raw.title != null ? raw.title : "（无）")
          .append("，昵称=").append(raw.nick != null ? raw.nick : "（无）");
        if (raw.level <= 0) {
            sb.append("\n（原始 level 为 0，服务器即如此返回，徽章不显示）");
        }
        return sb.toString();
    }

    private static void requestFetch(final long groupCode,
                                     ArrayList<Long> uins,
                                     Runnable onDone, boolean force) {
        cleanLegacyPrefsOnce();
        GroupData d = groupData(groupCode);
        boolean start = false;
        boolean settleNow = false;
        synchronized (d) {
            if (onDone != null) d.waiters.add(onDone);
            for (Long u : uins) {
                if (u != null && u.longValue() > 0) d.pending.add(u);
            }
            boolean throttled = !force && d.lastFailAt > 0
                    && System.currentTimeMillis() - d.lastFailAt
                            < FAIL_THROTTLE_MS;
            if (!d.fetching && !d.pending.isEmpty() && !throttled) {
                d.fetching = true;
                start = true;
            } else if (!d.fetching && (d.pending.isEmpty() || throttled)) {
                // Nothing (new) to ask, or a recent failure is
                // still cooling down: settle the waiter right away
                // instead of leaving the caller hanging.
                settleNow = onDone != null;
            }
        }
        if (start) {
            new Thread(new Runnable() {
                @Override public void run() { pump(groupCode); }
            }, "qqmax-serverlevel").start();
        } else if (settleNow) {
            drainWaiters(groupCode);
        }
        // Otherwise the running pump drains the waiters when
        // the queue (including this request) is empty.
    }

    /** Serial worker: drains the pending queue in batches until
     *  empty, then settles every waiter on the main thread. A
     *  failed batch stops this pump (its members stay un-asked
     *  and retryable on a later trigger); a successful batch
     *  marks its members asked and stores their results. */
    private static void pump(long groupCode) {
        GroupData d = groupData(groupCode);
        try {
            while (true) {
                ArrayList<Long> batch;
                synchronized (d) {
                    if (d.pending.isEmpty()) {
                        d.fetching = false;
                        break;
                    }
                    batch = new ArrayList<Long>();
                    for (Long u : d.pending) {
                        batch.add(u);
                        if (batch.size() >= BATCH) break;
                    }
                    d.pending.removeAll(batch);
                }
                List<Item> got = callExt(groupCode, d, batch);
                if (got == null) {
                    synchronized (d) {
                        d.lastFailAt = System.currentTimeMillis();
                        d.fetching = false;
                    }
                    Kernel.log("[群等级] 本批查询失败 group=" + groupCode
                            + " 人数=" + batch.size()
                            + "（未标记已问，节流后可重试）");
                    break;
                }
                synchronized (d) {
                    d.asked.addAll(batch);
                    int stored = 0;
                    for (Item it : got) {
                        if (it != null && it.uin > 0 && it.level > 0) {
                            d.results.put(it.uin, it);
                            stored++;
                        }
                    }
                    Kernel.log("[群等级] 写入缓存 group=" + groupCode
                            + " 本批存入=" + stored
                            + " 缓存总数=" + d.results.size());
                }
            }
        } catch (Throwable t) {
            Kernel.log("[群等级] 服务器查询异常 group=" + groupCode + ": " + t);
            synchronized (d) { d.fetching = false; }
        }
        drainWaiters(groupCode);
    }

    private static void drainWaiters(long groupCode) {
        GroupData d = GROUPS.get(groupCode);
        if (d == null) return;
        ArrayList<Runnable> copy;
        synchronized (d) {
            if (d.waiters.isEmpty()) return;
            copy = new ArrayList<Runnable>(d.waiters);
            d.waiters.clear();
        }
        for (final Runnable r : copy) {
            MAIN.post(new Runnable() {
                @Override public void run() {
                    try { r.run(); } catch (Throwable ignored) {}
                }
            });
        }
    }

    private static GroupData groupData(long groupCode) {
        GroupData d = GROUPS.get(groupCode);
        if (d == null) {
            d = new GroupData();
            GroupData prev = GROUPS.putIfAbsent(groupCode, d);
            if (prev != null) d = prev;
        }
        return d;
    }

    /** One-time removal of the deleted pipeline's persisted
     *  confirmed-level stores (qqmax125_levels / qqmax125_lv1),
     *  so no stale value can outlive the teardown. */
    private static void cleanLegacyPrefsOnce() {
        if (!LEGACY_CLEANED.compareAndSet(false, true)) return;
        try {
            android.content.Context ctx = Cfg.getAppContext();
            if (ctx != null) {
                ctx.getSharedPreferences("qqmax125_levels", 0)
                        .edit().clear().apply();
                ctx.getSharedPreferences("qqmax125_lv1", 0)
                        .edit().clear().apply();
                Kernel.log("[群等级] 已清除旧版等级持久化 (qqmax125_levels/lv1)");
            }
        } catch (Throwable ignored) {}
    }

    // -------------------------------------------------------- ext call

    /**
     * One getMemberExtInfo round for one batch of uins.
     * Reflective recipe (same as the deleted pipeline used,
     * host-verified in the M2.6 analysis): build
     * GroupMemberExtReq{groupCode, sourceType=0, uinList,
     * memberExtFilter{memberLevelInfo*=1, specialTitle=1}},
     * proxy IGroupMemberExtCallback, wait up to TIMEOUT_MS,
     * read GroupMemberExtListResult.memberLevelInfo.
     * Returns the parsed items on a code==0 callback (possibly
     * an empty list — the server answered, it just had no level
     * rows), or null on ANY failure (structural absence,
     * timeout, error code, exception). The callback also writes
     * parsed results into the group cache itself, so an answer
     * arriving after the wait still lands.
     */
    private static List<Item> callExt(long groupCode, GroupData d,
                                      List<Long> uins) {
        if (System.currentTimeMillis() < extBackoffUntil) {
            Kernel.log("[群等级] ext 冷却中（服务/方法曾缺失），跳过 group="
                    + groupCode);
            return null;
        }
        try {
            // trio2 alignment with M2.6: its CurrentMemberInfo
            // reaches the ext interface through the session
            // (KernelServiceUtil.g() -> getGroupService()); the
            // previous rounds used nativeGroup() (the impl's
            // getService()). Same target interface in theory, but
            // the service route was the one remaining unaligned
            // link, so the session route is now primary and the
            // impl route the fallback.
            Object svc = Kernel.sessionGroup();
            String route = "session";
            if (svc == null) {
                svc = Kernel.nativeGroup();
                route = "native";
            }
            if (svc == null) {
                Kernel.log("[群等级] 服务器查询不可用：群服务为空（两条路线）");
                extBackoffUntil = System.currentTimeMillis() + EXT_BACKOFF_MS;
                return null;
            }
            Method m = Kernel.findMethod(svc.getClass(), "getMemberExtInfo", 2);
            if (m == null) {
                Kernel.log("[群等级] 服务器查询不可用：无 getMemberExtInfo");
                extBackoffUntil = System.currentTimeMillis() + EXT_BACKOFF_MS;
                return null;
            }
            Class<?>[] pts = m.getParameterTypes();
            Object req = pts[0].getDeclaredConstructor().newInstance();
            Refl.setField(req, "groupCode", Long.valueOf(groupCode));
            Refl.setField(req, "sourceType", Integer.valueOf(0));
            Refl.setField(req, "uinList", new ArrayList<Long>(uins));
            Object filter = Refl.getField(req, "memberExtFilter");
            if (filter == null) {
                java.lang.reflect.Field ff =
                        Refl.findField(pts[0], "memberExtFilter");
                if (ff != null) {
                    filter = ff.getType().getDeclaredConstructor().newInstance();
                    Refl.setField(req, "memberExtFilter", filter);
                }
            }
            if (filter != null) {
                Refl.setField(filter, "memberLevelInfoUin", Integer.valueOf(1));
                Refl.setField(filter, "memberLevelInfoLevel", Integer.valueOf(1));
                Refl.setField(filter, "memberLevelInfoPoint", Integer.valueOf(1));
                Refl.setField(filter, "memberLevelInfoActiveDay", Integer.valueOf(1));
                Refl.setField(filter, "memberLevelInfoName", Integer.valueOf(1));
                Refl.setField(filter, "specialTitle", Integer.valueOf(1));
            }
            final Object latch = new Object();
            final boolean[] done = new boolean[1];
            final int[] codeBox = new int[]{-1};
            final Object[] resultBox = new Object[1];
            Object cb = makeCallback(pts[1], latch, done, codeBox, resultBox,
                    groupCode, d);
            if (cb == null) {
                extBackoffUntil = System.currentTimeMillis() + EXT_BACKOFF_MS;
                return null;
            }
            Kernel.log("[群等级] 发出请求 group=" + groupCode
                    + " 人数=" + uins.size()
                    + " svc=" + svc.getClass().getName()
                    + " route=" + route);
            synchronized (d) { d.extState = 1; }
            m.invoke(svc, req, cb);
            synchronized (latch) {
                long end = System.currentTimeMillis() + TIMEOUT_MS;
                while (!done[0]) {
                    long left = end - System.currentTimeMillis();
                    if (left <= 0) break;
                    try { latch.wait(left); }
                    catch (InterruptedException e) { break; }
                }
            }
            if (!done[0]) {
                synchronized (d) {
                    if (d.extState == 1) d.extState = 4;
                }
                Kernel.log("[群等级] 服务器查询超时 group=" + groupCode
                        + "（回调若稍后到达仍会写入缓存）");
                return null;
            }
            if (codeBox[0] != 0 || resultBox[0] == null) {
                synchronized (d) {
                    d.extState = 3;
                    d.lastCode = codeBox[0];
                }
                Kernel.log("[群等级] 服务器查询返回异常 group=" + groupCode
                        + " code=" + codeBox[0]);
                return null;
            }
            synchronized (d) {
                d.extState = 2;
                d.lastCode = 0;
            }
            List<Item> parsed = parseResults(resultBox[0], d);
            Kernel.log("[群等级] 回调成功 group=" + groupCode
                    + " code=0 返回=" + (parsed == null ? -1 : parsed.size())
                    + " 人");
            return parsed;
        } catch (Throwable t) {
            Kernel.log("[群等级] 服务器查询异常 group=" + groupCode + ": " + t);
            return null;
        }
    }

    private static Object makeCallback(Class<?> cbType, final Object latch,
                                       final boolean[] done,
                                       final int[] codeBox,
                                       final Object[] resultBox,
                                       final long groupCode,
                                       final GroupData d) {
        try {
            InvocationHandler h = new InvocationHandler() {
                @Override
                public Object invoke(Object proxy, Method method,
                                     Object[] args) {
                    if ("onResult".equals(method.getName())
                            && args != null && args.length >= 3) {
                        try {
                            codeBox[0] = args[0] instanceof Number
                                    ? ((Number) args[0]).intValue() : -1;
                            resultBox[0] = args[2];
                            // Write straight into the cache as the
                            // answer arrives — even if the pump
                            // thread already timed out and stopped
                            // waiting, the server's values land.
                            if (codeBox[0] == 0 && args[2] != null) {
                                synchronized (d) {
                                    d.extState = 2;
                                    d.lastCode = 0;
                                }
                                List<Item> items = parseResults(args[2], d);
                                if (items != null) {
                                    synchronized (d) {
                                        int stored = 0;
                                        for (Item it : items) {
                                            if (it != null && it.uin > 0
                                                    && it.level > 0) {
                                                d.results.put(it.uin, it);
                                                stored++;
                                            }
                                        }
                                        Kernel.log("[群等级] 回调写入缓存 group="
                                                + groupCode + " 存入=" + stored);
                                    }
                                }
                            } else if (codeBox[0] != 0) {
                                synchronized (d) {
                                    d.extState = 3;
                                    d.lastCode = codeBox[0];
                                }
                            }
                        } finally {
                            synchronized (latch) {
                                done[0] = true;
                                latch.notifyAll();
                            }
                        }
                    }
                    Class<?> rt = method.getReturnType();
                    if (rt == boolean.class) return Boolean.FALSE;
                    if (rt == int.class) return Integer.valueOf(0);
                    if (rt == long.class) return Long.valueOf(0L);
                    return null;
                }
            };
            return Proxy.newProxyInstance(cbType.getClassLoader(),
                    new Class<?>[]{cbType}, h);
        } catch (Throwable t) {
            Kernel.log("[群等级] 服务器查询回调构建失败: " + t);
            return null;
        }
    }

    private static List<Item> parseResults(Object result, GroupData d) {
        Object listObj = Refl.getField(result, "memberLevelInfo");
        if (!(listObj instanceof List)) {
            try { listObj = Refl.call(result, "getMemberLevelInfo"); }
            catch (Throwable ignored) {}
        }
        if (!(listObj instanceof List)) return null;
        ArrayList<Item> out = new ArrayList<Item>();
        for (Object o : (List<?>) listObj) {
            if (o == null) continue;
            long uin = Refl.getLong(o, "uin", 0);
            if (uin <= 0) continue;
            Item it = new Item();
            it.uin = uin;
            it.level = Refl.getInt(o, "level", 0);
            it.point = Refl.getLong(o, "point", -1);
            it.title = str(o, "specialTitle");
            it.nick = str(o, "nickName");
            if (it.nick == null) it.nick = str(o, "strName");
            out.add(it);
            Kernel.log("[群等级] 服务器返回 uin=" + uin
                    + " level=" + it.level + " point=" + it.point
                    + " title=" + it.title);
        }
        // trio2: keep EVERY parsed row (level 0 included) in the
        // per-group raw map — the detail dialog shows it verbatim
        // so lan's screenshot can prove what the server sent.
        if (d != null) {
            synchronized (d) {
                if (d.raw.size() > 2000) d.raw.clear();
                for (Item it : out) d.raw.put(it.uin, it);
                d.lastRows = out.size();
            }
        }
        return out;
    }

    private static String str(Object o, String field) {
        try {
            String v = Refl.getString(o, field);
            return (v != null && v.length() > 0) ? v : null;
        } catch (Throwable t) {
            return null;
        }
    }
}
