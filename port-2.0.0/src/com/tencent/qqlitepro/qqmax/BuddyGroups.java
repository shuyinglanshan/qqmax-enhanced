package com.tencent.qqlitepro.qqmax;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

/**
 * Friend groups in the contact list — port of M2.6's
 * momoi.mod.qqpro.hook.enhance.BuddyGroups (miuiX round).
 *
 * Data layer (1:1): categories come from the session's
 * IKernelBuddyService — getBuddyListFromCache(KNOMAL) first
 * (shown immediately as "cached"), then getBuddyListV2(true,
 * KNOMAL, IBuddyListCallback) for the fresh list. Requests are
 * throttled to one per 30 s, keyed to the account uid (an
 * account change resets everything), exactly like M2.6.
 *
 * Rendering: in M2.6 the host's ContactListFragment.rebuild
 * calls BuddyGroups.append(out, friends) while building its
 * list. This host's rebuild builds the same list with the same
 * momoi SectionHeaderItem class (it already emits "好友" /
 * "群聊" section headers itself — the class and its rendering
 * are host-native here), so the module hooks rebuild: it
 * captures the arguments, and after the original build it
 * splices the friends segment in place — replacing
 * [header("好友"), friends...] with M2.6 append()'s output
 * ([header("好友"), per-category header "名称 · 人数" + that
 * category's buddies in buddyUids order, leftover header
 * "分组资料未覆盖的好友" + the rest], or [header("好友"),
 * header(status), friends...] while no categories are known).
 * When fresh categories land, rebuild is re-invoked with the
 * captured arguments — the module-side equivalent of M2.6's
 * refreshFriendGroups(), which this host does not have.
 * Anything unidentifiable leaves the list untouched.
 * Switch: friend_groups (default on).
 */
public final class BuddyGroups {
    private BuddyGroups() {}

    public static final String KEY = "friend_groups";

    public static boolean enabled() {
        try { return Cfg.getBool(KEY, true); }
        catch (Throwable t) { return true; }
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long REQUEST_INTERVAL_MS = 30000L;

    private static volatile String owner = "";
    private static volatile List<Object> categories =
            Collections.emptyList();
    private static volatile boolean inFlight;
    private static volatile long lastRequest;
    private static volatile String status = "";
    private static volatile long revision;

    private static Object lastFragment;
    private static Object[] lastRebuildArgs;

    // ------------------------------------------------ hooks

    public static void install(ClassLoader cl) {
        try {
            Class<?> cls = HostCl.c(
                    "com.tencent.qqnt.watch.contact.ui.ContactListFragment");
            Method rebuild = null;
            Method onCreate = null;
            Method onResume = null;
            for (Method m : cls.getDeclaredMethods()) {
                Class<?>[] pt = m.getParameterTypes();
                if (m.getName().equals("rebuild") && pt.length == 3) {
                    rebuild = m;
                }
                if (m.getName().equals("onCreate") && pt.length == 1) {
                    onCreate = m;
                }
                if (m.getName().equals("onResume") && pt.length == 0) {
                    onResume = m;
                }
            }
            if (rebuild != null) {
                final Method fr = rebuild;
                fr.setAccessible(true);
                XposedBridge.hookMethod(fr, new XC_MethodHook() {
                    @Override protected void beforeHookedMethod(
                            MethodHookParam p) {
                        lastFragment = p.thisObject;
                        lastRebuildArgs = p.args == null ? null
                                : p.args.clone();
                        request(p.thisObject);
                    }
                    @Override protected void afterHookedMethod(
                            MethodHookParam p) {
                        try {
                            splice(p.thisObject);
                        } catch (Throwable t) {
                            Kernel.log("[好友分组] splice 异常: " + t);
                        }
                    }
                });
            }
            XC_MethodHook requestHook = new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    request(p.thisObject);
                }
            };
            if (onCreate != null) XposedBridge.hookMethod(onCreate, requestHook);
            if (onResume != null) XposedBridge.hookMethod(onResume, requestHook);
            Kernel.log("[好友分组] BuddyGroups 移植已装载 rebuild="
                    + (rebuild != null));
        } catch (Throwable t) {
            Kernel.log("[好友分组] install 失败: " + t);
        }
    }

    // ------------------------------------------------ request (M2.6)

    private static void request(final Object host) {
        if (!enabled() || host == null) return;
        try {
            String cur = currentUid();
            if (!cur.equals(owner)) {
                owner = cur;
                categories = Collections.emptyList();
                inFlight = false;
                lastRequest = 0;
                revision++;
            }
            if (cur.length() == 0 || inFlight) return;
            long now = SystemClock.uptimeMillis();
            if (lastRequest != 0 && now - lastRequest < REQUEST_INTERVAL_MS) {
                return;
            }
            inFlight = true;
            lastRequest = now;
            status = "正在读取 QQ 分组";
            new Thread(new Runnable() {
                @Override public void run() {
                    try {
                        Object svc = buddyService();
                        if (svc == null) {
                            inFlight = false;
                            status = "分组不可用：好友服务不可用";
                            revision++;
                            return;
                        }
                        ClassLoader hcl = svc.getClass().getClassLoader();
                        Object knomal = enumConstant(hcl,
                                "com.tencent.qqnt.kernel.nativeinterface.BuddyListReqType",
                                "KNOMAL");
                        // Cache first (M2.6 shows it immediately).
                        try {
                            Method cache = Kernel.findMethod(
                                    svc.getClass(), "getBuddyListFromCache", 1);
                            if (cache != null) {
                                Object v = Kernel.call(cache, svc, knomal);
                                if (v instanceof List
                                        && !((List<?>) v).isEmpty()) {
                                    categories = new ArrayList<Object>(
                                            (List<?>) v);
                                    status = "已显示 QQ 缓存分组";
                                    revision++;
                                    triggerRebuild();
                                }
                            }
                        } catch (Throwable ignored) {}
                        Method v2 = Kernel.findMethod(svc.getClass(),
                                "getBuddyListV2", 3);
                        if (v2 == null) {
                            inFlight = false;
                            return;
                        }
                        Class<?> cbType = v2.getParameterTypes()[2];
                        final String reqOwner = owner;
                        Object cb = Proxy.newProxyInstance(
                                cbType.getClassLoader(),
                                new Class<?>[]{cbType}, new InvocationHandler() {
                                    @Override
                                    public Object invoke(Object p, Method m,
                                                         Object[] args) {
                                        if ("onResult".equals(m.getName())
                                                && args != null
                                                && args.length == 3) {
                                            int code = args[0] instanceof Number
                                                    ? ((Number) args[0]).intValue()
                                                    : -1;
                                            inFlight = false;
                                            if (reqOwner.equals(owner)) {
                                                if (code == 0
                                                        && args[2] instanceof List) {
                                                    categories =
                                                            new ArrayList<Object>(
                                                                    (List<?>) args[2]);
                                                    status = "";
                                                } else {
                                                    status = "分组不可用：读取失败（"
                                                            + code + "）";
                                                }
                                                revision++;
                                                triggerRebuild();
                                            }
                                        }
                                        Class<?> rt = m.getReturnType();
                                        if (rt == boolean.class) return Boolean.FALSE;
                                        if (rt == int.class) return Integer.valueOf(0);
                                        if (rt == long.class) return Long.valueOf(0L);
                                        return null;
                                    }
                                });
                        Kernel.call(v2, svc, Boolean.TRUE, knomal, cb);
                    } catch (Throwable t) {
                        inFlight = false;
                        status = "分组不可用：" + t.getMessage();
                        revision++;
                        Kernel.log("[好友分组] request 失败: " + t);
                    }
                }
            }, "qqmax125-buddy-groups").start();
        } catch (Throwable t) {
            Kernel.log("[好友分组] request 异常: " + t);
        }
    }

    private static String currentUid() {
        try {
            Class<?> mq = HostCl.c("mqq.app.MobileQQ");
            Object app = mq.getMethod("getMobileQQ").invoke(null);
            if (app == null) return "";
            Object rt = app.getClass().getMethod("peekAppRuntime")
                    .invoke(app);
            if (rt == null) return "";
            Object u = rt.getClass().getMethod("getCurrentUid").invoke(rt);
            return u == null ? "" : String.valueOf(u);
        } catch (Throwable t) {
            return "";
        }
    }

    private static Object buddyService() {
        try {
            Class<?> util = HostCl.c("com.tencent.qqnt.msg.KernelServiceUtil");
            Object session = util.getMethod("g").invoke(null);
            if (session == null) return null;
            Method m = null;
            Class<?> c = session.getClass();
            while (c != null && m == null) {
                for (Method mm : c.getDeclaredMethods()) {
                    if (mm.getName().equals("getBuddyService")
                            && mm.getParameterTypes().length == 0) {
                        m = mm;
                        break;
                    }
                }
                if (m == null) c = c.getSuperclass();
            }
            if (m == null) return null;
            m.setAccessible(true);
            return m.invoke(session);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object enumConstant(ClassLoader hcl, String clsName,
                                       String name) throws Exception {
        Class<?> cls = Class.forName(clsName, false, hcl);
        for (Object c : cls.getEnumConstants()) {
            if (name.equals(String.valueOf(c))) return c;
        }
        return null;
    }

    /** Re-run the host's rebuild with its last arguments — the
     *  module equivalent of M2.6's refreshFriendGroups(). */
    private static void triggerRebuild() {
        MAIN.post(new Runnable() {
            @Override public void run() {
                try {
                    Object frag = lastFragment;
                    Object[] args = lastRebuildArgs;
                    if (frag == null || args == null) return;
                    Method rebuild = null;
                    Class<?> c = frag.getClass();
                    while (c != null && rebuild == null) {
                        for (Method m : c.getDeclaredMethods()) {
                            if (m.getName().equals("rebuild")
                                    && m.getParameterTypes().length == 3) {
                                rebuild = m;
                                break;
                            }
                        }
                        if (rebuild == null) c = c.getSuperclass();
                    }
                    if (rebuild == null) return;
                    rebuild.setAccessible(true);
                    rebuild.invoke(frag, args);
                } catch (Throwable t) {
                    Kernel.log("[好友分组] 触发重建失败: " + t);
                }
            }
        });
    }

    // ------------------------------------------------ splice (M2.6 append)

    private static void splice(Object fragment) {
        if (!enabled()) return;
        List<Object> list = findBuiltList(fragment);
        if (list == null) return;
        int headIdx = -1;
        int segEnd = -1;
        for (int i = 0; i < list.size(); i++) {
            Object it = list.get(i);
            if (isHeader(it, "好友")) { headIdx = i; break; }
        }
        if (headIdx < 0) return;
        for (int i = headIdx + 1; i < list.size(); i++) {
            if (isHeader(list.get(i), null)) { segEnd = i; break; }
        }
        if (segEnd < 0) segEnd = list.size();
        ArrayList<Object> friends = new ArrayList<Object>();
        for (int i = headIdx + 1; i < segEnd; i++) friends.add(list.get(i));
        // Idempotence: a segment that already carries group
        // headers is left alone (rebuild re-runs splice).
        for (Object f : friends) {
            if (isHeader(f, null)) return;
        }
        ArrayList<Object> replacement = new ArrayList<Object>();
        appendInto(replacement, friends, fragment);
        // replacement already starts with the "好友" header.
        ArrayList<Object> rebuilt = new ArrayList<Object>();
        for (int i = 0; i < headIdx; i++) rebuilt.add(list.get(i));
        rebuilt.addAll(replacement);
        for (int i = segEnd; i < list.size(); i++) rebuilt.add(list.get(i));
        list.clear();
        list.addAll(rebuilt);
        notifyAdapter(fragment);
    }

    /** M2.6 append(out, friends) operating on plain objects. */
    private static void appendInto(List<Object> out, List<Object> friends,
                                   Object fragment) {
        out.add(newHeader(fragment, "好友"));
        if (!enabled()) {
            out.addAll(friends);
            return;
        }
        String cur = currentUid();
        if (!owner.equals(cur)) {
            out.addAll(friends);
            return;
        }
        List<Object> cats = categories;
        if (cats.isEmpty()) {
            if (status.length() > 0) out.add(newHeader(fragment, status));
            out.addAll(friends);
            return;
        }
        LinkedHashMap<String, Object> byUid =
                new LinkedHashMap<String, Object>();
        ArrayList<Object> others = new ArrayList<Object>();
        for (Object item : friends) {
            if (item != null && item.getClass().getName().endsWith(
                    "contact.ui.item.ContactItem")) {
                String uid = Refl.getString(item, "uid");
                if (uid != null) byUid.put(uid, item);
                else others.add(item);
            } else {
                others.add(item);
            }
        }
        // Dedupe by categoryId, sort by (categorySortId, categoryId).
        LinkedHashMap<Integer, Object> dedup =
                new LinkedHashMap<Integer, Object>();
        for (Object cat : cats) {
            int id = Refl.getInt(cat, "categoryId", 0);
            if (!dedup.containsKey(Integer.valueOf(id))) {
                dedup.put(Integer.valueOf(id), cat);
            }
        }
        ArrayList<Object> sorted = new ArrayList<Object>(dedup.values());
        Collections.sort(sorted, new Comparator<Object>() {
            @Override public int compare(Object a, Object b) {
                int sa = Refl.getInt(a, "categorySortId", 0);
                int sb = Refl.getInt(b, "categorySortId", 0);
                if (sa != sb) return sa < sb ? -1 : 1;
                int ia = Refl.getInt(a, "categoryId", 0);
                int ib = Refl.getInt(b, "categoryId", 0);
                return ia == ib ? 0 : (ia < ib ? -1 : 1);
            }
        });
        for (Object cat : sorted) {
            Object uidsObj = Refl.getField(cat, "buddyUids");
            ArrayList<Object> members = new ArrayList<Object>();
            if (uidsObj instanceof List) {
                for (Object u : (List<?>) uidsObj) {
                    Object item = byUid.remove(String.valueOf(u));
                    if (item != null) members.add(item);
                }
            }
            String name = Refl.getString(cat, "categroyName");
            if (name == null || name.trim().length() == 0) {
                name = "未命名分组（"
                        + Refl.getInt(cat, "categoryId", 0) + "）";
            }
            out.add(newHeader(fragment, name + " · " + members.size()));
            out.addAll(members);
        }
        if (!byUid.isEmpty() || !others.isEmpty()) {
            out.add(newHeader(fragment, "分组资料未覆盖的好友"));
            out.addAll(byUid.values());
            out.addAll(others);
        }
        if (status.contains("失败") || status.contains("缓存")) {
            out.add(newHeader(fragment, status));
        }
    }

    private static Object newHeader(Object fragment, String text) {
        try {
            Class<?> cls = Class.forName(
                    "momoi.mod.qqpro.hook.contact.SectionHeaderItem",
                    false, HostCl.get());
            return cls.getConstructor(String.class).newInstance(text);
        } catch (Throwable t) {
            Kernel.log("[好友分组] SectionHeaderItem 构造失败: " + t);
            return null;
        }
    }

    private static boolean isHeader(Object item, String wantText) {
        if (item == null) return false;
        if (!item.getClass().getName().equals(
                "momoi.mod.qqpro.hook.contact.SectionHeaderItem")) {
            return false;
        }
        if (wantText == null) return true;
        try {
            Method g = item.getClass().getMethod("getTitle");
            Object t = g.invoke(item);
            return wantText.equals(t == null ? null : String.valueOf(t));
        } catch (Throwable t) {
            return false;
        }
    }

    /** The built list lives in one of the fragment's List
     *  fields; find the one containing the "好友" header. */
    private static List<Object> findBuiltList(Object fragment) {
        try {
            Class<?> c = fragment.getClass();
            while (c != null) {
                for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                    if (!List.class.isAssignableFrom(f.getType())) continue;
                    f.setAccessible(true);
                    Object v = f.get(fragment);
                    if (v instanceof List) {
                        @SuppressWarnings("unchecked")
                        List<Object> list = (List<Object>) v;
                        for (Object it : list) {
                            if (isHeader(it, "好友")) return list;
                        }
                    }
                }
                c = c.getSuperclass();
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static void notifyAdapter(Object fragment) {
        try {
            Class<?> c = fragment.getClass();
            while (c != null) {
                for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                    f.setAccessible(true);
                    Object v = f.get(fragment);
                    if (v == null) continue;
                    String n = v.getClass().getName();
                    if (n.contains("Adapter") || n.contains("adapter")) {
                        try {
                            Method m = v.getClass().getMethod(
                                    "notifyDataSetChanged");
                            m.invoke(v);
                            return;
                        } catch (Throwable ignored) {}
                    }
                }
                c = c.getSuperclass();
            }
        } catch (Throwable ignored) {}
    }
}
