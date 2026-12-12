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
import java.util.List;

/**
 * AI 回复页（按需求图中的版式）。
 *
 * ===== 图中结构 =====
 *
 *   ← AI 回复                              ⋮
 *     回复 郁不闷 · 闷得乐的玩机聚...
 *
 *   ┌────────────────────────────────┐
 *   │ 回复对象        郁不闷          │
 *   │ 所在会话        闷得乐的玩机聚集地... │
 *   │ 上下文          41 条，生成内容仅预... │
 *   │                                    │
 *   │ 生成后可以自由编辑，确认发送前不会  │
 *   │ 发出任何内容。                      │
 *   └────────────────────────────────┘
 *   ▸ 发送给 AI 的上下文 · 展开（1606...）
 *
 *   额外要求（可选）
 *   点击重新生成，或先填写额外要求
 *
 *   [复制] [插入] [重新生成] [发送]
 *
 * ===== 实现要点 =====
 *
 *   · 回复对象 / 所在会话：从当前会话的 Contact 取
 *     （CurrentContactKt.getCurrentContact），取不到就显示 uid
 *   · 上下文：从宿主的最近消息里取，条数受 Config 里的上下文上限约束
 *   · 「展开」：把真正发给 AI 的 prompt 全文展开显示
 *   · 复制 / 插入 / 重新生成 / 发送：
 *       复制     → 剪贴板
 *       插入     → 写进聊天输入框（不发送）
 *       重新生成 → 带「额外要求」再请求一次
 *       发送     → 走 QqKernel 的发送链路真正发出去
 */
public final class AiReplyPage {

    private AiReplyPage() {
    }

    /** 上下文条数上限（默认 30，与既有「聊天记录工具单次上限」一致） */
    private static final int CTX_LIMIT = 30;

    public static void show(final Context ctx, final String peerUid,
                            final int chatType, final long peerUin,
                            final String peerName) {
        final android.app.Dialog dialog = new android.app.Dialog(ctx);
        dialog.requestWindowFeature(1);

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(StdUi.BG);

        /* ---------- 顶部标题栏 ---------- */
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
        title.setText("AI 回复");
        title.setTextColor(StdUi.TITLE);
        title.setTextSize(16f);
        titleBox.addView(title);

        TextView sub = new TextView(ctx);
        sub.setText("回复 " + u(peerName) + " · " + shortUid(peerUid));
        sub.setTextColor(StdUi.HINT);
        sub.setTextSize(10f);
        sub.setSingleLine(true);
        sub.setEllipsize(android.text.TextUtils.TruncateAt.END);
        titleBox.addView(sub);

        root.addView(bar);

        /* ---------- 可滚动主体 ---------- */
        ScrollView sv = new ScrollView(ctx);
        sv.setFillViewport(true);
        final LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(StdUi.dp(ctx, 14), 0, StdUi.dp(ctx, 14), StdUi.dp(ctx, 10));
        sv.addView(body, new LinearLayout.LayoutParams(-1, -2));
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

        /* ==================== 信息卡片（与图中一致）==================== */
        final LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cbg = new GradientDrawable();
        cbg.setColor(StdUi.CARD);
        cbg.setCornerRadius(StdUi.dp(ctx, 12));
        card.setBackground(cbg);
        card.setPadding(StdUi.dp(ctx, 12), StdUi.dp(ctx, 10),
                StdUi.dp(ctx, 12), StdUi.dp(ctx, 10));
        body.addView(card);

        /* 取上下文（后台读，读不到用空） */
        final List<String> ctxLines = new ArrayList<String>();
        final TextView ctxVal = kv(card, ctx, "上下文", "读取中…");

        /* 先放另外两行（不受上下文影响） */
        /* 注意 kv 是顺序 addView，这里需要按图顺序：回复对象 → 所在会话 → 上下文 */
        card.removeAllViews();
        kv(card, ctx, "回复对象", u(peerName));
        kv(card, ctx, "所在会话", shortUid(peerUid) + (chatType == 2 ? "（群）" : "（单聊）"));
        card.addView(buildKvRow(ctx, "上下文", ctxVal));

        /* 卡片底部说明 */
        TextView tip = new TextView(ctx);
        tip.setText("生成后可以自由编辑，确认发送前不会发出任何内容。");
        tip.setTextColor(StdUi.HINT);
        tip.setTextSize(10f);
        tip.setLineSpacing(0, 1.3f);
        tip.setPadding(0, StdUi.dp(ctx, 8), 0, 0);
        card.addView(tip);

        /* ==================== 上下文展开 ==================== */
        final TextView expandRow = new TextView(ctx);
        expandRow.setText("▸ 发送给 AI 的上下文 · 展开（0 字）");
        expandRow.setTextColor(StdUi.ACCENT);
        expandRow.setTextSize(11f);
        GradientDrawable ebg = new GradientDrawable();
        ebg.setColor(0x332E6BD6);
        ebg.setCornerRadius(StdUi.dp(ctx, 9));
        expandRow.setBackground(ebg);
        expandRow.setPadding(StdUi.dp(ctx, 10), StdUi.dp(ctx, 8),
                StdUi.dp(ctx, 10), StdUi.dp(ctx, 8));
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(-1, -2);
        elp.topMargin = StdUi.dp(ctx, 8);
        expandRow.setLayoutParams(elp);
        expandRow.setClickable(true);
        body.addView(expandRow);

        final TextView ctxDetail = new TextView(ctx);
        ctxDetail.setText("");
        ctxDetail.setTextColor(StdUi.HINT);
        ctxDetail.setTextSize(10f);
        ctxDetail.setLineSpacing(0, 1.3f);
        ctxDetail.setVisibility(View.GONE);
        ctxDetail.setPadding(StdUi.dp(ctx, 8), StdUi.dp(ctx, 6),
                StdUi.dp(ctx, 8), StdUi.dp(ctx, 6));
        body.addView(ctxDetail);

        final boolean[] expanded = new boolean[]{false};
        expandRow.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                expanded[0] = !expanded[0];
                ctxDetail.setVisibility(expanded[0] ? View.VISIBLE : View.GONE);
                refreshExpandLabel(expandRow, ctxLines, expanded[0]);
            }
        });

        /* ==================== 生成结果 ==================== */
        body.addView(section(ctx, "生成结果"));
        final EditText resultEdit = new EditText(ctx);
        resultEdit.setHint("点下方「重新生成」让 AI 写一条回复");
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

        /* ==================== 额外要求 ==================== */
        body.addView(section(ctx, "额外要求（可选）"));
        final EditText extraEdit = new EditText(ctx);
        extraEdit.setHint("例如：语气轻松一点 / 简短一些");
        extraEdit.setHintTextColor(StdUi.HINT);
        extraEdit.setTextColor(StdUi.TITLE);
        extraEdit.setTextSize(12f);
        extraEdit.setSingleLine(false);
        extraEdit.setMaxLines(3);
        GradientDrawable xbg = new GradientDrawable();
        xbg.setColor(StdUi.CARD);
        xbg.setCornerRadius(StdUi.dp(ctx, 10));
        extraEdit.setBackground(xbg);
        extraEdit.setPadding(StdUi.dp(ctx, 10), StdUi.dp(ctx, 7),
                StdUi.dp(ctx, 10), StdUi.dp(ctx, 7));
        body.addView(extraEdit);

        final TextView status = new TextView(ctx);
        status.setText("点击重新生成，或先填写额外要求");
        status.setTextColor(StdUi.HINT);
        status.setTextSize(10f);
        status.setPadding(0, StdUi.dp(ctx, 6), 0, 0);
        body.addView(status);

        /* ==================== 底部按钮行（与图中一致）==================== */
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

        final TextView insertBtn = pill(ctx, "插入", false);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(0, -2, 1f);
        ilp.leftMargin = StdUi.dp(ctx, 5);
        insertBtn.setLayoutParams(ilp);
        btnRow.addView(insertBtn);

        final TextView regenBtn = pill(ctx, "重新生成", false);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(0, -2, 1.2f);
        glp.leftMargin = StdUi.dp(ctx, 5);
        regenBtn.setLayoutParams(glp);
        btnRow.addView(regenBtn);

        final TextView sendBtn = pill(ctx, "发送", true);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, -2, 1f);
        slp.leftMargin = StdUi.dp(ctx, 5);
        sendBtn.setLayoutParams(slp);
        btnRow.addView(sendBtn);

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

        /* ==================== 后台读上下文 ==================== */
        new Thread(new Runnable() {
            @Override public void run() {
                final List<String> lines = readContext(peerUid, chatType, peerUin);
                new android.os.Handler(android.os.Looper.getMainLooper())
                        .post(new Runnable() {
                            @Override public void run() {
                                ctxLines.clear();
                                ctxLines.addAll(lines);
                                ctxVal.setText(lines.size() + " 条，生成内容仅预览");
                                refreshExpandLabel(expandRow, ctxLines, expanded[0]);
                                ctxDetail.setText(joinLines(ctxLines));
                            }
                        });
            }
        }, "qqmax-aictx").start();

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

        insertBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String t = text(resultEdit);
                if (t.isEmpty()) {
                    Kernel.toast(ctx, "还没有内容可插入");
                    return;
                }
                boolean ok = com.tencent.qqlitepro.http.QqKernel
                        .insertIntoChatInput(t);
                Kernel.toast(ctx, ok ? "已插入输入框" : "插入失败，可先复制");
            }
        });

        regenBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (ctxLines.isEmpty()) {
                    status.setText("上下文为空，无法生成");
                    return;
                }
                status.setText("生成中…");
                final String extra = text(extraEdit);
                new Thread(new Runnable() {
                    @Override public void run() {
                        String r;
                        try {
                            r = com.tencent.qqlitepro.hook.AiSummaryHook
                                    .keywordReply(
                                            com.tencent.qqlitepro.util.Config.summaryUrl(ctx),
                                            com.tencent.qqlitepro.util.Config.summaryApiKey(ctx),
                                            com.tencent.qqlitepro.util.Config.summaryModel(ctx),
                                            buildPrompt(ctxLines, extra),
                                            com.tencent.qqlitepro.util.Config.summaryMethod(ctx));
                        } catch (Throwable t) {
                            r = "";
                        }
                        final String fr = r;
                        new android.os.Handler(android.os.Looper.getMainLooper())
                                .post(new Runnable() {
                                    @Override public void run() {
                                        if (fr == null || fr.trim().isEmpty()) {
                                            status.setText("生成失败，请检查服务配置");
                                            return;
                                        }
                                        resultEdit.setText(fr.trim());
                                        status.setText("已生成，可编辑后发送");
                                    }
                                });
                    }
                }, "qqmax-airegen").start();
            }
        });

        sendBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String t = text(resultEdit);
                if (t.isEmpty()) {
                    Kernel.toast(ctx, "内容为空，无法发送");
                    return;
                }
                boolean ok = com.tencent.qqlitepro.http.QqKernel
                        .sendTextTo(peerUid, chatType, peerUin, t);
                Kernel.toast(ctx, ok ? "已发送" : "发送失败");
                if (ok) {
                    Kernel.log("[AI] 已发送回复到 " + peerUid + " len=" + t.length());
                    dialog.dismiss();
                }
            }
        });
    }

    // ---------------------------------------------------------------- 数据

    /** 读最近 N 条消息作为上下文 */
    private static List<String> readContext(String peerUid, int chatType, long peerUin) {
        List<String> out = new ArrayList<String>();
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
                    Integer.valueOf(CTX_LIMIT), Boolean.TRUE, Boolean.TRUE, cb);
            latch.await(4, java.util.concurrent.TimeUnit.SECONDS);

            for (Object m : box) {
                String line = com.tencent.qqlitepro.qqmax.MsgText.describe(m);
                if (line != null && !line.trim().isEmpty()) {
                    out.add(line.trim());
                }
            }
        } catch (Throwable t) {
            Kernel.log("[AI] 读上下文失败: " + t);
        }
        return out;
    }

    private static String buildPrompt(List<String> lines, String extra) {
        StringBuilder sb = new StringBuilder();
        sb.append("下面是聊天记录，请据此写一条自然的中文回复，不要带引号和解释：\n");
        for (String l : lines) {
            sb.append("- ").append(l).append('\n');
        }
        if (extra != null && !extra.trim().isEmpty()) {
            sb.append("\n额外要求：").append(extra.trim());
        }
        return sb.toString();
    }

    // ---------------------------------------------------------------- UI 辅助

    private static TextView kv(LinearLayout parent, Context ctx, String k, String v) {
        TextView val = new TextView(ctx);
        parent.addView(buildKvRow(ctx, k, val));
        val.setText(v);
        return val;
    }

    private static View buildKvRow(Context ctx, String k, TextView val) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.TOP);
        row.setPadding(0, StdUi.dp(ctx, 5), 0, StdUi.dp(ctx, 5));

        TextView kt = new TextView(ctx);
        kt.setText(k);
        kt.setTextColor(StdUi.HINT);
        kt.setTextSize(12f);
        row.addView(kt, new LinearLayout.LayoutParams(
                StdUi.dp(ctx, 70), -2));

        val.setTextColor(StdUi.TITLE);
        val.setTextSize(12f);
        val.setSingleLine(true);
        val.setEllipsize(android.text.TextUtils.TruncateAt.END);
        row.addView(val, new LinearLayout.LayoutParams(0, -2, 1f));
        return row;
    }

    private static void refreshExpandLabel(TextView row, List<String> lines, boolean expanded) {
        int chars = 0;
        for (String l : lines) {
            chars += l == null ? 0 : l.length();
        }
        String mark = expanded ? "▾" : "▸";
        String act = expanded ? "收起" : "展开";
        row.setText(mark + " 发送给 AI 的上下文 · " + act
                + "（" + lines.size() + " 条 / " + chars + " 字）");
    }

    private static String joinLines(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return "(空)";
        }
        StringBuilder sb = new StringBuilder();
        int i = 1;
        for (String l : lines) {
            sb.append(i++).append(". ").append(l).append('\n');
        }
        return sb.toString().trim();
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
