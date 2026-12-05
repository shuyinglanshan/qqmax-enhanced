package com.tencent.qqlitepro.qqmax;

import java.util.HashMap;
import java.util.Map;

/**
 * Web-CK provider for WebMute.
 *
 * fix18 removed the whole automatic ticket fetch. Every route was proven
 * dead on this host: TicketManager sync reads come back empty (the NT
 * build keeps no web tickets in the Java layer), the async wlogin fetch
 * is refused instantly for lack of a Java-side login state, and the
 * kernel's forceFetchClientKey crashes the process natively on any
 * calling thread. What remains is the stored CKs, in order:
 *
 *   1. webmute_ck — the CK the user pastes into settings. Always wins
 *      and is never overwritten or cleared by anything in this class.
 *   2. the active WebView account (see WebAccounts) — a CK harvested by
 *      the in-app web login page (WebLoginUI) after the user logs in
 *      once in the built-in browser. Parsed exactly like the pasted one
 *      and reported under the same SRC_MANUAL source; only the resolve()
 *      log line tells the two apart.
 *
 * Nothing here blocks or touches the network any more.
 */
public final class AutoCk {
    private AutoCk() {}

    public static final String SRC_MANUAL = "manual";

    /** Immutable credential snapshot for one operation. */
    public static final class Cred {
        public final String cookieHeader;
        /** Value the bkn hash is computed over (skey preferred, else p_skey). May be empty for a token-less stored CK. */
        public final String bknToken;
        public final String source;
        /** QQ number parsed out of this CK (uin / p_uin), "" when absent. */
        public final String ckUin;
        /** True when this snapshot came from the active WebView
         *  account; false when it is the user-pasted webmute_ck. */
        public final boolean fromWebview;
        /** True when the CK carries an skey (not only p_skey). */
        public final boolean hasSkey;

        Cred(String cookieHeader, String bknToken, String source,
             String ckUin, boolean fromWebview, boolean hasSkey) {
            this.cookieHeader = cookieHeader;
            this.bknToken = bknToken;
            this.source = source;
            this.ckUin = ckUin;
            this.fromWebview = fromWebview;
            this.hasSkey = hasSkey;
        }

        public boolean isAuto() {
            return !SRC_MANUAL.equals(source);
        }

        public boolean hasToken() {
            return bknToken != null && bknToken.length() > 0;
        }
    }

    /** Set by manual(): true when the credential it last returned came
     *  from the active WebView account rather than the pasted CK. Lets
     *  resolve() tell the two apart in its log line while Cred.source
     *  stays SRC_MANUAL for both. */
    private static volatile boolean manualFromWebview;

    /** Full resolution: just the stored CKs (see class header). */
    public static Cred resolve() {
        Cred m = manual();
        StageLog.s("AutoCk resolve: " + (m == null
                ? "no stored CK"
                : "stored CK source=" + (manualFromWebview ? "webview" : "pasted")
                        + " hasToken=" + m.hasToken()));
        return m;
    }

    /** Non-blocking presence check. Since fix18 there is nothing to
     *  fetch, so this is the same stored-CK lookup as resolve(). */
    public static Cred peek() {
        return manual();
    }

    /**
     * The stored CKs, pasted one first. Null when neither is set; token
     * may be empty when the stored CK has neither skey nor p_skey.
     * webmute_ck (user-pasted) always wins and is never touched here;
     * when it is empty, the active WebView account's CK fills in.
     */
    public static Cred manual() {
        String ck = Cfg.getString("webmute_ck", "");
        if (ck != null && ck.trim().length() > 0) {
            manualFromWebview = false;
            return credFromCk(ck.trim());
        }
        String wv = WebAccounts.activeCk();
        if (wv != null && wv.trim().length() > 0) {
            manualFromWebview = true;
            return credFromCk(wv.trim());
        }
        manualFromWebview = false;
        return null;
    }

    /** The user-pasted CK only (webmute_ck), or null. */
    public static Cred manualOnly() {
        String ck = Cfg.getString("webmute_ck", "");
        if (ck == null || ck.trim().length() == 0) return null;
        boolean prev = manualFromWebview;
        manualFromWebview = false;
        Cred c = credFromCk(ck.trim());
        manualFromWebview = prev;
        return c;
    }

    /** The active WebView-harvested account's CK only, or null. */
    public static Cred webviewOnly() {
        String wv = WebAccounts.activeCk();
        if (wv == null || wv.trim().length() == 0) return null;
        boolean prev = manualFromWebview;
        manualFromWebview = true;
        Cred c = credFromCk(wv.trim());
        manualFromWebview = prev;
        return c;
    }

    /**
     * Presence summary of the keys the web-admin endpoints care
     * about — names and 有/无 only, never values. Used in toasts
     * and logs so a rejected CK can be pinpointed ("this CK has
     * uin and skey but no p_skey") instead of a generic verdict.
     */
    public static String keySummary(Cred c) {
        if (c == null) return "无 CK";
        Map<String, String> map = new HashMap<String, String>();
        parseCookies(c.cookieHeader == null ? "" : c.cookieHeader, map);
        return "uin=" + yn(map.get("uin") != null || map.get("p_uin") != null)
                + " skey=" + yn(map.get("skey") != null)
                + " p_skey=" + yn(map.get("p_skey") != null)
                + " 来源=" + (c.fromWebview ? "扫码收割" : "手填");
    }

    private static String yn(boolean b) { return b ? "有" : "无"; }

    private static Cred credFromCk(String ck) {
        Map<String, String> map = new HashMap<String, String>();
        parseCookies(ck, map);
        String skey = map.get("skey");
        String token = skey;
        if (token == null || token.length() == 0) token = map.get("p_skey");
        if (token == null) token = "";
        return new Cred(ck, token, SRC_MANUAL, WebAccounts.parseUin(map),
                manualFromWebview,
                skey != null && skey.length() > 0);
    }

    /**
     * Pre-flight key check for the qun_info web-admin endpoints
     * (trio2). Returns null when the credential carries everything
     * the server's login check can ask for — a uin (uin or p_uin)
     * and a session token (skey or p_skey) — otherwise a short
     * human-readable list of exactly what is missing, so the caller
     * can tell the user BEFORE the request goes out instead of
     * letting the server answer ec=4 "no login".
     */
    public static String missingKeys(Cred c) {
        if (c == null) return "没有任何 CK";
        StringBuilder sb = new StringBuilder();
        if (c.ckUin == null || c.ckUin.length() == 0) {
            sb.append("uin");
        }
        if (!c.hasToken()) {
            if (sb.length() > 0) sb.append("、");
            sb.append("skey/p_skey");
        }
        return sb.length() == 0 ? null
                : "CK 缺少 " + sb.toString() + " 字段";
    }

    /**
     * Drops the exact credential that the server just proved dead
     * (ec=4 "no login", trio2): a WebView account is removed from
     * WebAccounts (activation moves to any remaining account); the
     * pasted webmute_ck is cleared. Other stored credentials are
     * not touched. Callers follow this with the web-login page and
     * (on success) one automatic retry.
     */
    public static void invalidate(Cred c) {
        if (c == null) return;
        try {
            if (c.fromWebview) {
                if (c.ckUin != null && c.ckUin.length() > 0) {
                    WebAccounts.remove(c.ckUin);
                    StageLog.s("AutoCk invalidated webview account ****"
                            + WebAccounts.tail4(c.ckUin) + " (server: no login)");
                }
            } else {
                Map<String, Object> up = new HashMap<String, Object>();
                up.put("webmute_ck", "");
                Cfg.saveAll(up);
                StageLog.s("AutoCk invalidated pasted webmute_ck (server: no login)");
            }
        } catch (Throwable t) {
            Kernel.log("AutoCk invalidate failed: " + t);
        }
    }

    /**
     * Kept for the WebMute call sites: they drop the "auto
     * cache" when the server answers ec!=0 for an auto credential. There
     * is no auto cache — and no auto credential — since fix18, so this is
     * a deliberate no-op that only leaves a log line.
     */
    public static void invalidateAutoCache() {
        StageLog.s("AutoCk invalidateAutoCache ignored (no auto cache since fix18)");
    }

    // ---------- shared helpers ----------

    /** Splits a Cookie header into name->value. Package-private: WebAccounts reuses it. */
    static void parseCookies(String c, Map<String, String> out) {
        for (String part : c.split(";")) {
            int eq = part.indexOf('=');
            if (eq > 0) {
                String k = part.substring(0, eq).trim();
                String v = part.substring(eq + 1).trim();
                if (v.length() > 0) out.put(k, v);
            }
        }
    }
}
