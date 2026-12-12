package com.tencent.qqlitepro.hook;

/* JADX INFO: loaded from: classes.dex */
public final class SettingsInjector {
    private static final int ACCENT = -12878593;
    private static final int AT_TOKEN_COLOR = -14776065;
    private static final java.lang.String AUDIO_DIR_PATH = "/sdcard/QQMax增强";
    private static final int BTN_FILL = -14141105;
    private static final int BTN_FILL_PRESS = -13548450;
    private static final int BTN_TEXT = -2693889;
    private static final int DIVIDER = 536870911;
    private static final int FILE_LOG_MAX_CHARS = 12000;
    private static final int HINT = -7696488;
    private static final java.lang.String MODULE_PKG = "com.tencent.qqlitepro";
    private static final int[] MODULE_VER;
    private static final java.lang.String NODE_CONFIG_URL = "https://devfile.vip/preview/5bbpqi7q/config.json";
    private static final java.lang.String NOTICE_URL = "https://devfile.vip/preview/5bbpqi7q/notice.json";
    private static final int PAGE_ABOUT = 4;
    private static final int PAGE_AUTO = 2;
    private static final int PAGE_AUTOREPLY = 6;
    private static final int PAGE_DOWNLOAD = 10;
    private static final int PAGE_FANG = 1;
    private static final int PAGE_FILE = 9;
    private static final int PAGE_KEYWORD = 5;
    private static final int PAGE_MAIL = 16;
    private static final int PAGE_MAIL_DETAIL = 19;
    private static final int PAGE_MAIL_INBOX = 18;
    private static final int PAGE_MAIL_SEND = 20;
    private static final int PAGE_MAIL_SETTING = 17;
    private static final int PAGE_MAIL_WEB_BG = 22;
    private static final int PAGE_MENU = 0;
    private static final int PAGE_NOTICE = 11;
    private static final int PAGE_NOTICE_DETAIL = 12;
    private static final int PAGE_NOTICE_NODES = 21;
    /** 内测资格申请（虚拟页，用 Dialog 实现） */
    private static final int PAGE_BETA = 78;
    /** 消息气泡主题（虚拟页，Dialog 实现） */
    private static final int PAGE_BUBBLE = 79;
    /** 临时会话总览（自建页） */
    private static final int PAGE_TEMP_CHAT = 80;
    /** 消息处理分组页（关键词/自动回复/AI/定时/语音等） */
    private static final int PAGE_GROUP_MSG = 81;
    /** 群与空间分组页（群工具/动态/插件） */
    private static final int PAGE_GROUP_SOCIAL = 82;
    /** 会话工具分组页（多账号/扫码CK/收藏/临时会话/下载） */
    private static final int PAGE_ACCOUNT = 83;
    /** 找群 / 申请加群（虚拟页：打开 Dialog 后回到分组页） */
    private static final int PAGE_FIND_GROUP = 91;
    /** AI 功能统一页 */
    private static final int PAGE_AI_HUB = 92;
    /** 气泡尺寸调整页 */
    private static final int PAGE_BUBBLE_TUNING = 93;
    /** 设置备份（导出/导入） */
    private static final int PAGE_SETTINGS_BACKUP = 94;
    private static final int PAGE_PLUGIN = 13;
    private static final int PAGE_PORT = 3;
    private static final int PAGE_QZDYNAMIC = 15;
    private static final int PAGE_SUMMARY = 7;
    private static final int PAGE_VOICE = 8;
    private static final int REQ_DIR_PICK = 24345;
    private static final int REQ_MEDIA_DIR_PICK = 24347;
    private static final int REQ_FILE_PICK = 24344;
    static final int REQ_MAIL_ATTACH = 24347;
    static final int REQ_MAIL_BG = 24349;
    static final int REQ_MAIL_IMAGE = 24348;
    private static final int REQ_PLUGIN_PICK = 24346;
    private static final int SHARD_CONCURRENCY = 3;
    private static final int SHARD_MAX_ATTEMPTS = 3;
    private static final int SUB = -6643546;
    private static final int SURFACE_CONTAINER = -14606554;
    private static final int SWITCH_THUMB_OFF = -6643546;
    private static final int SWITCH_TRACK_OFF = -12829889;
    private static final int TAG_AI_SW = 2132803586;
    private static final int TAG_AT_SW = 2132803587;
    private static final java.lang.String TAG_AUTO_CONTENT = "auto_content_edit";
    private static final int TAG_AUTO_PEERS = 2132803588;
    private static final int TAG_AUTO_PEER_LABEL = 2132803589;
    private static final java.lang.String TAG_AUTO_TIME = "auto_time_edit";
    private static final java.lang.String TAG_KW_EDIT = "kw_edit";
    private static final int TAG_REPLY_AT_SW = 2132803590;
    private static final int TAG_ROW_TITLE = 2132803585;
    private static final java.lang.String TAG_RP_EDIT = "rp_edit";
    private static final java.lang.String TAG_STATUS_ACT = "status_act";
    private static final java.lang.String TAG_STATUS_FW = "status_fw";
    private static final java.lang.String TAG_STATUS_HINT = "status_hint";
    private static final java.lang.String TAG_STATUS_INJ = "status_inj";
    private static final int TITLE = -855051;
    private static final java.lang.String UPDATE_DIR = "/sdcard/QQMax增强/update";
    private static final java.lang.String URL_TRAILING = ".,;:!?)]}）。，；：！？、…”’";
    private static java.io.File sFileChosen;
    private static android.app.Activity sFileHost;
    static android.widget.TextView sFileLog;
    private static java.lang.String sFileMd5;
    private static java.lang.Runnable sFileUiRefresh;
    private static volatile boolean sFileUriAllowed;
    private static volatile int sInboxAutoGen;
    private static volatile android.widget.EditText sMailBodyEdit;
    static android.app.Dialog sMailDialog;
    private static android.widget.TextView sMailLogView;
    private static volatile android.widget.EditText sMailSubjEdit;
    private static volatile android.widget.EditText sMailToEdit;
    private static volatile java.lang.Object sModuleCategory;
    private static volatile com.google.gson.JsonObject sNoticeSelected;
    /** 只打印一次"已注入"日志 */
    static volatile boolean sCategoryLogged = false;

    private static android.view.ViewGroup sPageGroup;
    private static android.view.ViewGroup sPluginGroup;
    private static android.app.Activity sPluginHost;
    private static android.widget.LinearLayout sPluginListBox;
    static android.widget.TextView sPluginLog;
    static android.widget.TextView sQqDynamicLog;
    private static volatile java.lang.ref.WeakReference<android.app.Activity> sSettingsActRef;
    static android.widget.TextView sVoiceLog;
    private static final java.lang.String[] AUDIO_EXTS = {".amr", ".silk", ".slk", ".m4a", ".mp3"};
    private static final java.util.Map<java.lang.String, java.lang.String> sSessionCache = new java.util.LinkedHashMap();
    private static final java.util.Set<java.lang.String> sSelectedKeys = new java.util.LinkedHashSet();
    private static volatile java.util.List<java.lang.String[]> sPickedEntries = new java.util.ArrayList();
    private static volatile boolean sFileSending = false;
    private static volatile int sCurrentPage = 0;
    private static volatile int sPendingPage = 0;
    private static volatile int sMailDetailIndex = -1;
    private static final java.lang.StringBuilder sMailLog = new java.lang.StringBuilder();
    private static final java.util.List<java.io.File> sMailAttach = new java.util.ArrayList();
    private static final java.util.List<java.io.File> sMailImages = new java.util.ArrayList();
    private static volatile boolean sMailHtmlMode = false;
    private static volatile java.lang.String sMailToTxt = "";
    private static volatile java.lang.String sMailSubjTxt = "";
    private static volatile java.lang.String sMailBodyTxt = "";
    private static volatile boolean sPendingCategoryJump = false;
    private static volatile long sNotInGroupToastAt = 0;
    private static final java.util.concurrent.atomic.AtomicBoolean sSelectableTextHooked = new java.util.concurrent.atomic.AtomicBoolean(false);
    private static final android.util.LruCache<java.lang.String, android.graphics.Bitmap> sAvatarMemoryCache = new com.tencent.qqlitepro.hook.SettingsInjector.AnonymousClass2(16777216);
    private static final java.util.Set<android.widget.TextView> sLongPressCopyBound = java.util.Collections.newSetFromMap(new java.util.WeakHashMap());
    private static final java.util.Set<android.widget.TextView> sPluginNoticeTexts = java.util.Collections.newSetFromMap(new java.util.WeakHashMap());
    private static volatile boolean sLinkifyBusy = false;
    /*
     * 修复"插件市场公告链接识别错误/下载失败"：
     * 旧实现用"排除法"，只排除空白与中文标点，但没排除中文汉字本身。
     * 于是 "https://x/p.js请下载" 这种正文（链接后紧跟中文、无空格）会把
     * "请下载" 一起吞进 URL，下载必然 404。
     * 改为"白名单法"：只接受 RFC3986 允许的 ASCII 字符，从根上杜绝吞入中文。
     */
    private static final java.util.regex.Pattern URL_PATTERN = java.util.regex.Pattern.compile(
            "(?i)(?:https?://|www\\.)[A-Za-z0-9\\-._~:/?#\\[\\]@!$&'()*+,;=%]+");
    private static volatile java.lang.String sNoticeNodeUrl = null;

    /* JADX INFO: Access modifiers changed from: private */
    interface ThConsumer {
        void accept(boolean z);
    }

    /** 通用开关处理器：把 UI 开关写回 Config */
    static final class ToggleHandler implements ThConsumer {
        static final int KEY_GROUP_TOAST = 1;
        static final int KEY_TEMP_CHAT = 2;
        private final int key;
        private final android.content.Context ctx;

        ToggleHandler(int key, android.content.Context ctx) {
            this.key = key;
            this.ctx = ctx;
        }

        @Override
        public void accept(boolean z) {
            try {
                if (key == KEY_GROUP_TOAST) {
                    com.tencent.qqlitepro.util.Config.setGroupToastEnabled(ctx, z);
                } else if (key == KEY_TEMP_CHAT) {
                    com.tencent.qqlitepro.util.Config.setTempChatEnabled(ctx, z);
                    // 立即刷新会话列表，卡片是否显示马上生效
                    com.tencent.qqlitepro.http.QqKernel.refreshTempChatList();
                }
            } catch (java.lang.Throwable th) {
                com.tencent.qqlitepro.util.Log.w("开关保存失败: " + th);
            }
        }
    }

    /* ==================== 群聊消息数据（近 N 天消息总数 + 发言排行榜 + 截图发送） ==================== */
    private static volatile android.widget.EditText sStatDays;

    /** 群聊消息数据界面：总数/排行/天数自定义/截图发送 */

    /**
     * 打开群精华消息列表（左滑面板「精华消息」入口）。
     */
    public static void openGroupEssence(final android.content.Context context,
                                        final long groupUin, final String groupName) {
        try {
            final android.app.Dialog d = new android.app.Dialog(context);
            d.requestWindowFeature(1);
            d.setCanceledOnTouchOutside(true);

            android.widget.LinearLayout root = new android.widget.LinearLayout(context);
            root.setOrientation(1);
            root.setBackgroundColor(0xFF111316);
            int pad = dp(context, 14.0f);
            root.setPadding(pad, dp(context, 10.0f), pad, dp(context, 12.0f));

            /* 标题栏 */
            android.widget.LinearLayout header = new android.widget.LinearLayout(context);
            header.setOrientation(0);
            header.setGravity(16);
            android.widget.TextView title = text(context, "精华消息", TITLE, 17.0f, 3);
            header.addView(title, new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
            android.widget.TextView close = text(context, "关闭", ACCENT, 13.0f, 17);
            close.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View v) {
                    try { d.dismiss(); } catch (Throwable ignored) {}
                }
            });
            header.addView(close);
            root.addView(header, rootLp());
            root.addView(text(context, groupName + "（" + groupUin + "）", SUB, 12.0f, 3),
                    withTop(context, 2.0f));

            /* 列表区 */
            final android.widget.LinearLayout listBox = new android.widget.LinearLayout(context);
            listBox.setOrientation(1);
            android.widget.ScrollView sv = new android.widget.ScrollView(context);
            sv.addView(listBox);
            root.addView(sv, new android.widget.LinearLayout.LayoutParams(-1, 0, 1.0f));

            /* 加载提示 */
            final android.widget.TextView loading = text(context, "加载中…", HINT, 13.0f, 17);
            root.addView(loading, withTop(context, 6.0f));

            d.setContentView(root);
            if (d.getWindow() != null) {
                android.view.WindowManager.LayoutParams a = d.getWindow().getAttributes();
                a.width = -1;
                a.height = -1;
                d.getWindow().setAttributes(a);
                d.getWindow().setBackgroundDrawable(
                        new android.graphics.drawable.ColorDrawable(0xFF111316));
            }
            d.show();

            new Thread(new Runnable() {
                @Override
                public void run() {
                    final java.util.List<com.tencent.qqlitepro.net.FeedbackApi.EssenceItem>
                            list = com.tencent.qqlitepro.net.FeedbackApi
                            .listEssence(String.valueOf(groupUin), 100, null);
                    new android.os.Handler(android.os.Looper.getMainLooper())
                            .post(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        loading.setVisibility(android.view.View.GONE);
                                        if (list.isEmpty()) {
                                            loading.setVisibility(android.view.View.VISIBLE);
                                            loading.setText("本群暂无精华消息");
                                            return;
                                        }
                                        for (com.tencent.qqlitepro.net.FeedbackApi.EssenceItem e
                                                : list) {
                                            listBox.addView(essenceRow(context, e, d));
                                        }
                                        com.tencent.qqlitepro.util.Log.i("精华列表: 已显示 "
                                                + list.size() + " 条 group=" + groupUin);
                                    } catch (Throwable t) {
                                        loading.setText("渲染失败: " + t);
                                    }
                                }
                            });
                }
            }, "essence-list").start();
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("openGroupEssence 失败: " + t);
        }
    }

    /** 执行「取消精华」请求（带二次确认后才调用） */
    private static void doRemoveEssence(final android.content.Context c,
                                        final android.app.Dialog dialog,
                                        final com.tencent.qqlitepro.net.FeedbackApi.EssenceItem e) {
        try {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    final String err = com.tencent.qqlitepro.net.FeedbackApi
                            .removeEssence(e.groupId, e.msgId);
                    new android.os.Handler(android.os.Looper.getMainLooper())
                            .post(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        toast(c, err == null
                                                ? "已取消精华" : "操作失败: " + err);
                                        if (err == null) {
                                            try {
                                                openGroupEssence(c,
                                                        Long.parseLong(e.groupId), "");
                                            } catch (Throwable ignored) {
                                            }
                                            try {
                                                if (dialog != null) dialog.dismiss();
                                            } catch (Throwable ignored) {
                                            }
                                        }
                                    } catch (Throwable ignored) {
                                    }
                                }
                            });
                }
            }, "essence-del").start();
        } catch (Throwable ignored) {
        }
    }

    /**
     * 判断这条精华是不是「我」设置的（决定能否长按取消）。
     *
     * ===== 安全优先原则 =====
     * 这是**破坏性操作**，一旦误判就会删掉别人设的精华（实测已发生）。
     * 所以采用最保守的策略：只有**确凿证明是我设的**才允许删除。
     *
     * 判定链（全部满足才返回 true）：
     *   1) markedBy 非空
     *   2) 能拿到当前登录 QQ 号（拿不到就不允许删）
     *   3) markedBy 与我的 QQ 号 / uid **完全相等**
     *
     * 任何一步失败 → 返回 false（不允许删）。
     */
    private static boolean isEssenceOwnedByMe(
            com.tencent.qqlitepro.net.FeedbackApi.EssenceItem e) {
        try {
            if (e == null) {
                return false;
            }
            String by = e.markedBy == null ? "" : e.markedBy.trim();
            if (by.isEmpty()) {
                return false;
            }
            String myUin = null;
            String myUid = null;
            try {
                myUin = com.tencent.qqlitepro.http.QqKernel.selfUin();
            } catch (Throwable ignored) {
            }
            try {
                myUid = com.tencent.qqlitepro.http.QqKernel.selfUidPublic();
            } catch (Throwable ignored) {
            }
            myUin = myUin == null ? "" : myUin.trim();
            myUid = myUid == null ? "" : myUid.trim();

            /* 拿不到自己的身份 → 无法判断 → 保守禁止 */
            if (myUin.isEmpty() && myUid.isEmpty()) {
                com.tencent.qqlitepro.util.Log.w(
                        "精华权限: 拿不到自身 QQ 号/uid，禁止取消（保守）"
                                + " markedBy=" + by);
                return false;
            }
            boolean hit = (!myUin.isEmpty() && by.equals(myUin))
                    || (!myUid.isEmpty() && by.equals(myUid));
            com.tencent.qqlitepro.util.Log.i("精华权限: markedBy=" + by
                    + " myUin=" + myUin + " myUid=" + myUid
                    + " → " + (hit ? "本人" : "他人"));
            return hit;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** 精华列表单行 */
    private static android.view.View essenceRow(android.content.Context ctx,
                                                final com.tencent.qqlitepro.net.FeedbackApi.EssenceItem e,
                                                final android.app.Dialog dialog) {
        android.widget.LinearLayout card = filledCard(ctx);
        card.setOrientation(1);
        card.setPadding(dp(ctx, 12.0f), dp(ctx, 10.0f), dp(ctx, 12.0f), dp(ctx, 10.0f));

        /* 第一行：发送者 + 时间 */
        android.widget.TextView meta = text(ctx,
                (e.senderName == null || e.senderName.isEmpty() ? e.sender : e.senderName)
                        + "  ·  " + essTimeStr(e.msgTime), ACCENT, 12.0f, 3);
        card.addView(meta, rootLp());

        /*
         * 第二区：完整内容渲染（从 e.elements JSON 重建，支持全部消息类型）。
         * 图片/视频/GIF 显示缩略图，表情显示文本，文本显示全文（不截断）。
         */
        android.widget.LinearLayout contentView = essenceContentView(ctx, e);
        if (contentView != null) {
            card.addView(contentView, withTop(ctx, 4.0f));
        } else {
            /* elements 解析失败 → 回退到摘要文本 */
            String summary = e.summary == null || e.summary.isEmpty() ? e.content : e.summary;
            android.widget.TextView body = text(ctx,
                    summary == null || summary.isEmpty() ? "（无内容）" : summary, TITLE, 14.0f, 3);
            body.setSingleLine(false);
            body.setMaxLines(4);
            body.setEllipsize(android.text.TextUtils.TruncateAt.END);
            card.addView(body, withTop(ctx, 4.0f));
        }

        /* 第三行：备注 */
        StringBuilder sb = new StringBuilder();
        if (e.elementTypes != null && !e.elementTypes.isEmpty()) {
            String labels = essTypeLabels(e.elementTypes);
            if (!labels.isEmpty()) {
                sb.append("类型: ").append(labels);
            }
        }
        if (e.remark != null && !e.remark.isEmpty()) {
            sb.append(sb.length() > 0 ? "  ·  " : "").append("备注: ").append(e.remark);
        }
        if (sb.length() > 0) {
            card.addView(text(ctx, sb.toString(), HINT, 11.0f, 3), withTop(ctx, 3.0f));
        }

        /* 长按：取消精华（仅限自己设置的） */
        final boolean canRemove = isEssenceOwnedByMe(e);
        card.setOnLongClickListener(new android.view.View.OnLongClickListener() {
            @Override
            public boolean onLongClick(android.view.View v) {
                /*
                 * ===== 修复「别人设的精华也能长按删除」=====
                 *
                 * 精华条目的 markedBy 记录"谁把它设为精华"。
                 * 只有 markedBy == 自己的 QQ 号时才允许取消，
                 * 否则长按只提示，不发请求。
                 *
                 * 旧实现完全不判断 markedBy，任何人长按都能删掉别人设的精华，
                 * 这在多人群里是很严重的越权问题。
                 */
                if (!canRemove) {
                    try {
                        toast(v.getContext(), "只能取消自己设置的精华");
                    } catch (Throwable ignored) {
                    }
                    return true;
                }
                /*
                 * 二次确认：这是破坏性操作，不能长按就删。
                 * 旧实现长按直接发删除请求，误触/误判都会丢数据。
                 */
                try {
                    final android.content.Context c0 = v.getContext();
                    new android.app.AlertDialog.Builder(c0)
                            .setTitle("取消精华")
                            .setMessage("确定把这条消息从精华列表移除？")
                            .setNegativeButton("取消", null)
                            .setPositiveButton("确定移除", new android.content.DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(android.content.DialogInterface dia, int w) {
                                    doRemoveEssence(c0, dialog, e);
                                }
                            })
                            .show();
                } catch (Throwable t) {
                    /* AlertDialog 不可用时降级直接删（极少见） */
                    doRemoveEssence(v.getContext(), dialog, e);
                }
                return true;
            }
        });

        android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(ctx, 8.0f);
        card.setLayoutParams(lp);
        return card;
    }

    /**
     * 从精华条目的 elements JSON 重建完整内容视图。
     * 支持：文本（全文）、@、图片、视频、语音、文件、表情、商城表情、
     *       回复、卡片、Markdown、合并转发、GIF、灰条。
     *
     * @return 内容视图；JSON 解析失败返回 null（调用方回退到摘要）
     */
    private static android.widget.LinearLayout essenceContentView(
            android.content.Context ctx,
            com.tencent.qqlitepro.net.FeedbackApi.EssenceItem e) {
        try {
            if (e.elements == null || e.elements.trim().isEmpty()) {
                return null;
            }
            String raw = e.elements.trim();
            org.json.JSONArray arr;
            if (raw.startsWith("[")) {
                arr = new org.json.JSONArray(raw);
            } else {
                /* 兼容服务端返回字符串化的 JSON */
                arr = new org.json.JSONArray(raw);
            }
            if (arr.length() == 0) {
                return null;
            }
            android.widget.LinearLayout box = new android.widget.LinearLayout(ctx);
            box.setOrientation(1);
            int rendered = 0;
            for (int i = 0; i < arr.length() && i < 12; i++) {
                org.json.JSONObject el = arr.optJSONObject(i);
                if (el == null) continue;
                int type = el.optInt("elementType", 0);
                android.view.View v = renderEssenceElement(ctx, type, el);
                if (v != null) {
                    box.addView(v);
                    rendered++;
                }
            }
            if (rendered == 0) {
                return null;
            }
            return box;
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("精华内容解析失败: " + t);
            return null;
        }
    }

    /** 渲染单个 MsgElement */
    private static android.view.View renderEssenceElement(
            android.content.Context ctx, int type, org.json.JSONObject el) {
        try {
            /*
             * 宿主 elementType 编号在不同 QQ 版本间并不稳定（实测看护版：
             * 11 = marketFaceElement 动态/商城表情，19 = 录音，21 = 表情气泡，
             * 22 = 位置）。因此改为「先按字段名识别」——只要 JSON 里出现
             * 对应 element 对象就直接渲染，elementType 仅作兜底。
             */
            android.view.View byField = renderEssenceElementByField(ctx, el);
            if (byField != null) {
                return byField;
            }
            switch (type) {
                case 1: {   /* 文本 / @ */
                    org.json.JSONObject t = el.optJSONObject("textElement");
                    if (t == null) return null;
                    String content = t.optString("content", "");
                    if (content.isEmpty()) return null;
                    android.widget.TextView tv = text(ctx, content, TITLE, 14.0f, 3);
                    tv.setSingleLine(false);
                    tv.setMaxLines(20);
                    return tv;
                }
                case 2: {   /* 图片 */
                    org.json.JSONObject p = el.optJSONObject("picElement");
                    if (p == null) return null;
                    return essenceMediaView(ctx, p, "🖼 [图片]");
                }
                case 5: {   /* 视频 */
                    org.json.JSONObject v = el.optJSONObject("videoElement");
                    if (v == null) return null;
                    return essenceMediaView(ctx, v, "🎬 [视频]");
                }
                case 13: {  /* GIF */
                    org.json.JSONObject g = el.optJSONObject("giphyElement");
                    if (g == null) return null;
                    return essenceMediaView(ctx, g, "🎞 [GIF]");
                }
                case 4: {   /* 语音 */
                    org.json.JSONObject p = el.optJSONObject("pttElement");
                    if (p == null) return null;
                    long dur = p.optLong("duration", 0L);
                    String label = "🎤 [语音] " + (dur > 0 ? (dur / 1000) + "″" : "");
                    return text(ctx, label, TITLE, 14.0f, 3);
                }
                case 3: {   /* 文件 */
                    org.json.JSONObject f = el.optJSONObject("fileElement");
                    if (f == null) return null;
                    String fn = f.optString("fileName", "");
                    long fs = f.optLong("fileSize", 0L);
                    String label = "📄 [文件] " + (fn.isEmpty() ? "未命名" : fn)
                            + (fs > 0 ? "  " + com.tencent.qqlitepro.util.FileDownloader.humanSize(fs) : "");
                    return text(ctx, label, TITLE, 14.0f, 3);
                }
                case 6: {   /* 表情 */
                    org.json.JSONObject f = el.optJSONObject("faceElement");
                    if (f == null) return null;
                    String ft = f.optString("faceText", "");
                    int idx = f.optInt("faceIndex", 0);
                    String label = ft.isEmpty() ? "[表情" + idx + "]" : ft;
                    android.widget.TextView tv = text(ctx, label, TITLE, 18.0f, 3);
                    return tv;
                }
                case 7: {   /* 回复 */
                    org.json.JSONObject r = el.optJSONObject("replyElement");
                    if (r == null) return null;
                    StringBuilder sb = new StringBuilder("↩ 回复: ");
                    org.json.JSONArray srcElems = r.optJSONArray("sourceMsgTextElems");
                    if (srcElems != null) {
                        for (int i = 0; i < srcElems.length() && i < 5; i++) {
                            org.json.JSONObject se = srcElems.optJSONObject(i);
                            if (se != null) {
                                sb.append(se.optString("textElemContent", ""));
                            }
                        }
                    }
                    if (r.optLong("replayMsgTime", 0L) > 0) {
                        sb.append("  ").append(essTimeStr(r.optLong("replayMsgTime")));
                    }
                    android.widget.TextView tv = text(ctx, sb.toString(), SUB, 12.0f, 3);
                    return tv;
                }
                case 9: {   /* 卡片 */
                    org.json.JSONObject a = el.optJSONObject("arkElement");
                    if (a == null) return null;
                    String data = a.optString("bytesData", "");
                    String prompt = "";
                    try {
                        org.json.JSONObject ark = new org.json.JSONObject(data);
                        prompt = ark.optString("prompt", "");
                        /* 尝试取标题 */
                        org.json.JSONObject meta = ark.optJSONObject("meta");
                        if (meta != null) {
                            org.json.JSONObject kv = meta.optJSONObject("view")
                                    == null ? null : meta.optJSONObject("view");
                            if (kv == null) {
                                java.util.Iterator<String> keys = meta.keys();
                                while (keys.hasNext()) {
                                    org.json.JSONObject sub = meta.optJSONObject(keys.next());
                                    if (sub != null && sub.has("prompt")) {
                                        prompt = sub.optString("prompt", prompt);
                                        break;
                                    }
                                }
                            }
                        }
                    } catch (Throwable ignored) {}
                    String label = prompt.isEmpty() ? "[卡片]" : "[卡片] " + prompt;
                    return text(ctx, label, TITLE, 14.0f, 3);
                }
                case 12: {  /* 合并转发 */
                    org.json.JSONObject m = el.optJSONObject("multiForwardMsgElement");
                    if (m == null) return null;
                    return text(ctx, "📦 [合并转发消息]", TITLE, 14.0f, 3);
                }
                case 16: {  /* Markdown */
                    org.json.JSONObject m = el.optJSONObject("markdownElement");
                    if (m == null) return null;
                    String c = m.optString("content", "");
                    if (c.isEmpty()) return null;
                    android.widget.TextView tv = text(ctx, c, TITLE, 13.0f, 3);
                    tv.setSingleLine(false);
                    tv.setMaxLines(15);
                    return tv;
                }
                case 8: {   /* 灰条 */
                    return text(ctx, "— 系统提示 —", HINT, 12.0f, 17);
                }
                case 11:    /* 动态表情 / 商城表情（看护版实测） */
                case 10: {  /* 商城表情 */
                    org.json.JSONObject f = el.optJSONObject("marketFaceElement");
                    if (f == null) return null;
                    return essenceMarketFaceView(ctx, f);
                }
                case 19: {  /* 录音 */
                    org.json.JSONObject r = el.optJSONObject("pttElement");
                    if (r == null) return null;
                    long d = r.optLong("duration", 0L);
                    return text(ctx, "🎙 [录音] " + (d > 0 ? (d / 1000) + "″" : ""),
                            TITLE, 14.0f, 3);
                }
                case 21: {  /* 表情气泡 */
                    org.json.JSONObject f = el.optJSONObject("faceBubbleElement");
                    if (f == null) return null;
                    String t = f.optString("faceText", "");
                    return text(ctx, t.isEmpty() ? "[表情气泡]" : t, TITLE, 18.0f, 3);
                }
                case 22: {  /* 位置 */
                    org.json.JSONObject l = el.optJSONObject("locationElement");
                    if (l == null) return null;
                    String n = l.optString("name", "");
                    String addr = l.optString("addr", "");
                    return text(ctx, "📍 " + (n.isEmpty() ? "[位置]" : n)
                            + (addr.isEmpty() ? "" : "\n" + addr), TITLE, 13.0f, 3);
                }
                default:
                    return null;
            }
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("精华元素渲染失败 type=" + type + ": " + t);
            return null;
        }
    }

    /**
     * 按 JSON 字段名识别元素类型（不依赖易变的 elementType 编号）。
     * 覆盖宿主 MsgElement 的全部已知子对象。
     */
    private static android.view.View renderEssenceElementByField(
            android.content.Context ctx, org.json.JSONObject el) {
        try {
            /* 文本 */
            org.json.JSONObject t = el.optJSONObject("textElement");
            if (t != null) {
                String content = t.optString("content", "");
                if (!content.isEmpty()) {
                    android.widget.TextView tv = text(ctx, content, TITLE, 14.0f, 3);
                    tv.setSingleLine(false);
                    tv.setMaxLines(20);
                    return tv;
                }
            }
            /* 图片 */
            org.json.JSONObject p = el.optJSONObject("picElement");
            if (p != null) {
                return essenceMediaView(ctx, p, "🖼 [图片]");
            }
            /* 视频 */
            org.json.JSONObject v = el.optJSONObject("videoElement");
            if (v != null) {
                return essenceMediaView(ctx, v, "🎬 [视频]");
            }
            /* GIF */
            org.json.JSONObject g = el.optJSONObject("giphyElement");
            if (g != null) {
                return essenceMediaView(ctx, g, "🎞 [GIF]");
            }
            /* 动态表情 / 商城表情（含 emojiId 本地大图） */
            org.json.JSONObject mf = el.optJSONObject("marketFaceElement");
            if (mf != null) {
                return essenceMarketFaceView(ctx, mf);
            }
            /* 普通表情 */
            org.json.JSONObject fe = el.optJSONObject("faceElement");
            if (fe != null) {
                String ft = fe.optString("faceText", "");
                if (ft.isEmpty()) {
                    int idx = fe.optInt("faceIndex", 0);
                    ft = idx > 0 ? "[表情" + idx + "]" : "";
                }
                if (!ft.isEmpty()) {
                    return text(ctx, ft, TITLE, 18.0f, 3);
                }
            }
            /* 表情气泡 */
            org.json.JSONObject fb = el.optJSONObject("faceBubbleElement");
            if (fb != null) {
                String ft = fb.optString("faceText", "");
                return text(ctx, ft.isEmpty() ? "[表情气泡]" : ft, TITLE, 18.0f, 3);
            }
            /* 语音 / 录音 */
            org.json.JSONObject ptt = el.optJSONObject("pttElement");
            if (ptt != null) {
                long dur = ptt.optLong("duration", 0L);
                return text(ctx, "🎤 [语音] " + (dur > 0 ? (dur / 1000) + "″" : ""),
                        TITLE, 14.0f, 3);
            }
            /* 文件 */
            org.json.JSONObject f = el.optJSONObject("fileElement");
            if (f != null) {
                String fn = f.optString("fileName", "");
                long fs = f.optLong("fileSize", 0L);
                return text(ctx, "📄 [文件] " + (fn.isEmpty() ? "未命名" : fn)
                        + (fs > 0 ? "  " + com.tencent.qqlitepro.util.FileDownloader.humanSize(fs) : ""),
                        TITLE, 14.0f, 3);
            }
            /* 位置 */
            org.json.JSONObject loc = el.optJSONObject("locationElement");
            if (loc != null) {
                String n = loc.optString("name", "");
                String addr = loc.optString("addr", "");
                return text(ctx, "📍 " + (n.isEmpty() ? "[位置]" : n)
                        + (addr.isEmpty() ? "" : "\n" + addr), TITLE, 13.0f, 3);
            }
            /* 卡片 */
            org.json.JSONObject ark = el.optJSONObject("arkElement");
            if (ark != null) {
                String prompt = essArkPrompt(ark.optString("bytesData", ""));
                return text(ctx, prompt.isEmpty() ? "[卡片]" : "[卡片] " + prompt, TITLE, 14.0f, 3);
            }
            /* 合并转发 */
            if (el.optJSONObject("multiForwardMsgElement") != null) {
                return text(ctx, "📦 [合并转发消息]", TITLE, 14.0f, 3);
            }
            /* Markdown */
            org.json.JSONObject md = el.optJSONObject("markdownElement");
            if (md != null) {
                String c = md.optString("content", "");
                if (!c.isEmpty()) {
                    android.widget.TextView tv = text(ctx, c, TITLE, 13.0f, 3);
                    tv.setSingleLine(false);
                    tv.setMaxLines(15);
                    return tv;
                }
            }
            /* 回复 */
            org.json.JSONObject rep = el.optJSONObject("replyElement");
            if (rep != null) {
                StringBuilder sb = new StringBuilder("↩ 回复: ");
                org.json.JSONArray srcElems = rep.optJSONArray("sourceMsgTextElems");
                if (srcElems != null) {
                    for (int i = 0; i < srcElems.length() && i < 5; i++) {
                        org.json.JSONObject se = srcElems.optJSONObject(i);
                        if (se != null) {
                            sb.append(se.optString("textElemContent", ""));
                        }
                    }
                }
                return text(ctx, sb.toString(), SUB, 12.0f, 3);
            }
            /* 灰条 */
            if (el.optJSONObject("grayTipElement") != null) {
                return text(ctx, "— 系统提示 —", HINT, 12.0f, 17);
            }
            /*
             * 最后的兜底：元素里没有任何已知子对象时，把 JSON 里所有
             * 字符串字段拼出来，至少让用户知道这是什么，不再只显示「类型N」。
             */
            String guess = essFieldGuess(el);
            if (!guess.isEmpty()) {
                return text(ctx, guess, TITLE, 14.0f, 3);
            }
            return null;
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("精华字段识别失败: " + t);
            return null;
        }
    }

    /**
     * 把服务端返回的 elementTypes（"[11]" / "[1, 2]"）翻成可读标签。
     * 号码含义随宿主版本变化，这里按看护版实测映射，未知号码保留数字。
     */
    private static String essTypeLabels(String raw) {
        try {
            String s = raw.trim();
            if (s.startsWith("[")) s = s.substring(1);
            if (s.endsWith("]")) s = s.substring(0, s.length() - 1);
            if (s.trim().isEmpty()) return "";
            StringBuilder out = new StringBuilder();
            for (String part : s.split(",")) {
                String num = part.trim();
                if (num.isEmpty()) continue;
                String label;
                switch (num) {
                    case "1":  label = "文本"; break;
                    case "2":  label = "图片"; break;
                    case "3":  label = "文件"; break;
                    case "4":  label = "语音"; break;
                    case "5":  label = "视频"; break;
                    case "6":  label = "表情"; break;
                    case "7":  label = "回复"; break;
                    case "8":  label = "系统提示"; break;
                    case "9":  label = "卡片"; break;
                    case "10": label = "商城表情"; break;
                    case "11": label = "动态表情"; break;
                    case "12": label = "合并转发"; break;
                    case "13": label = "GIF"; break;
                    case "16": label = "Markdown"; break;
                    case "19": label = "录音"; break;
                    case "21": label = "表情气泡"; break;
                    case "22": label = "位置"; break;
                    default:   label = "元素" + num; break;
                }
                if (out.length() > 0) out.append(" / ");
                out.append(label);
            }
            return out.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** 卡片 bytesData 里抠出 prompt / desc */
    private static String essArkPrompt(String bytesData) {
        try {
            if (bytesData == null || bytesData.isEmpty()) {
                return "";
            }
            org.json.JSONObject ark = new org.json.JSONObject(bytesData);
            String prompt = ark.optString("prompt", "");
            if (!prompt.isEmpty()) {
                return prompt;
            }
            org.json.JSONObject meta = ark.optJSONObject("meta");
            if (meta == null) {
                return "";
            }
            java.util.Iterator<String> keys = meta.keys();
            while (keys.hasNext()) {
                org.json.JSONObject sub = meta.optJSONObject(keys.next());
                if (sub == null) continue;
                String p = sub.optString("prompt", "");
                if (!p.isEmpty()) return p;
                String d = sub.optString("desc", "");
                if (!d.isEmpty()) return d;
                String ti = sub.optString("title", "");
                if (!ti.isEmpty()) return ti;
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    /** 未知元素的兜底：从 JSON 里搜出可读文本 */
    private static String essFieldGuess(org.json.JSONObject el) {
        try {
            StringBuilder sb = new StringBuilder();
            java.util.Iterator<String> keys = el.keys();
            while (keys.hasNext() && sb.length() < 200) {
                String k = keys.next();
                if ("elementId".equals(k) || "elementType".equals(k)
                        || "serialVersionUID".equals(k) || "extBufForUI".equals(k)) {
                    continue;
                }
                Object v = el.opt(k);
                if (v instanceof org.json.JSONObject) {
                    org.json.JSONObject o = (org.json.JSONObject) v;
                    for (String fk : new String[]{"faceName", "content", "fileName",
                            "name", "text", "summary", "prompt", "desc", "title"}) {
                        String s = o.optString(fk, "");
                        if (!s.isEmpty()) {
                            sb.append(s).append(' ');
                            break;
                        }
                    }
                } else if (v instanceof String) {
                    String s = (String) v;
                    if (!s.isEmpty() && !s.startsWith("{") && !s.startsWith("[")) {
                        sb.append(s).append(' ');
                    }
                }
            }
            return sb.toString().trim();
        } catch (Throwable ignored) {
            return "";
        }
    }

    /**
     * 动态/商城表情渲染：优先加载本地 emoji 大图（staticFacePath /
     * dynamicFacePath），否则用 faceName 文本。
     */
    /**
     * 动态/商城表情渲染：优先本地 emoji 大图，其次表情包网络图，最后才文本。
     *
     * ===== 本轮改造 =====
     * 旧实现只找 staticFacePath / dynamicFacePath 两个本地路径，
     * 表情缓存被清理后就只剩一个 "[诶呀]" 文本 ——
     * 看着像"用 emoji 代替了表情"。
     *
     * 现在增加网络兜底：
     *   1) 本地 staticFacePath（.png）
     *   2) 本地 dynamicFacePath（目录，取第一张图）
     *   3) emojiId / emojiPackageId 拼腾讯表情 CDN 地址下载
     *   4) 全失败才显示 faceName 文本
     *
     * 图片可点击全屏查看。
     */
    private static android.view.View essenceMarketFaceView(
            final android.content.Context ctx, org.json.JSONObject f) {
        try {
            final String faceName = f.optString("faceName", "");

            /* ① 本地图片 */
            String[] paths = new String[]{
                    f.optString("staticFacePath", ""),
                    f.optString("dynamicFacePath", "")
            };
            for (String path : paths) {
                String real = resolveEmojiLocalFile(path);
                if (real == null) continue;
                android.graphics.Bitmap bmp = decodeScaled(real, 480);
                if (bmp != null) {
                    return emojiBox(ctx, bmp, real, faceName);
                }
            }

            /* ② 网络兜底：腾讯表情 CDN */
            java.util.ArrayList<String> urls = new java.util.ArrayList<String>();
            try {
                String emojiId = f.optString("emojiId", "");
                long pkgId = f.optLong("emojiPackageId", 0L);
                String key = f.optString("key", "");
                /*
                 * 腾讯表情 CDN（顺序：静态 PNG 最准，其次 GIF 动画，最后 key 兜底）。
                 * 包 ID 需要转 16 进制小写。
                 */
                if (!emojiId.isEmpty() && pkgId > 0) {
                    String hexPkg = Long.toHexString(pkgId);
                    urls.add("https://gxh.vip.qq.com/club/item/parcel/item/"
                            + hexPkg + "/" + emojiId + "/300.png");
                    urls.add("https://gxh.vip.qq.com/club/item/parcel/item/"
                            + hexPkg + "/" + emojiId + "/raw300.gif");
                }
                if (!key.isEmpty()) {
                    urls.add("https://p.qpic.cn/qq_expression/" + key + "/0");
                }
            } catch (Throwable ignored) {
            }

            final android.widget.LinearLayout box = new android.widget.LinearLayout(ctx);
            box.setOrientation(1);
            android.widget.TextView ph = text(ctx,
                    faceName.isEmpty() ? "😀 表情加载中…" : (faceName + "（加载中…）"),
                    HINT, 15.0f, 3);
            box.addView(ph);

            if (!urls.isEmpty()) {
                final java.util.ArrayList<String> fu = urls;
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        android.graphics.Bitmap bmp = null;
                        for (String u : fu) {
                            bmp = downloadBitmap(u);
                            if (bmp != null) break;
                        }
                        final android.graphics.Bitmap fb = bmp;
                        box.post(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    box.removeAllViews();
                                    if (fb != null) {
                                        box.addView(emojiBox(ctx, fb, null, faceName));
                                    } else {
                                        box.addView(text(ctx,
                                                faceName.isEmpty() ? "[动态表情]" : faceName,
                                                TITLE, 16.0f, 3));
                                    }
                                } catch (Throwable ignored) {
                                }
                            }
                        });
                    }
                }, "essence-emoji").start();
                return box;
            }

            return text(ctx, faceName.isEmpty() ? "[动态表情]" : faceName, TITLE, 16.0f, 3);
        } catch (Throwable t) {
            return text(ctx, "[动态表情]", TITLE, 16.0f, 3);
        }
    }

    /** 把 emoji 路径解析成真实可读文件（目录则取其中第一张图） */
    private static String resolveEmojiLocalFile(String path) {
        try {
            if (path == null || path.isEmpty()) return null;
            java.io.File file = new java.io.File(path);
            if (file.isFile() && file.length() > 0) {
                return path;
            }
            if (file.isDirectory()) {
                java.io.File[] kids = file.listFiles();
                if (kids != null) {
                    for (java.io.File k : kids) {
                        String n = k.getName().toLowerCase(java.util.Locale.US);
                        if (k.isFile() && k.length() > 0
                                && (n.endsWith(".png") || n.endsWith(".webp")
                                || n.endsWith(".jpg") || n.endsWith(".gif"))) {
                            return k.getAbsolutePath();
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** 表情展示容器（可点击放大） */
    private static android.view.View emojiBox(final android.content.Context ctx,
                                              android.graphics.Bitmap bmp,
                                              final String source,
                                              String faceName) {
        android.widget.LinearLayout box = new android.widget.LinearLayout(ctx);
        box.setOrientation(0);
        box.setGravity(16);

        android.widget.ImageView iv = new android.widget.ImageView(ctx);
        iv.setImageBitmap(bmp);
        iv.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        iv.setAdjustViewBounds(true);
        int max = dp(ctx, 96);
        iv.setMaxWidth(max);
        iv.setMaxHeight(max);
        box.addView(iv, new android.widget.LinearLayout.LayoutParams(-2, -2));

        if (faceName != null && !faceName.isEmpty()) {
            android.widget.TextView tv = text(ctx, faceName, HINT, 12.0f, 3);
            android.widget.LinearLayout.LayoutParams lp =
                    new android.widget.LinearLayout.LayoutParams(-2, -2);
            lp.leftMargin = dp(ctx, 6.0f);
            box.addView(tv, lp);
        }

        iv.setClickable(true);
        iv.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                try {
                    showEssenceImageFullscreen(ctx, source, bmp);
                } catch (Throwable ignored) {
                }
            }
        });
        return box;
    }

    /**
     * 媒体（图片/视频/GIF）缩略图渲染：
     * 有 sourcePath/thumbPath 落盘文件时加载本地图，否则显示类型占位。
     */
    /**
     * 精华消息的媒体渲染（图片 / 视频 / GIF）。
     *
     * ===== 本轮改造 =====
     * 旧实现只认本地文件（sourcePath / thumbPath），
     * 而这些路径在本机常常不存在（消息是别人发的、清理过缓存），
     * 于是永远只显示一个 emoji 占位。
     *
     * 新实现分三层：
     *   1) 本地文件（sourcePath / thumbPath，最快）
     *   2) 服务端/腾讯 CDN 的图片 URL（异步下载后显示）
     *   3) 真的拿不到才退回文字占位
     *
     * 图片点击可全屏查看；视频会显示封面并标注时长。
     */
    private static android.view.View essenceMediaView(
            android.content.Context ctx,
            org.json.JSONObject mediaObj, String fallbackLabel) {
        try {
            boolean isVideo = fallbackLabel.contains("视频");
            boolean isGif = fallbackLabel.contains("GIF");

            /* ① 先找本地文件（最快，无需网络） */
            String local = firstExistingLocalMedia(mediaObj);
            if (local != null) {
                android.graphics.Bitmap bmp = decodeScaled(local, 720);
                if (bmp != null) {
                    return essenceImageBox(ctx, bmp, local, isVideo, isGif, mediaObj);
                }
            }

            /* ② 本地没有：收集可能的网络 URL，异步下载 */
            java.util.ArrayList<String> urls = collectMediaUrls(mediaObj);
            android.widget.FrameLayout holder = new android.widget.FrameLayout(ctx);
            android.widget.LinearLayout.LayoutParams hlp =
                    new android.widget.LinearLayout.LayoutParams(-1, -2);
            holder.setLayoutParams(hlp);

            /* 先放占位 */
            android.widget.TextView ph = text(ctx, fallbackLabel + "（加载中…）",
                    HINT, 13.0f, 3);
            holder.addView(ph);

            if (urls.isEmpty()) {
                /* 连 URL 都没有：纯文字占位 */
                return text(ctx, fallbackLabel, TITLE, 14.0f, 3);
            }

            final String firstUrl = urls.get(0);
            new Thread(new Runnable() {
                @Override
                public void run() {
                    android.graphics.Bitmap bmp = downloadBitmap(firstUrl);
                    if (bmp == null) {
                        bmp = tryOtherUrls(urls);
                    }
                    final android.graphics.Bitmap fb = bmp;
                    holder.post(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                holder.removeAllViews();
                                if (fb != null) {
                                    holder.addView(essenceImageBox(ctx, fb, firstUrl,
                                            isVideo, isGif, mediaObj));
                                } else {
                                    holder.addView(text(ctx,
                                            fallbackLabel + "（加载失败）",
                                            HINT, 13.0f, 3));
                                }
                            } catch (Throwable ignored) {
                            }
                        }
                    });
                }
            }, "essence-media").start();
            return holder;
        } catch (Throwable t) {
            return text(ctx, fallbackLabel, TITLE, 14.0f, 3);
        }
    }

    /** 在 mediaObj 里找第一个真实存在的本地文件 */
    private static String firstExistingLocalMedia(org.json.JSONObject o) {
        try {
            String sp = o.optString("sourcePath", "");
            if (sp != null && !sp.isEmpty() && new java.io.File(sp).isFile()) {
                return sp;
            }
            Object thumb = o.opt("thumbPath");
            if (thumb instanceof java.util.Map) {
                for (Object v : ((java.util.Map<?, ?>) thumb).values()) {
                    if (v == null) continue;
                    String p = String.valueOf(v);
                    try {
                        if (p.startsWith("{")) {
                            p = new org.json.JSONObject(p).optString("path", "");
                        }
                    } catch (Throwable ignored) {
                    }
                    if (p != null && !p.isEmpty() && new java.io.File(p).isFile()) {
                        return p;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** 收集 mediaObj 里所有可下载的图片 URL */
    private static java.util.ArrayList<String> collectMediaUrls(org.json.JSONObject o) {
        java.util.ArrayList<String> out = new java.util.ArrayList<String>();
        try {
            /*
             * 关键字段说明（逆向 MsgElement 得到）：
             *   originImageUrl —— 原图下载路径（/download?appid=... 形式，需拼 CDN 前缀）
             *   thumbUrl       —— 缩略图
             *   sourcePath / thumbPath —— 本地路径（不可直接当 URL）
             */
            for (String k : new String[]{"originImageUrl", "thumbUrl",
                    "sourceUrl", "url", "downloadUrl", "picUrl"}) {
                String v = o.optString(k, "");
                if (v == null || v.isEmpty()) continue;
                if (v.startsWith("http://") || v.startsWith("https://")) {
                    out.add(v);
                } else if (v.startsWith("/download")) {
                    /* 腾讯 CDN 相对路径 */
                    out.add("https://gchat.qpic.cn" + v);
                }
            }
            /* 有些版本把 URL 放在数组里 */
            org.json.JSONArray arr = o.optJSONArray("urls");
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    String v = arr.optString(i, "");
                    if (v.startsWith("http")) out.add(v);
                }
            }
            /*
             * ===== 修复「精华里的图片只显示占位，不显示真图」=====
             *
             * 实测服务端下发的 picElement 只有这几个字段：
             *   md5HexStr / fileName / fileUuid / picType
             * 完全没有 originImageUrl / sourcePath / thumbPath，
             * 所以上面那圈 URL 收集拿到空列表 → 图片永远显示占位。
             *
             * 补救：用 fileUuid + md5 拼腾讯图片 CDN。
             * 这些地址是 QQ 图片服务的公开形式，不需要鉴权：
             *   群图   https://gchat.qpic.cn/gchatpic_new/0/0-0-<MD5上>/
             *   通用   https://gchat.qpic.cn/qmeetpic/0/0-0-<MD5>/
             * 先试最通用的形式，再试带 fileUuid 的形式。
             */
            /*
             * 用 md5 拼 CDN（格式取自宿主自己的
             * momoi.mod.qqpro.msg.PicElementKt.getImageUrlFromMd5，
             * 逆向确认唯一正确形式 —— 多写 uuid 会 404）：
             *
             *   https://gchat.qpic.cn/gchatpic_new/0/0-0-<MD5大写>/0
             */
            String md5 = o.optString("md5HexStr", "");
            if (md5 != null && md5.length() >= 32) {
                String up = md5.toUpperCase(java.util.Locale.ROOT);
                out.add("https://gchat.qpic.cn/gchatpic_new/0/0-0-" + up + "/0");
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    /** 依次尝试备选 URL */
    private static android.graphics.Bitmap tryOtherUrls(java.util.ArrayList<String> urls) {
        for (int i = 1; i < urls.size(); i++) {
            android.graphics.Bitmap b = downloadBitmap(urls.get(i));
            if (b != null) return b;
        }
        return null;
    }

    /** 下载并解码（限制尺寸，避免糊掉内存） */
    private static android.graphics.Bitmap downloadBitmap(String url) {
        java.io.InputStream is = null;
        java.net.HttpURLConnection conn = null;
        try {
            conn = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(12000);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                return null;
            }
            is = conn.getInputStream();
            android.graphics.BitmapFactory.Options opt =
                    new android.graphics.BitmapFactory.Options();
            opt.inJustDecodeBounds = true;
            byte[] data = readAllBytes(is, 6 * 1024 * 1024);
            if (data == null || data.length == 0) {
                return null;
            }
            android.graphics.BitmapFactory.decodeByteArray(data, 0, data.length, opt);
            int scale = 1;
            int max = Math.max(opt.outWidth, opt.outHeight);
            while (max / scale > 1080) {
                scale *= 2;
            }
            opt.inJustDecodeBounds = false;
            opt.inSampleSize = scale;
            return android.graphics.BitmapFactory.decodeByteArray(data, 0, data.length, opt);
        } catch (Throwable ignored) {
            return null;
        } finally {
            try { if (is != null) is.close(); } catch (Throwable ignored) {}
            try { if (conn != null) conn.disconnect(); } catch (Throwable ignored) {}
        }
    }

    private static byte[] readAllBytes(java.io.InputStream is, int max) {
        try {
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) > 0) {
                bos.write(buf, 0, n);
                if (bos.size() > max) break;
            }
            return bos.toByteArray();
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** 按最长边限制解码本地图片 */
    private static android.graphics.Bitmap decodeScaled(String path, int maxSide) {
        try {
            android.graphics.BitmapFactory.Options opt =
                    new android.graphics.BitmapFactory.Options();
            opt.inJustDecodeBounds = true;
            android.graphics.BitmapFactory.decodeFile(path, opt);
            int scale = 1;
            int max = Math.max(opt.outWidth, opt.outHeight);
            while (max / scale > maxSide) {
                scale *= 2;
            }
            opt.inJustDecodeBounds = false;
            opt.inSampleSize = scale;
            return android.graphics.BitmapFactory.decodeFile(path, opt);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * 组装一个「可点击查看大图」的图片容器。
     *
     * @param fullSource 完整图来源（本地路径或 http URL），点击时用它加载大图
     */
    private static android.view.View essenceImageBox(final android.content.Context ctx,
                                                     android.graphics.Bitmap bmp,
                                                     final String fullSource,
                                                     boolean isVideo,
                                                     boolean isGif,
                                                     org.json.JSONObject mediaObj) {
        android.widget.LinearLayout box = new android.widget.LinearLayout(ctx);
        box.setOrientation(1);

        android.widget.ImageView iv = new android.widget.ImageView(ctx);
        iv.setImageBitmap(bmp);
        iv.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        iv.setAdjustViewBounds(true);
        int maxH = dp(ctx, 150);
        iv.setMaxHeight(maxH);
        /* 圆角，视觉上和宿主一致 */
        try {
            android.graphics.drawable.GradientDrawable bg =
                    new android.graphics.drawable.GradientDrawable();
            bg.setColor(0xFF1A1C1F);
            bg.setCornerRadius(dp(ctx, 6.0f));
            iv.setBackground(bg);
            iv.setClipToOutline(true);
        } catch (Throwable ignored) {
        }
        box.addView(iv, new android.widget.LinearLayout.LayoutParams(-1, -2));

        /* 视频/GIF 角标 */
        if (isVideo || isGif) {
            android.widget.TextView tag = text(ctx,
                    isVideo ? ("▶ 视频" + videoDurationLabel(mediaObj))
                            : "GIF",
                    -1, 11.0f, 3);
            tag.setPadding(dp(ctx, 5.0f), dp(ctx, 1.0f), dp(ctx, 5.0f), dp(ctx, 1.0f));
            android.graphics.drawable.GradientDrawable tbg =
                    new android.graphics.drawable.GradientDrawable();
            tbg.setColor(0xB3000000);
            tbg.setCornerRadius(dp(ctx, 4.0f));
            tag.setBackground(tbg);
            box.addView(tag, withTop(ctx, -22.0f));
        }

        /* 点击查看大图 */
        iv.setClickable(true);
        iv.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                try {
                    showEssenceImageFullscreen(ctx, fullSource, bmp);
                } catch (Throwable t) {
                    toast(ctx, "打开失败：" + t);
                }
            }
        });
        return box;
    }

    /** 视频时长文案 */
    private static String videoDurationLabel(org.json.JSONObject o) {
        try {
            long d = o.optLong("duration", 0L);
            if (d <= 0) d = o.optLong("videoTime", 0L);
            if (d <= 0) {
                Object td = o.opt("thumbPath");
                /* 有些版本把时长放在 fileSize 之外的字段，拿不到就不显示 */
            }
            if (d > 0) {
                long sec = d > 1000 ? d / 1000 : d;
                return "  " + (sec / 60) + ":" + String.format("%02d", sec % 60);
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    /**
     * 全屏查看大图（图片 / 视频封面 / GIF）。
     * 支持双指缩放与拖动。
     */
    private static void showEssenceImageFullscreen(final android.content.Context ctx,
                                                   final String source,
                                                   android.graphics.Bitmap preview) {
        final android.app.Dialog d = new android.app.Dialog(ctx);
        d.requestWindowFeature(1);
        d.setCanceledOnTouchOutside(true);

        android.widget.FrameLayout root = new android.widget.FrameLayout(ctx);
        root.setBackgroundColor(0xFF000000);

        final android.widget.ImageView iv = new android.widget.ImageView(ctx);
        iv.setScaleType(android.widget.ImageView.ScaleType.MATRIX);
        iv.setImageBitmap(preview);
        root.addView(iv, new android.widget.FrameLayout.LayoutParams(-1, -1));

        /* 双指缩放 + 拖动 */
        final android.graphics.Matrix mtx = new android.graphics.Matrix();
        iv.setImageMatrix(mtx);
        final float[] last = new float[2];
        final float[] startDist = new float[]{0f};
        final float[] startScale = new float[]{1f};
        iv.setOnTouchListener(new android.view.View.OnTouchListener() {
            private float dsq(float x1, float y1, float x2, float y2) {
                float dx = x1 - x2, dy = y1 - y2;
                return (float) Math.sqrt(dx * dx + dy * dy);
            }

            @Override
            public boolean onTouch(android.view.View v, android.view.MotionEvent e) {
                try {
                    int act = e.getActionMasked();
                    if (act == android.view.MotionEvent.ACTION_DOWN) {
                        last[0] = e.getX();
                        last[1] = e.getY();
                    } else if (act == android.view.MotionEvent.ACTION_POINTER_DOWN
                            && e.getPointerCount() == 2) {
                        startDist[0] = dsq(e.getX(0), e.getY(0), e.getX(1), e.getY(1));
                    } else if (act == android.view.MotionEvent.ACTION_MOVE) {
                        if (e.getPointerCount() == 2 && startDist[0] > 10f) {
                            float cd = dsq(e.getX(0), e.getY(0), e.getX(1), e.getY(1));
                            float f = cd / startDist[0];
                            startDist[0] = cd;
                            startScale[0] *= f;
                            if (startScale[0] < 0.6f) startScale[0] = 0.6f;
                            if (startScale[0] > 8f) startScale[0] = 8f;
                            mtx.postScale(f, f, e.getX(0), e.getY(0));
                            iv.setImageMatrix(mtx);
                        } else {
                            float dx = e.getX() - last[0];
                            float dy = e.getY() - last[1];
                            last[0] = e.getX();
                            last[1] = e.getY();
                            mtx.postTranslate(dx, dy);
                            iv.setImageMatrix(mtx);
                        }
                    }
                } catch (Throwable ignored) {
                }
                return true;
            }
        });

        /* 若预览是缩略图，后台加载大图替换 */
        if (source != null && !source.isEmpty()) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    final android.graphics.Bitmap big;
                    if (source.startsWith("http")) {
                        big = downloadBitmap(source);
                    } else {
                        big = android.graphics.BitmapFactory.decodeFile(source);
                    }
                    if (big == null) return;
                    iv.post(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                iv.setImageBitmap(big);
                            } catch (Throwable ignored) {
                            }
                        }
                    });
                }
            }, "essence-big").start();
        }

        /* 关闭按钮 */
        android.widget.TextView close = new android.widget.TextView(ctx);
        close.setText("×");
        close.setTextSize(22f);
        close.setTextColor(-1);
        close.setGravity(17);
        close.setPadding(dp(ctx, 12.0f), 0, dp(ctx, 12.0f), 0);
        android.widget.FrameLayout.LayoutParams clp =
                new android.widget.FrameLayout.LayoutParams(dp(ctx, 44.0f), dp(ctx, 44.0f));
        clp.gravity = 0x35;   /* TOP|END */
        close.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                try { d.dismiss(); } catch (Throwable ignored) {}
            }
        });
        root.addView(close, clp);

        d.setContentView(root);
        if (d.getWindow() != null) {
            android.view.WindowManager.LayoutParams a = d.getWindow().getAttributes();
            a.width = -1;
            a.height = -1;
            d.getWindow().setAttributes(a);
            d.getWindow().setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(0xFF000000));
        }
        d.show();
    }

    private static String essTimeStr(long ts) {
        try {
            if (ts <= 0) {
                return "";
            }
            long ms = ts < 100000000000L ? ts * 1000L : ts;
            return new java.text.SimpleDateFormat("MM-dd HH:mm", java.util.Locale.US)
                    .format(new java.util.Date(ms));
        } catch (Throwable ignored) {
            return "";
        }
    }


    public static void openGroupMsgStats(final android.content.Context context, final long groupUin, final String groupName) {
        try {
            android.app.Dialog dialog = new android.app.Dialog(context);
            dialog.requestWindowFeature(1);
            dialog.setCanceledOnTouchOutside(true);
            android.widget.ScrollView scroll = new android.widget.ScrollView(context);
            android.widget.LinearLayout root = new android.widget.LinearLayout(context);
            root.setOrientation(1);
            root.setBackgroundColor(-15657960);
            int pad = dp(context, 16.0f);
            root.setPadding(pad, dp(context, 14.0f), pad, dp(context, 16.0f));

            // 标题栏
            android.widget.LinearLayout header = new android.widget.LinearLayout(context);
            header.setOrientation(0);
            header.setGravity(16);
            header.addView(text(context, "消息数据", TITLE, 17.0f, 3),
                    new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
            android.widget.TextView close = text(context, "关闭", ACCENT, 13.0f, 17);
            close.setPadding(dp(context, 10.0f), dp(context, 4.0f), 0, dp(context, 4.0f));
            close.setClickable(true);
            close.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View v) {
                    try { dialog.dismiss(); } catch (Throwable ignored) {}
                }
            });
            header.addView(close);
            root.addView(header, rootLp());
            root.addView(text(context, groupName + "（" + String.valueOf(groupUin) + "）", SUB, 12.5f, 3), withTop(context, 4.0f));

            // 天数输入
            android.widget.EditText etDays = edit(context,
                    String.valueOf(com.tencent.qqlitepro.util.Config.groupStatDays(context)),
                    "统计天数（1-7，默认 7）", 1);
            /*
             * ===== 修复「输入超范围/负数也能统计」=====
             *
             * 原实现只在点「开始统计」时做 clamp，
             * 但输入框本身接受任意字符（-99 / 999 / abc 都能敲进去），
             * 用户看到自己输的值没被纠正，就以为真的按那个范围统计了。
             *
             * 现在：输入时就过滤成纯数字，并在失焦/回车时强制落到 1~7。
             */
            try {
                etDays.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
                etDays.setKeyListener(android.text.method.DigitsKeyListener
                        .getInstance("01234567"));
                etDays.addTextChangedListener(new android.text.TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int a, int b, int c) {
                    }

                    @Override
                    public void onTextChanged(CharSequence s, int a, int b, int c) {
                    }

                    @Override
                    public void afterTextChanged(android.text.Editable e) {
                        try {
                            String t = e == null ? "" : e.toString().trim();
                            if (t.isEmpty()) return;
                            int v;
                            try {
                                v = Integer.parseInt(t);
                            } catch (Throwable ex) {
                                e.clear();
                                e.append("7");
                                return;
                            }
                            if (v > 7) {
                                e.clear();
                                e.append("7");
                            } else if (v < 1 && t.length() >= 1) {
                                /* 0 或负数：直接纠正为 1 */
                                e.clear();
                                e.append("1");
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                });
            } catch (Throwable ignored) {
            }
            sStatDays = etDays;
            android.widget.LinearLayout daysCard = filledCard(context);
            daysCard.addView(text(context, "统计范围（天）", TITLE, 14.0f, 8388611), rootLp());
            daysCard.addView(editInCard(context, etDays), inputLp());
            root.addView(daysCard, withTop(context, 10.0f));

            // 结果区
            final android.widget.TextView resultView = text(context, "点击下方按钮开始统计", HINT, 13.0f, 3);
            resultView.setLineSpacing(dp(context, 4.0f), 1.0f);
            root.addView(resultView, withTop(context, 10.0f));
            /* 排行榜容器：每行 头像 + 昵称(QQ号) + 条数 */
            final android.widget.LinearLayout rankBox = new android.widget.LinearLayout(context);
            rankBox.setOrientation(1);
            root.addView(rankBox, withTop(context, 6.0f));

            final java.util.List<String[]> fRankData = new java.util.ArrayList<String[]>();
            final int[] fTotal = new int[]{0};
            /* 统计区间（用于复制模板里的「时间段」） */
            final long[] fStatsStart = new long[]{0L};
            final long[] fStatsEnd = new long[]{0L};
            final int[] fDaysArr = new int[]{7};
            final android.content.Context fCtx = context;

            /*
             * 「停止统计」按钮：消息量大时随时可中断，已统计部分仍然有效。
             * 默认隐藏，统计开始后显示；结束后自动隐藏。
             */
            final android.widget.TextView stopBtn = (android.widget.TextView)
                    saveButton(context, "停止统计", new Runnable() {
                        @Override
                        public void run() {
                            try {
                                com.tencent.qqlitepro.http.QqKernel.stopGroupMsgStats();
                                resultView.setText("正在停止…（已扫描部分将保留）");
                            } catch (Throwable ignored) {
                            }
                        }
                    });
            stopBtn.setVisibility(android.view.View.GONE);
            root.addView(stopBtn, withTop(context, 8.0f));

            // 统计按钮
            android.view.View statBtn = saveButton(context, "开始统计", new Runnable() {
                @Override
                public void run() {
                    try {
                        int days = 7;
                        String rawDays = "";
                        try {
                            rawDays = sStatDays.getText().toString().trim();
                            days = Integer.parseInt(rawDays);
                        } catch (Throwable ignored) {
                        }
                        final int fDays = Math.max(1, Math.min(7, days));
                        /* 输入被自动纠正时给用户一个明确反馈，避免以为按原值统计 */
                        if (!String.valueOf(fDays).equals(rawDays)) {
                            try {
                                sStatDays.setText(String.valueOf(fDays));
                            } catch (Throwable ignored) {
                            }
                            toast(fCtx, "统计天数已调整为 " + fDays + " 天（范围 1-7）");
                        }
                        com.tencent.qqlitepro.util.Config.setGroupStatDays(fCtx, fDays);
                        /* 需求：每次点击开始统计后，先清除已显示的结果 */
                        rankBox.removeAllViews();
                        /* 重置 ETA 状态，避免沿用上一次统计的速率 */
                        sEtaRate = 0.0;
                        sEtaLastFetched = -1;
                        sEtaLastAt = 0L;
                        stopBtn.setVisibility(android.view.View.VISIBLE);
                        /* 只保留一条：原代码连写两次 setText，前一行是废代码 */
                        resultView.setText("已加载:0 条\n命中:0 条\n预计完成: 计算中…");

                        /*
                         * 唯一的 UI 刷新源：每 300ms 读一次全局计数。
                         * 数据侧按"逐条"更新 sStatsFetched / sStatsHits，
                         * 所以数字会快速跳动而不是每秒 +1。
                         */
                        final android.os.Handler uiTick =
                                new android.os.Handler(android.os.Looper.getMainLooper());
                        final long uiStart = System.currentTimeMillis();
                        final Runnable uiTask = new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    boolean running =
                                            com.tencent.qqlitepro.http.QqKernel.sStatsRunning
                                            && !com.tencent.qqlitepro.http.QqKernel
                                                    .sStatsStopRequested;
                                    if (!running) {
                                        return;   /* 结束/已请求停止 → 停止 ticker */
                                    }
                                    int f = com.tencent.qqlitepro.http.QqKernel.sStatsFetched;
                                    int h = com.tencent.qqlitepro.http.QqKernel.sStatsHits;
                                    long el = System.currentTimeMillis() - uiStart;
                                    resultView.setText("已加载:" + f + " 条"
                                            + "\n命中:" + h + " 条"
                                            + "\n预计完成: " + computeEta(f, el));
                                } catch (Throwable ignored) {}
                                uiTick.postDelayed(this, 300L);
                            }
                        };
                        uiTick.postDelayed(uiTask, 300L);
                        new Thread(new Runnable() {
                            @Override
                            public void run() {
                                final com.tencent.qqlitepro.http.QqKernel.GroupMsgStats st =
                                        com.tencent.qqlitepro.http.QqKernel.groupMsgStats(groupUin, fDays,
                                                new com.tencent.qqlitepro.http.QqKernel.StatsProgress() {
                                                    @Override
                                                    public void onProgress(final int fetched,
                                                                           final int hits,
                                                                           final int estimated,
                                                                           final long elapsedMs) {
                                                        /* UI 由 ticker 统一刷新，这里只更新全局计数 */
                                                        try {
                                                            com.tencent.qqlitepro.http.QqKernel
                                                                    .sStatsFetched = fetched;
                                                            com.tencent.qqlitepro.http.QqKernel
                                                                    .sStatsHits = hits;
                                                        } catch (Throwable ignored) {}
                                                    }
                                                });
                                new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() {
                                    @Override
                                    public void run() {
                                        try {
                                            stopBtn.setVisibility(android.view.View.GONE);
                                        } catch (Throwable ignored) {}
                                        if (st.error != null && !st.error.isEmpty()) {
                                            resultView.setText("统计失败：" + st.error);
                                            return;
                                        }
                                        StringBuilder sb = new StringBuilder();
                                        if (st.stopped) {
                                            sb.append("（已手动停止，以下为已扫描部分）\n");
                                        }
                                        sb.append("近 ").append(st.days).append(" 天消息总数：").append(st.total);
                                        sb.append("\n扫描 ").append(st.fetched).append(" 条");
                                        sb.append(" · 覆盖 ").append(st.msgTypeCount).append(" 种消息类型");
                                        sb.append(" · 耗时 ").append(st.costMs / 1000.0).append(" 秒");
                                        /*
                                         * 时间段：起点(推算) - 终点(点击统计那一刻)。
                                         * 截图与复制都复用这段文本，所以两边会一致。
                                         */
                                        if (st.startMs > 0L && st.endMs > 0L) {
                                            sb.append("\n时间段：")
                                                    .append(com.tencent.qqlitepro.http.QqKernel
                                                            .formatStatsTime(st.startMs))
                                                    .append(" - ")
                                                    .append(com.tencent.qqlitepro.http.QqKernel
                                                            .formatStatsTime(st.endMs));
                                        }
                                        resultView.setText(sb.toString());
                                        /* 排行榜：头像 + 昵称(QQ号) + 条数 */
                                        rankBox.removeAllViews();
                                        int limit = Math.min(15, st.rank.size());
                                        for (int i = 0; i < limit; i++) {
                                            String[] one = st.rank.get(i);
                                            rankBox.addView(renderRankRow(context, i + 1, one[0], one[1], one[2]),
                                                    rootLp());
                                        }
                                        if (st.rank.isEmpty()) {
                                            rankBox.addView(text(context, "（无数据）", HINT, 12.5f, 3), rootLp());
                                        }
                                        /* 供"复制结果"使用 */
                                        fRankData.clear();
                                        fRankData.addAll(st.rank);
                                        fTotal[0] = (int) st.total;
                                        fStatsStart[0] = st.startMs;
                                        fStatsEnd[0] = st.endMs;
                                        fDaysArr[0] = st.days;
                                    }
                                });
                            }
                        }, "group-stat").start();
                    } catch (Throwable th) {
                        com.tencent.qqlitepro.util.Log.w("群统计异常: " + th);
                    }
                }
            });
            root.addView(statBtn, withTop(context, 12.0f));

            /* 复制结果：按指定格式生成文本并写入剪贴板 */
            final android.content.Context fCtxCopy = context;

            android.view.View copyBtn = saveButton(context, "复制结果", new Runnable() {
                @Override
                public void run() {
                    try {
                        if (fRankData.isEmpty()) {
                            toast(fCtxCopy, "请先点击「开始统计」");
                            return;
                        }
                        StringBuilder sb = new StringBuilder();
                        sb.append("本群(").append(groupUin).append(")近")
                                .append(fDaysArr[0]).append("天发言统计:\n");
                        sb.append("总数量:").append(fTotal[0]).append("\n");
                        /*
                         * 时间段：开始时间(推算) - 当前时间
                         * 格式「yyyy MM dd HH mm ss」，与用户指定模板一致。
                         */
                        long sMs = fStatsStart[0];
                        long eMs = fStatsEnd[0];
                        if (sMs <= 0L || eMs <= 0L) {
                            /* 兜底：结果里没带区间时按同样规则现算 */
                            long[] r = com.tencent.qqlitepro.http.QqKernel
                                    .statsTimeRange(fDaysArr[0]);
                            sMs = r[0];
                            eMs = r[1];
                        }
                        sb.append("时间段:")
                                .append(com.tencent.qqlitepro.http.QqKernel.formatStatsTime(sMs))
                                .append("-")
                                .append(com.tencent.qqlitepro.http.QqKernel.formatStatsTime(eMs))
                                .append("\n");
                        sb.append("发言排行榜:\n");
                        int n = Math.min(20, fRankData.size());
                        for (int i = 0; i < n; i++) {
                            String[] one = fRankData.get(i);
                            long qq = resolveQqUin(one[2]);
                            /* 模板格式：1.昵称(QQ号) 15条 */
                            sb.append(i + 1).append(".")
                                    .append(one[0] == null || one[0].isEmpty() ? "未知" : one[0])
                                    .append("(").append(qq > 0 ? String.valueOf(qq)
                                            : (one[2] == null ? "?" : one[2]))
                                    .append(") ").append(one[1]).append("条\n");
                        }
                        /* 排行榜与来源之间空一行 */
                        sb.append("\n");
                        sb.append("来源于QQMax增强模块\n");
                        sb.append("官方群号:801524531");
                        android.content.ClipboardManager cm = (android.content.ClipboardManager)
                                fCtxCopy.getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(android.content.ClipData.newPlainText("stats", sb.toString()));
                            toast(fCtxCopy, "统计结果已复制到剪贴板");
                        } else {
                            toast(fCtxCopy, "剪贴板不可用");
                        }
                    } catch (Throwable th) {
                        com.tencent.qqlitepro.util.Log.w("复制统计结果失败: " + th);
                        toast(fCtxCopy, "复制失败：" + th.getMessage());
                    }
                }
            });
            root.addView(copyBtn, withTop(context, 8.0f));

            scroll.addView(root);
            dialog.setContentView(scroll);
            /* 全屏显示（含状态栏区域） */
            if (dialog.getWindow() != null) {
                android.view.WindowManager.LayoutParams attrs = dialog.getWindow().getAttributes();
                attrs.width = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
                attrs.height = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
                dialog.getWindow().setAttributes(attrs);
                dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(-15592942));
            }
            dialog.show();
        } catch (Throwable th) {
            com.tencent.qqlitepro.util.Log.w("打开消息数据失败: " + th);
        }
    }

    private static void showZanLog(final android.widget.TextView view, final String line) {
        if (view == null) return;
        new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                appendLog(view, line);
            }
        });
    }

    /* ==================== QQ动态点赞用户昵称查看 ==================== */
    private static volatile android.widget.TextView sDynZanLog;

    /** 查看最近动态的点赞用户昵称（本人/他人通用，数据来自宿主 FeedManager） */
    public static void openDynZanViewer(android.content.Context context) {
        try {
            android.app.Dialog dialog = new android.app.Dialog(context);
            dialog.requestWindowFeature(1);
            android.widget.ScrollView scroll = new android.widget.ScrollView(context);
            android.widget.LinearLayout root = new android.widget.LinearLayout(context);
            root.setOrientation(1);
            root.setBackgroundColor(-15657960);
            int pad = dp(context, 16.0f);
            root.setPadding(pad, dp(context, 14.0f), pad, dp(context, 16.0f));

            android.widget.LinearLayout header = new android.widget.LinearLayout(context);
            header.setOrientation(0);
            header.setGravity(16);
            header.addView(text(context, "动态点赞用户", TITLE, 17.0f, 3),
                    new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
            android.widget.TextView close = text(context, "关闭", ACCENT, 13.0f, 17);
            close.setPadding(dp(context, 10.0f), dp(context, 4.0f), 0, dp(context, 4.0f));
            close.setClickable(true);
            close.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View v) {
                    try { dialog.dismiss(); } catch (Throwable ignored) {}
                }
            });
            header.addView(close);
            root.addView(header, rootLp());

            final android.widget.TextView logView = text(context, "加载中…（需先打开过一次动态页让宿主缓存动态）", HINT, 13.0f, 3);
            logView.setLineSpacing(dp(context, 4.0f), 1.0f);
            sDynZanLog = logView;
            root.addView(logView, withTop(context, 10.0f));
            scroll.addView(root);
            dialog.setContentView(scroll);
            if (dialog.getWindow() != null) {
                android.view.WindowManager.LayoutParams attrs = dialog.getWindow().getAttributes();
                attrs.width = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
                attrs.height = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
                dialog.getWindow().setAttributes(attrs);
                dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(-15592942));
            }
            dialog.show();
            new Thread(new Runnable() {
                @Override
                public void run() {
                    final StringBuilder sb = new StringBuilder();
                    try {
                        java.util.List<com.tencent.qqlitepro.auto.QqDynamicScheduler.FeedRecord> list =
                                com.tencent.qqlitepro.auto.QqDynamicScheduler.snapshot();
                        if (list.isEmpty()) {
                            sb.append("暂无动态缓存。请先打开 QQ 动态页，等宿主加载动态后重试。");
                        } else {
                            int shown = 0;
                            for (com.tencent.qqlitepro.auto.QqDynamicScheduler.FeedRecord rec : list) {
                                if (shown >= 20) { sb.append("\n（仅显示最近 20 条）"); break; }
                                java.util.ArrayList<String> nicks =
                                        com.tencent.qqlitepro.auto.QqDynamicScheduler.feedZanNicks(rec.feed);
                                int total = com.tencent.qqlitepro.auto.QqDynamicScheduler.feedZanCount(rec.feed);
                                if (total <= 0 && nicks.isEmpty()) continue;
                                sb.append("【").append(rec.nick).append("】点赞 ").append(total).append(" 人\n");
                                if (nicks.isEmpty()) {
                                    sb.append("  （内核未返回点赞人昵称）\n\n");
                                } else {
                                    for (String n : nicks) {
                                        sb.append("  · ").append(n).append("\n");
                                    }
                                    sb.append("\n");
                                }
                                shown++;
                            }
                            if (shown == 0) {
                                sb.append("缓存动态均无点赞数据");
                            }
                        }
                    } catch (Throwable th) {
                        sb.append("加载失败：").append(th.getMessage());
                    }
                    final String txt = sb.toString();
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            if (sDynZanLog != null) sDynZanLog.setText(txt);
                        }
                    });
                }
            }, "dyn-zan-view").start();
        } catch (Throwable th) {
            com.tencent.qqlitepro.util.Log.w("打开动态点赞查看失败: " + th);
        }
    }

    /** 把统计结果（标题+排行）渲染成一张 Bitmap */
    private static android.graphics.Bitmap renderStatBitmap(android.content.Context context,
                                                             android.widget.TextView result,
                                                             android.view.ViewGroup rankBox) {
        try {
            float d = context.getResources().getDisplayMetrics().density;
            int width = context.getResources().getDisplayMetrics().widthPixels;
            android.widget.LinearLayout box = new android.widget.LinearLayout(context);
            box.setOrientation(1);
            box.setBackgroundColor(-15329264);
            int pad = (int) (d * 14);
            box.setPadding(pad, pad, pad, pad);
            if (result != null) {
                android.widget.TextView tv = new android.widget.TextView(context);
                tv.setText(result.getText());
                tv.setTextColor(-1);
                tv.setTextSize(15.0f);
                box.addView(tv);
            }
            if (rankBox != null) {
                android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(-1, -2);
                lp.topMargin = (int) (d * 8);
                box.addView(rankBox, lp);
            }
            int wSpec = android.view.View.MeasureSpec.makeMeasureSpec(width, android.view.View.MeasureSpec.EXACTLY);
            int hSpec = android.view.View.MeasureSpec.makeMeasureSpec(0, android.view.View.MeasureSpec.UNSPECIFIED);
            box.measure(wSpec, hSpec);
            int measured = box.getMeasuredHeight();
            if (measured <= 0 && (result == null || result.getText().length() == 0)
                    && (rankBox == null || rankBox.getChildCount() == 0)) {
                com.tencent.qqlitepro.util.Log.w("renderStatBitmap: 内容为空，无法截图");
                return null;
            }
            int h = Math.max(measured, (int) (d * 200));
            box.layout(0, 0, width, h);
            android.graphics.Bitmap bm = android.graphics.Bitmap.createBitmap(width, h,
                    android.graphics.Bitmap.Config.ARGB_8888);
            android.graphics.Canvas cv = new android.graphics.Canvas(bm);
            box.draw(cv);
            return bm;
        } catch (Throwable th) {
            com.tencent.qqlitepro.util.Log.w("renderStatBitmap 失败: " + th);
            return null;
        }
    }

    /**
     * 调宿主原生截图预览界面（momoi.mod.qqpro.hook.screenshot.ScreenshotPreview），
     * 之后"发送/保存/取消"全部交宿主处理。
     */
    private static boolean openHostScreenshotPreview(android.content.Context context, android.graphics.Bitmap bm) {
        try {
            ClassLoader cl = context.getClassLoader();
            Class<?> cls = Class.forName("momoi.mod.qqpro.hook.screenshot.ScreenshotPreview", false, cl);
            Object inst = cls.getField("INSTANCE").get(null);
            for (java.lang.reflect.Method m : cls.getDeclaredMethods()) {
                Class<?>[] ps = m.getParameterTypes();
                if (ps.length == 2 && ps[0] == android.content.Context.class && ps[1] == android.graphics.Bitmap.class) {
                    m.setAccessible(true);
                    m.invoke(inst, context, bm);
                    com.tencent.qqlitepro.util.Log.i("已打开宿主截图预览 m=" + m.getName());
                    return true;
                }
            }
            com.tencent.qqlitepro.util.Log.w("ScreenshotPreview 未找到 (Context,Bitmap) 方法");
        } catch (Throwable th) {
            com.tencent.qqlitepro.util.Log.w("宿主截图预览不可用，改用自建预览: " + th);
        }
        /* 回退：自建全屏预览（保存到相册 / 关闭） */
        return showBitmapPreview(context, bm);
    }

    /** 自建 Bitmap 全屏预览：可保存到相册，避免依赖宿主内部类 */
    private static boolean showBitmapPreview(final android.content.Context context,
                                             final android.graphics.Bitmap bm) {
        try {
            if (bm == null || context == null) {
                return false;
            }
            android.app.Dialog d = new android.app.Dialog(context);
            d.requestWindowFeature(1);
            android.widget.LinearLayout root = new android.widget.LinearLayout(context);
            root.setOrientation(1);
            root.setBackgroundColor(-15592942);
            int pad = dp(context, 10.0f);
            root.setPadding(pad, pad, pad, pad);

            android.widget.ImageView iv = new android.widget.ImageView(context);
            iv.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
            iv.setImageBitmap(bm);
            root.addView(iv, new android.widget.LinearLayout.LayoutParams(-1, 0, 1.0f));

            android.widget.LinearLayout btns = new android.widget.LinearLayout(context);
            btns.setOrientation(0);
            btns.setGravity(17);
            android.widget.TextView save = text(context, "保存到相册", TITLE, 14.0f, 17);
            save.setPadding(dp(context, 16.0f), dp(context, 10.0f),
                    dp(context, 16.0f), dp(context, 10.0f));
            save.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View v) {
                    try {
                        String name = "qqmax_stat_" + System.currentTimeMillis() + ".png";
                        android.content.ContentValues cv = new android.content.ContentValues();
                        cv.put("_display_name", name);
                        cv.put("mime_type", "image/png");
                        cv.put("relative_path", "DCIM/QQMax");
                        android.net.Uri uri = context.getContentResolver()
                                .insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
                        if (uri != null) {
                            java.io.OutputStream os = context.getContentResolver().openOutputStream(uri);
                            bm.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, os);
                            if (os != null) {
                                os.flush();
                                os.close();
                            }
                            toast(context, "已保存到相册");
                            return;
                        }
                    } catch (Throwable th) {
                        com.tencent.qqlitepro.util.Log.w("保存截图失败: " + th);
                    }
                    toast(context, "保存失败");
                }
            });
            btns.addView(save);

            android.widget.TextView close = text(context, "关闭", ACCENT, 14.0f, 17);
            close.setPadding(dp(context, 16.0f), dp(context, 10.0f),
                    dp(context, 16.0f), dp(context, 10.0f));
            android.widget.LinearLayout.LayoutParams clp =
                    new android.widget.LinearLayout.LayoutParams(-2, -2);
            clp.leftMargin = dp(context, 16.0f);
            close.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View v) {
                    try { d.dismiss(); } catch (Throwable ignored) {}
                }
            });
            btns.addView(close, clp);

            root.addView(btns);
            d.setContentView(root);
            if (d.getWindow() != null) {
                android.view.WindowManager.LayoutParams attrs = d.getWindow().getAttributes();
                attrs.width = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
                attrs.height = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
                d.getWindow().setAttributes(attrs);
            }
            d.show();
            return true;
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("自建预览失败: " + t);
            return false;
        }
    }

    /** 排行榜单行：头像(qlogo) + "i. 昵称(QQ号)" + "N 条" */
    /** 按"已用时间 / 已加载条数"推算完成时间点（HH:mm:ss） */
    /*
     * 剩余时间预估。
     *
     * 旧实现按「已覆盖的时间跨度」线性外推：
     *   remain = (elapsed / doneSpan) * (totalSpan - doneSpan)
     * 但群消息密度极不均匀（晚上/活动期密集，凌晨稀疏），
     * 用时间跨度外推会严重失真 —— 前期看着还剩几十秒，后面越跑越久。
     *
     * 现在改为「按消息条数 + 滑动平均」：
     *   1) 用最近几次采样的速率（条/秒）而不是全程均值，跟上速度变化
     *   2) 剩余条数优先用内核给的总量估算；拿不到再用时间跨度折算
     *   3) 对结果做上下限裁剪，避免出现"剩 9999 秒"这种离谱值
     */
    private static volatile double sEtaRate = 0.0;        /* 平滑后的 条/秒 */
    private static volatile int sEtaLastFetched = -1;
    private static volatile long sEtaLastAt = 0L;

    private static String computeEta(int fetched, long elapsedMs) {
        try {
            if (fetched <= 0 || elapsedMs <= 0) {
                return "正在计算…";
            }
            long now = System.currentTimeMillis();

            /* 1) 更新瞬时速率（指数滑动平均，alpha=0.3） */
            int lastFetched = sEtaLastFetched;
            long lastAt = sEtaLastAt;
            if (lastFetched >= 0 && lastAt > 0 && now > lastAt
                    && fetched > lastFetched) {
                double inst = (fetched - lastFetched) * 1000.0 / (now - lastAt);
                if (inst > 0) {
                    sEtaRate = sEtaRate <= 0 ? inst : (sEtaRate * 0.7 + inst * 0.3);
                }
            }
            sEtaLastFetched = fetched;
            sEtaLastAt = now;

            /* 速率还没算出来 → 用全程均值兜底 */
            double rate = sEtaRate;
            if (rate <= 0) {
                rate = fetched * 1000.0 / elapsedMs;
            }
            if (rate <= 0) {
                return "正在计算…";
            }

            /* 2) 估算剩余条数 */
            int estimated = com.tencent.qqlitepro.http.QqKernel.sStatsEstimated;
            long remainCount = -1;
            if (estimated > fetched) {
                /* 内核/启发式给出的总量可用 */
                remainCount = estimated - fetched;
            } else {
                /* 回退：按时间跨度折算剩余条数 */
                long newest = com.tencent.qqlitepro.http.QqKernel.sStatsNewestMs;
                long oldest = com.tencent.qqlitepro.http.QqKernel.sStatsOldestMs;
                long cutoff = com.tencent.qqlitepro.http.QqKernel.sStatsCutoffMs;
                if (newest > 0 && oldest > 0 && cutoff > 0 && newest > cutoff
                        && newest > oldest) {
                    double doneRatio = (newest - oldest) / (double) (newest - cutoff);
                    if (doneRatio > 0.02) {
                        double totalEst = fetched / Math.min(1.0, doneRatio);
                        remainCount = (long) Math.max(0, totalEst - fetched);
                    }
                }
            }
            if (remainCount < 0) {
                return "正在计算…";
            }
            if (remainCount <= 5) {
                return "即将完成";
            }

            /* 3) 换算秒数 + 合理性裁剪 */
            long remainMs = (long) (remainCount * 1000.0 / rate);
            /* 速率波动大时限制下限，避免"0 秒" */
            if (remainMs < 800L) {
                remainMs = 800L;
            }
            long sec = remainMs / 1000L;
            if (sec <= 3) {
                return "即将完成";
            }
            /* 上限：30 分钟（超过说明速率估歪了，别吓用户） */
            if (sec > 1800L) {
                return "较长时间（已加载 " + fetched + " 条）";
            }
            return sec + " 秒";
        } catch (Throwable ignored) {
            return "正在计算…";
        }
    }

    /** 排行榜头像加载线程池（避免每个头像一个线程） */
    private static java.util.concurrent.ExecutorService sRankAvatarPool = null;

    private static synchronized java.util.concurrent.ExecutorService rankAvatarPool() {
        if (sRankAvatarPool == null) {
            sRankAvatarPool = java.util.concurrent.Executors.newFixedThreadPool(4,
                    new java.util.concurrent.ThreadFactory() {
                        @Override
                        public Thread newThread(Runnable r) {
                            Thread t = new Thread(r, "rank-avatar");
                            t.setDaemon(true);
                            t.setPriority(java.lang.Thread.MIN_PRIORITY);
                            return t;
                        }
                    });
        }
        return sRankAvatarPool;
    }

    /** 把 senderUid（u_xxx）转换成真实 QQ 号；转换失败返回 0 */
    private static long resolveQqUin(String uidOrUin) {
        if (uidOrUin == null || uidOrUin.isEmpty()) {
            return 0L;
        }
        String raw = uidOrUin.trim();
        /* 1) 纯数字：本身就是 QQ 号 */
        if (raw.matches("\\d+")) {
            try {
                long v = Long.parseLong(raw);
                return v > 10000L ? v : 0L;
            } catch (Throwable ignored) {
                return 0L;
            }
        }
        /* 2) "u_xxx|nick" 之类的混合 key，先截断 */
        if (raw.contains("|")) {
            raw = raw.substring(0, raw.indexOf('|')).trim();
        }
        /* 3) 走宿主映射 */
        try {
            long v = com.tencent.qqlitepro.http.QqKernel.uidToUinPublic(raw);
            if (v > 10000L) {
                return v;
            }
        } catch (Throwable ignored) {}
        /* 4) 本地缓存：统计时顺带记录 uid -> uin（从消息的 senderUin 字段拿） */
        try {
            Long cached = com.tencent.qqlitepro.http.QqKernel.cachedUinOf(raw);
            if (cached != null && cached.longValue() > 10000L) {
                return cached.longValue();
            }
        } catch (Throwable ignored) {}
        return 0L;
    }

    private static android.view.View renderRankRow(android.content.Context context, int idx,
                                                   String nick, String count, String uin) {
        android.widget.LinearLayout row = new android.widget.LinearLayout(context);
        row.setOrientation(0);
        row.setGravity(16);
        int pad = dp(context, 6.0f);
        row.setPadding(0, pad, 0, pad);

        android.widget.ImageView avatar = new android.widget.ImageView(context);
        android.widget.LinearLayout.LayoutParams avLp = new android.widget.LinearLayout.LayoutParams(
                dp(context, 34.0f), dp(context, 34.0f));
        avatar.setLayoutParams(avLp);
        android.graphics.drawable.GradientDrawable avBg = new android.graphics.drawable.GradientDrawable();
        avBg.setColor(-10785013);
        avBg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        avatar.setBackground(avBg);
        row.addView(avatar);

        android.widget.LinearLayout mid = new android.widget.LinearLayout(context);
        mid.setOrientation(1);
        android.widget.LinearLayout.LayoutParams midLp = new android.widget.LinearLayout.LayoutParams(
                0, -2, 1.0f);
        midLp.leftMargin = dp(context, 10.0f);
        mid.setLayoutParams(midLp);
        final long rowQq = resolveQqUin(uin);
        /* 需求格式：1.昵称(QQ号) 15条 */
        String qqText = rowQq > 0 ? String.valueOf(rowQq)
                : (uin == null || uin.isEmpty() ? "?" : uin);
        mid.addView(text(context, idx + "." + (nick == null || nick.isEmpty() ? "未知" : nick)
                        + "(" + qqText + ")", TITLE, 13.5f, 3), rootLp());
        mid.addView(text(context, (count == null ? "0" : count) + "条", ACCENT, 12.5f, 3),
                rootLp());
        row.addView(mid);
        try {
            final long u = rowQq;
            if (u <= 0) {
                return row;
            }
            final android.widget.ImageView fav = avatar;
            /* 用共享线程池 + 小尺寸(40)，避免 15 个头像开 15 个线程 */
            rankAvatarPool().execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        java.net.URL url = new java.net.URL(
                                "https://q1.qlogo.cn/g?b=qq&nk=" + u + "&s=40");
                        java.net.HttpURLConnection conn =
                                (java.net.HttpURLConnection) url.openConnection();
                        conn.setConnectTimeout(4000);
                        conn.setReadTimeout(4000);
                        conn.setDoInput(true);
                        final android.graphics.Bitmap bm =
                                android.graphics.BitmapFactory.decodeStream(conn.getInputStream());
                        if (bm != null) {
                            new android.os.Handler(android.os.Looper.getMainLooper())
                                    .post(new Runnable() {
                                        @Override
                                        public void run() {
                                            try { fav.setImageBitmap(bm); }
                                            catch (Throwable ignored) {}
                                        }
                                    });
                        }
                    } catch (Throwable ignored) {}
                }
            });
        } catch (Throwable ignored) {}
        return row;
    }


    /*
     * addGateStatusRow 已删除（官方群门禁整体移除）。
     *
     * 原方法在基础设置页渲染一张「官方群状态：已加入 / 未检测到」卡片，
     * 外加「立即检测」按钮，点击调 MainHook.recheckGroupNow()。
     * 门禁移除后 isGroupPassed() 恒为 true，这张卡片恒显示「已加入」，
     * 按钮点了也只会走死逻辑，属于误导性 UI。
     * 且该方法**没有任何调用点**（纯死代码），一并清除。
     */


    /* JADX INFO: Access modifiers changed from: private */
    public static int fwColor(int i) {
        return (i == 0 || i == 1) ? -1739917 : -11751600;
    }

    private static void hideKeyboardOnClick(android.content.Context context) {
    }

    private static boolean isNearWhite(int i) {
        if (((i >> 24) & org.mozilla.classfile.ByteCode.IMPDEP2) < 16) {
            return true;
        }
        return ((i >> 16) & org.mozilla.classfile.ByteCode.IMPDEP2) >= 242 && ((i >> 8) & org.mozilla.classfile.ByteCode.IMPDEP2) >= 242 && (i & org.mozilla.classfile.ByteCode.IMPDEP2) >= 242;
    }

    public static void pendingMailInbox() {
        sPendingPage = 18;
    }

    static {
        int[] version = parseVersion(com.tencent.qqlitepro.BuildConfig.VERSION_NAME);
        if (version == null) {
            version = new int[]{0, 0, 0, 0};
        }
        MODULE_VER = version;
        sMailDialog = null;
        sInboxAutoGen = 0;
        sFileUriAllowed = false;
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.hook.SettingsInjector$1, reason: invalid class name */
    static class AnonymousClass1 implements android.text.TextWatcher {
        @Override // android.text.TextWatcher
        public void beforeTextChanged(java.lang.CharSequence charSequence, int i, int i2, int i3) {
        }

        @Override // android.text.TextWatcher
        public void onTextChanged(java.lang.CharSequence charSequence, int i, int i2, int i3) {
        }

        AnonymousClass1() {
        }

        @Override // android.text.TextWatcher
        public void afterTextChanged(android.text.Editable editable) {
            com.tencent.qqlitepro.hook.SettingsInjector.paintAtToken(editable);
        }
    }

    private static void setupAtTokenInput(android.widget.EditText editText) {
        if (editText == null) {
            return;
        }
        editText.addTextChangedListener(new com.tencent.qqlitepro.hook.SettingsInjector.AnonymousClass1());
        paintAtToken(editText.getText());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void paintAtToken(android.text.Editable editable) {
        if (editable == null) {
            return;
        }
        for (android.text.style.ForegroundColorSpan foregroundColorSpan : (android.text.style.ForegroundColorSpan[]) editable.getSpans(0, editable.length(), android.text.style.ForegroundColorSpan.class)) {
            if (foregroundColorSpan.getForegroundColor() == AT_TOKEN_COLOR) {
                editable.removeSpan(foregroundColorSpan);
            }
        }
        java.lang.String[] strArr = {com.tencent.qqlitepro.http.QqKernel.AT_TOKEN, com.tencent.qqlitepro.http.QqKernel.AT_ALL_TOKEN};
        java.lang.String string = editable.toString();
        for (int i = 0; i < 2; i++) {
            java.lang.String str = strArr[i];
            int length = 0;
            while (true) {
                int iIndexOf = string.indexOf(str, length);
                if (iIndexOf < 0) {
                    break;
                }
                editable.setSpan(new android.text.style.ForegroundColorSpan(AT_TOKEN_COLOR), iIndexOf, str.length() + iIndexOf, 33);
                length = iIndexOf + str.length();
            }
        }
    }

    private static android.view.View atInsertButton(android.content.Context context, android.widget.EditText editText) {
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.addView(saveButton(context, "添加艾特", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda119(editText)));
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.topMargin = dp(context, 4.0f);
        layoutParamsRootLp.leftMargin = dp(context, 12.0f);
        layoutParamsRootLp.rightMargin = dp(context, 12.0f);
        linearLayout.addView(saveButton(context, "添加艾特全体", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda120(editText)), layoutParamsRootLp);
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void insertAtToken(android.widget.EditText editText, java.lang.String str) {
        int selectionStart = editText.getSelectionStart();
        int selectionEnd = editText.getSelectionEnd();
        if (selectionStart < 0 || selectionEnd < 0) {
            editText.append(str);
            return;
        }
        editText.getText().replace(java.lang.Math.min(selectionStart, selectionEnd), java.lang.Math.max(selectionStart, selectionEnd), str);
        editText.requestFocus();
    }

    private static android.view.View atAllInsertButton(android.content.Context context, android.widget.EditText editText) {
        return saveButton(context, "添加艾特全体", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda135(editText));
    }

    private static android.view.View replyAtSwitchRow(android.content.Context context, boolean z, android.widget.CompoundButton[] compoundButtonArr) {
        return switchRowState(context, "回复并艾特", "开启后发送时自动在句首艾特发送者并空格；若已用「添加艾特」或「添加艾特全体」插入蓝色标记则不再自动句首艾特", z, compoundButtonArr);
    }

    private static void showSessionPicker(android.content.Context context, java.lang.Runnable runnable) {
        showSessionPicker(context, false, null, runnable);
    }

    private static void showSessionPicker(android.content.Context context, boolean z, java.lang.Runnable runnable) {
        showSessionPicker(context, z, null, runnable);
    }

    private static void showSessionPicker(android.content.Context context, boolean z, java.util.Set<java.lang.String> set, java.lang.Runnable runnable) {
        if (com.tencent.qqlitepro.util.Config.nativePickerEnabled(context) && tryNativeSessionPicker(context, z, set, runnable)) {
            return;
        }
        showLegacySessionPicker(context, z, set, runnable);
    }

    private static boolean tryNativeSessionPicker(android.content.Context context, boolean z, java.util.Set<java.lang.String> set, java.lang.Runnable runnable) {
        try {
            java.util.LinkedHashMap linkedHashMap = new java.util.LinkedHashMap(sSessionCache);
            if (set != null) {
                return com.tencent.qqlitepro.hook.NativePickerBridge.start(context, z, new java.util.LinkedHashSet(set), null, linkedHashMap, runnable);
            }
            return com.tencent.qqlitepro.hook.NativePickerBridge.start(context, z, null, new java.util.LinkedHashSet(sSelectedKeys), linkedHashMap, runnable);
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("原生选择器启动异常: " + th);
            return false;
        }
    }

    private static void showLegacySessionPicker(android.content.Context context, boolean z, java.util.Set<java.lang.String> set, java.lang.Runnable runnable) {
        if (set != null) {
            sSelectedKeys.clear();
        }
        java.util.ArrayList arrayList = new java.util.ArrayList();
        boolean[] zArr = {false};
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        android.widget.TextView textViewText = text(context, "目标会话：已选 " + sSelectedKeys.size() + " 个", TITLE, 14.0f, 8388611);
        textViewText.setPadding(dp(context, 4.0f), 0, 4, dp(context, 6.0f));
        linearLayout.addView(textViewText);
        android.widget.EditText editTextEdit = edit(context, "", "搜索会话名称 / 备注 / UID", 1);
        editTextEdit.setSingleLine(true);
        editTextEdit.setImeOptions(3);
        editTextEdit.setInputType(524288);
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.addView(editInCard(context, editTextEdit), new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.setLayoutParams(rootLp());
        linearLayout.addView(linearLayout2);
        android.widget.TextView textViewText2 = text(context, "正在获取会话列表...", HINT, 12.0f, 8388611);
        textViewText2.setPadding(0, dp(context, 6.0f), 0, dp(context, 6.0f));
        linearLayout.addView(textViewText2);
        android.widget.LinearLayout linearLayout3 = new android.widget.LinearLayout(context);
        linearLayout3.setOrientation(1);
        linearLayout.addView(linearLayout3);
        editTextEdit.setOnEditorActionListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda90(linearLayout3, textViewText2, arrayList, editTextEdit));
        android.view.View viewSessionActionButton = sessionActionButton(context, "刷新会话列表", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda101(context, linearLayout3, textViewText2, textViewText, arrayList, zArr, z, set));
        setPickerBtnLp(context, viewSessionActionButton, 6, 0);
        linearLayout.addView(viewSessionActionButton);
        android.view.View view = new android.view.View(context);
        view.setLayoutParams(new android.widget.LinearLayout.LayoutParams(-1, dp(context, 8.0f)));
        linearLayout.addView(view);
        final android.app.Dialog[] dialogArr = {showBottomSheet(context, linearLayout)};
        android.view.View viewSessionActionButton2 = sessionActionButton(context, "确认选择", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda112(runnable, dialogArr));
        setPickerBtnLp(context, viewSessionActionButton2, 0, 6);
        linearLayout.addView(viewSessionActionButton2);
        loadSessionsAsync(context, linearLayout3, textViewText2, textViewText, arrayList, zArr, z, set);
    }

    static /* synthetic */ boolean lambda$showLegacySessionPicker$3(android.widget.LinearLayout linearLayout, android.widget.TextView textView, java.util.List list, android.widget.EditText editText, android.widget.TextView textView2, int i, android.view.KeyEvent keyEvent) {
        if (i != 3 && i != 6 && i != 2 && (keyEvent == null || keyEvent.getKeyCode() != 66)) {
            return false;
        }
        applySessionFilter(linearLayout, textView, list, editText.getText().toString());
        return true;
    }

    static /* synthetic */ void lambda$showLegacySessionPicker$5(java.lang.Runnable runnable, android.app.Dialog[] dialogArr) {
        if (runnable != null) {
            try {
                runnable.run();
            } catch (java.lang.Throwable unused) {
                return;
            }
        }
        android.app.Dialog dialog = dialogArr[0];
        if (dialog == null || !dialog.isShowing()) {
            return;
        }
        dialogArr[0].dismiss();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void loadSessionsAsync(android.content.Context context, android.widget.LinearLayout linearLayout, android.widget.TextView textView, android.widget.TextView textView2, java.util.List<java.lang.String[]> list, boolean[] zArr, boolean z, java.util.Set<java.lang.String> set) {
        if (zArr[0]) {
            textView.setText("正在获取会话列表，请稍候...");
            return;
        }
        zArr[0] = true;
        textView.setText("正在获取会话列表...");
        new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda28(z, new android.os.Handler(android.os.Looper.getMainLooper()), zArr, textView, list, set, textView2, linearLayout), "session-picker-load").start();
    }

    static /* synthetic */ void lambda$loadSessionsAsync$8(boolean z, android.os.Handler handler, boolean[] zArr, android.widget.TextView textView, java.util.List list, java.util.Set set, android.widget.TextView textView2, android.widget.LinearLayout linearLayout) {
        try {
            java.util.ArrayList<java.lang.Object> sessions = com.tencent.qqlitepro.http.QqKernel.getSessions();
            if (z) {
                try {
                    sessions.addAll(com.tencent.qqlitepro.http.QqKernel.getBuddies());
                } catch (java.lang.Throwable th) {
                    com.tencent.qqlitepro.util.Log.w("好友列表获取失败: " + th);
                }
            }
            handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda148(zArr, list, filterSessions(sessions, "", z), set, textView2, textView, linearLayout));
        } catch (java.lang.Throwable th2) {
            com.tencent.qqlitepro.util.Log.w("会话加载失败：" + th2);
            handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda147(zArr, textView, th2));
        }
    }

    static /* synthetic */ void lambda$loadSessionsAsync$6(boolean[] zArr, android.widget.TextView textView, java.lang.Throwable th) {
        zArr[0] = false;
        if (textView != null) {
            textView.setText("获取会话失败：" + th + "，请重试");
        }
    }

    static /* synthetic */ void lambda$loadSessionsAsync$7(boolean[] zArr, java.util.List list, java.util.List list2, java.util.Set set, android.widget.TextView textView, android.widget.TextView textView2, android.widget.LinearLayout linearLayout) {
        java.lang.String str;
        java.lang.String str2;
        java.lang.String str3;
        zArr[0] = false;
        try {
            list.clear();
            list.addAll(list2);
            sPickedEntries = list2;
            populateCache(list2);
            if (set != null && !set.isEmpty()) {
                sSelectedKeys.clear();
                java.util.Iterator it = list2.iterator();
                while (it.hasNext()) {
                    java.lang.String[] strArr = (java.lang.String[]) it.next();
                    if (strArr != null && strArr.length >= 5 && (str2 = strArr[1]) != null && !str2.isEmpty() && (str3 = strArr[4]) != null && set.contains(str3)) {
                        sSelectedKeys.add(strArr[0] + ":" + strArr[1]);
                    }
                }
            }
            if (textView != null) {
                textView.setText("目标会话：已选 " + sSelectedKeys.size() + " 个（共 " + list2.size() + " 个）");
            }
            if (textView2 != null) {
                if (list2.isEmpty()) {
                    str = "暂无可选会话";
                } else {
                    str = "已加载 " + list2.size() + " 个会话，可搜索过滤";
                }
                textView2.setText(str);
            }
            renderEntries(linearLayout, list2);
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("渲染会话列表失败: " + th);
        }
    }

    private static void applySessionFilter(android.widget.LinearLayout linearLayout, android.widget.TextView textView, java.util.List<java.lang.String[]> list, java.lang.String str) {
        try {
            java.util.ArrayList arrayList = new java.util.ArrayList();
            java.lang.String lowerCase = str == null ? "" : str.trim().toLowerCase();
            for (java.lang.String[] strArr : list) {
                if (strArr != null && strArr.length >= 3) {
                    java.lang.String str2 = strArr[2];
                    java.lang.String str3 = strArr[1];
                    if (lowerCase.isEmpty() || ((str2 != null && str2.toLowerCase().contains(lowerCase)) || (str3 != null && str3.toLowerCase().contains(lowerCase)))) {
                        arrayList.add(strArr);
                    }
                }
            }
            if (textView != null) {
                textView.setText("共 " + arrayList.size() + " 个匹配会话");
            }
            renderEntries(linearLayout, arrayList);
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("过滤会话异常: " + th);
        }
    }

    private static void renderEntries(android.widget.LinearLayout linearLayout, java.util.List<java.lang.String[]> list) {
        try {
            android.content.Context context = linearLayout.getContext();
            linearLayout.removeAllViews();
            if (list != null && !list.isEmpty()) {
                java.util.ArrayList<java.lang.String[]> arrayList = new java.util.ArrayList(list);
                arrayList.sort(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda211());
                for (java.lang.String[] strArr : arrayList) {
                    if (strArr != null && strArr.length >= 3) {
                        linearLayout.addView(sessionRow(context, strArr[0], strArr[1], strArr[2], strArr.length >= 4 ? strArr[3] : null));
                    }
                }
            }
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("列表渲染异常: " + th);
        }
    }

    static /* synthetic */ int lambda$renderEntries$9(java.lang.String[] strArr, java.lang.String[] strArr2) {
        boolean zIsSessionSelected = isSessionSelected(strArr);
        if (zIsSessionSelected != isSessionSelected(strArr2)) {
            return zIsSessionSelected ? -1 : 1;
        }
        return 0;
    }

    private static boolean isSessionSelected(java.lang.String[] strArr) {
        if (strArr == null || strArr.length < 2) {
            return false;
        }
        return sSelectedKeys.contains(strArr[0] + ":" + strArr[1]);
    }

    private static android.app.Dialog showBottomSheet(android.content.Context context, android.view.View view) {
        android.app.Dialog dialog = new android.app.Dialog(context, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        com.tencent.qqlitepro.hook.SettingsInjector.ScrollableCard scrollableCard = new com.tencent.qqlitepro.hook.SettingsInjector.ScrollableCard(context, view);
        scrollableCard.setPadding(0, dp(context, 16.0f), 0, dp(context, 16.0f));
        dialog.setContentView(scrollableCard);
        android.view.WindowManager.LayoutParams attributes = dialog.getWindow().getAttributes();
        attributes.width = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.94f);
        attributes.height = (int) (context.getResources().getDisplayMetrics().heightPixels * 0.8f);
        dialog.getWindow().setAttributes(attributes);
        dialog.show();
        return dialog;
    }

    private static final class ScrollableCard extends android.widget.FrameLayout {
        ScrollableCard(android.content.Context context, android.view.View view) {
            super(context);
            android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
            gradientDrawable.setColor(com.tencent.qqlitepro.hook.SettingsInjector.SURFACE_CONTAINER);
            gradientDrawable.setCornerRadius(com.tencent.qqlitepro.hook.SettingsInjector.dpLite(14.0f));
            setBackground(gradientDrawable);
            android.widget.ScrollView scrollView = new android.widget.ScrollView(context);
            scrollView.addView(view, new android.widget.FrameLayout.LayoutParams(-1, -2));
            addView(scrollView, new android.widget.FrameLayout.LayoutParams(-1, -1));
        }
    }

    private static java.util.List<java.lang.String[]> filterSessions(java.util.List<java.lang.Object> list, java.lang.String str, boolean z) {
        java.lang.String str2;
        java.lang.String str3;
        java.lang.String str4;
        java.util.ArrayList arrayList = new java.util.ArrayList();
        if (list == null) {
            return arrayList;
        }
        java.lang.String lowerCase = str == null ? "" : str.trim().toLowerCase();
        java.util.LinkedHashMap linkedHashMap = new java.util.LinkedHashMap();
        for (java.lang.Object obj : list) {
            boolean z2 = obj instanceof java.util.Map;
            java.lang.String strMapStr = z2 ? mapStr((java.util.Map) obj, "chatType", "2") : "2";
            java.lang.String strMapStr2 = z2 ? mapStr((java.util.Map) obj, "peerUid", "") : "";
            java.lang.String strMapStr3 = z2 ? mapStr((java.util.Map) obj, "peerUin", "") : "";
            java.lang.String strMapStr4 = z2 ? mapStr((java.util.Map) obj, "avatarPath", "") : "";
            java.lang.String strMapStr5 = z2 ? mapStr((java.util.Map) obj, "peerName", "") : "";
            java.lang.String strMapStr6 = z2 ? mapStr((java.util.Map) obj, "remark", "") : "";
            java.lang.String str5 = (strMapStr6 == null || strMapStr6.isEmpty()) ? strMapStr5 : strMapStr6;
            if (str5 == null || str5.isEmpty()) {
                str5 = strMapStr2;
            }
            if (!z || "1".equals(strMapStr)) {
                if (lowerCase.isEmpty() || ((strMapStr5 != null && strMapStr5.toLowerCase().contains(lowerCase)) || ((strMapStr6 != null && strMapStr6.toLowerCase().contains(lowerCase)) || (strMapStr2 != null && strMapStr2.toLowerCase().contains(lowerCase))))) {
                    java.lang.String str6 = strMapStr + ":" + strMapStr2;
                    java.lang.String[] strArr = strMapStr2.isEmpty() ? null : (java.lang.String[]) linkedHashMap.get(str6);
                    if (strArr != null) {
                        if (strArr.length >= 5 && (((str4 = strArr[4]) == null || str4.isEmpty()) && strMapStr3 != null && !strMapStr3.isEmpty())) {
                            strArr[4] = strMapStr3;
                        }
                        if (strArr.length >= 3 && (str3 = strArr[2]) != null && str3.equals(strArr[1]) && strMapStr6 != null && !strMapStr6.isEmpty()) {
                            strArr[2] = strMapStr6;
                        }
                        if (strArr.length >= 4 && ((str2 = strArr[3]) == null || str2.isEmpty())) {
                            if (strMapStr4 != null && !strMapStr4.isEmpty()) {
                                strArr[3] = strMapStr4;
                            }
                        }
                    } else {
                        java.lang.String[] strArr2 = {strMapStr, strMapStr2, str5, strMapStr4, strMapStr3};
                        if (!strMapStr2.isEmpty()) {
                            linkedHashMap.put(str6, strArr2);
                        }
                        arrayList.add(strArr2);
                    }
                }
            }
        }
        return arrayList;
    }

    private static java.lang.String mapStr(java.util.Map<?, ?> map, java.lang.String str, java.lang.String str2) {
        java.lang.Object obj = map.get(str);
        return obj == null ? str2 : java.lang.String.valueOf(obj);
    }

    private static void populateCache(java.util.List<java.lang.String[]> list) {
        java.lang.String str;
        for (java.lang.String[] strArr : list) {
            if (strArr.length >= 3 && (str = strArr[1]) != null && !str.isEmpty()) {
                sSessionCache.put(strArr[0] + ":" + strArr[1], strArr[0] + "|" + strArr[1] + "|" + strArr[2]);
            }
        }
    }

    private static android.view.View sessionRow(android.content.Context context, java.lang.String str, java.lang.String str2, java.lang.String str3, java.lang.String str4) {
        java.lang.String str5 = str + ":" + str2;
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(context, 12.0f), dp(context, 10.0f), dp(context, 12.0f), dp(context, 10.0f));
        linearLayout.setLayoutParams(rootLp());
        android.widget.ImageView imageView = new android.widget.ImageView(context);
        int iDp = dp(context, 34.0f);
        android.widget.LinearLayout.LayoutParams layoutParams = new android.widget.LinearLayout.LayoutParams(iDp, iDp);
        layoutParams.gravity = 16;
        layoutParams.rightMargin = dp(context, 10.0f);
        imageView.setLayoutParams(layoutParams);
        imageView.setBackground(avatarHolderDrawable(context));
        linearLayout.addView(imageView);
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
        java.lang.String str6 = "1".equals(str) ? "好友" : "群聊";
        if (str3 == null || str3.isEmpty()) {
            str3 = str2;
        }
        android.widget.TextView textViewText = text(context, str3, TITLE, 14.0f, 8388611);
        android.widget.TextView textViewText2 = text(context, str6 + " · " + str2, -6643546, 11.0f, 8388611);
        linearLayout2.addView(textViewText, rootLp());
        linearLayout2.addView(textViewText2, rootLp());
        linearLayout.addView(linearLayout2);
        android.widget.TextView textViewText3 = text(context, "✓", ACCENT, 18.0f, 17);
        textViewText3.setWidth(dp(context, 28.0f));
        textViewText3.setGravity(17);
        textViewText3.setVisibility(sSelectedKeys.contains(str5) ? 0 : 4);
        linearLayout.addView(textViewText3);
        if (str4 != null && !str4.trim().isEmpty()) {
            loadAvatar(context, imageView, str4.trim());
        }
        linearLayout.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda116(str5, textViewText3, textViewText));
        return linearLayout;
    }

    static /* synthetic */ void lambda$sessionRow$10(java.lang.String str, android.widget.TextView textView, android.widget.TextView textView2, android.view.View view) {
        java.util.Set<java.lang.String> set = sSelectedKeys;
        if (set.contains(str)) {
            set.remove(str);
            textView.setVisibility(4);
            textView2.setTextColor(TITLE);
        } else {
            set.add(str);
            textView.setVisibility(0);
            textView2.setTextColor(ACCENT);
        }
    }

    private static android.graphics.drawable.Drawable avatarHolderDrawable(android.content.Context context) {
        return new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{roundRectDrawable(context, -3158065, dpLite(17.0f))});
    }

    private static android.graphics.drawable.GradientDrawable roundRectDrawable(android.content.Context context, int i, int i2) {
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(i2);
        return gradientDrawable;
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.hook.SettingsInjector$2, reason: invalid class name */
    static class AnonymousClass2 extends android.util.LruCache<java.lang.String, android.graphics.Bitmap> {
        AnonymousClass2(int i) {
            super(i);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.util.LruCache
        public int sizeOf(java.lang.String str, android.graphics.Bitmap bitmap) {
            if (bitmap == null) {
                return 0;
            }
            return bitmap.getByteCount();
        }
    }

    private static void loadAvatar(android.content.Context context, android.widget.ImageView imageView, java.lang.String str) {
        if (str == null || str.trim().isEmpty()) {
            return;
        }
        java.lang.String strTrim = str.trim();
        android.graphics.Bitmap bitmap = sAvatarMemoryCache.get(strTrim);
        if (bitmap != null) {
            imageView.setImageBitmap(bitmap);
        } else {
            new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda118(strTrim, imageView), "avatar-load").start();
        }
    }

    static /* synthetic */ void lambda$loadAvatar$12(java.lang.String str, android.widget.ImageView imageView) {
        android.os.Handler handler;
        com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda117 settingsInjector$$ExternalSyntheticLambda117;
        byte[] bArrDownloadBytes;
        android.graphics.Bitmap bitmapDecodeByteArray;
        android.graphics.Bitmap bitmapCircleCrop = null;
        try {
            if (str.startsWith("http://") || str.startsWith("https://")) {
                bArrDownloadBytes = downloadBytes(str);
            } else {
                java.io.File file = new java.io.File(str);
                bArrDownloadBytes = (file.exists() && file.isFile() && file.length() > 0) ? readFile(file) : null;
            }
            if (bArrDownloadBytes != null && bArrDownloadBytes.length > 0 && (bitmapDecodeByteArray = android.graphics.BitmapFactory.decodeByteArray(bArrDownloadBytes, 0, bArrDownloadBytes.length)) != null) {
                bitmapCircleCrop = circleCrop(bitmapDecodeByteArray);
                sAvatarMemoryCache.put(str, bitmapCircleCrop);
            }
            handler = new android.os.Handler(android.os.Looper.getMainLooper());
            settingsInjector$$ExternalSyntheticLambda117 = new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda117(bitmapCircleCrop, imageView);
        } catch (java.lang.Throwable unused) {
            handler = new android.os.Handler(android.os.Looper.getMainLooper());
            settingsInjector$$ExternalSyntheticLambda117 = new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda117(bitmapCircleCrop, imageView);
        }
        handler.post(settingsInjector$$ExternalSyntheticLambda117);
    }

    static /* synthetic */ void lambda$loadAvatar$11(android.graphics.Bitmap bitmap, android.widget.ImageView imageView) {
        if (bitmap != null) {
            try {
                imageView.setImageBitmap(bitmap);
            } catch (java.lang.Throwable unused) {
            }
        }
    }

    private static byte[] downloadBytes(java.lang.String str) throws java.io.IOException {
        java.io.InputStream inputStream = null;
        try {
            java.net.HttpURLConnection httpURLConnection = (java.net.HttpURLConnection) new java.net.URL(str).openConnection();
            httpURLConnection.setConnectTimeout(com.tencent.qqlitepro.plugin.PluginEngine.LOG_MAX);
            httpURLConnection.setReadTimeout(com.tencent.qqlitepro.plugin.PluginEngine.LOG_MAX);
            httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android)");
            httpURLConnection.setDoInput(true);
            inputStream = httpURLConnection.getInputStream();
            return readAll(inputStream);
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (java.lang.Throwable unused) {
                }
            }
        }
    }

    private static byte[] readFile(java.io.File file) {
        java.io.FileInputStream fileInputStream;
        try {
            fileInputStream = new java.io.FileInputStream(file);
            try {
                byte[] all = readAll(fileInputStream);
                try {
                    fileInputStream.close();
                } catch (java.lang.Throwable unused) {
                }
                return all;
            } catch (java.lang.Throwable unused2) {
                if (fileInputStream != null) {
                    try {
                        fileInputStream.close();
                    } catch (java.lang.Throwable unused3) {
                    }
                }
                return null;
            }
        } catch (java.lang.Throwable unused4) {
            fileInputStream = null;
        }
        return null;
    }

    private static byte[] readAll(java.io.InputStream inputStream) throws java.io.IOException {
        java.io.ByteArrayOutputStream byteArrayOutputStream = new java.io.ByteArrayOutputStream();
        byte[] bArr = new byte[8192];
        while (true) {
            int i = inputStream.read(bArr);
            if (i != -1) {
                byteArrayOutputStream.write(bArr, 0, i);
            } else {
                return byteArrayOutputStream.toByteArray();
            }
        }
    }

    private static android.graphics.Bitmap circleCrop(android.graphics.Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int i = 0;
        int i2 = 0;
        while (i2 < height && !rowHasContent(bitmap, i2, 0, width - 1)) {
            i2++;
        }
        int i3 = height - 1;
        int i4 = i3;
        while (i4 > i2 && !rowHasContent(bitmap, i4, 0, width - 1)) {
            i4--;
        }
        while (i < width && !colHasContent(bitmap, i, i2, i4)) {
            i++;
        }
        int i5 = width - 1;
        int i6 = i5;
        while (i6 > i && !colHasContent(bitmap, i6, i2, i4)) {
            i6--;
        }
        if (i > 0 || i2 > 0 || i6 < i5 || i4 < i3) {
            bitmap = android.graphics.Bitmap.createBitmap(bitmap, i, i2, (i6 - i) + 1, (i4 - i2) + 1);
        }
        int iMin = java.lang.Math.min(bitmap.getWidth(), bitmap.getHeight());
        android.graphics.Bitmap bitmapCreateBitmap = android.graphics.Bitmap.createBitmap(iMin, iMin, android.graphics.Bitmap.Config.ARGB_8888);
        android.graphics.Canvas canvas = new android.graphics.Canvas(bitmapCreateBitmap);
        android.graphics.Paint paint = new android.graphics.Paint();
        paint.setAntiAlias(true);
        paint.setFilterBitmap(true);
        float f = iMin;
        float f2 = f / 2.0f;
        canvas.drawCircle(f2, f2, f2, paint);
        paint.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(bitmap, new android.graphics.Rect((bitmap.getWidth() - iMin) / 2, (bitmap.getHeight() - iMin) / 2, (bitmap.getWidth() + iMin) / 2, (bitmap.getHeight() + iMin) / 2), new android.graphics.RectF(0.0f, 0.0f, f, f), paint);
        return bitmapCreateBitmap;
    }

    private static boolean rowHasContent(android.graphics.Bitmap bitmap, int i, int i2, int i3) {
        while (i2 <= i3) {
            if (!isNearWhite(bitmap.getPixel(i2, i))) {
                return true;
            }
            i2 += 2;
        }
        return false;
    }

    private static boolean colHasContent(android.graphics.Bitmap bitmap, int i, int i2, int i3) {
        while (i2 <= i3) {
            if (!isNearWhite(bitmap.getPixel(i, i2))) {
                return true;
            }
            i2 += 2;
        }
        return false;
    }

    private static java.lang.String buildPeersString() {
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        for (java.lang.String str : sSelectedKeys) {
            if (str != null && !str.isEmpty()) {
                java.lang.String str2 = sSessionCache.get(str);
                if (str2 == null) {
                    int iIndexOf = str.indexOf(58);
                    if (iIndexOf > 0) {
                        str2 = str.substring(0, iIndexOf) + "|" + str.substring(iIndexOf + 1);
                    }
                }
                if (sb.length() > 0) {
                    sb.append('\n');
                }
                sb.append(str2);
            }
        }
        return sb.toString();
    }

    private static java.lang.String buildWhitelistFromSelection() {
        java.lang.String str;
        java.util.HashMap map = new java.util.HashMap();
        java.util.List<java.lang.String[]> list = sPickedEntries;
        if (list != null) {
            for (java.lang.String[] strArr : list) {
                if (strArr != null && strArr.length >= 5 && (str = strArr[1]) != null && !str.isEmpty()) {
                    java.lang.String str2 = strArr[1];
                    java.lang.String str3 = strArr[4];
                    if (str3 == null) {
                        str3 = "";
                    }
                    map.put(str2, str3);
                }
            }
        }
        java.util.LinkedHashSet<java.lang.String> linkedHashSet = new java.util.LinkedHashSet();
        for (java.lang.String str4 : sSelectedKeys) {
            if (str4 != null && str4.startsWith("1:")) {
                java.lang.String strSubstring = str4.substring(2);
                java.lang.String str5 = (java.lang.String) map.get(strSubstring);
                if (str5 != null && !str5.trim().isEmpty() && str5.matches("\\d+")) {
                    strSubstring = str5;
                }
                if (!strSubstring.isEmpty()) {
                    linkedHashSet.add(strSubstring);
                }
            }
        }
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        for (java.lang.String str6 : linkedHashSet) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(str6);
        }
        return sb.toString();
    }

    static void acceptNativeResult(java.util.List<java.lang.String[]> list) {
        try {
            sSelectedKeys.clear();
            sSessionCache.clear();
            java.util.ArrayList arrayList = new java.util.ArrayList();
            if (list != null) {
                for (java.lang.String[] strArr : list) {
                    if (strArr != null && strArr.length >= 4) {
                        java.lang.String str = "2".equals(strArr[0]) ? "2" : "1";
                        java.lang.String str2 = strArr[1];
                        if (str2 == null) {
                            str2 = "";
                        }
                        java.lang.String str3 = strArr[2];
                        if (str3 == null) {
                            str3 = "";
                        }
                        java.lang.String str4 = strArr[3];
                        if (str4 == null) {
                            str4 = "";
                        }
                        if (!str2.isEmpty()) {
                            java.lang.String str5 = str + ":" + str2;
                            sSelectedKeys.add(str5);
                            sSessionCache.put(str5, str + "|" + str2 + "|" + str3);
                            arrayList.add(new java.lang.String[]{str, str2, str3, "", str4});
                        }
                    }
                }
            }
            sPickedEntries = arrayList;
            com.tencent.qqlitepro.util.Log.i("原生选择器: 结果回填 " + arrayList.size() + " 个会话");
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("原生选择器: 结果回填失败: " + th);
        }
    }

    /* QQ动态黑名单选择器：选中的用户其动态不处理 */
    public static void pm_openBlacklistPicker() {
        try {
            android.content.Context contextAppContext = com.tencent.qqlitepro.cache.MsgCache.appContext();
            android.content.Context contextCurrentActivity = com.tencent.qqlitepro.plugin.PluginEngine.currentActivity();
            if (contextCurrentActivity == null) {
                contextCurrentActivity = contextAppContext;
            }
            if (contextCurrentActivity == null) {
                com.tencent.qqlitepro.util.Log.w("黑名单选择失败: 无可用 Context");
                return;
            }
            java.util.LinkedHashSet linkedHashSet = new java.util.LinkedHashSet();
            for (java.lang.String str : (contextAppContext != null ? com.tencent.qqlitepro.util.Config.qqDynamicBlacklist(contextAppContext) : "").split("[,,\r\n ]+")) {
                if (str.matches("\\d+")) {
                    linkedHashSet.add(str);
                }
            }
            showSessionPicker(contextCurrentActivity, true, linkedHashSet, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda27(contextAppContext, contextCurrentActivity));
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("打开黑名单选择器失败: " + th);
        }
    }

    static /* synthetic */ void lambda$pm_openBlacklistPicker$13(android.content.Context context, android.content.Context context2) {
        try {
            java.lang.String strBuildBlacklistFromSelection = buildWhitelistFromSelection();
            if (context != null) {
                com.tencent.qqlitepro.util.Config.setQqDynamicBlacklist(context, strBuildBlacklistFromSelection);
            }
            java.lang.StringBuilder sb = new java.lang.StringBuilder("已选择 ");
            java.util.Set<java.lang.String> set = sSelectedKeys;
            sb.append(set.size());
            sb.append(" 个黑名单用户（不处理其动态）");
            appendQqLog(sb.toString());
            toast(context2, "已选择 " + set.size() + " 个黑名单用户");
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("黑名单写入失败: " + th);
        }
    }

    private SettingsInjector() {
    }

    public static void patch(java.lang.ClassLoader classLoader) {
        try {
            com.tencent.qqlitepro.hook.NativePickerBridge.init(classLoader);
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("原生会话选择器桥接初始化失败: " + th);
        }
        try {
            java.lang.Class<?> settingsCls = java.lang.Class.forName("moye.wearqq.SettingsActivity", false, classLoader);
            java.lang.Class<?> catCls = java.lang.Class.forName("momoi.mod.qqpro.hook.SettingsCategory", false, classLoader);
            java.lang.Class<?> fnCls = java.lang.Class.forName("kotlin.jvm.functions.Function1", false, classLoader);
            java.lang.Object unit = java.lang.Class.forName("kotlin.Unit", false, classLoader).getField("INSTANCE").get(null);

            boolean injected = false;
            java.lang.reflect.Method[] methods = settingsCls.getDeclaredMethods();
            for (int i = 0; i < methods.length; i++) {
                java.lang.reflect.Method method = methods[i];
                if (method.getName().equals("buildCategories")
                        && java.util.List.class.isAssignableFrom(method.getReturnType())) {
                    de.robv.android.xposed.XposedBridge.hookMethod(method,
                            new com.tencent.qqlitepro.hook.SettingsInjector.AnonymousClass3(classLoader, catCls, fnCls, unit));
                    injected = true;
                    break;
                }
            }

            hookHostBack(settingsCls);
            hookActivityResult(settingsCls, classLoader);
            for (java.lang.reflect.Method method2 : settingsCls.getDeclaredMethods()) {
                if (method2.getName().equals("onCreate") || method2.getName().equals("attachBaseContext")) {
                    de.robv.android.xposed.XposedBridge.hookMethod(method2,
                            new com.tencent.qqlitepro.hook.SettingsInjector.AnonymousClass4(method2.getName().equals("onCreate")));
                }
            }
            com.tencent.qqlitepro.util.Log.i(injected ? "已注入 QQMax 设置项：增强模块设置" : "未找到 SettingsActivity.buildCategories");
        } catch (java.lang.Throwable th2) {
            com.tencent.qqlitepro.util.Log.w("QQMax 设置注入失败: " + th2);
        }
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.hook.SettingsInjector$3, reason: invalid class name */
    static class AnonymousClass3 extends de.robv.android.xposed.XC_MethodHook {
        final /* synthetic */ java.lang.Class val$catCls;
        final /* synthetic */ java.lang.ClassLoader val$cl;
        final /* synthetic */ java.lang.Class val$fnCls;
        final /* synthetic */ java.lang.Object val$unit;

        AnonymousClass3(java.lang.ClassLoader classLoader, java.lang.Class cls, java.lang.Class cls2, java.lang.Object obj) {
            this.val$cl = classLoader;
            this.val$catCls = cls;
            this.val$fnCls = cls2;
            this.val$unit = obj;
        }

        protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) throws java.lang.Throwable {
            try {
                java.lang.Object result = methodHookParam.getResult();
                java.util.ArrayList arrayList = new java.util.ArrayList();
                if (result instanceof java.util.List) {
                    arrayList.addAll((java.util.List) result);
                }
                /*
                 * 幂等：宿主可能多次调用 buildCategories（配置变更/重建），
                 * 若无条件 add 会重复出现多个「增强模块设置」条目。
                 */
                for (java.lang.Object o : arrayList) {
                    try {
                        java.lang.String n = java.lang.String.valueOf(
                                de.robv.android.xposed.XposedHelpers.getObjectField(o, "name"));
                        if ("增强模块设置".equals(n)) {
                            methodHookParam.setResult(arrayList);
                            return;
                        }
                    } catch (java.lang.Throwable ignored) {
                    }
                }
                /*
                 * makeCategory 失败（宿主类未就绪等）时不能吞掉整个 hook，
                 * 否则表现为「偶尔不出现」。失败则重试一次，仍失败就保留原列表。
                 */
                java.lang.Object cat = null;
                for (int attempt = 0; attempt < 2 && cat == null; attempt++) {
                    try {
                        cat = com.tencent.qqlitepro.hook.SettingsInjector.makeCategory(
                                this.val$cl, this.val$catCls, this.val$fnCls, this.val$unit,
                                "增强模块设置", "防撤回 / 定时消息 / 端口 / 关于", 0);
                    } catch (java.lang.Throwable t) {
                        com.tencent.qqlitepro.util.Log.w("注入增强模块设置条目失败(第"
                                + (attempt + 1) + "次) " + t);
                    }
                }
                if (cat != null) {
                    arrayList.add(cat);
                    com.tencent.qqlitepro.hook.SettingsInjector.sModuleCategory = cat;
                    methodHookParam.setResult(arrayList);
                    if (!SettingsInjector.sCategoryLogged) {
                        SettingsInjector.sCategoryLogged = true;
                        com.tencent.qqlitepro.util.Log.i("已注入 QQMax 设置项：增强模块设置");
                    }
                }
            } catch (java.lang.Throwable t) {
                com.tencent.qqlitepro.util.Log.w("注入增强模块设置异常 " + t);
            }
        }


    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.hook.SettingsInjector$4, reason: invalid class name */
    static class AnonymousClass4 extends de.robv.android.xposed.XC_MethodHook {
        final /* synthetic */ boolean val$isCreate;

        AnonymousClass4(boolean z) {
            this.val$isCreate = z;
        }

        protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                java.lang.Object obj = methodHookParam.thisObject;
                if (obj instanceof android.app.Activity) {
                    android.app.Activity activity = (android.app.Activity) obj;
                    com.tencent.qqlitepro.hook.SettingsInjector.registerBackInvoke(activity);
                    if (this.val$isCreate) {
                        com.tencent.qqlitepro.hook.SettingsInjector.sSettingsActRef = new java.lang.ref.WeakReference(activity);
                        /*
                         * 修复宿主设置页「内容不足一屏时下方大片空白」。
                         *
                         * 官方 SettingsActivity 用 fillViewport=true 的 ScrollView
                         * 承载分类列表，内容短时会被拉伸到满屏，
                         * 底部出现整块纯色空区（实测截图为半屏黑）。
                         * 这里在布局完成后把该 ScrollView 的 fillViewport 关掉。
                         */
                        new android.os.Handler(android.os.Looper.getMainLooper())
                                .postDelayed(new java.lang.Runnable() {
                                    @Override
                                    public void run() {
                                        com.tencent.qqlitepro.hook.SettingsInjector
                                                .normalizeHostSettingsLayout(activity);
                                    }
                                }, 120L);
                        if (com.tencent.qqlitepro.hook.SettingsInjector.sPendingCategoryJump) {
                            com.tencent.qqlitepro.hook.SettingsInjector.sPendingCategoryJump = false;
                            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new com.tencent.qqlitepro.hook.SettingsInjector$4$$ExternalSyntheticLambda0(activity), 300L);
                        }
                    }
                }
            } catch (java.lang.Throwable unused) {
            }
        }
    }

    public static void patchSelectableText(java.lang.ClassLoader classLoader) {
        if (sSelectableTextHooked.compareAndSet(false, true)) {
            try {
                de.robv.android.xposed.XposedHelpers.findAndHookMethod("android.widget.TextView", classLoader, "setTextIsSelectable", new java.lang.Object[]{java.lang.Boolean.TYPE, new com.tencent.qqlitepro.hook.SettingsInjector.AnonymousClass5()});
                com.tencent.qqlitepro.util.Log.i("长按文本复制面板 hook 已注册");
                de.robv.android.xposed.XposedHelpers.findAndHookMethod("android.widget.TextView", classLoader, "setText", new java.lang.Object[]{java.lang.CharSequence.class, android.widget.TextView.BufferType.class, new com.tencent.qqlitepro.hook.SettingsInjector.AnonymousClass6()});
                com.tencent.qqlitepro.util.Log.i("正文链接识别 hook 已注册");
            } catch (java.lang.Throwable th) {
                com.tencent.qqlitepro.util.Log.w("可选文本修复 hook 注册失败: " + th);
            }
        }
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.hook.SettingsInjector$5, reason: invalid class name */
    static class AnonymousClass5 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass5() {
        }

        protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (java.lang.Boolean.TRUE.equals(methodHookParam.args[0]) && (methodHookParam.thisObject instanceof android.widget.TextView)) {
                    com.tencent.qqlitepro.hook.SettingsInjector.attachLongPressCopy((android.widget.TextView) methodHookParam.thisObject);
                }
            } catch (java.lang.Throwable unused) {
            }
        }
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.hook.SettingsInjector$6, reason: invalid class name */
    static class AnonymousClass6 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass6() {
        }

        protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (!com.tencent.qqlitepro.hook.SettingsInjector.sLinkifyBusy && (methodHookParam.thisObject instanceof android.widget.TextView)) {
                    android.widget.TextView textView = (android.widget.TextView) methodHookParam.thisObject;
                    if (com.tencent.qqlitepro.hook.SettingsInjector.sLongPressCopyBound.contains(textView)) {
                        com.tencent.qqlitepro.hook.SettingsInjector.linkifyWithBrowser(textView);
                    }
                }
            } catch (java.lang.Throwable unused) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /**
     * 「长按复制」对话框是否已打开。
     *
     * 防无限弹窗：
     *   按钮/文本 A 长按 → 弹复制框 D；
     *   若 D 里的文本也带 LongClick 监听，长按它就又弹一个 D'，
     *   再长按再弹 …… 可以无限套娃。
     *   这里用一个全局开关，只要有一个复制框在显示，
     *   其它长按请求一律忽略。
     */
    private static volatile boolean sCopyDialogShowing = false;

    public static void attachLongPressCopy(android.widget.TextView textView) {
        if (textView == null || !sLongPressCopyBound.add(textView)) {
            return;
        }
        try {
            /*
             * 复制框内部的文本控件绝不装 LongClick：
             * 否则在框里长按又会弹出一个新复制框 → 无限套娃。
             */
            if (textView instanceof com.tencent.qqlitepro.hook.SettingsInjector.SelectableTextView) {
                return;
            }
            linkifyWithBrowser(textView);
            /*
             * 已经有长按监听的控件不要覆盖（可能是宿主自己的业务逻辑）。
             * 注意：hasOnLongClickListeners 在部分 ROM 上是隐藏 API，
             * 反射失败时按"没有"处理，继续装我们自己的。
             */
            try {
                java.lang.Object objInvoke = android.view.View.class
                        .getMethod("hasOnLongClickListeners", new java.lang.Class[0])
                        .invoke(textView, new java.lang.Object[0]);
                if ((objInvoke instanceof java.lang.Boolean)
                        && ((java.lang.Boolean) objInvoke).booleanValue()) {
                    return;
                }
            } catch (java.lang.Throwable unused) {
            }
            textView.setLongClickable(true);
            textView.setOnLongClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda198());
        } catch (java.lang.Throwable unused2) {
        }
    }

    static /* synthetic */ boolean lambda$attachLongPressCopy$14(android.view.View view) {
        /*
         * ① 已有复制框在显示：直接吞掉本次长按，不再弹新的。
         *    这是"无限打开"的直接修复。
         */
        if (sCopyDialogShowing) {
            return true;
        }
        /* ② 长按源在复制框内部：同样吞掉，不让它再套一层 */
        if (view instanceof com.tencent.qqlitepro.hook.SettingsInjector.SelectableTextView
                || isInsideCopyDialog(view)) {
            return true;
        }
        try {
            java.lang.CharSequence text = ((android.widget.TextView) view).getText();
            java.lang.String string = text == null ? "" : text.toString();
            if (string.trim().isEmpty()) {
                return false;
            }
            return showTextCopyDialog(view.getContext(), string);
        } catch (java.lang.Throwable unused) {
            return false;
        }
    }

    /**
     * 长按前做一次"是否来自复制框内部"的判定。
     *
     * 复制框里的 TextView 是 SelectableTextView，
     * 它不装 LongClick 监听，但万一被别处 attach 过（例如 buildNoticeDetail
     * 里批量 attach），这里再兜一层。
     */
    private static boolean isInsideCopyDialog(android.view.View v) {
        try {
            android.view.View cur = v;
            int depth = 0;
            while (cur != null && depth++ < 12) {
                android.view.ViewParent p = cur.getParent();
                if (!(p instanceof android.view.View)) {
                    return false;
                }
                android.view.View pv = (android.view.View) p;
                if (pv instanceof com.tencent.qqlitepro.hook.SettingsInjector.SelectableTextView) {
                    return true;
                }
                cur = pv;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void linkifyWithBrowser(android.widget.TextView textView) {
        android.text.Spannable spannable;
        java.lang.Object browserClickSpan;
        if (textView == null || sLinkifyBusy) {
            return;
        }
        try {
            java.lang.CharSequence text = textView.getText();
            if (text != null && text.length() >= 4) {
                java.lang.String string = text.toString();
                java.util.regex.Matcher matcher = URL_PATTERN.matcher(string);
                if (matcher.find()) {
                    sLinkifyBusy = true;
                    try {
                        if (text instanceof android.text.Spannable) {
                            spannable = (android.text.Spannable) text;
                        } else {
                            android.text.SpannableString spannableString = new android.text.SpannableString(text);
                            textView.setText(spannableString, android.widget.TextView.BufferType.SPANNABLE);
                            spannable = spannableString;
                        }
                        for (com.tencent.qqlitepro.hook.SettingsInjector.BrowserClickSpan browserClickSpan2 : (com.tencent.qqlitepro.hook.SettingsInjector.BrowserClickSpan[]) spannable.getSpans(0, spannable.length(), com.tencent.qqlitepro.hook.SettingsInjector.BrowserClickSpan.class)) {
                            spannable.removeSpan(browserClickSpan2);
                        }
                        for (com.tencent.qqlitepro.hook.SettingsInjector.PluginClickSpan pluginClickSpan : (com.tencent.qqlitepro.hook.SettingsInjector.PluginClickSpan[]) spannable.getSpans(0, spannable.length(), com.tencent.qqlitepro.hook.SettingsInjector.PluginClickSpan.class)) {
                            spannable.removeSpan(pluginClickSpan);
                        }
                        for (com.tencent.qqlitepro.hook.SettingsInjector.LanzouClickSpan lanzouSpan : (com.tencent.qqlitepro.hook.SettingsInjector.LanzouClickSpan[]) spannable.getSpans(0, spannable.length(), com.tencent.qqlitepro.hook.SettingsInjector.LanzouClickSpan.class)) {
                            spannable.removeSpan(lanzouSpan);
                        }
                        boolean zContains = sPluginNoticeTexts.contains(textView);
                        matcher.reset();
                        while (matcher.find()) {
                            int iStart = matcher.start();
                            int iEnd = matcher.end();
                            while (iEnd > iStart && URL_TRAILING.indexOf(string.charAt(iEnd - 1)) >= 0) {
                                iEnd--;
                            }
                            if (iEnd - iStart >= 5) {
                                java.lang.String strSubstring = string.substring(iStart, iEnd);
                                if (com.tencent.qqlitepro.util.Lanzou.isLanzou(strSubstring)) {
                                    /*
                                     * 蓝奏云链接：全局生效，点击后进入自建的详情界面
                                     * （展示文件信息 + 下载按钮），而不是丢给浏览器。
                                     */
                                    browserClickSpan = new com.tencent.qqlitepro.hook.SettingsInjector.LanzouClickSpan(
                                            strSubstring, -3066993, string);
                                } else if (zContains) {
                                    browserClickSpan = new com.tencent.qqlitepro.hook.SettingsInjector.PluginClickSpan(strSubstring, -13669408);
                                } else {
                                    browserClickSpan = new com.tencent.qqlitepro.hook.SettingsInjector.BrowserClickSpan(strSubstring, -13669408);
                                }
                                spannable.setSpan(browserClickSpan, iStart, iEnd, 33);
                            }
                        }
                        textView.setMovementMethod(new com.tencent.qqlitepro.hook.SettingsInjector.LinkClickMovementMethod());
                    } finally {
                        sLinkifyBusy = false;
                    }
                }
            }
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("识别正文链接失败: " + th);
        }
    }

    static final class BrowserClickSpan extends android.text.style.ClickableSpan {
        private final int color;
        private final java.lang.String url;

        BrowserClickSpan(java.lang.String str, int i) {
            this.url = str;
            this.color = i;
        }

        @Override // android.text.style.ClickableSpan
        public void onClick(android.view.View view) {
            com.tencent.qqlitepro.hook.SettingsInjector.openBrowserChooser(view == null ? null : view.getContext(), this.url);
        }

        @Override // android.text.style.ClickableSpan, android.text.style.CharacterStyle
        public void updateDrawState(android.text.TextPaint textPaint) {
            super.updateDrawState(textPaint);
            textPaint.setColor(this.color);
            textPaint.setUnderlineText(true);
            textPaint.setFakeBoldText(false);
        }
    }

    /**
     * 蓝奏云链接的点击高亮。
     * 点击后进入模块自建的"蓝奏云文件"界面（不是打开浏览器）。
     */
    static final class LanzouClickSpan extends android.text.style.ClickableSpan {
        private final int color;
        private final java.lang.String url;
        private final java.lang.String fullText;

        LanzouClickSpan(java.lang.String url, int color, java.lang.String fullText) {
            this.url = url;
            this.color = color;
            this.fullText = fullText;
        }

        @Override
        public void onClick(android.view.View view) {
            try {
                java.lang.String pwd = com.tencent.qqlitepro.util.Lanzou.guessPassword(this.fullText);
                openLanzouDialog(view == null ? null : view.getContext(), this.url, pwd);
            } catch (java.lang.Throwable th) {
                com.tencent.qqlitepro.util.Log.w("打开蓝奏云界面失败: " + th);
            }
        }

        @Override
        public void updateDrawState(android.text.TextPaint textPaint) {
            super.updateDrawState(textPaint);
            textPaint.setColor(this.color);
            textPaint.setUnderlineText(true);
            textPaint.setFakeBoldText(false);
        }
    }

    /* ===== 蓝奏云文件详情界面（自建，带文件信息与下载按钮） ===== */
    private static volatile android.app.Dialog sLanzouDialog;

    public static void openLanzouDialog(final android.content.Context context, final java.lang.String shareUrl, final java.lang.String password) {
        if (context == null || shareUrl == null || shareUrl.isEmpty()) {
            return;
        }
        try {
            final android.app.Dialog dialog = new android.app.Dialog(context);
            dialog.requestWindowFeature(1);
            dialog.setCanceledOnTouchOutside(true);

            final android.widget.LinearLayout root = new android.widget.LinearLayout(context);
            root.setOrientation(1);
            root.setBackgroundColor(-15657960);
            int pad = dp(context, 18.0f);
            root.setPadding(pad, dp(context, 14.0f), pad, dp(context, 16.0f));

            // 标题栏
            android.widget.LinearLayout header = new android.widget.LinearLayout(context);
            header.setOrientation(0);
            header.setGravity(16);
            header.addView(text(context, "蓝奏云文件", TITLE, 17.0f, 3),
                    new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
            android.widget.TextView close = text(context, "关闭", ACCENT, 13.0f, 17);
            close.setPadding(dp(context, 10.0f), dp(context, 4.0f), 0, dp(context, 4.0f));
            close.setClickable(true);
            close.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View v) {
                    try {
                        dialog.dismiss();
                    } catch (java.lang.Throwable ignored) {
                    }
                }
            });
            header.addView(close);
            root.addView(header, rootLp());

            // 内容卡片（先显示"解析中"）
            final android.widget.LinearLayout card = new android.widget.LinearLayout(context);
            card.setOrientation(1);
            android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
            bg.setColor(-14013129);
            bg.setCornerRadius(dpLite(12.0f));
            card.setBackground(bg);
            card.setPadding(dp(context, 14.0f), dp(context, 12.0f), dp(context, 14.0f), dp(context, 12.0f));
            android.widget.LinearLayout.LayoutParams cardLp = rootLp();
            cardLp.topMargin = dp(context, 12.0f);
            card.setLayoutParams(cardLp);

            final android.widget.TextView nameView = text(context, "正在解析…", TITLE, 15.0f, 3);
            nameView.setSingleLine(false);
            card.addView(nameView, rootLp());

            final android.widget.TextView metaView = text(context, "", HINT, 12.5f, 3);
            metaView.setLineSpacing(dp(context, 4.0f), 1.0f);
            card.addView(metaView, withTop(context, 8.0f));

            final android.widget.TextView statusView = text(context, "获取文件信息中，请稍候…", SUB, 12.5f, 3);
            card.addView(statusView, withTop(context, 8.0f));

            root.addView(card, rootLp());

            // 下载按钮
            final android.widget.TextView downloadBtn = text(context, "下载", -1, 15.0f, 17);
            android.graphics.drawable.GradientDrawable btnBg = new android.graphics.drawable.GradientDrawable();
            btnBg.setColor(-11751600);
            btnBg.setCornerRadius(dpLite(22.0f));
            downloadBtn.setBackground(btnBg);
            downloadBtn.setPadding(0, dp(context, 12.0f), 0, dp(context, 12.0f));
            downloadBtn.setEnabled(true);
            android.widget.LinearLayout.LayoutParams btnLp = rootLp();
            btnLp.topMargin = dp(context, 14.0f);
            root.addView(downloadBtn, btnLp);

            android.widget.ScrollView scroll = new android.widget.ScrollView(context);
            scroll.setFillViewport(false);
            scroll.addView(root);
            dialog.setContentView(scroll);
            if (dialog.getWindow() != null) {
                android.view.WindowManager.LayoutParams attrs = dialog.getWindow().getAttributes();
                attrs.width = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.94f);
                dialog.getWindow().setAttributes(attrs);
            }
            dialog.show();
            sLanzouDialog = dialog;

            // 后台解析
            final java.lang.String pwd = password == null ? "" : password;
            new java.lang.Thread(new java.lang.Runnable() {
                @Override
                public void run() {
                    final com.tencent.qqlitepro.util.Lanzou.Info info =
                            com.tencent.qqlitepro.util.Lanzou.resolve(shareUrl, pwd);
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(new java.lang.Runnable() {
                        @Override
                        public void run() {
                            applyLanzouInfo(context, dialog, nameView, metaView, statusView, downloadBtn, info);
                        }
                    });
                }
            }, "lanzou-resolve").start();
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("打开蓝奏云界面失败: " + th);
        }
    }

    private static void applyLanzouInfo(final android.content.Context context, final android.app.Dialog dialog,
                                        android.widget.TextView nameView, android.widget.TextView metaView,
                                        android.widget.TextView statusView, android.widget.TextView downloadBtn,
                                        final com.tencent.qqlitepro.util.Lanzou.Info info) {
        try {
            if (info == null) {
                statusView.setText("解析失败，请稍后重试");
                downloadBtn.setEnabled(false);
                return;
            }
            java.lang.String name = info.name == null || info.name.isEmpty() ? "（未知文件名）" : info.name;
            nameView.setText(name);

            java.lang.StringBuilder meta = new java.lang.StringBuilder();
            if (info.size != null && !info.size.isEmpty()) {
                meta.append("• 大小：").append(info.size).append('\n');
            }
            if (info.time != null && !info.time.isEmpty()) {
                meta.append("• 时间：").append(info.time).append('\n');
            }
            meta.append("• 来源：").append(hostOf(info.shareUrl));
            if (info.password != null && !info.password.isEmpty()) {
                meta.append('\n').append("• 提取码：").append(info.password);
            }
            metaView.setText(meta.toString());

            if (info.ok()) {
                statusView.setText("已解析出下载直链");
                downloadBtn.setEnabled(true);
                downloadBtn.setText("下载");
                downloadBtn.setOnClickListener(new android.view.View.OnClickListener() {
                    @Override
                    public void onClick(android.view.View v) {
                        try {
                            downloadLanzou(context, info);
                        } catch (java.lang.Throwable th) {
                            com.tencent.qqlitepro.util.Log.w("蓝奏云下载失败: " + th);
                        }
                    }
                });
            } else {
                statusView.setText(info.error == null || info.error.isEmpty() ? "解析失败" : info.error);
                downloadBtn.setEnabled(true);
                downloadBtn.setText("用浏览器打开");
                downloadBtn.setOnClickListener(new android.view.View.OnClickListener() {
                    @Override
                    public void onClick(android.view.View v) {
                        try {
                            android.content.Intent it = new android.content.Intent(android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse(info.shareUrl));
                            it.addFlags(268435456);
                            context.startActivity(it);
                        } catch (java.lang.Throwable th) {
                            com.tencent.qqlitepro.util.Log.w("打开浏览器失败: " + th);
                        }
                    }
                });
            }
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("填充蓝奏云信息失败: " + th);
        }
    }

    private static java.lang.String hostOf(java.lang.String url) {
        try {
            return new java.net.URL(url).getHost();
        } catch (java.lang.Throwable ignored) {
            return url;
        }
    }

    /** 下载蓝奏云文件到模块的下载目录 */
    private static void downloadLanzou(final android.content.Context context, final com.tencent.qqlitepro.util.Lanzou.Info info) {
        final android.widget.Toast[] holder = new android.widget.Toast[1];
        toast(context, "开始下载…");
        new java.lang.Thread(new java.lang.Runnable() {
            @Override
            public void run() {
                java.lang.String msg;
                try {
                    java.io.File dir = com.tencent.qqlitepro.util.Storage.dir(context, "downloads");
                    java.lang.String fileName = info.name == null || info.name.isEmpty()
                            ? ("lanzou_" + java.lang.System.currentTimeMillis())
                            : info.name.replaceAll("[\\\\/:*?\"<>|]", "_");
                    java.io.File out = new java.io.File(dir, fileName);
                    java.net.HttpURLConnection c = (java.net.HttpURLConnection) new java.net.URL(info.directUrl).openConnection();
                    c.setConnectTimeout(15000);
                    c.setReadTimeout(30000);
                    c.setInstanceFollowRedirects(true);
                    c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13)");
                    c.setRequestProperty("Referer", info.shareUrl);
                    java.io.InputStream in = c.getInputStream();
                    java.io.FileOutputStream fos = new java.io.FileOutputStream(out);
                    byte[] buf = new byte[8192];
                    int n;
                    long total = 0;
                    while ((n = in.read(buf)) > 0) {
                        fos.write(buf, 0, n);
                        total += n;
                    }
                    fos.flush();
                    fos.close();
                    in.close();
                    try {
                        c.disconnect();
                    } catch (java.lang.Throwable ignored) {
                    }
                    msg = total > 0 ? ("已保存：" + out.getAbsolutePath()) : "下载内容为空";
                } catch (java.lang.Throwable th) {
                    msg = "下载失败：" + th.getMessage();
                }
                final java.lang.String finalMsg = msg;
                new android.os.Handler(android.os.Looper.getMainLooper()).post(new java.lang.Runnable() {
                    @Override
                    public void run() {
                        toast(context, finalMsg);
                    }
                });
            }
        }, "lanzou-download").start();
    }

    static final class PluginClickSpan extends android.text.style.ClickableSpan {
        private final int color;
        private final java.lang.String url;

        PluginClickSpan(java.lang.String str, int i) {
            this.url = str;
            this.color = i;
        }

        @Override // android.text.style.ClickableSpan
        public void onClick(android.view.View view) {
            com.tencent.qqlitepro.hook.SettingsInjector.handlePluginNoticeLink(view == null ? null : view.getContext(), this.url);
        }

        @Override // android.text.style.ClickableSpan, android.text.style.CharacterStyle
        public void updateDrawState(android.text.TextPaint textPaint) {
            super.updateDrawState(textPaint);
            textPaint.setColor(this.color);
            textPaint.setUnderlineText(true);
            textPaint.setFakeBoldText(false);
        }
    }

    /**
     * 不吞触摸事件的可滚动 MovementMethod。
     *
     * ===== 为什么需要这个类 =====
     * 模块自建的日志/文本展示区原来用 ScrollingMovementMethod，
     * 它会**消费** MOVE 事件来做自身滚动，
     * 结果 TextView 收不到完整手势：
     *   - 长按选词失效
     *   - 选区两端的光标拖不动（用户反馈的"无法拖动光标"）
     *   - 双击选词也不稳
     *
     * 正确做法：只处理「换行/滚动」这类按键语义，
     * 触摸事件一律返回 false 交还给 TextView，
     * 这样文字选择、光标拖动就恢复成系统原生行为。
     */
    private static final class SelectableScrollMovementMethod
            extends android.text.method.BaseMovementMethod {
        private static SelectableScrollMovementMethod sInstance;

        static SelectableScrollMovementMethod get() {
            if (sInstance == null) {
                sInstance = new SelectableScrollMovementMethod();
            }
            return sInstance;
        }

        @Override
        public boolean onTouchEvent(android.widget.TextView widget,
                                    android.text.Spannable buffer,
                                    android.view.MotionEvent event) {
            /* 关键：不消费触摸，全部交回 TextView，选择/光标拖动才正常 */
            return false;
        }

        @Override
        public boolean canSelectArbitrarily() {
            return true;
        }
    }

    /**
     * 让一个 TextView 既可滚动/可选词，又能拖动光标。
     * 统一入口，避免各处再手写 setMovementMethod。
     */
    /**
     * 让一个 TextView「可滚动 + 可选中」。
     *
     * ===== 重要：不要覆盖 movementMethod =====
     *   setTextIsSelectable(true) 内部会把 movementMethod 设成
     *   ArrowKeyMovementMethod —— 系统选择手柄（左右两个光标）完全依赖它。
     *   如果之后又 setMovementMethod(SelectableScrollMovementMethod)，
     *   手柄就再也不出现了（用户反馈的"光标未显示"）。
     *
     *   所以这里只在「文本不可选」的纯日志场景下才替换 movement：
     *   日志不需要选词手柄，用不消费触摸的实现避免吞手势即可。
     */
    private static void makeSelectable(android.widget.TextView tv) {
        makeSelectable(tv, true);
    }

    /**
     * @param needHandles true = 需要系统选择手柄（正文/预览等）
     *                    false = 纯日志展示，不需要手柄，可安全替换 movement
     */
    private static void makeSelectable(android.widget.TextView tv, boolean needHandles) {
        if (tv == null) {
            return;
        }
        try {
            tv.setHorizontallyScrolling(false);
            /*
             * 先记下当前的 movementMethod：
             * 如果上层已经挂了 LinkClickMovementMethod（链接可点），
             * setTextIsSelectable(true) 会把它覆盖成 ArrowKeyMovementMethod，
             * 导致链接点不了。
             * 现在保存 → setTextIsSelectable → 再装回去（它是 ArrowKey 子类，手柄照样有）。
             */
            android.text.method.MovementMethod keep = tv.getMovementMethod();
            boolean keepCustom = keep instanceof LinkClickMovementMethod;

            if (needHandles) {
                tv.setTextIsSelectable(true);
                tv.setLongClickable(true);
                tv.setFocusable(true);
                tv.setFocusableInTouchMode(true);
                if (keepCustom) {
                    /* 复原自定义（ArrowKey 子类），手柄与链接点击都保留 */
                    tv.setMovementMethod(keep);
                }
            } else {
                tv.setTextIsSelectable(true);
                tv.setLongClickable(true);
                tv.setMovementMethod(SelectableScrollMovementMethod.get());
            }
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("makeSelectable 失败: " + t);
        }
    }

    /**
     * 「可点击链接 + 可选中文字」两用的 MovementMethod。
     *
     * ===== 为什么不能继承 LinkMovementMethod =====
     * LinkMovementMethod.onTouchEvent 在 ACTION_DOWN 时会自己接管手势
     * （记录按下位置、必要时消费事件），
     * 一旦 TextView 上挂了它，系统就拿不到完整的手势序列，
     * 结果是：
     *   - 长按选中文字后，选区两端的**光标拖不动**
     *   - 双击选词也不稳定
     * 这正是"模块自建的文字复制界面无法拖动光标"的根因。
     *
     * ===== 现在的做法 =====
     * 继承 BaseMovementMethod（不碰触摸），自己只在「抬起且位移很小」时
     * 判断是否点在链接上：
     *   - 命中链接 → 执行 onClick 并返回 true
     *   - 其余所有情况 → 返回 false，完全交还 TextView
     * 这样链接可点、文字可选、光标可拖，三者互不干扰。
     */
    /**
     * 「可点击链接 + 可选中文字（带系统选择手柄）」两用的 MovementMethod。
     *
     * ===== 为什么必须继承 ArrowKeyMovementMethod =====
     *
     * 之前这里继承的是 BaseMovementMethod，虽然「不消费触摸」看起来没问题，
     * 但系统选择手柄（左右两个水滴形光标）的**出现、绘制、拖拽**
     * 全部依赖 ArrowKeyMovementMethod 的实现：
     *   - onTouchEvent 里对 ACTION_DOWN/MOVE/UP 做 Selection 的 setSelection
     *   - 维护光标位置、触发 handle 更新
     * 换成 BaseMovementMethod 后 TextView 只当它是"普通 method"，
     * 根本不会进入"可拖拽选择"状态 —— 表现为长按变蓝但没有手柄。
     *
     * 所以现在改为 extends ArrowKeyMovementMethod：
     *   - 父类照常处理所有触摸（手柄出现、拖拽、选词全正常）
     *   - 我们只在 "抬手且位移很小" 时，额外判断是否点在链接上，
     *     命中就执行 onClick 并返回 true（阻止父类的光标落点行为）
     *
     * 这样链接可点、文字可选、手柄可拖，三者共存。
     */
    private static final class LinkClickMovementMethod
            extends android.text.method.ArrowKeyMovementMethod {
        private long downAt;
        private float downX;
        private float downY;
        /** 长按选词期间不要响应链接点击 */
        private boolean longPressed;

        LinkClickMovementMethod() {
        }

        @Override
        public boolean onTouchEvent(android.widget.TextView textView,
                                    android.text.Spannable spannable,
                                    android.view.MotionEvent motionEvent) {
            try {
                int actionMasked = motionEvent.getActionMasked();
                if (actionMasked == android.view.MotionEvent.ACTION_DOWN) {
                    this.downX = motionEvent.getX();
                    this.downY = motionEvent.getY();
                    this.downAt = android.os.SystemClock.uptimeMillis();
                    this.longPressed = false;
                } else if (actionMasked == android.view.MotionEvent.ACTION_MOVE) {
                    /* 位移超过 touchSlop 视为拖动（选词/拖手柄），不点链接 */
                    try {
                        float slop = android.view.ViewConfiguration
                                .get(textView.getContext()).getScaledTouchSlop();
                        if (java.lang.Math.abs(motionEvent.getX() - this.downX) > slop
                                || java.lang.Math.abs(motionEvent.getY() - this.downY) > slop) {
                            this.longPressed = true;
                        }
                    } catch (Throwable ignored) {
                    }
                } else if (actionMasked == android.view.MotionEvent.ACTION_UP) {
                    boolean quick = !this.longPressed
                            && android.os.SystemClock.uptimeMillis() - this.downAt
                            < android.view.ViewConfiguration.getLongPressTimeout();
                    if (quick) {
                        try {
                            float slop = android.view.ViewConfiguration
                                    .get(textView.getContext()).getScaledTouchSlop();
                            if (java.lang.Math.abs(motionEvent.getX() - this.downX) <= slop
                                    && java.lang.Math.abs(motionEvent.getY() - this.downY) <= slop) {
                                int x = (((int) motionEvent.getX())
                                        - textView.getTotalPaddingLeft()) + textView.getScrollX();
                                int y = (((int) motionEvent.getY())
                                        - textView.getTotalPaddingTop()) + textView.getScrollY();
                                android.text.Layout layout = textView.getLayout();
                                if (layout != null && y >= 0 && y <= layout.getHeight()) {
                                    int line = layout.getLineForVertical(y);
                                    int off = layout.getOffsetForHorizontal(line, x);
                                    android.text.style.ClickableSpan[] spans = spannable.getSpans(
                                            off, off, android.text.style.ClickableSpan.class);
                                    if (spans.length > 0) {
                                        spans[0].onClick(textView);
                                        return true;
                                    }
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            /*
             * 其余情况全部交给父类 ArrowKeyMovementMethod ——
             * 系统选择手柄的出现与拖拽全靠它。
             * 这是「光标能显示」的关键。
             */
            try {
                return super.onTouchEvent(textView, spannable, motionEvent);
            } catch (Throwable t) {
                return false;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void openBrowserChooser(android.content.Context context, java.lang.String str) {
        java.lang.String strTrim;
        if (context == null) {
            return;
        }
        if (str == null) {
            strTrim = "";
        } else {
            try {
                strTrim = str.trim();
            } catch (java.lang.Throwable th) {
                com.tencent.qqlitepro.util.Log.w("打开链接失败: " + th);
                toast(context, "无法打开链接：" + th);
                return;
            }
        }
        if (strTrim.isEmpty()) {
            return;
        }
        if (!strTrim.matches("(?i)^[a-z][a-z0-9+.\\-]*:.*")) {
            strTrim = "http://" + strTrim;
        }
        android.content.Intent intent = new android.content.Intent("android.intent.action.VIEW", android.net.Uri.parse(strTrim));
        intent.addFlags(268435456);
        android.content.Intent intentCreateChooser = android.content.Intent.createChooser(intent, "选择浏览器打开");
        intentCreateChooser.addFlags(268435456);
        context.startActivity(intentCreateChooser);
    }

    /**
     * 可选中文本控件（长按复制界面专用）。
     *
     * ===== 为什么重写 =====
     * 旧实现是**完全自绘**的选择控件（自己画选区、自己画两个圆头光标、
     * 自己在 onTouchEvent 里做 hit-test 和拖动）。
     * 其中有一个致命 bug 直接导致"光标拖不动"：
     *
     *     private void setRange(int i, int i2) {
     *         ...
     *         if (iMax2 >= iMax) {
     *             iMax2 = iMax;   // 两个变量被赋成同一个值
     *             iMax  = iMax2;  // 区间塌缩成长度 0
     *         }
     *         ...
     *     }
     *
     * 拖动右侧光标时 i2 > i 必然成立 → 进入该分支 → 选区长度归零，
     * 表现为「拖右光标没反应 / 选区一闪就没了」。
     * 另外 hitCursor() 的 Y 判定用了 (lineBottom - knobR)，
     * 用户按在圆头上时永远命中不了，也加剧了"拖不动"。
     *
     * ===== 现在的做法 =====
     * 直接使用系统原生选择能力：
     *   setTextIsSelectable(true)
     * 系统自带的手柄（光标圆点）由 TextView 自己绘制与拖拽，
     * 支持长按选词、拖两端、双击选词、放大镜、无障碍，
     * 比自绘实现稳得多，也不受 ROM 差异影响。
     *
     * 对外仍保留原来的 API（selStart / selEnd / selectAll / Listener），
     * 内部改为读写 TextView 自己的 selection，调用方无需改动。
     */
    static final class SelectableTextView extends android.widget.EditText {
        private com.tencent.qqlitepro.hook.SettingsInjector.SelectableTextView.Listener listener;
        private final java.lang.String fullText;

        interface Listener {
            void onSelectionChanged(int i, int i2);
        }

        SelectableTextView(android.content.Context context, java.lang.String str) {
            super(context);
            String text = str == null ? "" : str;
            this.fullText = text;
            setText(text, android.widget.TextView.BufferType.SPANNABLE);
            /*
             * ===== 改用 EditText 的原因（终极方案）=====
             *
             * TextView + setTextIsSelectable(true) 在部分定制 ROM（尤其手表）
             * 上不会创建 Editor 实例，于是**选择手柄根本不会被绘制** ——
             * 无论怎么调 movementMethod / clipChildren / padding 都没用，
             * 因为手柄的创建代码压根没跑。
             *
             * EditText 天生持有 Editor（可编辑控件的核心），
             * 手柄的创建、绘制、拖拽由 Editor 全权负责，一定能出现。
             *
             * 做法：EditText 但设为"只读不可编辑"：
             *   setKeyListener(null)   → 不会弹出输入法、无法修改文字
             *   仍然可以长按选词、拖手柄、复制
             */
            /*
             * ===== 关键：不能用 setKeyListener(null) =====
             *
             * 上一版做法是 setKeyListener(null) + setInputType(TYPE_NULL) 做"只读"，
             * 但那会把 EditText 退化成普通 TextView：
             *   - Editor 的 InputMethodState 被清空
             *   - SelectionModifiers（左右两个水滴形选择手柄）不再创建
             *   - 结果就是"能选中变蓝，但没有任何手柄"
             *
             * 正确做法：**保持可编辑性**（这样 Editor/手柄都正常），
             * 再用 InputFilter 把所有输入替换成空串 → 用户无法真的改内容，
             * 但仍然可以长按选词、拖手柄、复制。
             */
            try {
                setFilters(new android.text.InputFilter[]{
                        new android.text.InputFilter() {
                            @Override
                            public CharSequence filter(CharSequence source, int start, int end,
                                                       android.text.Spanned dest, int dstart, int dend) {
                                /* 拒绝一切外部输入（含输入法、粘贴） */
                                return "";
                            }
                        }
                });
            } catch (Throwable ignored) {
            }
            /*
             * 不调用 setKeyListener(null)，保留 Editor 完整能力。
             * 但为了不让软键盘弹出来（手表上会顶掉界面），
             * 把输入类型设为"无建议、无自动补全"的类型。
             */
            try {
                setInputType(android.text.InputType.TYPE_CLASS_TEXT
                        | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
                        | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            } catch (Throwable ignored) {
            }
            /*
             * EditText 默认带下划线/背景框，这里全部去掉，
             * 让它看起来和普通 TextView 一致。
             */
            try {
                setBackground(null);
                setShadowLayer(0f, 0f, 0f, 0);
            } catch (Throwable ignored) {
            }
            /*
             * 关键：不要让 EditText 自动滚动到光标位置，
             * 否则点一下文字整段会跳。
             */
            try {
                setScroller(null);
            } catch (Throwable ignored) {
            }

            /*
             * ===== 修复「光标不显示」=====
             *
             * 关键点：setTextIsSelectable(true) 内部会做的事：
             *   - setFocusableInTouchMode(true)
             *   - setLongClickable(true)
             *   - **setMovementMethod(ArrowKeyMovementMethod.getInstance())**
             * 而系统选择手柄（左右两个水滴形光标）完全依赖
             * ArrowKeyMovementMethod 提供的 onTouchEvent 处理。
             *
             * 之前的错误：先 setTextIsSelectable(true)，
             * 紧接着又 setMovementMethod(SelectableScrollMovementMethod.get())，
             * 把我们自己那个「不消费触摸」的 method 塞进去 ——
             * 结果系统手柄的手势逻辑整个失效，光标再也不出现。
             *
             * 现在：**不再覆盖 movementMethod**，完全交给系统。
             * 那个「不消费触摸」的 method 只用于纯日志展示（不需要选择手柄）。
             */
            /*
             * EditText 天然可选中，**不要再调 setTextIsSelectable**：
             * 在 EditText 上调它会把 movementMethod 换成 ArrowKeyMovementMethod，
             * 并可能干扰 Editor 自己维护的 selection 状态与手柄。
             * 只要保持可编辑 + 有 KeyListener，手柄就会随长按出现。
             */
            setLongClickable(true);
            setFocusable(true);
            setFocusableInTouchMode(true);
            setClickable(true);
            setHorizontallyScrolling(false);
            /* 多行、可换行，长文本才有正确的行布局供手柄定位 */
            setSingleLine(false);
            setMaxLines(Integer.MAX_VALUE);
            /*
             * 文字与边界留出余量：系统手柄会画在行底部/两侧，
             * padding 太小会被父容器裁掉，看起来"光标不见了"。
             */
            int pad = com.tencent.qqlitepro.hook.SettingsInjector.dp(context, 2.0f);
            setPadding(pad, pad, pad, pad);
            setIncludeFontPadding(true);
        }

        @Override
        protected void onSelectionChanged(int selStart, int selEnd) {
            super.onSelectionChanged(selStart, selEnd);
            try {
                Listener l = this.listener;
                if (l != null) {
                    l.onSelectionChanged(selStart, selEnd);
                }
            } catch (Throwable ignored) {
            }
        }

        /**
         * ===== 修复「长按又打开自建界面 / 可无限打开」=====
         *
         * 不设置任何 OnLongClickListener。
         *
         * 原因：attachLongPressCopy 会给 TextView 装一个 LongClick 监听，
         * 长按就弹 showTextCopyDialog。
         * 如果这个对话框里的 TextView 也带着同样的监听，
         * 在对话框里长按 → 又弹一个新对话框 → 再长按 → 再弹……
         * 无限套娃。
         *
         * 这里的职责只是「选中 + 复制」，长按应当由系统接管做选词，
         * 绝不弹窗口。
         */
        /**
         * ===== 长按选词：保证出现「两个」手柄 =====
         *
         * 为什么只有一个手柄：
         *   EditText 长按时系统默认只是把光标放到按下的位置，
         *   此时 selection 的 start == end（插入点，collapsed）——
         *   这种状态下 Android 只画一个插入点手柄，不会有两个选区手柄。
         *
         *   只有 selection 有**实际长度**（start != end）时，
         *   Editor 才会创建左右两个水滴形 SelectionModifiers。
         *
         * 所以这里主动接管长按：
         *   1) 先算出按下位置对应的字符 offset
         *   2) 尝试选中一整个「词」（中英文都覆盖）
         *   3) 兜底选中整行
         *   保证 start != end，两个手柄随即出现。
         */
        @Override
        public boolean performLongClick() {
            try {
                if (selectWordAtLastTouch()) {
                    return true;
                }
            } catch (Throwable ignored) {
            }
            return super.performLongClick();
        }

        /** 最近一次按下的坐标（供 performLongClick 定位选词） */
        private float lastTouchX = -1f;
        private float lastTouchY = -1f;

        @Override
        public boolean onTouchEvent(android.view.MotionEvent event) {
            try {
                if (event != null && event.getActionMasked()
                        == android.view.MotionEvent.ACTION_DOWN) {
                    this.lastTouchX = event.getX();
                    this.lastTouchY = event.getY();
                }
            } catch (Throwable ignored) {
            }
            return super.onTouchEvent(event);
        }

        /**
         * 按最后触摸位置选中一个词（或整行）。
         *
         * @return true 表示已成功建立非空选区
         */
        private boolean selectWordAtLastTouch() {
            try {
                android.text.Layout layout = getLayout();
                if (layout == null) {
                    return false;
                }
                float x = this.lastTouchX;
                float y = this.lastTouchY;
                if (x < 0f || y < 0f) {
                    return false;
                }
                int ix = (int) (x - getTotalPaddingLeft() + getScrollX());
                int iy = (int) (y - getTotalPaddingTop() + getScrollY());
                if (iy < 0 || iy > layout.getHeight()) {
                    return false;
                }
                int line = layout.getLineForVertical(iy);
                int lineStart = layout.getLineStart(line);
                int lineEnd = layout.getLineEnd(line);
                CharSequence text = getText();
                if (text == null || lineEnd <= lineStart) {
                    return false;
                }
                int off = layout.getOffsetForHorizontal(line, ix);
                off = Math.max(lineStart, Math.min(off, lineEnd));

                /* 在行内找词的边界（以空白/标点分段，兼容中英文） */
                int ws = off;
                int we = off;
                while (ws > lineStart && !isWordBreak(text.charAt(ws - 1))) {
                    ws--;
                }
                while (we < lineEnd && !isWordBreak(text.charAt(we))) {
                    we++;
                }
                if (we <= ws) {
                    /* 兜底：整行 */
                    ws = lineStart;
                    we = lineEnd;
                    /* 去掉行尾换行 */
                    while (we > ws && (text.charAt(we - 1) == '\n'
                            || text.charAt(we - 1) == '\r')) {
                        we--;
                    }
                }
                if (we <= ws) {
                    return false;
                }
                setSelection(ws, we);
                return true;
            } catch (Throwable ignored) {
                return false;
            }
        }

        /** 词的分隔符判定 */
        private static boolean isWordBreak(char c) {
            if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                return true;
            }
            /* 常见中英文标点都当分隔符，选词更符合直觉 */
            return "，。！？；：、（）【】《》“”‘’…—,.!?;:()[]<>\"'".indexOf(c) >= 0;
        }

        int selEnd() {
            try {
                return getSelectionEnd();
            } catch (Throwable ignored) {
                return -1;
            }
        }

        int selStart() {
            try {
                return getSelectionStart();
            } catch (Throwable ignored) {
                return -1;
            }
        }

        void setSelectionListener(com.tencent.qqlitepro.hook.SettingsInjector.SelectableTextView.Listener listener) {
            this.listener = listener;
        }

        /**
         * 全选：交给系统，手柄会出现在首尾两端。
         * 注意方法名不能叫 selectAll（EditText 已有同名的无参 public 方法）。
         */
        void selectAllText() {
            try {
                /*
                 * 注意：TextView.setSelection(int,int) 是 protected，
                 * 这里用 super 调不到（同名重载仍受访问限制），
                 * 改用公开的 setSelection(int) + 系统选中语义：
                 * 通过 setText 重置后设置 selection 起点，
                 * 再调用 Selection.selectAll（android.text.Selection 是公开 API）。
                 */
                android.text.Selection.selectAll(getEditableText());
                Listener l = this.listener;
                if (l != null) {
                    l.onSelectionChanged(selStart(), selEnd());
                }
            } catch (Throwable ignored) {
            }
        }
    }


    private static boolean showTextCopyDialog(android.content.Context context, java.lang.String str) {
        if (context == null) {
            return false;
        }
        if (sCopyDialogShowing) {
            return false;
        }
        sCopyDialogShowing = true;
        try {
            android.app.Dialog dialog = new android.app.Dialog(context);
            dialog.requestWindowFeature(1);
            android.widget.ScrollView scrollView = new android.widget.ScrollView(context);
            scrollView.setFillViewport(false);
            /*
             * ===== 修复「选择手柄看不到」=====
             *
             * 系统选择手柄（左右两个水滴形光标）是画在 TextView 内容区域
             * 之外/边缘的（行底部往下凸出一截）。
             * 默认 ViewGroup 会 clipChildren=true，
             * 手柄凸出的部分会被父容器直接裁掉 —— 看起来就是"没有光标"。
             *
             * 这里把裁剪全部关掉，并给上下留出足够空间让手柄能露出来。
             */
            scrollView.setClipToPadding(false);
            scrollView.setClipChildren(false);
            int knobRoom = dp(context, 14.0f);
            scrollView.setPadding(0, knobRoom, 0, knobRoom);
            android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
            linearLayout.setOrientation(1);
            linearLayout.setBackgroundColor(-15657960);
            linearLayout.setPadding(dp(context, 14.0f), dp(context, 12.0f),
                    dp(context, 14.0f), dp(context, 12.0f));
            linearLayout.setClipChildren(false);
            linearLayout.setClipToPadding(false);
            scrollView.addView(linearLayout, new android.widget.FrameLayout.LayoutParams(-1, -2));
            dialog.setContentView(scrollView);
            android.view.Window window = dialog.getWindow();
            if (window != null) {
                android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
                gradientDrawable.setColor(-15657960);
                window.setBackgroundDrawable(gradientDrawable);
                window.setLayout(-1, -1);
                window.setSoftInputMode(3);
            }
            linearLayout.addView(section(context, "长按复制"));
            java.lang.String str2 = str == null ? "" : str;
            com.tencent.qqlitepro.hook.SettingsInjector.SelectableTextView selectableTextView = new com.tencent.qqlitepro.hook.SettingsInjector.SelectableTextView(context, str2);
            selectableTextView.setTextColor(-1644309);
            selectableTextView.setTextSize(13.0f);
            selectableTextView.setLineSpacing(dp(context, 4.0f), 1.0f);
            /*
             * 不再把 padding 清零：系统选择手柄画在文字行底部，
             * padding=0 时会被裁掉，看起来"光标不显示"。
             * 构造器里已经给了 2dp 的内边距，这里保持。
             */
            selectableTextView.setBackground(null);
            android.widget.TextView textViewText = text(context, "长按正文选中文字，拖动两端光标可调整选区", HINT, 11.0f, 8388611);
            selectableTextView.setSelectionListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda54(textViewText));
            linearLayout.addView(selectableTextView, rootLp());
            linearLayout.addView(gap(context, 6.0f));
            linearLayout.addView(textViewText, rootLp());
            linearLayout.addView(gap(context, 10.0f));
            linearLayout.addView(saveButton(context, "复制选中", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda55(selectableTextView, str2, context, dialog)));
            linearLayout.addView(gap(context, 8.0f));
            linearLayout.addView(saveButton(context, "全选", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda56(selectableTextView)));
            linearLayout.addView(gap(context, 8.0f));
            linearLayout.addView(saveButton(context, "复制全文", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda58(context, str, dialog)));
            linearLayout.addView(gap(context, 8.0f));
            linearLayout.addView(saveButton(context, "关闭", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda205(dialog)));

            /*
             * 关键：无论用哪种方式关闭（按钮 / 返回键 / 点外部），
             * 都要复位 sCopyDialogShowing，否则之后再也弹不出来。
             */
            dialog.setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(android.content.DialogInterface d) {
                    sCopyDialogShowing = false;
                }
            });

            dialog.show();
            return true;
        } catch (java.lang.Throwable th) {
            sCopyDialogShowing = false;
            com.tencent.qqlitepro.util.Log.w("长按复制面板弹出失败: " + th);
            return false;
        }
    }

    static /* synthetic */ void lambda$showTextCopyDialog$15(android.widget.TextView textView, int i, int i2) {
        java.lang.String str;
        if (i2 > i) {
            str = "已选中 " + (i2 - i) + " 字，点「复制选中」复制";
        } else {
            str = "长按正文选中文字，拖动两端光标可调整选区";
        }
        textView.setText(str);
    }

    static /* synthetic */ void lambda$showTextCopyDialog$16(com.tencent.qqlitepro.hook.SettingsInjector.SelectableTextView selectableTextView, java.lang.String str, android.content.Context context, android.app.Dialog dialog) {
        int iSelStart = selectableTextView.selStart();
        int iSelEnd = selectableTextView.selEnd();
        if (iSelStart < 0 || iSelEnd <= iSelStart || iSelEnd > str.length()) {
            toast(context, "请先长按正文选中要复制的文字");
        } else {
            copyToClipboard(context, str.substring(iSelStart, iSelEnd));
            dialog.dismiss();
        }
    }

    static /* synthetic */ void lambda$showTextCopyDialog$18(android.content.Context context, java.lang.String str, android.app.Dialog dialog) {
        copyToClipboard(context, str);
        dialog.dismiss();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void allowParentIntercept(android.view.View view, boolean z) {
        try {
            android.view.ViewParent parent = view.getParent();
            if (parent != null) {
                parent.requestDisallowInterceptTouchEvent(!z);
            }
        } catch (java.lang.Throwable unused) {
        }
    }

    private static void copyToClipboard(android.content.Context context, java.lang.String str) {
        try {
            android.content.ClipboardManager clipboardManager = (android.content.ClipboardManager) context.getSystemService("clipboard");
            if (clipboardManager == null) {
                toast(context, "复制失败：剪贴板不可用");
                return;
            }
            if (str == null) {
                str = "";
            }
            clipboardManager.setPrimaryClip(android.content.ClipData.newPlainText("text", str));
            toast(context, "已复制到剪贴板");
        } catch (java.lang.Throwable th) {
            toast(context, "复制失败：" + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object makeCategory(java.lang.ClassLoader classLoader, java.lang.Class<?> cls, java.lang.Class<?> cls2, java.lang.Object obj, java.lang.String str, java.lang.String str2, int i) throws java.lang.Exception {
        java.lang.Object objNewProxyInstance = java.lang.reflect.Proxy.newProxyInstance(classLoader, new java.lang.Class[]{cls2}, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda180(i, obj));
        java.lang.reflect.Constructor<?> declaredConstructor = cls.getDeclaredConstructor(java.lang.String.class, java.lang.String.class, cls2);
        declaredConstructor.setAccessible(true);
        return declaredConstructor.newInstance(str, str2, objNewProxyInstance);
    }

    static /* synthetic */ java.lang.Object lambda$makeCategory$19(int i, java.lang.Object obj, java.lang.Object obj2, java.lang.reflect.Method method, java.lang.Object[] objArr) throws java.lang.Throwable {
        if (method.getName().equals("invoke")) {
            java.lang.Object obj3 = (objArr == null || objArr.length <= 0) ? null : objArr[0];
            if (obj3 != null) {
                /*
                 * 官方群门禁已整体移除：不再做任何群成员校验，
                 * 直接渲染模块主菜单。
                 * （原来这里会判断 isGroupPassed()，未通过时弹提示且不渲染。）
                 */
                buildMenu(obj3, i, obj);
            }
        } else if (method.getName().equals("toString")) {
            return "EnhancedModuleSettings";
        }
        if (method.getReturnType() == java.lang.Boolean.TYPE) {
            return java.lang.Boolean.FALSE;
        }
        return method.getReturnType() == java.lang.Integer.TYPE ? 0 : null;
    }

    /**
     * 关掉宿主设置页 ScrollView 的 fillViewport，消除底部大片空白。
     *
     * 只改 fillViewport 这一个属性，不动宿主的布局层级，
     * 对宿主其它页面无副作用（这些 ScrollView 内容通常都超过一屏）。
     */
    public static void normalizeHostSettingsLayout(android.app.Activity activity) {
        if (activity == null) return;
        try {
            android.view.View root = activity.getWindow() == null
                    ? null : activity.getWindow().getDecorView();
            if (root == null) return;
            int fixed = fixFillViewport(root, 0);
            int wrapped = fixContentHeight(root, 0);
            if (fixed > 0 || wrapped > 0) {
                com.tencent.qqlitepro.util.Log.i("设置页: 关闭 fillViewport=" + fixed
                        + " 处，内容高度改 WRAP_CONTENT=" + wrapped + " 处");
            }
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("设置页: normalize 失败 " + t);
        }
    }

    /** 递归关闭 fillViewport，返回处理个数 */
    private static int fixFillViewport(android.view.View v, int depth) {
        if (v == null || depth > 12) return 0;
        int n = 0;
        if (v instanceof android.widget.ScrollView) {
            android.widget.ScrollView sv = (android.widget.ScrollView) v;
            if (sv.isFillViewport()) {
                sv.setFillViewport(false);
                n++;
            }
        }
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                n += fixFillViewport(g.getChildAt(i), depth + 1);
            }
        }
        return n;
    }

    /**
     * 把 ScrollView 的**直接内容子 View** 高度改成 WRAP_CONTENT。
     *
     * 只关 fillViewport 还不够：宿主的内容容器本身是 MATCH_PARENT，
     * 仍会被拉到满屏高度（实测 LinearLayout y=0..468 h=468），
     * 于是列表下方留出一整块同色空白。
     * 这里只改 ScrollView 的第一个子 View —— 那是内容容器，
     * 改它不会影响宿主任何交互逻辑。
     */
    private static int fixContentHeight(android.view.View v, int depth) {
        if (v == null || depth > 12) return 0;
        int n = 0;
        if (v instanceof android.widget.ScrollView) {
            android.widget.ScrollView sv = (android.widget.ScrollView) v;
            if (sv.getChildCount() > 0) {
                android.view.View child = sv.getChildAt(0);
                android.view.ViewGroup.LayoutParams lp = child.getLayoutParams();
                if (lp != null
                        && lp.height != android.view.ViewGroup.LayoutParams.WRAP_CONTENT) {
                    lp.height = android.view.ViewGroup.LayoutParams.WRAP_CONTENT;
                    child.setLayoutParams(lp);
                    n++;
                }
            }
        }
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                n += fixContentHeight(g.getChildAt(i), depth + 1);
            }
        }
        return n;
    }

    private static android.view.ViewGroup scopeGroup(java.lang.Object obj) throws java.lang.Throwable {
        return (android.view.ViewGroup) obj.getClass().getMethod("getGroup", new java.lang.Class[0]).invoke(obj, new java.lang.Object[0]);
    }

    /**
     * 让页面容器按内容高度排版，消除底部空白。
     *
     * 宿主的 SettingsActivity 用一个 fillViewport=true 的 ScrollView 包住
     * 我们注入的容器。fillViewport 的语义是「内容不足一屏时拉伸到一屏」，
     * 于是短页面（主菜单滚到底、关于页、下载管理页等）下方会出现大片纯色空白。
     *
     * 处理方式（逐级向上找）：
     *   1) 容器自身 LayoutParams 高度改为 WRAP_CONTENT；
     *   2) 向上找最近的 ScrollView，若 fillViewport=true 则关掉；
     *   3) 若该 ScrollView 的外层还有 LinearLayout 用 weight 撑高，
     *      把它的高度也改成 WRAP_CONTENT，否则关掉 fillViewport 仍然会留白。
     */
    private static void normalizeContainerHeight(android.view.ViewGroup container) {
        try {
            android.view.ViewGroup.LayoutParams lp = container.getLayoutParams();
            if (lp != null && lp.height != android.view.ViewGroup.LayoutParams.WRAP_CONTENT) {
                lp.height = android.view.ViewGroup.LayoutParams.WRAP_CONTENT;
                container.setLayoutParams(lp);
            }
        } catch (Throwable ignored) {
        }
        try {
            /* 向上最多找 5 层，定位承载内容的 ScrollView */
            android.view.ViewParent p = container.getParent();
            for (int depth = 0; depth < 5 && p != null; depth++) {
                if (p instanceof android.widget.ScrollView) {
                    android.widget.ScrollView sv = (android.widget.ScrollView) p;
                    if (sv.isFillViewport()) {
                        sv.setFillViewport(false);
                    }
                    /*
                     * ScrollView 自身若被 weight 拉满高度，空白仍在，
                     * 这里不动它的高度 —— ScrollView 满高是必要的（否则不能滚），
                     * 真正要治的是「内容被拉伸」，fillViewport=false 已解决。
                     */
                    break;
                }
                if (!(p instanceof android.view.View)) {
                    break;
                }
                p = ((android.view.View) p).getParent();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void buildMenu(java.lang.Object obj, int i, java.lang.Object obj2) {
        try {
            android.view.ViewGroup viewGroupScopeGroup = scopeGroup(obj);
            if (viewGroupScopeGroup == null) {
                return;
            }
            android.content.Context context = viewGroupScopeGroup.getContext();
            viewGroupScopeGroup.removeAllViews();
            renderMenu(context, viewGroupScopeGroup);
            int i2 = sPendingPage;
            if (i2 != 0) {
                sPendingPage = 0;
                openPage(viewGroupScopeGroup, i2);
            }
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("构建增强模块设置主菜单失败: " + th);
        }
    }

    /** 通知红点当前数量（-1=未知/未拉取） */
    private static volatile int sUnread = -1;
    /** 上次见过的最新公告 id（用于「新公告 Toast」去重，首次为空不弹） */
    private static volatile String sLastNoticeId = "";
    private static volatile boolean sPollingStarted = false;
    private static volatile android.widget.TextView sBadgeView = null;

    /**
     * 主菜单顶部：左边标题，右边「通知」按钮 + 小红点。
     * 红点数量来自 /api/notifications/unread（60 秒轮询，仅前台）。
     */
    private static android.view.View menuHeader(final android.content.Context context) {
        android.widget.LinearLayout bar = new android.widget.LinearLayout(context);
        bar.setOrientation(0);
        bar.setGravity(16);
        bar.setPadding(dp(context, 20.0f), dp(context, 14.0f),
                dp(context, 12.0f), dp(context, 10.0f));

        android.widget.TextView title = text(context, "增强模块设置", TITLE, 17.0f, 8388611);
        bar.addView(title, new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));

        /* 右上角：通知按钮（FrameLayout 便于叠红点） */
        android.widget.FrameLayout box = new android.widget.FrameLayout(context);
        android.widget.LinearLayout.LayoutParams boxLp =
                new android.widget.LinearLayout.LayoutParams(dp(context, 40.0f), dp(context, 34.0f));
        bar.addView(box, boxLp);

        final android.widget.TextView bell = new android.widget.TextView(context);
        bell.setText("通知");
        bell.setTextSize(12.5f);
        bell.setTextColor(ACCENT);
        bell.setGravity(17);
        android.graphics.drawable.GradientDrawable bbg = new android.graphics.drawable.GradientDrawable();
        bbg.setColor(-14935012);
        bbg.setCornerRadius(dp(context, 8));
        bell.setBackground(bbg);
        bell.setClickable(true);
        bell.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                com.tencent.qqlitepro.ui.NoticePage.show(v.getContext());
            }
        });
        box.addView(bell, new android.widget.FrameLayout.LayoutParams(-1, -1));

        /* 红点 */
        final android.widget.TextView badge = new android.widget.TextView(context);
        badge.setTextSize(9f);
        badge.setTextColor(-1);
        badge.setGravity(17);
        badge.setVisibility(android.view.View.GONE);
        android.graphics.drawable.GradientDrawable rbg = new android.graphics.drawable.GradientDrawable();
        rbg.setColor(-65536);
        rbg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        badge.setBackground(rbg);
        android.widget.FrameLayout.LayoutParams blp =
                new android.widget.FrameLayout.LayoutParams(dp(context, 16.0f), dp(context, 16.0f), 8388613);
        box.addView(badge, blp);
        sBadgeView = badge;

        applyBadge(badge, sUnread);
        startNoticePolling(context);
        return bar;
    }

    /** 根据未读数更新红点样式 */
    /**
     * 通知列表页标记已读后，立即刷新这里的小红点。
     * （否则要等下一轮 60s 轮询才更新，体验上就是"点了没反应"）
     */
    public static void refreshUnreadBadge() {
        try {
            final android.widget.TextView badge = sBadgeView;
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        String qq = com.tencent.qqlitepro.http.QqKernel.selfUin();
                        if (qq == null || !qq.matches("\\d{5,12}")) {
                            return;
                        }
                        final int n = com.tencent.qqlitepro.net.FeedbackApi.fetchUnread(qq);
                        if (n < 0) {
                            return;
                        }
                        final int prev = sUnread;
                        sUnread = n;
                        /*
                         * 新通知提示：仅在数量「增加」时弹 Toast。
                         * 首次拉取（prev == -1）不弹，避免一进 app 就提示历史未读。
                         */
                        if (prev >= 0 && n > prev) {
                            com.tencent.qqlitepro.util.EventToast.notice(n - prev);
                        }
                        new android.os.Handler(android.os.Looper.getMainLooper())
                                .post(new Runnable() {
                                    @Override
                                    public void run() {
                                        applyBadge(badge, n);
                                    }
                                });
                    } catch (Throwable ignored) {}
                }
            }, "notice-badge-refresh").start();
        } catch (Throwable ignored) {}
    }

    /** 让通知页直接改红点数字（本地先变，无需等网络） */
    public static void setUnreadBadge(int unread) {
        try {
            sUnread = unread;
            final android.widget.TextView badge = sBadgeView;
            new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    applyBadge(badge, sUnread);
                }
            });
        } catch (Throwable ignored) {}
    }

    private static void applyBadge(android.widget.TextView badge, int unread) {
        try {
            if (badge == null) {
                return;
            }
            if (unread <= 0) {
                badge.setVisibility(android.view.View.GONE);
                return;
            }
            badge.setVisibility(android.view.View.VISIBLE);
            badge.setText(unread > 99 ? "99+" : String.valueOf(unread));
        } catch (Throwable ignored) {}
    }

    /**
     * 通知轮询：分级间隔 + 前后台感知。
     *
     * ============ 需求 ============
     * 「新通知 Toast 在保证续航的前提下做到秒级响应」
     *
     * 旧实现：固定 60 秒一次，且不区分前后台 ——
     *   前台等 60 秒才有提示（远谈不上秒级），
     *   后台仍按同样频率请求（持续耗电与流量）。
     *
     * ============ 现在的策略 ============
     *
     *   前台可见   → 5 秒一次（秒级感知，且只在用户正在用的时候）
     *   后台/息屏  → 60 秒一次（保证不太耗电，回来时也能追上）
     *
     * 判断依据：
     *   - 屏幕是否亮（PowerManager.isInteractive）
     *   - 宿主进程是否在前台（ActivityManager 的 runningAppProcesses
     *     importaince == IMPORTANCE_FOREGROUND）
     *   两者任一不满足就降频。
     *
     * 另外：请求本身有 15s 连接超时，网络差时不会堆积线程（单线程串行）。
     */
    private static final long POLL_FOREGROUND_MS = 5000L;
    private static final long POLL_BACKGROUND_MS = 60000L;

    /** 启动通知轮询（幂等，分级间隔） */
    private static void startNoticePolling(final android.content.Context ctx) {
        if (sPollingStarted) {
            return;
        }
        sPollingStarted = true;
        final android.os.Handler h = new android.os.Handler(android.os.Looper.getMainLooper());
        Runnable task = new Runnable() {
            @Override
            public void run() {
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            String qq = com.tencent.qqlitepro.http.QqKernel.selfUin();
                            if (qq == null || !qq.matches("\\d{5,12}")) {
                                return;
                            }
                            final int n = com.tencent.qqlitepro.net.FeedbackApi.fetchUnread(qq);
                            if (n >= 0) {
                                final int prev = sUnread;
                                sUnread = n;
                                /* 新通知提示：数量增加时弹（首次拉取不弹） */
                                if (prev >= 0 && n > prev) {
                                    com.tencent.qqlitepro.util.EventToast.notice(n - prev);
                                }
                                /*
                                 * ===== 新公告提示（此前完全缺失）=====
                                 *
                                 * 原来这里只查未读数 fetchUnread，
                                 * 从来没有检测「服务端是否发布了新公告」，
                                 * 所以「新公告 Toast」永远不弹
                                 * —— 用户反馈「新消息 Toast 没用」的一半原因。
                                 *
                                 * 做法：拉一次公告列表（只取第 1 页），
                                 * 比较最新一条的 id 与上次记住的 id；
                                 * 不同就说明有新公告，弹提示并更新记录。
                                 * 首次运行只记录不弹（避免一装就弹历史公告）。
                                 */
                                try {
                                    java.util.List<com.tencent.qqlitepro.net
                                            .FeedbackApi.Notice> notices =
                                            com.tencent.qqlitepro.net.FeedbackApi
                                                    .fetchList(qq, false, 1);
                                    if (notices != null && !notices.isEmpty()) {
                                        com.tencent.qqlitepro.net
                                                .FeedbackApi.Notice newest = notices.get(0);
                                        String nid = newest == null ? "" : newest.id;
                                        if (nid != null && !nid.isEmpty()) {
                                            String lastId = sLastNoticeId;
                                            sLastNoticeId = nid;
                                            if (!lastId.isEmpty() && !nid.equals(lastId)) {
                                                com.tencent.qqlitepro.util.EventToast
                                                        .announce(newest.title);
                                                com.tencent.qqlitepro.util.Log.i(
                                                        "[事件提示] 检测到新公告 "
                                                                + nid + " " + newest.title);
                                            }
                                        }
                                    }
                                } catch (Throwable ignoredAnn) {
                                }
                                h.post(new Runnable() {
                                    @Override
                                    public void run() {
                                        applyBadge(sBadgeView, n);
                                    }
                                });
                            }
                        } catch (Throwable ignored) {}
                    }
                }, "notice-poll").start();
                /* 按前后台决定下次间隔 */
                h.postDelayed(this, isHostForeground(ctx)
                        ? POLL_FOREGROUND_MS : POLL_BACKGROUND_MS);
            }
        };
        h.postDelayed(task, 3000L);
        com.tencent.qqlitepro.util.Log.i("通知: 未读数轮询已启动（前台 "
                + (POLL_FOREGROUND_MS / 1000) + "s / 后台 "
                + (POLL_BACKGROUND_MS / 1000) + "s）");
    }

    /**
     * 宿主是否处于前台且屏幕点亮。
     *
     * 两个条件都满足才用高频轮询：
     *   - 屏幕灭 → 用户看不到提示，高频纯属浪费
     *   - 后台   → 同上
     */
    /**
     * 供其它功能判断「宿主是否在前台」的公开入口。
     *
     * TempChatPage 需要它来区分「从聊天页返回」（应重开临时会话列表）
     * 和「应用切后台/息屏」（不该弹）。
     */
    public static boolean isHostForegroundPublic() {
        try {
            android.content.Context ctx =
                    com.tencent.qqlitepro.util.Ctx.get();
            if (ctx == null) {
                return false;
            }
            return isHostForeground(ctx);
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean isHostForeground(android.content.Context ctx) {
        try {
            /* 1) 屏幕是否点亮 */
            android.os.PowerManager pm = (android.os.PowerManager) ctx.getSystemService(
                    android.content.Context.POWER_SERVICE);
            if (pm != null) {
                boolean interactive = true;
                if (android.os.Build.VERSION.SDK_INT >= 20) {
                    interactive = pm.isInteractive();
                } else {
                    interactive = pm.isScreenOn();
                }
                if (!interactive) {
                    return false;
                }
            }
            /* 2) 宿主进程是否前台 */
            android.app.ActivityManager am = (android.app.ActivityManager)
                    ctx.getSystemService(android.content.Context.ACTIVITY_SERVICE);
            if (am != null) {
                java.util.List<android.app.ActivityManager.RunningAppProcessInfo> list =
                        am.getRunningAppProcesses();
                if (list != null) {
                    for (android.app.ActivityManager.RunningAppProcessInfo p : list) {
                        if (p == null || p.processName == null) continue;
                        if (!p.processName.startsWith("com.tencent.qqlite")) continue;
                        return p.importance
                                == android.app.ActivityManager.RunningAppProcessInfo
                                        .IMPORTANCE_FOREGROUND;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        /* 判断不出来时保守用高频（宁可多耗一点也要保证秒级提示） */
        return true;
    }

    /**
     * 打开 Dialog 类功能后，把设置页容器恢复成它所属的分组页。
     *
     * 原因：这类功能（群助手、多账号…）走的是独立全屏 Dialog，
     * 设置页容器本身不该被它们占用 —— 否则用户关掉 Dialog 后会看到空白页。
     * 这里立刻把容器重绘成来源分组页，Dialog 盖在上面；关掉后自然回到列表。
     */
    private static void reopenGroup(final int page,
                                    final android.content.Context context,
                                    final android.view.ViewGroup viewGroup) {
        try {
            sCurrentPage = page;
            viewGroup.removeAllViews();
            if (page == PAGE_GROUP_SOCIAL) {
                buildGroupSocial(context, viewGroup);
            } else if (page == PAGE_ACCOUNT) {
                buildGroupAccount(context, viewGroup);
            } else if (page == PAGE_GROUP_MSG) {
                buildGroupMsg(context, viewGroup);
            } else {
                renderMenu(context, viewGroup);
            }
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("reopenGroup 失败 " + t);
        }
    }

    /**
     * 分组页：消息与回复。
     *
     * 把与「消息内容处理」相关的入口收在一起：
     * 关键词回复、自动回复、AI 总结、定时消息、URL 转语音、发送文件。
     */
    private static void buildGroupMsg(android.content.Context context,
                                      android.view.ViewGroup viewGroup) {
        viewGroup.addView(backRow(context));
        viewGroup.addView(section(context, "消息与回复"));
        viewGroup.addView(navRow(context, "关键词回复", "按关键词触发回复", PAGE_KEYWORD));
        addDivider(viewGroup);
        viewGroup.addView(navRow(context, "自动回复", "私聊收到消息即回复", PAGE_AUTOREPLY));
        addDivider(viewGroup);
        /*
         * ===== AI 入口整合（需求）=====
         *
         * 原来是「AI 总结设置」（只配服务地址/key/模型），
         * AI 回复、AI 自动回复的开关又散在关键词页和自动回复页。
         *
         * 现在统一成一个「AI 功能」页：
         *   服务配置 + 作用会话 + 各 AI 能力状态 + 生成历史
         * 详情见 AiHub。
         */
        viewGroup.addView(navRow(context, "AI 功能",
                "服务配置 / 作用会话 / 总结 / 回复 / 自动回复", PAGE_AI_HUB));
        addDivider(viewGroup);
        viewGroup.addView(navRow(context, "定时消息", "按时自动发送消息", PAGE_AUTO));
        addDivider(viewGroup);
        viewGroup.addView(navRow(context, "URL 转语音发送", "下载音频 / 选择会话发送", PAGE_VOICE));
        addDivider(viewGroup);
        viewGroup.addView(navRow(context, "发送文件", "选择任意格式文件发送", PAGE_FILE));
        addDivider(viewGroup);
        viewGroup.addView(navRow(context, "端口设置",
                "本地 HTTP 服务器 目前端口 " + com.tencent.qqlitepro.util.Config.port(context), PAGE_PORT));
        addDivider(viewGroup);
    }

    /**
     * 分组页：群与空间。
     *
     * 群相关工具 + QQ 动态 + 插件扩展。
     */
    private static void buildGroupSocial(android.content.Context context,
                                         android.view.ViewGroup viewGroup) {
        viewGroup.addView(backRow(context));
        viewGroup.addView(section(context, "群与空间"));
        viewGroup.addView(navRow(context, "群助手", "跨群聚合 / 消息屏蔽档位", 84));
        addDivider(viewGroup);
        viewGroup.addView(navRow(context, "群邀请处理", "待处理的入群邀请与申请", 85));
        addDivider(viewGroup);
        viewGroup.addView(navRow(context, "群等级", "群成员等级徽章与详情", 86));
        addDivider(viewGroup);
        viewGroup.addView(navRow(context, "找群 / 申请加群",
                "输入群号直接申请，支持验证答案", PAGE_FIND_GROUP));
        addDivider(viewGroup);
        viewGroup.addView(navRow(context, "QQ 动态", "定时点赞 / 评论动态 / 黑名单 / 日志", PAGE_QZDYNAMIC));
        addDivider(viewGroup);
        viewGroup.addView(navRow(context, "插件管理",
                "导入 / 删除 / 启停插件 / 运行日志", PAGE_PLUGIN));
        addDivider(viewGroup);
    }

    /**
     * 分组页：会话工具。
     *
     * 账号、网页 CK、收藏、已读、临时会话、下载。
     */
    private static void buildGroupAccount(android.content.Context context,
                                          android.view.ViewGroup viewGroup) {
        viewGroup.addView(backRow(context));
        viewGroup.addView(section(context, "账号与网页 CK"));
        viewGroup.addView(navRow(context, "多账号切换", "切换已登录账号 / 登录新账号", 87));
        addDivider(viewGroup);
        viewGroup.addView(navRow(context, "扫码获取CK", "禁言所需的 CK，扫码获取", 88));
        addDivider(viewGroup);
        viewGroup.addView(section(context, "会话与会话列表"));
        viewGroup.addView(navRow(context, "本地收藏", "长按消息「收藏消息」存本地", 89));
        addDivider(viewGroup);
        viewGroup.addView(navRow(context, "全部标为已读", "把全部单聊和群聊标为已读", 90));
        addDivider(viewGroup);
        viewGroup.addView(navRow(context, "临时会话", "查看全部临时会话并进入聊天", PAGE_TEMP_CHAT));
        addDivider(viewGroup);
        viewGroup.addView(navRow(context, "下载管理", "保存路径 / 查看已下载文件", PAGE_DOWNLOAD));
        addDivider(viewGroup);
    }

    private static void renderMenu(android.content.Context context, android.view.ViewGroup viewGroup) {
        viewGroup.removeAllViews();
        /*
         * 修复「主菜单下方大片空白」：
         *
         * 宿主的设置页把我们的容器塞进一个 fillViewport=true 的 ScrollView 里。
         * 当内容高度小于视口时，fillViewport 会把子 View 拉到满屏，
         * 于是最后一屏底部出现一整块空白（实测截图为半屏纯黑）。
         *
         * 这里把容器自身的 LayoutParams 高度改成 WRAP_CONTENT，
         * 让 ScrollView 按内容真实高度排版，不再强行撑满。
         * 宽度保持 MATCH_PARENT，否则会变成窄条。
         */
        try {
            android.view.ViewGroup.LayoutParams lp = viewGroup.getLayoutParams();
            if (lp != null
                    && lp.height != android.view.ViewGroup.LayoutParams.WRAP_CONTENT) {
                lp.height = android.view.ViewGroup.LayoutParams.WRAP_CONTENT;
                viewGroup.setLayoutParams(lp);
            }
        } catch (Throwable ignored) {
        }
        /* 顶部：标题 + 右上角通知按钮（带红点） */
        viewGroup.addView(menuHeader(context));
        addDivider(viewGroup);
        /*
         * ===== 主菜单按功能归类（收尾整理）=====
         *
         * 原来 17 项平铺，在 468px 的表盘上要滚很久才能找到目标。
         * 现在按「同类归一」整理成 5 个一级入口 + 2 个独立功能：
         *
         *   消息与回复  关键词回复 / 自动回复 / AI 总结 / 定时消息 / 语音 / 发送文件
         *   聊天外观    防撤回 / 翻译 / 群公告 / 媒体选择器 / 邮箱 / 后缀（即基础设置）
         *   群与空间    群助手 / 群邀请 / 群等级 / QQ 动态 / 插件管理
         *   会话工具    多账号 / 扫码CK / 本地收藏 / 全部已读 / 临时会话 / 下载管理
         *   消息气泡    气泡商店（独立，常用）
         *
         * 底部保留：关于模块 / 问题反馈 / 申请内测 / 官方公告
         */
        viewGroup.addView(navRow(context, "消息与回复",
                "关键词 / 自动回复 / AI 功能 / 定时 / 语音", PAGE_GROUP_MSG));
        addDivider(viewGroup);
        viewGroup.addView(navRow(context, "聊天外观",
                "防撤回 / 翻译 / 群公告 / 气泡相关", PAGE_FANG));
        addDivider(viewGroup);
        viewGroup.addView(navRow(context, "群与空间",
                "群助手 / 群邀请 / 等级 / 动态 / 插件", PAGE_GROUP_SOCIAL));
        addDivider(viewGroup);
        viewGroup.addView(navRow(context, "会话工具",
                "多账号 / 扫码CK / 收藏 / 临时会话 / 下载", PAGE_ACCOUNT));
        addDivider(viewGroup);
        viewGroup.addView(navRow(context, "消息气泡",
                "气泡商店 / 气泡尺寸 / 恢复默认", PAGE_BUBBLE));
        addDivider(viewGroup);
        viewGroup.addView(navRow(context, "关于与更新",
                "版本 / 作者 / 反馈 / 内测 / 公告", PAGE_ABOUT));
    }

    private static android.view.View navRow(android.content.Context context, java.lang.String str, java.lang.String str2, int i) {
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(context, 20.0f), dp(context, 16.0f), dp(context, 20.0f), dp(context, 16.0f));
        linearLayout.setLayoutParams(rootLp());
        linearLayout.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda162(i));
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
        android.widget.TextView textViewText = text(context, str, TITLE, 16.0f, 8388611);
        textViewText.setPadding(0, 0, dp(context, 8.0f), 0);
        android.widget.TextView textViewText2 = text(context, str2, -6643546, 12.0f, 8388611);
        linearLayout2.addView(textViewText, rootLp());
        linearLayout2.addView(textViewText2, rootLp());
        linearLayout.addView(linearLayout2);
        linearLayout.addView(text(context, "›", HINT, 22.0f, 17));
        return linearLayout;
    }

    static /* synthetic */ void lambda$navRow$20(int i, android.view.View view) {
        android.view.ViewGroup viewGroup = view.getParent() instanceof android.view.ViewGroup ? (android.view.ViewGroup) view.getParent() : null;
        if (viewGroup != null) {
            openPage(viewGroup, i);
        }
    }

    private static android.view.View backRow(android.content.Context context) {
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(context, 20.0f), dp(context, 14.0f), dp(context, 20.0f), dp(context, 14.0f));
        linearLayout.setLayoutParams(rootLp());
        linearLayout.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda126());
        android.app.Dialog dialog = sMailDialog;
        linearLayout.addView(text(context, (dialog == null || !dialog.isShowing()) ? "←  返回增强模块设置" : "←  返回邮箱管理", HINT, 14.0f, 8388611));
        return linearLayout;
    }

    static /* synthetic */ void lambda$backRow$21(android.view.View view) {
        if (dismissMailDialog()) {
            return;
        }
        android.view.ViewGroup viewGroup = view.getParent() instanceof android.view.ViewGroup ? (android.view.ViewGroup) view.getParent() : null;
        if (viewGroup != null) {
            openPage(viewGroup, 0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void openPage(android.view.ViewGroup viewGroup, int i) {
        /*
         * 修复：原实现是
         *     if (viewGroup == null) { }
         * 空语句块，等于没判空，紧接着 sPageGroup = viewGroup 之后
         * 调用 viewGroup.getContext() 就直接 NPE。
         * 调用方确实存在传 null 的路径（缓存容器被回收 / 宿主重建后取不到 group）。
         */
        if (viewGroup == null) {
            com.tencent.qqlitepro.util.Log.w("openPage: viewGroup 为 null，忽略 page=" + i);
            return;
        }
        sPageGroup = viewGroup;
        if (sCurrentPage == 20 && i != 20) {
            clearMailSendState();
        }
        sCurrentPage = i;
        /*
         * 统一修复「页面下方大片空白」：
         *
         * 宿主的设置页用 fillViewport=true 的 ScrollView 承载我们的容器，
         * 内容不足一屏时会被强行拉伸到满屏，底部出现整块空白。
         * 所有页面（主菜单 + 各子页）都经过 openPage，因此在这里改一次即可，
         * 免得每个 buildXxx 里重复设置。
         */
        normalizeContainerHeight(viewGroup);
        android.content.Context context = viewGroup.getContext();
        viewGroup.removeAllViews();
        switch (i) {
            case 0:
                renderMenu(context, viewGroup);
                break;
            case 1:
                buildFang(context, viewGroup);
                break;
            case 2:
                buildAutoTask(context, viewGroup);
                break;
            case 3:
                buildPort(context, viewGroup);
                break;

            case 77:
                com.tencent.qqlitepro.ui.FeedbackPage.show(context);
                break;
            case PAGE_BETA:
                com.tencent.qqlitepro.ui.BetaPage.show(context);
                break;
            case PAGE_BUBBLE:
                /*
                 * 气泡页现在有两条路：
                 *   ① 进气泡商店（BubbleStorePage）—— 选主题
                 *   ② 进气泡尺寸（BubbleTuning）—— 调宽/字号/内边距
                 *
                 * 商店页是第三方移植的独立 Dialog，不方便往里塞入口，
                 * 所以在进商店之前先给用户一个二选一。
                 */
                com.tencent.qqlitepro.qqmax.BubbleHub.show(context);
                reopenGroup(PAGE_GROUP_MSG, context, viewGroup);
                break;
            case PAGE_BUBBLE_TUNING:
                com.tencent.qqlitepro.qqmax.BubbleTuning.show(context);
                break;
            case PAGE_SETTINGS_BACKUP:
                com.tencent.qqlitepro.qqmax.SettingsBackup.show(context);
                reopenGroup(PAGE_ABOUT, context, viewGroup);
                break;
            case PAGE_TEMP_CHAT:
                /*
                 * 临时会话总览：用独立全屏 Dialog 展示。
                 * 它是会话侧功能，放在模块主菜单更符合预期。
                 */
                com.tencent.qqlitepro.qqmax.TempChatPage.show(context);
                /* 打开后把当前页复位，避免返回时仍停在该"虚拟页" */
                sCurrentPage = 0;
                renderMenu(context, viewGroup);
                break;

            /* ===== 分组页（同类型功能收在一起）===== */
            case PAGE_GROUP_MSG:
                buildGroupMsg(context, viewGroup);
                break;
            case PAGE_GROUP_SOCIAL:
                buildGroupSocial(context, viewGroup);
                break;
            case PAGE_ACCOUNT:
                buildGroupAccount(context, viewGroup);
                break;

            /*
             * 以下为「打开 Dialog 后回到所属分组页」的虚拟页。
             * 这些功能都是模块自建的全屏 Dialog，
             * 不能占用设置页容器（否则关掉 Dialog 后容器是空的）。
             */
            case 84:
                com.tencent.qqlitepro.qqmax.GroupAssistant.show(context);
                reopenGroup(PAGE_GROUP_SOCIAL, context, viewGroup);
                break;
            case 85:
                com.tencent.qqlitepro.qqmax.GroupInvite.show(context);
                reopenGroup(PAGE_GROUP_SOCIAL, context, viewGroup);
                break;
            case 86:
                toast(context, "群等级在群聊里自动显示，无需单独设置");
                reopenGroup(PAGE_GROUP_SOCIAL, context, viewGroup);
                break;
            case 87:
                com.tencent.qqlitepro.qqmax.AccountPage.show(context);
                reopenGroup(PAGE_ACCOUNT, context, viewGroup);
                break;
            case 88:
                com.tencent.qqlitepro.qqmax.WebLoginUI.show(context, null);
                reopenGroup(PAGE_ACCOUNT, context, viewGroup);
                break;
            case 89:
                com.tencent.qqlitepro.qqmax.LocalFavs.showList(context);
                reopenGroup(PAGE_ACCOUNT, context, viewGroup);
                break;
            case 90:
                com.tencent.qqlitepro.qqmax.MarkAllRead.ask(context);
                reopenGroup(PAGE_ACCOUNT, context, viewGroup);
                break;
            case PAGE_FIND_GROUP:
                com.tencent.qqlitepro.qqmax.FindGroup.show(context);
                reopenGroup(PAGE_GROUP_SOCIAL, context, viewGroup);
                break;
            case PAGE_AI_HUB:
                com.tencent.qqlitepro.qqmax.AiHub.show(context);
                reopenGroup(PAGE_GROUP_MSG, context, viewGroup);
                break;
            case 4:
            case 14:
            default:
                buildAbout(context, viewGroup);
                break;
            case 5:
                buildKeywordReply(context, viewGroup);
                break;
            case 6:
                buildAutoReply(context, viewGroup);
                break;
            case 7:
                buildSummary(context, viewGroup);
                break;
            case 8:
                buildVoiceUrl(context, viewGroup);
                break;
            case 9:
                buildFileSend(context, viewGroup);
                break;
            case 10:
                buildDownloadManage(context, viewGroup);
                break;
            case 11:
                buildNotice(context, viewGroup);
                break;
            case 12:
                buildNoticeDetail(context, viewGroup);
                break;
            case 13:
                buildPlugin(context, viewGroup);
                break;
            case 15:
                buildQqDynamic(context, viewGroup);
                break;
            case 16:
                buildMailHome(context, viewGroup);
                break;
            case 17:
                buildMailSetting(context, viewGroup);
                break;
            case 18:
                buildMailInbox(context, viewGroup);
                break;
            case 19:
                buildMailDetail(context, viewGroup);
                break;
            case 20:
                buildMailSend(context, viewGroup);
                break;
            case 21:
                buildNoticeNodes(context, viewGroup);
                break;
            case 22:
                buildMailWebBg(context, viewGroup);
                break;
        }
    }

    private static void hookHostBack(java.lang.Class<?> cls) {
        try {
            int i = 0;
            for (java.lang.reflect.Method method : cls.getDeclaredMethods()) {
                java.lang.String name = method.getName();
                try {
                    if (name.equals("onBackPressed")) {
                        com.tencent.qqlitepro.util.Log.i("拦截宿主方法: " + method.toGenericString());
                        de.robv.android.xposed.XposedBridge.hookMethod(method, new com.tencent.qqlitepro.hook.SettingsInjector.AnonymousClass7());
                    } else {
                        if (name.equals("onKeyUp") || name.equals("onKeyDown")) {
                            de.robv.android.xposed.XposedBridge.hookMethod(method, new com.tencent.qqlitepro.hook.SettingsInjector.AnonymousClass8());
                        }
                    }
                    i++;
                } catch (java.lang.Throwable th) {
                    com.tencent.qqlitepro.util.Log.w("hook 返回方法失败 " + method.getName() + ": " + th);
                }
            }
            if (i > 0) {
                com.tencent.qqlitepro.util.Log.i("已拦截宿主返回/右滑，共 hook " + i + " 个方法 -> " + cls.getName());
            }
        } catch (java.lang.Throwable th2) {
            com.tencent.qqlitepro.util.Log.w("拦截宿主返回失败: " + th2);
        }
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.hook.SettingsInjector$7, reason: invalid class name */
    static class AnonymousClass7 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass7() {
        }

        protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (com.tencent.qqlitepro.hook.SettingsInjector.interceptBack()) {
                    methodHookParam.setResult((java.lang.Object) null);
                }
            } catch (java.lang.Throwable unused) {
            }
        }
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.hook.SettingsInjector$8, reason: invalid class name */
    static class AnonymousClass8 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass8() {
        }

        protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                java.lang.Object obj = (methodHookParam.args == null || methodHookParam.args.length <= 0) ? null : methodHookParam.args[0];
                if ((obj instanceof java.lang.Integer) && ((java.lang.Integer) obj).intValue() == 4 && com.tencent.qqlitepro.hook.SettingsInjector.interceptBack()) {
                    methodHookParam.setResult(java.lang.Boolean.TRUE);
                }
            } catch (java.lang.Throwable unused) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /**
     * 登记：当前进入了模块自建的全屏子页面（如问题反馈）。
     * 让宿主返回键派发时 interceptBack() 能识别到"在子页面"。
     */
    public static void enterSubPage() {
        try {
            sCurrentPage = 77;
        } catch (Throwable ignored) {
        }
    }

    /**
     * 复位页面导航状态（供外部全屏 Dialog 关闭时调用）。
     *
     * 背景：FeedbackPage 等自建全屏页以 77 号"虚拟页面"形式存在，
     * 用户按返回/关闭后 BACK 事件会继续传给宿主 SettingsActivity，
     * 命中模块的 interceptBack() → 它会 removeAllViews + renderMenu 重绘，
     * 在 Dialog 刚关闭、窗口焦点切换的瞬间执行会渲染异常（整屏灰）。
     * 这里先复位状态，让 interceptBack() 返回 false，宿主走正常返回逻辑。
     */
    public static void resetNavigationState() {
        try {
            sCurrentPage = 0;
        } catch (Throwable ignored) {
        }
    }

    /**
     * 全屏 Dialog 关闭后回到模块主菜单。
     * 在 Dialog 完全关闭后由 onDismiss 延迟调用，此时窗口焦点已回到宿主，
     * 重绘是安全的（不会像 interceptBack 在焦点切换瞬间执行那样导致灰屏）。
     */
    public static void returnToMenuFromDialog() {
        try {
            android.view.ViewGroup group = sPageGroup;
            if (group == null) {
                return;
            }
            /*
             * 保护：容器已脱离视图树时不再重绘（宿主已重建页面），
             * 避免往失效容器里渲染导致的残留视图。
             */
            android.view.ViewParent vp = group.getParent();
            if (!(vp instanceof android.view.ViewGroup)) {
                com.tencent.qqlitepro.util.Log.i(
                        "反馈页关闭: 缓存容器已脱离视图树，跳过重绘，交由宿主重建");
                return;
            }
            final android.view.ViewGroup g = group;
            final android.content.Context c = group.getContext();
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(
                    new Runnable() {
                        @Override
                        public void run() {
                            try {
                                sCurrentPage = 0;
                                g.removeAllViews();
                                renderMenu(c, g);
                                com.tencent.qqlitepro.util.Log.i(
                                        "反馈页关闭: 已返回模块主菜单");
                            } catch (Throwable t) {
                                com.tencent.qqlitepro.util.Log.w(
                                        "反馈页关闭: 返回主菜单失败 " + t);
                            }
                        }
                    }, 120L);
        } catch (Throwable ignored) {
        }
    }

    private static boolean interceptBack() {
        if (sPageGroup != null && sCurrentPage != 0) {
            if (sCurrentPage == 21) {
                try {
                    openPage(sPageGroup, 11);
                    return true;
                } catch (java.lang.Throwable th) {
                    com.tencent.qqlitepro.util.Log.w("返回公告页失败: " + th);
                    return false;
                }
            }
            try {
                android.view.ViewGroup viewGroup = sPageGroup;
                android.content.Context context = viewGroup.getContext();
                sCurrentPage = 0;
                viewGroup.removeAllViews();
                renderMenu(context, viewGroup);
                return true;
            } catch (java.lang.Throwable th2) {
                com.tencent.qqlitepro.util.Log.w("返回主菜单失败: " + th2);
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void registerBackInvoke(android.app.Activity activity) {
        java.lang.Object objInvoke;
        try {
            if (android.os.Build.VERSION.SDK_INT >= 33 && (objInvoke = android.app.Activity.class.getMethod("getOnBackInvokedDispatcher", new java.lang.Class[0]).invoke(activity, new java.lang.Object[0])) != null) {
                java.lang.Class<?> cls = java.lang.Class.forName("android.window.OnBackInvokedCallback");
                objInvoke.getClass().getMethod("registerOnBackInvokedCallback", java.lang.Integer.TYPE, cls).invoke(objInvoke, 1, java.lang.reflect.Proxy.newProxyInstance(cls.getClassLoader(), new java.lang.Class[]{cls}, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda179(activity)));
                com.tencent.qqlitepro.util.Log.i("已注册 OnBackInvokedCallback 拦截右滑返回");
            }
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("注册右滑拦截失败: " + th);
        }
    }

    static /* synthetic */ java.lang.Object lambda$registerBackInvoke$22(android.app.Activity activity, java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr) throws java.lang.Throwable {
        if (method.getName().equals("onBackInvoked")) {
            if (interceptBack()) {
                return null;
            }
            try {
                activity.onBackPressed();
                return null;
            } catch (java.lang.Throwable unused) {
                return null;
            }
        }
        return proxyDefault(method);
    }

    private static java.lang.Object proxyDefault(java.lang.reflect.Method method) {
        java.lang.Class<?> returnType = method.getReturnType();
        if (returnType == java.lang.Boolean.TYPE) {
            return java.lang.Boolean.FALSE;
        }
        if (returnType == java.lang.Integer.TYPE) {
            return 0;
        }
        if (returnType == java.lang.Long.TYPE) {
            return 0L;
        }
        if (returnType == java.lang.Float.TYPE) {
            return java.lang.Float.valueOf(0.0f);
        }
        if (returnType == java.lang.Double.TYPE) {
            return java.lang.Double.valueOf(0.0d);
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void restartHost(android.content.Context context) {
        try {
            android.content.Intent launchIntentForPackage = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            if (launchIntentForPackage != null) {
                launchIntentForPackage.addFlags(268435456);
                context.startActivity(launchIntentForPackage);
            }
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("重启 QQMax 失败: " + th);
        }
        try {
            android.os.Process.killProcess(android.os.Process.myPid());
        } catch (java.lang.Throwable unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void clearCacheAndRestart(android.content.Context context) {
        try {
            com.tencent.qqlitepro.cache.MsgCache.get().clear();
            com.tencent.qqlitepro.cache.RawMsgStore.clear();
            com.tencent.qqlitepro.hook.UiPatcher.clearEditCache();
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("清除缓存失败: " + th);
        }
        try {
            deleteDir(com.tencent.qqlitepro.util.Storage.dir(context, ""));
        } catch (java.lang.Throwable th2) {
            com.tencent.qqlitepro.util.Log.w("清除 QQMax增强目录失败: " + th2);
        }
        try {
            java.io.File file = new java.io.File(context.getCacheDir(), "ai_summary_history.txt");
            if (file.exists()) {
                file.delete();
            }
        } catch (java.lang.Throwable unused) {
        }
        com.tencent.qqlitepro.util.Log.i("已清除防撤回缓存，重启 QQMax");
        toast(context, "缓存已清除，即将重启 QQMax");
        try {
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda14(context), 300L);
        } catch (java.lang.Throwable unused2) {
            restartHost(context);
        }
    }

    private static void deleteDir(java.io.File file) {
        if (file == null) {
            return;
        }
        java.io.File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles != null) {
            for (java.io.File file2 : fileArrListFiles) {
                if (file2.isDirectory()) {
                    deleteDir(file2);
                } else {
                    try {
                        file2.delete();
                    } catch (java.lang.Throwable unused) {
                    }
                }
            }
        }
        try {
            file.delete();
        } catch (java.lang.Throwable unused2) {
        }
    }

    private static void buildFang(android.content.Context context, android.view.ViewGroup viewGroup) {
        viewGroup.addView(backRow(context));
        viewGroup.addView(section(context, "防撤回"));
        viewGroup.addView(switchRow(context, "防撤回总开关", "关闭后不拦截消息撤回", com.tencent.qqlitepro.util.Config.enabled(context), new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda80(context)));
        addDivider(viewGroup);
        addDivider(viewGroup);
        viewGroup.addView(section(context, "防撤回模式"));
        int iMode = com.tencent.qqlitepro.util.Config.mode(context);
        viewGroup.addView(modeRow(context, "强制阻止撤回", "推荐 · 红边 + “已撤回”角标", iMode == 1, true));
        viewGroup.addView(modeRow(context, "注入还原", "原文注入“对方撤回”灰条", iMode == 2, false));
        android.widget.TextView textViewText = text(context, "在 QQMax 设置内切换，即时生效", HINT, 12.0f, 8388611);
        textViewText.setPadding(dp(context, 20.0f), dp(context, 10.0f), dp(context, 20.0f), dp(context, 6.0f));
        viewGroup.addView(textViewText, rootLp());
        addDivider(viewGroup);
        viewGroup.addView(section(context, "群公告"));
        viewGroup.addView(switchRow(context, "去除群公告加载数量限制",
                "全量拉取群公告",
                com.tencent.qqlitepro.util.Config.bulletinAllEnabled(context),
                new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda81(context)));
        addDivider(viewGroup);
        viewGroup.addView(section(context, "翻译接口"));
        viewGroup.addView(switchRow(context, "翻译接口替换", "使用自定义翻译网关", com.tencent.qqlitepro.util.Config.translateEnabled(context), new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda82(context)));
        addDivider(viewGroup);
        viewGroup.addView(section(context, "模块与群聊"));
        // 官方群加入提示开关（加入群后可关闭启动时的 toast）
        viewGroup.addView(switchRow(context, "官方群加入提示", "关闭后启动时不再提示「已加入官方群聊」",
                com.tencent.qqlitepro.util.Config.groupToastEnabled(context),
                new com.tencent.qqlitepro.hook.SettingsInjector.ToggleHandler(
                        com.tencent.qqlitepro.hook.SettingsInjector.ToggleHandler.KEY_GROUP_TOAST, context)));
        /* 官方群门禁已移除：不再显示状态行与「立即检测」按钮 */
        viewGroup.addView(section(context, "自定义后缀"));
        android.widget.CompoundButton[] compoundButtonArr = new android.widget.CompoundButton[1];
        viewGroup.addView(switchRowState(context, "自定义后缀", "开启后，在指定会话发送的文本消息末尾自动追加后缀（仅支持一个后缀）", com.tencent.qqlitepro.util.Config.catgirlEnabled(context), compoundButtonArr));
        makeGroupGap(viewGroup);
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(SURFACE_CONTAINER);
        gradientDrawable.setCornerRadius(dpLite(14.0f));
        linearLayout.setBackground(gradientDrawable);
        linearLayout.setPadding(dp(context, 12.0f), dp(context, 14.0f), dp(context, 12.0f), dp(context, 14.0f));
        linearLayout.setLayoutParams(rootLp());
        linearLayout.addView(text(context, "后缀内容（仅一个，留空则默认“喵~”）", TITLE, 15.0f, 8388611), rootLp());
        final android.widget.EditText editTextEdit = edit(context,
                com.tencent.qqlitepro.util.Config.catgirlSuffixRaw(context), "后缀内容，默认“喵~”", 1);
        editTextEdit.setSingleLine(true);
        linearLayout.addView(editTextEdit, inputLp());

        /* ===== 白名单（单个后缀，可选生效会话） ===== */
        final android.widget.TextView tvPeerLabel = text(context,
                suffixPeerLabelText(context), TITLE, 12.0f, 8388611);
        android.widget.LinearLayout.LayoutParams lblLp =
                new android.widget.LinearLayout.LayoutParams(-1, -2);
        lblLp.topMargin = dp(context, 10.0f);
        linearLayout.addView(tvPeerLabel, lblLp);

        android.widget.TextView btnPeer = text(context, "选择生效会话（白名单，空=全部会话）", TITLE, 13.0f, 17);
        btnPeer.setPadding(dp(context, 12.0f), dp(context, 10.0f), dp(context, 12.0f), dp(context, 10.0f));
        btnPeer.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                restoreReplySelection(com.tencent.qqlitepro.util.Config.catgirlPeers(context));
                showSessionPicker(context, new Runnable() {
                    @Override
                    public void run() {
                        String picked = collectSelectedPeers();
                        com.tencent.qqlitepro.util.Config.setCatgirlPeers(context, picked);
                        tvPeerLabel.setText(suffixPeerLabelText(context));
                        toast(context, picked.isEmpty()
                                ? "已清空白名单：全部会话生效"
                                : "白名单已保存");
                    }
                });
            }
        });
        android.widget.LinearLayout.LayoutParams btnLp =
                new android.widget.LinearLayout.LayoutParams(-1, -2);
        btnLp.topMargin = dp(context, 6.0f);
        linearLayout.addView(btnPeer, btnLp);

        viewGroup.addView(linearLayout);
        makeGroupGap(viewGroup);
        android.view.View viewSaveButton = saveButton(context, "保存后缀", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda83(editTextEdit, context));
        viewGroup.addView(viewSaveButton);
        android.widget.CompoundButton compoundButton = compoundButtonArr[0];
        boolean z = compoundButton != null && compoundButton.isChecked();
        linearLayout.setVisibility(z ? 0 : 8);
        viewSaveButton.setVisibility(z ? 0 : 8);
        android.widget.CompoundButton compoundButton2 = compoundButtonArr[0];
        if (compoundButton2 != null) {
            compoundButton2.setOnCheckedChangeListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda84(linearLayout, viewSaveButton, context));
        }
        addDivider(viewGroup);
        viewGroup.addView(section(context, "媒体选择器"));
        viewGroup.addView(switchRow(context, "切换媒体选择器", "用系统选择器挑选处理应用", com.tencent.qqlitepro.util.Config.systemMediaPickerEnabled(context), new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda85(context)));
        addDivider(viewGroup);
        viewGroup.addView(section(context, "会话选择器"));
        boolean zNativePickerEnabled = com.tencent.qqlitepro.util.Config.nativePickerEnabled(context);
        viewGroup.addView(pickerModeRow(context, "QQ 原生选择器", "推荐 · 与转发聊天记录同款界面", zNativePickerEnabled, true));
        viewGroup.addView(pickerModeRow(context, "模块自建弹层", "兼容回退，列表异常时可切换", !zNativePickerEnabled, false));
        addDivider(viewGroup);
        viewGroup.addView(section(context, "QQ邮箱"));
        /* 开关：控制主界面置顶的 QQ 邮箱卡片（含轮询） */
        viewGroup.addView(switchRow(context, "QQ邮箱卡片",
                "主界面置顶显示邮箱卡片",
                com.tencent.qqlitepro.util.Config.mailEnabled(context),
                new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda86(context)));
    }

    /** 白名单提示文案 */
    private static java.lang.String suffixPeerLabelText(android.content.Context context) {
        java.lang.String peers = com.tencent.qqlitepro.util.Config.catgirlPeers(context);
        if (peers == null || peers.trim().isEmpty()) {
            return "生效范围：全部会话（未设置白名单）";
        }
        int n = 0;
        for (String one : peers.split("\u001F")) {
            if (one != null && !one.trim().isEmpty()) n++;
        }
        return "生效范围：" + n + " 个会话（白名单内才加后缀）";
    }

    /** 把当前选中的会话拼成白名单串（uid|chatType|昵称，用 \u001F 分隔） */
    private static java.lang.String collectSelectedPeers() {
        StringBuilder sb = new StringBuilder();
        for (java.lang.String key : sSelectedKeys) {
            java.lang.String raw = sSessionCache.get(key);
            if (raw == null || raw.trim().isEmpty()) continue;
            String[] parts = raw.split("\\|", 3);
            if (parts.length < 2) continue;
            if (sb.length() > 0) sb.append('\u001F');
            sb.append(parts[0].trim()).append('|').append(parts[1].trim());
            if (parts.length > 2) sb.append('|').append(parts[2].trim());
        }
        return sb.toString();
    }

    static /* synthetic */ void lambda$buildFang$27(android.widget.EditText editText, android.content.Context context) {
        java.lang.String str;
        java.lang.String strTrim = editText.getText().toString().trim();
        com.tencent.qqlitepro.util.Config.setCatgirlSuffix(context, strTrim);
        if (strTrim.isEmpty()) {
            str = "已恢复默认后缀“喵~”";
        } else {
            str = "后缀已保存：" + strTrim;
        }
        toast(context, str);
    }

    static /* synthetic */ void lambda$buildFang$28(android.widget.LinearLayout linearLayout, android.view.View view, android.content.Context context, android.widget.CompoundButton compoundButton, boolean z) {
        linearLayout.setVisibility(z ? 0 : 8);
        view.setVisibility(z ? 0 : 8);
        com.tencent.qqlitepro.util.Config.setCatgirlEnabled(context, z);
    }

    static /* synthetic */ void lambda$buildFang$30(android.content.Context context, boolean z) {
        com.tencent.qqlitepro.util.Config.setMailEnabled(context, z);
        com.tencent.qqlitepro.hook.ChatCardInjector.setMailEnabled(z);
        toast(context, z ? "已开启 QQ 邮箱" : "已关闭 QQ 邮箱");
    }

    private static android.view.View pickerModeRow(android.content.Context context, java.lang.String str, java.lang.String str2, boolean z, boolean z2) {
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(context, 20.0f), dp(context, 12.0f), dp(context, 20.0f), dp(context, 12.0f));
        linearLayout.setLayoutParams(rootLp());
        linearLayout.setBackground(makeRowBackground(z));
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
        android.widget.TextView textViewText = text(context, str, z ? ACCENT : TITLE, 15.0f, 8388611);
        android.widget.TextView textViewText2 = text(context, str2, -6643546, 11.0f, 8388611);
        linearLayout2.addView(textViewText, rootLp());
        linearLayout2.addView(textViewText2, rootLp());
        linearLayout.addView(linearLayout2);
        linearLayout.addView(text(context, z ? "✓" : "", z ? ACCENT : 0, 18.0f, 17));
        linearLayout.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda178(z2));
        return linearLayout;
    }

    static /* synthetic */ void lambda$pickerModeRow$31(boolean z, android.view.View view) {
        android.view.ViewGroup viewGroup = view.getParent() instanceof android.view.ViewGroup ? (android.view.ViewGroup) view.getParent() : null;
        if (viewGroup == null) {
            return;
        }
        android.content.Context context = viewGroup.getContext();
        if (com.tencent.qqlitepro.util.Config.nativePickerEnabled(context) != z) {
            com.tencent.qqlitepro.util.Config.setNativePickerEnabled(context, z);
            toast(context, z ? "已切换为 QQ 原生选择器" : "已切换为模块自建弹层");
        }
        viewGroup.removeAllViews();
        buildFang(context, viewGroup);
    }

    /**
     * 「请求方法」选择行（GET / POST 二选一）。
     *
     * 之所以不复用 pickerModeRow：那个方法的点击回调里写死了
     * nativePicker 的业务逻辑（切换后重建 buildFang），不能通用。
     *
     * @param isPost   当前是否选中 POST
     * @param onSelect 回调：true=POST，false=GET
     */
    private static android.view.View methodRow(android.content.Context context,
                                               boolean isPost,
                                               final MethodConsumer onSelect) {
        android.widget.LinearLayout row = new android.widget.LinearLayout(context);
        row.setOrientation(0);
        row.setGravity(16);
        row.setPadding(dp(context, 20.0f), dp(context, 10.0f), dp(context, 20.0f), dp(context, 10.0f));
        row.setLayoutParams(rootLp());

        android.widget.TextView title = text(context, "请求方法", TITLE, 15.0f, 8388611);
        title.setLayoutParams(new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
        row.addView(title);

        /* 两个胶囊：POST / GET */
        row.addView(methodChip(context, "POST", isPost, !isPost, onSelect));
        android.view.View gapV = new android.view.View(context);
        gapV.setLayoutParams(new android.widget.LinearLayout.LayoutParams(dp(context, 6.0f), 1));
        row.addView(gapV);
        row.addView(methodChip(context, "GET", isPost, !isPost, onSelect));
        return row;
    }

    private static android.view.View methodChip(final android.content.Context context,
                                                final java.lang.String label,
                                                boolean selected,
                                                final boolean isPostRow,
                                                final MethodConsumer onSelect) {
        android.widget.TextView tv = new android.widget.TextView(context);
        tv.setText(label);
        tv.setTextSize(12.0f);
        tv.setGravity(17);
        tv.setSingleLine(true);
        tv.setMinHeight(dp(context, 30));
        tv.setPadding(dp(context, 12.0f), dp(context, 4.0f), dp(context, 12.0f), dp(context, 4.0f));
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(selected ? BTN_FILL : SURFACE_CONTAINER);
        bg.setCornerRadius(dp(context, 8.0f));
        if (!selected) {
            bg.setStroke(dp(context, 1.0f), -13743516);
        }
        tv.setBackground(bg);
        tv.setTextColor(selected ? -1 : SUB);
        tv.setClickable(true);
        final boolean wantPost = "POST".equals(label);
        if (selected == wantPost) {
            /* 已是当前值，点了也不做事 */
        }
        tv.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                try {
                    onSelect.accept(wantPost);
                    toast(context, wantPost ? "已设为 POST" : "已设为 GET");
                } catch (Throwable t) {
                    com.tencent.qqlitepro.util.Log.w("切换请求方法失败: " + t);
                }
            }
        });
        return tv;
    }

    /** 请求方法选择回调 */
    interface MethodConsumer {
        void accept(boolean isPost);
    }

    private static android.view.View statusRow(android.content.Context context, java.lang.String str, boolean z) {
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(context, 20.0f), dp(context, 10.0f), dp(context, 20.0f), dp(context, 10.0f));
        linearLayout.setLayoutParams(rootLp());
        android.widget.TextView textViewText = text(context, str, TITLE, 14.0f, 8388611);
        textViewText.setLayoutParams(new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.addView(textViewText);
        java.lang.StringBuilder sb = z ? new java.lang.StringBuilder("已") : new java.lang.StringBuilder("未");
        sb.append(str.replace("状态", ""));
        linearLayout.addView(text(context, sb.toString(), z ? -11751600 : -1739917, 14.0f, 8388613));
        return linearLayout;
    }

    private static void makeGroupGap(android.view.ViewGroup viewGroup) {
        android.view.View view = new android.view.View(viewGroup.getContext());
        view.setLayoutParams(new android.view.ViewGroup.LayoutParams(1, dp(viewGroup.getContext(), 10.0f)));
        viewGroup.addView(view);
    }

    private static android.view.View gap(android.content.Context context, float f) {
        android.view.View view = new android.view.View(context);
        view.setLayoutParams(new android.widget.LinearLayout.LayoutParams(-1, dp(context, f)));
        return view;
    }

    private static void marginBottom(android.view.View view, float f) {
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp;
        android.view.ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        if (layoutParams instanceof android.widget.LinearLayout.LayoutParams) {
            layoutParamsRootLp = new android.widget.LinearLayout.LayoutParams(layoutParams);
        } else {
            layoutParamsRootLp = rootLp();
        }
        layoutParamsRootLp.bottomMargin = dp(view.getContext(), f);
        view.setLayoutParams(layoutParamsRootLp);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void setModeAndRefresh(android.view.ViewGroup viewGroup, int i) {
        if (viewGroup == null) {
            return;
        }
        android.content.Context context = viewGroup.getContext();
        com.tencent.qqlitepro.util.Config.setMode(context, i);
        viewGroup.removeAllViews();
        buildFang(context, viewGroup);
    }

    private static void buildAutoTask(android.content.Context context, android.view.ViewGroup viewGroup) {
        java.lang.String strAutoContent;
        viewGroup.addView(backRow(context));
        viewGroup.addView(section(context, "定时消息功能"));
        viewGroup.addView(switchRow(context, "定时消息总开关", "关闭后不按时发送", com.tencent.qqlitepro.util.Config.autoTaskEnabled(context), new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda157(context)));
        makeGroupGap(viewGroup);
        viewGroup.addView(section(context, "定时消息列表（每条可独立设置时间/内容/目标会话）"));
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        viewGroup.addView(linearLayout);
        java.lang.String strAutoTaskRules = com.tencent.qqlitepro.util.Config.autoTaskRules(context);
        if ((strAutoTaskRules == null || strAutoTaskRules.trim().isEmpty()) && (strAutoContent = com.tencent.qqlitepro.util.Config.autoContent(context)) != null && !strAutoContent.trim().isEmpty()) {
            strAutoTaskRules = com.tencent.qqlitepro.auto.AutoTaskScheduler.encodeRule(com.tencent.qqlitepro.util.Config.autoTime(context), strAutoContent, com.tencent.qqlitepro.util.Config.autoPeers(context));
            com.tencent.qqlitepro.util.Config.setAutoTaskRules(context, strAutoTaskRules);
            com.tencent.qqlitepro.util.Log.i("旧版单条定时消息已迁移到多规则集");
        }
        loadAutoTaskRules(context, viewGroup, linearLayout, strAutoTaskRules);
        addDivider(viewGroup);
        viewGroup.addView(saveButton(context, "添加定时消息", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda158(context, viewGroup, linearLayout)));
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "保存定时消息", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda159(linearLayout, context, viewGroup)));
        makeGroupGap(viewGroup);
        addResetButton(context, viewGroup, "恢复默认", 2, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda160(context));
        hideKeyboardOnClick(context);
    }

    static /* synthetic */ void lambda$buildAutoTask$34(android.widget.LinearLayout linearLayout, android.content.Context context, android.view.ViewGroup viewGroup) {
        try {
            com.tencent.qqlitepro.util.Config.setAutoTaskRules(context, collectAutoTaskRules(linearLayout));
            com.tencent.qqlitepro.util.Log.i("已保存定时消息规则集");
            toast(context, "已保存定时消息");
            refreshPage(viewGroup, 2);
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("保存定时消息失败: " + th);
        }
    }

    private static void loadAutoTaskRules(android.content.Context context, android.view.ViewGroup viewGroup, android.widget.LinearLayout linearLayout, java.lang.String str) {
        if (str != null && !str.trim().isEmpty()) {
            boolean z = false;
            for (java.lang.String str2 : str.split("\n")) {
                if (str2 != null && !str2.trim().isEmpty()) {
                    java.lang.String[] strArrSplit = str2.split("\u0001", 4);
                    if (strArrSplit.length >= 2) {
                        z = true;
                        addAutoTaskRuleRow(context, viewGroup, linearLayout, com.tencent.qqlitepro.auto.AutoTaskScheduler.normalizeTime(strArrSplit[0]), com.tencent.qqlitepro.util.Config.unescapeField(strArrSplit[1]), strArrSplit.length >= 3 ? com.tencent.qqlitepro.util.Config.unescapeField(strArrSplit[2]) : "", strArrSplit.length >= 4 && "1".equals(strArrSplit[3].trim()));
                    }
                }
            }
            if (z) {
                return;
            }
        }
        addAutoTaskRuleRow(context, viewGroup, linearLayout, "", "", "", false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void addAutoTaskRuleRow(android.content.Context context, android.view.ViewGroup viewGroup, android.widget.LinearLayout linearLayout, java.lang.String str, java.lang.String str2, java.lang.String str3, boolean z) {
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(1);
        linearLayout2.setPadding(dp(context, 12.0f), dp(context, 10.0f), dp(context, 12.0f), dp(context, 10.0f));
        linearLayout2.setLayoutParams(rootLp());
        android.widget.LinearLayout linearLayout3 = new android.widget.LinearLayout(context);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(16);
        android.widget.TextView textViewText = text(context, "定时消息", TITLE, 14.0f, 0);
        textViewText.setPadding(0, 0, dp(context, 4.0f), 0);
        linearLayout2.setTag(TAG_ROW_TITLE, textViewText);
        android.widget.TextView textViewText2 = text(context, "✕ 删除", -1739917, 13.0f, 17);
        textViewText2.setPadding(dp(context, 8.0f), dp(context, 2.0f), dp(context, 4.0f), dp(context, 2.0f));
        textViewText2.setClickable(true);
        textViewText2.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda37(linearLayout, linearLayout2));
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.weight = 1.0f;
        linearLayout3.addView(textViewText, layoutParamsRootLp);
        linearLayout3.addView(textViewText2);
        linearLayout2.addView(linearLayout3);
        android.widget.EditText editTextEdit = edit(context, str, "发送时间 HH:mm，如 08:00", 1);
        editTextEdit.setSingleLine(true);
        editTextEdit.setTag(TAG_AUTO_TIME);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp2 = rootLp();
        layoutParamsRootLp2.topMargin = dp(context, 6.0f);
        linearLayout2.addView(editInCard(context, editTextEdit), layoutParamsRootLp2);
        android.widget.EditText editTextEdit2 = edit(context, str2, "要自动发送的文本", 4);
        editTextEdit2.setTag(TAG_AUTO_CONTENT);
        setupAtTokenInput(editTextEdit2);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp3 = rootLp();
        layoutParamsRootLp3.topMargin = dp(context, 6.0f);
        layoutParamsRootLp3.bottomMargin = dp(context, 2.0f);
        linearLayout2.addView(editInCard(context, editTextEdit2), layoutParamsRootLp3);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp4 = rootLp();
        layoutParamsRootLp4.topMargin = dp(context, 4.0f);
        linearLayout2.addView(atAllInsertButton(context, editTextEdit2), layoutParamsRootLp4);
        android.widget.CompoundButton[] compoundButtonArr = new android.widget.CompoundButton[1];
        android.view.View view = (android.widget.LinearLayout) replyAtSwitchRow(context, z, compoundButtonArr);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp5 = rootLp();
        layoutParamsRootLp5.topMargin = dp(context, 6.0f);
        linearLayout2.addView(view, layoutParamsRootLp5);
        linearLayout2.setTag(TAG_REPLY_AT_SW, compoundButtonArr[0]);
        java.lang.String str4 = str3 == null ? "" : str3;
        android.widget.TextView textViewText3 = text(context, peersSummary(str4), -6643546, 12.0f, 8388611);
        textViewText3.setPadding(0, dp(context, 4.0f), 0, dp(context, 2.0f));
        linearLayout2.setTag(TAG_AUTO_PEER_LABEL, textViewText3);
        linearLayout2.setTag(TAG_AUTO_PEERS, str4);
        linearLayout2.addView(textViewText3, rootLp());
        android.view.View viewSaveButton = saveButton(context, "选择目标会话", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda38(context, linearLayout, linearLayout2, viewGroup));
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp6 = rootLp();
        layoutParamsRootLp6.topMargin = dp(context, 4.0f);
        layoutParamsRootLp6.bottomMargin = dp(context, 4.0f);
        linearLayout2.addView(viewSaveButton, layoutParamsRootLp6);
        linearLayout.addView(linearLayout2);
        renumberAutoTaskRows(linearLayout);
    }

    static /* synthetic */ void lambda$addAutoTaskRuleRow$36(android.widget.LinearLayout linearLayout, android.widget.LinearLayout linearLayout2, android.view.View view) {
        linearLayout.removeView(linearLayout2);
        renumberAutoTaskRows(linearLayout);
    }

    static /* synthetic */ void lambda$addAutoTaskRuleRow$38(android.content.Context context, android.widget.LinearLayout linearLayout, android.widget.LinearLayout linearLayout2, android.view.ViewGroup viewGroup) {
        com.tencent.qqlitepro.util.Config.setAutoTaskRules(context, collectAutoTaskRules(linearLayout));
        java.lang.Object tag = linearLayout2.getTag(TAG_AUTO_PEERS);
        restoreReplySelection(tag == null ? "" : java.lang.String.valueOf(tag));
        showSessionPicker(context, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda39(linearLayout2, context, linearLayout, viewGroup));
    }

    static /* synthetic */ void lambda$addAutoTaskRuleRow$37(android.widget.LinearLayout linearLayout, android.content.Context context, android.widget.LinearLayout linearLayout2, android.view.ViewGroup viewGroup) {
        java.lang.String strBuildPeersString = buildPeersString();
        linearLayout.setTag(TAG_AUTO_PEERS, strBuildPeersString);
        java.lang.Object tag = linearLayout.getTag(TAG_AUTO_PEER_LABEL);
        if (tag instanceof android.widget.TextView) {
            ((android.widget.TextView) tag).setText(peersSummary(strBuildPeersString));
        }
        com.tencent.qqlitepro.util.Config.setAutoTaskRules(context, collectAutoTaskRules(linearLayout2));
        refreshPage(viewGroup, 2);
    }

    private static void renumberAutoTaskRows(android.widget.LinearLayout linearLayout) {
        int i = 1;
        for (int i2 = 0; i2 < linearLayout.getChildCount(); i2++) {
            android.view.View childAt = linearLayout.getChildAt(i2);
            if (childAt instanceof android.widget.LinearLayout) {
                java.lang.Object tag = childAt.getTag(TAG_ROW_TITLE);
                if (tag instanceof android.widget.TextView) {
                    ((android.widget.TextView) tag).setText("定时消息" + i);
                    i++;
                }
            }
        }
    }

    private static java.lang.String collectAutoTaskRules(android.widget.LinearLayout linearLayout) {
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        for (int i = 0; i < linearLayout.getChildCount(); i++) {
            android.view.View childAt = linearLayout.getChildAt(i);
            if (childAt instanceof android.widget.LinearLayout) {
                android.widget.LinearLayout linearLayout2 = (android.widget.LinearLayout) childAt;
                android.widget.EditText editText = null;
                android.widget.EditText editText2 = null;
                for (int i2 = 0; i2 < linearLayout2.getChildCount(); i2++) {
                    android.view.View childAt2 = linearLayout2.getChildAt(i2);
                    if (childAt2 instanceof android.widget.EditText) {
                        java.lang.Object tag = childAt2.getTag();
                        if (TAG_AUTO_TIME.equals(tag)) {
                            editText = (android.widget.EditText) childAt2;
                        } else if (TAG_AUTO_CONTENT.equals(tag)) {
                            editText2 = (android.widget.EditText) childAt2;
                        }
                    }
                }
                if (editText != null && editText2 != null) {
                    java.lang.String strTrim = editText2.getText() == null ? "" : editText2.getText().toString().trim();
                    java.lang.Object tag2 = linearLayout2.getTag(TAG_AUTO_PEERS);
                    java.lang.String strValueOf = tag2 == null ? "" : java.lang.String.valueOf(tag2);
                    if (!strTrim.isEmpty() || !strValueOf.trim().isEmpty()) {
                        java.lang.String strNormalizeTime = com.tencent.qqlitepro.auto.AutoTaskScheduler.normalizeTime(editText.getText() != null ? editText.getText().toString() : "");
                        android.widget.CompoundButton compoundButton = (android.widget.CompoundButton) linearLayout2.getTag(TAG_REPLY_AT_SW);
                        java.lang.String strEncodeRule = com.tencent.qqlitepro.auto.AutoTaskScheduler.encodeRule(strNormalizeTime, strTrim, strValueOf, compoundButton != null && compoundButton.isChecked());
                        if (sb.length() > 0) {
                            sb.append('\n');
                        }
                        sb.append(strEncodeRule);
                    }
                }
            }
        }
        return sb.toString();
    }

    private static java.lang.String peersSummary(java.lang.String str) {
        if (str == null || str.isEmpty()) {
            return "已选 0 个会话";
        }
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        int i = 0;
        for (java.lang.String str2 : str.split("\n")) {
            java.lang.String[] strArrSplit = str2.split("\\|", 3);
            if (strArrSplit.length >= 2 && !strArrSplit[1].trim().isEmpty()) {
                i++;
                if (sb.length() > 0) {
                    sb.append((char) 12289);
                }
                sb.append("1".equals(strArrSplit[0].trim()) ? "好友" : "群聊");
                sb.append((char) 183);
                sb.append((strArrSplit.length <= 2 || strArrSplit[2].isEmpty()) ? strArrSplit[1] : strArrSplit[2]);
            }
        }
        java.lang.StringBuilder sb2 = new java.lang.StringBuilder("已选 ");
        sb2.append(i);
        sb2.append(" 个会话");
        sb2.append(i > 0 ? "：" + ((java.lang.Object) sb) : "");
        return sb2.toString();
    }

    /* JADX WARN: Code duplicated, block: B:22:0x00a0  */
    /* JADX WARN: Code duplicated, block: B:25:0x00b7  */
    /* JADX WARN: Code duplicated, block: B:26:0x00b9  */
    private static void buildKeywordReply(android.content.Context context, android.view.ViewGroup viewGroup) {
        java.lang.String strTrim;
        viewGroup.addView(backRow(context));
        viewGroup.addView(section(context, "关键词回复功能"));
        android.widget.CompoundButton[] compoundButtonArr = new android.widget.CompoundButton[1];
        viewGroup.addView(switchRowState(context, "关键词回复总开关", "开启后在白名单会话内触发回复", com.tencent.qqlitepro.util.Config.keywordReplyEnabled(context), compoundButtonArr));
        makeGroupGap(viewGroup);
        viewGroup.addView(section(context, "关键词规则（每个关键词单独配一个回复）"));
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        viewGroup.addView(linearLayout);
        java.lang.String strKeywordRules = com.tencent.qqlitepro.util.Config.keywordRules(context);
        java.lang.String strKeywordReplyKeywords = com.tencent.qqlitepro.util.Config.keywordReplyKeywords(context);
        java.lang.String strKeywordReplyContent = com.tencent.qqlitepro.util.Config.keywordReplyContent(context);
        if (strKeywordReplyKeywords != null && !strKeywordReplyKeywords.trim().isEmpty()) {
            java.lang.StringBuilder sb = new java.lang.StringBuilder(strKeywordRules == null ? "" : strKeywordRules.trim());
            if (sb.length() > 0) {
                for (java.lang.String str : sb.toString().split("\n")) {
                    java.lang.String[] strArrSplit = str.split("\\|", 2);
                    if (strArrSplit.length <= 0 || !strArrSplit[0].trim().equalsIgnoreCase(strKeywordReplyKeywords.trim())) {
                    }
                }
                if (sb.length() > 0) {
                    sb.append('\n');
                }
                sb.append(com.tencent.qqlitepro.util.Config.escapeField(strKeywordReplyKeywords.trim()));
                sb.append('|');
                if (strKeywordReplyContent == null) {
                    strTrim = "";
                } else {
                    strTrim = strKeywordReplyContent.trim();
                }
                sb.append(com.tencent.qqlitepro.util.Config.escapeField(strTrim));
                strKeywordRules = sb.toString();
                com.tencent.qqlitepro.util.Config.setKeywordRules(context, com.tencent.qqlitepro.util.Config.keywordReplyEnabled(context), strKeywordRules, com.tencent.qqlitepro.util.Config.keywordReplyPeers(context));
                com.tencent.qqlitepro.util.Config.setKeywordReply(context, com.tencent.qqlitepro.util.Config.keywordReplyEnabled(context), "", "", com.tencent.qqlitepro.util.Config.keywordReplyPeers(context));
            } else {
                if (sb.length() > 0) {
                    sb.append('\n');
                }
                sb.append(com.tencent.qqlitepro.util.Config.escapeField(strKeywordReplyKeywords.trim()));
                sb.append('|');
                if (strKeywordReplyContent == null) {
                    strTrim = "";
                } else {
                    strTrim = strKeywordReplyContent.trim();
                }
                sb.append(com.tencent.qqlitepro.util.Config.escapeField(strTrim));
                strKeywordRules = sb.toString();
                com.tencent.qqlitepro.util.Config.setKeywordRules(context, com.tencent.qqlitepro.util.Config.keywordReplyEnabled(context), strKeywordRules, com.tencent.qqlitepro.util.Config.keywordReplyPeers(context));
                com.tencent.qqlitepro.util.Config.setKeywordReply(context, com.tencent.qqlitepro.util.Config.keywordReplyEnabled(context), "", "", com.tencent.qqlitepro.util.Config.keywordReplyPeers(context));
            }
        }
        loadKeywordRules(context, linearLayout, strKeywordRules);
        addDivider(viewGroup);
        viewGroup.addView(saveButton(context, "添加关键词", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda123(context, linearLayout)));
        addDivider(viewGroup);
        viewGroup.addView(section(context, "关键词回复白名单(多选)"));
        restoreReplySelection(com.tencent.qqlitepro.util.Config.keywordReplyPeers(context));
        viewGroup.addView(replySessionLabel(context, com.tencent.qqlitepro.util.Config.keywordReplyPeers(context)));
        viewGroup.addView(saveButton(context, "选择白名单会话", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda134(linearLayout, compoundButtonArr, context, viewGroup)));
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "保存关键词回复", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda144(linearLayout, compoundButtonArr, context)));
        makeGroupGap(viewGroup);
        viewGroup.addView(section(context, "AI 回复模型配置"));
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(1);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(SURFACE_CONTAINER);
        gradientDrawable.setCornerRadius(dpLite(14.0f));
        linearLayout2.setBackground(gradientDrawable);
        linearLayout2.setPadding(dp(context, 12.0f), dp(context, 14.0f), dp(context, 12.0f), dp(context, 14.0f));
        linearLayout2.setLayoutParams(rootLp());
        linearLayout2.addView(text(context, "请求地址 (url)", TITLE, 15.0f, 8388611), rootLp());
        android.widget.EditText editTextEdit = edit(context, com.tencent.qqlitepro.util.Config.keywordAiUrl(context), "https://api.openai.com/v1/chat/completions", 2);
        linearLayout2.addView(editTextEdit, inputLp());
        android.widget.TextView textViewText = text(context, "API 密钥 (apikey)", TITLE, 15.0f, 8388611);
        textViewText.setPadding(0, dp(context, 6.0f), 0, 0);
        linearLayout2.addView(textViewText, rootLp());
        android.widget.EditText editTextEdit2 = edit(context, com.tencent.qqlitepro.util.Config.keywordAiApiKey(context), "可留空", 1);
        linearLayout2.addView(editTextEdit2, inputLp());
        android.widget.TextView textViewText2 = text(context, "模型名 (model)", TITLE, 15.0f, 8388611);
        textViewText2.setPadding(0, dp(context, 6.0f), 0, 0);
        linearLayout2.addView(textViewText2, rootLp());
        android.widget.EditText editTextEdit3 = edit(context, com.tencent.qqlitepro.util.Config.keywordAiModel(context), "如 gpt-3.5-turbo（可留空）", 1);
        linearLayout2.addView(editTextEdit3, inputLp());
        android.widget.TextView textViewText3 = text(context, "自定义人格 (system)", TITLE, 15.0f, 8388611);
        textViewText3.setPadding(0, dp(context, 6.0f), 0, 0);
        linearLayout2.addView(textViewText3, rootLp());
        android.widget.EditText editTextEdit4 = edit(context, com.tencent.qqlitepro.util.Config.keywordAiPersona(context), "可留空；未配置时默认以原始关键词消息请求发送响应", 1);
        linearLayout2.addView(editTextEdit4, inputLp());
        /* 请求方法（GET / POST）：部分自建/第三方网关只接受 GET */
        linearLayout2.addView(methodRow(context,
                !"GET".equals(com.tencent.qqlitepro.util.Config.keywordAiMethod(context)),
                new com.tencent.qqlitepro.hook.SettingsInjector.MethodConsumer() {
                    @Override
                    public void accept(boolean isPost) {
                        com.tencent.qqlitepro.util.Config.setKeywordAiMethod(context,
                                isPost ? "POST" : "GET");
                    }
                }), rootLp());
        viewGroup.addView(linearLayout2);
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "保存 AI 人格/模型配置", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda145(context, editTextEdit, editTextEdit2, editTextEdit3, editTextEdit4)));
        makeGroupGap(viewGroup);
        addResetButton(context, viewGroup, "恢复默认", 5, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda146(context));
    }

    static /* synthetic */ void lambda$buildKeywordReply$41(android.widget.LinearLayout linearLayout, android.widget.CompoundButton[] compoundButtonArr, android.content.Context context, android.view.ViewGroup viewGroup) {
        java.lang.String strCollectKeywordRules = collectKeywordRules(linearLayout);
        boolean z = false;
        android.widget.CompoundButton compoundButton = compoundButtonArr[0];
        if (compoundButton != null && compoundButton.isChecked()) {
            z = true;
        }
        showSessionPicker(context, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda165(context, z, strCollectKeywordRules, viewGroup));
    }

    static /* synthetic */ void lambda$buildKeywordReply$40(android.content.Context context, boolean z, java.lang.String str, android.view.ViewGroup viewGroup) {
        com.tencent.qqlitepro.util.Config.setKeywordRules(context, z, str, buildPeersString());
        refreshPage(viewGroup, 5);
    }

    static /* synthetic */ void lambda$buildKeywordReply$42(android.widget.LinearLayout linearLayout, android.widget.CompoundButton[] compoundButtonArr, android.content.Context context) {
        try {
            java.lang.String strCollectKeywordRules = collectKeywordRules(linearLayout);
            boolean z = false;
            android.widget.CompoundButton compoundButton = compoundButtonArr[0];
            if (compoundButton != null && compoundButton.isChecked()) {
                z = true;
            }
            com.tencent.qqlitepro.util.Config.setKeywordRules(context, z, strCollectKeywordRules, buildPeersString());
            com.tencent.qqlitepro.util.Log.i("已保存关键词回复");
            toast(context, "已保存关键词回复");
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("保存关键词回复失败: " + th);
        }
    }

    static /* synthetic */ void lambda$buildKeywordReply$43(android.content.Context context, android.widget.EditText editText, android.widget.EditText editText2, android.widget.EditText editText3, android.widget.EditText editText4) {
        com.tencent.qqlitepro.util.Config.setKeywordAiConfig(context, editText.getText().toString(), editText2.getText().toString(), editText3.getText().toString(), editText4.getText().toString());
        toast(context, "已保存 AI 配置");
    }

    private static void loadKeywordRules(android.content.Context context, android.widget.LinearLayout linearLayout, java.lang.String str) {
        boolean zEquals = false;
        java.lang.String strTrim = "";
        boolean zEquals2 = false;
        boolean zEquals3 = false;
        if (str != null && !str.trim().isEmpty()) {
            boolean z = false;
            for (java.lang.String str2 : str.split("\n")) {
                java.lang.String strTrim2 = str2.trim();
                if (!strTrim2.isEmpty()) {
                    java.lang.String[] strArrSplit = strTrim2.split("\\|");
                    java.lang.String strTrim3 = strArrSplit.length > 0 ? strArrSplit[0].trim() : "";
                    if (strArrSplit.length == 2) {
                        strTrim = strArrSplit[1].trim();
                        zEquals3 = false;
                    } else {
                        if (strArrSplit.length == 3) {
                            java.lang.String strTrim4 = strArrSplit[1].trim();
                            zEquals3 = "1".equals(strArrSplit[2].trim());
                            strTrim = strTrim4;
                        } else if (strArrSplit.length == 4) {
                            java.lang.String strTrim5 = strArrSplit[1].trim();
                            boolean zEquals4 = "1".equals(strArrSplit[2].trim());
                            zEquals2 = "1".equals(strArrSplit[3].trim());
                            strTrim = strTrim5;
                            zEquals3 = zEquals4;
                            zEquals = false;
                        } else {
                            java.lang.StringBuilder sb = new java.lang.StringBuilder(strArrSplit[1]);
                            for (int i = 2; i < strArrSplit.length - 3; i++) {
                                sb.append('|');
                                sb.append(strArrSplit[i]);
                            }
                            java.lang.String strTrim6 = sb.toString().trim();
                            boolean zEquals5 = "1".equals(strArrSplit[strArrSplit.length - 3].trim());
                            boolean zEquals6 = "1".equals(strArrSplit[strArrSplit.length - 2].trim());
                            zEquals = "1".equals(strArrSplit[strArrSplit.length - 1].trim());
                            strTrim = strTrim6;
                            zEquals2 = zEquals6;
                            zEquals3 = zEquals5;
                        }
                        addKeywordRuleRow(context, linearLayout, com.tencent.qqlitepro.util.Config.unescapeField(strTrim3), com.tencent.qqlitepro.util.Config.unescapeField(strTrim), zEquals3, zEquals2, zEquals);
                        z = true;
                    }
                    zEquals2 = false;
                    zEquals = false;
                    addKeywordRuleRow(context, linearLayout, com.tencent.qqlitepro.util.Config.unescapeField(strTrim3), com.tencent.qqlitepro.util.Config.unescapeField(strTrim), zEquals3, zEquals2, zEquals);
                    z = true;
                }
            }
            if (z) {
                return;
            }
        }
        addKeywordRuleRow(context, linearLayout, "", "", false, false, false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void addKeywordRuleRow(android.content.Context context, android.widget.LinearLayout linearLayout, java.lang.String str, java.lang.String str2, boolean z, boolean z2, boolean z3) {
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(1);
        linearLayout2.setPadding(dp(context, 12.0f), dp(context, 10.0f), dp(context, 12.0f), dp(context, 10.0f));
        linearLayout2.setLayoutParams(rootLp());
        android.widget.LinearLayout linearLayout3 = new android.widget.LinearLayout(context);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(16);
        android.widget.TextView textViewText = text(context, "关键词", TITLE, 14.0f, 0);
        textViewText.setPadding(0, 0, dp(context, 4.0f), 0);
        linearLayout2.setTag(TAG_ROW_TITLE, textViewText);
        android.widget.TextView textViewText2 = text(context, "✕ 删除", -1739917, 13.0f, 17);
        textViewText2.setPadding(dp(context, 8.0f), dp(context, 2.0f), dp(context, 4.0f), dp(context, 2.0f));
        textViewText2.setClickable(true);
        textViewText2.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda114(linearLayout, linearLayout2));
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.weight = 1.0f;
        linearLayout3.addView(textViewText, layoutParamsRootLp);
        linearLayout3.addView(textViewText2);
        linearLayout2.addView(linearLayout3);
        android.widget.EditText editTextEdit = edit(context, str, "键入关键词", 1);
        editTextEdit.setSingleLine(true);
        editTextEdit.setTag(TAG_KW_EDIT);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp2 = rootLp();
        layoutParamsRootLp2.topMargin = dp(context, 6.0f);
        linearLayout2.addView(editInCard(context, editTextEdit), layoutParamsRootLp2);
        android.widget.EditText editTextEdit2 = edit(context, str2, "键入回复内容", 2);
        editTextEdit2.setTag(TAG_RP_EDIT);
        setupAtTokenInput(editTextEdit2);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp3 = rootLp();
        layoutParamsRootLp3.topMargin = dp(context, 6.0f);
        layoutParamsRootLp3.bottomMargin = dp(context, 2.0f);
        linearLayout2.addView(editInCard(context, editTextEdit2), layoutParamsRootLp3);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp4 = rootLp();
        layoutParamsRootLp4.topMargin = dp(context, 4.0f);
        linearLayout2.addView(atInsertButton(context, editTextEdit2), layoutParamsRootLp4);
        android.widget.CompoundButton[] compoundButtonArr = new android.widget.CompoundButton[1];
        android.view.View view = (android.widget.LinearLayout) replyAtSwitchRow(context, z3, compoundButtonArr);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp5 = rootLp();
        layoutParamsRootLp5.topMargin = dp(context, 6.0f);
        linearLayout2.addView(view, layoutParamsRootLp5);
        linearLayout2.setTag(TAG_REPLY_AT_SW, compoundButtonArr[0]);
        android.view.View[] viewArr = new android.view.View[1];
        android.widget.CompoundButton[] compoundButtonArr2 = new android.widget.CompoundButton[1];
        android.view.View view2 = (android.widget.LinearLayout) switchRowState(context, "AI回复", "命中该关键词后由AI生成回复", z, compoundButtonArr2, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda115(viewArr));
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp6 = rootLp();
        layoutParamsRootLp6.topMargin = dp(context, 6.0f);
        linearLayout2.addView(view2, layoutParamsRootLp6);
        linearLayout2.setTag(TAG_AI_SW, compoundButtonArr2[0]);
        android.widget.CompoundButton[] compoundButtonArr3 = new android.widget.CompoundButton[1];
        android.widget.LinearLayout linearLayout4 = (android.widget.LinearLayout) switchRowState(context, "群聊@触发", "仅当@本人且包含关键词时回复", z && z2, compoundButtonArr3);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp7 = rootLp();
        layoutParamsRootLp7.topMargin = dp(context, 6.0f);
        linearLayout4.setVisibility(z ? 0 : 8);
        linearLayout2.addView(linearLayout4, layoutParamsRootLp7);
        linearLayout2.setTag(TAG_AT_SW, compoundButtonArr3[0]);
        viewArr[0] = linearLayout4;
        linearLayout.addView(linearLayout2);
        renumberKeywordRows(linearLayout);
    }

    static /* synthetic */ void lambda$addKeywordRuleRow$45(android.widget.LinearLayout linearLayout, android.widget.LinearLayout linearLayout2, android.view.View view) {
        linearLayout.removeView(linearLayout2);
        renumberKeywordRows(linearLayout);
    }

    static /* synthetic */ void lambda$addKeywordRuleRow$46(android.view.View[] viewArr, boolean z) {
        android.view.View view = viewArr[0];
        if (view != null) {
            view.setVisibility(z ? 0 : 8);
        }
    }

    private static void renumberKeywordRows(android.widget.LinearLayout linearLayout) {
        int i = 1;
        for (int i2 = 0; i2 < linearLayout.getChildCount(); i2++) {
            android.view.View childAt = linearLayout.getChildAt(i2);
            if (childAt instanceof android.widget.LinearLayout) {
                java.lang.Object tag = childAt.getTag(TAG_ROW_TITLE);
                if (tag instanceof android.widget.TextView) {
                    ((android.widget.TextView) tag).setText("关键词" + i);
                    i++;
                }
            }
        }
    }

    private static java.lang.String collectKeywordRules(android.widget.LinearLayout linearLayout) {
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        for (int i = 0; i < linearLayout.getChildCount(); i++) {
            android.view.View childAt = linearLayout.getChildAt(i);
            if (childAt instanceof android.widget.LinearLayout) {
                android.widget.LinearLayout linearLayout2 = (android.widget.LinearLayout) childAt;
                android.widget.EditText editText = null;
                android.widget.EditText editText2 = null;
                for (int i2 = 0; i2 < linearLayout2.getChildCount(); i2++) {
                    android.view.View childAt2 = linearLayout2.getChildAt(i2);
                    if (childAt2 instanceof android.widget.EditText) {
                        java.lang.Object tag = childAt2.getTag();
                        if (TAG_KW_EDIT.equals(tag)) {
                            editText = (android.widget.EditText) childAt2;
                        } else if (TAG_RP_EDIT.equals(tag)) {
                            editText2 = (android.widget.EditText) childAt2;
                        }
                    }
                }
                if (editText != null && editText2 != null) {
                    android.widget.CompoundButton compoundButton = (android.widget.CompoundButton) linearLayout2.getTag(TAG_AI_SW);
                    boolean z = compoundButton != null && compoundButton.isChecked();
                    android.widget.CompoundButton compoundButton2 = (android.widget.CompoundButton) linearLayout2.getTag(TAG_AT_SW);
                    boolean z2 = compoundButton2 != null && compoundButton2.isChecked();
                    android.widget.CompoundButton compoundButton3 = (android.widget.CompoundButton) linearLayout2.getTag(TAG_REPLY_AT_SW);
                    boolean z3 = compoundButton3 != null && compoundButton3.isChecked();
                    java.lang.String strEscapeField = com.tencent.qqlitepro.util.Config.escapeField(editText.getText().toString().trim());
                    java.lang.String strEscapeField2 = com.tencent.qqlitepro.util.Config.escapeField(editText2.getText().toString().trim());
                    if (!strEscapeField.isEmpty() && (!strEscapeField2.isEmpty() || z)) {
                        if (sb.length() > 0) {
                            sb.append('\n');
                        }
                        sb.append(strEscapeField);
                        sb.append('|');
                        sb.append(strEscapeField2);
                        sb.append('|');
                        sb.append(z ? "1" : "0");
                        sb.append('|');
                        sb.append(z2 ? "1" : "0");
                        sb.append('|');
                        sb.append(z3 ? "1" : "0");
                    }
                }
            }
        }
        return sb.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void refreshPage(android.view.ViewGroup viewGroup, int i) {
        if (viewGroup == null) {
            return;
        }
        viewGroup.removeAllViews();
        openPage(viewGroup, i);
    }

    private static void buildAutoReply(android.content.Context context, android.view.ViewGroup viewGroup) {
        viewGroup.addView(backRow(context));
        viewGroup.addView(section(context, "自动回复功能"));
        android.widget.CompoundButton[] compoundButtonArr = new android.widget.CompoundButton[1];
        viewGroup.addView(switchRowState(context, "自动回复总开关", "开启后收到白名单私聊消息即回复", com.tencent.qqlitepro.util.Config.autoReplyEnabled(context), compoundButtonArr));
        makeGroupGap(viewGroup);
        viewGroup.addView(section(context, "回复内容"));
        android.widget.EditText editTextEdit = edit(context, com.tencent.qqlitepro.util.Config.autoReplyContent(context), "收到消息时自动发送的回复", 4);
        setupAtTokenInput(editTextEdit);
        editTextEdit.setLayoutParams(inputLp());
        viewGroup.addView(editTextEdit);
        viewGroup.addView(atAllInsertButton(context, editTextEdit), inputLp());
        android.widget.CompoundButton[] compoundButtonArr2 = new android.widget.CompoundButton[1];
        viewGroup.addView(replyAtSwitchRow(context, com.tencent.qqlitepro.util.Config.autoReplyAt(context), compoundButtonArr2));
        addDivider(viewGroup);
        viewGroup.addView(section(context, "自动回复白名单(多选)"));
        restoreReplySelection(com.tencent.qqlitepro.util.Config.autoReplyPeers(context));
        viewGroup.addView(replySessionLabel(context, com.tencent.qqlitepro.util.Config.autoReplyPeers(context)));
        viewGroup.addView(saveButton(context, "选择白名单会话", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda92(editTextEdit, compoundButtonArr, compoundButtonArr2, context, viewGroup)));
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "保存自动回复", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda93(compoundButtonArr, editTextEdit, compoundButtonArr2, context)));
        makeGroupGap(viewGroup);
        addResetButton(context, viewGroup, "恢复默认", 6, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda94(context));
    }

    static /* synthetic */ void lambda$buildAutoReply$48(android.widget.EditText editText, android.widget.CompoundButton[] compoundButtonArr, android.widget.CompoundButton[] compoundButtonArr2, android.content.Context context, android.view.ViewGroup viewGroup) {
        java.lang.String strTrim = editText.getText() == null ? "" : editText.getText().toString().trim();
        android.widget.CompoundButton compoundButton = compoundButtonArr[0];
        boolean z = compoundButton != null && compoundButton.isChecked();
        android.widget.CompoundButton compoundButton2 = compoundButtonArr2[0];
        showSessionPicker(context, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda3(context, z, strTrim, compoundButton2 != null && compoundButton2.isChecked(), viewGroup));
    }

    static /* synthetic */ void lambda$buildAutoReply$47(android.content.Context context, boolean z, java.lang.String str, boolean z2, android.view.ViewGroup viewGroup) {
        com.tencent.qqlitepro.util.Config.setAutoReply(context, z, str, buildPeersString(), z2);
        refreshPage(viewGroup, 6);
    }

    static /* synthetic */ void lambda$buildAutoReply$49(android.widget.CompoundButton[] compoundButtonArr, android.widget.EditText editText, android.widget.CompoundButton[] compoundButtonArr2, android.content.Context context) {
        boolean z = false;
        try {
            android.widget.CompoundButton compoundButton = compoundButtonArr[0];
            boolean z2 = compoundButton != null && compoundButton.isChecked();
            java.lang.String strTrim = editText.getText() == null ? "" : editText.getText().toString().trim();
            android.widget.CompoundButton compoundButton2 = compoundButtonArr2[0];
            if (compoundButton2 != null && compoundButton2.isChecked()) {
                z = true;
            }
            com.tencent.qqlitepro.util.Config.setAutoReply(context, z2, strTrim, buildPeersString(), z);
            com.tencent.qqlitepro.util.Log.i("已保存自动回复");
            toast(context, "已保存自动回复");
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("保存自动回复失败: " + th);
        }
    }

    private static void restoreReplySelection(java.lang.String str) {
        sSelectedKeys.clear();
        sSessionCache.clear();
        if (str == null) {
            return;
        }
        /*
         * 关键：白名单的存储分隔符是 \u001F（见 collectSelectedPeers），
         * 旧实现按 "\n" 切分 → 永远切不出条目 → sSelectedKeys 被清空，
         * 之后 collectSelectedPeers() 得到空串，保存时把白名单覆盖成空
         * （空 = 全部会话生效），表现为"白名单根本不生效"。
         *
         * 这里两种分隔符都兼容（\u001F 优先，\n 兜底）。
         */
        java.lang.String sep = str.indexOf('\u001F') >= 0 ? "\u001F" : "\n";
        for (java.lang.String str2 : str.split(sep)) {
            java.lang.String strTrim = str2.trim();
            if (!strTrim.isEmpty()) {
                java.lang.String[] strArrSplit = strTrim.split("\\|", 3);
                if (strArrSplit.length >= 2 && !strArrSplit[1].trim().isEmpty()) {
                    java.lang.String str3 = strArrSplit[0] + ":" + strArrSplit[1];
                    sSelectedKeys.add(str3);
                    sSessionCache.put(str3, strTrim);
                }
            }
        }
    }

    private static android.view.View replySessionLabel(android.content.Context context, java.lang.String str) {
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(context, 20.0f), dp(context, 4.0f), dp(context, 20.0f), dp(context, 4.0f));
        linearLayout.addView(text(context, "已选 " + sSelectedKeys.size() + " 个会话", TITLE, 14.0f, 8388611));
        if (str != null && !str.trim().isEmpty()) {
            java.lang.String[] strArrSplit = str.split("\n");
            int length = strArrSplit.length;
            for (int i = 0; i < length; i++) {
                java.lang.String str2 = strArrSplit[i];
                if (!str2.trim().isEmpty()) {
                    java.lang.String[] strArrSplit2 = str2.split("\\|", 3);
                    if (strArrSplit2.length > 2) {
                        str2 = strArrSplit2[2];
                    } else if (strArrSplit2.length > 1) {
                        str2 = strArrSplit2[1];
                    }
                    linearLayout.addView(text(context, ((strArrSplit2.length <= 0 || !"1".equals(strArrSplit2[0])) ? "群聊" : "好友") + " · " + str2, -6643546, 12.0f, 8388611));
                }
            }
        }
        return linearLayout;
    }

    private static void buildPort(android.content.Context context, android.view.ViewGroup viewGroup) {
        viewGroup.addView(backRow(context));
        viewGroup.addView(section(context, "端口设置"));
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(SURFACE_CONTAINER);
        gradientDrawable.setCornerRadius(dpLite(14.0f));
        linearLayout.setBackground(gradientDrawable);
        linearLayout.setPadding(dp(context, 12.0f), dp(context, 14.0f), dp(context, 12.0f), dp(context, 14.0f));
        linearLayout.setLayoutParams(rootLp());
        linearLayout.addView(text(context, "本地 HTTP 服务器监听端口", TITLE, 15.0f, 8388611), rootLp());
        android.widget.EditText editTextEdit = edit(context, java.lang.String.valueOf(com.tencent.qqlitepro.util.Config.port(context)), "1024 - 65535", 1);
        editTextEdit.setInputType(2);
        linearLayout.addView(editTextEdit, inputLp());
        android.widget.TextView textViewText = text(context, "修改后保存即重启服务器；开放该端口可能被同网段他人调用，请谨慎。", HINT, 11.0f, 8388611);
        textViewText.setPadding(0, dp(context, 6.0f), 0, 0);
        linearLayout.addView(textViewText, rootLp());
        viewGroup.addView(linearLayout);
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "保存端口", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda172(editTextEdit, context, viewGroup)));
    }

    static /* synthetic */ void lambda$buildPort$51(android.widget.EditText editText, android.content.Context context, android.view.ViewGroup viewGroup) {
        int i;
        java.lang.String strTrim = editText.getText().toString().trim();
        try {
            i = java.lang.Integer.parseInt(strTrim);
        } catch (java.lang.Throwable unused) {
            i = 0;
        }
        if (i < 1024 || i > 65535) {
            com.tencent.qqlitepro.util.Log.w("端口无效: " + strTrim);
            return;
        }
        com.tencent.qqlitepro.util.Config.setPort(context, i);
        com.tencent.qqlitepro.http.HttpApiServer.setPort(i);
        viewGroup.removeAllViews();
        buildPort(context, viewGroup);
        com.tencent.qqlitepro.util.Log.i("端口已修改为 " + i);
    }

    private static void buildSummary(android.content.Context context, android.view.ViewGroup viewGroup) {
        /*
         * ===== 旧 AI 设置入口已合并（需求：删除原有入口）=====
         *
         * 原来这里是独立的「AI 总结设置」页（只有 url/apikey/model/风格/测试），
         * 与关键词 AI、AI 自动回复分散在不同页面。
         *
         * 现在统一由 AiHub 承接：服务配置 + 作用会话 + 各能力状态 + 历史。
         * 这里直接转过去，不再渲染旧页面，避免出现两套 AI 配置界面。
         */
        try {
            com.tencent.qqlitepro.qqmax.AiHub.show(context);
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("打开 AI 功能页失败: " + t);
        }
        return;
    }

    private static void buildSummaryLegacy(android.content.Context context, android.view.ViewGroup viewGroup) {
        viewGroup.addView(backRow(context));
        viewGroup.addView(section(context, "AI 总结设置"));
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(SURFACE_CONTAINER);
        gradientDrawable.setCornerRadius(dpLite(14.0f));
        linearLayout.setBackground(gradientDrawable);
        linearLayout.setPadding(dp(context, 12.0f), dp(context, 14.0f), dp(context, 12.0f), dp(context, 14.0f));
        linearLayout.setLayoutParams(rootLp());
        linearLayout.addView(text(context, "请求地址 (url)", TITLE, 15.0f, 8388611), rootLp());
        android.widget.EditText editTextEdit = edit(context, com.tencent.qqlitepro.util.Config.summaryUrl(context), "https://api.openai.com/v1/chat/completions", 2);
        linearLayout.addView(editTextEdit, inputLp());
        linearLayout.addView(text(context, "API 密钥 (apikey)", TITLE, 15.0f, 8388611), rootLp());
        android.widget.EditText editTextEdit2 = edit(context, com.tencent.qqlitepro.util.Config.summaryApiKey(context), "可留空", 1);
        linearLayout.addView(editTextEdit2, inputLp());
        android.widget.TextView textViewText = text(context, "模型名 (model)", TITLE, 15.0f, 8388611);
        textViewText.setPadding(0, dp(context, 6.0f), 0, 0);
        linearLayout.addView(textViewText, rootLp());
        android.widget.EditText editTextEdit3 = edit(context, com.tencent.qqlitepro.util.Config.summaryModel(context), "如 gpt-3.5-turbo（可留空）", 1);
        linearLayout.addView(editTextEdit3, inputLp());
        /* 请求方法（GET / POST）：部分自建/第三方网关只接受 GET */
        linearLayout.addView(methodRow(context,
                !"GET".equals(com.tencent.qqlitepro.util.Config.summaryMethod(context)),
                new com.tencent.qqlitepro.hook.SettingsInjector.MethodConsumer() {
                    @Override
                    public void accept(boolean isPost) {
                        com.tencent.qqlitepro.util.Config.setSummaryMethod(context,
                                isPost ? "POST" : "GET");
                    }
                }), rootLp());
        android.widget.TextView textViewText2 = text(context, "（总结风格、语言沿用 QQMax 「聊天总结」设置中的原有选项）", HINT, 10.0f, 8388611);
        textViewText2.setPadding(0, dp(context, 4.0f), 0, dp(context, 8.0f));
        linearLayout.addView(textViewText2, rootLp());
        viewGroup.addView(linearLayout);
        makeGroupGap(viewGroup);
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(1);
        android.graphics.drawable.GradientDrawable gradientDrawable2 = new android.graphics.drawable.GradientDrawable();
        gradientDrawable2.setColor(-15461356);
        gradientDrawable2.setCornerRadius(dpLite(12.0f));
        gradientDrawable2.setStroke(1, -13743516);
        linearLayout2.setBackground(gradientDrawable2);
        linearLayout2.setPadding(dp(context, 4.0f), dp(context, 8.0f), dp(context, 4.0f), dp(context, 6.0f));
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.leftMargin = dp(context, 12.0f);
        layoutParamsRootLp.rightMargin = dp(context, 12.0f);
        linearLayout2.setLayoutParams(layoutParamsRootLp);
        android.widget.ScrollView scrollView = new android.widget.ScrollView(context);
        scrollView.setLayoutParams(new android.widget.LinearLayout.LayoutParams(-1, dp(context, 180.0f)));
        android.widget.LinearLayout linearLayout3 = new android.widget.LinearLayout(context);
        linearLayout3.setOrientation(1);
        linearLayout3.setPadding(dp(context, 8.0f), dp(context, 4.0f), dp(context, 8.0f), dp(context, 4.0f));
        scrollView.addView(linearLayout3, rootLp());
        android.widget.TextView textViewText3 = text(context, "", -6643546, 12.0f, 8388611);
        textViewText3.setPadding(dp(context, 8.0f), dp(context, 4.0f), dp(context, 8.0f), dp(context, 4.0f));
        makeSelectable(textViewText3);
        linearLayout3.addView(textViewText3, rootLp());
        linearLayout2.addView(scrollView, rootLp());
        addLogTitleRow(context, linearLayout2, "日志输出", textViewText3);
        viewGroup.addView(linearLayout2);
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "测试请求·发送-你好-", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda152(editTextEdit, editTextEdit2, textViewText3, context, editTextEdit3)));
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "保存设置", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda153(context, editTextEdit, editTextEdit2, editTextEdit3, textViewText3)));
    }

    static /* synthetic */ void lambda$buildSummary$55(android.widget.EditText editText, android.widget.EditText editText2, android.widget.TextView textView, android.content.Context context, android.widget.EditText editText3) {
        java.lang.String strTrim = editText.getText().toString().trim();
        java.lang.String strTrim2 = editText2.getText().toString().trim();
        if (strTrim.isEmpty()) {
            appendLog(textView, "请先填写请求地址");
            toast(context, "请先填写请求地址");
            return;
        }
        appendLog(textView, "—— 测试请求开始 url=" + strTrim + " ——");
        new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda33(strTrim, strTrim2, editText3, textView)).start();
    }

    static /* synthetic */ void lambda$buildSummary$54(java.lang.String str, java.lang.String str2, android.widget.EditText editText, android.widget.TextView textView) {
        try {
            new android.os.Handler(android.os.Looper.getMainLooper()).post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda168(textView, com.tencent.qqlitepro.hook.AiSummaryHook.testRequest(str, str2, editText.getText().toString().trim())));
        } catch (java.lang.Throwable th) {
            new android.os.Handler(android.os.Looper.getMainLooper()).post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda169(textView, "异常: " + th));
        }
    }

    static /* synthetic */ void lambda$buildSummary$56(android.content.Context context, android.widget.EditText editText, android.widget.EditText editText2, android.widget.EditText editText3, android.widget.TextView textView) {
        com.tencent.qqlitepro.util.Config.setSummaryConfig(context, editText.getText().toString(), editText2.getText().toString(), editText3.getText().toString());
        appendLog(textView, "已保存设置 model=" + editText3.getText().toString().trim());
        toast(context, "已保存");
    }

    private static void buildNotice(android.content.Context context, android.view.ViewGroup viewGroup) {
        android.widget.FrameLayout frameLayout = new android.widget.FrameLayout(context);
        frameLayout.addView(section(context, "官方公告"), new android.widget.FrameLayout.LayoutParams(-1, -2, 16));
        android.view.View viewNoticeNodeSwitcher = noticeNodeSwitcher(context, viewGroup);
        android.widget.FrameLayout.LayoutParams layoutParams = new android.widget.FrameLayout.LayoutParams(dp(context, 44.0f), dp(context, 44.0f), 21);
        layoutParams.rightMargin = dp(context, 8.0f);
        frameLayout.addView(viewNoticeNodeSwitcher, layoutParams);
        viewGroup.addView(frameLayout);
        android.widget.TextView textViewText = text(context, "加载中…", HINT, 13.0f, 8388611);
        textViewText.setPadding(dp(context, 12.0f), 0, dp(context, 12.0f), dp(context, 8.0f));
        viewGroup.addView(textViewText);
        new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda124(textViewText, context, viewGroup), "notice-fetch").start();
    }

    static /* synthetic */ void lambda$buildNotice$60(android.widget.TextView textView, android.content.Context context, android.view.ViewGroup viewGroup) {
        try {
            new android.os.Handler(android.os.Looper.getMainLooper()).post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda191(textView, parseNotices(fetchJson(effectiveNoticeUrl())), context, viewGroup));
        } catch (java.lang.Throwable th) {
            new android.os.Handler(android.os.Looper.getMainLooper()).post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda192(textView, "加载失败/超时：" + th.getMessage(), viewGroup, context));
        }
    }

    static /* synthetic */ void lambda$buildNotice$57(android.widget.TextView textView, java.util.List list, android.content.Context context, android.view.ViewGroup viewGroup) {
        try {
            textView.setText("共 " + list.size() + " 条公告");
            renderNoticeCards(context, viewGroup, list);
        } catch (java.lang.Throwable th) {
            textView.setText("执行异常: " + th.getMessage());
        }
    }

    static /* synthetic */ void lambda$buildNotice$59(android.widget.TextView textView, java.lang.String str, android.view.ViewGroup viewGroup, android.content.Context context) {
        textView.setText(str);
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "刷新重试", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda111(viewGroup)));
    }

    private static java.lang.String effectiveNoticeUrl() {
        if (sNoticeNodeUrl != null && !sNoticeNodeUrl.isEmpty()) {
            return sNoticeNodeUrl;
        }
        try {
            for (com.google.gson.JsonObject jsonObject : fetchNoticeNodeConfig()) {
                if (noticeNodeDefault(jsonObject)) {
                    java.lang.String strNoticeStr = noticeStr(jsonObject, "url");
                    if (!strNoticeStr.isEmpty()) {
                        return strNoticeStr;
                    }
                }
            }
            return NOTICE_URL;
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("解析公告默认节点失败: " + th);
            return NOTICE_URL;
        }
    }

    private static java.util.List<com.google.gson.JsonObject> fetchNoticeNodeConfig() throws java.lang.Exception {
        com.google.gson.JsonObject asJsonObject = com.google.gson.JsonParser.parseString(fetchJson(NODE_CONFIG_URL)).getAsJsonObject();
        java.util.ArrayList arrayList = new java.util.ArrayList();
        com.google.gson.JsonElement jsonElement = asJsonObject.get("configs");
        if (jsonElement != null && jsonElement.isJsonArray()) {
            for (com.google.gson.JsonElement jsonElement2 : jsonElement.getAsJsonArray()) {
                if (jsonElement2 != null && jsonElement2.isJsonObject()) {
                    arrayList.add(jsonElement2.getAsJsonObject());
                }
            }
        }
        arrayList.sort(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda113());
        return arrayList;
    }

    static int noticeNodeId(com.google.gson.JsonObject jsonObject) {
        try {
            if (jsonObject.has("id") && jsonObject.get("id").isJsonPrimitive()) {
                return jsonObject.get("id").getAsInt();
            }
            return 0;
        } catch (java.lang.Throwable unused) {
            return 0;
        }
    }

    private static boolean noticeNodeDefault(com.google.gson.JsonObject jsonObject) {
        try {
            return jsonObject.has("is_default") && jsonObject.get("is_default").getAsBoolean();
        } catch (java.lang.Throwable unused) {
            return false;
        }
    }

    private static android.view.View noticeNodeSwitcher(android.content.Context context, android.view.ViewGroup viewGroup) {
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(17);
        linearLayout.setClickable(true);
        linearLayout.setFocusable(true);
        int iDp = dp(context, 20.0f);
        int iMax = java.lang.Math.max(2, dp(context, 2.5f));
        int iDp2 = dp(context, 4.0f);
        for (int i = 0; i < 3; i++) {
            android.view.View view = new android.view.View(context);
            android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
            gradientDrawable.setShape(0);
            gradientDrawable.setColor(-1);
            gradientDrawable.setCornerRadius(iMax);
            view.setBackground(gradientDrawable);
            android.widget.LinearLayout.LayoutParams layoutParams = new android.widget.LinearLayout.LayoutParams(iDp, iMax);
            if (i > 0) {
                layoutParams.topMargin = iDp2;
            }
            linearLayout.addView(view, layoutParams);
        }
        linearLayout.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda41(viewGroup));
        return linearLayout;
    }

    private static void buildNoticeNodes(android.content.Context context, android.view.ViewGroup viewGroup) {
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(context, 20.0f), dp(context, 12.0f), dp(context, 20.0f), dp(context, 12.0f));
        linearLayout.setLayoutParams(rootLp());
        linearLayout.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda8(viewGroup));
        linearLayout.addView(text(context, "←  返回公告", HINT, 14.0f, 8388611));
        viewGroup.addView(linearLayout);
        viewGroup.addView(section(context, "公告节点"));
        android.widget.FrameLayout frameLayout = new android.widget.FrameLayout(context);
        frameLayout.setPadding(dp(context, 20.0f), dp(context, 6.0f), dp(context, 20.0f), dp(context, 10.0f));
        android.widget.TextView textViewText = text(context, "加载中…", -6643546, 14.0f, 8388611);
        textViewText.setPadding(0, dp(context, 16.0f), 0, dp(context, 16.0f));
        frameLayout.addView(textViewText, new android.widget.FrameLayout.LayoutParams(-1, -2));
        viewGroup.addView(frameLayout, rootLp());
        new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda9(context, frameLayout, textViewText, viewGroup), "notice-node-fetch").start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void fillNoticeNodeList(android.content.Context context, android.widget.FrameLayout frameLayout, android.widget.TextView textView, android.view.ViewGroup viewGroup) {
        java.util.List<com.google.gson.JsonObject> listFetchNoticeNodeConfig;
        java.lang.String str;
        try {
            str = null;
            listFetchNoticeNodeConfig = fetchNoticeNodeConfig();
        } catch (java.lang.Throwable th) {
            listFetchNoticeNodeConfig = null;
            str = "节点加载失败：" + th.getMessage();
        }
        new android.os.Handler(android.os.Looper.getMainLooper()).post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda32(frameLayout, str, textView, context, viewGroup, listFetchNoticeNodeConfig));
    }

    static /* synthetic */ void lambda$fillNoticeNodeList$68(android.widget.FrameLayout frameLayout, java.lang.String str, android.widget.TextView textView, android.content.Context context, android.view.ViewGroup viewGroup, java.util.List list) {
        try {
            frameLayout.removeAllViews();
            if (str != null) {
                textView.setText(str);
                frameLayout.addView(textView, new android.widget.FrameLayout.LayoutParams(-1, -2));
                android.view.View viewSaveButton = saveButton(context, "重试", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda204(textView, frameLayout, context, viewGroup));
                android.widget.FrameLayout.LayoutParams layoutParams = new android.widget.FrameLayout.LayoutParams(-1, -2);
                layoutParams.topMargin = dp(context, 6.0f);
                frameLayout.addView(viewSaveButton, layoutParams);
                return;
            }
            if (list != null && !list.isEmpty()) {
                android.widget.ScrollView scrollView = new android.widget.ScrollView(context);
                android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
                int i = 1;
                linearLayout.setOrientation(1);
                java.util.Iterator it = list.iterator();
                while (it.hasNext()) {
                    com.google.gson.JsonObject jsonObject = (com.google.gson.JsonObject) it.next();
                    java.lang.String strNoticeStr = noticeStr(jsonObject, com.sun.mail.imap.IMAPStore.ID_NAME);
                    if (strNoticeStr.isEmpty()) {
                        strNoticeStr = "节点";
                    }
                    java.lang.String strNoticeStr2 = noticeStr(jsonObject, "desc");
                    java.lang.String strNoticeStr3 = noticeStr(jsonObject, "url");
                    boolean zNoticeNodeDefault = noticeNodeDefault(jsonObject);
                    android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
                    linearLayout2.setOrientation(i);
                    android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
                    gradientDrawable.setShape(0);
                    gradientDrawable.setColor(-14013129);
                    gradientDrawable.setCornerRadius(dpLite(10.0f));
                    linearLayout2.setBackground(gradientDrawable);
                    java.util.Iterator it2 = it;
                    linearLayout2.setPadding(dp(context, 12.0f), dp(context, 10.0f), dp(context, 12.0f), dp(context, 10.0f));
                    if (zNoticeNodeDefault) {
                        strNoticeStr = strNoticeStr + "（默认）";
                    }
                    linearLayout2.addView(text(context, htmlDecode(strNoticeStr), -1, 14.0f, 8388611), rootLp());
                    if (strNoticeStr2 != null && !strNoticeStr2.isEmpty()) {
                        android.widget.TextView textViewText = text(context, htmlDecode(strNoticeStr2), -6643546, 12.0f, 8388611);
                        textViewText.setPadding(0, dp(context, 2.0f), 0, 0);
                        linearLayout2.addView(textViewText, rootLp());
                    }
                    android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
                    layoutParamsRootLp.bottomMargin = dp(context, 10.0f);
                    linearLayout2.setLayoutParams(layoutParamsRootLp);
                    linearLayout2.setClickable(true);
                    linearLayout2.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda206(strNoticeStr3, viewGroup));
                    linearLayout.addView(linearLayout2);
                    it = it2;
                    i = 1;
                }
                scrollView.addView(linearLayout, new android.widget.FrameLayout.LayoutParams(-1, -2));
                frameLayout.addView(scrollView, new android.widget.FrameLayout.LayoutParams(-1, -2));
                return;
            }
            textView.setText("暂无可用节点");
            frameLayout.addView(textView, new android.widget.FrameLayout.LayoutParams(-1, -2));
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("公告节点列表渲染失败: " + th);
            try {
                textView.setText("节点渲染失败：" + th.getMessage());
                frameLayout.removeAllViews();
                frameLayout.addView(textView, new android.widget.FrameLayout.LayoutParams(-1, -2));
            } catch (java.lang.Throwable unused) {
            }
        }
    }

    static /* synthetic */ void lambda$fillNoticeNodeList$66(android.widget.TextView textView, android.widget.FrameLayout frameLayout, android.content.Context context, android.view.ViewGroup viewGroup) {
        textView.setText("加载中…");
        frameLayout.removeAllViews();
        frameLayout.addView(textView, new android.widget.FrameLayout.LayoutParams(-1, -2));
        new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda69(context, frameLayout, textView, viewGroup), "notice-node-retry").start();
    }

    static /* synthetic */ void lambda$fillNoticeNodeList$67(java.lang.String str, android.view.ViewGroup viewGroup, android.view.View view) {
        if (str != null && !str.isEmpty()) {
            sNoticeNodeUrl = str;
        }
        openPage(viewGroup, 11);
    }

    private static java.lang.String fetchJson(java.lang.String str) throws java.lang.Exception {
        java.io.BufferedReader bufferedReader;
        java.net.HttpURLConnection httpURLConnection = (java.net.HttpURLConnection) new java.net.URL(str).openConnection();
        try {
            httpURLConnection.setRequestMethod("GET");
            httpURLConnection.setConnectTimeout(15000);
            httpURLConnection.setReadTimeout(15000);
            int responseCode = httpURLConnection.getResponseCode();
            if (responseCode >= 200 && responseCode < 300) {
                bufferedReader = new java.io.BufferedReader(new java.io.InputStreamReader(httpURLConnection.getInputStream(), java.nio.charset.StandardCharsets.UTF_8));
            } else {
                bufferedReader = new java.io.BufferedReader(new java.io.InputStreamReader(httpURLConnection.getErrorStream(), java.nio.charset.StandardCharsets.UTF_8));
            }
            java.lang.StringBuilder sb = new java.lang.StringBuilder();
            while (true) {
                java.lang.String line = bufferedReader.readLine();
                if (line == null) {
                    break;
                }
                sb.append(line);
                sb.append('\n');
            }
            bufferedReader.close();
            if (responseCode < 200 || responseCode >= 300) {
                throw new java.lang.RuntimeException("HTTP " + responseCode);
            }
            java.lang.String string = sb.toString();
            httpURLConnection.disconnect();
            return string;
        } catch (java.lang.Throwable th) {
            httpURLConnection.disconnect();
            throw th;
        }
    }

    private static java.util.List<com.google.gson.JsonObject> parseNotices(java.lang.String str) throws java.lang.Exception {
        java.lang.String asString;
        int asInt;
        com.google.gson.JsonObject asJsonObject = com.google.gson.JsonParser.parseString(str).getAsJsonObject();
        if (asJsonObject.has("code") && (asInt = asJsonObject.get("code").getAsInt()) != 200) {
            throw new java.lang.RuntimeException("code=" + asInt);
        }
        if (asJsonObject.has("msg") && ((asString = asJsonObject.get("msg").getAsString()) == null || !"ok".equals(asString.trim()))) {
            throw new java.lang.RuntimeException("msg=" + asString);
        }
        com.google.gson.JsonElement jsonElement = asJsonObject.get("data");
        java.util.ArrayList<com.google.gson.JsonObject> arrayList = new java.util.ArrayList();
        if (jsonElement != null && jsonElement.isJsonArray()) {
            for (com.google.gson.JsonElement jsonElement2 : jsonElement.getAsJsonArray()) {
                if (jsonElement2 != null && jsonElement2.isJsonObject()) {
                    arrayList.add(jsonElement2.getAsJsonObject());
                }
            }
        } else if (jsonElement != null && jsonElement.isJsonObject()) {
            arrayList.add(jsonElement.getAsJsonObject());
        }
        arrayList.removeIf(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda181());
        arrayList.sort(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda182());
        java.util.ArrayList arrayList2 = new java.util.ArrayList();
        java.util.ArrayList arrayList3 = new java.util.ArrayList();
        for (com.google.gson.JsonObject jsonObject : arrayList) {
            ((jsonObject.has("is_top") && jsonObject.get("is_top").isJsonPrimitive() && jsonObject.get("is_top").getAsBoolean()) ? arrayList2 : arrayList3).add(jsonObject);
        }
        java.util.ArrayList arrayList4 = new java.util.ArrayList(arrayList2);
        arrayList4.addAll(arrayList3);
        return arrayList4;
    }

    static int noticeId(com.google.gson.JsonObject jsonObject) {
        try {
            if (jsonObject.has("id") && jsonObject.get("id").isJsonPrimitive()) {
                return jsonObject.get("id").getAsInt();
            }
            return 0;
        } catch (java.lang.Throwable unused) {
            return 0;
        }
    }

    private static java.lang.String noticeStr(com.google.gson.JsonObject jsonObject, java.lang.String str) {
        try {
            return (jsonObject.has(str) && jsonObject.get(str).isJsonPrimitive()) ? jsonObject.get(str).getAsString() : "";
        } catch (java.lang.Throwable unused) {
            return "";
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isForceNotice(com.google.gson.JsonObject jsonObject) {
        return "read".equals(noticeStr(jsonObject, "type"));
    }

    private static int[] installedVersion(android.content.Context context) {
        try {
            int[] version = parseVersion(context.getPackageManager().getPackageInfo("com.tencent.qqlitepro", 0).versionName);
            if (version != null) {
                return version;
            }
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("读取模块版本失败: " + th);
        }
        return MODULE_VER;
    }

    private static boolean isUpdateAvailable(android.content.Context context, java.lang.String str) {
        int[] version = parseVersion(str);
        if (version == null) {
            return false;
        }
        int[] iArrInstalledVersion = installedVersion(context);
        int iMax = java.lang.Math.max(version.length, iArrInstalledVersion.length);
        int i = 0;
        while (i < iMax) {
            int i2 = i < version.length ? version[i] : 0;
            int i3 = i < iArrInstalledVersion.length ? iArrInstalledVersion[i] : 0;
            if (i2 > i3) {
                return true;
            }
            if (i2 < i3) {
                return false;
            }
            i++;
        }
        return false;
    }

    private static int compareVersion(int[] iArr, int[] iArr2) {
        int iMax = java.lang.Math.max(iArr.length, iArr2.length);
        int i = 0;
        while (i < iMax) {
            int i2 = i < iArr.length ? iArr[i] : 0;
            int i3 = i < iArr2.length ? iArr2[i] : 0;
            if (i2 != i3) {
                return i2 - i3;
            }
            i++;
        }
        return 0;
    }

    public static java.lang.String findNewerUpdateVersion(android.content.Context context) {
        java.lang.String strNoticeStr;
        try {
            java.lang.String str = null;
            int[] iArr = null;
            for (com.google.gson.JsonObject jsonObject : parseNotices(fetchJson(effectiveNoticeUrl()))) {
                if ("update".equals(noticeStr(jsonObject, "type")) && jsonObject.has("is_latest") && jsonObject.get("is_latest").isJsonPrimitive() && jsonObject.get("is_latest").getAsBoolean() && (strNoticeStr = noticeStr(jsonObject, com.sun.mail.imap.IMAPStore.ID_VERSION)) != null && !strNoticeStr.isEmpty() && isUpdateAvailable(context, strNoticeStr)) {
                    int[] version = parseVersion(strNoticeStr);
                    if (str == null || (version != null && iArr != null && compareVersion(version, iArr) > 0)) {
                        str = strNoticeStr;
                        iArr = version;
                    }
                }
            }
            return str;
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("检查版本更新公告失败: " + th);
            return null;
        }
    }

    public static java.lang.String officialNoticesJson() {
        try {
            java.util.List<com.google.gson.JsonObject> notices = parseNotices(fetchJson(effectiveNoticeUrl()));
            com.google.gson.JsonArray jsonArray = new com.google.gson.JsonArray();
            java.util.Iterator<com.google.gson.JsonObject> it = notices.iterator();
            while (it.hasNext()) {
                jsonArray.add(it.next());
            }
            return jsonArray.toString();
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("获取官方公告列表失败: " + th);
            return "[]";
        }
    }

    private static int[] parseVersion(java.lang.String str) {
        if (str == null) {
            return null;
        }
        java.lang.String strTrim = str.trim();
        int i = 0;
        while (i < strTrim.length() && !java.lang.Character.isDigit(strTrim.charAt(i))) {
            i++;
        }
        if (i >= strTrim.length()) {
            return null;
        }
        java.lang.String[] strArrSplit = strTrim.substring(i).split("\\.");
        int[] iArr = {0, 0, 0, 0};
        for (int i2 = 0; i2 < strArrSplit.length; i2++) {
            java.lang.String str2 = strArrSplit[i2];
            java.lang.StringBuilder sb = new java.lang.StringBuilder();
            for (char c : str2.toCharArray()) {
                if (!java.lang.Character.isDigit(c)) {
                    break;
                }
                sb.append(c);
            }
            if (sb.length() != 0) {
                int i3 = java.lang.Integer.parseInt(sb.toString());
                if (i2 < 3) {
                    iArr[i2] = i3;
                    if (sb.length() < str2.length()) {
                        iArr[3] = 1;
                    }
                } else {
                    iArr[3] = java.lang.Math.max(iArr[3], i3);
                }
            }
        }
        return iArr;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void downloadAndUpdate(android.content.Context context, java.lang.String str, java.lang.String str2) {
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        int iDp = dp(context, 20.0f);
        linearLayout.setPadding(iDp, iDp, iDp, 0);
        linearLayout.addView(text(context, "正在下载更新…", TITLE, 14.0f, 8388611), rootLp());
        android.widget.ProgressBar progressBar = new android.widget.ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.topMargin = dp(context, 10.0f);
        progressBar.setLayoutParams(layoutParamsRootLp);
        linearLayout.addView(progressBar, layoutParamsRootLp);
        android.widget.TextView textViewText = text(context, "准备下载…", -6643546, 12.0f, 8388611);
        textViewText.setPadding(0, dp(context, 6.0f), 0, dp(context, 16.0f));
        linearLayout.addView(textViewText, rootLp());
        android.app.AlertDialog alertDialogCreate = new android.app.AlertDialog.Builder(context).setView(linearLayout).setCancelable(false).create();
        try {
            alertDialogCreate.show();
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("更新进度弹窗失败: " + th);
        }
        new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda186(str, str2, progressBar, textViewText, alertDialogCreate, context), "notice-update-download").start();
    }

    static /* synthetic */ void lambda$downloadAndUpdate$73(java.lang.String str, java.lang.String str2, android.widget.ProgressBar progressBar, android.widget.TextView textView, android.app.AlertDialog alertDialog, android.content.Context context) {
        java.net.HttpURLConnection httpURLConnection;
        java.io.File file = null;
        try {
            /*
             * ===== 修复「下载更新包 EPERM (Operation not permitted)」=====
             *
             * 实测报错：
             *   下载失败: /sdcard/QQMax增强/update/app-release.apk;
             *   filename*=UTF-8''app-release.apk.tmp: open failed: EPERM
             *
             * Storage.ensureWritable 只验证"能建能删探针文件"，
             * 但 Android 11 对 /sdcard/QQMax增强 这类非标准目录
             * 会允许建空文件却拒绝持续写入（EPERM），
             * 于是真正下载到 .tmp 时才失败。
             *
             * 改为**优先用应用私有目录**（filesDir/update）：
             *   100% 可写、不受分区存储影响、免权限。
             * 私有目录的 APK 用 FileProvider 安装（installApk 已支持）。
             */
            java.io.File file2 = null;
            try {
                java.io.File internal = new java.io.File(context.getFilesDir(), "update");
                if (com.tencent.qqlitepro.util.Storage.ensureWritable(internal)) {
                    file2 = internal;
                    com.tencent.qqlitepro.util.Log.i(
                            "更新下载: 使用应用私有目录 " + internal.getAbsolutePath());
                }
            } catch (Throwable ignored) {
            }
            if (file2 == null) {
                /* 兜底：外部私有目录（Android/data/<pkg>/files/update，通常也可写） */
                try {
                    java.io.File ext = context.getExternalFilesDir(null);
                    if (ext != null) {
                        java.io.File d = new java.io.File(ext, "update");
                        if (com.tencent.qqlitepro.util.Storage.ensureWritable(d)) {
                            file2 = d;
                            com.tencent.qqlitepro.util.Log.i(
                                    "更新下载: 使用外部私有目录 " + d.getAbsolutePath());
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            if (file2 == null) {
                /* 最后才退回 Storage 探测的公共目录 */
                file2 = com.tencent.qqlitepro.util.Storage.dir(context, "update");
            }
            if (!com.tencent.qqlitepro.util.Storage.ensureWritable(file2)) {
                throw new java.io.IOException("无法创建更新目录: " + file2.getAbsolutePath());
            }
            httpURLConnection = (java.net.HttpURLConnection) new java.net.URL(str).openConnection();
            try {
                httpURLConnection.setConnectTimeout(15000);
                httpURLConnection.setReadTimeout(30000);
                httpURLConnection.setInstanceFollowRedirects(true);
                httpURLConnection.connect();
                int responseCode = httpURLConnection.getResponseCode();
                if (responseCode != 200) {
                    throw new java.lang.RuntimeException("HTTP " + responseCode);
                }
                java.lang.String strUpdateFileName = updateFileName(str, httpURLConnection, str2);
                java.io.File file3 = new java.io.File(file2, strUpdateFileName);
                java.io.File file4 = new java.io.File(file2, strUpdateFileName + ".tmp");
                try {
                    long contentLength = httpURLConnection.getContentLength();
                    java.io.InputStream inputStream = httpURLConnection.getInputStream();
                    java.io.FileOutputStream fileOutputStream = new java.io.FileOutputStream(file4);
                    byte[] bArr = new byte[8192];
                    long j = 0;
                    while (true) {
                        int i = inputStream.read(bArr);
                        if (i <= 0) {
                            break;
                        }
                        fileOutputStream.write(bArr, 0, i);
                        long j2 = j + ((long) i);
                        new android.os.Handler(android.os.Looper.getMainLooper()).post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda187(contentLength, progressBar, j2, textView));
                        contentLength = contentLength;
                        j = j2;
                        bArr = bArr;
                    }
                    fileOutputStream.flush();
                    fileOutputStream.close();
                    inputStream.close();
                    if (file4.exists() && file4.length() > 0) {
                        if (file3.exists()) {
                            file3.delete();
                        }
                        file4.renameTo(file3);
                    }
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda188(alertDialog, context, file3));
                    if (httpURLConnection == null) {
                    }
                } catch (java.lang.Throwable th) {
                    java.lang.Throwable thRethrow = th;
                    file = file4;
                    if (file != null) {
                        try {
                            file.delete();
                        } finally {
                            if (httpURLConnection != null) {
                                try {
                                    httpURLConnection.disconnect();
                                } catch (java.lang.Throwable unused) {
                                }
                            }
                        }
                    }
                    com.tencent.qqlitepro.util.Log.w("更新下载失败: " + thRethrow);
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda189(alertDialog, context, thRethrow));
                }
            } catch (java.lang.Throwable th2) {
                java.lang.Throwable thRethrow2 = th2;
            }
        } catch (java.lang.Throwable th3) {
            java.lang.Throwable thRethrow3 = th3;
            httpURLConnection = null;
        }
    }

    static /* synthetic */ void lambda$downloadAndUpdate$70(long j, android.widget.ProgressBar progressBar, long j2, android.widget.TextView textView) {
        if (j > 0) {
            long j3 = 100 * j2;
            try {
                progressBar.setProgress((int) (j3 / j));
                textView.setText("正在下载… " + (j3 / j) + "%  (" + humanSize(j2) + " / " + humanSize(j) + ")");
                return;
            } catch (java.lang.Throwable unused) {
                return;
            }
        }
        textView.setText("正在下载…  " + humanSize(j2));
    }

    static /* synthetic */ void lambda$downloadAndUpdate$71(android.app.AlertDialog alertDialog, android.content.Context context, java.io.File file) {
        try {
            alertDialog.dismiss();
        } catch (java.lang.Throwable unused) {
        }
        toast(context, "下载完成");
        installApk(context, file);
    }

    static /* synthetic */ void lambda$downloadAndUpdate$72(android.app.AlertDialog alertDialog, android.content.Context context, java.lang.Throwable thRethrow3) {
        try {
            alertDialog.dismiss();
        } catch (java.lang.Throwable unused) {
        }
        // 路径修复：把 ENOENT 这类底层错误翻译成用户能照做的提示
        toast(context, describeDownloadError(context, thRethrow3));
    }

    /** 把下载异常翻译成可操作的提示（尤其是 ENOENT / 无写权限） */
    private static java.lang.String describeDownloadError(android.content.Context context, java.lang.Throwable th) {
        java.lang.String raw = th == null ? "" : java.lang.String.valueOf(th.getMessage());
        java.lang.String low = raw.toLowerCase(java.util.Locale.US);
        java.lang.String dir = com.tencent.qqlitepro.util.Storage.root(context);
        if (low.contains("enoent") || low.contains("no such file")) {
            return "下载失败：目录不可写（" + dir + "），请检查存储权限或剩余空间";
        }
        if (low.contains("eacces") || low.contains("permission denied")) {
            return "下载失败：没有存储写入权限，请授予后重试（目标目录 " + dir + "）";
        }
        if (low.contains("enospc") || low.contains("no space")) {
            return "下载失败：存储空间不足";
        }
        return "下载失败: " + raw;
    }

    private static void renderNoticeCards(android.content.Context context, android.view.ViewGroup viewGroup, java.util.List<com.google.gson.JsonObject> list) {
        makeGroupGap(viewGroup);
        for (com.google.gson.JsonObject jsonObject : list) {
            if (jsonObject != null) {
                java.lang.String strNoticeStr = noticeStr(jsonObject, "title");
                java.lang.String strNoticeStr2 = noticeStr(jsonObject, "time");
                noticeStr(jsonObject, "content");
                boolean z = jsonObject.has("is_top") && jsonObject.get("is_top").isJsonPrimitive() && jsonObject.get("is_top").getAsBoolean();
                if (strNoticeStr == null || strNoticeStr.isEmpty()) {
                    strNoticeStr = "（无标题）";
                }
                if (strNoticeStr2 == null || strNoticeStr2.isEmpty()) {
                    strNoticeStr2 = "（时间未知）";
                }
                android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
                linearLayout.setOrientation(1);
                android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
                gradientDrawable.setColor(SURFACE_CONTAINER);
                gradientDrawable.setCornerRadius(dpLite(14.0f));
                linearLayout.setBackground(gradientDrawable);
                linearLayout.setPadding(dp(context, 14.0f), dp(context, 12.0f), dp(context, 14.0f), dp(context, 12.0f));
                android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
                layoutParamsRootLp.topMargin = dp(context, 6.0f);
                linearLayout.setLayoutParams(layoutParamsRootLp);
                android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
                linearLayout2.setOrientation(0);
                linearLayout2.setGravity(16);
                linearLayout2.setLayoutParams(rootLp());
                linearLayout2.addView(text(context, strNoticeStr, TITLE, 15.0f, 8388611), new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
                if (z) {
                    android.widget.TextView textViewText = text(context, " 置顶 ", -11751600, 11.0f, 17);
                    android.graphics.drawable.GradientDrawable gradientDrawable2 = new android.graphics.drawable.GradientDrawable();
                    gradientDrawable2.setColor(575450960);
                    gradientDrawable2.setCornerRadius(dpLite(8.0f));
                    textViewText.setBackground(gradientDrawable2);
                    textViewText.setPadding(dp(context, 6.0f), dp(context, 2.0f), dp(context, 6.0f), dp(context, 2.0f));
                    linearLayout2.addView(textViewText);
                }
                linearLayout.addView(linearLayout2);
                android.widget.TextView textViewText2 = text(context, strNoticeStr2, -6643546, 12.0f, 8388611);
                textViewText2.setPadding(0, dp(context, 3.0f), 0, 0);
                linearLayout.addView(textViewText2, rootLp());
                linearLayout.setClickable(true);
                linearLayout.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda142(jsonObject, viewGroup));
                viewGroup.addView(linearLayout);
            }
        }
    }

    static /* synthetic */ void lambda$renderNoticeCards$74(com.google.gson.JsonObject jsonObject, android.view.ViewGroup viewGroup, android.view.View view) {
        sNoticeSelected = jsonObject;
        openPage(viewGroup, 12);
    }

    /**
     * HTML 实体解码。
     *
     * 修复「群公告/公告正文显示 &amp; &lt; 一类字符」：
     * 服务端下发的正文常带实体编码，TextView 不会自动转义，
     * 必须客户端解码。覆盖命名实体 + 数字实体（&#38; / &#x26;）。
     */
    public static java.lang.String htmlDecode(java.lang.String in) {
        if (in == null || in.isEmpty() || in.indexOf('&') < 0) {
            return in == null ? "" : in;
        }
        /*
         * 二次编码修复：
         * 宿主下发的公告正文可能是「双重转义」的
         * （如 &amp;#039; → 解一次变 &#039; → 还需再解一次才能到 '）。
         * 这里最多循环 3 次，直到不再变化为止。
         */
        java.lang.String cur = in;
        for (int round = 0; round < 3; round++) {
            java.lang.String next = htmlDecodeOnce(cur);
            if (next == null || next.equals(cur)) {
                return next == null ? cur : next;
            }
            cur = next;
        }
        return cur;
    }

    /** 单次解码（内部实现） */
    private static java.lang.String htmlDecodeOnce(java.lang.String in) {
        if (in == null || in.isEmpty() || in.indexOf('&') < 0) {
            return in == null ? "" : in;
        }
        java.lang.StringBuilder out = new java.lang.StringBuilder(in.length());
        int i = 0;
        int n = in.length();
        while (i < n) {
            char c = in.charAt(i);
            if (c != '&') {
                out.append(c);
                i++;
                continue;
            }
            /*
             * 找实体结束分号。
             *
             * 关键修复（"群公告换行后首个字符被 & 替换"）：
             * 旧实现用 in.indexOf(';', i) 会**跨行**查找 ——
             * 若 '&' 后面隔着换行才出现 ';'，且跨度 ≤10，
             * 中间那一整段（含换行后的正常文字）会被当成实体名吞掉，
             * 只吐出一个 '&'。
             *
             * 现在严格限制：分号必须紧邻、且中间不能出现换行/空格。
             */
            int semi = -1;
            int maxScan = Math.min(in.length(), i + 12);
            for (int k = i + 1; k < maxScan; k++) {
                char ck = in.charAt(k);
                if (ck == ';') {
                    semi = k;
                    break;
                }
                /* 换行 / 空白 / 非实体名字符 → 不是实体 */
                if (ck == '\n' || ck == '\r' || ck == ' '
                        || ck == '\t' || ck == '<' || ck == '>'
                        || ck == '&' || ck == '"' || ck == '\'') {
                    break;
                }
                /* 实体名只允许字母、数字、# */
                if (!(Character.isLetterOrDigit(ck) || ck == '#')) {
                    break;
                }
            }
            if (semi < 0) {
                out.append(c);
                i++;
                continue;
            }
            java.lang.String ent = in.substring(i + 1, semi);
            java.lang.String rep = null;
            if (ent.startsWith("#x") || ent.startsWith("#X")) {
                try {
                    rep = new java.lang.String(
                            java.lang.Character.toChars(
                                    java.lang.Integer.parseInt(ent.substring(2), 16)));
                } catch (Throwable ignored) {
                }
            } else if (ent.startsWith("#")) {
                try {
                    rep = new java.lang.String(
                            java.lang.Character.toChars(
                                    java.lang.Integer.parseInt(ent.substring(1))));
                } catch (Throwable ignored) {
                }
            } else {
                java.lang.String k = ent.toLowerCase(java.util.Locale.US);
                if ("amp".equals(k)) rep = "&";
                else if ("lt".equals(k)) rep = "<";
                else if ("gt".equals(k)) rep = ">";
                else if ("quot".equals(k)) rep = "\"";
                else if ("apos".equals(k)) rep = "'";
                else if ("nbsp".equals(k)) rep = " ";
                else if ("ensp".equals(k)) rep = " ";
                else if ("emsp".equals(k)) rep = " ";
                else if ("middot".equals(k)) rep = "·";
                else if ("hellip".equals(k)) rep = "…";
                else if ("mdash".equals(k)) rep = "—";
                else if ("ndash".equals(k)) rep = "–";
                else if ("ldquo".equals(k)) rep = "“";
                else if ("rdquo".equals(k)) rep = "”";
                else if ("lsquo".equals(k)) rep = "‘";
                else if ("rsquo".equals(k)) rep = "’";
                else if ("times".equals(k)) rep = "×";
                else if ("divide".equals(k)) rep = "÷";
                else if ("yen".equals(k)) rep = "¥";
                else if ("copy".equals(k)) rep = "©";
                else if ("reg".equals(k)) rep = "®";
                else if ("trade".equals(k)) rep = "™";
                else if ("deg".equals(k)) rep = "°";
            }
            if (rep != null) {
                out.append(rep);
                i = semi + 1;
            } else {
                out.append(c);
                i++;
            }
        }
        return out.toString();
    }

    private static void buildNoticeDetail(android.content.Context context, android.view.ViewGroup viewGroup) {
        java.lang.String strNoticeStr;
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(context, 20.0f), dp(context, 12.0f), dp(context, 20.0f), dp(context, 12.0f));
        linearLayout.setLayoutParams(rootLp());
        linearLayout.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda222(viewGroup));
        linearLayout.addView(text(context, "←  返回公告", HINT, 14.0f, 8388611));
        viewGroup.addView(linearLayout);
        com.google.gson.JsonObject jsonObject = sNoticeSelected;
        if (jsonObject == null) {
            android.widget.TextView textViewText = text(context, "（无公告数据）", -6643546, 13.0f, 8388611);
            textViewText.setPadding(dp(context, 20.0f), dp(context, 4.0f), 0, 0);
            viewGroup.addView(textViewText, rootLp());
            return;
        }
        java.lang.String strNoticeStr2 = noticeStr(jsonObject, "title");
        java.lang.String strNoticeStr3 = noticeStr(jsonObject, "time");
        java.lang.String strNoticeStr4 = noticeStr(jsonObject, "content");
        if (strNoticeStr2 == null || strNoticeStr2.isEmpty()) {
            strNoticeStr2 = "（无标题）";
        }
        viewGroup.addView(section(context, strNoticeStr2));
        java.lang.StringBuilder sb = new java.lang.StringBuilder("发布时间：");
        if (strNoticeStr3 == null || strNoticeStr3.isEmpty()) {
            strNoticeStr3 = "（时间未知）";
        }
        sb.append(strNoticeStr3);
        android.widget.TextView textViewText2 = text(context, htmlDecode(sb.toString()), -6643546, 13.0f, 8388611);
        textViewText2.setPadding(dp(context, 20.0f), dp(context, 2.0f), 0, 0);
        viewGroup.addView(textViewText2, rootLp());
        boolean zEquals = "plugin".equals(noticeStr(jsonObject, "type"));
        if (strNoticeStr4 == null || strNoticeStr4.isEmpty()) {
            strNoticeStr4 = "（无正文）";
        }
        if (zEquals && (strNoticeStr = noticeStr(jsonObject, "url")) != null && !strNoticeStr.isEmpty() && !strNoticeStr4.contains(strNoticeStr)) {
            strNoticeStr4 = strNoticeStr4 + "\n" + strNoticeStr;
        }
        /*
         * 公告正文可能带 HTML 实体（&amp; &lt; &gt; &quot; &nbsp; 及数字实体），
         * 直接 setText 会原样显示 "&amp;" 这类字符。
         * 这里统一解码为可读文本。
         */
        android.widget.TextView textViewText3 = text(context,
                htmlDecode(strNoticeStr4), TITLE, 14.0f, 8388611);
        textViewText3.setPadding(dp(context, 20.0f), dp(context, 12.0f), dp(context, 20.0f), 0);
        if (zEquals) {
            sPluginNoticeTexts.add(textViewText3);
        }
        textViewText3.setTextIsSelectable(true);
        textViewText3.setLongClickable(true);
        /*
         * 先 attachLongPressCopy（内部会 linkify 并设置链接可点的 MovementMethod），
         * 再 makeSelectable 统一收口。
         * 由于 LinkClickMovementMethod 已改为「不消费触摸」，
         * 两者叠加不会互相破坏：链接可点、文字可选、光标可拖。
         */
        attachLongPressCopy(textViewText3);
        makeSelectable(textViewText3);
        viewGroup.addView(textViewText3, rootLp());
        if ("update".equals(noticeStr(jsonObject, "type"))) {
            java.lang.String strNoticeStr5 = noticeStr(jsonObject, com.sun.mail.imap.IMAPStore.ID_VERSION);
            java.lang.String strNoticeStr6 = noticeStr(jsonObject, "url");
            if (!isUpdateAvailable(context, strNoticeStr5) || strNoticeStr6 == null || strNoticeStr6.isEmpty()) {
                return;
            }
            makeGroupGap(viewGroup);
            java.lang.StringBuilder sb2 = new java.lang.StringBuilder("发现新版本：");
            sb2.append(strNoticeStr5.isEmpty() ? "" : strNoticeStr5);
            android.widget.TextView textViewText4 = text(context, sb2.toString(), -6643546, 13.0f, 8388611);
            textViewText4.setPadding(dp(context, 20.0f), dp(context, 6.0f), 0, dp(context, 4.0f));
            viewGroup.addView(textViewText4, rootLp());
            android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
            gradientDrawable.setColor(-1739917);
            gradientDrawable.setCornerRadius(dpLite(22.0f));
            android.widget.TextView textViewText5 = text(context, "下载并更新", -1, 15.0f, 17);
            textViewText5.setBackground(gradientDrawable);
            textViewText5.setPadding(0, dp(context, 12.0f), 0, dp(context, 12.0f));
            textViewText5.setGravity(17);
            android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
            layoutParamsRootLp.leftMargin = dp(context, 20.0f);
            layoutParamsRootLp.rightMargin = dp(context, 20.0f);
            textViewText5.setLayoutParams(layoutParamsRootLp);
            textViewText5.setClickable(true);
            textViewText5.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda223(context, strNoticeStr6, strNoticeStr5));
            viewGroup.addView(textViewText5, layoutParamsRootLp);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void handlePluginNoticeLink(android.content.Context context, java.lang.String str) {
        if (context == null) {
            return;
        }
        java.lang.String strTrim = str == null ? "" : str.trim();
        if (strTrim.isEmpty()) {
            return;
        }
        if (!strTrim.matches("(?i)^[a-z][a-z0-9+.\\-]*:.*")) {
            toast(context, "插件链接无效：" + strTrim);
        } else {
            java.io.File file = new java.io.File(pluginDir(context), pluginFileNameFromUrl(strTrim));
            if (file.exists() && file.length() > 0) {
                confirmImportPlugin(context, file);
            } else {
                downloadPluginForNotice(context, strTrim, file);
            }
        }
    }

    private static java.lang.String pluginFileNameFromUrl(java.lang.String str) {
        java.lang.String strValueOf;
        try {
            strValueOf = java.lang.String.valueOf(android.net.Uri.parse(str).getLastPathSegment());
        } catch (java.lang.Throwable unused) {
            strValueOf = "";
        }
        if (strValueOf.isEmpty() || "null".equals(strValueOf)) {
            strValueOf = "plugin_" + java.lang.System.currentTimeMillis() + ".js";
        }
        java.lang.String strReplaceAll = strValueOf.replaceAll("[\\\\/:*?\"<>|]", "_");
        if (strReplaceAll.toLowerCase().endsWith(".js")) {
            return strReplaceAll;
        }
        return strReplaceAll + ".js";
    }

    private static void downloadPluginForNotice(android.content.Context context, java.lang.String str, java.io.File file) {
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        int iDp = dp(context, 20.0f);
        linearLayout.setPadding(iDp, iDp, iDp, 0);
        linearLayout.addView(text(context, "正在下载插件…", TITLE, 14.0f, 8388611), rootLp());
        android.widget.ProgressBar progressBar = new android.widget.ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.topMargin = dp(context, 10.0f);
        progressBar.setLayoutParams(layoutParamsRootLp);
        linearLayout.addView(progressBar, layoutParamsRootLp);
        android.widget.TextView textViewText = text(context, "准备下载…", -6643546, 12.0f, 8388611);
        textViewText.setPadding(0, dp(context, 6.0f), 0, dp(context, 16.0f));
        linearLayout.addView(textViewText, rootLp());
        android.app.AlertDialog alertDialogCreate = new android.app.AlertDialog.Builder(context).setView(linearLayout).setCancelable(false).create();
        try {
            alertDialogCreate.show();
        } catch (java.lang.Throwable thRethrow3) {
            com.tencent.qqlitepro.util.Log.w("插件下载进度弹窗失败: " + thRethrow3);
        }
        new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda171(file, str, progressBar, textViewText, alertDialogCreate, context), "plugin-notice-download").start();
    }

    static /* synthetic */ void lambda$downloadPluginForNotice$80(java.io.File file, java.lang.String str, android.widget.ProgressBar progressBar, android.widget.TextView textView, android.app.AlertDialog alertDialog, android.content.Context context) {
        java.net.HttpURLConnection httpURLConnection;
        java.io.File file2 = null;
        try {
            java.io.File parentFile = file.getParentFile();
            if (parentFile != null && !parentFile.isDirectory()) {
                parentFile.mkdirs();
            }
            java.io.File file3 = new java.io.File(parentFile, file.getName() + ".tmp");
            try {
                httpURLConnection = (java.net.HttpURLConnection) new java.net.URL(str).openConnection();
                try {
                    httpURLConnection.setRequestMethod("GET");
                    httpURLConnection.setConnectTimeout(15000);
                    httpURLConnection.setReadTimeout(30000);
                    httpURLConnection.setInstanceFollowRedirects(true);
                    httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36");
                    httpURLConnection.connect();
                    int responseCode = httpURLConnection.getResponseCode();
                    if (responseCode != 200) {
                        throw new java.lang.RuntimeException("HTTP " + responseCode);
                    }
                    long contentLength = httpURLConnection.getContentLength();
                    java.io.InputStream inputStream = httpURLConnection.getInputStream();
                    java.io.FileOutputStream fileOutputStream = new java.io.FileOutputStream(file3);
                    byte[] bArr = new byte[8192];
                    long j = 0;
                    while (true) {
                        int i = inputStream.read(bArr);
                        if (i <= 0) {
                            break;
                        }
                        fileOutputStream.write(bArr, 0, i);
                        long j2 = j + ((long) i);
                        new android.os.Handler(android.os.Looper.getMainLooper()).post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda207(contentLength, progressBar, j2, textView));
                        j = j2;
                        contentLength = contentLength;
                        bArr = bArr;
                    }
                    fileOutputStream.flush();
                    fileOutputStream.close();
                    inputStream.close();
                    if (!file3.exists() || file3.length() <= 0) {
                        throw new java.lang.RuntimeException("下载内容为空");
                    }
                    if (file.exists()) {
                        file.delete();
                    }
                    if (!file3.renameTo(file)) {
                        throw new java.lang.RuntimeException("写入插件文件失败");
                    }
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda208(alertDialog, context, file));
                    if (httpURLConnection == null) {
                    }
                } catch (java.lang.Throwable thRethrow3) {
                    file2 = file3;
                    if (file2 != null) {
                        try {
                            file2.delete();
                        } finally {
                            if (httpURLConnection != null) {
                                try {
                                    httpURLConnection.disconnect();
                                } catch (java.lang.Throwable unused) {
                                }
                            }
                        }
                    }
                    com.tencent.qqlitepro.util.Log.w("插件下载失败: " + thRethrow3);
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda209(alertDialog, context, thRethrow3));
                }
            } catch (java.lang.Throwable th2) {
                java.lang.Throwable thRethrow4 = th2;
                httpURLConnection = null;
            }
        } catch (java.lang.Throwable th3) {
            java.lang.Throwable thRethrow5 = th3;
            httpURLConnection = null;
        }
    }

    static /* synthetic */ void lambda$downloadPluginForNotice$77(long j, android.widget.ProgressBar progressBar, long j2, android.widget.TextView textView) {
        if (j > 0) {
            long j3 = 100 * j2;
            try {
                progressBar.setProgress((int) (j3 / j));
                textView.setText("正在下载… " + (j3 / j) + "%  (" + humanSize(j2) + " / " + humanSize(j) + ")");
                return;
            } catch (java.lang.Throwable unused) {
                return;
            }
        }
        textView.setText("正在下载…  " + humanSize(j2));
    }

    static /* synthetic */ void lambda$downloadPluginForNotice$78(android.app.AlertDialog alertDialog, android.content.Context context, java.io.File file) {
        try {
            alertDialog.dismiss();
        } catch (java.lang.Throwable unused) {
        }
        confirmImportPlugin(context, file);
    }

    static /* synthetic */ void lambda$downloadPluginForNotice$79(android.app.AlertDialog alertDialog, android.content.Context context, java.lang.Throwable thRethrow5) {
        try {
            alertDialog.dismiss();
        } catch (java.lang.Throwable unused) {
        }
        toast(context, "插件下载失败：" + thRethrow5);
    }

    /**
     * 插件导入详情页。
     *
     * 替代原来的 AlertDialog 简易确认框：现在展示插件名/版本/介绍/文件大小/设置项数量，
     * 底部提供「导入」「取消」两个按钮，风格与模块其它页面一致（ScrollableCard）。
     */
    private static void confirmImportPlugin(final android.content.Context context, final java.io.File file) {
        try {
            // 解析插件元信息（放到后台，避免解析大文件卡住 UI）
            final com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo[] holder = new com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo[1];
            try {
                holder[0] = parsePlugin(readTextFile(file));
            } catch (java.lang.Throwable ignored) {
            }
            final com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo info = holder[0];
            showPluginImportPage(context, file, info);
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("插件导入页打开失败: " + th);
        }
    }

    /** 插件导入详情界面 */
    private static void showPluginImportPage(final android.content.Context context, final java.io.File file,
                                             final com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo info) {
        if (context == null || file == null) {
            return;
        }
        android.widget.LinearLayout root = new android.widget.LinearLayout(context);
        root.setOrientation(1);
        int pad = dp(context, 18.0f);
        root.setPadding(pad, dp(context, 14.0f), pad, dp(context, 16.0f));

        // 标题
        root.addView(text(context, "导入插件", TITLE, 17.0f, 3), rootLp());

        // 插件卡片
        android.widget.LinearLayout card = new android.widget.LinearLayout(context);
        card.setOrientation(1);
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(-14013129);
        bg.setCornerRadius(dpLite(12.0f));
        card.setBackground(bg);
        card.setPadding(dp(context, 14.0f), dp(context, 12.0f), dp(context, 14.0f), dp(context, 12.0f));
        android.widget.LinearLayout.LayoutParams cardLp = rootLp();
        cardLp.topMargin = dp(context, 12.0f);
        card.setLayoutParams(cardLp);

        java.lang.String name = (info != null && info.name != null && !info.name.trim().isEmpty())
                ? info.name.trim() : file.getName();
        java.lang.String version = (info != null && info.version != null && !info.version.trim().isEmpty())
                ? info.version.trim() : "未知";
        java.lang.String desc = (info != null && info.desc != null) ? info.desc.trim() : "";

        card.addView(text(context, name, TITLE, 16.0f, 3), rootLp());
        card.addView(text(context, "版本：v" + version, SUB, 12.5f, 3), withTop(context, 6.0f));

        // 介绍
        if (!desc.isEmpty()) {
            android.widget.TextView descView = text(context, desc, SUB, 13.0f, 3);
            descView.setLineSpacing(dp(context, 3.0f), 1.0f);
            card.addView(descView, withTop(context, 10.0f));
        }

        // 元信息
        java.lang.StringBuilder meta = new java.lang.StringBuilder();
        meta.append("• 文件：").append(file.getName()).append('\n');
        meta.append("• 大小：").append(humanSize(file.length())).append('\n');
        if (info != null) {
            int cnt = info.settings == null ? 0 : info.settings.size();
            meta.append("• 设置项：").append(cnt).append(" 个").append('\n');
            meta.append("• 自定义设置：").append(info.hasSettings ? "支持" : "不支持");
        } else {
            meta.append("• 无法解析插件头信息");
        }
        android.widget.TextView metaView = text(context, meta.toString(), HINT, 12.5f, 3);
        metaView.setLineSpacing(dp(context, 4.0f), 1.0f);
        card.addView(metaView, withTop(context, 10.0f));

        root.addView(card, rootLp());

        // 说明
        android.widget.TextView tip = text(context, "导入后将重启 QQMax 使其生效。", HINT, 12.0f, 3);
        tip.setLineSpacing(dp(context, 3.0f), 1.0f);
        root.addView(tip, withTop(context, 12.0f));

        // 按钮区
        android.widget.LinearLayout btnRow = new android.widget.LinearLayout(context);
        btnRow.setOrientation(1);
        android.widget.LinearLayout.LayoutParams btnLp = rootLp();
        btnLp.topMargin = dp(context, 14.0f);
        btnRow.setLayoutParams(btnLp);

        android.view.View importBtn = saveButton(context, "导入", new java.lang.Runnable() {
            @Override
            public void run() {
                try {
                    dismissTopDialog(context);
                } catch (java.lang.Throwable ignored) {
                }
                importPluginFile(context, file);
            }
        });
        btnRow.addView(importBtn);
        root.addView(btnRow, btnLp);

        // 取消
        android.widget.TextView cancel = text(context, "取消", ACCENT, 14.0f, 17);
        cancel.setPadding(0, dp(context, 12.0f), 0, dp(context, 8.0f));
        cancel.setClickable(true);
        cancel.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                try {
                    dismissTopDialog(context);
                } catch (java.lang.Throwable ignored) {
                }
            }
        });
        root.addView(cancel, rootLp());

        showAsDialog(context, root);
    }

    /** 关闭最近弹出的对话框（导入页用） */
    private static void dismissTopDialog(android.content.Context context) {
        android.app.Dialog d = sLastDialog;
        sLastDialog = null;
        if (d != null) {
            try {
                d.dismiss();
            } catch (java.lang.Throwable ignored) {
            }
        }
    }

    private static volatile android.app.Dialog sLastDialog;

    /** 以「卡片式对话框」呈现（非系统 AlertDialog，风格与模块一致） */
    private static void showAsDialog(android.content.Context context, android.view.View content) {
        try {
            android.app.Dialog dialog = new android.app.Dialog(context, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar);
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }
            com.tencent.qqlitepro.hook.SettingsInjector.ScrollableCard card =
                    new com.tencent.qqlitepro.hook.SettingsInjector.ScrollableCard(context, content);
            card.setPadding(0, dp(context, 12.0f), 0, dp(context, 12.0f));
            dialog.setContentView(card);
            if (dialog.getWindow() != null) {
                android.view.WindowManager.LayoutParams attrs = dialog.getWindow().getAttributes();
                attrs.width = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.94f);
                dialog.getWindow().setAttributes(attrs);
            }
            dialog.setCanceledOnTouchOutside(true);
            dialog.show();
            sLastDialog = dialog;
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("展示插件导入页失败: " + th);
        }
    }

    private static android.widget.LinearLayout.LayoutParams withTop(android.content.Context context, float f) {
        android.widget.LinearLayout.LayoutParams lp = rootLp();
        lp.topMargin = dp(context, f);
        return lp;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void importPluginFile(android.content.Context context, java.io.File file) {
        new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda91(file, new android.os.Handler(android.os.Looper.getMainLooper()), context), "plugin-notice-import").start();
    }

    static /* synthetic */ void lambda$importPluginFile$85(java.io.File file, android.os.Handler handler, android.content.Context context) {
        try {
            com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo plugin = parsePlugin(readTextFile(file));
            if (plugin == null) {
                handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda72(context));
            } else {
                removeDupPlugins(pluginDir(context), plugin.name, file.getName());
                handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda73(context, file.getName(), plugin));
            }
        } catch (java.lang.Throwable thRethrow5) {
            handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda74(context, thRethrow5));
        }
    }

    static /* synthetic */ void lambda$importPluginFile$83(android.content.Context context, java.lang.String str, com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo pluginInfo) {
        com.tencent.qqlitepro.util.Config.setPluginEnabled(context, str, true);
        renderPluginList(context);
        appendLog(sPluginLog, "[公告导入] 已导入并默认开启: " + pluginInfo.name + " (v" + pluginInfo.version + ")");
        reloadPluginAndRestart(context);
    }

    private static java.io.File audioDir(android.content.Context context) {
        // 路径修复：改用 Storage 解析可写目录，避免 Android 10+ 上 mkdirs 失败导致后续 ENOENT
        java.io.File file = com.tencent.qqlitepro.util.Storage.dir(context, "");
        if (!com.tencent.qqlitepro.util.Storage.ensureWritable(file)) {
            com.tencent.qqlitepro.util.Log.w("创建音频目录失败: " + file.getAbsolutePath());
        }
        return file;
    }

    private static boolean isAudioFile(java.lang.String str) {
        if (str == null) {
            return false;
        }
        java.lang.String lowerCase = str.toLowerCase();
        for (java.lang.String str2 : AUDIO_EXTS) {
            if (lowerCase.endsWith(str2)) {
                return true;
            }
        }
        return false;
    }

    private static java.util.List<java.io.File> listAudioFiles(android.content.Context context) {
        java.util.ArrayList arrayList = new java.util.ArrayList();
        try {
            java.io.File[] fileArrListFiles = audioDir(context).listFiles();
            if (fileArrListFiles == null) {
                return arrayList;
            }
            for (java.io.File file : fileArrListFiles) {
                if (file.isFile() && isAudioFile(file.getName())) {
                    arrayList.add(file);
                }
            }
            arrayList.sort(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda218());
        } catch (java.lang.Throwable thRethrow5) {
            com.tencent.qqlitepro.util.Log.w("扫描音频目录失败: " + thRethrow5);
        }
        return arrayList;
    }

    private static java.lang.String humanSize(long j) {
        if (j >= 1024) {
            return j < 1048576 ? java.lang.String.format(java.util.Locale.US, "%.1f KB", java.lang.Double.valueOf(j / 1024.0d)) : java.lang.String.format(java.util.Locale.US, "%.1f MB", java.lang.Double.valueOf((j / 1024.0d) / 1024.0d));
        }
        return j + " B";
    }

    private static void hookActivityResult(java.lang.Class<?> cls, java.lang.ClassLoader classLoader) {
        java.lang.reflect.Method method;
        try {
            int i = 0;
            java.lang.reflect.Method[] declaredMethods = java.lang.Class.forName("android.app.Activity", false, classLoader).getDeclaredMethods();
            int length = declaredMethods.length;
            while (true) {
                if (i >= length) {
                    method = null;
                    break;
                }
                method = declaredMethods[i];
                if (method.getName().equals("onActivityResult")) {
                    break;
                } else {
                    i++;
                }
            }
            if (method == null) {
                return;
            }
            de.robv.android.xposed.XposedBridge.hookMethod(method, new com.tencent.qqlitepro.hook.SettingsInjector.AnonymousClass9());
            com.tencent.qqlitepro.util.Log.i("已拦截宿主 onActivityResult 接收文件选择结果");
        } catch (java.lang.Throwable thRethrow5) {
            com.tencent.qqlitepro.util.Log.w("hook onActivityResult 失败: " + thRethrow5);
        }
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.hook.SettingsInjector$9, reason: invalid class name */
    static class AnonymousClass9 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass9() {
        }

        protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                java.lang.Object obj = methodHookParam.thisObject;
                if (obj instanceof android.app.Activity) {
                    int iIntValue = 0;
                    int iIntValue2 = (methodHookParam.args == null || methodHookParam.args.length <= 0 || !(methodHookParam.args[0] instanceof java.lang.Integer)) ? -1 : ((java.lang.Integer) methodHookParam.args[0]).intValue();
                    if (iIntValue2 == com.tencent.qqlitepro.hook.SettingsInjector.REQ_FILE_PICK || iIntValue2 == com.tencent.qqlitepro.hook.SettingsInjector.REQ_DIR_PICK || iIntValue2 == com.tencent.qqlitepro.hook.SettingsInjector.REQ_PLUGIN_PICK || iIntValue2 == com.tencent.qqlitepro.hook.SettingsInjector.REQ_MAIL_ATTACH || iIntValue2 == com.tencent.qqlitepro.hook.SettingsInjector.REQ_MAIL_IMAGE || iIntValue2 == com.tencent.qqlitepro.hook.SettingsInjector.REQ_MAIL_BG) {
                        if (methodHookParam.args.length > 1 && (methodHookParam.args[1] instanceof java.lang.Integer)) {
                            iIntValue = ((java.lang.Integer) methodHookParam.args[1]).intValue();
                        }
                        java.lang.Object obj2 = methodHookParam.args.length > 2 ? methodHookParam.args[2] : null;
                        if (iIntValue == -1 && (obj2 instanceof android.content.Intent)) {
                            android.net.Uri uriPickUriFromIntent = com.tencent.qqlitepro.hook.SettingsInjector.pickUriFromIntent((android.content.Intent) obj2);
                            if (uriPickUriFromIntent == null) {
                                com.tencent.qqlitepro.util.Log.w("选择器回传缺少 Uri req=" + iIntValue2);
                                return;
                            }
                            com.tencent.qqlitepro.util.Log.i("收到选择器回传 req=" + iIntValue2 + " uri=" + uriPickUriFromIntent);
                            android.app.Activity activity = obj instanceof android.app.Activity ? (android.app.Activity) obj : null;
                            if (iIntValue2 == com.tencent.qqlitepro.hook.SettingsInjector.REQ_DIR_PICK) {
                                com.tencent.qqlitepro.hook.SettingsInjector.handleDirPicked(activity, uriPickUriFromIntent);
                                return;
                            }
                            if (iIntValue2 == com.tencent.qqlitepro.hook.SettingsInjector.REQ_MEDIA_DIR_PICK) {
                                com.tencent.qqlitepro.hook.SettingsInjector.handleMediaDirPicked(activity, uriPickUriFromIntent, sPickKind);
                                return;
                            }
                            if (iIntValue2 == com.tencent.qqlitepro.hook.SettingsInjector.REQ_PLUGIN_PICK) {
                                com.tencent.qqlitepro.hook.SettingsInjector.handlePluginPicked(activity, uriPickUriFromIntent);
                                return;
                            }
                            if (iIntValue2 != com.tencent.qqlitepro.hook.SettingsInjector.REQ_MAIL_ATTACH && iIntValue2 != com.tencent.qqlitepro.hook.SettingsInjector.REQ_MAIL_IMAGE) {
                                if (iIntValue2 == com.tencent.qqlitepro.hook.SettingsInjector.REQ_MAIL_BG) {
                                    com.tencent.qqlitepro.hook.SettingsInjector.handleMailBgPicked(activity, uriPickUriFromIntent);
                                    return;
                                } else {
                                    com.tencent.qqlitepro.hook.SettingsInjector.handleFilePicked(activity, uriPickUriFromIntent);
                                    return;
                                }
                            }
                            com.tencent.qqlitepro.hook.SettingsInjector.handleMailPicked(activity, uriPickUriFromIntent, iIntValue2);
                            return;
                        }
                        com.tencent.qqlitepro.util.Log.w("选择器回传异常 req=" + iIntValue2 + " res=" + iIntValue + " data=" + obj2);
                    }
                }
            } catch (java.lang.Throwable thRethrow5) {
                com.tencent.qqlitepro.util.Log.w("解析文件选择结果失败: " + thRethrow5);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static android.net.Uri pickUriFromIntent(android.content.Intent intent) {
        android.net.Uri uri;
        if (intent == null) {
            return null;
        }
        try {
            android.net.Uri data = intent.getData();
            if (data != null) {
                return data;
            }
        } catch (java.lang.Throwable unused) {
        }
        try {
            android.content.ClipData clipData = intent.getClipData();
            if (clipData != null && clipData.getItemCount() > 0 && (uri = clipData.getItemAt(0).getUri()) != null) {
                return uri;
            }
        } catch (java.lang.Throwable unused2) {
        }
        try {
            android.os.Parcelable parcelableExtra = intent.getParcelableExtra("android.intent.extra.STREAM");
            if (parcelableExtra instanceof android.net.Uri) {
                return (android.net.Uri) parcelableExtra;
            }
            if (parcelableExtra instanceof java.util.ArrayList) {
                java.util.List list = (java.util.List) parcelableExtra;
                if (!list.isEmpty() && (list.get(0) instanceof android.net.Uri)) {
                    return (android.net.Uri) list.get(0);
                }
            }
            return null;
        } catch (java.lang.Throwable unused3) {
        }
        return null;
    }

    private static void buildFileSend(android.content.Context context, android.view.ViewGroup viewGroup) {
        viewGroup.addView(backRow(context));
        viewGroup.addView(section(context, "发送文件"));
        sFileLog = null;
        if (context instanceof android.app.Activity) {
            sFileHost = (android.app.Activity) context;
        }
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(SURFACE_CONTAINER);
        gradientDrawable.setCornerRadius(dpLite(14.0f));
        linearLayout.setBackground(gradientDrawable);
        linearLayout.setPadding(dp(context, 12.0f), dp(context, 14.0f), dp(context, 12.0f), dp(context, 14.0f));
        linearLayout.setLayoutParams(rootLp());
        android.widget.TextView textViewText = text(context, "尚未选择文件（可发送任意格式）", -6643546, 13.0f, 8388611);
        linearLayout.addView(textViewText, rootLp());
        viewGroup.addView(linearLayout);
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "选择文件", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda61()));
        makeGroupGap(viewGroup);
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(1);
        android.graphics.drawable.GradientDrawable gradientDrawable2 = new android.graphics.drawable.GradientDrawable();
        gradientDrawable2.setShape(0);
        gradientDrawable2.setColor(SURFACE_CONTAINER);
        gradientDrawable2.setCornerRadius(dpLite(14.0f));
        linearLayout2.setBackground(gradientDrawable2);
        linearLayout2.setPadding(dp(context, 12.0f), dp(context, 14.0f), dp(context, 12.0f), dp(context, 14.0f));
        linearLayout2.setLayoutParams(rootLp());
        android.widget.TextView textViewText2 = text(context, "尚未选择会话", -6643546, 13.0f, 8388611);
        linearLayout2.addView(textViewText2, rootLp());
        viewGroup.addView(linearLayout2);
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "选择会话", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda62(context, textViewText2)));
        makeGroupGap(viewGroup);
        android.widget.LinearLayout linearLayout3 = new android.widget.LinearLayout(context);
        linearLayout3.setOrientation(1);
        android.graphics.drawable.GradientDrawable gradientDrawable3 = new android.graphics.drawable.GradientDrawable();
        gradientDrawable3.setShape(0);
        gradientDrawable3.setColor(SURFACE_CONTAINER);
        gradientDrawable3.setCornerRadius(dpLite(14.0f));
        linearLayout3.setBackground(gradientDrawable3);
        linearLayout3.setPadding(dp(context, 12.0f), dp(context, 14.0f), dp(context, 12.0f), dp(context, 10.0f));
        linearLayout3.setLayoutParams(rootLp());
        viewGroup.addView(linearLayout3);
        linearLayout3.addView(text(context, "发送传输模式", TITLE, 14.0f, 8388611), rootLp());
        int[] iArr = {com.tencent.qqlitepro.util.Config.sendMode(context)};
        android.widget.TextView textViewText3 = text(context, "", -6643546, 12.0f, 8388611);
        textViewText3.setPadding(0, dp(context, 2.0f), 0, dp(context, 6.0f));
        linearLayout3.addView(textViewText3, rootLp());
        java.util.ArrayList arrayList = new java.util.ArrayList();
        com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda63 settingsInjector$$ExternalSyntheticLambda63 = new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda63(iArr, textViewText3, arrayList);
        android.widget.LinearLayout.LayoutParams layoutParams = new android.widget.LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(context, 2.0f);
        com.tencent.qqlitepro.hook.SettingsInjector.RenderModeRow renderModeRow = new com.tencent.qqlitepro.hook.SettingsInjector.RenderModeRow(context, "伪图片", 0, linearLayout3, iArr, arrayList, textViewText3, settingsInjector$$ExternalSyntheticLambda63);
        com.tencent.qqlitepro.hook.SettingsInjector.RenderModeRow renderModeRow2 = new com.tencent.qqlitepro.hook.SettingsInjector.RenderModeRow(context, "伪语音", 1, linearLayout3, iArr, arrayList, textViewText3, settingsInjector$$ExternalSyntheticLambda63);
        linearLayout3.addView(renderModeRow.row, layoutParams);
        linearLayout3.addView(renderModeRow2.row, layoutParams);
        settingsInjector$$ExternalSyntheticLambda63.run();
        makeGroupGap(viewGroup);
        makeGroupGap(viewGroup);
        viewGroup.addView(switchRow(context, "允许文件分片发送", "超大文件自动分片发送", com.tencent.qqlitepro.util.Config.shardEnabled(context), new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda64(context)));
        makeGroupGap(viewGroup);
        makeGroupGap(viewGroup);
        android.widget.LinearLayout linearLayout4 = new android.widget.LinearLayout(context);
        linearLayout4.setOrientation(0);
        linearLayout4.setGravity(16);
        linearLayout4.setLayoutParams(rootLp());
        android.widget.TextView textViewText4 = text(context, "取消", BTN_TEXT, 15.0f, 17);
        android.graphics.drawable.GradientDrawable gradientDrawable4 = new android.graphics.drawable.GradientDrawable();
        gradientDrawable4.setShape(0);
        gradientDrawable4.setColor(BTN_FILL);
        gradientDrawable4.setCornerRadius(dpLite(14.0f));
        textViewText4.setBackground(gradientDrawable4);
        textViewText4.setPadding(dp(context, 16.0f), dp(context, 13.0f), dp(context, 16.0f), dp(context, 13.0f));
        android.widget.LinearLayout.LayoutParams layoutParams2 = new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams2.rightMargin = dp(context, 6.0f);
        textViewText4.setLayoutParams(layoutParams2);
        textViewText4.setClickable(true);
        textViewText4.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda65());
        linearLayout4.addView(textViewText4);
        android.widget.TextView textViewText5 = text(context, "发送", BTN_TEXT, 15.0f, 17);
        android.graphics.drawable.GradientDrawable gradientDrawable5 = new android.graphics.drawable.GradientDrawable();
        gradientDrawable5.setShape(0);
        gradientDrawable5.setColor(-14721222);
        gradientDrawable5.setCornerRadius(dpLite(14.0f));
        textViewText5.setBackground(gradientDrawable5);
        textViewText5.setPadding(dp(context, 16.0f), dp(context, 13.0f), dp(context, 16.0f), dp(context, 13.0f));
        android.widget.LinearLayout.LayoutParams layoutParams3 = new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams3.leftMargin = dp(context, 6.0f);
        textViewText5.setLayoutParams(layoutParams3);
        textViewText5.setClickable(true);
        textViewText5.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda66(context));
        linearLayout4.addView(textViewText5);
        viewGroup.addView(linearLayout4);
        sFileUiRefresh = new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda67(textViewText);
        makeGroupGap(viewGroup);
        android.widget.LinearLayout linearLayout5 = new android.widget.LinearLayout(context);
        linearLayout5.setOrientation(1);
        android.graphics.drawable.GradientDrawable gradientDrawable6 = new android.graphics.drawable.GradientDrawable();
        gradientDrawable6.setShape(0);
        gradientDrawable6.setColor(-15461356);
        gradientDrawable6.setCornerRadius(dpLite(12.0f));
        gradientDrawable6.setStroke(1, -13743516);
        linearLayout5.setBackground(gradientDrawable6);
        linearLayout5.setPadding(dp(context, 4.0f), dp(context, 8.0f), dp(context, 4.0f), dp(context, 6.0f));
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.leftMargin = dp(context, 12.0f);
        layoutParamsRootLp.rightMargin = dp(context, 12.0f);
        linearLayout5.setLayoutParams(layoutParamsRootLp);
        android.widget.ScrollView scrollView = new android.widget.ScrollView(context);
        scrollView.setLayoutParams(new android.widget.LinearLayout.LayoutParams(-1, dp(context, 200.0f)));
        android.widget.LinearLayout linearLayout6 = new android.widget.LinearLayout(context);
        linearLayout6.setOrientation(1);
        linearLayout6.setPadding(dp(context, 8.0f), dp(context, 4.0f), dp(context, 8.0f), dp(context, 4.0f));
        scrollView.addView(linearLayout6, rootLp());
        android.widget.TextView textViewText6 = text(context, "", -7288592, 12.0f, 8388611);
        sFileLog = textViewText6;
        textViewText6.setPadding(dp(context, 8.0f), dp(context, 4.0f), dp(context, 8.0f), dp(context, 4.0f));
        makeSelectable(sFileLog, false);   /* 纯日志：不显示选择手柄 */
        linearLayout6.addView(sFileLog, rootLp());
        linearLayout5.addView(scrollView, rootLp());
        addLogTitleRow(context, linearLayout5, "运行日志", sFileLog);
        viewGroup.addView(linearLayout5);
        appendLog(sFileLog, "请先点击“选择文件”选择要发送的文件");
    }

    static /* synthetic */ void lambda$buildFileSend$89(android.content.Context context, android.widget.TextView textView) {
        restoreReplySelection("");
        showSessionPicker(context, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda23(textView, context));
    }

    static /* synthetic */ void lambda$buildFileSend$88(android.widget.TextView textView, android.content.Context context) {
        textView.setText(buildPeersString().isEmpty() ? "不选会话" : buildPeersString());
        android.widget.TextView textView2 = sFileLog;
        java.lang.StringBuilder sb = new java.lang.StringBuilder("[会话] 已选 ");
        java.util.Set<java.lang.String> set = sSelectedKeys;
        sb.append(set.size());
        sb.append(" 个会话");
        appendLog(textView2, sb.toString());
        toast(context, "已选择 " + set.size() + " 个会话");
    }

    static /* synthetic */ void lambda$buildFileSend$90(int[] iArr, android.widget.TextView textView, java.util.ArrayList arrayList) {
        int i = iArr[0];
        textView.setText(i == 0 ? "默认：伪图片（文件装入合法PNG中走图片通道，原图上传）" : "伪语音（文件装入带魔数头的 .amr 走语音通道）");
        int i2 = 0;
        while (i2 < arrayList.size()) {
            boolean z = (i2 == 0 ? 0 : 1) == i;
            android.widget.TextView textView2 = (android.widget.TextView) arrayList.get(i2);
            textView2.setText(z ? "◉" : "○");
            textView2.setTextColor(z ? -13734992 : -7694426);
            i2++;
        }
    }

    static /* synthetic */ void lambda$buildFileSend$92(android.view.View view) {
        sFileChosen = null;
        sFileMd5 = null;
        appendLog(sFileLog, "[取消] 已清空当前选择");
        java.lang.Runnable runnable = sFileUiRefresh;
        if (runnable != null) {
            runnable.run();
        }
    }

    static /* synthetic */ void lambda$buildFileSend$94(android.widget.TextView textView) {
        java.io.File file = sFileChosen;
        if (file == null) {
            textView.setText("尚未选择文件（可发送任意格式）");
            return;
        }
        java.lang.String strFileExt = fileExt(file.getName());
        java.lang.StringBuilder sb = new java.lang.StringBuilder("文件名：");
        sb.append(sFileChosen.getName());
        sb.append("\n格式：");
        sb.append(strFileExt);
        sb.append("\n文件MD5：");
        java.lang.String str = sFileMd5;
        if (str == null) {
            str = "";
        }
        sb.append(str);
        sb.append("\n文件大小：");
        sb.append(humanSize(sFileChosen.length()));
        textView.setText(sb.toString());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void launchFilePicker() {
        android.app.Activity activity = sFileHost;
        if (activity == null) {
            toast(activity, "未获取宿主 Activity，无法调起选择器");
            return;
        }
        try {
            android.content.Intent intent = new android.content.Intent("android.intent.action.GET_CONTENT");
            intent.setType("*/*");
            intent.addCategory("android.intent.category.OPENABLE");
            activity.startActivityForResult(android.content.Intent.createChooser(intent, "选择要发送的文件"), REQ_FILE_PICK);
            appendLog(sFileLog, "[选择] 已调起系统文件选择器");
        } catch (java.lang.Throwable thRethrow5) {
            com.tencent.qqlitepro.util.Log.w("调起文件选择器失败: " + thRethrow5);
            appendLog(sFileLog, "[选择] 失败：" + thRethrow5);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void handleFilePicked(android.app.Activity activity, android.net.Uri uri) {
        if (uri == null) {
            return;
        }
        appendLog(sFileLog, "[选择] 收到文件选择结果");
        new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda129(activity, uri, audioDir(activity != null ? activity : sFileHost)), "file-pick").start();
    }

    static /* synthetic */ void lambda$handleFilePicked$97(android.app.Activity activity, android.net.Uri uri, java.io.File file) {
        java.io.InputStream inputStreamOpenInputStream;
        try {
            java.lang.String strUriDisplayName = uriDisplayName(activity, uri);
            if (strUriDisplayName == null || strUriDisplayName.isEmpty()) {
                strUriDisplayName = "file_" + java.lang.System.currentTimeMillis();
            }
            java.lang.String strReplaceAll = strUriDisplayName.replaceAll("[\\\\\\\\/:*?\"<>|]", "_");
            java.io.File file2 = new java.io.File(file, strReplaceAll);
            java.io.File file3 = new java.io.File(file, strReplaceAll + ".tmp");
            java.security.MessageDigest messageDigest = java.security.MessageDigest.getInstance("MD5");
            if ("file".equals(uri.getScheme())) {
                inputStreamOpenInputStream = new java.io.FileInputStream(new java.io.File(uri.getPath()));
            } else {
                inputStreamOpenInputStream = activity != null ? activity.getContentResolver().openInputStream(uri) : null;
            }
            if (inputStreamOpenInputStream == null) {
                throw new java.lang.RuntimeException("无法读取所选文件(uri)");
            }
            java.io.FileOutputStream fileOutputStream = new java.io.FileOutputStream(file3);
            try {
                byte[] bArr = new byte[8192];
                while (true) {
                    int i = inputStreamOpenInputStream.read(bArr);
                    if (i > 0) {
                        fileOutputStream.write(bArr, 0, i);
                        messageDigest.update(bArr, 0, i);
                    } else {
                        try {
                            break;
                        } catch (java.lang.Throwable unused) {
                        }
                    }
                }
                inputStreamOpenInputStream.close();
                fileOutputStream.flush();
                fileOutputStream.close();
                if (file2.exists()) {
                    file2.delete();
                }
                file3.renameTo(file2);
                java.lang.StringBuilder sb = new java.lang.StringBuilder();
                for (byte b : messageDigest.digest()) {
                    sb.append(java.lang.String.format("%02x", java.lang.Byte.valueOf(b)));
                }
                new android.os.Handler(android.os.Looper.getMainLooper()).post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda140(file2, sb.toString()));
            } catch (java.lang.Throwable thRethrow5) {
                try {
                    inputStreamOpenInputStream.close();
                } catch (java.lang.Throwable unused2) {
                }
                throw thRethrow5;
            }
        } catch (java.lang.Throwable th2) {
            java.lang.String strValueOf = java.lang.String.valueOf(th2);
            com.tencent.qqlitepro.util.Log.w("处理选择文件失败: " + strValueOf);
            new android.os.Handler(android.os.Looper.getMainLooper()).post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda141(strValueOf));
        }
    }

    static /* synthetic */ void lambda$handleFilePicked$95(java.io.File file, java.lang.String str) {
        sFileChosen = file;
        sFileMd5 = str;
        appendLog(sFileLog, "[选择] " + file.getName() + " (" + humanSize(file.length()) + ") MD5=" + str);
        java.lang.Runnable runnable = sFileUiRefresh;
        if (runnable != null) {
            runnable.run();
        }
    }

    private static java.lang.String uriDisplayName(android.content.Context context, android.net.Uri uri) {
        java.lang.String lastPathSegment;
        android.database.Cursor cursorQuery;
        int columnIndex;
        java.lang.String string;
        java.lang.String str = null;
        try {
            if (uri.getScheme() != null && "content".equals(uri.getScheme()) && context != null && (cursorQuery = context.getContentResolver().query(uri, null, null, null, null)) != null) {
                try {
                    if (cursorQuery.moveToFirst()) {
                        for (java.lang.String str2 : cursorQuery.getColumnNames()) {
                            if (("_display_name".equalsIgnoreCase(str2) || "display_name".equalsIgnoreCase(str2)) && (columnIndex = cursorQuery.getColumnIndex(str2)) >= 0 && (string = cursorQuery.getString(columnIndex)) != null && !string.isEmpty()) {
                                str = string;
                                break;
                            }
                        }
                    }
                    cursorQuery.close();
                } catch (java.lang.Throwable thRethrow5) {
                    try {
                        cursorQuery.close();
                    } catch (java.lang.Throwable unused) {
                    }
                    throw thRethrow5;
                }
            }
        } catch (java.lang.Throwable unused2) {
        }
        return ((str == null || str.isEmpty()) && (lastPathSegment = uri.getLastPathSegment()) != null && lastPathSegment.indexOf(46) >= 0) ? lastPathSegment : str;
    }

    private static java.lang.String fileExt(java.lang.String str) {
        if (str == null) {
            return "未知";
        }
        int iLastIndexOf = str.lastIndexOf(46);
        return (iLastIndexOf <= 0 || iLastIndexOf == str.length() + (-1)) ? "无扩展名" : str.substring(iLastIndexOf + 1).toUpperCase(java.util.Locale.US);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void sendFilesToSession(android.content.Context context) {
        java.io.File file = sFileChosen;
        if (file == null || !file.exists()) {
            toast(context, "请先选择文件");
            appendLog(sFileLog, "[发送] 未选择文件");
            return;
        }
        java.util.Set<java.lang.String> set = sSelectedKeys;
        if (set == null || set.isEmpty()) {
            toast(context, "请先选择会话");
            appendLog(sFileLog, "[发送] 未选择会话");
            return;
        }
        if (sFileSending) {
            toast(context, "正在发送中，请勿重复点击");
            return;
        }
        sFileSending = true;
        java.lang.String absolutePath = sFileChosen.getAbsolutePath();
        java.util.ArrayList arrayList = new java.util.ArrayList(set);
        android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        long jCurrentTimeMillis = java.lang.System.currentTimeMillis();
        appendLog(sFileLog, "────────────────");
        appendLog(sFileLog, "[发送] " + sFileChosen.getName() + " (" + com.tencent.qqlitepro.http.FakeVoice.formatSize(sFileChosen.length()) + ") -> " + arrayList.size() + " 个会话");
        new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda176(context, handler, absolutePath, arrayList, jCurrentTimeMillis), "file-send").start();
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r7v16, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r7v8 */
    static /* synthetic */ void lambda$sendFilesToSession$103(android.content.Context context, android.os.Handler handler, java.lang.String str, java.util.List list, long j) throws java.lang.Throwable {
        android.content.Context context2;
        android.os.Handler handler2;
        boolean z;
        java.lang.String chatType = null;
        java.util.List listPrepareFakeVoices;
        java.lang.String str2;
        int i;
        int i2;
        boolean z2;
        int i3 = 0;
        try {
            try {
                boolean z3 = com.tencent.qqlitepro.util.Config.sendMode(context) == 0;
                boolean zShardEnabled = com.tencent.qqlitepro.util.Config.shardEnabled(context);
                long j2 = z3 ? com.tencent.qqlitepro.http.FakeImage.SHARD_BYTES : 12582912L;
                long length = sFileChosen.length();
                java.lang.String str3 = "伪图片";
                if (length > j2 && !zShardEnabled) {
                    java.lang.String size = com.tencent.qqlitepro.http.FakeVoice.formatSize(j2);
                    java.lang.String size2 = com.tencent.qqlitepro.http.FakeVoice.formatSize(length);
                    java.lang.StringBuilder sb = new java.lang.StringBuilder();
                    if (!z3) {
                        str3 = "伪语音";
                    }
                    sb.append(str3);
                    sb.append("模式文件超过 ");
                    sb.append(size);
                    sb.append("（当前 ");
                    sb.append(size2);
                    sb.append("），请开启“允许文件分片发送”后重试");
                    handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda199(context, sb.toString()));
                    sFileSending = false;
                    return;
                }
                if (z3) {
                    listPrepareFakeVoices = com.tencent.qqlitepro.http.FakeImage.prepareFakeImages(str, zShardEnabled);
                } else {
                    listPrepareFakeVoices = com.tencent.qqlitepro.http.FakeVoice.prepareFakeVoices(str, zShardEnabled);
                }
                java.util.List list2 = listPrepareFakeVoices;
                if (list2 != null) {
                    try {
                        if (!list2.isEmpty()) {
                            int size3 = list2.size();
                            android.widget.TextView textView = sFileLog;
                            java.lang.StringBuilder sb2 = new java.lang.StringBuilder("[发送] 模式：");
                            if (!z3) {
                                str3 = "伪语音";
                            }
                            sb2.append(str3);
                            int i4 = 3;
                            if (size3 > 1) {
                                str2 = "，共 " + size3 + " 分片（并发度 " + java.lang.Math.min(3, size3) + "）";
                            } else {
                                str2 = "，单条发送";
                            }
                            sb2.append(str2);
                            appendLog(textView, sb2.toString());
                            try {
                                int size4 = list2.size();
                                int i5 = 0;
                                int i6 = 0;
                                while (i5 < list.size()) {
                                    java.lang.String str4 = (java.lang.String) list.get(i5);
                                    java.lang.StringBuilder sb3 = new java.lang.StringBuilder();
                                    sb3.append("[会话 ");
                                    int i7 = i5 + 1;
                                    sb3.append(i7);
                                    sb3.append("/");
                                    sb3.append(list.size());
                                    sb3.append("] ");
                                    sb3.append(str4);
                                    java.lang.String string = sb3.toString();
                                    int iIndexOf = str4.indexOf(58);
                                    if (iIndexOf <= 0) {
                                        appendLog(sFileLog, string + " 格式错误，跳过");
                                        i2 = i7;
                                        z2 = z3;
                                    } else {
                                        try {
                                            i = java.lang.Integer.parseInt(str4.substring(i3, iIndexOf));
                                        } catch (java.lang.Throwable unused) {
                                            i = 2;
                                        }
                                        chatType = str4.substring(iIndexOf + 1);
                                        appendLog(sFileLog, string);
                                        try {
                                            java.lang.Object objCreateContact = com.tencent.qqlitepro.http.QqKernel.createContact(i, chatType);
                                            java.util.concurrent.ExecutorService executorServiceNewFixedThreadPool = java.util.concurrent.Executors.newFixedThreadPool(java.lang.Math.min(i4, size4));
                                            java.util.ArrayList arrayList = new java.util.ArrayList();
                                            int i8 = 0;
                                            while (i8 < size4) {
                                                int i9 = i8;
                                                java.util.ArrayList arrayList2 = arrayList;
                                                java.util.concurrent.ExecutorService executorService = executorServiceNewFixedThreadPool;
                                                java.lang.String str5 = str4;
                                                arrayList2.add(executorService.submit(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda202(i9, list2, z3, handler, objCreateContact, size4, str5)));
                                                i8 = i9 + 1;
                                                arrayList = arrayList2;
                                                executorServiceNewFixedThreadPool = executorService;
                                                i7 = i7;
                                                str4 = str5;
                                                z3 = z3;
                                                i8++;
                                            }
                                            java.util.concurrent.ExecutorService executorService2 = executorServiceNewFixedThreadPool;
                                            i2 = i7;
                                            z2 = z3;
                                            java.util.Iterator it = arrayList.iterator();
                                            int i10 = 0;
                                            while (it.hasNext()) {
                                                try {
                                                    try {
                                                        if (((int[]) ((java.util.concurrent.Future) it.next()).get())[0] == 1) {
                                                            i10++;
                                                        }
                                                    } catch (java.lang.Throwable thRethrow5) {
                                                        com.tencent.qqlitepro.util.Log.w("等待分片结果异常: " + thRethrow5);
                                                    }
                                                } catch (java.lang.Throwable th2) {
                                                    java.lang.Throwable thRethrow6 = th2;
                                                }
                                            }
                                            executorService2.shutdown();
                                            if (i10 == size4) {
                                                i6++;
                                                appendLog(sFileLog, "  完成 " + i10 + "/" + size4);
                                            } else {
                                                appendLog(sFileLog, "  本会话仅 " + i10 + "/" + size4 + " 分片成功，可重新发送补齐");
                                            }
                                        } catch (java.lang.Throwable th3) {
                                            i2 = i7;
                                            z2 = z3;
                                            com.tencent.qqlitepro.util.Log.w("创建会话联系人失败 " + str4 + ": " + th3);
                                            android.widget.TextView textView2 = sFileLog;
                                            java.lang.StringBuilder sb4 = new java.lang.StringBuilder();
                                            sb4.append("  ✖ 创建会话失败：");
                                            sb4.append(th3);
                                            appendLog(textView2, sb4.toString());
                                        }
                                    }
                                    i5 = i2;
                                    z3 = z2;
                                    i4 = 3;
                                    i3 = 0;
                                }
                                handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda203(i6, list, (java.lang.System.currentTimeMillis() - j) / 1000.0d, context));
                                sFileSending = false;
                                return;
                            } catch (java.lang.Throwable th4) {
                                java.lang.Throwable thRethrow7 = th4;
                                chatType = null;
                            }
                        }
                    } catch (java.lang.Throwable th5) {
                        com.tencent.qqlitepro.util.Log.w("文件封装失败: " + th5);
                        handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda201(context, th5));
                        sFileSending = false;
                        return;
                    }
                }
                handler2 = handler;
                z = false;
                try {
                    context2 = context;
                    try {
                        handler2.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda200(context2, z3));
                        sFileSending = false;
                        return;
                    } catch (java.lang.Throwable th6) {
                        java.lang.Throwable thRethrow9 = th6;
                    }
                } catch (java.lang.Throwable th7) {
                    java.lang.Throwable thRethrow10 = th7;
                    context2 = context;
                }
            } catch (java.lang.Throwable th8) {
                java.lang.Throwable thRethrow11 = th8;
            }
        } catch (java.lang.Throwable th9) {
            com.tencent.qqlitepro.util.Log.w("发送文件异常: " + th9);
            sFileSending = false;
        }
    }

    static /* synthetic */ void lambda$sendFilesToSession$98(android.content.Context context, java.lang.String str) {
        toast(context, str);
        appendLog(sFileLog, "[发送] 超限拦截：" + str);
    }

    static /* synthetic */ void lambda$sendFilesToSession$99(android.content.Context context, boolean z) {
        toast(context, "文件封装失败");
        android.widget.TextView textView = sFileLog;
        java.lang.StringBuilder sb = new java.lang.StringBuilder("[发送] ");
        sb.append(z ? "伪图片" : "伪语音");
        sb.append("封装失败");
        appendLog(textView, sb.toString());
    }

    static /* synthetic */ void lambda$sendFilesToSession$100(android.content.Context context, java.lang.Throwable thRethrow12) {
        toast(context, "发送失败：" + thRethrow12);
        appendLog(sFileLog, "[发送] 封装失败：" + thRethrow12);
    }

    static /* synthetic */ int[] lambda$sendFilesToSession$101(int i, java.util.List list, boolean z, android.os.Handler handler, java.lang.Object obj, int i2, java.lang.String str) throws java.lang.Exception {
        long length;
        java.lang.String string;
        try {
            long jMin = ((long) java.lang.Math.min(i, 2)) * 350;
            if (jMin > 0) {
                java.lang.Thread.sleep(jMin);
            }
        } catch (java.lang.Throwable unused) {
        }
        java.lang.Object obj2 = list.get(i);
        if (z) {
            length = ((com.tencent.qqlitepro.http.FakeImage.Wrapped) obj2).pngFile.length();
        } else {
            length = ((com.tencent.qqlitepro.http.FakeVoice.Wrapped) obj2).amrFile.length();
        }
        java.lang.String size = com.tencent.qqlitepro.http.FakeVoice.formatSize(length);
        java.lang.String str2 = "未知错误";
        int i3 = 1;
        while (i3 <= 3) {
            java.lang.Object objBuildFakeElement = buildFakeElement(handler, z, obj2);
            if (objBuildFakeElement == null) {
                if (i3 < 3) {
                    try {
                        java.lang.Thread.sleep(800L);
                    } catch (java.lang.Throwable unused2) {
                    }
                }
                string = "元素构造失败";
            } else {
                java.util.ArrayList arrayList = new java.util.ArrayList();
                arrayList.add(objBuildFakeElement);
                com.tencent.qqlitepro.http.QqKernel.SendResult sendResultSendMsg = com.tencent.qqlitepro.http.QqKernel.sendMsg(obj, arrayList, 120000L);
                java.lang.String string2 = "";
                if (sendResultSendMsg != null && sendResultSendMsg.code == 0) {
                    if (i3 > 1) {
                        java.lang.StringBuilder sb = new java.lang.StringBuilder("（重试 ");
                        sb.append(i3 - 1);
                        sb.append(" 次后成功）");
                        string2 = sb.toString();
                    }
                    appendLog(sFileLog, "  ✔ 分片 " + (i + 1) + "/" + i2 + " (" + size + ")" + string2);
                    return new int[]{1, i3};
                }
                if (sendResultSendMsg == null) {
                    string = "发送超时/无响应";
                } else {
                    java.lang.StringBuilder sb2 = new java.lang.StringBuilder("code=");
                    sb2.append(sendResultSendMsg.code);
                    sb2.append(" ");
                    sb2.append(sendResultSendMsg.msg != null ? sendResultSendMsg.msg : "");
                    string = sb2.toString();
                }
                com.tencent.qqlitepro.util.Log.w("文件发送 " + str + " 分片" + (i + 1) + "/" + i2 + " 第" + i3 + "次失败: " + string);
                if (i3 < 3) {
                    try {
                        java.lang.Thread.sleep(800L);
                    } catch (java.lang.Throwable unused3) {
                    }
                }
            }
            i3++;
            str2 = string;
        }
        appendLog(sFileLog, "  ✖ 分片 " + (i + 1) + "/" + i2 + " (" + size + ")：" + str2);
        return new int[]{0, 3};
    }

    static /* synthetic */ void lambda$sendFilesToSession$102(int i, java.util.List list, double d, android.content.Context context) {
        android.widget.TextView textView = sFileLog;
        java.lang.StringBuilder sb = new java.lang.StringBuilder("[完成] ");
        sb.append(i == list.size() ? "全部发送成功" : "部分会话失败");
        sb.append("：");
        sb.append(i);
        sb.append("/");
        sb.append(list.size());
        sb.append(" 会话，用时 ");
        sb.append(java.lang.String.format(java.util.Locale.US, "%.1f", java.lang.Double.valueOf(d)));
        sb.append("s");
        appendLog(textView, sb.toString());
        if (i > 0) {
            toast(context, "文件发送完成（" + i + "/" + list.size() + "）");
            return;
        }
        toast(context, "文件发送失败，请查看日志");
    }

    private static java.lang.Object buildFakeElement(android.os.Handler handler, boolean z, java.lang.Object obj) {
        java.lang.Object[] objArr = {null};
        java.lang.Throwable[] thArr = {null};
        handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda224(z, obj, objArr, thArr));
        long jCurrentTimeMillis = java.lang.System.currentTimeMillis() + 8000;
        while (objArr[0] == null && thArr[0] == null && java.lang.System.currentTimeMillis() < jCurrentTimeMillis) {
            try {
                java.lang.Thread.sleep(20L);
            } catch (java.lang.Throwable unused) {
            }
        }
        if (thArr[0] != null) {
            com.tencent.qqlitepro.util.Log.w("主线程构造分片元素失败: " + thArr[0]);
        }
        return objArr[0];
    }

    static /* synthetic */ void lambda$buildFakeElement$104(boolean z, java.lang.Object obj, java.lang.Object[] objArr, java.lang.Throwable[] thArr) {
        try {
            if (z) {
                java.lang.Object objCreatePicElement = com.tencent.qqlitepro.http.QqKernel.createPicElement(((com.tencent.qqlitepro.http.FakeImage.Wrapped) obj).pngFile.getAbsolutePath());
                com.tencent.qqlitepro.http.QqKernel.setPicDisplaySize(objCreatePicElement, 416, 468);
                objArr[0] = objCreatePicElement;
            } else {
                objArr[0] = com.tencent.qqlitepro.http.QqKernel.createPttElement(((com.tencent.qqlitepro.http.FakeVoice.Wrapped) obj).amrFile.getAbsolutePath());
            }
        } catch (java.lang.Throwable thRethrow12) {
            thArr[0] = thRethrow12;
        }
    }

    private static void buildVoiceUrl(android.content.Context context, android.view.ViewGroup viewGroup) {
        viewGroup.addView(backRow(context));
        viewGroup.addView(section(context, "URL 转语音发送"));
        sVoiceLog = null;
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        android.widget.TextView textViewText = text(context, "暂无音频文件，可使用上方下载或手动放入文件。", HINT, 12.0f, 8388611);
        com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda225 settingsInjector$$ExternalSyntheticLambda225 = new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda225(context, linearLayout, textViewText);
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(1);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(SURFACE_CONTAINER);
        gradientDrawable.setCornerRadius(dpLite(14.0f));
        linearLayout2.setBackground(gradientDrawable);
        linearLayout2.setPadding(dp(context, 12.0f), dp(context, 14.0f), dp(context, 12.0f), dp(context, 14.0f));
        linearLayout2.setLayoutParams(rootLp());
        linearLayout2.addView(text(context, "音频下载地址 (URL)", TITLE, 15.0f, 8388611), rootLp());
        android.widget.EditText editTextEdit = edit(context, "", "https://…/音频文件.amr / .m4a / .mp3 / .silk", 1);
        linearLayout2.addView(editTextEdit, inputLp());
        android.widget.TextView textViewText2 = text(context, "请输入 URL 后点击下载", -6643546, 12.0f, 8388611);
        textViewText2.setPadding(0, dp(context, 4.0f), 0, dp(context, 4.0f));
        linearLayout2.addView(textViewText2, rootLp());
        android.widget.ProgressBar progressBar = new android.widget.ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.topMargin = dp(context, 4.0f);
        layoutParamsRootLp.bottomMargin = dp(context, 6.0f);
        progressBar.setMax(100);
        progressBar.setLayoutParams(layoutParamsRootLp);
        progressBar.setVisibility(8);
        linearLayout2.addView(progressBar);
        viewGroup.addView(linearLayout2);
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "下载音频", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda226(context, editTextEdit, textViewText2, progressBar, settingsInjector$$ExternalSyntheticLambda225)));
        makeGroupGap(viewGroup);
        viewGroup.addView(section(context, "已下载音频 · 选择发送"));
        viewGroup.addView(linearLayout);
        viewGroup.addView(textViewText);
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "刷新音频列表", settingsInjector$$ExternalSyntheticLambda225));
        settingsInjector$$ExternalSyntheticLambda225.run();
        makeGroupGap(viewGroup);
        android.widget.LinearLayout linearLayout3 = new android.widget.LinearLayout(context);
        linearLayout3.setOrientation(1);
        android.graphics.drawable.GradientDrawable gradientDrawable2 = new android.graphics.drawable.GradientDrawable();
        gradientDrawable2.setShape(0);
        gradientDrawable2.setColor(-15461356);
        gradientDrawable2.setCornerRadius(dpLite(12.0f));
        gradientDrawable2.setStroke(1, -13743516);
        linearLayout3.setBackground(gradientDrawable2);
        linearLayout3.setPadding(dp(context, 4.0f), dp(context, 8.0f), dp(context, 4.0f), dp(context, 6.0f));
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp2 = rootLp();
        layoutParamsRootLp2.leftMargin = dp(context, 12.0f);
        layoutParamsRootLp2.rightMargin = dp(context, 12.0f);
        linearLayout3.setLayoutParams(layoutParamsRootLp2);
        android.widget.ScrollView scrollView = new android.widget.ScrollView(context);
        scrollView.setLayoutParams(new android.widget.LinearLayout.LayoutParams(-1, dp(context, 200.0f)));
        android.widget.LinearLayout linearLayout4 = new android.widget.LinearLayout(context);
        linearLayout4.setOrientation(1);
        linearLayout4.setPadding(dp(context, 8.0f), dp(context, 4.0f), dp(context, 8.0f), dp(context, 4.0f));
        scrollView.addView(linearLayout4, rootLp());
        android.widget.TextView textViewText3 = text(context, "", -7288592, 12.0f, 8388611);
        sVoiceLog = textViewText3;
        textViewText3.setPadding(dp(context, 8.0f), dp(context, 4.0f), dp(context, 8.0f), dp(context, 4.0f));
        makeSelectable(sVoiceLog, false);   /* 纯日志：不显示选择手柄 */
        linearLayout4.addView(sVoiceLog, rootLp());
        linearLayout3.addView(scrollView, rootLp());
        addLogTitleRow(context, linearLayout3, "运行日志", sVoiceLog);
        viewGroup.addView(linearLayout3);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void startAudioDownload(android.content.Context context, android.widget.EditText editText, android.widget.TextView textView, android.widget.ProgressBar progressBar, java.lang.Runnable runnable) {
        java.lang.String strTrim = editText == null ? "" : editText.getText().toString().trim();
        if (strTrim.isEmpty()) {
            textView.setText("URL 不能为空");
            toast(context, "请先输入音频 URL");
            appendLog(sVoiceLog, "[下载] URL 不能为空");
            return;
        }
        android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        java.io.File fileAudioDir = audioDir(context);
        textView.setText("准备下载…");
        progressBar.setVisibility(0);
        progressBar.setProgress(0);
        appendLog(sVoiceLog, "[下载] 开始：" + strTrim);
        new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda215(strTrim, fileAudioDir, handler, progressBar, textView, context, runnable), "url-audio-download").start();
    }

    static /* synthetic */ void lambda$startAudioDownload$111(java.lang.String str, java.io.File file, android.os.Handler handler, android.widget.ProgressBar progressBar, android.widget.TextView textView, android.content.Context context, java.lang.Runnable runnable) {
        java.net.HttpURLConnection httpURLConnection;
        java.io.File file2 = null;
        try {
            httpURLConnection = (java.net.HttpURLConnection) new java.net.URL(str).openConnection();
            try {
                httpURLConnection.setConnectTimeout(15000);
                httpURLConnection.setReadTimeout(30000);
                httpURLConnection.setInstanceFollowRedirects(true);
                httpURLConnection.connect();
                int responseCode = httpURLConnection.getResponseCode();
                if (responseCode != 200) {
                    throw new java.lang.RuntimeException("HTTP " + responseCode);
                }
                java.lang.String strUrlFileName = urlFileName(str, httpURLConnection);
                java.io.File file3 = new java.io.File(file, strUrlFileName);
                java.io.File file4 = new java.io.File(file, strUrlFileName + ".tmp");
                try {
                    long contentLength = httpURLConnection.getContentLength();
                    java.io.InputStream inputStream = httpURLConnection.getInputStream();
                    java.io.FileOutputStream fileOutputStream = new java.io.FileOutputStream(file4);
                    byte[] bArr = new byte[8192];
                    long j = 0;
                    while (true) {
                        int i = inputStream.read(bArr);
                        if (i <= 0) {
                            break;
                        }
                        fileOutputStream.write(bArr, 0, i);
                        long j2 = j + ((long) i);
                        handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda47(contentLength, j2, progressBar, textView));
                        contentLength = contentLength;
                        j = j2;
                    }
                    fileOutputStream.flush();
                    fileOutputStream.close();
                    inputStream.close();
                    if (file4.exists() && file4.length() > 0) {
                        if (file3.exists()) {
                            file3.delete();
                        }
                        file4.renameTo(file3);
                    }
                    handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda48(progressBar, textView, file3.getName(), humanSize(file3.length()), context, runnable));
                    if (httpURLConnection == null) {
                    }
                } catch (java.lang.Throwable thRethrow12) {
                    file2 = file4;
                    try {
                        java.lang.String str2 = "下载失败：" + thRethrow12;
                        if (file2 != null) {
                            file2.delete();
                        }
                        handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda49(textView, str2, progressBar));
                        com.tencent.qqlitepro.util.Log.w(str2);
                    } finally {
                        if (httpURLConnection != null) {
                            try {
                                httpURLConnection.disconnect();
                            } catch (java.lang.Throwable unused) {
                            }
                        }
                    }
                }
            } catch (java.lang.Throwable th2) {
                java.lang.Throwable thRethrow13 = th2;
            }
        } catch (java.lang.Throwable th3) {
            java.lang.Throwable thRethrow14 = th3;
            httpURLConnection = null;
        }
    }

    static /* synthetic */ void lambda$startAudioDownload$107(long j, long j2, android.widget.ProgressBar progressBar, android.widget.TextView textView) {
        if (j > 0) {
            int i = (int) ((100 * j2) / j);
            progressBar.setProgress(i);
            textView.setText("正在下载… " + i + "%  (" + humanSize(j2) + " / " + humanSize(j) + ")");
            return;
        }
        textView.setText("正在下载…  " + humanSize(j2));
    }

    static /* synthetic */ void lambda$startAudioDownload$109(android.widget.ProgressBar progressBar, android.widget.TextView textView, java.lang.String str, java.lang.String str2, android.content.Context context, java.lang.Runnable runnable) {
        progressBar.setProgress(100);
        textView.setText("下载完成… " + str + " (" + str2 + ")");
        progressBar.postDelayed(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda155(progressBar), 600L);
        java.lang.StringBuilder sb = new java.lang.StringBuilder("下载完成：");
        sb.append(str);
        toast(context, sb.toString());
        appendLog(sVoiceLog, "[下载] 完成：" + str + " (" + str2 + ")");
        if (runnable != null) {
            runnable.run();
        }
    }

    static /* synthetic */ void lambda$startAudioDownload$110(android.widget.TextView textView, java.lang.String str, android.widget.ProgressBar progressBar) {
        textView.setText(str);
        progressBar.setVisibility(8);
        appendLog(sVoiceLog, "[下载] 失败：" + str);
    }

    private static java.lang.String urlFileName(java.lang.String str, java.net.HttpURLConnection httpURLConnection) {
        int iIndexOf;
        java.lang.String headerField = httpURLConnection.getHeaderField("Content-Disposition");
        java.lang.String str2 = "";
        if (headerField != null && (iIndexOf = headerField.toLowerCase().indexOf("filename=")) >= 0) {
            java.lang.String strTrim = headerField.substring(iIndexOf + 9).replace("\"", "").trim();
            if (!strTrim.isEmpty()) {
                str2 = strTrim;
            }
        }
        if (str2.isEmpty()) {
            int iIndexOf2 = str.indexOf(63);
            if (iIndexOf2 >= 0) {
                str = str.substring(0, iIndexOf2);
            }
            int iLastIndexOf = str.lastIndexOf(47);
            if (iLastIndexOf >= 0) {
                str = str.substring(iLastIndexOf + 1);
            }
            str2 = str;
        }
        if (str2.isEmpty() || "\\".equals(str2)) {
            str2 = "audio_" + java.lang.System.currentTimeMillis();
        }
        if (isAudioFile(str2)) {
            return str2;
        }
        return "audio_" + java.lang.System.currentTimeMillis() + ".amr";
    }

    private static java.lang.String updateFileName(java.lang.String str, java.net.HttpURLConnection httpURLConnection, java.lang.String str2) {
        int iIndexOf;
        java.lang.String headerField = httpURLConnection == null ? null : httpURLConnection.getHeaderField("Content-Disposition");
        java.lang.String strSubstring = "";
        if (headerField != null && (iIndexOf = headerField.toLowerCase().indexOf("filename=")) >= 0) {
            java.lang.String strTrim = headerField.substring(iIndexOf + 9).replace("\"", "").trim();
            if (!strTrim.isEmpty()) {
                strSubstring = strTrim;
            }
        }
        if (strSubstring.isEmpty()) {
            int iIndexOf2 = str.indexOf(63);
            if (iIndexOf2 >= 0) {
                str = str.substring(0, iIndexOf2);
            }
            int iLastIndexOf = str.lastIndexOf(47);
            if (iLastIndexOf >= 0) {
                str = str.substring(iLastIndexOf + 1);
            }
            strSubstring = str;
        }
        if (strSubstring.isEmpty()) {
            if (str2 == null || str2.isEmpty()) {
                str2 = "update";
            }
            strSubstring = str2;
        }
        int iLastIndexOf2 = strSubstring.lastIndexOf(46);
        if (iLastIndexOf2 > strSubstring.lastIndexOf(47)) {
            strSubstring = strSubstring.substring(0, iLastIndexOf2);
        }
        return strSubstring + ".apk";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void renderAudioList(android.content.Context context, android.widget.LinearLayout linearLayout, android.widget.TextView textView) {
        if (linearLayout == null) {
            return;
        }
        linearLayout.removeAllViews();
        java.util.List<java.io.File> listListAudioFiles = listAudioFiles(context);
        if (textView != null) {
            textView.setVisibility(listListAudioFiles.isEmpty() ? 0 : 8);
        }
        if (listListAudioFiles.isEmpty()) {
            return;
        }
        for (java.io.File file : listListAudioFiles) {
            android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
            linearLayout2.setOrientation(0);
            linearLayout2.setGravity(16);
            android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
            gradientDrawable.setShape(0);
            gradientDrawable.setColor(SURFACE_CONTAINER);
            gradientDrawable.setCornerRadius(dpLite(12.0f));
            linearLayout2.setBackground(gradientDrawable);
            linearLayout2.setPadding(dp(context, 12.0f), dp(context, 10.0f), dp(context, 12.0f), dp(context, 10.0f));
            android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
            layoutParamsRootLp.topMargin = dp(context, 4.0f);
            layoutParamsRootLp.bottomMargin = dp(context, 4.0f);
            linearLayout2.setLayoutParams(layoutParamsRootLp);
            android.widget.LinearLayout linearLayout3 = new android.widget.LinearLayout(context);
            linearLayout3.setOrientation(1);
            linearLayout3.setLayoutParams(new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
            android.widget.TextView textViewText = text(context, file.getName(), TITLE, 14.0f, 8388611);
            textViewText.setMaxLines(1);
            android.widget.TextView textViewText2 = text(context, humanSize(file.length()), -6643546, 11.0f, 8388611);
            linearLayout3.addView(textViewText, rootLp());
            linearLayout3.addView(textViewText2, rootLp());
            linearLayout2.addView(linearLayout3);
            android.widget.TextView textViewText3 = text(context, "发送", BTN_TEXT, 13.0f, 17);
            android.graphics.drawable.GradientDrawable gradientDrawable2 = new android.graphics.drawable.GradientDrawable();
            gradientDrawable2.setShape(0);
            gradientDrawable2.setColor(BTN_FILL);
            gradientDrawable2.setCornerRadius(dpLite(10.0f));
            textViewText3.setBackground(gradientDrawable2);
            textViewText3.setPadding(dp(context, 14.0f), dp(context, 7.0f), dp(context, 14.0f), dp(context, 7.0f));
            textViewText3.setClickable(true);
            textViewText3.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda34(context, file.getAbsolutePath()));
            linearLayout2.addView(textViewText3);
            linearLayout.addView(linearLayout2);
        }
    }

    static /* synthetic */ void lambda$renderAudioList$113(android.content.Context context, java.lang.String str, android.view.View view) {
        restoreReplySelection("");
        showSessionPicker(context, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda151(context, str));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void sendVoiceFiles(android.content.Context context, java.lang.String str) {
        java.io.File file = new java.io.File(str);
        if (!file.exists()) {
            toast(context, "音频文件不存在：" + str);
            appendLog(sVoiceLog, "[发送] 文件不存在：" + str);
            return;
        }
        java.util.Set<java.lang.String> set = sSelectedKeys;
        if (set == null || set.isEmpty()) {
            toast(context, "请先选择会话");
            appendLog(sVoiceLog, "[发送] 未选择会话");
            return;
        }
        java.util.ArrayList arrayList = new java.util.ArrayList(set);
        android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        java.lang.Object[] objArr = {null};
        java.lang.Throwable[] thArr = {null};
        appendLog(sVoiceLog, "[发送] 准备发送 " + file.getName() + " 到 " + arrayList.size() + " 个会话");
        handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda184(objArr, str, thArr));
        new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda185(objArr, thArr, handler, context, arrayList), "voice-send").start();
    }

    static /* synthetic */ void lambda$sendVoiceFiles$114(java.lang.Object[] objArr, java.lang.String str, java.lang.Throwable[] thArr) {
        try {
            objArr[0] = com.tencent.qqlitepro.http.QqKernel.createPttElement(str);
            appendLog(sVoiceLog, "[发送] 语音元素构造完成");
        } catch (java.lang.Throwable thRethrow14) {
            thArr[0] = thRethrow14;
            com.tencent.qqlitepro.util.Log.w("语音元素构造失败: " + thRethrow14);
            appendLog(sVoiceLog, "[发送] 元素构造失败：" + thRethrow14);
        }
    }

    static /* synthetic */ void lambda$sendVoiceFiles$119(java.lang.Object[] objArr, java.lang.Throwable[] thArr, android.os.Handler handler, android.content.Context context, java.util.List list) {
        java.lang.Object obj;
        int i;
        long jCurrentTimeMillis = java.lang.System.currentTimeMillis() + 8000;
        while (objArr[0] == null && thArr[0] == null && java.lang.System.currentTimeMillis() < jCurrentTimeMillis) {
            try {
                java.lang.Thread.sleep(20L);
            } catch (java.lang.Throwable unused) {
            }
        }
        java.lang.Throwable thRethrow14 = thArr[0];
        if (thRethrow14 != null || (obj = objArr[0]) == null) {
            handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda42(context, thRethrow14 != null ? java.lang.String.valueOf(thRethrow14) : "语音元素构造超时"));
            return;
        }
        java.util.Iterator it = list.iterator();
        int i2 = 0;
        while (it.hasNext()) {
            java.lang.String str = (java.lang.String) it.next();
            int iIndexOf = str.indexOf(58);
            if (iIndexOf > 0) {
                try {
                    i = java.lang.Integer.parseInt(str.substring(0, iIndexOf));
                } catch (java.lang.Throwable unused2) {
                    i = 2;
                }
                try {
                    java.lang.Object objCreateContact = com.tencent.qqlitepro.http.QqKernel.createContact(i, str.substring(iIndexOf + 1));
                    java.util.ArrayList arrayList = new java.util.ArrayList();
                    arrayList.add(obj);
                    com.tencent.qqlitepro.http.QqKernel.SendResult sendResultSendMsg = com.tencent.qqlitepro.http.QqKernel.sendMsg(objCreateContact, arrayList, 10000L);
                    if (sendResultSendMsg != null && sendResultSendMsg.code == 0) {
                        i2++;
                    }
                    int i3 = sendResultSendMsg == null ? -1 : sendResultSendMsg.code;
                    java.lang.String str2 = sendResultSendMsg == null ? "" : sendResultSendMsg.msg;
                    com.tencent.qqlitepro.util.Log.i("URL语音发送 " + str + " 结果 code=" + i3 + " msg=" + str2);
                    handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda43(str, i3, str2));
                } catch (java.lang.Throwable th2) {
                    com.tencent.qqlitepro.util.Log.w("URL语音发送失败 " + str + ": " + th2);
                    handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda44(str, th2));
                }
            }
        }
        handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda45(i2, list, context));
    }

    static /* synthetic */ void lambda$sendVoiceFiles$118(int i, java.util.List list, android.content.Context context) {
        appendLog(sVoiceLog, "[发送] 发送结束，成功 " + i + "/" + list.size());
        if (i > 0) {
            toast(context, "语音发送完成（" + i + "）");
            return;
        }
        toast(context, "语音发送失败，请查看日志");
    }

    private static void addLogTitleRow(android.content.Context context, android.widget.LinearLayout linearLayout, java.lang.String str, android.widget.TextView textView) {
        if (context == null || linearLayout == null) {
            return;
        }
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setLayoutParams(rootLp());
        android.widget.TextView textViewText = text(context, str, TITLE, 13.0f, 8388611);
        textViewText.setPadding(dp(context, 8.0f), 0, dp(context, 8.0f), dp(context, 4.0f));
        linearLayout2.addView(textViewText, new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
        android.widget.TextView textViewText2 = text(context, "复制", -10046721, 12.0f, 17);
        textViewText2.setPadding(dp(context, 12.0f), dp(context, 3.0f), dp(context, 12.0f), dp(context, 3.0f));
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setColor(-14796204);
        gradientDrawable.setCornerRadius(dpLite(10.0f));
        textViewText2.setBackground(gradientDrawable);
        textViewText2.setClickable(true);
        textViewText2.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda4(context, textView));
        android.widget.LinearLayout.LayoutParams layoutParams = new android.widget.LinearLayout.LayoutParams(-2, -2);
        layoutParams.rightMargin = dp(context, 8.0f);
        linearLayout2.addView(textViewText2, layoutParams);
        linearLayout.addView(linearLayout2, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void copyTextToClipboard(android.content.Context context, java.lang.String str) {
        try {
            java.lang.Object systemService = context.getSystemService("clipboard");
            if (systemService instanceof android.content.ClipboardManager) {
                android.content.ClipboardManager clipboardManager = (android.content.ClipboardManager) systemService;
                if (str == null) {
                    str = "";
                }
                clipboardManager.setPrimaryClip(android.content.ClipData.newPlainText("日志", str));
                toast(context, "已复制日志");
            }
        } catch (java.lang.Throwable thRethrow14) {
            com.tencent.qqlitepro.util.Log.w("复制日志失败: " + thRethrow14);
            toast(context, "复制失败：" + thRethrow14);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void appendLog(android.widget.TextView textView, java.lang.String str) {
        if (textView == null) {
            return;
        }
        com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda132 settingsInjector$$ExternalSyntheticLambda132 = new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda132(textView, str + "\n");
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
            settingsInjector$$ExternalSyntheticLambda132.run();
        } else {
            textView.post(settingsInjector$$ExternalSyntheticLambda132);
        }
    }

    static /* synthetic */ void lambda$appendLog$121(android.widget.TextView textView, java.lang.String str) {
        try {
            java.lang.CharSequence text = textView.getText();
            if (text.length() + str.length() > FILE_LOG_MAX_CHARS) {
                java.lang.String string = text.toString();
                int length = string.length() - java.lang.Math.max(0, FILE_LOG_MAX_CHARS - str.length());
                int iIndexOf = string.indexOf(10, length);
                textView.setText(iIndexOf >= 0 ? string.substring(iIndexOf + 1) : string.substring(java.lang.Math.min(length, string.length())));
            }
            textView.append(str);
            android.view.ViewParent parent = textView.getParent();
            while (parent != null && !(parent instanceof android.widget.ScrollView)) {
                parent = parent.getParent();
            }
            if (parent instanceof android.widget.ScrollView) {
                ((android.widget.ScrollView) parent).fullScroll(130);
            }
        } catch (java.lang.Throwable unused) {
        }
    }

    public static void appendQqLog(java.lang.String str) {
        android.widget.TextView textView = sQqDynamicLog;
        if (textView != null) {
            try {
                textView.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda167(str));
            } catch (java.lang.Throwable unused) {
            }
        }
    }

    private static void buildQqDynamic(android.content.Context context, android.view.ViewGroup viewGroup) {
        viewGroup.addView(backRow(context));
        viewGroup.addView(section(context, "QQ 动态"));
        sQqDynamicLog = null;
        viewGroup.addView(switchRow(context, "定时点赞/评论", "开启后每天到设定时刻处理当天动态", com.tencent.qqlitepro.util.Config.qqDynamicEnabled(context), new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda17(context)));
        android.widget.CompoundButton[] compoundButtonArr = new android.widget.CompoundButton[1];
        android.widget.CompoundButton[] compoundButtonArr2 = new android.widget.CompoundButton[1];
        viewGroup.addView(switchRowState(context, "定时点赞", "开启后每次运行为当天动态点赞", com.tencent.qqlitepro.util.Config.qqDynamicLike(context), compoundButtonArr));
        viewGroup.addView(switchRowState(context, "定时评论", "开启后每次运行为当天动态评论", com.tencent.qqlitepro.util.Config.qqDynamicComment(context), compoundButtonArr2));
        android.widget.EditText editTextEdit = edit(context, com.tencent.qqlitepro.util.Config.qqDynamicTime(context), "每天执行时刻，如 09:30", 1);
        makeGroupGap(viewGroup);
        android.widget.LinearLayout linearLayoutFilledCard = filledCard(context);
        linearLayoutFilledCard.addView(text(context, "每天执行时刻 (HH:MM)", TITLE, 14.0f, 8388611), rootLp());
        linearLayoutFilledCard.addView(editInCard(context, editTextEdit), inputLp());
        viewGroup.addView(linearLayoutFilledCard);
        android.widget.EditText editTextEdit2 = edit(context, com.tencent.qqlitepro.util.Config.qqDynamicBlacklist(context), "逗号/换行分隔 uin；名单内用户的动态不处理", 3);
        makeGroupGap(viewGroup);
        android.widget.LinearLayout linearLayoutFilledCard2 = filledCard(context);
        linearLayoutFilledCard2.addView(text(context, "黑名单用户（不处理其动态）", TITLE, 14.0f, 8388611), rootLp());
        linearLayoutFilledCard2.addView(editInCard(context, editTextEdit2), inputLp());
        viewGroup.addView(linearLayoutFilledCard2);
        makeGroupGap(viewGroup);
        android.view.View viewSaveButton = saveButton(context, "从会话选择黑名单(只私聊)", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda18(editTextEdit2, context));
        marginBottom(viewSaveButton, 10.0f);
        viewGroup.addView(viewSaveButton);
        android.widget.EditText editTextEdit3 = edit(context, com.tencent.qqlitepro.util.Config.qqDynamicCommentText(context), "评论模板文字，默认“不错哦~”", 1);
        makeGroupGap(viewGroup);
        android.widget.LinearLayout linearLayoutFilledCard3 = filledCard(context);
        linearLayoutFilledCard3.addView(text(context, "评论模板", TITLE, 14.0f, 8388611), rootLp());
        linearLayoutFilledCard3.addView(editInCard(context, editTextEdit3), inputLp());
        viewGroup.addView(linearLayoutFilledCard3);
        android.widget.EditText editTextEdit4 = edit(context, com.tencent.qqlitepro.util.Config.qqDynamicLikeCount(context) > 0 ? java.lang.String.valueOf(com.tencent.qqlitepro.util.Config.qqDynamicLikeCount(context)) : "", "单次最多点赞多少条，留空/0 表示全部", 1);
        android.widget.EditText editTextEdit5 = edit(context, com.tencent.qqlitepro.util.Config.qqDynamicCommentCount(context) > 0 ? java.lang.String.valueOf(com.tencent.qqlitepro.util.Config.qqDynamicCommentCount(context)) : "", "单次最多评论多少条，留空/0 表示全部", 1);
        makeGroupGap(viewGroup);
        android.widget.LinearLayout linearLayoutFilledCard4 = filledCard(context);
        linearLayoutFilledCard4.addView(text(context, "自定义数量", TITLE, 14.0f, 8388611), rootLp());
        linearLayoutFilledCard4.addView(text(context, "点赞条数（0=不限制）", -6643546, 12.0f, 8388611), rootLp());
        linearLayoutFilledCard4.addView(editInCard(context, editTextEdit4), inputLp());
        linearLayoutFilledCard4.addView(text(context, "评论条数（0=不限制）", -6643546, 12.0f, 8388611), rootLp());
        linearLayoutFilledCard4.addView(editInCard(context, editTextEdit5), inputLp());
        viewGroup.addView(linearLayoutFilledCard4);
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "保存设置", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda19(compoundButtonArr, compoundButtonArr2, editTextEdit, editTextEdit4, editTextEdit5, context, editTextEdit2, editTextEdit3)));
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "一键点赞当天全部动态", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda20(context)));
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "一键评论当天全部动态", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda21(context)));
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "立即执行（按自定义数量从最近动态开始）", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda22(context, compoundButtonArr, compoundButtonArr2, editTextEdit4, editTextEdit5, editTextEdit3, editTextEdit2)));
        makeGroupGap(viewGroup);
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(-15461356);
        gradientDrawable.setCornerRadius(dpLite(12.0f));
        gradientDrawable.setStroke(1, -13743516);
        linearLayout.setBackground(gradientDrawable);
        linearLayout.setPadding(dp(context, 4.0f), dp(context, 8.0f), dp(context, 4.0f), dp(context, 6.0f));
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.leftMargin = dp(context, 12.0f);
        layoutParamsRootLp.rightMargin = dp(context, 12.0f);
        linearLayout.setLayoutParams(layoutParamsRootLp);
        android.widget.ScrollView scrollView = new android.widget.ScrollView(context);
        scrollView.setLayoutParams(new android.widget.LinearLayout.LayoutParams(-1, dp(context, 200.0f)));
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(1);
        linearLayout2.setPadding(dp(context, 8.0f), dp(context, 4.0f), dp(context, 8.0f), dp(context, 4.0f));
        scrollView.addView(linearLayout2, rootLp());
        android.widget.TextView textViewText = text(context, "", -7288592, 12.0f, 8388611);
        sQqDynamicLog = textViewText;
        textViewText.setPadding(dp(context, 8.0f), dp(context, 4.0f), dp(context, 8.0f), dp(context, 4.0f));
        makeSelectable(sQqDynamicLog, false);   /* 纯日志：不显示选择手柄 */
        linearLayout2.addView(sQqDynamicLog, rootLp());
        linearLayout.addView(scrollView, rootLp());
        addLogTitleRow(context, linearLayout, "操作日志", sQqDynamicLog);
        viewGroup.addView(linearLayout);
    }

    static /* synthetic */ void lambda$buildQqDynamic$125(android.widget.EditText editText, android.content.Context context) {
        java.util.LinkedHashSet linkedHashSet = new java.util.LinkedHashSet();
        for (java.lang.String str : (editText.getText() == null ? "" : editText.getText().toString().trim()).split("[,,\r\n ]+")) {
            if (str.matches("\\d+")) {
                linkedHashSet.add(str);
            }
        }
        showSessionPicker(context, true, linkedHashSet, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda110(editText, context));
    }

    static /* synthetic */ void lambda$buildQqDynamic$124(android.widget.EditText editText, android.content.Context context) {
        java.lang.String strBuildWhitelistFromSelection = buildWhitelistFromSelection();
        if (editText != null) {
            editText.setText(strBuildWhitelistFromSelection);
        }
        java.lang.StringBuilder sb = new java.lang.StringBuilder("已选择 ");
        java.util.Set<java.lang.String> set = sSelectedKeys;
        sb.append(set.size());
        sb.append(" 个私聊白名单用户");
        appendQqLog(sb.toString());
        toast(context, "已选择 " + set.size() + " 个私聊用户");
    }

    static /* synthetic */ void lambda$buildQqDynamic$126(android.widget.CompoundButton[] compoundButtonArr, android.widget.CompoundButton[] compoundButtonArr2, android.widget.EditText editText, android.widget.EditText editText2, android.widget.EditText editText3, android.content.Context context, android.widget.EditText editText4, android.widget.EditText editText5) {
        java.lang.String str;
        boolean z = false;
        android.widget.CompoundButton compoundButton = compoundButtonArr[0];
        boolean z2 = compoundButton != null && compoundButton.isChecked();
        android.widget.CompoundButton compoundButton2 = compoundButtonArr2[0];
        if (compoundButton2 != null && compoundButton2.isChecked()) {
            z = true;
        }
        java.lang.String str2 = "";
        java.lang.String strNormalizeTime = com.tencent.qqlitepro.util.Config.normalizeTime(editText.getText() == null ? "" : editText.getText().toString().trim());
        int count = parseCount(editText2.getText() == null ? "" : editText2.getText().toString());
        int count2 = parseCount(editText3.getText() == null ? "" : editText3.getText().toString());
        com.tencent.qqlitepro.util.Config.setQqDynamicAll(context, true, strNormalizeTime, z2, z, editText4.getText().toString(), editText5.getText().toString(), count, count2);
        toast(context, "已保存设置");
        java.lang.StringBuilder sb = new java.lang.StringBuilder("已保存：每天 ");
        sb.append(strNormalizeTime);
        sb.append("，点赞=");
        sb.append(z2);
        if (count > 0) {
            str = "(≤" + count + "条)";
        } else {
            str = "";
        }
        sb.append(str);
        sb.append(" 评论=");
        sb.append(z);
        if (count2 > 0) {
            str2 = "(≤" + count2 + "条)";
        }
        sb.append(str2);
        appendQqLog(sb.toString());
    }

    static /* synthetic */ void lambda$buildQqDynamic$129(android.content.Context context, android.widget.CompoundButton[] compoundButtonArr, android.widget.CompoundButton[] compoundButtonArr2, android.widget.EditText editText, android.widget.EditText editText2, android.widget.EditText editText3, android.widget.EditText editText4) {
        android.widget.CompoundButton compoundButton = compoundButtonArr[0];
        boolean z = compoundButton != null && compoundButton.isChecked();
        android.widget.CompoundButton compoundButton2 = compoundButtonArr2[0];
        qqDynamicRunLatest(context, z, compoundButton2 != null && compoundButton2.isChecked(), parseCount(editText.getText() == null ? "" : editText.getText().toString()), parseCount(editText2.getText() == null ? "" : editText2.getText().toString()), editText3.getText() == null ? "" : editText3.getText().toString(), editText4.getText() == null ? "" : editText4.getText().toString());
    }

    private static int parseCount(java.lang.String str) {
        java.lang.String strTrim;
        if (str == null) {
            strTrim = "";
        } else {
            try {
                strTrim = str.trim();
            } catch (java.lang.Throwable unused) {
                return 0;
            }
        }
        if (strTrim.isEmpty()) {
            return 0;
        }
        return java.lang.Math.max(0, java.lang.Integer.parseInt(strTrim));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void qqDynamicRun(android.content.Context context, boolean z, boolean z2) {
        appendQqLog(z ? "开始一键点赞..." : "开始一键评论...");
        new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda6(z, context, new android.os.Handler(android.os.Looper.getMainLooper())), "qq-dynamic-run").start();
    }

    static /* synthetic */ void lambda$qqDynamicRun$131(boolean z, android.content.Context context, android.os.Handler handler) {
        java.lang.String strCommentAllToday;
        if (z) {
            strCommentAllToday = com.tencent.qqlitepro.auto.QqDynamicScheduler.likeAllToday(context);
        } else {
            strCommentAllToday = com.tencent.qqlitepro.auto.QqDynamicScheduler.commentAllToday(context);
        }
        java.lang.StringBuilder sb = z ? new java.lang.StringBuilder("点赞结果：") : new java.lang.StringBuilder("评论结果：");
        sb.append(strCommentAllToday);
        appendQqLog(sb.toString());
        handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda156(context, strCommentAllToday));
    }

    private static void qqDynamicRunLatest(android.content.Context context, boolean z, boolean z2, int i, int i2, java.lang.String str, java.lang.String str2) {
        java.lang.String str3;
        if (!z && !z2) {
            toast(context, "请勾选点赞或评论开关");
            return;
        }
        try {
            com.tencent.qqlitepro.util.Config.setQqDynamicAll(context, com.tencent.qqlitepro.util.Config.qqDynamicEnabled(context), com.tencent.qqlitepro.util.Config.qqDynamicTime(context), z, z2, str2, str, i, i2);
        } catch (java.lang.Throwable unused) {
        }
        java.lang.StringBuilder sb = new java.lang.StringBuilder("开始立即执行（点赞=");
        sb.append(z);
        java.lang.String str4 = "";
        if (i > 0) {
            str3 = "≤" + i;
        } else {
            str3 = "";
        }
        sb.append(str3);
        sb.append(" 评论=");
        sb.append(z2);
        if (i2 > 0) {
            str4 = "≤" + i2;
        }
        sb.append(str4);
        sb.append("）...");
        appendQqLog(sb.toString());
        new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda164(context, z, z2, new android.os.Handler(android.os.Looper.getMainLooper())), "qq-dynamic-run-latest").start();
    }

    static /* synthetic */ void lambda$qqDynamicRunLatest$133(android.content.Context context, boolean z, boolean z2, android.os.Handler handler) {
        java.lang.String strProcessLatest = com.tencent.qqlitepro.auto.QqDynamicScheduler.processLatest(context, z, z2);
        appendQqLog("立即执行结果：" + strProcessLatest);
        handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda161(context, strProcessLatest));
    }

    /**
     * 临时会话列表界面。
    /*
     * 旧版「临时会话列表」界面（openTempChatList / tempChatRow /
     * reopenTempChatList 等，约 195 行）已删除。
     *
     * 原因：它没有外部入口（只有自身内部的 reopen 调用），
     * 属于死代码；功能已由 qqmax/TempChatPage 取代 ——
     * 那一版有独立标题栏、未读角标，并用 peerUid 正确进入会话。
     */

    private static android.graphics.drawable.GradientDrawable rounded(int color, float radius) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dpLite(radius));
        return d;
    }

    public static void openMailDialog(android.content.Context context) {
        try {
            android.app.Dialog dialog = sMailDialog;
            if (dialog == null || !dialog.isShowing()) {
                android.app.Dialog dialog2 = new android.app.Dialog(context);
                dialog2.requestWindowFeature(1);
                dialog2.setCanceledOnTouchOutside(false);
                dialog2.setOnDismissListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda137());
                android.widget.ScrollView scrollView = new android.widget.ScrollView(context);
                scrollView.setFillViewport(false);
                android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
                linearLayout.setOrientation(1);
                linearLayout.setBackgroundColor(-15657960);
                scrollView.addView(linearLayout, new android.widget.FrameLayout.LayoutParams(-1, -2));
                dialog2.setContentView(scrollView);
                android.view.Window window = dialog2.getWindow();
                if (window != null) {
                    android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
                    gradientDrawable.setColor(-15657960);
                    window.setBackgroundDrawable(gradientDrawable);
                    window.setLayout(-1, -1);
                }
                sMailDialog = dialog2;
                openPage(linearLayout, 16);
                dialog2.show();
            }
        } catch (java.lang.Throwable thRethrow14) {
            com.tencent.qqlitepro.util.Log.w("打开邮箱管理界面失败: " + thRethrow14);
            toast(context, "无法打开邮箱管理界面：" + thRethrow14);
        }
    }

    public static boolean dismissMailDialog() {
        android.app.Dialog dialog = sMailDialog;
        if (dialog == null || !dialog.isShowing()) {
            return false;
        }
        dialog.dismiss();
        sMailDialog = null;
        return true;
    }

    /**
     * 打开邮箱管理页。
     *
     * 两条路径：
     *   1) 设置有实例且容器就绪 → 直接在设置页内切到第 16 页
     *   2) 否则 → 用独立的 openMailDialog（它内部同样调 openPage(container,16)，
     *      渲染的是同一套 buildMailHome UI，只是挂在自己的 Dialog 上）
     *
     * Dialog 必须用 Activity 作 Context，否则 BadTokenException。
     */
    public static void openMailPage(android.content.Context context) {
        if (context == null) {
            return;
        }
        android.app.Activity act = sSettingsActRef != null ? sSettingsActRef.get() : null;
        /*
         * 只有「设置页真实存活 + 容器仍挂在视图树上」才走页内切页。
         *
         * 之前的判断只看 sPageGroup != null，但它是静态强引用：
         * 设置页被回收后 sPageGroup 仍指向旧容器，
         * openPage 会「成功」但更新的是一个已经不在窗口上的视图树，
         * 用户看到的就是「点了没反应」。用 isAttachedToWindow 兜住。
         */
        boolean groupAlive = false;
        try {
            groupAlive = sPageGroup != null
                    && sPageGroup.isAttachedToWindow()
                    && sPageGroup.getWindowToken() != null;
        } catch (Throwable ignored) {
        }
        if (act != null && !act.isFinishing() && groupAlive) {
            try {
                sPendingPage = 0;
                openPage(sPageGroup, 16);
                bringSettingsToFront(context);
                return;
            } catch (Throwable t) {
                com.tencent.qqlitepro.util.Log.w("邮箱管理页: 设置页内打开失败 " + t);
            }
        }
        /* 独立 Dialog 路径 */
        android.app.Activity host = act;
        if (host == null && context instanceof android.app.Activity) {
            host = (android.app.Activity) context;
        }
        if (host == null || host.isFinishing()) {
            host = com.tencent.qqlitepro.hook.ChatCardInjector.anyActivityPublic();
        }
        if (host == null) {
            toast(context, "请回到聊天页面后再点邮箱卡片");
            return;
        }
        openMailDialog(host);
    }

    public static void openModuleSettings(android.content.Context context) {
        if (context == null) {
            return;
        }
        /* 官方群门禁已移除：不再校验群成员身份 */
        if (sModuleCategory == null) {
            toast(context, "增强模块设置尚未就绪，请稍后重试");
            return;
        }
        android.app.Activity activity = sSettingsActRef != null ? sSettingsActRef.get() : null;
        if (activity != null && !activity.isFinishing()) {
            showModuleCategory(activity);
            bringSettingsToFront(context);
            return;
        }
        sPendingCategoryJump = true;
        if (bringSettingsToFront(context)) {
            return;
        }
        sPendingCategoryJump = false;
        toast(context, "无法打开增强模块设置");
    }

    private static boolean bringSettingsToFront(android.content.Context context) {
        try {
            android.content.Intent intent = new android.content.Intent();
            intent.setClassName(context, "moye.wearqq.SettingsActivity");
            intent.addFlags(268566528);
            context.startActivity(intent);
            return true;
        } catch (java.lang.Throwable thRethrow14) {
            com.tencent.qqlitepro.util.Log.w("打开设置页失败: " + thRethrow14);
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean showModuleCategory(android.app.Activity activity) {
        java.lang.Object obj = sModuleCategory;
        if (activity != null && !activity.isFinishing() && obj != null) {
            try {
                for (java.lang.Class<?> superclass = activity.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
                    for (java.lang.reflect.Method method : superclass.getDeclaredMethods()) {
                        if (method.getName().equals("showCategory") && method.getParameterTypes().length == 1) {
                            method.setAccessible(true);
                            method.invoke(activity, obj);
                            return true;
                        }
                    }
                }
            } catch (java.lang.Throwable thRethrow14) {
                com.tencent.qqlitepro.util.Log.w("展开增强模块设置失败: " + thRethrow14);
            }
        }
        return false;
    }

    public static android.view.View chatPanelSettingsEntry(android.content.Context context) {
        return chatPanelEntry(context, "模块增强设置", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda30(context));
    }

    public static android.view.View chatPanelEntry(android.content.Context context, java.lang.String str, java.lang.Runnable runnable) {
        android.widget.TextView textViewText = text(context, str, TITLE, 13.0f, 17);
        textViewText.setTypeface(android.graphics.Typeface.DEFAULT, 1);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(SURFACE_CONTAINER);
        gradientDrawable.setCornerRadius(dpLite(14.0f));
        textViewText.setBackground(gradientDrawable);
        textViewText.setPadding(dp(context, 12.0f), dp(context, 10.0f), dp(context, 12.0f), dp(context, 10.0f));
        textViewText.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda68(runnable));
        return textViewText;
    }

    private static void buildMailHome(android.content.Context context, android.view.ViewGroup viewGroup) {
        java.lang.String str;
        viewGroup.addView(backRow(context));
        viewGroup.addView(section(context, "QQ 邮箱管理"));
        java.lang.String strMailAddr = com.tencent.qqlitepro.util.Config.mailAddr(context);
        if (strMailAddr.isEmpty()) {
            android.widget.LinearLayout linearLayoutFilledCard = filledCard(context);
            linearLayoutFilledCard.addView(text(context, "尚未配置邮箱", TITLE, 15.0f, 8388611), rootLp());
            linearLayoutFilledCard.addView(text(context, "配置 QQ 邮箱后即可接收 / 发送邮件，新邮件将实时提醒", HINT, 12.0f, 8388611), rootLp());
            viewGroup.addView(linearLayoutFilledCard);
            makeGroupGap(viewGroup);
            viewGroup.addView(saveButton(context, "设置邮箱", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda87(viewGroup)));
            return;
        }
        if (!com.tencent.qqlitepro.util.Config.mailVerified(context)) {
            android.widget.LinearLayout linearLayoutFilledCard2 = filledCard(context);
            linearLayoutFilledCard2.addView(text(context, "已填写邮箱：" + strMailAddr, TITLE, 15.0f, 8388611), rootLp());
            linearLayoutFilledCard2.addView(text(context, "尚未验证连接，请先完成验证后再使用收件 / 发件", HINT, 12.0f, 8388611), rootLp());
            viewGroup.addView(linearLayoutFilledCard2);
            makeGroupGap(viewGroup);
            viewGroup.addView(saveButton(context, "验证连接", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda88(viewGroup)));
            makeGroupGap(viewGroup);
            viewGroup.addView(navRow(context, "重新设置邮箱", "修改邮箱地址 / 授权码 / 名称", 17));
            return;
        }
        int iMailUnreadCount = com.tencent.qqlitepro.util.Config.mailUnreadCount(context);
        if (iMailUnreadCount > 0) {
            str = "未读 " + iMailUnreadCount + " 封新邮件";
        } else {
            str = "查看收件箱 · 暂无未读";
        }
        viewGroup.addView(mailActionCard(context, viewGroup, "接收邮件", str, iMailUnreadCount, 18));
        viewGroup.addView(mailActionCard(context, viewGroup, "发送邮件", "编写并发送新邮件", -1, 20));
        makeGroupGap(viewGroup);
        viewGroup.addView(navRow(context, "邮箱设置", "修改邮箱 / 授权码 / 名称", 17));
        addDivider(viewGroup);
        addResetButton(context, viewGroup, "清除邮箱配置", 16, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda89(context));
    }

    static /* synthetic */ void lambda$buildMailHome$139(android.content.Context context) {
        com.tencent.qqlitepro.util.Config.resetMail(context);
        com.tencent.qqlitepro.mail.QqMailManager.stopPolling();
    }

    private static android.view.View mailActionCard(android.content.Context context, android.view.ViewGroup viewGroup, java.lang.String str, java.lang.String str2, int i, int i2) {
        android.widget.FrameLayout frameLayout = new android.widget.FrameLayout(context);
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(SURFACE_CONTAINER);
        gradientDrawable.setCornerRadius(dpLite(14.0f));
        linearLayout.setBackground(gradientDrawable);
        linearLayout.setPadding(dp(context, 14.0f), dp(context, 16.0f), dp(context, 14.0f), dp(context, 16.0f));
        android.widget.FrameLayout.LayoutParams layoutParams = new android.widget.FrameLayout.LayoutParams(-1, -2);
        layoutParams.setMargins(dp(context, 12.0f), dp(context, 4.0f), dp(context, 12.0f), dp(context, 8.0f));
        linearLayout.setLayoutParams(layoutParams);
        linearLayout.addView(text(context, str, TITLE, 16.0f, 8388611), rootLp());
        linearLayout.addView(text(context, str2, -6643546, 12.0f, 8388611), rootLp());
        frameLayout.addView(linearLayout);
        if (i > 0) {
            android.view.View viewRedBadge = redBadge(context, i);
            android.widget.FrameLayout.LayoutParams layoutParams2 = new android.widget.FrameLayout.LayoutParams(-2, -2, 8388661);
            layoutParams2.setMargins(0, dp(context, 10.0f), dp(context, 18.0f), 0);
            frameLayout.addView(viewRedBadge, layoutParams2);
        }
        frameLayout.setLayoutParams(rootLp());
        frameLayout.setClickable(true);
        frameLayout.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda170(viewGroup, i2));
        return frameLayout;
    }

    private static android.widget.TextView redBadge(android.content.Context context, int i) {
        android.widget.TextView textViewText = text(context, i > 99 ? "99+" : java.lang.String.valueOf(i), -1, 10.0f, 17);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(1);
        gradientDrawable.setColor(-1754827);
        textViewText.setBackground(gradientDrawable);
        textViewText.setPadding(dp(context, 6.0f), dp(context, 2.0f), dp(context, 6.0f), dp(context, 2.0f));
        return textViewText;
    }

    private static android.widget.TextView redDot(android.content.Context context) {
        android.widget.TextView textView = new android.widget.TextView(context);
        textView.setText("");
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(1);
        gradientDrawable.setColor(-1754827);
        textView.setBackground(gradientDrawable);
        android.widget.LinearLayout.LayoutParams layoutParams = new android.widget.LinearLayout.LayoutParams(dp(context, 8.0f), dp(context, 8.0f));
        layoutParams.topMargin = dp(context, 3.0f);
        textView.setLayoutParams(layoutParams);
        return textView;
    }

    private static void buildMailSetting(android.content.Context context, android.view.ViewGroup viewGroup) {
        java.lang.String str;
        viewGroup.addView(backRow(context));
        viewGroup.addView(section(context, "邮箱设置"));
        android.widget.LinearLayout linearLayoutFilledCard = filledCard(context);
        linearLayoutFilledCard.addView(text(context, "邮箱地址", TITLE, 14.0f, 8388611), rootLp());
        android.widget.EditText editTextEdit = edit(context, com.tencent.qqlitepro.util.Config.mailAddr(context), "QQ 邮箱地址，如 123456@qq.com", 1);
        editTextEdit.setInputType(33);
        linearLayoutFilledCard.addView(editInCard(context, editTextEdit), inputLp());
        linearLayoutFilledCard.addView(text(context, "授权码", TITLE, 14.0f, 8388611), rootLp());
        android.widget.EditText editTextEdit2 = edit(context, com.tencent.qqlitepro.util.Config.mailAuthCode(context), "QQ 邮箱授权码（非 QQ 密码）", 1);
        editTextEdit2.setInputType(129);
        linearLayoutFilledCard.addView(editInCard(context, editTextEdit2), inputLp());
        java.lang.String strDefaultName = com.tencent.qqlitepro.mail.QqMailManager.defaultName();
        linearLayoutFilledCard.addView(text(context, "自定义名称（可选）", TITLE, 14.0f, 8388611), rootLp());
        java.lang.String strMailName = com.tencent.qqlitepro.util.Config.mailName(context);
        if (strDefaultName.isEmpty()) {
            str = "默认当前 QQ 昵称";
        } else {
            str = "默认当前 QQ 昵称：" + strDefaultName;
        }
        android.widget.EditText editTextEdit3 = edit(context, strMailName, str, 1);
        linearLayoutFilledCard.addView(editInCard(context, editTextEdit3), inputLp());
        viewGroup.addView(linearLayoutFilledCard);
        viewGroup.addView(text(context, "授权码获取：QQ 邮箱网页版 → 设置 → 账户 → 开启 IMAP/SMTP 服务 → 生成授权码。服务器以 QQ 官方为准（imap.qq.com:993 / smtp.qq.com:465）。", HINT, 11.0f, 8388611));
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "验证并保存", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda121(editTextEdit, editTextEdit2, editTextEdit3, context, viewGroup)));
        makeGroupGap(viewGroup);
        addResetButton(context, viewGroup, "清除邮箱配置", 17, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda122(context));
    }

    static /* synthetic */ void lambda$buildMailSetting$143(android.widget.EditText editText, android.widget.EditText editText2, android.widget.EditText editText3, android.content.Context context, android.view.ViewGroup viewGroup) {
        java.lang.String strTrim = editText.getText() == null ? "" : editText.getText().toString().trim();
        java.lang.String strTrim2 = editText2.getText() == null ? "" : editText2.getText().toString().trim();
        java.lang.String strTrim3 = editText3.getText() != null ? editText3.getText().toString().trim() : "";
        if (strTrim.isEmpty() || strTrim2.isEmpty()) {
            toast(context, "邮箱地址和授权码不能为空");
            return;
        }
        com.tencent.qqlitepro.util.Config.setMailConfig(context, strTrim, strTrim2, strTrim3);
        toast(context, "正在验证连接...");
        new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda25(context, strTrim, strTrim2, new android.os.Handler(android.os.Looper.getMainLooper()), viewGroup), "mail-verify").start();
    }

    static /* synthetic */ void lambda$buildMailSetting$141(com.tencent.qqlitepro.mail.QqMailManager.VerifyResult verifyResult, android.content.Context context, android.view.ViewGroup viewGroup) {
        if (verifyResult.ok) {
            com.tencent.qqlitepro.util.Config.setMailVerified(context, true);
            com.tencent.qqlitepro.mail.QqMailManager.ensurePolling(context);
            toast(context, "验证成功，已进入邮箱管理");
            refreshPage(viewGroup, 16);
            com.tencent.qqlitepro.hook.ChatCardInjector.refreshChatList();
            return;
        }
        showMailError(context, "验证失败", verifyResult.message);
    }

    static /* synthetic */ void lambda$buildMailSetting$144(android.content.Context context) {
        com.tencent.qqlitepro.util.Config.resetMail(context);
        com.tencent.qqlitepro.mail.QqMailManager.stopPolling();
        com.tencent.qqlitepro.hook.ChatCardInjector.refreshChatList();
    }

    private static void showMailError(android.content.Context context, java.lang.String str, java.lang.String str2) {
        try {
            new android.app.AlertDialog.Builder(context).setTitle(str).setMessage(str2 == null ? "未知错误" : str2).setPositiveButton("知道了", (android.content.DialogInterface.OnClickListener) null).show();
        } catch (java.lang.Throwable unused) {
            toast(context, str2);
        }
    }

    private static void buildMailInbox(android.content.Context context, android.view.ViewGroup viewGroup) {
        viewGroup.addView(mailBackRow(context, viewGroup, 16));
        viewGroup.addView(section(context, "收件箱"));
        viewGroup.addView(saveButton(context, "刷新收件箱", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda51(context, viewGroup)));
        viewGroup.addView(gap(context, 8.0f));
        viewGroup.addView(saveButton(context, "一键已读", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda52(context, viewGroup)));
        viewGroup.addView(gap(context, 8.0f));
        java.lang.String strMailWebBg = com.tencent.qqlitepro.util.Config.mailWebBg(context);
        viewGroup.addView(saveButton(context, (strMailWebBg.isEmpty() || !new java.io.File(strMailWebBg).exists()) ? "网页渲染背景图（默认白底）" : "网页渲染背景图（已自定义）", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda53(viewGroup)));
        makeGroupGap(viewGroup);
        scheduleInboxAutoRefresh(context, viewGroup);
        java.util.List<com.google.gson.JsonObject> mailCacheList = parseMailCacheList(com.tencent.qqlitepro.util.Config.mailInboxCache(context));
        if (mailCacheList.isEmpty()) {
            viewGroup.addView(text(context, "收件箱为空，点击上方「刷新收件箱」拉取", HINT, 12.0f, 8388611));
            return;
        }
        for (int i = 0; i < mailCacheList.size(); i++) {
            viewGroup.addView(mailRow(context, mailCacheList.get(i), i, viewGroup));
        }
    }

    static /* synthetic */ void lambda$buildMailInbox$147(android.content.Context context, android.view.ViewGroup viewGroup) {
        toast(context, "正在拉取...");
        new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda136(context, new android.os.Handler(android.os.Looper.getMainLooper()), viewGroup), "mail-fetch").start();
    }

    static /* synthetic */ void lambda$buildMailInbox$146(android.content.Context context, android.os.Handler handler, android.view.ViewGroup viewGroup) {
        try {
            com.tencent.qqlitepro.mail.QqMailManager.pollInbox(context);
        } catch (java.lang.Throwable unused) {
        }
        handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda166(viewGroup));
    }

    static /* synthetic */ void lambda$buildMailInbox$148(android.content.Context context, android.view.ViewGroup viewGroup) {
        java.util.List<com.google.gson.JsonObject> mailCacheList = parseMailCacheList(com.tencent.qqlitepro.util.Config.mailInboxCache(context));
        boolean z = false;
        for (com.google.gson.JsonObject jsonObject : mailCacheList) {
            if (!bool(jsonObject, "read", false)) {
                z = true;
                jsonObject.addProperty("read", (java.lang.Boolean) true);
            }
        }
        if (z) {
            com.tencent.qqlitepro.util.Config.setMailInbox(context, cacheToJson(mailCacheList), 0, com.tencent.qqlitepro.util.Config.mailLastUid(context));
        }
        toast(context, z ? "已全部标记为已读" : "没有未读邮件");
        refreshPage(viewGroup, 18);
        com.tencent.qqlitepro.hook.ChatCardInjector.refreshChatList();
    }

    private static void scheduleInboxAutoRefresh(android.content.Context context, android.view.ViewGroup viewGroup) {
        int i = sInboxAutoGen + 1;
        sInboxAutoGen = i;
        android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        handler.postDelayed(new com.tencent.qqlitepro.hook.SettingsInjector.AnonymousClass10(i, viewGroup, new boolean[]{false}, context, handler), 6000L);
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.hook.SettingsInjector$10, reason: invalid class name */
    static class AnonymousClass10 implements java.lang.Runnable {
        final /* synthetic */ boolean[] val$busy;
        final /* synthetic */ android.content.Context val$c;
        final /* synthetic */ int val$gen;
        final /* synthetic */ android.view.ViewGroup val$group;
        final /* synthetic */ android.os.Handler val$h;

        AnonymousClass10(int i, android.view.ViewGroup viewGroup, boolean[] zArr, android.content.Context context, android.os.Handler handler) {
            this.val$gen = i;
            this.val$group = viewGroup;
            this.val$busy = zArr;
            this.val$c = context;
            this.val$h = handler;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (this.val$gen == com.tencent.qqlitepro.hook.SettingsInjector.sInboxAutoGen && com.tencent.qqlitepro.hook.SettingsInjector.sPageGroup == this.val$group && com.tencent.qqlitepro.hook.SettingsInjector.sCurrentPage == 18) {
                boolean[] zArr = this.val$busy;
                if (zArr[0]) {
                    return;
                }
                zArr[0] = true;
                new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$10$$ExternalSyntheticLambda1(this.val$c, this.val$h, this.val$busy, this.val$gen, this.val$group), "mail-inbox-auto").start();
            }
        }

        static /* synthetic */ void lambda$run$1(android.content.Context context, android.os.Handler handler, boolean[] zArr, int i, android.view.ViewGroup viewGroup) {
            try {
                com.tencent.qqlitepro.mail.QqMailManager.pollInbox(context);
            } catch (java.lang.Throwable unused) {
            }
            handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$10$$ExternalSyntheticLambda0(zArr, i, viewGroup));
        }

        static /* synthetic */ void lambda$run$0(boolean[] zArr, int i, android.view.ViewGroup viewGroup) {
            zArr[0] = false;
            if (i == com.tencent.qqlitepro.hook.SettingsInjector.sInboxAutoGen && com.tencent.qqlitepro.hook.SettingsInjector.sPageGroup == viewGroup && com.tencent.qqlitepro.hook.SettingsInjector.sCurrentPage == 18) {
                com.tencent.qqlitepro.hook.SettingsInjector.refreshPage(viewGroup, 18);
            }
        }
    }

    private static android.view.View mailRow(android.content.Context context, com.google.gson.JsonObject jsonObject, int i, android.view.ViewGroup viewGroup) {
        java.lang.String str;
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(SURFACE_CONTAINER);
        gradientDrawable.setCornerRadius(dpLite(12.0f));
        linearLayout.setBackground(gradientDrawable);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.leftMargin = dp(context, 12.0f);
        layoutParamsRootLp.rightMargin = dp(context, 12.0f);
        layoutParamsRootLp.bottomMargin = dp(context, 6.0f);
        linearLayout.setLayoutParams(layoutParamsRootLp);
        linearLayout.setPadding(dp(context, 12.0f), dp(context, 10.0f), dp(context, 12.0f), dp(context, 10.0f));
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
        java.lang.String str2 = str(jsonObject, "fromName");
        if (str2.isEmpty()) {
            str2 = str(jsonObject, "fromAddr");
        }
        if (str2.isEmpty()) {
            str2 = "(未知发件人)";
        }
        android.widget.TextView textViewText = text(context, str2, TITLE, 14.0f, 8388611);
        textViewText.setSingleLine(true);
        textViewText.setEllipsize(android.text.TextUtils.TruncateAt.END);
        java.lang.String str3 = str(jsonObject, "subject");
        if (str3.isEmpty()) {
            str3 = "(无主题)";
        }
        int size = mailAtts(jsonObject).size();
        if (size > 0) {
            str = "〔附件" + size + "〕";
        } else {
            str = "";
        }
        if (bool(jsonObject, "hasHtml", false)) {
            str = str + "〔网页〕";
        }
        android.widget.TextView textViewText2 = text(context, str + str3, -6643546, 12.0f, 8388611);
        textViewText2.setSingleLine(true);
        textViewText2.setEllipsize(android.text.TextUtils.TruncateAt.END);
        linearLayout2.addView(textViewText, rootLp());
        linearLayout2.addView(textViewText2, rootLp());
        linearLayout.addView(linearLayout2);
        android.widget.LinearLayout linearLayout3 = new android.widget.LinearLayout(context);
        linearLayout3.setOrientation(1);
        linearLayout3.setGravity(5);
        linearLayout3.addView(text(context, str(jsonObject, "timeStr"), HINT, 10.0f, 5), rootLp());
        if (!bool(jsonObject, "read", false)) {
            linearLayout3.addView(redDot(context));
        }
        linearLayout.addView(linearLayout3);
        linearLayout.setClickable(true);
        linearLayout.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda133(i, viewGroup));
        return linearLayout;
    }

    static /* synthetic */ void lambda$mailRow$150(int i, android.view.ViewGroup viewGroup, android.view.View view) {
        sMailDetailIndex = i;
        openPage(viewGroup, 19);
    }

    private static void buildMailWebBg(android.content.Context context, android.view.ViewGroup viewGroup) {
        viewGroup.addView(mailBackRow(context, viewGroup, 18));
        viewGroup.addView(section(context, "网页渲染背景图"));
        java.lang.String strMailWebBg = com.tencent.qqlitepro.util.Config.mailWebBg(context);
        boolean z = !strMailWebBg.isEmpty() && new java.io.File(strMailWebBg).exists();
        android.widget.LinearLayout linearLayoutFilledCard = filledCard(context);
        linearLayoutFilledCard.addView(text(context, z ? "当前：已使用自定义背景图" : "当前：默认白底（未设置背景图）", TITLE, 13.0f, 8388611), rootLp());
        if (z) {
            try {
                android.graphics.Bitmap bitmapDecodeFile = android.graphics.BitmapFactory.decodeFile(strMailWebBg);
                if (bitmapDecodeFile != null) {
                    android.widget.ImageView imageView = new android.widget.ImageView(context);
                    imageView.setImageBitmap(bitmapDecodeFile);
                    imageView.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                    android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
                    layoutParamsRootLp.height = dp(context, 130.0f);
                    layoutParamsRootLp.topMargin = dp(context, 6.0f);
                    imageView.setClickable(true);
                    imageView.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda10(context, strMailWebBg));
                    linearLayoutFilledCard.addView(imageView, layoutParamsRootLp);
                }
            } catch (java.lang.Throwable unused) {
            }
        }
        linearLayoutFilledCard.addView(text(context, "背景图按视口等比铺满邮件网页，正文保持透明、文字加同心光晕，确保清晰可读；点击缩略图可全屏查看。", HINT, 11.0f, 8388611), rootLp());
        viewGroup.addView(linearLayoutFilledCard);
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, z ? "更换底图" : "选择底图", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda11()));
        viewGroup.addView(gap(context, 8.0f));
        viewGroup.addView(saveButton(context, "恢复默认", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda12(context, viewGroup)));
    }

    static /* synthetic */ void lambda$buildMailWebBg$153(android.content.Context context, android.view.ViewGroup viewGroup) {
        com.tencent.qqlitepro.util.Config.setMailWebBg(context, "");
        try {
            java.io.File[] fileArrListFiles = new java.io.File(context.getFilesDir(), "mail_bg").listFiles();
            if (fileArrListFiles != null) {
                for (java.io.File file : fileArrListFiles) {
                    file.delete();
                }
            }
        } catch (java.lang.Throwable unused) {
        }
        toast(context, "已恢复默认白底");
        refreshPage(viewGroup, 22);
    }

    private static long copyUriToFile(android.content.Context context, android.net.Uri uri, java.io.File file) throws java.lang.Exception {
        java.io.InputStream inputStreamOpenInputStream;
        if ("file".equals(uri.getScheme())) {
            inputStreamOpenInputStream = new java.io.FileInputStream(new java.io.File(uri.getPath()));
        } else {
            inputStreamOpenInputStream = context.getContentResolver().openInputStream(uri);
        }
        if (inputStreamOpenInputStream == null) {
            throw new java.lang.RuntimeException("无法读取所选文件");
        }
        java.io.FileOutputStream fileOutputStream = new java.io.FileOutputStream(file);
        try {
            byte[] bArr = new byte[8192];
            long j = 0;
            while (true) {
                int i = inputStreamOpenInputStream.read(bArr);
                if (i > 0) {
                    fileOutputStream.write(bArr, 0, i);
                    j += (long) i;
                } else {
                    try {
                        break;
                    } catch (java.lang.Throwable unused) {
                    }
                }
            }
            inputStreamOpenInputStream.close();
            try {
                fileOutputStream.flush();
                fileOutputStream.close();
            } catch (java.lang.Throwable unused2) {
            }
            return j;
        } catch (java.lang.Throwable thRethrow14) {
            try {
                inputStreamOpenInputStream.close();
            } catch (java.lang.Throwable unused3) {
            }
            try {
                fileOutputStream.flush();
                fileOutputStream.close();
                throw thRethrow14;
            } catch (java.lang.Throwable unused4) {
                throw thRethrow14;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void handleMailBgPicked(android.app.Activity activity, android.net.Uri uri) {
        android.content.Context context = null;
        if (uri == null) {
            return;
        }
        if (activity != null) {
            context = activity;
        } else {
            android.view.ViewGroup viewGroup = sPageGroup;
            if (viewGroup == null) {
                return;
            }
            context = viewGroup.getContext();
        }
        if (context == null) {
            return;
        }
        android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        toast(context, "正在保存背景图...");
        new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda210(context, uri, handler), "mail-bg-pick").start();
    }

    static /* synthetic */ void lambda$handleMailBgPicked$156(android.content.Context context, android.net.Uri uri, android.os.Handler handler) {
        try {
            java.io.File file = new java.io.File(context.getFilesDir(), "mail_bg");
            if (!file.exists() && !file.mkdirs()) {
                throw new java.lang.RuntimeException("无法创建目录");
            }
            java.io.File[] fileArrListFiles = file.listFiles();
            if (fileArrListFiles != null) {
                for (java.io.File file2 : fileArrListFiles) {
                    file2.delete();
                }
            }
            java.lang.String strUriDisplayName = uriDisplayName(context, uri);
            if (strUriDisplayName == null || strUriDisplayName.isEmpty()) {
                strUriDisplayName = "bg.png";
            }
            java.io.File file3 = new java.io.File(file, java.lang.System.currentTimeMillis() + "_" + strUriDisplayName.replaceAll("[\\\\/:*?\"<>|\\r\\n\\t]", "_"));
            if (copyUriToFile(context, uri, file3) <= 0) {
                throw new java.lang.RuntimeException("图片内容为空");
            }
            com.tencent.qqlitepro.util.Config.setMailWebBg(context, file3.getAbsolutePath());
            handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda195(context));
        } catch (java.lang.Throwable thRethrow14) {
            java.lang.String strValueOf = java.lang.String.valueOf(thRethrow14);
            com.tencent.qqlitepro.util.Log.w("设置网页渲染背景图失败: " + strValueOf);
            handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda196(context, strValueOf));
        }
    }

    static /* synthetic */ void lambda$handleMailBgPicked$154(android.content.Context context) {
        toast(context, "背景图已设置");
        if (sPageGroup == null || sCurrentPage != 22) {
            return;
        }
        refreshPage(sPageGroup, 22);
    }

    private static void buildMailDetail(android.content.Context context, android.view.ViewGroup viewGroup) {
        long asLong = 0L;
        viewGroup.addView(mailBackRow(context, viewGroup, 18));
        viewGroup.addView(section(context, "邮件详情"));
        int i = sMailDetailIndex;
        java.util.List<com.google.gson.JsonObject> mailCacheList = parseMailCacheList(com.tencent.qqlitepro.util.Config.mailInboxCache(context));
        if (i < 0 || i >= mailCacheList.size()) {
            viewGroup.addView(text(context, "邮件不存在或缓存已更新", HINT, 12.0f, 8388611));
            return;
        }
        com.google.gson.JsonObject jsonObject = mailCacheList.get(i);
        markMailRead(context, i);
        long asLong2 = 0;
        if (!jsonObject.has("hasHtml") || !jsonObject.has("atts")) {
            try {
                asLong = jsonObject.has("uid") ? jsonObject.get("uid").getAsLong() : 0L;
            } catch (java.lang.Throwable unused) {
            }
            if (asLong > 0) {
                viewGroup.addView(text(context, "正在解析该邮件的网页正文与附件，请稍候...", HINT, 12.0f, 8388611));
                new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda36(context, asLong, new android.os.Handler(android.os.Looper.getMainLooper())), "mail-upgrade").start();
            }
        }
        com.google.gson.JsonArray jsonArrayMailAtts = mailAtts(jsonObject);
        java.lang.String str = str(jsonObject, "contentType");
        if (bool(jsonObject, "hasHtml", false)) {
            str = str.isEmpty() ? "text/html（网页）" : str + "（网页）";
        }
        if (jsonArrayMailAtts.size() > 0) {
            str = str + " · 含 " + jsonArrayMailAtts.size() + " 个附件/图片";
        }
        android.widget.LinearLayout linearLayoutFilledCard = filledCard(context);
        linearLayoutFilledCard.addView(label(context, "发件人", str(jsonObject, "fromName")), rootLp());
        linearLayoutFilledCard.addView(label(context, "发件邮箱", str(jsonObject, "fromAddr")), rootLp());
        linearLayoutFilledCard.addView(label(context, "收件人", str(jsonObject, "to")), rootLp());
        linearLayoutFilledCard.addView(label(context, "主题", str(jsonObject, "subject")), rootLp());
        linearLayoutFilledCard.addView(label(context, "发送时间", str(jsonObject, "timeStr")), rootLp());
        linearLayoutFilledCard.addView(label(context, "内容类型", str), rootLp());
        viewGroup.addView(linearLayoutFilledCard);
        makeGroupGap(viewGroup);
        try {
            if (jsonObject.has("uid")) {
                asLong2 = jsonObject.get("uid").getAsLong();
            }
        } catch (java.lang.Throwable unused2) {
        }
        java.lang.String strNormalizePlainBody = normalizePlainBody(str(jsonObject, "body"));
        java.lang.String str2 = str(jsonObject, "htmlPath");
        boolean z = !str2.isEmpty() && new java.io.File(str2).isFile();
        if (!z && looksLikeHtml(strNormalizePlainBody)) {
            str2 = com.tencent.qqlitepro.mail.QqMailManager.writeHtmlBody(context, asLong2, strNormalizePlainBody);
            z = !str2.isEmpty() && new java.io.File(str2).isFile();
        }
        if (z) {
            viewGroup.addView(section(context, "正文（网页）"));
            viewGroup.addView(mailHtmlLinkRow(context, str2, asLong2));
            makeGroupGap(viewGroup);
        }
        viewGroup.addView(section(context, z ? "正文文本（长按可复制）" : "正文（长按可复制）"));
        if (strNormalizePlainBody.isEmpty()) {
            strNormalizePlainBody = "(无正文内容)";
        }
        android.view.View viewSelectableText = selectableText(context, strNormalizePlainBody, TITLE, 13.0f);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.leftMargin = dp(context, 12.0f);
        layoutParamsRootLp.rightMargin = dp(context, 12.0f);
        viewGroup.addView(viewSelectableText, layoutParamsRootLp);
        if (jsonArrayMailAtts.size() > 0) {
            makeGroupGap(viewGroup);
            viewGroup.addView(section(context, "附件与图片（可查看 / 下载）"));
            for (int i2 = 0; i2 < jsonArrayMailAtts.size(); i2++) {
                try {
                    viewGroup.addView(mailAttRow(context, jsonArrayMailAtts.get(i2).getAsJsonObject()));
                } catch (java.lang.Throwable unused3) {
                }
            }
        }
    }

    static /* synthetic */ void lambda$buildMailDetail$157(boolean z, android.content.Context context) {
        if (sPageGroup == null || sCurrentPage != 19) {
            return;
        }
        if (z) {
            refreshPage(sPageGroup, 19);
        } else {
            toast(context, "该邮件内容解析失败（可能已被删除）");
        }
    }

    private static boolean looksLikeHtml(java.lang.String str) {
        if (str == null || str.length() < 12) {
            return false;
        }
        java.lang.String lowerCase = str.toLowerCase(java.util.Locale.ROOT);
        if (!lowerCase.contains("<html") && !lowerCase.contains("<!doctype") && !lowerCase.contains("<body") && !lowerCase.contains("<div") && !lowerCase.contains("<table") && !lowerCase.contains("<span") && !lowerCase.contains("<font") && !lowerCase.contains("<p>") && !lowerCase.contains("<br")) {
            return false;
        }
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("<[a-zA-Z!/][^>]{0,200}>").matcher(lowerCase);
        int i = 0;
        while (matcher.find()) {
            i++;
            if (i >= 3) {
                return true;
            }
        }
        return i >= 1 && lowerCase.contains("</");
    }

    private static java.lang.String normalizePlainBody(java.lang.String str) {
        int i;
        if (str == null || str.isEmpty()) {
            return "";
        }
        java.lang.String strReplace = str.replace("\r\n", "\n").replace('\r', '\n');
        try {
            java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("&#(?:x([0-9a-fA-F]{1,6})|(\\d{1,7}));").matcher(strReplace);
            java.lang.StringBuffer stringBuffer = new java.lang.StringBuffer();
            while (matcher.find()) {
                try {
                    i = matcher.group(1) != null ? java.lang.Integer.parseInt(matcher.group(1), 16) : java.lang.Integer.parseInt(matcher.group(2));
                } catch (java.lang.Throwable unused) {
                    i = -1;
                }
                matcher.appendReplacement(stringBuffer, java.util.regex.Matcher.quoteReplacement((i <= 0 || i > 1114111) ? "" : new java.lang.String(java.lang.Character.toChars(i))));
            }
            matcher.appendTail(stringBuffer);
            strReplace = stringBuffer.toString();
        } catch (java.lang.Throwable unused2) {
        }
        java.lang.String strReplace2 = strReplace.replace("&nbsp;", " ").replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&#39;", "'");
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        boolean z = true;
        for (java.lang.String str2 : strReplace2.split("\n", -1)) {
            java.lang.String strTrim = str2.replace('\t', ' ').replaceAll("[ \\u00A0\\u3000]+", " ").trim();
            if (strTrim.isEmpty()) {
                if (sb.length() != 0 && !z) {
                    z = true;
                }
            } else {
                z = false;
            }
            sb.append(strTrim);
            sb.append('\n');
        }
        return sb.toString().trim();
    }

    private static com.google.gson.JsonArray mailAtts(com.google.gson.JsonObject jsonObject) {
        try {
            if (jsonObject.has("atts") && jsonObject.get("atts").isJsonArray()) {
                return jsonObject.getAsJsonArray("atts");
            }
        } catch (java.lang.Throwable unused) {
        }
        return new com.google.gson.JsonArray();
    }

    private static android.view.View mailHtmlLinkRow(android.content.Context context, java.lang.String str, long j) {
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(SURFACE_CONTAINER);
        gradientDrawable.setCornerRadius(dpLite(12.0f));
        linearLayout.setBackground(gradientDrawable);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.leftMargin = dp(context, 12.0f);
        layoutParamsRootLp.rightMargin = dp(context, 12.0f);
        layoutParamsRootLp.bottomMargin = dp(context, 6.0f);
        linearLayout.setLayoutParams(layoutParamsRootLp);
        linearLayout.setPadding(dp(context, 12.0f), dp(context, 10.0f), dp(context, 12.0f), dp(context, 10.0f));
        java.lang.String name = new java.io.File(str).getName();
        android.widget.TextView textViewText = text(context, name.isEmpty() ? "body.html" : name, -13669408, 13.0f, 8388611);
        textViewText.setPaintFlags(textViewText.getPaintFlags() | 8);
        textViewText.setSingleLine(true);
        textViewText.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        linearLayout.addView(textViewText, rootLp());
        linearLayout.addView(text(context, "点击用浏览器打开阅读", HINT, 11.0f, 8388611), rootLp());
        linearLayout.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda214(j, name));
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void openMailHtmlInBrowser(android.content.Context context, long j, java.lang.String str) {
        if (context == null) {
            return;
        }
        try {
            com.tencent.qqlitepro.http.HttpApiServer.start();
            int port = com.tencent.qqlitepro.http.HttpApiServer.getPort();
            java.lang.StringBuilder sb = new java.lang.StringBuilder("http://127.0.0.1:");
            sb.append(port);
            sb.append("/mail_html?uid=");
            sb.append(j);
            sb.append("&name=");
            if (str == null || str.isEmpty()) {
                str = "body.html";
            }
            sb.append(java.net.URLEncoder.encode(str, "UTF-8"));
            openBrowserChooser(context, sb.toString());
        } catch (java.lang.Throwable thRethrow14) {
            com.tencent.qqlitepro.util.Log.w("打开邮件网页失败: " + thRethrow14);
            toast(context, "打开失败：" + thRethrow14);
        }
    }

    public static java.lang.String wrapHtmlWithCss(java.lang.String str, java.lang.String str2, java.lang.String str3) {
        java.lang.String str4;
        java.lang.String str5;
        java.lang.String str6;
        int iIndexOf;
        boolean z = true;
        boolean z2 = (str2 == null || str2.isEmpty()) ? false : true;
        if (z2) {
            str5 = "html::before{background:url('" + str2.replace("'", "%27") + "') center center / cover no-repeat;}";
            str4 = "html{background:#ffffff !important;color-scheme:light !important;}html::before{content:'';position:fixed;top:0;left:0;right:0;bottom:0;z-index:-1;pointer-events:none;}";
        } else {
            str4 = "html{background:#f4f5f7 !important;color-scheme:light !important;}";
            str5 = "";
        }
        if (str3 == null || str3.isEmpty()) {
            str6 = "";
        } else {
            str6 = "<base href=\"" + str3.replace("\"", "%22") + "\">";
        }
        java.lang.String str7 = str6 + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\"><meta name=\"color-scheme\" content=\"light\"><style>html{-webkit-text-size-adjust:none;text-size-adjust:none;}" + str4 + str5 + "</style>";
        java.lang.String str8 = z2 ? "body{margin:0 !important;padding:16px 14px !important;border-radius:0 !important;background:transparent !important;color:#0d0e11 !important;box-sizing:border-box !important;word-break:break-word !important;overflow-wrap:break-word !important;font-family:-apple-system,'Noto Sans CJK SC','Source Han Sans SC','PingFang SC',sans-serif !important;}" : "body{margin:10px 8px !important;padding:12px 11px !important;border-radius:12px !important;background:#ffffff !important;color:#1b1c1f !important;box-sizing:border-box !important;word-break:break-word !important;overflow-wrap:break-word !important;font-family:-apple-system,'Noto Sans CJK SC','Source Han Sans SC','PingFang SC',sans-serif !important;}";
        java.lang.String str9 = z2 ? "text-shadow:0 0 2px rgba(255,255,255,0.5) !important;" : "";
        java.lang.String str10 = "<style>" + str4 + "*{-webkit-user-select:text !important;user-select:text !important;}html{-webkit-text-size-adjust:none !important;text-size-adjust:none !important;color-scheme:light !important;}" + str8 + (z2 ? "body,body *{background-color:transparent !important;background-image:none !important;}" : "") + "body,body *{font-size:13px !important;line-height:1.72 !important;max-width:100% !important;" + str9 + "box-sizing:border-box !important;}p{margin:0 0 10px !important;}h1,h2,h3,h4,h5,h6{line-height:1.4 !important;margin:14px 0 8px !important;font-weight:600 !important;color:#101114 !important;}h1{font-size:17px !important;}h2{font-size:16px !important;}h3{font-size:15px !important;}h4,h5,h6{font-size:14px !important;}h1:first-child,h2:first-child,h3:first-child,h4:first-child,p:first-child{margin-top:0 !important;}b,strong{font-weight:600 !important;color:#101114 !important;}img{max-width:100% !important;height:auto !important;border-radius:8px !important;margin:6px 0 !important;vertical-align:middle !important;}a{color:#2F6BE0 !important;text-decoration:none !important;word-break:break-all !important;}blockquote{margin:10px 0 !important;padding:8px 10px !important;border-left:3px solid #2F6BE0 !important;border-radius:0 8px 8px 0 !important;background:#f2f4f8 !important;color:#4a4f5a !important;}pre{white-space:pre-wrap !important;word-break:break-word !important;background:#f2f4f8 !important;border-radius:8px !important;padding:8px 9px !important;font-family:'Roboto Mono',monospace !important;font-size:12px !important;}code{background:#f2f4f8 !important;border-radius:5px !important;padding:1px 4px !important;font-family:'Roboto Mono',monospace !important;font-size:12px !important;}table{width:100% !important;max-width:100% !important;table-layout:fixed !important;border-collapse:collapse !important;margin:8px 0 !important;}td,th{padding:5px 6px !important;border:1px solid #e6e8ee !important;word-break:break-word !important;vertical-align:top !important;}th{background:#f2f4f8 !important;font-weight:600 !important;}ul,ol{padding-left:18px !important;margin:0 0 10px !important;}li{margin:3px 0 !important;}hr{border:0 !important;border-top:1px dashed #dfe2ea !important;margin:14px 0 !important;}font{font-size:inherit !important;}</style>";
        try {
            str = str.replaceAll("(?is)<meta[^>]*name\\s*=\\s*[\"']?viewport[\"']?[^>]*>", "");
        } catch (java.lang.Throwable unused) {
        }
        int iIndexOfIgnoreCase = indexOfIgnoreCase(str, "<head>");
        if (iIndexOfIgnoreCase >= 0) {
            int i = iIndexOfIgnoreCase + 6;
            str = str.substring(0, i) + str7 + str.substring(i);
        } else {
            int iIndexOfIgnoreCase2 = indexOfIgnoreCase(str, "<html");
            if (iIndexOfIgnoreCase2 < 0 || (iIndexOf = str.indexOf(62, iIndexOfIgnoreCase2)) <= 0) {
                z = false;
            } else {
                java.lang.StringBuilder sb = new java.lang.StringBuilder();
                int i2 = iIndexOf + 1;
                sb.append(str.substring(0, i2));
                sb.append("<head>");
                sb.append(str7);
                sb.append("</head>");
                sb.append(str.substring(i2));
                str = sb.toString();
            }
        }
        if (!z) {
            str = "<!DOCTYPE html><html><head>" + str7 + "</head><body>" + str + "</body></html>";
        }
        int iIndexOfIgnoreCase3 = indexOfIgnoreCase(str, "</body>");
        if (iIndexOfIgnoreCase3 >= 0) {
            return str.substring(0, iIndexOfIgnoreCase3) + str10 + str.substring(iIndexOfIgnoreCase3);
        }
        int iIndexOfIgnoreCase4 = indexOfIgnoreCase(str, "</html>");
        if (iIndexOfIgnoreCase4 >= 0) {
            return str.substring(0, iIndexOfIgnoreCase4) + str10 + str.substring(iIndexOfIgnoreCase4);
        }
        return str + str10;
    }

    private static int indexOfIgnoreCase(java.lang.String str, java.lang.String str2) {
        if (str == null || str2 == null) {
            return -1;
        }
        return str.toLowerCase(java.util.Locale.ROOT).indexOf(str2.toLowerCase(java.util.Locale.ROOT));
    }

    private static android.view.View mailAttRow(android.content.Context context, com.google.gson.JsonObject jsonObject) {
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(SURFACE_CONTAINER);
        gradientDrawable.setCornerRadius(dpLite(12.0f));
        linearLayout.setBackground(gradientDrawable);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.leftMargin = dp(context, 12.0f);
        layoutParamsRootLp.rightMargin = dp(context, 12.0f);
        layoutParamsRootLp.bottomMargin = dp(context, 6.0f);
        linearLayout.setLayoutParams(layoutParamsRootLp);
        linearLayout.setPadding(dp(context, 12.0f), dp(context, 10.0f), dp(context, 12.0f), dp(context, 8.0f));
        java.lang.String str = str(jsonObject, com.sun.mail.imap.IMAPStore.ID_NAME);
        boolean zBool = bool(jsonObject, "image", false);
        boolean zBool2 = bool(jsonObject, javax.mail.Part.INLINE, false);
        long asLong = 0;
        try {
            if (jsonObject.has("size")) {
                asLong = jsonObject.get("size").getAsLong();
            }
        } catch (java.lang.Throwable unused) {
        }
        java.lang.String str2 = str(jsonObject, "path");
        java.lang.String strHumanSize = humanSize(asLong);
        java.lang.String str3 = str(jsonObject, "mime");
        if (!str3.isEmpty()) {
            strHumanSize = strHumanSize + " · " + str3;
        }
        if (zBool2) {
            strHumanSize = strHumanSize + " · 内嵌";
        }
        android.widget.TextView textViewText = text(context, str.isEmpty() ? "(未命名)" : str, TITLE, 13.0f, 8388611);
        textViewText.setSingleLine(true);
        textViewText.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        linearLayout.addView(textViewText, rootLp());
        linearLayout.addView(text(context, strHumanSize, HINT, 11.0f, 8388611), rootLp());
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp2 = rootLp();
        layoutParamsRootLp2.topMargin = dp(context, 6.0f);
        linearLayout2.setLayoutParams(layoutParamsRootLp2);
        if (!str2.isEmpty() && new java.io.File(str2).exists()) {
            if (zBool) {
                linearLayout2.addView(mailSmallBtn(context, "查看", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda220(context, str2, str)));
            }
            linearLayout2.addView(mailSmallBtn(context, "下载", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda221(context, str, str2)));
        } else {
            linearLayout2.addView(text(context, "（内容未缓存：超过大小上限或读取失败）", HINT, 11.0f, 8388611));
        }
        linearLayout.addView(linearLayout2);
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void viewMailImage(android.content.Context context, java.lang.String str, java.lang.String str2) {
        try {
            android.graphics.Bitmap bitmapDecodeFile = android.graphics.BitmapFactory.decodeFile(str);
            if (bitmapDecodeFile == null) {
                toast(context, "无法解码该图片");
                return;
            }
            android.widget.ImageView imageView = new android.widget.ImageView(context);
            imageView.setImageBitmap(bitmapDecodeFile);
            imageView.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
            imageView.setBackgroundColor(-16777216);
            imageView.setAdjustViewBounds(true);
            new android.app.AlertDialog.Builder(context).setTitle(str2.isEmpty() ? "图片预览" : str2).setView(imageView).setPositiveButton("下载", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda26(context, str2, str)).setNegativeButton("关闭", (android.content.DialogInterface.OnClickListener) null).show();
        } catch (java.lang.Throwable thRethrow14) {
            toast(context, "预览失败：" + thRethrow14);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void downloadMailAtt(android.content.Context context, java.lang.String str, java.lang.String str2) {
        if (str2 == null || str2.isEmpty() || !new java.io.File(str2).exists()) {
            toast(context, "附件内容未缓存，请刷新收件箱后重试");
            return;
        }
        android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        toast(context, "正在保存...");
        new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda190(context, str2, str, handler), "mail-att-download").start();
    }

    static /* synthetic */ void lambda$downloadMailAtt$165(android.content.Context context, java.lang.String str, java.lang.String str2, android.os.Handler handler) {
        try {
            java.io.File file = new java.io.File(com.tencent.qqlitepro.util.Config.downloadDir(context));
            if (!file.exists() && !file.mkdirs()) {
                throw new java.lang.RuntimeException("无法创建保存目录");
            }
            java.io.File file2 = new java.io.File(str);
            if (str2 == null || str2.isEmpty()) {
                str2 = file2.getName();
            }
            java.lang.String strReplaceAll = str2.replaceAll("[\\\\/:*?\"<>|\\r\\n\\t]", "_");
            java.io.File file3 = new java.io.File(file, strReplaceAll);
            int i = 1;
            while (file3.exists()) {
                file3 = new java.io.File(file, i + "_" + strReplaceAll);
                i++;
            }
            java.io.FileInputStream fileInputStream = new java.io.FileInputStream(file2);
            java.io.FileOutputStream fileOutputStream = new java.io.FileOutputStream(file3);
            try {
                byte[] bArr = new byte[8192];
                while (true) {
                    int i2 = fileInputStream.read(bArr);
                    if (i2 > 0) {
                        fileOutputStream.write(bArr, 0, i2);
                    } else {
                        try {
                            break;
                        } catch (java.lang.Throwable unused) {
                        }
                    }
                }
                fileInputStream.close();
                try {
                    fileOutputStream.flush();
                    fileOutputStream.close();
                } catch (java.lang.Throwable unused2) {
                }
                handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda59(context, file3.getAbsolutePath()));
            } catch (java.lang.Throwable thRethrow14) {
                try {
                    fileInputStream.close();
                } catch (java.lang.Throwable unused3) {
                }
                try {
                    fileOutputStream.flush();
                    fileOutputStream.close();
                    throw thRethrow14;
                } catch (java.lang.Throwable unused4) {
                    throw thRethrow14;
                }
            }
        } catch (java.lang.Throwable th2) {
            handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda60(context, java.lang.String.valueOf(th2)));
        }
    }

    private static void markMailRead(android.content.Context context, int i) {
        try {
            java.util.List<com.google.gson.JsonObject> mailCacheList = parseMailCacheList(com.tencent.qqlitepro.util.Config.mailInboxCache(context));
            if (i >= 0 && i < mailCacheList.size()) {
                com.google.gson.JsonObject jsonObject = mailCacheList.get(i);
                if (!bool(jsonObject, "read", false)) {
                    jsonObject.addProperty("read", (java.lang.Boolean) true);
                    com.tencent.qqlitepro.util.Config.setMailInbox(context, cacheToJson(mailCacheList), java.lang.Math.max(0, com.tencent.qqlitepro.util.Config.mailUnreadCount(context) - 1), com.tencent.qqlitepro.util.Config.mailLastUid(context));
                }
            }
        } catch (java.lang.Throwable unused) {
        }
        com.tencent.qqlitepro.hook.ChatCardInjector.refreshChatList();
    }

    private static void buildMailSend(android.content.Context context, android.view.ViewGroup viewGroup) {
        android.widget.EditText editText;
        int i;
        viewGroup.addView(backRow(context));
        viewGroup.addView(section(context, "发送邮件"));
        android.widget.EditText[] editTextArr = new android.widget.EditText[1];
        android.widget.LinearLayout linearLayoutFilledCard = filledCard(context);
        linearLayoutFilledCard.addView(text(context, "收件人", -6643546, 12.0f, 8388611), rootLp());
        android.widget.EditText editTextEdit = edit(context, sMailToTxt, "多个邮箱用英文逗号分隔", 1);
        linearLayoutFilledCard.addView(editInCard(context, editTextEdit), inputLp());
        linearLayoutFilledCard.addView(text(context, "主题", -6643546, 12.0f, 8388611), rootLp());
        android.widget.EditText editTextEdit2 = edit(context, sMailSubjTxt, "邮件主题", 1);
        linearLayoutFilledCard.addView(editInCard(context, editTextEdit2), inputLp());
        linearLayoutFilledCard.addView(text(context, "格式", -6643546, 12.0f, 8388611), rootLp());
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        char c = 0;
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.topMargin = dp(context, 4.0f);
        layoutParamsRootLp.bottomMargin = dp(context, 10.0f);
        linearLayout.setLayoutParams(layoutParamsRootLp);
        android.view.View viewMailChip = mailChip(context, "纯文本", !sMailHtmlMode, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda98(editTextEdit, editTextEdit2, editTextArr, viewGroup));
        android.view.View viewMailChip2 = mailChip(context, "HTML 网页", sMailHtmlMode, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda99(editTextEdit, editTextEdit2, editTextArr, viewGroup));
        linearLayout.addView(viewMailChip, new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
        android.widget.LinearLayout.LayoutParams layoutParams = new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = dp(context, 6.0f);
        linearLayout.addView(viewMailChip2, layoutParams);
        linearLayoutFilledCard.addView(linearLayout);
        linearLayoutFilledCard.addView(text(context, "正文", -6643546, 12.0f, 8388611), rootLp());
        android.widget.EditText editTextEdit3 = edit(context, sMailBodyTxt, sMailHtmlMode ? "HTML 源码，如 <h3>标题</h3><p>正文</p>" : "邮件正文", 3);
        editTextEdit3.setMaxLines(6);
        editTextEdit3.setVerticalScrollBarEnabled(true);
        if (sMailHtmlMode) {
            editTextEdit3.setInputType(655361);
        }
        linearLayoutFilledCard.addView(editInCard(context, editTextEdit3), inputLp());
        editTextArr[0] = editTextEdit3;
        viewGroup.addView(linearLayoutFilledCard);
        sMailToEdit = editTextEdit;
        sMailSubjEdit = editTextEdit2;
        sMailBodyEdit = editTextEdit3;
        viewGroup.addView(section(context, "附件与图片"));
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp2 = rootLp();
        layoutParamsRootLp2.leftMargin = dp(context, 12.0f);
        layoutParamsRootLp2.rightMargin = dp(context, 12.0f);
        linearLayout2.setLayoutParams(layoutParamsRootLp2);
        android.view.View viewMailChip3 = mailChip(context, "＋ 添加附件", false, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda100());
        android.view.View viewMailChip4 = mailChip(context, "＋ 添加图片", false, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda102());
        linearLayout2.addView(viewMailChip3, new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
        android.widget.LinearLayout.LayoutParams layoutParams2 = new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams2.leftMargin = dp(context, 6.0f);
        linearLayout2.addView(viewMailChip4, layoutParams2);
        viewGroup.addView(linearLayout2);
        java.util.List<java.io.File> list = sMailAttach;
        if (list.isEmpty() && sMailImages.isEmpty()) {
            editText = editTextEdit3;
            i = 0;
        } else {
            android.widget.LinearLayout linearLayoutFilledCard2 = filledCard(context);
            linearLayoutFilledCard2.addView(text(context, "已选择 " + (list.size() + sMailImages.size()) + " 个文件（随邮件一并发送）", TITLE, 12.0f, 8388611), rootLp());
            java.util.Iterator<java.io.File> it = list.iterator();
            while (it.hasNext()) {
                linearLayoutFilledCard2.addView(mailPickedRow(context, viewGroup, editTextEdit, editTextEdit2, editTextArr[c], it.next(), false));
                editTextEdit3 = editTextEdit3;
                c = 0;
            }
            editText = editTextEdit3;
            i = 0;
            java.util.Iterator<java.io.File> it2 = sMailImages.iterator();
            while (it2.hasNext()) {
                linearLayoutFilledCard2.addView(mailPickedRow(context, viewGroup, editTextEdit, editTextEdit2, editTextArr[0], it2.next(), true));
            }
            viewGroup.addView(linearLayoutFilledCard2);
        }
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "发送邮件", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda103(editTextEdit, editTextEdit2, editText, context, viewGroup)));
        makeGroupGap(viewGroup);
        android.widget.LinearLayout linearLayout3 = new android.widget.LinearLayout(context);
        linearLayout3.setOrientation(1);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(i);
        gradientDrawable.setColor(-15461356);
        gradientDrawable.setCornerRadius(dpLite(12.0f));
        gradientDrawable.setStroke(1, -13743516);
        linearLayout3.setBackground(gradientDrawable);
        linearLayout3.setPadding(dp(context, 4.0f), dp(context, 8.0f), dp(context, 4.0f), dp(context, 6.0f));
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp3 = rootLp();
        layoutParamsRootLp3.leftMargin = dp(context, 12.0f);
        layoutParamsRootLp3.rightMargin = dp(context, 12.0f);
        linearLayout3.setLayoutParams(layoutParamsRootLp3);
        android.widget.ScrollView scrollView = new android.widget.ScrollView(context);
        scrollView.setLayoutParams(new android.widget.LinearLayout.LayoutParams(-1, dp(context, 160.0f)));
        android.widget.LinearLayout linearLayout4 = new android.widget.LinearLayout(context);
        linearLayout4.setOrientation(1);
        linearLayout4.setPadding(dp(context, 8.0f), dp(context, 4.0f), dp(context, 8.0f), dp(context, 4.0f));
        scrollView.addView(linearLayout4, rootLp());
        android.widget.TextView textViewText = text(context, mailLogDisplayText(), -7288592, 12.0f, 8388611);
        textViewText.setPadding(dp(context, 8.0f), dp(context, 4.0f), dp(context, 8.0f), dp(context, 4.0f));
        makeSelectable(textViewText);
        linearLayout4.addView(textViewText, rootLp());
        linearLayout3.addView(scrollView, rootLp());
        addLogTitleRow(context, linearLayout3, "发送日志", textViewText);
        viewGroup.addView(linearLayout3);
        sMailLogView = textViewText;
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "清空日志", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda104(viewGroup)));
    }

    static /* synthetic */ void lambda$buildMailSend$166(android.widget.EditText editText, android.widget.EditText editText2, android.widget.EditText[] editTextArr, android.view.ViewGroup viewGroup) {
        captureMailInputs(editText, editText2, editTextArr[0]);
        sMailHtmlMode = false;
        refreshPage(viewGroup, 20);
    }

    static /* synthetic */ void lambda$buildMailSend$167(android.widget.EditText editText, android.widget.EditText editText2, android.widget.EditText[] editTextArr, android.view.ViewGroup viewGroup) {
        captureMailInputs(editText, editText2, editTextArr[0]);
        sMailHtmlMode = true;
        refreshPage(viewGroup, 20);
    }

    static /* synthetic */ void lambda$buildMailSend$172(android.widget.EditText editText, android.widget.EditText editText2, android.widget.EditText editText3, android.content.Context context, android.view.ViewGroup viewGroup) {
        java.lang.String str = "";
        java.lang.String strTrim = editText.getText() == null ? "" : editText.getText().toString().trim();
        java.lang.String strTrim2 = editText2.getText() == null ? "" : editText2.getText().toString().trim();
        java.lang.String string = editText3.getText() == null ? "" : editText3.getText().toString();
        captureMailInputs(editText, editText2, editText3);
        if (strTrim.isEmpty()) {
            toast(context, "请填写收件人邮箱");
            return;
        }
        java.util.ArrayList arrayList = new java.util.ArrayList();
        arrayList.addAll(sMailAttach);
        arrayList.addAll(sMailImages);
        if (string.trim().isEmpty() && arrayList.isEmpty()) {
            toast(context, "请填写正文或添加附件");
            return;
        }
        boolean z = sMailHtmlMode;
        java.lang.StringBuilder sb = new java.lang.StringBuilder("发送至 ");
        sb.append(strTrim);
        sb.append("（");
        sb.append(z ? "HTML 网页" : "纯文本");
        if (!arrayList.isEmpty()) {
            str = " + " + arrayList.size() + " 个附件/图片";
        }
        sb.append(str);
        sb.append("）...");
        appendMailLog(sb.toString());
        updateMailLogView();
        new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda173(context, strTrim, strTrim2, string, z, arrayList, new android.os.Handler(android.os.Looper.getMainLooper()), viewGroup), "mail-send").start();
    }

    static /* synthetic */ void lambda$buildMailSend$170(com.tencent.qqlitepro.mail.QqMailManager.SendResult sendResult, android.content.Context context, android.view.ViewGroup viewGroup) {
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        sb.append(sendResult.ok ? "✔ 成功：" : "✘ 失败：");
        sb.append(sendResult.message);
        appendMailLog(sb.toString());
        updateMailLogView();
        toast(context, sendResult.ok ? "发送成功" : "发送失败");
        if (sendResult.ok) {
            clearMailSendState();
        }
        refreshPage(viewGroup, 20);
    }

    static /* synthetic */ void lambda$buildMailSend$173(android.view.ViewGroup viewGroup) {
        sMailLog.setLength(0);
        refreshPage(viewGroup, 20);
    }

    private static java.lang.String mailLogDisplayText() {
        java.lang.StringBuilder sb = sMailLog;
        return sb.length() > 0 ? sb.toString() : "（暂无日志）\n填写收件人与正文后点「发送邮件」，发送过程与结果会实时显示在这里。";
    }

    private static void appendMailLog(java.lang.String str) {
        java.lang.StringBuilder sb = sMailLog;
        sb.append(new java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(new java.util.Date()));
        sb.append(" ");
        sb.append(str);
        sb.append("\n");
        if (sb.length() > 20000) {
            sb.delete(0, com.tencent.qqlitepro.plugin.PluginEngine.LOG_MAX);
        }
    }

    private static void updateMailLogView() {
        android.widget.TextView textView = sMailLogView;
        if (textView == null) {
            return;
        }
        textView.setText(mailLogDisplayText());
        try {
            android.view.View view = (android.view.View) sMailLogView.getParent();
            if (view instanceof android.widget.ScrollView) {
                view.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda143(view));
            }
        } catch (java.lang.Throwable unused) {
        }
    }

    private static android.view.View mailChip(android.content.Context context, java.lang.String str, boolean z, java.lang.Runnable runnable) {
        android.widget.TextView textViewText = text(context, str, z ? -1 : BTN_TEXT, 13.0f, 17);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(z ? ACCENT : BTN_FILL);
        gradientDrawable.setCornerRadius(dpLite(12.0f));
        textViewText.setBackground(gradientDrawable);
        textViewText.setPadding(dp(context, 10.0f), dp(context, 10.0f), dp(context, 10.0f), dp(context, 10.0f));
        textViewText.setClickable(true);
        textViewText.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda79(runnable));
        return textViewText;
    }

    static /* synthetic */ void lambda$mailChip$175(java.lang.Runnable runnable, android.view.View view) {
        if (runnable != null) {
            runnable.run();
        }
    }

    private static android.view.View mailSmallBtn(android.content.Context context, java.lang.String str, java.lang.Runnable runnable) {
        android.widget.TextView textViewText = text(context, str, BTN_TEXT, 12.0f, 17);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(BTN_FILL);
        gradientDrawable.setCornerRadius(dpLite(10.0f));
        textViewText.setBackground(gradientDrawable);
        textViewText.setPadding(dp(context, 14.0f), dp(context, 7.0f), dp(context, 14.0f), dp(context, 7.0f));
        android.widget.LinearLayout.LayoutParams layoutParams = new android.widget.LinearLayout.LayoutParams(-2, -2);
        layoutParams.rightMargin = dp(context, 8.0f);
        textViewText.setLayoutParams(layoutParams);
        textViewText.setClickable(true);
        textViewText.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda29(runnable));
        return textViewText;
    }

    static /* synthetic */ void lambda$mailSmallBtn$176(java.lang.Runnable runnable, android.view.View view) {
        if (runnable != null) {
            runnable.run();
        }
    }

    private static android.view.View mailPickedRow(android.content.Context context, android.view.ViewGroup viewGroup, android.widget.EditText editText, android.widget.EditText editText2, android.widget.EditText editText3, java.io.File file, boolean z) {
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.topMargin = dp(context, 6.0f);
        linearLayout.setLayoutParams(layoutParamsRootLp);
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        sb.append(z ? "[图片] " : "[附件] ");
        sb.append(file.getName());
        android.widget.TextView textViewText = text(context, sb.toString(), TITLE, 12.0f, 8388611);
        textViewText.setSingleLine(true);
        textViewText.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        linearLayout2.addView(textViewText, rootLp());
        linearLayout2.addView(text(context, humanSize(file.length()), HINT, 10.0f, 8388611), rootLp());
        linearLayout.addView(linearLayout2);
        linearLayout.addView(mailSmallBtn(context, "移除", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda50(editText, editText2, editText3, z, file, viewGroup)));
        return linearLayout;
    }

    static /* synthetic */ void lambda$mailPickedRow$177(android.widget.EditText editText, android.widget.EditText editText2, android.widget.EditText editText3, boolean z, java.io.File file, android.view.ViewGroup viewGroup) {
        captureMailInputs(editText, editText2, editText3);
        if (z) {
            sMailImages.remove(file);
        } else {
            sMailAttach.remove(file);
        }
        refreshPage(viewGroup, 20);
    }

    private static void captureMailInputs(android.widget.EditText editText, android.widget.EditText editText2, android.widget.EditText editText3) {
        java.lang.String strTrim = sMailToTxt;
        java.lang.String strTrim2 = sMailSubjTxt;
        if (editText != null) {
            try {
                strTrim = editText.getText() == null ? sMailToTxt : editText.getText().toString().trim();
            } catch (java.lang.Throwable unused) {
            }
        }
        sMailToTxt = strTrim;
        if (editText2 != null) {
            try {
                strTrim2 = editText2.getText() == null ? sMailSubjTxt : editText2.getText().toString().trim();
            } catch (java.lang.Throwable unused2) {
            }
        }
        sMailSubjTxt = strTrim2;
        if (editText3 != null) {
            try {
                if (editText3.getText() != null) {
                    sMailBodyTxt = editText3.getText().toString();
                }
            } catch (java.lang.Throwable unused3) {
            }
        }
    }

    private static void clearMailSendState() {
        sMailToTxt = "";
        sMailSubjTxt = "";
        sMailBodyTxt = "";
        sMailHtmlMode = false;
        sMailAttach.clear();
        sMailImages.clear();
        sMailToEdit = null;
        sMailSubjEdit = null;
        sMailBodyEdit = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void launchMailPicker(int i) {
        java.lang.String str;
        android.app.Activity activityHostActivity = hostActivity();
        if (activityHostActivity == null) {
            android.view.ViewGroup viewGroup = sPageGroup;
            toast(viewGroup != null ? viewGroup.getContext() : null, "未获取宿主 Activity，无法调起选择器");
            return;
        }
        boolean z = i == REQ_MAIL_IMAGE || i == REQ_MAIL_BG;
        if (i == REQ_MAIL_BG) {
            str = "选择作为网页渲染背景的图片";
        } else {
            str = i == REQ_MAIL_IMAGE ? "选择要作为图片发送的图片" : "选择要作为附件发送的文件";
        }
        try {
            android.content.Intent intent = new android.content.Intent("android.intent.action.GET_CONTENT");
            intent.setType(z ? "image/*" : "*/*");
            if (!z) {
                intent.putExtra("android.intent.extra.MIME_TYPES", new java.lang.String[]{"*/*"});
            }
            intent.addCategory("android.intent.category.OPENABLE");
            activityHostActivity.startActivityForResult(android.content.Intent.createChooser(intent, str), i);
            com.tencent.qqlitepro.util.Log.i("已调起选择器 req=" + i + " act=" + activityHostActivity.getClass().getName());
        } catch (java.lang.Throwable thRethrow14) {
            com.tencent.qqlitepro.util.Log.w("调起选择器失败: " + thRethrow14);
            toast(activityHostActivity, "调起选择器失败：" + thRethrow14);
        }
    }

    private static android.app.Activity hostActivity() {
        android.view.ViewGroup viewGroup = sPageGroup;
        android.app.Activity activityUnwrapActivity = unwrapActivity(viewGroup != null ? viewGroup.getContext() : null);
        if (activityUnwrapActivity != null) {
            return activityUnwrapActivity;
        }
        android.app.Activity activity = sFileHost;
        if (activity != null) {
            return activity;
        }
        android.app.Activity activity2 = sPluginHost;
        if (activity2 != null) {
            return activity2;
        }
        try {
            java.lang.Class<?> cls = java.lang.Class.forName("android.app.ActivityThread");
            java.lang.Object objInvoke = cls.getMethod("currentActivityThread", new java.lang.Class[0]).invoke(null, new java.lang.Object[0]);
            java.lang.reflect.Field declaredField = cls.getDeclaredField("mActivities");
            declaredField.setAccessible(true);
            java.util.Map map = (java.util.Map) declaredField.get(objInvoke);
            if (map != null) {
                for (java.lang.Object obj : map.values()) {
                    java.lang.reflect.Field declaredField2 = obj.getClass().getDeclaredField("activity");
                    declaredField2.setAccessible(true);
                    java.lang.Object obj2 = declaredField2.get(obj);
                    if (obj2 instanceof android.app.Activity) {
                        return (android.app.Activity) obj2;
                    }
                }
            }
        } catch (java.lang.Throwable unused) {
        }
        return null;
    }

    private static android.app.Activity unwrapActivity(android.content.Context context) {
        android.app.Activity activity;
        int i = 0;
        while (true) {
            if (context instanceof android.content.ContextWrapper) {
                int i2 = i + 1;
                if (i < 12) {
                    if (context instanceof android.app.Activity) {
                        activity = (android.app.Activity) context;
                        break;
                    }
                    context = ((android.content.ContextWrapper) context).getBaseContext();
                    i = i2;
                }
            }
            activity = null;
            break;
        }
        return (activity == null && (context instanceof android.app.Activity)) ? (android.app.Activity) context : activity;
    }

    private static void refreshMailSendPage() {
        if (sPageGroup == null || sCurrentPage != 20) {
            return;
        }
        captureMailInputs(sMailToEdit, sMailSubjEdit, sMailBodyEdit);
        refreshPage(sPageGroup, 20);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void handleMailPicked(android.app.Activity activity, android.net.Uri uri, int i) {
        if (uri == null) {
            return;
        }
        android.content.Context context;
        if (activity != null) {
            context = activity;
        } else {
            android.view.ViewGroup viewGroup = sPageGroup;
            if (viewGroup == null) {
                return;
            }
            context = viewGroup.getContext();
        }
        if (context == null) {
            return;
        }
        new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda109(context, uri, i, new android.os.Handler(android.os.Looper.getMainLooper())), "mail-pick").start();
    }

    static /* synthetic */ void lambda$handleMailPicked$180(android.content.Context context, android.net.Uri uri, int i, android.os.Handler handler) {
        java.io.InputStream inputStreamOpenInputStream;
        try {
            java.lang.String strUriDisplayName = uriDisplayName(context, uri);
            if (strUriDisplayName == null || strUriDisplayName.isEmpty()) {
                java.lang.StringBuilder sb = new java.lang.StringBuilder();
                sb.append(i == REQ_MAIL_IMAGE ? "image_" : "file_");
                sb.append(java.lang.System.currentTimeMillis());
                strUriDisplayName = sb.toString();
            }
            java.lang.String strReplaceAll = strUriDisplayName.replaceAll("[\\\\/:*?\"<>|\\r\\n\\t]", "_");
            java.io.File file = new java.io.File(context.getFilesDir(), "mail_send");
            if (!file.exists() && !file.mkdirs()) {
                throw new java.lang.RuntimeException("无法创建临时目录");
            }
            java.io.File file2 = new java.io.File(file, java.lang.System.currentTimeMillis() + "_" + strReplaceAll);
            if ("file".equals(uri.getScheme())) {
                inputStreamOpenInputStream = new java.io.FileInputStream(new java.io.File(uri.getPath()));
            } else {
                inputStreamOpenInputStream = context.getContentResolver().openInputStream(uri);
            }
            if (inputStreamOpenInputStream == null) {
                throw new java.lang.RuntimeException("无法读取所选文件");
            }
            java.io.FileOutputStream fileOutputStream = new java.io.FileOutputStream(file2);
            try {
                byte[] bArr = new byte[8192];
                while (true) {
                    int i2 = inputStreamOpenInputStream.read(bArr);
                    if (i2 > 0) {
                        fileOutputStream.write(bArr, 0, i2);
                    } else {
                        try {
                            break;
                        } catch (java.lang.Throwable unused) {
                        }
                    }
                }
                inputStreamOpenInputStream.close();
                try {
                    fileOutputStream.flush();
                    fileOutputStream.close();
                } catch (java.lang.Throwable unused2) {
                }
                handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda174(i == REQ_MAIL_IMAGE, file2, context));
            } catch (java.lang.Throwable thRethrow14) {
                try {
                    inputStreamOpenInputStream.close();
                } catch (java.lang.Throwable unused3) {
                }
                try {
                    fileOutputStream.flush();
                    fileOutputStream.close();
                    throw thRethrow14;
                } catch (java.lang.Throwable unused4) {
                    throw thRethrow14;
                }
            }
        } catch (java.lang.Throwable th2) {
            java.lang.String strValueOf = java.lang.String.valueOf(th2);
            com.tencent.qqlitepro.util.Log.w("处理邮件附件选择失败: " + strValueOf);
            handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda175(context, strValueOf));
        }
    }

    static /* synthetic */ void lambda$handleMailPicked$178(boolean z, java.io.File file, android.content.Context context) {
        if (z) {
            sMailImages.add(file);
        } else {
            sMailAttach.add(file);
        }
        toast(context, "已添加：" + file.getName());
        refreshMailSendPage();
    }

    private static android.view.View mailBackRow(android.content.Context context, android.view.ViewGroup viewGroup, int i) {
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(context, 20.0f), dp(context, 14.0f), dp(context, 20.0f), dp(context, 14.0f));
        linearLayout.setLayoutParams(rootLp());
        linearLayout.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda71(viewGroup, i));
        linearLayout.addView(text(context, "←  返回", HINT, 14.0f, 8388611));
        return linearLayout;
    }

    private static android.view.View label(android.content.Context context, java.lang.String str, java.lang.String str2) {
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.addView(text(context, str, HINT, 11.0f, 8388611), rootLp());
        if (str2 == null || str2.isEmpty()) {
            str2 = "-";
        }
        android.widget.TextView textViewText = text(context, str2, TITLE, 14.0f, 8388611);
        textViewText.setPadding(0, dp(context, 2.0f), 0, dp(context, 8.0f));
        linearLayout.addView(textViewText, rootLp());
        return linearLayout;
    }

    private static java.util.List<com.google.gson.JsonObject> parseMailCacheList(java.lang.String str) {
        java.util.ArrayList arrayList = new java.util.ArrayList();
        if (str != null && !str.isEmpty()) {
            try {
                com.google.gson.JsonArray jsonArray = (com.google.gson.JsonArray) new com.google.gson.Gson().fromJson(str, com.google.gson.JsonArray.class);
                if (jsonArray != null) {
                    for (int i = 0; i < jsonArray.size(); i++) {
                        arrayList.add(jsonArray.get(i).getAsJsonObject());
                    }
                }
            } catch (java.lang.Throwable unused) {
            }
        }
        return arrayList;
    }

    private static java.lang.String cacheToJson(java.util.List<com.google.gson.JsonObject> list) {
        com.google.gson.JsonArray jsonArray = new com.google.gson.JsonArray();
        java.util.Iterator<com.google.gson.JsonObject> it = list.iterator();
        while (it.hasNext()) {
            jsonArray.add(it.next());
        }
        return jsonArray.toString();
    }

    private static java.lang.String str(com.google.gson.JsonObject jsonObject, java.lang.String str) {
        try {
            return (!jsonObject.has(str) || jsonObject.get(str).isJsonNull()) ? "" : jsonObject.get(str).getAsString();
        } catch (java.lang.Throwable unused) {
            return "";
        }
    }

    private static boolean bool(com.google.gson.JsonObject jsonObject, java.lang.String str, boolean z) {
        try {
            return (!jsonObject.has(str) || jsonObject.get(str).isJsonNull()) ? z : jsonObject.get(str).getAsBoolean();
        } catch (java.lang.Throwable unused) {
            return z;
        }
    }

    private static android.widget.LinearLayout filledCard(android.content.Context context) {
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(SURFACE_CONTAINER);
        gradientDrawable.setCornerRadius(dpLite(14.0f));
        linearLayout.setBackground(gradientDrawable);
        linearLayout.setPadding(dp(context, 12.0f), dp(context, 12.0f), dp(context, 12.0f), dp(context, 12.0f));
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.leftMargin = dp(context, 12.0f);
        layoutParamsRootLp.rightMargin = dp(context, 12.0f);
        layoutParamsRootLp.bottomMargin = dp(context, 6.0f);
        linearLayout.setLayoutParams(layoutParamsRootLp);
        return linearLayout;
    }

    private static android.view.View featureCardRow(android.content.Context context, com.tencent.qqlitepro.plugin.PluginEngine.Feature feature) {
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(SURFACE_CONTAINER);
        gradientDrawable.setCornerRadius(dpLite(14.0f));
        linearLayout.setBackground(gradientDrawable);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.leftMargin = dp(context, 12.0f);
        layoutParamsRootLp.rightMargin = dp(context, 12.0f);
        layoutParamsRootLp.bottomMargin = dp(context, 8.0f);
        linearLayout.setLayoutParams(layoutParamsRootLp);
        linearLayout.setPadding(dp(context, 12.0f), dp(context, 10.0f), dp(context, 12.0f), dp(context, 10.0f));
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setLayoutParams(new android.widget.LinearLayout.LayoutParams(-1, -2));
        android.widget.LinearLayout linearLayout3 = new android.widget.LinearLayout(context);
        linearLayout3.setOrientation(1);
        linearLayout3.setLayoutParams(new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
        android.widget.TextView textViewText = text(context, feature.name, TITLE, 13.0f, 8388611);
        textViewText.setTypeface(android.graphics.Typeface.DEFAULT, 1);
        textViewText.setPadding(0, 0, dp(context, 4.0f), dp(context, 1.0f));
        textViewText.setSingleLine(true);
        textViewText.setEllipsize(android.text.TextUtils.TruncateAt.END);
        java.lang.String desc = feature.getDesc();
        if (desc == null || desc.isEmpty()) {
            if (feature.isHook()) {
                desc = "Hook · " + feature.hookMethodName();
            } else {
                desc = "";
            }
        }
        if (desc != null && desc.contains("\n")) {
            desc = desc.substring(0, desc.indexOf(10));
        }
        if (desc == null || desc.isEmpty()) {
            desc = "（无描述）";
        }
        android.widget.TextView textViewText2 = text(context, desc, -6643546, 11.0f, 8388611);
        textViewText2.setSingleLine(true);
        textViewText2.setEllipsize(android.text.TextUtils.TruncateAt.END);
        linearLayout3.addView(textViewText, rootLp());
        linearLayout3.addView(textViewText2, rootLp());
        linearLayout2.addView(linearLayout3);
        boolean zIsHook = feature.isHook();
        android.widget.TextView textViewText3 = text(context, zIsHook ? "详情" : "运行", ACCENT, 12.0f, 17);
        textViewText3.setClickable(true);
        android.graphics.drawable.GradientDrawable gradientDrawable2 = new android.graphics.drawable.GradientDrawable();
        gradientDrawable2.setShape(0);
        gradientDrawable2.setColor(440261764);
        gradientDrawable2.setCornerRadius(dpLite(16.0f));
        textViewText3.setBackground(gradientDrawable2);
        textViewText3.setPadding(dp(context, 8.0f), dp(context, 4.0f), dp(context, 8.0f), dp(context, 4.0f));
        android.widget.LinearLayout.LayoutParams layoutParams = new android.widget.LinearLayout.LayoutParams(-2, dp(context, 26.0f));
        layoutParams.leftMargin = dp(context, 6.0f);
        textViewText3.setLayoutParams(layoutParams);
        textViewText3.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda77(zIsHook, context, feature));
        linearLayout2.addView(textViewText3);
        linearLayout.addView(linearLayout2, rootLp());
        android.widget.LinearLayout linearLayout4 = new android.widget.LinearLayout(context);
        linearLayout4.setOrientation(0);
        linearLayout4.setGravity(21);
        android.widget.LinearLayout.LayoutParams layoutParams2 = new android.widget.LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = dp(context, 6.0f);
        linearLayout4.setLayoutParams(layoutParams2);
        android.widget.CompoundButton compoundButtonCreateSwitch = createSwitch(context);
        compoundButtonCreateSwitch.setChecked(com.tencent.qqlitepro.plugin.PluginEngine.isFeatureEnabled(context, feature));
        compoundButtonCreateSwitch.setOnCheckedChangeListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda78(context, feature));
        linearLayout4.addView(compoundButtonCreateSwitch);
        linearLayout.addView(linearLayout4, rootLp());
        return linearLayout;
    }

    static /* synthetic */ void lambda$featureCardRow$182(boolean z, android.content.Context context, com.tencent.qqlitepro.plugin.PluginEngine.Feature feature, android.view.View view) {
        if (z) {
            hookFeatureDialog(context, feature);
        } else {
            com.tencent.qqlitepro.plugin.PluginEngine.runFeature(feature, null);
        }
    }

    private static void hookFeatureDialog(android.content.Context context, com.tencent.qqlitepro.plugin.PluginEngine.Feature feature) {
        android.app.Dialog dialog = new android.app.Dialog(context, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(context, 18.0f), dp(context, 14.0f), dp(context, 18.0f), dp(context, 16.0f));
        linearLayout.addView(text(context, "插件 Hook 详情", TITLE, 16.0f, 3), rootLp());
        java.lang.String strHookMethodName = feature.hookMethodName();
        int iLastIndexOf = strHookMethodName.lastIndexOf(46);
        java.lang.String strSubstring = iLastIndexOf >= 0 ? strHookMethodName.substring(iLastIndexOf + 1) : strHookMethodName;
        java.lang.String strSubstring2 = iLastIndexOf >= 0 ? strHookMethodName.substring(0, iLastIndexOf) : feature.name;
        linearLayout.addView(text(context, feature.pluginName() + " · v" + feature.pluginVersion(), -6643546, 12.0f, 3), rootLp());
        makeGroupGap(linearLayout);
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(1);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(SURFACE_CONTAINER);
        gradientDrawable.setCornerRadius(dpLite(14.0f));
        linearLayout2.setBackground(gradientDrawable);
        linearLayout2.setPadding(dp(context, 14.0f), dp(context, 12.0f), dp(context, 14.0f), dp(context, 12.0f));
        linearLayout2.setLayoutParams(rootLp());
        linearLayout2.addView(text(context, "宿主类（Class）", ACCENT, 12.0f, 3), rootLp());
        linearLayout2.addView(text(context, strSubstring2, TITLE, 13.0f, 3), rootLp());
        makeGroupGap(linearLayout2);
        linearLayout2.addView(text(context, "类方法（Method）", ACCENT, 12.0f, 3), rootLp());
        linearLayout2.addView(text(context, strSubstring, TITLE, 13.0f, 3), rootLp());
        java.lang.String desc = feature.getDesc();
        if (desc != null && !desc.isEmpty()) {
            makeGroupGap(linearLayout2);
            linearLayout2.addView(text(context, "描述", ACCENT, 12.0f, 3), rootLp());
            android.widget.TextView textViewText = text(context, desc, TITLE, 13.0f, 3);
            textViewText.setPadding(0, dp(context, 4.0f), 0, 0);
            linearLayout2.addView(textViewText, rootLp());
        }
        linearLayout.addView(linearLayout2);
        linearLayout.addView(switchRow(context, "启用该 Hook", "开启后自动挂载，关闭即卸载", com.tencent.qqlitepro.plugin.PluginEngine.isFeatureEnabled(context, feature), new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda138(context, feature)), rootLp());
        android.view.View viewSaveButton = saveButton(context, "关闭", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda205(dialog));
        marginBottom(viewSaveButton, 10.0f);
        linearLayout.addView(viewSaveButton);
        com.tencent.qqlitepro.hook.SettingsInjector.ScrollableCard scrollableCard = new com.tencent.qqlitepro.hook.SettingsInjector.ScrollableCard(context, linearLayout);
        scrollableCard.setPadding(0, dp(context, 14.0f), 0, dp(context, 14.0f));
        dialog.setContentView(scrollableCard);
        android.view.WindowManager.LayoutParams attributes = dialog.getWindow().getAttributes();
        attributes.width = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.94f);
        dialog.getWindow().setAttributes(attributes);
        dialog.show();
    }

    private static void addPluginFeaturesBlock(android.content.Context context, android.view.ViewGroup viewGroup, java.io.File file) {
        java.lang.String name = file == null ? null : file.getName();
        if (name != null && name.endsWith(".js")) {
            name = name.substring(0, name.length() - 3);
        }
        boolean z = false;
        for (com.tencent.qqlitepro.plugin.PluginEngine.Feature feature : com.tencent.qqlitepro.plugin.PluginEngine.features()) {
            java.lang.String strPluginBase = feature.pluginBase();
            if (strPluginBase != null && strPluginBase.endsWith(".js")) {
                strPluginBase = strPluginBase.substring(0, strPluginBase.length() - 3);
            }
            if (name != null && name.equals(strPluginBase)) {
                viewGroup.addView(featureCardRow(context, feature));
                z = true;
            }
        }
        if (z) {
            return;
        }
        android.widget.TextView textViewText = text(context, "（该插件暂无子功能）", -6643546, 12.0f, 3);
        textViewText.setPadding(dp(context, 4.0f), dp(context, 4.0f), 0, 0);
        viewGroup.addView(textViewText, rootLp());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void openPluginSettingsFor(android.content.Context context, java.io.File file) {
        try {
            com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo plugin = parsePlugin(readTextFile(file));
            if (plugin != null) {
                pluginSettingsDialog(context, file, plugin);
            } else {
                toast(context, "读取插件设置失败");
            }
        } catch (java.lang.Throwable thRethrow14) {
            com.tencent.qqlitepro.util.Log.w("打开插件设置失败: " + thRethrow14);
        }
    }

    private static void openPluginSettingsFor(android.content.Context context, com.tencent.qqlitepro.plugin.PluginEngine.Feature feature) {
        try {
            java.io.File file = new java.io.File(pluginDir(context), feature.pluginBase());
            com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo plugin = parsePlugin(readTextFile(file));
            if (plugin != null) {
                pluginSettingsDialog(context, file, plugin);
            } else {
                toast(context, "读取插件设置失败");
            }
        } catch (java.lang.Throwable thRethrow14) {
            com.tencent.qqlitepro.util.Log.w("打开插件设置失败: " + thRethrow14);
        }
    }

    private static void reloadPluginEngine(android.content.Context context) {
        if (context != null) {
            try {
                com.tencent.qqlitepro.plugin.PluginEngine.ensureLoaded(context);
                com.tencent.qqlitepro.plugin.PluginEngine.reload();
            } catch (java.lang.Throwable thRethrow14) {
                com.tencent.qqlitepro.util.Log.w("插件引擎重载失败: " + thRethrow14);
            }
        }
    }

    private static void reloadPluginAndRestart(android.content.Context context) {
        try {
            reloadPluginEngine(context);
        } catch (java.lang.Throwable thRethrow14) {
            com.tencent.qqlitepro.util.Log.w("插件重载失败: " + thRethrow14);
        }
        try {
            toast(context, "插件已变更，即将重启 QQMax 使其生效");
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda76(context), 400L);
        } catch (java.lang.Throwable unused) {
            restartHost(context);
        }
    }

    private static java.io.File pluginDir(android.content.Context context) {
        java.io.File file = new java.io.File(context.getFilesDir(), "qqlite_plugins");
        if (!file.exists()) {
            file.mkdirs();
        }
        return file;
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class PluginInfo {
        java.lang.String desc;
        boolean hasSettings;
        java.lang.String mainCode;
        java.lang.String name;
        java.util.List<java.lang.String[]> settings;
        java.lang.String version;

        PluginInfo() {
        }

        PluginInfo(java.lang.String str, java.lang.String str2, java.lang.String str3, boolean z, java.lang.String str4) {
            this(str, str2, str3, z, str4, null);
        }

        PluginInfo(java.lang.String str, java.lang.String str2, java.lang.String str3, boolean z, java.lang.String str4, java.util.List<java.lang.String[]> list) {
            this.name = str;
            this.desc = str2;
            this.version = str3;
            this.hasSettings = z;
            this.mainCode = str4;
            this.settings = list == null ? new java.util.ArrayList<>() : list;
        }
    }

    /* JADX WARN: Code duplicated, block: B:97:0x00b6 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:99:0x0137 A[SYNTHETIC] */
    private static com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo parsePlugin(java.lang.String str) {
        boolean z;
        int i;
        if (str == null || str.isEmpty()) {
            return null;
        }
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        java.util.ArrayList arrayList = new java.util.ArrayList();
        java.lang.String[] strArrSplit = str.split("\n", -1);
        int i2 = 0;
        boolean z2 = false;
        java.lang.String strTagVal = null;
        java.lang.String strTagVal2 = null;
        boolean zEqualsIgnoreCase = false;
        while (true) {
            if (i2 >= strArrSplit.length) {
                z = zEqualsIgnoreCase;
                i = -1;
                break;
            }
            java.lang.String str2 = strArrSplit[i2];
            java.lang.String strTrim = str2.trim();
            java.lang.String str3 = strTagVal;
            java.lang.String str4 = strTagVal2;
            z = zEqualsIgnoreCase;
            if (z2) {
                if (strTrim.startsWith("*")) {
                    strTrim = strTrim.substring(1).trim();
                }
                if (strTrim.startsWith("@name")) {
                    strTagVal = tagVal(str2, "@name");
                } else {
                    if (strTrim.startsWith("@description")) {
                        appendDesc(sb, tagVal(str2, "@description"));
                    } else if (strTrim.startsWith("@desc ")) {
                        appendDesc(sb, tagVal(str2, "@desc"));
                    } else {
                        if (strTrim.startsWith("@version")) {
                            strTagVal2 = tagVal(str2, "@version");
                            strTagVal = str3;
                            zEqualsIgnoreCase = z;
                        } else if (strTrim.startsWith("@hasSettings")) {
                            zEqualsIgnoreCase = "true".equalsIgnoreCase(tagVal(str2, "@hasSettings"));
                            strTagVal = str3;
                            strTagVal2 = str4;
                        } else if (strTrim.startsWith("@setting")) {
                            parseSettingLine(arrayList, str2, "@setting");
                        }
                        if (str2.contains("*/")) {
                            i = i2 + 1;
                            z = zEqualsIgnoreCase;
                            break;
                        }
                        i2++;
                    }
                    strTagVal = str3;
                }
                strTagVal2 = str4;
                zEqualsIgnoreCase = z;
                if (str2.contains("*/")) {
                    i = i2 + 1;
                    z = zEqualsIgnoreCase;
                    break;
                }
                i2++;
            } else {
                if (!strTrim.startsWith("/*")) {
                    if (!strTrim.startsWith("//")) {
                        i = i2;
                        strTagVal = str3;
                        strTagVal2 = str4;
                        break;
                    }
                    java.lang.String strTrim2 = strTrim.substring(2).trim();
                    if (strTrim2.startsWith("@name")) {
                        strTagVal = tagVal(strTrim2, "@name");
                    } else {
                        if (strTrim2.startsWith("@description") || strTrim2.startsWith("@desc ")) {
                            appendDesc(sb, tagVal(strTrim2, strTrim2.startsWith("@desc") ? "@desc" : "@description"));
                        } else if (strTrim2.startsWith("@version")) {
                            strTagVal2 = tagVal(strTrim2, "@version");
                            strTagVal = str3;
                            zEqualsIgnoreCase = z;
                        } else if (strTrim2.startsWith("@hasSettings")) {
                            zEqualsIgnoreCase = "true".equalsIgnoreCase(tagVal(strTrim2, "@hasSettings"));
                            strTagVal = str3;
                            strTagVal2 = str4;
                        } else if (strTrim2.startsWith("@setting")) {
                            parseSettingLine(arrayList, strTrim2, "@setting");
                        }
                        strTagVal = str3;
                    }
                    strTagVal2 = str4;
                    zEqualsIgnoreCase = z;
                } else {
                    strTagVal = str3;
                    strTagVal2 = str4;
                    zEqualsIgnoreCase = z;
                    z2 = true;
                }
                i2++;
            }
        }
        if (strTagVal == null || strTagVal.isEmpty()) {
            return null;
        }
        java.lang.StringBuilder sb2 = new java.lang.StringBuilder();
        for (int iMax = java.lang.Math.max(i, 0); iMax < strArrSplit.length; iMax++) {
            if (sb2.length() > 0) {
                sb2.append('\n');
            }
            sb2.append(strArrSplit[iMax]);
        }
        return new com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo(strTagVal.trim(), sb.toString().trim(), (strTagVal2 == null || strTagVal2.isEmpty()) ? "1.0.0" : strTagVal2, z, sb2.toString(), arrayList);
    }

    private static void parseSettingLine(java.util.List<java.lang.String[]> list, java.lang.String str, java.lang.String str2) {
        java.lang.String strTrim;
        java.lang.String strTrim2 = tagVal(str, str2).trim();
        if (strTrim2.isEmpty()) {
            return;
        }
        int iIndexOf = strTrim2.indexOf(58);
        java.lang.String strTrim3 = "";
        if (iIndexOf >= 0) {
            java.lang.String strTrim4 = strTrim2.substring(0, iIndexOf).trim();
            java.lang.String strSubstring = strTrim2.substring(iIndexOf + 1);
            int iIndexOf2 = strSubstring.indexOf(58);
            if (iIndexOf2 < 0) {
                strTrim = strSubstring.trim();
            } else {
                strTrim = strSubstring.substring(0, iIndexOf2).trim();
                strTrim3 = strSubstring.substring(iIndexOf2 + 1).trim();
            }
            strTrim2 = strTrim4;
        } else {
            strTrim = strTrim2;
        }
        if (strTrim2.isEmpty()) {
            return;
        }
        if (strTrim.isEmpty()) {
            strTrim = strTrim2;
        }
        list.add(new java.lang.String[]{strTrim2, strTrim, strTrim3});
    }

    private static void appendDesc(java.lang.StringBuilder sb, java.lang.String str) {
        if (str == null || str.isEmpty()) {
            return;
        }
        if (sb.length() > 0) {
            sb.append('\n');
        }
        sb.append(str);
    }

    private static java.lang.String tagVal(java.lang.String str, java.lang.String str2) {
        int iIndexOf = str.indexOf(str2);
        if (iIndexOf < 0) {
            return "";
        }
        java.lang.String strSubstring = str.substring(iIndexOf + str2.length());
        if (strSubstring.startsWith(":")) {
            strSubstring = strSubstring.substring(1);
        }
        java.lang.String strTrim = strSubstring.trim();
        return strTrim.endsWith("*/") ? strTrim.substring(0, strTrim.length() - 2).trim() : strTrim;
    }

    private static java.lang.String readTextFile(java.io.File file) {
        if (file != null) {
            try {
                if (file.exists()) {
                    int iMin = (int) java.lang.Math.min(file.length(), 1048576L);
                    byte[] bArr = new byte[iMin];
                    java.io.FileInputStream fileInputStream = new java.io.FileInputStream(file);
                    int i = 0;
                    while (i < iMin) {
                        try {
                            int i2 = fileInputStream.read(bArr, i, iMin - i);
                            if (i2 <= 0) {
                                break;
                            }
                            i += i2;
                        } finally {
                            fileInputStream.close();
                        }
                    }
                    return new java.lang.String(bArr, 0, i, "UTF-8");
                }
            } catch (java.lang.Throwable unused) {
            }
        }
        return "";
    }

    private static boolean writeTextFile(java.io.File file, java.lang.String str) {
        try {
            java.io.FileOutputStream fileOutputStream = new java.io.FileOutputStream(file);
            try {
                fileOutputStream.write(str.getBytes("UTF-8"));
                return true;
            } finally {
                fileOutputStream.close();
            }
        } catch (java.lang.Throwable unused) {
            return false;
        }
    }

    private static void buildPlugin(android.content.Context context, android.view.ViewGroup viewGroup) {
        sPluginGroup = viewGroup;
        sPluginHost = context instanceof android.app.Activity ? (android.app.Activity) context : null;
        sPluginLog = null;
        sPluginListBox = null;
        viewGroup.addView(backRow(context));
        viewGroup.addView(section(context, "插件管理"));
        viewGroup.addView(saveButton(context, "导入插件 ( .js )", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda193()));
        makeGroupGap(viewGroup);
        viewGroup.addView(section(context, "已加载插件"));
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.setLayoutParams(rootLp());
        sPluginListBox = linearLayout;
        viewGroup.addView(linearLayout, rootLp());
        try {
            com.tencent.qqlitepro.plugin.PluginEngine.ensureLoaded(context);
        } catch (java.lang.Throwable thRethrow14) {
            com.tencent.qqlitepro.util.Log.w("插件引擎初始化失败: " + thRethrow14);
        }
        makeGroupGap(viewGroup);
        viewGroup.addView(section(context, "拓展功能"));
        android.widget.TextView textViewText = text(context, "已启用插件注册的功能集中在此，可直接运行或启停。", -6643546, 12.0f, 8388611);
        textViewText.setPadding(dp(context, 16.0f), dp(context, 4.0f), dp(context, 16.0f), dp(context, 4.0f));
        viewGroup.addView(textViewText, rootLp());
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(rootLp());
        viewGroup.addView(linearLayout2, rootLp());
        renderAllFeatures(context, linearLayout2);
        makeGroupGap(viewGroup);
        android.widget.LinearLayout linearLayout3 = new android.widget.LinearLayout(context);
        linearLayout3.setOrientation(1);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(SURFACE_CONTAINER);
        gradientDrawable.setCornerRadius(dpLite(14.0f));
        linearLayout3.setBackground(gradientDrawable);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.leftMargin = dp(context, 12.0f);
        layoutParamsRootLp.rightMargin = dp(context, 12.0f);
        linearLayout3.setLayoutParams(layoutParamsRootLp);
        android.widget.ScrollView scrollView = new android.widget.ScrollView(context);
        scrollView.setLayoutParams(new android.widget.LinearLayout.LayoutParams(-1, dp(context, 200.0f)));
        android.widget.LinearLayout linearLayout4 = new android.widget.LinearLayout(context);
        linearLayout4.setOrientation(1);
        linearLayout4.setPadding(dp(context, 8.0f), dp(context, 4.0f), dp(context, 8.0f), dp(context, 4.0f));
        scrollView.addView(linearLayout4, rootLp());
        android.widget.TextView textViewText2 = text(context, "", -7288592, 12.0f, 8388611);
        sPluginLog = textViewText2;
        textViewText2.setPadding(dp(context, 8.0f), dp(context, 4.0f), dp(context, 8.0f), dp(context, 4.0f));
        makeSelectable(sPluginLog, false);   /* 纯日志：不显示选择手柄 */
        linearLayout4.addView(sPluginLog, rootLp());
        linearLayout3.addView(scrollView, rootLp());
        addLogTitleRow(context, linearLayout3, "插件运行日志", sPluginLog);
        viewGroup.addView(linearLayout3);
        com.tencent.qqlitepro.plugin.PluginEngine.setLogView(sPluginLog);
        renderPluginList(context);
        appendLog(sPluginLog, "请先导入 .js 插件，然后拨动开关启用。");
    }

    private static void renderAllFeatures(android.content.Context context, android.view.ViewGroup viewGroup) {
        java.util.List<com.tencent.qqlitepro.plugin.PluginEngine.Feature> listFeatures = com.tencent.qqlitepro.plugin.PluginEngine.features();
        if (listFeatures == null || listFeatures.isEmpty()) {
            android.widget.TextView textViewText = text(context, "（暂无插件功能，请先在上方导入并启用 .js 插件）", -6643546, 13.0f, 8388611);
            textViewText.setPadding(dp(context, 16.0f), dp(context, 6.0f), dp(context, 16.0f), dp(context, 6.0f));
            viewGroup.addView(textViewText, rootLp());
        } else {
            java.util.Iterator<com.tencent.qqlitepro.plugin.PluginEngine.Feature> it = listFeatures.iterator();
            while (it.hasNext()) {
                viewGroup.addView(featureCardRow(context, it.next()));
            }
        }
    }

    private static void renderPluginList(android.content.Context context) {
        android.widget.LinearLayout linearLayout = sPluginListBox;
        if (linearLayout == null) {
            return;
        }
        linearLayout.removeAllViews();
        java.io.File[] fileArrListFiles = pluginDir(context).listFiles(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda15());
        if (fileArrListFiles == null || fileArrListFiles.length == 0) {
            android.widget.TextView textViewText = text(context, "（暂无插件，点击上方“导入插件”添加 .js 插件）", -6643546, 13.0f, 8388611);
            textViewText.setPadding(dp(context, 16.0f), dp(context, 6.0f), dp(context, 16.0f), dp(context, 6.0f));
            sPluginListBox.addView(textViewText, rootLp());
            return;
        }
        java.util.Arrays.sort(fileArrListFiles, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda16());
        for (java.io.File file : fileArrListFiles) {
            sPluginListBox.addView(pluginCardRow(context, file));
        }
    }

    private static android.view.View pluginCardRow(android.content.Context context, java.io.File file) {
        int i;
        java.lang.String str;
        com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo plugin = parsePlugin(readTextFile(file));
        if (plugin == null) {
            plugin = new com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo(file.getName(), "（无效插件：缺少 @name 头部注释）", "1.0.0", false, "");
        }
        java.lang.String strSubstring = (plugin.desc == null || plugin.desc.isEmpty()) ? "（无描述）" : plugin.desc;
        if (strSubstring.contains("\n")) {
            strSubstring = strSubstring.substring(0, strSubstring.indexOf(10));
        }
        java.lang.String strSubstring2 = file.getName().endsWith(".js") ? file.getName().substring(0, file.getName().length() - 3) : file.getName();
        try {
            java.util.Iterator<com.tencent.qqlitepro.plugin.PluginEngine.Feature> it = com.tencent.qqlitepro.plugin.PluginEngine.features().iterator();
            i = 0;
            while (it.hasNext()) {
                try {
                    java.lang.String strPluginBase = it.next().pluginBase();
                    if (strPluginBase != null && strPluginBase.endsWith(".js")) {
                        strPluginBase = strPluginBase.substring(0, strPluginBase.length() - 3);
                    }
                    if (strSubstring2.equals(strPluginBase)) {
                        i++;
                    }
                } catch (java.lang.Throwable unused) {
                }
            }
        } catch (java.lang.Throwable unused2) {
            i = 0;
        }
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(SURFACE_CONTAINER);
        gradientDrawable.setCornerRadius(dpLite(14.0f));
        linearLayout.setBackground(gradientDrawable);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.leftMargin = dp(context, 8.0f);
        layoutParamsRootLp.rightMargin = dp(context, 8.0f);
        layoutParamsRootLp.bottomMargin = dp(context, 10.0f);
        linearLayout.setLayoutParams(layoutParamsRootLp);
        linearLayout.setPadding(dp(context, 12.0f), dp(context, 10.0f), dp(context, 12.0f), dp(context, 10.0f));
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new android.widget.LinearLayout.LayoutParams(-1, -2));
        android.widget.LinearLayout linearLayout3 = new android.widget.LinearLayout(context);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(16);
        linearLayout3.setLayoutParams(new android.widget.LinearLayout.LayoutParams(-1, -2));
        android.widget.TextView textViewText = text(context, (plugin.name == null || plugin.name.isEmpty()) ? "?" : plugin.name.substring(0, 1), -1, 16.0f, 0);
        textViewText.setGravity(17);
        textViewText.setTypeface(android.graphics.Typeface.DEFAULT, 1);
        android.graphics.drawable.GradientDrawable gradientDrawable2 = new android.graphics.drawable.GradientDrawable();
        gradientDrawable2.setShape(1);
        gradientDrawable2.setColor(ACCENT);
        textViewText.setBackground(gradientDrawable2);
        android.widget.LinearLayout.LayoutParams layoutParams = new android.widget.LinearLayout.LayoutParams(dp(context, 30.0f), dp(context, 30.0f));
        layoutParams.rightMargin = dp(context, 8.0f);
        textViewText.setLayoutParams(layoutParams);
        linearLayout3.addView(textViewText);
        android.widget.LinearLayout linearLayout4 = new android.widget.LinearLayout(context);
        linearLayout4.setOrientation(1);
        linearLayout4.setLayoutParams(new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
        android.widget.TextView textViewText2 = text(context, plugin.name, TITLE, 13.0f, 3);
        textViewText2.setTypeface(android.graphics.Typeface.DEFAULT, 1);
        textViewText2.setPadding(0, 0, dp(context, 4.0f), dp(context, 1.0f));
        textViewText2.setSingleLine(true);
        textViewText2.setEllipsize(android.text.TextUtils.TruncateAt.END);
        java.lang.StringBuilder sb = new java.lang.StringBuilder("v");
        sb.append(plugin.version);
        sb.append(" · ");
        sb.append(strSubstring);
        if (i > 0) {
            str = " · " + i + " 项子功能";
        } else {
            str = "";
        }
        sb.append(str);
        android.widget.TextView textViewText3 = text(context, sb.toString(), -6643546, 10.0f, 3);
        textViewText3.setPadding(0, 0, dp(context, 4.0f), 0);
        textViewText3.setSingleLine(true);
        textViewText3.setEllipsize(android.text.TextUtils.TruncateAt.END);
        linearLayout4.addView(textViewText2, rootLp());
        linearLayout4.addView(textViewText3, rootLp());
        linearLayout3.addView(linearLayout4);
        android.widget.TextView textViewText4 = text(context, "设置", ACCENT, 12.0f, 0);
        textViewText4.setClickable(true);
        textViewText4.setTextColor(ACCENT);
        textViewText4.setTypeface(android.graphics.Typeface.DEFAULT, 1);
        textViewText4.setGravity(17);
        textViewText4.setPadding(dp(context, 7.0f), dp(context, 4.0f), dp(context, 7.0f), dp(context, 4.0f));
        android.graphics.drawable.GradientDrawable gradientDrawable3 = new android.graphics.drawable.GradientDrawable();
        gradientDrawable3.setShape(0);
        gradientDrawable3.setColor(419430399);
        gradientDrawable3.setCornerRadius(dpLite(14.0f));
        textViewText4.setBackground(gradientDrawable3);
        android.widget.LinearLayout.LayoutParams layoutParams2 = new android.widget.LinearLayout.LayoutParams(-2, -2);
        layoutParams2.leftMargin = dp(context, 6.0f);
        textViewText4.setLayoutParams(layoutParams2);
        textViewText4.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda105(context, file));
        linearLayout3.addView(textViewText4);
        linearLayout2.addView(linearLayout3, rootLp());
        android.widget.LinearLayout linearLayout5 = new android.widget.LinearLayout(context);
        linearLayout5.setOrientation(0);
        linearLayout5.setGravity(21);
        android.widget.LinearLayout.LayoutParams layoutParams3 = new android.widget.LinearLayout.LayoutParams(-1, -2);
        layoutParams3.topMargin = dp(context, 6.0f);
        linearLayout5.setLayoutParams(layoutParams3);
        boolean zIsPluginEnabled = com.tencent.qqlitepro.util.Config.isPluginEnabled(context, file.getName());
        android.widget.TextView textViewText5 = text(context, zIsPluginEnabled ? "已启用" : "已停用", zIsPluginEnabled ? -12723068 : -6643546, 11.0f, 3);
        textViewText5.setPadding(0, 0, dp(context, 8.0f), 0);
        linearLayout5.addView(textViewText5, new android.widget.LinearLayout.LayoutParams(-2, -2));
        android.widget.CompoundButton compoundButtonCreateSwitch = createSwitch(context);
        compoundButtonCreateSwitch.setChecked(zIsPluginEnabled);
        compoundButtonCreateSwitch.setOnCheckedChangeListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda106(context, file, textViewText5, plugin));
        linearLayout5.addView(compoundButtonCreateSwitch);
        linearLayout2.addView(linearLayout5, rootLp());
        linearLayout.addView(linearLayout2, rootLp());
        linearLayout.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda107(context, file, plugin));
        linearLayout.setOnLongClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda108(context, file, plugin));
        return linearLayout;
    }

    static /* synthetic */ void lambda$pluginCardRow$190(android.content.Context context, java.io.File file, android.widget.TextView textView, com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo pluginInfo, android.widget.CompoundButton compoundButton, boolean z) {
        try {
            com.tencent.qqlitepro.util.Config.setPluginEnabled(context, file.getName(), z);
            textView.setText(z ? "已启用" : "已停用");
            textView.setTextColor(z ? -12723068 : -6643546);
            android.widget.TextView textView2 = sPluginLog;
            java.lang.StringBuilder sb = new java.lang.StringBuilder("[插件] ");
            sb.append(pluginInfo.name);
            sb.append(" 已");
            sb.append(z ? "启用" : "停用");
            appendLog(textView2, sb.toString());
            java.lang.StringBuilder sb2 = new java.lang.StringBuilder();
            sb2.append(pluginInfo.name);
            sb2.append(z ? " 已启用" : " 已停用");
            toast(context, sb2.toString());
            reloadPluginEngine(context);
        } catch (java.lang.Throwable thRethrow14) {
            appendLog(sPluginLog, "[插件] 异常: " + thRethrow14);
        }
    }

    static /* synthetic */ boolean lambda$pluginCardRow$192(android.content.Context context, java.io.File file, com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo pluginInfo, android.view.View view) {
        pluginDetailDialog(context, file, pluginInfo);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void pluginDetailDialog(android.content.Context context, java.io.File file, com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo pluginInfo) {
        android.app.Dialog dialog = new android.app.Dialog(context, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(context, 18.0f), dp(context, 14.0f), dp(context, 18.0f), dp(context, 16.0f));
        linearLayout.addView(text(context, pluginInfo.name, TITLE, 18.0f, 3), rootLp());
        linearLayout.addView(text(context, "版本 v" + pluginInfo.version, -6643546, 12.0f, 3), rootLp());
        makeGroupGap(linearLayout);
        linearLayout.addView(text(context, "描述", ACCENT, 13.0f, 3), rootLp());
        android.widget.TextView textViewText = text(context, (pluginInfo.desc == null || pluginInfo.desc.isEmpty()) ? "（无描述）" : pluginInfo.desc, TITLE, 13.0f, 3);
        textViewText.setPadding(0, dp(context, 4.0f), 0, dp(context, 6.0f));
        linearLayout.addView(textViewText, rootLp());
        linearLayout.addView(gap(context, 2.0f));
        android.view.View viewSaveButton = saveButton(context, "删除插件", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda150(context, file, pluginInfo, dialog));
        marginBottom(viewSaveButton, 10.0f);
        linearLayout.addView(viewSaveButton);
        android.view.View viewSaveButton2 = saveButton(context, "关闭", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda205(dialog));
        marginBottom(viewSaveButton2, 10.0f);
        linearLayout.addView(viewSaveButton2);
        com.tencent.qqlitepro.hook.SettingsInjector.ScrollableCard scrollableCard = new com.tencent.qqlitepro.hook.SettingsInjector.ScrollableCard(context, linearLayout);
        scrollableCard.setPadding(0, dp(context, 14.0f), 0, dp(context, 14.0f));
        dialog.setContentView(scrollableCard);
        android.view.WindowManager.LayoutParams attributes = dialog.getWindow().getAttributes();
        attributes.width = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.94f);
        dialog.getWindow().setAttributes(attributes);
        dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void confirmDeletePlugin(android.content.Context context, java.io.File file, com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo pluginInfo, java.lang.Runnable runnable) {
        android.app.Dialog dialog = new android.app.Dialog(context, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(context, 18.0f), dp(context, 16.0f), dp(context, 18.0f), dp(context, 16.0f));
        linearLayout.addView(text(context, "确认删除插件？", TITLE, 16.0f, 3), rootLp());
        linearLayout.addView(text(context, "将删除 " + pluginInfo.name + " 及其设置，不可恢复。", -6643546, 12.0f, 3), rootLp());
        makeGroupGap(linearLayout);
        android.view.View viewSaveButton = saveButton(context, "删除", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda216(context, file, pluginInfo, dialog, runnable));
        marginBottom(viewSaveButton, 10.0f);
        linearLayout.addView(viewSaveButton);
        android.view.View viewSaveButton2 = saveButton(context, "取消", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda205(dialog));
        marginBottom(viewSaveButton2, 10.0f);
        linearLayout.addView(viewSaveButton2);
        com.tencent.qqlitepro.hook.SettingsInjector.ScrollableCard scrollableCard = new com.tencent.qqlitepro.hook.SettingsInjector.ScrollableCard(context, linearLayout);
        scrollableCard.setPadding(0, dp(context, 14.0f), 0, dp(context, 14.0f));
        dialog.setContentView(scrollableCard);
        android.view.WindowManager.LayoutParams attributes = dialog.getWindow().getAttributes();
        attributes.width = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.94f);
        dialog.getWindow().setAttributes(attributes);
        dialog.show();
    }

    static /* synthetic */ void lambda$confirmDeletePlugin$195(android.content.Context context, java.io.File file, com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo pluginInfo, android.app.Dialog dialog, java.lang.Runnable runnable) {
        try {
            com.tencent.qqlitepro.util.Config.setPluginEnabled(context, file.getName(), false);
            if (file.exists()) {
                file.delete();
            }
            java.io.File filePluginSettingsFile = pluginSettingsFile(context, file);
            if (filePluginSettingsFile.exists()) {
                filePluginSettingsFile.delete();
            }
            appendLog(sPluginLog, "[插件] 已删除 " + pluginInfo.name);
            renderPluginList(context);
            reloadPluginAndRestart(context);
        } catch (java.lang.Throwable thRethrow14) {
            appendLog(sPluginLog, "[插件] 删除失败: " + thRethrow14);
        }
        dialog.dismiss();
        if (runnable != null) {
            runnable.run();
        }
    }

    private static java.io.File pluginSettingsFile(android.content.Context context, java.io.File file) {
        java.io.File filePluginDir = pluginDir(context);
        java.lang.String name = file.getName();
        if (name.endsWith(".js")) {
            name = name.substring(0, name.length() - 3);
        }
        return new java.io.File(filePluginDir, name + ".settings");
    }

    private static void pluginSettingsDialog(android.content.Context context, java.io.File file, com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo pluginInfo) {
        if (pluginInfo.settings != null && !pluginInfo.settings.isEmpty()) {
            pluginSettingsStructured(context, file, pluginInfo);
            return;
        }
        android.app.Dialog dialog = new android.app.Dialog(context, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        java.io.File filePluginSettingsFile = pluginSettingsFile(context, file);
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(context, 18.0f), dp(context, 14.0f), dp(context, 18.0f), dp(context, 16.0f));
        linearLayout.addView(text(context, "插件设置 - " + pluginInfo.name, TITLE, 16.0f, 3), rootLp());
        linearLayout.addView(text(context, "每行一条 key=value，保存后可被插件读取。", -6643546, 12.0f, 3), rootLp());
        makeGroupGap(linearLayout);
        linearLayout.addView(text(context, "子功能", TITLE, 14.0f, 3), rootLp());
        addPluginFeaturesBlock(context, linearLayout, file);
        makeGroupGap(linearLayout);
        linearLayout.addView(text(context, "设置项", TITLE, 14.0f, 3), rootLp());
        android.widget.EditText editText = new android.widget.EditText(context);
        editText.setText(readTextFile(filePluginSettingsFile));
        editText.setGravity(48);
        editText.setTextColor(TITLE);
        editText.setHintTextColor(HINT);
        editText.setTextSize(13.0f);
        editText.setPadding(0, dp(context, 8.0f), 0, dp(context, 8.0f));
        linearLayout.addView(editText, rootLp());
        makeGroupGap(linearLayout);
        android.view.View viewSaveButton = saveButton(context, "保存设置", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda131(editText, filePluginSettingsFile, pluginInfo, context, dialog));
        marginBottom(viewSaveButton, 10.0f);
        linearLayout.addView(viewSaveButton);
        android.view.View viewSaveButton2 = saveButton(context, "关闭", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda205(dialog));
        marginBottom(viewSaveButton2, 10.0f);
        linearLayout.addView(viewSaveButton2);
        com.tencent.qqlitepro.hook.SettingsInjector.ScrollableCard scrollableCard = new com.tencent.qqlitepro.hook.SettingsInjector.ScrollableCard(context, linearLayout);
        scrollableCard.setPadding(0, dp(context, 14.0f), 0, dp(context, 14.0f));
        dialog.setContentView(scrollableCard);
        android.view.WindowManager.LayoutParams attributes = dialog.getWindow().getAttributes();
        attributes.width = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.94f);
        dialog.getWindow().setAttributes(attributes);
        dialog.show();
    }

    static /* synthetic */ void lambda$pluginSettingsDialog$196(android.widget.EditText editText, java.io.File file, com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo pluginInfo, android.content.Context context, android.app.Dialog dialog) {
        boolean zWriteTextFile = writeTextFile(file, editText.getText() == null ? "" : editText.getText().toString());
        android.widget.TextView textView = sPluginLog;
        java.lang.StringBuilder sb = new java.lang.StringBuilder("[插件] ");
        sb.append(pluginInfo.name);
        sb.append(" 设置已");
        sb.append(zWriteTextFile ? "保存" : "保存失败");
        appendLog(textView, sb.toString());
        toast(context, zWriteTextFile ? "设置已保存" : "保存失败");
        dialog.dismiss();
    }

    private static java.util.LinkedHashMap<java.lang.String, java.lang.String> readSettings(java.io.File file) {
        java.lang.String textFile;
        java.util.LinkedHashMap<java.lang.String, java.lang.String> linkedHashMap = new java.util.LinkedHashMap<>();
        if (file != null && file.exists() && (textFile = readTextFile(file)) != null && !textFile.isEmpty()) {
            for (java.lang.String str : textFile.split("\\n")) {
                int iIndexOf = str.indexOf(61);
                if (iIndexOf > 0) {
                    java.lang.String strTrim = str.substring(0, iIndexOf).trim();
                    if (!strTrim.isEmpty()) {
                        linkedHashMap.put(strTrim, str.substring(iIndexOf + 1).trim());
                    }
                }
            }
        }
        return linkedHashMap;
    }

    private static void writeSettings(java.io.File file, java.util.LinkedHashMap<java.lang.String, java.lang.String> linkedHashMap) {
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        if (linkedHashMap != null) {
            for (java.util.Map.Entry<java.lang.String, java.lang.String> entry : linkedHashMap.entrySet()) {
                sb.append(entry.getKey());
                sb.append('=');
                sb.append(entry.getValue() == null ? "" : entry.getValue());
                sb.append('\n');
            }
        }
        writeTextFile(file, sb.toString());
    }

    private static void pluginSettingsStructured(android.content.Context context, java.io.File file, com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo pluginInfo) {
        java.io.File filePluginSettingsFile = pluginSettingsFile(context, file);
        java.util.LinkedHashMap<java.lang.String, java.lang.String> settings = readSettings(filePluginSettingsFile);
        java.util.ArrayList arrayList = new java.util.ArrayList();
        android.app.Dialog dialog = new android.app.Dialog(context, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        char c = 1;
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(context, 18.0f), dp(context, 14.0f), dp(context, 18.0f), dp(context, 16.0f));
        linearLayout.addView(text(context, "插件设置 - " + pluginInfo.name, TITLE, 16.0f, 3), rootLp());
        linearLayout.addView(text(context, "可自定义开启/关闭指令等，保存后即时生效。", -6643546, 12.0f, 3), rootLp());
        makeGroupGap(linearLayout);
        linearLayout.addView(text(context, "子功能", TITLE, 14.0f, 3), rootLp());
        addPluginFeaturesBlock(context, linearLayout, file);
        makeGroupGap(linearLayout);
        linearLayout.addView(text(context, "设置项", TITLE, 14.0f, 3), rootLp());
        makeGroupGap(linearLayout);
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(rootLp());
        linearLayout.addView(linearLayout2);
        java.util.LinkedHashMap linkedHashMap = new java.util.LinkedHashMap();
        for (java.lang.String[] strArr : pluginInfo.settings) {
            linkedHashMap.put(strArr[0], strArr);
        }
        java.util.LinkedHashSet<java.lang.String> linkedHashSet = new java.util.LinkedHashSet();
        java.util.Iterator<java.lang.String[]> it = pluginInfo.settings.iterator();
        while (it.hasNext()) {
            linkedHashSet.add(it.next()[0]);
        }
        java.util.Iterator<java.lang.String> it2 = settings.keySet().iterator();
        while (it2.hasNext()) {
            linkedHashSet.add(it2.next());
        }
        for (java.lang.String str : linkedHashSet) {
            java.lang.String[] strArr2 = (java.lang.String[]) linkedHashMap.get(str);
            java.lang.String str2 = strArr2 != null ? strArr2[c] : str;
            java.lang.String str3 = strArr2 != null ? strArr2[2] : "";
            if (settings.containsKey(str)) {
                str3 = settings.get(str);
            }
            addSettingRow(linearLayout2, arrayList, str, str2, str3, strArr2 != null, context);
            linearLayout2 = linearLayout2;
            linkedHashMap = linkedHashMap;
            c = 1;
        }
        makeGroupGap(linearLayout);
        android.view.View viewSaveButton = saveButton(context, "新增设置项", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda183(linearLayout2, arrayList, context));
        marginBottom(viewSaveButton, 10.0f);
        linearLayout.addView(viewSaveButton);
        android.view.View viewSaveButton2 = saveButton(context, "保存设置", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda194(arrayList, filePluginSettingsFile, pluginInfo, context, dialog));
        marginBottom(viewSaveButton2, 10.0f);
        linearLayout.addView(viewSaveButton2);
        android.view.View viewSaveButton3 = saveButton(context, "关闭", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda205(dialog));
        marginBottom(viewSaveButton3, 10.0f);
        linearLayout.addView(viewSaveButton3);
        com.tencent.qqlitepro.hook.SettingsInjector.ScrollableCard scrollableCard = new com.tencent.qqlitepro.hook.SettingsInjector.ScrollableCard(context, linearLayout);
        scrollableCard.setPadding(0, dp(context, 14.0f), 0, dp(context, 14.0f));
        dialog.setContentView(scrollableCard);
        android.view.WindowManager.LayoutParams attributes = dialog.getWindow().getAttributes();
        attributes.width = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.94f);
        dialog.getWindow().setAttributes(attributes);
        dialog.show();
    }

    static /* synthetic */ void lambda$pluginSettingsStructured$198(java.util.List list, java.io.File file, com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo pluginInfo, android.content.Context context, android.app.Dialog dialog) {
        java.util.LinkedHashMap linkedHashMap = new java.util.LinkedHashMap();
        java.util.Iterator it = list.iterator();
        while (it.hasNext()) {
            java.util.List list2 = (java.util.List) it.next();
            java.lang.String strTrim = ((android.widget.EditText) list2.get(0)).getText() == null ? "" : ((android.widget.EditText) list2.get(0)).getText().toString().trim();
            java.lang.String string = ((android.widget.EditText) list2.get(1)).getText() != null ? ((android.widget.EditText) list2.get(1)).getText().toString() : "";
            if (!strTrim.isEmpty()) {
                linkedHashMap.put(strTrim, string);
            }
        }
        writeSettings(file, linkedHashMap);
        appendLog(sPluginLog, "[插件] " + pluginInfo.name + " 设置已保存");
        toast(context, "设置已保存");
        dialog.dismiss();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void addSettingRow(android.widget.LinearLayout linearLayout, java.util.List<java.util.List<android.widget.EditText>> list, java.lang.String str, java.lang.String str2, java.lang.String str3, boolean z, android.content.Context context) {
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(1);
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.bottomMargin = dp(context, 8.0f);
        linearLayout2.setLayoutParams(layoutParamsRootLp);
        android.widget.LinearLayout linearLayout3 = new android.widget.LinearLayout(context);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(16);
        linearLayout3.setLayoutParams(rootLp());
        android.widget.EditText editText = new android.widget.EditText(context);
        editText.setText(str);
        editText.setEnabled(!z);
        editText.setHint(z ? str2 : "键（key）");
        editText.setTextColor(TITLE);
        editText.setHintTextColor(HINT);
        editText.setTextSize(13.0f);
        editText.setGravity(17);
        editText.setPadding(0, dp(context, 6.0f), 0, dp(context, 6.0f));
        android.widget.EditText editText2 = new android.widget.EditText(context);
        editText2.setText(str3);
        editText2.setHint(str2);
        editText2.setTextColor(TITLE);
        editText2.setHintTextColor(HINT);
        editText2.setTextSize(13.0f);
        editText2.setGravity(17);
        editText2.setPadding(dp(context, 8.0f), dp(context, 6.0f), 0, dp(context, 6.0f));
        if (z) {
            linearLayout2.addView(text(context, str2, ACCENT, 12.0f, 3), rootLp());
            linearLayout3.addView(editText2, new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
        } else {
            linearLayout3.addView(editText, new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout3.addView(editText2, new android.widget.LinearLayout.LayoutParams(0, -2, 1.6f));
        }
        if (!z) {
            android.widget.TextView textViewText = text(context, "✕", -1944482, 15.0f, 17);
            textViewText.setClickable(true);
            textViewText.setPadding(dp(context, 8.0f), dp(context, 6.0f), dp(context, 4.0f), dp(context, 6.0f));
            textViewText.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda197(linearLayout, linearLayout2, list, editText2));
            linearLayout3.addView(textViewText, new android.widget.LinearLayout.LayoutParams(-2, -2));
        }
        linearLayout2.addView(linearLayout3, rootLp());
        linearLayout.addView(linearLayout2);
        java.util.ArrayList arrayList = new java.util.ArrayList();
        arrayList.add(editText);
        arrayList.add(editText2);
        list.add(arrayList);
    }

    static /* synthetic */ void lambda$addSettingRow$199(android.widget.LinearLayout linearLayout, android.widget.LinearLayout linearLayout2, java.util.List list, android.widget.EditText editText, android.view.View view) {
        linearLayout.removeView(linearLayout2);
        java.util.Iterator it = list.iterator();
        while (it.hasNext()) {
            if (((java.util.List) it.next()).get(1) == editText) {
                it.remove();
                return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void launchPluginPicker() {
        android.app.Activity activity = sPluginHost;
        if (activity == null) {
            toast(activity, "未获取宿主 Activity，无法调起选择器");
            return;
        }
        try {
            android.content.Intent intent = new android.content.Intent("android.intent.action.GET_CONTENT");
            intent.setType("*/*");
            intent.addCategory("android.intent.category.OPENABLE");
            activity.startActivityForResult(android.content.Intent.createChooser(intent, "选择处理的应用后再选择 .js 插件文件"), REQ_PLUGIN_PICK);
            appendLog(sPluginLog, "[导入] 已调起系统应用选择器（先选用适合的处理应用）");
        } catch (java.lang.Throwable thRethrow14) {
            appendLog(sPluginLog, "[导入] 失败: " + thRethrow14);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void handlePluginPicked(android.app.Activity activity, android.net.Uri uri) {
        if (uri == null) {
            return;
        }
        appendLog(sPluginLog, "[导入] 收到文件选择结果");
        if (activity == null && (activity = sPluginHost) == null) {
            activity = null;
        }
        java.io.File filePluginDir = activity != null ? pluginDir(activity) : null;
        if (activity == null || filePluginDir == null) {
            appendLog(sPluginLog, "[导入] 未获取下文无法处理");
        } else {
            new java.lang.Thread(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda125(activity, uri, new android.os.Handler(android.os.Looper.getMainLooper()), filePluginDir), "plugin-import").start();
        }
    }

    static /* synthetic */ void lambda$handlePluginPicked$203(android.content.Context context, android.net.Uri uri, android.os.Handler handler, java.io.File file) {
        java.io.InputStream inputStreamOpenInputStream;
        try {
            java.lang.String strUriDisplayName = uriDisplayName(context, uri);
            if (strUriDisplayName == null || strUriDisplayName.isEmpty()) {
                strUriDisplayName = "plugin_" + java.lang.System.currentTimeMillis() + ".js";
            }
            byte[] bArr = new byte[8192];
            java.io.ByteArrayOutputStream byteArrayOutputStream = new java.io.ByteArrayOutputStream();
            if ("file".equals(uri.getScheme())) {
                inputStreamOpenInputStream = new java.io.FileInputStream(new java.io.File(uri.getPath()));
            } else {
                inputStreamOpenInputStream = context.getContentResolver().openInputStream(uri);
            }
            if (inputStreamOpenInputStream == null) {
                throw new java.lang.RuntimeException("无法读取所选文件");
            }
            while (true) {
                int i = inputStreamOpenInputStream.read(bArr);
                if (i < 0) {
                    break;
                } else {
                    byteArrayOutputStream.write(bArr, 0, i);
                }
            }
            inputStreamOpenInputStream.close();
            java.lang.String str = new java.lang.String(byteArrayOutputStream.toByteArray(), "UTF-8");
            com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo plugin = parsePlugin(str);
            if (plugin == null) {
                handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda24(context));
                return;
            }
            java.lang.String strReplaceAll = strUriDisplayName.replaceAll("[\\\\/:*?\"<>|]", "_");
            if (!strReplaceAll.toLowerCase().endsWith(".js")) {
                strReplaceAll = strReplaceAll + ".js";
            }
            java.io.File file2 = new java.io.File(file, strReplaceAll);
            removeDupPlugins(file, plugin.name, strReplaceAll);
            writeTextFile(file2, str);
            handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda35(context, strReplaceAll, plugin));
        } catch (java.lang.Throwable thRethrow14) {
            handler.post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda46(thRethrow14));
        }
    }

    static /* synthetic */ void lambda$handlePluginPicked$200(android.content.Context context) {
        toast(context, "插件无效（缺少 @name 头部注释）");
        appendLog(sPluginLog, "[导入] 拒绝：缺少 @name 头部注释");
    }

    static /* synthetic */ void lambda$handlePluginPicked$201(android.content.Context context, java.lang.String str, com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo pluginInfo) {
        com.tencent.qqlitepro.util.Config.setPluginEnabled(context, str, true);
        renderPluginList(context);
        appendLog(sPluginLog, "[导入] 已导入并默认开启: " + pluginInfo.name + " (v" + pluginInfo.version + ")");
        reloadPluginAndRestart(context);
    }

    private static void removeDupPlugins(java.io.File file, java.lang.String str, java.lang.String str2) {
        if (file == null || str == null || str.isEmpty()) {
            return;
        }
        try {
            java.io.File[] fileArrListFiles = file.listFiles(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda127());
            if (fileArrListFiles == null) {
                return;
            }
            for (java.io.File file2 : fileArrListFiles) {
                if (!file2.getName().equalsIgnoreCase(str2)) {
                    try {
                        com.tencent.qqlitepro.hook.SettingsInjector.PluginInfo plugin = parsePlugin(readTextFile(file2));
                        if (plugin != null && str.equals(plugin.name)) {
                            java.lang.String name = file2.getName();
                            java.io.File file3 = new java.io.File(file, name + ".features");
                            if (file3.exists()) {
                                file3.delete();
                            }
                            if (name.endsWith(".js")) {
                                name = name.substring(0, name.length() - 3);
                            }
                            java.io.File file4 = new java.io.File(file, name + ".settings");
                            if (file4.exists()) {
                                file4.delete();
                            }
                            if (file2.exists()) {
                                file2.delete();
                            }
                        }
                    } catch (java.lang.Throwable unused) {
                    }
                }
            }
        } catch (java.lang.Throwable unused2) {
        }
    }

    private static void buildAbout(android.content.Context context, android.view.ViewGroup viewGroup) {
        viewGroup.addView(backRow(context));
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(1);
        linearLayout.setPadding(dp(context, 20.0f), dp(context, 12.0f), dp(context, 20.0f), dp(context, 20.0f));
        linearLayout.setLayoutParams(rootLp());
        android.widget.ImageView imageView = new android.widget.ImageView(context);
        android.graphics.drawable.Drawable drawableLoadModuleIcon = loadModuleIcon(context);
        if (drawableLoadModuleIcon != null) {
            imageView.setImageDrawable(drawableLoadModuleIcon);
        }
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(1);
        gradientDrawable.setColor(-14671580);
        gradientDrawable.setStroke(dp(context, 2.0f), ACCENT);
        int iDp = dp(context, 96.0f);
        imageView.setLayoutParams(new android.widget.LinearLayout.LayoutParams(iDp, iDp));
        imageView.setPadding(dp(context, 18.0f), dp(context, 18.0f), dp(context, 18.0f), dp(context, 18.0f));
        imageView.setBackground(gradientDrawable);
        linearLayout.addView(imageView);
        android.widget.TextView textViewText = text(context, "QQMax 增强模块", TITLE, 18.0f, 17);
        textViewText.setPadding(0, dp(context, 18.0f), 0, dp(context, 4.0f));
        linearLayout.addView(textViewText, rootLp());
        /* 版本号自动读 BuildConfig，避免以后忘记同步 */
        String verText;
        try {
            verText = "v" + com.tencent.qqlitepro.BuildConfig.VERSION_NAME;
        } catch (Throwable t) {
            verText = "v?";
        }
        linearLayout.addView(infoLine(context, "版本", verText));
        /* 崩溃日志：显示路径 + 可点击复制，方便用户反馈时附上 */
        try {
            final String crashPath = com.tencent.qqlitepro.util.CrashLog.crashFilePath();
            android.view.View crashRow = infoLine(context, "崩溃日志", crashPath);
            crashRow.setClickable(true);
            crashRow.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View v) {
                    try {
                        android.content.ClipboardManager cm =
                                (android.content.ClipboardManager) v.getContext()
                                        .getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(android.content.ClipData.newPlainText(
                                    "crashPath", crashPath));
                            toast(v.getContext(), "崩溃日志路径已复制");
                        }
                    } catch (Throwable ignored) {
                    }
                }
            });
            linearLayout.addView(crashRow);
        } catch (Throwable ignored) {
        }
        linearLayout.addView(infoLine(context, "作者", "疏影阑珊&汐汐"));
        linearLayout.addView(infoLine(context, "官方群聊", "801524531"));
        linearLayout.addView(infoLine(context, "开源许可", "GPL-3.0"));

        /*
         * 收尾整理时「问题反馈 / 申请内测 / 官方公告」三个入口被误删，
         * 它们对应的页面其实都还在（FeedbackPage / BetaPage / buildNotice），
         * 只是没有按钮能点进去。这里补回，位置保持原来的顺序。
         */
        makeGroupGap(linearLayout);
        linearLayout.addView(navRow(context, "问题反馈",
                "提交问题 / 查看回复 / 上传日志", 77));
        makeGroupGap(linearLayout);
        linearLayout.addView(navRow(context, "申请内测",
                "获取内测资格与新版安装包", PAGE_BETA));
        makeGroupGap(linearLayout);
        linearLayout.addView(navRow(context, "官方公告",
                "版本动态 / 功能预告 / 维护通知", 11));
        makeGroupGap(linearLayout);
        /*
         * 设置备份（需求：JSON / XML 导出导入）。
         * 放在关于页最合适：它属于"维护/迁移"类工具，
         * 用户换机或排查问题时会来这里找。
         */
        linearLayout.addView(navRow(context, "设置备份",
                "导出 / 导入 JSON 或 XML 配置", PAGE_SETTINGS_BACKUP));
        makeGroupGap(linearLayout);
        android.widget.TextView textViewText2 = text(context, "模块状态", ACCENT, 14.0f, 8388611);
        textViewText2.setPadding(0, dp(context, 8.0f), 0, 0);
        linearLayout.addView(textViewText2);
        linearLayout.addView(statusTextLine(context, "运行框架", com.tencent.qqlitepro.util.Status.frameworkName(com.tencent.qqlitepro.util.Status.framework(context)), fwColor(com.tencent.qqlitepro.util.Status.framework(context)), TAG_STATUS_FW));
        linearLayout.addView(statusLine(context, "激活状态", com.tencent.qqlitepro.util.Status.activated(context), TAG_STATUS_ACT));
        linearLayout.addView(statusLine(context, "注入状态", com.tencent.qqlitepro.util.Status.injected(context), TAG_STATUS_INJ));
        android.widget.TextView textViewText3 = text(context, "", -1739917, 13.0f, 17);
        textViewText3.setPadding(0, dp(context, 4.0f), 0, 0);
        textViewText3.setTag(TAG_STATUS_HINT);
        linearLayout.addView(textViewText3);
        startStatusRefresh(viewGroup);
        makeGroupGap(linearLayout);
        linearLayout.addView(saveButton(context, "重启 QQ", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda95(context)));
        makeGroupGap(linearLayout);
        linearLayout.addView(saveButton(context, "清除缓存并重启 QQ", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda96(context)));
        makeGroupGap(linearLayout);
        addResetButton(context, linearLayout, "恢复默认", 4, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda97(context));
        android.widget.TextView textViewText4 = text(context, "Made by TraeWork", -10177034, 11.0f, 17);
        textViewText4.setPadding(0, dp(context, 14.0f), 0, 0);
        linearLayout.addView(textViewText4, rootLp());
        viewGroup.addView(linearLayout);
    }

    private static android.graphics.drawable.Drawable loadModuleIcon(android.content.Context context) {
        try {
            return context.createPackageContext("com.tencent.qqlitepro", 2).getResources().getDrawable(com.tencent.qqlitepro.R.mipmap.ic_launcher);
        } catch (java.lang.Throwable thRethrow14) {
            com.tencent.qqlitepro.util.Log.w("加载模块图标失败: " + thRethrow14);
            return null;
        }
    }

    private static android.view.View infoLine(android.content.Context context, java.lang.String str, java.lang.String str2) {
        android.widget.TextView textViewText = text(context, str + " : " + str2, -6643546, 14.0f, 17);
        textViewText.setPadding(0, dp(context, 5.0f), 0, dp(context, 5.0f));
        return textViewText;
    }

    private static android.view.View statusLine(android.content.Context context, java.lang.String str, boolean z, java.lang.String str2) {
        java.lang.StringBuilder sb = z ? new java.lang.StringBuilder("已") : new java.lang.StringBuilder("未");
        sb.append(str.replace("状态", ""));
        return statusTextLine(context, str, sb.toString(), z ? -11751600 : -1739917, str2);
    }

    private static android.view.View statusTextLine(android.content.Context context, java.lang.String str, java.lang.String str2, int i, java.lang.String str3) {
        android.widget.TextView textViewText = text(context, str + " : " + str2, i, 14.0f, 17);
        textViewText.setPadding(0, dp(context, 5.0f), 0, dp(context, 5.0f));
        textViewText.setTag(str3);
        return textViewText;
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.hook.SettingsInjector$11, reason: invalid class name */
    static class AnonymousClass11 implements java.lang.Runnable {
        final /* synthetic */ android.view.ViewGroup val$group;
        final /* synthetic */ android.os.Handler val$h;

        AnonymousClass11(android.view.ViewGroup viewGroup, android.os.Handler handler) {
            this.val$group = viewGroup;
            this.val$h = handler;
        }

        @Override // java.lang.Runnable
        public void run() {
            android.view.View viewFindViewWithTag = this.val$group.findViewWithTag(com.tencent.qqlitepro.hook.SettingsInjector.TAG_STATUS_FW);
            android.view.View viewFindViewWithTag2 = this.val$group.findViewWithTag(com.tencent.qqlitepro.hook.SettingsInjector.TAG_STATUS_ACT);
            android.view.View viewFindViewWithTag3 = this.val$group.findViewWithTag(com.tencent.qqlitepro.hook.SettingsInjector.TAG_STATUS_INJ);
            android.view.View viewFindViewWithTag4 = this.val$group.findViewWithTag(com.tencent.qqlitepro.hook.SettingsInjector.TAG_STATUS_HINT);
            if (viewFindViewWithTag == null || viewFindViewWithTag2 == null || viewFindViewWithTag3 == null || viewFindViewWithTag.getParent() == null || viewFindViewWithTag2.getParent() == null || viewFindViewWithTag3.getParent() == null) {
                return;
            }
            android.content.Context context = this.val$group.getContext();
            int iFramework = com.tencent.qqlitepro.util.Status.framework(context);
            boolean zActivated = com.tencent.qqlitepro.util.Status.activated(context);
            boolean zInjected = com.tencent.qqlitepro.util.Status.injected(context);
            if (viewFindViewWithTag instanceof android.widget.TextView) {
                android.widget.TextView textView = (android.widget.TextView) viewFindViewWithTag;
                textView.setText("运行框架 : " + com.tencent.qqlitepro.util.Status.frameworkName(iFramework));
                textView.setTextColor(com.tencent.qqlitepro.hook.SettingsInjector.fwColor(iFramework));
            }
            if (viewFindViewWithTag2 instanceof android.widget.TextView) {
                android.widget.TextView textView2 = (android.widget.TextView) viewFindViewWithTag2;
                textView2.setText("激活状态 : ".concat(zActivated ? "已激活" : "未激活"));
                textView2.setTextColor(zActivated ? -11751600 : -1739917);
            }
            if (viewFindViewWithTag3 instanceof android.widget.TextView) {
                android.widget.TextView textView3 = (android.widget.TextView) viewFindViewWithTag3;
                textView3.setText("注入状态 : ".concat(zInjected ? "已注入" : "未注入"));
                textView3.setTextColor(zInjected ? -11751600 : -1739917);
            }
            if (viewFindViewWithTag4 instanceof android.widget.TextView) {
                java.lang.StringBuilder sb = new java.lang.StringBuilder();
                if (zActivated && zInjected) {
                    sb.append("模块已在 QQMax 中生效");
                } else {
                    sb.append("未生效：");
                    sb.append(com.tencent.qqlitepro.util.Status.activationHint(iFramework));
                }
                java.lang.String strAndroid81Hint = com.tencent.qqlitepro.util.Status.android81Hint();
                if (strAndroid81Hint.length() > 0) {
                    sb.append('\n');
                    sb.append(strAndroid81Hint);
                }
                android.widget.TextView textView4 = (android.widget.TextView) viewFindViewWithTag4;
                textView4.setText(sb.toString());
                textView4.setTextColor((zActivated && zInjected) ? -11751600 : -1739917);
            }
            this.val$h.postDelayed(this, 1000L);
        }
    }

    private static void startStatusRefresh(android.view.ViewGroup viewGroup) {
        if (viewGroup == null) {
            return;
        }
        android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        handler.post(new com.tencent.qqlitepro.hook.SettingsInjector.AnonymousClass11(viewGroup, handler));
    }

    private static android.widget.TextView section(android.content.Context context, java.lang.String str) {
        android.widget.TextView textViewText = text(context, str, ACCENT, 14.0f, 8388611);
        textViewText.setPadding(dp(context, 20.0f), dp(context, 14.0f), dp(context, 20.0f), dp(context, 6.0f));
        return textViewText;
    }

    private static android.view.View switchRow(android.content.Context context, java.lang.String str, java.lang.String str2, boolean z, com.tencent.qqlitepro.hook.SettingsInjector.ThConsumer thConsumer) {
        return switchRowState(context, str, str2, z, null, thConsumer);
    }

    private static android.view.View switchRowState(android.content.Context context, java.lang.String str, java.lang.String str2, boolean z, android.widget.CompoundButton[] compoundButtonArr) {
        return switchRowState(context, str, str2, z, compoundButtonArr, null);
    }

    private static android.view.View switchRowState(android.content.Context context, java.lang.String str, java.lang.String str2, boolean z, android.widget.CompoundButton[] compoundButtonArr, com.tencent.qqlitepro.hook.SettingsInjector.ThConsumer thConsumer) {
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(SURFACE_CONTAINER);
        gradientDrawable.setCornerRadius(dpLite(14.0f));
        linearLayout.setBackground(gradientDrawable);
        linearLayout.setPadding(dp(context, 12.0f), dp(context, 12.0f), dp(context, 12.0f), dp(context, 12.0f));
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.leftMargin = dp(context, 12.0f);
        layoutParamsRootLp.rightMargin = dp(context, 12.0f);
        layoutParamsRootLp.bottomMargin = dp(context, 6.0f);
        linearLayout.setLayoutParams(layoutParamsRootLp);
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
        android.widget.TextView textViewText = text(context, str, TITLE, 15.0f, 8388611);
        textViewText.setPadding(0, 0, dp(context, 8.0f), 0);
        android.widget.TextView textViewText2 = text(context, str2, -6643546, 11.0f, 8388611);
        linearLayout2.addView(textViewText, rootLp());
        linearLayout2.addView(textViewText2, rootLp());
        linearLayout.addView(linearLayout2);
        android.widget.CompoundButton compoundButtonCreateSwitch = createSwitch(context);
        compoundButtonCreateSwitch.setChecked(z);
        if (compoundButtonArr != null) {
            compoundButtonArr[0] = compoundButtonCreateSwitch;
        }
        if (thConsumer != null) {
            compoundButtonCreateSwitch.setOnCheckedChangeListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda139(thConsumer));
        }
        linearLayout.addView(compoundButtonCreateSwitch);
        return linearLayout;
    }

    static android.widget.CompoundButton createSwitch(android.content.Context context) {
        try {
            return (android.widget.CompoundButton) java.lang.Class.forName("com.google.android.material.switchmaterial.SwitchMaterial", false, context.getClassLoader()).getDeclaredConstructor(android.content.Context.class).newInstance(context);
        } catch (java.lang.Throwable unused) {
            android.widget.Switch r0 = new android.widget.Switch(context);
            styleM3Switch(r0);
            return r0;
        }
    }

    private static void styleM3Switch(android.widget.Switch r4) {
        try {
            int[][] iArr = {new int[]{android.R.attr.state_checked}, new int[0]};
            android.content.res.ColorStateList colorStateList = new android.content.res.ColorStateList(iArr, new int[]{ACCENT, SWITCH_TRACK_OFF});
            android.content.res.ColorStateList colorStateList2 = new android.content.res.ColorStateList(iArr, new int[]{-1, -6643546});
            r4.setTrackTintList(colorStateList);
            r4.setThumbTintList(colorStateList2);
            r4.setScaleX(0.88f);
            r4.setScaleY(0.88f);
        } catch (java.lang.Throwable thRethrow14) {
            com.tencent.qqlitepro.util.Log.w("设置 Switch M3 样式失败: " + thRethrow14);
        }
    }

    private static android.view.View modeRow(android.content.Context context, java.lang.String str, java.lang.String str2, boolean z, boolean z2) {
        int i = z2 ? 1 : 2;
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(context, 20.0f), dp(context, 12.0f), dp(context, 20.0f), dp(context, 12.0f));
        linearLayout.setLayoutParams(rootLp());
        linearLayout.setTag(java.lang.Integer.valueOf(i));
        linearLayout.setBackground(makeRowBackground(z));
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
        android.widget.TextView textViewText = text(context, str, z ? ACCENT : TITLE, 15.0f, 8388611);
        android.widget.TextView textViewText2 = text(context, str2, -6643546, 11.0f, 8388611);
        linearLayout2.addView(textViewText, rootLp());
        linearLayout2.addView(textViewText2, rootLp());
        linearLayout.addView(linearLayout2);
        linearLayout.addView(text(context, z ? "✓" : "", z ? ACCENT : 0, 18.0f, 17));
        linearLayout.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda70(i));
        return linearLayout;
    }

    private static android.graphics.drawable.Drawable makeRowBackground(boolean z) {
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(z ? 339442943 : 0);
        gradientDrawable.setCornerRadius(dpLite(12.0f));
        return gradientDrawable;
    }

    private static android.widget.EditText edit(android.content.Context context, java.lang.String str, java.lang.String str2, int i) {
        android.widget.EditText editText = new android.widget.EditText(context);
        if (str == null) {
            str = "";
        }
        editText.setText(str);
        if (str2 == null) {
            str2 = "";
        }
        editText.setHint(str2);
        editText.setMinLines(i);
        editText.setTextSize(14.0f);
        editText.setTextColor(TITLE);
        editText.setHintTextColor(HINT);
        editText.setPadding(dp(context, 12.0f), dp(context, 8.0f), dp(context, 12.0f), dp(context, 8.0f));
        return editText;
    }

    private static android.view.View editInCard(android.content.Context context, android.widget.EditText editText) {
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(-16777216);
        gradientDrawable.setStroke(1, DIVIDER);
        gradientDrawable.setCornerRadius(dpLite(10.0f));
        editText.setBackground(gradientDrawable);
        return editText;
    }

    private static android.widget.LinearLayout.LayoutParams inputLp() {
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.topMargin = dpLite(4.0f);
        layoutParamsRootLp.bottomMargin = dpLite(6.0f);
        return layoutParamsRootLp;
    }

    private static void buildDownloadManage(android.content.Context context, android.view.ViewGroup viewGroup) {
        if (context instanceof android.app.Activity) {
            sFileHost = (android.app.Activity) context;
        }
        viewGroup.addView(section(context, "下载管理"));

        /* 下载文件路径 */
        android.widget.LinearLayout dlCard = new android.widget.LinearLayout(context);
        dlCard.setOrientation(1);
        android.graphics.drawable.GradientDrawable dlBg = new android.graphics.drawable.GradientDrawable();
        dlBg.setColor(SURFACE_CONTAINER);
        dlBg.setCornerRadius(dpLite(14.0f));
        dlCard.setBackground(dlBg);
        dlCard.setPadding(dp(context, 12.0f), dp(context, 14.0f), dp(context, 12.0f), dp(context, 14.0f));
        dlCard.setLayoutParams(rootLp());
        dlCard.addView(text(context, "文件保存路径", TITLE, 14.0f, 8388611), rootLp());
        dlCard.addView(text(context, com.tencent.qqlitepro.util.Config.downloadDir(context), -6643546, 12.0f, 8388611), rootLp());
        viewGroup.addView(dlCard);
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "修改文件保存路径", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda217()));
        makeGroupGap(viewGroup);

        /* 图片保存路径 */
        android.widget.LinearLayout imgCard = new android.widget.LinearLayout(context);
        imgCard.setOrientation(1);
        android.graphics.drawable.GradientDrawable imgBg = new android.graphics.drawable.GradientDrawable();
        imgBg.setColor(SURFACE_CONTAINER);
        imgBg.setCornerRadius(dpLite(14.0f));
        imgCard.setBackground(imgBg);
        imgCard.setPadding(dp(context, 12.0f), dp(context, 14.0f), dp(context, 12.0f), dp(context, 14.0f));
        imgCard.setLayoutParams(rootLp());
        imgCard.addView(text(context, "图片保存路径（独立）", TITLE, 14.0f, 8388611), rootLp());
        imgCard.addView(text(context, com.tencent.qqlitepro.util.Config.imageSaveDir(context), -6643546, 12.0f, 8388611), rootLp());
        viewGroup.addView(imgCard);
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "修改图片保存路径", new Runnable() {
            @Override
            public void run() {
                pickMediaSaveDir(context, "image");
            }
        }));
        makeGroupGap(viewGroup);

        /* 视频保存路径 */
        android.widget.LinearLayout vidCard = new android.widget.LinearLayout(context);
        vidCard.setOrientation(1);
        android.graphics.drawable.GradientDrawable vidBg = new android.graphics.drawable.GradientDrawable();
        vidBg.setColor(SURFACE_CONTAINER);
        vidBg.setCornerRadius(dpLite(14.0f));
        vidCard.setBackground(vidBg);
        vidCard.setPadding(dp(context, 12.0f), dp(context, 14.0f), dp(context, 12.0f), dp(context, 14.0f));
        vidCard.setLayoutParams(rootLp());
        vidCard.addView(text(context, "视频保存路径（独立）", TITLE, 14.0f, 8388611), rootLp());
        vidCard.addView(text(context, com.tencent.qqlitepro.util.Config.videoSaveDir(context), -6643546, 12.0f, 8388611), rootLp());
        viewGroup.addView(vidCard);
        makeGroupGap(viewGroup);
        viewGroup.addView(saveButton(context, "修改视频保存路径", new Runnable() {
            @Override
            public void run() {
                pickMediaSaveDir(context, "video");
            }
        }));
        makeGroupGap(viewGroup);

        /* 合并列表：已下载文件 + 已保存媒体 */
        android.widget.LinearLayout listCard = new android.widget.LinearLayout(context);
        listCard.setOrientation(1);
        android.graphics.drawable.GradientDrawable listBg = new android.graphics.drawable.GradientDrawable();
        listBg.setColor(SURFACE_CONTAINER);
        listBg.setCornerRadius(dpLite(14.0f));
        listCard.setBackground(listBg);
        listCard.setPadding(dp(context, 12.0f), dp(context, 14.0f), dp(context, 12.0f), dp(context, 14.0f));
        listCard.setLayoutParams(rootLp());
        listCard.addView(text(context, "已下载文件与已保存媒体（长按操作）", TITLE, 14.0f, 8388611), rootLp());

        java.util.ArrayList<java.io.File> all = new java.util.ArrayList<java.io.File>();
        java.util.HashSet<String> seen = new java.util.HashSet<String>();
        java.io.File[] dl = listDownloadFiles(context);
        if (dl != null) {
            for (java.io.File f : dl) {
                if (f != null && f.isFile() && seen.add(f.getAbsolutePath())) all.add(f);
            }
        }
        java.io.File[] imgs = listDirFiles(com.tencent.qqlitepro.util.Config.imageSaveDir(context));
        if (imgs != null) {
            for (java.io.File f : imgs) {
                if (f != null && f.isFile() && seen.add(f.getAbsolutePath())) all.add(f);
            }
        }
        java.io.File[] vids = listDirFiles(com.tencent.qqlitepro.util.Config.videoSaveDir(context));
        if (vids != null) {
            for (java.io.File f : vids) {
                if (f != null && f.isFile() && seen.add(f.getAbsolutePath())) all.add(f);
            }
        }
        java.io.File[] merged = all.toArray(new java.io.File[0]);

        android.widget.ScrollView scrollView = new android.widget.ScrollView(context);
        scrollView.setFillViewport(false);
        scrollView.setVerticalScrollBarEnabled(true);
        android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(context, 6.0f);
        if (merged.length > 0) {
            lp.height = java.lang.Math.max(dp(context, 96.0f), java.lang.Math.min(dp(context, 320.0f), (merged.length * dp(context, 56.0f)) + dp(context, 12.0f)));
        }
        scrollView.setLayoutParams(lp);
        android.widget.LinearLayout listInner = new android.widget.LinearLayout(context);
        listInner.setOrientation(1);
        scrollView.addView(listInner);
        listCard.addView(scrollView);
        viewGroup.addView(listCard);
        populateFileList(context, listInner, merged);
    }

    /** 列出目录下文件（不存在/为空返回 null） */
    private static java.io.File[] listDirFiles(String dir) {
        try {
            java.io.File f = new java.io.File(dir);
            if (!f.exists() || !f.isDirectory()) {
                return null;
            }
            return f.listFiles();
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * 图片/视频保存路径选择：
     * 先让用户选择"用哪个应用来处理"（系统 chooser，与下载路径选择一致的交互），
     * 由所选应用返回目录（ACTION_OPEN_DOCUMENT_TREE）后转真实路径写入。
     */
    private static void pickMediaSaveDir(android.content.Context context, String kind) {
        try {
            if (!(context instanceof android.app.Activity)) {
                toast(context, "需在设置界面内使用");
                return;
            }
            android.app.Activity act = (android.app.Activity) context;
            sPickKind = kind;
            android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT_TREE);
            intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    | android.content.Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            act.startActivityForResult(android.content.Intent.createChooser(intent,
                    "选择处理的应用后选择" + ("image".equals(kind) ? "图片" : "视频") + "保存目录"), REQ_MEDIA_DIR_PICK);
        } catch (Throwable th) {
            com.tencent.qqlitepro.util.Log.w("打开目录选择器失败: " + th);
            toast(context, "打开目录选择器失败：" + th.getMessage());
        }
    }

    private static volatile String sPickKind = "image";

    /** 目录选择结果：tree URI -> 真实路径 -> 按图片/视频分别写入 */
    public static void handleMediaDirPicked(android.app.Activity activity, android.net.Uri uri, String kind) {
        try {
            if (uri == null) {
                return;
            }
            /* 持久化授权，之后内核/媒体写入可直接读写 */
            try {
                activity.getContentResolver().takePersistableUriPermission(uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                                | android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            } catch (Throwable ignored) {
            }
            String path = com.tencent.qqlitepro.util.Config.mapTreeUriToPathPublic(uri.toString());
            if (path == null) {
                path = uri.toString();
            }
            if ("image".equals(kind)) {
                com.tencent.qqlitepro.util.Config.setImageSaveDir(activity, path);
            } else {
                com.tencent.qqlitepro.util.Config.setVideoSaveDir(activity, path);
            }
            toast(activity, ("image".equals(kind) ? "图片" : "视频") + "保存路径已设为：\n" + path);
            com.tencent.qqlitepro.util.Log.i("媒体保存路径已设置 kind=" + kind + " path=" + path);
            try {
                if (sPageGroup != null) {
                    openPage(sPageGroup, 10);
                }
            } catch (Throwable ignored) {}
        } catch (Throwable th) {
            com.tencent.qqlitepro.util.Log.w("处理目录选择失败: " + th);
        }
    }

    private static java.io.File[] listDownloadFiles(android.content.Context context) {
        java.io.File[] fileArrListFiles;
        try {
            java.io.File file = new java.io.File(com.tencent.qqlitepro.util.Config.downloadDir(context));
            if (!file.exists() || !file.isDirectory() || (fileArrListFiles = file.listFiles()) == null) {
                return null;
            }
            java.util.Arrays.sort(fileArrListFiles, new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda219());
            return fileArrListFiles;
        } catch (java.lang.Throwable thRethrow14) {
            com.tencent.qqlitepro.util.Log.w("列举下载目录失败: " + thRethrow14);
            return null;
        }
    }

    private static void populateFileList(android.content.Context context, android.widget.LinearLayout linearLayout, java.io.File[] fileArr) {
        linearLayout.removeAllViews();
        if (fileArr == null || fileArr.length == 0) {
            linearLayout.addView(text(context, "暂无下载文件（目录不存在或为空）", HINT, 12.0f, 8388611), rootLp());
            return;
        }
        boolean z = true;
        for (java.io.File file : fileArr) {
            if (file.isFile()) {
                android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(context);
                linearLayout2.setOrientation(1);
                linearLayout2.setPadding(dp(context, 2.0f), dp(context, 8.0f), dp(context, 2.0f), dp(context, 8.0f));
                linearLayout2.setLayoutParams(rootLp());
                linearLayout2.setClickable(true);
                linearLayout2.setLongClickable(true);
                linearLayout2.setTag(file);
                linearLayout2.setOnLongClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda31(context));
                android.widget.TextView textViewText = text(context, file.getName() + "  （长按操作）", TITLE, 14.0f, 8388611);
                android.widget.TextView textViewText2 = text(context, humanSize(file.length()) + "  ·  " + com.tencent.qqlitepro.http.FakeVoice.formatTime(file.lastModified()), -6643546, 11.0f, 8388611);
                textViewText.setSingleLine(true);
                linearLayout2.addView(textViewText, rootLp());
                linearLayout2.addView(textViewText2, rootLp());
                linearLayout.addView(linearLayout2, rootLp());
                if (!z) {
                    android.view.View view = new android.view.View(context);
                    view.setBackgroundColor(DIVIDER);
                    linearLayout.addView(view, new android.widget.LinearLayout.LayoutParams(-1, dp(context, 1.0f)));
                }
                z = false;
            }
        }
    }

    static /* synthetic */ boolean lambda$populateFileList$212(android.content.Context context, android.view.View view) {
        showDownloadFileMenu(context, (java.io.File) view.getTag());
        return true;
    }

    /** 自绘文件操作卡片（不用安卓原生 AlertDialog 样式） */
    private static void showDownloadFileMenu(android.content.Context context, java.io.File file) {
        try {
            android.app.Dialog dialog = new android.app.Dialog(context);
            dialog.requestWindowFeature(1);
            android.widget.LinearLayout root = new android.widget.LinearLayout(context);
            root.setOrientation(1);
            android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
            bg.setColor(-14605507);
            bg.setCornerRadius(dpLite(16.0f));
            root.setBackground(bg);
            int pad = dp(context, 16.0f);
            root.setPadding(pad, dp(context, 18.0f), pad, dp(context, 12.0f));

            root.addView(text(context, file.getName(), TITLE, 15.5f, 3), rootLp());
            root.addView(text(context, humanSize(file.length()) + "  ·  "
                    + com.tencent.qqlitepro.http.FakeVoice.formatTime(file.lastModified())
                    + "  ·  " + file.getParent(), HINT, 11.0f, 3), withTop(context, 4.0f));

            final android.app.Dialog fDialog = dialog;
            final android.content.Context fCtx = context;
            final java.io.File fFile = file;
            String[][] items = {
                    {"打开（选择应用）", "open"},
                    {"删除文件", "delete"},
                    {"取消", "cancel"}
            };
            for (String[] it : items) {
                android.widget.LinearLayout row = new android.widget.LinearLayout(context);
                row.setOrientation(1);
                row.setClickable(true);
                android.graphics.drawable.GradientDrawable rowBg = new android.graphics.drawable.GradientDrawable();
                rowBg.setColor(-15461382);
                rowBg.setCornerRadius(dpLite(12.0f));
                row.setBackground(rowBg);
                int rp = dp(context, 10.0f);
                row.setPadding(rp, dp(context, 12.0f), rp, dp(context, 12.0f));
                row.addView(text(context, it[0], it[2].equals("cancel") ? HINT : TITLE, 14.5f, 3), rootLp());
                row.setOnClickListener(new android.view.View.OnClickListener() {
                    @Override
                    public void onClick(android.view.View v) {
                        try {
                            dialog.dismiss();
                        } catch (Throwable ignored) {}
                        if ("open".equals(it[2])) {
                            openDownloadFile(fCtx, fFile);
                        } else if ("delete".equals(it[2])) {
                            deleteDownloadFile(fCtx, fFile);
                        }
                    }
                });
                android.widget.LinearLayout.LayoutParams rowLp = rootLp();
                rowLp.topMargin = dp(context, 8.0f);
                root.addView(row, rowLp);
            }

            scrollHostDialog(dialog, root);
        } catch (java.lang.Throwable thRethrow14) {
            com.tencent.qqlitepro.util.Log.w("弹出文件操作菜单失败: " + thRethrow14);
        }
    }

    /** 包一层透明 ScrollView 展示内容卡片（居中，宽度 92%） */
    private static void scrollHostDialog(android.app.Dialog dialog, android.view.View content) {
        try {
            android.content.Context ctx = (android.content.Context) content.getTag();
        } catch (Throwable ignored) {}
        try {
            android.content.Context c = null;
            try {
                c = ((android.view.View) content).getContext();
            } catch (Throwable ignored) {}
            android.widget.ScrollView sv = new android.widget.ScrollView(c);
            android.widget.FrameLayout wrap = new android.widget.FrameLayout(c);
            int pad = dp(c, 20.0f);
            wrap.setPadding(pad, dp(c, 60.0f), pad, dp(c, 40.0f));
            android.widget.FrameLayout.LayoutParams clp = new android.widget.FrameLayout.LayoutParams(
                    -1, -2);
            clp.setMargins(dp(c, 10.0f), 0, dp(c, 10.0f), 0);
            wrap.addView(content, clp);
            sv.addView(wrap);
            dialog.setContentView(sv);
            if (dialog.getWindow() != null) {
                android.view.WindowManager.LayoutParams attrs = dialog.getWindow().getAttributes();
                attrs.width = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
                attrs.height = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
                dialog.getWindow().setAttributes(attrs);
                dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }
            dialog.show();
        } catch (Throwable th) {
            com.tencent.qqlitepro.util.Log.w("展示操作卡片失败: " + th);
        }
    }

    static /* synthetic */ void lambda$showDownloadFileMenu$213(android.content.Context context, java.io.File file, android.content.DialogInterface dialogInterface, int i) {
        if (i == 0) {
            openDownloadFile(context, file);
        } else if (i == 1) {
            deleteDownloadFile(context, file);
        }
    }

    private static void deleteDownloadFile(android.content.Context context, java.io.File file) {
        new android.app.AlertDialog.Builder(context).setTitle("删除文件").setMessage("确认删除 " + file.getName() + " ？").setNegativeButton("取消", (android.content.DialogInterface.OnClickListener) null).setPositiveButton("删除", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda7(file, context)).show();
    }

    static /* synthetic */ void lambda$deleteDownloadFile$214(java.io.File file, android.content.Context context, android.content.DialogInterface dialogInterface, int i) {
        java.lang.String str = "删除失败";
        try {
            str = file.delete() ? "已删除" : "删除失败";
        } catch (java.lang.Throwable thRethrow14) {
            com.tencent.qqlitepro.util.Log.w("删除下载文件失败: " + thRethrow14);
        }
        toast(context, str);
        android.view.ViewGroup viewGroup = sPageGroup;
        if (viewGroup != null) {
            refreshPage(viewGroup, 10);
        }
    }

    private static void allowFileUriLaunch() {
        if (sFileUriAllowed) {
            return;
        }
        sFileUriAllowed = true;
        try {
            java.lang.Class<?> cls = java.lang.Class.forName("android.os.StrictMode");
            java.lang.Class<?> cls2 = java.lang.Class.forName("android.os.StrictMode$VmPolicy");
            java.lang.Object obj = cls2.getField("LAX").get(null);
            java.lang.Class<?> cls3 = java.lang.Class.forName("android.os.StrictMode$VmPolicy$Builder");
            cls.getMethod("setVmPolicy", cls2).invoke(null, cls3.getMethod("build", new java.lang.Class[0]).invoke(cls3.getConstructor(cls2).newInstance(obj), new java.lang.Object[0]));
        } catch (java.lang.Throwable unused) {
        }
    }

    private static void openDownloadFile(android.content.Context context, java.io.File file) {
        try {
            allowFileUriLaunch();
            android.net.Uri uriFromFile = android.net.Uri.fromFile(file);
            java.lang.String str = "*/*";
            int iLastIndexOf = file.getName().lastIndexOf(46);
            if (iLastIndexOf >= 0 && iLastIndexOf < file.getName().length() - 1) {
                java.lang.String mimeTypeFromExtension = android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(file.getName().substring(iLastIndexOf + 1).toLowerCase(java.util.Locale.US));
                if (mimeTypeFromExtension != null && !mimeTypeFromExtension.isEmpty()) {
                    str = mimeTypeFromExtension;
                }
            }
            android.content.Intent intent = new android.content.Intent("android.intent.action.VIEW");
            intent.setDataAndType(uriFromFile, str);
            intent.addFlags(1);
            context.startActivity(android.content.Intent.createChooser(intent, "选择用什么打开 " + file.getName()));
        } catch (java.lang.Throwable thRethrow14) {
            com.tencent.qqlitepro.util.Log.w("打开下载文件失败: " + thRethrow14);
            toast(context, "无法打开该文件");
        }
    }

    /**
     * 启动系统安装器安装更新包。
     *
     * ===== 修复 bug #7（下载更新包报错） =====
     *
     * 原实现：
     *     allowFileUriLaunch();                       // 反射把 StrictMode 设为 LAX
     *     Uri uri = Uri.fromFile(file);               // file:// URI
     *     intent.setDataAndType(uri, "application/vnd...");
     *
     * 问题：
     *   1) Android 7.0(API 24) 起，跨进程传递 file:// URI 会抛
     *      FileUriExposedException。allowFileUriLaunch() 依赖
     *      StrictMode$VmPolicy$Builder 的构造签名，部分 ROM 上反射直接失败
     *      （异常被 catch 后静默忽略），于是安装必然报错。
     *   2) 即便反射成功，在宿主进程里把 StrictMode 全局设为 LAX
     *      副作用过大，且系统安装器是另一个进程，仍可能拒绝。
     *
     * 现改为标准 FileProvider：
     *   - Manifest 已声明 androidx.core.content.FileProvider
     *     authorities = com.tencent.qqlitepro.fileprovider
     *   - res/xml/file_paths.xml 映射了 filesDir/update 等目录
     *   - 用 FLAG_GRANT_READ_URI_PERMISSION 把读权限授给安装器
     *   - FileProvider 不可用时，退回 file:// 方案（老系统仍能装）
     */
    private static void installApk(android.content.Context context, java.io.File file) {
        if (file == null || !file.exists()) {
            toast(context, "更新包不存在，请重新下载");
            return;
        }
        android.content.Intent intent = new android.content.Intent("android.intent.action.VIEW");
        intent.setType("application/vnd.android.package-archive");
        boolean ok = false;

        /* ---- 首选：FileProvider（Android 7+ 唯一可靠方案） ---- */
        try {
            android.net.Uri uri = com.tencent.qqlitepro.UpdateFileProvider.uriFor(file);
            intent.setDataAndType(uri, "application/vnd.android.package-archive");
            intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            ok = true;
            com.tencent.qqlitepro.util.Log.i("安装更新包(FileProvider): " + uri);
        } catch (java.lang.Throwable t1) {
            com.tencent.qqlitepro.util.Log.w("FileProvider 安装失败，尝试 file:// 兜底: " + t1);
        }

        /* ---- 兜底：老系统 / FileProvider 未生效时用 file:// ---- */
        if (!ok) {
            try {
                allowFileUriLaunch();
                android.net.Uri uri = android.net.Uri.fromFile(file);
                intent.setDataAndType(uri, "application/vnd.android.package-archive");
                intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
                intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
                context.startActivity(intent);
                ok = true;
                com.tencent.qqlitepro.util.Log.i("安装更新包(file://): " + uri);
            } catch (java.lang.Throwable t2) {
                com.tencent.qqlitepro.util.Log.w("启动系统安装器失败: " + t2);
            }
        }

        if (!ok) {
            toast(context, "无法启动安装器。更新包已保存在：\n" + file.getAbsolutePath()
                    + "\n请用文件管理器手动安装");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void launchDirPicker() {
        android.app.Activity activity = sFileHost;
        if (activity == null) {
            toast(activity, "未获取宿主 Activity，无法调起目录选择器");
            return;
        }
        try {
            android.content.Intent intent = new android.content.Intent("android.intent.action.OPEN_DOCUMENT_TREE");
            intent.addFlags(67);
            activity.startActivityForResult(android.content.Intent.createChooser(intent, "选择处理目录选择的应用"), REQ_DIR_PICK);
        } catch (java.lang.Throwable thRethrow14) {
            com.tencent.qqlitepro.util.Log.w("调起目录选择器失败: " + thRethrow14);
            toast(activity, "调起目录选择器失败");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void handleDirPicked(android.app.Activity activity, android.net.Uri uri) {
        if (activity == null) {
            activity = sFileHost;
        }
        new android.os.Handler(android.os.Looper.getMainLooper()).post(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda227(resolveTreePath(activity, uri)));
    }

    static /* synthetic */ void lambda$handleDirPicked$215(java.lang.String str) {
        android.view.ViewGroup viewGroup = sPageGroup;
        android.content.Context context = viewGroup != null ? viewGroup.getContext() : null;
        if (context == null) {
            return;
        }
        if (str == null) {
            toast(context, "无法解析所选目录，请重试");
            return;
        }
        com.tencent.qqlitepro.util.Config.setDownloadDir(context, str);
        toast(context, "已设置下载路径：" + str);
        refreshPage(viewGroup, 10);
    }

    private static java.lang.String resolveTreePath(android.content.Context context, android.net.Uri uri) {
        int iIndexOf;
        java.lang.String str;
        try {
            java.lang.String lastPathSegment = uri.getLastPathSegment();
            if ("com.android.externalstorage.documents".equals(uri.getAuthority()) && lastPathSegment != null) {
                if (lastPathSegment.startsWith("primary:")) {
                    java.lang.String strSubstring = lastPathSegment.substring(8);
                    if (strSubstring != null && !strSubstring.isEmpty()) {
                        return "/storage/emulated/0/" + strSubstring;
                    }
                    return "/storage/emulated/0";
                }
                int iIndexOf2 = lastPathSegment.indexOf(58);
                if (iIndexOf2 > 0) {
                    java.lang.String strSubstring2 = lastPathSegment.substring(0, iIndexOf2);
                    java.lang.String strSubstring3 = lastPathSegment.substring(iIndexOf2 + 1);
                    java.lang.StringBuilder sb = new java.lang.StringBuilder("/storage/");
                    sb.append(strSubstring2);
                    if (strSubstring3.isEmpty()) {
                        str = "";
                    } else {
                        str = "/" + strSubstring3;
                    }
                    sb.append(str);
                    java.lang.String string = sb.toString();
                    if (new java.io.File(string).isDirectory()) {
                        return string;
                    }
                }
            }
            java.lang.String strUriDisplayName = uriDisplayName(context, uri);
            if (strUriDisplayName != null && !strUriDisplayName.isEmpty() && !strUriDisplayName.contains("/") && !strUriDisplayName.contains("\\")) {
                return "/sdcard/" + strUriDisplayName;
            }
            if (lastPathSegment != null && (iIndexOf = lastPathSegment.indexOf(58)) >= 0) {
                java.lang.String strSubstring4 = lastPathSegment.substring(iIndexOf + 1);
                if (!strSubstring4.isEmpty()) {
                    java.lang.String str2 = "/storage/emulated/0/" + strSubstring4;
                    if (new java.io.File(str2).isDirectory()) {
                        return str2;
                    }
                }
            }
            return null;
        } catch (java.lang.Throwable thRethrow14) {
            com.tencent.qqlitepro.util.Log.w("解析目录失败: " + thRethrow14);
            return null;
        }
    }

    private static android.view.View saveButton(android.content.Context context, java.lang.String str, java.lang.Runnable runnable) {
        android.widget.TextView textViewText = text(context, str, TITLE, 15.0f, 17);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(BTN_FILL);
        gradientDrawable.setCornerRadius(dpLite(14.0f));
        textViewText.setBackground(gradientDrawable);
        textViewText.setTextColor(BTN_TEXT);
        textViewText.setPadding(dp(context, 16.0f), dp(context, 13.0f), dp(context, 16.0f), dp(context, 13.0f));
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.leftMargin = dp(context, 12.0f);
        layoutParamsRootLp.rightMargin = dp(context, 12.0f);
        textViewText.setLayoutParams(layoutParamsRootLp);
        textViewText.setClickable(true);
        textViewText.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda154(textViewText, gradientDrawable, runnable));
        return textViewText;
    }

    static /* synthetic */ void lambda$saveButton$217(android.widget.TextView textView, android.graphics.drawable.GradientDrawable gradientDrawable, java.lang.Runnable runnable, android.view.View view) {
        try {
            android.graphics.drawable.GradientDrawable gradientDrawable2 = new android.graphics.drawable.GradientDrawable();
            gradientDrawable2.setShape(0);
            gradientDrawable2.setColor(BTN_FILL_PRESS);
            gradientDrawable2.setCornerRadius(dpLite(14.0f));
            textView.setBackground(gradientDrawable2);
            textView.postDelayed(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda5(textView, gradientDrawable), 180L);
        } catch (java.lang.Throwable unused) {
        }
        if (runnable != null) {
            runnable.run();
        }
    }

    private static void addResetButton(android.content.Context context, android.view.ViewGroup viewGroup, java.lang.String str, int i, java.lang.Runnable runnable) {
        android.widget.TextView textViewText = text(context, str, -1, 15.0f, 17);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(-5036514);
        gradientDrawable.setCornerRadius(dpLite(14.0f));
        textViewText.setBackground(gradientDrawable);
        textViewText.setTextColor(-1);
        textViewText.setPadding(dp(context, 16.0f), dp(context, 13.0f), dp(context, 16.0f), dp(context, 13.0f));
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.leftMargin = dp(context, 12.0f);
        layoutParamsRootLp.rightMargin = dp(context, 12.0f);
        textViewText.setLayoutParams(layoutParamsRootLp);
        textViewText.setClickable(true);
        textViewText.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda13(textViewText, gradientDrawable, context, runnable, viewGroup, i));
        viewGroup.addView(textViewText);
    }

    static /* synthetic */ void lambda$addResetButton$220(android.widget.TextView textView, android.graphics.drawable.GradientDrawable gradientDrawable, android.content.Context context, java.lang.Runnable runnable, android.view.ViewGroup viewGroup, int i, android.view.View view) {
        try {
            android.graphics.drawable.GradientDrawable gradientDrawable2 = new android.graphics.drawable.GradientDrawable();
            gradientDrawable2.setShape(0);
            gradientDrawable2.setColor(-7594728);
            gradientDrawable2.setCornerRadius(dpLite(14.0f));
            textView.setBackground(gradientDrawable2);
            textView.postDelayed(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda212(textView, gradientDrawable), 180L);
        } catch (java.lang.Throwable unused) {
        }
        try {
            new android.app.AlertDialog.Builder(context).setTitle("恢复默认").setMessage("将清除本页页面的全部设置，确认继续？").setNegativeButton("取消", (android.content.DialogInterface.OnClickListener) null).setPositiveButton("确定", new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda213(runnable, context, viewGroup, i)).show();
        } catch (java.lang.Throwable unused2) {
            if (runnable != null) {
                runnable.run();
            }
            toast(context, "已恢复默认");
            refreshPage(viewGroup, i);
        }
    }

    static /* synthetic */ void lambda$addResetButton$219(java.lang.Runnable runnable, android.content.Context context, android.view.ViewGroup viewGroup, int i, android.content.DialogInterface dialogInterface, int i2) {
        if (runnable != null) {
            try {
                runnable.run();
            } catch (java.lang.Throwable unused) {
                return;
            }
        }
        toast(context, "已恢复默认");
        refreshPage(viewGroup, i);
    }

    private static android.view.View sessionActionButton(android.content.Context context, java.lang.String str, java.lang.Runnable runnable) {
        android.widget.TextView textViewText = text(context, str, BTN_TEXT, 13.0f, 17);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(BTN_FILL);
        gradientDrawable.setCornerRadius(dpLite(10.0f));
        textViewText.setBackground(gradientDrawable);
        textViewText.setPadding(dp(context, 12.0f), dp(context, 6.0f), dp(context, 12.0f), dp(context, 6.0f));
        android.widget.LinearLayout.LayoutParams layoutParamsRootLp = rootLp();
        layoutParamsRootLp.leftMargin = dp(context, 12.0f);
        layoutParamsRootLp.rightMargin = dp(context, 12.0f);
        textViewText.setLayoutParams(layoutParamsRootLp);
        textViewText.setMinHeight(0);
        textViewText.setClickable(true);
        textViewText.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda57(textViewText, gradientDrawable, runnable));
        return textViewText;
    }

    static /* synthetic */ void lambda$sessionActionButton$222(android.widget.TextView textView, android.graphics.drawable.GradientDrawable gradientDrawable, java.lang.Runnable runnable, android.view.View view) {
        try {
            android.graphics.drawable.GradientDrawable gradientDrawable2 = new android.graphics.drawable.GradientDrawable();
            gradientDrawable2.setShape(0);
            gradientDrawable2.setColor(BTN_FILL_PRESS);
            gradientDrawable2.setCornerRadius(dpLite(10.0f));
            textView.setBackground(gradientDrawable2);
            textView.postDelayed(new com.tencent.qqlitepro.hook.SettingsInjector$$ExternalSyntheticLambda177(textView, gradientDrawable), 180L);
        } catch (java.lang.Throwable unused) {
        }
        if (runnable != null) {
            runnable.run();
        }
    }

    private static void setPickerBtnLp(android.content.Context context, android.view.View view, int i, int i2) {
        try {
            android.view.ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
            if (layoutParams instanceof android.widget.LinearLayout.LayoutParams) {
                android.widget.LinearLayout.LayoutParams layoutParams2 = (android.widget.LinearLayout.LayoutParams) layoutParams;
                layoutParams2.topMargin = dp(context, i);
                layoutParams2.bottomMargin = dp(context, i2);
            }
        } catch (java.lang.Throwable unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void toast(android.content.Context context, java.lang.String str) {
        try {
            android.widget.Toast.makeText(context, str, 0).show();
        } catch (java.lang.Throwable unused) {
        }
    }

    private static void addDivider(android.view.ViewGroup viewGroup) {
        android.view.View view = new android.view.View(viewGroup.getContext());
        view.setBackgroundColor(DIVIDER);
        android.widget.LinearLayout.LayoutParams layoutParams = new android.widget.LinearLayout.LayoutParams(-1, java.lang.Math.max(1, dp(viewGroup.getContext(), 1.0f)));
        layoutParams.leftMargin = dp(viewGroup.getContext(), 20.0f);
        layoutParams.rightMargin = dp(viewGroup.getContext(), 20.0f);
        viewGroup.addView(view, layoutParams);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static android.widget.TextView text(android.content.Context context, java.lang.String str, int i, float f, int i2) {
        android.widget.TextView textView = new android.widget.TextView(context);
        textView.setText(str);
        textView.setTextColor(i);
        textView.setTextSize(f);
        textView.setGravity(i2);
        textView.setIncludeFontPadding(false);
        return textView;
    }

    private static android.widget.TextView selectableText(android.content.Context context, java.lang.String str, int i, float f) {
        android.widget.TextView textViewText = text(context, str, i, f, 8388611);
        if (str == null) {
            str = "";
        }
        textViewText.setText(new android.text.SpannableString(str));
        textViewText.setLineSpacing(dp(context, 4.0f), 1.0f);
        /*
         * 顺序很重要：先 attachLongPressCopy（内部会 linkify 并设置
         * LinkClickMovementMethod），再 makeSelectable 收口。
         * 反过来的话 linkify 会把 movement 换掉，
         * 于是又回到「触摸被吞、光标拖不动」的老问题。
         * 两个 MovementMethod 现在都不消费触摸，可安全叠加。
         */
        attachLongPressCopy(textViewText);
        makeSelectable(textViewText);
        return textViewText;
    }

    private static android.widget.LinearLayout.LayoutParams rootLp() {
        return new android.widget.LinearLayout.LayoutParams(-1, -2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int dp(android.content.Context context, float f) {
        return java.lang.Math.round(f * context.getResources().getDisplayMetrics().density);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int dpLite(float f) {
        return java.lang.Math.round(f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class RenderModeRow {
        final int mode;
        final android.widget.LinearLayout row;

        RenderModeRow(android.content.Context context, java.lang.String str, int i, android.view.ViewGroup viewGroup, int[] iArr, java.util.ArrayList<android.widget.TextView> arrayList, android.widget.TextView textView, java.lang.Runnable runnable) {
            this.mode = i;
            android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(context);
            this.row = linearLayout;
            linearLayout.setOrientation(0);
            linearLayout.setGravity(16);
            linearLayout.setPadding(com.tencent.qqlitepro.hook.SettingsInjector.dp(context, 6.0f), com.tencent.qqlitepro.hook.SettingsInjector.dp(context, 6.0f), com.tencent.qqlitepro.hook.SettingsInjector.dp(context, 6.0f), com.tencent.qqlitepro.hook.SettingsInjector.dp(context, 6.0f));
            linearLayout.setClickable(true);
            android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
            gradientDrawable.setShape(0);
            gradientDrawable.setColor(0);
            gradientDrawable.setCornerRadius(com.tencent.qqlitepro.hook.SettingsInjector.dpLite(12.0f));
            linearLayout.setBackground(gradientDrawable);
            android.widget.TextView textView2 = new android.widget.TextView(context);
            textView2.setTextSize(16.0f);
            textView2.setIncludeFontPadding(false);
            arrayList.add(textView2);
            linearLayout.addView(textView2, new android.widget.LinearLayout.LayoutParams(com.tencent.qqlitepro.hook.SettingsInjector.dp(context, 22.0f), com.tencent.qqlitepro.hook.SettingsInjector.dp(context, 22.0f)));
            android.widget.TextView textViewText = com.tencent.qqlitepro.hook.SettingsInjector.text(context, str, -13878709, 14.0f, 3);
            textViewText.setPadding(com.tencent.qqlitepro.hook.SettingsInjector.dp(context, 10.0f), 0, 0, 0);
            linearLayout.addView(textViewText, new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout.setOnClickListener(new com.tencent.qqlitepro.hook.SettingsInjector$RenderModeRow$$ExternalSyntheticLambda0(this, iArr, i, context, runnable, textView, gradientDrawable));
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$new$1(int[] iArr, int i, android.content.Context context, java.lang.Runnable runnable, android.widget.TextView textView, android.graphics.drawable.GradientDrawable gradientDrawable, android.view.View view) {
            if (iArr[0] != i) {
                iArr[0] = i;
                try {
                    com.tencent.qqlitepro.util.Config.setSendMode(context, i);
                } catch (java.lang.Throwable unused) {
                }
                if (runnable != null) {
                    runnable.run();
                }
                com.tencent.qqlitepro.hook.SettingsInjector.toast(context, i == 0 ? "已切换为伪图片发送" : "已切换为伪语音发送");
            }
            if (textView == null || textView.getContext() == null) {
                return;
            }
            try {
                android.graphics.drawable.GradientDrawable gradientDrawable2 = new android.graphics.drawable.GradientDrawable();
                gradientDrawable2.setShape(0);
                gradientDrawable2.setColor(339442943);
                gradientDrawable2.setCornerRadius(com.tencent.qqlitepro.hook.SettingsInjector.dpLite(12.0f));
                this.row.setBackground(gradientDrawable2);
                this.row.postDelayed(new com.tencent.qqlitepro.hook.SettingsInjector$RenderModeRow$$ExternalSyntheticLambda1(this, gradientDrawable), 180L);
            } catch (java.lang.Throwable unused2) {
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$new$0(android.graphics.drawable.GradientDrawable gradientDrawable) {
            this.row.setBackground(gradientDrawable);
        }
    }

}
