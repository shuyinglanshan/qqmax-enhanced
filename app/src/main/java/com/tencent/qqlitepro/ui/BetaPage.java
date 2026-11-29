package com.tencent.qqlitepro.ui;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.tencent.qqlitepro.http.QqKernel;
import com.tencent.qqlitepro.net.FeedbackApi;
import com.tencent.qqlitepro.util.Log;

/**
 * 内测资格申请全屏页。
 *
 * 对接服务端：
 *   GET    /api/beta/versions?qq=        可申请版本（服务端已降序）
 *   POST   /api/beta/apply               申请
 *   DELETE /api/beta/apply?qq=&versionId= 取消（仅 pending）
 *   GET    /api/beta/my?qq=              我的申请记录
 *
 * 交互规则（严格按文档，避免误操作）：
 *   - 申请按钮：open + allowApply + (未申请 或 被驳回)
 *   - 取消按钮：仅 pending
 *   - approved：无按钮，提示等通知
 *   - closed：无按钮
 *
 * UI 要点：
 *   看护版屏幕只有 160dp x 180dp，所以和 NoticePage 一样采用
 *   「固定标题栏 + ScrollView 内容 + 固定底部按钮」的结构，
 *   并把触控高度限制在 34-40dp 之间保证可点。
 */
public final class BetaPage {

    private static final int COLOR_BG = -15657960;
    private static final int COLOR_CARD = -14013129;
    private static final int COLOR_TITLE = -1;
    private static final int COLOR_SUB = -6709078;
    private static final int COLOR_ACCENT = -16737793;
    private static final int COLOR_HINT = -8355712;
    private static final int COLOR_WARN = -23644;      // 驳回/警告橙红
    private static final int COLOR_OK = -11751600;     // 通过绿

    /** 防止重复提交 */
    private static volatile boolean sBusy = false;

    private BetaPage() {
    }

    public static void show(final Context ctx) {
        try {
            final android.app.Dialog dialog = new android.app.Dialog(ctx);
            dialog.requestWindowFeature(1);
            dialog.setCanceledOnTouchOutside(true);

            /*
             * 登记为虚拟子页面，让宿主返回键被模块接管；
             * 关闭时必须复位导航状态，否则 SettingsInjector 会重绘导致灰屏。
             */
            try {
                com.tencent.qqlitepro.hook.SettingsInjector.enterSubPage();
            } catch (Throwable ignored) {
            }
            dialog.setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(android.content.DialogInterface d) {
                    try {
                        com.tencent.qqlitepro.hook.SettingsInjector.resetNavigationState();
                        com.tencent.qqlitepro.hook.SettingsInjector.returnToMenuFromDialog();
                    } catch (Throwable ignored) {
                    }
                }
            });

            final LinearLayout outer = new LinearLayout(ctx);
            outer.setOrientation(1);
            outer.setBackgroundColor(COLOR_BG);
            int pad = dp(ctx, 10);
            outer.setPadding(pad, dp(ctx, 6), pad, dp(ctx, 6));

            /* ---- 标题栏（固定） ---- */
            LinearLayout header = new LinearLayout(ctx);
            header.setOrientation(0);
            header.setGravity(16);
            TextView title = new TextView(ctx);
            title.setText("申请内测");
            title.setTextSize(14f);
            title.setTextColor(COLOR_TITLE);
            header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
            TextView close = new TextView(ctx);
            close.setText("关闭");
            close.setTextSize(12.5f);
            close.setTextColor(COLOR_ACCENT);
            close.setGravity(17);
            close.setMinHeight(dp(ctx, 30));
            close.setPadding(dp(ctx, 10), dp(ctx, 2), dp(ctx, 10), dp(ctx, 2));
            close.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View v) {
                    try { dialog.dismiss(); } catch (Throwable ignored) {}
                }
            });
            header.addView(close);
            outer.addView(header);

            /* ---- 内容（可滚动） ---- */
            ScrollView sv = new ScrollView(ctx);
            sv.setFillViewport(true);
            final LinearLayout body = new LinearLayout(ctx);
            body.setOrientation(1);
            sv.addView(body, new android.widget.FrameLayout.LayoutParams(-1, -2));
            outer.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

            /* ---- 底部：刷新按钮（固定） ---- */
            TextView refresh = new TextView(ctx);
            refresh.setText("刷新列表");
            refresh.setTextSize(12.5f);
            refresh.setTextColor(-1);
            refresh.setGravity(17);
            refresh.setSingleLine(true);
            GradientDrawable rbg = new GradientDrawable();
            rbg.setColor(COLOR_ACCENT);
            rbg.setCornerRadius(dp(ctx, 9));
            refresh.setBackground(rbg);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, dp(ctx, 36));
            rlp.topMargin = dp(ctx, 4);
            outer.addView(refresh, rlp);

            final String qq = safe(QqKernel.selfUin());

            /* 重载列表 */
            final Runnable[] reloadRef = new Runnable[1];
            reloadRef[0] = new Runnable() {
                @Override
                public void run() {
                    body.removeAllViews();
                    if (qq.isEmpty()) {
                        body.addView(hintText(ctx, "未登录，无法申请内测"));
                        return;
                    }
                    TextView loading = hintText(ctx, "加载中…");
                    loading.setPadding(0, dp(ctx, 10), 0, 0);
                    body.addView(loading);

                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            final java.util.List<FeedbackApi.BetaVersion> versions =
                                    FeedbackApi.listBetaVersions(qq);
                            final java.util.List<FeedbackApi.BetaApplication> mine =
                                    FeedbackApi.listMyBeta(qq);
                            new android.os.Handler(android.os.Looper.getMainLooper())
                                    .post(new Runnable() {
                                        @Override
                                        public void run() {
                                            try {
                                                body.removeAllViews();
                                                renderList(ctx, body, versions, mine, qq, reloadRef[0]);
                                            } catch (Throwable t) {
                                                Log.w("内测: 渲染列表失败 " + t);
                                            }
                                        }
                                    });
                        }
                    }, "beta-list").start();
                }
            };

            refresh.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View v) {
                    toast(ctx, "正在刷新…");
                    reloadRef[0].run();
                }
            });

            dialog.setContentView(outer);
            if (dialog.getWindow() != null) {
                android.view.WindowManager.LayoutParams a = dialog.getWindow().getAttributes();
                a.width = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
                a.height = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
                dialog.getWindow().setAttributes(a);
                dialog.getWindow().setBackgroundDrawable(
                        new android.graphics.drawable.ColorDrawable(COLOR_BG));
            }
            dialog.show();

            reloadRef[0].run();
        } catch (Throwable t) {
            Log.w("内测页打开失败 " + t);
        }
    }

    /** 渲染版本列表 */
    private static void renderList(final Context ctx, LinearLayout body,
                                   java.util.List<FeedbackApi.BetaVersion> versions,
                                   java.util.List<FeedbackApi.BetaApplication> mine,
                                   final String qq, final Runnable reload) {
        if (versions == null) {
            body.addView(hintText(ctx, "加载失败，请点下方「刷新列表」重试"));
            return;
        }
        if (versions.isEmpty()) {
            body.addView(hintText(ctx, "暂无内测版本"));
        } else {
            for (int i = 0; i < versions.size(); i++) {
                body.addView(versionCard(ctx, versions.get(i), qq, reload));
            }
        }

        /* 我的申请记录（作为补充信息，避免和上面重复） */
        if (mine != null && !mine.isEmpty()) {
            TextView sep = new TextView(ctx);
            sep.setText("我的申请记录");
            sep.setTextSize(11f);
            sep.setTextColor(COLOR_HINT);
            sep.setPadding(0, dp(ctx, 8), 0, dp(ctx, 3));
            body.addView(sep);

            for (int i = 0; i < mine.size(); i++) {
                body.addView(myRecordRow(ctx, mine.get(i)));
            }
        }
    }

    /** 单个版本卡片 */
    private static android.view.View versionCard(final Context ctx,
                                                 final FeedbackApi.BetaVersion v,
                                                 final String qq,
                                                 final Runnable reload) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(1);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_CARD);
        bg.setCornerRadius(dp(ctx, 9));
        card.setBackground(bg);
        int p = dp(ctx, 9);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
        clp.topMargin = dp(ctx, 6);
        card.setLayoutParams(clp);

        /* 第一行：版本号 + 状态标签 */
        LinearLayout topRow = new LinearLayout(ctx);
        topRow.setOrientation(0);
        topRow.setGravity(16);
        TextView ver = new TextView(ctx);
        ver.setText(v.version == null || v.version.isEmpty() ? "未命名版本" : v.version);
        ver.setTextSize(12.5f);
        ver.setTextColor(COLOR_TITLE);
        ver.setSingleLine(true);
        ver.setEllipsize(android.text.TextUtils.TruncateAt.END);
        topRow.addView(ver, new LinearLayout.LayoutParams(0, -2, 1f));

        String label = FeedbackApi.betaStatusLabel(v);
        TextView badge = new TextView(ctx);
        badge.setText(label);
        badge.setTextSize(10f);
        badge.setSingleLine(true);
        badge.setGravity(17);
        int badgeColor = COLOR_HINT;
        if (v.isApproved()) {
            badgeColor = COLOR_OK;
        } else if (v.isPending()) {
            badgeColor = COLOR_ACCENT;
        } else if (v.isRejected()) {
            badgeColor = COLOR_WARN;
        } else if (v.isClosed()) {
            badgeColor = COLOR_HINT;
        } else if (!v.allowApply) {
            badgeColor = COLOR_WARN;
        } else {
            badgeColor = COLOR_OK;
        }
        badge.setTextColor(badgeColor);
        GradientDrawable bbg = new GradientDrawable();
        bbg.setColor(-14935012);
        bbg.setCornerRadius(dp(ctx, 4));
        badge.setBackground(bbg);
        badge.setPadding(dp(ctx, 6), dp(ctx, 2), dp(ctx, 6), dp(ctx, 2));
        topRow.addView(badge);
        card.addView(topRow);

        /* 标题 */
        if (v.title != null && !v.title.isEmpty()) {
            TextView t = new TextView(ctx);
            t.setText(v.title);
            t.setTextSize(11.5f);
            t.setTextColor(COLOR_TITLE);
            t.setSingleLine(true);
            t.setEllipsize(android.text.TextUtils.TruncateAt.END);
            t.setPadding(0, dp(ctx, 3), 0, 0);
            card.addView(t);
        }

        /* 描述 */
        if (v.description != null && !v.description.isEmpty()) {
            TextView d = new TextView(ctx);
            d.setText(v.description);
            d.setTextSize(10.5f);
            d.setTextColor(COLOR_SUB);
            d.setMaxLines(3);
            d.setEllipsize(android.text.TextUtils.TruncateAt.END);
            d.setPadding(0, dp(ctx, 2), 0, 0);
            card.addView(d);
        }

        /* 发布时间 */
        TextView time = new TextView(ctx);
        time.setText("发布：" + dateStr(v.publishedAt > 0 ? v.publishedAt : v.createdAt));
        time.setTextSize(9.5f);
        time.setTextColor(COLOR_HINT);
        time.setPadding(0, dp(ctx, 3), 0, 0);
        card.addView(time);

        /* 驳回理由 */
        if (v.isRejected() && v.myNote != null && !v.myNote.isEmpty()) {
            TextView note = new TextView(ctx);
            note.setText("驳回理由：" + v.myNote);
            note.setTextSize(10.5f);
            note.setTextColor(COLOR_WARN);
            note.setMaxLines(3);
            note.setEllipsize(android.text.TextUtils.TruncateAt.END);
            note.setPadding(0, dp(ctx, 3), 0, 0);
            card.addView(note);
        }

        /* 已获得资格提示 */
        if (v.isApproved()) {
            TextView tip = new TextView(ctx);
            tip.setText("请留意通知，安装包会以通知形式发送");
            tip.setTextSize(10f);
            tip.setTextColor(COLOR_OK);
            tip.setPadding(0, dp(ctx, 3), 0, 0);
            card.addView(tip);
        }

        /* 操作按钮 */
        if (v.canCancel()) {
            card.addView(actionButton(ctx, "取消申请", COLOR_WARN,
                    new android.view.View.OnClickListener() {
                        @Override
                        public void onClick(android.view.View view) {
                            confirmCancel(ctx, v, qq, reload);
                        }
                    }));
        } else if (v.canApply()) {
            final boolean retry = v.isRejected();
            card.addView(actionButton(ctx, retry ? "重新申请" : "申请内测", COLOR_ACCENT,
                    new android.view.View.OnClickListener() {
                        @Override
                        public void onClick(android.view.View view) {
                            showApplySheet(ctx, v, qq, reload);
                        }
                    }));
        } else if (v.isApproved()) {
            /*
             * 已获资格：整张卡片可点，进入自建的全屏详情页，
             * 那里能看到该版本全部内测包、内测通知，并且能退出内测。
             */
            card.setClickable(true);
            card.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View view) {
                    try {
                        BetaDetailPage.show(ctx, v, reload);
                    } catch (Throwable t) {
                        Log.w("内测: 打开详情页失败 " + t);
                    }
                }
            });
            TextView enter = new TextView(ctx);
            enter.setText("查看内测包 ›");
            enter.setTextSize(12f);
            enter.setTextColor(COLOR_ACCENT);
            enter.setGravity(17);
            enter.setSingleLine(true);
            GradientDrawable ebg = new GradientDrawable();
            ebg.setColor(-14935012);
            ebg.setCornerRadius(dp(ctx, 8));
            enter.setBackground(ebg);
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(-1, dp(ctx, 32));
            elp.topMargin = dp(ctx, 6);
            card.addView(enter, elp);
        }

        return card;
    }

    /** 底部动作按钮（40dp 高，保证可点） */
    private static android.view.View actionButton(final Context ctx, String text, int color,
                                                  android.view.View.OnClickListener l) {
        TextView btn = new TextView(ctx);
        btn.setText(text);
        btn.setTextSize(12f);
        btn.setTextColor(-1);
        btn.setGravity(17);
        btn.setSingleLine(true);
        btn.setMinHeight(dp(ctx, 34));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(ctx, 8));
        btn.setBackground(bg);
        btn.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(ctx, 34));
        lp.topMargin = dp(ctx, 6);
        btn.setLayoutParams(lp);
        return btn;
    }

    /**
     * 申请内测弹窗（优化版）。
     *
     * 相比原来只有「标题 + 输入框 + 按钮」的简陋实现，这里：
     *   - 显示版本号 / 标题，让用户确认申请的是哪个版本
     *   - 输入框带实时字数统计（0/500），超出截断并变红提示
     *   - 明确标注「选填」，降低用户填写压力
     *   - 提交按钮 40dp 高、占满宽度，手表上也点得中
     *   - 提交时按钮变灰并显示「提交中…」，防重复点击
     */
    private static void showApplySheet(final Context ctx, final FeedbackApi.BetaVersion v,
                                       final String qq, final Runnable reload) {
        try {
            final android.app.Dialog d = new android.app.Dialog(ctx);
            d.requestWindowFeature(1);
            d.setCanceledOnTouchOutside(true);

            LinearLayout box = new LinearLayout(ctx);
            box.setOrientation(1);
            box.setBackgroundColor(COLOR_BG);
            int p = dp(ctx, 11);
            box.setPadding(p, dp(ctx, 9), p, dp(ctx, 9));

            /* 标题行 */
            LinearLayout head = new LinearLayout(ctx);
            head.setOrientation(0);
            head.setGravity(16);
            TextView title = new TextView(ctx);
            title.setText("申请内测");
            title.setTextSize(13f);
            title.setTextColor(COLOR_TITLE);
            head.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
            TextView x = new TextView(ctx);
            x.setText("关闭");
            x.setTextSize(11.5f);
            x.setTextColor(COLOR_HINT);
            x.setGravity(17);
            x.setMinHeight(dp(ctx, 28));
            x.setPadding(dp(ctx, 8), 0, dp(ctx, 8), 0);
            x.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View view) {
                    try { d.dismiss(); } catch (Throwable ignored) {}
                }
            });
            head.addView(x);
            box.addView(head);

            /* 目标版本 */
            TextView verLine = new TextView(ctx);
            String vtitle = safe(v.title);
            verLine.setText(safe(v.version) + (vtitle.isEmpty() ? "" : "  ·  " + vtitle));
            verLine.setTextSize(11f);
            verLine.setTextColor(COLOR_ACCENT);
            verLine.setSingleLine(true);
            verLine.setEllipsize(android.text.TextUtils.TruncateAt.END);
            verLine.setPadding(0, dp(ctx, 5), 0, dp(ctx, 2));
            box.addView(verLine);

            /* 说明 */
            TextView tip = new TextView(ctx);
            tip.setText("申请理由为选填，简述你的测试计划会更容易通过。");
            tip.setTextSize(9.5f);
            tip.setTextColor(COLOR_HINT);
            tip.setPadding(0, 0, 0, dp(ctx, 4));
            box.addView(tip);

            /* 输入框 */
            final EditText et = new EditText(ctx);
            et.setHint("申请理由（选填，最多 500 字）");
            et.setTextSize(11.5f);
            et.setTextColor(COLOR_TITLE);
            et.setHintTextColor(COLOR_HINT);
            et.setMinLines(3);
            et.setMaxLines(4);
            et.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
            GradientDrawable etBg = new GradientDrawable();
            etBg.setColor(-14935012);
            etBg.setCornerRadius(dp(ctx, 7));
            et.setBackground(etBg);
            et.setPadding(dp(ctx, 7), dp(ctx, 5), dp(ctx, 7), dp(ctx, 5));
            box.addView(et, new LinearLayout.LayoutParams(-1, -2));

            /* 字数统计 */
            final TextView counter = new TextView(ctx);
            counter.setText("0 / 500");
            counter.setTextSize(9f);
            counter.setTextColor(COLOR_HINT);
            counter.setGravity(android.view.Gravity.END);
            counter.setPadding(0, dp(ctx, 2), dp(ctx, 2), 0);
            box.addView(counter, new LinearLayout.LayoutParams(-1, -2));

            et.addTextChangedListener(new android.text.TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int a, int b, int c) {
                }

                @Override
                public void onTextChanged(CharSequence s, int a, int b, int c) {
                }

                @Override
                public void afterTextChanged(android.text.Editable e) {
                    try {
                        int n = e == null ? 0 : e.length();
                        counter.setText(n + " / 500");
                        counter.setTextColor(n > 500 ? COLOR_WARN : COLOR_HINT);
                    } catch (Throwable ignored) {
                    }
                }
            });

            /* 提交按钮 */
            TextView submit = new TextView(ctx);
            submit.setText("提交申请");
            submit.setTextSize(12.5f);
            submit.setTextColor(-1);
            submit.setGravity(17);
            submit.setSingleLine(true);
            GradientDrawable sbg = new GradientDrawable();
            sbg.setColor(COLOR_ACCENT);
            sbg.setCornerRadius(dp(ctx, 9));
            submit.setBackground(sbg);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, dp(ctx, 40));
            slp.topMargin = dp(ctx, 7);
            box.addView(submit, slp);

            submit.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View view) {
                    if (sBusy) {
                        toast(ctx, "正在提交，请稍候");
                        return;
                    }
                    String reason = et.getText() == null ? "" : et.getText().toString().trim();
                    if (reason.length() > 500) {
                        toast(ctx, "申请理由最多 500 字");
                        return;
                    }
                    sBusy = true;
                    submit.setText("提交中…");
                    submit.setEnabled(false);
                    final String finalReason = reason;
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            final String err = FeedbackApi.applyBeta(qq, v.id, finalReason);
                            sBusy = false;
                            new android.os.Handler(android.os.Looper.getMainLooper())
                                    .post(new Runnable() {
                                        @Override
                                        public void run() {
                                            try { d.dismiss(); } catch (Throwable ignored) {}
                                            toast(ctx, err == null
                                                    ? "申请已提交，请等待审核"
                                                    : "申请失败：" + err);
                                            if (err == null && reload != null) {
                                                reload.run();
                                            }
                                        }
                                    });
                        }
                    }, "beta-apply").start();
                }
            });

            d.setContentView(box);
            if (d.getWindow() != null) {
                android.view.WindowManager.LayoutParams a = d.getWindow().getAttributes();
                a.width = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
                d.getWindow().setAttributes(a);
            }
            d.show();
        } catch (Throwable t) {
            Log.w("内测: 申请弹窗失败 " + t);
        }
    }

    /** 取消申请（二次确认） */
    private static void confirmCancel(final Context ctx, final FeedbackApi.BetaVersion v,
                                      final String qq, final Runnable reload) {
        try {
            final android.app.Dialog d = new android.app.Dialog(ctx);
            d.requestWindowFeature(1);
            LinearLayout box = new LinearLayout(ctx);
            box.setOrientation(1);
            box.setBackgroundColor(COLOR_BG);
            int p = dp(ctx, 12);
            box.setPadding(p, dp(ctx, 10), p, dp(ctx, 10));

            TextView t = new TextView(ctx);
            t.setText("确定取消 " + safe(v.version) + " 的申请？\n取消后可重新申请。");
            t.setTextSize(11.5f);
            t.setTextColor(COLOR_TITLE);
            t.setLineSpacing(dp(ctx, 2), 1f);
            box.addView(t);

            LinearLayout btnRow = new LinearLayout(ctx);
            btnRow.setOrientation(0);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(-1, -2);
            rowLp.topMargin = dp(ctx, 8);
            box.addView(btnRow, rowLp);

            TextView no = new TextView(ctx);
            no.setText("再想想");
            no.setTextSize(12f);
            no.setTextColor(COLOR_SUB);
            no.setGravity(17);
            no.setSingleLine(true);
            no.setMinHeight(dp(ctx, 36));
            GradientDrawable nbg = new GradientDrawable();
            nbg.setColor(-14935012);
            nbg.setCornerRadius(dp(ctx, 8));
            no.setBackground(nbg);
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(0, dp(ctx, 36), 1f);
            nlp.rightMargin = dp(ctx, 5);
            btnRow.addView(no, nlp);

            TextView yes = new TextView(ctx);
            yes.setText("确认取消");
            yes.setTextSize(12f);
            yes.setTextColor(-1);
            yes.setGravity(17);
            yes.setSingleLine(true);
            yes.setMinHeight(dp(ctx, 36));
            GradientDrawable ybg = new GradientDrawable();
            ybg.setColor(COLOR_WARN);
            ybg.setCornerRadius(dp(ctx, 8));
            yes.setBackground(ybg);
            btnRow.addView(yes, new LinearLayout.LayoutParams(0, dp(ctx, 36), 1f));

            no.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View view) {
                    try { d.dismiss(); } catch (Throwable ignored) {}
                }
            });
            yes.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View view) {
                    if (sBusy) {
                        toast(ctx, "正在处理，请稍候");
                        return;
                    }
                    sBusy = true;
                    try { d.dismiss(); } catch (Throwable ignored) {}
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            final String err = FeedbackApi.cancelBetaApply(qq, v.id);
                            sBusy = false;
                            new android.os.Handler(android.os.Looper.getMainLooper())
                                    .post(new Runnable() {
                                        @Override
                                        public void run() {
                                            toast(ctx, err == null ? "已取消申请" : "取消失败：" + err);
                                            if (err == null && reload != null) {
                                                reload.run();
                                            }
                                        }
                                    });
                        }
                    }, "beta-cancel").start();
                }
            });

            d.setContentView(box);
            if (d.getWindow() != null) {
                android.view.WindowManager.LayoutParams a = d.getWindow().getAttributes();
                a.width = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
                d.getWindow().setAttributes(a);
            }
            d.show();
        } catch (Throwable t) {
            Log.w("内测: 取消确认框失败 " + t);
        }
    }

    /** 「我的申请记录」单行 */
    private static android.view.View myRecordRow(final Context ctx,
                                                 final FeedbackApi.BetaApplication a) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(0);
        row.setGravity(16);
        int p = dp(ctx, 7);
        row.setPadding(p, p, p, p);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(-14935012);
        bg.setCornerRadius(dp(ctx, 7));
        row.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(ctx, 3);
        row.setLayoutParams(lp);

        LinearLayout left = new LinearLayout(ctx);
        left.setOrientation(1);
        row.addView(left, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView ver = new TextView(ctx);
        ver.setText(safe(a.version) + (safe(a.title).isEmpty() ? "" : "  " + a.title));
        ver.setTextSize(11f);
        ver.setTextColor(COLOR_TITLE);
        ver.setSingleLine(true);
        ver.setEllipsize(android.text.TextUtils.TruncateAt.END);
        left.addView(ver);

        String st;
        int color;
        if (a.isApproved()) {
            st = "已通过";
            color = COLOR_OK;
        } else if (a.isPending()) {
            st = "审核中";
            color = COLOR_ACCENT;
        } else if (a.isRejected()) {
            st = "未通过" + (safe(a.reviewNote).isEmpty() ? "" : "：" + a.reviewNote);
            color = COLOR_WARN;
        } else {
            st = safe(a.status);
            color = COLOR_HINT;
        }
        TextView sub = new TextView(ctx);
        sub.setText(st + "  ·  " + dateStr(a.appliedAt));
        sub.setTextSize(9.5f);
        sub.setTextColor(color);
        sub.setSingleLine(true);
        sub.setEllipsize(android.text.TextUtils.TruncateAt.END);
        left.addView(sub);

        return row;
    }

    private static TextView hintText(Context ctx, String s) {
        TextView t = new TextView(ctx);
        t.setText(s);
        t.setTextSize(11.5f);
        t.setTextColor(COLOR_HINT);
        t.setPadding(0, dp(ctx, 8), 0, 0);
        return t;
    }

    private static String dateStr(long ms) {
        if (ms <= 0) {
            return "";
        }
        try {
            long real = ms < 100000000000L ? ms * 1000L : ms;
            return new java.text.SimpleDateFormat("yyyy-MM-dd",
                    java.util.Locale.US).format(new java.util.Date(real));
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String safe(String s) {
        return s == null ? "" : s.trim();
    }

    private static int dp(Context c, float v) {
        return (int) (c.getResources().getDisplayMetrics().density * v + 0.5f);
    }

    private static void toast(Context c, String s) {
        try {
            android.widget.Toast.makeText(c, s, android.widget.Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
        }
    }
}
