package com.tencent.qqlitepro.qqmax;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Small reflection helpers shared by the ported features.
 * xi2.7.1: Field/Method lookups are cached per (class, name) — the message
 * hot paths (AntiRecall/ReplyHook) previously re-walked the class hierarchy
 * for every record. Semantics unchanged: same fields/methods are returned,
 * including the null-on-miss results (misses are cached as sentinels).
 */
public final class Refl {
    private Refl() {}

    private static final Field NO_FIELD = sentinelField();
    private static final ConcurrentHashMap<String, Field> FIELD_CACHE =
            new ConcurrentHashMap<String, Field>();
    private static final ConcurrentHashMap<String, Method> METHOD_CACHE =
            new ConcurrentHashMap<String, Method>();

    private static Field sentinelField() {
        try { return Refl.class.getDeclaredField("NO_FIELD"); }
        catch (Throwable t) { return null; }
    }

    public static Field findField(Class<?> cls, String name) {
        if (cls == null || name == null) return null;
        String key = cls.getName() + '#' + name;
        Field hit = FIELD_CACHE.get(key);
        if (hit != null) return hit == NO_FIELD ? null : hit;
        Class<?> c = cls;
        Field found = null;
        while (c != null) {
            try {
                found = c.getDeclaredField(name);
                found.setAccessible(true);
                break;
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            } catch (Throwable t) {
                break;
            }
        }
        FIELD_CACHE.put(key, found == null ? NO_FIELD : found);
        return found;
    }

    public static Object getField(Object obj, String name) {
        if (obj == null) return null;
        try {
            Field f = findField(obj.getClass(), name);
            return f == null ? null : f.get(obj);
        } catch (Throwable t) {
            return null;
        }
    }

    public static boolean setField(Object obj, String name, Object value) {
        if (obj == null) return false;
        try {
            Field f = findField(obj.getClass(), name);
            if (f == null) return false;
            f.set(obj, value);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public static int getInt(Object obj, String name, int def) {
        Object v = getField(obj, name);
        return v instanceof Number ? ((Number) v).intValue() : def;
    }

    public static long getLong(Object obj, String name, long def) {
        Object v = getField(obj, name);
        return v instanceof Number ? ((Number) v).longValue() : def;
    }

    public static String getString(Object obj, String name) {
        Object v = getField(obj, name);
        return v instanceof String ? (String) v : null;
    }

    public static Object call(Object obj, String methodName) {
        if (obj == null) return null;
        String key = obj.getClass().getName() + '#' + methodName;
        Method m = METHOD_CACHE.get(key);
        if (m == null) {
            Class<?> c = obj.getClass();
            while (c != null) {
                try {
                    m = c.getDeclaredMethod(methodName);
                    m.setAccessible(true);
                    break;
                } catch (NoSuchMethodException e) {
                    c = c.getSuperclass();
                    m = null;
                } catch (Throwable t) {
                    return null;
                }
            }
            if (m == null) return null;
            METHOD_CACHE.put(key, m);
        }
        try {
            return m.invoke(obj);
        } catch (Throwable t) {
            return null;
        }
    }

    public static String callString(Object obj, String methodName) {
        Object v = call(obj, methodName);
        return v instanceof String ? (String) v : null;
    }
}
