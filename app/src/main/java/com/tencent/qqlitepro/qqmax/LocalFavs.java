package com.tencent.qqlitepro.qqmax;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Local message favorites (M2.6-sync port of M2.6's
 * LocalMessageFavorites).
 *
 * M2.6 stores favorited messages locally and gives them their
 * own page. The module does the same in watch form: a long-press
 * row 「收藏消息」 saves the message (text or a type summary,
 * sender, conversation, time) into a module-private
 * SharedPreferences JSON list (newest first, capped at 200), and
 * the module home page gets a 「本地收藏」 row that lists them;
 * tapping an item offers deletion. Everything stays on-device —
 * no upload, no server — same as M2.6's design.
 */
public final class LocalFavs {
    private LocalFavs() {}

    private static final String PREFS = "qqmax125_favs";
    private static final String KEY_ITEMS = "items";
    private static final int MAX_ITEMS = 200;

    public static void install(ClassLoader cl) {
        MenuRow.install(cl, "本地收藏", "收藏消息", "⭐",
                new MenuRow.OnPick() {
                    @Override public void onPick(Context ctx, Object record) {
                        save(ctx, record);
                    }
                });
    }

    // ------------------------------------------------------------ storage

    private static SharedPreferences prefs(Context ctx) {
        Context app = ctx == null ? Cfg.getAppContext() : ctx;
        if (app == null) return null;
        try {
            return app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        } catch (Throwable t) {
            return null;
        }
    }

    private static JSONArray load(Context ctx) {
        SharedPreferences p = prefs(ctx);
        if (p == null) return new JSONArray();
        try {
            String raw = p.getString(KEY_ITEMS, "[]");
            return new JSONArray(raw == null ? "[]" : raw);
        } catch (Throwable t) {
            return new JSONArray();
        }
    }

    private static void store(Context ctx, JSONArray items) {
        SharedPreferences p = prefs(ctx);
        if (p == null) return;
        try {
            p.edit().putString(KEY_ITEMS, items.toString()).apply();
        } catch (Throwable t) {
            Kernel.log("[本地收藏] 保存失败: " + t);
        }
    }

    private static void save(Context ctx, Object record) {
        try {
            String text = MsgText.describe(record);
            JSONObject item = new JSONObject();
            item.put("text", text);
            item.put("sender", MsgText.senderName(record));
            int chatType = Refl.getInt(record, "chatType", 0);
            item.put("group", chatType == 2);
            String peerName = Refl.getString(record, "peerName");
            if (peerName == null || peerName.length() == 0) {
                peerName = Refl.getString(record, "peerUid");
            }
            item.put("peer", peerName == null ? "" : peerName);
            long msgTime = Refl.getLong(record, "msgTime", 0);
            item.put("time", msgTime > 0 ? msgTime * 1000L
                    : System.currentTimeMillis());
            JSONArray items = load(ctx);
            JSONArray next = new JSONArray();
            next.put(item);
            for (int i = 0; i < items.length() && next.length() < MAX_ITEMS; i++) {
                next.put(items.get(i));
            }
            store(ctx, next);
            Kernel.toast(ctx, "已收藏到本地收藏");
            Kernel.log("[本地收藏] saved: " + text);
        } catch (Throwable t) {
            Kernel.log("[本地收藏] save failed: " + t);
            Kernel.toast(ctx, "收藏失败");
        }
    }

    // ------------------------------------------------------------ list UI

    public static void showList(final Context ctx) {
        try {
            final JSONArray items = load(ctx);
            final Dialog dialog = new Dialog(ctx);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

            /*
             * 版面统一：去掉「圆角卡片外壳 + 20dp 全向 padding」，
             * 改为原版设置页结构（标题栏 20/14/12/10dp，列表左右 20dp）。
             */
            LinearLayout card = new LinearLayout(ctx);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundColor(StdUi.BG);

            card.addView(BackNav.titleBar(ctx,
                    "本地收藏（" + items.length() + "）", true,
                    new Runnable() {
                        @Override public void run() { dialog.dismiss(); }
                    }));

            if (items.length() == 0) {
                TextView empty = new TextView(ctx);
                empty.setText("暂无收藏。在聊天里长按一条消息，选「收藏消息」。");
                empty.setTextColor(StdUi.HINT);
                empty.setTextSize(12);
                empty.setPadding(StdUi.dp(ctx, 20), StdUi.dp(ctx, 12),
                        StdUi.dp(ctx, 20), 0);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.topMargin = DarkInput.dp(ctx, 10);
                card.addView(empty, lp);
            } else {
                ScrollView sv = new ScrollView(ctx);
                LinearLayout list = new LinearLayout(ctx);
                list.setOrientation(LinearLayout.VERTICAL);
                list.setPadding(StdUi.dp(ctx, 20), 0, StdUi.dp(ctx, 20), 0);
                for (int i = 0; i < items.length(); i++) {
                    final int index = i;
                    final JSONObject item = items.optJSONObject(i);
                    if (item == null) continue;
                    list.addView(itemRow(ctx, item, new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            dialog.dismiss();
                            confirmDelete(ctx, items, index, item);
                        }
                    }));
                }
                sv.addView(list);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        DarkInput.dp(ctx, 300));
                lp.topMargin = DarkInput.dp(ctx, 10);
                card.addView(sv, lp);
            }

            /* 底部「关闭」按钮已移除：标题栏右上角已有「关闭」，
             * 两个关闭入口在原版界面里不存在，属于冗余。 */

            dialog.setContentView(BackNav.wrap(ctx, card, new Runnable() {
                @Override public void run() { dialog.dismiss(); }
            }));

            /* 全屏显示：不设置会让 Dialog 按内容自适应，只占一小块 */
            if (dialog.getWindow() != null) {
                android.view.WindowManager.LayoutParams wlp =
                        dialog.getWindow().getAttributes();
                wlp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                wlp.height = ViewGroup.LayoutParams.MATCH_PARENT;
                dialog.getWindow().setAttributes(wlp);
                dialog.getWindow().setBackgroundDrawable(
                        new android.graphics.drawable.ColorDrawable(StdUi.BG));
            }
            dialog.show();
        } catch (Throwable t) {
            Kernel.log("[本地收藏] showList failed: " + t);
            Kernel.toast(ctx, "打开本地收藏失败");
        }
    }

    private static View itemRow(Context ctx, JSONObject item,
                                View.OnClickListener click) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, StdUi.dp(ctx, 12), 0, StdUi.dp(ctx, 12));
        row.setClickable(true);
        row.setOnClickListener(click);
        TextView body = new TextView(ctx);
        String text = item.optString("text", "");
        body.setText(text.length() > 60 ? text.substring(0, 60) + "…" : text);
        body.setTextColor(StdUi.TITLE);
        body.setTextSize(15);
        row.addView(body);
        TextView meta = new TextView(ctx);
        StringBuilder m = new StringBuilder();
        String sender = item.optString("sender", "");
        if (sender.length() > 0) m.append(sender).append(" · ");
        String peer = item.optString("peer", "");
        if (peer.length() > 0) {
            m.append(item.optBoolean("group", false) ? "群 " : "").append(peer)
                    .append(" · ");
        }
        long time = item.optLong("time", 0);
        if (time > 0) {
            m.append(new SimpleDateFormat("MM-dd HH:mm", Locale.CHINA)
                    .format(new Date(time)));
        }
        m.append("（点按可删除）");
        meta.setText(m.toString());
        meta.setTextColor(StdUi.HINT);
        meta.setTextSize(11);
        row.addView(meta);
        return row;
    }

    private static void confirmDelete(final Context ctx,
                                      final JSONArray items,
                                      final int index,
                                      final JSONObject item) {
        DarkConfirm.show(ctx, "删除这条收藏？",
                item.optString("text", ""), "删除", true,
                new DarkConfirm.OnConfirm() {
                    @Override public void onConfirm() {
                        try {
                            JSONArray next = new JSONArray();
                            for (int i = 0; i < items.length(); i++) {
                                if (i != index) next.put(items.get(i));
                            }
                            store(ctx, next);
                            Kernel.toast(ctx, "已删除");
                        } catch (Throwable t) {
                            Kernel.log("[本地收藏] delete failed: " + t);
                        }
                        showList(ctx);
                    }
                });
    }
}
