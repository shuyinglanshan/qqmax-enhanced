package com.tencent.qqlitepro.ui;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.tencent.qqlitepro.util.Log;

/**
 * 分享群聊（全屏自建界面）。
 *
 * 两种分享方式：
 *   1) 复制文字 —— 沿用原有逻辑（群名/群号/加群链接拼装后复制到剪贴板）
 *   2) 发送邀请 —— 直接调用宿主原生「选择联系人 → 发群邀请」流程，
 *      由宿主接管选择页与发送，发完回调结果给本页显示完成状态
 *
 * 「发送邀请」的实现依据（逆向宿主 M2.5 得到）：
 *
 *   IContactRuntimeService.startFriendSelect(
 *       Fragment  fragment,          // 用它的 FragmentManager 弹选择页
 *       List      selected,          // 预选项（空=全新选择）
 *       List      excluded,          // 不可选项
 *       String    confirmText,       // 底部按钮文案
 *       int       requestCode,       // 群邀请用 2114454893
 *       int       arg1, arg2,        // 宿主传 1, 10
 *       Long      groupCode,         // 群号
 *       boolean   b1, b2,
 *       Function2<Boolean, List<FriendSelectData>, Unit> callback  // (isCancel, uidList)
 *   )
 *
 *   回调里 !isCancel 时，宿主自己的 GroupMemberVM 会：
 *     - 过滤掉 FriendSelectData.e == true 的项
 *     - 取 FriendSelectData.b（uid）列表
 *     - 调 IGroupService.inviteToGroup(groupCode, uids, IOperateCallback)
 *   结果 toast 由宿主负责（成功 / 非好友关系暂不可邀请 / 发送失败）。
 *
 * 本页只负责：给入口 + 展示状态，真正发送完全交给宿主。
 */
public final class ShareGroupPage {

    private static final int COLOR_BG = -15657960;
    private static final int COLOR_CARD = -14013129;
    private static final int COLOR_TITLE = -1;
    private static final int COLOR_SUB = -6709078;
    private static final int COLOR_ACCENT = -16737793;
    private static final int COLOR_HINT = -8355712;
    private static final int COLOR_OK = -11751600;
    private static final int COLOR_WARN = -23644;

    /** 宿主群邀请用的 requestCode（逆向 GroupMemberVM 得到） */
    private static final int REQUEST_CODE_INVITE = 2114454893;

    private ShareGroupPage() {
    }

    /**
     * 「复制文字」动作回调。
     * 因为复制是异步的（要先拉群详情），所以用回调把最终结果回传给界面，
     * 避免点一下就先显示"已复制"、实际失败了还显示成功。
     */
    public interface CopyAction {
        /**
         * @param done 完成后调用；true = 成功，false = 失败
         * @param msg  给用户看的说明
         */
        void run(ResultSink done);
    }

    /** 结果回传口 */
    public interface ResultSink {
        void finish(boolean ok, String msg);
    }

    /**
     * 打开分享页（带结果回传的复制动作）。
     *
     * @param fragment   左滑面板所属 Fragment（SettingFrame），用于宿主选择联系人
     * @param groupUin   群号
     * @param groupName  群名（可能为空，仅用于展示）
     * @param copyAction 「复制文字」的实际动作
     */
    public static void show(final Context ctx,
                            final Object fragment,
                            final long groupUin,
                            final String groupName,
                            final CopyAction copyAction) {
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
            title.setText("分享群聊");
            title.setTextSize(14f);
            title.setTextColor(COLOR_TITLE);
            title.setSingleLine(true);
            title.setEllipsize(android.text.TextUtils.TruncateAt.END);
            header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));

            TextView close = new TextView(ctx);
            close.setText("关闭");
            close.setTextSize(12.5f);
            close.setTextColor(COLOR_ACCENT);
            close.setGravity(17);
            close.setMinHeight(dp(ctx, 30));
            close.setPadding(dp(ctx, 9), dp(ctx, 2), dp(ctx, 9), dp(ctx, 2));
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

            /* 群信息卡 */
            LinearLayout info = new LinearLayout(ctx);
            info.setOrientation(1);
            GradientDrawable ibg = new GradientDrawable();
            ibg.setColor(COLOR_CARD);
            ibg.setCornerRadius(dp(ctx, 9));
            info.setBackground(ibg);
            int ip = dp(ctx, 9);
            info.setPadding(ip, ip, ip, ip);

            TextView name = new TextView(ctx);
            name.setText(groupName == null || groupName.trim().isEmpty()
                    ? "群聊" : groupName.trim());
            name.setTextSize(13f);
            name.setTextColor(COLOR_TITLE);
            name.setSingleLine(true);
            name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            info.addView(name);

            TextView uin = new TextView(ctx);
            uin.setText("群号 " + groupUin);
            uin.setTextSize(10.5f);
            uin.setTextColor(COLOR_HINT);
            uin.setPadding(0, dp(ctx, 2), 0, 0);
            info.addView(uin);

            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(-1, -2);
            ilp.topMargin = dp(ctx, 4);
            body.addView(info, ilp);

            /* 状态行 */
            final TextView status = new TextView(ctx);
            status.setText("请选择分享方式");
            status.setTextSize(11f);
            status.setTextColor(COLOR_HINT);
            status.setSingleLine(false);
            status.setMaxLines(3);
            status.setPadding(0, dp(ctx, 8), 0, dp(ctx, 4));
            body.addView(status);

            /* ---- 方式一：复制文字 ---- */
            body.addView(actionRow(ctx, "复制文字",
                    "生成「群名 / 群号 / 加群链接」并复制到剪贴板",
                    COLOR_ACCENT,
                    new android.view.View.OnClickListener() {
                        @Override
                        public void onClick(android.view.View v) {
                            try {
                                status.setTextColor(COLOR_HINT);
                                status.setText("正在生成分享文字…");
                                if (copyAction == null) {
                                    status.setTextColor(COLOR_WARN);
                                    status.setText("❌ 复制动作未提供");
                                    return;
                                }
                                copyAction.run(new ResultSink() {
                                    @Override
                                    public void finish(final boolean ok, final String msg) {
                                        postStatus(status,
                                                ok ? COLOR_OK : COLOR_WARN,
                                                ok ? ("✅ " + (msg == null
                                                        ? "已复制到剪贴板" : msg))
                                                   : ("❌ " + (msg == null
                                                        ? "复制失败" : msg)));
                                    }
                                });
                            } catch (Throwable t) {
                                status.setTextColor(COLOR_WARN);
                                status.setText("❌ 复制失败：" + t);
                            }
                        }
                    }), rowLp(ctx));

            /* ---- 方式二：发送邀请（宿主接管） ---- */
            body.addView(actionRow(ctx, "发送邀请",
                    "选择联系人，由 QQ 发出群邀请（发完会提示结果）",
                    COLOR_OK,
                    new android.view.View.OnClickListener() {
                        @Override
                        public void onClick(android.view.View v) {
                            /*
                             * 过渡处理（本轮优化）：
                             *
                             * 之前是 dismiss() 后固定 postDelayed 260ms 再调起，
                             * 体感上"闪一下 + 停顿"，很突兀。
                             *
                             * 现在：
                             *   1) 先把本页做成淡出（alpha 0 + 轻微缩放）
                             *   2) 用 OnDismissListener 精准等待 Window 真正移除
                             *   3) 立刻调起宿主的选人页（宿主自己有 nav 转场动画）
                             *   4) 不再用固定延时，避免多余空档
                             */
                            status.setTextColor(COLOR_HINT);
                            status.setText("正在打开 QQ 选人页…");
                            final Object frag = fragment;
                            final long uin = groupUin;

                            /* ① 淡出动画：让"关闭"看起来是过渡而不是瞬断 */
                            try {
                                if (outer != null && outer.animate() != null) {
                                    outer.animate()
                                            .alpha(0f)
                                            .scaleX(0.96f)
                                            .scaleY(0.96f)
                                            .setDuration(140L)
                                            .start();
                                    if (dialog.getWindow() != null) {
                                        android.view.Window w = dialog.getWindow();
                                        android.view.View decor = w.getDecorView();
                                        if (decor != null) {
                                            decor.animate()
                                                    .alpha(0f)
                                                    .setDuration(140L)
                                                    .start();
                                        }
                                    }
                                }
                            } catch (Throwable ignored) {
                            }

                            /* ② 在 dismiss 之后立刻调起，用 OnDismiss 精准衔接 */
                            final boolean[] launched = {false};
                            dialog.setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
                                @Override
                                public void onDismiss(android.content.DialogInterface d) {
                                    try {
                                        com.tencent.qqlitepro.hook.SettingsInjector.resetNavigationState();
                                        com.tencent.qqlitepro.hook.SettingsInjector.returnToMenuFromDialog();
                                    } catch (Throwable ignored) {
                                    }
                                    if (launched[0]) {
                                        return;
                                    }
                                    launched[0] = true;
                                    /*
                                     * 淡出动画 140ms，这里等它走完再调起，
                                     * 让两段动画自然衔接（不是"闪断"）。
                                     */
                                    new android.os.Handler(android.os.Looper.getMainLooper())
                                            .postDelayed(new Runnable() {
                                                @Override
                                                public void run() {
                                                    try {
                                                        boolean ok = startHostInvite(
                                                                ctx, frag, uin, null);
                                                        if (!ok) {
                                                            toast(ctx,
                                                                    "无法调起邀请：宿主接口不可用");
                                                        }
                                                    } catch (Throwable t) {
                                                        Log.w("发送邀请失败 " + t);
                                                        toast(ctx, "发送邀请失败：" + t);
                                                    }
                                                }
                                            }, 60L);
                                }
                            });

                            /* ③ 启动 dismiss（会触发上面的 OnDismiss） */
                            try {
                                dialog.dismiss();
                            } catch (Throwable ignored) {
                            }
                        }
                    }), rowLp(ctx));

            /* 说明 */
            TextView tip = new TextView(ctx);
            tip.setText("「发送邀请」使用 QQ 原生选择页与发送通道，"
                    + "对方会收到群邀请通知；被邀请人必须是好友。");
            tip.setTextSize(9.5f);
            tip.setTextColor(COLOR_HINT);
            tip.setLineSpacing(dp(ctx, 2), 1f);
            tip.setPadding(0, dp(ctx, 6), 0, 0);
            body.addView(tip);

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
        } catch (Throwable t) {
            Log.w("分享群聊页打开失败 " + t);
        }
    }

    /**
     * 调起宿主「选择联系人 → 发群邀请」。
     *
     * 完全沿用宿主自己的实现（IContactRuntimeService.startFriendSelect），
     * 选人页、发送、结果提示全部由宿主负责，我们只把状态回写到界面。
     *
     * @return true 表示已成功调起
     */
    private static boolean startHostInvite(final Context ctx,
                                           final Object fragment,
                                           final long groupUin,
                                           final TextView status) {
        try {
            if (fragment == null) {
                Log.w("发送邀请: fragment 为空，无法调起宿主选择页");
                return false;
            }
            /*
             * Fragment 必须是 androidx.fragment.app.Fragment 才能给宿主用。
             * 模块工程没引入 androidx 依赖，这里用类名 + 反射校验，
             * 避免直接引用 androidx.fragment.app.Fragment 造成编译失败。
             */
            if (isAndroidxFragment(fragment, ctx.getClassLoader())) {
                Log.i("发送邀请: fragment 类型校验通过 -> " + fragment.getClass().getName());
            } else {
                Log.w("发送邀请: fragment 类型不符 -> " + fragment.getClass().getName());
                postStatus(status, COLOR_WARN, "❌ 无法调起邀请：fragment 类型不符");
                return false;
            }
            final Object frag = fragment;

            /* 诊断：打印 Fragment 自身状态，便于判断是不是它不在前台 */
            try {
                Object added = de.robv.android.xposed.XposedHelpers
                        .callMethod(frag, "isAdded", new Object[0]);
                Object visible = de.robv.android.xposed.XposedHelpers
                        .callMethod(frag, "isVisible", new Object[0]);
                Object act = de.robv.android.xposed.XposedHelpers
                        .callMethod(frag, "getActivity", new Object[0]);
                Object fm = de.robv.android.xposed.XposedHelpers
                        .callMethod(frag, "getParentFragmentManager", new Object[0]);
                if (fm == null) {
                    fm = de.robv.android.xposed.XposedHelpers
                            .callMethod(frag, "getFragmentManager", new Object[0]);
                }
                Log.i("发送邀请: fragment 状态 added=" + added
                        + " visible=" + visible
                        + " activity=" + (act == null ? "null" : act.getClass().getName())
                        + " fm=" + (fm == null ? "null" : fm.getClass().getName()));
            } catch (Throwable t) {
                Log.w("发送邀请: 读取 fragment 状态失败 " + t);
            }

            /* 取 IContactRuntimeService：MobileQQ.sMobileQQ.peekAppRuntime()
             *         .getRuntimeService(IContactRuntimeService.class, "") */
            Object app = peekAppRuntime(ctx.getClassLoader());
            if (app == null) {
                Log.w("发送邀请: appRuntime 为空");
                return false;
            }
            ClassLoader cl = ctx.getClassLoader();
            Class<?> svcCls = Class.forName(
                    "com.tencent.qqnt.watch.contact.api.IContactRuntimeService", false, cl);
            Object svc = app.getClass()
                    .getMethod("getRuntimeService", Class.class, String.class)
                    .invoke(app, svcCls, "");
            if (svc == null) {
                Log.w("发送邀请: IContactRuntimeService 为空");
                return false;
            }

            /*
             * 先装好「结果捕获 hook」——这是真正可靠的路径。
             * 宿主返回的 Function2 在本场景下不可靠（见 installSelectResultHook 注释）。
             */
            installSelectResultHook(cl);

            /*
             * 组回调：Function2<Boolean, List<FriendSelectData>, Unit>
             * 作为兜底（如果 FragmentResult 恰好能通，就走这条）。
             */
            Class<?> fnCls = Class.forName("kotlin.jvm.functions.Function2", false, cl);
            final Object appRuntime = app;
            final android.content.Context appCtx = ctx;
            Object callback = java.lang.reflect.Proxy.newProxyInstance(
                    fnCls.getClassLoader(), new Class<?>[]{fnCls},
                    new java.lang.reflect.InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, java.lang.reflect.Method m,
                                             Object[] args) {
                            try {
                                if ("invoke".equals(m.getName())
                                        && args != null && args.length >= 2) {
                                    boolean isCancel = Boolean.TRUE.equals(args[0]);
                                    Object list = args[1];
                                    java.util.ArrayList<String> uids =
                                            new java.util.ArrayList<>();
                                    int total = 0;
                                    if (list instanceof java.util.List) {
                                        for (Object o : (java.util.List<?>) list) {
                                            if (o == null) continue;
                                            total++;
                                            try {
                                                Object ex = de.robv.android.xposed
                                                        .XposedHelpers.getObjectField(o, "e");
                                                if (Boolean.TRUE.equals(ex)) continue;
                                                Object uid = de.robv.android.xposed
                                                        .XposedHelpers.getObjectField(o, "b");
                                                if (uid != null) {
                                                    String u = String.valueOf(uid).trim();
                                                    if (!u.isEmpty()) uids.add(u);
                                                }
                                            } catch (Throwable ignored) {
                                            }
                                        }
                                    }
                                    Log.i("发送邀请: Function2 回调 cancel=" + isCancel
                                            + " 共" + total + " 人");
                                    /* 已有 hook 路径处理过就不再重复发送 */
                                    if (sPending == null) {
                                        return unitOf(fnCls.getClassLoader());
                                    }
                                    sPending = null;
                                    if (!isCancel && !uids.isEmpty()) {
                                        doInvite(appCtx, appRuntime, groupUin,
                                                uids, status);
                                    }
                                }
                            } catch (Throwable t) {
                                Log.w("发送邀请回调异常 " + t);
                            }
                            return unitOf(fnCls.getClassLoader());
                        }
                    });

            java.util.ArrayList<Object> selected = new java.util.ArrayList<>();
            java.util.ArrayList<Object> excluded = new java.util.ArrayList<>();

            /*
             * 找 startFriendSelect 方法并调用。
             * 参数顺序（逆向确认）：
             *   Fragment, List, List, String, int, int, int, Long, boolean, boolean, Function2
             */
            java.lang.reflect.Method target = null;
            for (java.lang.reflect.Method m : svcCls.getMethods()) {
                if (!"startFriendSelect".equals(m.getName())) {
                    continue;
                }
                Class<?>[] ps = m.getParameterTypes();
                if (ps.length == 11) {
                    target = m;
                    break;
                }
            }
            if (target == null) {
                Log.w("发送邀请: 未找到 startFriendSelect（11 参）");
                return false;
            }
            target.setAccessible(true);
            /*
             * 登记本次邀请：FriendSelectFragment.c0 被 hook 后从这里取上下文。
             */
            sPending = new PendingInvite(groupUin, app, ctx, status);
            target.invoke(svc,
                    frag,                                    // Fragment
                    selected,                                // forceSelectList
                    excluded,                                // ignoreList
                    "发送邀请",                               // buttonName
                    /*
                     * 参数语义（逆向 ContactRuntimeServiceImpl 确认，
                     * 不是 requestCode/arg1/arg2！）：
                     *   r15 → KEY_BUTTON_ICON_RES   按钮图标资源
                     *   r16 → CAN_CONFIRM_SIZE      达到几人才能点确认
                     *   r17 → KEY_MAX_SIZE          最多可选几人
                     * 之前把 r15 当 requestCode、r17 当"10"，
                     * 会让宿主把 1 当成图标资源 id、10 当成上限 —— 都不对。
                     */
                    Integer.valueOf(0),                      // buttonIconRes
                    Integer.valueOf(1),                      // canConfirmSize（至少选 1 人）
                    Integer.valueOf(50),                     // maxSize
                    java.lang.Long.valueOf(groupUin),        // ignoreGroup
                    java.lang.Boolean.TRUE,                  // isSupportFromGroup（可从群聊中选）
                    java.lang.Boolean.FALSE,                 // isSupportSelectGroup
                    callback);                               // Function2

            postStatus(status, COLOR_HINT, "已打开选人页，选择后点「发送邀请」");
            Log.i("分享群聊: 已调起宿主选人页 group=" + groupUin);
            return true;
        } catch (Throwable t) {
            Log.w("startHostInvite 失败 " + t);
            return false;
        }
    }

    /** 当前进行中的邀请任务（供 FriendSelectFragment hook 读取） */
    private static volatile PendingInvite sPending = null;

    /** 一次进行中的邀请 */
    static final class PendingInvite {
        final long groupUin;
        final Object appRuntime;
        /*
         * ===== 修复「选择会话后点发送没后续」=====
         *
         * 根因：这里原来用 WeakReference 同时持有 Context 和 TextView，
         * 而调起宿主选人页前我们**必须先 dismiss 自己的 Dialog**
         * （否则选人页被 Dialog 遮住看不见）。
         * Dialog 一关，那个 status TextView 就没人引用了，
         * 被 GC 回收后 alive() 立刻返回 false ——
         * 于是 c0 回调里所有分支都走进"视图已回收，放弃邀请"，
         * 邀请永远发不出去，界面上也看不到任何提示。
         *
         * 修复：改用 **Application Context（强引用，全局唯一不泄漏 Activity）**，
         * 发送流程不再依赖任何 View 存活；
         * status TextView 单独用弱引用，仅用于"界面还在时回写文字"，
         * 拿不到就只弹 Toast，不影响真正发送。
         */
        final android.content.Context appCtx;
        final java.lang.ref.WeakReference<TextView> statusRef;
        final long createdAt = System.currentTimeMillis();

        PendingInvite(long groupUin, Object appRuntime, Context ctx, TextView status) {
            this.groupUin = groupUin;
            this.appRuntime = appRuntime;
            android.content.Context ac = null;
            try {
                ac = ctx == null ? null : ctx.getApplicationContext();
            } catch (Throwable ignored) {
            }
            this.appCtx = ac != null ? ac : ctx;
            this.statusRef = new java.lang.ref.WeakReference<TextView>(status);
        }

        Context ctx() {
            return appCtx;
        }

        TextView status() {
            return statusRef.get();
        }

        /**
         * 是否可以继续发送。
         * 只要求有 Context —— Application Context 在整个进程生命周期内都有效，
         * 不会因为 Dialog 关闭而失效。
         */
        boolean alive() {
            return appCtx != null;
        }
    }

    /**
     * 安装「选人页结果」捕获 hook。
     *
     * ★ 为什么不用宿主返回的 Function2 回调 ★
     *   逆向 FriendSelectFragment 发现：
     *     startFriendSelect() 里注册 FragmentResultListener 用的是
     *       fragment.getParentFragmentManager().setFragmentResultListener(...)
     *     而 FriendSelectFragment 真正发结果走的是
     *       WatchPicElementExtKt.v2(this, requestKey, bundle)  → 它自己 FM 的 setFragmentResult
     *   当左滑面板的 SettingFrame 与选人页不在同一个 FM 实例下时
     *   （导航到独立 NavHost 目的地），监听器收不到结果 ——
     *   实测就是"点了发送什么回调都没有、也没真发出去"。
     *
     *   所以改成：直接 hook FriendSelectFragment 的 c0(List) 方法
     *   （"确认"按钮的落地点），在它执行时拿到选中列表，
     *   由我们自己去调 inviteToGroup。
     *   同时 hook 它的 onDestroy 以识别"用户取消返回"。
     */
    private static volatile boolean sResultHookInstalled = false;

    private static void installSelectResultHook(final ClassLoader cl) {
        if (sResultHookInstalled) {
            return;
        }
        try {
            Class<?> fsCls = Class.forName("com.tencent.qqnt.watch.fs.FriendSelectFragment",
                    false, cl);
            /* ① hook c0(List)：用户点「发送邀请」（确认） */
            java.lang.reflect.Method c0 = null;
            for (java.lang.reflect.Method m : fsCls.getDeclaredMethods()) {
                if ("c0".equals(m.getName())
                        && m.getParameterTypes().length == 1
                        && java.util.List.class.isAssignableFrom(m.getParameterTypes()[0])) {
                    c0 = m;
                    break;
                }
            }
            if (c0 != null) {
                c0.setAccessible(true);
                de.robv.android.xposed.XposedBridge.hookMethod(c0,
                        new de.robv.android.xposed.XC_MethodHook() {
                            @Override
                            protected void beforeHookedMethod(MethodHookParam param) {
                                try {
                                    PendingInvite p = sPending;
                                    if (p == null) {
                                        return;   /* 不是我们发起的 */
                                    }
                                    if (System.currentTimeMillis() - p.createdAt > 5 * 60_000L) {
                                        sPending = null;   /* 过期 */
                                        return;
                                    }
                                    Object arg = param.args == null ? null : param.args[0];
                                    java.util.ArrayList<String> uids =
                                            new java.util.ArrayList<>();
                                    int total = 0;
                                    if (arg instanceof java.util.List) {
                                        for (Object o : (java.util.List<?>) arg) {
                                            if (o == null) continue;
                                            total++;
                                            try {
                                                Object ex = de.robv.android.xposed
                                                        .XposedHelpers.getObjectField(o, "e");
                                                if (Boolean.TRUE.equals(ex)) continue;
                                                Object uid = de.robv.android.xposed
                                                        .XposedHelpers.getObjectField(o, "b");
                                                if (uid != null) {
                                                    String u = String.valueOf(uid).trim();
                                                    if (!u.isEmpty()) uids.add(u);
                                                }
                                            } catch (Throwable ignored) {
                                            }
                                        }
                                    }
                                    Log.i("发送邀请: 捕获选人结果 共" + total
                                            + " 人，有效" + uids.size() + " 人");
                                    sPending = null;
                                    if (uids.isEmpty()) {
                                        if (!p.alive()) {
                                            return;   /* 视图已回收，放弃 */
                                        }
                                        toast(p.ctx(), "未选择有效联系人");
                                        return;
                                    }
                                    if (!p.alive()) {
                                        return;
                                    }
                                    doInvite(p.ctx(), p.appRuntime, p.groupUin,
                                            uids, p.status());
                                } catch (Throwable t) {
                                    Log.w("捕获选人结果失败 " + t);
                                }
                            }
                        });
                Log.i("发送邀请: 已 hook FriendSelectFragment.c0（结果捕获）");
            } else {
                Log.w("发送邀请: 未找到 FriendSelectFragment.c0(List)");
            }

            /* ② hook onDestroy：识别取消（没点确认直接返回） */
            try {
                java.lang.reflect.Method od = fsCls.getDeclaredMethod("onDestroy");
                od.setAccessible(true);
                de.robv.android.xposed.XposedBridge.hookMethod(od,
                        new de.robv.android.xposed.XC_MethodHook() {
                            @Override
                            protected void afterHookedMethod(MethodHookParam param) {
                                try {
                                    PendingInvite p = sPending;
                                    if (p == null) {
                                        return;
                                    }
                                    /* c0 已消费则 sPending 已被置空，这里只剩"取消" */
                                    sPending = null;
                                    Log.i("发送邀请: 用户取消（选人页关闭）");
                                    if (p.alive()) {
                                        postStatus(p.status(), COLOR_HINT, "已取消邀请");
                                    }
                                } catch (Throwable ignored) {
                                }
                            }
                        });
                Log.i("发送邀请: 已 hook FriendSelectFragment.onDestroy（取消识别）");
            } catch (Throwable t) {
                Log.w("发送邀请: hook onDestroy 失败 " + t);
            }

            sResultHookInstalled = true;
        } catch (Throwable t) {
            Log.w("installSelectResultHook 失败 " + t);
        }
    }

    /**
     * 真正发送群邀请（等价于宿主 GroupMemberVM$handleIntent$4$1$1 的做法）。
     *
     *   IGroupService.inviteToGroup(long groupCode, ArrayList<String> uids,
     *                               IOperateCallback cb)
     *
     * 回调 code：
     *   0    → 邀请成功（宿主会 toast「邀请成功」）
     *   1289 → 非好友关系，暂不可邀请
     *   其它 → 邀请发送失败
     */
    private static void doInvite(final Context ctx,
                                 final Object appRuntime,
                                 final long groupUin,
                                 final java.util.ArrayList<String> uids,
                                 final TextView status) {
        try {
            ClassLoader cl = ctx.getClassLoader();
            /* 取 IGroupService */
            Class<?> kernelSvcCls = Class.forName(
                    "com.tencent.qqnt.kernel.api.IKernelService", false, cl);
            Object kernelSvc = appRuntime.getClass()
                    .getMethod("getRuntimeService", Class.class, String.class)
                    .invoke(appRuntime, kernelSvcCls, "");
            if (kernelSvc == null) {
                Log.w("发送邀请: IKernelService 为空");
                postStatus(status, COLOR_WARN, "❌ 邀请失败：宿主服务不可用");
                return;
            }
            Class<?> groupSvcCls = Class.forName(
                    "com.tencent.qqnt.kernel.api.IGroupService", false, cl);
            Object groupSvc = kernelSvc.getClass().getMethod("getGroupService")
                    .invoke(kernelSvc);
            if (groupSvc == null) {
                Log.w("发送邀请: IGroupService 为空");
                postStatus(status, COLOR_WARN, "❌ 邀请失败：群服务不可用");
                return;
            }

            /* 组 IOperateCallback 回调，拿发送结果 */
            Class<?> cbCls = Class.forName(
                    "com.tencent.qqnt.kernel.nativeinterface.IOperateCallback", false, cl);
            Object cb = java.lang.reflect.Proxy.newProxyInstance(
                    cbCls.getClassLoader(), new Class<?>[]{cbCls},
                    new java.lang.reflect.InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, java.lang.reflect.Method m,
                                             Object[] args) {
                            try {
                                if ("onResult".equals(m.getName())
                                        && args != null && args.length >= 2) {
                                    int code = args[0] instanceof Number
                                            ? ((Number) args[0]).intValue() : -1;
                                    String msg = args[1] == null
                                            ? "" : String.valueOf(args[1]);
                                    String text;
                                    int color;
                                    if (code == 0) {
                                        text = "✅ 邀请已发出（" + uids.size() + " 人）";
                                        color = COLOR_OK;
                                    } else if (code == 1289) {
                                        /* 宿主专门列出的错误码 */
                                        text = "❌ 非好友关系，暂不可邀请";
                                        color = COLOR_WARN;
                                    } else if (code == 1286) {
                                        /* 实测常见：对方已在群内 或 不满足邀请条件 */
                                        text = "❌ 邀请未成功(1286)：对方可能已在群内，"
                                                + "或当前条件不允许邀请";
                                        color = COLOR_WARN;
                                    } else if (code == 1287) {
                                        text = "❌ 邀请失败(1287)：群成员已满或对方拒绝邀请";
                                        color = COLOR_WARN;
                                    } else if (code == 1291) {
                                        text = "❌ 邀请失败(1291)：该群不允许邀请";
                                        color = COLOR_WARN;
                                    } else {
                                        text = "❌ 邀请失败(" + code + ")"
                                                + (msg.isEmpty() ? "" : "：" + msg);
                                        color = COLOR_WARN;
                                    }
                                    postStatus(status, color, text);
                                    Log.i("发送邀请: 结果 code=" + code + " msg=" + msg);
                                    /* 复用宿主自己的提示样式，用户能看到 */
                                    toast(ctx, text);
                                }
                            } catch (Throwable ignored) {
                            }
                            return null;
                        }
                    });

            /* 找 inviteToGroup(long, ArrayList, IOperateCallback) */
            java.lang.reflect.Method invite = null;
            for (java.lang.reflect.Method m : groupSvc.getClass().getMethods()) {
                if (!"inviteToGroup".equals(m.getName())) {
                    continue;
                }
                Class<?>[] ps = m.getParameterTypes();
                if (ps.length == 3
                        && (ps[0] == java.lang.Long.TYPE || ps[0] == java.lang.Long.class)
                        && java.util.List.class.isAssignableFrom(ps[1])) {
                    invite = m;
                    break;
                }
            }
            if (invite == null) {
                Log.w("发送邀请: 未找到 IGroupService.inviteToGroup");
                postStatus(status, COLOR_WARN, "❌ 邀请失败：接口不存在");
                return;
            }
            invite.setAccessible(true);
            Log.i("发送邀请: 调用 inviteToGroup group=" + groupUin
                    + " uids=" + uids);
            postStatus(status, COLOR_HINT, "正在发送邀请…");
            invite.invoke(groupSvc, java.lang.Long.valueOf(groupUin), uids, cb);
        } catch (Throwable t) {
            Log.w("doInvite 失败 " + t);
            postStatus(status, COLOR_WARN, "❌ 邀请失败：" + t);
        }
    }

    /** 取 kotlin.Unit.INSTANCE */
    private static Object unitOf(ClassLoader cl) {
        try {
            Class<?> unitCls = Class.forName("kotlin.Unit", false, cl);
            return unitCls.getField("INSTANCE").get(null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * 判断对象是否为 androidx.fragment.app.Fragment 子类（沿继承链检查类名）。
     * 模块工程未引入 androidx 依赖，只能用类名判断。
     */
    private static boolean isAndroidxFragment(Object o, ClassLoader cl) {
        if (o == null) {
            return false;
        }
        try {
            Class<?> base = Class.forName("androidx.fragment.app.Fragment", false, cl);
            return base.isInstance(o);
        } catch (Throwable ignored) {
        }
        /* 兜底：沿继承链看类名 */
        try {
            for (Class<?> c = o.getClass(); c != null && c != Object.class;
                 c = c.getSuperclass()) {
                if ("androidx.fragment.app.Fragment".equals(c.getName())) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /**
     * 取 AppRuntime（等价于宿主里的 MobileQQ.sMobileQQ.peekAppRuntime()）。
     */
    private static Object peekAppRuntime(ClassLoader cl) {
        try {
            Class<?> mobileQQ = Class.forName("mqq.app.MobileQQ", false, cl);
            Object inst = mobileQQ.getField("sMobileQQ").get(null);
            if (inst == null) {
                return null;
            }
            return inst.getClass().getMethod("peekAppRuntime").invoke(inst);
        } catch (Throwable t) {
            Log.w("peekAppRuntime 失败 " + t);
            return null;
        }
    }

    private static void postStatus(final TextView tv, final int color, final String text) {
        if (tv == null) {
            return;
        }
        tv.post(new Runnable() {
            @Override
            public void run() {
                try {
                    tv.setTextColor(color);
                    tv.setText(text);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    /* ---------- 小工具 ---------- */

    private static android.view.View actionRow(Context ctx, String title, String desc,
                                               int color,
                                               android.view.View.OnClickListener l) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(1);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_CARD);
        bg.setCornerRadius(dp(ctx, 9));
        box.setBackground(bg);
        int p = dp(ctx, 9);
        box.setPadding(p, p, p, p);

        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextSize(13f);
        t.setTextColor(color);
        t.setSingleLine(true);
        box.addView(t);

        TextView d = new TextView(ctx);
        d.setText(desc);
        d.setTextSize(10f);
        d.setTextColor(COLOR_SUB);
        d.setMaxLines(2);
        d.setPadding(0, dp(ctx, 2), 0, 0);
        box.addView(d);

        box.setClickable(true);
        box.setOnClickListener(l);
        return box;
    }

    private static LinearLayout.LayoutParams rowLp(Context ctx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(ctx, 6);
        return lp;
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
