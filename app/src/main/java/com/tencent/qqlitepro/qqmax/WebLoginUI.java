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
             * ===== 修复「扫码获取CK 的内置浏览器界面太大」=====
             *
             * 根因：setUseWideViewPort(true) 会启用网页自己的
             * <meta name="viewport">，此时 **setInitialScale 被忽略**
             * （viewport 优先级更高）。QQ 登录页写的是
             *   width=device-width, initial-scale=1
             * 在 160dp 的表盘上按 1 CSS px = 1 dp 渲染，
             * 于是整页被放大到只有左上角一小块可见 ——
             * 用户看到的就是「界面太大、内容溢出」。
             *
             * 正确做法：关掉 wide viewport，让 WebView 用固定宽度布局，
             * 再由 setInitialScale 统一缩放；同时用 textZoom 保证
             * 文字不会被二次放大。overview mode 保留（首屏自适应）。
             */
            /*
             * ===== 缩放策略 =====
             *
             * 关掉 useWideViewPort：这样 WebView 不会去读页面里的
             * <meta viewport>（QQ 登录页写的是 width=device-width,
             * initial-scale=1，在 160dp 表盘上会按 1:1 渲染导致溢出），
             * 而是使用「固定布局宽度」模式，
             * 此时 setInitialScale 才能真正控制整体缩放比例。
             *
             * loadWithOverviewMode 保留：首屏自动缩放到完整可见。
             */
            ws.setUseWideViewPort(false);
            ws.setLoadWithOverviewMode(true);
            ws.setSupportZoom(true);
            ws.setBuiltInZoomControls(true);
            ws.setDisplayZoomControls(false);
            /* 单列排版：避免窄屏出现横向滚动条 */
            ws.setLayoutAlgorithm(android.webkit.WebSettings.LayoutAlgorithm.SINGLE_COLUMN);
            /*
             * ===== 修复「扫码获取CK 的内置浏览器界面太大」（真正的根因）=====
             *
             * 旧公式写反了：
             *     int scale = Math.round(380f * 100f / Math.max(1, wDp));
             * 表盘 wDp=160 时算出 380/160*100 = 238%，
             * 也就是把页面**放大 2.38 倍** —— 难怪整页溢出屏幕。
             *
             * setInitialScale 的语义是「按百分比缩放页面」，
             * 100 = 原始大小。QQ 登录页按手机竖屏设计，
             * 目标布局宽度约 380 CSS px，要塞进 160dp 的屏幕里，
             * 正确的比例是：
             *
             *     scale(%) = wDp / 380 * 100
             *
             * 160dp → 160/380*100 ≈ 42%，页面整体缩小到 42%，
             * 正好把 380px 宽的内容完整显示在 160dp 里。
             *
             * 配合上面关掉的 useWideViewPort：
             * 没有 viewport 干预时，setInitialScale 直接决定
             * 「1 CSS px 对应多少屏幕像素」，
             * 42% 就是 1css ≈ 0.42dp，整页等比缩小，不裁切。
             * overview mode 保留，首屏自动铺满。
             */
            try {
                float density = ctx.getResources().getDisplayMetrics().density;
                int wDp = (int) (ctx.getResources().getDisplayMetrics().widthPixels / density);
                /*
                 * 目标布局宽度：QQ 登录页在手机上是 ~380 CSS px。
                 * 若实际屏幕更宽（如 200dp），比例会 >100%，
                 * 此时不放大（保持 100%），避免字被拉大。
                 */
                int scale = Math.round(wDp * 100f / 380f);
                if (scale < 25) scale = 25;      /* 极小屏兜底 */
                if (scale > 100) scale = 100;    /* 大屏不放大 */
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
            saveButton = barButton(ctx, "保存CK", true, new View.OnClickListener() {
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
