package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Rename a group member's card name （群昵称/群名片） via the QQ group
 * web-admin API — the replacement for the kernel route, which the
 * server rejects for this product (-10122 "Product does not have
 * permission to access cmd", same wall as the kernel mute command).
 *
 * Endpoint (cross-checked against three independent open-source
 * implementations of the qun web APIs — pandolia/qqbot
 * groupmanager.py GroupSetCard, hexsum/Mojo-Webqq
 * _set_group_member_card.pm, DawnNights/py-pcqq offical_api.py
 * set_group_card; all three agree):
 *   POST {qinfo.clt.qq.com|qun.qq.com}/cgi-bin/qun_info/set_group_card
 *   form: gc=<groupCode>, u=<targetUin>, name=<cardName>,
 *         src=qinfo_v3, bkn=hash33(skey from CK)
 *   Cookie: the stored web CK verbatim (same AutoCk credential the
 *   web mute uses). Reply JSON: {"ec":0,"errcode":0,"em":"ok"} on
 *   success; ec != 0 on failure with "em" carrying the reason when
 *   the server provides one.
 *
 * trio2 rework — the ec=4 "no login" failure lan hit even with a
 * CK filled in. The CK validity chain is now checked link by link:
 *  - BEFORE sending: AutoCk.missingKeys() names any key the CK
 *    lacks (uin / skey / p_skey) instead of letting the request go
 *    out and bounce off the server; and for a SELF rename the CK's
 *    own uin must equal the signed-in account — renaming oneself
 *    with somebody else's CK is blocked and explained, not sent.
 *  - The harvest side (WebLoginUI) now also reads the cookies
 *    visible on qinfo.clt.qq.com itself, so keys scoped to the
 *    very host these endpoints live on are no longer missed.
 *  - Failure semantics, by server answer:
 *      ec=4 (or em "no login")  -> the CK is DEAD, not merely
 *        unauthorized: it is invalidated (AutoCk.invalidate),
 *        the web-login page is opened, and when the page closes
 *        with a fresh CK saved the rename is retried ONCE
 *        automatically. This is the one exception to the rule
 *        below, and it exists because "no login" is a statement
 *        about the credential, not about the operation.
 *      any other ec != 0        -> a live session was refused
 *        (permission etc.): reported verbatim, the login page is
 *        NEVER opened, the CK is left untouched.
 *      no CK at all             -> web-login page, then the same
 *        one automatic retry once a CK exists.
 */
public final class WebCard {
    private WebCard() {}

    private static final String[] HOSTS = {"https://qinfo.clt.qq.com", "https://qun.qq.com"};
    private static final String PATH = "/cgi-bin/qun_info/set_group_card";
    private static final String REFERER = "http://qinfo.clt.qq.com/member.html";
    private static final AtomicBoolean BUSY = new AtomicBoolean(false);

    private static final int R_OK = 0;
    private static final int R_EC_FAIL = 1;
    private static final int R_NO_LOGIN = 2;

    private static final class Outcome {
        int kind;
        String message;
    }

    public static void setCard(final Context ctx, final long groupCode,
                               final long targetUin, final String card,
                               final boolean self) {
        setCard(ctx, groupCode, targetUin, card, self, false);
    }

    private static void setCard(final Context ctx, final long groupCode,
                                final long targetUin, final String card,
                                final boolean self, final boolean retried) {
        if (!BUSY.compareAndSet(false, true)) {
            toast(ctx, "改群昵称：上一个还在处理中");
            return;
        }
        if (groupCode <= 0) {
            BUSY.set(false);
            toast(ctx, "改群昵称失败：拿不到群号");
            return;
        }
        if (targetUin <= 0) {
            BUSY.set(false);
            toast(ctx, self ? "改群昵称失败：拿不到自己的 QQ 号"
                    : "改群昵称失败：拿不到对方 QQ 号");
            return;
        }
        toast(ctx, "改群昵称：正在提交…");
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    AutoCk.Cred cred = AutoCk.resolve();
                    if (cred == null) {
                        BUSY.set(false);
                        openLoginThenRetry(ctx, groupCode, targetUin,
                                card, self, retried,
                                "改群昵称：先扫码获取 CK");
                        return;
                    }
                    String missing = AutoCk.missingKeys(cred);
                    if (missing != null) {
                        // Do not send a CK that cannot pass the
                        // login check: name the missing keys.
                        toast(ctx, "改群昵称失败：" + missing
                                + "，请粘贴完整 Cookie 或重新网页登录");
                        return;
                    }
                    if (!cred.hasToken()) {
                        toast(ctx, "改群昵称失败：CK 里没有 skey，请粘贴 qun.qq.com 的完整 Cookie");
                        return;
                    }
                    if (self && !checkSelfConsistency(ctx, cred)) {
                        // Blocked: the CK belongs to another
                        // account. It was already explained to the
                        // user; on the first attempt, clear that
                        // wrong-account CK and offer re-login with
                        // the right account, retrying once after.
                        if (!retried) {
                            AutoCk.invalidate(cred);
                            BUSY.set(false);
                            openLoginThenRetry(ctx, groupCode, targetUin,
                                    card, self, false,
                                    "请用当前登录的 QQ 重新扫码登录网页 CK");
                        }
                        return;
                    }
                    Outcome o = doSetCard(cred, groupCode, targetUin, card, self);
                    if (o.kind == R_NO_LOGIN) {
                        if (retried) {
                            toast(ctx, "修改失败：重新登录后服务器仍返回 no login，"
                                    + "请确认扫码的是当前账号");
                            return;
                        }
                        // The server says this CK is not logged in
                        // at all: drop exactly that credential,
                        // re-login, retry once.
                        StageLog.s("WebCard ec=4 no login: invalidating CK"
                                + " and opening web login for one retry");
                        AutoCk.invalidate(cred);
                        BUSY.set(false);
                        openLoginThenRetry(ctx, groupCode, targetUin,
                                card, self, true,
                                "网页 CK 已失效（服务器 no login），请重新扫码登录");
                        return;
                    }
                    toast(ctx, o.message);
                } catch (Throwable t) {
                    Kernel.log("WebCard failed: " + t);
                    toast(ctx, "改群昵称异常：" + shortMsg(t));
                } finally {
                    BUSY.set(false);
                }
            }
        }, "qqmax-webcard").start();
    }

    /**
     * Self-rename consistency: the CK's account must be the
     * signed-in account, or the web API would rename (or refuse)
     * under the wrong identity. Returns false — after toasting the
     * mismatch with both accounts masked — when both uins are
     * known and differ. Unknown on either side: proceed (the
     * server still decides), the pre-flight key check has already
     * guaranteed the CK at least carries a uin.
     */
    private static boolean checkSelfConsistency(Context ctx, AutoCk.Cred cred) {
        try {
            long cur = MemberCard.selfUin();
            if (cur <= 0 || cred.ckUin == null || cred.ckUin.length() == 0) {
                return true;
            }
            if (String.valueOf(cur).equals(cred.ckUin)) return true;
            Kernel.log("WebCard self rename blocked: ck uin ****"
                    + WebAccounts.tail4(cred.ckUin) + " != current ****"
                    + WebAccounts.tail4(String.valueOf(cur)));
            toast(ctx, "改群昵称失败：当前网页 CK 是账号 ****"
                    + WebAccounts.tail4(cred.ckUin)
                    + " 的，与当前登录账号 ****"
                    + WebAccounts.tail4(String.valueOf(cur)) + " 不一致");
            return false;
        } catch (Throwable t) {
            return true;
        }
    }

    /**
     * Opens the web-login page (same page WebMute uses); when it
     * closes, if a usable CK now exists and this attempt has not
     * already been retried, the rename is retried once with the
     * fresh credential. Closing the page without logging in just
     * cancels the rename with a toast.
     */
    private static void openLoginThenRetry(final Context ctx,
                                           final long groupCode,
                                           final long targetUin,
                                           final String card,
                                           final boolean self,
                                           final boolean retried,
                                           final String hint) {
        StageLog.s("WebCard opening web login page (auto retry after login="
                + !retried + ")");
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override public void run() {
                if (WebLoginUI.isShowing()) return;
                toast(ctx, hint);
                WebLoginUI.show(ctx, new Runnable() {
                    @Override public void run() {
                        boolean usable = false;
                        AutoCk.Cred fresh = AutoCk.resolve();
                        if (fresh != null) {
                            usable = AutoCk.missingKeys(fresh) == null;
                        }
                        if (usable && !retried) {
                            // The save was already announced once inside
                            // WebLoginUI (rename round) — only the retry
                            // itself is announced here.
                            toast(ctx, "正在自动重试改群昵称…");
                            setCard(ctx, groupCode, targetUin, card,
                                    self, true);
                        } else if (!usable) {
                            toast(ctx, "未完成网页登录，改群昵称已取消");
                        }
                    }
                });
            }
        });
    }

    private static Outcome doSetCard(AutoCk.Cred cred, long groupCode,
                                     long targetUin, String card,
                                     boolean self) throws Exception {
        String form = "gc=" + groupCode
                + "&u=" + targetUin
                + "&name=" + URLEncoder.encode(card, "UTF-8")
                + "&src=qinfo_v3"
                + "&bkn=" + bkn(cred.bknToken);
        String lastReply = null;
        for (String host : HOSTS) {
            try {
                StageLog.s("WebCard post begin host=" + host);
                String reply = httpPost(host + PATH, form, cred.cookieHeader, REFERER);
                StageLog.s("WebCard post reply=" + (reply == null ? "null"
                        : reply.substring(0, Math.min(80, reply.length()))));
                lastReply = reply;
                int[] ec = new int[]{-999};
                String em = parseReply(reply, ec);
                if (ec[0] == 0) {
                    Outcome o = new Outcome();
                    o.kind = R_OK;
                    o.message = self
                            ? "你的群昵称已修改（新消息或重进会话后显示新名片）"
                            : "群昵称已修改（新消息或重进会话后显示新名片）";
                    return o;
                }
                if (ec[0] == 4 || isNoLogin(em)) {
                    // Dead credential — the second host would only
                    // give the same answer for the same CK.
                    Outcome o = new Outcome();
                    o.kind = R_NO_LOGIN;
                    o.message = "修改失败(4)：no login";
                    return o;
                }
                if (ec[0] != -999 && em != null && em.length() > 0) {
                    Outcome o = new Outcome();
                    o.kind = R_EC_FAIL;
                    o.message = "修改失败(" + ec[0] + ")：" + em;
                    return o;
                }
            } catch (Throwable t) {
                Kernel.log("WebCard host " + host + " error: " + t);
                lastReply = "网络错误：" + shortMsg(t);
            }
        }
        Outcome o = new Outcome();
        o.kind = R_EC_FAIL;
        o.message = "修改失败，服务器返回：" + trim(lastReply, 120);
        return o;
    }

    private static boolean isNoLogin(String em) {
        return em != null && em.toLowerCase().contains("no login");
    }

    /** @return the "em" field (may be null); ec[0] set to the ec value or -999. */
    private static String parseReply(String reply, int[] ec) {
        ec[0] = -999;
        if (reply == null) return null;
        try {
            JSONObject o = new JSONObject(reply);
            if (o.has("ec")) ec[0] = o.optInt("ec", -999);
            String em = o.optString("em", "");
            return em.length() > 0 ? em : null;
        } catch (Throwable t) {
            // Not JSON (login wall HTML etc.): fall back to the raw
            // substring check so the caller reports it verbatim.
            if (reply.contains("\"ec\":0") || reply.contains("\"ec\": 0")) ec[0] = 0;
            else if (reply.contains("\"ec\"")) ec[0] = -1;
            return null;
        }
    }

    private static String httpPost(String url, String form, String cookieHeader,
                                   String referer) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(15000);
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        conn.setRequestProperty("User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
        if (referer != null) conn.setRequestProperty("Referer", referer);
        if (cookieHeader != null) conn.setRequestProperty("Cookie", cookieHeader);
        OutputStream os = conn.getOutputStream();
        os.write(form.getBytes("UTF-8"));
        os.close();
        InputStream is = conn.getResponseCode() >= 400 ? conn.getErrorStream()
                : conn.getInputStream();
        if (is == null) return "HTTP " + conn.getResponseCode() + " (no body)";
        BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line);
        br.close();
        return sb.toString();
    }

    /** QQ web bkn/g_tk: hash33 over the skey (same as WebMute). */
    private static int bkn(String skey) {
        long hash = 5381;
        for (int i = 0; i < skey.length(); i++) {
            hash = hash + (hash << 5) + skey.charAt(i);
        }
        return (int) (hash & 0x7fffffffL);
    }

    private static String shortMsg(Throwable t) {
        String m = t.getMessage();
        return t.getClass().getSimpleName() + (m != null ? ": " + m : "");
    }

    private static String trim(String s, int max) {
        if (s == null) return "(无返回)";
        return s.length() <= max ? s : s.substring(0, max) + "…";
    }

    private static void toast(final Context ctx, final String text) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                Kernel.toast(ctx, text);
            }
        });
    }
}
