package com.tencent.qqlitepro.qqmax;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * In-app web-login CK harvest (fix17). Every automatic ticket route is
 * dead on this host (TicketManager sync reads are empty, the async wlogin
 * fetch is refused for lack of a Java-side login state, and the kernel's
 * forceFetchClientKey crashes the process natively), so the last resort
 * is the browser-shaped one: show qun.qq.com in a WebView, let the user
 * complete the ordinary QQ web login once, then read the session cookies
 * back out of CookieManager. Since fix18 every harvested CK is stored as
 * an account in WebAccounts and made the active one; AutoCk.manual()
 * uses the active account's CK whenever the pasted webmute_ck is empty.
 * The harvest runs on its own the moment the login lands back on
 * qun.qq.com — the save button is only a manual retry.
 *
 * Cookie values are NEVER written to StageLog — only field names and
 * the account uin's last 4 digits.
 */
public final class WebLoginUI {
    private WebLoginUI() {}

    private static final int BG = M3x.SURFACE;
    private static final int CARD = M3x.CARD;
    private static final int BLUE = M3x.PRIMARY;
    private static final int WHITE = Color.WHITE;
    private static final int GRAY = M3x.SUB;

    private static final String HOME_URL = "https://qun.qq.com/member.html";
    /** Cookie read order: most specific domain first (see harvest()).
     *  trio2: qinfo.clt.qq.com added — the qun_info admin endpoint
     *  (set_group_shutup) lives on that host, and
     *  cookies scoped to it (or to clt.qq.com) are NOT returned when
     *  only qun.qq.com is queried, so a CK harvested without this
     *  entry could miss keys the qinfo login check wants and come
     *  back ec=4 "no login" even right after a successful scan. */
    private static final String[] COOKIE_URLS = {
            "https://qun.qq.com", "https://qinfo.clt.qq.com",
            "https://qq.com", "https://ptlogin2.qq.com"};

    private static Dialog dialog;
    private static WebView webView;
    private static TextView statusView;
    private static Runnable onClose;
    /** Last CK this page instance saved; keeps repeat auto-harvests of
     *  the same session from toasting over and over. */
    private static String lastSavedCk;
    /** Whether this page session's single save prompt has fired. */
    private static boolean saveToastShown;
    /** The bar's primary button: 「保存CK」 until the session's first
     *  save lands, then 「完成」 (close-only, no second save). */
    private static TextView saveButton;

    public static void show(final Context ctx, final Runnable onCloseCb) {
        try {
            dismiss();
            lastSavedCk = null;
            saveToastShown = false;
            onClose = onCloseCb;
            dialog = new Dialog(ctx);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

            LinearLayout root = new LinearLayout(ctx);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(BG);

            LinearLayout head = new LinearLayout(ctx);
            head.setOrientation(LinearLayout.VERTICAL);
            int hp = dp(ctx, 16);
            head.setPadding(hp, dp(ctx, 12), hp, dp(ctx, 10));
            // BackNav (backnav round): visible close button in
            // the title row - this page previously relied on the
            // bottom bar's close text alone, and on devices where
            // the system back gesture fails the user had to hunt
            // for it.
            /*
             * 统一标题栏（无返回箭头，按维护要求）。
             * 原实现：glyphButton 返回箭头 + 20sp 白色标题，
             * 与主菜单 16sp 差 4sp，且多一个箭头按钮。
             * 现在改为 16sp 标题 + 右对齐「关闭」，返回走系统返回键 / 右滑。
             */
            LinearLayout titleRow = new LinearLayout(ctx);
            titleRow.setOrientation(LinearLayout.HORIZONTAL);
            titleRow.setGravity(Gravity.CENTER_VERTICAL);
            titleRow.setPadding(StdUi.dp(ctx, 20), StdUi.dp(ctx, 14),
                    StdUi.dp(ctx, 12), StdUi.dp(ctx, 10));

            TextView title = new TextView(ctx);
            title.setText("扫码获取CK");
            title.setTextColor(StdUi.TITLE);
            title.setTextSize(16);
            titleRow.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));

            TextView closeBtn = new TextView(ctx);
            closeBtn.setText("关闭");
            closeBtn.setTextColor(StdUi.ACCENT);
            closeBtn.setTextSize(13);
            closeBtn.setGravity(Gravity.CENTER);
            closeBtn.setPadding(StdUi.dp(ctx, 10), StdUi.dp(ctx, 6),
                    StdUi.dp(ctx, 10), StdUi.dp(ctx, 6));
            closeBtn.setClickable(true);
            closeBtn.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { dismiss(); }
            });
            titleRow.addView(closeBtn);
            head.addView(titleRow);

            statusView = new TextView(ctx);
            statusView.setText("在页面里完成 QQ 登录，回到群页面后会自动保存并启用该账号的 CK；若未自动保存，可点「保存CK」手动保存。");
            statusView.setTextColor(StdUi.HINT);
            statusView.setTextSize(11);
            statusView.setPadding(StdUi.dp(ctx, 20), StdUi.dp(ctx, 2),
                    StdUi.dp(ctx, 20), StdUi.dp(ctx, 6));
            statusView.setLineSpacing(0, 1.25f);
            head.addView(statusView);
            root.addView(head);

            webView = new WebView(ctx);
            WebSettings ws = webView.getSettings();
            ws.setJavaScriptEnabled(true);
            ws.setDomStorageEnabled(true);
            /*
             * ===== 修复「内置浏览器界面太大」（截图问题）=====
             *
             * 实测：网页按 1:1 渲染时内容远超 160dp 表面，
             * 用户只能看到左上角一小块，需要不停拖动才能找到登录按钮。
             *
             * 三个一起调才有效：
             *   1) setUseWideViewPort(false)
             *      不读网页自己的 <meta viewport>，避免 QQ 登录页
             *      按 width=device-width,initial-scale=1 撑成桌面宽度
             *   2) setInitialScale(缩到约 42%)
             *      QQ 登录页按 ~380 CSS px 设计，
             *      160dp 屏上正确比例是 160/380 ≈ 42%
             *      （上一版写成 380/160=238%，是把它放大 2.38 倍，
             *        这才是「界面太大」的真正原因）
             *   3) SINGLE_COLUMN 排版
             *      窄屏单列显示，避免横向滚动条
             */
            ws.setUseWideViewPort(false);
            ws.setLoadWithOverviewMode(true);
            ws.setSupportZoom(true);
            ws.setBuiltInZoomControls(true);
            ws.setDisplayZoomControls(false);
            ws.setLayoutAlgorithm(android.webkit.WebSettings.LayoutAlgorithm.SINGLE_COLUMN);
            try {
                float density = ctx.getResources().getDisplayMetrics().density;
                int wDp = (int) (ctx.getResources().getDisplayMetrics().widthPixels / density);
                int scale = Math.round(wDp * 100f / 380f);
                if (scale < 25) scale = 25;
                if (scale > 100) scale = 100;
                ws.setTextZoom(100);
                webView.setInitialScale(scale);
                Kernel.log("[扫码CK] WebView 缩放=" + scale + "% (屏宽 "
                        + wDp + "dp, 目标 380css)");
            } catch (Throwable t) {
                Kernel.log("[扫码CK] 缩放设置失败: " + t);
            }
            // Default user agent on purpose: it is already a mobile UA,
            // which is what the QQ web login expects.
            CookieManager cm = CookieManager.getInstance();
            cm.setAcceptCookie(true);
            try {
                cm.setAcceptThirdPartyCookies(webView, true);
            } catch (Throwable ignored) {}
            webView.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view,
                                                        WebResourceRequest request) {
                    return handleUrl(request == null || request.getUrl() == null
                            ? null : request.getUrl().toString());
                }

                @SuppressWarnings("deprecation")
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, String url) {
                    return handleUrl(url);
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    // Silent harvest: once the login session exists, the
                    // user may not even need the save button.
                    tryHarvest(false);
                    // A finished login bounces back onto qun.qq.com, and
                    // the session cookies can land a beat after the page
                    // reports finished — retry twice on a delay whenever
                    // we are back on the qun domain (fix18).
                    if (url != null && url.contains("qun.qq.com")) {
                        view.postDelayed(new Runnable() {
                            @Override public void run() { tryHarvest(false); }
                        }, 800);
                        view.postDelayed(new Runnable() {
                            @Override public void run() { tryHarvest(false); }
                        }, 2500);
                    }
                }
            });
            root.addView(webView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            LinearLayout bar = new LinearLayout(ctx);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setPadding(dp(ctx, 12), dp(ctx, 10), dp(ctx, 12), dp(ctx, 12));

            /*
             * ===== 新增「直接获取」按钮（整合 + 修复读不到 CK）=====
             *
             * 原来只有「保存CK」——而它依赖 WebView 的 CookieManager，
             * 在宿主自建 CookieStore 的环境里经常读不到 skey，
             * 用户扫码登录完还是提示「还没检测到登录票据」。
             *
             * CkHarvester 走的是宿主的 mqq.manager.TicketManager
             * （getSkey / getPskey / getPt4Token / getVkey），
             * 这是 QQ 登录态里已经存在的票据，不需要再扫码。
             *
             * 所以把这个按钮放在最左边、作为首选路径；
             * 扫码只作为「票据中心也没有」时的兜底。
             */
            bar.addView(barButton(ctx, "直接获取", true, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (statusView != null) {
                        statusView.setText("正在从宿主票据中心读取…");
                    }
                    new Thread(new Runnable() {
                        @Override public void run() {
                            final boolean ok = com.tencent.qqlitepro.qqmax
                                    .CkHarvester.harvestAndSave();
                            final String msg = com.tencent.qqlitepro.qqmax
                                    .CkHarvester.statusText();
                            new android.os.Handler(android.os.Looper.getMainLooper())
                                    .post(new Runnable() {
                                        @Override public void run() {
                                            if (statusView != null) {
                                                statusView.setText(ok
                                                        ? ("已获取：" + msg + "\n可以关闭本页了。")
                                                        : ("没取到：" + msg
                                                                + "\n请用下方网页登录，或确认已登录 QQ"));
                                            }
                                            if (ok) {
                                                try {
                                                    Toast.makeText(ctx, "CK 已获取",
                                                            Toast.LENGTH_SHORT).show();
                                                } catch (Throwable ignored) {
                                                }
                                            }
                                        }
                                    });
                        }
                    }, "qqmax-ck").start();
                }
            }));

            saveButton = barButton(ctx, "保存CK", false, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Already saved this session (the button now reads
                    // 「完成」): just close — no second save, no second
                    // toast. One save, one prompt.
                    if (lastSavedCk != null) {
                        dismiss();
                        return;
                    }
                    if (tryHarvest(true) != null) {
                        dismiss();
                    } else {
                        Toast.makeText(ctx, "还没检测到登录票据，请先在页面里完成登录",
                                Toast.LENGTH_SHORT).show();
                    }
                }
            });
            bar.addView(saveButton);
            bar.addView(barButton(ctx, "刷新页面", false, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (webView != null) webView.reload();
                }
            }));
            bar.addView(barButton(ctx, "关闭", false, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismiss();
                }
            }));
            root.addView(bar);

            // BackNav (backnav round): right-swipe dismisses.
            // The yield hit-test defers to the WebView whenever
            // the loaded page can scroll horizontally, so web
            // content keeps its own horizontal gestures.
            dialog.setContentView(BackNav.wrap(ctx, root, new Runnable() {
                @Override public void run() { dismiss(); }
            }));
            Window w = dialog.getWindow();
            if (w != null) {
                w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT);
                w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(BG));
            }
            dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface d) {
                    // The WebView must not outlive its page.
                    if (webView != null) {
                        try { webView.stopLoading(); } catch (Throwable ignored) {}
                        try { webView.destroy(); } catch (Throwable ignored) {}
                        webView = null;
                    }
                    statusView = null;
                    saveButton = null;
                    dialog = null;
                    Runnable r = onClose;
                    onClose = null;
                    if (r != null) r.run();
                }
            });
            webView.loadUrl(HOME_URL);
            dialog.show();
        } catch (Throwable t) {
            Kernel.log("WebLoginUI.show failed: " + t);
        }
    }

    /** True while the login dialog is on screen. Callers that open the
     *  page on demand (fix19: WebMute when no CK is
     *  stored) check this first so a second page never stacks on top
     *  of one the user is already looking at. */
    public static boolean isShowing() {
        try {
            return dialog != null && dialog.isShowing();
        } catch (Throwable t) {
            return dialog != null;
        }
    }

    private static void dismiss() {
        try { if (dialog != null) dialog.dismiss(); } catch (Throwable ignored) {}
        dialog = null;
    }

    /** http/https stay inside the WebView; any other scheme (app deep
     *  links the login page may try) is swallowed, never handed off. */
    private static boolean handleUrl(String url) {
        if (url == null) return true;
        if (url.startsWith("http://") || url.startsWith("https://")) return false;
        StageLog.s("WebLogin non-web scheme jump swallowed");
        return true;
    }

    /**
     * Reads the session cookies for the login domains and, when
     * they carry both a login ticket (skey or p_skey) and a parseable
     * uin, stores the merged cookie string as that account's CK in
     * WebAccounts and makes the account active. Returns the uin on
     * success, null when the login is not (fully) there yet.
     *
     * Merge rule: COOKIE_URLS are read most-specific first and the FIRST
     * value wins per cookie name — the qun.qq.com cookie string is the one
     * the group APIs were called with all along, the other two domains only
     * fill gaps (ptlogin2 is where p_skey usually lands).
     *
     * Save prompts (rename round): exactly one toast per page session,
     * fired by whichever trigger saves first (auto or the save
     * button); repeat harvests of the same login still upsert
     * silently and only refresh the status line, and the save button
     * turns into 「完成」 so it can never demand a second save.
     */
    private static String tryHarvest(boolean manual) {
        try {
            if (dialog == null) return null; // page already closed
            CookieManager cm = CookieManager.getInstance();
            LinkedHashMap<String, String> merged = new LinkedHashMap<String, String>();
            for (String u : COOKIE_URLS) {
                String c = null;
                try { c = cm.getCookie(u); } catch (Throwable ignored) {}
                if (c == null) continue;
                for (String part : c.split(";")) {
                    int eq = part.indexOf('=');
                    if (eq <= 0) continue;
                    String k = part.substring(0, eq).trim();
                    String v = part.substring(eq + 1).trim();
                    if (k.length() == 0 || v.length() == 0) continue;
                    if (!merged.containsKey(k)) merged.put(k, v);
                }
            }
            // Field NAMES only — values are tickets and never hit the log.
            StageLog.s("WebLogin harvest fields=" + merged.keySet());
            String token = merged.get("skey");
            String field = "skey";
            if (token == null || token.length() == 0) {
                token = merged.get("p_skey");
                field = "p_skey";
            }
            if (token == null || token.length() == 0) return null;
            String uin = WebAccounts.parseUin(merged);
            if (uin.length() == 0) {
                StageLog.s("WebLogin harvest: ticket present but no uin parsed, not saved");
                return null;
            }
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, String> e : merged.entrySet()) {
                if (sb.length() > 0) sb.append("; ");
                sb.append(e.getKey()).append('=').append(e.getValue());
            }
            String ck = sb.toString();
            WebAccounts.upsert(uin, ck);
            lastSavedCk = ck;
            try { cm.flush(); } catch (Throwable ignored) {}
            StageLog.s("WebLogin ck saved account=****" + WebAccounts.tail4(uin)
                    + " field=" + field + " names=" + merged.size());
            if (statusView != null) {
                statusView.setText("已自动保存并启用账号 ****" + WebAccounts.tail4(uin)
                        + " 的CK，可以关闭本页了。");
            }
            if (!saveToastShown && webView != null) {
                saveToastShown = true;
                Toast.makeText(webView.getContext(),
                        "已保存并启用账号 ****" + WebAccounts.tail4(uin) + " 的CK",
                        Toast.LENGTH_SHORT).show();
            }
            if (saveButton != null) {
                saveButton.setText("完成");
            }
            return uin;
        } catch (Throwable t) {
            Kernel.log("WebLogin harvest failed: " + t);
            return null;
        }
    }

    private static TextView barButton(Context ctx, String text, boolean primary,
                                      View.OnClickListener cl) {
        TextView b = new TextView(ctx);
        b.setText(text);
        b.setTextColor(primary ? StdUi.ACCENT : StdUi.TITLE);
        b.setTextSize(13);
        b.setGravity(Gravity.CENTER);
        b.setBackground(DarkInput.rounded(M3x.CARD, dp(ctx, 9)));
        b.setPadding(0, dp(ctx, 10), 0, dp(ctx, 10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = dp(ctx, 4);
        lp.rightMargin = dp(ctx, 4);
        b.setLayoutParams(lp);
        b.setClickable(true);
        b.setOnClickListener(cl);
        return b;
    }

    private static int dp(Context ctx, int v) {
        return (int) (v * ctx.getResources().getDisplayMetrics().density + 0.5f);
    }
}
