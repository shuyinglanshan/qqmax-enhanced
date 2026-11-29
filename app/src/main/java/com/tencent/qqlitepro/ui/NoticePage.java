package com.tencent.qqlitepro.ui;

import android.content.Context;
import java.io.File;
import android.os.Handler;
import android.os.Looper;
import android.graphics.drawable.GradientDrawable;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.tencent.qqlitepro.http.QqKernel;
import com.tencent.qqlitepro.net.FeedbackApi;
import com.tencent.qqlitepro.util.FileDownloader;
import com.tencent.qqlitepro.util.Log;

/**
 * 通知中心全屏页。
 *
 * 支持两类通知（服务端 category 区分）：
 *  - feedback：反馈处理结果（refId = 反馈编号）
 *  - system / admin：系统公告、管理员下发
 *
 * 行为：
 *  - 进入即拉取列表（默认全部，可切"只看未读"）
 *  - 未读项高亮 + 左侧竖条
 *  - 点击某条：标记已读并刷新
 *  - 顶部「全部已读」
 */
public final class NoticePage {

    private static final int COLOR_BG = -15657960;
    private static final int COLOR_CARD = -14013129;
    private static final int COLOR_CARD_UNREAD = -14079200;
    private static final int COLOR_TITLE = -1;
    private static final int COLOR_SUB = -6709078;
    private static final int COLOR_ACCENT = -16737793;
    private static final int COLOR_HINT = -8355712;

    private NoticePage() {
    }

    public static void show(final Context ctx) {
        try {
            final android.app.Dialog dialog = new android.app.Dialog(ctx);
            dialog.requestWindowFeature(1);
            dialog.setCanceledOnTouchOutside(true);

            final LinearLayout root = new LinearLayout(ctx);
            root.setOrientation(1);
            root.setBackgroundColor(COLOR_BG);
            int pad = dp(ctx, 14);
            root.setPadding(pad, dp(ctx, 10), pad, dp(ctx, 12));

            /* 标题栏 */
            LinearLayout header = new LinearLayout(ctx);
            header.setOrientation(0);
            header.setGravity(16);
            TextView title = new TextView(ctx);
            title.setText("通知");
            title.setTextSize(18f);
            title.setTextColor(COLOR_TITLE);
            header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));

            TextView markAll = new TextView(ctx);
            markAll.setText("全部已读");
            markAll.setTextSize(12.5f);
            markAll.setTextColor(COLOR_ACCENT);
            markAll.setPadding(dp(ctx, 8), dp(ctx, 4), dp(ctx, 8), dp(ctx, 4));
            header.addView(markAll);

            TextView close = new TextView(ctx);
            close.setText("关闭");
            close.setTextSize(12.5f);
            close.setTextColor(COLOR_ACCENT);
            close.setPadding(dp(ctx, 8), dp(ctx, 4), 0, dp(ctx, 4));
            close.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View v) {
                    try { dialog.dismiss(); } catch (Throwable ignored) {}
                }
            });
            header.addView(close);
            root.addView(header);

            /* 过滤切换 */
            final boolean[] unreadOnly = new boolean[]{false};
            final TextView filterTv = new TextView(ctx);
            filterTv.setText("显示：全部");
            filterTv.setTextSize(12f);
            filterTv.setTextColor(COLOR_ACCENT);
            filterTv.setPadding(0, dp(ctx, 6), 0, dp(ctx, 8));
            root.addView(filterTv);

            final LinearLayout listBox = new LinearLayout(ctx);
            listBox.setOrientation(1);
            ScrollView sv = new ScrollView(ctx);
            sv.addView(listBox);
            root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

            dialog.setContentView(root);
            if (dialog.getWindow() != null) {
                android.view.WindowManager.LayoutParams attrs = dialog.getWindow().getAttributes();
                attrs.width = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
                attrs.height = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
                dialog.getWindow().setAttributes(attrs);
                dialog.getWindow().setBackgroundDrawable(
                        new android.graphics.drawable.ColorDrawable(COLOR_BG));
            }
            dialog.show();

            final android.os.Handler h = new android.os.Handler(android.os.Looper.getMainLooper());
            final Runnable reload = new Runnable() {
                @Override
                public void run() {
                    final String qq = safe(QqKernel.selfUin());
                    if (qq.isEmpty()) {
                        showEmpty(ctx, listBox, "未登录，无法获取通知");
                        return;
                    }
                    listBox.removeAllViews();
                    TextView loading = new TextView(ctx);
                    loading.setText("加载中…");
                    loading.setTextSize(13f);
                    loading.setTextColor(COLOR_HINT);
                    loading.setPadding(0, dp(ctx, 16), 0, 0);
                    listBox.addView(loading);

                    final boolean onlyUnread = unreadOnly[0];
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            final java.util.List<FeedbackApi.Notice> list =
                                    FeedbackApi.fetchList(qq, onlyUnread, 1);
                            h.post(new Runnable() {
                                @Override
                                public void run() {
                                    listBox.removeAllViews();
                                    if (list == null) {
                                        showEmpty(ctx, listBox, "加载失败，请检查网络后重试");
                                        return;
                                    }
                                    if (list.isEmpty()) {
                                        showEmpty(ctx, listBox, onlyUnread
                                                ? "没有未读通知" : "暂无通知");
                                        return;
                                    }
                                    for (final FeedbackApi.Notice n : list) {
                                        listBox.addView(row(ctx, dialog, n, h, this, qq));
                                    }
                                }
                            });
                        }
                    }, "notice-load").start();
                }
            };

            filterTv.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View v) {
                    unreadOnly[0] = !unreadOnly[0];
                    filterTv.setText(unreadOnly[0] ? "显示：仅未读" : "显示：全部");
                    reload.run();
                }
            });

            markAll.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View v) {
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            final String qq = safe(QqKernel.selfUin());
                            final boolean ok = FeedbackApi.markAllRead(qq);
                            if (ok) {
                                /* 全部已读：红点直接清零，无需再等网络 */
                                com.tencent.qqlitepro.hook.SettingsInjector.setUnreadBadge(0);
                            }
                            h.post(new Runnable() {
                                @Override
                                public void run() {
                                    toast(ctx, ok ? "已全部标记为已读" : "操作失败");
                                    reload.run();
                                }
                            });
                        }
                    }, "notice-readall").start();
                }
            });

            reload.run();
        } catch (Throwable t) {
            Log.w("通知页打开失败: " + t);
        }
    }

    /** 单条通知行 */
    private static android.view.View row(final Context ctx, final android.app.Dialog dialog,
                                         final FeedbackApi.Notice n,
                                         final android.os.Handler h,
                                         final Runnable reload,
                                         final String qq) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(0);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(n.read ? COLOR_CARD : COLOR_CARD_UNREAD);
        bg.setCornerRadius(dp(ctx, 10));
        card.setBackground(bg);
        int p = dp(ctx, 11);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
        clp.topMargin = dp(ctx, 8);
        card.setLayoutParams(clp);

        /* 未读左侧竖条 */
        if (!n.read) {
            android.view.View bar = new android.view.View(ctx);
            GradientDrawable bbg = new GradientDrawable();
            bbg.setColor(COLOR_ACCENT);
            bbg.setCornerRadius(dp(ctx, 2));
            bar.setBackground(bbg);
            LinearLayout.LayoutParams blp =
                    new LinearLayout.LayoutParams(dp(ctx, 3), -1);
            blp.rightMargin = dp(ctx, 9);
            card.addView(bar, blp);
        }

        LinearLayout mid = new LinearLayout(ctx);
        mid.setOrientation(1);
        card.addView(mid, new LinearLayout.LayoutParams(0, -2, 1f));

        /* 标签 + 时间 */
        LinearLayout topRow = new LinearLayout(ctx);
        topRow.setOrientation(0);
        topRow.setGravity(16);
        TextView tag = new TextView(ctx);
        String label = n.categoryLabel == null || n.categoryLabel.isEmpty()
                ? (n.category == null ? "通知" : n.category) : n.categoryLabel;
        tag.setText(label);
        tag.setTextSize(10.5f);
        tag.setTextColor(COLOR_ACCENT);
        GradientDrawable tbg = new GradientDrawable();
        tbg.setColor(-14935012);
        tbg.setCornerRadius(dp(ctx, 4));
        tag.setBackground(tbg);
        tag.setPadding(dp(ctx, 5), dp(ctx, 1), dp(ctx, 5), dp(ctx, 1));
        topRow.addView(tag);
        TextView time = new TextView(ctx);
        time.setText(relTime(n.createdAt));
        time.setTextSize(10.5f);
        time.setTextColor(COLOR_HINT);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
        tlp.leftMargin = dp(ctx, 8);
        topRow.addView(time, tlp);
        mid.addView(topRow);

        TextView title = new TextView(ctx);
        title.setText(n.title == null ? "" : n.title);
        title.setTextSize(13.5f);
        title.setTextColor(n.read ? COLOR_SUB : COLOR_TITLE);
        title.setTypeface(null, n.read
                ? android.graphics.Typeface.NORMAL : android.graphics.Typeface.BOLD);
        title.setPadding(0, dp(ctx, 5), 0, 0);
        mid.addView(title);

        if (n.content != null && !n.content.isEmpty()) {
            TextView content = new TextView(ctx);
            content.setText(n.content);
            content.setTextSize(12f);
            content.setTextColor(COLOR_SUB);
            content.setPadding(0, dp(ctx, 4), 0, 0);
            mid.addView(content);
        }

        /* 附件下载按钮 */
        if (n.hasFile()) {
            mid.addView(attachmentRow(ctx, n, dialog));
        }

        card.setClickable(true);
        card.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                if (n.read) {
                    return;
                }
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        FeedbackApi.markRead(n.id, qq);
                        /* 立即刷新设置页小红点（不等下一轮轮询） */
                        com.tencent.qqlitepro.hook.SettingsInjector.refreshUnreadBadge();
                        h.post(new Runnable() {
                            @Override
                            public void run() {
                                reload.run();
                            }
                        });
                    }
                }, "notice-read").start();
            }
        });
        return card;
    }

    /** 通知附件行：显示文件名 + 大小 + 「下载附件」按钮 */
    private static android.view.View attachmentRow(final Context ctx,
                                                   final FeedbackApi.Notice n,
                                                   final android.app.Dialog parentDialog) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(0);
        box.setGravity(16);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(-14935012);
        bg.setCornerRadius(dp(ctx, 8));
        box.setBackground(bg);
        int p2 = dp(ctx, 6);
        box.setPadding(p2, p2, p2, p2);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2);
        blp.topMargin = dp(ctx, 6);
        box.setLayoutParams(blp);

        android.widget.ImageView icon = new android.widget.ImageView(ctx);
        try {
            icon.setImageResource(android.R.drawable.ic_menu_save);
            icon.setColorFilter(COLOR_ACCENT, android.graphics.PorterDuff.Mode.SRC_IN);
        } catch (Throwable ignored) {}
        box.addView(icon, new LinearLayout.LayoutParams(dp(ctx, 16), dp(ctx, 16)));

        TextView info = new TextView(ctx);
        String sizeText = n.fileSize > 0 ? "  ·  " + FileDownloader.humanSize(n.fileSize) : "";
        info.setText((n.fileName == null || n.fileName.isEmpty() ? "附件" : n.fileName) + sizeText);
        info.setTextSize(11.5f);
        info.setTextColor(COLOR_TITLE);
        info.setSingleLine(true);
        info.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(0, -2, 1f);
        ilp.leftMargin = dp(ctx, 6);
        box.addView(info, ilp);

        TextView btn = new TextView(ctx);
        btn.setText("下载附件");
        btn.setTextSize(11.5f);
        btn.setTextColor(-1);
        btn.setGravity(17);
        btn.setSingleLine(true);
        /*
         * 这块手表只有 160dp 宽，按钮必须保证：
         *   1) 高度至少 34dp（能点中）
         *   2) 文字不换行（换行会被压成两行导致后面文字消失）
         * 原来只有 10dp 左右的内边距、未设最小高度，实际渲染出来是一条细边。
         */
        btn.setMinHeight(dp(ctx, 34));
        btn.setMinWidth(dp(ctx, 62));
        btn.setPadding(dp(ctx, 8), dp(ctx, 6), dp(ctx, 8), dp(ctx, 6));
        GradientDrawable bbg = new GradientDrawable();
        bbg.setColor(COLOR_ACCENT);
        bbg.setCornerRadius(dp(ctx, 9));
        btn.setBackground(bbg);
        box.addView(btn, new LinearLayout.LayoutParams(-2, dp(ctx, 34)));

        btn.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                try {
                    openDownloadPage(ctx, n);
                    if (parentDialog != null) {
                        try { parentDialog.dismiss(); } catch (Throwable ignored) {}
                    }
                } catch (Throwable ignored) {}
            }
        });
        return box;
    }

    /**
     * 对外暴露的下载页入口（供内测详情页复用）。
     * 只做转发，内部仍是原来的 openDownloadPage 实现。
     */
    public static void showDownload(final Context ctx, final FeedbackApi.Notice n) {
        openDownloadPage(ctx, n);
    }

    /** 全屏下载界面：进度条 / 路径 / 已下载检测 */
    private static void openDownloadPage(final Context ctx, final FeedbackApi.Notice n) {
        final android.app.Dialog d = new android.app.Dialog(ctx);
        d.requestWindowFeature(1);
        d.setCanceledOnTouchOutside(false);

        LinearLayout outerRoot = new LinearLayout(ctx);
        outerRoot.setOrientation(1);
        outerRoot.setBackgroundColor(COLOR_BG);
        int pad = dp(ctx, 10);
        outerRoot.setPadding(pad, dp(ctx, 6), pad, dp(ctx, 6));

        /* 标题栏（固定在顶部，不随内容滚动） */
        LinearLayout header = new LinearLayout(ctx);
        header.setOrientation(0);
        header.setGravity(16);
        TextView title = new TextView(ctx);
        title.setText("下载文件");
        title.setTextSize(14f);
        title.setTextColor(COLOR_TITLE);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView close = new TextView(ctx);
        close.setText("关闭");
        close.setTextSize(12.5f);
        close.setTextColor(COLOR_ACCENT);
        /* 触摸目标至少 32dp 高，避免手表上点不中 */
        close.setGravity(17);
        close.setPadding(dp(ctx, 10), dp(ctx, 2), dp(ctx, 10), dp(ctx, 2));
        close.setMinHeight(dp(ctx, 30));
        close.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                downloaderRef.cancel();
                try { d.dismiss(); } catch (Throwable ignored) {}
            }
        });
        header.addView(close);
        outerRoot.addView(header);

        /*
         * 内容放进 ScrollView：
         * 看护版屏幕只有 160dp x 180dp，而本页内容约 238dp，
         * 原来直接把所有控件塞进 LinearLayout 会把最底部的操作按钮
         * 挤出可视区域（表现为「按钮太小 / 文字看不见」）。
         */
        android.widget.ScrollView scroll = new android.widget.ScrollView(ctx);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(1);
        root.setBackgroundColor(COLOR_BG);
        scroll.addView(root, new android.widget.FrameLayout.LayoutParams(-1, -2));
        outerRoot.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        /* 文件名（单行省略，节省高度） */
        TextView fileInfo = new TextView(ctx);
        String name = n.fileName == null || n.fileName.isEmpty() ? "附件" : n.fileName;
        String size = n.fileSize > 0 ? FileDownloader.humanSize(n.fileSize) : "未知大小";
        fileInfo.setText(name + "  ·  " + size);
        fileInfo.setTextSize(12f);
        fileInfo.setTextColor(COLOR_TITLE);
        fileInfo.setSingleLine(true);
        fileInfo.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        fileInfo.setPadding(0, dp(ctx, 2), 0, 0);
        root.addView(fileInfo);

        /* 进度条 + 百分比同一行（省一整行高度） */
        LinearLayout progRow = new LinearLayout(ctx);
        progRow.setOrientation(0);
        progRow.setGravity(16);
        final android.widget.ProgressBar bar =
                new android.widget.ProgressBar(ctx, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        bar.setProgress(0);
        progRow.addView(bar, new LinearLayout.LayoutParams(0, dp(ctx, 5), 1f));

        final TextView pct = new TextView(ctx);
        pct.setText("0%");
        pct.setTextSize(11f);
        pct.setTextColor(COLOR_ACCENT);
        pct.setGravity(17);
        pct.setSingleLine(true);
        LinearLayout.LayoutParams pctLp = new LinearLayout.LayoutParams(-2, -2);
        pctLp.leftMargin = dp(ctx, 6);
        progRow.addView(pct, pctLp);
        root.addView(progRow, new LinearLayout.LayoutParams(-1, -2));

        /* 状态（含已下载/完成提示，单行省略） */
        final TextView status = new TextView(ctx);
        status.setText("准备下载…");
        status.setTextSize(11.5f);
        status.setTextColor(COLOR_SUB);
        status.setSingleLine(true);
        status.setEllipsize(android.text.TextUtils.TruncateAt.END);
        status.setPadding(0, dp(ctx, 2), 0, dp(ctx, 1));
        root.addView(status);

        /* 路径（1 行，超出中间省略） */
        final TextView pathView = new TextView(ctx);
        pathView.setText("保存到：" + FileDownloader.DEFAULT_DIR + "/" + name);
        pathView.setTextSize(9f);
        pathView.setTextColor(COLOR_HINT);
        pathView.setSingleLine(true);
        pathView.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        pathView.setPadding(0, 0, 0, 0);
        root.addView(pathView);

        /*
         * 操作按钮：放在 ScrollView 外面并固定到底部。
         *
         * 为什么必须固定：
         * 这块手表只是 160dp x 180dp，如果按钮跟着内容一起滚动，
         * 用户第一眼看到的仍然是「没有按钮」，必须手动下拉才找得到 ——
         * 原来的问题表现就是「按钮太小 / 文字不显示」。
         */
        final TextView actionBtn = new TextView(ctx);
        actionBtn.setText("取消下载");
        actionBtn.setTextSize(13.5f);
        actionBtn.setTextColor(-1);
        actionBtn.setGravity(17);
        actionBtn.setSingleLine(true);
        actionBtn.setMinHeight(dp(ctx, 40));
        actionBtn.setPadding(dp(ctx, 8), dp(ctx, 6), dp(ctx, 8), dp(ctx, 6));
        GradientDrawable abg = new GradientDrawable();
        abg.setColor(-1739917);
        abg.setCornerRadius(dp(ctx, 10));
        actionBtn.setBackground(abg);
        actionBtn.setVisibility(android.view.View.GONE);
        LinearLayout.LayoutParams ablp = new LinearLayout.LayoutParams(-1, dp(ctx, 40));
        ablp.topMargin = dp(ctx, 4);
        outerRoot.addView(actionBtn, ablp);

        d.setContentView(outerRoot);
        if (d.getWindow() != null) {
            android.view.WindowManager.LayoutParams a = d.getWindow().getAttributes();
            a.width = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
            a.height = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
            d.getWindow().setAttributes(a);
            d.getWindow().setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(COLOR_BG));
        }
        d.show();

        /* 开始下载 */
        final FileDownloader dl = new FileDownloader();
        downloaderRef = dl;
        final String url = n.downloadUrl;
        final String fname = n.fileName == null || n.fileName.isEmpty() ? null : n.fileName;
        final long fsize = n.fileSize;

        /* 先做已下载检测 */
        File existing = FileDownloader.findExisting(fname, fsize);
        if (existing != null && existing.length() > 0) {
            bar.setProgress(100);
            pct.setText("100%");
            status.setText("✅ 文件已下载过，无需重复下载\n大小: "
                    + FileDownloader.humanSize(existing.length()));
            actionBtn.setText("关闭");
            actionBtn.setVisibility(android.view.View.VISIBLE);
            actionBtn.setBackground(new android.graphics.drawable.GradientDrawable() {{
                setColor(COLOR_ACCENT);
                setCornerRadius(dp(ctx, 12));
            }});
            actionBtn.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View v) {
                    try { d.dismiss(); } catch (Throwable ignored) {}
                }
            });
            return;
        }

        actionBtn.setVisibility(android.view.View.VISIBLE);
        actionBtn.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                dl.cancel();
                status.setText("已取消");
                try { d.dismiss(); } catch (Throwable ignored) {}
            }
        });

        new Thread(new Runnable() {
            @Override
            public void run() {
                dl.download(url, fname, fsize, new FileDownloader.Callback() {
                    @Override
                    public void onStart(final String savePath) {
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    status.setText("下载中…");
                                    pathView.setText("保存到：" + savePath);
                                } catch (Throwable ignored) {}
                            }
                        });
                    }

                    @Override
                    public void onProgress(final int progress, final long dl2, final long total) {
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    bar.setProgress(progress);
                                    pct.setText(progress + "%");
                                    /* 已下载/总大小放到状态行（单行省略），不额外占高度 */
                                    status.setText("下载中… " + FileDownloader.humanSize(dl2)
                                            + (total > 0 ? " / " + FileDownloader.humanSize(total) : ""));
                                } catch (Throwable ignored) {}
                            }
                        });
                    }

                    @Override
                    public void onSuccess(final String savePath, final boolean reused) {
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    bar.setProgress(100);
                                    pct.setText("100%");
                                    /* 完整路径已经在 pathView 显示，这里只报结果，避免占高度 */
                                    status.setText(reused ? "✅ 已下载过，无需重复下载" : "✅ 下载完成");
                                    actionBtn.setText("完成");
                                    actionBtn.setBackground(new android.graphics.drawable.GradientDrawable() {{
                                        setColor(COLOR_ACCENT);
                                        setCornerRadius(dp(ctx, 12));
                                    }});
                                    actionBtn.setOnClickListener(new android.view.View.OnClickListener() {
                                        @Override
                                        public void onClick(android.view.View v) {
                                            try { d.dismiss(); } catch (Throwable ignored) {}
                                        }
                                    });
                                } catch (Throwable ignored) {}
                            }
                        });
                    }

                    @Override
                    public void onError(final String error) {
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    status.setText("❌ " + error);
                                    actionBtn.setText("关闭");
                                } catch (Throwable ignored) {}
                            }
                        });
                    }
                });
            }
        }, "notice-download").start();
    }

    private static FileDownloader downloaderRef = new FileDownloader();

    private static void showEmpty(Context ctx, LinearLayout box, String msg) {
        TextView t = new TextView(ctx);
        t.setText(msg);
        t.setTextSize(13f);
        t.setTextColor(COLOR_HINT);
        t.setPadding(0, dp(ctx, 24), 0, 0);
        t.setGravity(17);
        box.addView(t);
    }

    /** 相对时间：刚刚 / N 分钟前 / N 小时前 / N 天前 */
    private static String relTime(long ms) {
        try {
            if (ms <= 0) {
                return "";
            }
            long d = System.currentTimeMillis() - ms;
            if (d < 60_000L) {
                return "刚刚";
            }
            if (d < 3600_000L) {
                return (d / 60_000L) + " 分钟前";
            }
            if (d < 86400_000L) {
                return (d / 3600_000L) + " 小时前";
            }
            return (d / 86400_000L) + " 天前";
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
        } catch (Throwable ignored) {}
    }
}
