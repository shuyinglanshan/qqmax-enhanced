package com.tencent.qqlitepro.util;

import android.os.Handler;
import android.os.Looper;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;

/**
 * 通知附件下载器。
 *
 * - 默认保存路径：/sdcard/QQMax增强/files
 * - 已下载检测：按「文件名 + 大小」匹配，同名同大小直接复用
 * - 进度回调（每 200ms 更新一次 UI）
 * - 支持取消
 */
public final class FileDownloader {

    public static final String DEFAULT_DIR = "/sdcard/QQMax增强/files";

    public interface Callback {
        void onStart(String savePath);
        /** progress 0-100 */
        void onProgress(int progress, long downloadedBytes, long totalBytes);
        void onSuccess(String savePath, boolean reused);
        void onError(String error);
    }

    private volatile boolean cancelled = false;
    private HttpURLConnection conn;

    /** 已下载检测：目标文件存在且大小 > 0（大小一致时更严格匹配） */
    public static File findExisting(String fileName, long expectedSize) {
        try {
            File dir = new File(DEFAULT_DIR);
            if (!dir.exists() || !dir.isDirectory()) {
                return null;
            }
            File[] files = dir.listFiles();
            if (files == null) {
                return null;
            }
            for (File f : files) {
                if (f == null || !f.isFile()) {
                    continue;
                }
                if (!f.getName().equals(fileName)) {
                    continue;
                }
                if (expectedSize <= 0 || f.length() == expectedSize) {
                    return f;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** 下载（后台线程调用） */
    public void download(String url, String fileName, long expectedSize,
                         Callback cb) {
        Handler main = new Handler(Looper.getMainLooper());
        try {
            if (url == null || url.trim().isEmpty()) {
                if (cb != null) cb.onError("下载地址为空");
                return;
            }
            if (fileName == null || fileName.trim().isEmpty()) {
                /* 从 URL 提取文件名 */
                String u = url.trim();
                int q = u.indexOf('?');
                if (q > 0) u = u.substring(0, q);
                int slash = u.lastIndexOf('/');
                fileName = slash >= 0 ? u.substring(slash + 1) : u;
                if (fileName.isEmpty()) {
                    fileName = "download_" + System.currentTimeMillis();
                }
            }
            final String fName = fileName;

            File dir = new File(DEFAULT_DIR);
            if (!dir.exists() && !dir.mkdirs()) {
                if (cb != null) cb.onError("无法创建目录 " + DEFAULT_DIR);
                return;
            }
            File target = new File(dir, fName);

            /* 已下载检测 */
            File existing = findExisting(fName, expectedSize);
            if (existing != null && existing.length() > 0) {
                final String path = existing.getAbsolutePath();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        if (cb != null) cb.onSuccess(path, true);
                    }
                });
                return;
            }

            /* 开始下载 */
            final String savePath = target.getAbsolutePath();
            main.post(new Runnable() {
                @Override
                public void run() {
                    if (cb != null) cb.onStart(savePath);
                }
            });

            URL u = new URL(url);
            conn = (HttpURLConnection) u.openConnection();
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);
            conn.setRequestMethod("GET");
            conn.setInstanceFollowRedirects(true);
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                if (cb != null) cb.onError("HTTP " + code);
                return;
            }
            long total = conn.getContentLength();
            if (expectedSize > 0 && total <= 0) {
                total = expectedSize;
            }

            InputStream is = conn.getInputStream();
            FileOutputStream fos = new FileOutputStream(target);
            byte[] buf = new byte[16384];
            long downloaded = 0L;
            long lastUi = 0L;
            int n;
            while ((n = is.read(buf)) > 0) {
                if (cancelled) {
                    fos.close();
                    is.close();
                    target.delete();
                    if (cb != null) cb.onError("已取消");
                    return;
                }
                fos.write(buf, 0, n);
                downloaded += n;
                long now = System.currentTimeMillis();
                if (now - lastUi > 200L) {
                    lastUi = now;
                    final int pct = total > 0 ? (int) (downloaded * 100L / total) : 0;
                    final long dl = downloaded;
                    final long tt = total;
                    main.post(new Runnable() {
                        @Override
                        public void run() {
                            if (cb != null) cb.onProgress(pct, dl, tt);
                        }
                    });
                }
            }
            fos.flush();
            fos.close();
            is.close();

            final long dl = downloaded;
            final long tt = total;
            main.post(new Runnable() {
                @Override
                public void run() {
                    if (cb == null) return;
                    if (tt > 0 && dl != tt) {
                        cb.onError("下载不完整：" + dl + "/" + tt);
                    } else {
                        cb.onProgress(100, dl, tt);
                        cb.onSuccess(savePath, false);
                    }
                }
            });
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("下载: 失败 " + t);
            Handler h = new Handler(Looper.getMainLooper());
            final String err = String.valueOf(t);
            h.post(new Runnable() {
                @Override
                public void run() {
                    if (cb != null) cb.onError(err);
                }
            });
        } finally {
            if (conn != null) {
                try { conn.disconnect(); } catch (Throwable ignored) {}
            }
        }
    }

    public void cancel() {
        cancelled = true;
        if (conn != null) {
            try { conn.disconnect(); } catch (Throwable ignored) {}
        }
    }

    /** 可读大小 */
    public static String humanSize(long bytes) {
        if (bytes <= 0) return "0 B";
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024L * 1024 * 1024) return String.format("%.2f MB", bytes / 1048576.0);
        return String.format("%.2f GB", bytes / 1073741824.0);
    }
}
