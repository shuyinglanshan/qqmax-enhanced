package com.tencent.qqlitepro.ui;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.tencent.qqlitepro.http.QqKernel;
import com.tencent.qqlitepro.net.FeedbackApi;
import com.tencent.qqlitepro.util.Log;

/**
 * 内测版本详情页（全屏自建界面）。
 *
 * 入口：在「申请内测」列表里点已获得资格（approved）的版本卡片。
 *
 * 展示内容：
 *   1. 版本信息（版本号 / 标题 / 描述 / 状态 / 发布时间）
 *   2. 已发布的所有内测包（同一版本可能有 beta1/beta2/fix1…），
 *      按时间倒序，每个包可单独下载（含"已下载"检测）
 *   3. 该版本的内测通知（审核结果、组通知等，无附件的也显示）
 *   4. 底部固定「退出内测」按钮
 *
 * 实时同步：页面内每 8 秒轮询一次通知，有新包/新通知立即刷新。
 *
 * 「退出内测」说明：服务端对 approved 申请不允许 DELETE 取消
 * （返回 NOT_PENDING），也没有专门接口，因此通过反馈通道提交退出请求，
 * 由管理员在后台移除。UI 上必须把这一点讲清楚，不能让用户以为按钮失效。
 */
public final class BetaDetailPage {

    private static final int COLOR_BG = -15657960;
    private static final int COLOR_CARD = -14013129;
    private static final int COLOR_TITLE = -1;
    private static final int COLOR_SUB = -6709078;
    private static final int COLOR_ACCENT = -16737793;
    private static final int COLOR_HINT = -8355712;
    private static final int COLOR_WARN = -23644;
    private static final int COLOR_OK = -11751600;

    /** 轮询间隔 */
    private static final long POLL_MS = 8000L;

    private BetaDetailPage() {
    }

    /**
     * @param version 版本信息（含 myStatus）
     */
    public static void show(final Context ctx, final FeedbackApi.BetaVersion version,
                            final Runnable onLeave) {
        try {
            final android.app.Dialog dialog = new android.app.Dialog(ctx);
            dialog.requestWindowFeature(1);
            dialog.setCanceledOnTouchOutside(true);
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
            title.setText(safe(version.version) + " 内测");
            title.setTextSize(14f);
            title.setTextColor(COLOR_TITLE);
            title.setSingleLine(true);
            title.setEllipsize(android.text.TextUtils.TruncateAt.END);
            header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));

            TextView refresh = new TextView(ctx);
            refresh.setText("刷新");
            refresh.setTextSize(12f);
            refresh.setTextColor(COLOR_ACCENT);
            refresh.setGravity(17);
            refresh.setMinHeight(dp(ctx, 30));
            refresh.setPadding(dp(ctx, 8), dp(ctx, 2), dp(ctx, 8), dp(ctx, 2));
            header.addView(refresh);

            TextView close = new TextView(ctx);
            close.setText("关闭");
            close.setTextSize(12.5f);
            close.setTextColor(COLOR_ACCENT);
            close.setGravity(17);
            close.setMinHeight(dp(ctx, 30));
            close.setPadding(dp(ctx, 8), dp(ctx, 2), dp(ctx, 8), dp(ctx, 2));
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

            /* ---- 底部：「退出内测」固定按钮 ---- */
            final TextView leave = new TextView(ctx);
            leave.setText("退出内测");
            leave.setTextSize(12.5f);
            leave.setTextColor(-1);
            leave.setGravity(17);
            leave.setSingleLine(true);
            GradientDrawable lbg = new GradientDrawable();
            lbg.setColor(COLOR_WARN);
            lbg.setCornerRadius(dp(ctx, 9));
            leave.setBackground(lbg);
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(-1, dp(ctx, 38));
            llp.topMargin = dp(ctx, 4);
            outer.addView(leave, llp);

            final String qq = safe(QqKernel.selfUin());
            final android.os.Handler h = new android.os.Handler(android.os.Looper.getMainLooper());

            /* 渲染一次（含版本信息 + 内测包 + 通知） */
            final Runnable[] reloadRef = new Runnable[1];
            reloadRef[0] = new Runnable() {
                @Override
                public void run() {
                    if (qq.isEmpty()) {
                        body.removeAllViews();
                        body.addView(hint(ctx, "未登录"));
                        return;
                    }
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            final java.util.List<FeedbackApi.BetaPackage> pkgs =
                                    FeedbackApi.listBetaPackages(qq, version.id);
                            final java.util.List<FeedbackApi.Notice> notices =
                                    FeedbackApi.listBetaNotices(qq, version.id);
                            h.post(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        render(ctx, body, version, pkgs, notices);
                                    } catch (Throwable t) {
                                        Log.w("内测详情: 渲染失败 " + t);
                                    }
                                }
                            });
                        }
                    }, "beta-detail").start();
                }
            };
            reloadRef[0].run();

            refresh.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View v) {
                    toast(ctx, "正在刷新…");
                    reloadRef[0].run();
                }
            });

            /* ---- 实时同步：定时轮询 ---- */
            final boolean[] alive = {true};
            final Runnable poll = new Runnable() {
                @Override
                public void run() {
                    if (!alive[0]) {
                        return;
                    }
                    reloadRef[0].run();
                    h.postDelayed(this, POLL_MS);
                }
            };
            dialog.setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(android.content.DialogInterface d) {
                    alive[0] = false;
                    try {
                        com.tencent.qqlitepro.hook.SettingsInjector.resetNavigationState();
                        com.tencent.qqlitepro.hook.SettingsInjector.returnToMenuFromDialog();
                    } catch (Throwable ignored) {
                    }
                }
            });

            /* ---- 退出内测 ---- */
            leave.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View v) {
                    confirmLeave(ctx, version, qq, dialog, onLeave);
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

            /* 启动轮询（延迟一轮，避免和首次加载撞车） */
            h.postDelayed(poll, POLL_MS);
        } catch (Throwable t) {
            Log.w("内测详情页打开失败 " + t);
        }
    }

    /** 渲染整页内容 */
    private static void render(Context ctx, LinearLayout body,
                               FeedbackApi.BetaVersion version,
                               java.util.List<FeedbackApi.BetaPackage> pkgs,
                               java.util.List<FeedbackApi.Notice> notices) {
        body.removeAllViews();

        /* ---- 1. 版本信息卡 ---- */
        LinearLayout infoCard = card(ctx);
        LinearLayout row1 = new LinearLayout(ctx);
        row1.setOrientation(0);
        row1.setGravity(16);
        TextView ver = new TextView(ctx);
        ver.setText(safe(version.version));
        ver.setTextSize(13f);
        ver.setTextColor(COLOR_TITLE);
        ver.setSingleLine(true);
        row1.addView(ver, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView badge = new TextView(ctx);
        badge.setText(FeedbackApi.betaStatusLabel(version));
        badge.setTextSize(10f);
        badge.setTextColor(version.isApproved() ? COLOR_OK : COLOR_ACCENT);
        GradientDrawable bbg = new GradientDrawable();
        bbg.setColor(-14935012);
        bbg.setCornerRadius(dp(ctx, 4));
        badge.setBackground(bbg);
        badge.setPadding(dp(ctx, 6), dp(ctx, 2), dp(ctx, 6), dp(ctx, 2));
        row1.addView(badge);
        infoCard.addView(row1);

        if (safe(version.title).length() > 0) {
            TextView t = new TextView(ctx);
            t.setText(version.title);
            t.setTextSize(11.5f);
            t.setTextColor(COLOR_TITLE);
            t.setSingleLine(true);
            t.setEllipsize(android.text.TextUtils.TruncateAt.END);
            t.setPadding(0, dp(ctx, 3), 0, 0);
            infoCard.addView(t);
        }
        if (safe(version.description).length() > 0) {
            TextView d = new TextView(ctx);
            d.setText(version.description);
            d.setTextSize(10.5f);
            d.setTextColor(COLOR_SUB);
            d.setMaxLines(3);
            d.setEllipsize(android.text.TextUtils.TruncateAt.END);
            d.setPadding(0, dp(ctx, 2), 0, 0);
            infoCard.addView(d);
        }
        TextView meta = new TextView(ctx);
        meta.setText("发布：" + dateStr(version.publishedAt > 0 ? version.publishedAt : version.createdAt)
                + "  ·  状态：" + (version.isOpen() ? "开放中" : (version.isClosed() ? "已结束" : safe(version.status))));
        meta.setTextSize(9.5f);
        meta.setTextColor(COLOR_HINT);
        meta.setPadding(0, dp(ctx, 4), 0, 0);
        infoCard.addView(meta);
        body.addView(infoCard);

        /* ---- 2. 内测包 ---- */
        TextView pkgTitle = new TextView(ctx);
        int pkgCount = pkgs == null ? 0 : pkgs.size();
        pkgTitle.setText("内测包（" + pkgCount + "）");
        pkgTitle.setTextSize(11f);
        pkgTitle.setTextColor(COLOR_HINT);
        pkgTitle.setPadding(0, dp(ctx, 8), 0, dp(ctx, 3));
        body.addView(pkgTitle);

        if (pkgs == null) {
            body.addView(hint(ctx, "内测包加载失败，点右上「刷新」重试"));
        } else if (pkgs.isEmpty()) {
            body.addView(hint(ctx, "暂无已发布的内测包，发布后会实时出现在这里"));
        } else {
            for (int i = 0; i < pkgs.size(); i++) {
                body.addView(packageRow(ctx, pkgs.get(i), i == 0));
            }
        }

        /* ---- 3. 内测通知 ---- */
        TextView ntTitle = new TextView(ctx);
        int ntCount = notices == null ? 0 : notices.size();
        ntTitle.setText("内测通知（" + ntCount + "）");
        ntTitle.setTextSize(11f);
        ntTitle.setTextColor(COLOR_HINT);
        ntTitle.setPadding(0, dp(ctx, 8), 0, dp(ctx, 3));
        body.addView(ntTitle);

        if (notices == null) {
            body.addView(hint(ctx, "通知加载失败"));
        } else if (notices.isEmpty()) {
            body.addView(hint(ctx, "暂无通知"));
        } else {
            for (int i = 0; i < notices.size(); i++) {
                body.addView(noticeRow(ctx, notices.get(i)));
            }
        }
    }

    /** 内测包一行（下载） */
    private static android.view.View packageRow(final Context ctx,
                                                final FeedbackApi.BetaPackage p,
                                                final boolean isLatest) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(0);
        row.setGravity(16);
        int pp = dp(ctx, 7);
        row.setPadding(pp, pp, pp, pp);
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

        TextView name = new TextView(ctx);
        String label = safe(p.label);
        String head = label.isEmpty() ? safe(p.title) : (label + (isLatest ? "  (最新)" : ""));
        name.setText(head);
        name.setTextSize(11f);
        name.setTextColor(COLOR_TITLE);
        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        left.addView(name);

        TextView sub = new TextView(ctx);
        sub.setText(safe(p.fileName) + "  ·  " + human(p.fileSize)
                + "  ·  " + dateStr(p.createdAt));
        sub.setTextSize(9f);
        sub.setTextColor(COLOR_HINT);
        sub.setSingleLine(true);
        sub.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        left.addView(sub);

        TextView btn = new TextView(ctx);
        btn.setText("下载");
        btn.setTextSize(11f);
        btn.setTextColor(-1);
        btn.setGravity(17);
        btn.setSingleLine(true);
        btn.setMinHeight(dp(ctx, 30));
        btn.setMinWidth(dp(ctx, 46));
        GradientDrawable bbg = new GradientDrawable();
        bbg.setColor(COLOR_ACCENT);
        bbg.setCornerRadius(dp(ctx, 7));
        btn.setBackground(bbg);
        btn.setPadding(dp(ctx, 8), dp(ctx, 3), dp(ctx, 8), dp(ctx, 3));
        row.addView(btn, new LinearLayout.LayoutParams(-2, dp(ctx, 30)));

        btn.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                try {
                    /*
                     * 复用通知附件的下载页（全屏进度条 / 保存路径 / 已下载检测）。
                     * 该页需要 FeedbackApi.Notice，这里把 BetaPackage 转成等价 Notice。
                     */
                    FeedbackApi.Notice n = new FeedbackApi.Notice();
                    n.id = p.noticeId;
                    n.title = p.title;
                    n.category = "beta";
                    n.categoryLabel = "内测通知";
                    n.fileName = p.fileName;
                    n.fileSize = p.fileSize;
                    n.downloadUrl = p.downloadUrl;
                    n.createdAt = p.createdAt;
                    NoticePage.showDownload(ctx, n);
                } catch (Throwable t) {
                    Log.w("内测包下载失败 " + t);
                }
            }
        });
        return row;
    }

    /** 内测通知一行（无附件也显示） */
    private static android.view.View noticeRow(final Context ctx, final FeedbackApi.Notice n) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(1);
        int pp = dp(ctx, 7);
        row.setPadding(pp, pp, pp, pp);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(-14935012);
        bg.setCornerRadius(dp(ctx, 7));
        row.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(ctx, 3);
        row.setLayoutParams(lp);

        LinearLayout top = new LinearLayout(ctx);
        top.setOrientation(0);
        top.setGravity(16);
        TextView t = new TextView(ctx);
        t.setText(safe(n.title));
        t.setTextSize(11f);
        t.setTextColor(n.read ? COLOR_SUB : COLOR_TITLE);
        t.setSingleLine(true);
        t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        top.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView time = new TextView(ctx);
        time.setText(relTime(n.createdAt));
        time.setTextSize(9f);
        time.setTextColor(COLOR_HINT);
        top.addView(time);
        row.addView(top);

        if (safe(n.content).length() > 0) {
            TextView c = new TextView(ctx);
            c.setText(n.content);
            c.setTextSize(9.5f);
            c.setTextColor(COLOR_SUB);
            c.setMaxLines(3);
            c.setEllipsize(android.text.TextUtils.TruncateAt.END);
            c.setPadding(0, dp(ctx, 2), 0, 0);
            row.addView(c);
        }
        return row;
    }

    /** 退出内测二次确认（讲清需要管理员处理） */
    private static void confirmLeave(final Context ctx, final FeedbackApi.BetaVersion version,
                                     final String qq, final android.app.Dialog parent,
                                     final Runnable onLeave) {
        try {
            final android.app.Dialog d = new android.app.Dialog(ctx);
            d.requestWindowFeature(1);
            LinearLayout box = new LinearLayout(ctx);
            box.setOrientation(1);
            box.setBackgroundColor(COLOR_BG);
            int p = dp(ctx, 11);
            box.setPadding(p, dp(ctx, 9), p, dp(ctx, 9));

            TextView t = new TextView(ctx);
            t.setText("确定退出 " + safe(version.version) + " 内测？");
            t.setTextSize(12f);
            t.setTextColor(COLOR_TITLE);
            box.addView(t);

            TextView tip = new TextView(ctx);
            tip.setText("退出后将不再收到该版本的内测包。\n"
                    + "由于整改资格由管理员审核发放，退出请求会以反馈形式提交，"
                    + "由管理员在后台移除（通常 1-2 天内处理）。");
            tip.setTextSize(10f);
            tip.setTextColor(COLOR_HINT);
            tip.setLineSpacing(dp(ctx, 2), 1f);
            tip.setPadding(0, dp(ctx, 4), 0, 0);
            box.addView(tip);

            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(0);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
            rlp.topMargin = dp(ctx, 8);
            box.addView(row, rlp);

            TextView no = new TextView(ctx);
            no.setText("取消");
            no.setTextSize(12f);
            no.setTextColor(COLOR_SUB);
            no.setGravity(17);
            no.setSingleLine(true);
            GradientDrawable nbg = new GradientDrawable();
            nbg.setColor(-14935012);
            nbg.setCornerRadius(dp(ctx, 8));
            no.setBackground(nbg);
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(0, dp(ctx, 36), 1f);
            nlp.rightMargin = dp(ctx, 5);
            row.addView(no, nlp);

            TextView yes = new TextView(ctx);
            yes.setText("提交退出");
            yes.setTextSize(12f);
            yes.setTextColor(-1);
            yes.setGravity(17);
            yes.setSingleLine(true);
            GradientDrawable ybg = new GradientDrawable();
            ybg.setColor(COLOR_WARN);
            ybg.setCornerRadius(dp(ctx, 8));
            yes.setBackground(ybg);
            row.addView(yes, new LinearLayout.LayoutParams(0, dp(ctx, 36), 1f));

            no.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View v) {
                    try { d.dismiss(); } catch (Throwable ignored) {}
                }
            });
            yes.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View v) {
                    try { d.dismiss(); } catch (Throwable ignored) {}
                    toast(ctx, "正在提交…");
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            final String err = FeedbackApi.requestLeaveBeta(
                                    qq, version.version, version.id);
                            new android.os.Handler(android.os.Looper.getMainLooper())
                                    .post(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (err == null) {
                                                toast(ctx, "退出请求已提交，等待管理员处理");
                                                if (onLeave != null) {
                                                    onLeave.run();
                                                }
                                                try { parent.dismiss(); } catch (Throwable ignored) {}
                                            } else {
                                                toast(ctx, "提交失败：" + err);
                                            }
                                        }
                                    });
                        }
                    }, "beta-leave").start();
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
            Log.w("内测详情: 退出确认框失败 " + t);
        }
    }

    /* ---------- 小工具 ---------- */

    private static LinearLayout card(Context ctx) {
        LinearLayout l = new LinearLayout(ctx);
        l.setOrientation(1);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_CARD);
        bg.setCornerRadius(dp(ctx, 9));
        l.setBackground(bg);
        int p = dp(ctx, 9);
        l.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(ctx, 4);
        l.setLayoutParams(lp);
        return l;
    }

    private static TextView hint(Context ctx, String s) {
        TextView t = new TextView(ctx);
        t.setText(s);
        t.setTextSize(10.5f);
        t.setTextColor(COLOR_HINT);
        t.setPadding(0, dp(ctx, 4), 0, dp(ctx, 2));
        return t;
    }

    private static String relTime(long ms) {
        if (ms <= 0) {
            return "";
        }
        long now = System.currentTimeMillis();
        long diff = now - ms;
        if (diff < 0) {
            return dateStr(ms);
        }
        if (diff < 60_000L) {
            return "刚刚";
        }
        if (diff < 3600_000L) {
            return (diff / 60_000L) + " 分钟前";
        }
        if (diff < 86400_000L) {
            return (diff / 3600_000L) + " 小时前";
        }
        if (diff < 7 * 86400_000L) {
            return (diff / 86400_000L) + " 天前";
        }
        return dateStr(ms);
    }

    private static String dateStr(long ms) {
        if (ms <= 0) {
            return "";
        }
        try {
            long real = ms < 100000000000L ? ms * 1000L : ms;
            return new java.text.SimpleDateFormat("MM-dd HH:mm",
                    java.util.Locale.US).format(new java.util.Date(real));
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String human(long b) {
        if (b <= 0) {
            return "未知大小";
        }
        if (b < 1024) {
            return b + "B";
        }
        if (b < 1048576) {
            return (b / 1024) + "KB";
        }
        return String.format(java.util.Locale.US, "%.1fMB", b / 1048576.0);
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
