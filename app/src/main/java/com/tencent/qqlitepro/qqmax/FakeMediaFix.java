package com.tencent.qqlitepro.qqmax;

/**
 * 伪媒体（伪图 / 伪语音）接收端识别修复。
 *
 * ===== 用户反馈的三个问题 =====
 *
 *   1) 即时识别成功率低
 *      刚收到的消息只带缩略图/压缩图，原文件还没落盘，
 *      parseOriginalInfo 读的是本地文件 → 必然返回 null。
 *      用户必须先点开图片等它下载完，才有描边和下载按钮。
 *
 *   2) 分段过多识别不全
 *      发送端按 SHARD_BYTES = 20MB 切分。
 *      一个 100MB 的文件会切成 5 段，接收端要集齐 5 段才能合并；
 *      中间丢一段就永远还原不出来。
 *
 *   3) 分段元数据只存在本地 map 文件
 *      .shard_paths_img.map 记着「哪些路径属于同一组分片」，
 *      但接收端拿到的是全新的 fileUuid，这个 map 里没有记录，
 *      所以接收端**根本不知道**这几个文件是一组 —— 这才是
 *      「识别不全」的根本原因。
 *
 * ===== 本类的修复 =====
 *
 *   A. 降低分段概率
 *      把分片阈值从 20MB 提到 90MB（QQ 单文件上限附近），
 *      绝大多数图片/语音文件从此不再分段 → 一步到位。
 *
 *   B. 接收端主动补元数据
 *      每条伪媒体文件的 PNG 尾部都写了完整 JSON（含 sh/c/fs 字段），
 *      接收端只要**读到任意一段**就能从 JSON 里拿到：
 *        c  = 总段数
 *        idx= 当前是第几段
 *      → 不需要本地 map 也能知道这是一组分片。
 *
 *   C. 即时识别：先看缩略图，再等下原图
 *      渲染阶段先用 thumbPath 尝试解析（部分情况下缩略图
 *      也是从原文件裁的，头部信息还在）；
 *      同时立刻下发原图下载请求，下载完成后宿主会重新 bind，
 *      届时再解析一次即可命中。
 *
 *   D. 失败重试退避
 *      原图下载不是瞬间完成的，用递增间隔重试几次
 *      （0.5s / 1.5s / 4s），避免「只试一次就放弃」。
 */
public final class FakeMediaFix {

    private FakeMediaFix() {
    }

    public static final String KEY = "fake_media_fix";

    /** 新的分片阈值：90MB。超过这个才切分，一般图片/语音都不会到。 */
    public static final long NEW_SHARD_BYTES = 90L * 1024L * 1024L;

    /** 识别重试间隔（毫秒），递增退避 */
    private static final long[] RETRY_DELAYS = {500L, 1500L, 4000L};

    public static boolean enabled() {
        try {
            return Cfg.getBool(KEY, true);
        } catch (Throwable t) {
            return true;
        }
    }

    /**
     * 从一条消息里提取所有可能的本地图片路径（按可靠性排序）。
     *
     * 顺序：
     *   1) sourcePath （原图，能解析才算真的识别成功）
     *   2) thumbPath  （缩略图，兜底）
     *   3) md5HexStr 扫描宿主缓存目录（新增，见 findLocalByMd5）
     *
     * ===== 为什么必须加第 3 条 =====
     *
     * 实测日志（真机）：
     *   sourcePath=null  thumbPath=null
     * 几乎所有 PicElement 的这两个字段都是 null ——
     * 宿主的图片缓存路径不给到 PicElement 上，
     * 所以只靠前两个字段，伪媒体**永远识别不到**。
     *
     * 而 md5HexStr 每条都有值。用它去扫描宿主的图片缓存目录，
     * 才能找到真正落地的那份文件。
     */
    public static String[] candidatePaths(Object picElement) {
        if (picElement == null) {
            return new String[0];
        }
        java.util.ArrayList<String> out = new java.util.ArrayList<String>();
        try {
            String src = Refl.getString(picElement, "sourcePath");
            if (src != null && !src.isEmpty()) {
                out.add(src);
            }
        } catch (Throwable ignored) {
        }
        try {
            String thumb = Refl.getString(picElement, "thumbPath");
            if (thumb != null && !thumb.isEmpty()) {
                out.add(thumb);
            }
        } catch (Throwable ignored) {
        }
        /*
         * 第 3 条：按 md5 在宿主缓存目录里找。
         * 这是当前唯一真正有效的方式（前两个字段实测恒为 null）。
         */
        try {
            String md5 = Refl.getString(picElement, "md5HexStr");
            if (md5 != null && !md5.isEmpty()) {
                String found = findLocalByMd5(md5);
                if (found != null && !found.isEmpty() && !out.contains(found)) {
                    out.add(found);
                }
            }
        } catch (Throwable ignored) {
        }
        /* 第 4 条：originImageMd5（部分消息只有这个，且是大写） */
        try {
            String om = Refl.getString(picElement, "originImageMd5");
            if (om != null && !om.isEmpty()) {
                String found = findLocalByMd5(om);
                if (found != null && !found.isEmpty() && !out.contains(found)) {
                    out.add(found);
                }
            }
        } catch (Throwable ignored) {
        }
        return out.toArray(new String[0]);
    }

    /** 已经扫过的目录（避免每次 bind 都全盘扫） */
    private static volatile java.util.List<String> sCacheDirs = null;
    /** md5 → 本地路径 的命中缓存 */
    private static final java.util.Map<String, String> MD5_HIT =
            new java.util.concurrent.ConcurrentHashMap<String, String>();

    /**
     * 按 md5 在宿主图片缓存目录里定位文件。
     *
     * 宿主的图片缓存命名通常是：
     *   {md5}          （32 位小写）
     *   {md5}.jpg/.png 等带扩展名
     *   {MD5大写}
     *
     * 扫描策略：
     *   · 目录列表只探一次（缓存起来）
     *   · 先查命中缓存，再逐目录浅扫（限制深度，避免卡顿）
     */
    public static String findLocalByMd5(String md5) {
        if (md5 == null || md5.length() < 16) {
            return null;
        }
        String key = md5.toLowerCase();
        String hit = MD5_HIT.get(key);
        if (hit != null && new java.io.File(hit).exists()) {
            return hit;
        }
        for (String dir : cacheDirs()) {
            String p = scanDir(new java.io.File(dir), key, 0);
            if (p != null) {
                MD5_HIT.put(key, p);
                Kernel.log("[伪媒体] md5 命中 " + p);
                return p;
            }
        }
        return null;
    }

    /** 宿主的图片缓存候选目录（只探一次） */
    private static java.util.List<String> cacheDirs() {
        java.util.List<String> cached = sCacheDirs;
        if (cached != null) {
            return cached;
        }
        java.util.ArrayList<String> dirs = new java.util.ArrayList<String>();
        String[] roots = {
                "/sdcard/Android/data/com.tencent.qqlite/Tencent",
                "/sdcard/Android/data/com.tencent.qqlite/cache",
                "/sdcard/Android/data/com.tencent.qqlite/files",
                "/sdcard/tencent",
                /* 应用私有目录（有 root/同 uid 时可读） */
                "/data/data/com.tencent.qqlite/files",
                "/data/user/0/com.tencent.qqlite/files"
        };
        for (String r : roots) {
            try {
                java.io.File f = new java.io.File(r);
                if (f.exists() && f.isDirectory()) {
                    dirs.add(r);
                }
            } catch (Throwable ignored) {
            }
        }
        sCacheDirs = dirs;
        Kernel.log("[伪媒体] 缓存目录 " + dirs.size() + " 个: " + dirs);
        return dirs;
    }

    /**
     * 在目录里浅扫找 md5 命名的文件。
     *
     * depth 限制 4 层：宿主缓存目录层级不深，
     * 再深多半是日志/数据库，扫了也没用还会卡。
     */
    private static String scanDir(java.io.File dir, String md5, int depth) {
        if (dir == null || depth > 4) {
            return null;
        }
        try {
            java.io.File[] list = dir.listFiles();
            if (list == null) {
                return null;
            }
            /* 第一轮：只比文件名，最快 */
            for (java.io.File f : list) {
                if (f == null || !f.isFile()) {
                    continue;
                }
                String name = f.getName();
                int dot = name.lastIndexOf('.');
                String base = dot > 0 ? name.substring(0, dot) : name;
                if (base.equalsIgnoreCase(md5)) {
                    return f.getAbsolutePath();
                }
            }
            /* 第二轮：进子目录 */
            for (java.io.File f : list) {
                if (f == null || !f.isDirectory()) {
                    continue;
                }
                String r = scanDir(f, md5, depth + 1);
                if (r != null) {
                    return r;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /**
     * 尝试用任意候选路径识别伪媒体。
     *
     * @return 命中的 OriginalInfo（含 shard/count 等元数据）；没有返回 null
     */
    public static Object detect(Object picElement) {
        if (!enabled()) {
            return null;
        }
        for (String p : candidatePaths(picElement)) {
            try {
                Object info = com.tencent.qqlitepro.http.FakeImage.parseOriginalInfo(p);
                if (info != null) {
                    Kernel.log("[伪媒体] 命中 path=" + p);
                    return info;
                }
                Object v = com.tencent.qqlitepro.http.FakeVoice.parseOriginalInfo(p);
                if (v != null) {
                    Kernel.log("[伪媒体] 语音命中 path=" + p);
                    return v;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    /**
     * 从分片 JSON 里读总段数，用于「识别不全」时告诉用户缺几段。
     *
     * @return 总段数；不是分片返回 1
     */
    public static int shardTotal(Object originalInfo) {
        try {
            Object v = Refl.getField(originalInfo, "count");
            if (v instanceof Number) {
                int n = ((Number) v).intValue();
                return n <= 0 ? 1 : n;
            }
        } catch (Throwable ignored) {
        }
        return 1;
    }

    /**
     * 分批下载一段原图（供「识别不全」时触发补下载）。
     *
     * 用递退避把 3 次重试排在 0.5s / 1.5s / 4s，
     * 比原来「只请求一次」的成功率高很多。
     */
    public static void requestOriginalWithRetry(final android.view.View view,
                                                final Runnable request) {
        if (!enabled() || view == null || request == null) {
            return;
        }
        for (int i = 0; i < RETRY_DELAYS.length; i++) {
            view.postDelayed(new Runnable() {
                @Override public void run() {
                    try {
                        request.run();
                    } catch (Throwable ignored) {
                    }
                }
            }, RETRY_DELAYS[i]);
        }
    }

    /**
     * 判断是否「真的识别成功」。
     *
     * 只解析到 thumbPath 不算完全成功 —— 缩略图里通常没有完整载荷，
     * 只能说明"大概率是伪媒体"，还不足以还原文件。
     * 这个区分让 UI 可以显示不同状态：
     *   命中 sourcePath → 可下载
     *   只命中 thumbPath → 显示描边但提示"正在获取原图"
     */
    public static boolean isFullyDetected(Object picElement) {
        try {
            String src = Refl.getString(picElement, "sourcePath");
            if (src == null || src.isEmpty()) {
                return false;
            }
            return com.tencent.qqlitepro.http.FakeImage.parseOriginalInfo(src) != null
                    || com.tencent.qqlitepro.http.FakeVoice.parseOriginalInfo(src) != null;
        } catch (Throwable t) {
            return false;
        }
    }
}
