package com.tencent.qqlitepro.util;

import android.content.Context;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 反馈日志打包器。
 *
 * 把三类信息合并成一份可上传的文本：
 *   1. 模块崩溃日志（crash.log 的尾部）
 *   2. 模块运行日志（/sdcard/QQMax增强/logs/qqmax_YYYYMMDD.log 尾部）
 *   3. 系统 logcat（只抓与宿主/模块相关的 tag，避免整份 logcat 过大）
 *
 * 设计：
 *   - 总量硬限 {@link #MAX_TOTAL}（默认 1.5MB，低于服务端 2MB 上限）
 *   - 每段都有独立上限，保证三段都能带上一部分而不是被某一段占满
 *   - 只读尾部：日志动辄几 MB，从头读既慢又浪费流量
 */
public final class LogBundle {

    /** 总上限 1.5MB（服务端 2MB，留余量给 multipart 头） */
    public static final int MAX_TOTAL = 1536 * 1024;
    /** 单段上限 */
    private static final int MAX_CRASH = 256 * 1024;
    private static final int MAX_MODULE = 512 * 1024;
    private static final int MAX_LOGCAT = 512 * 1024;

    private LogBundle() {
    }

    /**
     * 构建反馈日志正文。
     *
     * @param ctx        上下文
     * @param withLogcat 是否附带系统 logcat（用户可关，抓取较慢）
     */
    public static String build(Context ctx, boolean withLogcat) {
        StringBuilder sb = new StringBuilder(MAX_TOTAL);
        String ts = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA)
                .format(new Date());

        sb.append("========== QQMax 反馈日志 ==========\n");
        sb.append("生成时间: ").append(ts).append('\n');
        sb.append("模块版本: ").append(versionName(ctx)).append('\n');
        sb.append("设备: ").append(android.os.Build.MANUFACTURER).append(' ')
                .append(android.os.Build.MODEL).append('\n');
        sb.append("系统: Android ").append(android.os.Build.VERSION.RELEASE)
                .append(" (API ").append(android.os.Build.VERSION.SDK_INT).append(")\n");
        sb.append('\n');

        /* 1. 崩溃日志 */
        sb.append("========== 一、崩溃日志 ==========\n");
        String crash = tailFile(crashFile(), MAX_CRASH);
        if (crash.isEmpty()) {
            sb.append("（无崩溃记录）\n");
        } else {
            sb.append(crash).append('\n');
        }

        /* 2. 模块日志 */
        sb.append("\n========== 二、模块运行日志 ==========\n");
        File mf = moduleLogFile();
        if (mf == null) {
            sb.append("（未找到模块日志文件）\n");
        } else {
            sb.append("文件: ").append(mf.getAbsolutePath()).append('\n');
            String body = tailFile(mf, MAX_MODULE);
            sb.append(body.isEmpty() ? "（空）\n" : body).append('\n');
        }

        /* 3. 系统 logcat */
        if (withLogcat) {
            sb.append("\n========== 三、系统日志（logcat）==========\n");
            String lc = captureLogcat(MAX_LOGCAT);
            sb.append(lc.isEmpty() ? "（读取失败或无相关日志）\n" : lc).append('\n');
        } else {
            sb.append("\n========== 三、系统日志 ==========\n（用户未勾选）\n");
        }

        String out = sb.toString();
        if (out.length() > MAX_TOTAL) {
            out = out.substring(0, MAX_TOTAL);
        }
        return out;
    }

    /* ==================== 内部 ==================== */

    private static String versionName(Context ctx) {
        try {
            return ctx.getPackageManager()
                    .getPackageInfo(ctx.getPackageName(), 0).versionName;
        } catch (Throwable t) {
            return "unknown";
        }
    }

    /** 崩溃日志路径（与 CrashLog 保持一致） */
    private static File crashFile() {
        String[] candidates = {
                "/sdcard/QQMax增强/crash/crash.log",
                "/storage/emulated/0/QQMax增强/crash/crash.log",
        };
        for (String p : candidates) {
            File f = new File(p);
            if (f.isFile() && f.length() > 0) return f;
        }
        try {
            Context c = com.tencent.qqlitepro.util.Ctx.get();
            if (c != null) {
                File f = new File(c.getExternalFilesDir(null), "crash/crash.log");
                if (f.isFile() && f.length() > 0) return f;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** 当天的模块日志文件 */
    private static File moduleLogFile() {
        String day = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        String[] candidates = {
                "/sdcard/QQMax增强/logs/qqmax_" + day + ".log",
                "/storage/emulated/0/QQMax增强/logs/qqmax_" + day + ".log",
        };
        for (String p : candidates) {
            File f = new File(p);
            if (f.isFile() && f.length() > 0) return f;
        }
        /* 退路：按修改时间取最新的 qqmax_*.log */
        try {
            File dir = new File("/sdcard/QQMax增强/logs");
            File[] all = dir.listFiles();
            if (all != null) {
                File best = null;
                for (File f : all) {
                    if (f == null || !f.isFile()) continue;
                    if (!f.getName().startsWith("qqmax_")) continue;
                    if (best == null || f.lastModified() > best.lastModified()) {
                        best = f;
                    }
                }
                return best;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /**
     * 读取文件**尾部**最多 maxBytes 字节。
     *
     * 从末尾往前 seek，避免把几 MB 日志全读进内存。
     */
    private static String tailFile(File f, int maxBytes) {
        if (f == null || !f.isFile()) return "";
        java.io.RandomAccessFile raf = null;
        try {
            raf = new java.io.RandomAccessFile(f, "r");
            long len = raf.length();
            long start = Math.max(0, len - maxBytes);
            raf.seek(start);
            byte[] buf = new byte[(int) (len - start)];
            raf.readFully(buf);
            String s = new String(buf, "UTF-8");
            /* 从中间截断时第一行可能不完整，丢掉 */
            if (start > 0) {
                int nl = s.indexOf('\n');
                if (nl >= 0 && nl + 1 < s.length()) {
                    s = s.substring(nl + 1);
                }
            }
            return s;
        } catch (Throwable t) {
            return "";
        } finally {
            if (raf != null) {
                try { raf.close(); } catch (Throwable ignored) { }
            }
        }
    }

    /**
     * 抓系统 logcat。
     *
     * 只取与我们的进程/模块相关的行：整份 logcat 太大且多为无关噪音。
     * 用 logcat -d 一次性 dump，再按关键字过滤。
     */
    private static String captureLogcat(int maxBytes) {
        Process p = null;
        BufferedReader br = null;
        try {
            p = Runtime.getRuntime().exec(new String[]{
                    "logcat", "-d", "-v", "time", "-t", "3000"
            });
            br = new BufferedReader(new InputStreamReader(p.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = sb.length() < maxBytes ? br.readLine() : null) != null) {
                /* 只保留与宿主/模块相关的行，避免上传无关隐私内容 */
                if (line.contains("qqlite") || line.contains("AntiRecall")
                        || line.contains("QQMax") || line.contains("AndroidRuntime")
                        || line.contains("LSPosed") || line.contains("Xposed")) {
                    sb.append(line).append('\n');
                }
            }
            String s = sb.toString();
            if (s.length() > maxBytes) {
                s = s.substring(s.length() - maxBytes);
            }
            return s;
        } catch (Throwable t) {
            return "";
        } finally {
            if (br != null) {
                try { br.close(); } catch (Throwable ignored) { }
            }
            if (p != null) {
                try { p.destroy(); } catch (Throwable ignored) { }
            }
        }
    }
}
