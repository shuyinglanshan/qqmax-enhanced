package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.webkit.CookieManager;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 统一 CK 获取器（整合 + 修复读不到 CK）。
 *
 * ===== 为什么原来读不到 =====
 *
 * WebLoginUI 原来只从 android.webkit.CookieManager 里读
 * qun.qq.com / qinfo.clt.qq.com 等域名的 cookie。
 * 但实际环境里：
 *
 *   1) WebView 的 CookieManager 和宿主自己的 cookie 存储是**两套**
 *      —— QQ 的 WebView 用了自定义 CookieStore，
 *      CookieManager.getCookie() 经常返回 null 或只有部分字段。
 *   2) 登录成功后 skey 可能落在 ptlogin2 之外的其他域名，
 *      枚举固定域名必然漏。
 *   3) 部分 ROM 的 WebView 实现把第三方 cookie 隔离，
 *      setAcceptThirdPartyCookies 也救不回来。
 *
 * ===== 更可靠的来源：宿主自己的票据中心 =====
 *
 * 逆向 M2.5 确认 mqq.manager.TicketManager 提供：
 *     getSkey(String uin)                          -> skey
 *     getPskey(String uin, String domain)          -> p_skey
 *     getPt4Token(String uin, String domain)       -> pt4_token
 *     getVkey(String uin)                          -> vkey
 *     getStweb(String uin)                         -> stweb
 *     getSuperkey(String uin)                      -> superkey
 *     getRealSkey(String uin)                      -> skey（不带前缀）
 *
 * 这些是 QQ 登录态里**已经存在**的票据，不需要抓包、
 * 不需要 WebView、也不依赖用户再扫码一次。
 * 把它们拼成标准 cookie 串就是可用的 CK。
 *
 * ===== 策略 =====
 *
 *   1) 优先从 TicketManager 取（最可靠）
 *   2) 取不到的字段再补 CookieManager（兜底）
 *   3) 两路都空 → 才让用户扫码
 */
public final class CkHarvester {

    private CkHarvester() {
    }

    /** 需要向 TicketManager 请求 p_skey 的域名（qun / qinfo 两个最关键） */
    private static final String[] PSKEY_DOMAINS = {
            "qun.qq.com", "qinfo.clt.qq.com", "qq.com", "ptlogin2.qq.com"
    };

    /** 结果 */
    public static final class Result {
        public String uin;
        public String ck;
        /** 命中来源：ticket / cookie / none */
        public String source = "none";
        /** 拿到了哪些关键字段 */
        public String fields = "";
        public String error;

        public boolean ok() {
            return ck != null && !ck.isEmpty() && uin != null && !uin.isEmpty();
        }
    }

    /**
     * 采集当前登录账号的 CK。
     *
     * 全程同步，调用方应在后台线程执行。
     */
    public static Result harvest() {
        Result out = new Result();
        try {
            String uin = selfUin();
            if (uin == null || uin.isEmpty()) {
                out.error = "取不到当前登录 QQ 号";
                return out;
            }
            out.uin = uin;

            LinkedHashMap<String, String> map = new LinkedHashMap<String, String>();
            /* 1) 宿主票据中心（主力） */
            collectFromTickets(uin, map);
            boolean fromTicket = !map.isEmpty();

            /* 2) CookieManager 兜底补齐 */
            collectFromCookies(map);

            if (map.isEmpty()) {
                out.source = "none";
                out.error = "未取到任何票据";
                return out;
            }

            /* 3) 关键字段校验 */
            StringBuilder fields = new StringBuilder();
            boolean hasTicketField = false;
            for (String key : new String[]{"skey", "p_skey", "pt4_token",
                    "vkey", "stweb", "superkey"}) {
                if (map.containsKey(key)) {
                    if (fields.length() > 0) fields.append(',');
                    fields.append(key);
                    hasTicketField = true;
                }
            }
            out.fields = fields.toString();
            if (!hasTicketField) {
                out.error = "有 cookie 但没有登录票据字段";
                out.source = "cookie";
                return out;
            }

            /* 4) uin 归一（o0 前缀去掉） */
            String normUin = normalizeUin(uin);
            map.put("uin", normUin);

            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, String> e : map.entrySet()) {
                if (sb.length() > 0) sb.append("; ");
                sb.append(e.getKey()).append('=').append(e.getValue());
            }
            out.ck = sb.toString();
            out.source = fromTicket ? "ticket" : "cookie";
            return out;
        } catch (Throwable t) {
            out.error = String.valueOf(t);
            return out;
        }
    }

    // ---------------------------------------------------------------- 票据中心

    private static void collectFromTickets(String uin, Map<String, String> map) {
        try {
            Object tm = ticketManager();
            if (tm == null) {
                Kernel.log("[CK] TicketManager 不可用");
                return;
            }
            Class<?> c = tm.getClass();

            putIf(map, "skey", callStr(c, tm, "getSkey", uin));
            putIf(map, "skey", callStr(c, tm, "getRealSkey", uin));
            putIf(map, "vkey", callStr(c, tm, "getVkey", uin));
            putIf(map, "stweb", callStr(c, tm, "getStweb", uin));
            putIf(map, "superkey", callStr(c, tm, "getSuperkey", uin));

            /* p_skey / pt4_token 需要域名参数 */
            for (String domain : PSKEY_DOMAINS) {
                String ps = callStr(c, tm, "getPskey", uin, domain);
                if (ps != null && !ps.isEmpty()) {
                    putIf(map, "p_skey", ps);
                    break;
                }
                String pt4 = callStr(c, tm, "getPt4Token", uin, domain);
                if (pt4 != null && !pt4.isEmpty()) {
                    putIf(map, "pt4_token", pt4);
                }
            }
        } catch (Throwable t) {
            Kernel.log("[CK] 取票据失败: " + t);
        }
    }

    /** 反射调用返回 String 的方法，任意参数组合都试一遍 */
    private static String callStr(Class<?> cls, Object recv, String name, String... args) {
        try {
            for (Method m : cls.getMethods()) {
                if (!name.equals(m.getName())) {
                    continue;
                }
                Class<?>[] ps = m.getParameterTypes();
                if (ps.length != args.length) {
                    continue;
                }
                boolean ok = true;
                for (Class<?> p : ps) {
                    if (p != String.class) {
                        ok = false;
                        break;
                    }
                }
                if (!ok) {
                    continue;
                }
                m.setAccessible(true);
                Object r = m.invoke(recv, (Object[]) args);
                if (r instanceof String) {
                    String s = (String) r;
                    if (!s.isEmpty()) {
                        return s;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** 取 mqq.manager.TicketManager（从 AppRuntime） */
    private static Object ticketManager() {
        try {
            Class<?> mq = HostCl.c("mqq.app.MobileQQ");
            Object app = null;
            for (Method m : mq.getMethods()) {
                if ("sMobileQQ".equals(m.getName()) && m.getParameterTypes().length == 0) {
                    continue;
                }
            }
            try {
                java.lang.reflect.Field f = mq.getField("sMobileQQ");
                app = f.get(null);
            } catch (Throwable ignored) {
            }
            if (app == null) {
                for (Method m : mq.getMethods()) {
                    if ("peekAppRuntime".equals(m.getName())
                            && m.getParameterTypes().length == 0) {
                        m.setAccessible(true);
                        app = m.invoke(null);
                        break;
                    }
                }
            }
            if (app == null) {
                return null;
            }
            Method get = null;
            for (Method m : app.getClass().getMethods()) {
                if ("getManager".equals(m.getName())
                        && m.getParameterTypes().length == 1
                        && m.getParameterTypes()[0] == int.class) {
                    get = m;
                    break;
                }
            }
            if (get == null) {
                return null;
            }
            get.setAccessible(true);
            /* TicketManager 的 managerId 在 AppRuntime 里是常量，
             * 通常为 6（TicketManager）。逐个试 1..20 找可用的。 */
            for (int id = 1; id <= 20; id++) {
                try {
                    Object v = get.invoke(app, Integer.valueOf(id));
                    if (v != null && v.getClass().getName().contains("TicketManager")) {
                        return v;
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable t) {
            Kernel.log("[CK] 取 TicketManager 失败: " + t);
        }
        return null;
    }

    // ---------------------------------------------------------------- Cookie 兜底

    private static void collectFromCookies(Map<String, String> map) {
        try {
            CookieManager cm = CookieManager.getInstance();
            for (String url : new String[]{
                    "https://qun.qq.com", "https://qinfo.clt.qq.com",
                    "https://qq.com", "https://ptlogin2.qq.com",
                    "https://graph.qq.com", "https://qzone.qq.com"}) {
                String c = null;
                try {
                    c = cm.getCookie(url);
                } catch (Throwable ignored) {
                }
                if (c == null || c.isEmpty()) {
                    continue;
                }
                for (String part : c.split(";")) {
                    int eq = part.indexOf('=');
                    if (eq <= 0) {
                        continue;
                    }
                    String k = part.substring(0, eq).trim();
                    String v = part.substring(eq + 1).trim();
                    if (k.isEmpty() || v.isEmpty()) {
                        continue;
                    }
                    if (!map.containsKey(k)) {
                        map.put(k, v);
                    }
                }
            }
        } catch (Throwable t) {
            Kernel.log("[CK] 读 CookieManager 失败: " + t);
        }
    }

    // ---------------------------------------------------------------- 工具

    private static void putIf(Map<String, String> map, String key, String val) {
        if (val == null || val.isEmpty()) {
            return;
        }
        if (!map.containsKey(key)) {
            map.put(key, val);
        }
    }

    /** o0xxxx / 纯数字 → 纯数字 */
    public static String normalizeUin(String uin) {
        if (uin == null) {
            return "";
        }
        String s = uin.trim();
        if (s.startsWith("o") && s.length() > 1) {
            s = s.substring(1);
        }
        if (s.startsWith("0") && s.length() > 1) {
            s = s.substring(1);
        }
        return s;
    }

    /** 取当前登录 QQ 号 */
    public static String selfUin() {
        try {
            String s = com.tencent.qqlitepro.http.QqKernel.selfUin();
            if (s != null && s.matches("\\d{5,12}")) {
                return s;
            }
        } catch (Throwable ignored) {
        }
        try {
            Class<?> mq = HostCl.c("mqq.app.MobileQQ");
            java.lang.reflect.Field f = mq.getField("sMobileQQ");
            Object app = f.get(null);
            if (app != null) {
                for (Method m : app.getClass().getMethods()) {
                    if ("getCurrentUin".equals(m.getName())
                            && m.getParameterTypes().length == 0) {
                        m.setAccessible(true);
                        Object v = m.invoke(app);
                        if (v instanceof String) {
                            String s = normalizeUin((String) v);
                            if (s.matches("\\d{5,12}")) {
                                return s;
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    /**
     * 采集并写入 WebAccounts（供各功能共用）。
     *
     * @return true 表示成功写入
     */
    public static boolean harvestAndSave() {
        Result r = harvest();
        Kernel.log("[CK] 采集结果 source=" + r.source + " fields=" + r.fields
                + (r.error == null ? "" : (" error=" + r.error)));
        if (!r.ok()) {
            return false;
        }
        try {
            WebAccounts.upsert(r.uin, r.ck);
            WebAccounts.setActive(r.uin);
            Kernel.log("[CK] 已保存并启用账号 ****" + WebAccounts.tail4(r.uin));
            return true;
        } catch (Throwable t) {
            Kernel.log("[CK] 保存失败: " + t);
            return false;
        }
    }

    /** 当前 CK 状态摘要（给设置页显示） */
    public static String statusText() {
        try {
            String uin = WebAccounts.activeUin();
            if (uin == null || uin.isEmpty()) {
                return "未获取";
            }
            String ck = WebAccounts.activeCk();
            if (ck == null || ck.isEmpty()) {
                return "账号 ****" + WebAccounts.tail4(uin) + "（CK 为空）";
            }
            return "已获取 · 账号 ****" + WebAccounts.tail4(uin)
                    + " · " + ck.length() + " 字符";
        } catch (Throwable t) {
            return "读取失败";
        }
    }
}
