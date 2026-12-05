package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.ImageView;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

/**
 * M2.6 ports for the two emotion-panel features (mechanisms
 * verified line-by-line against the M2.6 package):
 *
 *  1. System emotion six columns — momoi's SystemEmotionSixColumn:
 *     when the host's SystemEmotionFragment builds its view, swap
 *     the grid's layout manager for a 6-column GridLayoutManager,
 *     retune the cell size (adapter gridSize), clear the item
 *     ImageView padding/scale so faces fill their cells, and
 *     prepend the FULL system-face list (QQSysFaceUtil companion
 *     h()/j()) to the adapter data — the stock panel only carries
 *     a subset. Switch: {@link #KEY_SIX}, default on.
 *
 *  2. Favorite emotions sorted by recent use — momoi's
 *     FavEmotionRecentOrder: taps on the favorite-emotion grid are
 *     timestamped into a local prefs file; the adapter list is
 *     re-sorted used-first (newest first), never-used entries keep
 *     their original relative order, and favorites seen for the
 *     first time are stamped "now" so they bubble to the front.
 *     Switch: {@link #KEY_FAV}, default on.
 *
 * Everything host-side is reached reflectively: the host's field
 * names in these classes are obfuscated single letters, so fields
 * are located by TYPE (each adapter has exactly one List field;
 * SystemAndEmojiEmotionInfo's two int fields are emotionType then
 * code, in declaration order — both verified in the M2.6 dex).
 * RecyclerView is only ever touched through reflection, and its
 * OnChildAttachStateChangeListener (an interface) is proxied.
 */
public final class EmotionPanel {
    private EmotionPanel() {}

    public static final String KEY_SIX = "emotion_six_columns";
    public static final String KEY_FAV = "fav_emotion_recent";

    private static final String SYS_FRAGMENT =
            "com.tencent.qqnt.watch.emotion.system.SystemEmotionFragment";
    private static final String SYS_ADAPTER =
            "com.tencent.qqnt.watch.emotion.system.SystemEmotionGridAdapter";
    private static final String FAV_FRAGMENT =
            "com.tencent.qqnt.watch.emotion.fav.FavEmotionFragment";
    private static final String FAV_ADAPTER =
            "com.tencent.qqnt.watch.emotion.fav.FavEmotionGridAdapter";
    private static final String RECYCLER =
            "androidx.recyclerview.widget.RecyclerView";
    private static final String GLM =
            "androidx.recyclerview.widget.GridLayoutManager";
    private static final String ATTACH_LISTENER =
            "androidx.recyclerview.widget.RecyclerView$OnChildAttachStateChangeListener";

    private static final String PREF = "qqmax125_emoji_recent";
    private static final String KNOWN_KEY = "known_fav_keys_v1";
    private static final int MAX_RECENT = 200;

    private static boolean installed;
    private static List<Object> cachedFaces;
    private static final Map<Object, Boolean> tunedGrids =
            Collections.synchronizedMap(new WeakHashMap<Object, Boolean>());
    private static final Map<Object, Boolean> recordedAdapters =
            Collections.synchronizedMap(new WeakHashMap<Object, Boolean>());

    // ------------------------------------------------------------ install

    public static synchronized void install(final ClassLoader cl) {
        if (installed) return;
        installed = true;
        hookFragment(cl, SYS_FRAGMENT, true);
        hookFragment(cl, FAV_FRAGMENT, false);
    }

    private static void hookFragment(final ClassLoader cl, String name,
                                     final boolean system) {
        try {
            Class<?> frag = Class.forName(name, false, cl);
            Method y0 = null;
            for (Method m : frag.getDeclaredMethods()) {
                if ((m.getName().equals("Y_0") || m.getName().equals("Y"))
                        && m.getParameterTypes().length == 3
                        && View.class.isAssignableFrom(m.getReturnType())) {
                    y0 = m;
                    break;
                }
            }
            if (y0 == null) {
                Kernel.log("[表情面板] " + name + " 视图构建方法未找到");
                return;
            }
            XposedBridge.hookMethod(y0, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        Object r = param.getResult();
                        if (r instanceof View) {
                            applyDelayed(param.thisObject, (View) r, system);
                        }
                    } catch (Throwable t) {
                        Kernel.log("[表情面板] 注入异常: " + t);
                    }
                }
            });
            // Data arrives asynchronously (viewModel), so re-apply
            // on resume against the fragment's current view.
            Method onResume = null;
            try {
                onResume = frag.getDeclaredMethod("onResume");
            } catch (Throwable ignored) {}
            if (onResume != null) {
                XposedBridge.hookMethod(onResume, new XC_MethodHook() {
                    @Override protected void afterHookedMethod(MethodHookParam param) {
                        try {
                            Object v = callNoArg(param.thisObject, "getView");
                            if (v instanceof View) {
                                applyDelayed(param.thisObject, (View) v, system);
                            }
                        } catch (Throwable t) {
                            Kernel.log("[表情面板] onResume 补注入异常: " + t);
                        }
                    }
                });
            }
            Kernel.log("[表情面板] hook 已装: " + name);
        } catch (Throwable t) {
            Kernel.log("[表情面板] " + name + " 装载失败: " + t);
        }
    }

    /** Apply now and twice more shortly after, to catch async data. */
    private static void applyDelayed(final Object fragment, final View root,
                                     final boolean system) {
        Runnable once = new Runnable() {
            @Override public void run() {
                try {
                    if (system) applySix(fragment, root);
                    else applyFav(fragment, root);
                } catch (Throwable t) {
                    Kernel.log("[表情面板] apply 异常: " + t);
                }
            }
        };
        once.run();
        root.postDelayed(once, 350L);
        root.postDelayed(once, 1200L);
    }

    // ------------------------------------------------------------ six columns

    private static void applySix(Object fragment, View root) {
        if (!Cfg.getBool(KEY_SIX, true)) return;
        Object adapter = fieldByType(fragment, SYS_ADAPTER);
        if (adapter == null) return;
        View grid = findGrid(root, adapter);
        if (grid == null) return;
        Context ctx = grid.getContext();
        ClassLoader hcl = fragment.getClass().getClassLoader();
        try {
            Class<?> glmCls = Class.forName(GLM, false, hcl);
            Constructor<?> ctor = glmCls.getConstructor(
                    Context.class, int.class);
            Object glm = ctor.newInstance(ctx, Integer.valueOf(6));
            callOneArg(grid, "setLayoutManager", glm);
        } catch (Throwable t) {
            Kernel.log("[表情六列] 换布局管理器失败: " + t);
            return;
        }
        grid.setPadding(dp(ctx, 8), dp(ctx, 6), dp(ctx, 8), dp(ctx, 6));
        applyCellSize(grid, adapter);
        fillFaces(adapter);
        tuneAll(grid);
        installAttachTuning(grid);
        Kernel.log("[表情六列] 已应用六列");
    }

    private static void applyCellSize(View grid, Object adapter) {
        Context ctx = grid.getContext();
        int width = grid.getWidth();
        if (width <= 0) width = ctx.getResources()
                .getDisplayMetrics().widthPixels;
        int usable = width - 2 * dp(ctx, 8);
        if (usable <= 0) return;
        int cell = Math.max(1, (usable - 5 * dp(ctx, 6)) / 6);
        Field f = singleIntField(adapter);
        if (f == null) return;
        try {
            if (f.getInt(adapter) != cell) {
                f.setInt(adapter, cell);
                notifyChanged(adapter);
            }
        } catch (Throwable t) {
            Kernel.log("[表情六列] gridSize 写入失败: " + t);
        }
    }

    /** Prepend the full system-face list, mirroring M2.6's fill(). */
    private static void fillFaces(Object adapter) {
        List<Object> faces = buildFaces(adapter.getClass().getClassLoader());
        if (faces.isEmpty()) return;
        List<Object> data = listFieldValue(adapter);
        if (data == null) return;
        ArrayList<Object> merged = new ArrayList<Object>(faces.size() + data.size());
        merged.addAll(faces);
        for (Object item : data) {
            if (item != null && emotionTypeOf(item) != 1) merged.add(item);
        }
        if (sameByCode(data, merged)) return;
        if (setListField(adapter, merged)) {
            notifyChanged(adapter);
            Kernel.log("[表情六列] 已补齐系统表情: " + faces.size() + " 个");
        }
    }

    private static List<Object> buildFaces(ClassLoader hcl) {
        if (cachedFaces != null) return cachedFaces;
        ArrayList<Object> out = new ArrayList<Object>();
        try {
            Class<?> util = Class.forName(
                    "com.tencent.qqnt.emotion.utils.QQSysFaceUtil", false, hcl);
            Object companion = null;
            for (Field f : util.getDeclaredFields()) {
                if (f.getType().getName().contains("Companion")) {
                    f.setAccessible(true);
                    companion = f.get(null);
                    if (companion != null) break;
                }
            }
            if (companion == null) {
                Kernel.log("[表情六列] QQSysFaceUtil 伴生对象未找到");
                cachedFaces = out;
                return out;
            }
            Method h = findMethod(companion.getClass(), "h", 0);
            Method j = findMethod(companion.getClass(), "j", 1);
            Class<?> infoCls = Class.forName(
                    "com.tencent.qqnt.emotion.info.SystemAndEmojiEmotionInfo",
                    false, hcl);
            Constructor<?> ctor = infoCls.getConstructor(
                    int.class, int.class, String.class);
            if (h != null && j != null) {
                Object ids = h.invoke(companion);
                if (ids instanceof List) {
                    for (Object idObj : (List<?>) ids) {
                        if (!(idObj instanceof Number)) continue;
                        int id = ((Number) idObj).intValue();
                        Object ok = j.invoke(companion, Integer.valueOf(id));
                        if (Boolean.TRUE.equals(ok)) {
                            out.add(ctor.newInstance(
                                    Integer.valueOf(1), Integer.valueOf(id), ""));
                        }
                    }
                }
            }
        } catch (Throwable t) {
            Kernel.log("[表情六列] 系统表情枚举失败: " + t);
        }
        cachedFaces = out;
        return out;
    }

    private static boolean sameByCode(List<Object> a, List<Object> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            Object x = a.get(i), y = b.get(i);
            if (x == null || y == null) {
                if (x != y) return false;
                continue;
            }
            if (emotionTypeOf(x) != emotionTypeOf(y)
                    || codeOf(x) != codeOf(y)) return false;
        }
        return true;
    }

    /** First int field in declaration order (emotionType), per dex layout. */
    private static int emotionTypeOf(Object info) {
        Integer named = intByName(info, "emotionType");
        if (named != null) return named.intValue();
        int[] ints = intFieldsInOrder(info);
        return ints.length > 0 ? ints[0] : -1;
    }

    private static int codeOf(Object info) {
        Integer named = intByName(info, "code");
        if (named != null) return named.intValue();
        int[] ints = intFieldsInOrder(info);
        return ints.length > 1 ? ints[1] : -1;
    }

    // ------------------------------------------------------------ item tuning

    private static void tuneAll(View grid) {
        if (!(grid instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) grid;
        for (int i = 0; i < vg.getChildCount(); i++) tuneItem(vg.getChildAt(i));
    }

    private static void tuneItem(View item) {
        ImageView iv = findImage(item);
        if (iv == null) return;
        try {
            if (iv.getScaleType() != ImageView.ScaleType.FIT_CENTER) {
                iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            }
            Object parent = iv.getParent();
            if (parent instanceof View) {
                ((View) parent).setPadding(0, 0, 0, 0);
            }
            ViewGroup.LayoutParams lp = iv.getLayoutParams();
            if (lp != null && (lp.width != -1 || lp.height != -1)) {
                lp.width = -1;
                lp.height = -1;
                iv.setLayoutParams(lp);
            }
        } catch (Throwable ignored) {}
    }

    private static ImageView findImage(View view) {
        if (view instanceof ImageView) return (ImageView) view;
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                ImageView found = findImage(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void installAttachTuning(final View grid) {
        if (tunedGrids.containsKey(grid)) return;
        tunedGrids.put(grid, Boolean.TRUE);
        try {
            ClassLoader hcl = grid.getClass().getClassLoader();
            Class<?> iface = Class.forName(ATTACH_LISTENER, false, hcl);
            Object listener = Proxy.newProxyInstance(hcl,
                    new Class<?>[]{iface}, new InvocationHandler() {
                        @Override public Object invoke(Object proxy, Method method,
                                                       Object[] args) {
                            if ("onChildViewAttachedToWindow".equals(method.getName())
                                    && args != null && args.length == 1
                                    && args[0] instanceof View) {
                                tuneItem((View) args[0]);
                            }
                            return null;
                        }
                    });
            callOneArg(grid, "addOnChildAttachStateChangeListener", listener);
        } catch (Throwable t) {
            Kernel.log("[表情六列] attach 监听装载失败: " + t);
        }
    }

    // ------------------------------------------------------------ fav recent order

    private static void applyFav(Object fragment, View root) {
        if (!Cfg.getBool(KEY_FAV, true)) return;
        Object adapter = fieldByType(fragment, FAV_ADAPTER);
        if (adapter == null) return;
        View grid = findGrid(root, adapter);
        if (grid == null) return;
        SharedPreferences prefs = root.getContext()
                .getSharedPreferences(PREF, 0);
        List<Object> data = listFieldValue(adapter);
        if (data != null && !data.isEmpty()) {
            markNewFavorites(prefs, data);
            reorder(adapter, prefs, false);
        }
        installTapRecorder(grid, adapter, prefs);
    }

    private static void installTapRecorder(final View grid, final Object adapter,
                                           final SharedPreferences prefs) {
        if (recordedAdapters.containsKey(adapter)) return;
        recordedAdapters.put(adapter, Boolean.TRUE);
        final TapRecorder recorder = new TapRecorder(grid, adapter, prefs);
        if (grid instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) grid;
            for (int i = 0; i < vg.getChildCount(); i++) {
                vg.getChildAt(i).setOnTouchListener(recorder);
            }
        }
        try {
            ClassLoader hcl = grid.getClass().getClassLoader();
            Class<?> iface = Class.forName(ATTACH_LISTENER, false, hcl);
            Object listener = Proxy.newProxyInstance(hcl,
                    new Class<?>[]{iface}, new InvocationHandler() {
                        @Override public Object invoke(Object proxy, Method method,
                                                       Object[] args) {
                            if (args != null && args.length == 1
                                    && args[0] instanceof View) {
                                if ("onChildViewAttachedToWindow".equals(method.getName())) {
                                    ((View) args[0]).setOnTouchListener(recorder);
                                } else if ("onChildViewDetachedFromWindow".equals(method.getName())) {
                                    ((View) args[0]).setOnTouchListener(null);
                                }
                            }
                            return null;
                        }
                    });
            callOneArg(grid, "addOnChildAttachStateChangeListener", listener);
        } catch (Throwable t) {
            Kernel.log("[收藏表情] attach 监听装载失败: " + t);
        }
    }

    /** Records taps (not long-presses, not scrolls) like M2.6 does. */
    private static final class TapRecorder implements View.OnTouchListener {
        private final View grid;
        private final Object adapter;
        private final SharedPreferences prefs;
        private View downView;
        private long downAt;
        private float downX;
        private float downY;

        TapRecorder(View grid, Object adapter, SharedPreferences prefs) {
            this.grid = grid;
            this.adapter = adapter;
            this.prefs = prefs;
        }

        @Override public boolean onTouch(View v, MotionEvent e) {
            try {
                int action = e.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    downView = v;
                    downAt = e.getEventTime();
                    downX = e.getX();
                    downY = e.getY();
                    return false;
                }
                if (action == MotionEvent.ACTION_CANCEL) {
                    downView = null;
                    return false;
                }
                if (action != MotionEvent.ACTION_UP) return false;
                if (v != downView) return false;
                downView = null;
                if (e.getEventTime() - downAt
                        > ViewConfiguration.getLongPressTimeout()) return false;
                float slop = ViewConfiguration.get(v.getContext())
                        .getScaledTouchSlop();
                float dx = e.getX() - downX;
                float dy = e.getY() - downY;
                if (dx * dx + dy * dy > slop * slop) return false;
                Integer pos = callIntArg(grid, "getChildAdapterPosition", v);
                if (pos == null || pos.intValue() < 0) return false;
                List<Object> data = listFieldValue(adapter);
                if (data == null || pos.intValue() >= data.size()) return false;
                String key = keyOf(data.get(pos.intValue()));
                if (key == null) return false;
                prefs.edit().putLong(key, System.currentTimeMillis()).apply();
                final Object ad = adapter;
                final SharedPreferences pf = prefs;
                v.postDelayed(new Runnable() {
                    @Override public void run() {
                        reorder(ad, pf, true);
                    }
                }, 700L);
            } catch (Throwable t) {
                Kernel.log("[收藏表情] 记录点击失败: " + t);
            }
            return false;
        }
    }

    private static void markNewFavorites(SharedPreferences prefs,
                                         List<Object> data) {
        try {
            Set<String> known = prefs.getStringSet(KNOWN_KEY, null);
            HashSet<String> current = new HashSet<String>();
            for (Object item : data) {
                String k = item == null ? null : keyOf(item);
                if (k != null) current.add(k);
            }
            if (current.isEmpty()) return;
            if (known == null || known.isEmpty()) {
                prefs.edit().putStringSet(KNOWN_KEY, current).apply();
                return;
            }
            long now = System.currentTimeMillis();
            long bump = 0;
            SharedPreferences.Editor ed = prefs.edit();
            boolean dirty = false;
            for (Object item : data) {
                String k = item == null ? null : keyOf(item);
                if (k != null && !known.contains(k)) {
                    ed.putLong(k, now + bump++);
                    dirty = true;
                }
            }
            if (!current.equals(known)) {
                ed.putStringSet(KNOWN_KEY, current);
                dirty = true;
            }
            if (dirty) ed.apply();
        } catch (Throwable t) {
            Kernel.log("[收藏表情] 新收藏标记失败: " + t);
        }
    }

    private static void reorder(Object adapter, SharedPreferences prefs,
                                boolean notify) {
        try {
            List<Object> data = listFieldValue(adapter);
            if (data == null || data.isEmpty()) return;
            final Map<String, Long> ts = loadTimestamps(prefs);
            if (ts.isEmpty()) return;
            ArrayList<Object> used = new ArrayList<Object>();
            ArrayList<Object> unused = new ArrayList<Object>();
            for (Object item : data) {
                String k = item == null ? null : keyOf(item);
                if (k != null && ts.containsKey(k)) used.add(item);
                else unused.add(item);
            }
            if (used.isEmpty()) return;
            Collections.sort(used, new Comparator<Object>() {
                @Override public int compare(Object a, Object b) {
                    long ta = tsOf(ts, a);
                    long tb = tsOf(ts, b);
                    return ta < tb ? 1 : (ta > tb ? -1 : 0);
                }
            });
            ArrayList<Object> target = new ArrayList<Object>(data.size());
            target.addAll(used);
            target.addAll(unused);
            boolean same = true;
            for (int i = 0; i < data.size(); i++) {
                if (data.get(i) != target.get(i)) { same = false; break; }
            }
            if (same) return;
            try {
                for (int i = 0; i < target.size(); i++) {
                    data.set(i, target.get(i));
                }
            } catch (UnsupportedOperationException uoe) {
                if (!setListField(adapter, target)) return;
            }
            if (notify) notifyChanged(adapter);
        } catch (Throwable t) {
            Kernel.log("[收藏表情] 重排失败: " + t);
        }
    }

    private static long tsOf(Map<String, Long> ts, Object item) {
        String k = item == null ? null : keyOf(item);
        Long v = k == null ? null : ts.get(k);
        return v == null ? 0L : v.longValue();
    }

    private static Map<String, Long> loadTimestamps(SharedPreferences prefs) {
        HashMap<String, Long> out = new HashMap<String, Long>();
        try {
            Map<String, ?> all = prefs.getAll();
            ArrayList<Map.Entry<String, Long>> entries =
                    new ArrayList<Map.Entry<String, Long>>();
            for (Map.Entry<String, ?> e : all.entrySet()) {
                if (e.getValue() instanceof Long) {
                    entries.add(new java.util.AbstractMap.SimpleEntry<String, Long>(
                            e.getKey(), (Long) e.getValue()));
                }
            }
            Collections.sort(entries,
                    new Comparator<Map.Entry<String, Long>>() {
                        @Override public int compare(
                                Map.Entry<String, Long> a,
                                Map.Entry<String, Long> b) {
                            return b.getValue().compareTo(a.getValue());
                        }
                    });
            int n = Math.min(entries.size(), MAX_RECENT);
            for (int i = 0; i < n; i++) {
                out.put(entries.get(i).getKey(), entries.get(i).getValue());
            }
        } catch (Throwable t) {
            Kernel.log("[收藏表情] 时间戳读取失败: " + t);
        }
        return out;
    }

    /** M2.6's key: resId, else md5, else epId_eId_emoId. */
    private static String keyOf(Object data) {
        if (data == null) return null;
        String resId = Refl.getString(data, "resId");
        if (resId != null && resId.trim().length() > 0) return resId;
        String md5 = Refl.getString(data, "md5");
        if (md5 != null && md5.trim().length() > 0) return md5;
        String epId = Refl.getString(data, "epId");
        String eId = Refl.getString(data, "eId");
        String combo = (epId == null ? "" : epId) + "_"
                + (eId == null ? "" : eId) + "_"
                + Refl.getInt(data, "emoId", 0);
        return combo.trim().length() > 0 ? combo : null;
    }

    // ------------------------------------------------------------ reflection helpers

    private static View findGrid(View node, Object adapter) {
        if (node == null || adapter == null) return null;
        if (RECYCLER.equals(node.getClass().getName())) {
            Object a = callNoArg(node, "getAdapter");
            if (a == adapter) return node;
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findGrid(vg.getChildAt(i), adapter);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static Object fieldByType(Object owner, String typeName) {
        Class<?> c = owner.getClass();
        while (c != null) {
            for (Field f : c.getDeclaredFields()) {
                if (f.getType().getName().equals(typeName)) {
                    try {
                        f.setAccessible(true);
                        return f.get(owner);
                    } catch (Throwable t) {
                        return null;
                    }
                }
            }
            c = c.getSuperclass();
        }
        return null;
    }

    private static Field singleListField(Object owner) {
        Class<?> c = owner.getClass();
        while (c != null) {
            for (Field f : c.getDeclaredFields()) {
                if (List.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    return f;
                }
            }
            c = c.getSuperclass();
        }
        return null;
    }

    private static Field singleIntField(Object owner) {
        Class<?> c = owner.getClass();
        while (c != null) {
            Field found = null;
            for (Field f : c.getDeclaredFields()) {
                if (f.getType() == int.class) {
                    if (found != null) { found = null; break; }
                    found = f;
                }
            }
            if (found != null) {
                found.setAccessible(true);
                return found;
            }
            c = c.getSuperclass();
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static List<Object> listFieldValue(Object owner) {
        Field f = singleListField(owner);
        if (f == null) return null;
        try {
            Object v = f.get(owner);
            return v instanceof List ? (List<Object>) v : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean setListField(Object owner, List<Object> value) {
        Field f = singleListField(owner);
        if (f == null) return false;
        try {
            f.set(owner, value);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static Integer intByName(Object owner, String name) {
        try {
            Field f = Refl.findField(owner.getClass(), name);
            if (f == null || f.getType() != int.class) return null;
            return Integer.valueOf(f.getInt(owner));
        } catch (Throwable t) {
            return null;
        }
    }

    private static int[] intFieldsInOrder(Object owner) {
        ArrayList<Integer> out = new ArrayList<Integer>();
        Class<?> c = owner.getClass();
        while (c != null && out.isEmpty()) {
            for (Field f : c.getDeclaredFields()) {
                if (f.getType() == int.class) {
                    try {
                        f.setAccessible(true);
                        out.add(Integer.valueOf(f.getInt(owner)));
                    } catch (Throwable ignored) {}
                }
            }
            c = c.getSuperclass();
        }
        int[] r = new int[out.size()];
        for (int i = 0; i < r.length; i++) r[i] = out.get(i).intValue();
        return r;
    }

    private static Method findMethod(Class<?> cls, String name, int params) {
        Class<?> c = cls;
        while (c != null) {
            for (Method m : c.getDeclaredMethods()) {
                if (m.getName().equals(name)
                        && m.getParameterTypes().length == params) {
                    m.setAccessible(true);
                    return m;
                }
            }
            c = c.getSuperclass();
        }
        return null;
    }

    private static Object callNoArg(Object target, String name) {
        Method m = findMethod(target.getClass(), name, 0);
        if (m == null) return null;
        try {
            return m.invoke(target);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Integer callIntArg(Object target, String name, Object arg) {
        Method m = findMethod(target.getClass(), name, 1);
        if (m == null) return null;
        try {
            Object r = m.invoke(target, arg);
            return r instanceof Number ? Integer.valueOf(((Number) r).intValue()) : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static void callOneArg(Object target, String name, Object arg) {
        Method m = findMethod(target.getClass(), name, 1);
        if (m == null) return;
        try {
            m.invoke(target, arg);
        } catch (Throwable t) {
            Kernel.log("[表情面板] " + name + " 调用失败: " + t);
        }
    }

    private static void notifyChanged(Object adapter) {
        Method m = findMethod(adapter.getClass(), "notifyDataSetChanged", 0);
        if (m == null) return;
        try {
            m.invoke(adapter);
        } catch (Throwable t) {
            Kernel.log("[表情面板] notifyDataSetChanged 失败: " + t);
        }
    }

    private static int dp(Context ctx, float f) {
        return (int) (f * ctx.getResources().getDisplayMetrics().density + 0.5f);
    }
}
