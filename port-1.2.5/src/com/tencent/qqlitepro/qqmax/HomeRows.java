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
 *   扫码获取CK      禁言 / 改昵称所需的 CK，扫码获取 -> WebLoginUI.show
 *
 * Gate semantics mirror the module's own rows: the home page itself
 * is only reachable after the author's group gate (buildMenu checks
 * MainHook.isGroupPassed() before rendering), and each row click
 * re-checks the gate and refuses with the module's own
 * NOT_IN_GROUP_TIP, exactly like EntryHooks' settings category.
 * Single-mute itself stays where it belongs — the group-chat
 * long-press menu — these rows are entries, not switches.
 *
 * Below the two entry rows sit two toggle rows in the same visual
 * spec (state text on the right, Cfg/qqlite_settings.json backed,
 * effective immediately): 「群等级徽章」 (show_group_level_badge,
 * level-badge round) and 「图片预览再发送」
 * (image_preview_before_send, level-web round — the key existed
 * since the features2 round but had no visible switch until now).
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
        // Idempotency (rename round): renderMenu itself always
        // rebuilds from removeAllViews(), so a plain re-render can
        // never stack rows — but if this after-hook is ever delivered
        // twice for one render (double hook delivery / re-entry), an
        // unguarded insert would stack a second copy of every row at
        // index 4. BasicRows has had a title-scan guard all along;
        // HomeRows was the only injector without one. Scan first:
        // if our first row is already in the group, insert nothing.
        if (findText(group, "多账号切换") != null) {
            Kernel.log("QQMax125 home rows already present, skip insert");
            return;
        }
        // renderMenu child order: 0 header, 1 divider, 2 first row
        // (「基础设置」), 3 divider, 4 second row... Insert our two
        // rows (each followed by a divider) at index 4 so they sit
        // immediately after 「基础设置」.
        View rowAccounts = navRow(ctx, "多账号切换",
                "切换已登录账号 / 登录新账号",
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        onAccountsClicked(v.getContext());
                    }
                });
        View rowCk = navRow(ctx, "扫码获取CK",
                "禁言 / 改昵称所需的 CK，扫码获取",
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        onCkClicked(v.getContext());
                    }
                });
        int idx = Math.min(4, group.getChildCount());
        group.addView(rowAccounts, idx);
        group.addView(divider(ctx), idx + 1);
        group.addView(rowCk, idx + 2);
        group.addView(divider(ctx), idx + 3);
        group.addView(levelBadgeRow(ctx), idx + 4);
        group.addView(divider(ctx), idx + 5);
        group.addView(picPreviewRow(ctx), idx + 6);
        group.addView(divider(ctx), idx + 7);
        group.addView(reactionChipsRow(ctx), idx + 8);
        group.addView(divider(ctx), idx + 9);
        group.addView(navRow(ctx, "本地收藏",
                "长按消息「收藏消息」保存到本地",
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        onFavsClicked(v.getContext());
                    }
                }), idx + 10);
        group.addView(divider(ctx), idx + 11);
        group.addView(navRow(ctx, "全部标为已读",
                "把全部单聊和群聊标为已读",
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        onMarkAllReadClicked(v.getContext());
                    }
                }), idx + 12);
        group.addView(divider(ctx), idx + 13);
    }

    /** Toggle row for inline reaction chips under message
     *  bubbles (ReactionChips, key "reaction_chips", default on;
     *  M2.6-sync). Read by ReactionChips on every cell bind, so
     *  the toggle takes effect immediately. */
    private static View reactionChipsRow(final Context ctx) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(16);
        row.setPadding(dp(ctx, 20f), dp(ctx, 16f), dp(ctx, 20f), dp(ctx, 16f));
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout texts = new LinearLayout(ctx);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        TextView titleView = text(ctx, "消息表情回应显示", TITLE_COLOR, 16f, 8388611);
        titleView.setPadding(0, 0, dp(ctx, 8f), 0);
        texts.addView(titleView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        texts.addView(text(ctx, "在消息气泡下方常驻显示表情回应",
                SUB_COLOR, 12f, 8388611),
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(texts);

        final TextView state = text(ctx,
                ReactionChips.enabled() ? "已开启" : "已关闭",
                HINT_COLOR, 14f, 17);
        row.addView(state);
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    boolean now = !ReactionChips.enabled();
                    java.util.Map<String, Object> up =
                            new java.util.HashMap<String, Object>();
                    up.put(ReactionChips.KEY, now);
                    Cfg.saveAll(up);
                    state.setText(now ? "已开启" : "已关闭");
                    Toast.makeText(ctx, now
                            ? "消息表情回应显示已开启（新绑定的消息生效）"
                            : "消息表情回应显示已关闭", Toast.LENGTH_SHORT).show();
                } catch (Throwable t) {
                    Kernel.log("QQMax125 reaction chips toggle failed: " + t);
                }
            }
        });
        return row;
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

    /** Toggle row for the group-level nameplate badge
     *  (GroupLevelBadge, key "show_group_level_badge", default on).
     *  State is written to qqlite_settings.json via Cfg, the same
     *  file the badge reads on every bind. */
    private static View levelBadgeRow(final Context ctx) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(16);
        row.setPadding(dp(ctx, 20f), dp(ctx, 16f), dp(ctx, 20f), dp(ctx, 16f));
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout texts = new LinearLayout(ctx);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        TextView titleView = text(ctx, "群等级徽章", TITLE_COLOR, 16f, 8388611);
        titleView.setPadding(0, 0, dp(ctx, 8f), 0);
        texts.addView(titleView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        texts.addView(text(ctx, "群聊名牌旁常驻显示 LV 等级",
                SUB_COLOR, 12f, 8388611),
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(texts);

        final TextView state = text(ctx,
                GroupLevelBadge.enabled() ? "已开启" : "已关闭",
                HINT_COLOR, 14f, 17);
        row.addView(state);
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    boolean now = !GroupLevelBadge.enabled();
                    java.util.Map<String, Object> up =
                            new java.util.HashMap<String, Object>();
                    up.put(GroupLevelBadge.KEY, now);
                    Cfg.saveAll(up);
                    state.setText(now ? "已开启" : "已关闭");
                    Toast.makeText(ctx, now
                            ? "群等级徽章已开启（新绑定的消息生效）"
                            : "群等级徽章已关闭", Toast.LENGTH_SHORT).show();
                } catch (Throwable t) {
                    Kernel.log("QQMax125 level badge toggle failed: " + t);
                }
            }
        });
        return row;
    }

    /** Toggle row for preview-before-send (PicPreview, key
     *  "image_preview_before_send", default on). PicPreview reads
     *  the key from Cfg on every pick, so the toggle takes effect
     *  immediately — no restart. Off = onPicked is left completely
     *  alone and picks follow the module's original flow. */
    private static View picPreviewRow(final Context ctx) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(16);
        row.setPadding(dp(ctx, 20f), dp(ctx, 16f), dp(ctx, 20f), dp(ctx, 16f));
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout texts = new LinearLayout(ctx);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        TextView titleView = text(ctx, "图片预览再发送", TITLE_COLOR, 16f, 8388611);
        titleView.setPadding(0, 0, dp(ctx, 8f), 0);
        texts.addView(titleView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        texts.addView(text(ctx, "选图后先预览确认；关掉则走原版发送流程",
                SUB_COLOR, 12f, 8388611),
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(texts);

        final TextView state = text(ctx,
                Cfg.getBool(PicPreview.KEY_ENABLED, true) ? "已开启" : "已关闭",
                HINT_COLOR, 14f, 17);
        row.addView(state);
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    boolean now = !Cfg.getBool(PicPreview.KEY_ENABLED, true);
                    java.util.Map<String, Object> up =
                            new java.util.HashMap<String, Object>();
                    up.put(PicPreview.KEY_ENABLED, now);
                    Cfg.saveAll(up);
                    state.setText(now ? "已开启" : "已关闭");
                    Toast.makeText(ctx, now
                            ? "图片预览再发送已开启（即时生效）"
                            : "图片预览再发送已关闭，选图走原版流程（即时生效）",
                            Toast.LENGTH_SHORT).show();
                } catch (Throwable t) {
                    Kernel.log("QQMax125 pic preview toggle failed: " + t);
                }
            }
        });
        return row;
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
