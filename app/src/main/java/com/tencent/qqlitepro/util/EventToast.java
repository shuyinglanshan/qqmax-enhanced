package com.tencent.qqlitepro.util;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.util.HashMap;
import java.util.Map;

/**
 * 新事件 Toast 提示。
 *
 * 用于「有新通知 / 新公告 / 新临时会话消息」时立刻给用户一个提示，
 * 而不必等用户主动进模块查看。
 *
 * 设计要点：
 *   - **按类别节流**：同一类别在 {@link #THROTTLE_MS} 内只提示一次，
 *     避免批量到达时连弹十几条 Toast 把屏幕占满。
 *   - 内容变化才提示：相同内容重复到达不重复弹。
 *   - 主线程派发：调用方可能在任何线程。
 */
public final class EventToast {

    /** 同类别节流窗口 */
    private static final long THROTTLE_MS = 3000L;

    /** 类别 -> 上次提示时间 */
    private static final Map<String, Long> LAST_AT = new HashMap<>();
    /** 类别 -> 上次提示内容（内容相同不重复） */
    private static final Map<String, String> LAST_TEXT = new HashMap<>();

    /** 新通知 */
    public static final String CAT_NOTICE = "notice";
    /** 新公告 */
    public static final String CAT_ANNOUNCE = "announce";
    /** 新临时会话消息 */
    public static final String CAT_TEMP_CHAT = "tempchat";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private EventToast() {
    }

    /**
     * 提示一条新事件。
     *
     * @param cat  类别（用于节流），建议用本类的 CAT_* 常量
     * @param text 提示文案
     */
    public static void notify(final String cat, final String text) {
        if (cat == null || text == null || text.isEmpty()) {
            return;
        }
        try {
            long now = System.currentTimeMillis();
            synchronized (LAST_AT) {
                Long last = LAST_AT.get(cat);
                String lastText = LAST_TEXT.get(cat);
                /* 内容相同且未超窗口 → 跳过 */
                if (last != null && now - last.longValue() < THROTTLE_MS
                        && text.equals(lastText)) {
                    com.tencent.qqlitepro.util.Log.i(
                            "[事件提示] 被节流跳过 cat=" + cat + " text=" + text);
                    return;
                }
                LAST_AT.put(cat, Long.valueOf(now));
                LAST_TEXT.put(cat, text);
            }
            com.tencent.qqlitepro.util.Log.i(
                    "[事件提示] 准备弹出 cat=" + cat + " text=" + text);
            MAIN.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        Context ctx = com.tencent.qqlitepro.util.Ctx.get();
                        if (ctx == null) {
                            com.tencent.qqlitepro.util.Log.w(
                                    "[事件提示] Ctx.get() 为 null，无法弹 Toast");
                            return;
                        }
                        Toast.makeText(ctx, text, Toast.LENGTH_SHORT).show();
                        com.tencent.qqlitepro.util.Log.i(
                                "[事件提示] Toast.show 已调用 cat=" + cat);
                    } catch (Throwable t) {
                        com.tencent.qqlitepro.util.Log.w(
                                "[事件提示] Toast 失败: " + t);
                    }
                }
            });
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("[事件提示] notify 异常: " + t);
        }
    }

    /** 新通知（带数量） */
    public static void notice(int count) {
        if (count <= 0) return;
        notify(CAT_NOTICE, "有 " + count + " 条新通知");
    }

    /** 新公告 */
    public static void announce(String title) {
        String t = (title == null || title.isEmpty()) ? "有新公告" : "新公告：" + title;
        notify(CAT_ANNOUNCE, t);
    }

    /** 新临时会话消息 */
    public static void tempChat(String nick, String preview) {
        StringBuilder sb = new StringBuilder("新消息");
        if (nick != null && !nick.isEmpty()) {
            sb.append(" · ").append(nick);
        }
        if (preview != null && !preview.isEmpty()) {
            String p = preview.length() > 20 ? preview.substring(0, 20) + "…" : preview;
            sb.append("：").append(p);
        }
        notify(CAT_TEMP_CHAT, sb.toString());
    }
}
