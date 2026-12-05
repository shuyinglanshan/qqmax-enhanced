package com.tencent.qqlitepro.qqmax;

import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Video streaming playback — port of M2.6's VideoPlayKt
 * wiring (miuiX round).
 *
 * Both momoi.mod.qqpro.hook.VideoPlayKt and
 * momoi.mod.qqpro.hook.view.VideoPlayerFragment exist in this
 * host's own momoi layer (verified in the base dex class
 * list) — M2.6's host build calls VideoPlayKt.attachVideoClick
 * from its patched cell chain; this host's chain never calls
 * it, so the feature is present but unwired. The module wires
 * it from the same bind point M2.6 uses (BaseWatchItemCell.i):
 * for a WatchVideoMsgItem, the cover view is
 * WatchVideoGroupWidget's field "m" (a RoundBubbleImageView —
 * read from M2.6's BaseWatchItemCell smali), and the host's
 * own attachVideoClick(cover, item) wraps its click listener
 * exactly as in M2.6 (local file → host player; not downloaded
 * + stream enabled → the player fetches the play URL through
 * the kernel rich-media service and streams it).
 *
 * The module only attaches when the cover already carries a
 * click listener (the native one attachVideoClick wraps); any
 * miss leaves the native behaviour untouched. The stream
 * toggle is mirrored into momoi's own Settings
 * (getVideoStreamPlay) so the host player's fetch branch
 * follows it. Switch: video_stream (default on).
 */
public final class VideoStream {
    private VideoStream() {}

    public static final String KEY = "video_stream";

    public static boolean enabled() {
        try { return Cfg.getBool(KEY, true); }
        catch (Throwable t) { return true; }
    }

    /** Called from the BaseWatchItemCell.i bind hook. */
    public static void onBind(Object rootView, Object item) {
        if (!enabled() || !(rootView instanceof View) || item == null) {
            return;
        }
        try {
            if (!item.getClass().getName().equals(
                    "com.tencent.watch.aio_impl.ui.cell.video.WatchVideoMsgItem")) {
                return;
            }
            View widget = findByClass((View) rootView,
                    "com.tencent.watch.aio_impl.ui.cell.video.WatchVideoGroupWidget");
            if (widget == null) return;
            Object cover = Refl.getField(widget, "m");
            if (!(cover instanceof View)) return;
            if (readClickListener((View) cover) == null) return;
            syncMomoiPref();
            Class<?> kt = HostCl.c("momoi.mod.qqpro.hook.VideoPlayKt");
            Method m = null;
            for (Method mm : kt.getDeclaredMethods()) {
                if (mm.getName().equals("attachVideoClick")
                        && mm.getParameterTypes().length == 2) {
                    m = mm;
                    break;
                }
            }
            if (m == null) {
                Kernel.log("[视频流式] VideoPlayKt.attachVideoClick 未找到");
                return;
            }
            m.setAccessible(true);
            m.invoke(null, cover, item);
        } catch (Throwable t) {
            Kernel.log("[视频流式] attach 失败: " + t);
        }
    }

    /** Mirror our switch into momoi Settings.videoStreamPlay. */
    private static void syncMomoiPref() {
        try {
            Class<?> settings = HostCl.c("momoi.mod.qqpro.Settings");
            Object instance = settings.getField("INSTANCE").get(null);
            Object pref = settings.getMethod("getVideoStreamPlay")
                    .invoke(instance);
            if (pref == null) return;
            // BooleanPref: setValue(Object) or set(boolean) —
            // try the common shapes.
            boolean want = enabled();
            for (Method m : pref.getClass().getMethods()) {
                if (m.getName().equals("setValue")
                        && m.getParameterTypes().length == 1) {
                    m.invoke(pref, Boolean.valueOf(want));
                    return;
                }
            }
            for (Method m : pref.getClass().getMethods()) {
                if (m.getName().equals("set")
                        && m.getParameterTypes().length == 1
                        && m.getParameterTypes()[0] == boolean.class) {
                    m.invoke(pref, Boolean.valueOf(want));
                    return;
                }
            }
        } catch (Throwable t) {
            Kernel.log("[视频流式] 同步 momoi 开关失败: " + t);
        }
    }

    private static Object readClickListener(View v) {
        try {
            Method g = View.class.getDeclaredMethod("getListenerInfo");
            g.setAccessible(true);
            Object info = g.invoke(v);
            if (info == null) return null;
            Field f = info.getClass().getDeclaredField("mOnClickListener");
            f.setAccessible(true);
            return f.get(info);
        } catch (Throwable t) {
            return null;
        }
    }

    private static View findByClass(View v, String className) {
        if (v.getClass().getName().equals(className)) return v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                View r = findByClass(g.getChildAt(i), className);
                if (r != null) return r;
            }
        }
        return null;
    }
}
