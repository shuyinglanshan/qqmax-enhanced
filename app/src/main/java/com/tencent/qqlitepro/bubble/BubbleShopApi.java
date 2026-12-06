package com.tencent.qqlitepro.bubble;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

/**
 * 气泡商店服务端接口。
 *
 * 文档：/workspace/qqmax/PROMPT_气泡商店接入.md（v2.0）
 * Base：https://qm.xtctoolkit.top/qqmax
 *
 * 全部为公开接口，**无需鉴权头**，但有限流：
 *   列表 300/分/IP、缩略图 600/分/IP、热词 60/分/IP、
 *   统计 120/分/IP、下载 10/分/IP（全局带宽 60MB/分）
 *
 * 429 时服务端返回 retryAfter（秒），调用方应等待而不是立即重试。
 */
public final class BubbleShopApi {

    public static final String BASE = "https://qm.xtctoolkit.top/qqmax";

    private BubbleShopApi() {
    }

    /* ==================== 数据模型 ==================== */

    /** 一个气泡主题 */
    public static final class Item {
        public String id = "";
        public String name = "";
        public String description = "";
        public String version = "";
        public String author = "";
        public List<String> tags = new ArrayList<String>();
        public String themeColor = "";
        public long zipSize = 0;
        public boolean hasThumb = false;
        public int downloadCount = 0;
        /** 相对路径，需拼 BASE；hasThumb=false 时为空串 */
        public String thumbUrl = "";
        /** 相对路径，需拼 BASE */
        public String downloadUrl = "";

        /** 完整缩略图 URL；没有则返回 null */
        public String fullThumb() {
            return (hasThumb && thumbUrl != null && !thumbUrl.isEmpty())
                    ? BASE + thumbUrl : null;
        }

        public String fullDownload() {
            return BASE + downloadUrl;
        }

        /** 人类可读大小，如 "5.6 KB" */
        public String sizeText() {
            if (zipSize <= 0) return "";
            if (zipSize < 1024) return zipSize + " B";
            if (zipSize < 1024 * 1024) {
                return String.format(java.util.Locale.US, "%.1f KB", zipSize / 1024.0);
            }
            return String.format(java.util.Locale.US, "%.2f MB", zipSize / 1048576.0);
        }
    }

    /** 一页结果 */
    public static final class Page {
        public int total = 0;
        public int page = 1;
        public int pages = 0;
        public int pageSize = 20;
        /** 服务端实际生效的关键词（已做全角转半角、拆分） */
        public List<String> keywords = new ArrayList<String>();
        public List<Item> items = new ArrayList<Item>();
    }

    /** 统一异常：带用户可读文案 */
    public static final class ApiException extends Exception {
        public final int httpCode;
        public final String code;
        public final int retryAfter;

        ApiException(String msg, int httpCode, String code, int retryAfter) {
            super(msg);
            this.httpCode = httpCode;
            this.code = code;
            this.retryAfter = retryAfter;
        }
    }

    /* ==================== 接口 ==================== */

    /**
     * 列表 + 搜索。
     *
     * @param q        关键词，空串表示不过滤。多词空格分隔 = AND 语义
     * @param page     从 1 开始（**新搜索必须重置为 1**）
     * @param pageSize 1-100
     */
    public static Page list(String q, int page, int pageSize) throws ApiException {
        StringBuilder sb = new StringBuilder(BASE).append("/api/bubbles");
        sb.append("?page=").append(Math.max(1, page));
        sb.append("&pageSize=").append(Math.max(1, Math.min(100, pageSize)));
        if (q != null && !q.trim().isEmpty()) {
            try {
                // 必须 URL 编码，否则中文/空格会失败
                sb.append("&q=").append(URLEncoder.encode(q.trim(), "UTF-8"));
            } catch (Exception ignored) {
            }
        }
        JSONObject root = getJson(sb.toString());
        Page p = new Page();
        p.total = root.optInt("total", 0);
        p.page = root.optInt("page", page);
        p.pages = root.optInt("pages", 0);
        p.pageSize = root.optInt("pageSize", pageSize);

        JSONArray kw = root.optJSONArray("keywords");
        if (kw != null) {
            for (int i = 0; i < kw.length(); i++) {
                p.keywords.add(kw.optString(i, ""));
            }
        }
        JSONArray arr = root.optJSONArray("items");
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                Item it = new Item();
                it.id = o.optString("id", "");
                it.name = o.optString("name", "");
                it.description = o.optString("description", "");
                it.version = o.optString("version", "");
                it.author = o.optString("author", "");
                it.themeColor = o.optString("themeColor", "");
                it.zipSize = o.optLong("zipSize", 0);
                it.hasThumb = o.optBoolean("hasThumb", false);
                it.downloadCount = o.optInt("downloadCount", 0);
                it.thumbUrl = o.optString("thumbUrl", "");
                it.downloadUrl = o.optString("downloadUrl", "");
                JSONArray tg = o.optJSONArray("tags");
                if (tg != null) {
                    for (int j = 0; j < tg.length(); j++) {
                        it.tags.add(tg.optString(j, ""));
                    }
                }
                p.items.add(it);
            }
        }
        return p;
    }

    /** 标签热词（搜索建议 / 首页快捷入口） */
    public static List<String[]> hotTags(int limit) throws ApiException {
        JSONObject root = getJson(BASE + "/api/bubbles/hot-tags?limit="
                + Math.max(1, Math.min(100, limit)));
        List<String[]> out = new ArrayList<String[]>();
        JSONArray arr = root.optJSONArray("items");
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                out.add(new String[]{o.optString("tag", ""),
                        String.valueOf(o.optInt("count", 0))});
            }
        }
        return out;
    }

    /** 公开统计：总数与总大小 */
    public static String statsText() throws ApiException {
        JSONObject root = getJson(BASE + "/api/bubbles/stats");
        int total = root.optInt("total", 0);
        long size = root.optLong("totalSize", 0);
        return "共 " + total + " 款 · "
                + String.format(java.util.Locale.US, "%.2f MB", size / 1048576.0);
    }

    /**
     * 下载 zip 到内存（气泡包通常几十 KB ~ 几百 KB）。
     *
     * @return zip 字节；失败抛 ApiException
     */
    public static byte[] download(Item item) throws ApiException {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(item.fullDownload()).openConnection();
            c.setConnectTimeout(15000);
            c.setReadTimeout(60000);
            c.setRequestProperty("User-Agent", "QQMax");
            int code = c.getResponseCode();
            if (code != 200) {
                throw buildError(c, code);
            }
            InputStream is = c.getInputStream();
            ByteArrayOutputStream bos = new ByteArrayOutputStream(
                    (int) Math.max(8192, Math.min(item.zipSize, 4 * 1024 * 1024)));
            byte[] buf = new byte[16384];
            int n;
            while ((n = is.read(buf)) > 0) {
                bos.write(buf, 0, n);
            }
            is.close();
            return bos.toByteArray();
        } catch (ApiException e) {
            throw e;
        } catch (Throwable t) {
            throw new ApiException("下载失败：" + t, -1, "NETWORK", 0);
        } finally {
            if (c != null) c.disconnect();
        }
    }

    /* ==================== 内部 ==================== */

    private static JSONObject getJson(String url) throws ApiException {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(15000);
            c.setReadTimeout(20000);
            c.setRequestProperty("User-Agent", "QQMax");
            int code = c.getResponseCode();
            if (code != 200) {
                throw buildError(c, code);
            }
            InputStream is = c.getInputStream();
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) > 0) bos.write(buf, 0, n);
            is.close();
            return new JSONObject(new String(bos.toByteArray(), "UTF-8"));
        } catch (ApiException e) {
            throw e;
        } catch (Throwable t) {
            throw new ApiException("网络错误：" + t, -1, "NETWORK", 0);
        } finally {
            if (c != null) c.disconnect();
        }
    }

    /** 从错误响应里提取 code / retryAfter */
    private static ApiException buildError(HttpURLConnection c, int httpCode) {
        String code = "HTTP_" + httpCode;
        int retryAfter = 0;
        String msg = "请求失败(" + httpCode + ")";
        try {
            String ra = c.getHeaderField("Retry-After");
            if (ra != null) retryAfter = Integer.parseInt(ra.trim());
        } catch (Throwable ignored) {
        }
        try {
            InputStream es = c.getErrorStream();
            if (es != null) {
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[2048];
                int n;
                while ((n = es.read(buf)) > 0) bos.write(buf, 0, n);
                es.close();
                JSONObject o = new JSONObject(new String(bos.toByteArray(), "UTF-8"));
                String c2 = o.optString("code", "");
                if (!c2.isEmpty()) code = c2;
                String e2 = o.optString("error", "");
                if (!e2.isEmpty()) msg = e2;
                int ra2 = o.optInt("retryAfter", 0);
                if (ra2 > 0) retryAfter = ra2;
            }
        } catch (Throwable ignored) {
        }
        if ("RATE_LIMITED".equals(code) || "BANDWIDTH_LIMITED".equals(code)) {
            msg = msg + (retryAfter > 0 ? "（请 " + retryAfter + " 秒后重试）" : "");
        }
        return new ApiException(msg, httpCode, code, retryAfter);
    }
}
