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

    /** 供其它 hook 取任意一个存活 Activity */
    public static android.app.Activity anyActivityPublic() {
        try {
            List<Activity> list = allActivities();
            if (list != null) {
                for (Activity a : list) {
                    if (a != null && !a.isFinishing()) {
                        return a;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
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
            for (java.lang.reflect.Method m : adapterCls.getDeclaredMethods()) {
                if (!"submitList".equals(m.getName())) {
                    continue;
                }
                java.lang.Class<?>[] ps = m.getParameterTypes();
                if (ps.length < 1 || !java.util.List.class.isAssignableFrom(ps[0])) {
                    continue;
                }
                de.robv.android.xposed.XposedBridge.hookMethod(m,
                        new de.robv.android.xposed.XC_MethodHook() {
                            @Override
                            protected void beforeHookedMethod(MethodHookParam param) {
                                try {
                                    injectMailCard(param);
                                } catch (Throwable ignored) {
                                }
                            }
                        });
                ok = true;
            }
            /*
             * 卡片点击 → 打开邮箱管理页。
             *
             * 宿主点击会话时走 onItemClick 回调，参数是 chatItem；
             * 我们在此拦一道：如果是邮箱卡片（peerUid 命中），
             * 不交给宿主（宿主会尝试打开不存在的会话），
             * 直接 dismiss 并弹模块自己的邮箱页。
             */
            try {
                for (java.lang.reflect.Method m : adapterCls.getDeclaredMethods()) {
                    String mn = m.getName();
                    if (!"b".equals(mn) && !"c".equals(mn)) {
                        continue;
                    }
                    java.lang.Class<?>[] ps = m.getParameterTypes();
                    if (ps.length < 1) {
                        continue;
                    }
                    de.robv.android.xposed.XposedBridge.hookMethod(m,
                            new de.robv.android.xposed.XC_MethodHook() {
                                @Override
                                protected void beforeHookedMethod(MethodHookParam param) {
                                    try {
                                        if (param.args == null || param.args.length == 0) {
                                            return;
                                        }
                                        String uid = peerUidOfItem(param.args[0]);
                                        if (!MAIL_CARD_UID.equals(uid)) {
                                            return;
                                        }
                                        param.setResult(null);
                                        android.content.Context c =
                                                com.tencent.qqlitepro.cache.MsgCache.appContext();
                                        if (c != null) {
                                            com.tencent.qqlitepro.hook.SettingsInjector
                                                    .openMailPage(c);
                                        }
                                    } catch (Throwable ignored) {
                                    }
                                }
                            });
                }
            } catch (Throwable ignored) {
            }
            {
            }
            sMailCardHooked = ok;
            com.tencent.qqlitepro.util.Log.i("邮箱卡片: submitList 注入 hook "
                    + (ok ? "已安装" : "未找到目标方法"));
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("邮箱卡片: hook 失败 " + t);
        }
    }

    /** 在提交的列表里插入（或移除）邮箱卡片 */
    @SuppressWarnings("unchecked")
    private static void injectMailCard(de.robv.android.xposed.XC_MethodHook.MethodHookParam param) {
        android.content.Context ctx = com.tencent.qqlitepro.cache.MsgCache.appContext();
        if (ctx == null) {
            return;
        }
        if (param.args == null || param.args.length == 0) {
            return;
        }
        Object a0 = param.args[0];
        if (!(a0 instanceof java.util.List)) {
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
            if (hadCard) {
                param.args[0] = cleaned;
            }
            return;
        }

        /* 构造邮箱卡片 item */
        Object card = buildMailCardItem(ctx);
        if (card == null) {
            return;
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
        cleaned.add(insertAt, card);
        param.args[0] = cleaned;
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
