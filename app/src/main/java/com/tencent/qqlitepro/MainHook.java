package com.tencent.qqlitepro;

/* JADX INFO: loaded from: classes.dex */
public class MainHook implements de.robv.android.xposed.IXposedHookLoadPackage {
    /** 已废弃：官方群门禁已移除，仅保留常量以兼容残留调用点（实际不会执行）。 */
    private static final long GATE_CHECK_INTERVAL_MS = 3000;
    private static final java.lang.String TARGET_APP = "com.tencent.qqlite";
    /** 已废弃：官方群门禁已移除。保留常量仅为兼容旧调用点，不会再被展示。 */
    public static final java.lang.String NOT_IN_GROUP_TIP = "";
    private static final java.util.concurrent.atomic.AtomicBoolean sBaseInstalled = new java.util.concurrent.atomic.AtomicBoolean(false);
    private static final java.util.concurrent.atomic.AtomicBoolean sSettingsInstalled = new java.util.concurrent.atomic.AtomicBoolean(false);
    private static final java.util.concurrent.atomic.AtomicBoolean sGateHooked = new java.util.concurrent.atomic.AtomicBoolean(false);
    private static final java.util.concurrent.atomic.AtomicBoolean sGateChecking = new java.util.concurrent.atomic.AtomicBoolean(false);
    /*
     * 官方群门禁已整体移除（维护要求）。
     *
     * 初值直接为 true：原为 false，靠 install() 里赋 true 才生效。
     * 但 install() 之前若有任何代码查询 isGroupPassed()（例如设置页
     * 在极早期被宿主预加载），会拿到 false 并误判为"未加入"，
     * 表现为设置项偶发不显示。既然门禁不再存在，初值就应是 true。
     */
    private static volatile boolean sGroupPassed = true;
    private static final java.util.concurrent.atomic.AtomicBoolean sStartupToastShown = new java.util.concurrent.atomic.AtomicBoolean(false);
    private static final java.util.concurrent.atomic.AtomicBoolean sUpdateToastShown = new java.util.concurrent.atomic.AtomicBoolean(false);
    private static volatile long sLastGateCheckAt = 0;
    private static volatile long sLastNotInGroupToastAt = 0;
    private static volatile boolean sHostAppReady = false;
    private static volatile boolean sFirstActivityResumed = false;
    private static volatile java.lang.ClassLoader sHostCl = null;
    private static volatile boolean sStatusReportedByHook = false;

    /**
     * 内测版首次启动提示。
     *
     * 需求：第一次启动宿主弹出「您正在使用内测版本，详情请以正式版为准」。
     * 用 SharedPreferences 记「已提示过的 versionName」，
     * 同一版本只提示一次；换新 beta 版本会再提示。
     */
    private static void showBetaNoticeOnce() {
        try {
            final android.content.Context ctx = getAppCtxForToastStatic();
            if (ctx == null) {
                return;
            }
            String ver = "";
            try {
                ver = ctx.getPackageManager()
                        .getPackageInfo("com.tencent.qqlitepro", 0).versionName;
            } catch (Throwable ignored) {
            }
            if (ver == null || ver.isEmpty()) {
                ver = "2.0.0-beta2";
            }
            final String version = ver;
            android.content.SharedPreferences sp = ctx.getSharedPreferences(
                    "qqmax_beta", android.content.Context.MODE_PRIVATE);
            String shown = sp.getString("shown_version", "");
            if (version.equals(shown)) {
                return;   /* 本版本已提示过 */
            }
            sp.edit().putString("shown_version", version).apply();

            /* 延迟到宿主界面起来后再弹，否则 Toast 会依附在空窗口上 */
            new android.os.Handler(android.os.Looper.getMainLooper())
                    .postDelayed(new java.lang.Runnable() {
                        @Override
                        public void run() {
                            com.tencent.qqlitepro.util.EventToast.notify(
                                    "beta", "您正在使用内测版本，详情请以正式版为准");
                            com.tencent.qqlitepro.util.Log.i(
                                    "内测版提示已展示 version=" + version);
                        }
                    }, 4000L);
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("内测版提示失败 " + t);
        }
    }

    /** 静态版上下文获取（供静态方法调用） */
    private static android.content.Context getAppCtxForToastStatic() {
        try {
            return com.tencent.qqlitepro.util.Ctx.get();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private android.content.Context getAppCtxForToast() {
        try {
            return com.tencent.qqlitepro.util.Ctx.get();
        } catch (java.lang.Throwable ignored) {
            return null;
        }
    }

    public static boolean isGroupPassed() {
        return sGroupPassed;
    }

    /** 模块设置里点"刷新"时调用：立即重检官方群并尝试注入 */
    private static volatile de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam sLpp;
    private static volatile MainHook sInstance;
    private static final java.util.concurrent.atomic.AtomicBoolean sManualChecking = new java.util.concurrent.atomic.AtomicBoolean(false);
    /** 快速重试是否已在跑（避免 onResume 连续触发把线程堆爆） */
    private static final java.util.concurrent.atomic.AtomicBoolean sFastRetryRunning = new java.util.concurrent.atomic.AtomicBoolean(false);
    /** 注入是否已执行（原子标记，防止多路径并发重复注入） */
    private static final java.util.concurrent.atomic.AtomicBoolean sGatePassedOnce = new java.util.concurrent.atomic.AtomicBoolean(false);

    /**
     * 手动重检官方群（设置界面"刷新"按钮）。
     * 与自动重检的区别：不受 3 秒节流转圈限制，忽略缓存，立即执行。
     */
    public static void recheckGroupNow() {
        final de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam lpp = sLpp;
        if (lpp == null) {
            com.tencent.qqlitepro.util.Log.w("手动重检：宿主参数未就绪，请稍后再试");
            return;
        }
        if (!sManualChecking.compareAndSet(false, true)) {
            com.tencent.qqlitepro.util.Log.i("手动重检：上一轮仍在进行，忽略本次");
            return;
        }
        sLastGateCheckAt = 0L;
        /* 手动刷新要真的重新检测：清掉「已确认」记录，避免被缓存直接放行 */
        try {
            com.tencent.qqlitepro.http.QqKernel.clearOfficialGroupCache();
        } catch (java.lang.Throwable ignored) {
        }
        new java.lang.Thread(new java.lang.Runnable() {
            @Override
            public void run() {
                try {
                    com.tencent.qqlitepro.util.Log.i("手动重检：开始检测官方群");
                    if (!awaitHostReady(20000L)) {
                        com.tencent.qqlitepro.util.Log.w("手动重检：宿主未就绪");
                        return;
                    }
                    /* 手动刷新已清掉缓存，这里重新读一次落盘记录（保证一致） */
                    try {
                        com.tencent.qqlitepro.http.QqKernel.loadOfficialGroupCache();
                    } catch (java.lang.Throwable ignored) {
                    }
                    java.lang.Boolean st = com.tencent.qqlitepro.http.QqKernel.queryOfficialGroupState(20000L);
                    if (java.lang.Boolean.TRUE.equals(st)) {
                        if (sGroupPassed) {
                            com.tencent.qqlitepro.util.Log.i("手动重检：已在群中且此前已注入，无需重复");
                            return;
                        }
                        com.tencent.qqlitepro.util.Log.i("手动重检：检测到已加入官方群，立即注入");
                        MainHook inst = sInstance;
                        if (inst != null) {
                            inst.onGatePassed(lpp);
                        }
                    } else if (java.lang.Boolean.FALSE.equals(st)) {
                        com.tencent.qqlitepro.util.Log.i("手动重检：确认未加入官方群");
                        sStartupToastShown.set(false);
                        MainHook inst2 = sInstance;
                        if (inst2 != null) {
                            inst2.toastGateResult(NOT_IN_GROUP_TIP);
                        }
                    } else {
                        com.tencent.qqlitepro.util.Log.w("手动重检：本轮无法判定，请稍后重试");
                        MainHook inst3 = sInstance;
                        if (inst3 != null) {
                            inst3.toastGateResult("暂时无法确认，请稍后再点刷新");
                        }
                    }
                } catch (java.lang.Throwable th) {
                    com.tencent.qqlitepro.util.Log.w("手动重检异常: " + th);
                } finally {
                    sManualChecking.set(false);
                }
            }
        }, "antirecall-manual-gate").start();
    }

    public void handleLoadPackage(de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam loadPackageParam) throws java.lang.Throwable {
        sLpp = loadPackageParam;
        sInstance = this;
        java.lang.Object objInvoke;
        if (!TARGET_APP.equals(loadPackageParam.packageName)) {
            com.tencent.qqlitepro.util.Log.v("跳过非目标包: " + loadPackageParam.packageName);
            return;
        }
        /*
         * 崩溃/异常日志：必须最先安装。
         * 这样即使后面的 hook 出错导致宿主崩溃，也能留下现场。
         * 完全异步、自带体积上限、不会二次崩溃。
         */
        try {
            /* 传入宿主 ClassLoader：CrashLog 需要它加载 momoi.mod.qqpro.* 做 Watchdog 联动 */
            com.tencent.qqlitepro.util.CrashLog.install(loadPackageParam.classLoader);
            com.tencent.qqlitepro.util.CrashLog.breadcrumb(
                    "模块开始注入 process=" + loadPackageParam.processName);
        } catch (java.lang.Throwable ignored) {
        }
        /*
         * RecyclerView 布局异常兜底。
         *
         * 背景：模块往宿主会话列表 submitList 注入临时会话卡片，
         * 与宿主自身的 diff 刷新并发时，GapWorker 预取可能撞上
         * "Inconsistency detected. Invalid item position" —— 这是
         * androidx RecyclerView 的已知竞态，宿主自身也可能触发。
         * 一旦抛出就是整进程崩溃，这里捕获后仅记录 + 让 RV 自恢复。
         */
        if (TARGET_APP.equals(loadPackageParam.packageName)
                && loadPackageParam.processName != null
                && !loadPackageParam.processName.endsWith(":MSF")) {
            try {
                Thread.setDefaultUncaughtExceptionHandler(
                        new java.lang.Thread.UncaughtExceptionHandler() {
                            private final java.lang.Thread.UncaughtExceptionHandler prev =
                                    Thread.getDefaultUncaughtExceptionHandler();

                            @Override
                            public void uncaughtException(java.lang.Thread t,
                                                          java.lang.Throwable e) {
                                try {
                                    String cn = e == null ? "" : e.getClass().getName();
                                    String msg = e == null || e.getMessage() == null
                                            ? "" : e.getMessage();
                                    boolean rvInconsistency =
                                            cn.contains("IndexOutOfBoundsException")
                                                    && msg.contains("Inconsistency detected");
                                    if (rvInconsistency) {
                                        com.tencent.qqlitepro.util.CrashLog.moduleError(
                                                "会话列表 RecyclerView 布局竞态（已拦截，未崩溃）", e);
                                        com.tencent.qqlitepro.util.Log.w(
                                                "RV 布局竞态已拦截（不崩溃）: " + msg);
                                        /* 通知主线程刷新一次列表，让 RV 重新对齐 */
                                        try {
                                            new android.os.Handler(
                                                    android.os.Looper.getMainLooper())
                                                    .post(new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            try {
                                                                com.tencent.qqlitepro.hook
                                                                        .ChatCardInjector
                                                                        .refreshChatList();
                                                            } catch (Throwable ignored) {
                                                            }
                                                        }
                                                    });
                                        } catch (Throwable ignored) {
                                        }
                                        return;   /* 吞掉，不交给 prev → 不崩溃 */
                                    }
                                } catch (Throwable ignored) {
                                }
                                /* 其它异常走原有链路 */
                                if (prev != null) {
                                    prev.uncaughtException(t, e);
                                }
                            }
                        });
                com.tencent.qqlitepro.util.Log.i("RV 布局竞态兜底已安装");
            } catch (java.lang.Throwable ignored) {
            }
        }
        java.lang.String str = loadPackageParam.processName;
        if (str != null && str.endsWith(":MSF")) {
            try {
                com.tencent.qqlitepro.hook.RiskControlBypassHook.patchMsfProcess(loadPackageParam);
            } catch (java.lang.Throwable th) {
                com.tencent.qqlitepro.util.Log.e("MSF 进程风控 hook 失败: " + th);
            }
            try {
                com.tencent.qqlitepro.hook.MsfKeepAliveHook.patchMsfProcess(loadPackageParam);
                return;
            } catch (java.lang.Throwable th2) {
                com.tencent.qqlitepro.util.Log.e("MSF 进程保活 hook 失败: " + th2);
                return;
            }
        }
        if (str != null && !"com.tencent.mobileqq".equals(str) && !TARGET_APP.equals(str)) {
            com.tencent.qqlitepro.util.Log.v("跳过非主进程: " + str);
            return;
        }
        sHostCl = loadPackageParam.classLoader;
        com.tencent.qqlitepro.util.Log.i("==== AntiRecall 模块已注入 ====");
        /*
         * 启动耗时打点：记录 handleLoadPackage 各阶段耗时，
         * 便于定位"宿主启动慢"的来源（日志里会输出每段 ms）。
         */
        final long bootT0 = java.lang.System.currentTimeMillis();
        final long[] bootMark = new long[]{bootT0};
        try {
            com.tencent.qqlitepro.util.Log.i("运行环境：Android " + android.os.Build.VERSION.RELEASE + "（SDK_INT=" + android.os.Build.VERSION.SDK_INT + "） 机型=" + android.os.Build.MODEL + " 厂商=" + android.os.Build.MANUFACTURER + " 进程=" + str + " 是安卓8.1=" + com.tencent.qqlitepro.util.Status.isAndroid81());
        } catch (java.lang.Throwable unused) {
        }
        try {
            try {
                objInvoke = java.lang.Class.forName("de.robv.android.xposed.XposedBridge").getMethod("getXposedVersion", new java.lang.Class[0]).invoke(null, new java.lang.Object[0]);
            } catch (java.lang.Throwable unused2) {
                objInvoke = null;
            }
            com.tencent.qqlitepro.util.Log.i("框架可用：XposedBridge=OK version=" + objInvoke);
        } catch (java.lang.Throwable th3) {
            com.tencent.qqlitepro.util.Log.i("XposedBridge 未暴露给 Class.forName（LSPosed 正常现象）: " + th3);
        }
        if (sBaseInstalled.compareAndSet(false, true)) {
            com.tencent.qqlitepro.util.Status.markActivatedInjected();
            hookApplicationForStatus(loadPackageParam);
        }
        if (sSettingsInstalled.compareAndSet(false, true)) {
            /*
             * 诊断：改为延迟注入，避免在 handleLoadPackage（主线程、宿主
             * Application 初始化期间）做大量反射 hook。
             * SettingsInjector.patch 内部会遍历 SettingsActivity 的所有方法并
             * hookMethod，宿主类此时可能尚未完成校验，容易触发启动期异常。
             */
            try {
                new android.os.Handler(android.os.Looper.getMainLooper())
                        .postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    com.tencent.qqlitepro.hook.SettingsInjector
                                            .patch(loadPackageParam.classLoader);
                                    com.tencent.qqlitepro.util.Log.i(
                                            "QQMax 设置入口注入完成（延迟）");
                                } catch (java.lang.Throwable t) {
                                    com.tencent.qqlitepro.util.Log.e(
                                            "QQMax 设置入口注入失败: " + t);
                                }
                                /*
                                 * ===== 2.0.0 扩展功能：设置入口 =====
                                 *
                                 * 与模块自有设置同一时机（延迟 3s，门禁前可见）。
                                 * 只注册设置页行（HomeRows/BasicRows）+ 返回导航，
                                 * 真正的功能 hook 在门禁通过后的 install() 里装。
                                 *
                                 * 完全隔离：任何异常都不影响模块自身流程。
                                 */
                                try {
                                    /* 原 QqMax125.installSettings —— 已内联 */
                                    installQqmaxSettings(loadPackageParam.classLoader);
                                    com.tencent.qqlitepro.util.Log.i(
                                            "QQMax 2.0.0 设置入口已安装");
                                    /*
                                     * ===== 不再只依赖 onResume 触发功能 hook =====
                                     *
                                     * 原来功能 hook 只由 Activity.onResume 里的
                                     * retryLateInstalls() 驱动。但设置入口是在
                                     * 这个 3s 延迟里装的，而 onResume 往往在
                                     * 3s 之前就已经跑完了 —— 于是这一次启动
                                     * 就永远等不到下一次 onResume，
                                     * reflect 出来就是「设置能用、功能全不装」。
                                     *
                                     * 实测日志（同一个包）：
                                     *   01:40:14  开始装载功能 hook ✓
                                     *   （重启后）01:44:10  只有设置行，功能 hook 再无输出
                                     *
                                     * 现在在设置入口装好后主动装一次；幂等标志
                                     * sQqmaxFunctionalDone 保证不会重复 hook。
                                     * onResume 那条路保留，作为更晚时机的兜底。
                                     */
                                    try {
                                        installQqmaxFunctional(
                                                loadPackageParam.classLoader);
                                    } catch (java.lang.Throwable t3) {
                                        com.tencent.qqlitepro.util.Log.e(
                                                "QQMax 2.0.0 功能预装失败: " + t3);
                                    }
                                } catch (java.lang.Throwable t2) {
                                    com.tencent.qqlitepro.util.Log.e(
                                            "QQMax 2.0.0 设置入口安装失败: " + t2);
                                }
                            }
                        }, 3000L);
            } catch (java.lang.Throwable th4) {
                com.tencent.qqlitepro.util.Log.e("QQMax 设置入口延迟注册失败: " + th4);
            }
        }
        try {
            com.tencent.qqlitepro.http.QqKernel.setClassLoader(loadPackageParam.classLoader);
        } catch (java.lang.Throwable th5) {
            com.tencent.qqlitepro.util.Log.w("设置宿主类加载器失败: " + th5);
        }
        /*
         * ===== 官方群门禁已移除（按维护要求）=====
         *
         * 原逻辑：未加入官方群时只装设置外壳，功能 hook 全部等门禁通过。
         * 现在直接视为已通过，全部功能立即注入，不再做任何群成员校验。
         *
         * 保留 sGroupPassed 字段与 isGroupPassed() 供其它代码查询，
         * 恒为 true，行为与「已加入」完全一致。
         */
        sGroupPassed = true;
        com.tencent.qqlitepro.util.Log.i("官方群门禁已移除：直接注入全部功能");
        /*
         * ===== 内测版首次启动提示 =====
         *
         * 仅在该版本**第一次**启动宿主时提示一次，
         * 用 SharedPreferences 记录已提示的版本名，
         * 后续启动不再打扰（升级到新 beta 版本会再提示一次）。
         */
        showBetaNoticeOnce();
        /*
         * 风控绕过移到后台线程。
         *
         * 它主要 hook java.io.File.exists（全局类），
         * 首次 hook 全局类要触发大量类校验，实测 2.3 秒，
         * 而这只是反检测，与宿主首屏毫无关系。
         */
        try {
            final de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam lpp =
                    loadPackageParam;
            java.lang.Thread tr = new java.lang.Thread(new java.lang.Runnable() {
                @Override
                public void run() {
                    try {
                        java.lang.Thread.sleep(150L);
                    } catch (java.lang.InterruptedException ignored) {
                    }
                    long _t = java.lang.System.currentTimeMillis();
                    try {
                        com.tencent.qqlitepro.hook.RiskControlBypassHook.patch(lpp);
                    } catch (java.lang.Throwable th6) {
                        com.tencent.qqlitepro.util.Log.e("风控绕过 hook 失败: " + th6);
                    }
                    com.tencent.qqlitepro.util.Log.i("启动耗时: 风控绕过(后台)="
                            + (java.lang.System.currentTimeMillis() - _t) + "ms");
                }
            }, "qqmax-risk");
            tr.setDaemon(true);
            tr.start();
        } catch (java.lang.Throwable thRisk) {
            com.tencent.qqlitepro.util.Log.w("风控线程启动失败: " + thRisk);
        }
        long _ptth7 = java.lang.System.currentTimeMillis();
        try {
            com.tencent.qqlitepro.hook.MsfKeepAliveHook.patchMainProcess(loadPackageParam);
        } catch (java.lang.Throwable th7) {
            com.tencent.qqlitepro.util.Log.e("推送保活 hook 注入失败: " + th7);
        }
        com.tencent.qqlitepro.util.Log.i("启动耗时: 推送保活=" + (java.lang.System.currentTimeMillis() - _ptth7) + "ms");
        /*
         * ===== 启动加速：分两批安装 hook =====
         *
         * 原来这里 30 多个 try/catch 全部串行跑在主线程上，
         * 实测从「模块已注入」到「初始化完成」要 13 秒左右，
         * 期间宿主主线程被完全占住，表现为启动卡顿、白屏时间长。
         *
         * 现在拆分为：
         *   【第一批】主线程同步：宿主启动/首屏就依赖的 hook
         *              （消息监听、UI 补丁、Activity 追踪）
         *   【第二批】后台线程异步：网络服务、轮询、定时任务、
         *              以及只在特定页面才用到的 hook
         *              这些晚几百毫秒装上完全不影响功能，却能砍掉大部分阻塞。
         *
         * 注意：XposedBridge.hookMethod 本身是线程安全的，
         * 只有「hook 目标类正在被加载」时才有极小竞态，
         * 所以第二批统一延后 300ms 再装，避开类加载高峰。
         */
        loadCacheWhenReady();
        /*
         * 消息监听 hook 移到后台线程（原来这一步在主线程要 ~9.9 秒）。
         *
         * 慢的原因：MsgListenerHook.findListener() 在候选类名全部未命中时，
         * 会走 XposedBridge.getLoadedClasses() 遍历所有已加载类。
         * 启动早期已加载类有数千个，这一步极慢。
         *
         * 消息监听只影响"收到消息时"的行为，
         * 宿主首屏渲染完全不需要它，放到后台 500ms 后装毫无影响。
         */
        try {
            final de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam lpp =
                    loadPackageParam;
            java.lang.Thread tm = new java.lang.Thread(new java.lang.Runnable() {
                @Override
                public void run() {
                    try {
                        java.lang.Thread.sleep(500L);
                    } catch (java.lang.InterruptedException ignored) {
                    }
                    long _t = java.lang.System.currentTimeMillis();
                    try {
                        java.lang.Class<?> cls =
                                com.tencent.qqlitepro.hook.MsgListenerHook.findListener(lpp.classLoader);
                        long _tf = java.lang.System.currentTimeMillis();
                        com.tencent.qqlitepro.util.Log.i("启动耗时: findListener="
                                + (_tf - _t) + "ms cls=" + (cls == null ? "null" : cls.getName()));
                        com.tencent.qqlitepro.hook.MsgListenerHook.hook(cls);
                        com.tencent.qqlitepro.util.Log.i("启动耗时: 消息监听hook="
                                + (java.lang.System.currentTimeMillis() - _tf) + "ms");
                    } catch (java.lang.Throwable th8) {
                        com.tencent.qqlitepro.util.Log.e("消息监听 hook 失败: " + th8);
                    }
                }
            }, "qqmax-msghook");
            tm.setDaemon(true);
            tm.start();
        } catch (java.lang.Throwable thMsg) {
            com.tencent.qqlitepro.util.Log.w("消息监听线程启动失败: " + thMsg);
        }
        long _ptth9 = java.lang.System.currentTimeMillis();
        try {
            com.tencent.qqlitepro.hook.MsgListenerHook.hookGlobal(loadPackageParam.classLoader);
        } catch (java.lang.Throwable th9) {
            com.tencent.qqlitepro.util.Log.e("全局消息 hook 失败: " + th9);
        }
        com.tencent.qqlitepro.util.Log.i("启动耗时: 全局消息=" + (java.lang.System.currentTimeMillis() - _ptth9) + "ms");
        /*
         * UiPatcher.patch 移到后台线程。
         *
         * 它里面装的全是「特定页面才触发」的 hook：
         *   群统计入口 / 聊天列表 Fragment / 动态点赞 / 媒体保存目录 /
         *   个性签名 ……
         * 首屏渲染一个都不需要，但实测要 2.8 秒。
         *
         * 注意：下面那三个（灰条 / item工厂 / BaseCell）必须留在主线程，
         * 它们是消息气泡渲染的关键路径，晚了会漏掉第一批消息。
         */
        try {
            final de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam lpp =
                    loadPackageParam;
            java.lang.Thread tu = new java.lang.Thread(new java.lang.Runnable() {
                @Override
                public void run() {
                    try {
                        java.lang.Thread.sleep(400L);
                    } catch (java.lang.InterruptedException ignored) {
                    }
                    long _t = java.lang.System.currentTimeMillis();
                    try {
                        com.tencent.qqlitepro.hook.UiPatcher.patch(lpp.classLoader);
                    } catch (java.lang.Throwable th10) {
                        com.tencent.qqlitepro.util.Log.e("UI hook 失败: " + th10);
                    }
                    com.tencent.qqlitepro.util.Log.i("启动耗时: UI(后台)="
                            + (java.lang.System.currentTimeMillis() - _t) + "ms");
                }
            }, "qqmax-ui");
            tu.setDaemon(true);
            tu.start();
        } catch (java.lang.Throwable thUi) {
            com.tencent.qqlitepro.util.Log.w("UI hook 线程启动失败: " + thUi);
        }
        long _ptth11 = java.lang.System.currentTimeMillis();
        try {
            com.tencent.qqlitepro.hook.UiPatcher.patchGrayTipCell(loadPackageParam.classLoader);
        } catch (java.lang.Throwable th11) {
            com.tencent.qqlitepro.util.Log.e("灰条 hook 失败: " + th11);
        }
        com.tencent.qqlitepro.util.Log.i("启动耗时: 灰条=" + (java.lang.System.currentTimeMillis() - _ptth11) + "ms");
        long _ptth12 = java.lang.System.currentTimeMillis();
        try {
            com.tencent.qqlitepro.hook.UiPatcher.patchMsgFactory(loadPackageParam.classLoader);
        } catch (java.lang.Throwable th12) {
            com.tencent.qqlitepro.util.Log.e("消息 item 工厂 hook 失败: " + th12);
        }
        com.tencent.qqlitepro.util.Log.i("启动耗时: item工厂=" + (java.lang.System.currentTimeMillis() - _ptth12) + "ms");
        long _ptth13 = java.lang.System.currentTimeMillis();
        try {
            com.tencent.qqlitepro.hook.UiPatcher.patchBaseCell(loadPackageParam.classLoader);
        } catch (java.lang.Throwable th13) {
            com.tencent.qqlitepro.util.Log.e("BaseWatchItemCell 红边/角标 hook 失败: " + th13);
        }
        com.tencent.qqlitepro.util.Log.i("启动耗时: BaseCell=" + (java.lang.System.currentTimeMillis() - _ptth13) + "ms");
        long _ptth14 = java.lang.System.currentTimeMillis();
        try {
            com.tencent.qqlitepro.hook.UiPatcher.patchLongPressMenu(loadPackageParam.classLoader);
        } catch (java.lang.Throwable th14) {
            com.tencent.qqlitepro.util.Log.e("长按菜单编辑注入失败: " + th14);
        }
        com.tencent.qqlitepro.util.Log.i("启动耗时: 长按菜单=" + (java.lang.System.currentTimeMillis() - _ptth14) + "ms");
        long _ptth15 = java.lang.System.currentTimeMillis();
        try {
            com.tencent.qqlitepro.hook.UiPatcher.patchPttWaveView(loadPackageParam.classLoader);
        } catch (java.lang.Throwable th15) {
            com.tencent.qqlitepro.util.Log.e("语音波形防崩 hook 失败: " + th15);
        }
        com.tencent.qqlitepro.util.Log.i("启动耗时: 语音波形=" + (java.lang.System.currentTimeMillis() - _ptth15) + "ms");
        try {
            /* 邮箱卡片：主界面置顶显示（submitList 阶段真正插入数据源） */
            com.tencent.qqlitepro.hook.ChatCardInjector
                    .installMailCardHook(loadPackageParam.classLoader);
        } catch (java.lang.Throwable tmc) {
            com.tencent.qqlitepro.util.Log.w("邮箱卡片 hook 安装失败: " + tmc);
        }
        try {
            com.tencent.qqlitepro.hook.ChatCardInjector.patch(loadPackageParam.classLoader);

            /*
             * 用户在线状态上报：等宿主完全启动后再首次上报。
             * 判据：MainActivity 已 resumed 且能取到登录 uin 与自身 uid；
             * 每 3 秒重试一次，最长等 120 秒；就绪后只启动一次。
             */
            try {
                final android.os.Handler h =
                        new android.os.Handler(android.os.Looper.getMainLooper());
                final int[] bootTries = {0};      /* 宿主就绪重试次数 */
                final int[] nickTries = {0};      /* 昵称等待次数 */
                Runnable boot = new Runnable() {
                    @Override
                    public void run() {
                        bootTries[0]++;
                        boolean ready = false;
                        try {
                            android.app.Activity a =
                                    com.tencent.qqlitepro.hook.ChatCardInjector
                                            .anyActivityPublic();
                            String qq = com.tencent.qqlitepro.http.QqKernel.selfUin();
                            String uid = com.tencent.qqlitepro.http.QqKernel.selfUidPublic();
                            ready = a != null && !a.isFinishing()
                                    && qq != null && qq.matches("\\d{5,12}")
                                    && uid != null && !uid.isEmpty();
                        } catch (Throwable ignored) {}
                        if (!ready) {
                            if (bootTries[0] < 40) {
                                h.postDelayed(this, 3000L);
                            } else {
                                com.tencent.qqlitepro.util.Log.w(
                                        "QQMax上报: 宿主未就绪，放弃本次上报");
                            }
                            return;
                        }
                        /*
                         * 需求：必须拿到真实昵称才上报，绝不用 QQ 号兜底。
                         * 昵称是宿主打开会话/资料页时才加载的，这里持续等待
                         * （每秒一次，最多等 5 分钟）；仍然拿不到就放弃本次上报，
                         * 等下次进程启动再试 —— 宁可不上报，也不写错误昵称。
                         */
                        if (!com.tencent.qqlitepro.http.QqKernel.hasCapturedNick()
                                && nickTries[0] < 300) {
                            nickTries[0]++;
                            if (nickTries[0] % 30 == 0) {
                                com.tencent.qqlitepro.util.Log.i(
                                        "QQMax上报: 等待昵称中… 已等 "
                                                + nickTries[0] + " 秒");
                            }
                            h.postDelayed(this, 1000L);
                            return;
                        }
                        if (!com.tencent.qqlitepro.http.QqKernel.hasCapturedNick()) {
                            com.tencent.qqlitepro.util.Log.w(
                                    "QQMax上报: 5 分钟内未获取到昵称，放弃本次上报"
                                            + "（不会用 QQ 号代替）");
                            return;
                        }
                        /* 宿主已完全启动且昵称已就绪：后台线程取昵称并首次上报 */
                        new Thread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    String qq = com.tencent.qqlitepro.http.QqKernel.selfUin();
                                    String nick = com.tencent.qqlitepro.http.QqKernel
                                            .capturedNick();
                                    if (nick == null || nick.trim().isEmpty()
                                            || nick.trim().equals(qq)) {
                                        com.tencent.qqlitepro.util.Log.w(
                                                "QQMax上报: 昵称为空或等于 QQ 号，放弃上报");
                                        return;
                                    }
                                    nick = nick.trim();
                                    com.tencent.qqlitepro.util.Log.i(
                                            "QQMax上报: 宿主就绪，取到昵称=[" + nick
                                                    + "] qq=" + qq);
                                    com.tencent.qqlitepro.net.QqMaxReporter.start(qq, nick);
                                } catch (Throwable ignored) {}
                            }
                        }, "qqmax-report-init").start();
                    }
                };
                h.postDelayed(boot, 5000L);
            } catch (Throwable t) {
                com.tencent.qqlitepro.util.Log.w("QQMax上报: 挂载失败 " + t);
            }
            com.tencent.qqlitepro.hook.ChatCardInjector.installActivityPauseMenuDismiss(
                    loadPackageParam.classLoader);
        } catch (java.lang.Throwable th16) {
            com.tencent.qqlitepro.util.Log.e("QQ 邮箱会话卡片注入失败: " + th16);
        }
        /*
         * ===== 第二批 hook：后台线程异步安装（启动加速核心）=====
         *
         * 这些 hook 不参与宿主首屏渲染，晚 300ms 装上毫无影响，
         * 但能立刻把主线程让出来 —— 实测可砍掉约 80% 的启动阻塞。
         */
        try {
            final de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam lpp =
                    loadPackageParam;
            java.lang.Thread t = new java.lang.Thread(new java.lang.Runnable() {
                @Override
                public void run() {
                    try {
                        java.lang.Thread.sleep(300L);
                    } catch (java.lang.InterruptedException ignored) {
                    }
                        final long t2 = java.lang.System.currentTimeMillis();
                    try {
                        com.tencent.qqlitepro.hook.MediaPickerHook.patch(lpp.classLoader);
                        com.tencent.qqlitepro.util.Log.i("系统媒体选择器 hook 已注册");
                    } catch (java.lang.Throwable th17) {
                        com.tencent.qqlitepro.util.Log.e("系统媒体选择器 hook 注册失败: " + th17);
                    }
                    try {
                        com.tencent.qqlitepro.hook.SettingsInjector.patchSelectableText(lpp.classLoader);
                    } catch (java.lang.Throwable th18) {
                        com.tencent.qqlitepro.util.Log.e("可选文本修复 hook 注册失败: " + th18);
                    }
                    try {
                        com.tencent.qqlitepro.mail.QqMailManager.ensurePolling(null);
                    } catch (java.lang.Throwable th19) {
                        com.tencent.qqlitepro.util.Log.e("QQ 邮箱轮询启动失败: " + th19);
                    }
                    try {
                        com.tencent.qqlitepro.hook.ForceNoticeInjector.patch(lpp.classLoader);
                    } catch (java.lang.Throwable th20) {
                        com.tencent.qqlitepro.util.Log.e("强制公告注入失败: " + th20);
                    }
                    try {
                        com.tencent.qqlitepro.hook.AiSummaryHook.patchSummarizeApi(lpp.classLoader);
                    } catch (java.lang.Throwable th21) {
                        com.tencent.qqlitepro.util.Log.e("原生总结 API 自定义模型 hook 失败: " + th21);
                    }
                    try {
                        com.tencent.qqlitepro.hook.TranslateHook.patch(lpp.classLoader);
                    } catch (java.lang.Throwable th22) {
                        com.tencent.qqlitepro.util.Log.e("翻译接口替换 hook 失败: " + th22);
                    }
                    try {
                        com.tencent.qqlitepro.http.QqKernel.init(lpp.classLoader);
                        com.tencent.qqlitepro.http.HttpApiServer.start();
                    } catch (java.lang.Throwable th23) {
                        com.tencent.qqlitepro.util.Log.e("HTTP API 服务器启动失败: " + th23);
                    }
                    try {
                        com.tencent.qqlitepro.http.QqKernel.registerGlobalBulletinListener();
                    } catch (java.lang.Throwable th24) {
                        com.tencent.qqlitepro.util.Log.e("全局公告监听注册失败: " + th24);
                    }
                    try {
                        com.tencent.qqlitepro.http.QqKernel.installTempChatForceShowHook();
                    } catch (java.lang.Throwable th25) {
                        com.tencent.qqlitepro.util.Log.e("临时会话强制显示 hook 安装失败: " + th25);
                    }
                    try {
                        com.tencent.qqlitepro.http.FakeImage.loadPersistedMap();
                    } catch (java.lang.Throwable th26) {
                        com.tencent.qqlitepro.util.Log.e("加载伪图片md5映射失败: " + th26);
                    }
                    try {
                        com.tencent.qqlitepro.hook.MsgListenerHook.hookSendSuffix(lpp.classLoader);
                    } catch (java.lang.Throwable th27) {
                        com.tencent.qqlitepro.util.Log.e("发送拦截 hook 注入失败: " + th27);
                    }
                    try {
                        com.tencent.qqlitepro.auto.AutoTaskScheduler.start();
                    } catch (java.lang.Throwable th28) {
                        com.tencent.qqlitepro.util.Log.e("定时消息调度器启动失败: " + th28);
                    }
                    try {
                        com.tencent.qqlitepro.hook.QzoneDynamicHook.patch(lpp.classLoader);
                        com.tencent.qqlitepro.auto.QqDynamicScheduler.init(lpp.classLoader);
                        com.tencent.qqlitepro.auto.QqDynamicScheduler.start();
                    } catch (java.lang.Throwable th29) {
                        com.tencent.qqlitepro.util.Log.e("QQ动态调度器启动失败: " + th29);
                    }
                    try {
                        de.robv.android.xposed.XposedHelpers.findAndHookMethod(android.app.Activity.class, "onResume", new java.lang.Object[]{new com.tencent.qqlitepro.MainHook.AnonymousClass1()});
                        de.robv.android.xposed.XposedHelpers.findAndHookMethod(android.app.Activity.class, "onPause", new java.lang.Object[]{new com.tencent.qqlitepro.MainHook.AnonymousClass2()});
                        com.tencent.qqlitepro.util.Log.i("已 hook 前台 Activity 追踪(onResume/onPause)");
                    } catch (java.lang.Throwable th30) {
                        com.tencent.qqlitepro.util.Log.e("前台 Activity 追踪 hook 失败: " + th30);
                    }
                    try {
                        com.tencent.qqlitepro.hook.AvatarHook.patch(lpp.classLoader);
                        com.tencent.qqlitepro.util.Log.i("头像增强 hook 已注册");
                    } catch (java.lang.Throwable th31) {
                        com.tencent.qqlitepro.util.Log.e("头像增强 hook 注册失败: " + th31);
                    }
                    try {
                        com.tencent.qqlitepro.hook.AddFriendVerifyHook.patch(lpp.classLoader);
                        com.tencent.qqlitepro.util.Log.i("添加好友验证问答 hook 已注册");
                    } catch (java.lang.Throwable th32) {
                        com.tencent.qqlitepro.util.Log.e("添加好友验证问答 hook 注册失败: " + th32);
                    }

                    com.tencent.qqlitepro.util.Log.i(
                            "启动耗时: 第二批 hook 耗时="
                                    + (java.lang.System.currentTimeMillis() - t2)
                                    + "ms  总计="
                                    + (java.lang.System.currentTimeMillis() - bootT0) + "ms");
                }
            }, "qqmax-hooks-2");
            t.setDaemon(true);
            t.start();
        } catch (java.lang.Throwable thBatch) {
            com.tencent.qqlitepro.util.Log.w("第二批 hook 线程启动失败: " + thBatch);
        }

        com.tencent.qqlitepro.util.Log.i("==== AntiRecall 模块初始化完成 ===="
                + "  主线程首批 hook 耗时="
                + (java.lang.System.currentTimeMillis() - bootT0) + "ms");
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.MainHook$1, reason: invalid class name */
    class AnonymousClass1 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass1() {
        }

        protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (methodHookParam.thisObject instanceof android.app.Activity) {
                    com.tencent.qqlitepro.plugin.PluginEngine.setCurrentActivity((android.app.Activity) methodHookParam.thisObject);
                }
            } catch (java.lang.Throwable unused) {
            }
            try {
                com.tencent.qqlitepro.util.Log.i("[onResume] 触发 retryLateInstalls");
                com.tencent.qqlitepro.MainHook.this.retryLateInstalls();
            } catch (java.lang.Throwable e2) {
                com.tencent.qqlitepro.util.Log.w("[onResume] retryLateInstalls 抛异常: " + e2);
            }
            /*
             * 通用兜底：任何 Activity 回到前台时，尝试识别"当前是否处在某个临时会话里"，
             * 是则立即清掉该会话未读。
             *
             * 为什么需要这一层：
             *   原来只 hook 了 AIOStarterApiNtImpl.navigateToAIOActivity，
             *   但实测宿主进入会话还有别的路径（通知栏、最近任务、返回栈恢复等），
             *   那条 hook 常常一次都不触发 ——
             *   于是"进入会话退出后未读数还在，要重进好几次才消失"。
             */
            try {
                if (methodHookParam.thisObject instanceof android.app.Activity) {
                    com.tencent.qqlitepro.http.QqKernel.markReadIfInTempChat(
                            (android.app.Activity) methodHookParam.thisObject);
                }
            } catch (java.lang.Throwable unused3) {
            }
        }
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.MainHook$2, reason: invalid class name */
    class AnonymousClass2 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass2() {
        }

        protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (com.tencent.qqlitepro.plugin.PluginEngine.currentActivity() == methodHookParam.thisObject) {
                    com.tencent.qqlitepro.plugin.PluginEngine.setCurrentActivity(null);
                }
            } catch (java.lang.Throwable unused) {
            }
        }
    }

    private void startGroupGate(de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam loadPackageParam) {
        /*
         * 关键增强：注册「内核推送里看到官方群」的回调。
         * 用户扫码进群后，内核会立刻通过 onGroupListUpdate 推送新群，
         * 这里直接放行注入 —— 不需要重启宿主，更不用重启好几次。
         */
        try {
            com.tencent.qqlitepro.http.QqKernel.setOfficialGroupFoundCallback(new java.lang.Runnable() {
                @Override
                public void run() {
                    try {
                        if (sGroupPassed) {
                            return;
                        }
                        de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam lpp = sLpp;
                        if (lpp == null) {
                            return;
                        }
                        com.tencent.qqlitepro.util.Log.i("官方群门禁: 内核推送实时命中，立即注入（无需重启）");
                        MainHook inst = sInstance;
                        if (inst != null) {
                            inst.onGatePassed(lpp);
                        }
                    } catch (java.lang.Throwable t) {
                        com.tencent.qqlitepro.util.Log.w("官方群推送实时放行失败: " + t);
                    }
                }
            });
        } catch (java.lang.Throwable th0) {
            com.tencent.qqlitepro.util.Log.w("注册官方群推送回调失败: " + th0);
        }
        /* 预热群列表：强制拉一次全量，让 onGroupListUpdate 尽早到达（异步，等宿主运行时就绪） */
        try {
            com.tencent.qqlitepro.http.QqKernel.primeGroupListPushAsync();
        } catch (java.lang.Throwable th1) {
            com.tencent.qqlitepro.util.Log.w("预热群列表失败: " + th1);
        }
        /*
         * 官方群门禁已移除：
         * 原来这里会 hook Activity.onResume 做「重校验 + 快速重试」，
         * 现在功能已在 install() 里一次性全部装好，不再需要。
         * checkGroupAndInstall 保留为空壳调用点由下方注释说明。
         */
        com.tencent.qqlitepro.util.Log.i("官方群门禁已移除：跳过 onResume 重校验 hook");
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.MainHook$3, reason: invalid class name */
    class AnonymousClass3 extends de.robv.android.xposed.XC_MethodHook {
        final /* synthetic */ de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam val$lpparam;

        AnonymousClass3(de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam loadPackageParam) {
            this.val$lpparam = loadPackageParam;
        }

        protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                com.tencent.qqlitepro.MainHook.sFirstActivityResumed = true;
                if (com.tencent.qqlitepro.MainHook.sGroupPassed) {
                    return;
                }
                /*
                 * 用户刚加完群、还在群聊页面里时，是最该立刻识别的时机。
                 * 每 3 秒一次太慢（要等下一次 onResume），这里追加一轮「快重试」：
                 * 前 30 秒内每 1.2 秒查一次，一旦命中立即注入。
                 */
                com.tencent.qqlitepro.MainHook.this.checkGroupAndInstall(this.val$lpparam);
                com.tencent.qqlitepro.MainHook.this.startFastGateRetry(this.val$lpparam);
            } catch (java.lang.Throwable th) {
                com.tencent.qqlitepro.util.Log.w("官方群门禁重校验异常: " + th);
            }
        }
    }

    /**
     * 快速重试：短周期、有限次数地密集检查官方群。
     *
     * 针对「扫码进群后重启宿主仍提示未加群、要试好几次才行」：
     * 用户刚进群时内核尚未把新群写进缓存，等缓存自然刷新可能要好几分钟。
     * 这里在进入任意页面（尤其是群聊）后，用 1.2 秒间隔连查 25 次（约 30 秒），
     * 配合 forceFetch 强制刷新，命中即注入。
     */
    private void startFastGateRetry(final de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam lpp) {
        if (sGroupPassed) {
            return;
        }
        if (!sFastRetryRunning.compareAndSet(false, true)) {
            return;
        }
        java.lang.Thread t = new java.lang.Thread(new java.lang.Runnable() {
            @Override
            public void run() {
                try {
                    for (int i = 0; i < 25; i++) {
                        if (sGroupPassed) {
                            return;
                        }
                        try {
                            java.lang.Thread.sleep(1200L);
                        } catch (java.lang.InterruptedException ie) {
                            return;
                        }
                        if (sGroupPassed) {
                            return;
                        }
                        java.lang.Boolean st = null;
                        try {
                            st = com.tencent.qqlitepro.http.QqKernel.queryOfficialGroupState(6000L);
                        } catch (java.lang.Throwable th) {
                            com.tencent.qqlitepro.util.Log.w("快速重试查询异常: " + th);
                        }
                        if (java.lang.Boolean.TRUE.equals(st)) {
                            com.tencent.qqlitepro.util.Log.i("官方群门禁: 快速重试第 " + (i + 1) + " 次命中，立即注入");
                            onGatePassed(lpp);
                            return;
                        }
                    }
                    com.tencent.qqlitepro.util.Log.i("官方群门禁: 快速重试 25 次仍未命中，转常规重校验");
                } finally {
                    sFastRetryRunning.set(false);
                }
            }
        }, "qqmax-gate-fast-retry");
        t.setDaemon(true);
        t.start();
    }

    private void catchUpLateInject() {
        try {
            com.tencent.qqlitepro.hook.ForceNoticeInjector.triggerForCurrentActivity();
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("强制公告晚注入补齐失败: " + th);
        }
        retryGlobalBulletinListener(0);
        try {
            new android.os.Handler(android.os.Looper.getMainLooper()).post(new com.tencent.qqlitepro.MainHook.AnonymousClass4());
        } catch (java.lang.Throwable th2) {
            com.tencent.qqlitepro.util.Log.w("会话列表晚注入补齐刷新失败: " + th2);
        }
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.MainHook$4, reason: invalid class name */
    class AnonymousClass4 implements java.lang.Runnable {
        AnonymousClass4() {
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                com.tencent.qqlitepro.hook.ChatCardInjector.refreshChatList();
            } catch (java.lang.Throwable unused) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* ==================== 2.0.0 扩展功能入口（原 QqMax125） ==================== */

    /** 设置入口是否已安装（幂等） */
    private static final java.util.concurrent.atomic.AtomicBoolean sQqmaxSettingsDone =
            new java.util.concurrent.atomic.AtomicBoolean(false);
    /** 功能 hook 是否已安装（幂等） */
    private static final java.util.concurrent.atomic.AtomicBoolean sQqmaxFunctionalDone =
            new java.util.concurrent.atomic.AtomicBoolean(false);

    /**
     * 安装 2.0.0 扩展功能的**设置入口**。
     *
     * 原为 qqmax/QqMax125.installSettings，收尾时合并到 MainHook，
     * 减少一层间接调用（历史上这层间接调用曾因异常被吞导致功能整体不装）。
     *
     * 只注册模块自有设置外壳的行（HomeRows + BasicRows）+ 返回导航，
     * 不往宿主 SettingsActivity 加分类。
     */
    private static void installQqmaxSettings(java.lang.ClassLoader cl) {
        try {
            com.tencent.qqlitepro.qqmax.HostCl.set(cl);
        } catch (Throwable ignored) {
        }
        if (!sQqmaxSettingsDone.compareAndSet(false, true)) {
            return;
        }
        try {
            com.tencent.qqlitepro.qqmax.HomeRows.install();
            com.tencent.qqlitepro.qqmax.BasicRows.install();
            com.tencent.qqlitepro.qqmax.BackNav.install();
            com.tencent.qqlitepro.util.Log.i("QQMax 2.0.0 设置行已装"
                    + "（HomeRows + BasicRows + BackNav）");
        } catch (Throwable t) {
            sQqmaxSettingsDone.set(false);
            com.tencent.qqlitepro.util.Log.e("QQMax 2.0.0 设置行安装失败: " + t);
        }
    }

    /**
     * 安装 2.0.0 扩展功能的**全部功能 hook**。
     *
     * 原为 qqmax/QqMax125.install。合并后行为不变：
     * 先确保设置入口已装，再调 EntryHooks.install。
     *
     * 关键改动：**不再有任何静默 return**。
     * 原实现若 FULL_DONE 被置位会静默跳过，导致功能整体不装且无日志
     * —— 这正是「图片预览发送/会话搜索没效果」的根因之一。
     * 现在每次调用都会打印当前状态，便于定位。
     */
    private static void installQqmaxFunctional(java.lang.ClassLoader cl) {
        try {
            com.tencent.qqlitepro.qqmax.HostCl.set(cl);
        } catch (Throwable ignored) {
        }
        installQqmaxSettings(cl);

        if (!sQqmaxFunctionalDone.compareAndSet(false, true)) {
            com.tencent.qqlitepro.util.Log.i(
                    "QQMax 2.0.0 功能 hook 已装过，跳过（幂等）");
            return;
        }
        com.tencent.qqlitepro.util.Log.i("QQMax 2.0.0 开始调用 EntryHooks.install");
        try {
            com.tencent.qqlitepro.qqmax.EntryHooks.install(cl);
            com.tencent.qqlitepro.util.Log.i("QQMax 2.0.0 功能 hook 已全部安装");
        } catch (Throwable t) {
            sQqmaxFunctionalDone.set(false);
            com.tencent.qqlitepro.util.Log.e("QQMax 2.0.0 功能 hook 安装失败: " + t
                    + "\n" + android.util.Log.getStackTraceString(t));
        }
    }

    private void retryLateInstalls() {
        java.lang.ClassLoader classLoader = sHostCl;
        if (classLoader == null) {
            return;
        }
        /*
         * ===== 2.0.0 扩展功能：全部功能 hook =====
         *
         * 挂在这里的原因：retryLateInstalls 只在门禁通过后由
         * Activity onResume 驱动，与模块其它功能 hook 的语义一致
         * （门禁未过时只有设置入口可见，功能不可用）。
         */
        try {
            com.tencent.qqlitepro.util.Log.i("QQMax 2.0.0 开始装载功能 hook");
            /* 原 QqMax125.install —— 已内联 */
            installQqmaxFunctional(classLoader);
            com.tencent.qqlitepro.util.Log.i("QQMax 2.0.0 功能 hook 装载完成");
        } catch (java.lang.Throwable tq) {
            com.tencent.qqlitepro.util.Log.e("QQMax 2.0.0 功能安装失败: " + tq);
        }
        try {
            if (!com.tencent.qqlitepro.hook.MediaPickerHook.isInstalled()) {
                com.tencent.qqlitepro.hook.MediaPickerHook.patch(classLoader);
            }
        } catch (java.lang.Throwable unused) {
        }
        try {
            if (!com.tencent.qqlitepro.hook.TranslateHook.isInstalled()) {
                com.tencent.qqlitepro.hook.TranslateHook.patch(classLoader);
            }
        } catch (java.lang.Throwable unused2) {
        }
        try {
            if (!com.tencent.qqlitepro.hook.AiSummaryHook.isInstalled()) {
                com.tencent.qqlitepro.hook.AiSummaryHook.patchSummarizeApi(classLoader);
            }
        } catch (java.lang.Throwable unused3) {
        }
        try {
            if (!com.tencent.qqlitepro.hook.AvatarHook.isInstalled()) {
                com.tencent.qqlitepro.hook.AvatarHook.patch(classLoader);
            }
        } catch (java.lang.Throwable unused4) {
        }
        try {
            if (!com.tencent.qqlitepro.hook.AddFriendVerifyHook.isInstalled()) {
                com.tencent.qqlitepro.hook.AddFriendVerifyHook.patch(classLoader);
            }
        } catch (java.lang.Throwable unused5) {
        }
        try {
            if (!com.tencent.qqlitepro.hook.QzoneDynamicHook.isInstalled()) {
                com.tencent.qqlitepro.hook.QzoneDynamicHook.patch(classLoader);
            }
        } catch (java.lang.Throwable unused6) {
        }
        try {
            if (com.tencent.qqlitepro.http.QqKernel.isGlobalBulletinListenerReady()) {
                return;
            }
            com.tencent.qqlitepro.http.QqKernel.registerGlobalBulletinListener();
        } catch (java.lang.Throwable unused7) {
        }
    }

    private void retryGlobalBulletinListener(int i) {
        try {
            if (com.tencent.qqlitepro.http.QqKernel.isGlobalBulletinListenerReady()) {
                return;
            }
            com.tencent.qqlitepro.http.QqKernel.registerGlobalBulletinListener();
            if (com.tencent.qqlitepro.http.QqKernel.isGlobalBulletinListenerReady()) {
                com.tencent.qqlitepro.util.Log.i("群公告数量限制 hook 已在第 " + (i + 1) + " 次尝试中安装成功");
                return;
            }
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("群公告数量限制 hook 重试异常: " + th);
        }
        if (i >= 7) {
            return;
        }
        try {
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new com.tencent.qqlitepro.MainHook$$ExternalSyntheticLambda2(this, i), 1500L);
        } catch (java.lang.Throwable unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$retryGlobalBulletinListener$0(int i) {
        retryGlobalBulletinListener(i + 1);
    }

    private void toastGateResult(java.lang.String str) {
        if (sStartupToastShown.compareAndSet(false, true)) {
            java.lang.Thread thread = new java.lang.Thread(new com.tencent.qqlitepro.MainHook$$ExternalSyntheticLambda5(str), "antirecall-gate-toast");
            thread.setDaemon(true);
            thread.start();
        }
    }

    /**
     * 「未加入官方群」专用提示：可重复弹出（10 秒节流）。
     *
     * 为什么不用 toastGateResult：
     * 那个方法用 sStartupToastShown 做「全进程只弹一次」的节流，
     * 而用户加群失败/退群/重试时需要再次看到提示，
     * 一次性节流会让提示彻底消失，看起来像模块坏了。
     */
    private void toastNotInGroupTip() {
        long now = java.lang.System.currentTimeMillis();
        if (now - sLastNotInGroupToastAt < 10000L) {
            return;
        }
        sLastNotInGroupToastAt = now;
        java.lang.Thread thread = new java.lang.Thread(
                new com.tencent.qqlitepro.MainHook$$ExternalSyntheticLambda5(NOT_IN_GROUP_TIP),
                "antirecall-gate-toast-nogroup");
        thread.setDaemon(true);
        thread.start();
    }

    static /* synthetic */ void lambda$toastGateResult$2(java.lang.String str) {
        for (int i = 0; i < 100; i++) {
            android.content.Context contextAppContext = com.tencent.qqlitepro.cache.MsgCache.appContext();
            if (contextAppContext != null) {
                if (contextAppContext.getApplicationContext() != null) {
                    contextAppContext = contextAppContext.getApplicationContext();
                }
                new android.os.Handler(android.os.Looper.getMainLooper()).post(new com.tencent.qqlitepro.MainHook$$ExternalSyntheticLambda4(contextAppContext, str));
                return;
            }
            try {
                java.lang.Thread.sleep(100L);
            } catch (java.lang.InterruptedException unused) {
                return;
            }
        }
        com.tencent.qqlitepro.util.Log.w("门禁提示 Toast 未弹出（Application Context 未就绪）: " + str);
    }

    static /* synthetic */ void lambda$toastGateResult$1(android.content.Context context, java.lang.String str) {
        try {
            android.widget.Toast.makeText(context, str, 1).show();
        } catch (java.lang.Throwable unused) {
        }
        toastUpdateNoticeIfOutdated(context);
    }

    private static void toastUpdateNoticeIfOutdated(android.content.Context context) {
        if (context == null || !sUpdateToastShown.compareAndSet(false, true)) {
            return;
        }
        java.lang.Thread thread = new java.lang.Thread(new com.tencent.qqlitepro.MainHook$$ExternalSyntheticLambda8(context), "antirecall-update-toast");
        thread.setDaemon(true);
        thread.start();
    }

    static /* synthetic */ void lambda$toastUpdateNoticeIfOutdated$4(android.content.Context context) {
        java.lang.String strFindNewerUpdateVersion = com.tencent.qqlitepro.hook.SettingsInjector.findNewerUpdateVersion(context);
        if (strFindNewerUpdateVersion == null || strFindNewerUpdateVersion.isEmpty()) {
            com.tencent.qqlitepro.util.Log.i("未发现高于已安装版本的版本更新公告，不提示更新");
            return;
        }
        java.lang.String str = "检测到新版本 " + strFindNewerUpdateVersion + "，请前往「增强模块设置 → 官方公告 → 版本更新日志」查看更新";
        com.tencent.qqlitepro.util.Log.i("版本更新提示: " + str);
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new com.tencent.qqlitepro.MainHook$$ExternalSyntheticLambda1(context, str), 4000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkGroupAndInstall(de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam loadPackageParam) {
        if (sGroupPassed) {
            return;
        }
        long jCurrentTimeMillis = java.lang.System.currentTimeMillis();
        if (jCurrentTimeMillis - sLastGateCheckAt >= GATE_CHECK_INTERVAL_MS && sGateChecking.compareAndSet(false, true)) {
            sLastGateCheckAt = jCurrentTimeMillis;
            java.lang.Thread thread = new java.lang.Thread(new com.tencent.qqlitepro.MainHook$$ExternalSyntheticLambda0(this, loadPackageParam), "antirecall-group-gate");
            thread.setDaemon(true);
            thread.start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$checkGroupAndInstall$5(de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam loadPackageParam) {
        try {
            if (!awaitHostReady(60000L)) {
                com.tencent.qqlitepro.util.Log.w("宿主初始化未完成，本轮门禁校验跳过（不判定结果，等下一次 onResume 重校验）");
                sLastGateCheckAt = 0L;
                sGateChecking.set(false);
                return;
            }
            /*
             * 宿主已就绪 → Context 一定可用。
             * 每轮都尝试读一次落盘记录（首次读到后 readGatePref 会直接放行，
             * 后续调用开销极小），确保「昨天加过群、今天重启」也能秒过。
             */
            try {
                com.tencent.qqlitepro.http.QqKernel.loadOfficialGroupCache();
            } catch (java.lang.Throwable ignored) {
            }
            java.lang.Boolean boolQueryOfficialGroupState = com.tencent.qqlitepro.http.QqKernel.queryOfficialGroupState(60000L);
            if (java.lang.Boolean.TRUE.equals(boolQueryOfficialGroupState)) {
                onGatePassed(loadPackageParam);
            } else if (java.lang.Boolean.FALSE.equals(boolQueryOfficialGroupState)) {
                com.tencent.qqlitepro.util.Log.i("官方群门禁未通过：未检测到官方群会话，仅保留设置入口，不注入任何功能 hook");
                recheckBeforeNotInGroupToast(loadPackageParam);
            } else {
                com.tencent.qqlitepro.util.Log.w("官方群门禁本轮无法判定（内核数据未就绪），等下一次 onResume 重校验");
                sLastGateCheckAt = 0L;
            }
        } catch (java.lang.Throwable th) {
            try {
                com.tencent.qqlitepro.util.Log.w("官方群门禁校验异常（不判定结果）: " + th);
                sLastGateCheckAt = 0L;
            } finally {
                sGateChecking.set(false);
            }
        }
    }

    private static boolean awaitHostReady(long j) {
        long jCurrentTimeMillis = java.lang.System.currentTimeMillis() + java.lang.Math.max(0L, j);
        while (true) {
            if (sHostAppReady && sFirstActivityResumed) {
                return true;
            }
            if (java.lang.System.currentTimeMillis() >= jCurrentTimeMillis) {
                return false;
            }
            try {
                java.lang.Thread.sleep(100L);
            } catch (java.lang.InterruptedException unused) {
                return false;
            }
        }
    }

    private void onGatePassed(de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam loadPackageParam) {
        /*
         * 必须原子化：现在有 4 条路径可能同时判定通过
         * （内核推送 / 快速重试 / 常规校验 / 手动刷新），
         * 不加 CAS 会重复执行整套注入（日志里出现过连续 3 次「门禁通过」）。
         */
        if (!sGatePassedOnce.compareAndSet(false, true)) {
            return;
        }
        sGroupPassed = true;
        /*
         * 复位启动提示标志：
         * 旧逻辑里如果先前弹过「未加入官方群」的提示，标志会永久为 true，
         * 导致用户真正加群通过后「已加入官方群聊」的提示永远不弹，
         * 看起来像「没识别到」。这里允许通过时再提示一次。
         */
        sStartupToastShown.set(false);
        /* 快速重试可以停了 */
        sFastRetryRunning.set(false);
        com.tencent.qqlitepro.util.Log.i("官方群门禁通过：已加入官方群，立即注入全部功能");
        com.tencent.qqlitepro.util.CrashLog.breadcrumb("官方群门禁通过，开始注入全部功能");
        /*
         * 落盘「已确认加入」记录（有效期 30 天）。
         * 万一此刻 Context 还没就绪（门禁可能在极早期触发），
         * 交给后台线程重试，确保下次重启能直接放行。
         */
        try {
            com.tencent.qqlitepro.http.QqKernel.persistOfficialGroupConfirmed();
        } catch (java.lang.Throwable ignored) {
        }

        /*
         * 「已加入官方群聊」提示受开关控制：
         * 用户加入群后通常不需要每次都弹这个提示，可在基础设置里关闭。
         *
         * 修复点：
         *   原来 catch 里无条件 toastGateResult(...)，
         *   一旦 Config 读取出问题（如早期 Context 为 null 抛 NPE），
         *   就会绕过开关照弹 —— 表现为"关了开关还是会提示"。
         *   现在 catch 里也遵守开关（读不到配置时按"关闭"处理更安全：
         *   用户明确关过就不该再弹）。
         */
        boolean toastOn = true;
        try {
            android.content.Context tc = sInstance != null ? sInstance.getAppCtxForToast() : null;
            if (tc != null) {
                toastOn = com.tencent.qqlitepro.util.Config.groupToastEnabled(tc);
            }
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("读取官方群提示开关失败，按已关闭处理: " + th);
            toastOn = false;
        }
        if (toastOn) {
            toastGateResult("已加入官方群聊，模块功能已生效");
        } else {
            com.tencent.qqlitepro.util.Log.i("官方群提示已关闭，跳过 toast");
        }
        try {
            handleLoadPackage(loadPackageParam);
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.e("官方群门禁通过后注入失败: " + th);
        }
        catchUpLateInject();
    }

    private void recheckBeforeNotInGroupToast(de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam loadPackageParam) {
        /* 用 (sGroupPassed) 判断，不再被 sStartupToastShown 永久挡住 */
        if (sGroupPassed) {
            return;
        }
        java.lang.Thread thread = new java.lang.Thread(new com.tencent.qqlitepro.MainHook$$ExternalSyntheticLambda3(this, loadPackageParam), "antirecall-gate-recheck");
        thread.setDaemon(true);
        thread.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$recheckBeforeNotInGroupToast$6(de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam loadPackageParam) {
        try {
            java.lang.Thread.sleep(GATE_CHECK_INTERVAL_MS);
            if (sGroupPassed) {
                return;
            }
            java.lang.Boolean boolQueryOfficialGroupState = null;
            try {
                if (awaitHostReady(60000L)) {
                    boolQueryOfficialGroupState = com.tencent.qqlitepro.http.QqKernel.queryOfficialGroupState(10000L);
                } else {
                    com.tencent.qqlitepro.util.Log.w("宿主初始化未完成，本轮门禁复核跳过（不判定结果）");
                }
            } catch (java.lang.Throwable th) {
                com.tencent.qqlitepro.util.Log.w("官方群门禁复核异常（不判定结果）: " + th);
            }
            if (java.lang.Boolean.TRUE.equals(boolQueryOfficialGroupState)) {
                onGatePassed(loadPackageParam);
            } else if (java.lang.Boolean.FALSE.equals(boolQueryOfficialGroupState)) {
                com.tencent.qqlitepro.util.Log.i("官方群门禁复核确认未加入：提示用户未加入官方群");
                toastNotInGroupTip();
            } else {
                com.tencent.qqlitepro.util.Log.w("官方群门禁复核无法判定（内核数据未就绪），不提示未加入，等下一次 onResume");
                sLastGateCheckAt = 0L;
            }
        } catch (java.lang.InterruptedException unused) {
        }
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.MainHook$5, reason: invalid class name */
    class AnonymousClass5 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass5() {
        }

        protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            android.content.Context context;
            try {
                if (methodHookParam.method == null || !"attachBaseContext".equals(methodHookParam.method.getName()) || (methodHookParam.thisObject instanceof android.app.Application)) {
                    if (methodHookParam.method != null && "onCreate".equals(methodHookParam.method.getName())) {
                        com.tencent.qqlitepro.MainHook.sHostAppReady = true;
                    }
                    if (methodHookParam.thisObject instanceof android.content.Context) {
                        context = (android.content.Context) methodHookParam.thisObject;
                    } else {
                        context = (methodHookParam.args == null || methodHookParam.args.length <= 0 || !(methodHookParam.args[0] instanceof android.content.Context)) ? null : (android.content.Context) methodHookParam.args[0];
                    }
                    if (context != null) {
                        com.tencent.qqlitepro.util.Status.reportInjected(context);
                        com.tencent.qqlitepro.MainHook.sStatusReportedByHook = true;
                    }
                }
            } catch (java.lang.Throwable th) {
                com.tencent.qqlitepro.util.Log.w("Application 状态上报异常: " + th);
            }
        }
    }

    private void hookApplicationForStatus(de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam loadPackageParam) {
        com.tencent.qqlitepro.MainHook.AnonymousClass5 anonymousClass5 = new com.tencent.qqlitepro.MainHook.AnonymousClass5();
        try {
            de.robv.android.xposed.XposedHelpers.findAndHookMethod(android.content.ContextWrapper.class, "attachBaseContext", new java.lang.Object[]{android.content.Context.class, anonymousClass5});
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("hook ContextWrapper.attachBaseContext 失败: " + th);
        }
        try {
            de.robv.android.xposed.XposedHelpers.findAndHookMethod(android.app.Application.class, "onCreate", new java.lang.Object[]{anonymousClass5});
        } catch (java.lang.Throwable th2) {
            com.tencent.qqlitepro.util.Log.w("hook Application.onCreate 失败: " + th2);
        }
        reportStatusFallback();
    }

    private void reportStatusFallback() {
        java.lang.Thread thread = new java.lang.Thread(new com.tencent.qqlitepro.MainHook$$ExternalSyntheticLambda7(), "antirecall-status-fallback");
        thread.setDaemon(true);
        thread.start();
    }

    static /* synthetic */ void lambda$reportStatusFallback$7() {
        for (int i = 0; i < 120; i++) {
            try {
                java.lang.Thread.sleep(500L);
                if (sStatusReportedByHook) {
                    return;
                }
                android.content.Context contextAppContext = com.tencent.qqlitepro.cache.MsgCache.appContext();
                if (contextAppContext != null) {
                    com.tencent.qqlitepro.util.Status.reportInjected(contextAppContext);
                    com.tencent.qqlitepro.util.Log.i("注入状态兜底上报成功（Application hook 未生效，改为轮询 currentApplication）");
                    return;
                }
            } catch (java.lang.InterruptedException unused) {
                return;
            }
        }
        com.tencent.qqlitepro.util.Log.w("注入状态兜底上报超时：60s 内未取到 Application Context");
    }

    private void loadCacheWhenReady() {
        /*
         * ===== 启动加速：整块移到后台线程 =====
         *
         * applyLoad 里做两件重活：
         *   1) MsgCache.load  —— 读历史撤回缓存文件
         *   2) PluginEngine.ensureLoaded —— 读插件目录 + 创建 Rhino JS 引擎
         * 实测这两步合计约 10 秒（实测日志：风控 2.3s 之后到下一步空了 10s）。
         *
         * 它们只影响"防撤回历史"和"插件"，与宿主首屏无关，
         * 放后台跑即可。
         */
        final android.content.Context contextAppContext =
                com.tencent.qqlitepro.cache.MsgCache.appContext();
        java.lang.Thread t = new java.lang.Thread(new java.lang.Runnable() {
            @Override
            public void run() {
                try {
                    java.lang.Thread.sleep(200L);
                } catch (java.lang.InterruptedException ignored) {
                }
                long _t = java.lang.System.currentTimeMillis();
                if (contextAppContext != null) {
                    applyLoad(contextAppContext);
                } else {
                    /* Context 未就绪：轮询等待（最多 30s） */
                    for (int i = 0; i < 60; i++) {
                        android.content.Context c =
                                com.tencent.qqlitepro.cache.MsgCache.appContext();
                        if (c != null) {
                            applyLoad(c);
                            break;
                        }
                        try {
                            java.lang.Thread.sleep(500L);
                        } catch (java.lang.InterruptedException ie) {
                            return;
                        }
                    }
                }
                com.tencent.qqlitepro.util.Log.i("启动耗时: 缓存+插件加载="
                        + (java.lang.System.currentTimeMillis() - _t) + "ms");
            }
        }, "qqmax-cache-load");
        t.setDaemon(true);
        t.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$loadCacheWhenReady$8() {
        for (int i = 0; i < 600; i++) {
            try {
                java.lang.Thread.sleep(100L);
                android.content.Context contextAppContext = com.tencent.qqlitepro.cache.MsgCache.appContext();
                if (contextAppContext != null) {
                    applyLoad(contextAppContext);
                    return;
                }
            } catch (java.lang.InterruptedException unused) {
                return;
            }
        }
    }

    private void applyLoad(android.content.Context context) {
        try {
            com.tencent.qqlitepro.cache.MsgCache.get().load(context);
            com.tencent.qqlitepro.util.Log.i("已加载历史撤回缓存");
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("加载缓存失败: " + th);
        }
        try {
            com.tencent.qqlitepro.plugin.PluginEngine.ensureLoaded(context);
        } catch (java.lang.Throwable th2) {
            com.tencent.qqlitepro.util.Log.w("插件引擎初始化失败: " + th2);
        }
        com.tencent.qqlitepro.util.Status.reportInjected(context);
    }
}
