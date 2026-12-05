package com.tencent.qqlitepro.qqmax;

import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * M2.6 port: momoi.mod.qqpro.hook.action.CurrentMemberInfo (1324
 * lines of Kotlin in M2.6) re-implemented 1:1 in Java for the
 * module's Xposed form, per lan's order to use THAT repository's
 * implementation for group levels instead of the module's own
 * single-source ServerLevel (which is deleted with this port).
 *
 * What is identical to M2.6 (verified line by line against the
 * jadx decompile in ref-m26/jadx-cmi):
 *  - constants: BATCH_DELAY 120ms, MAX_BATCH 50, TIMEOUT 10s,
 *    RETRY_COOLDOWN 30s, EXT_BACKOFF 10min, REAL_LEVEL_MIN 2,
 *    LV1_RECHECK 8s, LV1_TRUST 120s, SWEEP 45s x <=5 rounds x
 *    <=50 uids, stop after 2 idle rounds;
 *  - the pipeline: bulk detail via IGroupService
 *    .getMemberInfoForMqq(force=false), force=true re-check for
 *    untrusted persisted LV1s, kernel extension fetch via
 *    IKernelGroupService.getMemberExtInfo (session route) with
 *    the memberLevelInfo* + specialTitle filter;
 *  - LV1 semantics: a bare LV1 is a CANDIDATE, never displayed;
 *    it must be re-sighted >= LV1_RECHECK_MS later (or trusted
 *    from the persisted LV1 store inside the trust window)
 *    before confirmedLevel() returns 1;
 *  - persistence: confirmed levels >= 2 stored per group+uid,
 *    monotonically max-only (rememberLevel), LV1 candidates
 *    stored with timestamps in a second store;
 *  - accept() merges into the confirmed map taking max(level,
 *    storedLevel), writes the level back into the group's live
 *    member record, and delivers waiting callbacks (kept, not
 *    removed, while the level is still < 2);
 *  - the sweep: while a group conversation is open and the
 *    badge switch is on, unconfirmed members are enqueued in
 *    rounds until all confirmed / no progress / max rounds.
 *
 * Adaptations forced by the module form (M2.6 is compiled INTO
 * its host; the module is not), each kept as thin as possible:
 *  - Host MemberInfo objects are mirrored into the plain Rec
 *    holder below (reflective field copies); merge() applies
 *    M2.6's exact field-merge rules to Recs.
 *  - CurrentGroupMembers (M2.6's registry) does not exist with
 *    that API in the M2.5-line host (dexdump evidence: the
 *    host's CurrentGroupMembers only has getInfo/setInfo/get/
 *    reset), so this class keeps its own registry, fed by the
 *    nameplate binds (GroupLevelBadge), the conversation-open
 *    member enumeration (primeGroup, getAllMemberList), and the
 *    detail queries themselves. "Generation" is a local counter
 *    bumped whenever the active group changes.
 *  - CurrentContact.peerUid becomes an explicit active-group
 *    parameter set by the conversation hooks.
 *  - The persisted stores are named qqmax125_levels /
 *    qqmax125_lv1 (module-branded; M2.6 uses qqpro_levels /
 *    qqpro_levels_lv1 inside its own host install). Key format
 *    is identical: "<groupCode>_<uid>".
 *  - onDetail / onBulkReady could not be read from M2.6 (jadx
 *    skipped both method bodies); they are reconstructed from
 *    their call sites and the accept/fail/confirmLv1Candidate
 *    semantics around them, and marked as such in the report.
 *  - One deliberate deviation: get() for a uid whose group is
 *    not the active group invokes the callback immediately with
 *    the best-known record instead of never calling back (M2.6
 *    silently drops it); the module's detail dialog must never
 *    hang.
 *
 * Take-away trade-off (report, per lan's instruction): this
 * pipeline reintroduces the persisted max-merge ("取大") and
 * LV1 candidate machinery that lan ordered deleted in the
 * ServerLevel rework — because lan has now ordered M2.6's
 * implementation itself, which is built on exactly those rules.
 */
public final class CmiLevel {
    private CmiLevel() {}

    // ------------------------------------------------ constants (M2.6)

    private static final long BATCH_DELAY_MS = 120L;
    private static final int MAX_BATCH = 50;
    private static final long TIMEOUT_MS = 10000L;
    private static final long RETRY_COOLDOWN_MS = 30000L;
    private static final long EXT_BACKOFF_MS = 600000L;
    private static final int REAL_LEVEL_MIN = 2;
    private static final long LV1_RECHECK_MS = 8000L;
    private static final long LV1_TRUST_MS = 120000L;
    private static final long SWEEP_INTERVAL_MS = 45000L;
    private static final int SWEEP_MAX_UIDS = 50;
    private static final int SWEEP_MAX_ROUNDS = 5;
    private static final int SWEEP_MAX_IDLE_ROUNDS = 2;

    private static final String PREFS_LEVELS = "qqmax125_levels";
    private static final String PREFS_LV1 = "qqmax125_lv1";
    private static final String SEP = "_";

    // ------------------------------------------------ record holder

    /** Plain mirror of the host's MemberInfo fields the pipeline
     *  reads or writes (M2.6 works on MemberInfo directly). */
    public static final class Rec {
        public String uid;
        public long uin;
        public String nick;
        public String card;
        public String remark;
        public String autoRemark;
        public String avatarPath;
        public String title;      // memberSpecialTitle
        public int level;         // memberLevel
        public int roleRank;      // OWNER 4 / ADMIN 3 / MEMBER 2 / STRANGER 1 / ? 0
        public long group;        // owning group code (module adaptation)

        Rec copy() {
            Rec r = new Rec();
            r.uid = uid; r.uin = uin; r.nick = nick; r.card = card;
            r.remark = remark; r.autoRemark = autoRemark;
            r.avatarPath = avatarPath; r.title = title;
            r.level = level; r.roleRank = roleRank; r.group = group;
            return r;
        }
    }

    public interface Callback {
        void onResult(Rec rec);
    }

    // ------------------------------------------------ state (M2.6 fields)

    private static final Object LOCK = new Object();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** Confirmed records for the active group (M2.6: map). */
    private static final LinkedHashMap<String, Rec> MAP =
            new LinkedHashMap<String, Rec>();
    /** Best-known records (any source, M2.6: known). */
    private static final LinkedHashMap<String, Rec> KNOWN =
            new LinkedHashMap<String, Rec>();
    private static final LinkedHashSet<String> QUEUED =
            new LinkedHashSet<String>();
    private static final HashSet<String> INFLIGHT = new HashSet<String>();
    private static final LinkedHashMap<String, List<Callback>> WAITING =
            new LinkedHashMap<String, List<Callback>>();
    private static final LinkedHashMap<String, Long> FAILED_AT =
            new LinkedHashMap<String, Long>();
    private static final HashSet<String> LOGGED_HIT = new HashSet<String>();
    private static final HashSet<String> FORCED_BATCHES = new HashSet<String>();
    private static long extDisabledUntil;
    private static String diagnosticKey;

    // persisted stores, loaded per group (M2.6: persistedLevels /
    // persistedLv1 / persistedLv1Time)
    private static final HashMap<String, Integer> PERSISTED_LEVELS =
            new HashMap<String, Integer>();
    private static final HashSet<String> PERSISTED_LV1 = new HashSet<String>();
    private static final HashMap<String, Long> PERSISTED_LV1_TIME =
            new HashMap<String, Long>();
    private static final HashMap<String, Long> CANDIDATE_LV1 =
            new HashMap<String, Long>();
    private static final HashSet<String> LV1_REVERIFIED = new HashSet<String>();

    // module adaptation: active group + generation + ext points
    private static volatile long activeGroup;
    private static long levelGroup = -1L;
    private static long generation;
    private static String selfUidCache;
    /** Ext point values by uid (dialog display only; M2.6's
     *  pipeline itself discards point after the filter ask). */
    private static final ConcurrentHashMap<String, Long> EXT_POINTS =
            new ConcurrentHashMap<String, Long>();

    // sweep state
    private static long sweepGroup;
    private static int sweepRoundNo;
    private static int sweepIdleRounds;
    private static int sweepLastConfirmed;

    private static final Runnable FLUSH = new Runnable() {
        @Override public void run() { fetchQueued(); }
    };
    private static final Runnable SWEEP = new Runnable() {
        @Override public void run() { sweepRound(); }
    };

    // ------------------------------------------------ host record I/O

    /** Extracts a Rec from a host MemberInfo (reflective). */
    public static Rec fromHost(Object memberInfo) {
        if (memberInfo == null) return null;
        Rec r = new Rec();
        r.uid = Refl.getString(memberInfo, "uid");
        r.uin = Refl.getLong(memberInfo, "uin", 0);
        r.nick = Refl.getString(memberInfo, "nick");
        r.card = Refl.getString(memberInfo, "cardName");
        r.remark = Refl.getString(memberInfo, "remark");
        r.autoRemark = Refl.getString(memberInfo, "autoRemark");
        r.avatarPath = Refl.getString(memberInfo, "avatarPath");
        r.title = Refl.getString(memberInfo, "memberSpecialTitle");
        r.level = Refl.getInt(memberInfo, "memberLevel", 0);
        r.roleRank = roleRankOf(Refl.getField(memberInfo, "role"));
        return r;
    }

    private static int roleRankOf(Object roleEnum) {
        if (roleEnum == null) return 0;
        String n;
        try { n = ((Enum<?>) roleEnum).name(); }
        catch (Throwable t) { n = String.valueOf(roleEnum); }
        if ("OWNER".equals(n)) return 4;
        if ("ADMIN".equals(n)) return 3;
        if ("MEMBER".equals(n)) return 2;
        if ("STRANGER".equals(n)) return 1;
        return 0;
    }

    /** Feeds an externally-observed member record (nameplate
     *  bind, member-list enumeration) into the registry —
     *  the module's substitute for CurrentGroupMembers. */
    public static void noteMember(long group, Rec rec) {
        if (group <= 0 || rec == null || rec.uid == null
                || rec.uid.length() == 0) return;
        rec.group = group;
        synchronized (LOCK) {
            Rec merged = merge(KNOWN.get(rec.uid), rec);
            KNOWN.put(rec.uid, merged != null ? merged : rec);
        }
    }

    /** The best-known record for a uid in the active group
     *  (M2.6: bestKnown = merge(CurrentGroupMembers.member, known)). */
    public static Rec bestKnown(String uid) {
        if (uid == null) return null;
        synchronized (LOCK) {
            return merge(KNOWN.get(uid), null);
        }
    }

    /** The confirmed record (map entry), or null. */
    public static Rec confirmedRec(String uid) {
        if (uid == null) return null;
        synchronized (LOCK) {
            Rec r = MAP.get(uid);
            return r == null ? null : r.copy();
        }
    }

    /** Ext point for the dialog; -1 when the ext fetch has not
     *  provided one this process. */
    public static long extPoint(String uid) {
        Long v = uid == null ? null : EXT_POINTS.get(uid);
        return v == null ? -1 : v.longValue();
    }

    // ------------------------------------------------ active group

    /**
     * Points the pipeline at a group conversation (conversation
     * resume / first bind of its cells). Mirrors M2.6's implicit
     * CurrentContact tracking: switching groups bumps the
     * generation (invalidating in-flight callbacks), soft-resets
     * the queues, reloads the persisted stores for the new group
     * and starts the sweep.
     */
    public static void setActiveGroup(long group) {
        if (group <= 0) return;
        boolean changed;
        synchronized (LOCK) {
            changed = activeGroup != group;
            if (changed) {
                activeGroup = group;
                generation++;
                QUEUED.clear();
                INFLIGHT.clear();
                WAITING.clear();
                FAILED_AT.clear();
                FORCED_BATCHES.clear();
                CANDIDATE_LV1.clear();
                LV1_REVERIFIED.clear();
                // Coverage fix (chatstyle round, G4): M2.6's
                // resetFor clears the member registry AND the
                // confirmed map on a group switch; the port kept
                // both, so other groups' members ate this group's
                // sweep slots and a member's level from group A
                // could surface in group B (MAP is keyed by uid
                // only). Persisted levels are per-group on disk
                // and reload via ensureLevels, so nothing is lost.
                KNOWN.clear();
                MAP.clear();
                levelGroup = -1L;
                stopSweepLocked("group-change");
            }
        }
        if (changed) {
            Kernel.log("[群等级] CMI 切换群 group=" + group
                    + " gen=" + generation);
        }
        ensureLevels();
        if (GroupLevelBadge.enabled()) startSweep(group);
    }

    public static long activeGroup() { return activeGroup; }

    /** M2.6: reset(clearLevels). */
    public static void reset(boolean clearLevels) {
        MAIN.removeCallbacksAndMessages(null);
        synchronized (LOCK) {
            QUEUED.clear();
            INFLIGHT.clear();
            WAITING.clear();
            FAILED_AT.clear();
            KNOWN.clear();
            LOGGED_HIT.clear();
            FORCED_BATCHES.clear();
            extDisabledUntil = 0L;
            diagnosticKey = null;
            CANDIDATE_LV1.clear();
            LV1_REVERIFIED.clear();
            stopSweepLocked("reset");
            levelGroup = -1L;
            PERSISTED_LEVELS.clear();
            PERSISTED_LV1.clear();
            PERSISTED_LV1_TIME.clear();
            if (clearLevels) MAP.clear();
        }
    }

    // ------------------------------------------------ confirmed level

    /** M2.6: confirmedLevel(uid). */
    public static int confirmedLevel(long group, String uid) {
        if (uid == null || group <= 0 || group != activeGroup) return 0;
        synchronized (LOCK) {
            Rec r = MAP.get(uid);
            if (r != null && r.level > 0) return r.level;
            return isPersistedLv1Locked(uid) ? 1 : 0;
        }
    }

    /** M2.6: isLevelConfirmed(uid). */
    public static boolean isLevelConfirmed(long group, String uid) {
        return confirmedLevel(group, uid) > 0;
    }

    /**
     * Coverage self-check (chatstyle round, lan's request):
     * one [群等级] line stating how many of the members the
     * registry knows for this group are confirmed so far, so a
     * field log shows at a glance whether "some badges missing"
     * is a coverage gap (small numerator) or a rendering issue.
     * Call with LOCK held.
     */
    private static void logCoverageLocked(long group, String reason) {
        if (group <= 0) return;
        int total = 0, confirmed = 0;
        for (Map.Entry<String, Rec> e : KNOWN.entrySet()) {
            Rec r = e.getValue();
            if (r == null) continue;
            if (r.group > 0 && r.group != group) continue;
            total++;
            Rec m = MAP.get(e.getKey());
            if (m != null && m.level > 0) { confirmed++; continue; }
            if (storedLevelLocked(e.getKey()) >= REAL_LEVEL_MIN
                    || isPersistedLv1Locked(e.getKey())) confirmed++;
        }
        Kernel.log("[群等级] 覆盖 group=" + group + " 已确认=" + confirmed
                + "/总数=" + total + " (" + reason + ")");
    }

    /** Coverage self-check for callers not holding LOCK. */
    public static void logCoverage(long group, String reason) {
        synchronized (LOCK) { logCoverageLocked(group, reason); }
    }

    /** True while a bare LV1 for this member is a candidate
     *  awaiting its re-check (dialog wording). */
    public static boolean hasLv1Candidate(long group, String uid) {
        if (uid == null || group != activeGroup) return false;
        synchronized (LOCK) {
            return CANDIDATE_LV1.containsKey(uid)
                    || PERSISTED_LV1.contains(uid);
        }
    }

    // ------------------------------------------------ persistence

    private static SharedPreferences levelPrefs() {
        try {
            android.content.Context ctx = Cfg.getAppContext();
            return ctx == null ? null
                    : ctx.getSharedPreferences(PREFS_LEVELS, 0);
        } catch (Throwable t) { return null; }
    }

    private static SharedPreferences lv1Prefs() {
        try {
            android.content.Context ctx = Cfg.getAppContext();
            return ctx == null ? null
                    : ctx.getSharedPreferences(PREFS_LV1, 0);
        } catch (Throwable t) { return null; }
    }

    /** M2.6: ensureLevels() — loads the active group's persisted
     *  levels / LV1 candidates into memory (once per group). */
    private static void ensureLevels() {
        long g = activeGroup;
        if (g <= 0) return;
        synchronized (LOCK) {
            if (levelGroup == g) return;
            levelGroup = g;
            PERSISTED_LEVELS.clear();
            PERSISTED_LV1.clear();
            PERSISTED_LV1_TIME.clear();
            String prefix = g + SEP;
            SharedPreferences lp = levelPrefs();
            if (lp != null) {
                for (Map.Entry<String, ?> e : lp.getAll().entrySet()) {
                    String k = e.getKey();
                    if (k != null && k.startsWith(prefix)
                            && e.getValue() instanceof Integer) {
                        PERSISTED_LEVELS.put(k.substring(prefix.length()),
                                (Integer) e.getValue());
                    }
                }
            }
            SharedPreferences vp = lv1Prefs();
            if (vp != null) {
                for (Map.Entry<String, ?> e : vp.getAll().entrySet()) {
                    String k = e.getKey();
                    if (k == null || !k.startsWith(prefix)) continue;
                    Object v = e.getValue();
                    long t;
                    if (v instanceof Long) t = ((Long) v).longValue();
                    else if (Boolean.TRUE.equals(v)) {
                        t = System.currentTimeMillis();
                    } else t = 0L;
                    if (t > 0) {
                        String uid = k.substring(prefix.length());
                        PERSISTED_LV1.add(uid);
                        PERSISTED_LV1_TIME.put(uid, Long.valueOf(t));
                    }
                }
            }
        }
    }

    /** M2.6: storedLevel(uid). Call with LOCK held. */
    private static int storedLevelLocked(String uid) {
        ensureLevels();
        Integer n;
        synchronized (LOCK) {
            n = PERSISTED_LEVELS.get(uid);
            if (n != null) return n.intValue();
            return PERSISTED_LV1.contains(uid) ? 1 : 0;
        }
    }

    /** M2.6: isPersistedLv1(uid). Call with LOCK held. */
    private static boolean isPersistedLv1Locked(String uid) {
        if (PERSISTED_LEVELS.get(uid) != null) return false;
        return PERSISTED_LV1.contains(uid);
    }

    /** M2.6: isLv1Trusted(uid). */
    private static boolean isLv1Trusted(String uid) {
        Long t;
        synchronized (LOCK) { t = PERSISTED_LV1_TIME.get(uid); }
        return t != null
                && System.currentTimeMillis() - t.longValue() < LV1_TRUST_MS;
    }

    /** M2.6: rememberLevel(uid, level) — >= 2 only, max-only. */
    private static void rememberLevel(String uid, int level) {
        if (level < REAL_LEVEL_MIN) return;
        ensureLevels();
        SharedPreferences lp;
        synchronized (LOCK) {
            Integer cur = PERSISTED_LEVELS.get(uid);
            if (level <= (cur != null ? cur.intValue() : 0)) return;
            PERSISTED_LEVELS.put(uid, Integer.valueOf(level));
            lp = levelPrefs();
            if (PERSISTED_LV1.remove(uid)) {
                PERSISTED_LV1_TIME.remove(uid);
                SharedPreferences vp = lv1Prefs();
                if (vp != null) {
                    vp.edit().remove(activeGroup + SEP + uid).apply();
                }
            }
        }
        if (lp != null) {
            lp.edit().putInt(activeGroup + SEP + uid, level).apply();
        }
    }

    /** M2.6: rememberLv1(uid) — stamps the LV1 candidate store. */
    private static void rememberLv1(String uid) {
        if (uid == null || uid.length() == 0) return;
        ensureLevels();
        long now = System.currentTimeMillis();
        synchronized (LOCK) {
            if (PERSISTED_LEVELS.get(uid) != null) return;
            PERSISTED_LV1_TIME.put(uid, Long.valueOf(now));
            PERSISTED_LV1.add(uid);
        }
        SharedPreferences vp = lv1Prefs();
        if (vp != null) {
            vp.edit().putLong(activeGroup + SEP + uid, now).apply();
        }
    }

    /** M2.6: confirmLv1Candidate(uid) — true when this LV1
     *  sighting is at least LV1_RECHECK_MS after the first.
     *  Chatstyle coverage fix (G8): the re-check sighting used
     *  to depend on the member being queried again by chance
     *  (a rebind, a sweep pass), so the "8 second" candidate
     *  window routinely stretched to whenever the user happened
     *  to scroll. The first sighting now also schedules one
     *  wake-up just past the window that re-queues the member
     *  for a fresh detail round, whose onDetail re-enters this
     *  method and confirms. The candidate state machine itself
     *  is unchanged. */
    private static boolean confirmLv1Candidate(final String uid) {
        long now = SystemClock.uptimeMillis();
        boolean firstSight = false;
        synchronized (LOCK) {
            Long first = CANDIDATE_LV1.get(uid);
            if (first == null) {
                CANDIDATE_LV1.put(uid, Long.valueOf(now));
                firstSight = true;
            } else {
                if (now - first.longValue() < LV1_RECHECK_MS) return false;
                CANDIDATE_LV1.remove(uid);
                return true;
            }
        }
        if (firstSight) {
            final long g = activeGroup, gn = generation;
            MAIN.postDelayed(new Runnable() {
                @Override public void run() {
                    boolean queued = false;
                    synchronized (LOCK) {
                        if (g != activeGroup || gn != generation) return;
                        if (!CANDIDATE_LV1.containsKey(uid)) return;
                        Rec m = MAP.get(uid);
                        if (m != null && m.level > 0) return;
                        if (INFLIGHT.contains(uid)
                                || isCoolingDownLocked(uid)) return;
                        queued = QUEUED.add(uid);
                    }
                    if (queued) {
                        Kernel.log("[群等级] LV1 候选到期补查 uid=" + uid
                                + " group=" + g);
                        MAIN.removeCallbacks(FLUSH);
                        MAIN.postDelayed(FLUSH, BATCH_DELAY_MS);
                    }
                }
            }, LV1_RECHECK_MS + 500L);
        }
        return false;
    }

    private static void logHit(String uid, Rec rec, String source) {
        boolean first;
        synchronized (LOCK) { first = LOGGED_HIT.add(uid); }
        if (first && rec != null) {
            Kernel.log("[群等级] MemberLevel: uid=" + uid + " uin=" + rec.uin
                    + " hit=true level=" + rec.level + " title="
                    + (rec.title != null ? rec.title : "")
                    + " source=" + source);
        }
    }

    // ------------------------------------------------ get (M2.6)

    /**
     * M2.6: get(uid, callback). The callback fires immediately
     * when a confirmed (or best-known) record is already at hand,
     * and again when the pipeline resolves the member; while the
     * level is still < 2 the callback stays registered (cap 16).
     * seed (module adaptation) is the record the caller is
     * looking at (a nameplate's MemberInfo), fed into the
     * registry before the lookup — M2.6 gets the same record
     * from CurrentGroupMembers for free.
     */
    public static void get(final long group, final String uid, Rec seed,
                           final Callback callback) {
        if (uid == null || callback == null) return;
        if (seed != null) noteMember(group, seed);
        if (group <= 0 || group != activeGroup) {
            // M2.6 silently drops the request here; the module
            // answers with the best-known record so its dialog
            // can never hang (documented deviation).
            deliver(callback, bestKnown(uid));
            return;
        }
        maybeReverifySelfLv1();
        Rec inMap;
        synchronized (LOCK) { inMap = MAP.get(uid); }
        if (inMap == null) inMap = hydrateLv1(uid);
        if (inMap != null && inMap.level >= REAL_LEVEL_MIN) {
            logHit(uid, inMap, "cache");
            deliver(callback, inMap);
            return;
        }
        if (inMap != null && inMap.level > 0) {
            logHit(uid, inMap, "cache");
            deliver(callback, inMap);
        }
        Rec best = bestKnown(uid);
        int stored = storedLevelLocked(uid);
        int max = Math.max(stored, best != null ? best.level : 0);
        if (max >= REAL_LEVEL_MIN) {
            Rec rec = best != null ? best : newRec(uid);
            rec.level = max;
            rememberLevel(uid, max);
            synchronized (LOCK) { MAP.put(uid, rec); }
            logHit(uid, rec, best != null && best.level >= REAL_LEVEL_MIN
                    ? "bulk" : "cache");
            deliver(callback, rec);
            addWaiting(uid, callback, 8);
            return;
        }
        if (best != null) deliver(callback, best);
        addWaiting(uid, callback, 16);
        boolean queuedNow;
        synchronized (LOCK) {
            queuedNow = !INFLIGHT.contains(uid) && !isCoolingDownLocked(uid)
                    && QUEUED.add(uid);
        }
        if (queuedNow) {
            MAIN.removeCallbacks(FLUSH);
            MAIN.postDelayed(FLUSH, BATCH_DELAY_MS);
        }
    }

    private static Rec newRec(String uid) {
        Rec r = new Rec();
        r.uid = uid;
        return r;
    }

    private static void addWaiting(String uid, Callback cb, int cap) {
        synchronized (LOCK) {
            List<Callback> list = WAITING.get(uid);
            if (list == null) {
                list = new ArrayList<Callback>();
                WAITING.put(uid, list);
            }
            if (list.size() < cap) list.add(cb);
        }
    }

    private static void deliver(final Callback cb, final Rec rec) {
        if (cb == null) return;
        MAIN.post(new Runnable() {
            @Override public void run() {
                try { cb.onResult(rec); }
                catch (Throwable t) {
                    Kernel.log("[群等级] CMI 回调异常: " + t);
                }
            }
        });
    }

    /** M2.6: hydrateLv1(uid) — a persisted LV1 candidate becomes
     *  a map entry carrying level 1. */
    private static Rec hydrateLv1(String uid) {
        synchronized (LOCK) {
            if (!isPersistedLv1Locked(uid)) return null;
            Rec best = merge(KNOWN.get(uid), null);
            if (best == null) return null;
            best.level = 1;
            MAP.put(uid, best);
            return best;
        }
    }

    /** M2.6: maybeReverifySelfLv1(). */
    private static void maybeReverifySelfLv1() {
        String self = selfUid();
        if (self == null || self.length() == 0) return;
        boolean queue;
        synchronized (LOCK) {
            if (!isPersistedLv1Locked(self) || isLv1Trusted(self)) return;
            Rec r = MAP.get(self);
            if (r != null && r.level >= REAL_LEVEL_MIN) return;
            queue = LV1_REVERIFIED.add(self) && QUEUED.add(self);
        }
        if (queue) {
            MAIN.removeCallbacks(FLUSH);
            MAIN.postDelayed(FLUSH, BATCH_DELAY_MS);
        }
    }

    private static String selfUid() {
        String s = selfUidCache;
        if (s != null) return s;
        s = "";
        try {
            Class<?> kt = Class.forName(
                    "momoi.mod.qqpro.hook.action.SelfContactKt", false,
                    HostCl.get());
            Object contact = kt.getMethod("getSelfContact").invoke(null);
            if (contact != null) {
                String v = Refl.getString(contact, "peerUid");
                if (v != null) s = v;
            }
        } catch (Throwable ignored) {}
        if (s.length() > 0) selfUidCache = s;
        return s;
    }

    /** M2.6: isCoolingDown(uid). Call with LOCK held. */
    private static boolean isCoolingDownLocked(String uid) {
        Long t = FAILED_AT.get(uid);
        if (t == null) return false;
        if (SystemClock.uptimeMillis() - t.longValue()
                < RETRY_COOLDOWN_MS) return true;
        FAILED_AT.remove(uid);
        return false;
    }

    // ------------------------------------------------ sweep (M2.6)

    /** M2.6: startSweep(group). */
    private static void startSweep(long group) {
        if (group <= 0) return;
        synchronized (LOCK) {
            if (sweepGroup == group && sweepRoundNo > 0) return;
            stopSweepLocked("restart");
            sweepGroup = group;
        }
        Kernel.log("[群等级] MemberLevel: sweep start group=" + group
                + " interval=" + SWEEP_INTERVAL_MS);
        MAIN.post(SWEEP);
    }

    /** M2.6: stopSweep(reason). Call with LOCK held. */
    private static void stopSweepLocked(String reason) {
        MAIN.removeCallbacks(SWEEP);
        if (sweepGroup > 0) {
            Kernel.log("[群等级] MemberLevel: sweep stop group=" + sweepGroup
                    + " round=" + sweepRoundNo + " reason=" + reason);
        }
        sweepGroup = 0;
        sweepRoundNo = 0;
        sweepIdleRounds = 0;
        sweepLastConfirmed = 0;
    }

    private static void scheduleSweep() {
        MAIN.removeCallbacks(SWEEP);
        MAIN.postDelayed(SWEEP, SWEEP_INTERVAL_MS);
    }

    /** M2.6: sweepRound(). The member universe comes from the
     *  module registry (KNOWN) instead of CurrentGroupMembers.
     *  Chatstyle coverage fixes: (G7) an empty-registry round no
     *  longer burns one of the SWEEP_MAX_ROUNDS — it re-checks
     *  shortly instead, so a slow/failed prime cannot retire the
     *  sweep before the member table even lands; (G5) sampling
     *  filters out cooling-down / in-flight members BEFORE the
     *  50-cap and rotates its window each round, so the tail of
     *  the registry always gets its turn within the sweep's life
     *  (M2.6's identical cap is harmless there because its live
     *  table confirms most members in the seed pass). */
    private static int sweepOffset;

    private static void sweepRound() {
        final long group = activeGroup;
        synchronized (LOCK) {
            if (group <= 0 || sweepGroup != group) return;
            if (!GroupLevelBadge.enabled()) {
                stopSweepLocked("level-off");
                return;
            }
            if (sweepRoundNo >= SWEEP_MAX_ROUNDS) {
                stopSweepLocked("max-rounds");
                logCoverageLocked(group, "sweep-max-rounds");
                return;
            }
            if (KNOWN.isEmpty()) {
                Kernel.log("[群等级] MemberLevel: sweep round=pending"
                        + " group=" + group
                        + " unconfirmed=0 confirmed=0 source=none");
                MAIN.removeCallbacks(SWEEP);
                MAIN.postDelayed(SWEEP, 5000L);
                return;
            }
            sweepRoundNo++;
        }
        ArrayList<String> unconfirmed = new ArrayList<String>();
        ArrayList<String> eligible = new ArrayList<String>();
        int confirmed = 0;
        synchronized (LOCK) {
            for (Map.Entry<String, Rec> e : KNOWN.entrySet()) {
                Rec kr = e.getValue();
                if (kr != null && kr.group > 0 && kr.group != group) {
                    continue; // cross-group residue (G4 double guard)
                }
                Rec r = MAP.get(e.getKey());
                if (r == null || r.level < REAL_LEVEL_MIN) {
                    unconfirmed.add(e.getKey());
                    if (!INFLIGHT.contains(e.getKey())
                            && !isCoolingDownLocked(e.getKey())) {
                        eligible.add(e.getKey());
                    }
                } else {
                    confirmed++;
                }
            }
            if (sweepRoundNo > 1) {
                if (confirmed > sweepLastConfirmed) sweepIdleRounds = 0;
                else sweepIdleRounds++;
            }
            if (confirmed > sweepLastConfirmed) {
                sweepLastConfirmed = confirmed;
            }
        }
        List<String> take;
        synchronized (LOCK) {
            if (eligible.size() <= SWEEP_MAX_UIDS) {
                take = eligible;
                sweepOffset = 0;
            } else {
                int start = sweepOffset % eligible.size();
                take = new ArrayList<String>();
                for (int i = 0; i < SWEEP_MAX_UIDS; i++) {
                    take.add(eligible.get((start + i) % eligible.size()));
                }
                sweepOffset = start + SWEEP_MAX_UIDS;
            }
        }
        Kernel.log("[群等级] MemberLevel: sweep round=" + sweepRoundNo
                + " group=" + group + " unconfirmed=" + unconfirmed.size()
                + " confirmed=" + confirmed + " queued=" + take.size());
        if (unconfirmed.isEmpty()) {
            synchronized (LOCK) {
                stopSweepLocked("all-confirmed");
                logCoverageLocked(group, "sweep-all-confirmed");
            }
            return;
        }
        if (sweepIdleRounds >= SWEEP_MAX_IDLE_ROUNDS) {
            synchronized (LOCK) {
                stopSweepLocked("no-progress");
                logCoverageLocked(group, "sweep-no-progress");
            }
            return;
        }
        for (String uid : take) enqueue(uid);
        boolean any;
        synchronized (LOCK) { any = !QUEUED.isEmpty(); }
        if (any) {
            MAIN.removeCallbacks(FLUSH);
            MAIN.postDelayed(FLUSH, BATCH_DELAY_MS);
        }
        scheduleSweep();
    }

    /** M2.6: enqueue(uid). */
    private static void enqueue(String uid) {
        if (uid == null || uid.length() == 0) return;
        synchronized (LOCK) {
            Rec r = MAP.get(uid);
            if ((r == null || r.level < REAL_LEVEL_MIN)
                    && !isCoolingDownLocked(uid)) {
                QUEUED.add(uid);
            }
        }
    }

    /** M2.6: deliverWaiting(). */
    private static void deliverWaiting() {
        ArrayList<String> keys;
        synchronized (LOCK) { keys = new ArrayList<String>(WAITING.keySet()); }
        for (String uid : keys) {
            Rec rec;
            List<Callback> cbs;
            synchronized (LOCK) {
                Rec inMap = MAP.get(uid);
                rec = inMap != null ? inMap : merge(KNOWN.get(uid), null);
                if (rec == null) continue;
                if (inMap == null || inMap.level < REAL_LEVEL_MIN) {
                    List<Callback> l = WAITING.get(uid);
                    cbs = l == null ? null : new ArrayList<Callback>(l);
                } else {
                    List<Callback> l = WAITING.remove(uid);
                    cbs = l == null ? null : new ArrayList<Callback>(l);
                }
            }
            if (cbs == null) continue;
            for (Callback cb : cbs) deliver(cb, rec);
        }
    }

    // ------------------------------------------------ bulk detail (M2.6)

    /** M2.6: fetchQueued() — drains the queue in batches of 50
     *  through IGroupService.getMemberInfoForMqq(force=false),
     *  with a force=true pre-pass for untrusted persisted LV1s
     *  and a 10s timeout that fails whatever is still unresolved. */
    private static void fetchQueued() {
        final long group = activeGroup;
        if (group <= 0) {
            synchronized (LOCK) { QUEUED.clear(); }
            return;
        }
        final ArrayList<String> batch = new ArrayList<String>();
        synchronized (LOCK) {
            for (String uid : QUEUED) {
                if (!INFLIGHT.contains(uid)) batch.add(uid);
                if (batch.size() >= MAX_BATCH) break;
            }
            for (String uid : batch) {
                QUEUED.remove(uid);
                INFLIGHT.add(uid);
            }
        }
        if (batch.isEmpty()) return;
        boolean more;
        synchronized (LOCK) { more = !QUEUED.isEmpty(); }
        if (more) MAIN.postDelayed(FLUSH, BATCH_DELAY_MS);
        final long gen = generation;

        // Seed pass (M2.6): records already known with a stored
        // level >= 2 resolve immediately as "bulk".
        final ArrayList<String> need = new ArrayList<String>();
        for (String uid : batch) {
            Rec known;
            synchronized (LOCK) { known = KNOWN.get(uid); }
            int knownLevel = known != null ? known.level : 0;
            int max = Math.max(knownLevel, storedLevelLocked(uid));
            if (known != null && max >= REAL_LEVEL_MIN) {
                known.level = max;
                rememberLevel(uid, max);
                accept(group, gen, uid, known, "bulk");
            } else {
                need.add(uid);
            }
        }
        if (need.isEmpty()) return;

        final Runnable timeout = new Runnable() {
            @Override public void run() {
                if (gen != generation) return;
                for (String uid : need) {
                    boolean resolved;
                    synchronized (LOCK) { resolved = MAP.containsKey(uid); }
                    if (!resolved) fail(group, gen, uid, "timeout");
                }
            }
        };
        MAIN.postDelayed(timeout, TIMEOUT_MS);

        Object svc = Kernel.groupApi();
        if (svc == null) {
            MAIN.removeCallbacks(timeout);
            for (String uid : need) fail(group, gen, uid, "group service unavailable");
            return;
        }
        // Force pre-pass for untrusted persisted LV1s (M2.6).
        ArrayList<String> forceList = new ArrayList<String>();
        synchronized (LOCK) {
            for (String uid : need) {
                if (isPersistedLv1Locked(uid) && !isLv1Trusted(uid)
                        && !LV1_REVERIFIED.contains(uid)) {
                    forceList.add(uid);
                }
            }
            LV1_REVERIFIED.addAll(forceList);
        }
        if (!forceList.isEmpty()) {
            forceDetail(group, gen, forceList, timeout);
        }
        try {
            Method m = Kernel.findMethod(svc.getClass(),
                    "getMemberInfoForMqq", 4);
            if (m == null) throw new NoSuchMethodException("getMemberInfoForMqq");
            Class<?> cbType = m.getParameterTypes()[3];
            Object cb = memberListCallback(cbType, group, gen, need, timeout, false);
            Kernel.call(m, svc, Long.valueOf(group), new ArrayList<String>(need),
                    Boolean.FALSE, cb);
        } catch (Throwable t) {
            MAIN.removeCallbacks(timeout);
            for (String uid : need) {
                fail(group, gen, uid, "detail query failed: " + t);
            }
        }
    }

    /** M2.6: forceDetail(group, generation, uids, timeout) —
     *  the same query with force=true, at most once per
     *  (group, generation, uid-set) combination. */
    private static void forceDetail(final long group, final long gen,
                                    List<String> uids, final Runnable timeout) {
        if (gen != generation || group != activeGroup) return;
        ArrayList<String> list = new ArrayList<String>();
        for (String uid : uids) {
            if (uid != null && uid.length() > 0 && list.size() < MAX_BATCH) {
                list.add(uid);
            }
        }
        if (list.isEmpty()) return;
        StringBuilder key = new StringBuilder();
        key.append(group).append('@').append(gen).append('@');
        ArrayList<String> sorted = new ArrayList<String>(list);
        java.util.Collections.sort(sorted);
        for (int i = 0; i < sorted.size(); i++) {
            if (i > 0) key.append(',');
            key.append(sorted.get(i));
        }
        synchronized (LOCK) {
            if (!FORCED_BATCHES.add(key.toString())) return;
        }
        Object svc = Kernel.groupApi();
        if (svc == null) return;
        Kernel.log("[群等级] MemberLevel: force group=" + group
                + " uids=" + list.size());
        try {
            Method m = Kernel.findMethod(svc.getClass(),
                    "getMemberInfoForMqq", 4);
            if (m == null) return;
            Class<?> cbType = m.getParameterTypes()[3];
            Object cb = memberListCallback(cbType, group, gen, list, timeout, true);
            Kernel.call(m, svc, Long.valueOf(group),
                    new ArrayList<String>(list), Boolean.TRUE, cb);
        } catch (Throwable t) {
            Kernel.log("[群等级] MemberLevel: force failed group=" + group
                    + " " + t);
        }
    }

    private static Object memberListCallback(Class<?> cbType, final long group,
            final long gen, final List<String> uids, final Runnable timeout,
            final boolean forced) {
        InvocationHandler h = new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                if ("onResult".equals(method.getName()) && args != null
                        && args.length >= 3) {
                    final int code = args[0] instanceof Number
                            ? ((Number) args[0]).intValue() : -1;
                    final String msg = args[1] != null
                            ? String.valueOf(args[1]) : "";
                    final Object result = args[2];
                    MAIN.post(new Runnable() {
                        @Override public void run() {
                            onDetail(group, gen, uids, code, msg, result,
                                    timeout, forced);
                        }
                    });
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
    }

    /**
     * M2.6: onDetail(group, generation, uids, code, msg, result,
     * timeout, forced). Reconstructed from the --show-bad-code
     * decompile of the M2.6 original (spec §1.9): the returned
     * table is indexed three ways (original key / uid / uin
     * string), `real` counts level >= 2 over the WHOLE table,
     * each requested uid resolves as detail / bulk / LV1 (via
     * the candidate gate, skipped when real > 0) / ext-pending /
     * publishBest, and the aftercare force-refreshes the whole
     * batch when nothing real came back (or just the LV1s
     * otherwise) before the leftovers fall through to ext.
     */
    private static void onDetail(long group, long gen, List<String> uids,
                                 int code, String msg, Object result,
                                 Runnable timeout, boolean forced) {
        if (gen != generation || group != activeGroup) return;
        if (code != 0) {
            Kernel.log("[群等级] MemberLevel: detail query code=" + code
                    + " falling back msg=" + (msg != null ? msg : ""));
        }
        HashMap<String, Rec> byKey = new HashMap<String, Rec>();
        HashMap<String, Rec> unique = new HashMap<String, Rec>();
        if (result != null) {
            Object infos = Refl.getField(result, "infos");
            if (infos instanceof Map) {
                for (Object e : ((Map<?, ?>) infos).entrySet()) {
                    Object v = ((Map.Entry<?, ?>) e).getValue();
                    Rec r = fromHost(v);
                    if (r == null) continue;
                    Object k = ((Map.Entry<?, ?>) e).getKey();
                    if (k != null) byKey.put(String.valueOf(k), r);
                    if (r.uid != null && r.uid.length() > 0) {
                        byKey.put(r.uid, r);
                        unique.put(r.uid, r);
                        noteMember(group, r);
                    }
                    if (r.uin > 0) byKey.put(String.valueOf(r.uin), r);
                }
            }
        }
        int real = 0;
        for (Rec r : unique.values()) {
            if (r.level >= REAL_LEVEL_MIN) real++;
        }
        Kernel.log("[群等级] MemberLevel: source=detail code=" + code
                + " total=" + unique.size() + " real=" + real
                + " forced=" + forced + " group=" + group);
        if (real == 0) logLevelFields(group, gen, unique);

        ArrayList<String> pendingExt = new ArrayList<String>();
        for (String uid : uids) {
            Rec inMap;
            synchronized (LOCK) { inMap = MAP.get(uid); }
            if (inMap != null && inMap.level >= REAL_LEVEL_MIN) continue;
            Rec member;
            synchronized (LOCK) { member = KNOWN.get(uid); }
            Rec rec = byKey.get(uid);
            if (rec == null && member != null && member.uin > 0) {
                rec = byKey.get(String.valueOf(member.uin));
            }
            Rec merged = merge(member, rec);
            if (merged != null) {
                synchronized (LOCK) { KNOWN.put(uid, merged); }
            }
            boolean inflight;
            synchronized (LOCK) { inflight = INFLIGHT.contains(uid); }
            if (merged == null) {
                if (inflight) pendingExt.add(uid);
                continue;
            }
            int max = Math.max(merged.level, storedLevelLocked(uid));
            if (max >= REAL_LEVEL_MIN) {
                merged.level = max;
                accept(group, gen, uid, merged,
                        rec != null && rec.level == max ? "detail" : "bulk");
            } else if (isPersistedLv1Locked(uid)) {
                if (inflight) pendingExt.add(uid);
                else publishBest(uid, merged);
            } else if (rec != null && rec.level == 1
                    && (real > 0 || confirmLv1Candidate(uid))) {
                merged.level = 1;
                accept(group, gen, uid, merged,
                        forced ? "detail-force-lv1" : "detail-lv1");
            } else {
                if (inflight) pendingExt.add(uid);
                else publishBest(uid, merged);
            }
        }
        // Aftercare (M2.6 order): force decision first, then the
        // ext hand-off, then the timeout's fate.
        boolean allConfirmed = true;
        ArrayList<String> lv1InMap = new ArrayList<String>();
        synchronized (LOCK) {
            for (String uid : uids) {
                Rec m = MAP.get(uid);
                if (m == null || m.level < REAL_LEVEL_MIN) {
                    allConfirmed = false;
                }
                if (m != null && m.level == 1) lv1InMap.add(uid);
            }
        }
        if (!forced) {
            if (real == 0 && !allConfirmed) {
                forceDetail(group, gen, uids, timeout);
            } else if (!lv1InMap.isEmpty()) {
                forceDetail(group, gen, lv1InMap, timeout);
            }
        }
        if (!pendingExt.isEmpty()) {
            fetchExt(group, gen, pendingExt, timeout);
            return;
        }
        if (forced || real > 0 || allConfirmed) {
            MAIN.removeCallbacks(timeout);
        }
        deliverWaiting();
    }

    /** M2.6: logLevelFields — one diagnostic sample line per
     *  (group, generation). */
    private static void logLevelFields(long group, long gen,
                                       Map<String, Rec> infos) {
        String key = group + "@" + gen;
        synchronized (LOCK) {
            if (key.equals(diagnosticKey)) return;
            diagnosticKey = key;
        }
        if (infos == null || infos.isEmpty()) {
            Kernel.log("[群等级] MemberLevel: fields none group=" + group);
            return;
        }
        StringBuilder sb = new StringBuilder();
        int n = 0;
        for (Rec r : infos.values()) {
            if (n++ >= 3) break;
            if (sb.length() > 0) sb.append(" | ");
            sb.append("uid=").append(r.uid).append(" uin=").append(r.uin)
              .append(" level=").append(r.level)
              .append(" title=").append(r.title != null ? r.title : "");
        }
        Kernel.log("[群等级] MemberLevel: fields group=" + group
                + " samples[" + sb + "] source=detail");
    }

    // ------------------------------------------------ ext fetch (M2.6)

    /** M2.6: fetchExt(group, generation, pending, timeout) —
     *  IKernelGroupService.getMemberExtInfo over the session
     *  route, filter memberLevelInfo* + specialTitle. */
    private static void fetchExt(final long group, final long gen,
                                 final List<String> pending,
                                 final Runnable timeout) {
        if (SystemClock.uptimeMillis() < extDisabledUntil) {
            for (String uid : pending) {
                fail(group, gen, uid, "member ext temporarily unavailable");
            }
            MAIN.removeCallbacks(timeout);
            return;
        }
        final ArrayList<Long> uinList = new ArrayList<Long>();
        final HashMap<String, Long> uinByUid = new HashMap<String, Long>();
        for (String uid : pending) {
            Rec best = bestKnown(uid);
            long uin = best != null ? best.uin : 0L;
            if (uin > 0) {
                uinList.add(Long.valueOf(uin));
                uinByUid.put(uid, Long.valueOf(uin));
            }
        }
        if (uinList.isEmpty()) {
            for (String uid : pending) fail(group, gen, uid, "member uin unavailable");
            MAIN.removeCallbacks(timeout);
            return;
        }
        Object svc = Kernel.sessionGroup();
        if (svc == null) svc = Kernel.nativeGroup();
        if (svc == null) {
            for (String uid : pending) {
                fail(group, gen, uid, "native group service unavailable");
            }
            MAIN.removeCallbacks(timeout);
            return;
        }
        try {
            Method m = Kernel.findMethod(svc.getClass(), "getMemberExtInfo", 2);
            if (m == null) throw new NoSuchMethodException("getMemberExtInfo");
            Class<?>[] pts = m.getParameterTypes();
            Object req = pts[0].getDeclaredConstructor().newInstance();
            Refl.setField(req, "groupCode", Long.valueOf(group));
            Refl.setField(req, "sourceType", Integer.valueOf(0));
            Refl.setField(req, "uinList", new ArrayList<Long>(uinList));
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
            Class<?> cbType = pts[1];
            InvocationHandler h = new InvocationHandler() {
                @Override
                public Object invoke(Object proxy, Method method,
                                     Object[] args) {
                    if ("onResult".equals(method.getName()) && args != null
                            && args.length >= 3) {
                        final int code = args[0] instanceof Number
                                ? ((Number) args[0]).intValue() : -1;
                        final String msg = args[1] != null
                                ? String.valueOf(args[1]) : "";
                        final Object result = args[2];
                        MAIN.post(new Runnable() {
                            @Override public void run() {
                                onExt(group, gen, pending, uinByUid, code,
                                        msg, result, timeout);
                            }
                        });
                    }
                    Class<?> rt = method.getReturnType();
                    if (rt == boolean.class) return Boolean.FALSE;
                    if (rt == int.class) return Integer.valueOf(0);
                    if (rt == long.class) return Long.valueOf(0L);
                    return null;
                }
            };
            Object cb = Proxy.newProxyInstance(cbType.getClassLoader(),
                    new Class<?>[]{cbType}, h);
            Kernel.call(m, svc, req, cb);
        } catch (Throwable t) {
            synchronized (LOCK) {
                extDisabledUntil = SystemClock.uptimeMillis() + EXT_BACKOFF_MS;
            }
            for (String uid : pending) {
                fail(group, gen, uid, "member ext call failed: " + t);
            }
            MAIN.removeCallbacks(timeout);
        }
    }

    /** M2.6: onExt(group, generation, pending, uinByUid, code,
     *  msg, result, timeout). */
    private static void onExt(long group, long gen, List<String> pending,
                              Map<String, Long> uinByUid, int code, String msg,
                              Object result, Runnable timeout) {
        if (gen != generation || group != activeGroup) return;
        if (code != 0 || result == null) {
            synchronized (LOCK) {
                extDisabledUntil = SystemClock.uptimeMillis() + EXT_BACKOFF_MS;
            }
            Kernel.log("[群等级] CurrentMemberInfo: getMemberExtInfo unavailable code="
                    + code + " " + (msg != null ? msg : ""));
            for (String uid : pending) {
                fail(group, gen, uid, "member ext code=" + code + " "
                        + (msg != null ? msg : ""));
            }
            MAIN.removeCallbacks(timeout);
            return;
        }
        HashMap<Long, Object> byUin = new HashMap<Long, Object>();
        Object listObj = Refl.getField(result, "memberLevelInfo");
        if (listObj instanceof List) {
            for (Object o : (List<?>) listObj) {
                if (o == null) continue;
                long uin = Refl.getLong(o, "uin", 0);
                if (uin > 0) byUin.put(Long.valueOf(uin), o);
            }
        }
        for (String uid : pending) {
            Rec inMap;
            synchronized (LOCK) { inMap = MAP.get(uid); }
            if (inMap != null && inMap.level >= REAL_LEVEL_MIN) continue;
            Long uin = uinByUid.get(uid);
            Object ext = uin != null ? byUin.get(uin) : null;
            int extLevel = ext != null ? Refl.getInt(ext, "level", 0) : 0;
            if (ext != null) {
                long point = Refl.getLong(ext, "point", -1);
                if (point >= 0) EXT_POINTS.put(uid, Long.valueOf(point));
            }
            Rec best = bestKnown(uid);
            if (best == null) {
                fail(group, gen, uid, "member info unavailable");
                continue;
            }
            int max = Math.max(extLevel, storedLevelLocked(uid));
            if (max > 0) {
                best.level = max;
                if (max >= REAL_LEVEL_MIN) rememberLevel(uid, max);
                else rememberLv1(uid);
                if (ext != null) {
                    String title = Refl.getString(ext, "specialTitle");
                    if (title != null && title.trim().length() > 0) {
                        best.title = title;
                    }
                }
                accept(group, gen, uid, best, "ext");
            } else {
                fail(group, gen, uid, "ext level not provided");
            }
        }
        MAIN.removeCallbacks(timeout);
    }

    // ------------------------------------------------ accept / fail / merge

    /** M2.6: accept(uid, info, source, generation, group). */
    private static void accept(long group, long gen, String uid, Rec info,
                               String source) {
        if (gen != generation || group != activeGroup || info == null) return;
        Rec merged;
        List<Callback> cbs;
        synchronized (LOCK) {
            merged = merge(KNOWN.get(uid), info);
            if (merged == null) merged = info;
            int max = Math.max(merged.level,
                    Math.max(info.level, storedLevelLocked(uid)));
            if (max <= 0) {
                failLocked(group, gen, uid, "invalid level from " + source);
                return;
            }
            merged.level = max;
            INFLIGHT.remove(uid);
            FAILED_AT.remove(uid);
            KNOWN.put(uid, merged);
            MAP.put(uid, merged);
            if (max >= REAL_LEVEL_MIN) rememberLevel(uid, max);
            else rememberLv1(uid);
            // M2.6 also writes the level back into the group's
            // live member record; in the module registry that
            // record IS KNOWN (already updated above).
            Kernel.log("[群等级] MemberLevel: uid=" + uid + " uin=" + merged.uin
                    + " hit=false level=" + max + " title="
                    + (merged.title != null ? merged.title : "")
                    + " source=" + source);
            List<Callback> list = max < REAL_LEVEL_MIN
                    ? WAITING.get(uid) : WAITING.remove(uid);
            cbs = list == null ? null : new ArrayList<Callback>(list);
        }
        if (cbs != null) {
            for (Callback cb : cbs) deliver(cb, merged);
        }
    }

    /** M2.6: fail(uid, reason). */
    private static void fail(long group, long gen, String uid, String reason) {
        synchronized (LOCK) { failLocked(group, gen, uid, reason); }
    }

    private static void failLocked(long group, long gen, String uid,
                                   String reason) {
        Rec inMap = MAP.get(uid);
        if (inMap != null && inMap.level >= REAL_LEVEL_MIN) return;
        INFLIGHT.remove(uid);
        // M2.6: the cooldown stamp refreshes on EVERY failure;
        // only the first one logs.
        Long prev = FAILED_AT.put(uid,
                Long.valueOf(SystemClock.uptimeMillis()));
        if (prev == null) {
            Rec best = merge(KNOWN.get(uid), null);
            Kernel.log("[群等级] MemberLevel: uid=" + uid + " uin="
                    + (best != null ? best.uin : 0L) + " hit=false level="
                    + (best != null ? best.level : 0) + " title="
                    + (best != null && best.title != null ? best.title : "")
                    + " source=default reason=" + reason);
        }
        Rec rec = inMap != null ? inMap : merge(KNOWN.get(uid), null);
        if (rec == null) return;
        List<Callback> list = rec.level >= REAL_LEVEL_MIN
                ? WAITING.remove(uid) : WAITING.get(uid);
        if (list == null) return;
        ArrayList<Callback> cbs = new ArrayList<Callback>(list);
        for (Callback cb : cbs) deliver(cb, rec);
        // Coverage fix (chatstyle round, G6): M2.6's identical
        // 30s cooldown is backstopped by its live member table
        // (most members confirm in the seed pass, few ever reach
        // fail()); the module has no such backstop, so a failed
        // member whose cell never rebinds and whose sweep has
        // already stopped would never be asked again this
        // session. Schedule one wake-up just past the cooldown
        // that re-queues the member if still unconfirmed.
        if (prev == null) {
            final long g = group, gn = gen;
            final String u = uid;
            MAIN.postDelayed(new Runnable() {
                @Override public void run() {
                    boolean queued = false;
                    synchronized (LOCK) {
                        if (g != activeGroup || gn != generation) return;
                        Rec m = MAP.get(u);
                        if (m != null && m.level >= REAL_LEVEL_MIN) return;
                        if (isCoolingDownLocked(u)) {
                            // Stamp was refreshed by a later
                            // failure; that failure scheduled
                            // its own wake-up.
                            return;
                        }
                        queued = QUEUED.add(u);
                    }
                    if (queued) {
                        Kernel.log("[群等级] 失败重试唤醒 uid=" + u
                                + " group=" + g);
                        MAIN.removeCallbacks(FLUSH);
                        MAIN.postDelayed(FLUSH, BATCH_DELAY_MS);
                    }
                }
            }, RETRY_COOLDOWN_MS + 2000L);
        }
    }

    /** M2.6: publishBest(uid, member). */
    private static void publishBest(String uid, Rec rec) {
        List<Callback> cbs;
        synchronized (LOCK) {
            List<Callback> list = WAITING.get(uid);
            cbs = list == null ? null : new ArrayList<Callback>(list);
        }
        if (cbs == null) return;
        for (Callback cb : cbs) deliver(cb, rec);
    }

    /** M2.6: merge(primary, secondary) — field-by-field, the
     *  primary wins except for blank/empty fields; the level
     *  only ever rises from 1 to > 1 across the merge. Returns
     *  the (possibly mutated) primary, or secondary when the
     *  primary is null. Callers treat the result as the live
     *  registry record, exactly as M2.6 treats MemberInfo. */
    private static Rec merge(Rec primary, Rec secondary) {
        if (primary == null) return secondary;
        if (secondary != null && primary != secondary) {
            if (isEmpty(primary.uid)) primary.uid = secondary.uid;
            if (primary.uin <= 0) primary.uin = secondary.uin;
            if (isEmpty(primary.nick)) primary.nick = secondary.nick;
            if (isEmpty(primary.card)) primary.card = secondary.card;
            if (isEmpty(primary.remark)) primary.remark = secondary.remark;
            if (isEmpty(primary.autoRemark)) {
                primary.autoRemark = secondary.autoRemark;
            }
            if (isEmpty(primary.avatarPath)) {
                primary.avatarPath = secondary.avatarPath;
            }
            if (primary.title == null || primary.title.trim().length() == 0) {
                primary.title = secondary.title;
            }
            if (secondary.roleRank > primary.roleRank) {
                primary.roleRank = secondary.roleRank;
            }
            if (primary.level <= 1 && secondary.level > 1) {
                primary.level = secondary.level;
            }
            if (primary.group <= 0) primary.group = secondary.group;
        }
        return primary;
    }

    private static boolean isEmpty(String s) {
        return s == null || s.length() == 0;
    }

    // ------------------------------------------------ bulk ready / prime

    /**
     * M2.6: onBulkReady(members) — a whole member list landed
     * (in M2.6 from CurrentGroupMembers' bulk load; here from
     * primeGroup's getAllMemberList enumeration). RECONSTRUCTED
     * like onDetail (jadx skipped the body): records merge into
     * the registry, >= 2 confirms immediately, LV1 becomes a
     * candidate, waiting callbacks get the best records.
     */
    public static void onBulkReady(long group, Map<String, Rec> infos) {
        if (group <= 0 || infos == null || infos.isEmpty()) return;
        int real = 0;
        for (Rec r : infos.values()) {
            if (r == null || r.uid == null || r.uid.length() == 0) continue;
            noteMember(group, r);
            if (r.level >= REAL_LEVEL_MIN) real++;
            if (group != activeGroup) continue;
            Rec merged = bestKnown(r.uid);
            int lv = Math.max(merged != null ? merged.level : r.level,
                    storedLevelLocked(r.uid));
            if (lv >= REAL_LEVEL_MIN) {
                Rec into = merged != null ? merged : r;
                into.level = lv;
                rememberLevel(r.uid, lv);
                synchronized (LOCK) { MAP.put(r.uid, into); }
            }
        }
        Kernel.log("[群等级] MemberLevel: source=bulk total=" + infos.size()
                + " real=" + real + " group=" + group);
        if (group == activeGroup) logCoverage(group, "成员表装载");
        deliverWaiting();
        // M2.6: the sweep's ONLY start point is onBulkReady.
        if (group == activeGroup && GroupLevelBadge.enabled()) {
            startSweep(group);
        }
    }

    /**
     * Conversation-open prime (module adaptation, replacing
     * ServerLevel.primeGroup): enumerate the group's members
     * through IGroupService.getAllMemberList for identity AND
     * the bulk memberLevel those records carry, hand them to
     * onBulkReady, and let the sweep work through whoever is
     * still unconfirmed. Throttled to once a minute per group.
     */
    private static final ConcurrentHashMap<Long, Long> LAST_PRIME =
            new ConcurrentHashMap<Long, Long>();
    private static final java.util.HashSet<Long> PRIME_RUNNING =
            new java.util.HashSet<Long>();
    private static final java.util.HashSet<Long> DISK_REPLAYED =
            new java.util.HashSet<Long>();
    private static final String PREFS_MEMBERS = "qqmax125_members";

    public static void primeGroup(long group) {
        primeGroup(group, false);
    }

    /**
     * Chatstyle coverage fixes (G3), mirroring M2.6's
     * GroupMemberCache.load() shape — cache first, refresh
     * second, no throttle on failure:
     *  1. The member table from the last successful enumeration
     *     is persisted per group; the first prime of a process
     *     replays it into the registry (onBulkReady) BEFORE the
     *     network enumeration returns, so a cold start is not
     *     an empty registry.
     *  2. The 60s throttle is stamped only on SUCCESS. A failed
     *     attempt (no service / no result / timeout / throw)
     *     schedules exactly one retry 5s later instead of
     *     eating the throttle and leaving the whole session
     *     without a member table.
     */
    private static void primeGroup(final long group, final boolean isRetry) {
        if (group <= 0) return;
        setActiveGroup(group);
        synchronized (PRIME_RUNNING) {
            if (DISK_REPLAYED.add(group)) {
                Map<String, Rec> disk = loadMemberTable(group);
                if (disk != null && !disk.isEmpty()) {
                    Kernel.log("[群等级] CMI prime 磁盘成员表回放 group="
                            + group + " 成员=" + disk.size());
                    onBulkReady(group, disk);
                }
            }
            if (PRIME_RUNNING.contains(group)) return;
        }
        long now = System.currentTimeMillis();
        Long last = LAST_PRIME.get(group);
        if (last != null && now - last.longValue() < 60000L) return;
        synchronized (PRIME_RUNNING) { PRIME_RUNNING.add(group); }
        new Thread(new Runnable() {
            @Override public void run() {
                boolean ok = false;
                try {
                    Object api = Kernel.groupApi();
                    if (api == null) {
                        Kernel.log("[群等级] CMI prime 不可用：groupApi 为空 group="
                                + group);
                        return;
                    }
                    Method all = Kernel.findMethod(api.getClass(),
                            "getAllMemberList", 3);
                    if (all == null) {
                        Kernel.log("[群等级] CMI prime 不可用：无 getAllMemberList group="
                                + group);
                        return;
                    }
                    Class<?> cbType = all.getParameterTypes()[2];
                    final Object latch = new Object();
                    final boolean[] done = new boolean[1];
                    final Object[] resultBox = new Object[1];
                    Object cb = Proxy.newProxyInstance(
                            cbType.getClassLoader(),
                            new Class<?>[]{cbType}, new InvocationHandler() {
                                @Override
                                public Object invoke(Object proxy, Method method,
                                                     Object[] args) {
                                    if ("onResult".equals(method.getName())
                                            && args != null && args.length >= 3) {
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
                    Kernel.call(all, api, Long.valueOf(group),
                            Boolean.TRUE, cb);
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
                    if (!(infos instanceof Map)) {
                        Kernel.log("[群等级] CMI prime 无结果 group=" + group
                                + " done=" + done[0]);
                        return;
                    }
                    HashMap<String, Rec> recs = new HashMap<String, Rec>();
                    for (Object v : ((Map<?, ?>) infos).values()) {
                        Rec r = fromHost(v);
                        if (r != null && r.uid != null
                                && r.uid.length() > 0) {
                            recs.put(r.uid, r);
                        }
                    }
                    Kernel.log("[群等级] CMI prime 枚举完成 group=" + group
                            + " 成员=" + recs.size());
                    ok = true;
                    LAST_PRIME.put(group,
                            Long.valueOf(System.currentTimeMillis()));
                    saveMemberTable(group, recs);
                    onBulkReady(group, recs);
                } catch (Throwable t) {
                    Kernel.log("[群等级] CMI prime 异常 group=" + group + ": " + t);
                } finally {
                    synchronized (PRIME_RUNNING) {
                        PRIME_RUNNING.remove(group);
                    }
                    if (!ok && !isRetry) {
                        Kernel.log("[群等级] CMI prime 失败，5 秒后重试一次 group="
                                + group);
                        MAIN.postDelayed(new Runnable() {
                            @Override public void run() {
                                primeGroup(group, true);
                            }
                        }, 5000L);
                    }
                }
            }
        }, "qqmax-cmi-prime").start();
    }

    // ------------------------------------------------ member table disk cache (G3)

    /** Serializes one enumeration (uid / uin / level / nick /
     *  card / title, tab-separated, control chars stripped) into
     *  the members prefs under the group key. Capped so a huge
     *  group cannot bloat the prefs file. */
    private static void saveMemberTable(long group,
                                        Map<String, Rec> recs) {
        try {
            android.content.Context ctx = Cfg.getAppContext();
            if (ctx == null) return;
            StringBuilder sb = new StringBuilder();
            int n = 0;
            for (Rec r : recs.values()) {
                if (r == null || r.uid == null || r.uid.length() == 0) {
                    continue;
                }
                if (n++ >= 3000) break;
                sb.append(r.uid).append('\t')
                        .append(r.uin).append('\t')
                        .append(r.level).append('\t')
                        .append(cleanTab(r.nick)).append('\t')
                        .append(cleanTab(r.card)).append('\t')
                        .append(cleanTab(r.title)).append('\n');
            }
            ctx.getSharedPreferences(PREFS_MEMBERS, 0).edit()
                    .putString(String.valueOf(group), sb.toString())
                    .apply();
        } catch (Throwable t) {
            Kernel.log("[群等级] 成员表落盘失败 group=" + group + ": " + t);
        }
    }

    private static String cleanTab(String s) {
        if (s == null) return "";
        return s.replace('\t', ' ').replace('\n', ' ')
                .replace('\r', ' ');
    }

    private static Map<String, Rec> loadMemberTable(long group) {
        try {
            android.content.Context ctx = Cfg.getAppContext();
            if (ctx == null) return null;
            String raw = ctx.getSharedPreferences(PREFS_MEMBERS, 0)
                    .getString(String.valueOf(group), null);
            if (raw == null || raw.length() == 0) return null;
            HashMap<String, Rec> out = new HashMap<String, Rec>();
            for (String line : raw.split("\n")) {
                if (line.length() == 0) continue;
                String[] f = line.split("\t", -1);
                if (f.length < 3 || f[0].length() == 0) continue;
                Rec r = new Rec();
                r.uid = f[0];
                try { r.uin = Long.parseLong(f[1]); }
                catch (Throwable ignored) {}
                try { r.level = Integer.parseInt(f[2]); }
                catch (Throwable ignored) {}
                if (f.length > 3) r.nick = f[3];
                if (f.length > 4) r.card = f[4];
                if (f.length > 5) r.title = f[5];
                r.group = group;
                out.put(r.uid, r);
            }
            return out;
        } catch (Throwable t) {
            Kernel.log("[群等级] 成员表回放失败 group=" + group + ": " + t);
            return null;
        }
    }
}
