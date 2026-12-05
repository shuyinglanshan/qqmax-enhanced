package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Member mute via the QQ group web-admin API. The cookie (CK) comes from
 * AutoCk: by default the one the user pastes into settings (key webmute_ck);
 * with the "自动获取CK（测试）" switch on, AutoCk tries its auto sources
 * first and falls back to the pasted CK.
 *
 * Endpoint (Mojo-Webqq source, _shutup_group_member.pm):
 *   POST {qinfo.clt.qq.com|qun.qq.com}/cgi-bin/qun_info/set_group_shutup
 *   form: gc=<groupCode>, shutup_list=[{"uin":<memberUin>,"t":<seconds>}],
 *         bkn=hash33(skey from CK, or p_skey when the CK has no skey)
 *   Cookie: the credential's cookie header verbatim. Success: JSON {"ec":0,...}
 */
public class WebMute {

    private static final String[] HOSTS = {"https://qinfo.clt.qq.com", "https://qun.qq.com"};
    private static final String PATH = "/cgi-bin/qun_info/set_group_shutup";
    private static final AtomicBoolean BUSY = new AtomicBoolean(false);

    public static void mute(final Context ctx, final long groupCode, final long memberUin,
                            final int seconds) {
        if (!BUSY.compareAndSet(false, true)) {
            toast(ctx, "网页禁言：上一个还在处理中");
            return;
        }
        if (memberUin <= 0) {
            BUSY.set(false);
            toast(ctx, "网页禁言失败：拿不到对方 QQ 号");
            return;
        }
        toast(ctx, seconds == 0 ? "网页禁言：正在解除…" : "网页禁言：正在提交…");
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // Dual-source CK chain (miuiX round):
                    // hand-pasted CK first, harvested CK as
                    // fallback; a no-login verdict on one source
                    // moves to the other before anything is
                    // declared dead.
                    java.util.List<AutoCk.Cred> cands =
                            new java.util.ArrayList<AutoCk.Cred>();
                    AutoCk.Cred hand = AutoCk.manualOnly();
                    AutoCk.Cred wv = AutoCk.webviewOnly();
                    if (hand != null) cands.add(hand);
                    if (wv != null) cands.add(wv);
                    if (cands.isEmpty()) {
                        openLoginForCk(ctx);
                        return;
                    }
                    boolean anyNoLogin = false;
                    for (AutoCk.Cred cred : cands) {
                        if (!cred.hasToken()) {
                            Kernel.log("WebMute: CK 无 token 跳过: "
                                    + AutoCk.keySummary(cred));
                            continue;
                        }
                        MuteOutcome o = doMute(cred, groupCode,
                                memberUin, seconds);
                        if (o.noLogin) {
                            anyNoLogin = true;
                            if (cred.fromWebview) {
                                AutoCk.invalidate(cred);
                            }
                            continue;
                        }
                        toast(ctx, o.message);
                        return;
                    }
                    if (anyNoLogin) {
                        toast(ctx, "网页禁言失败：已存的 CK 都被服务器判为"
                                + "未登录（no login），请重新粘贴或扫码获取");
                    } else {
                        toast(ctx, "网页禁言失败：CK 里没有 skey/p_skey（"
                                + AutoCk.keySummary(cands.get(0))
                                + "），请粘贴 qun.qq.com 的完整 Cookie");
                    }
                } catch (Throwable t) {
                    Kernel.log("WebMute failed: " + t);
                    toast(ctx, "网页禁言异常：" + shortMsg(t));
                } finally {
                    BUSY.set(false);
                }
            }
        }, "qqmax-webmute").start();
    }

    private static final class MuteOutcome {
        boolean noLogin;
        String message;
    }

    /**
     * No stored CK at all (fix19): instead of only telling the user to
     * go paste one in settings, bring the web-login page up right here
     * (on the main thread — mute() resolves on a worker). The mute is
     * NOT retried automatically afterwards; when the page closes with
     * an account saved, a toast tells the user to tap mute once more.
     * A stored-but-rejected CK never lands here — resolve() returned
     * null, which since fix18 means neither a pasted CK nor an active
     * web account exists.
     */
    private static void openLoginForCk(final Context ctx) {
        StageLog.s("WebMute no CK: opening web login page");
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override public void run() {
                if (WebLoginUI.isShowing()) return;
                toast(ctx, "网页禁言：先扫码获取 CK");
                WebLoginUI.show(ctx, new Runnable() {
                    @Override public void run() {
                        String ck = WebAccounts.activeCk();
                        if (ck != null && ck.trim().length() > 0) {
                            // The save itself was already announced once
                            // inside WebLoginUI (rename round) — here we
                            // only state the next step, not the save again.
                            toast(ctx, "再点一次禁言即可");
                        }
                    }
                });
            }
        });
    }

    private static MuteOutcome doMute(AutoCk.Cred cred, long groupCode,
                                      long memberUin, int seconds)
            throws Exception {
        String bkn = String.valueOf(bkn(cred.bknToken));
        String list = "[{\"uin\":" + memberUin + ",\"t\":" + seconds + "}]";
        String form = "gc=" + groupCode
                + "&shutup_list=" + URLEncoder.encode(list, "UTF-8")
                + "&bkn=" + bkn;
        String lastReply = null;
        boolean serverEcFail = false;
        for (String host : HOSTS) {
            try {
                StageLog.s("CK post begin host=" + host);
                String reply = httpPost(host + PATH, form, cred.cookieHeader,
                        "http://qinfo.clt.qq.com/qinfo_v3/member.html");
                StageLog.s("CK post reply=" + (reply == null ? "null"
                        : reply.substring(0, Math.min(80, reply.length()))));
                lastReply = reply;
                if (reply != null && (reply.contains("\"ec\":0") || reply.contains("\"ec\": 0"))) {
                    MuteOutcome o = new MuteOutcome();
                    o.message = seconds == 0 ? "已解除禁言（网页接口）"
                            : "已禁言（网页接口） " + humanize(seconds);
                    return o;
                }
                if (reply != null && (reply.contains("\"ec\":4")
                        || reply.contains("\"ec\": 4")
                        || reply.toLowerCase().contains("no login"))) {
                    // Dead credential — the second host would only
                    // give the same answer for the same CK; let the
                    // caller chain to the other stored CK.
                    MuteOutcome o = new MuteOutcome();
                    o.noLogin = true;
                    o.message = "no login";
                    return o;
                }
                if (reply != null && reply.contains("\"ec\"")) serverEcFail = true;
            } catch (Throwable t) {
                Kernel.log("WebMute host " + host + " error: " + t);
                lastReply = "网络错误：" + shortMsg(t);
            }
        }
        if (serverEcFail && cred.isAuto()) AutoCk.invalidateAutoCache();
        MuteOutcome o = new MuteOutcome();
        o.message = "网页禁言失败，服务器返回：" + trim(lastReply, 120);
        return o;
    }

    private static String httpPost(String url, String form, String cookieHeader, String referer)
            throws Exception {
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
        InputStream is = conn.getResponseCode() >= 400 ? conn.getErrorStream() : conn.getInputStream();
        if (is == null) return "HTTP " + conn.getResponseCode() + " (no body)";
        BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line);
        br.close();
        return sb.toString();
    }

    /** QQ web bkn/g_tk: hash33 over the skey. */
    private static int bkn(String skey) {
        long hash = 5381;
        for (int i = 0; i < skey.length(); i++) {
            hash = hash + (hash << 5) + skey.charAt(i);
        }
        return (int) (hash & 0x7fffffffL);
    }

    private static String humanize(int seconds) {
        if (seconds % 86400 == 0) return (seconds / 86400) + " 天";
        if (seconds % 3600 == 0) return (seconds / 3600) + " 小时";
        if (seconds % 60 == 0) return (seconds / 60) + " 分钟";
        return seconds + " 秒";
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
