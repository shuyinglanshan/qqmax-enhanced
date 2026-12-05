package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Swipe-left-to-reply — port of M2.6's
 * momoi.mod.qqpro.hook.enhance.MessageGestures + the reply half
 * of MessageFeatures (miuiX round).
 *
 * Binding is the module's existing cell-bind surface (the same
 * two hooks ReactionChips uses): each bound cell view is mapped
 * to its MsgRecord in a WeakHashMap, and the enclosing
 * RecyclerView gets ONE item-touch listener (M2.6 installs its
 * Listener exactly the same way).
 *
 * Gesture state machine (M2.6's numbers, not re-tuned): a left
 * swipe engages only when |dx| passes touchSlop * 2 while
 * horizontally dominant (|dx| > |dy| * 1.6); vertical dominance
 * blocks the gesture so scrolling wins; multi-select mode
 * blocks it too. While swiping, the cell follows the finger
 * with translationX clamped to [-56dp * 1.4, 0]; on release at
 * or beyond -56dp the reply fires, and the cell animates back.
 *
 * Reply (M2.6 MessageFeatures.reply, reflective): the record
 * must belong to the current conversation (CurrentContactKt),
 * the quoted text is MsgCapabilities(msg, item).getCopyText()
 * over the matching CurrentMsgList item ("[消息]" fallback),
 * the sender name is SummaryMessages.senderName(item), and the
 * composer opens through moye's IMEOperation.openIMEWithExtra(
 * new ReplyElementArg(msgId, senderUid, text, name, "")).
 * Switch: swipe_reply (default on).
 */
public final class SwipeReply {
    private SwipeReply() {}

    public static final String KEY = "swipe_reply";

    public static boolean enabled() {
        try { return Cfg.getBool(KEY, true); }
        catch (Throwable t) { return true; }
    }

    private static final WeakHashMap<View, Object> RECORDS =
            new WeakHashMap<View, Object>();
    private static final Set<View> LISTENED = Collections.synchronizedSet(
            Collections.newSetFromMap(new WeakHashMap<View, Boolean>()));

    /** Called from EntryHooks' two cell-bind hooks, alongside
     *  ReactionChips.onBind. */
    public static void onBind(Object widget, Object record) {
        try {
            if (!enabled()) return;
            if (!(widget instanceof View) || record == null) return;
            View v = (View) widget;
            synchronized (RECORDS) { RECORDS.put(v, record); }
            View rv = findRecyclerView(v);
            if (rv != null) ensureListener(rv);
        } catch (Throwable t) {
            Kernel.log("[左滑回复] onBind 异常: " + t);
        }
    }

    private static View findRecyclerView(View v) {
        View cur = v;
        for (int i = 0; i < 12 && cur != null; i++) {
            if (cur.getClass().getName()
                    .equals("androidx.recyclerview.widget.RecyclerView")) {
                return cur;
            }
            Object parent = cur.getParent();
            cur = parent instanceof View ? (View) parent : null;
        }
        return null;
    }

    private static void ensureListener(final View rv) {
        if (!LISTENED.add(rv)) return;
        try {
            Class<?> listenerCls = Class.forName(
                    "androidx.recyclerview.widget.RecyclerView$OnItemTouchListener",
                    false, HostCl.get());
            Object listener = Proxy.newProxyInstance(
                    listenerCls.getClassLoader(),
                    new Class<?>[]{listenerCls}, new GestureHandler(rv));
            Method add = Kernel.findMethod(rv.getClass(),
                    "addOnItemTouchListener", 1);
            if (add != null) Kernel.call(add, rv, listener);
        } catch (Throwable t) {
            Kernel.log("[左滑回复] 装监听失败: " + t);
        }
    }

    private static Object recordFor(View rv, View child) {
        View cur = child;
        for (int i = 0; i < 8 && cur != null && cur != rv; i++) {
            Object r;
            synchronized (RECORDS) { r = RECORDS.get(cur); }
            if (r != null) return r;
            Object parent = cur.getParent();
            cur = parent instanceof View ? (View) parent : null;
        }
        return null;
    }

    private static View cellFor(View rv, View child) {
        View cur = child;
        View found = child;
        for (int i = 0; i < 8 && cur != null && cur != rv; i++) {
            synchronized (RECORDS) {
                if (RECORDS.containsKey(cur)) return cur;
            }
            found = cur;
            Object parent = cur.getParent();
            cur = parent instanceof View ? (View) parent : null;
        }
        return found;
    }

    private static boolean multiSelectActive() {
        String[] candidates = {
                "momoi.mod.qqpro.hook.action.ChatMultiSelect",
                "momoi.mod.qqpro.hook.menu.ChatMultiSelect",
                "momoi.mod.qqpro.hook.enhance.ChatMultiSelect"};
        for (String name : candidates) {
            try {
                Class<?> cls = Class.forName(name, false, HostCl.get());
                try {
                    Method m = cls.getMethod("getActive");
                    Object v = m.invoke(null);
                    if (v instanceof Boolean) return (Boolean) v;
                } catch (Throwable ignored) {}
                try {
                    Object inst = cls.getField("INSTANCE").get(null);
                    Method m = inst.getClass().getMethod("getActive");
                    Object v = m.invoke(inst);
                    if (v instanceof Boolean) return (Boolean) v;
                } catch (Throwable ignored) {}
            } catch (Throwable ignored) {}
        }
        return false;
    }

    private static final class GestureHandler implements InvocationHandler {
        private final View rv;
        private View cell;
        private Object record;
        private float downX;
        private float downY;
        private boolean swiping;
        private boolean blocked;
        private int slop;
        private float threshold;

        GestureHandler(View rv) {
            this.rv = rv;
            ViewConfiguration vc = ViewConfiguration.get(rv.getContext());
            slop = vc.getScaledTouchSlop();
            threshold = 56f * rv.getContext().getResources()
                    .getDisplayMetrics().density;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("onInterceptTouchEvent".equals(name) && args != null
                    && args.length == 2 && args[1] instanceof MotionEvent) {
                return Boolean.valueOf(onTouch((MotionEvent) args[1], true));
            }
            if ("onTouchEvent".equals(name) && args != null
                    && args.length == 2 && args[1] instanceof MotionEvent) {
                onTouch((MotionEvent) args[1], false);
                return null;
            }
            if ("onRequestDisallowInterceptTouchEvent".equals(name)) {
                return null;
            }
            Class<?> rt = method.getReturnType();
            if (rt == boolean.class) return Boolean.FALSE;
            if (rt == int.class) return Integer.valueOf(0);
            return null;
        }

        private boolean onTouch(MotionEvent e, boolean interceptPhase) {
            try {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN: {
                        downX = e.getX();
                        downY = e.getY();
                        swiping = false;
                        blocked = multiSelectActive();
                        cell = null;
                        record = null;
                        View child = findChildUnder(e.getX(), e.getY());
                        if (child != null) {
                            cell = cellFor(rv, child);
                            record = recordFor(rv, child);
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
                                blocked = true; // vertical scroll wins
                                return false;
                            }
                            if (dx < -slop * 2
                                    && Math.abs(dx) > Math.abs(dy) * 1.6f) {
                                swiping = true;
                                rv.getParent()
                                        .requestDisallowInterceptTouchEvent(true);
                            } else {
                                return false;
                            }
                        }
                        float tx = dx;
                        float min = -threshold * 1.4f;
                        if (tx < min) tx = min;
                        if (tx > 0) tx = 0;
                        cell.setTranslationX(tx);
                        return true;
                    }
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL: {
                        boolean fire = swiping && cell != null
                                && cell.getTranslationX() <= -threshold;
                        View c = cell;
                        Object r = record;
                        reset();
                        if (fire && c != null && r != null) {
                            reply(c, r);
                        }
                        return fire;
                    }
                    default:
                        return swiping;
                }
            } catch (Throwable t) {
                reset();
                return false;
            }
        }

        private void reset() {
            if (cell != null) {
                final View c = cell;
                c.animate().translationX(0f).setDuration(120).start();
            }
            cell = null;
            record = null;
            swiping = false;
            blocked = false;
            try {
                if (rv.getParent() != null) {
                    rv.getParent().requestDisallowInterceptTouchEvent(false);
                }
            } catch (Throwable ignored) {}
        }

        private View findChildUnder(float x, float y) {
            try {
                Method m = Kernel.findMethod(rv.getClass(),
                        "findChildViewUnder", 2);
                if (m == null) return null;
                Object v = Kernel.call(m, rv, Float.valueOf(x),
                        Float.valueOf(y));
                return v instanceof View ? (View) v : null;
            } catch (Throwable t) {
                return null;
            }
        }
    }

    // ------------------------------------------------ reply

    /** M2.6 MessageFeatures.reply, reflective edition. */
    public static void reply(final View host, final Object msg) {
        try {
            Context ctx = host.getContext();
            long msgId = Refl.getLong(msg, "msgId", 0);
            int chatType = Refl.getInt(msg, "chatType", 0);
            String peerUid = Refl.getString(msg, "peerUid");
            // Current conversation check.
            Object contact = null;
            try {
                Class<?> kt = Class.forName(
                        "momoi.mod.qqpro.hook.action.CurrentContactKt",
                        false, HostCl.get());
                contact = kt.getMethod("getCurrentContact").invoke(null);
            } catch (Throwable ignored) {}
            if (msgId == 0 || contact == null
                    || Refl.getInt(contact, "chatType", -1) != chatType
                    || peerUid == null
                    || !peerUid.equals(Refl.getString(contact, "peerUid"))) {
                Kernel.toast(ctx, "此消息不在当前会话，无法回复");
                return;
            }
            // Find the WatchAIOMsgItem for this record.
            Object item = null;
            try {
                Class<?> cml = Class.forName(
                        "momoi.mod.qqpro.hook.action.CurrentMsgList",
                        false, HostCl.get());
                Object inst = cml.getField("INSTANCE").get(null);
                Method getList = inst.getClass().getMethod("getMsgList");
                Object flow = getList.invoke(inst);
                Method getValue = flow.getClass().getMethod("getValue");
                Object list = getValue.invoke(flow);
                if (list instanceof Iterable) {
                    for (Object it : (Iterable<?>) list) {
                        Object d = Refl.getField(it, "d");
                        if (d != null
                                && Refl.getLong(d, "msgId", 0) == msgId) {
                            item = it;
                            break;
                        }
                    }
                }
            } catch (Throwable t) {
                Kernel.log("[左滑回复] CurrentMsgList 查找失败: " + t);
            }
            String copyText = null;
            if (item != null) {
                try {
                    Class<?> caps = Class.forName(
                            "momoi.mod.qqpro.hook.menu.MsgCapabilities",
                            false, HostCl.get());
                    Object cap = caps.getConstructor(
                            msg.getClass(), item.getClass())
                            .newInstance(msg, item);
                    Method gct = cap.getClass().getMethod("getCopyText");
                    Object v = gct.invoke(cap);
                    if (v != null) copyText = String.valueOf(v);
                } catch (Throwable t) {
                    Kernel.log("[左滑回复] getCopyText 失败: " + t);
                }
            }
            if (copyText == null) copyText = "[消息]";
            String senderName = null;
            if (item != null) {
                try {
                    Class<?> sm = Class.forName(
                            "momoi.mod.qqpro.hook.summarize.SummaryMessages",
                            false, HostCl.get());
                    Object inst = sm.getField("INSTANCE").get(null);
                    Method sn = inst.getClass().getMethod(
                            "senderName", item.getClass());
                    Object v = sn.invoke(inst, item);
                    if (v != null) senderName = String.valueOf(v);
                } catch (Throwable ignored) {}
            }
            if (senderName == null) {
                senderName = Refl.getString(msg, "senderUid");
            }
            if (senderName == null) senderName = "";
            String senderUid = Refl.getString(msg, "senderUid");
            if (senderUid == null) senderUid = "";
            Class<?> argCls = Class.forName(
                    "moye.wearqq.ReplyElementArg", false, HostCl.get());
            Object arg = argCls.getConstructor(long.class, String.class,
                    String.class, String.class, String.class)
                    .newInstance(Long.valueOf(msgId), senderUid, copyText,
                            senderName, "");
            Class<?> ime = Class.forName(
                    "moye.wearqq.IMEOperation", false, HostCl.get());
            Object inst = ime.getField("INSTANCE").get(null);
            Method open = inst.getClass().getMethod(
                    "openIMEWithExtra", argCls);
            open.invoke(inst, arg);
        } catch (Throwable t) {
            Kernel.log("[左滑回复] reply 失败: " + t);
            try {
                Kernel.toast(host.getContext(), "无法打开回复输入");
            } catch (Throwable ignored) {}
        }
    }
}
