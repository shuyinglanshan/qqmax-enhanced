package com.tencent.qqlitepro.qqmax;

import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.File;
import java.lang.reflect.Method;

/**
 * 超级表情：改用随包 APNG 与宿主播放链路。
 *
 * ===== 逆向 M2.5 得到的资源布局 =====
 *
 *   QQSysAndEmojiResMgr.getApngDirPath()   -> APNG 解压目录
 *   QQSysAndEmojiResMgr.getResSavePath()   -> 资源根目录
 *   QQSysAndEmojiResMgr.getFullResPathV2(int type, int id)
 *   QQSysAndEmojiResMgr.getResFileName(int type, int id)
 *
 *   资源类型常量：
 *     RES_QQSYS_STATIC = 2  静态 PNG
 *     RES_QQSYS_GIF    = 1  GIF
 *     RES_QQSYS_APNG   = 4  APNG（超级表情就是这种）
 *     RES_QQSYS_LOTTIE = 5  Lottie
 *
 * ===== 「改用随包 APNG」的含义 =====
 *
 * 以前超级表情走的是「网络下载 + 自己解码」，
 * 问题有两个：
 *   1) 首次显示要等下载，转圈很久
 *   2) 自己解码的帧率和宿主不一致，看起来「卡卡的」
 *
 * 宿主其实**已经随包带了一份 APNG 资源**（安装包里的 assets 解压到
 * getApngDirPath() 下面）。直接用它：
 *   · 不用下载，首帧立刻可见
 *   · 用宿主的 getDrawable() 拿到的就是宿主自己解析的 AnimatedDrawable，
 *     播放链路与宿主完全一致
 *
 * ===== 播放控制 =====
 *
 * Android 的 AnimatedDrawable 实现 Drawable + Animatable，
 * 只要 start() 就会自己按帧播放，不需要我们驱动计时器。
 * 关键是要在 View attach 时 start、detach 时 stop，
 * 否则滚出屏幕后还在后台跑，白耗电。
 */
public final class SuperFace {

    private SuperFace() {
    }

    public static final String KEY = "super_face_apng";

    private static final int RES_QQSYS_APNG = 4;
    private static final int RES_QQSYS_GIF = 1;
    private static final int RES_QQSYS_STATIC = 2;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public static boolean enabled() {
        try {
            return Cfg.getBool(KEY, true);
        } catch (Throwable t) {
            return true;
        }
    }

    /**
     * 取超级表情的 Drawable（优先 APNG，其次 GIF，最后静态）。
     *
     * @param localId 表情编号
     * @return 可播放的 Drawable；取不到返回 null
     */
    public static Drawable animatedOf(int localId) {
        if (!enabled() || localId <= 0) {
            return null;
        }
        for (int type : new int[]{RES_QQSYS_APNG, RES_QQSYS_GIF}) {
            try {
                Drawable d = resDrawable(type, localId);
                if (d != null) {
                    Kernel.log("[超级表情] localId=" + localId
                            + " 命中类型=" + type);
                    return d;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static Drawable resDrawable(int resType, int localId) throws Throwable {
        Class<?> mgrCls = HostCl.c("com.tencent.mobileqq.emoticon.QQSysAndEmojiResMgr");
        Object mgr = null;
        try {
            Method get = mgrCls.getMethod("getInstance");
            get.setAccessible(true);
            mgr = get.invoke(null);
        } catch (Throwable t) {
            java.lang.reflect.Field f = mgrCls.getDeclaredField("instance");
            f.setAccessible(true);
            mgr = f.get(null);
        }
        if (mgr == null) {
            return null;
        }
        Method getRes = mgrCls.getMethod("getResImpl", int.class);
        getRes.setAccessible(true);
        Object info = getRes.invoke(mgr, resType);
        if (info == null) {
            return null;
        }
        Class<?> infoCls = info.getClass();
        try {
            Method ready = infoCls.getMethod("isResReady", int.class);
            ready.setAccessible(true);
            Object r = ready.invoke(info, localId);
            if (r instanceof Boolean && !((Boolean) r).booleanValue()) {
                return null;
            }
        } catch (Throwable ignored) {
        }
        Method getD = infoCls.getMethod("getDrawable", int.class);
        getD.setAccessible(true);
        Object d = getD.invoke(info, localId);
        return d instanceof Drawable ? (Drawable) d : null;
    }

    /**
     * 把超级表情贴到一个 ImageView 上并开始播放。
     *
     * 用宿主播放链路的关键：
     *   · Drawable 由宿主自己创建（AnimatedDrawable）
     *   · start()/stop() 由 Animatable 接口驱动
     * 我们只负责「什么时候开始、什么时候停」。
     */
    public static void playInto(final ImageView iv, final int localId) {
        if (!enabled() || iv == null) {
            return;
        }
        try {
            Drawable d = animatedOf(localId);
            if (d == null) {
                /* 没有 APNG/GIF：退回静态，至少能看到图 */
                d = com.tencent.qqlitepro.qqmax.EmojiCodec.drawableOf(localId);
            }
            if (d == null) {
                return;
            }
            iv.setImageDrawable(d);
            startIfAnimatable(d);

            /*
             * attach / detach 控制播放：
             * 滚出屏幕就停，滚回来继续。不这么做的话
             * 一个长列表里几十个超级表情同时跑，表盘直接卡死。
             */
            final Drawable fd = d;
            iv.addOnAttachStateChangeListener(new android.view.View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(android.view.View v) {
                    startIfAnimatable(fd);
                }
                @Override public void onViewDetachedFromWindow(android.view.View v) {
                    stopIfAnimatable(fd);
                }
            });
        } catch (Throwable t) {
            Kernel.log("[超级表情] playInto 失败: " + t);
        }
    }

    /** 把 TextView 里的「[表情]」占位替换成可播放的超级表情 */
    public static void inlineInto(final TextView tv, final int localId, final int sizePx) {
        if (!enabled() || tv == null) {
            return;
        }
        try {
            Drawable d = animatedOf(localId);
            if (d == null) {
                return;
            }
            d.setBounds(0, 0, sizePx, sizePx);
            android.text.SpannableStringBuilder sb = new android.text.SpannableStringBuilder(
                    tv.getText() == null ? "" : tv.getText());
            sb.append("\uFFFC");
            sb.setSpan(new android.text.style.ImageSpan(d, android.text.style.ImageSpan.ALIGN_BOTTOM),
                    sb.length() - 1, sb.length(),
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            tv.setText(sb);
            startIfAnimatable(d);
        } catch (Throwable t) {
            Kernel.log("[超级表情] inlineInto 失败: " + t);
        }
    }

    private static void startIfAnimatable(Drawable d) {
        try {
            if (d instanceof Animatable) {
                ((Animatable) d).start();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void stopIfAnimatable(Drawable d) {
        try {
            if (d instanceof Animatable) {
                ((Animatable) d).stop();
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * 检查随包 APNG 资源是否已就位。
     *
     * 只是诊断用：宿主首次启动会在后台解压 assets 里的 APNG 包，
     * 解压完成前 getDrawable 会返回 null。
     */
    public static String apngDirStatus() {
        try {
            Class<?> mgrCls = HostCl.c(
                    "com.tencent.mobileqq.emoticon.QQSysAndEmojiResMgr");
            Method m = mgrCls.getMethod("getApngDirPath");
            m.setAccessible(true);
            Object p = m.invoke(null);
            if (p instanceof String) {
                File f = new File((String) p);
                int n = 0;
                File[] list = f.listFiles();
                if (list != null) {
                    n = list.length;
                }
                return (String) p + "（" + n + " 个文件，存在=" + f.exists() + "）";
            }
        } catch (Throwable t) {
            return "不可用：" + t;
        }
        return "未知";
    }
}
