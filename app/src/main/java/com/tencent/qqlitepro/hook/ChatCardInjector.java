package com.tencent.qqlitepro.hook;

import android.app.Activity;
import android.view.ViewGroup;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import de.robv.android.xposed.XposedHelpers;

/**
 * 【已精简】原「会话列表卡片注入」实现已整体移除。
 *
 * ============================ 变更说明 ============================
 *
 * 历史上的 ChatCardInjector 负责把「邮箱卡 / 临时会话卡」注入宿主的会话列表
 * （RecyclerView）。它通过 hook ChatsListAdapter 的
 * getItemCount / getItem / getItemViewType / onBindViewHolder / submitList，
 * 在宿主数据之外"虚拟插入"额外的 item。
 *
 * 这条路走不通，原因是宿主实现语义：
 *
 *   // 反编译 com.tencent.qqnt.chats.core.adapter.ChatsListAdapter（M2.5）
 *   public BaseChatItem f(int position) {
 *       return super.getItem(position);          // = currentList.get(position)
 *   }
 *   public int getItemViewType(int position) {
 *       return ...b(f(position));                // 同样按 position 直取
 *   }
 *   public void k(BaseChatViewHolder h, int position) {
 *       h.e(f(position));                        // bind 也是 position 直取
 *   }
 *   // 身份判定（AsyncListDiffer 用）
 *   public long id() { return this.b; }          // b = 构造参数 chatUid(long)
 *   public boolean b(newItem) { return this.b == newItem.b && ...; }
 *
 * 也就是说 position 就是 currentList 下标，身份键是 long 型 chatUid。
 * "虚拟插入 + 改写 position" 与这套语义天然冲突：
 * 只要数据源与映射表有一帧不同步，就会出现
 *   - 卡片重复（拿错 item）
 *   - 预览/未读数串位
 *   - 未读数清不掉（占位 item 带着真实会话的 unread）
 * 在「退出重进 / 反复进出会话 / 后台恢复」等重入场景下无法稳定收敛。
 *
 * ============================ 现在的策略 ============================
 *
 * 模块只保留「临时会话数据获取」能力（见 QqKernel 的 tempChat* API）：
 *   tempChatSnapshot()   取临时会话快照
 *   tempChatItemFor(uid) 构造单条宿主 item
 *   tempChatUnread(uid) / markTempChatRead(uid)
 *   registerTempChat(...) 等
 *
 * 列表展示交给插件：用户在「插件管理」导入
 *   QQMax_TempChat.js
 * 即可自行 hook 列表、按自己的方式展示临时会话。
 * 插件可随时启停/删除，不影响模块主体稳定性。
 *
 * 本类现在只剩若干与卡片无关的通用工具方法（活动枚举、主列表 RV 引用等）。
 */
public final class ChatCardInjector {

    /** 主会话列表的 RecyclerView（由历史代码缓存，供其它功能定位使用） */
    private static volatile ViewGroup sMainRecyclerView;

    private ChatCardInjector() {
    }

    /* ==================== 通用工具（与卡片无关） ==================== */

    /**
     * 供其它 hook 取一个**可用于显示 Dialog** 的存活 Activity。
     *
     * 修复 BadTokenException：
     * 旧实现只判断 !isFinishing()，但处于「已 destroy 但未 finishing」、
     * 或窗口尚未 attach 的 Activity 同样会让 Dialog.show() 抛
     *   Unable to add window -- token ... is not valid
     * 必须同时满足：未 finishing、未 destroyed、已 attach 窗口。
     */
    public static android.app.Activity anyActivityPublic() {
        try {
            List<Activity> list = allActivities();
            if (list == null) {
                return null;
            }
            /* 先找完全可用的 */
            for (Activity a : list) {
                if (isUsableForDialog(a)) {
                    return a;
                }
            }
            /* 退一步：至少没在销毁中 */
            for (Activity a : list) {
                if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                    return a;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** Activity 是否可以直接用来 show Dialog */
    private static boolean isUsableForDialog(Activity a) {
        try {
            if (a == null || a.isFinishing()) return false;
            if (android.os.Build.VERSION.SDK_INT >= 17 && a.isDestroyed()) return false;
            /* 窗口必须已经 attach，否则 token 无效 */
            return a.getWindow() != null && a.getWindow().getDecorView() != null
                    && a.getWindow().getDecorView().getWindowToken() != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static List<Activity> allActivities() {
        ArrayList<Activity> out = new ArrayList<Activity>();
        try {
            Method m = Class.forName("android.app.ActivityThread")
                    .getMethod("currentActivityThread", new Class[0]);
            m.setAccessible(true);
            Object thread = m.invoke(null, new Object[0]);
            if (thread == null) {
                return out;
            }
            Object acts = XposedHelpers.getObjectField(thread, "mActivities");
            if (acts instanceof Map) {
                Iterator it = ((Map) acts).values().iterator();
                while (it.hasNext()) {
                    try {
                        Object rec = it.next();
                        Object a = XposedHelpers.getObjectField(rec, "activity");
                        if (a instanceof Activity) {
                            out.add((Activity) a);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    /** 主会话列表 RecyclerView（可能为 null） */
    public static Object mainRecyclerView() {
        return sMainRecyclerView;
    }

    /* ==================== 兼容空实现 ==================== */
    /*
     * 以下方法原来承担卡片注入/刷新职责，现已无实际行为。
     * 保留空实现是为了不改动其它模块的调用点，降低改动风险。
     */

    /** 卡片已移除，无需刷新（保留空实现） */
    public static void refreshChatList() {
    }

    /** 卡片已移除，无需失效缓存（保留空实现） */
    public static void invalidatePlanCache() {
    }

    /**
     * 「QQ邮箱功能」开关切换时调用。
     *
     * 会话卡片渲染已移除，现在这个开关的实际作用点只剩「邮件轮询」：
     *   开 → 立刻 ensurePolling 开始收件检查
     *   关 → 立刻 stopPolling 并清掉未读提示
     * 之前这里是空实现，所以开关点了没反应（要重启宿主才生效）。
     */
    public static void setMailEnabled(boolean z) {
        try {
            android.content.Context ctx =
                    com.tencent.qqlitepro.cache.MsgCache.appContext();
            if (z) {
                com.tencent.qqlitepro.mail.QqMailManager.ensurePolling(ctx);
                com.tencent.qqlitepro.util.Log.i("QQ邮箱: 已开启（轮询已启动）");
            } else {
                com.tencent.qqlitepro.mail.QqMailManager.stopPolling();
                com.tencent.qqlitepro.util.Log.i("QQ邮箱: 已关闭（轮询已停止）");
            }
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("QQ邮箱开关切换失败: " + t);
        }
    }

    /** Activity 暂停菜单相关 hook 已移除（保留空实现） */
    public static void installActivityPauseMenuDismiss(java.lang.ClassLoader cl) {
    }

    /** 卡片渲染已停用，patch 不再安装任何 hook */
    public static void patch(java.lang.ClassLoader classLoader) {
    }

    /** 临时会话卡片渲染开关（已关闭） */
    public static final boolean CARD_RENDER_ENABLED = false;

    /* ==================== 邮箱卡片注入（置顶） ==================== */

    private static volatile boolean sMailCardHooked = false;
    /** 邮箱卡片占位 uid（不会与真实会话冲突） */
    private static final String MAIL_CARD_UID = "qqmax_mail_card";

    /**
     * 把「QQ 邮箱」卡片注入到会话列表顶部。
     *
     * ===== 为什么用 submitList 而不是改写 position =====
     * 逆向宿主 ChatsListAdapter 确认：
     *   f(position)          = currentList.get(position)
     *   getItemViewType(pos) = ...b(f(position))
     *   k(holder, pos)       = holder.e(f(position))
     * 也就是 position 就是 currentList 下标、身份键是 long chatUid。
     * "虚拟插入 + 改写 position" 与这套语义冲突，会导致卡片重复/预览串位。
     *
     * 因此改为在 submitList 阶段把邮箱 item **真正写进数据源**，
     * 这样 position 天生对齐，宿主渲染完全正常。
     */
    public static void installMailCardHook(final java.lang.ClassLoader cl) {
        if (sMailCardHooked) {
            return;
        }
        try {
            java.lang.Class<?> adapterCls = java.lang.Class.forName(
                    "com.tencent.qqnt.chats.core.adapter.ChatsListAdapter",
                    false, cl);
            boolean ok = false;
            /*
             * ===== hook 哪个方法（MCP 逆向 M2.5 确认） =====
             *
             * 宿主有三个相关方法：
             *
             *   submitList(List r4)                      ← 薄包装，**args[0] 实测为 null**
             *       m(r4, false);
             *       ...
             *       super.submitList(i(r5), new a(this, r0));
             *
             *   m(List, boolean)                         ← 真正接收数据
             *   submitList(List, Runnable)               ← 最终交给 ListAdapter
             *
             * 实测（本机日志）：
             *   W 邮箱卡片: args[0] 不是 List，实际类型=null argCount=1
             * 说明 hook submitList(List) 拿不到数据 —— 它是空壳。
             *
             * 因此改为优先 hook **m(List, boolean)**（数据最原始），
             * 其次 submitList(List, Runnable)。两者都拿不到再退回单参版本。
             */
            java.lang.reflect.Method target = null;
            String targetDesc = null;
            java.lang.reflect.Method fallback = null;
            for (java.lang.reflect.Method mm : adapterCls.getDeclaredMethods()) {
                java.lang.Class<?>[] ps = mm.getParameterTypes();
                String mn = mm.getName();
                /* 首选：m(List, boolean) */
                if ("m".equals(mn) && ps.length == 2
                        && java.util.List.class.isAssignableFrom(ps[0])
                        && ps[1] == Boolean.TYPE) {
                    target = mm;
                    targetDesc = "m(List, boolean)";
                    break;
                }
                /* 次选：submitList(List, Runnable) */
                if ("submitList".equals(mn) && ps.length == 2
                        && java.util.List.class.isAssignableFrom(ps[0])) {
                    if (target == null) {
                        target = mm;
                        targetDesc = "submitList(List, Runnable)";
                    }
                }
                /* 兜底记录：submitList(List) */
                if ("submitList".equals(mn) && ps.length == 1
                        && java.util.List.class.isAssignableFrom(ps[0])) {
                    fallback = mm;
                }
            }
            if (target == null) {
                target = fallback;
                targetDesc = "submitList(List) [兜底]";
            }
            if (target != null) {
                final String desc = targetDesc;
                de.robv.android.xposed.XposedBridge.hookMethod(target,
                        new de.robv.android.xposed.XC_MethodHook() {
                            @Override
                            protected void beforeHookedMethod(MethodHookParam param) {
                                try {
                                    sMailAdapterRef = param.thisObject;
                                    injectMailCard(param);
                                } catch (Throwable ignored) {
                                }
                            }
                        });
                com.tencent.qqlitepro.util.Log.i(
                        "邮箱卡片: 已 hook " + desc);

            /*
             * ===== onBindViewHolder：给邮箱卡片挂头像 + 点击拦截 =====
             *
             * 这是**唯一**的挂载点。先在 OnRecentContactItemListener.a 上做过
             * hook，但宿主注册的是它的子类实例，虚分派会绕过基类 hook；
             * 而在 View 层直接挂监听器不依赖任何宿主动态分派，最稳。
             */
            try {
                for (java.lang.reflect.Method bm : adapterCls.getDeclaredMethods()) {
                    String bn = bm.getName();
                    /* 宿主：k(BaseChatViewHolder,int) / l(BaseChatViewHolder,int,List) */
                    if (!"k".equals(bn) && !"l".equals(bn)) {
                        continue;
                    }
                    Class<?>[] bps = bm.getParameterTypes();
                    if (bps.length < 2 || bps[1] != Integer.TYPE) {
                        continue;
                    }
                    de.robv.android.xposed.XposedBridge.hookMethod(bm,
                            new de.robv.android.xposed.XC_MethodHook() {
                                @Override
                                protected void afterHookedMethod(MethodHookParam param) {
                                    try {
                                        Object holder = param.args[0];
                                        int pos = ((Integer) param.args[1]).intValue();
                                        Object adapter = param.thisObject;
                                        Object item = de.robv.android.xposed.XposedHelpers
                                                .callMethod(adapter, "getItem", pos);
                                        if (item == null) return;
                                        tryAttachMailCard(item, holder);
                                        /*
                                         * 会话项左滑手势：打开「增强模块设置」快捷入口。
                                         *
                                         * 手表版宿主**没有** SwipeMenuLayout（MCP 逆向确认），
                                         * 但用户希望能像手机版那样左滑出操作。
                                         * 这里自己给 itemView 挂一个左滑手势识别：
                                         * 左滑超过阈值即在左侧浮出一个「设置」按钮。
                                         */
                                        Object iv = de.robv.android.xposed.XposedHelpers
                                                .getObjectField(holder, "itemView");
                                        if (iv instanceof android.view.View) {
                                            SwipeSettingsOverlay
                                                    .attach((android.view.View) iv);
                                        }
                                    } catch (Throwable ignored) {
                                    }
                                }
                            });
                    com.tencent.qqlitepro.util.Log.i(
                            "邮箱卡片: 已 hook adapter." + bn + "（View 点击拦截）");
                }
            } catch (Throwable t) {
                com.tencent.qqlitepro.util.Log.w("邮箱卡片: hook bind 失败 " + t);
            }

                ok = true;
            } else {
                com.tencent.qqlitepro.util.Log.w(
                        "邮箱卡片: 未找到可 hook 的列表提交方法");
            }
            com.tencent.qqlitepro.util.Log.i("邮箱卡片: submitList 注入 hook "
                    + (ok ? "已安装" : "未找到目标方法"));
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("邮箱卡片: hook 失败 " + t);
        }
    }

    /** 在提交的列表里插入（或移除）邮箱卡片 */
    @SuppressWarnings("unchecked")

    /**
     * 判断这个卡片注入后会不会让宿主崩溃。
     *
     * 风险来源见调用处注释：宿主 getItemViewType 走
     * RecentBuilderFactoryProvider → builder.b(item)，
     * 未知样式会落到 BlankBuilderFactory.b() 抛 NotImplementedError。
     *
     * 做法：直接反射拿宿主的 ChatsListAdapter 实例和它的 builder，
     * 对卡片试算一次 viewType；抛异常即判定不安全。
     */
    /**
     * 判断这张卡能不能安全注入 —— **方案 B：直接判 style**。
     *
     * ============ 逆向宿主的结论（MCP 实测 M2.5） ============
     *
     * 1) ChatsListAdapter.getItemViewType(pos):
     *        return RecentBuilderFactoryProvider.a(this.j).b(f(pos));
     *
     *    this.j = ChatsListBuilder.d()，是**列表样式**，与 item 内容无关。
     *
     * 2) RecentBuilderFactoryProvider.<clinit> 只注册了两个样式：
     *        d.put("0",  WatchRecentBuilderFactory.class);
     *        d.put("-1", BlankBuilderFactory.class);      ← 未知样式的兜底
     *
     *    a(style) 查不到就退到 key=-1，也就是 BlankBuilderFactory。
     *
     * 3) BlankBuilderFactory.b(item):
     *        throw new NotImplementedError("An operation is not implemented");
     *    —— 无条件抛异常，宿主进程直接闪退。
     *
     * 4) 各 Builder 的实际 style 值：
     *        HiddenChatsListBuilder          → 0   ✅ 有 WatchRecentBuilderFactory
     *        TroopHelperChatsListBuilder     → 1   ❌ 落到 BlankBuilderFactory
     *        MiniAioChatsListBuilder         → 18  ❌ 落到 BlankBuilderFactory
     *        NotifyServicesChatsListBuilder  → 20  ❌ 落到 BlankBuilderFactory
     *
     *    也就是说：**style != 0 时，任何 item（包括宿主自己的）都会崩**，
     *    与我们注入什么内容无关 —— 这类页面本来就不该被注入。
     *
     * 5) ChatsListAdapter.f(pos) 里有一句
     *        (RecentContactChatItem) super.getItem(pos)
     *    是 checkcast。注入对象类型不符会抛 ClassCastException。
     *
     * ============ 本方法的判定 ============
     *
     *   闸门 1：卡片必须是 RecentContactChatItem 实例（防上面的 checkcast）
     *   闸门 2：当前列表 style 必须是 0（这是根本性的安全条件）
     *
     * 任一不满足就放弃注入 —— 宁可列表里没有邮箱卡片，
     * 也不能让宿主在群助手 / 小程序 / 通知服务等页面闪退。
     */
    private static boolean isSafeToInject(Object card) {
        if (card == null) {
            return false;
        }

        /* ---------- 闸门 1：类型必须是 RecentContactChatItem ---------- */
        boolean okType = false;
        try {
            Class<?> c = card.getClass();
            while (c != null && c != java.lang.Object.class) {
                if (ITEM_CLS.equals(c.getName())) {
                    okType = true;
                    break;
                }
                c = c.getSuperclass();
            }
        } catch (Throwable ignored) {
            okType = false;
        }
        if (!okType) {
            com.tencent.qqlitepro.util.Log.w(
                    "邮箱卡片: 类型不是 RecentContactChatItem，放弃注入 -> "
                            + card.getClass().getName());
            return false;
        }

        /* ---------- 闸门 2：列表 style 必须为 0 ---------- */
        Object adapter = sMailAdapterRef;
        if (adapter == null) {
            com.tencent.qqlitepro.util.Log.w("邮箱卡片: 拿不到 adapter，保守放弃注入");
            return false;
        }
        int style;
        try {
            style = de.robv.android.xposed.XposedHelpers.getIntField(adapter, "j");
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("邮箱卡片: 读 adapter.j 失败，放弃注入 " + t);
            return false;
        }
        if (style != 0) {
            /*
             * 逐样式说明落日志，方便排查「为什么某页面没有邮箱卡片」。
             * 这里是正常行为，不是错误。
             */
            if (!sStyleWarned.contains(style)) {
                sStyleWarned.add(style);
                com.tencent.qqlitepro.util.Log.i("邮箱卡片: 当前列表 style=" + style
                        + "（" + styleName(style) + "），该列表无对应 Builder，跳过注入");
            }
            return false;
        }
        return true;
    }

    /** style 数值 → 可读名（仅用于日志） */
    private static String styleName(int style) {
        switch (style) {
            case 0:  return "会话列表";
            case 1:  return "群助手";
            case 18: return "小程序";
            case 20: return "通知服务";
            default: return "未知";
        }
    }

    /** 已提示过的 style，避免刷屏 */
    private static final java.util.Set<Integer> sStyleWarned =
            java.util.Collections.synchronizedSet(new java.util.HashSet<Integer>());

    /** 宿主 ChatItem 类名 */
    private static final String ITEM_CLS =
            "com.tencent.qqnt.chats.core.adapter.itemdata.RecentContactChatItem";


    /** 分支调试计数（诊断用） */
    private static volatile int sMailDbg = 0;
    /*
     * 日志降噪（收尾）：
     *   sMailDbg 原先被「构造 / 插入 / 头像」三处共用，导致计数互相干扰，
     *   而且列表每次刷新都会走一遍 → 单日日志里同一句话刷了 265 次，
     *   占全部 I 日志的一半以上，把真正有用的信息埋掉了。
     *   改为按事件各用独立计数器，且只在「前几次 / 逢 50 次」打印。
     */
    private static volatile int sInsertDbg = 0;
    private static volatile int sAvatarDbg = 0;
    /** 注入入口调用计数（诊断用，只在前几次打日志） */
    private static volatile int sMailInjectCalls = 0;
    /** 「ctx 为 null」日志计数 */
    private static volatile int sMailNoCtxLogged = 0;

    /** 当前 ChatsListAdapter 实例（submitList 时记录，供安全校验用） */
    private static volatile Object sMailAdapterRef = null;

    private static void injectMailCard(de.robv.android.xposed.XC_MethodHook.MethodHookParam param) {
        // 入口计数（前若干次打日志，确认 hook 真的被调用）
        if (sMailInjectCalls < 5) {
            sMailInjectCalls++;
            com.tencent.qqlitepro.util.Log.i("邮箱卡片: submitList 被调用（第 "
                    + sMailInjectCalls + " 次），开始注入检查");
        }
        android.content.Context ctx = com.tencent.qqlitepro.cache.MsgCache.appContext();
        if (ctx == null) {
            if (sMailNoCtxLogged < 3) {
                sMailNoCtxLogged++;
                com.tencent.qqlitepro.util.Log.w(
                        "邮箱卡片: MsgCache.appContext() 为 null，跳过（第 "
                                + sMailNoCtxLogged + " 次）");
            }
            return;
        }
        if (param.args == null || param.args.length == 0) {
            if (sMailDbg < 6) {
                sMailDbg++;
                com.tencent.qqlitepro.util.Log.w("邮箱卡片: param.args 为空");
            }
            return;
        }

        Object a0 = param.args[0];
        if (!(a0 instanceof java.util.List)) {
            /*
             * 宿主会用 submitList(null) 清空列表（正常行为），
             * 这不是异常，无需警告 —— 之前刷了 7 次 W 日志。
             */
            if (a0 != null && sMailDbg < 6) {
                sMailDbg++;
                com.tencent.qqlitepro.util.Log.w("邮箱卡片: args[0] 不是 List，实际类型="
                        + a0.getClass().getName() + " argCount=" + param.args.length);
            }
            return;
        }
        java.util.List src = (java.util.List) a0;

        boolean wantCard = com.tencent.qqlitepro.util.Config.mailEnabled(ctx);
        /* 先剥离上一轮的邮箱卡片（幂等） */
        java.util.ArrayList<Object> cleaned = new java.util.ArrayList<>(src.size());
        boolean hadCard = false;
        for (Object it : src) {
            if (it == null) {
                continue;
            }
            String uid = peerUidOfItem(it);
            if (MAIL_CARD_UID.equals(uid)) {
                hadCard = true;
                continue;
            }
            cleaned.add(it);
        }
        if (!wantCard) {
            if (sMailDbg < 3) {
                sMailDbg++;
                com.tencent.qqlitepro.util.Log.i("邮箱卡片: Config.mailEnabled=false，跳过注入");
            }
            if (hadCard) {
                param.args[0] = cleaned;
            }
            return;
        }

        /*
         * ===== 从当前列表里就地提炼「会话模板」 =====
         *
         * buildMailCardItem 依赖 QqKernel.sTempChatTemplate（一个 RecentContactInfo），
         * 但那条捕获路径实测从未命中（日志总是「会话模板尚未捕获」）。
         *
         * 而此刻 src 里就有宿主真实的会话 item，它的 a 字段正是 RecentContactInfo，
         * 是现成、可靠、字段完整的模板。直接拿来用，不再等全局缓存。
         */
        if (src != null && !src.isEmpty()) {
            for (Object it : src) {
                if (it == null) continue;
                try {
                    Object info = de.robv.android.xposed.XposedHelpers
                            .getObjectField(it, "a");
                    if (info != null && info.getClass().getName()
                            .endsWith("nativeinterface.RecentContactInfo")) {
                        com.tencent.qqlitepro.http.QqKernel
                                .adoptTemplateFromListItem(info);
                        break;
                    }
                } catch (Throwable ignored) {
                }
            }
        }

        /* 构造邮箱卡片 item */
        Object card = buildMailCardItem(ctx);
        if (card == null) {
            /* buildMailCardItem 内部已有详细日志（模板未捕获 / 构造失败） */
            return;
        }
        sMailDbg++;
        if (sMailDbg <= 3 || sMailDbg % 100 == 0) {
            com.tencent.qqlitepro.util.Log.i("邮箱卡片: 构造成功（第 "
                    + sMailDbg + " 次）");
        }
        /* 置顶：插到最前面（跳过 FixHeadItem 这类非会话占位） */
        int insertAt = 0;
        for (int i = 0; i < cleaned.size(); i++) {
            Object it = cleaned.get(i);
            if (it != null && it.getClass().getName().endsWith("FixHeadItem")) {
                insertAt = i + 1;
            } else {
                break;
            }
        }
        /*
         * ===== 安全闸门（防止宿主崩溃）=====
         *
         * 逆向宿主 M2.5 得到的关键链路：
         *
         *   ChatsListAdapter.getItemViewType(pos) {
         *       AbsRecentBuilderFactory f = RecentBuilderFactoryProvider.a(this.j);
         *       return f.b(f(pos));
         *   }
         *
         *   RecentBuilderFactoryProvider.<clinit> {
         *       d.put("0",  WatchRecentBuilderFactory);   // 唯一有效样式
         *       d.put("-1", BlankBuilderFactory);         // 未知样式兜底
         *   }
         *
         *   BlankBuilderFactory.b(item) {
         *       throw new NotImplementedError("An operation is not implemented");
         *   }
         *
         * 也就是说：一旦注入的 item 让宿主判不出样式，
         * getItemViewType 就会落到 BlankBuilderFactory 并**直接抛异常闪退**
         * （实测已发生过 3 次，堆栈正是 BlankBuilderFactory.b）。
         *
         * 而我们的卡片是用 Unsafe.allocateInstance 绕过 Kotlin 构造器
         * 拼出来的 RecentContactChatItem，字段不完整、viewType 相关字段为默认值，
         * 宿主很可能判不出来。
         *
         * 因此这里加两道闸门：
         *   1) 必须是 RecentContactChatItem 的子类实例（否则 f() 的强转会 CCE）
         *   2) 先用宿主的 builder 试算一次 viewType，抛异常就放弃注入
         * 任一不满足就**不注入**，宁可卡片不显示，也不能让宿主闪退。
         */
        if (!isSafeToInject(card) || !listLooksSafe(cleaned)) {
            com.tencent.qqlitepro.util.Log.w(
                    "邮箱卡片: 注入被安全闸门拦截（详见上方 style/类型 判定日志）");
            if (hadCard) {
                param.args[0] = cleaned;
            }
            return;
        }
        sInsertDbg++;
        if (sInsertDbg <= 3 || sInsertDbg % 200 == 0) {
            com.tencent.qqlitepro.util.Log.i("邮箱卡片: 已插入位置 " + insertAt
                    + "（第 " + sInsertDbg + " 次）");
        }

        cleaned.add(insertAt, card);
        param.args[0] = cleaned;
    }
    /**
     * 给邮箱卡片挂：① 头像 ② 点击拦截。
     *
     * ============ MCP 逆向 M2.5 得到的真实结构 ============
     *
     * 1) 列表项 View 由 RecentContactItemBinding 持有，其字段：
     *        a: RollingTextView     (标题)
     *        b: SingleLineTextView  (摘要)
     *        e: IAvatarView         ← 头像控件（不是普通 ImageView！）
     *
     * 2) IAvatarView 接口只有 4 个方法：
     *        ImageView getAvatarView();     ← 真正的 ImageView
     *        View      getAvatarLayout();
     *        QUIBadge  getAvatarUnread();
     *        void      d(float, float, boolean);
     *
     *    所以设置头像的正确做法是：
     *        IAvatarView iv = binding.e
     *        iv.getAvatarView().setImageDrawable(ourDrawable)
     *
     *    之前我改 AvatarInfo.showType / path / e 都没用 ——
     *    手表端的渲染层根本不读 AvatarInfo（在 watch 包下搜 AvatarInfo 命中 0），
     *    它走的是 IAvatarView，由宿主自己的 AvatarGetter 异步填图。
     *    我们的 uid 不是真实 QQ 号，AvatarGetter 取不到图 → 空白。
     *    直接在 ImageView 上盖图是唯一可靠的路子。
     *
     * 3) 点击走 OnRecentContactItemListener.a(int, RecentContactChatItem, Binding)，
     *    由 CommonRecentItemBuilder.m(...) 在创建 holder 时把 listener 传进去。
     *
     * @return 是否识别为邮箱卡片
     */
    public static boolean tryAttachMailCard(Object item, Object holder) {
        try {
            if (item == null || holder == null) return false;
            String uid = peerUidOfItem(item);

            android.view.View itemView = null;
            try {
                Object v = de.robv.android.xposed.XposedHelpers
                        .getObjectField(holder, "itemView");
                if (v instanceof android.view.View) {
                    itemView = (android.view.View) v;
                }
            } catch (Throwable ignored) {
            }

            if (!MAIL_CARD_UID.equals(uid)) {
                /*
                 * ===== 修复「点击其他会话卡片概率跳转到邮箱界面」=====
                 *
                 * RecyclerView 会复用 itemView。之前只在邮箱卡片上挂了
                 * OnTouchListener/OnClickListener，却没有在 View 被
                 * **复用成别的会话**时清除。
                 * 结果：滚出再滚回来、或列表刷新后，
                 * 普通会话复用了带监听的 View，点击就误跳邮箱页 ——
                 * 这就是"概率跳转"的来源。
                 *
                 * 这里对非邮箱卡片主动清理：清 tag + 移除监听，
                 * 让宿主自己的点击逻辑接管。
                 */
                if (itemView != null) {
                    Object tag = itemView.getTag(MAIL_CLICK_TAG_ID);
                    if (tag != null) {
                        itemView.setTag(MAIL_CLICK_TAG_ID, null);
                        itemView.setTag(MAIL_CLICK_UID_TAG_ID, null);
                        itemView.setOnTouchListener(null);
                        itemView.setOnClickListener(null);
                        itemView.setOnLongClickListener(null);
                        /* 恢复可点击，交给宿主 */
                        itemView.setClickable(false);
                    }
                }
                return false;
            }

            /* ---------- ① 头像：holder.b(ItemRecentContactBinding).b(WatchAvatarView) ---------- */
            try {
                android.view.View av = avatarOf(holder);
                if (av != null) {
                    final android.view.View fav = av;
                    final android.graphics.drawable.Drawable icon =
                            com.tencent.qqlitepro.http.QqKernel.mailCardIconPublic();
                    if (icon != null) {
                        /*
                         * post 到下一帧：bind 结束时子 View 尚未 layout
                         * （实测 getWidth()==0），立即设置会被宿主
                         * 后续的异步头像回调覆盖。
                         */
                        fav.post(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    java.lang.reflect.Method m = fav.getClass()
                                            .getMethod("setImageDrawable",
                                                    android.graphics.drawable.Drawable.class);
                                    m.invoke(fav, icon);
                                    sAvatarDbg++;
                                    if (sAvatarDbg <= 3 || sAvatarDbg % 200 == 0) {
                                        com.tencent.qqlitepro.util.Log.i(
                                                "邮箱卡片: 已设置头像（第 "
                                                        + sAvatarDbg + " 次）");
                                    }
                                } catch (Throwable t) {
                                    com.tencent.qqlitepro.util.Log.w(
                                            "邮箱卡片: setImageDrawable 失败 " + t);
                                }
                            }
                        });
                    }
                } else {
                    com.tencent.qqlitepro.util.Log.w("邮箱卡片: 找不到头像控件");
                }
            } catch (Throwable t) {
                com.tencent.qqlitepro.util.Log.w("邮箱卡片: 设置头像失败 " + t);
            }

            if (itemView == null) {
                return true;
            }

            /* ---------- ② 点击拦截（View 级，最可靠） ---------- */
            Object tag = itemView.getTag(MAIL_CLICK_TAG_ID);
            if (tag != null) return true;
            itemView.setTag(MAIL_CLICK_TAG_ID, Boolean.TRUE);
            /*
             * 记录该 View 当前绑定的 uid。
             * 点击时再核对一次 —— 即便 View 被复用成别的会话而监听器没被清掉，
             * 这里也能挡住，避免误跳邮箱页（双保险）。
             */
            itemView.setTag(MAIL_CLICK_UID_TAG_ID, MAIL_CARD_UID);

            itemView.setOnTouchListener(new android.view.View.OnTouchListener() {
                private float downX, downY;
                private long downAt;
                @Override
                public boolean onTouch(android.view.View v, android.view.MotionEvent e) {
                    switch (e.getActionMasked()) {
                        case android.view.MotionEvent.ACTION_DOWN:
                            downX = e.getX();
                            downY = e.getY();
                            downAt = android.os.SystemClock.uptimeMillis();
                            return false;
                        case android.view.MotionEvent.ACTION_UP:
                            float dx = Math.abs(e.getX() - downX);
                            float dy = Math.abs(e.getY() - downY);
                            long dt = android.os.SystemClock.uptimeMillis() - downAt;
                            if (dx < 30 && dy < 30 && dt < 1200) {
                                /* 双保险：确认这个 View 此刻仍属于邮箱卡片 */
                                Object cur = v.getTag(MAIL_CLICK_UID_TAG_ID);
                                if (!MAIL_CARD_UID.equals(String.valueOf(cur))) {
                                    return false;
                                }
                                com.tencent.qqlitepro.util.Log.i(
                                        "邮箱卡片: 点击被拦截(Touch)");
                                openMailUi(v.getContext());
                                return true;
                            }
                            return false;
                        default:
                            return false;
                    }
                }
            });
            itemView.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View v) {
                    Object cur = v.getTag(MAIL_CLICK_UID_TAG_ID);
                    if (!MAIL_CARD_UID.equals(String.valueOf(cur))) {
                        return;
                    }
                    com.tencent.qqlitepro.util.Log.i("邮箱卡片: 点击被拦截(Click)");
                    openMailUi(v.getContext());
                }
            });
            com.tencent.qqlitepro.util.Log.i("邮箱卡片: 已挂 View 点击拦截");
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * 从 holder 里取宿主的头像控件。
     *
     * MCP 逆向 M2.5 确定的**真实**布局（手表端与手机端不同！）：
     *
     *   holder 实际类型 = com.tencent.qqnt.watch.chat.list.WatchRecentContactHolder
     *      b: ItemRecentContactBinding        ← 绑定对象
     *
     *   ItemRecentContactBinding 字段：
     *      a: ConstraintLayout    (root)
     *      b: WatchAvatarView     ← 头像控件
     *      c: SingleLineTextView  (标题)
     *      d: TextView            (时间)
     *      e: SingleLineTextView  (摘要)
     *      f: ImageView           (状态图标)
     *      g: QUIBadge            (未读角标)
     *
     *   WatchAvatarView 提供 setImageDrawable(Drawable)。
     *
     * 之前查的是手机端的 RecentContactItemHolder（字段 e→binding, binding.e→IAvatarView），
     * 在手表版上字段完全不同，所以一直 NoSuchFieldError。
     */
    private static android.view.View avatarOf(Object holder) {
        Object binding = null;
        try {
            Object v = de.robv.android.xposed.XposedHelpers.getObjectField(holder, "b");
            if (v != null && v.getClass().getName().endsWith("ItemRecentContactBinding")) {
                binding = v;
            }
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("邮箱卡片: 取 holder.b 失败 " + t);
        }
        if (binding == null) {
            return null;
        }
        try {
            Object av = de.robv.android.xposed.XposedHelpers.getObjectField(binding, "b");
            if (av instanceof android.view.View) {
                return (android.view.View) av;
            }
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("邮箱卡片: 取 binding.b 失败 " + t);
        }
        return null;
    }

    /** 打开邮箱界面 */
    private static void openMailUi(android.content.Context ctx) {
        try {
            android.content.Context use = ctx;
            if (use == null) {
                use = com.tencent.qqlitepro.cache.MsgCache.appContext();
            }
            com.tencent.qqlitepro.hook.SettingsInjector.openMailPage(use);
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("邮箱卡片: 打开邮箱页失败 " + t);
        }
    }


    /** 用 module 自己的 id 做 tag key（避免与宿主冲突） */
    private static final int MAIL_CLICK_TAG_ID = 0x7F0F0001;
    /** 记录该 View 当前绑定的 uid，用于点击时二次确认（防 View 复用误跳） */
    private static final int MAIL_CLICK_UID_TAG_ID = 0x7F0F0002;


    /**
     * 校验目标列表是否「看起来像主会话列表」。
     *
     * ============ 为什么需要这一层 ============
     *
     * 只用 adapter.j(style) 判断还不够。实测崩溃（BlankBuilderFactory，
     * 堆栈在 ChatsListAdapter.getItemViewType）发生在
     * 「安全校验通过 + 插入」之后，说明我们往一个**不是主会话列表**的
     * adapter 里塞了卡片 —— 那个 adapter 的 style 恰好也是 0，
     * 但它期望的 item 结构不同，于是 getItemViewType 判不出来。
     *
     * 主会话列表的特征：
     *   1) 元素基本都派生自 RecentContactChatItem（或 FixHeadItem 这类占位）
     *   2) 至少有一个元素的 a 字段是 RecentContactInfo
     *
     * 只要有一条不满足就放弃注入。
     */
    private static boolean listLooksSafe(java.util.List<?> list) {
        if (list == null || list.isEmpty()) {
            return false;
        }
        int contactItems = 0;
        int others = 0;
        boolean sawRecentInfo = false;
        for (Object it : list) {
            if (it == null) continue;
            String cn = it.getClass().getName();
            if (cn.endsWith("FixHeadItem") || cn.endsWith("BannerHeaderItem")) {
                others++;           // 宿主的占位/头部，正常
                continue;
            }
            if (cn.endsWith("RecentContactChatItem")) {
                contactItems++;
                try {
                    Object info = de.robv.android.xposed.XposedHelpers
                            .getObjectField(it, "a");
                    if (info != null && info.getClass().getName()
                            .endsWith("nativeinterface.RecentContactInfo")) {
                        sawRecentInfo = true;
                    }
                } catch (Throwable ignored) {
                }
            } else {
                others++;
            }
        }
        /* 至少要有一个真实会话条目，且绝大多数元素是会话条目 */
        if (contactItems == 0 || !sawRecentInfo) {
            return false;
        }
        if (others > contactItems) {
            return false;
        }
        return true;
    }


    /** 从 chatItem 取 peerUid */
    private static String peerUidOfItem(Object item) {
        try {
            Object info = XposedHelpers.getObjectField(item, "a");
            Object uid = XposedHelpers.getObjectField(info, "peerUid");
            return uid == null ? "" : String.valueOf(uid);
        } catch (Throwable ignored) {
            return "";
        }
    }

    /**
     * 构造邮箱卡片。
     *
     * 复用 QqKernel 现有的临时会话 item 构造能力（同一套 RecentContactChatItem
     * 字段填充逻辑），只是把 uid/昵称/预览/未读换成邮箱的。
     */
    private static Object buildMailCardItem(android.content.Context ctx) {
        try {
            int unread = com.tencent.qqlitepro.util.Config.mailUnreadCount(ctx);
            String addr = com.tencent.qqlitepro.util.Config.mailAddr(ctx);
            boolean verified = com.tencent.qqlitepro.util.Config.mailVerified(ctx);

            /* 显示名 / 预览文案 */
            String name = "QQ邮箱";
            String preview;
            if (addr == null || addr.isEmpty()) {
                preview = "未配置邮箱，点击设置";
            } else if (!verified) {
                preview = addr + "（未验证）";
            } else if (unread > 0) {
                preview = "有 " + unread + " 封未读邮件";
            } else {
                preview = "暂无新邮件";
            }

            /*
             * 构造宿主可渲染的 item。
             * QqKernel.tempChatItemFor 需要先在临时会话表里登记，
             * 这里改用更底层的方式：直接借它的模板字段填充。
             */
            return com.tencent.qqlitepro.http.QqKernel.buildMailCardItem(
                    MAIL_CARD_UID, name, preview, unread);
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("邮箱卡片: 构造失败 " + t);
            return null;
        }
    }
}
