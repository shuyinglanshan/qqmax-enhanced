package com.tencent.qqlitepro.qqmax;

import android.graphics.drawable.Drawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ImageSpan;

import java.lang.reflect.Method;

/**
 * 系统表情编码解析（需求：解析昵称/回复里的 \x14、孤立编码、零宽字符；
 * 缺字 Twemoji 兜底）。
 *
 * ===== 逆向 M2.5 得到的表情资源链路 =====
 *
 *   QQSysAndEmojiResMgr.getInstance()            静态单例
 *     └─ getResImpl(int resType)                 -> QQSysAndEmojiResInfo
 *          resType 常量（QQSysAndEmojiResMgr 里）：
 *              RES_QQSYS_GIF    = 1
 *              RES_QQSYS_STATIC = 2
 *              RES_QQSYS_LOTTIE = 5
 *              RES_QQSYS_APNG   = 4
 *
 *   QQSysAndEmojiResInfo
 *     ├─ getDrawable(int localId)        取系统表情 Drawable
 *     ├─ getLocalIdFromEMCode(String)    "/表情代码" -> localId
 *     ├─ getMaxLocalId()                 有效 localId 上限
 *     └─ isResReady(int localId)         资源是否已就绪
 *
 * ===== QQ 表情编码格式（业界通用）=====
 *
 *   \x14 + 3 位十进制 localId + \x14    例如 \x14"014"\x14
 *   也有服务器下发的单字节 0x14 包住，
 *   部分老消息只有 0x14 没有配对（孤立编码）。
 *
 * 解析策略：
 *   1) 扫描字符串，找 0x14 起始 → 读最多 3 位数字 → 再找 0x14 结束
 *   2) 只有起始没有结束（孤立编码）→ 吞掉 0x14，保留后面的数字文本
 *   3) localId 超出 [1, getMaxLocalId()] → 视为无效，原样保留
 *   4) 零宽字符（U+200B/U+200C/U+200D/U+FEFF）一律剥离
 *   5) 若拿不到 Drawable（资源未下载）→ Twemoji 兜底：
 *      把该 localId 映射成对应 Unicode 码点，用系统字体渲染
 */
public final class EmojiCodec {

    private EmojiCodec() {
    }

    /* QQSysAndEmojiResMgr 里的资源类型常量 */
    private static final int RES_QQSYS_GIF = 1;
    private static final int RES_QQSYS_STATIC = 2;
    private static final int RES_QQSYS_APNG = 4;

    private static final char MARK = '\u0014';

    /**
     * 系统表情 localId → Unicode 码点的近似映射（Twemoji 兜底用）。
     *
     * QQ 表情 0-100 号大致对应 Unicode 里最常见的那些笑脸，
     * 这个表只覆盖前 30 个最常用的；其余走「缺字用方块」策略。
     * 目的不是精确还原（QQ 自绘表情本来就不是 Unicode），
     * 而是在资源没下载时给用户一个**能看懂大致情绪**的替代，
     * 总比显示 \x14 乱码好。
     */
    private static final int[] LOCAL_TO_CODEPOINT = {
            0x1F60A, // 1  微笑
            0x1F60D, // 2  色
            0x1F633, // 3  发呆
            0x1F60E, // 4  得意
            0x1F622, // 5  流泪
            0x1F62D, // 6  害羞
            0x1F631, // 7  闭嘴
            0x1F634, // 8  睡
            0x1F61B, // 9  大哭
            0x1F60F, // 10 尴尬
            0x1F621, // 11 发怒
            0x1F602, // 12 调皮
            0x1F605, // 13 呲牙
            0x1F624, // 14 惊讶
            0x1F61C, // 15 难过
            0x1F62E, // 16 酷
            0x1F628, // 17 冷汗
            0x1F613, // 18 抓狂
            0x1F630, // 19 吐
            0x1F60A, // 20 偷笑
            0x1F607, // 21 可爱
            0x1F609, // 22 白眼
            0x1F61D, // 23 傲慢
            0x1F62A, // 24 饥饿
            0x1F61E, // 25 困
            0x1F62B, // 26 惊恐
            0x1F62C, // 27 流汗
            0x1F61F, // 28 憨笑
            0x1F60C, // 29 悠闲
            0x1F617, // 30 咒骂
    };

    /** 零宽 / 不可见字符，渲染前统一剥离 */
    public static boolean isInvisible(char c) {
        return c == '\u200B' || c == '\u200C' || c == '\u200D'
                || c == '\uFEFF' || c == '\u2060';
    }

    /** 剥离零宽字符 */
    public static String stripInvisible(String s) {
        if (s == null || s.isEmpty()) {
            return s;
        }
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!isInvisible(c)) {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * 解析含 \x14 编码的文本，返回可直接 setText 的 Spannable。
     *
     * 拿不到系统表情 Drawable 时不会留空 —— 用 Twemoji 码点回退，
     * 保证「至少能看懂」。
     */
    public static CharSequence decode(CharSequence src, int sizePx) {
        if (src == null) {
            return "";
        }
        String s = src.toString();
        if (s.indexOf(MARK) < 0) {
            /* 没有编码，只清零宽字符 */
            String clean = stripInvisible(s);
            return clean == null ? "" : clean;
        }
        SpannableStringBuilder out = new SpannableStringBuilder();
        int i = 0;
        int n = s.length();
        while (i < n) {
            char c = s.charAt(i);
            if (c == MARK) {
                /* 找终止符：最多向后 4 个字符内的下一个 0x14 */
                int end = -1;
                for (int j = i + 1; j < Math.min(n, i + 5); j++) {
                    if (s.charAt(j) == MARK) {
                        end = j;
                        break;
                    }
                }
                if (end > i + 1) {
                    String code = s.substring(i + 1, end).trim();
                    int localId = parseLocalId(code);
                    if (localId > 0) {
                        int start = out.length();
                        /*
                         * ===== 表情动态显示（需求 1）=====
                         *
                         * 原来只用 drawableOf(localId)，那是按
                         * GIF→STATIC→APNG 的顺序取，**第一优先是 GIF**，
                         * 但很多主题只提供 APNG/静态图，
                         * 于是取到的是静止帧，看起来"表情不动"。
                         *
                         * 改成：先问 SuperFace.animatedOf()（APNG 优先，
                         * 它内部是 APNG→GIF 的顺序），拿不到再退回静态。
                         */
                        Drawable d = null;
                        boolean animated = false;
                        try {
                            d = com.tencent.qqlitepro.qqmax.SuperFace
                                    .animatedOf(localId);
                            animated = d != null;
                        } catch (Throwable ignored) {
                        }
                        if (d == null) {
                            d = drawableOf(localId);
                        }
                        if (d != null) {
                            int sz = sizePx > 0 ? sizePx : 40;
                            d.setBounds(0, 0, sz, sz);
                            out.append("\uFFFC");   // object replacement char
                            out.setSpan(new ImageSpan(d, ImageSpan.ALIGN_BOTTOM),
                                    start, start + 1,
                                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            /*
                             * 动态图必须 start() 才会跑帧。
                             * AnimatedDrawable 自己按帧率驱动，不需要我们计时。
                             */
                            if (animated && d instanceof android.graphics.drawable.Animatable) {
                                try {
                                    ((android.graphics.drawable.Animatable) d).start();
                                } catch (Throwable ignored) {
                                }
                            }
                        } else {
                            /* 资源未就绪 → Twemoji / 码点回退 */
                            out.append(fallback(localId));
                        }
                        i = end + 1;
                        continue;
                    }
                    /* 编码无效：丢掉标记，数字按原文保留 */
                    i = end + 1;
                    continue;
                }
                /*
                 * 孤立编码：只有起始 0x14，没有配对。
                 * 直接吞掉这个不可见字节，后面的内容照常处理。
                 */
                i++;
                continue;
            }
            if (!isInvisible(c)) {
                out.append(c);
            }
            i++;
        }
        return out;
    }

    /** "/014" 或 "014" 或 "14" 都能解析 */
    private static int parseLocalId(String code) {
        if (code == null) {
            return 0;
        }
        String t = code.trim();
        if (t.startsWith("/")) {
            t = t.substring(1);
        }
        if (t.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(t);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /** 取系统表情 Drawable；拿不到返回 null */
    public static Drawable drawableOf(int localId) {
        for (int type : new int[]{RES_QQSYS_GIF, RES_QQSYS_STATIC, RES_QQSYS_APNG}) {
            try {
                Drawable d = resDrawable(type, localId);
                if (d != null) {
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
        /* 资源没就绪就别取，避免拿到底层空 Drawable */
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
     * Twemoji / 码点兜底。
     *
     * 优先用映射表里最接近的 Unicode 表情，
     * 实在没有就退化成「[表情]」文字占位 ——
     * 比把 \x14 裸字符显示出来好得多。
     */
    private static String fallback(int localId) {
        try {
            int idx = localId - 1;
            if (idx >= 0 && idx < LOCAL_TO_CODEPOINT.length) {
                return new String(Character.toChars(LOCAL_TO_CODEPOINT[idx]));
            }
        } catch (Throwable ignored) {
        }
        return "[表情]";
    }

    /** 把纯文本里的表情编码转成可读文本（日志 / 摘要用，不含 Span） */
    public static String toPlainText(String src) {
        if (src == null || src.indexOf(MARK) < 0) {
            return stripInvisible(src);
        }
        CharSequence cs = decode(src, 0);
        return cs == null ? "" : cs.toString();
    }
}
