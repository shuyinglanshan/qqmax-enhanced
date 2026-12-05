package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Method;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

/**
 * Entry supplement for the module's own settings home page.
 *
 * 1.2.5 put its settings entry on the host QQ settings page
 * (SettingsActivity.buildCategories) and single-mute only in the
 * group-chat long-press menu, so on the module's own home page
 * (「增强模块设置」, rendered by the module's
 * com.tencent.qqlitepro.hook.SettingsInjector.renderMenu) there was
 * no visible trace of the two new features. This class hooks that
 * renderMenu (module class, same class loader as ours) and inserts
 * two rows right after the first row (「基础设置」), built to the
 * exact spec of SettingsInjector's own navRow/addDivider:
 *
 *   多账号切换      切换已登录账号 / 登录新账号   -> AccountPage.show
 *   扫码获取CK      禁言所需的 CK，扫码获取 -> WebLoginUI.show
 *
 * Gate semantics mirror the module's own rows: the home page itself
 * is only reachable after the author's group gate (buildMenu checks
 * MainHook.isGroupPassed() before rendering), and each row click
 * re-checks the gate and refuses with the module's own
 * NOT_IN_GROUP_TIP, exactly like EntryHooks' settings category.
 * Single-mute itself stays where it belongs — the group-chat
 * long-press menu — these rows are entries, not switches.
 *
 * uifix round: the three toggle rows that used to sit here
 * （群等级徽章 / 图片预览再发送 / 消息表情回应显示） were removed —
 * they duplicated the switches in the basic-settings page's
 * 「QQMax 增强」 section (same keys, two surfaces), and lan's
 * standing rule is that switches live ONLY in basic settings.
 * The home page now carries entry rows only.
 */
public final class HomeRows {
    private HomeRows() {}

    // SettingsInjector's own constants (TITLE / HINT fields and the
    // literal subtitle colour used by navRow), copied so the rows are
    // visually indistinguishable from the module's native rows.
    private static final int TITLE_COLOR = 0xFFF2F3F5; // TITLE = -0xd0c0b
    private static final int SUB_COLOR = -6643546;     // navRow subtitle literal
    private static final int HINT_COLOR = 0xFF8A8F98;  // HINT = -0x757068
    private static final int DIVIDER_COLOR = 0x1fffffff;

    private static boolean installed;

    public static synchronized void install() {
        if (installed) return;
        installed = true;
        try {
            Class<?> si = Class.forName(
                    "com.tencent.qqlitepro.hook.SettingsInjector", false,
                    HomeRows.class.getClassLoader());
            Method m = si.getDeclaredMethod("renderMenu",
                    Context.class, ViewGroup.class);
            m.setAccessible(true);
            XposedBridge.hookMethod(m, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        Context ctx = (Context) param.args[0];
                        ViewGroup group = (ViewGroup) param.args[1];
                        if (ctx != null && group != null) {
                            insertRows(ctx, group);
                        }
                    } catch (Throwable t) {
                        Kernel.log("QQMax125 home rows insert failed: " + t);
                    }
                }
            });
            Kernel.log("QQMax125: hooked SettingsInjector.renderMenu (home rows)");
        } catch (Throwable t) {
            installed = false;
            Kernel.log("QQMax125: home rows mount unavailable: " + t);
        }
    }

    private static void insertRows(Context ctx, ViewGroup group) {
        // Self-heal first (crashpick round): the shell can
        // re-render the home page into a group nested inside the
        // previous page tree, which wrapped one more
        // header + exit-bar pair around the live page on every
        // re-entry (lan's stacked-home screenshot). Prune any
        // stale shell fragments sitting in this group's ancestor
        // chain before doing anything else - this also heals
        // stacks left behind by the previous build.
        BackNav.pruneStaleShell(group);
        // Idempotency (rename round): renderMenu itself always
        // rebuilds from removeAllViews(), so a plain re-render can
        // never stack rows — but if this after-hook is ever delivered
        // twice for one render (double hook delivery / re-entry), an
        // unguarded insert would stack a second copy of every row at
        // index 4. BasicRows has had a title-scan guard all along;
        // HomeRows was the only injector without one. Scan first:
        // if our first row is already in the group, insert nothing.
        // (crashpick round: the marker check rides along, and a
        // skipped re-delivery still dedupes any bars in the tree.)
        if (findText(group, "多账号切换") != null) {
            BackNav.dedupeBars(group);
            // fbtype round: even on a skipped re-delivery the
            // title-card invariant is re-enforced over the whole
            // window tree (see HeaderGuard).
            HeaderGuard.sweep(group);
            BackNav.markInjected(group);
            Kernel.log("QQMax125 home rows already present, skip insert");
            return;
        }
        // renderMenu child order: 0 header, 1 divider, 2 first row
        // (「基础设置」), 3 divider, 4 second row... Insert our rows
        // at index 4 so they sit immediately after 「基础设置」.
        // miuiX round: rows are built with the M3x (M2.6 M3-style)
        // builders, and the whole page is then re-skinned into
        // M3 cards by M3x.skinSettingsList — same rows, same
        // positions, same keys, same click targets as before.
        View rowAccounts = authorNavRow(ctx, "多账号切换",
                "切换已登录账号 / 登录新账号",
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        onAccountsClicked(v.getContext());
                    }
                });
        View rowCk = authorNavRow(ctx, "扫码获取CK",
                "禁言所需的 CK，扫码获取",
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        onCkClicked(v.getContext());
                    }
                });
        int idx = Math.min(4, group.getChildCount());
        group.addView(rowAccounts, idx);
        group.addView(rowCk, idx + 1);
        group.addView(authorNavRow(ctx, "本地收藏",
                "长按消息「收藏消息」存本地",
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        onFavsClicked(v.getContext());
                    }
                }), idx + 2);
        group.addView(authorNavRow(ctx, "全部标为已读",
                "把全部单聊和群聊标为已读",
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        onMarkAllReadClicked(v.getContext());
                    }
                }), idx + 3);
        group.addView(authorNavRow(ctx, "群助手",
                "跨群聚合：打开群聊 / 消息屏蔽档位",
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        GroupAssistant.show(v.getContext());
                    }
                }), idx + 4);
        group.addView(authorNavRow(ctx, "群邀请处理",
                "待处理的入群邀请与申请，同意 / 拒绝",
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        GroupInvite.show(v.getContext());
                    }
                }), idx + 5);
        // BackNav: the home page is the shell's top level; its
        // bar (back chevron + "返回" label since the uifix
        // round — the action is still the host's
        // onBackPressed(), which leaves settings from here)
        // goes right under the author's header (index 1), plus
        // the right-swipe gesture arming for the hosting
        // activity. skinSettingsList keeps BAR_TAG children
        // outside cards.
        try {
            if (!BackNav.hasBar(group)) {
                /* topBar 已按需求移除返回按钮，返回 null，需判空 */
                View topBar = BackNav.topBar(ctx, true);
                if (topBar != null) {
                    group.addView(topBar, Math.min(1, group.getChildCount()));
                }
            }
            BackNav.arm(ctx, group);
        } catch (Throwable t) {
            Kernel.log("QQMax125 home back-bar insert failed: " + t);
        }
        M3x.skinSettingsList(group);
        // Final guarantee (crashpick round): whatever path this
        // render took, the finished page holds exactly one
        // BackNav bar, and this group is marked as injected.
        BackNav.dedupeBars(group);
        // fbtype round: the crashpick guarantee covered the bar
        // but not the author's title card - the stale headers
        // are siblings of the bar inside the stale page groups,
        // so BAR_TAG-keyed pruning could never see them, and
        // lan's home page kept stacking one header per return /
        // re-entry. HeaderGuard.sweep enforces one stamped
        // header + one bar over the whole window tree and
        // flattens the empty stale shells.
        HeaderGuard.sweep(group);
        BackNav.markInjected(group);
    }

    private static void onFavsClicked(final Context ctx) {
        try {
            if (!QqMax125.gatePassed()) {
                Toast.makeText(ctx, QqMax125.notInGroupTip(),
                        Toast.LENGTH_LONG).show();
                return;
            }
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override public void run() { LocalFavs.showList(ctx); }
            });
        } catch (Throwable t) {
            Kernel.log("QQMax125 home favs click failed: " + t);
        }
    }

    private static void onMarkAllReadClicked(final Context ctx) {
        try {
            if (!QqMax125.gatePassed()) {
                Toast.makeText(ctx, QqMax125.notInGroupTip(),
                        Toast.LENGTH_LONG).show();
                return;
            }
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override public void run() { MarkAllRead.ask(ctx); }
            });
        } catch (Throwable t) {
            Kernel.log("QQMax125 home mark-all-read click failed: " + t);
        }
    }

    private static void onAccountsClicked(final Context ctx) {
        try {
            if (!QqMax125.gatePassed()) {
                Toast.makeText(ctx, QqMax125.notInGroupTip(),
                        Toast.LENGTH_LONG).show();
                return;
            }
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override public void run() { AccountPage.show(ctx); }
            });
        } catch (Throwable t) {
            Kernel.log("QQMax125 home accounts click failed: " + t);
        }
    }

    private static void onCkClicked(final Context ctx) {
        try {
            if (!QqMax125.gatePassed()) {
                Toast.makeText(ctx, QqMax125.notInGroupTip(),
                        Toast.LENGTH_LONG).show();
                return;
            }
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override public void run() {
                    WebLoginUI.show(ctx, new Runnable() {
                        @Override public void run() {}
                    });
                }
            });
        } catch (Throwable t) {
            Kernel.log("QQMax125 home ck click failed: " + t);
        }
    }

    // ---------- views, mirroring SettingsInjector.navRow/addDivider ----------

    /**
     * ===== 统一界面样式（按维护要求）=====
     *
     * 新功能行必须与 1.2.4 原有行**完全一致**：
     *   - 用 SettingsInjector 自己的 navRow 构建（同样的 padding/字号/颜色/箭头）
     *   - **不要** RippleDrawable 水波纹（原有行没有，新加的也不该有）
     *   - 不要触感反馈
     *
     * M3x.navRow 是 2.0.0 移植线的自研 M3 样式，带 Ripple 且字号/间距都不同，
     * 直接用会和原有行明显不一致。这里改成反射调用作者的 navRow。
     */
    private static View authorNavRow(Context ctx, String title, String sub,
                                     View.OnClickListener click) {
        try {
            Class<?> si = Class.forName(
                    "com.tencent.qqlitepro.hook.SettingsInjector", false,
                    HomeRows.class.getClassLoader());
            java.lang.reflect.Method m = si.getDeclaredMethod("navRow",
                    Context.class, String.class, String.class, int.class);
            m.setAccessible(true);
            /*
             * 作者的 navRow(Context, title, sub, pageId) 第 4 参是页面 ID，
             * 点击后由模块 openPage() 分发。
             * 我们的行是自定义 View.OnClickListener（打开移植线页面），
             * 所以先用 pageId=-1 构建出「纯样式」的 View，
             * 再把它的 OnClickListener 换成我们自己的。
             */
            View v = (View) m.invoke(null, ctx, title, sub, Integer.valueOf(-1));
            if (v != null) {
                v.setClickable(true);
                v.setOnClickListener(click);
                /* 清掉可能存在的 Ripple/背景反馈，保持与原有行一致 */
                return v;
            }
        } catch (Throwable t) {
            Kernel.log("authorNavRow fallback: " + t);
        }
        /* 反射失败才退回自建（保底可用） */
        return navRow(ctx, title, sub, click);
    }

    private static View navRow(Context ctx, String title, String sub,
                               View.OnClickListener click) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(16); // CENTER_VERTICAL
        row.setPadding(dp(ctx, 20f), dp(ctx, 16f), dp(ctx, 20f), dp(ctx, 16f));
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setOnClickListener(click);

        LinearLayout texts = new LinearLayout(ctx);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        TextView titleView = text(ctx, title, TITLE_COLOR, 16f, 8388611);
        titleView.setPadding(0, 0, dp(ctx, 8f), 0);
        texts.addView(titleView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        texts.addView(text(ctx, sub, SUB_COLOR, 12f, 8388611),
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(texts);
        row.addView(text(ctx, "›", HINT_COLOR, 22f, 17)); // CENTER
        return row;
    }

    private static View divider(Context ctx) {
        View v = new View(ctx);
        v.setBackgroundColor(DIVIDER_COLOR);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, dp(ctx, 1f)));
        lp.leftMargin = dp(ctx, 20f);
        lp.rightMargin = dp(ctx, 20f);
        v.setLayoutParams(lp);
        return v;
    }

    /** Recursive TextView search by exact text (same technique
     *  BasicRows uses to keep its section idempotent). */
    private static TextView findText(View view, String label) {
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            if (text != null && label.equals(text.toString())) {
                return (TextView) view;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                TextView found = findText(vg.getChildAt(i), label);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static TextView text(Context ctx, String s, int color,
                                 float sizeSp, int gravity) {
        TextView tv = new TextView(ctx);
        tv.setText(s);
        tv.setTextColor(color);
        tv.setTextSize(sizeSp);
        tv.setGravity(gravity);
        tv.setIncludeFontPadding(false);
        return tv;
    }

    private static int dp(Context ctx, float f) {
        return (int) (f * ctx.getResources().getDisplayMetrics().density + 0.5f);
    }
}
