package com.tencent.qqlitepro.util;

/** 简易反射字段读取（精华消息等场景用） */
public final class Reflect {
    private Reflect() {
    }

    public static Object field(Object o, String name) {
        if (o == null || name == null) {
            return null;
        }
        for (Class<?> c = o.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                java.lang.reflect.Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(o);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }
}
