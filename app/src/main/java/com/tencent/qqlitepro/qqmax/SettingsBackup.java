package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import java.io.File;
import java.io.FileOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;

/**
 * 设置导出 / 导入（需求：JSON / XML 保留）。
 *
 * ===== 为什么需要 =====
 *
 * 模块有 40+ 个配置项（AI、气泡、各项开关、临时会话白名单…）。
 * 换机、重装、排查问题时手工重配一遍很痛苦。
 *
 * ===== 格式 =====
 *
 *   JSON（默认，推荐）
 *     {
 *       "version": 1,
 *       "exportedAt": 1765156160000,
 *       "data": { "summary_url": "https://...", ... }
 *     }
 *
 *   XML（兼容旧版本 / 手工编辑友好）
 *     <?xml version="1.0" encoding="utf-8"?>
 *     <qqmax version="1">
 *       <item key="summary_url">https://...</item>
 *       ...
 *     </qqmax>
 *
 * ===== 保存位置 =====
 *
 *   /sdcard/QQMax增强/backup/qqmax_settings_<时间戳>.json
 *   /sdcard/QQMax增强/backup/qqmax_settings_<时间戳>.xml
 *
 * ===== 导入策略 =====
 *
 * 默认「覆盖」（导入的键直接覆盖本地）。
 * 不删除本地独有的键 —— 万一备份是旧版本、少了新功能的键，
 * 那些新键应保留默认值而不是被清空。
 */
public final class SettingsBackup {

    private SettingsBackup() {
    }

    public static final String KEY = "settings_backup";

    private static final String DIR = "/sdcard/QQMax增强/backup";
    private static final int FORMAT_VERSION = 1;

    /**
     * 需要导出的 SharedPreferences 名称。
     *
     * 与 util.Config 用的是同一个 pref 文件（配置都在这里）。
     * 额外带上临时会话的登记表，因为它同样属于"用户数据"。
     */
    private static final String[] PREF_NAMES = {
            /*
             * 第一个必须与 util.Config.PREFS 一致 —— 那是模块的**主配置**，
             * 所有开关、AI 配置、气泡参数都在里面。
             * （Config.java:88 → PREFS = "antirecall_settings"）
             */
            "antirecall_settings",
            "qqmax_config",
            "qqmax_session_restore"
    };

    /** 结果 */
    public static final class Result {
        public boolean ok;
        public String path;
        public int count;
        public String error;
    }

    // ---------------------------------------------------------------- 导出

    public static Result exportJson(Context ctx) {
        return export(ctx, true);
    }

    public static Result exportXml(Context ctx) {
        return export(ctx, false);
    }

    private static Result export(Context ctx, boolean json) {
        Result r = new Result();
        try {
            Map<String, Object> all = collect(ctx);
            r.count = all.size();
            File dir = new File(DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            String name = "qqmax_settings_"
                    + new java.text.SimpleDateFormat("yyyyMMdd_HHmmss",
                            java.util.Locale.US).format(new java.util.Date())
                    + (json ? ".json" : ".xml");
            File out = new File(dir, name);
            StringBuilder sb = new StringBuilder();
            if (json) {
                JSONObject root = new JSONObject();
                root.put("version", FORMAT_VERSION);
                root.put("exportedAt", System.currentTimeMillis());
                JSONObject data = new JSONObject();
                for (Map.Entry<String, Object> e : all.entrySet()) {
                    data.put(e.getKey(), e.getValue());
                }
                root.put("data", data);
                sb.append(root.toString(2));
            } else {
                sb.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n");
                sb.append("<qqmax version=\"").append(FORMAT_VERSION).append("\">\n");
                for (Map.Entry<String, Object> e : all.entrySet()) {
                    sb.append("  <item key=\"")
                            .append(xmlEscape(e.getKey()))
                            .append("\" type=\"")
                            .append(typeOf(e.getValue()))
                            .append("\">")
                            .append(xmlEscape(String.valueOf(e.getValue())))
                            .append("</item>\n");
                }
                sb.append("</qqmax>\n");
            }
            FileOutputStream fos = new FileOutputStream(out);
            fos.write(sb.toString().getBytes("UTF-8"));
            fos.close();
            r.ok = true;
            r.path = out.getAbsolutePath();
            Kernel.log("[设置备份] 导出 " + r.count + " 项 -> " + r.path);
        } catch (Throwable t) {
            r.error = String.valueOf(t);
            Kernel.log("[设置备份] 导出失败: " + t);
        }
        return r;
    }

    // ---------------------------------------------------------------- 导入

    public static Result importFrom(Context ctx, String path) {
        Result r = new Result();
        try {
            File f = new File(path);
            if (!f.exists() || !f.isFile()) {
                r.error = "文件不存在";
                return r;
            }
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            InputStream is = new java.io.FileInputStream(f);
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) > 0) {
                bos.write(buf, 0, n);
            }
            is.close();
            String body = new String(bos.toByteArray(), "UTF-8");

            Map<String, String> kv = new TreeMap<String, String>();
            if (path.toLowerCase().endsWith(".json")) {
                parseJson(body, kv);
            } else {
                parseXml(body, kv);
            }
            if (kv.isEmpty()) {
                r.error = "没有解析到任何配置项";
                return r;
            }
            int applied = apply(ctx, kv);
            r.ok = true;
            r.count = applied;
            r.path = path;
            Kernel.log("[设置备份] 导入 " + applied + " 项 <- " + path);
        } catch (Throwable t) {
            r.error = String.valueOf(t);
            Kernel.log("[设置备份] 导入失败: " + t);
        }
        return r;
    }

    // ---------------------------------------------------------------- 内部

    /** 汇总所有配置项 */
    private static Map<String, Object> collect(Context ctx) {
        Map<String, Object> out = new TreeMap<String, Object>();
        for (String name : PREF_NAMES) {
            try {
                SharedPreferences sp = ctx.getSharedPreferences(name, Context.MODE_PRIVATE);
                for (Map.Entry<String, ?> e : sp.getAll().entrySet()) {
                    if (e.getKey() == null || e.getValue() == null) {
                        continue;
                    }
                    /* 用 "pref/key" 前缀区分来源，导入时按前缀写回 */
                    out.put(name + "/" + e.getKey(), e.getValue());
                }
            } catch (Throwable ignored) {
            }
        }
        return out;
    }

    private static void parseJson(String body, Map<String, String> kv) throws Exception {
        JSONObject root = new JSONObject(body);
        JSONObject data = root.optJSONObject("data");
        if (data == null) {
            data = root;
        }
        Iterator<String> it = data.keys();
        while (it.hasNext()) {
            String k = it.next();
            Object v = data.opt(k);
            if (v != null && !"data".equals(k) && !"version".equals(k)
                    && !"exportedAt".equals(k)) {
                kv.put(k, String.valueOf(v));
            }
        }
    }

    private static void parseXml(String body, Map<String, String> kv) throws Exception {
        /*
         * 用最小正则解析而不是引 javax.xml：Android 上虽然能用，
         * 但 XML 只有一层 item、结构极简，正则足够且不引入依赖。
         */
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(
                "<item\\s+key=\"([^\"]*)\"\\s+type=\"([^\"]*)\">([^<]*)</item>");
        java.util.regex.Matcher m = p.matcher(body);
        while (m.find()) {
            String key = xmlUnescape(m.group(1));
            String val = xmlUnescape(m.group(3));
            kv.put(key, val);
        }
    }

    /** 把解析出的 kv 写回 SharedPreferences */
    private static int apply(Context ctx, Map<String, String> kv) {
        int applied = 0;
        for (Map.Entry<String, String> e : kv.entrySet()) {
            String full = e.getKey();
            String val = e.getValue();
            int slash = full.indexOf('/');
            String prefName;
            String key;
            if (slash > 0) {
                prefName = full.substring(0, slash);
                key = full.substring(slash + 1);
            } else {
                /* 没有前缀：写到主配置 */
                prefName = "antirecall_settings";
                key = full;
            }
            try {
                SharedPreferences sp = ctx.getSharedPreferences(prefName, Context.MODE_PRIVATE);
                Object cur = sp.getAll().get(key);
                SharedPreferences.Editor ed = sp.edit();
                /*
                 * 按原值的类型写回：SharedPreferences 的类型必须一致，
                 * 否则 getBoolean 读 int 会 ClassCastException。
                 */
                if (cur instanceof Boolean) {
                    ed.putBoolean(key, "true".equalsIgnoreCase(val)
                            || "1".equals(val));
                } else if (cur instanceof Integer) {
                    ed.putInt(key, Integer.parseInt(val));
                } else if (cur instanceof Long) {
                    ed.putLong(key, Long.parseLong(val));
                } else if (cur instanceof Float) {
                    ed.putFloat(key, Float.parseFloat(val));
                } else {
                    ed.putString(key, val);
                }
                ed.apply();
                applied++;
            } catch (Throwable t) {
                Kernel.log("[设置备份] 写入失败 key=" + full + " : " + t);
            }
        }
        try {
            com.tencent.qqlitepro.util.Config.reloadForce(ctx);
        } catch (Throwable ignored) {
        }
        return applied;
    }

    private static String typeOf(Object v) {
        if (v instanceof Boolean) return "bool";
        if (v instanceof Integer) return "int";
        if (v instanceof Long) return "long";
        if (v instanceof Float) return "float";
        return "string";
    }

    private static String xmlEscape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private static String xmlUnescape(String s) {
        if (s == null) return "";
        return s.replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&amp;", "&");
    }

    // ---------------------------------------------------------------- UI

    public static void show(final Context ctx) {
        final android.app.Dialog dialog = new android.app.Dialog(ctx);
        dialog.requestWindowFeature(1);

        android.widget.LinearLayout root = new android.widget.LinearLayout(ctx);
        root.setOrientation(android.widget.LinearLayout.VERTICAL);
        root.setBackgroundColor(StdUi.BG);

        android.widget.LinearLayout bar = new android.widget.LinearLayout(ctx);
        bar.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        bar.setGravity(android.view.Gravity.CENTER_VERTICAL);
        bar.setPadding(StdUi.dp(ctx, 16), StdUi.dp(ctx, 12),
                StdUi.dp(ctx, 10), StdUi.dp(ctx, 8));
        android.widget.TextView title = new android.widget.TextView(ctx);
        title.setText("设置备份");
        title.setTextColor(StdUi.TITLE);
        title.setTextSize(16f);
        bar.addView(title, new android.widget.LinearLayout.LayoutParams(0, -2, 1f));
        android.widget.TextView close = new android.widget.TextView(ctx);
        close.setText("关闭");
        close.setTextColor(StdUi.ACCENT);
        close.setTextSize(12f);
        close.setPadding(StdUi.dp(ctx, 8), StdUi.dp(ctx, 4),
                StdUi.dp(ctx, 8), StdUi.dp(ctx, 4));
        close.setClickable(true);
        close.setOnClickListener(new android.view.View.OnClickListener() {
            @Override public void onClick(android.view.View v) { dialog.dismiss(); }
        });
        bar.addView(close);
        root.addView(bar);

        android.widget.ScrollView sv = new android.widget.ScrollView(ctx);
        final android.widget.LinearLayout body = new android.widget.LinearLayout(ctx);
        body.setOrientation(android.widget.LinearLayout.VERTICAL);
        body.setPadding(StdUi.dp(ctx, 16), 0, StdUi.dp(ctx, 16), StdUi.dp(ctx, 16));
        sv.addView(body, new android.widget.LinearLayout.LayoutParams(-1, -2));
        root.addView(sv, new android.widget.LinearLayout.LayoutParams(-1, 0, 1f));

        final android.widget.TextView status = new android.widget.TextView(ctx);
        status.setText("导出目录：" + DIR);
        status.setTextColor(StdUi.HINT);
        status.setTextSize(10f);
        status.setLineSpacing(0, 1.25f);
        status.setPadding(0, StdUi.dp(ctx, 8), 0, 0);
        body.addView(status);

        body.addView(StdUi.section(ctx, "导出"));
        body.addView(item(ctx, "导出为 JSON", "推荐格式，体积小、兼容好", new Runnable() {
            @Override public void run() {
                Result r = exportJson(ctx);
                status.setText(r.ok
                        ? ("已导出 " + r.count + " 项\n" + r.path)
                        : ("导出失败：" + r.error));
            }
        }, status));
        body.addView(item(ctx, "导出为 XML", "可手工编辑，兼容旧版本", new Runnable() {
            @Override public void run() {
                Result r = exportXml(ctx);
                status.setText(r.ok
                        ? ("已导出 " + r.count + " 项\n" + r.path)
                        : ("导出失败：" + r.error));
            }
        }, status));

        body.addView(StdUi.section(ctx, "导入"));
        body.addView(item(ctx, "导入设置", "选择 backup 目录里的 .json / .xml", new Runnable() {
            @Override public void run() {
                pickAndImport(ctx, status);
            }
        }, status));

        body.addView(note(ctx, "导入只覆盖备份里存在的键；\n"
                + "备份里没有的新功能配置会保留当前值。\n"
                + "导入后建议重启 QQ 使所有开关完全生效。"));

        dialog.setContentView(root);
        if (dialog.getWindow() != null) {
            android.view.WindowManager.LayoutParams a = dialog.getWindow().getAttributes();
            a.width = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
            a.height = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
            dialog.getWindow().setAttributes(a);
            dialog.getWindow().setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(StdUi.BG));
        }
        dialog.show();
    }

    private static android.view.View item(Context ctx, String title, String sub,
                                          final Runnable onClick,
                                          final android.widget.TextView status) {
        android.widget.LinearLayout row = new android.widget.LinearLayout(ctx);
        row.setOrientation(android.widget.LinearLayout.VERTICAL);
        android.graphics.drawable.GradientDrawable bg =
                new android.graphics.drawable.GradientDrawable();
        bg.setColor(StdUi.CARD);
        bg.setCornerRadius(StdUi.dp(ctx, 10));
        row.setBackground(bg);
        row.setPadding(StdUi.dp(ctx, 10), StdUi.dp(ctx, 9),
                StdUi.dp(ctx, 10), StdUi.dp(ctx, 9));
        android.widget.LinearLayout.LayoutParams lp =
                new android.widget.LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = StdUi.dp(ctx, 6);
        row.setLayoutParams(lp);

        android.widget.TextView t = new android.widget.TextView(ctx);
        t.setText(title);
        t.setTextColor(StdUi.TITLE);
        t.setTextSize(13f);
        row.addView(t);

        android.widget.TextView s = new android.widget.TextView(ctx);
        s.setText(sub);
        s.setTextColor(StdUi.HINT);
        s.setTextSize(10f);
        row.addView(s);

        row.setClickable(true);
        row.setOnClickListener(new android.view.View.OnClickListener() {
            @Override public void onClick(android.view.View v) {
                onClick.run();
            }
        });
        return row;
    }

    /** 列出 backup 目录下的文件供选择 */
    private static void pickAndImport(final Context ctx, final android.widget.TextView status) {
        try {
            File dir = new File(DIR);
            File[] list = dir.listFiles();
            if (list == null || list.length == 0) {
                status.setText("目录里没有备份文件：\n" + DIR);
                return;
            }
            final java.util.List<File> files = new java.util.ArrayList<File>();
            for (File f : list) {
                if (f != null && f.isFile()) {
                    String n = f.getName().toLowerCase();
                    if (n.endsWith(".json") || n.endsWith(".xml")) {
                        files.add(f);
                    }
                }
            }
            if (files.isEmpty()) {
                status.setText("没有 .json / .xml 备份文件");
                return;
            }
            String[] names = new String[files.size()];
            for (int i = 0; i < files.size(); i++) {
                names[i] = files.get(i).getName();
            }
            new android.app.AlertDialog.Builder(ctx)
                    .setTitle("选择备份文件")
                    .setItems(names, new android.content.DialogInterface.OnClickListener() {
                        @Override public void onClick(android.content.DialogInterface d, int which) {
                            Result r = importFrom(ctx, files.get(which).getAbsolutePath());
                            status.setText(r.ok
                                    ? ("已导入 " + r.count + " 项，建议重启 QQ")
                                    : ("导入失败：" + r.error));
                        }
                    })
                    .setNegativeButton("取消", null)
                    .show();
        } catch (Throwable t) {
            status.setText("读取目录失败：" + t);
        }
    }

    private static android.widget.TextView note(Context ctx, String s) {
        android.widget.TextView t = new android.widget.TextView(ctx);
        t.setText(s);
        t.setTextColor(StdUi.HINT);
        t.setTextSize(10f);
        t.setLineSpacing(0, 1.25f);
        t.setPadding(0, StdUi.dp(ctx, 6), 0, 0);
        return t;
    }
}
