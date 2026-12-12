package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

/**
 * Xposed hook registrations for the two added features. Everything is
 * hooked through the host ClassLoader handed over by MainHook; each
 * registration is isolated so one missing host class never blocks the
 * others.
 *
 * Mount points (the Xposed equivalents of the built-in's smali mounts,
 * verified against this host build):
 *  1. Settings entry — moye.wearqq.SettingsActivity.buildCategories,
 *     the exact method the module's own SettingsInjector.patch hooks;
 *     we add one more SettingsCategory whose Function1 click opens
 *     AccountPage. The click re-checks the author's gate, mirroring
 *     SettingsInjector.makeCategory's handler.
 *  2. Login-page account picker — d.c.k.a.c.b.a.onClick(View), the
 *     synthetic listener of LoginWithStateFragment's 「切换账号」
 *     button (the built-in patches a call into this very method);
 *     a before-hook delegates to AccountPicker and skips the native
 *     QR-login navigation when the picker takes over.
 *  3. Member admin menu (single mute etc.) — primary:
 *     momoi.mod.qqpro.hook.aio_cell.GroupAvatarHook.bindAvatar
 *     (widget, MsgRecord), the host method whose head the built-in's
 *     GroupAdminMenu.attach is called from; fallback:
 *     BaseWatchItemCell.i(View, item) with the record in item field
 *     "d" (the module's own UiPatcher bind point), searching the
 *     bound view tree for the AIOCellGroupWidget.
 */
public final class EntryHooks {
    private EntryHooks() {}

    private static final String CATEGORY_NAME = "多账号与禁言";
    private static final String CATEGORY_DESC = "QQ 本体多账号切换 / 网页 CK 与单人禁言";

    // ---------- 1. settings entry ----------

    public static void installSettings(final ClassLoader cl) {
        try {
            installSettingsInner(cl);
        } catch (Throwable t) {
            Kernel.log("QQMax125 installSettings failed: " + t);
        }
    }

    private static void installSettingsInner(final ClassLoader cl) throws Throwable {
        Class<?> settingsCls = HostCl.c("moye.wearqq.SettingsActivity");
        Method target = null;
        for (Method m : settingsCls.getDeclaredMethods()) {
            if (m.getName().equals("buildCategories")
                    && List.class.isAssignableFrom(m.getReturnType())) {
                target = m;
                break;
            }
        }
        if (target == null) {
            Kernel.log("QQMax125: SettingsActivity.buildCategories not found");
            return;
        }
        XposedBridge.hookMethod(target, new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                try {
                    addCategory(cl, param);
                } catch (Throwable t) {
                    Kernel.log("QQMax125 addCategory failed: " + t);
                }
            }
        });
        Kernel.log("QQMax125: hooked SettingsActivity.buildCategories");
    }

    private static void addCategory(ClassLoader cl, XC_MethodHook.MethodHookParam param)
            throws Throwable {
        Object result = param.getResult();
        List<Object> list = new ArrayList<Object>();
        if (result instanceof List) list.addAll((List<?>) result);
        for (Object o : list) {
            String n = null;
            try {
                java.lang.reflect.Field f = findField(o.getClass(), "name");
                if (f != null) {
                    Object v = f.get(o);
                    if (v != null) n = String.valueOf(v);
                }
            } catch (Throwable ignored) {}
            if (CATEGORY_NAME.equals(n)) {
                param.setResult(list);
                return;
            }
        }
        Class<?> catCls = HostCl.c("momoi.mod.qqpro.hook.SettingsCategory");
        Class<?> fnCls = HostCl.c("kotlin.jvm.functions.Function1");
        Object unit = HostCl.c("kotlin.Unit").getField("INSTANCE").get(null);

        Object fn = Proxy.newProxyInstance(cl, new Class<?>[]{fnCls},
                new CategoryClickHandler(unit));
        Constructor<?> ctor = catCls.getDeclaredConstructor(
                String.class, String.class, fnCls);
        ctor.setAccessible(true);
        Object cat = ctor.newInstance(CATEGORY_NAME, CATEGORY_DESC, fn);
        list.add(cat);
        param.setResult(list);
        Kernel.log("QQMax125: settings category added");
    }

    private static java.lang.reflect.Field findField(Class<?> cls, String name) {
        Class<?> c = cls;
        while (c != null) {
            try {
                java.lang.reflect.Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        return null;
    }

    /** Function1 click handler for our settings category. */
    private static final class CategoryClickHandler implements InvocationHandler {
        private final Object unit;

        CategoryClickHandler(Object unit) { this.unit = unit; }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("invoke".equals(name)) {
                Object scope = (args == null || args.length == 0) ? null : args[0];
                onCategoryClicked(scope);
                return unit;
            }
            if ("toString".equals(name)) return "QQMax125Settings";
            if ("hashCode".equals(name)) return Integer.valueOf(0x125);
            if ("equals".equals(name)) return Boolean.FALSE;
            Class<?> rt = method.getReturnType();
            if (rt == boolean.class) return Boolean.FALSE;
            if (rt == int.class) return Integer.valueOf(0);
            return null;
        }
    }

    private static void onCategoryClicked(Object scope) {
        try {
            Context ctx = null;
            if (scope != null) {
                try {
                    Method g = scope.getClass().getMethod("getGroup");
                    Object group = g.invoke(scope);
                    if (group instanceof ViewGroup) {
                        ctx = ((ViewGroup) group).getContext();
                    }
                } catch (Throwable ignored) {}
            }
            if (ctx == null) ctx = Cfg.getAppContext();
            if (ctx == null) return;
            final Context fctx = ctx;
            new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() {
                @Override public void run() { AccountPage.show(fctx); }
            });
        } catch (Throwable t) {
            Kernel.log("QQMax125 category click failed: " + t);
        }
    }

    // ---------- 2+3. functional hooks (post-gate) ----------

    public static void install(ClassLoader cl) {
        Kernel.log("[EntryHooks] install 开始");
        try {
            hookLoginPicker(cl);
        } catch (Throwable t) {
            Kernel.log("[EntryHooks] hookLoginPicker 失败: " + t);
        }
        try {
            hookAdminMenuPrimary(cl);
        } catch (Throwable t) {
            Kernel.log("[EntryHooks] hookAdminMenuPrimary 失败: " + t);
        }
        try {
            hookAdminMenuFallback(cl);
        } catch (Throwable t) {
            Kernel.log("[EntryHooks] hookAdminMenuFallback 失败: " + t);
        }
        try {
            PicPreview.install();
            Kernel.log("[EntryHooks] PicPreview 已完成");
        } catch (Throwable t) {
            Kernel.log("QQMax125 pic preview install failed: " + t);
        }
        try {
            EmojiReact.install(cl);
        } catch (Throwable t) {
            Kernel.log("QQMax125 emoji react install failed: " + t);
        }
        try {
            GroupLevelBadge.install(cl);
        } catch (Throwable t) {
            Kernel.log("QQMax125 group level badge install failed: " + t);
        }
        try {
            hookConversationResume(cl);
        } catch (Throwable t) {
            Kernel.log("QQMax125 conversation resume hook failed: " + t);
        }
        try {
            hookConversationPause(cl);
        } catch (Throwable t) {
            Kernel.log("QQMax125 conversation pause hook failed: " + t);
        }
        try {
            RepeatSend.install(cl);
        } catch (Throwable t) {
            Kernel.log("QQMax125 repeat send install failed: " + t);
        }
        try {
            LocalFavs.install(cl);
        } catch (Throwable t) {
            Kernel.log("QQMax125 local favs install failed: " + t);
        }
        /*
         * 发布群公告：在群设置页注入「发布群公告」行。
         * 该功能之前只在 port 归档里存在、从未接入构建，
         * 因此用户点不到 —— 这里补上。
         * 依赖 IKernelGroupService.publishGroupBulletin 与
         * GroupBulletinPublishReq（text/pinned/picInfo/oldFeedsId），
         * 均已 MCP 逆向确认存在于 M2.5。
         */
        try {
            BulletinPublish.install(cl);
        } catch (Throwable t) {
            Kernel.log("QQMax125 bulletin publish install failed: " + t);
        }
        try {
            Haptics.install(cl);
        } catch (Throwable t) {
            Kernel.log("QQMax125 haptics install failed: " + t);
        }
        try {
            EmotionPanel.install(cl);
        } catch (Throwable t) {
            Kernel.log("QQMax125 emotion panel install failed: " + t);
        }
        try {
            CrownZoom.install(cl);
        } catch (Throwable t) {
            Kernel.log("QQMax125 crown zoom install failed: " + t);
        }
        try {
            InputStatus.install(cl);
        } catch (Throwable t) {
            Kernel.log("QQMax125 input status install failed: " + t);
        }
        try {
            ChatMenuSkin.install(cl);
        } catch (Throwable t) {
            Kernel.log("QQMax125 chat menu skin install failed: " + t);
        }
        try {
            BuddyGroups.install(cl);
        } catch (Throwable t) {
            Kernel.log("QQMax125 buddy groups install failed: " + t);
        }
    }

    /**
     * trio2: opening a conversation page primes the group-level
     * cache. WatchAIOFragment.onResume is defined by the host
     * (verified in its dex); the current conversation comes from
     * momoi's CurrentContactKt.getCurrentContact() (native Contact:
     * chatType / peerUid — for a group, peerUid is the group
     * number). Group chats only; the prime itself is throttled
     * inside CmiLevel. This replaces the old implicit trigger
     * (new message cells binding), which never fired when the
     * screen showed only old messages.
     */
    private static void hookConversationResume(final ClassLoader cl) {
        try {
            Class<?> frag = Class.forName(
                    "com.tencent.watch.aio_impl.ui.WatchAIOFragment",
                    false, cl);
            Method onResume = frag.getDeclaredMethod("onResume");
            onResume.setAccessible(true);
            XposedBridge.hookMethod(onResume, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        Class<?> cck = Class.forName(
                                "momoi.mod.qqpro.hook.action.CurrentContactKt",
                                false, cl);
                        Method get = cck.getDeclaredMethod("getCurrentContact");
                        get.setAccessible(true);
                        Object contact = get.invoke(null);
                        if (contact == null) return;
                        if (Refl.getInt(contact, "chatType", 0) != 2) return;
                        String peer = Refl.getString(contact, "peerUid");
                        if (peer == null) return;
                        long group = Long.parseLong(peer.trim());
                        if (group <= 0) return;
                        GroupLevelBadge.noteGroup(group);
                        CmiLevel.primeGroup(group);
                    } catch (Throwable ignored) {}
                }
            });
            Kernel.log("[群等级] 会话页 onResume 触发 hook 已装");
        } catch (Throwable t) {
            Kernel.log("[群等级] 会话页 hook 装载失败: " + t);
        }
    }

    /**
     * 从聊天页返回时，让临时会话列表重新出现。
     *
     * 背景：临时会话列表是挂在 SettingsActivity 上的 Dialog，
     * 点卡片进聊天时会 dismiss；聊天页 popBackStack 之后
     * 栈里剩下的是设置页，于是用户看到「返回跳到了个人设置」。
     *
     * 这里 hook WatchAIOFragment.onPause —— 它是聊天页离开的
     * 必经点（返回键、右滑返回、被其它页覆盖都会走）。
     * 真正要不要重开由 TempChatPage.sPendingReturn 决定，
     * 所以从会话列表正常进聊天**不会**误触发。
     */
    private static void hookConversationPause(final ClassLoader cl) {
        try {
            Class<?> frag = Class.forName(
                    "com.tencent.watch.aio_impl.ui.WatchAIOFragment",
                    false, cl);
            Method onPause = frag.getDeclaredMethod("onPause");
            onPause.setAccessible(true);
            XposedBridge.hookMethod(onPause, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        TempChatPage.onLeaveChatPage();
                    } catch (Throwable ignored) {
                    }
                }
            });
            Kernel.log("[临时会话] 聊天页 onPause 返回 hook 已装");
        } catch (Throwable t) {
            Kernel.log("[临时会话] 聊天页 onPause hook 失败: " + t);
        }
    }

    private static void hookLoginPicker(ClassLoader cl) {
        try {
            Class<?> listener = HostCl.c("d.c.k.a.c.b.a");
            Method onClick = listener.getMethod("onClick", View.class);
            XposedBridge.hookMethod(onClick, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    try {
                        View v = (View) param.args[0];
                        if (v != null && AccountPicker.onNativeSwitchClicked(v.getContext())) {
                            param.setResult(null);
                        }
                    } catch (Throwable t) {
                        Kernel.log("QQMax125 login picker hook failed: " + t);
                    }
                }
            });
            Kernel.log("QQMax125: hooked login switch-account listener");
        } catch (Throwable t) {
            Kernel.log("QQMax125: login picker mount unavailable: " + t);
        }
    }

    private static void hookAdminMenuPrimary(ClassLoader cl) {
        try {
            Class<?> hook = HostCl.c("momoi.mod.qqpro.hook.aio_cell.GroupAvatarHook");
            Method target = null;
            for (Method m : hook.getDeclaredMethods()) {
                if (m.getName().equals("bindAvatar") && m.getParameterTypes().length == 2) {
                    target = m;
                    break;
                }
            }
            if (target == null) {
                Kernel.log("QQMax125: GroupAvatarHook.bindAvatar not found");
                return;
            }
            XposedBridge.hookMethod(target, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        GroupAdminMenu.attach(param.args[0], param.args[1]);
                    } catch (Throwable t) {
                        Kernel.log("QQMax125 admin attach failed: " + t);
                    }
                    try {
                        GroupLevelBadge.onGroupSeen(param.args[1]);
                    } catch (Throwable ignored) {}
                    try {
                        ReactionChips.onBind(param.args[0], param.args[1]);
                    } catch (Throwable ignored) {}
                    try {
                        SwipeReply.onBind(param.args[0], param.args[1]);
                    } catch (Throwable ignored) {}
                }
            });
            Kernel.log("QQMax125: hooked GroupAvatarHook.bindAvatar");
        } catch (Throwable t) {
            Kernel.log("QQMax125: admin menu primary mount unavailable: " + t);
        }
    }

    private static void hookAdminMenuFallback(ClassLoader cl) {
        try {
            Class<?> cell = HostCl.c(
                    "com.tencent.watch.aio_impl.ui.cell.base.BaseWatchItemCell");
            Method target = null;
            for (Method m : cell.getDeclaredMethods()) {
                if (m.getName().equals("i") && m.getParameterTypes().length >= 2
                        && View.class.isAssignableFrom(m.getParameterTypes()[0])) {
                    target = m;
                    break;
                }
            }
            if (target == null) {
                Kernel.log("QQMax125: BaseWatchItemCell.i not found");
                return;
            }
            XposedBridge.hookMethod(target, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        Object item = param.args[1];
                        if (item == null) return;
                        Object record = Refl.getField(item, "d");
                        if (record == null) return;
                        Object widget = findGroupWidget((View) param.args[0]);
                        if (widget != null) GroupAdminMenu.attach(widget, record);
                        GroupLevelBadge.onGroupSeen(record);
                        if (widget != null) ReactionChips.onBind(widget, record);
                        if (widget != null) SwipeReply.onBind(widget, record);
                        if (widget != null) VideoStream.onBind(widget, record);
                    } catch (Throwable t) {
                        Kernel.log("QQMax125 admin fallback attach failed: " + t);
                    }
                }
            });
            Kernel.log("QQMax125: hooked BaseWatchItemCell.i (admin menu fallback)");
        } catch (Throwable t) {
            Kernel.log("QQMax125: admin menu fallback mount unavailable: " + t);
        }
    }

    private static Object findGroupWidget(View root) {
        if (root == null) return null;
        if (root.getClass().getName().contains("AIOCellGroupWidget")) return root;
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                Object found = findGroupWidget(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }
}
