package com.tencent.qqlitepro.skin;

import android.content.Context;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;

import com.tencent.qqlitepro.util.Log;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * 聊天页「左滑回复」。
 *
 * ============================ 宿主 API 验证 ============================
 * 反编译宿主 M2.5 确认：
 *   moye.wearqq.ExtraMsgArg          (interface, toText())
 *   moye.wearqq.ReplyElementArg      implements ExtraMsgArg
 *     .method public constructor <init>(JLjava/lang/String;
 *              Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
 *   moye.wearqq.IMEOperation
 *     .method public final openIMEWithExtra(Lmoye/wearqq/ExtraMsgArg;)V
 *
 * 宿主自带「带引用打开输入框」，我们只需构造 ReplyElementArg 即可。
 *
 * ============================ 交互 ============================
 * 在消息 cell 上向左滑动超过 56dp，松手 → 打开回复输入框。
 * 竖向滚动优先（不误触），多选禁用。
 */
public final class SwipeReply {

    private static final String TAG = "左滑回复";
    private static final float THRESHOLD_DP = 56f;
    private static final float H_RATIO = 1.6f;

    private static final WeakHashMap<View, Object> RECORDS =
            new WeakHashMap<View, Object>();
    private static final Set<View> LISTENED =
            Collections.synchronizedSet(
                    Collections.newSetFromMap(new WeakHashMap<View, Boolean>()));

    private SwipeReply() {
    }

    private static volatile boolean sEnabledCache = true;
    private static volatile long sEnabledAt = 0L;

    public static boolean enabled() {
        long now = android.os.SystemClock.uptimeMillis();
        if (now - sEnabledAt < 5000L) {
            return sEnabledCache;
        }
        try {
            Context c = com.tencent.qqlitepro.cache.MsgCache.appContext();
            sEnabledCache = c == null
                    || com.tencent.qqlitepro.util.Config.swipeReplyEnabled(c);
        } catch (Throwable t) {
            sEnabledCache = true;
        }
        sEnabledAt = now;
        return sEnabledCache;
    }

    /** cell bind 时登记 cell→record 并确保 RV 已装监听 */
    public static void onBind(Object widget, Object record) {
        try {
            if (!enabled()) return;
            if (!(widget instanceof View) || record == null) return;
            View v = (View) widget;
            synchronized (RECORDS) { RECORDS.put(v, record); }
            View rv = findRecyclerView(v);
            if (rv != null) ensureListener(rv);
        } catch (Throwable t) {
            Log.w(TAG + ": onBind 异常 " + t);
        }
    }

    private static View findRecyclerView(View v) {
        View cur = v;
        for (int i = 0; i < 12 && cur != null; i++) {
            if (cur.getClass().getName()
                    .equals("androidx.recyclerview.widget.RecyclerView")) {
                return cur;
            }
            Object p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
        }
        return null;
    }

    private static void ensureListener(final View rv) {
        if (!LISTENED.add(rv)) return;
        try {
            Class<?> listenerCls = Class.forName(
                    "androidx.recyclerview.widget.RecyclerView$OnItemTouchListener",
                    false, rv.getClass().getClassLoader());
            Object listener = Proxy.newProxyInstance(
                    listenerCls.getClassLoader(),
                    new Class<?>[]{listenerCls}, new GestureHandler(rv));
            Method add = null;
            for (Method m : rv.getClass().getMethods()) {
                if ("addOnItemTouchListener".equals(m.getName())
                        && m.getParameterTypes().length == 1) {
                    add = m;
                    break;
                }
            }
            if (add != null) {
                add.setAccessible(true);
                add.invoke(rv, listener);
                Log.i(TAG + ": 已在 RecyclerView 上装手势监听");
            }
        } catch (Throwable t) {
            Log.w(TAG + ": 装监听失败 " + t);
        }
    }

    private static final class GestureHandler implements InvocationHandler {
        private final View rv;
        private final int slop;
        private final float threshold;
        private View cell;
        private Object record;
        private float downX;
        private float downY;
        private boolean swiping;
        private boolean blocked;

        GestureHandler(View rv) {
            this.rv = rv;
            ViewConfiguration vc = ViewConfiguration.get(rv.getContext());
            this.slop = vc.getScaledTouchSlop();
            this.threshold = THRESHOLD_DP
                    * rv.getContext().getResources().getDisplayMetrics().density;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            try {
                String name = method.getName();
                if ("onInterceptTouchEvent".equals(name) && args != null
                        && args.length == 2 && args[1] instanceof MotionEvent) {
                    return Boolean.valueOf(onTouch((MotionEvent) args[1]));
                }
                if ("onTouchEvent".equals(name) && args != null
                        && args.length == 2 && args[1] instanceof MotionEvent) {
                    onTouch((MotionEvent) args[1]);
                    return null;
                }
                if ("onRequestDisallowInterceptTouchEvent".equals(name)) {
                    return null;
                }
                Class<?> rt = method.getReturnType();
                if (rt == boolean.class) return Boolean.FALSE;
                if (rt == int.class) return Integer.valueOf(0);
            } catch (Throwable ignored) {
            }
            return null;
        }

        private boolean onTouch(MotionEvent e) {
            try {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN: {
                        downX = e.getX();
                        downY = e.getY();
                        swiping = false;
                        blocked = false;
                        cell = null;
                        record = null;
                        View child = findChildUnder(rv, e.getX(), e.getY());
                        if (child != null) {
                            cell = cellFor(child);
                            record = recordFor(child);
                        }
                        return false;
                    }
                    case MotionEvent.ACTION_MOVE: {
                        if (cell == null || record == null || blocked) {
                            return swiping;
                        }
                        float dx = e.getX() - downX;
                        float dy = e.getY() - downY;
                        if (!swiping) {
                            if (Math.abs(dy) > slop
                                    && Math.abs(dy) >= Math.abs(dx)) {
                                blocked = true;
                                return false;
                            }
                            if (dx < -slop * 2
                                    && Math.abs(dx) > Math.abs(dy) * H_RATIO) {
                                swiping = true;
                                try {
                                    ViewGroup parent = (ViewGroup) rv.getParent();
                                    if (parent != null) {
                                        parent.requestDisallowInterceptTouchEvent(true);
                                    }
                                } catch (Throwable ignored) {}
                            } else {
                                return false;
                            }
                        }
                        return true;
                    }
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL: {
                        boolean fire = false;
                        if (swiping) {
                            float dx = e.getX() - downX;
                            fire = dx <= -threshold;
                        }
                        swiping = false;
                        if (fire) {
                            final View host = cell;
                            final Object msg = record;
                            cell = null;
                            record = null;
                            rv.post(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        reply(host, msg);
                                    } catch (Throwable t) {
                                        Log.w(TAG + ": 触发回复失败 " + t);
                                    }
                                }
                            });
                        }
                        return false;
                    }
                    default:
                        return false;
                }
            } catch (Throwable t) {
                return false;
            }
        }

        private View findChildUnder(View root, float x, float y) {
            if (!(root instanceof ViewGroup)) return null;
            ViewGroup vg = (ViewGroup) root;
            for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                View c = vg.getChildAt(i);
                if (c == null) continue;
                float cx = x - c.getLeft() + vg.getScrollX();
                float cy = y - c.getTop() + vg.getScrollY();
                if (cx >= 0 && cy >= 0 && cx < c.getWidth() && cy < c.getHeight()) {
                    View deeper = findChildUnder(c, cx, cy);
                    return deeper != null ? deeper : c;
                }
            }
            return null;
        }

        private View cellFor(View child) {
            View cur = child;
            View last = child;
            for (int i = 0; i < 10 && cur != null && cur != rv; i++) {
                synchronized (RECORDS) {
                    if (RECORDS.containsKey(cur)) return cur;
                }
                last = cur;
                Object p = cur.getParent();
                cur = p instanceof View ? (View) p : null;
            }
            return last;
        }

        private Object recordFor(View child) {
            View cur = child;
            for (int i = 0; i < 10 && cur != null && cur != rv; i++) {
                Object r;
                synchronized (RECORDS) { r = RECORDS.get(cur); }
                if (r != null) return r;
                Object p = cur.getParent();
                cur = p instanceof View ? (View) p : null;
            }
            return null;
        }
    }

    /**
     * 打开「带引用」输入框（宿主原生 API）。
     */
    public static void reply(View host, Object msg) {
        try {
            if (host == null || msg == null) return;
            Context ctx = host.getContext();
            ClassLoader cl = host.getClass().getClassLoader();

            long msgId = longOf(msg, "msgId");
            String senderUid = strOf(msg, "senderUid");
            String senderName = strOf(msg, "sendNickName");
            if (senderName.isEmpty()) senderName = strOf(msg, "sendMemberName");
            if (senderName.isEmpty()) senderName = senderUid;
            String body = textOfRecord(msg);
            if (body.isEmpty()) body = "[消息]";
            if (msgId == 0) {
                toast(ctx, "无法获取消息 ID，不能回复");
                return;
            }

            Class<?> argCls = Class.forName(
                    "moye.wearqq.ReplyElementArg", false, cl);
            Object arg = argCls.getConstructor(long.class, String.class,
                            String.class, String.class, String.class)
                    .newInstance(Long.valueOf(msgId), senderUid, body,
                            senderName, "");

            Class<?> imeCls = Class.forName("moye.wearqq.IMEOperation", false, cl);
            Object inst;
            try {
                inst = imeCls.getField("INSTANCE").get(null);
            } catch (Throwable t) {
                inst = imeCls.getMethod("getInstance").invoke(null);
            }
            Method open = imeCls.getMethod("openIMEWithExtra",
                    Class.forName("moye.wearqq.ExtraMsgArg", false, cl));
            open.invoke(inst, arg);
            Log.i(TAG + ": 已打开回复输入框 msgId=" + msgId);
        } catch (Throwable t) {
            Log.w(TAG + ": reply 失败 " + t);
            try {
                toast(host.getContext(), "无法打开回复输入框");
            } catch (Throwable ignored) {}
        }
    }

    private static String textOfRecord(Object rec) {
        try {
            Object elems = fieldOf(rec, "elements");
            if (!(elems instanceof Iterable)) return "";
            for (Object el : (Iterable<?>) elems) {
                if (el == null) continue;
                Object te = fieldOf(el, "textElement");
                if (te != null) {
                    String c = strOf(te, "content");
                    if (!c.isEmpty()) return c;
                }
            }
        } catch (Throwable ignored) {}
        return "";
    }

    private static Object fieldOf(Object obj, String name) {
        try {
            return de.robv.android.xposed.XposedHelpers.getObjectField(obj, name);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String strOf(Object obj, String name) {
        Object v = fieldOf(obj, name);
        return v == null ? "" : String.valueOf(v).trim();
    }

    private static long longOf(Object obj, String name) {
        Object v = fieldOf(obj, name);
        if (v instanceof Number) return ((Number) v).longValue();
        if (v != null) {
            try { return Long.parseLong(String.valueOf(v).trim()); }
            catch (Throwable ignored) {}
        }
        return 0L;
    }

    private static void toast(Context c, String s) {
        try {
            android.widget.Toast.makeText(c, s,
                    android.widget.Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {}
    }
}
