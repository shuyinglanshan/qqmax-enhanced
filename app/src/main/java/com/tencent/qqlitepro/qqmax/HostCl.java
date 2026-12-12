package com.tencent.qqlitepro.qqmax;

/**
 * Host class loading for the module build. The built-in (smali) build
 * lives inside the host dex, so plain Class.forName reaches host
 * classes; the Xposed module's own classes sit in the module
 * ClassLoader, whose parent chain does NOT see the host's classes, so
 * every host class must be loaded through the host ClassLoader that
 * MainHook hands to installQqmaxFunctional / installQqmaxSettings.
 */
public final class HostCl {
    private HostCl() {}

    private static volatile ClassLoader hostCl;

    public static void set(ClassLoader cl) {
        if (cl != null) hostCl = cl;
    }

    public static ClassLoader get() {
        ClassLoader cl = hostCl;
        return cl != null ? cl : HostCl.class.getClassLoader();
    }

    /** Loads a host class through the host ClassLoader. */
    public static Class<?> c(String name) throws ClassNotFoundException {
        ClassLoader cl = get();
        if (cl != null) {
            try {
                return Class.forName(name, false, cl);
            } catch (ClassNotFoundException e) {
                // fall through to the plain lookup for framework classes
            }
        }
        return Class.forName(name);
    }
}
