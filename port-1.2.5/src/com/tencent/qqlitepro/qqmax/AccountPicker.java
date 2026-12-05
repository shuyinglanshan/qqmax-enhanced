package com.tencent.qqlitepro.qqmax;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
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
import java.util.List;
import java.util.Locale;

/**
 * Account chooser for the host login page's own 「切换账号」 button.
 *
 * The native button (LoginWithStateFragment's @id/more, wired to the
 * synthetic listener Ld/c/k/a/c/b/a;) never lists the stored accounts:
 * its onClick only navigates to the QR-login fragment
 * (action_login_with_state_fragment_to_qr_login_fragment), i.e.
 * "switch account" natively means "go scan-login a different account",
 * and the neighbouring 「登录」 button always quick-logs-in the FIRST
 * stored account (MobileQQ.getAllAccounts() -> first -> login()).
 * Switching among the already-logged-in accounts is impossible there.
 *
 * A one-call patch at the head of that listener's onClick (classes4)
 * delegates here first: when this returns true the native navigation
 * is skipped and the picker below is on screen instead. The picker
 * lists the same MSF account store AccountSwitcher reads
 * (MsfSdkUtils.getLoginedAccountList) and a tap runs the exact same
 * switch flow as the settings page's 多账号切换 (AccountSwitcher
 * .switchTo recipe + poll, then AccountSwitcher.restartApp so the old
 * host UI cold-starts as the new account) — no second switch logic.
 *
 * The login page is also reachable while logged out (peekAppRuntime()
 * may be null); AccountSwitcher.currentUin() already tolerates that
 * (it returns "" instead of null and doSwitch only ever compares with
 * uin.equals(...) / length checks), so picking an account here from
 * the logged-out state simply logs in as that stored account.
 */
public final class AccountPicker {
    private AccountPicker() {}

    /** True while a picker-initiated switch is running. */
    private static volatile boolean switching;

    /**
     * Entry point called from the patched native 「切换账号」 click
     * handler. Returns true when the tap has been taken over (picker
     * shown, or a switch is already running); false lets the host run
     * its original behaviour (account store unreadable / empty, or the
     * picker could not be shown).
     */
    public static boolean onNativeSwitchClicked(Context ctx) {
        if (ctx == null) return false;
        if (switching) {
            Toast.makeText(ctx, "正在切换中，请稍候", Toast.LENGTH_SHORT).show();
            return true;
        }
        List<AccountSwitcher.AccountInfo> accounts;
        try {
            accounts = AccountSwitcher.listAccounts();
        } catch (Throwable t) {
            Kernel.log("AccountPicker list failed: " + t);
            return false;
        }
        if (accounts == null || accounts.isEmpty()) {
            // Not a takeover: tell the user why, then let the native
            // QR-login navigation proceed as the fallback.
            Toast.makeText(ctx, "暂无已登录账号，请先用登录按钮登录",
                    Toast.LENGTH_LONG).show();
            return false;
        }
        // Only the current account is stored: there is nothing to
        // switch to, so do not take over (and do not toast) — the
        // native navigation to the QR-login page is exactly the
        // "add a new account" path in that case.
        String cur = AccountSwitcher.currentUin();
        boolean hasOther = false;
        for (AccountSwitcher.AccountInfo a : accounts) {
            String u = a.uin == null ? "" : a.uin;
            if (!u.equals(cur)) { hasOther = true; break; }
        }
        if (!hasOther) return false;
        try {
            showPicker(ctx, accounts);
            StageLog.s("AccountPicker shown, " + accounts.size() + " account(s)");
            return true;
        } catch (Throwable t) {
            Kernel.log("AccountPicker show failed: " + t);
            return false;
        }
    }

    // ---------- picker dialog ----------

    private static void showPicker(final Context ctx,
                                   List<AccountSwitcher.AccountInfo> accounts) {
        Activity act = unwrapActivity(ctx);
        if (act != null && (act.isFinishing() || act.isDestroyed())) {
            // A Dialog on a dying activity would die with BadToken;
            // throw so the caller falls back to the native behaviour.
            throw new IllegalStateException("host activity is finishing/destroyed");
        }
        final Context flowCtx = act != null ? act : ctx;

        final Dialog dialog = new Dialog(flowCtx);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout card = new LinearLayout(flowCtx);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = DarkInput.dp(flowCtx, 20);
        card.setPadding(pad, pad, pad, DarkInput.dp(flowCtx, 14));
        card.setBackground(DarkInput.rounded(DarkInput.CARD, DarkInput.dp(flowCtx, 18)));

        TextView title = new TextView(flowCtx);
        title.setText("切换账号");
        title.setTextColor(Color.WHITE);
        title.setTextSize(18);
        card.addView(title);

        TextView sub = new TextView(flowCtx);
        sub.setText("选择要切换到的账号，切换后应用会重启一次生效");
        sub.setTextColor(DarkInput.GRAY);
        sub.setTextSize(13);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = DarkInput.dp(flowCtx, 6);
        card.addView(sub, subLp);

        LinearLayout rows = new LinearLayout(flowCtx);
        rows.setOrientation(LinearLayout.VERTICAL);
        String cur = AccountSwitcher.currentUin();
        for (final AccountSwitcher.AccountInfo info : accounts) {
            String iu = info.uin == null ? "" : info.uin;
            rows.addView(accountRow(flowCtx, info, iu.equals(cur),
                    new Runnable() {
                        @Override public void run() {
                            dialog.dismiss();
                            startSwitch(flowCtx, info);
                        }
                    }));
        }
        ScrollView scroll = new ScrollView(flowCtx);
        scroll.addView(rows);
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (int) (flowCtx.getResources().getDisplayMetrics().heightPixels * 0.45f));
        scLp.topMargin = DarkInput.dp(flowCtx, 14);
        card.addView(scroll, scLp);

        TextView cancel = new TextView(flowCtx);
        cancel.setText("取消");
        cancel.setTextColor(DarkInput.GRAY);
        cancel.setTextSize(16);
        cancel.setGravity(android.view.Gravity.CENTER);
        cancel.setPadding(0, DarkInput.dp(flowCtx, 12), 0, DarkInput.dp(flowCtx, 4));
        cancel.setClickable(true);
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        card.addView(cancel);

        dialog.setContentView(card);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(
                    Color.TRANSPARENT));
            w.setLayout((int) (flowCtx.getResources().getDisplayMetrics().widthPixels * 0.92),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    /** One account row: uin + state line, same wording as the settings page. */
    private static View accountRow(final Context ctx,
                                   final AccountSwitcher.AccountInfo info,
                                   final boolean isCurrent,
                                   final Runnable onPick) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setBackground(DarkInput.rounded(DarkInput.FIELD, DarkInput.dp(ctx, 12)));
        int hp = DarkInput.dp(ctx, 14);
        row.setPadding(hp, DarkInput.dp(ctx, 12), hp, DarkInput.dp(ctx, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = DarkInput.dp(ctx, 10);
        row.setLayoutParams(lp);

        TextView t = new TextView(ctx);
        t.setText(info.uin == null || info.uin.length() == 0 ? "（未知账号）" : info.uin);
        t.setTextColor(Color.WHITE);
        t.setTextSize(16);
        row.addView(t);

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
        s.setTextColor(isCurrent ? DarkInput.BLUE : DarkInput.GRAY);
        s.setTextSize(13);
        s.setPadding(0, DarkInput.dp(ctx, 3), 0, 0);
        row.addView(s);

        row.setClickable(true);
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (isCurrent) {
                    Toast.makeText(ctx, "已是当前账号", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (onPick != null) onPick.run();
            }
        });
        return row;
    }

    // ---------- switch flow (same path as the settings page) ----------

    /**
     * Mirrors QQMaxSettingsUI.startSwitch's callback handling: the
     * AccountSwitcher.switchTo recipe + poll does the work; on success
     * toast and AccountSwitcher.restartApp (the old host UI does not
     * follow a bare runtime switch), on failure toast the message.
     * Progress callbacks are dropped here — the picker is dismissed by
     * then and milestones are surfaced as toasts instead.
     */
    private static void startSwitch(final Context ctx,
                                    final AccountSwitcher.AccountInfo info) {
        switching = true;
        final String uin = info.uin == null ? "" : info.uin;
        StageLog.s("AccountPicker switch begin ****" + WebAccounts.tail4(uin));
        Toast.makeText(ctx, "正在切换到账号 " + uin + " …",
                Toast.LENGTH_LONG).show();
        // switchTo is contracted to call back exactly once, but guard
        // anyway: a duplicate onDone must not double-toast/restart.
        final java.util.concurrent.atomic.AtomicBoolean doneOnce =
                new java.util.concurrent.atomic.AtomicBoolean(false);
        try {
            AccountSwitcher.switchTo(info, new AccountSwitcher.Progress() {
                @Override public void onProgress(String text) {
                    // No status line on the login page; onDone reports.
                }

                @Override public void onDone(final boolean ok, final String message) {
                    if (!doneOnce.compareAndSet(false, true)) return;
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override public void run() {
                            if (ok) {
                                String hint = message + "，正在重启应用生效 …";
                                try {
                                    String wa = WebAccounts.activeUin();
                                    if (wa != null && wa.length() > 0
                                            && !wa.equals(uin)) {
                                        hint += "（网页 CK 仍是账号 " + wa
                                                + " 的，重启后可在基础设置切换）";
                                    }
                                } catch (Throwable ignored) {}
                                Toast.makeText(ctx, hint, Toast.LENGTH_LONG).show();
                                boolean restarted = false;
                                try {
                                    Context appCtx = ctx.getApplicationContext();
                                    restarted = AccountSwitcher.restartApp(
                                            appCtx != null ? appCtx : ctx);
                                } catch (Throwable t) {
                                    restarted = false;
                                }
                                if (!restarted) {
                                    // Release the guard only when the
                                    // process stays alive; after a
                                    // successful restart it dies anyway.
                                    switching = false;
                                    Toast.makeText(ctx, message
                                                    + "（自动重启失败，请手动重启应用生效）",
                                            Toast.LENGTH_LONG).show();
                                }
                            } else {
                                switching = false;
                                Toast.makeText(ctx, message, Toast.LENGTH_LONG).show();
                            }
                        }
                    });
                }
            });
        } catch (Throwable t) {
            // switchTo is not supposed to throw synchronously (it works
            // on its own thread), but never leave the guard latched.
            switching = false;
            Kernel.log("AccountPicker switchTo threw: " + t);
            Toast.makeText(ctx, "切换失败：" + t.getClass().getSimpleName(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private static Activity unwrapActivity(Context ctx) {
        Context c = ctx;
        for (int i = 0; i < 12 && c != null; i++) {
            if (c instanceof Activity) return (Activity) c;
            if (c instanceof ContextWrapper) {
                c = ((ContextWrapper) c).getBaseContext();
            } else {
                return null;
            }
        }
        return null;
    }
}
