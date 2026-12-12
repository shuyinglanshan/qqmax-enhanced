package com.tencent.qqlitepro.qqmax;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Settings pages for the two features this module update adds, opened
 * from the 「多账号与禁言」 category that EntryHooks injects into the
 * host settings (moye SettingsActivity.buildCategories — the same
 * injection point the module's own SettingsInjector uses).
 *
 * Pages and flows are the built-in (xi2.6 fix21–25 / fix17–19) ones:
 *  - main: 多账号切换 entry + 网页禁言 CK section (paste CK /
 *    扫码获取CK / 网页CK账号切换)
 *  - accounts: host MSF account store list, switch (confirm -> recipe
 *    -> auto-restart), delete, add via the host login page
 *  - web accounts: harvested CK accounts, set active / delete / add
 * Config keys are the built-in's, stored in the module's own settings
 * file (host filesDir/qqlite_settings.json, via Cfg).
 */
public final class AccountPage {
    private AccountPage() {}

    private static final int BG = M3x.SURFACE; // M3 surface #000000
    private static final int CARD = DarkInput.CARD;
    private static final int WHITE = Color.WHITE;
    private static final int BLUE = DarkInput.BLUE;
    private static final int GRAY = DarkInput.GRAY;

    private static Dialog dialog;
    private static ScrollView content;
    /** BackNav page state: 0 = main, 1 = accounts, 2 = web CK
     *  accounts. The right-swipe gesture and the header button
     *  share it: sub-page -> back to main, main -> dismiss. */
    private static int pageId;

    private static volatile boolean acctSwitching;
    private static TextView acctStatus;
    private static final java.util.List<TextView> acctButtons =
            new java.util.ArrayList<TextView>();

    public static void show(final Context ctx) {
        try {
            dismiss();
            Cfg.setAppContext(ctx);
            dialog = new Dialog(ctx);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            content = new ScrollView(ctx);
            content.setBackgroundColor(BG);
            // BackNav (backnav round): right-swipe anywhere on
            // the page performs the header button's action.
            dialog.setContentView(BackNav.wrap(ctx, content, new Runnable() {
                @Override public void run() { onBackNav(ctx); }
            }));
            Window w = dialog.getWindow();
            if (w != null) {
                w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT);
                w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(BG));
            }
            showMain(ctx);
            dialog.show();
        } catch (Throwable t) {
            Kernel.log("AccountPage.show failed: " + t);
        }
    }

    private static void dismiss() {
        try { if (dialog != null) dialog.dismiss(); } catch (Throwable ignored) {}
        dialog = null;
    }

    /** BackNav back action: sub-pages return to the main page,
     *  the main page closes the dialog. */
    private static void onBackNav(Context ctx) {
        if (pageId != 0) showMain(ctx);
        else dismiss();
    }

    private static void setPage(LinearLayout page) {
        content.removeAllViews();
        content.addView(page);
        content.scrollTo(0, 0);
    }

    // ---------- main page ----------

    private static void showMain(final Context ctx) {
        pageId = 0;
        LinearLayout page = page(ctx);
        page.addView(header(ctx, new Runnable() {
            @Override public void run() { dismiss(); }
        }, "拓展功能", null, true));

        /* ==================== 区块 1：账号 ==================== */
        page.addView(section(ctx, "账号", null));
        page.addView(navRow(ctx, "多账号切换", accountsStatus(), new Runnable() {
            @Override public void run() { showAccounts(ctx); }
        }));

        /* ==================== 区块 2：网页禁言 ==================== */
        page.addView(section(ctx, "网页禁言", null));
        /*
         * ===== CK 入口整合（需求）=====
         *
         * 原来只有一个「扫码获取CK」，而它依赖 WebView 的 CookieManager，
         * 在宿主自建 CookieStore 的环境里经常读不到 skey
         * —— 用户扫码登录完还是提示「还没检测到登录票据」。
         *
         * 现在分成两级：
         *   ① 直接获取CK  ：走宿主 mqq.manager.TicketManager（首选，无需扫码）
         *   ② 扫码获取CK  ：WebView 兜底（票据中心也没有时用）
         * 两个入口都在同一页，用户不必去别处找。
         */
        page.addView(navRow(ctx, "直接获取CK", ckDirectStatus(), new Runnable() {
            @Override public void run() {
                ckDirectFetch(ctx);
            }
        }));
        page.addView(navRow(ctx, "扫码获取CK", webviewCkStatus(), new Runnable() {
            @Override public void run() {
                WebLoginUI.show(ctx, new Runnable() {
                    @Override public void run() { showMain(ctx); }
                });
            }
        }));
        page.addView(textRow(ctx, "网页登录 CK", "webmute_ck"));
        page.addView(navRow(ctx, "网页CK账号切换", webAccountsStatus(), new Runnable() {
            @Override public void run() { showWebAccounts(ctx); }
        }));

        /* ==================== 区块 3：群管理 ==================== */
        page.addView(section(ctx, "群管理", null));
        page.addView(navRow(ctx, "群助手", "跨群聚合 / 消息屏蔽档位", new Runnable() {
            @Override public void run() { GroupAssistant.show(ctx); }
        }));
        page.addView(navRow(ctx, "群邀请处理", "待处理的入群邀请与申请", new Runnable() {
            @Override public void run() { GroupInvite.show(ctx); }
        }));
        page.addView(navRow(ctx, "群等级", "群成员等级徽章与详情", new Runnable() {
            @Override public void run() {
                ctx.startActivity(mainActivityIntent(ctx));
            }
        }));

        /* ==================== 区块 4：会话工具 ==================== */
        page.addView(section(ctx, "会话工具", null));
        page.addView(navRow(ctx, "本地收藏", "长按消息「收藏消息」存本地",
                new Runnable() {
                    @Override public void run() { LocalFavs.showList(ctx); }
                }));
        page.addView(navRow(ctx, "全部标为已读", "把全部单聊和群聊标为已读", new Runnable() {
            @Override public void run() { MarkAllRead.ask(ctx); }
        }));

        setPage(page);
    }

    /** 回到宿主主界面（群等级等功能的入口） */
    private static android.content.Intent mainActivityIntent(Context ctx) {
        android.content.Intent i = new android.content.Intent();
        i.setClassName(ctx, "com.tencent.qqnt.watch.app.JumpActivity");
        i.setAction("com.tencent.qqnt.watch.action.MAINACTIVITY");
        i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
        return i;
    }

    private static String accountsStatus() {
        String cur = AccountSwitcher.currentUin();
        if (cur == null || cur.length() == 0) return "QQ 本体账号一键切换";
        return "当前账号 " + cur;
    }

    private static String webviewCkStatus() {
        String uin = WebAccounts.activeUin();
        if (uin == null || uin.length() == 0) return "未获取 · 在应用内登录一次即可保存";
        return "已启用账号 " + uin;
    }

    private static String webAccountsStatus() {
        /*
         * 改为走 CkHarvester 的统一状态描述：
         * 同时显示账号尾号与 CK 长度，便于判断「到底有没有真的读到 CK」。
         * 原来的 "当前启用：uin" 看不出 CK 是否存在，
         * 用户遇到读不到 CK 时无从判断。
         */
        try {
            String s = com.tencent.qqlitepro.qqmax.CkHarvester.statusText();
            if (s != null && !s.isEmpty()) {
                return s;
            }
        } catch (Throwable ignored) {
        }
        String uin = WebAccounts.activeUin();
        if (uin == null || uin.length() == 0) return "未设置";
        return "当前启用：" + uin;
    }

    /** 「直接获取CK」行右侧的状态文字 */
    private static String ckDirectStatus() {
        try {
            String uin = WebAccounts.activeUin();
            String ck = WebAccounts.activeCk();
            if (uin != null && !uin.isEmpty()
                    && ck != null && !ck.isEmpty()) {
                return "已有 CK · ****" + WebAccounts.tail4(uin);
            }
        } catch (Throwable ignored) {
        }
        return "从宿主票据中心读取，无需扫码";
    }

    /** 一键从 TicketManager 取 CK（后台线程，结果回主线程提示） */
    private static void ckDirectFetch(final Context ctx) {
        Kernel.toast(ctx, "正在读取…");
        new Thread(new Runnable() {
            @Override public void run() {
                final boolean ok = com.tencent.qqlitepro.qqmax.CkHarvester.harvestAndSave();
                final String status = com.tencent.qqlitepro.qqmax.CkHarvester.statusText();
                final String detail;
                if (ok) {
                    detail = "已获取并启用：" + status;
                } else {
                    detail = "没取到（" + status + "）\n"
                            + "如果一直失败，请用「扫码获取CK」走网页登录";
                }
                new android.os.Handler(android.os.Looper.getMainLooper())
                        .post(new Runnable() {
                            @Override public void run() {
                                Kernel.log("[CK] 直接获取 " + (ok ? "成功" : "失败")
                                        + " " + status);
                                Kernel.toast(ctx, ok ? "CK 已获取" : "没取到 CK");
                                try {
                                    showMain(ctx);
                                } catch (Throwable ignored) {
                                }
                            }
                        });
            }
        }, "qqmax-ck").start();
    }

    // ---------- web CK accounts page ----------

    private static void showWebAccounts(final Context ctx) {
        pageId = 2;
        LinearLayout page = page(ctx);
        page.addView(header(ctx, new Runnable() {
            @Override public void run() { showMain(ctx); }
        }, "网页CK账号切换", "网页禁言使用当前启用账号的 CK", false));
        page.addView(section(ctx, "已保存账号", null));
        java.util.List<WebAccounts.Account> accounts = WebAccounts.list();
        String active = WebAccounts.activeUin();
        if (accounts.isEmpty()) {
            page.addView(note(ctx, "还没有保存的网页 CK 账号。点下面「添加账号（网页登录）」，"
                    + "在应用内登录一次就会自动保存并启用。"));
        }
        for (final WebAccounts.Account ac : accounts) {
            page.addView(webAccountRow(ctx, ac, ac.uin.equals(active)));
        }
        page.addView(actionRow(ctx, "添加账号（网页登录）", new Runnable() {
            @Override public void run() {
                WebLoginUI.show(ctx, new Runnable() {
                    @Override public void run() { showWebAccounts(ctx); }
                });
            }
        }));
        setPage(page);
    }

    private static View webAccountRow(final Context ctx, final WebAccounts.Account ac,
                                      boolean isActive) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(DarkInput.rounded(CARD, dp(ctx, 16)));
        int hp = dp(ctx, 16);
        card.setPadding(hp, dp(ctx, 14), hp, dp(ctx, 14));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = dp(ctx, 10);
        card.setLayoutParams(clp);
        TextView t = new TextView(ctx);
        t.setText(ac.uin.length() == 0 ? "（未知账号）" : ac.uin);
        t.setTextColor(WHITE);
        t.setTextSize(16);
        card.addView(t);
        TextView s = new TextView(ctx);
        String when = ac.ts > 0
                ? new SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(new Date(ac.ts))
                : "未知时间";
        s.setText("保存于 " + when + (isActive ? " · 当前启用" : ""));
        s.setTextColor(isActive ? BLUE : GRAY);
        s.setTextSize(13);
        s.setPadding(0, dp(ctx, 3), 0, 0);
        card.addView(s);
        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setPadding(0, dp(ctx, 12), 0, 0);
        if (!isActive) {
            bar.addView(smallButton(ctx, "设为当前", true, new Runnable() {
                @Override public void run() {
                    WebAccounts.setActive(ac.uin);
                    Toast.makeText(ctx, "已切换到账号 " + ac.uin, Toast.LENGTH_SHORT).show();
                    showWebAccounts(ctx);
                }
            }));
        }
        bar.addView(smallButton(ctx, "删除", false, new Runnable() {
            @Override public void run() {
                WebAccounts.remove(ac.uin);
                Toast.makeText(ctx, "已删除账号 " + ac.uin, Toast.LENGTH_SHORT).show();
                showWebAccounts(ctx);
            }
        }));
        card.addView(bar);
        return card;
    }

    // ---------- QQ account switching page ----------

    private static void showAccounts(final Context ctx) {
        pageId = 1;
        LinearLayout page = page(ctx);
        page.addView(header(ctx, new Runnable() {
            @Override public void run() { showMain(ctx); }
        }, "多账号切换", "QQ 本体已登录账号", false));
        page.addView(note(ctx, "账号列表来自宿主的已登录账号库。点「切换到此账号」确认后，"
                + "应用会自动重启一次以加载新账号的会话。添加新账号：点下方「添加新账号」"
                + "打开登录页扫码登录新号，登录过的账号会自动出现在此列表中，之后可在此一键切换。"));
        page.addView(section(ctx, "已登录账号", null));
        final TextView status = new TextView(ctx);
        status.setText(acctSwitching ? "正在切换账号 …" : "");
        status.setTextColor(GRAY);
        status.setTextSize(14);
        status.setPadding(dp(ctx, 2), 0, dp(ctx, 2), dp(ctx, 8));
        status.setLineSpacing(0, 1.25f);
        acctStatus = status;
        page.addView(status);
        acctButtons.clear();

        java.util.List<AccountSwitcher.AccountInfo> accounts = null;
        String loadError = null;
        try {
            accounts = AccountSwitcher.listAccounts();
        } catch (Throwable t) {
            loadError = t.getClass().getSimpleName() + ": " + t.getMessage();
            Kernel.log("showAccounts list failed: " + t);
        }
        if (loadError != null) {
            page.addView(note(ctx, "读取账号列表失败：" + loadError));
        } else if (accounts == null || accounts.isEmpty()) {
            page.addView(note(ctx, "账号库里还没有账号记录。按上面的方法登录新账号后，"
                    + "它会自动出现在这里。"));
        } else {
            String cur = AccountSwitcher.currentUin();
            for (final AccountSwitcher.AccountInfo info : accounts) {
                page.addView(qqAccountRow(ctx, info, info.uin.equals(cur)));
            }
        }
        page.addView(actionRow(ctx, "添加新账号", new Runnable() {
            @Override public void run() { onAddAccount(ctx); }
        }));
        page.addView(note(ctx, "打开宿主登录页登录新账号，不用退出当前账号；"
                + "登录成功后，新账号会自动出现在上面的列表里。"));
        setPage(page);
    }

    private static void onAddAccount(final Context ctx) {
        if (acctSwitching) {
            Toast.makeText(ctx, "正在切换中，请稍候", Toast.LENGTH_SHORT).show();
            return;
        }
        if (AccountSwitcher.openLoginPage(ctx)) {
            dismiss();
            Toast.makeText(ctx, "请扫码登录新账号，登录后回多账号页即可切换",
                    Toast.LENGTH_LONG).show();
            return;
        }
        DarkConfirm.show(ctx, "添加新账号",
                "将退出当前账号并打开登录页，登新号后回本页即可切回原账号（原账号记录不会丢）。",
                "退出并登录新号", true, new DarkConfirm.OnConfirm() {
                    @Override public void onConfirm() {
                        if (!AccountSwitcher.hostLogout()) {
                            Toast.makeText(ctx, "自动退出失败，请去「我的」页面点「退出帐号」，"
                                            + "再扫码登录新号",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }
                        Toast.makeText(ctx, "已退出当前账号，正在重启打开登录页 …",
                                Toast.LENGTH_LONG).show();
                        if (!AccountSwitcher.restartApp(ctx)) {
                            Toast.makeText(ctx, "已退出当前账号，请手动重启应用打开登录页",
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private static View qqAccountRow(final Context ctx,
                                     final AccountSwitcher.AccountInfo info,
                                     final boolean isCurrent) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(DarkInput.rounded(CARD, dp(ctx, 16)));
        int hp = dp(ctx, 16);
        card.setPadding(hp, dp(ctx, 14), hp, dp(ctx, 14));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = dp(ctx, 10);
        card.setLayoutParams(clp);
        TextView t = new TextView(ctx);
        t.setText(info.uin == null || info.uin.length() == 0 ? "（未知账号）" : info.uin);
        t.setTextColor(WHITE);
        t.setTextSize(16);
        card.addView(t);
        TextView s = new TextView(ctx);
        StringBuilder sub = new StringBuilder();
        if (isCurrent) sub.append("当前账号");
        else if (info.logined) sub.append("已登录");
        else sub.append("登录已失效");
        if (info.loginTime > 0) {
            if (sub.length() > 0) sub.append(" · ");
            sub.append("最近登录 ").append(new SimpleDateFormat("MM-dd HH:mm",
                    Locale.getDefault()).format(new Date(info.loginTime)));
        }
        s.setText(sub.toString());
        s.setTextColor(isCurrent ? BLUE : GRAY);
        s.setTextSize(13);
        s.setPadding(0, dp(ctx, 3), 0, 0);
        card.addView(s);
        if (!isCurrent) {
            LinearLayout bar = new LinearLayout(ctx);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setPadding(0, dp(ctx, 12), 0, 0);
            TextView sw = smallButton(ctx, "切换到此账号", true, new Runnable() {
                @Override public void run() { confirmSwitch(ctx, info); }
            });
            TextView del = smallButton(ctx, "删除", false, new Runnable() {
                @Override public void run() { confirmDeleteAccount(ctx, info); }
            });
            if (acctSwitching) {
                sw.setEnabled(false);
                del.setEnabled(false);
            }
            acctButtons.add(sw);
            acctButtons.add(del);
            bar.addView(sw);
            bar.addView(del);
            card.addView(bar);
        }
        return card;
    }

    private static void confirmSwitch(final Context ctx,
                                      final AccountSwitcher.AccountInfo info) {
        if (acctSwitching) {
            Toast.makeText(ctx, "正在切换中，请稍候", Toast.LENGTH_SHORT).show();
            return;
        }
        DarkConfirm.show(ctx, "切换账号",
                "切换到账号 " + info.uin + "？当前账号不会退出登录。",
                "切换", false, new DarkConfirm.OnConfirm() {
                    @Override public void onConfirm() { startSwitch(ctx, info); }
                });
    }

    private static void startSwitch(final Context ctx,
                                    final AccountSwitcher.AccountInfo info) {
        acctSwitching = true;
        setAcctButtonsEnabled(false);
        setAcctStatus("正在切换到账号 " + info.uin + " …");
        AccountSwitcher.switchTo(info, new AccountSwitcher.Progress() {
            @Override public void onProgress(final String text) {
                postUi(new Runnable() {
                    @Override public void run() { setAcctStatus(text); }
                });
            }

            @Override public void onDone(final boolean ok, final String message) {
                postUi(new Runnable() {
                    @Override public void run() {
                        acctSwitching = false;
                        if (ok) {
                            String hint = message + "，正在重启应用生效 …";
                            String wa = WebAccounts.activeUin();
                            if (wa != null && wa.length() > 0
                                    && !wa.equals(info.uin)) {
                                hint += "（网页 CK 仍是账号 " + wa
                                        + " 的，重启后可在设置页切换）";
                            }
                            setAcctStatus(hint);
                            Toast.makeText(ctx, hint, Toast.LENGTH_LONG).show();
                            if (!AccountSwitcher.restartApp(ctx)) {
                                // Rebuild FIRST, then write the status:
                                // showAccounts() replaces the page, and
                                // writing to the old status view before
                                // the rebuild lost the message entirely
                                // (rename-round audit find).
                                showAccounts(ctx);
                                setAcctButtonsEnabled(true);
                                setAcctStatus(message
                                        + "（自动重启失败，请手动重启应用生效）");
                            }
                        } else {
                            setAcctButtonsEnabled(true);
                            setAcctStatus(message);
                            Toast.makeText(ctx, message, Toast.LENGTH_LONG).show();
                        }
                    }
                });
            }
        });
    }

    private static void confirmDeleteAccount(final Context ctx,
                                             final AccountSwitcher.AccountInfo info) {
        if (acctSwitching) {
            Toast.makeText(ctx, "正在切换中，请稍候", Toast.LENGTH_SHORT).show();
            return;
        }
        if (info.uin != null && info.uin.equals(AccountSwitcher.currentUin())) {
            Toast.makeText(ctx, "不能删除当前账号，请先切换到其他账号",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        DarkConfirm.show(ctx, "删除账号",
                "将移除账号 " + info.uin + " 的登录信息，本地消息缓存仍会保留。",
                "删除", true, new DarkConfirm.OnConfirm() {
                    @Override public void onConfirm() {
                        try {
                            AccountSwitcher.deleteAccount(info.uin);
                            Toast.makeText(ctx, "已删除账号 " + info.uin,
                                    Toast.LENGTH_SHORT).show();
                        } catch (Throwable t) {
                            Toast.makeText(ctx, "删除失败："
                                            + t.getClass().getSimpleName() + ": "
                                            + t.getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                        showAccounts(ctx);
                    }
                });
    }

    private static void setAcctStatus(String text) {
        try { if (acctStatus != null) acctStatus.setText(text); }
        catch (Throwable ignored) {}
    }

    private static void setAcctButtonsEnabled(boolean enabled) {
        for (TextView b : acctButtons) {
            try { b.setEnabled(enabled); } catch (Throwable ignored) {}
        }
    }

    private static void postUi(Runnable r) {
        if (Looper.myLooper() == Looper.getMainLooper()) r.run();
        else new Handler(Looper.getMainLooper()).post(r);
    }

    // ---------- shared rows / scaffolding ----------

    private static LinearLayout page(Context ctx) {
        LinearLayout page = new LinearLayout(ctx);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(BG);
        int pad = dp(ctx, 16);
        page.setPadding(pad, dp(ctx, 10), pad, dp(ctx, 28));
        return page;
    }

    /**
     * 统一标题栏（**无返回按钮**，与原版设置界面一致）。
     *
     * 原实现：22sp 白色标题 + 34sp「‹」返回箭头，与主菜单 16sp 差异明显。
     * 现在：16sp 标题，右侧「关闭」，返回交由系统返回键 / 右滑手势
     * （BackNav.wrap 已接管，见 show()）。
     */
    private static View header(final Context ctx, final Runnable back,
                               String title, String subtitle, boolean close) {
        LinearLayout head = new LinearLayout(ctx);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(android.view.Gravity.CENTER_VERTICAL);
        head.setPadding(StdUi.dp(ctx, 20), StdUi.dp(ctx, 14),
                StdUi.dp(ctx, 12), StdUi.dp(ctx, 10));

        LinearLayout texts = new LinearLayout(ctx);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));

        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextColor(StdUi.TITLE);
        t.setTextSize(16);
        texts.addView(t);

        if (subtitle != null) {
            TextView s = new TextView(ctx);
            s.setText(subtitle);
            s.setTextColor(StdUi.SUB);
            s.setTextSize(12);
            s.setPadding(0, StdUi.dp(ctx, 2), 0, 0);
            texts.addView(s);
        }
        head.addView(texts);

        if (close && back != null) {
            TextView c = new TextView(ctx);
            c.setText("关闭");
            c.setTextColor(StdUi.ACCENT);
            c.setTextSize(13);
            c.setGravity(android.view.Gravity.CENTER);
            c.setPadding(StdUi.dp(ctx, 10), StdUi.dp(ctx, 6),
                    StdUi.dp(ctx, 10), StdUi.dp(ctx, 6));
            c.setClickable(true);
            c.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { back.run(); }
            });
            head.addView(c);
        }
        return head;
    }


    /** 分组标题：原版 12sp / HINT，不用蓝色 */
    private static View section(Context ctx, String title, String description) {
        LinearLayout sec = new LinearLayout(ctx);
        sec.setOrientation(LinearLayout.VERTICAL);
        sec.setPadding(StdUi.dp(ctx, 20), StdUi.dp(ctx, 14),
                StdUi.dp(ctx, 20), StdUi.dp(ctx, 6));
        TextView t = new TextView(ctx);
        t.setText(title);
        /* 与原版 SettingsInjector.section 一致：14sp + ACCENT 蓝 */
        t.setTextColor(StdUi.ACCENT);
        t.setTextSize(14);
        t.setIncludeFontPadding(false);
        sec.addView(t);
        if (description != null) {
            TextView d = new TextView(ctx);
            d.setText(description);
            d.setTextColor(StdUi.HINT);
            d.setTextSize(11);
            d.setPadding(0, StdUi.dp(ctx, 4), 0, 0);
            d.setLineSpacing(0, 1.25f);
            sec.addView(d);
        }
        return sec;
    }


    private static TextView note(Context ctx, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(StdUi.HINT);
        tv.setTextSize(11);
        tv.setPadding(StdUi.dp(ctx, 20), StdUi.dp(ctx, 6), StdUi.dp(ctx, 20), StdUi.dp(ctx, 6));
        tv.setLineSpacing(0, 1.25f);
        return tv;
    }

    /**
     * 行外壳：参数与原版 SettingsInjector.navRow 完全一致
     * （标题 16sp / 副标题 12sp / 内边距 20dp×16dp）。
     * 不再使用独立圆角卡片，改为整行贴边，视觉上与主菜单同一套。
     */
    private static LinearLayout cardShell(Context ctx, String title, String subtitle) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(android.view.Gravity.CENTER_VERTICAL);
        card.setPadding(StdUi.dp(ctx, 20), StdUi.dp(ctx, 16),
                StdUi.dp(ctx, 20), StdUi.dp(ctx, 16));
        LinearLayout texts = new LinearLayout(ctx);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextColor(StdUi.TITLE);
        t.setTextSize(16);
        texts.addView(t);
        if (subtitle != null && subtitle.length() > 0) {
            TextView s = new TextView(ctx);
            s.setText(subtitle);
            s.setTextColor(StdUi.SUB);
            s.setTextSize(12);
            s.setPadding(0, StdUi.dp(ctx, 2), 0, 0);
            s.setLineSpacing(0, 1.2f);
            texts.addView(s);
        }
        card.addView(texts, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        card.setLayoutParams(lp);
        return card;
    }

    private static TextView chevron(Context ctx) {
        TextView t = new TextView(ctx);
        t.setText("\u203a");
        t.setTextColor(StdUi.HINT);
        t.setTextSize(22);
        t.setGravity(android.view.Gravity.CENTER);
        return t;
    }

    private static View navRow(Context ctx, String title, String subtitle, final Runnable go) {
        LinearLayout card = cardShell(ctx, title, subtitle);
        card.addView(chevron(ctx));
        card.setClickable(true);
        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { go.run(); }
        });
        return card;
    }

    private static View actionRow(Context ctx, String title, final Runnable act) {
        LinearLayout card = cardShell(ctx, title, null);
        card.setClickable(true);
        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { act.run(); }
        });
        return card;
    }

    private static View textRow(final Context ctx, String label, final String key) {
        final String value = Cfg.getString(key, "");
        LinearLayout card = cardShell(ctx, label,
                value == null || value.length() == 0 ? "未填写" : "已填写（点开修改）");
        card.addView(chevron(ctx));
        card.setClickable(true);
        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                DarkInput.show(ctx, label, null, Cfg.getString(key, ""), true, false,
                        new DarkInput.OnOk() {
                            @Override public void onOk(String text) {
                                Map<String, Object> m = new HashMap<String, Object>();
                                m.put(key, text.trim());
                                Cfg.saveAll(m);
                                // One action, one prompt (rename round):
                                // the paste path used to save in complete
                                // silence while the scan path toasted —
                                // same single confirmation everywhere.
                                Toast.makeText(ctx, "CK 已保存",
                                        Toast.LENGTH_SHORT).show();
                                showMain(ctx);
                            }
                        });
            }
        });
        return card;
    }

    private static TextView smallButton(Context ctx, String text, boolean primary,
                                        final Runnable act) {
        TextView b = new TextView(ctx);
        b.setText(text);
        b.setTextColor(primary ? BLUE : WHITE);
        b.setTextSize(14);
        b.setGravity(android.view.Gravity.CENTER);
        b.setBackground(DarkInput.rounded(M3x.CARD_HIGH, dp(ctx, 16)));
        b.setPadding(dp(ctx, 16), dp(ctx, 8), dp(ctx, 16), dp(ctx, 8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = dp(ctx, 8);
        b.setLayoutParams(lp);
        b.setClickable(true);
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { act.run(); }
        });
        return b;
    }

    private static int dp(Context ctx, int v) {
        return (int) (v * ctx.getResources().getDisplayMetrics().density + 0.5f);
    }
}
