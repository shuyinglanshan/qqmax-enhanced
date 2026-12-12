package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * AI 回复建议页（需求 4 新建界面）。
 *
 * ===== 与「AI 回复」页（AiReplyPage）的区别 =====
 *
 *   AiReplyPage     关键词触发的自动回复所用，跟关键词规则绑定
 *   AiSuggestPage   用户在聊天里手动长按某条消息 →「AI 回复建议」
 *                   纯粹的"帮我起草一条回复"，**不碰关键词配置**
 *                   —— 需求明确要求「不与现有针对于关键词回复的 AI 回复干扰」
 *
 * ===== 界面结构（按需求）=====
 *
 *   回复者          <昵称>
 *   所在会话        <会话>
 *   上下文          <已选 N 条> [点击选择]
 *   额外要求        [输入框]
 *
 *   [复制] [生成]        ← 生成后「生成」变「重新生成」
 *
 * ===== 上下文选择（需求：点击后进入消息选择界面，勾选然后保存）=====
 *
 * 点「上下文」那一行 → 弹出消息选择页：
 *   · 列出最近若干条消息，每条前面一个勾选框
 *   · 默认勾选最近 10 条
 *   · 底部「保存」，保存后回到本页并显示"N 条"
 */
public final class AiSuggestPage {

    private AiSuggestPage() {
    }

    /** 候选上下文消息（供选择页读取） */
    private static final int CANDIDATE_LIMIT = 60;
    /** 默认勾选条数 */
    private static final int DEFAULT_PICK = 10;

    /** 候选消息：显示文本 + 原始行（发给 AI 用） */
    private static final class Cand {
        String display;
        String line;
    }

    public static void show(final Context ctx, final String peerUid,
                            final int chatType, final long peerUin,
                            final String peerName, final String replyToName) {
        final android.app.Dialog dialog = new android.app.Dialog(ctx);
        dialog.requestWindowFeature(1);

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(StdUi.BG);

        /* ---------- 标题栏 ---------- */
        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(StdUi.dp(ctx, 12), StdUi.dp(ctx, 10),
                StdUi.dp(ctx, 10), StdUi.dp(ctx, 4));

        TextView back = new TextView(ctx);
        back.setText("‹");
        back.setTextColor(StdUi.TITLE);
        back.setTextSize(20f);
        back.setGravity(Gravity.CENTER);
        back.setPadding(StdUi.dp(ctx, 6), 0, StdUi.dp(ctx, 6), 0);
        back.setClickable(true);
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        bar.addView(back);

        LinearLayout titleBox = new LinearLayout(ctx);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
        tlp.leftMargin = StdUi.dp(ctx, 6);
        bar.addView(titleBox, tlp);

        TextView title = new TextView(ctx);
        title.setText("AI 回复建议");
        title.setTextColor(StdUi.TITLE);
        title.setTextSize(16f);
        titleBox.addView(title);

        TextView sub = new TextView(ctx);
        sub.setText("针对这条消息起草回复 · 不影响关键词规则");
        sub.setTextColor(StdUi.HINT);
        sub.setTextSize(10f);
        titleBox.addView(sub);

        root.addView(bar);

        ScrollView sv = new ScrollView(ctx);
        sv.setFillViewport(true);
        final LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(StdUi.dp(ctx, 14), 0, StdUi.dp(ctx, 14), StdUi.dp(ctx, 10));
        sv.addView(body, new LinearLayout.LayoutParams(-1, -2));
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

        /* ==================== 信息卡 ==================== */
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cbg = new GradientDrawable();
        cbg.setColor(StdUi.CARD);
        cbg.setCornerRadius(StdUi.dp(ctx, 12));
        card.setBackground(cbg);
        card.setPadding(StdUi.dp(ctx, 12), StdUi.dp(ctx, 10),
                StdUi.dp(ctx, 12), StdUi.dp(ctx, 10));
        body.addView(card);

        kv(card, ctx, "回复者", u(replyToName));
        kv(card, ctx, "所在会话", shortUid(peerUid) + (chatType == 2 ? "（群）" : "（单聊）"));

        /* 上下文行（可点击选择） */
        final List<Cand> candidates = new ArrayList<Cand>();
        final Set<Integer> picked = new LinkedHashSet<Integer>();
        final TextView ctxVal = new TextView(ctx);
        ctxVal.setText("读取中…");
        LinearLayout ctxRow = kvRow(ctx, "上下文", ctxVal);
        ctxRow.setClickable(true);
        ctxRow.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (candidates.isEmpty()) {
                    Kernel.toast(ctx, "还没读到消息，稍后再试");
                    return;
                }
                showPicker(ctx, candidates, picked, new Runnable() {
                    @Override public void run() {
                        ctxVal.setText(picked.size() + " 条  ›");
                    }
                });
            }
        });
        card.addView(ctxRow);

        TextView tip = new TextView(ctx);
        tip.setText("上下文决定 AI 参考哪些消息；默认勾选最近 10 条。");
        tip.setTextColor(StdUi.HINT);
        tip.setTextSize(10f);
        tip.setLineSpacing(0, 1.3f);
        tip.setPadding(0, StdUi.dp(ctx, 6), 0, 0);
        card.addView(tip);

        /* ==================== 额外要求 ==================== */
        body.addView(section(ctx, "额外要求（可选）"));
        final EditText extraEdit = new EditText(ctx);
        extraEdit.setHint("例如：语气轻松一点 / 简短一些 / 带点调侃");
        extraEdit.setHintTextColor(StdUi.HINT);
        extraEdit.setTextColor(StdUi.TITLE);
        extraEdit.setTextSize(12f);
        extraEdit.setMaxLines(3);
        GradientDrawable xbg = new GradientDrawable();
        xbg.setColor(StdUi.CARD);
        xbg.setCornerRadius(StdUi.dp(ctx, 10));
        extraEdit.setBackground(xbg);
        extraEdit.setPadding(StdUi.dp(ctx, 10), StdUi.dp(ctx, 7),
                StdUi.dp(ctx, 10), StdUi.dp(ctx, 7));
        LinearLayout.LayoutParams xlp = new LinearLayout.LayoutParams(-1, -2);
        xlp.topMargin = StdUi.dp(ctx, 4);
        extraEdit.setLayoutParams(xlp);
        body.addView(extraEdit);

        /* ==================== 生成结果 ==================== */
        body.addView(section(ctx, "生成结果"));
        final EditText resultEdit = new EditText(ctx);
        resultEdit.setHint("点下方「生成」让 AI 起草一条回复");
        resultEdit.setHintTextColor(StdUi.HINT);
        resultEdit.setTextColor(StdUi.TITLE);
        resultEdit.setTextSize(13f);
        resultEdit.setMinLines(3);
        resultEdit.setGravity(Gravity.TOP | Gravity.START);
        GradientDrawable rbg = new GradientDrawable();
        rbg.setColor(StdUi.CARD);
        rbg.setCornerRadius(StdUi.dp(ctx, 10));
        resultEdit.setBackground(rbg);
        resultEdit.setPadding(StdUi.dp(ctx, 10), StdUi.dp(ctx, 8),
                StdUi.dp(ctx, 10), StdUi.dp(ctx, 8));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
        rlp.topMargin = StdUi.dp(ctx, 4);
        resultEdit.setLayoutParams(rlp);
        body.addView(resultEdit);

        final TextView status = new TextView(ctx);
        status.setText("");
        status.setTextColor(StdUi.HINT);
        status.setTextSize(10f);
        status.setPadding(0, StdUi.dp(ctx, 5), 0, 0);
        body.addView(status);

        /* ==================== 底部按钮 ==================== */
        LinearLayout btnRow = new LinearLayout(ctx);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2);
        blp.leftMargin = StdUi.dp(ctx, 14);
        blp.rightMargin = StdUi.dp(ctx, 14);
        blp.bottomMargin = StdUi.dp(ctx, 10);
        btnRow.setLayoutParams(blp);

        final TextView copyBtn = pill(ctx, "复制", false);
        copyBtn.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        btnRow.addView(copyBtn);

        final TextView genBtn = pill(ctx, "生成", true);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(0, -2, 1.4f);
        glp.leftMargin = StdUi.dp(ctx, 6);
        genBtn.setLayoutParams(glp);
        btnRow.addView(genBtn);

        root.addView(btnRow);

        dialog.setContentView(root);
        if (dialog.getWindow() != null) {
            android.view.WindowManager.LayoutParams a = dialog.getWindow().getAttributes();
            a.width = ViewGroup.LayoutParams.MATCH_PARENT;
            a.height = ViewGroup.LayoutParams.MATCH_PARENT;
            dialog.getWindow().setAttributes(a);
            dialog.getWindow().setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(StdUi.BG));
        }
        dialog.show();

        /* ==================== 后台读候选消息 ==================== */
        new Thread(new Runnable() {
            @Override public void run() {
                final List<Cand> list = readCandidates(peerUid, chatType, peerUin);
                new android.os.Handler(android.os.Looper.getMainLooper())
                        .post(new Runnable() {
                            @Override public void run() {
                                candidates.clear();
                                candidates.addAll(list);
                                /*
                                 * 默认勾选最近 DEFAULT_PICK 条。
                                 * candidates 是「旧 → 新」顺序，
                                 * 所以取末尾 DEFAULT_PICK 个。
                                 */
                                picked.clear();
                                int from = Math.max(0, candidates.size() - DEFAULT_PICK);
                                for (int i = from; i < candidates.size(); i++) {
                                    picked.add(Integer.valueOf(i));
                                }
                                ctxVal.setText(picked.size() + " 条  ›");
                            }
                        });
            }
        }, "qqmax-aisug-ctx").start();

        /* ==================== 按钮逻辑 ==================== */
        copyBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String t = text(resultEdit);
                if (t.isEmpty()) {
                    Kernel.toast(ctx, "还没有内容可复制");
                    return;
                }
                try {
                    android.content.ClipboardManager cm =
                            (android.content.ClipboardManager) ctx.getSystemService(
                                    Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(android.content.ClipData.newPlainText("ai", t));
                        Kernel.toast(ctx, "已复制");
                    }
                } catch (Throwable ex) {
                    Kernel.toast(ctx, "复制失败");
                }
            }
        });

        genBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (picked.isEmpty()) {
                    status.setText("请先点「上下文」选择要参考的消息");
                    return;
                }
                status.setText("生成中…");
                final List<String> lines = new ArrayList<String>();
                for (Integer idx : picked) {
                    if (idx != null && idx >= 0 && idx < candidates.size()) {
                        lines.add(candidates.get(idx.intValue()).line);
                    }
                }
                final String extra = text(extraEdit);
                new Thread(new Runnable() {
                    @Override public void run() {
                        String r;
                        try {
                            r = com.tencent.qqlitepro.hook.AiSummaryHook.keywordReply(
                                    com.tencent.qqlitepro.util.Config.summaryUrl(ctx),
                                    com.tencent.qqlitepro.util.Config.summaryApiKey(ctx),
                                    com.tencent.qqlitepro.util.Config.summaryModel(ctx),
                                    buildPrompt(lines, extra),
                                    com.tencent.qqlitepro.util.Config.summaryMethod(ctx));
                        } catch (Throwable t) {
                            r = "";
                        }
                        final String fr = r;
                        new android.os.Handler(android.os.Looper.getMainLooper())
                                .post(new Runnable() {
                                    @Override public void run() {
                                        if (fr == null || fr.trim().isEmpty()) {
                                            status.setText("生成失败，请检查 AI 服务配置");
                                            return;
                                        }
                                        resultEdit.setText(fr.trim());
                                        /* 生成成功后按钮变为「重新生成」（需求） */
                                        genBtn.setText("重新生成");
                                        status.setText("已生成，可编辑后复制");
                                    }
                                });
                    }
                }, "qqmax-aisug-gen").start();
            }
        });
    }

    // ---------------------------------------------------------------- 消息选择页

    /**
     * 消息选择界面（需求：点击上下文后进入，勾选然后保存）。
     */
    private static void showPicker(final Context ctx, final List<Cand> candidates,
                                   final Set<Integer> picked, final Runnable onSaved) {
        final android.app.Dialog d = new android.app.Dialog(ctx);
        d.requestWindowFeature(1);

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(StdUi.BG);

        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(StdUi.dp(ctx, 16), StdUi.dp(ctx, 12),
                StdUi.dp(ctx, 12), StdUi.dp(ctx, 8));
        TextView t = new TextView(ctx);
        t.setText("选择上下文消息");
        t.setTextColor(StdUi.TITLE);
        t.setTextSize(15f);
        bar.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView save = new TextView(ctx);
        save.setText("保存");
        save.setTextColor(StdUi.ACCENT);
        save.setTextSize(13f);
        save.setPadding(StdUi.dp(ctx, 10), StdUi.dp(ctx, 4),
                StdUi.dp(ctx, 10), StdUi.dp(ctx, 4));
        save.setClickable(true);
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (onSaved != null) {
                    onSaved.run();
                }
                d.dismiss();
            }
        });
        bar.addView(save);
        root.addView(bar);

        ScrollView sv = new ScrollView(ctx);
        LinearLayout list = new LinearLayout(ctx);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(StdUi.dp(ctx, 12), 0, StdUi.dp(ctx, 12), StdUi.dp(ctx, 12));
        sv.addView(list, new LinearLayout.LayoutParams(-1, -2));
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

        /* 从新到旧展示（用户更常勾选近期的） */
        for (int i = candidates.size() - 1; i >= 0; i--) {
            final int idx = i;
            Cand c = candidates.get(i);
            TextView row = new TextView(ctx);
            boolean on = picked.contains(Integer.valueOf(idx));
            row.setText((on ? "☑ " : "☐ ") + c.display);
            row.setTextColor(on ? StdUi.TITLE : StdUi.HINT);
            row.setTextSize(11f);
            row.setMaxLines(2);
            row.setEllipsize(android.text.TextUtils.TruncateAt.END);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(StdUi.CARD);
            bg.setCornerRadius(StdUi.dp(ctx, 8));
            row.setBackground(bg);
            row.setPadding(StdUi.dp(ctx, 8), StdUi.dp(ctx, 7),
                    StdUi.dp(ctx, 8), StdUi.dp(ctx, 7));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = StdUi.dp(ctx, 4);
            row.setLayoutParams(lp);
            row.setClickable(true);
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Integer key = Integer.valueOf(idx);
                    if (picked.contains(key)) {
                        picked.remove(key);
                    } else {
                        picked.add(key);
                    }
                    /* 就地刷新这一行 */
                    boolean nowOn = picked.contains(key);
                    TextView tv = (TextView) v;
                    String base = tv.getText().toString();
                    String textOnly = base.length() > 2 ? base.substring(2) : base;
                    tv.setText((nowOn ? "☑ " : "☐ ") + textOnly);
                    tv.setTextColor(nowOn ? StdUi.TITLE : StdUi.HINT);
                }
            });
            list.addView(row);
        }

        d.setContentView(root);
        if (d.getWindow() != null) {
            android.view.WindowManager.LayoutParams a = d.getWindow().getAttributes();
            a.width = ViewGroup.LayoutParams.MATCH_PARENT;
            a.height = ViewGroup.LayoutParams.MATCH_PARENT;
            d.getWindow().setAttributes(a);
            d.getWindow().setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(StdUi.BG));
        }
        d.show();
    }

    // ---------------------------------------------------------------- 数据

    private static List<Cand> readCandidates(String peerUid, int chatType, long peerUin) {
        List<Cand> out = new ArrayList<Cand>();
        try {
            Object svc = com.tencent.qqlitepro.http.QqKernel.nativeKernelMsgService();
            if (svc == null) {
                return out;
            }
            Class<?> cc = com.tencent.qqlitepro.http.QqKernel
                    .cls("com.tencent.qqnt.kernel.nativeinterface.Contact");
            if (cc == null) {
                return out;
            }
            Object contact = cc.newInstance();
            com.tencent.qqlitepro.http.QqKernel.safeSetIntField(contact, "chatType", chatType);
            com.tencent.qqlitepro.http.QqKernel.safeSetLongField(contact, "peerUin", peerUin);
            com.tencent.qqlitepro.http.QqKernel.safeSetLongField(contact, "peerId", peerUin);
            try {
                de.robv.android.xposed.XposedHelpers.setObjectField(contact, "peerUid",
                        peerUid == null ? "" : peerUid);
                de.robv.android.xposed.XposedHelpers.setObjectField(contact, "guildId", "");
            } catch (Throwable ignored) {
            }

            java.lang.reflect.Method getMsgs = null;
            for (java.lang.reflect.Method m : svc.getClass().getMethods()) {
                Class<?>[] p = m.getParameterTypes();
                if ("getMsgs".equals(m.getName()) && p.length == 5 && p[0] == cc
                        && p[1] == Long.TYPE && p[2] == Integer.TYPE
                        && p[3] == Boolean.TYPE) {
                    getMsgs = m;
                    break;
                }
            }
            if (getMsgs == null) {
                return out;
            }
            final java.util.concurrent.CountDownLatch latch =
                    new java.util.concurrent.CountDownLatch(1);
            final List<Object> box = new ArrayList<Object>();
            Class<?> cbCls = com.tencent.qqlitepro.http.QqKernel
                    .cls("com.tencent.qqnt.kernel.nativeinterface.IMsgOperateCallback");
            if (cbCls == null) {
                return out;
            }
            Object cb = java.lang.reflect.Proxy.newProxyInstance(
                    cbCls.getClassLoader(), new Class<?>[]{cbCls},
                    new java.lang.reflect.InvocationHandler() {
                        @Override public Object invoke(Object proxy,
                                                       java.lang.reflect.Method method, Object[] a) {
                            if ("onResult".equals(method.getName())
                                    && a != null && a.length >= 2
                                    && a[1] instanceof List) {
                                box.clear();
                                box.addAll((List<?>) a[1]);
                                latch.countDown();
                            }
                            Class<?> rt = method.getReturnType();
                            if (rt == boolean.class) return Boolean.FALSE;
                            if (rt == int.class) return Integer.valueOf(0);
                            if (rt == long.class) return Long.valueOf(0L);
                            return null;
                        }
                    });
            getMsgs.setAccessible(true);
            getMsgs.invoke(svc, contact, Long.valueOf(0L),
                    Integer.valueOf(CANDIDATE_LIMIT), Boolean.TRUE, Boolean.TRUE, cb);
            latch.await(4, java.util.concurrent.TimeUnit.SECONDS);

            for (Object m : box) {
                String line = MsgText.describe(m);
                if (line == null || line.trim().isEmpty()) {
                    continue;
                }
                Cand c = new Cand();
                c.line = line.trim();
                /* 显示时按发送者区分，方便勾选 */
                String who = MsgText.senderName(m);
                c.display = (who == null || who.isEmpty() ? "" : (who + "：")) + c.line;
                if (c.display.length() > 60) {
                    c.display = c.display.substring(0, 60) + "…";
                }
                out.add(c);
            }
        } catch (Throwable t) {
            Kernel.log("[AI建议] 读候选消息失败: " + t);
        }
        return out;
    }

    private static String buildPrompt(List<String> lines, String extra) {
        StringBuilder sb = new StringBuilder();
        sb.append("下面是聊天记录，请针对最后一条消息写一条自然的中文回复，"
                + "只输出回复正文，不要带引号和解释：\n");
        for (String l : lines) {
            sb.append("- ").append(l).append('\n');
        }
        if (extra != null && !extra.trim().isEmpty()) {
            sb.append("\n额外要求：").append(extra.trim());
        }
        return sb.toString();
    }

    // ---------------------------------------------------------------- UI 辅助

    private static void kv(LinearLayout parent, Context ctx, String k, String v) {
        TextView val = new TextView(ctx);
        val.setText(v);
        parent.addView(kvRow(ctx, k, val));
    }

    private static LinearLayout kvRow(Context ctx, String k, TextView val) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, StdUi.dp(ctx, 5), 0, StdUi.dp(ctx, 5));

        TextView kt = new TextView(ctx);
        kt.setText(k);
        kt.setTextColor(StdUi.HINT);
        kt.setTextSize(12f);
        row.addView(kt, new LinearLayout.LayoutParams(StdUi.dp(ctx, 68), -2));

        val.setTextColor(StdUi.TITLE);
        val.setTextSize(12f);
        row.addView(val, new LinearLayout.LayoutParams(0, -2, 1f));
        return row;
    }

    private static TextView section(Context ctx, String s) {
        TextView t = new TextView(ctx);
        t.setText(s);
        t.setTextColor(StdUi.ACCENT);
        t.setTextSize(12f);
        t.setPadding(0, StdUi.dp(ctx, 12), 0, StdUi.dp(ctx, 2));
        return t;
    }

    private static TextView pill(Context ctx, String s, boolean primary) {
        TextView b = new TextView(ctx);
        b.setText(s);
        b.setTextColor(primary ? 0xFFFFFFFF : StdUi.TITLE);
        b.setTextSize(12f);
        b.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(primary ? StdUi.ACCENT : StdUi.CARD);
        bg.setCornerRadius(StdUi.dp(ctx, 9));
        b.setBackground(bg);
        b.setPadding(0, StdUi.dp(ctx, 9), 0, StdUi.dp(ctx, 9));
        b.setClickable(true);
        return b;
    }

    private static String text(EditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }

    private static String u(String s) {
        return (s == null || s.trim().isEmpty()) ? "(未知)" : s.trim();
    }

    private static String shortUid(String uid) {
        if (uid == null) {
            return "?";
        }
        if (uid.length() <= 18) {
            return uid;
        }
        return uid.substring(0, 9) + "…" + uid.substring(uid.length() - 5);
    }
}
