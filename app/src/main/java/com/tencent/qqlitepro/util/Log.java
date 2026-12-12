package com.tencent.qqlitepro.util;

/* JADX INFO: loaded from: classes.dex */
public final class Log {
    private static final java.lang.String FALLBACK_PKG = "com.tencent.qqlite";
    private static final java.lang.String FILE_NAME = "anti_recall.log";
    private static final long MAX_FILE_BYTES = 8388608;
    private static final java.lang.String TAG = "[AntiRecall]";
    private static java.io.File sFile;
    private static java.io.OutputStream sFileOut;
    private static long sNextOpenRetryAt;
    private static long sWritten;
    private static volatile java.lang.reflect.Method sXposedLog;
    private static volatile long sXposedLogRetryAt;
    private static final java.lang.Object FILE_LOCK = new java.lang.Object();
    private static final java.lang.ThreadLocal<java.text.SimpleDateFormat> TS = new com.tencent.qqlitepro.util.Log.AnonymousClass1();

    /* JADX INFO: renamed from: com.tencent.qqlitepro.util.Log$1, reason: invalid class name */
    static class AnonymousClass1 extends java.lang.ThreadLocal<java.text.SimpleDateFormat> {
        AnonymousClass1() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // java.lang.ThreadLocal
        public java.text.SimpleDateFormat initialValue() {
            return new java.text.SimpleDateFormat("HH:mm:ss.SSS", java.util.Locale.getDefault());
        }
    }

    private Log() {
    }

    private static java.lang.String tag() {
        java.lang.String str = "";
        try {
            str = java.lang.System.getProperty("antirecall.tag", "") + " ";
        } catch (java.lang.Throwable unused) {
        }
        return str + TAG;
    }

    public static void v(java.lang.String str) {
        xlog("  V " + str);
    }

    public static void i(java.lang.String str) {
        xlog("  I " + str);
    }

    public static void w(java.lang.String str) {
        xlog("  W " + str);
        recordSuspicious(str);
    }

    public static void e(java.lang.String str) {
        xlog("  E " + str);
        recordSuspicious(str);
    }

    public static void e(java.lang.String str, java.lang.Throwable th) {
        xlog("  E " + str + "  cause=" + th);
        recordThrowable(str, th);
    }

    /**
     * 把「带异常信息」的 warn/error 同步一份进 crash.log。
     *
     * 背景（用户反馈"crash.log 只有启动日志"）：
     *   模块内部大量异常都是被 catch 住后只调 Log.w("xxx 失败 " + t)，
     *   这些只写进 qqmax_YYYYMMDD.log，crash.log 里一条都没有。
     *   而反馈上报 / 用户排查主要看 crash.log，于是看起来"崩溃日志不工作"。
     *
     * 这里做两件事：
     *   1) 从文本里判断是否像异常（含 Exception/Error/失败 等关键字）
     *   2) 命中就交给 CrashLog.record 写一条带调用位置的记录（内部有时间窗去重）
     *
     * 刻意排除高频噪音（"未找到 / 不可用 / 跳过"这类）以免刷屏。
     */
    private static void recordSuspicious(java.lang.String str) {
        try {
            if (str == null || str.isEmpty()) {
                return;
            }
            /* 只处理疑似异常，避免把普通日志全塞进 crash.log */
            if (!looksLikeFailure(str)) {
                return;
            }
            com.tencent.qqlitepro.util.CrashLog.recordText(
                    "W/" + prefixOf(str), str);
        } catch (java.lang.Throwable ignored) {
        }
    }

    private static void recordThrowable(java.lang.String str, java.lang.Throwable th) {
        try {
            if (th == null) {
                /* 没有堆栈也给一条文本记录，别丢 */
                com.tencent.qqlitepro.util.CrashLog.recordText(
                        "E/" + prefixOf(str), str);
                return;
            }
            com.tencent.qqlitepro.util.CrashLog.record(
                    "E/" + prefixOf(str) + " | " + str, th);
        } catch (java.lang.Throwable ignored) {
        }
    }

    /** 判断日志文本是否像一次失败/异常 */
    private static boolean looksLikeFailure(java.lang.String s) {
        try {
            if (s.contains("Exception") || s.contains("Error")
                    || s.contains("失败") || s.contains("异常")
                    || s.contains("崩溃") || s.contains("VerifyError")) {
                /* 这些是"预期内的能力缺失"，不必进 crash.log */
                if (s.contains("未找到") || s.contains("不可用")
                        || s.contains("跳过") || s.contains("已关闭")
                        || s.contains("已停用") || s.contains("不支持")
                        || s.contains("未就绪") || s.contains("未安装")) {
                    return false;
                }
                return true;
            }
        } catch (java.lang.Throwable ignored) {
        }
        return false;
    }

    /** 取日志前缀做场景名（最长 40 字符，去掉冒号后的细节） */
    private static java.lang.String prefixOf(java.lang.String s) {
        try {
            if (s == null) {
                return "?";
            }
            int i = s.indexOf(':');
            java.lang.String head = i > 0 ? s.substring(0, i) : s;
            if (head.length() > 40) {
                head = head.substring(0, 40);
            }
            return head.trim();
        } catch (java.lang.Throwable ignored) {
            return "?";
        }
    }

    public static void dumpMethod(java.lang.Object obj, java.lang.String str) {
        if (obj == null) {
            xlog("  DUMP " + str + " -> null");
            return;
        }
        try {
            java.lang.reflect.Method[] declaredMethods = obj.getClass().getDeclaredMethods();
            java.lang.StringBuilder sb = new java.lang.StringBuilder("  DUMP " + str + " (class=" + obj.getClass().getName() + ") :");
            for (java.lang.reflect.Method method : declaredMethods) {
                sb.append('\n');
                sb.append("    ");
                sb.append(method.getName());
                sb.append("(");
                sb.append(com.tencent.qqlitepro.util.Log$$ExternalSyntheticBackport0.m(",", stringify(method.getParameterTypes())));
                sb.append(")");
            }
            xlog(sb.toString());
        } catch (java.lang.Throwable th) {
            xlog("  DUMP " + str + " failed " + th);
        }
    }

    public static void dumpFields(java.lang.Object obj, java.lang.String str) {
        if (obj == null) {
            xlog("  FIELDS " + str + " -> null");
            return;
        }
        try {
            java.lang.Class<?> cls = obj.getClass();
            java.lang.StringBuilder sb = new java.lang.StringBuilder("  FIELDS " + str + " (class=" + cls.getName() + ") :");
            for (java.lang.reflect.Field field : cls.getDeclaredFields()) {
                try {
                    field.setAccessible(true);
                    java.lang.Object obj2 = field.get(obj);
                    sb.append('\n');
                    sb.append("    ");
                    sb.append(field.getName());
                    sb.append(" = ");
                    sb.append(java.lang.String.valueOf(obj2));
                } catch (java.lang.Throwable unused) {
                }
            }
            xlog(sb.toString());
        } catch (java.lang.Throwable th) {
            xlog("  FIELDS " + str + " failed " + th);
        }
    }

    public static void dumpClass(java.lang.String str) {
        try {
            java.lang.Class<?> cls = java.lang.Class.forName(str);
            java.lang.StringBuilder sb = new java.lang.StringBuilder("  CLASS " + str + " ->");
            for (java.lang.reflect.Method method : cls.getDeclaredMethods()) {
                sb.append('\n');
                sb.append("    ");
                sb.append(method.getName());
                sb.append("(");
                sb.append(com.tencent.qqlitepro.util.Log$$ExternalSyntheticBackport0.m(",", stringify(method.getParameterTypes())));
                sb.append(")");
            }
            xlog(sb.toString());
        } catch (java.lang.Throwable th) {
            xlog("  CLASS " + str + " not found: " + th);
        }
    }

    private static java.lang.String[] stringify(java.lang.Class<?>[] clsArr) {
        java.lang.String[] strArr = new java.lang.String[clsArr.length];
        for (int i = 0; i < clsArr.length; i++) {
            strArr[i] = clsArr[i].getSimpleName();
        }
        return strArr;
    }

    public static java.lang.String logFilePath() {
        java.lang.String absolutePath;
        synchronized (FILE_LOCK) {
            java.io.File file = sFile;
            absolutePath = file == null ? "(未启用)" : file.getAbsolutePath();
        }
        return absolutePath;
    }

    private static void xlog(java.lang.String str) {
        enqueue(str);
        try {
            android.util.Log.i("AntiRecall", tag() + str);
        } catch (java.lang.Throwable unused) {
        }
        java.lang.reflect.Method method = sXposedLog;
        if (method == null && java.lang.System.currentTimeMillis() >= sXposedLogRetryAt) {
            try {
                method = java.lang.Class.forName("de.robv.android.xposed.XposedBridge").getMethod("log", java.lang.String.class);
                sXposedLog = method;
            } catch (java.lang.Throwable unused2) {
                sXposedLogRetryAt = java.lang.System.currentTimeMillis() + 30000;
            }
        }
        if (method != null) {
            try {
                method.invoke(null, tag() + str);
            } catch (java.lang.Throwable unused3) {
            }
        }
    }

    /*
     * 日志写入改为异步，避免阻塞主线程。
     *
     * 原实现：调用线程（常常是 UI 线程）直接 open/write/flush，
     * 日志一多就会造成明显卡顿（尤其 hook 回调里高频打日志时）。
     * 现在：调用线程只做一次入队（O(1)，无锁竞争用 ConcurrentLinkedQueue），
     * 由单独的低优先级守护线程批量落盘并定期 flush。
     */
    private static final java.util.concurrent.ConcurrentLinkedQueue<byte[]> QUEUE =
            new java.util.concurrent.ConcurrentLinkedQueue<>();
    private static final int QUEUE_MAX = 4000;
    private static volatile boolean sWriterStarted = false;
    /*
     * 注：文件滚动上限 MAX_FILE_BYTES（8MB）已在本类上方定义，
     * writerLoop 里的 rotateLocked() 会用它做滚动。
     * openIfNeeded 里另加的那次检查是二次防护（防止进程重启后
     * 打开一个已经超限的老文件），复用同一个常量。
     */

    private static void ensureWriter() {
        if (sWriterStarted) {
            return;
        }
        synchronized (Log.class) {
            if (sWriterStarted) {
                return;
            }
            sWriterStarted = true;
            java.lang.Thread t = new java.lang.Thread(new java.lang.Runnable() {
                @Override
                public void run() {
                    writerLoop();
                }
            }, "qqmax-log-writer");
            t.setDaemon(true);
            // 略低优先级，尽量不抢 UI 线程
            try {
                t.setPriority(java.lang.Thread.MIN_PRIORITY);
            } catch (java.lang.Throwable ignored) {
            }
            t.start();
        }
    }

    private static void writerLoop() {
        while (true) {
            try {
                byte[] first = QUEUE.poll();
                if (first == null) {
                    java.lang.Thread.sleep(120L);
                    continue;
                }
                synchronized (FILE_LOCK) {
                    java.io.OutputStream out = openIfNeeded();
                    if (out == null) {
                        continue;
                    }
                    out.write(first);
                    long batchBytes = first.length;
                    // 批量消费，减少 write/flush 次数
                    byte[] next;
                    int n = 0;
                    while (n++ < 256 && (next = QUEUE.poll()) != null) {
                        out.write(next);
                        batchBytes += next.length;
                    }
                    out.flush();
                    sWritten += batchBytes;
                    if (sWritten > 8388608) {
                        rotateLocked();
                    }
                }
            } catch (java.lang.InterruptedException ignored) {
            } catch (java.lang.Throwable ignored) {
            }
        }
    }

    private static void appendToFile(java.lang.String str) {
        try {
            java.lang.StringBuilder sb = new java.lang.StringBuilder(str.length() + 40);
            sb.append(TS.get().format(new java.util.Date()));
            sb.append(" [");
            sb.append(java.lang.Thread.currentThread().getId());
            sb.append("] ");
            sb.append(str);
            sb.append('\n');
            byte[] bytes = sb.toString().getBytes("UTF-8");
            synchronized (FILE_LOCK) {
                java.io.OutputStream outputStreamOpenIfNeeded = openIfNeeded();
                if (outputStreamOpenIfNeeded == null) {
                    return;
                }
                outputStreamOpenIfNeeded.write(bytes);
                outputStreamOpenIfNeeded.flush();
                long length = sWritten + ((long) bytes.length);
                sWritten = length;
                if (length > 8388608) {
                    rotateLocked();
                }
            }
        } catch (java.lang.Throwable unused) {
        }
    }

    /** 仅入队，绝不做 IO —— 保证主线程零阻塞 */
    private static void enqueue(java.lang.String str) {
        try {
            if (QUEUE.size() >= QUEUE_MAX) {
                return;   // 队列积压时丢弃新日志，优先保性能
            }
            java.lang.StringBuilder sb = new java.lang.StringBuilder(str.length() + 40);
            sb.append(TS.get().format(new java.util.Date()));
            sb.append(" [");
            sb.append(java.lang.Thread.currentThread().getId());
            sb.append("] ");
            sb.append(str);
            sb.append('\n');
            QUEUE.offer(sb.toString().getBytes("UTF-8"));
            ensureWriter();
        } catch (java.lang.Throwable ignored) {
        }
    }

    private static java.io.OutputStream openIfNeeded() {
        java.io.OutputStream outputStream = sFileOut;
        if (outputStream != null) {
            return outputStream;
        }
        long jCurrentTimeMillis = java.lang.System.currentTimeMillis();
        if (jCurrentTimeMillis < sNextOpenRetryAt) {
            return null;
        }
        for (java.io.File file : candidates()) {
            try {
                java.io.File parentFile = file.getParentFile();
                if (parentFile == null || parentFile.exists() || parentFile.mkdirs()) {
                    /*
                     * ===== 文件滚动（防单个文件无限增长）=====
                     *
                     * 已有文件超过 8MB → 重命名为 .1（覆盖旧的 .1），
                     * 然后新建空文件继续写。
                     *
                     * 必须在以 append 模式打开之前做，否则会继续往大文件里加。
                     */
                    try {
                        if (file.exists() && file.length() > MAX_FILE_BYTES) {
                            java.io.File old = new java.io.File(
                                    file.getAbsolutePath() + ".1");
                            if (old.exists()) {
                                old.delete();
                            }
                            if (file.renameTo(old)) {
                                android.util.Log.i("AntiRecall",
                                        "[AntiRecall] 日志超 8MB，已滚动 -> "
                                                + old.getName());
                            } else {
                                /* 重命名失败：直接截断，避免无限增长 */
                                new java.io.FileOutputStream(file, false).close();
                            }
                        }
                    } catch (java.lang.Throwable ignored) {
                    }

                    java.io.FileOutputStream fileOutputStream = new java.io.FileOutputStream(file, true);
                    sFile = file;
                    sFileOut = fileOutputStream;
                    sWritten = file.length();
                    android.util.Log.i("AntiRecall", "[AntiRecall] 日志文件已启用：" + file.getAbsolutePath()
                            + " (" + sWritten + " 字节)");
                    return fileOutputStream;
                }
            } catch (java.lang.Throwable unused) {
            }
        }
        sNextOpenRetryAt = jCurrentTimeMillis + 10000;
        return null;
    }

    private static java.util.List<java.io.File> candidates() {
        java.lang.String packageName;
        java.util.ArrayList arrayList = new java.util.ArrayList();
        /* 首选：/sdcard/QQMax增强/logs/qqmax_YYYYMMDD.log（便于用户直接取日志） */
        try {
            java.io.File ext = android.os.Environment.getExternalStorageDirectory();
            if (ext != null) {
                java.io.File dir = new java.io.File(ext, "QQMax增强/logs");
                if (dir.exists() || dir.mkdirs()) {
                    java.text.SimpleDateFormat dsf =
                            new java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US);
                    arrayList.add(new java.io.File(dir, "qqmax_" + dsf.format(new java.util.Date()) + ".log"));
                }
            }
        } catch (java.lang.Throwable ignored) {
        }
        android.content.Context contextAppContext = appContext();
        java.lang.String str = null;
        if (contextAppContext != null) {
            try {
                packageName = contextAppContext.getPackageName();
            } catch (java.lang.Throwable unused) {
                packageName = null;
            }
            try {
                java.io.File externalFilesDir = contextAppContext.getExternalFilesDir(null);
                if (externalFilesDir != null) {
                    arrayList.add(new java.io.File(externalFilesDir, FILE_NAME));
                }
            } catch (java.lang.Throwable unused2) {
            }
            str = packageName;
        }
        if (str == null || str.isEmpty()) {
            str = FALLBACK_PKG;
        }
        try {
            java.io.File externalStorageDirectory = android.os.Environment.getExternalStorageDirectory();
            if (externalStorageDirectory != null) {
                arrayList.add(new java.io.File(externalStorageDirectory, "Android/data/" + str + "/files/anti_recall.log"));
                arrayList.add(new java.io.File(externalStorageDirectory, FILE_NAME));
            }
        } catch (java.lang.Throwable unused3) {
        }
        if (contextAppContext != null) {
            try {
                java.io.File filesDir = contextAppContext.getFilesDir();
                if (filesDir != null) {
                    arrayList.add(new java.io.File(filesDir, FILE_NAME));
                }
            } catch (java.lang.Throwable unused4) {
            }
        }
        return arrayList;
    }

    private static void rotateLocked() {
        try {
            java.io.OutputStream outputStream = sFileOut;
            if (outputStream != null) {
                outputStream.close();
            }
        } catch (java.lang.Throwable unused) {
        }
        sFileOut = null;
        try {
            if (sFile != null) {
                java.io.File file = new java.io.File(sFile.getAbsolutePath() + ".1");
                if (file.exists()) {
                    file.delete();
                }
                sFile.renameTo(file);
            }
        } catch (java.lang.Throwable unused2) {
        }
        sWritten = 0L;
    }

    private static android.content.Context appContext() {
        try {
            java.lang.reflect.Method method = java.lang.Class.forName("android.app.ActivityThread").getMethod("currentApplication", new java.lang.Class[0]);
            method.setAccessible(true);
            return (android.content.Context) method.invoke(null, new java.lang.Object[0]);
        } catch (java.lang.Throwable unused) {
            return null;
        }
    }
}
