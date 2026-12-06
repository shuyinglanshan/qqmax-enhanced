package com.tencent.qqlitepro.bubble;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.tencent.qqlitepro.util.Log;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 气泡主题商店（全屏 Dialog）。
 *
 * 三个区块：
 *   1) 当前使用（有主题时显示 + 「恢复默认」按钮）
 *   2) 本机素材扫描结果（/sdcard 下含 aio_user_bg_nor.9.png 的目录，一键安装）
 *   3) 已安装主题列表（点「使用」切换，长按卸载）
 *
 * 本机素材扫描路径（优先级从高到低）：
 *   /sdcard/QQ气泡素材/QQ气泡素材/bubbles
 *   /sdcard/Download/QQ气泡素材/bubbles
 *   /sdcard/bubbles
 */
public final class BubbleStorePage {

    private static final int COLOR_BG = -15657960;
    private static final int COLOR_CARD = -14013129;
    private static final int COLOR_TITLE = -1;
    private static final int COLOR_SUB = -6709078;
    private static final int COLOR_ACCENT = -16737793;
    private static final int COLOR_HINT = -8355712;
    private static final int COLOR_OK = -11751600;
    private static final int COLOR_WARN = -23644;

    /**
     * 气泡主题存储根目录：
     *   /sdcard/QQMax增强/bubble
     *
     * 目录结构（自动识别，兼容多种来源）：
     *   bubble/
     *     MyTheme.zip                  ← 主题包（点击导入，解压到 installed/）
     *     MyTheme/                     ← 已解包的主题目录
     *       aio_user_bg_nor.9.png
     *       config.json
     *     SomePack/                    ← 素材包目录（内含多个主题子目录）
     *       0000001_泡泡鱼/static/aio_user_bg_nor.9.png
     *       0000002_西部牛仔/static/aio_user_bg_nor.9.png
     */
    public static final String BUBBLE_ROOT = "/sdcard/QQMax增强/bubble";
    public static final String INSTALLED_SUBDIR = "_installed";

    private BubbleStorePage() {
    }

    public static void show(final Context ctx) {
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

            /* ---- 标题栏 ---- */
            LinearLayout header = new LinearLayout(ctx);
            header.setOrientation(0);
            header.setGravity(16);
            TextView title = new TextView(ctx);
            title.setText("消息气泡");
            title.setTextSize(14f);
            title.setTextColor(COLOR_TITLE);
            header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
            TextView close = new TextView(ctx);
            close.setText("关闭");
            close.setTextSize(12.5f);
            close.setTextColor(COLOR_ACCENT);
            close.setGravity(17);
            close.setMinHeight(dp(ctx, 30));
            close.setPadding(dp(ctx, 9), dp(ctx, 2), dp(ctx, 9), dp(ctx, 2));
            close.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try { dialog.dismiss(); } catch (Throwable ignored) {}
                }
            });
            header.addView(close);
            outer.addView(header);

            /* ---- 内容（滚动） ---- */
            ScrollView sv = new ScrollView(ctx);
            sv.setFillViewport(true);
            final LinearLayout body = new LinearLayout(ctx);
            body.setOrientation(1);
            sv.addView(body, new FrameLayout.LayoutParams(-1, -2));
            outer.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

            final Runnable[] reloadRef = new Runnable[1];
            reloadRef[0] = new Runnable() {
                @Override
                public void run() {
                    body.removeAllViews();
                    renderBody(ctx, body, reloadRef[0]);
                }
            };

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

            /* 首次渲染（异步扫描素材目录） */
            reloadRef[0].run();
        } catch (Throwable t) {
            Log.w("气泡商店打开失败 " + t);
        }
    }

    private static void renderBody(final Context ctx, final LinearLayout body,
                                   final Runnable reload) {
        /* --- 1. 当前使用 --- */
        String activeId = BubbleTheme.getActiveId(ctx);
        TextView activeTv = new TextView(ctx);
        if (activeId.isEmpty()) {
            activeTv.setText("当前使用：QQ 默认气泡");
            activeTv.setTextSize(11.5f);
            activeTv.setTextColor(COLOR_HINT);
        } else {
            BubbleTheme.Info info = BubbleTheme.readInfo(ctx, activeId);
            activeTv.setText("当前使用：" + (info == null ? activeId : info.name));
            activeTv.setTextSize(11.5f);
            activeTv.setTextColor(COLOR_OK);
        }
        activeTv.setPadding(0, dp(ctx, 4), 0, dp(ctx, 6));
        body.addView(activeTv);

        if (!activeId.isEmpty()) {
            body.addView(actionBtn(ctx, "恢复默认气泡", COLOR_WARN, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    BubbleTheme.resetToDefault(ctx);
                    toast(ctx, "已恢复默认气泡");
                    reload.run();
                }
            }), rowLp(ctx));
        }

        /*
         * --- 气泡商店（在线，24834 个主题包） ---
         *
         * 放在「导入本地 zip」之前，因为在线浏览是主路径，
         * 本地导入是补充手段（自备素材/离线场景）。
         * 店铺页面复用同一套版面规格（16sp 标题 / 12sp 副标题 / 20×16dp）。
         */
        body.addView(actionBtn(ctx, "气泡商店（在线）", COLOR_ACCENT, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                BubbleShopPage.show(ctx, reload);
            }
        }), rowLp(ctx));

        /* --- 导入按钮：调系统文件选择器选 .zip --- */
        body.addView(actionBtn(ctx, "导入本地 .zip 主题包", COLOR_OK, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                launchZipPicker(ctx, reload);
            }
        }), rowLp(ctx));

        /* --- 本机素材扫描（bubble 根目录里的 zip / 目录）--- */
        TextView scanTitle = section(ctx, "本机素材");
        body.addView(scanTitle);

        final LinearLayout scanBox = new LinearLayout(ctx);
        scanBox.setOrientation(1);
        body.addView(scanBox);

        TextView scanTip = new TextView(ctx);
        scanTip.setText("扫描 " + BUBBLE_ROOT + " …");
        scanTip.setTextSize(11f);
        scanTip.setTextColor(COLOR_HINT);
        scanTip.setPadding(0, dp(ctx, 4), 0, 0);
        scanBox.addView(scanTip);

        new Thread(new Runnable() {
            @Override
            public void run() {
                final List<ScanItem> found = scanLocal();
                new android.os.Handler(android.os.Looper.getMainLooper())
                        .post(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    scanBox.removeAllViews();
                                    if (found.isEmpty()) {
                                        TextView t = new TextView(ctx);
                                        t.setText("未找到气泡素材。\n\n"
                                                + "把 .zip 主题包或已解包的主题目录放到：\n"
                                                + BUBBLE_ROOT + "\n\n"
                                                + "目录需包含 aio_user_bg_nor.9.png"
                                                + "（根目录或 static/ 子目录均可）");
                                        t.setTextSize(10.5f);
                                        t.setTextColor(COLOR_HINT);
                                        t.setPadding(0, dp(ctx, 4), 0, 0);
                                        scanBox.addView(t);
                                    } else {
                                        scanTip.setText("找到 " + found.size() + " 个气泡素材");
                                        for (final ScanItem it : found) {
                                            scanBox.addView(scanRow(ctx, it, reload));
                                        }
                                    }
                                } catch (Throwable ignored) {
                                }
                            }
                        });
            }
        }, "bubble-scan").start();

        /* --- 3. 已安装列表 --- */
        body.addView(section(ctx, "已安装主题"));
        List<BubbleTheme.Info> installed = BubbleTheme.listInstalled(ctx);
        if (installed.isEmpty()) {
            TextView t = new TextView(ctx);
            t.setText("暂无已安装主题");
            t.setTextSize(11f);
            t.setTextColor(COLOR_HINT);
            t.setPadding(0, dp(ctx, 4), 0, 0);
            body.addView(t);
        } else {
            for (final BubbleTheme.Info info : installed) {
                body.addView(installedRow(ctx, info, reload));
            }
        }
    }

    /** 本次文件选择的 requestCode（与 MediaPickerHook 其他请求不冲突） */
    private static final int REQ_ZIP_PICK = 24401;
    /**
     * 当前 reload（文件选择回传后刷新用）。
     *
     * WeakReference：reload 闭包捕获了 Dialog 的视图树，
     * 静态强引用会让已关闭的 Dialog 泄漏 10 分钟。
     */
    private static volatile java.lang.ref.WeakReference<Runnable> sReloadAfterPick = null;
    /** 选择器发起时间（超过 10 分钟视为过期） */
    private static volatile long sPickAt = 0L;

    private static Runnable peekReload() {
        java.lang.ref.WeakReference<Runnable> r = sReloadAfterPick;
        return r == null ? null : r.get();
    }

    /**
     * 调起系统文件选择器选 .zip 主题包。
     *
     * 通过 MediaPickerHook 的通用回调机制接收结果
     * （内部 hook 了宿主 Fragment/Activity 的 onActivityResult）。
     */
    static void launchZipPicker(final Context ctx, final Runnable reload) {
        try {
            android.app.Activity act = com.tencent.qqlitepro.hook.ChatCardInjector
                    .anyActivityPublic();
            if (act == null) {
                toast(ctx, "未获取宿主 Activity，无法调起选择器");
                return;
            }
            android.content.Intent intent =
                    new android.content.Intent("android.intent.action.GET_CONTENT");
            intent.setType("application/zip");
            intent.addCategory("android.intent.category.OPENABLE");
            /* 某些 ROM 不认 application/zip，加个后备 */
            intent.putExtra("android.intent.extra.MIME_TYPES",
                    new String[]{"application/zip", "application/octet-stream"});
            sReloadAfterPick = new java.lang.ref.WeakReference<Runnable>(reload);
            sPickAt = java.lang.System.currentTimeMillis();
            com.tencent.qqlitepro.hook.MediaPickerHook.registerResultCallback(
                    REQ_ZIP_PICK, new com.tencent.qqlitepro.hook.MediaPickerHook.ResultCallback() {
                        @Override
                        public void onResult(android.net.Uri uri) {
                            handlePickedZip(ctx, uri, peekReload());
                        }
                    });
            act.startActivityForResult(
                    android.content.Intent.createChooser(intent, "选择气泡主题包(.zip)"),
                    REQ_ZIP_PICK);
            toast(ctx, "请在文件选择器中选一个 .zip 文件");
        } catch (Throwable t) {
            Log.w("调起 zip 选择器失败 " + t);
            toast(ctx, "调起选择器失败：" + t);
        }
    }

    /** 处理用户选中的 zip 文件 */
    private static void handlePickedZip(final Context ctx, final android.net.Uri uri,
                                        final Runnable reload) {
        if (uri == null) {
            toast(ctx, "未选择文件");
            return;
        }
        /* 过期保护 */
        if (java.lang.System.currentTimeMillis() - sPickAt > 600000L) {
            toast(ctx, "选择结果已过期，请重新导入");
            return;
        }
        toast(ctx, "正在导入主题包…");
        new Thread(new Runnable() {
            @Override
            public void run() {
                String name = uriDisplayName(ctx, uri);
                if (name == null || name.isEmpty()) {
                    name = "bubble_" + java.lang.System.currentTimeMillis() + ".zip";
                }
                if (!name.toLowerCase(java.util.Locale.US).endsWith(".zip")) {
                    name = name + ".zip";
                }
                /* 先把 zip 复制到 bubble 根目录（保留原始文件，方便管理） */
                File dst = new File(BUBBLE_ROOT, name);
                try {
                    java.io.InputStream is;
                    if ("file".equals(uri.getScheme())) {
                        is = new java.io.FileInputStream(new java.io.File(uri.getPath()));
                    } else {
                        is = ctx.getContentResolver().openInputStream(uri);
                    }
                    if (is == null) {
                        throw new RuntimeException("无法读取所选文件");
                    }
                    BubbleTheme.copyToFile(is, dst);
                } catch (Throwable t) {
                    Log.w("复制 zip 失败 " + t);
                    toast(ctx, "导入失败：" + t);
                    return;
                }
                /* 生成主题 ID（文件名去后缀） */
                String themeId = sanitizeId(
                        name.substring(0, name.length() - 4));
                /* 解压安装 */
                String err = BubbleTheme.installZip(ctx, themeId, dst);
                if (err == null) {
                    BubbleTheme.setActive(ctx, themeId);
                    toast(ctx, "已导入并使用「" + themeId + "」");
                } else {
                    toast(ctx, "导入失败：" + err);
                }
                if (reload != null) {
                    new android.os.Handler(android.os.Looper.getMainLooper())
                            .post(reload);
                }
            }
        }, "bubble-zip-import").start();
    }

    /** 从 Uri 取文件显示名 */
    private static String uriDisplayName(Context ctx, android.net.Uri uri) {
        try {
            if ("file".equals(uri.getScheme())) {
                String p = uri.getPath();
                if (p != null) {
                    return p.substring(p.lastIndexOf('/') + 1);
                }
            }
            android.database.Cursor c = ctx.getContentResolver().query(uri, null, null, null, null);
            if (c == null) return null;
            try {
                int idx = c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME);
                if (idx >= 0 && c.moveToFirst()) {
                    return c.getString(idx);
                }
            } finally {
                c.close();
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** 一个可导入的气泡素材项 */
    public static final class ScanItem {
        /** 展示名（目录名或 zip 文件名去掉后缀） */
        public final String name;
        /** 源（目录或 zip 文件） */
        public final File source;
        /** true = zip 压缩包，false = 已解包目录 */
        public final boolean isZip;
        /** 素材主图所在的实际目录（zip 时为 null） */
        public final File bgDir;
        /** 缩略图（可能为 null） */
        public final File thumb;
        /** true = QQ气泡素材全集包（含 index.csv，可批量导入） */
        public boolean masterPack;
        /** zip 内缩略图条目名（zip 时可用） */
        public String zipThumb;

        ScanItem(String name, File source, boolean isZip, File bgDir, File thumb) {
            this.name = name;
            this.source = source;
            this.isZip = isZip;
            this.bgDir = bgDir;
            this.thumb = thumb;
        }
    }

    /**
     * 在 zip 里找缩略图条目。
     * 优先级：chat_bubble_thumbnail > preview > 主背景图。
     */
    private static String findZipThumb(File zip) {
        java.util.zip.ZipFile zf = null;
        try {
            zf = new java.util.zip.ZipFile(zip);
            java.util.Enumeration<? extends java.util.zip.ZipEntry> en = zf.entries();
            String bg = null;
            while (en.hasMoreElements()) {
                java.util.zip.ZipEntry e = en.nextElement();
                if (e.isDirectory()) continue;
                String n = e.getName();
                if (n == null) continue;
                String lower = n.toLowerCase(java.util.Locale.US);
                String base = lower.substring(lower.lastIndexOf('/') + 1);
                if (base.startsWith("chat_bubble_thumbnail")) {
                    return n;
                }
                if (base.startsWith("preview")) {
                    return n;
                }
                if (bg == null && (base.startsWith("aio_user_bg")
                        || base.equals("bg") || base.equals("guest"))) {
                    bg = n;
                }
            }
            return bg;
        } catch (Throwable t) {
            return null;
        } finally {
            try { if (zf != null) zf.close(); } catch (Throwable ignored) {}
        }
    }

    /** 直接从 zip 条目解码 Bitmap（不落盘） */
    static Bitmap decodeZipBitmap(File zip, String entryName) {
        java.util.zip.ZipFile zf = null;
        java.io.InputStream is = null;
        try {
            zf = new java.util.zip.ZipFile(zip);
            java.util.zip.ZipEntry e = zf.getEntry(entryName);
            if (e == null) return null;
            is = zf.getInputStream(e);
            byte[] data = readStreamBytes(is, 4 * 1024 * 1024);
            if (data == null || data.length == 0) return null;
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(data, 0, data.length, o);
            int scale = 1;
            int max = Math.max(o.outWidth, o.outHeight);
            while (max / scale > 120) scale *= 2;
            o.inJustDecodeBounds = false;
            o.inSampleSize = scale;
            return BitmapFactory.decodeByteArray(data, 0, data.length, o);
        } catch (Throwable t) {
            return null;
        } finally {
            try { if (is != null) is.close(); } catch (Throwable ignored) {}
            try { if (zf != null) zf.close(); } catch (Throwable ignored) {}
        }
    }

    private static byte[] readStreamBytes(java.io.InputStream is, int max) {
        try {
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) > 0) {
                bos.write(buf, 0, n);
                if (bos.size() > max) break;
            }
            return bos.toByteArray();
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * 扫描 /sdcard/QQMax增强/bubble，识别所有可导入的气泡素材。
     *
     * 识别规则（按优先级）：
     *   1) *.zip 文件                          → 主题包（点击时解压安装）
     *   2) 子目录里有 aio_user_bg_nor.9.png     → 已解包主题
     *      （兼容根目录 / static/ 两种位置）
     *   3) 子目录下还有子目录，且子目录是主题    → 素材包目录，逐个列出
     */
    static List<ScanItem> scanLocal() {
        ArrayList<ScanItem> out = new ArrayList<ScanItem>();
        File root = new File(BUBBLE_ROOT);
        if (!root.isDirectory()) {
            return out;
        }
        File[] kids = root.listFiles();
        if (kids == null) return out;
        java.util.Arrays.sort(kids, new java.util.Comparator<File>() {
            @Override
            public int compare(File a, File b) {
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });
        for (File f : kids) {
            if (f == null) continue;
            if (f.isFile() && f.getName().toLowerCase(java.util.Locale.US).endsWith(".zip")) {
                /* zip 主题包 */
                String name = f.getName();
                name = name.substring(0, name.length() - 4);
                boolean master = BubbleTheme.looksLikeMasterPack(f);
                ScanItem it = new ScanItem(name, f, true, null, null);
                it.masterPack = master;
                it.zipThumb = findZipThumb(f);
                out.add(it);
                continue;
            }
            if (!f.isDirectory()) continue;
            /* 目录本身就是一个主题？ */
            File bgDir = findBgDir(f);
            if (bgDir != null) {
                out.add(new ScanItem(f.getName(), f, false, bgDir, findThumb(bgDir, f)));
                continue;
            }
            /* 不是主题，可能是"素材包"（内含多个主题子目录）→ 递归一层 */
            File[] sub = f.listFiles();
            if (sub == null) continue;
            for (File s : sub) {
                if (s == null || !s.isDirectory()) continue;
                File sBg = findBgDir(s);
                if (sBg != null) {
                    out.add(new ScanItem(s.getName(), s, false, sBg, findThumb(sBg, s)));
                }
            }
        }
        return out;
    }

    /** 在目录里找 aio_user_bg_nor.9.png（根目录 / static/），找到返回所在目录 */
    private static File findBgDir(File dir) {
        if (new File(dir, BubbleTheme.F_BG).isFile()) {
            return dir;
        }
        File st = new File(dir, "static");
        if (st.isDirectory() && new File(st, BubbleTheme.F_BG).isFile()) {
            return st;
        }
        /* 兼容 ".png.png" 双后缀 */
        if (new File(dir, BubbleTheme.F_BG + ".png").isFile()) {
            return dir;
        }
        if (st.isDirectory() && new File(st, BubbleTheme.F_BG + ".png").isFile()) {
            return st;
        }
        return null;
    }

    /** 找缩略图（缩略图 / 预览图 / 主背景图，依次回退） */
    private static File findThumb(File bgDir, File themeRoot) {
        File[] candidates = new File[]{
                new File(bgDir, BubbleTheme.F_THUMB),
                new File(themeRoot, BubbleTheme.F_THUMB),
                new File(bgDir, BubbleTheme.F_PREVIEW),
                new File(themeRoot, BubbleTheme.F_PREVIEW),
                new File(bgDir, BubbleTheme.F_BG),
        };
        for (File f : candidates) {
            if (f.isFile() && f.length() > 0) {
                return f;
            }
        }
        return null;
    }

    /** 可导入素材行（zip / 目录，含缩略图 + 名称 + 导入按钮） */
    private static View scanRow(final Context ctx, final ScanItem it, final Runnable reload) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(0);
        row.setGravity(16);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_CARD);
        bg.setCornerRadius(dp(ctx, 9));
        row.setBackground(bg);
        int p = dp(ctx, 8);
        row.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(ctx, 5);
        row.setLayoutParams(lp);

        /* 缩略图：目录读文件；zip 直接从压缩包里解码（不落盘） */
        ImageView iv = new ImageView(ctx);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        Bitmap bm = null;
        if (it.thumb != null) {
            bm = decodeScaled(it.thumb.getAbsolutePath(), 120);
        } else if (it.isZip && it.zipThumb != null) {
            bm = decodeZipBitmap(it.source, it.zipThumb);
        }
        if (bm != null) {
            iv.setImageBitmap(bm);
        } else {
            /* 没缩略图：放一个占位色块 */
            GradientDrawable ph = new GradientDrawable();
            ph.setColor(0xFF2A2D33);
            ph.setCornerRadius(dp(ctx, 6));
            iv.setBackground(ph);
        }
        row.addView(iv, new LinearLayout.LayoutParams(dp(ctx, 40), dp(ctx, 40)));

        LinearLayout mid = new LinearLayout(ctx);
        mid.setOrientation(1);
        row.addView(mid, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView name = new TextView(ctx);
        name.setText(it.name);
        name.setTextSize(12.5f);
        name.setTextColor(COLOR_TITLE);
        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        mid.addView(name);
        TextView sub = new TextView(ctx);
        sub.setText(it.isZip ? "ZIP 主题包" : "已解包目录");
        sub.setTextSize(9.5f);
        sub.setTextColor(COLOR_HINT);
        sub.setSingleLine(true);
        mid.addView(sub);

        if (it.masterPack) {
            /* 素材全集包：批量导入（提取 index.csv 里全部主题） */
            TextView sub2 = new TextView(ctx);
            sub2.setText("素材全集包 · 全部导入约需数分钟");
            sub2.setTextSize(9f);
            sub2.setTextColor(COLOR_WARN);
            mid.addView(sub2);
            row.addView(smallBtn(ctx, "全部导入", COLOR_OK, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    batchImport(ctx, it, reload);
                }
            }));
            row.addView(smallBtn(ctx, "导入主题包", COLOR_ACCENT, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    installSingleZip(ctx, it, reload);
                }
            }));
            return row;
        }
        row.addView(smallBtn(ctx, "导入", COLOR_ACCENT, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                installSingleZip(ctx, it, reload);
            }
        }));
        return row;
    }

    /** 普通单个 zip 导入 */
    static void installSingleZip(Context ctx, ScanItem it, Runnable reload) {
        String themeId = sanitizeId(it.name);
        String err = BubbleTheme.installZip(ctx, themeId, it.source);
        if (err == null) {
            BubbleTheme.setActive(ctx, themeId);
            toast(ctx, "已导入并使用「" + it.name + "」");
        } else {
            toast(ctx, "导入失败：" + err);
        }
        if (reload != null) reload.run();
    }

    /** 素材全集包批量导入（后台线程 + 进度 toast） */
    static void batchImport(final Context ctx, final ScanItem it,
                            final Runnable reload) {
        toast(ctx, "开始批量导入，请留意进度提示…");
        new Thread(new Runnable() {
            @Override
            public void run() {
                File outDir = new File(BUBBLE_ROOT, "_installed_themes");
                int n = BubbleTheme.importFromMasterPack(ctx, it.source, outDir,
                        new BubbleTheme.BatchProgress() {
                            private long last = 0;
                            @Override
                            public void onProgress(String msg) {
                                long now = android.os.SystemClock.uptimeMillis();
                                /* 每 800ms 提示一次，避免 toast 排队 */
                                if (now - last > 800) {
                                    last = now;
                                    toast(ctx, msg);
                                }
                            }
                        });
                final int count = n;
                new android.os.Handler(android.os.Looper.getMainLooper())
                        .post(new Runnable() {
                            @Override
                            public void run() {
                                if (count > 0) {
                                    toast(ctx, "批量导入完成，共 " + count + " 个主题");
                                    /* 自动选第一个主题（可再手动切换） */
                                    List<BubbleTheme.Info> list = BubbleTheme.listInstalled(ctx);
                                    if (!list.isEmpty()) {
                                        BubbleTheme.setActive(ctx, list.get(0).id);
                                    }
                                } else {
                                    toast(ctx, "未导入任何主题（素材包格式不符？）");
                                }
                                if (reload != null) reload.run();
                            }
                        });
            }
        }, "bubble-batch").start();
    }

    /**
     * 把任意名字转成安全的主题 ID（同时用作目录名）。
     *
     * 修复：原实现把「非 ASCII 字母数字」一律替换成 '_'，
     * 导致中文主题名全部塌缩成下划线 ——
     *   「泡泡鱼」-> "___"、「测试主题B」-> "____B"
     * 后果有两个：
     *   1) 已安装列表里 ID 显示成一串 ______，无法分辨；
     *   2) **字数相同的中文主题会互相覆盖**（都映射到同一个目录）。
     *
     * 现在只过滤真正会破坏文件系统的字符
     * （/ \ : * ? " < > | 以及控制字符），中文/日文/emoji 一律保留。
     * Android 的 ext4/f2fs 与 Java File 都按 UTF-8 处理，可安全使用。
     */
    private static String sanitizeId(String s) {
        if (s == null || s.isEmpty()) {
            return "theme_" + System.currentTimeMillis();
        }
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean illegal = c == '/' || c == '\\' || c == ':' || c == '*'
                    || c == '?' || c == '"' || c == '<' || c == '>'
                    || c == '|' || c < 0x20 || c == 0x7f;
            sb.append(illegal ? '_' : c);
        }
        String out = sb.toString().trim();
        /* 全是点的名字在部分文件系统上无意义，兜底 */
        if (out.isEmpty() || out.matches("\\.+")) {
            return "theme_" + System.currentTimeMillis();
        }
        /* 目录名过长时截断（大多数文件系统上限 255 字节，中文 3 字节/字） */
        if (out.length() > 60) {
            out = out.substring(0, 60);
        }
        return out;
    }

    /** 已安装主题行（使用 / 删除） */
    private static View installedRow(final Context ctx, final BubbleTheme.Info info,
                                     final Runnable reload) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(0);
        row.setGravity(16);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_CARD);
        bg.setCornerRadius(dp(ctx, 9));
        row.setBackground(bg);
        int p = dp(ctx, 8);
        row.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(ctx, 5);
        row.setLayoutParams(lp);

        File thumb = new File(info.dir, BubbleTheme.F_THUMB);
        if (!thumb.isFile()) thumb = new File(info.dir, BubbleTheme.F_BG);
        Bitmap bm = decodeScaled(thumb.getAbsolutePath(), 120);
        ImageView iv = new ImageView(ctx);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        if (bm != null) iv.setImageBitmap(bm);
        row.addView(iv, new LinearLayout.LayoutParams(dp(ctx, 40), dp(ctx, 40)));

        LinearLayout mid = new LinearLayout(ctx);
        mid.setOrientation(1);
        /*
         * weight=1 会抢占剩余空间，但 LinearLayout 在总宽不足时
         * 仍可能把「删除」按钮压扁。
         * 这里给 mid 设 minWidth=0（允许压到很小），
         * 让按钮优先拿到它们需要的宽度。
         */
        LinearLayout.LayoutParams midLp =
                new LinearLayout.LayoutParams(0, -2, 1f);
        mid.setMinimumWidth(0);
        mid.setLayoutParams(midLp);
        row.addView(mid, midLp);
        TextView name = new TextView(ctx);
        name.setText(info.name);
        name.setTextSize(12.5f);
        name.setTextColor(COLOR_TITLE);
        name.setSingleLine(true);
        mid.addView(name);
        TextView sub = new TextView(ctx);
        boolean active = info.id.equals(BubbleTheme.getActiveId(ctx));
        sub.setText(active ? "使用中" : info.id);
        sub.setTextSize(9.5f);
        sub.setTextColor(active ? COLOR_OK : COLOR_HINT);
        mid.addView(sub);

        if (!active) {
            row.addView(smallBtn(ctx, "使用", COLOR_ACCENT, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    BubbleTheme.setActive(ctx, info.id);
                    toast(ctx, "已切换到「" + info.name + "」");
                    reload.run();
                }
            }));
            row.addView(smallBtn(ctx, "删除", COLOR_WARN, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    BubbleTheme.uninstall(ctx, info.id);
                    toast(ctx, "已删除");
                    reload.run();
                }
            }));
        }
        return row;
    }

    /* ---------- 小控件 ---------- */

    private static View actionBtn(Context ctx, String text, int color, View.OnClickListener l) {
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
        return btn;
    }

    private static View smallBtn(Context ctx, String text, int color, View.OnClickListener l) {
        TextView btn = new TextView(ctx);
        btn.setText(text);
        btn.setTextSize(10.5f);
        btn.setTextColor(-1);
        btn.setGravity(17);
        btn.setSingleLine(true);
        btn.setIncludeFontPadding(false);
        /*
         * 修复「删除按钮文字溢出只显示一个字」：
         * 旧实现 LayoutParams 高度固定 30dp + minWidth 44dp，
         * "删除"两个 10.5sp 汉字（约 28px 文本 + 24px padding）
         * 在 2.6 密度下需要 ~62px 宽，44px 装不下就裁成一字。
         * 改为：高度 WRAP_CONTENT + 按文本自动宽度，仅保证触控高度。
         */
        int h = dp(ctx, 32);
        int padH = dp(ctx, 8);
        btn.setPadding(padH, 0, padH, 0);
        /*
         * 最小宽度必须按"最长的按钮文案"算，否则会被裁字。
         * 「删除」= 2 个 10.5sp 汉字 ≈ 2 × 11dp = 22dp
         * padding 左右各 8dp = 16dp
         * 合计 ≈ 38dp，但字符实际渲染宽度受字体影响，
         * 留足余量取 56dp；同时 WRAP_CONTENT 允许更长文案自然撑开。
         */
        btn.setMinWidth(dp(ctx, 56));
        /* 允许横向滚动（极端窄屏兜底），避免静默裁字 */
        btn.setHorizontallyScrolling(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(ctx, 6));
        btn.setBackground(bg);
        btn.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT, h);
        lp.leftMargin = dp(ctx, 5);
        btn.setLayoutParams(lp);
        return btn;
    }

    private static TextView section(Context ctx, String s) {
        TextView t = new TextView(ctx);
        t.setText(s);
        t.setTextSize(12f);
        t.setTextColor(COLOR_ACCENT);
        t.setPadding(0, dp(ctx, 10), 0, dp(ctx, 4));
        return t;
    }

    private static LinearLayout.LayoutParams rowLp(Context ctx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(ctx, 6);
        return lp;
    }

    static Bitmap decodeScaled(String path, int maxSide) {
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, o);
            int scale = 1;
            int max = Math.max(o.outWidth, o.outHeight);
            while (max / scale > maxSide) scale *= 2;
            o.inJustDecodeBounds = false;
            o.inSampleSize = scale;
            return BitmapFactory.decodeFile(path, o);
        } catch (Throwable t) {
            return null;
        }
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
