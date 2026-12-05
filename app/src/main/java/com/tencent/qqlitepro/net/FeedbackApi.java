package com.tencent.qqlitepro.net;

import com.tencent.qqlitepro.util.Log;

/**
 * QQMax 反馈与通知接口客户端。
 *
 * 协议要点（见《PROMPT_通知与反馈.md》）：
 *  - Base: https://qm.xtctoolkit.top/qqmax
 *  - 每个请求必须带 3 个头：X-QQMax-Key / X-QQMax-Ts（毫秒）/ X-QQMax-Nonce（一次性）
 *  - nonce 复用会 409 REPLAY；时间戳偏差 > 5 分钟会 400 TS_INVALID
 *  - 超时 10 秒；失败静默，不打扰用户
 */
public final class FeedbackApi {

    private static final String BASE = "https://qm.xtctoolkit.top/qqmax";
    /** 上报密钥（与服务端 .env 的 QQMAX_REPORT_KEY 一致） */
    private static final String KEY =
            "bab516299be0e575f710845598eb811c553ffa61441937b4";

    private static final int TIMEOUT_MS = 10000;
    /** 日志文件大小上限：2MB（服务端硬限制） */
    public static final int MAX_LOG_BYTES = 2 * 1024 * 1024;
    /** 日志文件最小体积：1KB（2026-11-14 新增，小于此值服务端拒绝） */
    public static final int MIN_LOG_BYTES = 1024;

    private static final java.security.SecureRandom RANDOM = new java.security.SecureRandom();
    private static final char[] NONCE_CHARS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789_-".toCharArray();

    /** 时钟偏差（毫秒），TS_INVALID 时用响应 Date 校准 */
    private static volatile long sClockOffsetMs = 0L;

    private FeedbackApi() {
    }

    private static String newNonce() {
        char[] buf = new char[24];
        for (int i = 0; i < buf.length; i++) {
            buf[i] = NONCE_CHARS[RANDOM.nextInt(NONCE_CHARS.length)];
        }
        return new String(buf);
    }

    private static void applyAuth(java.net.HttpURLConnection conn) throws Exception {
        conn.setRequestProperty("X-QQMax-Key", KEY);
        conn.setRequestProperty("X-QQMax-Ts",
                String.valueOf(System.currentTimeMillis() + sClockOffsetMs));
        conn.setRequestProperty("X-QQMax-Nonce", newNonce());
    }

    private static String get(String path) {
        java.net.HttpURLConnection conn = null;
        try {
            java.net.URL url = new java.net.URL(BASE + path);
            conn = (java.net.HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            applyAuth(conn);
            int code = conn.getResponseCode();
            java.io.InputStream is = (code >= 200 && code < 300)
                    ? conn.getInputStream() : conn.getErrorStream();
            String body = readAll(is);
            if (code >= 400) {
                handleClockSkew(code, body, conn);
                Log.w("反馈API: GET " + path + " -> HTTP " + code + " " + brief(body));
                return null;
            }
            return body;
        } catch (Throwable t) {
            Log.w("反馈API: GET " + path + " 失败 " + t);
            return null;
        } finally {
            if (conn != null) {
                try { conn.disconnect(); } catch (Throwable ignored) {}
            }
        }
    }

    /** DELETE 请求（精华取消用） */
    private static String delete(String path) {
        java.net.HttpURLConnection conn = null;
        try {
            java.net.URL url = new java.net.URL(BASE + path);
            conn = (java.net.HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("DELETE");
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            applyAuth(conn);
            int code = conn.getResponseCode();
            java.io.InputStream is = (code >= 200 && code < 300)
                    ? conn.getInputStream() : conn.getErrorStream();
            String body = readAll(is);
            if (code >= 400) {
                handleClockSkew(code, body, conn);
                Log.w("反馈API: DELETE " + path + " -> HTTP " + code + " " + brief(body));
                return null;
            }
            return body;
        } catch (Throwable t) {
            Log.w("反馈API: DELETE " + path + " 失败 " + t);
            return null;
        } finally {
            if (conn != null) {
                try { conn.disconnect(); } catch (Throwable ignored) {}
            }
        }
    }

    private static String postJson(String path, String json) {
        java.net.HttpURLConnection conn = null;
        try {
            java.net.URL url = new java.net.URL(BASE + path);
            conn = (java.net.HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            applyAuth(conn);
            byte[] data = json.getBytes("UTF-8");
            conn.setFixedLengthStreamingMode(data.length);
            java.io.OutputStream os = conn.getOutputStream();
            os.write(data); os.flush(); os.close();
            int code = conn.getResponseCode();
            java.io.InputStream is = (code >= 200 && code < 300)
                    ? conn.getInputStream() : conn.getErrorStream();
            String body = readAll(is);
            if (code >= 400) {
                handleClockSkew(code, body, conn);
                Log.w("反馈API: POST " + path + " -> HTTP " + code + " " + brief(body));
                /* 把服务端的错误信息带回给调用方（含限流提示） */
                return "HTTP_" + code + ":" + body;
            }
            return body;
        } catch (Throwable t) {
            Log.w("反馈API: POST " + path + " 失败 " + t);
            return null;
        } finally {
            if (conn != null) {
                try { conn.disconnect(); } catch (Throwable ignored) {}
            }
        }
    }

    private static void handleClockSkew(int code, String body, java.net.HttpURLConnection conn) {
        try {
            if (code == 400 && body != null && body.contains("TS_INVALID")) {
                long server = conn.getDate();
                if (server > 0) {
                    sClockOffsetMs = server - System.currentTimeMillis();
                    Log.i("反馈API: 时钟已校准 offset=" + sClockOffsetMs + "ms");
                }
            }
        } catch (Throwable ignored) {}
    }

    /* ===================== 群精华消息 ===================== */

    /** 精华消息条目（与服务端 group_essence_v2 对应） */
    public static class EssenceItem {
        public long id;
        public String groupId;
        public String msgId;
        public long msgSeq;
        public long msgTime;
        public int chatType;
        public int msgType;
        public int subType;
        public String sender;
        public String senderName;
        public String senderUid;
        public String elements;     // MsgElement 数组的 JSON 原文
        public String elementTypes;
        public String summary;
        public String content;
        public String markedBy;
        public String remark;
        public long createdAt;
    }

    /** 把消息对象序列化为精华请求体 */
    public static String buildEssenceBody(Object msgRecord, String groupId,
                                          String myUin, String remark) {
        try {
            org.json.JSONObject o = new org.json.JSONObject();
            o.put("groupId", groupId == null ? "" : groupId);
            o.put("msgId", essStr(essField(msgRecord, "msgId")));
            o.put("msgSeq", essLong(essField(msgRecord, "msgSeq")));
            o.put("msgTime", essLong(essField(msgRecord, "msgTime")));
            o.put("chatType", essInt(essField(msgRecord, "chatType")));
            o.put("msgType", essInt(essField(msgRecord, "msgType")));
            o.put("subType", essInt(essField(msgRecord, "subMsgType")));
            o.put("sender", essStr(essField(msgRecord, "senderUin")));
            o.put("senderName", essStr(essField(msgRecord, "sendNickName")));
            Object uidObj = essField(msgRecord, "senderUid");
            o.put("senderUid", uidObj == null ? "" : String.valueOf(uidObj));
            /* elements 原样序列化 */
            Object elems = essField(msgRecord, "elements");
            if (elems instanceof java.util.List) {
                com.google.gson.JsonArray arr = new com.google.gson.JsonArray();
                for (Object e : (java.util.List<?>) elems) {
                    try {
                        arr.add(new com.google.gson.Gson().toJsonTree(e));
                    } catch (Throwable ignored) {}
                }
                o.put("elements", new org.json.JSONArray(arr.toString()));
            }
            if (remark != null && !remark.isEmpty()) {
                o.put("remark", remark);
            }
            if (myUin != null && !myUin.isEmpty()) {
                o.put("by", myUin);
            }
            return o.toString();
        } catch (Throwable t) {
            Log.w("精华: 构建请求体失败 " + t);
            return null;
        }
    }

    /**
     * 设为精华（直接传字段，不再回头反射消息对象）。
     * 长按菜单在注入阶段就把所有字段提取好，点击时直接用。
     */
    public static String addEssenceDirect(String groupId, String msgId,
                                          long msgSeq, long msgTime,
                                          int chatType, int msgType, int subType,
                                          String senderUid, String senderName,
                                          Object elementsRaw,
                                          String myUin, String remark) {
        try {
            org.json.JSONObject o = new org.json.JSONObject();
            o.put("groupId", groupId == null ? "" : groupId);
            o.put("msgId", msgId == null ? "" : msgId);
            o.put("msgSeq", msgSeq);
            o.put("msgTime", msgTime);
            o.put("chatType", chatType <= 0 ? 2 : chatType);
            o.put("msgType", msgType <= 0 ? 9 : msgType);
            o.put("subType", subType);
            o.put("senderUid", senderUid == null ? "" : senderUid);
            o.put("senderName", senderName == null ? "" : senderName);
            /* elements 原样序列化 */
            if (elementsRaw instanceof java.util.List) {
                com.google.gson.JsonArray arr = new com.google.gson.JsonArray();
                for (Object e : (java.util.List<?>) elementsRaw) {
                    try {
                        arr.add(new com.google.gson.Gson().toJsonTree(e));
                    } catch (Throwable ignored) {}
                }
                o.put("elements", new org.json.JSONArray(arr.toString()));
            }
            if (remark != null && !remark.isEmpty()) {
                o.put("remark", remark);
            }
            if (myUin != null && !myUin.isEmpty()) {
                o.put("by", myUin);
            }
            String r = postJson("/api/essence", o.toString());
            if (r == null) {
                return "网络请求失败（无响应）";
            }
            /* postJson 失败时返回 "HTTP_code:{body}" 格式，这里解析出服务端原因 */
            if (r.startsWith("HTTP_")) {
                try {
                    int colon = r.indexOf(':');
                    String body = colon > 0 ? r.substring(colon + 1) : "";
                    org.json.JSONObject eo = new org.json.JSONObject(body);
                    String err = eo.optString("error", "");
                    String code = eo.optString("code", "");
                    long retry = eo.optLong("retryAfter", 0L);
                    if (!err.isEmpty()) {
                        if (retry > 0) {
                            err += "（请 " + retry + " 秒后再试）";
                        }
                        if (!code.isEmpty()) {
                            err += " [" + code + "]";
                        }
                        return err;
                    }
                } catch (Throwable ignored) {
                }
                return "请求被拒绝（" + r.substring(0, Math.min(r.length(), 60)) + "…）";
            }
            org.json.JSONObject resp = new org.json.JSONObject(r);
            if (resp.optBoolean("ok", false)) {
                return null;
            }
            String err = resp.optString("error", "未知错误");
            String code = resp.optString("code", "");
            long retry = resp.optLong("retryAfter", 0L);
            if (retry > 0) {
                err += "（请 " + retry + " 秒后再试）";
            }
            if (!code.isEmpty()) {
                err += " [" + code + "]";
            }
            return err;
        } catch (Throwable t) {
            Log.w("精华: addEssenceDirect 失败 " + t);
            return String.valueOf(t);
        }
    }

    /** 设为精华 */
    public static String addEssence(String groupId, Object msgRecord,
                                    String myUin, String remark) {
        try {
            String body = buildEssenceBody(msgRecord, groupId, myUin, remark);
            if (body == null) {
                return "构建请求失败";
            }
            String r = postJson("/api/essence", body);
            if (r == null) {
                return "网络请求失败";
            }
            org.json.JSONObject o = new org.json.JSONObject(r);
            if (o.optBoolean("ok", false)) {
                return null;   // 成功
            }
            String err = o.optString("error", "未知错误");
            String code = o.optString("code", "");
            if (!code.isEmpty()) {
                err += " (" + code + ")";
            }
            return err;
        } catch (Throwable t) {
            Log.w("精华: 设为精华失败 " + t);
            return String.valueOf(t);
        }
    }

    /** 获取群精华列表 */
    public static java.util.List<EssenceItem> listEssence(String groupId,
                                                          int limit,
                                                          Integer elementType) {
        java.util.ArrayList<EssenceItem> out = new java.util.ArrayList<>();
        try {
            StringBuilder url = new StringBuilder("/api/essence?groupId=")
                    .append(enc(groupId));
            if (limit > 0) {
                url.append("&limit=").append(limit);
            }
            if (elementType != null) {
                url.append("&elementType=").append(elementType.intValue());
            }
            String r = get(url.toString());
            if (r == null) {
                return out;
            }
            org.json.JSONObject o = new org.json.JSONObject(r);
            if (!o.optBoolean("ok", false)) {
                return out;
            }
            org.json.JSONArray items = o.optJSONArray("items");
            if (items == null) {
                return out;
            }
            for (int i = 0; i < items.length(); i++) {
                org.json.JSONObject it = items.optJSONObject(i);
                if (it == null) continue;
                EssenceItem e = new EssenceItem();
                e.id = it.optLong("id");
                e.groupId = it.optString("groupId");
                e.msgId = it.optString("msgId");
                e.msgSeq = it.optLong("msgSeq");
                e.msgTime = it.optLong("msgTime");
                e.chatType = it.optInt("chatType", 2);
                e.msgType = it.optInt("msgType", 9);
                e.subType = it.optInt("subType", 0);
                e.sender = it.optString("sender");
                e.senderName = it.optString("senderName");
                e.senderUid = it.optString("senderUid");
                e.elements = it.optString("elements");
                e.elementTypes = it.optString("elementTypes");
                e.summary = it.optString("summary");
                e.content = it.optString("content");
                e.markedBy = it.optString("markedBy");
                e.remark = it.optString("remark");
                e.createdAt = it.optLong("createdAt");
                out.add(e);
            }
        } catch (Throwable t) {
            Log.w("精华: 获取列表失败 " + t);
        }
        return out;
    }

    /** 判断某条消息是否为精华 */
    public static boolean isEssence(String groupId, String msgId) {
        try {
            String r = get("/api/essence/check?groupId=" + enc(groupId)
                    + "&msgId=" + enc(msgId));
            if (r == null) {
                return false;
            }
            org.json.JSONObject o = new org.json.JSONObject(r);
            return o.optBoolean("isEssence", false);
        } catch (Throwable t) {
            return false;
        }
    }

    /** 取消精华 @return null=成功 */
    public static String removeEssence(String groupId, String msgId) {
        try {
            String r = delete("/api/essence?groupId=" + enc(groupId)
                    + "&msgId=" + enc(msgId));
            if (r == null) {
                return "网络请求失败（无响应）";
            }
            if (r.startsWith("HTTP_")) {
                try {
                    int colon = r.indexOf(':');
                    String body = colon > 0 ? r.substring(colon + 1) : "";
                    org.json.JSONObject eo = new org.json.JSONObject(body);
                    String err = eo.optString("error", "");
                    long retry = eo.optLong("retryAfter", 0L);
                    if (!err.isEmpty()) {
                        if (retry > 0) {
                            err += "（请 " + retry + " 秒后再试）";
                        }
                        return err;
                    }
                } catch (Throwable ignored) {
                }
                return "请求被拒绝";
            }
            org.json.JSONObject o = new org.json.JSONObject(r);
            if (o.optBoolean("ok", false)) {
                return null;
            }
            return o.optString("error", "未知错误");
        } catch (Throwable t) {
            Log.w("精华: 取消失败 " + t);
            return String.valueOf(t);
        }
    }


    /* ============ 精华消息反射辅助（本地实现） ============ */

    static Object essField(Object o, String name) {
        if (o == null || name == null) {
            return null;
        }
        for (Class<?> c = o.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                java.lang.reflect.Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(o);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    static String essStr(Object v) {
        if (v == null) {
            return "";
        }
        if (v instanceof Number) {
            long l = ((Number) v).longValue();
            if (l > 0) {
                return String.valueOf(l);
            }
            return "";
        }
        String s = String.valueOf(v);
        return "null".equals(s) ? "" : s;
    }

    static long essLong(Object v) {
        if (v instanceof Number) {
            return ((Number) v).longValue();
        }
        if (v instanceof String) {
            try {
                return Long.parseLong(((String) v).trim());
            } catch (Throwable ignored) {
            }
        }
        return 0L;
    }

    static int essInt(Object v) {
        return (int) essLong(v);
    }

    /* ===================== 群聊分享 ===================== */

    /**
     * 获取群加群链接（服务端生成）。
     *   GET /api/group/link?groupId=群号
     *
     * @return joinUrl；失败返回 null
     */
    public static String fetchGroupJoinUrl(String groupId) {
        try {
            if (groupId == null || groupId.trim().isEmpty()) {
                return null;
            }
            String r = get("/api/group/link?groupId=" + enc(groupId.trim()));
            if (r == null) {
                return null;
            }
            org.json.JSONObject o = new org.json.JSONObject(r);
            if (!o.optBoolean("ok", true)) {
                Log.w("群链接: 服务端返回失败 " + brief(r));
            }
            String url = o.optString("joinUrl", "");
            if (url == null || url.trim().isEmpty()) {
                /* 兼容其它字段名 */
                url = o.optString("url", "");
            }
            return (url == null || url.trim().isEmpty()) ? null : url.trim();
        } catch (Throwable t) {
            Log.w("群链接: 请求异常 " + t);
            return null;
        }
    }

    /* ===================== 通知 ===================== */

    public static int fetchUnread(String qq) {
        try {
            String r = get("/api/notifications/unread?qq=" + enc(qq));
            if (r == null) return -1;
            return new org.json.JSONObject(r).optInt("unread", 0);
        } catch (Throwable t) {
            return -1;
        }
    }

    public static class Notice {
        public String id;
        public String category;
        public String categoryLabel;
        public String title;
        public String content;
        public String refId;
        public boolean read;
        public long createdAt;
        /** 附件（服务端通知可带文件） */
        public String fileId;
        public String fileName;
        public long fileSize;
        public String downloadUrl;
        public boolean hasFile() {
            return downloadUrl != null && !downloadUrl.trim().isEmpty();
        }
        @Override public String toString() { return title == null ? "" : title; }
    }

    public static java.util.List<Notice> fetchList(String qq, boolean unreadOnly, int page) {
        try {
            StringBuilder path = new StringBuilder("/api/notifications?qq=")
                    .append(enc(qq)).append("&page=").append(page).append("&pageSize=20");
            if (unreadOnly) path.append("&unread=1");
            String r = get(path.toString());
            if (r == null) return null;
            org.json.JSONArray arr = new org.json.JSONObject(r).optJSONArray("items");
            java.util.ArrayList<Notice> out = new java.util.ArrayList<>();
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    org.json.JSONObject it = arr.optJSONObject(i);
                    if (it == null) continue;
                    Notice n = new Notice();
                    n.id = it.optString("id");
                    n.category = it.optString("category");
                    n.categoryLabel = it.optString("categoryLabel");
                    n.title = it.optString("title");
                    n.content = it.optString("content");
                    n.refId = it.optString("refId");
                    n.read = it.optBoolean("read", false);
                    n.createdAt = it.optLong("createdAt", 0L);
                    /* 附件字段 */
                    org.json.JSONObject f = it.optJSONObject("file");
                    if (f != null) {
                        n.fileId = f.optString("id", "");
                        n.fileName = f.optString("name", "");
                        n.fileSize = f.optLong("size", 0L);
                        n.downloadUrl = f.optString("downloadUrl", "");
                    }
                    out.add(n);
                }
            }
            return out;
        } catch (Throwable t) {
            return null;
        }
    }

    public static boolean markRead(String id, String qq) {
        try {
            org.json.JSONObject body = new org.json.JSONObject();
            body.put("qq", qq);
            return postJson("/api/notifications/" + enc(id) + "/read", body.toString()) != null;
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean markAllRead(String qq) {
        try {
            org.json.JSONObject body = new org.json.JSONObject();
            body.put("qq", qq);
            return postJson("/api/notifications/read-all", body.toString()) != null;
        } catch (Throwable t) {
            return false;
        }
    }

    /* ===================== 人机验证 ===================== */

    /* ===================== 反馈 ===================== */

    public static class FbType {
        public String value;
        public String label;
        @Override public String toString() { return label == null ? value : label; }
    }

    public static java.util.List<FbType> getTypes() {
        try {
            String r = get("/api/feedback/types");
            if (r == null) return null;
            org.json.JSONArray arr = new org.json.JSONObject(r).optJSONArray("types");
            java.util.ArrayList<FbType> out = new java.util.ArrayList<>();
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    org.json.JSONObject it = arr.optJSONObject(i);
                    if (it == null) continue;
                    FbType t = new FbType();
                    t.value = it.optString("value");
                    t.label = it.optString("label");
                    out.add(t);
                }
            }
            return out.isEmpty() ? null : out;
        } catch (Throwable t) {
            return null;
        }
    }

    public static class SubmitResult {
        public boolean ok;
        public String id;
        public String error;
    }

    /**
     * 提交反馈（2026-11-14 协议）：
     *  - qq 必填且必须是已上报用户
     *  - nickname 不传（服务端按用户库自动回填，传错反而被拒）
     *  - 人机验证已移除，无验证字段
     */
    public static SubmitResult submit(String qq, String type,
                                      String content, String contact, String version,
                                      byte[] logBytes, String logName) {
        SubmitResult res = new SubmitResult();
        java.net.HttpURLConnection conn = null;
        try {
            java.net.URL url = new java.net.URL(BASE + "/api/feedback");
            conn = (java.net.HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setDoOutput(true);
            applyAuth(conn);

            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            final String boundary = "----QQMax" + System.currentTimeMillis();

            if (logBytes != null && logBytes.length > 0) {
                conn.setRequestProperty("Content-Type",
                        "multipart/form-data; boundary=" + boundary);
                /*
                 * 日志内容摘要：服务端可用它做服务端级去重，
                 * 也能校验传输过程是否被篡改（防中间人）。
                 */
                try {
                    java.security.MessageDigest md =
                            java.security.MessageDigest.getInstance("SHA-256");
                    byte[] d = md.digest(logBytes);
                    StringBuilder sb2 = new StringBuilder(d.length * 2);
                    for (byte b : d) {
                        sb2.append(String.format("%02x", b));
                    }
                    conn.setRequestProperty("X-Log-Sha256", sb2.toString());
                } catch (Throwable ignored) {
                }
                writeField(bos, boundary, "qq", qq);
                writeField(bos, boundary, "type", type);
                writeField(bos, boundary, "content", content);
                writeField(bos, boundary, "contact", contact);
                writeField(bos, boundary, "version", version);
                /* 人机验证（一次性挑战，服务端会重算 HMAC 比对） */
                bos.write(("--" + boundary + "\r\n").getBytes("UTF-8"));
                /* 上传时保留原始文件名（便于服务端/管理员区分来源） */
                String fname = (logName == null || logName.trim().isEmpty())
                        ? "qqmax_log.txt" : logName.trim();
                fname = fname.replace('\"', '_').replace('\r', '_').replace('\n', '_');
                bos.write(("Content-Disposition: form-data; name=\"log\"; "
                        + "filename=\"" + fname + "\"\r\n").getBytes("UTF-8"));
                bos.write("Content-Type: text/plain; charset=utf-8\r\n\r\n".getBytes("UTF-8"));
                bos.write(logBytes);
                bos.write("\r\n".getBytes("UTF-8"));
                bos.write(("--" + boundary + "--\r\n").getBytes("UTF-8"));
            } else {
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                org.json.JSONObject o = new org.json.JSONObject();
                o.put("qq", qq == null ? "" : qq);
                o.put("type", type);
                o.put("content", content == null ? "" : content);
                if (contact != null && !contact.isEmpty()) o.put("contact", contact);
                if (version != null && !version.isEmpty()) o.put("version", version);
                /* 人机验证字段 */
                bos.write(o.toString().getBytes("UTF-8"));
            }

            byte[] data = bos.toByteArray();
            conn.setFixedLengthStreamingMode(data.length);
            java.io.OutputStream os = conn.getOutputStream();
            os.write(data); os.flush(); os.close();

            int code = conn.getResponseCode();
            java.io.InputStream is = (code >= 200 && code < 300)
                    ? conn.getInputStream() : conn.getErrorStream();
            String body = readAll(is);
            if (code >= 200 && code < 300) {
                res.ok = true;
                try { res.id = new org.json.JSONObject(body).optString("id"); }
                catch (Throwable ignored) {}
                return res;
            }
            handleClockSkew(code, body, conn);
            res.error = friendlyError(code, body);
            Log.w("反馈API: 提交失败 HTTP " + code + " " + brief(body));
            return res;
        } catch (Throwable t) {
            Log.w("反馈API: 提交异常 " + t);
            res.error = "网络异常，请稍后重试";
            return res;
        } finally {
            if (conn != null) {
                try { conn.disconnect(); } catch (Throwable ignored) {}
            }
        }
    }

    private static void writeField(java.io.ByteArrayOutputStream bos, String boundary,
                                   String name, String value) throws Exception {
        bos.write(("--" + boundary + "\r\n").getBytes("UTF-8"));
        bos.write(("Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n")
                .getBytes("UTF-8"));
        bos.write((value == null ? "" : value).getBytes("UTF-8"));
        bos.write("\r\n".getBytes("UTF-8"));
    }

    private static String friendlyError(int code, String body) {
        try {
            if (body != null) {
                if (body.contains("FILE_TOO_SMALL")) return "日志文件太小（至少 1 KB）";
                if (body.contains("USER_NOT_FOUND")) return "USER_NOT_FOUND";
                if (body.contains("USER_MISMATCH")) return "USER_MISMATCH";
                if (body.contains("DAILY_LIMIT_EXCEEDED")) return "今日反馈次数已用完，明天再试";
                if (body.contains("BAD_EXT")) return "日志文件必须是 .txt";
                if (body.contains("BAD_CONTENT")) return "日志不是纯文本，请换 UTF-8 编码的 .txt";
                if (body.contains("FILE_TOO_LARGE")) return "日志超过 2MB，请截取后再传";
                if (body.contains("BAD_TYPE")) return "反馈类型无效，请重新选择";
                if (body.contains("BAD_QQ")) return "QQ 号格式不正确";
                if (body.contains("RATE_LIMITED")) return "提交太频繁，请 1 分钟后再试";
                if (body.contains("REPLAY")) return "请求重复，请重试";
                if (body.contains("TS_INVALID")) return "设备时间不准，请校准后重试";
                if (body.contains("CAPTCHA_LOCKED")) return "验证失败次数过多，请 10 分钟后再试";
                if (body.contains("CAPTCHA_FAILED")) {
                    if (body.contains("MISSING_FIELDS")) return "验证信息不完整，请重新验证";
                    if (body.contains("NOT_CONFIGURED")) return "服务端未配置验证，请联系管理员";
                    if (body.contains("REPLAY")) return "验证已失效，请重新验证";
                    if (body.contains("BAD_RESPONSE")) return "验证异常，请稍后重试";
                    if (body.contains("NETWORK")) return "验证服务不可达，请稍后重试";
                    if (body.contains("REJECTED")) return "验证未通过，请重新验证";
                    return "人机验证未通过，请重新验证";
                }
            }
            if (code == 401) return "鉴权失败，请联系开发者";
            if (code == 413) return "文件太大";
        } catch (Throwable ignored) {}
        return "提交失败（HTTP " + code + "）";
    }

    static String enc(String s) {
        try {
            return java.net.URLEncoder.encode(s == null ? "" : s, "UTF-8");
        } catch (Throwable ignored) {
            return s == null ? "" : s;
        }
    }

    private static String readAll(java.io.InputStream is) {
        if (is == null) return "";
        try {
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) > 0) {
                bos.write(buf, 0, n);
                if (bos.size() > 262144) break;
            }
            is.close();
            return new String(bos.toByteArray(), "UTF-8");
        } catch (Throwable ignored) {
            return "";
        }
    }

    /* ===================== 内测资格申请 ===================== */

    /**
     * 内测版本（对应服务端 beta_versions）。
     *
     * 字段语义见《PROMPT_内测接入.md》：
     *  - status：open 可申请 / closed 已结束（draft 不返回给客户端）
     *  - allowApply：false 表示暂停接受申请
     *  - myApplication：null = 没申请过
     */
    public static class BetaVersion {
        public String id;
        public String version;
        public String title;
        public String description;
        public String status;
        public boolean allowApply;
        public long publishedAt;
        public long createdAt;
        public boolean hasFile;
        /** 我的申请状态：null 表示未申请 */
        public String myStatus;
        /** 驳回理由 */
        public String myNote;

        public boolean isOpen() {
            return "open".equals(status);
        }

        public boolean isClosed() {
            return "closed".equals(status);
        }

        /** 已申请且待审核 */
        public boolean isPending() {
            return "pending".equals(myStatus);
        }

        /** 已获得资格 */
        public boolean isApproved() {
            return "approved".equals(myStatus);
        }

        /** 被驳回 */
        public boolean isRejected() {
            return "rejected".equals(myStatus);
        }

        /**
         * 是否应显示「申请内测」按钮。
         * 规则（文档「申请前置条件」）：
         *   open + allowApply + (未申请过 或 被驳回)
         * 已 pending / approved 一律不显示。
         */
        public boolean canApply() {
            if (!isOpen() || !allowApply) {
                return false;
            }
            return myStatus == null || myStatus.isEmpty() || isRejected();
        }

        /** 是否应显示「取消申请」按钮：仅 pending 可取消 */
        public boolean canCancel() {
            return isPending();
        }
    }

    /** 我的申请记录（对应服务端 beta_applications） */
    public static class BetaApplication {
        public String versionId;
        public String version;
        public String title;
        /** 该版本当前状态，可能已 closed */
        public String versionStatus;
        public String status;      // pending / approved / rejected
        public String reviewNote;  // 驳回理由
        public long appliedAt;
        public long reviewedAt;    // 0 = 未审核

        public boolean isPending() {
            return "pending".equals(status);
        }

        public boolean isApproved() {
            return "approved".equals(status);
        }

        public boolean isRejected() {
            return "rejected".equals(status);
        }
    }

    /**
     * 内测包通知（对应 beta_packages 发布后推送的通知）。
     *
     * 文档要点：同一版本可有多个包（beta1/beta2/fix1…），
     * 每条包通知独立一条，refId 都是 versionId，内含 file。
     */
    public static class BetaPackage {
        /** 通知 id */
        public String noticeId;
        /** 所属版本 id（通知 refId） */
        public String versionId;
        public String title;
        public String content;
        /** 内测包批次标识，从 content 的「内测包：xxx」解析 */
        public String label;
        /** 附件文件名 */
        public String fileName;
        public long fileSize;
        public String downloadUrl;
        public long createdAt;
        public boolean read;

        public boolean hasFile() {
            return downloadUrl != null && !downloadUrl.trim().isEmpty();
        }
    }

    /**
     * 从内测包通知的 content 里解析批次标识。
     *
     * 服务端固定格式（文档「content 的固定格式」）：
     *   版本：v1.2.4 · 版本标题
     *   内测包：beta1
     *   安装包：app-beta1.apk（5.0 MB）
     *
     * @return 批次标识，解析不到返回 ""
     */
    public static String parseBetaLabel(String content) {
        if (content == null || content.isEmpty()) {
            return "";
        }
        try {
            String[] lines = content.split("\n");
            for (String raw : lines) {
                String line = raw.trim();
                int idx = line.indexOf("内测包：");
                if (idx < 0) {
                    idx = line.indexOf("内测包:");
                }
                if (idx >= 0) {
                    String v = line.substring(idx + 4).trim();
                    if (!v.isEmpty()) {
                        return v;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    /**
     * 拉取某版本的全部内测包（按时间倒序）。
     *
     * 服务端没有专门的包列表接口，按文档「用 refId 聚合到版本」：
     *   /api/notifications 里筛 category=beta && refId=versionId && file != null
     *
     * 通知接口不支持按 refId 过滤（实测忽略该参数），所以这里拉多页后本地筛。
     *
     * @return null 表示请求失败
     */
    public static java.util.List<BetaPackage> listBetaPackages(String qq, String versionId) {
        try {
            java.util.ArrayList<BetaPackage> out = new java.util.ArrayList<>();
            String vid = versionId == null ? "" : versionId.trim();
            for (int page = 1; page <= 5; page++) {
                String r = get("/api/notifications?qq=" + enc(qq)
                        + "&page=" + page + "&pageSize=20");
                if (r == null) {
                    return page == 1 ? null : out;
                }
                org.json.JSONObject o = new org.json.JSONObject(r);
                if (!o.optBoolean("ok", false)) {
                    return page == 1 ? null : out;
                }
                org.json.JSONArray items = o.optJSONArray("items");
                if (items == null || items.length() == 0) {
                    break;
                }
                for (int i = 0; i < items.length(); i++) {
                    org.json.JSONObject it = items.optJSONObject(i);
                    if (it == null) continue;
                    if (!"beta".equals(it.optString("category", ""))) continue;
                    if (!vid.isEmpty() && !vid.equals(it.optString("refId", ""))) continue;
                    org.json.JSONObject f = it.optJSONObject("file");
                    if (f == null || f.isNull("downloadUrl")) continue;
                    BetaPackage p = new BetaPackage();
                    p.noticeId = it.optString("id", "");
                    p.versionId = it.optString("refId", "");
                    p.title = it.optString("title", "");
                    p.content = it.optString("content", "");
                    p.label = parseBetaLabel(p.content);
                    p.fileName = f.optString("name", "");
                    p.fileSize = f.optLong("size", 0L);
                    p.downloadUrl = f.optString("downloadUrl", "");
                    p.createdAt = it.optLong("createdAt", 0L);
                    p.read = it.optBoolean("read", false);
                    out.add(p);
                }
                if (items.length() < 20) {
                    break;
                }
            }
            /* 新的在前 */
            java.util.Collections.sort(out, new java.util.Comparator<BetaPackage>() {
                @Override
                public int compare(BetaPackage a, BetaPackage b) {
                    return Long.compare(b.createdAt, a.createdAt);
                }
            });
            return out;
        } catch (Throwable t) {
            Log.w("内测: 获取内测包失败 " + t);
            return null;
        }
    }

    /**
     * 拉取某版本相关的全部内测通知（含"资格已通过/未通过"等无附件通知）。
     *
     * @return null 表示请求失败
     */
    public static java.util.List<Notice> listBetaNotices(String qq, String versionId) {
        try {
            java.util.ArrayList<Notice> out = new java.util.ArrayList<>();
            String vid = versionId == null ? "" : versionId.trim();
            for (int page = 1; page <= 5; page++) {
                String r = get("/api/notifications?qq=" + enc(qq)
                        + "&page=" + page + "&pageSize=20");
                if (r == null) {
                    return page == 1 ? null : out;
                }
                org.json.JSONObject o = new org.json.JSONObject(r);
                if (!o.optBoolean("ok", false)) {
                    return page == 1 ? null : out;
                }
                org.json.JSONArray items = o.optJSONArray("items");
                if (items == null || items.length() == 0) {
                    break;
                }
                for (int i = 0; i < items.length(); i++) {
                    org.json.JSONObject it = items.optJSONObject(i);
                    if (it == null) continue;
                    if (!"beta".equals(it.optString("category", ""))) continue;
                    if (!vid.isEmpty() && !vid.equals(it.optString("refId", ""))) continue;
                    Notice n = new Notice();
                    n.id = it.optString("id");
                    n.category = it.optString("category");
                    n.categoryLabel = it.optString("categoryLabel");
                    n.title = it.optString("title");
                    n.content = it.optString("content");
                    n.refId = it.optString("refId");
                    n.read = it.optBoolean("read", false);
                    n.createdAt = it.optLong("createdAt", 0L);
                    org.json.JSONObject f = it.optJSONObject("file");
                    if (f != null) {
                        n.fileId = f.optString("id", "");
                        n.fileName = f.optString("name", "");
                        n.fileSize = f.optLong("size", 0L);
                        n.downloadUrl = f.optString("downloadUrl", "");
                    }
                    out.add(n);
                }
                if (items.length() < 20) {
                    break;
                }
            }
            java.util.Collections.sort(out, new java.util.Comparator<Notice>() {
                @Override
                public int compare(Notice a, Notice b) {
                    return Long.compare(b.createdAt, a.createdAt);
                }
            });
            return out;
        } catch (Throwable t) {
            Log.w("内测: 获取内测通知失败 " + t);
            return null;
        }
    }

    /**
     * 退出内测（提交一条退出申请反馈）。
     *
     * 服务端说明：已 approved 的申请不能通过 DELETE /api/beta/apply 取消
     * （返回 NOT_PENDING「只能取消待审核的申请」），也没有专门接口；
     * 文档里「资格代表管理员的审核结果，取消需走后台流程」。
     * 所以这里用反馈通道提交退出请求，由管理员在后台移除。
     *
     * @return null = 提交成功；否则为错误文案
     */
    public static String requestLeaveBeta(String qq, String version, String versionId) {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("【申请退出内测】\n");
            sb.append("版本：").append(version == null ? "" : version);
            if (versionId != null && !versionId.isEmpty()) {
                sb.append("（").append(versionId).append("）");
            }
            sb.append("\nQQ：").append(qq == null ? "" : qq);
            sb.append("\n\n请管理员将我从该版本的内测组移除，谢谢。");
            SubmitResult r = submit(qq, "other", sb.toString(), "", "", null, null);
            if (r == null) {
                return "提交失败（无响应）";
            }
            if (r.ok) {
                return null;
            }
            return r.error == null || r.error.isEmpty() ? "提交失败" : r.error;
        } catch (Throwable t) {
            Log.w("内测: 退出申请失败 " + t);
            return String.valueOf(t);
        }
    }

    /** 内测状态的中文标签（供 UI 直接用） */
    public static String betaStatusLabel(BetaVersion v) {
        if (v == null) {
            return "";
        }
        if (v.isClosed()) {
            return "已结束";
        }
        if (v.isApproved()) {
            return "已获得资格";
        }
        if (v.isPending()) {
            return "审核中";
        }
        if (v.isRejected()) {
            return "未通过";
        }
        if (!v.allowApply) {
            return "暂停申请";
        }
        return "可申请";
    }

    /**
     * 从 postJson 的返回值里解析出可读错误。
     *
     * postJson 失败时返回 "HTTP_code:{body}"，成功时返回 JSON 本体。
     * @return null = 成功；否则为给用户看的错误文案
     */
    private static String betaParseError(String r, String okField) {
        if (r == null) {
            return "网络请求失败（无响应）";
        }
        try {
            if (r.startsWith("HTTP_")) {
                int colon = r.indexOf(':');
                String body = colon > 0 ? r.substring(colon + 1) : "";
                org.json.JSONObject eo = new org.json.JSONObject(body);
                String err = eo.optString("error", "");
                String code = eo.optString("code", "");
                long retry = eo.optLong("retryAfter", 0L);
                if (!err.isEmpty()) {
                    if (retry > 0) {
                        err += "（请 " + retry + " 秒后再试）";
                    }
                    return err;
                }
                return "请求被拒绝（HTTP " + r.substring(5, Math.max(5, colon)) + "）";
            }
            org.json.JSONObject o = new org.json.JSONObject(r);
            if (okField == null || o.optBoolean("ok", false)) {
                return null;
            }
            String err = o.optString("error", "未知错误");
            String code = o.optString("code", "");
            if (!code.isEmpty()) {
                err += " [" + code + "]";
            }
            return err;
        } catch (Throwable t) {
            return "响应解析失败";
        }
    }

    /**
     * 获取可申请的内测版本列表（服务端已按发布时间降序）。
     *
     * @return null 表示请求失败（与"空列表"区分开）
     */
    public static java.util.List<BetaVersion> listBetaVersions(String qq) {
        try {
            String r = get("/api/beta/versions?qq=" + enc(qq));
            if (r == null) {
                return null;
            }
            org.json.JSONObject o = new org.json.JSONObject(r);
            if (!o.optBoolean("ok", false)) {
                return null;
            }
            org.json.JSONArray items = o.optJSONArray("items");
            java.util.ArrayList<BetaVersion> out = new java.util.ArrayList<>();
            if (items == null) {
                return out;
            }
            for (int i = 0; i < items.length(); i++) {
                org.json.JSONObject it = items.optJSONObject(i);
                if (it == null) continue;
                BetaVersion v = new BetaVersion();
                v.id = it.optString("id", "");
                v.version = it.optString("version", "");
                v.title = it.optString("title", "");
                v.description = it.optString("description", "");
                v.status = it.optString("status", "");
                v.allowApply = it.optBoolean("allowApply", false);
                v.publishedAt = it.optLong("publishedAt", 0L);
                v.createdAt = it.optLong("createdAt", 0L);
                v.hasFile = it.optBoolean("hasFile", false);
                org.json.JSONObject my = it.optJSONObject("myApplication");
                if (my != null && !my.isNull("status")) {
                    v.myStatus = my.optString("status", "");
                    v.myNote = my.optString("note", "");
                }
                out.add(v);
            }
            return out;
        } catch (Throwable t) {
            Log.w("内测: 获取版本列表失败 " + t);
            return null;
        }
    }

    /**
     * 申请内测资格。
     * @return null = 成功；否则为错误文案
     */
    public static String applyBeta(String qq, String versionId, String reason) {
        try {
            org.json.JSONObject body = new org.json.JSONObject();
            body.put("qq", qq == null ? "" : qq);
            body.put("versionId", versionId == null ? "" : versionId);
            if (reason != null && !reason.trim().isEmpty()) {
                /* 文档限制 ≤500 字 */
                String rs = reason.trim();
                if (rs.length() > 500) {
                    rs = rs.substring(0, 500);
                }
                body.put("reason", rs);
            }
            String r = postJson("/api/beta/apply", body.toString());
            return betaParseError(r, null);
        } catch (Throwable t) {
            Log.w("内测: 申请失败 " + t);
            return String.valueOf(t);
        }
    }

    /**
     * 取消内测申请（仅 pending 可取消）。
     * @return null = 成功；否则为错误文案
     */
    public static String cancelBetaApply(String qq, String versionId) {
        try {
            String r = delete("/api/beta/apply?qq=" + enc(qq)
                    + "&versionId=" + enc(versionId));
            return betaParseError(r, null);
        } catch (Throwable t) {
            Log.w("内测: 取消申请失败 " + t);
            return String.valueOf(t);
        }
    }

    /**
     * 我的申请记录。
     * @return null 表示请求失败
     */
    public static java.util.List<BetaApplication> listMyBeta(String qq) {
        try {
            String r = get("/api/beta/my?qq=" + enc(qq));
            if (r == null) {
                return null;
            }
            org.json.JSONObject o = new org.json.JSONObject(r);
            if (!o.optBoolean("ok", false)) {
                return null;
            }
            org.json.JSONArray items = o.optJSONArray("items");
            java.util.ArrayList<BetaApplication> out = new java.util.ArrayList<>();
            if (items == null) {
                return out;
            }
            for (int i = 0; i < items.length(); i++) {
                org.json.JSONObject it = items.optJSONObject(i);
                if (it == null) continue;
                BetaApplication a = new BetaApplication();
                a.versionId = it.optString("versionId", "");
                a.version = it.optString("version", "");
                a.title = it.optString("title", "");
                a.versionStatus = it.optString("versionStatus", "");
                a.status = it.optString("status", "");
                a.reviewNote = it.optString("reviewNote", "");
                a.appliedAt = it.optLong("appliedAt", 0L);
                a.reviewedAt = it.optLong("reviewedAt", 0L);
                out.add(a);
            }
            return out;
        } catch (Throwable t) {
            Log.w("内测: 获取我的申请失败 " + t);
            return null;
        }
    }

    private static String brief(String s) {
        if (s == null) return "null";
        String one = s.replace('\n', ' ').trim();
        return one.length() > 160 ? one.substring(0, 160) + "…" : one;
    }

    /* ===================== 极验 GT4 人机验证 ===================== */

    /**
     * 极验初始化配置（服务端下发）。
     */
    public static class GtConfig {
        /** 极验 captchaId（服务端配置） */
        public String captchaId = "";
        /** 展示形态：bind（手动触发）/ popup / float 等 */
        public String product = "bind";
        /** 语言：zh / en 等 */
        public String language = "zh";
        /** gt4.js 的加载地址 */
        public String scriptUrl = "https://static.geetest.com/v4/gt4.js";
    }

    /**
     * 极验验证成功后的 4 个值。
     *
     * 这 4 个值必须**原样**提交给服务端二次校验，绝不篡改。
     */
    public static class GtResult {
        /** 一次性流水号 */
        public String lotNumber = "";
        /** 加密输出 */
        public String captchaOutput = "";
        /** 通过令牌 */
        public String passToken = "";
        /** 生成时间 */
        public String genTime = "";
    }

    /**
     * 查询某条消息的精华「设置者」。
     *
     * 用于长按菜单判断「能不能取消」：
     *   只有 markedBy == 自己 QQ 号时才允许取消，
     *   否则会越权删掉别人设的精华。
     *
     * 实现：复用 /api/essence 列表接口按 msgId 匹配，
     * 比再开一个服务端端点更省事，且列表里就带 markedBy。
     *
     * @return null = 查询失败 或 不是精华；" " = 是精华但 markedBy 为空；
     *         否则为 markedBy 原文
     */
    public static String essenceMarkedBy(String groupId, String msgId) {
        try {
            if (groupId == null || groupId.isEmpty()
                    || msgId == null || msgId.isEmpty()) {
                return null;
            }
            String r = get("/api/essence?groupId=" + enc(groupId) + "&limit=200");
            if (r == null) {
                return null;
            }
            org.json.JSONObject o = new org.json.JSONObject(r);
            if (!o.optBoolean("ok", false)) {
                return null;
            }
            org.json.JSONArray items = o.optJSONArray("items");
            if (items == null) {
                return null;
            }
            for (int i = 0; i < items.length(); i++) {
                org.json.JSONObject it = items.optJSONObject(i);
                if (it == null) continue;
                if (!msgId.equals(it.optString("msgId"))) continue;
                String by = it.optString("markedBy", "");
                return by == null || by.trim().isEmpty() ? " " : by.trim();
            }
            return null;   /* 不在列表里 = 不是精华 */
        } catch (Throwable t) {
            Log.w("精华: 查询设置者失败 " + t);
            return null;
        }
    }
}
