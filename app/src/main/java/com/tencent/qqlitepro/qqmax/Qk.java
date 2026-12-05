package com.tencent.qqlitepro.qqmax;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

/**
 * Reflective access to the module's own QqKernel
 * (com.tencent.qqlitepro.http.QqKernel, classes9 — same module
 * class loader as this code, so plain Class.forName works). Only the
 * small surface the 1.2.5 feature supplement needs:
 *  - identity: selfUid()
 *  - group role: isGroupOwnerOrAdmin(group, uid)
 *  - message send: createContact / createPicElement /
 *    createVideoElement / sendMsg (the exact chain the module's own
 *    MediaPickerHook direct-send fallback uses)
 * Every call is failure-isolated: errors are logged and surfaced as
 * null / false / a failed Send outcome, never thrown at callers.
 */
public final class Qk {
    private Qk() {}

    private static Class<?> qkClass;

    private static Class<?> qk() throws Throwable {
        if (qkClass == null) {
            qkClass = Class.forName("com.tencent.qqlitepro.http.QqKernel", false,
                    Qk.class.getClassLoader());
        }
        return qkClass;
    }

    private static Object invokeStatic(String name, Class<?>[] types, Object... args) {
        try {
            Method m = qk().getMethod(name, types);
            m.setAccessible(true);
            return m.invoke(null, args);
        } catch (Throwable t) {
            Kernel.log("Qk." + name + " failed: " + t);
            return null;
        }
    }

    /** The signed-in account's uid ("u_..."), or "" when unknown. */
    public static String selfUid() {
        Object v = invokeStatic("selfUid", new Class<?>[0]);
        return v == null ? "" : String.valueOf(v);
    }

    /**
     * Whether uid is the owner or an admin of the group (the module's
     * own role helper: group-detail cache + member-role lookup).
     * Returns null when the check itself could not be performed, so
     * callers can fall back to letting the server decide.
     */
    public static Boolean isOwnerOrAdmin(String group, String uid) {
        try {
            Method m = qk().getMethod("isGroupOwnerOrAdmin",
                    String.class, String.class);
            m.setAccessible(true);
            Object v = m.invoke(null, group, uid);
            return v instanceof Boolean ? (Boolean) v : null;
        } catch (Throwable t) {
            Kernel.log("Qk.isOwnerOrAdmin failed: " + t);
            return null;
        }
    }

    public static Object createContact(int chatType, String peerUid) {
        return invokeStatic("createContact",
                new Class<?>[]{int.class, String.class},
                Integer.valueOf(chatType), peerUid);
    }

    public static Object createPicElement(String path) {
        return invokeStatic("createPicElement",
                new Class<?>[]{String.class}, path);
    }

    /** Text element via the module's own QqKernel (M2.6-sync:
     *  used by RepeatSend's continuous-send loop). */
    public static Object createTextElement(String text) {
        return invokeStatic("createTextElement",
                new Class<?>[]{String.class}, text);
    }

    public static Object createVideoElement(String path) {
        return invokeStatic("createVideoElement",
                new Class<?>[]{String.class}, path);
    }

    /** Outcome of QqKernel.sendMsg, read off its SendResult fields. */
    public static final class SendOutcome {
        public int code = -1;
        public String msg = "";
        public boolean timeout = false;
        public boolean invoked = false;
    }

    public static SendOutcome sendMsg(Object contact, ArrayList<Object> elements,
                                      long timeoutMs) {
        SendOutcome out = new SendOutcome();
        try {
            Method m = qk().getMethod("sendMsg",
                    Object.class, ArrayList.class, long.class);
            m.setAccessible(true);
            Object r = m.invoke(null, contact, elements, Long.valueOf(timeoutMs));
            if (r == null) return out;
            out.invoked = true;
            out.code = getIntField(r, "code", -1);
            Object msg = getField(r, "msg");
            out.msg = msg == null ? "" : String.valueOf(msg);
            out.timeout = getBoolField(r, "timeout", false);
        } catch (Throwable t) {
            Kernel.log("Qk.sendMsg failed: " + t);
            out.msg = String.valueOf(t);
        }
        return out;
    }

    private static Object getField(Object o, String name) {
        try {
            Field f = o.getClass().getField(name);
            f.setAccessible(true);
            return f.get(o);
        } catch (Throwable t) {
            return null;
        }
    }

    private static int getIntField(Object o, String name, int def) {
        Object v = getField(o, name);
        return v instanceof Number ? ((Number) v).intValue() : def;
    }

    private static boolean getBoolField(Object o, String name, boolean def) {
        Object v = getField(o, name);
        return v instanceof Boolean ? ((Boolean) v).booleanValue() : def;
    }
}
