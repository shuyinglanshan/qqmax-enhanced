package com.tencent.qqlitepro.bubble;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.NinePatch;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.NinePatchDrawable;

import com.tencent.qqlitepro.util.Log;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;

/**
 * 消息气泡主题管理器。
 *
 * ============================ 设计要点 ============================
 *
 * 素材来自腾讯 QQ 的气泡主题库（手机版），单个主题的 static 目录里是：
 *   aio_user_bg_nor.9.png     文字气泡（128x112，带 npTc 九宫格数据）
 *   aio_user_pic_nor.9.png    图片消息气泡
 *   chat_bubble_thumbnail.png 缩略图
 *
 * 这些 .9.png 的 npTc chunk（偏移 36、长度 722）是**完整可用**的，
 * Android 的 NinePatchDrawable 能直接消费，不用手工重建切分。
 *
 * 存储布局（应用私有目录，免权限）：
 *   files/bubble_themes/
 *     installed/<themeId>/         解压后的主题
 *       pack.json                  元信息（名称、文字色）
 *       aio_user_bg_nor.9.png
 *       preview.png
 *     index.json                   已安装列表
 *
 * 之所以不用 /sdcard：Android 10+ 分区存储下不可写，
 * 而且主题是我们自己管理的资源，放私有目录最稳。
 */
public final class BubbleTheme {

    private static final String TAG = "气泡主题";

    /** 主题根目录名 */
    private static final String DIR_ROOT = "bubble_themes";
    private static final String DIR_INSTALLED = "installed";
    private static final String FILE_INDEX = "index.json";

    /** 主题内必需的文件名（与腾讯素材一致，方便直接丢 zip 进来） */
    public static final String F_BG = "aio_user_bg_nor.9.png";
    public static final String F_PIC = "aio_user_pic_nor.9.png";
    public static final String F_THUMB = "chat_bubble_thumbnail.png";
    public static final String F_PREVIEW = "preview.png";
    public static final String F_PACK = "pack.json";

    /** 已解析好的主题 */
    public static final class Info {
        public String id;
        public String name;
        /** 文字颜色（ARGB） */
        public int textColor = 0xFF000000;
        /** 链接颜色 */
        public int linkColor = 0xFF0079FF;
        public File dir;
        public boolean hasPic;
        public boolean hasPreview;

        /** 主背景图是否存在（决定这个主题是否可用） */
        public boolean hasBg(Context ctx) {
            return dir != null && new File(dir, F_BG).isFile();
        }

        @Override
        public String toString() {
            return name == null ? id : name;
        }
    }

    /** 当前生效的主题（null = 用宿主默认） */
    private static volatile Info sCurrent = null;
    /** 当前主题的气泡 Drawable 缓存（obj 侧 / self 侧） */
    private static volatile Drawable sGuestDrawable = null;
    private static volatile Drawable sSelfDrawable = null;
    /** 图片/媒体消息气泡（主题包提供 aio_user_pic_nor.9.png 时才有） */
    private static volatile Drawable sGuestPicDrawable = null;
    private static volatile Drawable sSelfPicDrawable = null;
    private static volatile String sLoadedId = "";

    private BubbleTheme() {
    }

    /* ==================== 目录 ==================== */

    public static File rootDir(Context ctx) {
        File f = new File(ctx.getFilesDir(), DIR_ROOT);
        if (!f.exists()) {
            //noinspection ResultOfMethodCallIgnored
            f.mkdirs();
        }
        return f;
    }

    public static File installedDir(Context ctx) {
        File f = new File(rootDir(ctx), DIR_INSTALLED);
        if (!f.exists()) {
            //noinspection ResultOfMethodCallIgnored
            f.mkdirs();
        }
        return f;
    }

    public static File themeDir(Context ctx, String id) {
        return new File(installedDir(ctx), safeName(id));
    }

    /** 把主题 ID 里的非法字符替换掉，避免路径穿越 */
    private static String safeName(String s) {
        if (s == null || s.isEmpty()) {
            return "unnamed";
        }
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '_' || c == '-' || c == '.') {
                sb.append(c);
            } else {
                sb.append('_');
            }
        }
        return sb.toString();
    }

    /* ==================== 安装 / 卸载 ==================== */

    /**
     * 安装主题（从解包目录复制）。
     *
     * @param srcDir 源目录（如 /sdcard/QQ气泡素材/.../0000001_泡泡鱼）
     * @return null = 成功；否则为错误说明
     */
    public static String install(Context ctx, String themeId, File srcDir) {
        if (srcDir == null || !srcDir.isDirectory()) {
            return "源目录不存在";
        }
        /*
         * 兼容两种目录布局：
         *   ① <src>/aio_user_bg_nor.9.png               （根目录）
         *   ② <src>/static/aio_user_bg_nor.9.png        （腾讯原始素材的 static/）
         * 先定位实际的主背景图所在目录，再按该目录取文件。
         */
        File srcDir2 = srcDir;
        File srcBg = new File(srcDir2, F_BG);
        if (!srcBg.isFile()) {
            srcBg = new File(srcDir2, F_BG + ".png");
        }
        if (!srcBg.isFile()) {
            File st = new File(srcDir2, "static");
            if (st.isDirectory()) {
                srcDir2 = st;
                srcBg = new File(srcDir2, F_BG);
                if (!srcBg.isFile()) {
                    srcBg = new File(srcDir2, F_BG + ".png");
                }
            }
        }
        if (!srcBg.isFile()) {
            return "源目录缺少 " + F_BG;
        }
        File dir = themeDir(ctx, themeId);
        try {
            deleteRecursive(dir);
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
            /* 只拷贝需要的文件（跳过几百帧动画目录） */
            for (String name : new String[]{
                    F_BG, F_BG + ".png", F_PIC, F_PIC + ".png",
                    F_THUMB, F_THUMB + ".png", F_PREVIEW,
                    F_PACK, "config.json"}) {
                File s = new File(srcDir2, name);
                if (s.isFile() && s.length() > 0) {
                    File d = new File(dir, name);
                    java.io.FileInputStream fis = new java.io.FileInputStream(s);
                    java.io.FileOutputStream fos = new java.io.FileOutputStream(d);
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = fis.read(buf)) > 0) {
                        fos.write(buf, 0, n);
                    }
                    closeQuiet(fis);
                    closeQuiet(fos);
                }
            }
            if (!new File(dir, F_BG).isFile()) {
                deleteRecursive(dir);
                return "复制失败";
            }
            Log.i(TAG + ": 已从目录安装 " + themeId + " -> " + dir.getAbsolutePath());
            return null;
        } catch (Throwable t) {
            deleteRecursive(dir);
            Log.w(TAG + ": 目录安装失败 " + t);
            return String.valueOf(t);
        }
    }

    /**
     * 判断压缩包里是否像一个气泡主题（至少要有主背景图）。
     * 支持两种目录结构：
     *   ① zip 根目录直接放 aio_user_bg_nor.9.png
     *   ② 放在 static/ 子目录（腾讯原始素材那样）
     */
    public static boolean looksLikeTheme(File zip) {
        ZipFile zf = null;
        try {
            zf = new ZipFile(zip);
            java.util.Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                String n = e.getName();
                if (n == null) continue;
                String base = n.substring(n.lastIndexOf('/') + 1);
                if (F_BG.equals(base)) {
                    return true;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG + ": 检查压缩包失败 " + t);
        } finally {
            closeQuiet(zf);
        }
        return false;
    }

    /**
     * 把 zip 内的文件名归一化到标准名。
     *
     * @return 标准文件名；无法识别返回 null（跳过该文件）
     */
    private static String normalizeZipName(String base) {
        if (base == null || base.isEmpty()) {
            return null;
        }
        /* 去掉所有 ".png" 后缀，得到核心名 */
        String core = base.toLowerCase(java.util.Locale.US);
        while (core.endsWith(".png")) {
            core = core.substring(0, core.length() - 4);
        }
        while (core.endsWith(".9")) {
            core = core.substring(0, core.length() - 2);
        }
        core = core.trim();
        /* 主背景 */
        if (core.contains("aio_user_bg") || core.contains("aio_self_bg")
                || core.equals("bg") || core.equals("guest")
                || core.equals("guest_bg") || core.equals("bubble_bg")
                || core.equals("background")) {
            return F_BG;
        }
        /* 图片气泡 */
        if (core.contains("aio_user_pic") || core.contains("aio_self_pic")
                || core.equals("pic") || core.equals("guest_pic")) {
            return F_PIC;
        }
        /* 自己的气泡（可选，缺失时镜像 guest） */
        if (core.contains("host_bg") || core.contains("aio_host_bg")
                || core.equals("host") || core.equals("self_bg")) {
            return "aio_host_bg_nor.9.png";
        }
        /* 缩略图 / 预览 */
        if (core.contains("thumbnail") || core.contains("thumb")) {
            return F_THUMB;
        }
        if (core.contains("preview")) {
            return F_PREVIEW;
        }
        /* 配置 */
        if (core.equals("pack") || core.equals("config") || core.endsWith(".json")) {
            return F_PACK.equals(base) ? F_PACK : "config.json";
        }
        return null;
    }

    /**
     * 安装主题（解压 zip）。
     *
     * @param themeId 目标主题 ID（决定目录名）
     * @param zip     主题压缩包
     * @return null = 成功；否则为错误说明
     */
    public static String installZip(Context ctx, String themeId, File zip) {
        File dir = themeDir(ctx, themeId);
        try {
            /* 先清空旧目录，避免残留旧文件 */
            deleteRecursive(dir);
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();

            ZipFile zf = new ZipFile(zip);
            try {
                java.util.Enumeration<? extends ZipEntry> en = zf.entries();
                byte[] buf = new byte[8192];
                while (en.hasMoreElements()) {
                    ZipEntry e = en.nextElement();
                    if (e.isDirectory()) {
                        continue;
                    }
                    String name = e.getName();
                    if (name == null) {
                        continue;
                    }
                    String base = name.substring(name.lastIndexOf('/') + 1);
                    /*
                     * 只提取我们需要的文件，避免把动画帧（几百张）也解出来占空间。
                     * 需要：主背景、图片气泡、缩略图、预览图、pack.json、config.json
                     *
                     * 兼容各种命名：
                     *   标准名          aio_user_bg_nor.9.png
                     *   双后缀          aio_user_bg_nor.9.png.png
                     *   简化名          bg.9.png / bg.png / guest.png / host.png
                     * 都按用途归一化到标准名。
                     */
                    String normalized = normalizeZipName(base);
                    boolean keep = normalized != null;
                    if (!keep) {
                        continue;
                    }
                    /* 用归一化名作为落盘文件名 */
                    File out = new File(dir, normalized);
                    if (out.exists() && F_BG.equals(normalized)) {
                        /* 已存在主背景：说明前面已从更浅的层级取到，跳过 */
                        continue;
                    }
                    InputStream is = zf.getInputStream(e);
                    FileOutputStream fos = new FileOutputStream(out);
                    try {
                        int n;
                        while ((n = is.read(buf)) > 0) {
                            fos.write(buf, 0, n);
                        }
                        fos.flush();
                    } finally {
                        closeQuiet(is);
                        closeQuiet(fos);
                    }
                }
            } finally {
                closeQuiet(zf);
            }

            if (!new File(dir, F_BG).isFile()) {
                deleteRecursive(dir);
                return "压缩包里没有找到 " + F_BG;
            }
            Log.i(TAG + ": 已安装 " + themeId + " -> " + dir.getAbsolutePath());
            return null;
        } catch (Throwable t) {
            deleteRecursive(dir);
            Log.w(TAG + ": 安装失败 " + t);
            return String.valueOf(t);
        }
    }

    public static void uninstall(Context ctx, String themeId) {
        /*
         * 顺序很关键：先判断/切走，再删文件。
         *
         * 旧实现先 deleteRecursive 再 setActive("")：
         * 如果删的是当前主题，中间有极短窗口
         * drawable 还指着已被删除的文件（虽然内存里还能用），
         * 而且如果 setActive 抛异常，就会出现
         * "主题已删除但 activeId 还指着它"的脏状态。
         */
        boolean wasActive = themeId != null
                && themeId.equals(getActiveId(ctx));
        if (wasActive) {
            /* 先切回默认（会 invalidate 缓存） */
            setActive(ctx, "");
        }
        try {
            deleteRecursive(themeDir(ctx, themeId));
        } catch (Throwable ignored) {
        }
    }

    /** 列出已安装的主题（目录扫描，不依赖索引文件，坏了的目录会被跳过） */
    public static java.util.List<Info> listInstalled(Context ctx) {
        java.util.ArrayList<Info> out = new java.util.ArrayList<Info>();
        File base = installedDir(ctx);
        File[] kids = base.listFiles();
        if (kids == null) {
            return out;
        }
        for (File d : kids) {
            if (d == null || !d.isDirectory()) {
                continue;
            }
            Info info = readInfo(ctx, d.getName());
            if (info != null && info.hasBg(ctx)) {
                out.add(info);
            }
        }
        /* 按名称排序，方便找 */
        java.util.Collections.sort(out, new java.util.Comparator<Info>() {
            @Override
            public int compare(Info a, Info b) {
                String na = a.name == null ? "" : a.name;
                String nb = b.name == null ? "" : b.name;
                return na.compareToIgnoreCase(nb);
            }
        });
        return out;
    }

    /** 读取单个主题的元信息（目录名即 ID） */
    public static Info readInfo(Context ctx, String themeId) {
        File dir = themeDir(ctx, themeId);
        if (!dir.isDirectory()) {
            return null;
        }
        Info info = new Info();
        info.id = themeId;
        info.name = themeId;
        info.dir = dir;
        info.hasPic = new File(dir, F_PIC).isFile();
        info.hasPreview = new File(dir, F_PREVIEW).isFile() || new File(dir, F_THUMB).isFile();
        /* 优先读 pack.json，其次读腾讯原生 config.json */
        JSONObject o = readJson(new File(dir, F_PACK));
        if (o == null) {
            o = readJson(new File(dir, "config.json"));
        }
        if (o != null) {
            String n = o.optString("name", "");
            if (!n.isEmpty()) {
                info.name = n;
            }
            String c = o.optString("textColor", "");
            if (c.isEmpty()) {
                c = o.optString("color", "");
            }
            int argb = parseColor(c);
            if (argb != 0) {
                info.textColor = argb;
            }
            String lc = o.optString("linkColor", "");
            if (lc.isEmpty()) {
                lc = o.optString("link_color", "");
            }
            int largb = parseColor(lc);
            if (largb != 0) {
                info.linkColor = largb;
            }
        }
        return info;
    }

    /** 解析 "0xFF000000" / "#FF000000" / "#000000" 这类颜色串 */
    private static int parseColor(String s) {
        try {
            if (s == null || s.isEmpty()) {
                return 0;
            }
            s = s.trim();
            if (s.startsWith("0x") || s.startsWith("0X")) {
                long v = Long.parseLong(s.substring(2), 16);
                return (int) v;
            }
            if (s.startsWith("#")) {
                String h = s.substring(1);
                if (h.length() == 6) {
                    return (int) (0xFF000000L | Long.parseLong(h, 16));
                }
                if (h.length() == 8) {
                    return (int) Long.parseLong(h, 16);
                }
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private static JSONObject readJson(File f) {
        if (f == null || !f.isFile()) {
            return null;
        }
        FileInputStream fis = null;
        try {
            fis = new FileInputStream(f);
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = fis.read(buf)) > 0) {
                bos.write(buf, 0, n);
                if (bos.size() > 65536) break;
            }
            return new JSONObject(new String(bos.toByteArray(), "UTF-8"));
        } catch (Throwable t) {
            return null;
        } finally {
            closeQuiet(fis);
        }
    }

    /* ==================== 启用 / 恢复默认 ==================== */

    public static String getActiveId(Context ctx) {
        try {
            return com.tencent.qqlitepro.util.Config.bubbleThemeId(ctx);
        } catch (Throwable t) {
            return "";
        }
    }

    public static void setActive(Context ctx, String themeId) {
        try {
            com.tencent.qqlitepro.util.Config.setBubbleThemeId(ctx,
                    themeId == null ? "" : themeId);
            /* 立即失效缓存，下次 bind 生效 */
            invalidate();
            Log.i(TAG + ": 切换主题 -> " + (themeId == null || themeId.isEmpty()
                    ? "（默认）" : themeId));
        } catch (Throwable t) {
            Log.w(TAG + ": 切换主题失败 " + t);
        }
    }

    /** 恢复宿主默认气泡 */
    public static void resetToDefault(Context ctx) {
        setActive(ctx, "");
    }

    private static String Config_getActiveId(Context ctx) {
        return getActiveId(ctx);
    }

    /* ==================== Drawable 获取（渲染入口） ==================== */

    /**
     * 清空所有气泡缓存，让下一次 getBubble/getMediaBubble 重新从磁盘加载。
     *
     * 修复：原实现只清了 sGuestDrawable / sSelfDrawable，
     * **漏了媒体气泡的 sGuestPicDrawable / sSelfPicDrawable**。
     * 后果：切换主题后文字气泡会变，但图片/视频消息的气泡仍是旧主题，
     * 直到进程重启才刷新 —— 用户反馈「下载后启用不生效」的一部分原因。
     */
    public static void invalidate() {
        sLoadedId = "";
        sCurrent = null;
        sGuestDrawable = null;
        sSelfDrawable = null;
        sGuestPicDrawable = null;
        sSelfPicDrawable = null;
    }

    /**
     * 取当前主题里某一侧的气泡 Drawable。
     *
     * @param locationType 宿主语义：0 = 对方(guest)，其它 = 自己(host)
     * @return null 表示没有启用主题，调用方应保持宿主原样
     */
    /**
     * 快速路径缓存：避免每帧 bind 都走
     *   getActiveId → Config.bubbleThemeId → fastHit/reload
     *   → ensureLoaded(synchronized 锁竞争)
     *
     * 缓存键是「已加载的主题 ID」；主题切换时 setActive → invalidate
     * 会把 sLoadedId 清空，下一帧自然重新加载，不会读到旧数据。
     *
     * @return Drawable 或 null（未启用主题）
     */
    public static Drawable getBubble(Context ctx, int locationType) {
        /* 快路径 1：已经加载过 → 直接返回（无锁、无 IO、无方法链） */
        Drawable fast = (locationType == 0) ? sGuestDrawable : sSelfDrawable;
        if (fast != null && sCurrent != null) {
            return fast;
        }
        try {
            if (ctx == null) {
                return null;
            }
            String id = getActiveId(ctx);
            if (id.isEmpty()) {
                return null;
            }
            ensureLoaded(ctx, id);
            Info cur = sCurrent;
            if (cur == null) {
                return null;
            }
            if (locationType == 0) {
                return sGuestDrawable;
            }
            /*
             * 自己那侧：素材通常只提供 aio_user_*（对方视角）。
             * 没有单独的 host 图时，用同一张图**水平翻转**——
             * 这是 QQ 官方气泡的标准做法（左右对称）。
             */
            return sSelfDrawable;
        } catch (Throwable t) {
            Log.w(TAG + ": getBubble 失败 " + t);
            return null;
        }
    }

    /**
     * 取「媒体消息（图片/视频）」用的气泡 Drawable。
     *
     * 有些主题包会额外提供 aio_user_pic_nor.9.png（专门给图片消息的气泡，
     * 通常比文字气泡更"薄"，避免图片外面套一圈厚边框）。
     *
     * @return null 表示主题没有提供媒体气泡，调用方应保持宿主原样
     */
    /**
     * 按当前主题的气泡素材算出「图片气泡」的上下左右安全边距（px）。
     *
     * 背景：aio_user_bg_nor.9.png 的 npTc 数据里
     *   xDivs = [74, 75]，yDivs = [57, 58]（原图 128x112）
     * 意思是左侧 74px、上下 57px 是**会被拉伸的装饰区**，
     * 中间 1px 才是可拉伸内容区。
     * 图片消息如果贴边放，就会压住圆角/尖角，看起来「气泡没包住」。
     *
     * 换算规则（按实际渲染宽度等比缩放）：
     *   尖角侧 padding  ≈ 原图尖角宽 * (渲染宽/原图宽) * 0.5
     *   圆角侧 padding  ≈ 原图圆角宽 * (渲染宽/原图宽) * 0.5
     *   上下 padding    ≈ 原图上下安全区 * (渲染高/原图高) * 0.5
     * 乘 0.5 是因为九宫格区包含装饰与留白，只需留出视觉上不压边的一半。
     *
     * @return int[]{left, top, right, bottom}；素材不可用时返回 null
     */
    public static int[] mediaSafePadding(Context ctx) {
        try {
            Info cur = sCurrent;
            if (cur == null || cur.dir == null) {
                return null;
            }
            File f = findMediaOrMainBg(cur);
            if (f == null || !f.isFile()) {
                return null;
            }
            /* 读取 .9.png 的 npTc 数据：xDivs/yDivs 与原始尺寸 */
            int[] meta = readNinePatchMeta(f);
            if (meta == null || meta.length < 6) {
                return null;
            }
            int srcW = meta[0], srcH = meta[1];
            int xSplit = meta[2], ySplit = meta[3];
            if (srcW <= 0 || srcH <= 0) {
                return null;
            }
            /* 表盘上图片气泡渲染宽度约 100dp，按密度换算成 px */
            float density = ctx.getResources().getDisplayMetrics().density;
            int renderW = (int) (100 * density);
            int renderH = (int) (100 * density * srcH / (float) srcW);
            float sx = renderW / (float) srcW;
            float sy = renderH / (float) srcH;
            /* 圆角侧取剩余部分的比例（原图宽 - 尖角宽） */
            int cornerW = Math.max(1, srcW - xSplit);
            int left = Math.max(1, (int) (xSplit * sx * 0.5f));
            int right = Math.max(1, (int) (cornerW * sx * 0.5f));
            int tb = Math.max(1, (int) (ySplit * sy * 0.5f));
            /* 上限保护：padding 不能超过渲染尺寸的 1/3 */
            int capX = renderW / 3;
            int capY = renderH / 3;
            left = Math.min(left, capX);
            right = Math.min(right, capX);
            tb = Math.min(tb, capY);
            return new int[]{left, tb, right, tb};
        } catch (Throwable t) {
            Log.w(TAG + ": mediaSafePadding 失败 " + t);
            return null;
        }
    }

    /** 优先用媒体气泡图，没有则用主气泡图 */
    private static File findMediaOrMainBg(Info info) {
        try {
            if (info.hasPic) {
                File p = new File(info.dir, F_PIC);
                if (p.isFile()) return p;
            }
            File bg = new File(info.dir, F_BG);
            if (bg.isFile()) return bg;
            File st = new File(info.dir, "static");
            File stBg = new File(st, F_BG);
            if (stBg.isFile()) return stBg;
        } catch (Throwable ignored) {
        }
        return null;
    }

    /**
     * 读 .9.png 的 npTc 元数据。
     *
     * 返回 {原图宽, 原图高, xSplit, ySplit, xSplit2, ySplit2}；
     * 读不到返回 null。解析方式与 decodeNinePatch 保持一致。
     */
    private static int[] readNinePatchMeta(File f) {
        java.io.RandomAccessFile raf = null;
        try {
            raf = new java.io.RandomAccessFile(f, "r");
            int npTcOffset = findChunk(raf, "npTc");
            if (npTcOffset < 0) return null;
            raf.seek(npTcOffset);
            /* npTc：4 字节 len + 4 字节 numX + numX*4 + 4 字节 numY + numY*4 + 9*颜色 */
            int len = raf.readInt();
            if (len < 32 || len > 4096) return null;
            int numX = raf.readInt();
            if (numX < 0 || numX > 32) return null;
            int[] xs = new int[numX];
            for (int i = 0; i < numX; i++) xs[i] = raf.readInt();
            int numY = raf.readInt();
            if (numY < 0 || numY > 32) return null;
            int[] ys = new int[numY];
            for (int i = 0; i < numY; i++) ys[i] = raf.readInt();
            /* IHDR 里的宽高：npTc 之后通常是 IHDR，但更稳妥的是再找一次 */
            int w = 128, h = 112;
            int ihdr = findChunk(raf, "IHDR");
            if (ihdr >= 0) {
                raf.seek(ihdr);
                raf.readInt();          /* len */
                w = raf.readInt();
                h = raf.readInt();
            }
            if (w <= 0 || h <= 0) { w = 128; h = 112; }
            int xSplit = numX > 0 ? xs[0] : w / 2;
            int ySplit = numY > 0 ? ys[0] : h / 2;
            int xSplit2 = numX > 1 ? xs[1] : w;
            int ySplit2 = numY > 1 ? ys[1] : h;
            if (xSplit <= 0) xSplit = w / 2;
            if (ySplit <= 0) ySplit = h / 2;
            return new int[]{w, h, xSplit, ySplit, xSplit2, ySplit2};
        } catch (Throwable t) {
            return null;
        } finally {
            if (raf != null) { try { raf.close(); } catch (Throwable ignored) {} }
        }
    }

    /** 在 PNG 里查找指定 chunk，返回其数据起始偏移 */
    private static int findChunk(java.io.RandomAccessFile raf, String name) {
        try {
            long total = raf.length();
            long pos = 8;   /* 跳过 PNG 签名 */
            byte[] buf = new byte[4];
            while (pos + 8 <= total) {
                raf.seek(pos);
                int len = raf.readInt();
                raf.readFully(buf);
                String ck = new String(buf, "US-ASCII");
                if (name.equals(ck)) {
                    return (int) (pos + 8);
                }
                if (len < 0 || len > total) break;
                pos += 12L + len;   /* len + type + data + crc */
            }
        } catch (Throwable ignored) {
        }
        return -1;
    }

    public static Drawable getMediaBubble(Context ctx, int locationType) {
        Drawable fast = (locationType == 0) ? sGuestPicDrawable : sSelfPicDrawable;
        if (fast != null) {
            return fast;
        }
        /* 未加载则尝试加载一次（可能刚切主题） */
        try {
            if (ctx == null) {
                return null;
            }
            String id = getActiveId(ctx);
            if (id.isEmpty()) {
                return null;
            }
            ensureLoaded(ctx, id);
            return (locationType == 0) ? sGuestPicDrawable : sSelfPicDrawable;
        } catch (Throwable t) {
            return null;
        }
    }

    /** 当前主题是否提供了媒体气泡 */
    public static boolean hasMediaBubble(Context ctx) {
        return getMediaBubble(ctx, 0) != null;
    }

    /** 取当前主题的文字颜色；无主题返回 0（调用方保持原色） */
    public static int getTextColor(Context ctx) {
        /* 快路径：已加载 → 直接返回 */
        Info cur = sCurrent;
        if (cur != null) {
            return cur.textColor;
        }
        try {
            String id = getActiveId(ctx);
            if (id.isEmpty()) {
                return 0;
            }
            ensureLoaded(ctx, id);
            cur = sCurrent;
            return cur == null ? 0 : cur.textColor;
        } catch (Throwable t) {
            return 0;
        }
    }

    /** 加载主题（带缓存） */
    private static synchronized void ensureLoaded(Context ctx, String id) {
        if (id.equals(sLoadedId) && sCurrent != null) {
            return;
        }
        sLoadedId = id;
        sCurrent = null;
        sGuestDrawable = null;
        sSelfDrawable = null;

        Info info = readInfo(ctx, id);
        if (info == null) {
            Log.w(TAG + ": 主题不存在 " + id);
            return;
        }
        File bg = new File(info.dir, F_BG);
        if (!bg.isFile()) {
            Log.w(TAG + ": 缺少背景图 " + bg.getAbsolutePath());
            return;
        }
        Drawable guest = decodeNinePatch(bg, ctx);
        if (guest == null) {
            Log.w(TAG + ": 主背景解码失败");
            return;
        }
        sGuestDrawable = guest;
        /* 自己那侧：优先找 host 专用图，没有就翻转 guest */
        File hostFile = new File(info.dir, "aio_host_bg_nor.9.png");
        Drawable host = null;
        if (hostFile.isFile()) {
            host = decodeNinePatch(hostFile, ctx);
        }
        if (host == null) {
            host = mirror(guest);
        }
        sSelfDrawable = host;

        /* --- 媒体（图片）气泡：主题包提供了 aio_user_pic_nor.9.png 才加载 --- */
        sGuestPicDrawable = null;
        sSelfPicDrawable = null;
        File picFile = new File(info.dir, F_PIC);
        if (!picFile.isFile()) {
            File alt = new File(info.dir, F_PIC + ".png");
            if (alt.isFile()) {
                picFile = alt;
            }
        }
        if (picFile.isFile()) {
            Drawable pic = decodeNinePatch(picFile, ctx);
            if (pic != null) {
                sGuestPicDrawable = pic;
                sSelfPicDrawable = mirror(pic);
                Log.i(TAG + ": 媒体气泡已加载（" + picFile.getName() + "）");
            }
        }

        sCurrent = info;
        Log.i(TAG + ": 已加载主题 " + info.name + "（" + id + "）"
                + " textColor=#" + Integer.toHexString(info.textColor));
    }

    /**
     * 解码 .9.png。
     *
     * 有 npTc 数据 → NinePatchDrawable（九宫格拉伸，圆角不变形）
     * 没有 npTc   → 退回普通 BitmapDrawable（会拉伸变形，但至少能显示）
     */
    private static Drawable decodeNinePatch(File f, Context ctx) {
        try {
            Bitmap bmp = BitmapFactory.decodeFile(f.getAbsolutePath());
            if (bmp == null) {
                return null;
            }
            byte[] chunk = bmp.getNinePatchChunk();
            if (chunk != null && NinePatch.isNinePatchChunk(chunk)) {
                return new NinePatchDrawable(ctx.getResources(),
                        new NinePatch(bmp, chunk, null));
            }
            /* 没有九宫格数据：当普通图用 */
            Log.w(TAG + ": " + f.getName() + " 缺少九宫格数据，按普通图处理");
            return new BitmapDrawable(ctx.getResources(), bmp);
        } catch (Throwable t) {
            Log.w(TAG + ": decodeNinePatch 失败 " + t);
            return null;
        }
    }

    /** 水平翻转一个 Drawable（用于"自己"那侧的气泡） */
    private static Drawable mirror(Drawable src) {
        try {
            Bitmap bmp = drawableToBitmap(src);
            if (bmp == null) {
                return src;
            }
            android.graphics.Matrix m = new android.graphics.Matrix();
            m.postScale(-1f, 1f, bmp.getWidth() / 2f, bmp.getHeight() / 2f);
            Bitmap flipped = Bitmap.createBitmap(bmp, 0, 0,
                    bmp.getWidth(), bmp.getHeight(), m, true);
            byte[] chunk = bmp.getNinePatchChunk();
            android.content.res.Resources res = null;
            try {
                android.content.Context c = com.tencent.qqlitepro.cache.MsgCache.appContext();
                if (c != null) {
                    res = c.getResources();
                }
            } catch (Throwable ignored) {
            }
            if (chunk != null && NinePatch.isNinePatchChunk(chunk) && res != null) {
                return new NinePatchDrawable(res, new NinePatch(flipped, chunk, null));
            }
            return new BitmapDrawable(res, flipped);
        } catch (Throwable t) {
            Log.w(TAG + ": mirror 失败 " + t);
        }
        return src;
    }

    /** 从任意 Drawable 取回 Bitmap（NinePatchDrawable 没有公开的 getBitmap） */
    private static Bitmap drawableToBitmap(Drawable d) {
        if (d == null) {
            return null;
        }
        if (d instanceof BitmapDrawable) {
            return ((BitmapDrawable) d).getBitmap();
        }
        int w = d.getIntrinsicWidth();
        int h = d.getIntrinsicHeight();
        if (w <= 0 || h <= 0) {
            return null;
        }
        try {
            Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            android.graphics.Canvas c = new android.graphics.Canvas(bmp);
            d.setBounds(0, 0, w, h);
            d.draw(c);
            return bmp;
        } catch (Throwable t) {
            return null;
        }
    }

    /* ==================== 工具 ==================== */

    public static void deleteRecursive(File f) {
        if (f == null || !f.exists()) {
            return;
        }
        try {
            if (f.isDirectory()) {
                File[] kids = f.listFiles();
                if (kids != null) {
                    for (File k : kids) {
                        deleteRecursive(k);
                    }
                }
            }
            //noinspection ResultOfMethodCallIgnored
            f.delete();
        } catch (Throwable ignored) {
        }
    }

    private static void closeQuiet(java.io.Closeable c) {
        if (c == null) return;
        try {
            c.close();
        } catch (Throwable ignored) {
        }
    }

    /** 复制任意输入流到文件 */
    public static boolean copyToFile(InputStream is, File out) {
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(out);
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) > 0) {
                fos.write(buf, 0, n);
            }
            fos.flush();
            return true;
        } catch (Throwable t) {
            return false;
        } finally {
            closeQuiet(is);
            closeQuiet(fos);
        }
    }

    /** 解压一个 zip 流到目录（用于从 assets 解出内置主题时） */
    public static String unzip(InputStream is, File dir) {
        ZipInputStream zis = null;
        try {
            deleteRecursive(dir);
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
            zis = new ZipInputStream(is);
            ZipEntry e;
            byte[] buf = new byte[8192];
            while ((e = zis.getNextEntry()) != null) {
                if (e.isDirectory()) continue;
                String name = e.getName();
                String base = name.substring(name.lastIndexOf('/') + 1);
                File out = new File(dir, base);
                FileOutputStream fos = new FileOutputStream(out);
                try {
                    int n;
                    while ((n = zis.read(buf)) > 0) {
                        fos.write(buf, 0, n);
                    }
                } finally {
                    closeQuiet(fos);
                }
            }
            return null;
        } catch (Throwable t) {
            return String.valueOf(t);
        } finally {
            closeQuiet(zis);
        }
    }

    /* ==================== 从素材全集 zip 批量导入 ==================== */

    /** 批量导入进度回调（主线程） */
    public interface BatchProgress {
        void onProgress(String msg);
    }

    /**
     * 判断一个 zip 是否是「QQ气泡素材全集」包
     * （内含 index.csv 与 bubbles/ 目录）。
     */
    public static boolean looksLikeMasterPack(File zip) {
        ZipFile zf = null;
        try {
            zf = new ZipFile(zip);
            java.util.Enumeration<? extends ZipEntry> en = zf.entries();
            int hits = 0;
            while (en.hasMoreElements() && hits < 2) {
                ZipEntry e = en.nextElement();
                String n = e.getName();
                if (n == null) continue;
                if (n.endsWith("index.csv") || n.contains("bubbles/")) {
                    hits++;
                }
            }
            return hits >= 1;
        } catch (Throwable t) {
            return false;
        } finally {
            closeQuiet(zf);
        }
    }

    /**
     * 从素材全集包批量导入主题。
     *
     * 读取 zip 内的 index.csv 清单，逐个提取：
     *   bubbles/<dir>/static/aio_user_bg_nor.9.png
     *   bubbles/<dir>/static/aio_user_pic_nor.9.png  （可选）
     *   bubbles/<dir>/static/chat_bubble_thumbnail.png （可选）
     *   bubbles/<dir>/config.json                     （可选）
     *
     * 每个主题保存到 outDir/<气泡名>/，可直接被扫描发现。
     *
     * @return 成功导入的数量；出错返回 -1
     */
    public static int importFromMasterPack(Context ctx, File zip, File outDir,
                                           BatchProgress progress) {
        int count = 0;
        ZipFile zf = null;
        try {
            if (!outDir.isDirectory()) {
                //noinspection ResultOfMethodCallIgnored
                outDir.mkdirs();
            }
            zf = new ZipFile(zip);

            /* 1) 定位 index.csv（路径可能带前缀） */
            ZipEntry csvEntry = null;
            String csvPrefix = "";
            java.util.Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                String n = e.getName();
                if (n != null && n.endsWith("index.csv")) {
                    csvEntry = e;
                    int i = n.lastIndexOf("index.csv");
                    csvPrefix = n.substring(0, i);
                    break;
                }
            }
            if (csvEntry == null) {
                Log.w(TAG + ": 素材包里没有 index.csv");
                return -1;
            }

            /* 2) 读取清单 */
            java.io.BufferedReader br = new java.io.BufferedReader(
                    new java.io.InputStreamReader(zf.getInputStream(csvEntry), "UTF-8"));
            String header = br.readLine();
            if (header == null) {
                closeQuiet(br);
                return -1;
            }
            String[] cols = splitCsvLine(header);
            int iName = -1, iDir = -1, iColor = -1;
            int iBg = -1, iPic = -1, iThumb = -1;
            for (int i = 0; i < cols.length; i++) {
                String c = cols[i].trim();
                if ("name".equals(c)) iName = i;
                else if ("dir".equals(c)) iDir = i;
                else if ("color".equals(c)) iColor = i;
                else if ("self_bg".equals(c)) iBg = i;
                else if ("self_pic".equals(c)) iPic = i;
                else if ("thumbnail".equals(c)) iThumb = i;
            }
            if (iName < 0 || iDir < 0 || iBg < 0) {
                closeQuiet(br);
                Log.w(TAG + ": index.csv 缺少 name/dir/self_bg 列");
                return -1;
            }

            /* 3) 为快速查找建索引：key = 文件路径（不含前缀） */
            java.util.HashMap<String, ZipEntry> entryIndex = new java.util.HashMap<>();
            en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                String n = e.getName();
                if (n != null && !e.isDirectory()) {
                    entryIndex.put(n, e);
                }
            }

            /* 4) 逐行提取 */
            String line;
            int lineNo = 0;
            byte[] buf = new byte[8192];
            while ((line = br.readLine()) != null) {
                lineNo++;
                String[] parts = splitCsvLine(line);
                if (parts.length <= Math.max(iName, Math.max(iDir, iBg))) {
                    continue;
                }
                String name = pick(parts, iName);
                String dir = pick(parts, iDir);
                String color = pick(parts, iColor);
                String bgRel = pick(parts, iBg);
                String picRel = pick(parts, iPic);
                String thumbRel = pick(parts, iThumb);
                if (name.isEmpty() || dir.isEmpty() || bgRel.isEmpty()) {
                    continue;
                }
                if (progress != null) {
                    final String msg = "正在导入 " + name + "（" + lineNo + "）";
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(
                            new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        progress.onProgress(msg);
                                    } catch (Throwable ignored) {
                                    }
                                }
                            });
                }

                File themeDir = new File(outDir, safeFileName(name));
                if (!themeDir.isDirectory()) {
                    //noinspection ResultOfMethodCallIgnored
                    themeDir.mkdirs();
                }

                /* 提取主背景（可能在 bubbles/<dir>/static/ 下） */
                boolean ok = false;
                for (String candidate : new String[]{
                        csvPrefix + "bubbles/" + dir + "/" + bgRel,
                        csvPrefix + "bubbles/" + dir + "/" +
                                bgRel.replace("static/", ""),
                        csvPrefix + dir + "/" + bgRel}) {
                    ZipEntry e = entryIndex.get(candidate);
                    if (e != null) {
                        copyEntry(zf, e, new File(themeDir, F_BG), buf);
                        ok = true;
                        break;
                    }
                }
                if (!ok) {
                    continue;   /* 找不到主背景，跳过该主题 */
                }

                /* 图片气泡（可选） */
                if (!picRel.isEmpty()) {
                    for (String candidate : new String[]{
                            csvPrefix + "bubbles/" + dir + "/" + picRel,
                            csvPrefix + dir + "/" + picRel}) {
                        ZipEntry e = entryIndex.get(candidate);
                        if (e != null) {
                            copyEntry(zf, e, new File(themeDir, F_PIC), buf);
                            break;
                        }
                    }
                }
                /* 缩略图（可选） */
                if (!thumbRel.isEmpty()) {
                    for (String candidate : new String[]{
                            csvPrefix + "bubbles/" + dir + "/" + thumbRel,
                            csvPrefix + dir + "/" + thumbRel}) {
                        ZipEntry e = entryIndex.get(candidate);
                        if (e != null) {
                            copyEntry(zf, e, new File(themeDir, F_THUMB), buf);
                            break;
                        }
                    }
                }
                /* 配置：优先用 zip 里的 config.json，否则用 csv 的 name/color 生成 pack.json */
                ZipEntry cfg = entryIndex.get(
                        csvPrefix + "bubbles/" + dir + "/config.json");
                if (cfg != null) {
                    copyEntry(zf, cfg, new File(themeDir, "config.json"), buf);
                } else {
                    try {
                        org.json.JSONObject o = new org.json.JSONObject();
                        o.put("name", name);
                        if (!color.isEmpty()) {
                            o.put("textColor", color);
                        }
                        java.io.FileWriter fw = new java.io.FileWriter(
                                new File(themeDir, F_PACK));
                        fw.write(o.toString());
                        fw.close();
                    } catch (Throwable ignored) {
                    }
                }
                count++;
            }
            closeQuiet(br);
            Log.i(TAG + ": 批量导入完成，共 " + count + " 个主题");
            return count;
        } catch (Throwable t) {
            Log.w(TAG + ": 批量导入失败 " + t);
            return count > 0 ? count : -1;
        } finally {
            closeQuiet(zf);
        }
    }

    /** 取 csv 字段（越界返回空串） */
    private static String pick(String[] parts, int idx) {
        if (idx < 0 || idx >= parts.length) {
            return "";
        }
        return parts[idx] == null ? "" : parts[idx].trim();
    }

    /** 简易 CSV 分行（按逗号切，忽略引号内逗号——本素材没有引号字段） */
    private static String[] splitCsvLine(String line) {
        if (line == null) {
            return new String[0];
        }
        String s = line;
        if (s.endsWith("\r")) {
            s = s.substring(0, s.length() - 1);
        }
        return s.split(",", -1);
    }

    /** zip entry → 文件 */
    private static void copyEntry(ZipFile zf, ZipEntry e, File out, byte[] buf) {
        FileOutputStream fos = null;
        InputStream is = null;
        try {
            fos = new FileOutputStream(out);
            is = zf.getInputStream(e);
            int n;
            while ((n = is.read(buf)) > 0) {
                fos.write(buf, 0, n);
            }
            fos.flush();
        } catch (Throwable t) {
            Log.w(TAG + ": 提取 " + out.getName() + " 失败 " + t);
        } finally {
            closeQuiet(is);
            closeQuiet(fos);
        }
    }

    /** 文件名安全化（用于主题目录名） */
    public static String safeFileName(String s) {
        if (s == null || s.isEmpty()) {
            return "unnamed";
        }
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '/' || c == '\\' || c == ':' || c == '*'
                    || c == '?' || c == '"' || c == '<' || c == '>' || c == '|') {
                sb.append('_');
            } else {
                sb.append(c);
            }
        }
        String r = sb.toString().trim();
        return r.isEmpty() ? "unnamed" : r;
    }
}
