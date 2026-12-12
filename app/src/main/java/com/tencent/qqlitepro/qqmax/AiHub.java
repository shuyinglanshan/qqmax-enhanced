package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * AI 功能统一页（需求：把所有 AI 相关能力整合到一个新界面）。
 *
 * ===== 整合前的问题 =====
 *
 * AI 能力分散在三处：
 *   · 「消息与回复」页 → AI 总结设置（URL / apikey / 风格 / 测试）
 *   · 长按菜单 → AI 总结
 *   · 关键词回复 / 自动回复里也各有一份 AI 开关
 *
 * 用户要改一个模型、或者想给指定会话单独配 AI，得在三个页面之间来回跳。
 *
 * ===== 本页结构 =====
 *
 *   ┌ AI 功能 ───────────────────────────┐
 *   │ 服务配置                             │
 *   │   请求地址 / API 密钥 / 模型         │
 *   │   [保存] [测试]                      │
 *   │                                      │
 *   │ 作用会话（新增，需求点）             │
 *   │   ○ 全部会话                         │
 *   │   ○ 仅指定会话  → 选择会话           │
 *   │                                      │
 *   │ AI 能力                              │
 *   │   总结 / 回复 / 关键词 AI / 自动回复  │
 *   │                                      │
 *   │ 生成历史                             │
 *   └──────────────────────────────────────┘
 *
 * ===== 「作用会话」的意义 =====
 *
 * 原来 AI 是对所有会话生效的。有些用户只想让 AI 在某个群里帮忙，
 * 别的会话保持原样。这个开关把作用范围收窄：
 *   · 全部会话：行为与之前完全一致
 *   · 仅指定会话：只有选中的 peerUid 才会触发 AI
 * 选择结果存进 Cfg，由 AiGate 在触发前判断。
 */
public final class AiHub {

    private AiHub() {
    }

    /* ---- 作用会话的配置键 ---- */
    public static final String KEY_SCOPE_MODE = "ai_scope_mode";
    public static final String KEY_SCOPE_LIST = "ai_scope_list";
    /** 0 = 全部会话，1 = 仅指定会话 */
    public static final int SCOPE_ALL = 0;
    public static final int SCOPE_SELECTED = 1;

    public static boolean enabled() {
        try {
            return Cfg.getBool("ai_hub", true);
        } catch (Throwable t) {
            return true;
        }
    }

    /** 当前作用模式 */
    public static int scopeMode() {
        try {
            return Cfg.getInt(KEY_SCOPE_MODE, SCOPE_ALL);
        } catch (Throwable t) {
            return SCOPE_ALL;
        }
    }

    /** 指定会话列表（peerUid，用 \n 分隔存 Cfg） */
    public static List<String> scopeList() {
        List<String> out = new ArrayList<String>();
        try {
            String raw = Cfg.getString(KEY_SCOPE_LIST, "");
            if (raw == null || raw.isEmpty()) {
                return out;
            }
            for (String s : raw.split("\n")) {
                if (s != null && !s.trim().isEmpty()) {
                    out.add(s.trim());
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    /**
     * 判断某个会话是否允许触发 AI。
     *
     * 这是所有 AI 能力（总结 / 回复 / 关键词 / 自动回复）的统一闸门，
     * 在各自 hook 触发前调用一次即可。
     *
     * ===== 严格模式（维护要求）=====
     *
     * 选了「仅指定会话」但一个都没选 → **全部不生效**。
     *
     * 上一版这里返回 true（视为全部），本意是"避免用户误操作后 AI 完全失效"，
     * 但语义上是错的：用户选择「仅指定会话」就意味着要收窄范围，
     * 列表为空时正确行为就是"没有任何会话满足条件"。
     * 返回 true 会让 AI 在**所有**会话里生效，与用户的明确意图相反。
     */
    public static boolean allows(String peerUid) {
        if (!enabled()) {
            return false;
        }
        if (scopeMode() == SCOPE_ALL) {
            return true;
        }
        /* 仅指定会话模式：列表为空 → 谁都不生效 */
        if (peerUid == null || peerUid.isEmpty()) {
            return false;
        }
        List<String> list = scopeList();
        if (list.isEmpty()) {
            return false;
        }
        for (String s : list) {
            if (s.equals(peerUid) || s.equalsIgnoreCase(peerUid)) {
                return true;
            }
        }
        return false;
    }

    public static void saveScope(int mode, List<String> list) {
        try {
            java.util.Map<String, Object> patch = new java.util.HashMap<String, Object>();
            patch.put(KEY_SCOPE_MODE, Integer.valueOf(mode));
            StringBuilder sb = new StringBuilder();
            if (list != null) {
                for (String s : list) {
                    if (s == null || s.trim().isEmpty()) {
                        continue;
                    }
                    if (sb.length() > 0) {
                        sb.append('\n');
                    }
                    sb.append(s.trim());
                }
            }
            patch.put(KEY_SCOPE_LIST, sb.toString());
            Cfg.saveAll(patch);
        } catch (Throwable t) {
            Kernel.log("[AI] 保存作用会话失败: " + t);
        }
    }

    // ---------------------------------------------------------------- UI

    public static void show(final Context ctx) {
        final android.app.Dialog dialog = new android.app.Dialog(ctx);
        dialog.requestWindowFeature(1);

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(StdUi.BG);

        /* 标题栏 */
        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(StdUi.dp(ctx, 16), StdUi.dp(ctx, 12),
                StdUi.dp(ctx, 10), StdUi.dp(ctx, 8));
        TextView title = new TextView(ctx);
        title.setText("AI 功能");
        title.setTextColor(StdUi.TITLE);
        title.setTextSize(16f);
        bar.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView close = new TextView(ctx);
        close.setText("关闭");
        close.setTextColor(StdUi.ACCENT);
        close.setTextSize(12f);
        close.setGravity(Gravity.CENTER);
        close.setPadding(StdUi.dp(ctx, 8), StdUi.dp(ctx, 4),
                StdUi.dp(ctx, 8), StdUi.dp(ctx, 4));
        close.setClickable(true);
        close.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        bar.addView(close);
        root.addView(bar);

        ScrollView sv = new ScrollView(ctx);
        sv.setFillViewport(true);
        final LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(StdUi.dp(ctx, 16), 0, StdUi.dp(ctx, 16), StdUi.dp(ctx, 16));
        sv.addView(body, new LinearLayout.LayoutParams(-1, -2));
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

        dialog.setContentView(BackNav.wrap(ctx, root, new Runnable() {
            @Override public void run() { dialog.dismiss(); }
        }));
        if (dialog.getWindow() != null) {
            android.view.WindowManager.LayoutParams a = dialog.getWindow().getAttributes();
            a.width = ViewGroup.LayoutParams.MATCH_PARENT;
            a.height = ViewGroup.LayoutParams.MATCH_PARENT;
            dialog.getWindow().setAttributes(a);
            dialog.getWindow().setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(StdUi.BG));
        }
        dialog.show();

        render(ctx, body, dialog);
    }

    private static void render(final Context ctx, final LinearLayout body,
                               final android.app.Dialog dialog) {
        body.removeAllViews();

        /* ==================== 1. 服务配置 ==================== */
        body.addView(StdUi.section(ctx, "服务配置"));

        final EditText urlEdit = edit(ctx, "请求地址（OpenAI 兼容）",
                com.tencent.qqlitepro.util.Config.summaryUrl(ctx));
        body.addView(urlEdit);
        final EditText keyEdit = edit(ctx, "API 密钥",
                com.tencent.qqlitepro.util.Config.summaryApiKey(ctx));
        body.addView(keyEdit);
        final EditText modelEdit = edit(ctx, "模型名，如 gpt-4o-mini",
                com.tencent.qqlitepro.util.Config.summaryModel(ctx));
        body.addView(modelEdit);

        /*
         * ===== 模型列表一键获取（需求 5）=====
         *
         * OpenAI 兼容服务都有 GET /v1/models 接口：
         *   { "data": [ {"id": "gpt-4o-mini"}, ... ] }
         *
         * 点「获取模型」→ 拉列表 → 弹选择框 → 选中即写进「模型名」输入框。
         * 省得用户手打模型名（容易拼错，尤其是带版本后缀的那些）。
         */
        LinearLayout modelRow = new LinearLayout(ctx);
        modelRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams mrlp = new LinearLayout.LayoutParams(-1, -2);
        mrlp.topMargin = StdUi.dp(ctx, 6);
        modelRow.setLayoutParams(mrlp);

        final TextView fetchBtn = btn(ctx, "获取模型列表", false);
        fetchBtn.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        modelRow.addView(fetchBtn);

        final TextView defaultBtn = btn(ctx, "设为默认", false);
        LinearLayout.LayoutParams dblp = new LinearLayout.LayoutParams(0, -2, 1f);
        dblp.leftMargin = StdUi.dp(ctx, 6);
        defaultBtn.setLayoutParams(dblp);
        modelRow.addView(defaultBtn);
        body.addView(modelRow);

        final TextView modelStatus = new TextView(ctx);
        modelStatus.setText("");
        modelStatus.setTextColor(StdUi.HINT);
        modelStatus.setTextSize(10f);
        modelStatus.setLineSpacing(0, 1.2f);
        modelStatus.setPadding(0, StdUi.dp(ctx, 4), 0, 0);
        body.addView(modelStatus);

        fetchBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                modelStatus.setText("拉取中…");
                final String u = text(urlEdit);
                final String k = text(keyEdit);
                new Thread(new Runnable() {
                    @Override public void run() {
                        final List<String> models = fetchModels(u, k);
                        final String err = models.isEmpty() ? "没有取到模型列表" : null;
                        new android.os.Handler(android.os.Looper.getMainLooper())
                                .post(new Runnable() {
                                    @Override public void run() {
                                        if (models.isEmpty()) {
                                            modelStatus.setText(err
                                                    + "（检查地址与密钥，或手填模型名）");
                                            return;
                                        }
                                        modelStatus.setText("取到 " + models.size() + " 个模型");
                                        pickModel(ctx, models, new Pick() {
                                            @Override public void onPick(String id) {
                                                modelEdit.setText(id);
                                                modelStatus.setText("已选择：" + id
                                                        + "（记得点「保存」）");
                                            }
                                        });
                                    }
                                });
                    }
                }, "qqmax-models").start();
            }
        });

        defaultBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String cur = text(modelEdit);
                if (cur.isEmpty()) {
                    modelStatus.setText("先选一个模型");
                    return;
                }
                /*
                 * 「设为默认」= 把当前模型名写入 summary_model 并立即保存。
                 * 之后所有 AI 功能（总结 / 回复 / 建议）都会用这个模型。
                 */
                try {
                    java.util.Map<String, Object> patch =
                            new java.util.HashMap<String, Object>();
                    patch.put("summary_url", text(urlEdit));
                    patch.put("summary_api_key", text(keyEdit));
                    patch.put("summary_model", cur);
                    Cfg.saveAll(patch);
                    com.tencent.qqlitepro.util.Config.reloadForce(ctx);
                    modelStatus.setText("已设为默认模型：" + cur);
                    Kernel.log("[AI] 默认模型设为 " + cur);
                } catch (Throwable t) {
                    modelStatus.setText("保存失败：" + t);
                }
            }
        });

        final TextView testOut = new TextView(ctx);
        testOut.setText("");
        testOut.setTextColor(StdUi.HINT);
        testOut.setTextSize(10f);
        testOut.setPadding(0, StdUi.dp(ctx, 4), 0, StdUi.dp(ctx, 2));
        testOut.setMaxLines(4);
        body.addView(testOut);

        LinearLayout saveRow = new LinearLayout(ctx);
        saveRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams srlp = new LinearLayout.LayoutParams(-1, -2);
        srlp.topMargin = StdUi.dp(ctx, 6);
        saveRow.setLayoutParams(srlp);

        TextView saveBtn = btn(ctx, "保存", true);
        saveBtn.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    java.util.Map<String, Object> patch =
                            new java.util.HashMap<String, Object>();
                    patch.put("summary_url", text(urlEdit));
                    patch.put("summary_api_key", text(keyEdit));
                    patch.put("summary_model", text(modelEdit));
                    Cfg.saveAll(patch);
                    com.tencent.qqlitepro.util.Config.reloadForce(ctx);
                    Kernel.toast(ctx, "已保存");
                    testOut.setText("已保存配置");
                } catch (Throwable t) {
                    testOut.setText("保存失败：" + t);
                }
            }
        });
        saveRow.addView(saveBtn);

        TextView testBtn = btn(ctx, "测试", false);
        LinearLayout.LayoutParams tblp = new LinearLayout.LayoutParams(0, -2, 1f);
        tblp.leftMargin = StdUi.dp(ctx, 6);
        testBtn.setLayoutParams(tblp);
        testBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                testOut.setText("测试中…");
                final String u = text(urlEdit);
                final String k = text(keyEdit);
                final String m = text(modelEdit);
                new Thread(new Runnable() {
                    @Override public void run() {
                        String r;
                        try {
                            r = com.tencent.qqlitepro.hook.AiSummaryHook
                                    .testRequest(u, k, m);
                        } catch (Throwable t) {
                            r = "异常：" + t;
                        }
                        final String fr = r;
                        new android.os.Handler(android.os.Looper.getMainLooper())
                                .post(new Runnable() {
                                    @Override public void run() {
                                        testOut.setText(fr == null ? "(空响应)" : fr);
                                    }
                                });
                    }
                }, "qqmax-aitest").start();
            }
        });
        saveRow.addView(testBtn);
        body.addView(saveRow);

        /* ==================== 2. 作用会话 ==================== */
        body.addView(StdUi.section(ctx, "作用会话"));
        body.addView(note(ctx, "限定 AI 只在哪些会话生效。"));

        final int mode = scopeMode();
        final List<String> picked = scopeList();

        final TextView allRow = choice(ctx, "全部会话",
                mode == SCOPE_ALL, new Runnable() {
                    @Override public void run() {
                        saveScope(SCOPE_ALL, picked);
                        render(ctx, body, dialog);
                    }
                });
        body.addView(allRow);

        final TextView selRow = choice(ctx, "仅指定会话",
                mode == SCOPE_SELECTED, new Runnable() {
                    @Override public void run() {
                        saveScope(SCOPE_SELECTED, picked);
                        render(ctx, body, dialog);
                    }
                });
        body.addView(selRow);

        if (mode == SCOPE_SELECTED) {
            /* 已选列表 */
            if (picked.isEmpty()) {
                body.addView(note(ctx, "还没有选择会话。点下方「添加会话」，"
                        + "在聊天里长按任意消息 → 「加入 AI 作用会话」。"));
            } else {
                for (int i = 0; i < picked.size(); i++) {
                    final String uid = picked.get(i);
                    final int idx = i;
                    LinearLayout row = new LinearLayout(ctx);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    GradientDrawable bg = new GradientDrawable();
                    bg.setColor(StdUi.CARD);
                    bg.setCornerRadius(StdUi.dp(ctx, 9));
                    row.setBackground(bg);
                    row.setPadding(StdUi.dp(ctx, 10), StdUi.dp(ctx, 8),
                            StdUi.dp(ctx, 10), StdUi.dp(ctx, 8));
                    LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
                    rlp.topMargin = StdUi.dp(ctx, 5);
                    row.setLayoutParams(rlp);

                    TextView name = new TextView(ctx);
                    name.setText(shortUid(uid));
                    name.setTextColor(StdUi.TITLE);
                    name.setTextSize(12f);
                    name.setSingleLine(true);
                    name.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
                    row.addView(name, new LinearLayout.LayoutParams(0, -2, 1f));

                    TextView del = new TextView(ctx);
                    del.setText("移除");
                    del.setTextColor(StdUi.WARN);
                    del.setTextSize(11f);
                    del.setPadding(StdUi.dp(ctx, 6), 0, StdUi.dp(ctx, 6), 0);
                    del.setClickable(true);
                    del.setOnClickListener(new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            picked.remove(idx);
                            saveScope(SCOPE_SELECTED, picked);
                            render(ctx, body, dialog);
                        }
                    });
                    row.addView(del);
                    body.addView(row);
                }
            }
            body.addView(note(ctx, "添加方式：在聊天里长按任意消息 → "
                    + "「加入 AI 作用会话」。"));
        }

        /* ==================== 3. AI 能力 ==================== */
        body.addView(StdUi.section(ctx, "AI 能力"));
        body.addView(note(ctx, "以下能力共用上面的服务配置与作用会话范围。"));

        body.addView(capability(ctx, "AI 总结",
                "长按消息 → 总结 / 内置总结接口接管",
                AiSummaryHookInstalled(), null));

        /*
         * AI 回复：点进去是独立的详情页（按需求图版式）。
         * 会话标识从当前会话取；取不到就退回「作用会话」里第一个，
         * 再取不到就提示用户先在聊天里长按加入。
         */
        body.addView(capability(ctx, "AI 回复",
                "关键词触发的智能回复 · 点进入编辑页",
                true, new Runnable() {
                    @Override public void run() {
                        openReplyPage(ctx);
                    }
                }));

        body.addView(capability(ctx, "AI 自动回复",
                "私聊收到消息即由 AI 回复（需在自动回复页配白名单）",
                true, null));

        /* ==================== 4. 生成历史 ==================== */
        body.addView(StdUi.section(ctx, "最近生成"));
        try {
            java.util.List<com.tencent.qqlitepro.hook.AiSummaryHook.HistoryEntry> h =
                    com.tencent.qqlitepro.hook.AiSummaryHook.history();
            if (h == null || h.isEmpty()) {
                body.addView(note(ctx, "暂无记录"));
            } else {
                int n = Math.min(5, h.size());
                for (int i = h.size() - 1; i >= h.size() - n; i--) {
                    com.tencent.qqlitepro.hook.AiSummaryHook.HistoryEntry e = h.get(i);
                    if (e == null) {
                        continue;
                    }
                    body.addView(historyRow(ctx, e));
                }
            }
        } catch (Throwable t) {
            body.addView(note(ctx, "读取历史失败：" + t));
        }
    }

    /** 模型选择回调 */
    private interface Pick {
        void onPick(String id);
    }

    /**
     * 拉取 OpenAI 兼容服务的模型列表。
     *
     * 端点：GET {base}/models
     *   base 通常是 "https://api.xxx.com/v1"（已经带 /v1），
     *   也可能用户填的是完整的 "https://api.xxx.com/v1/chat/completions"。
     *   两种都要兼容：
     *     · 以 /chat/completions 结尾 → 去掉它，再拼 /models
     *     · 以 /v1 结尾               → 直接拼 /models
     *     · 其他                       → 补 /v1/models
     *
     * 返回 data[].id 列表；失败返回空列表。
     */
    private static List<String> fetchModels(String url, String key) {
        List<String> out = new ArrayList<String>();
        if (url == null || url.trim().isEmpty()) {
            return out;
        }
        try {
            String base = url.trim();
            if (base.endsWith("/chat/completions")) {
                base = base.substring(0, base.length() - "/chat/completions".length());
            }
            if (!base.endsWith("/models")) {
                if (base.endsWith("/v1")) {
                    base = base + "/models";
                } else {
                    base = base + "/v1/models";
                }
            }
            Kernel.log("[AI] 拉取模型列表 " + base);

            java.net.HttpURLConnection conn = (java.net.HttpURLConnection)
                    new java.net.URL(base).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(15000);
            if (key != null && !key.trim().isEmpty()) {
                conn.setRequestProperty("Authorization", "Bearer " + key.trim());
            }
            conn.setRequestProperty("Accept", "application/json");
            int code = conn.getResponseCode();
            java.io.InputStream is = code >= 200 && code < 300
                    ? conn.getInputStream() : conn.getErrorStream();
            if (is == null) {
                return out;
            }
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) > 0) {
                bos.write(buf, 0, n);
            }
            is.close();
            String body = new String(bos.toByteArray(), "UTF-8");
            Kernel.log("[AI] 模型列表响应 code=" + code + " len=" + body.length());

            org.json.JSONObject json = new org.json.JSONObject(body);
            org.json.JSONArray data = json.optJSONArray("data");
            if (data != null) {
                for (int i = 0; i < data.length(); i++) {
                    org.json.JSONObject o = data.optJSONObject(i);
                    if (o == null) {
                        continue;
                    }
                    String id = o.optString("id", "");
                    if (!id.isEmpty()) {
                        out.add(id);
                    }
                }
            }
            /* 有些服务把列表放在 models 字段里 */
            if (out.isEmpty()) {
                org.json.JSONArray alt = json.optJSONArray("models");
                if (alt != null) {
                    for (int i = 0; i < alt.length(); i++) {
                        Object o = alt.opt(i);
                        if (o instanceof String) {
                            out.add((String) o);
                        } else if (o instanceof org.json.JSONObject) {
                            String id = ((org.json.JSONObject) o).optString("id", "");
                            if (!id.isEmpty()) {
                                out.add(id);
                            }
                        }
                    }
                }
            }
            java.util.Collections.sort(out);
        } catch (Throwable t) {
            Kernel.log("[AI] 拉取模型列表失败: " + t);
        }
        return out;
    }

    /** 弹模型选择框 */
    private static void pickModel(Context ctx, List<String> models, final Pick cb) {
        String[] arr = models.toArray(new String[0]);
        new android.app.AlertDialog.Builder(ctx)
                .setTitle("选择模型")
                .setItems(arr, new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int which) {
                        if (which >= 0 && which < arr.length && cb != null) {
                            cb.onPick(arr[which]);
                        }
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private static boolean AiSummaryHookInstalled() {
        try {
            return com.tencent.qqlitepro.hook.AiSummaryHook.isInstalled();
        } catch (Throwable t) {
            return false;
        }
    }

    // ---------------------------------------------------------------- 组件

    private static EditText edit(Context ctx, String hint, String value) {
        EditText e = new EditText(ctx);
        e.setHint(hint);
        e.setHintTextColor(StdUi.HINT);
        e.setTextColor(StdUi.TITLE);
        e.setTextSize(12f);
        e.setSingleLine(true);
        if (value != null) {
            e.setText(value);
        }
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(StdUi.CARD);
        bg.setCornerRadius(StdUi.dp(ctx, 9));
        e.setBackground(bg);
        e.setPadding(StdUi.dp(ctx, 10), StdUi.dp(ctx, 7),
                StdUi.dp(ctx, 10), StdUi.dp(ctx, 7));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = StdUi.dp(ctx, 5);
        e.setLayoutParams(lp);
        return e;
    }

    private static String text(EditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }

    private static TextView btn(Context ctx, String s, boolean primary) {
        TextView b = new TextView(ctx);
        b.setText(s);
        b.setTextColor(primary ? 0xFFFFFFFF : StdUi.ACCENT);
        b.setTextSize(12f);
        b.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(primary ? StdUi.ACCENT : StdUi.CARD);
        bg.setCornerRadius(StdUi.dp(ctx, 9));
        b.setBackground(bg);
        b.setPadding(0, StdUi.dp(ctx, 9), 0, StdUi.dp(ctx, 9));
        b.setClickable(true);
        return b;
    }

    private static TextView choice(Context ctx, String label, boolean selected,
                                   final Runnable onClick) {
        TextView t = new TextView(ctx);
        t.setText((selected ? "● " : "○ ") + label);
        t.setTextColor(selected ? StdUi.ACCENT : StdUi.TITLE);
        t.setTextSize(13f);
        t.setPadding(StdUi.dp(ctx, 4), StdUi.dp(ctx, 8),
                StdUi.dp(ctx, 4), StdUi.dp(ctx, 8));
        t.setClickable(true);
        t.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onClick.run(); }
        });
        return t;
    }

    private static View capability(Context ctx, String title, String sub,
                                   boolean on, final Runnable onClick) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(StdUi.CARD);
        bg.setCornerRadius(StdUi.dp(ctx, 10));
        box.setBackground(bg);
        box.setPadding(StdUi.dp(ctx, 10), StdUi.dp(ctx, 8),
                StdUi.dp(ctx, 10), StdUi.dp(ctx, 8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = StdUi.dp(ctx, 5);
        box.setLayoutParams(lp);

        TextView t = new TextView(ctx);
        t.setText(title + (on ? "" : "（未装载）"));
        t.setTextColor(on ? StdUi.TITLE : StdUi.HINT);
        t.setTextSize(13f);
        box.addView(t);

        TextView s = new TextView(ctx);
        s.setText(sub);
        s.setTextColor(StdUi.HINT);
        s.setTextSize(10f);
        s.setLineSpacing(0, 1.15f);
        box.addView(s);

        if (onClick != null) {
            box.setClickable(true);
            box.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { onClick.run(); }
            });
        }
        return box;
    }

    /**
     * 打开「AI 回复」详情页。
     *
     * 会话标识的取法（依次降级）：
     *   1) 宿主当前会话 CurrentContactKt.getCurrentContact()
     *   2) 作用会话列表的第一个
     *   3) 都没有 → 提示先长按加入
     */
    private static void openReplyPage(Context ctx) {
        String uid = null;
        int chatType = 2;
        long uin = 0L;
        String name = null;
        try {
            Class<?> cck = HostCl.c("momoi.mod.qqpro.hook.action.CurrentContactKt");
            java.lang.reflect.Method get = cck.getDeclaredMethod("getCurrentContact");
            get.setAccessible(true);
            Object contact = get.invoke(null);
            if (contact != null) {
                uid = Refl.getString(contact, "peerUid");
                int ct = Refl.getInt(contact, "chatType", 0);
                if (ct > 0) {
                    chatType = ct;
                }
                uin = Refl.getLong(contact, "peerUin", 0L);
                name = Refl.getString(contact, "peerName");
            }
        } catch (Throwable ignored) {
        }
        if (uid == null || uid.isEmpty()) {
            List<String> list = scopeList();
            if (!list.isEmpty()) {
                uid = list.get(0);
            }
        }
        if (uid == null || uid.isEmpty()) {
            Kernel.toast(ctx, "请先在聊天里长按消息 →「加入 AI 作用会话」");
            return;
        }
        AiReplyPage.show(ctx, uid, chatType, uin, name);
    }

    private static View historyRow(Context ctx,
                                   com.tencent.qqlitepro.hook.AiSummaryHook.HistoryEntry e) {
        TextView t = new TextView(ctx);
        String text;
        try {
            text = e.style + " · " + (e.response == null ? "" : e.response);
        } catch (Throwable ex) {
            text = String.valueOf(e);
        }
        if (text.length() > 80) {
            text = text.substring(0, 80) + "…";
        }
        t.setText(text);
        t.setTextColor(StdUi.HINT);
        t.setTextSize(10f);
        t.setLineSpacing(0, 1.15f);
        t.setPadding(0, StdUi.dp(ctx, 3), 0, StdUi.dp(ctx, 3));
        return t;
    }

    private static TextView note(Context ctx, String s) {
        TextView t = new TextView(ctx);
        t.setText(s);
        t.setTextColor(StdUi.HINT);
        t.setTextSize(10f);
        t.setLineSpacing(0, 1.2f);
        t.setPadding(0, StdUi.dp(ctx, 2), 0, StdUi.dp(ctx, 4));
        return t;
    }

    private static String shortUid(String uid) {
        if (uid == null) {
            return "?";
        }
        if (uid.length() <= 16) {
            return uid;
        }
        return uid.substring(0, 8) + "…" + uid.substring(uid.length() - 5);
    }
}
