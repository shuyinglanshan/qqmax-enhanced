package com.tencent.qqlitepro.qqmax;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Multi-account store for WebView-harvested CKs (fix18).
 *
 * fix17 kept a single harvested CK in webview_ck. Now every account the
 * user logs into on the WebLoginUI page gets its own entry and one of
 * them is "active" — the one AutoCk.manual() falls back to when the
 * pasted webmute_ck is empty.
 *
 * Storage (both in the module settings file, via Cfg):
 *   webview_accounts   — a JSONArray string, items {"uin","ck","ts"}
 *   webview_active_uin — the active account's uin ("" when none)
 *
 * Migration: the first time the accounts key is read while it has never
 * been written (empty default, as opposed to a written "[]"), a legacy
 * webview_ck is seeded in as a single account and made active, so a
 * fix17 user keeps their CK without logging in again.
 *
 * The legacy webview_ck / webview_ck_ts keys are kept mirroring the
 * active account on every write, so anything still reading them — and a
 * downgrade to fix17 — sees the same CK the resolver would use.
 */
public final class WebAccounts {
    private WebAccounts() {}

    private static final String K_ACCOUNTS = "webview_accounts";
    private static final String K_ACTIVE = "webview_active_uin";
    private static final String K_LEGACY_CK = "webview_ck";
    private static final String K_LEGACY_TS = "webview_ck_ts";

    public static final class Account {
        public final String uin;
        public final String ck;
        /** Save time, epoch millis (0 when unknown). */
        public final long ts;

        Account(String uin, String ck, long ts) {
            this.uin = uin;
            this.ck = ck;
            this.ts = ts;
        }
    }

    /** All stored accounts, oldest first. Triggers the legacy migration. */
    public static synchronized List<Account> list() {
        return load();
    }

    /** The active account's uin, "" when none is active. */
    public static synchronized String activeUin() {
        load(); // make sure the legacy migration ran
        String a = Cfg.getString(K_ACTIVE, "");
        return a == null ? "" : a;
    }

    /** The active account's CK, or null when there is none. */
    public static synchronized String activeCk() {
        List<Account> all = load();
        String a = Cfg.getString(K_ACTIVE, "");
        if (a == null) return null;
        for (Account ac : all) {
            if (ac.uin.equals(a)) return ac.ck;
        }
        return null;
    }

    /** Adds a new account or refreshes an existing one's CK, and makes it the active one. */
    public static synchronized void upsert(String uin, String ck) {
        List<Account> all = load();
        long now = System.currentTimeMillis();
        boolean found = false;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).uin.equals(uin)) {
                all.set(i, new Account(uin, ck, now));
                found = true;
                break;
            }
        }
        if (!found) all.add(new Account(uin, ck, now));
        persist(all, uin);
    }

    /** Makes an existing account the active one; unknown uins are ignored. */
    public static synchronized void setActive(String uin) {
        List<Account> all = load();
        for (Account ac : all) {
            if (ac.uin.equals(uin)) {
                persist(all, uin);
                return;
            }
        }
    }

    /**
     * Removes an account. When the removed account was the active one,
     * activation moves to the first remaining account — or clears when
     * none are left — so the resolver never points at a deleted CK.
     */
    public static synchronized void remove(String uin) {
        List<Account> all = load();
        String active = Cfg.getString(K_ACTIVE, "");
        List<Account> kept = new ArrayList<Account>();
        for (Account ac : all) {
            if (!ac.uin.equals(uin)) kept.add(ac);
        }
        if (uin.equals(active)) {
            active = kept.isEmpty() ? "" : kept.get(0).uin;
        }
        persist(kept, active == null ? "" : active);
    }

    // ---------- storage ----------

    private static List<Account> load() {
        String raw = Cfg.getString(K_ACCOUNTS, "");
        if (raw == null || raw.length() == 0) {
            // Never written (a written empty list reads back as "[]"):
            // one chance to seed from the fix17 single-CK keys.
            seedFromLegacy();
            raw = Cfg.getString(K_ACCOUNTS, "");
            if (raw == null || raw.length() == 0) return new ArrayList<Account>();
        }
        List<Account> out = new ArrayList<Account>();
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String ck = o.optString("ck", "");
                if (ck.length() == 0) continue;
                out.add(new Account(o.optString("uin", ""), ck, o.optLong("ts", 0)));
            }
        } catch (Throwable ignored) {}
        return out;
    }

    private static void seedFromLegacy() {
        String ck = Cfg.getString(K_LEGACY_CK, "");
        if (ck == null || ck.trim().length() == 0) return;
        long ts = 0;
        try { ts = Long.parseLong(Cfg.getString(K_LEGACY_TS, "0")); }
        catch (Throwable ignored) {}
        String uin = parseUin(ck);
        List<Account> seed = new ArrayList<Account>();
        seed.add(new Account(uin, ck.trim(), ts));
        persist(seed, uin);
        StageLog.s("WebAccounts migrated legacy webview_ck as account ****" + tail4(uin));
    }

    private static void persist(List<Account> all, String activeUin) {
        try {
            JSONArray arr = new JSONArray();
            String activeCk = "";
            long activeTs = 0;
            for (Account ac : all) {
                JSONObject o = new JSONObject();
                o.put("uin", ac.uin);
                o.put("ck", ac.ck);
                o.put("ts", ac.ts);
                arr.put(o);
                if (ac.uin.equals(activeUin)) {
                    activeCk = ac.ck;
                    activeTs = ac.ts;
                }
            }
            Map<String, Object> up = new HashMap<String, Object>();
            up.put(K_ACCOUNTS, arr.toString());
            up.put(K_ACTIVE, activeUin == null ? "" : activeUin);
            up.put(K_LEGACY_CK, activeCk);
            up.put(K_LEGACY_TS, String.valueOf(activeTs));
            Cfg.saveAll(up);
        } catch (Throwable t) {
            Kernel.log("WebAccounts persist failed: " + t);
        }
    }

    // ---------- uin parsing ----------

    /**
     * uin out of a cookie string: the uin value, else p_uin, with its
     * "o0" prefix and any remaining non-digits stripped. "" when absent.
     */
    public static String parseUin(String ck) {
        if (ck == null) return "";
        Map<String, String> map = new HashMap<String, String>();
        AutoCk.parseCookies(ck, map);
        return parseUin(map);
    }

    public static String parseUin(Map<String, String> cookies) {
        String v = cookies.get("uin");
        if (v == null || v.length() == 0) v = cookies.get("p_uin");
        if (v == null) return "";
        String s = v.trim();
        if (s.startsWith("o0")) s = s.substring(2);
        else if (s.startsWith("o")) s = s.substring(1);
        return s.replaceAll("[^0-9]", "");
    }

    /** Last 4 digits of a uin, for logs and toasts that must not carry the whole id. */
    public static String tail4(String uin) {
        if (uin == null) return "";
        return uin.length() <= 4 ? uin : uin.substring(uin.length() - 4);
    }
}
