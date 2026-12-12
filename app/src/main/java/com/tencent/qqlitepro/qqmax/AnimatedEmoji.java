package com.tencent.qqlitepro.qqmax;

import android.graphics.drawable.Drawable;

import java.util.List;

/**
 * 动画表情：会话摘要、空间、回复横幅按摘要元素渲染。
 *
 * ===== 需求 =====
 *
 * 动画表情（商城表情 / 超级表情）在「会话列表摘要、空间动态、回复横幅」
 * 这三处以前都只显示成文字占位（「[动画表情]」或直接空白），
 * 用户看不出对方发的是什么。需求是这三处都要按**摘要元素**渲染出图。
 *
 * ===== 逆向 M2.5 得到的元素结构 =====
 *
 *   MsgElement.marketFaceElement : MarketFaceElement
 *     ├─ faceName           表情名（如 "[动画表情]"）
 *     ├─ staticFacePath     静态图本地路径（PNG，一定有）
 *     ├─ dynamicFacePath    动态图本地路径（GIF/APNG，可能为空）
 *     ├─ imageWidth/Height  原始尺寸（用于算缩放）
 *     ├─ mediaType          0 静态 / 1 动态
 *     ├─ emojiId            表情 id
 *     └─ emojiPackageId     表情包 id
 *
 *   MsgElement.picElement : PicElement（大表情走这个）
 *     ├─ summary            摘要文本，动画表情时是 "[动画表情]"
 *     ├─ thumbPath          缩略图
 *     └─ isFlashPic         闪照标记
 *
 * ===== 渲染优先级 =====
 *
 *   1) dynamicFacePath 存在且可解码 → 用它（真正的动画）
 *   2) staticFacePath  → 静态帧（至少能看出是什么）
 *   3) PicElement.thumbPath → 大表情的缩略图
 *   4) 都没有 → 返回 null，调用方继续用文字占位
 *
 * 注意：这三处（摘要/空间/回复横幅）都只有很小的展示空间，
 * 所以取图时统一按**小尺寸**解码，不要按原图尺寸加载 ——
 * 一个 512x512 的表情塞进 16dp 的摘要行里，解码开销完全浪费。
 */
public final class AnimatedEmoji {

    private AnimatedEmoji() {
    }

    public static final String KEY = "animated_emoji_render";

    /** 摘要行里的表情尺寸上限（px） */
    private static final int SUMMARY_PX = 48;
    /** 空间 / 回复横幅里的尺寸上限（px） */
    private static final int BANNER_PX = 96;

    public static boolean enabled() {
        try {
            return Cfg.getBool(KEY, true);
        } catch (Throwable t) {
            return true;
        }
    }

    /** 展示位置：决定解码尺寸 */
    public enum Slot {
        /** 会话列表摘要 */
        SUMMARY,
        /** 空间动态 */
        QZONE,
        /** 回复横幅 */
        REPLY_BANNER
    }

    /**
     * 从一条消息的元素列表里提取「可渲染的动画表情」。
     *
     * @param elements MsgRecord.elements
     * @return 可直接 setImageDrawable 的 Drawable；没有则 null
     */
    public static Drawable drawableOf(List<?> elements, Slot slot) {
        if (!enabled() || elements == null || elements.isEmpty()) {
            return null;
        }
        int px = pxOf(slot);
        try {
            for (Object el : elements) {
                if (el == null) {
                    continue;
                }
                /* 1) 商城/动画表情 */
                Object mf = Refl.getField(el, "marketFaceElement");
                if (mf != null) {
                    Drawable d = fromMarketFace(mf, px);
                    if (d != null) {
                        Kernel.log("[动画表情] 命中 marketFace slot=" + slot);
                        return d;
                    }
                }
                /* 2) 大表情（PicElement 且 summary 是动画表情） */
                Object pic = Refl.getField(el, "picElement");
                if (pic != null) {
                    String summary = Refl.getString(pic, "summary");
                    if (summary != null && (summary.contains("动画表情")
                            || summary.contains("表情"))) {
                        Drawable d = fromPicElement(pic, px);
                        if (d != null) {
                            Kernel.log("[动画表情] 命中 picElement slot=" + slot);
                            return d;
                        }
                    }
                }
            }
        } catch (Throwable t) {
            Kernel.log("[动画表情] 提取失败: " + t);
        }
        return null;
    }

    /** 从 MarketFaceElement 取图 */
    private static Drawable fromMarketFace(Object mf, int px) {
        try {
            /* 优先动态 */
            String dyn = Refl.getString(mf, "dynamicFacePath");
            if (dyn != null && !dyn.isEmpty()) {
                Drawable d = decodeScaled(dyn, px);
                if (d != null) {
                    return d;
                }
            }
            /* 退回静态 */
            String stat = Refl.getString(mf, "staticFacePath");
            if (stat != null && !stat.isEmpty()) {
                return decodeScaled(stat, px);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** 从 PicElement 取图 */
    private static Drawable fromPicElement(Object pic, int px) {
        try {
            String thumb = Refl.getString(pic, "thumbPath");
            if (thumb != null && !thumb.isEmpty()) {
                Drawable d = decodeScaled(thumb, px);
                if (d != null) {
                    return d;
                }
            }
            String src = Refl.getString(pic, "sourcePath");
            if (src != null && !src.isEmpty()) {
                return decodeScaled(src, px);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /**
     * 按目标尺寸解码。
     *
     * 先读图片头拿原始宽高，算 inSampleSize 再真正解码 ——
     * 直接 BitmapFactory.decodeFile 会把整张大图读进内存，
     * 摘要行里只显示 48px，浪费几十倍内存。
     */
    private static Drawable decodeScaled(String path, int targetPx) {
        try {
            android.graphics.BitmapFactory.Options bounds =
                    new android.graphics.BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            android.graphics.BitmapFactory.decodeFile(path, bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return null;
            }
            int sample = 1;
            int longer = Math.max(bounds.outWidth, bounds.outHeight);
            while (longer / sample > targetPx * 2) {
                sample *= 2;
            }
            android.graphics.BitmapFactory.Options opt =
                    new android.graphics.BitmapFactory.Options();
            opt.inSampleSize = sample;
            android.graphics.Bitmap bmp = android.graphics.BitmapFactory.decodeFile(path, opt);
            if (bmp == null) {
                return null;
            }
            /* 等比缩到目标尺寸 */
            int w = bmp.getWidth();
            int h = bmp.getHeight();
            int longerNow = Math.max(w, h);
            if (longerNow > targetPx) {
                float scale = (float) targetPx / (float) longerNow;
                android.graphics.Bitmap scaled = android.graphics.Bitmap.createScaledBitmap(
                        bmp,
                        Math.max(1, Math.round(w * scale)),
                        Math.max(1, Math.round(h * scale)),
                        true);
                if (scaled != bmp) {
                    bmp.recycle();
                }
                bmp = scaled;
            }
            android.content.res.Resources res = null;
            try {
                android.content.Context ctx = com.tencent.qqlitepro.util.Ctx.get();
                if (ctx != null) {
                    res = ctx.getResources();
                }
            } catch (Throwable ignored) {
            }
            if (res != null) {
                return new android.graphics.drawable.BitmapDrawable(res, bmp);
            }
            /* 拿不到 Resources 时用密度无关的包装，避免 NPE */
            android.graphics.drawable.BitmapDrawable bd =
                    new android.graphics.drawable.BitmapDrawable(bmp);
            bd.setTargetDensity(android.util.DisplayMetrics.DENSITY_DEFAULT);
            return bd;
        } catch (Throwable t) {
            return null;
        }
    }

    private static int pxOf(Slot slot) {
        if (slot == Slot.SUMMARY) {
            return SUMMARY_PX;
        }
        return BANNER_PX;
    }

    /**
     * 摘要文本兜底：把「[动画表情]」这类占位换成更有信息量的文字。
     *
     * 摘要行有图时调用方会直接放 ImageView，不会用到这个方法；
     * 只有在**取不到图**（资源没下载）时才用文字兜底，
     * 此时至少告诉用户「这是个表情」而不是空白。
     */
    public static String summaryText(List<?> elements, String original) {
        if (!enabled() || elements == null) {
            return original;
        }
        try {
            for (Object el : elements) {
                Object mf = Refl.getField(el, "marketFaceElement");
                if (mf != null) {
                    String name = Refl.getString(mf, "faceName");
                    if (name != null && !name.trim().isEmpty()) {
                        return name.trim();
                    }
                    return "[动画表情]";
                }
            }
        } catch (Throwable ignored) {
        }
        return original;
    }
}
