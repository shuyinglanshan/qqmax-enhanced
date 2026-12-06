package com.tencent.qqlitepro.qqmax;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Entry points patched into the module's MainHook (classes6):
 *  - installSettings(ClassLoader) is called from MainHook$3.run(),
 *    right after the module's own SettingsInjector.patch(...) — i.e.
 *    on the same pre-gate schedule as the module's settings shell.
 *    It registers the module-shell rows only (HomeRows + BasicRows);
 *    no host-SettingsActivity category is added (lan's instruction).
 *  - install(ClassLoader) is called at the head of
 *    MainHook.retryLateInstalls(), which only runs after the author's
 *    group gate has passed (it is driven by the post-gate Activity
 *    onResume hook) — so the functional hooks below follow the
 *    module's original gate semantics: before the gate passes, only
 *    the settings entries exist, and their click handler refuses with
 *    the module's own NOT_IN_GROUP_TIP, exactly like the module's own
 *    「增强模块设置」 category does.
 * Both entry points are idempotent and fully failure-isolated: any
 * error is logged and swallowed so the module's own install flow is
 * never disturbed.
 */
public final class QqMax125 {
    private QqMax125() {}

    private static final AtomicBoolean SETTINGS_DONE = new AtomicBoolean(false);
    private static final AtomicBoolean FULL_DONE = new AtomicBoolean(false);

    public static void installSettings(ClassLoader cl) {
        HostCl.set(cl);
        if (!SETTINGS_DONE.compareAndSet(false, true)) return;
        try {
            // Entry rows live ONLY inside the module's own settings
            // shell (lan's standing instruction): HomeRows on the
            // module home page + BasicRows inside its basic-settings
            // page. The host SettingsActivity category hook
            // (EntryHooks.installSettings) is deliberately NOT called.
            HomeRows.install();
            BasicRows.install();
            // BackNav shell gesture (backnav round): the
            // dispatchTouchEvent hook behind the settings pages'
            // right-swipe back; the pages' visible back/close
            // bars are added by HomeRows / BasicRows themselves.
            BackNav.install();
            Kernel.log("QQMax125 settings entry installed");
        } catch (Throwable t) {
            SETTINGS_DONE.set(false);
            Kernel.log("QQMax125 installSettings failed: " + t);
        }
    }

    public static void install(ClassLoader cl) {
        HostCl.set(cl);
        installSettings(cl);
        if (!FULL_DONE.compareAndSet(false, true)) return;
        try {
            EntryHooks.install(cl);
            Kernel.log("QQMax125 functional hooks installed");
        } catch (Throwable t) {
            FULL_DONE.set(false);
            Kernel.log("QQMax125 install failed: " + t);
        }
    }

    /**
     * 官方群门禁已整体移除，恒返回 true。
     *
     * 保留此方法是因为 EntryHooks / HomeRows 里还有调用点，
     * 删掉会连带改动多处；返回常量是最小改动且行为正确。
     */
    public static boolean gatePassed() {
        return true;
    }

    /** 已废弃：门禁提示文案（门禁已移除，不会再展示）。 */
    public static String notInGroupTip() {
        return "";
    }
}
