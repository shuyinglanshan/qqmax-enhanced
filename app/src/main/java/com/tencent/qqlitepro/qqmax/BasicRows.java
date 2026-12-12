package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

/**
 * The port's own switches INSIDE the module's basic-settings
 * page (trio round). lan looked for 「图片预览再发送」 inside
 * 基础设置 and could not find it: the level-web round had put
 * the toggle rows on the module HOME page instead. The switches
 * live here — and, since the uifix round, ONLY here: the home
 * page's duplicate toggle rows were removed (same keys, two
 * surfaces could disagree in displayed state; lan's standing
 * rule is switches belong to basic settings alone).
 *
 * Mount: after-hook SettingsInjector.buildFang(Context,
 * ViewGroup) — the builder of the basic-settings page
 * (openPage page=1). Rows are produced by the page's OWN
 * private builders (section / addDivider / switchRow) invoked
 * reflectively, so they are pixel-identical to the page's
 * native switch rows, real Switch widget included. The
 * ThConsumer callback is a java.lang.reflect.Proxy over the
 * page's package-private callback interface. If any of that
 * reflection fails on a future host build, the fallback builds
 * the same-spec rows by hand (spec copied from
 * SettingsInjector's switchRowState: card #212526 radius
 * 14dp, padding 12dp, margins 12/12/6, title 15sp, subtitle
 * 11sp #9AA0A6, author's styled Switch).
 *
 * uifix round: the miuiX round had replaced the native rows
 * with M3x card + custom-switch rows; lan reported those
 * clashed with the page's native rows (type size/weight,
 * subtitle grey, divider, switch size, truncated titles), so
 * the section is built with the author's builders again and
 * the page is no longer re-skinned by us. Subtitles were also
 * slimmed to one short phrase each.
 */
public final class BasicRows {
    private BasicRows() {}

    private static final String SECTION_TITLE = "QQMax 增强";
    private static final String TITLE_PIC = "图片预览再发送";
    private static final String SUB_PIC = "选图先预览";
    private static final String TITLE_BADGE = "群等级徽章";
    private static final String SUB_BADGE = "名牌显示等级";
    private static final String TITLE_HAPTIC = "长按触觉反馈";
    private static final String SUB_HAPTIC = "长按时震动";
    private static final String TITLE_SIX = "系统表情六列";
    private static final String SUB_SIX = "表情面板六列";
    private static final String TITLE_FAV = "收藏表情最近排序";
    private static final String SUB_FAV = "按最近使用排序";
    private static final String TITLE_INPUT = "输入状态显示";
    private static final String SUB_INPUT = "显示对方输入中";
    private static final String TITLE_SWIPE = "左滑回复";
    private static final String SUB_SWIPE = "左滑引用回复";
    private static final String TITLE_CROWN = "图片表冠缩放";
    private static final String SUB_CROWN = "表冠缩放图片";
    private static final String TITLE_GROUPS = "好友分组";
    private static final String SUB_GROUPS = "按分组显示";
    private static final String TITLE_STREAM = "视频流式播放";
    private static final String SUB_STREAM = "视频边下边播";
    private static final String TITLE_MENU = "聊天长按菜单改版";
    private static final String SUB_MENU = "菜单大圆角";
    private static final String TITLE_SEARCH = "聊天内搜索";
    private static final String SUB_SEARCH = "长按菜单搜索聊天记录";
    private static final String TITLE_LOCATE = "消息精确定位";
    private static final String SUB_LOCATE = "按 msgId/seq 跳转并高亮";
    private static final String TITLE_LONGPIC = "长截图预览增强";
    private static final String SUB_LONGPIC = "跳到底部 / 容器透明";
    private static final String TITLE_DELETE = "本地删除即时生效";
    private static final String SUB_DELETE = "删除后不回显";
    private static final String TITLE_UNREAD = "未读数修正";
    private static final String SUB_UNREAD = "以内核未读为准";
    private static final String TITLE_RESTORE = "会话恢复";
    private static final String SUB_RESTORE = "重建后回到原聊天";
    private static final String TITLE_SUPERFACE = "超级表情 APNG";
    private static final String SUB_SUPERFACE = "随包资源 + 宿主播放";
    private static final String TITLE_ANIEMOJI = "动画表情按摘要渲染";
    private static final String SUB_ANIEMOJI = "摘要/空间/回复横幅出图";
    private static final String TITLE_FAKEMEDIA = "伪媒体识别修复";
    private static final String SUB_FAKEMEDIA = "md5 定位 + 免分片";

    /** All twelve switches of the section: {title, subtitle, key}. */
    private static String[][] defs() {
        return new String[][]{
                {TITLE_PIC, SUB_PIC, PicPreview.KEY_ENABLED},
                {TITLE_BADGE, SUB_BADGE, GroupLevelBadge.KEY},
                {TITLE_HAPTIC, SUB_HAPTIC, Haptics.KEY},
                {TITLE_SIX, SUB_SIX, EmotionPanel.KEY_SIX},
                {TITLE_FAV, SUB_FAV, EmotionPanel.KEY_FAV},
                {TITLE_INPUT, SUB_INPUT, InputStatus.KEY},
                {TITLE_SWIPE, SUB_SWIPE, SwipeReply.KEY},
                {TITLE_CROWN, SUB_CROWN, CrownZoom.KEY},
                {TITLE_GROUPS, SUB_GROUPS, BuddyGroups.KEY},
                {TITLE_STREAM, SUB_STREAM, VideoStream.KEY},
                {TITLE_MENU, SUB_MENU, ChatMenuSkin.KEY},
                {TITLE_SEARCH, SUB_SEARCH, MsgSearchPage.KEY},
                {TITLE_LOCATE, SUB_LOCATE, MsgLocator.KEY},
                {TITLE_LONGPIC, SUB_LONGPIC, LongPicPreview.KEY},
                {TITLE_DELETE, SUB_DELETE, LocalDelete.KEY},
                {TITLE_UNREAD, SUB_UNREAD, UnreadFixer.KEY},
                {TITLE_RESTORE, SUB_RESTORE, SessionRestore.KEY},
                {TITLE_SUPERFACE, SUB_SUPERFACE, SuperFace.KEY},
                {TITLE_ANIEMOJI, SUB_ANIEMOJI, AnimatedEmoji.KEY},
                {TITLE_FAKEMEDIA, SUB_FAKEMEDIA, FakeMediaFix.KEY},
        };
    }

    // SettingsInjector palette (fallback rows only; uifix round:
    // values re-read from switchRowState — card #212526, title
    // #F2F3F5, subtitle #9AA0A6).
    private static final int FALLBACK_CARD = 0xFF212526;
    private static final int TITLE_COLOR = 0xFFF2F3F5;
    private static final int SUB_COLOR = 0xFF9AA0A6;

    private static boolean installed;

    public static synchronized void install() {
        if (installed) return;
        installed = true;
        try {
            Class<?> si = Class.forName(
                    "com.tencent.qqlitepro.hook.SettingsInjector", false,
                    BasicRows.class.getClassLoader());
            Method buildFang = null;
            for (Method m : si.getDeclaredMethods()) {
                if (m.getName().equals("buildFang")
                        && m.getParameterTypes().length == 2) {
                    buildFang = m;
                    break;
                }
            }
            if (buildFang == null) {
                Kernel.log("[基础设置] buildFang 未找到，开关行未装");
                return;
            }
            buildFang.setAccessible(true);
            XposedBridge.hookMethod(buildFang, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        Context ctx = (Context) param.args[0];
                        ViewGroup root = (ViewGroup) param.args[1];
                        if (ctx != null && root != null) appendRows(ctx, root);
                    } catch (Throwable t) {
                        Kernel.log("[基础设置] 开关行注入异常: " + t);
                    }
                }
            });
            Kernel.log("[基础设置] 开关行 hook 已装 (buildFang)");
        } catch (Throwable t) {
            installed = false;
            Kernel.log("[基础设置] 开关行 hook 装载失败: " + t);
        }
    }

    private static void appendRows(Context ctx, ViewGroup root) {
        // Self-heal first (crashpick round): same stacked-shell
        // hazard as the home page - prune stale fragments from
        // this page's ancestor chain, and let a skipped
        // re-delivery still dedupe bars. See HomeRows.
        BackNav.pruneStaleShell(root);
        if (findText(root, SECTION_TITLE) != null) {
            BackNav.dedupeBars(root);
            BackNav.markInjected(root);
            return; // already here
        }
        // BackNav (backnav round): sub-page top bar ("‹ 返回")
        // right under the author's page header, plus the
        // right-swipe gesture arming for the hosting activity.
        try {
            if (!BackNav.hasBar(root)) {
                /* topBar 已按需求移除返回按钮，返回 null，需判空 */
                View topBar = BackNav.topBar(ctx, false);
                if (topBar != null) {
                    root.addView(topBar, Math.min(1, root.getChildCount()));
                }
            }
            BackNav.arm(ctx, root);
        } catch (Throwable t) {
            Kernel.log("[基础设置] 返回栏注入异常: " + t);
        }
        // uifix round: the section is built with the author's
        // OWN builders (section / switchRow / addDivider via
        // reflection) so its rows are pixel-identical to the
        // page's native rows; the hand-built fallback carries
        // the same spec. The page is deliberately NOT re-skinned
        // by M3x anymore — the miuiX card skin was what made
        // this section clash with the rest of the page.
        if (!tryNativeRows(ctx, root)) {
            buildFallbackRows(ctx, root);
        }
        // Final guarantee (crashpick round): exactly one
        // BackNav bar in the finished page; mark as injected.
        BackNav.dedupeBars(root);
        BackNav.markInjected(root);
        Kernel.log("[基础设置] 开关行已注入（作者原生规格）");
    }

    /** Rows built by SettingsInjector's own section/addDivider/
     *  switchRow — visually indistinguishable from native rows. */
    private static boolean tryNativeRows(final Context ctx, ViewGroup root) {
        try {
            ClassLoader cl = BasicRows.class.getClassLoader();
            Class<?> si = Class.forName(
                    "com.tencent.qqlitepro.hook.SettingsInjector", false, cl);
            Class<?> thClass = Class.forName(
                    "com.tencent.qqlitepro.hook.SettingsInjector$ThConsumer",
                    false, cl);
            Method section = declared(si, "section",
                    Context.class, String.class);
            Method addDivider = declared(si, "addDivider", ViewGroup.class);
            Method switchRow = declared(si, "switchRow",
                    Context.class, String.class, String.class,
                    boolean.class, thClass);
            if (section == null || switchRow == null) return false;

            root.addView((View) section.invoke(null, ctx, SECTION_TITLE));
            String[][] defs = defs();
            int rendered = 0;
            for (int i = 0; i < defs.length; i++) {
                /*
                 * ===== 失效开关过滤（需求）=====
                 *
                 * 有些开关对应的功能已经被删掉或从未接上消费点，
                 * 但开关行还留在界面上 —— 用户点了没反应，以为坏了。
                 *
                 * 这里做一次活性校验：只渲染「确实有代码读这个 key」
                 * 的开关，没有读点的直接跳过并记一条日志。
                 *
                 * 判据用 WIRED_KEYS（下方静态集合），维护时新增开关
                 * 必须同时在那个集合里登记，否则不会显示 ——
                 * 这样能强制避免「加了开关忘了接逻辑」。
                 */
                if (!isWired(defs[i][2])) {
                    Kernel.log("[基础设置] 开关 \"" + defs[i][0] + "\" ("
                            + defs[i][2] + ") 无消费点，已隐藏");
                    continue;
                }
                View row = (View) switchRow.invoke(null, ctx,
                        defs[i][0], defs[i][1],
                        Cfg.getBool(defs[i][2], true),
                        consumer(ctx, thClass, defs[i][2], defs[i][0]));
                root.addView(row);
                if (addDivider != null && i + 1 < defs.length) {
                    addDivider.invoke(null, root);
                }
                rendered++;
            }
            Kernel.log("[基础设置] 本次渲染 " + rendered + "/" + defs.length + " 个开关");
            return true;
        } catch (Throwable t) {
            Kernel.log("[基础设置] 原生行构建失败: " + t);
            return false;
        }
    }

    /**
     * 已确认「有真实消费点」的开关 key。
     *
     * 每一项都在对应功能类里有 Cfg.getBool(key, ...) 读取：
     *   image_preview_before_send → PicPreview.KEY_ENABLED
     *   show_group_level_badge    → GroupLevelBadge.enabled()
     *   long_press_haptics        → Haptics 的 hook 内
     *   emotion_six_columns       → EmotionPanel.applySix
     *   fav_emotion_recent        → EmotionPanel.applyFav
     *   input_status              → InputStatus
     *   swipe_reply               → SwipeReply
     *   crown_zoom                → CrownZoom.enabled()
     *   friend_groups             → BuddyGroups.enabled()
     *   video_stream              → VideoStream.enabled()
     *   chat_menu_skin            → ChatMenuSkin
     *   chat_search               → MsgSearchPage.enabled()
     *   msg_locate                → MsgLocator.enabled()
     *   long_pic_preview          → LongPicPreview.enabled()
     *   local_delete              → LocalDelete.enabled()
     *   unread_fix                → UnreadFixer.enabled()
     *   session_restore           → SessionRestore.enabled()
     *   super_face_apng           → SuperFace.enabled()
     *   animated_emoji_render     → AnimatedEmoji.enabled()
     */
    private static final java.util.Set<String> WIRED_KEYS =
            new java.util.HashSet<String>(java.util.Arrays.asList(
                    PicPreview.KEY_ENABLED,
                    GroupLevelBadge.KEY,
                    Haptics.KEY,
                    EmotionPanel.KEY_SIX,
                    EmotionPanel.KEY_FAV,
                    InputStatus.KEY,
                    SwipeReply.KEY,
                    CrownZoom.KEY,
                    BuddyGroups.KEY,
                    VideoStream.KEY,
                    ChatMenuSkin.KEY,
                    MsgSearchPage.KEY,
                    MsgLocator.KEY,
                    LongPicPreview.KEY,
                    LocalDelete.KEY,
                    UnreadFixer.KEY,
                    SessionRestore.KEY,
                    SuperFace.KEY,
                    AnimatedEmoji.KEY,
                    FakeMediaFix.KEY
            ));

    private static boolean isWired(String key) {
        if (key == null || key.isEmpty()) {
            return false;
        }
        return WIRED_KEYS.contains(key);
    }

    /** Proxy over the page's package-private ThConsumer. */
    private static Object consumer(final Context ctx, Class<?> thClass,
                                   final String key, final String label) {
        InvocationHandler h = new InvocationHandler() {
            @Override public Object invoke(Object proxy, Method method,
                                           Object[] args) {
                if ("accept".equals(method.getName())
                        && args != null && args.length == 1
                        && args[0] instanceof Boolean) {
                    applyToggle(ctx, key, label,
                            ((Boolean) args[0]).booleanValue());
                }
                return null;
            }
        };
        return Proxy.newProxyInstance(thClass.getClassLoader(),
                new Class<?>[]{thClass}, h);
    }

    // ------------------------------------------------------------ fallback

    /** Hand-built copy of the author's section + switchRowState
     *  spec (uifix round): section label 14sp #3B7CFF with the
     *  author's padding; each row its own #212526 radius-14dp
     *  card, padding 12dp, side margins 12dp, bottom margin
     *  6dp; title 15sp, subtitle 11sp; author's styled Switch. */
    private static void buildFallbackRows(Context ctx, ViewGroup root) {
        TextView sec = new TextView(ctx);
        sec.setText(SECTION_TITLE);
        sec.setTextColor(0xFF3B7CFF);
        sec.setTextSize(14);
        sec.setIncludeFontPadding(false);
        sec.setPadding(dp(ctx, 20), dp(ctx, 14), dp(ctx, 20), dp(ctx, 6));
        root.addView(sec);
        String[][] defs = defs();
        for (int i = 0; i < defs.length; i++) {
            root.addView(fallbackSwitchRow(ctx, defs[i][0], defs[i][1],
                    defs[i][2]));
        }
    }

    private static View fallbackSwitchRow(final Context ctx, final String title,
                                          String sub, final String key) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(FALLBACK_CARD);
        bg.setCornerRadius(dp(ctx, 14));
        row.setBackground(bg);
        row.setPadding(dp(ctx, 12), dp(ctx, 12), dp(ctx, 12), dp(ctx, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(ctx, 12);
        lp.rightMargin = dp(ctx, 12);
        lp.bottomMargin = dp(ctx, 6);
        row.setLayoutParams(lp);

        LinearLayout texts = new LinearLayout(ctx);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextColor(TITLE_COLOR);
        t.setTextSize(15);
        t.setIncludeFontPadding(false);
        t.setPadding(0, 0, dp(ctx, 8), 0);
        texts.addView(t);
        TextView s = new TextView(ctx);
        s.setText(sub);
        s.setTextColor(SUB_COLOR);
        s.setTextSize(11);
        s.setIncludeFontPadding(false);
        texts.addView(s);
        row.addView(texts);

        Switch sw = M3x.styledSwitch(ctx, Cfg.getBool(key, true));
        sw.setOnCheckedChangeListener(
                new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(
                            CompoundButton button, boolean checked) {
                        applyToggle(ctx, key, title, checked);
                    }
                });
        row.addView(sw);
        return row;
    }

    // ------------------------------------------------------------ shared

    private static void applyToggle(Context ctx, String key, String label,
                                    boolean value) {
        try {
            HashMap<String, Object> patch = new HashMap<String, Object>();
            patch.put(key, Boolean.valueOf(value));
            Cfg.saveAll(patch);
            Kernel.log("[基础设置] 开关 " + label + " -> " + value
                    + " (key=" + key + ")");
            Kernel.toast(ctx, label + (value ? "：已开启" : "：已关闭"));
            /*
             * 图片预览的依赖：它只拦截作者的「系统媒体选择器」流程，
             * 而那条流程由基础设置里的「切换媒体选择器」开关控制。
             * 若该开关为关，选图会走原生选择器，预览永远不触发
             * —— 这正是用户反馈「图片预览发送没效果」的根因。
             *
             * 处理：用户主动开启「图片预览」即视为需要这条链路，
             * 这里**自动把「切换媒体选择器」也打开**（并告知），
             * 而不是只弹一句提示让用户自己去另一个页面找开关。
             */
            if (value && PicPreview.KEY_ENABLED.equals(key)) {
                Boolean authorOn = PicPreview.authorPickerEnabled(ctx);
                if (Boolean.FALSE.equals(authorOn)) {
                    try {
                        com.tencent.qqlitepro.util.Config
                                .setSystemMediaPickerEnabled(ctx, true);
                        Kernel.toast(ctx, "已同时开启「切换媒体选择器」（预览依赖它）");
                        Kernel.log("[基础设置] 图片预览开启 → 自动开启「切换媒体选择器」");
                    } catch (Throwable t) {
                        Kernel.toast(ctx, "还需手动开启本页「切换媒体选择器」");
                        Kernel.log("[基础设置] 自动开启媒体选择器失败: " + t);
                    }
                }
            }
        } catch (Throwable t) {
            Kernel.log("[基础设置] 开关保存失败 " + label + ": " + t);
            Kernel.toast(ctx, "保存失败：" + t.getMessage());
        }
    }

    private static Method declared(Class<?> cls, String name,
                                   Class<?>... params) {
        try {
            Method m = cls.getDeclaredMethod(name, params);
            m.setAccessible(true);
            return m;
        } catch (Throwable t) {
            return null;
        }
    }

    private static TextView findText(View view, String label) {
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            if (text != null && label.equals(text.toString())) {
                return (TextView) view;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                TextView found = findText(vg.getChildAt(i), label);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static int dp(Context ctx, float f) {
        return (int) (f * ctx.getResources().getDisplayMetrics().density + 0.5f);
    }
}
