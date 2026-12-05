package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;

/**
 * Continuous send (M2.6-sync port of M2.6's 连续发送 /
 * ContinuousSendActivity + MessageSendQueue).
 *
 * M2.6's version is a full settings-style page: pick a text
 * message, choose a repeat count, and a queued sender re-sends
 * it with per-send result accounting and account-switch guards.
 * The module keeps the same mechanism in watch-sized form: a
 * long-press row 「连续发送」 on any message that carries text,
 * a numeric DarkInput for the count (1..50), then a background
 * loop over the module's own QqKernel chain
 * (createContact + createTextElement + sendMsg, the same chain
 * PicPreview sends pictures through), 400 ms apart, counting
 * successes and reporting the tally by toast. Text only, same
 * conversation only — exactly M2.6's own restrictions.
 */
public final class RepeatSend {
    private RepeatSend() {}

    private static final int MAX_COUNT = 50;
    private static final long GAP_MS = 400L;

    public static void install(ClassLoader cl) {
        MenuRow.install(cl, "连续发送", "连续发送", "🔁",
                new MenuRow.OnPick() {
                    @Override public void onPick(Context ctx, Object record) {
                        start(ctx, record);
                    }
                });
    }

    private static void start(final Context ctx, final Object record) {
        final String text = MsgText.extractText(record);
        if (text.length() == 0) {
            Kernel.toast(ctx, "连续发送仅支持文本消息");
            return;
        }
        final int chatType = Refl.getInt(record, "chatType", 0);
        final String peerUid = Refl.getString(record, "peerUid");
        if (peerUid == null || peerUid.length() == 0) {
            Kernel.toast(ctx, "连续发送失败：会话信息不完整");
            return;
        }
        DarkInput.show(ctx, "连续发送", "重复发送次数（1-" + MAX_COUNT + "）",
                "3", false, true, new DarkInput.OnOk() {
                    @Override public void onOk(String input) {
                        int count;
                        try {
                            count = Integer.parseInt(input.trim());
                        } catch (Throwable t) {
                            Kernel.toast(ctx, "次数无效");
                            return;
                        }
                        if (count < 1) count = 1;
                        if (count > MAX_COUNT) count = MAX_COUNT;
                        runLoop(ctx, chatType, peerUid, text, count);
                    }
                });
    }

    private static void runLoop(final Context ctx, final int chatType,
                                final String peerUid, final String text,
                                final int count) {
        Kernel.toast(ctx, "开始连续发送 ×" + count);
        new Thread(new Runnable() {
            @Override public void run() {
                int ok = 0;
                Object contact = Qk.createContact(chatType, peerUid);
                if (contact == null) {
                    postToast(ctx, "连续发送失败：无法创建会话");
                    return;
                }
                for (int i = 0; i < count; i++) {
                    try {
                        Object el = Qk.createTextElement(text);
                        if (el == null) {
                            Kernel.log("[连续发送] createTextElement 返回空");
                            break;
                        }
                        ArrayList<Object> elements = new ArrayList<Object>();
                        elements.add(el);
                        Qk.SendOutcome r = Qk.sendMsg(contact, elements, 15000L);
                        if (r.invoked && r.code == 0) {
                            ok++;
                        } else {
                            Kernel.log("[连续发送] 第 " + (i + 1)
                                    + " 次失败 code=" + r.code
                                    + " msg=" + r.msg);
                        }
                    } catch (Throwable t) {
                        Kernel.log("[连续发送] 第 " + (i + 1)
                                + " 次异常: " + t);
                    }
                    if (i + 1 < count) {
                        try { Thread.sleep(GAP_MS); }
                        catch (InterruptedException e) { break; }
                    }
                }
                final int okFinal = ok;
                postToast(ctx, "连续发送完成：成功 " + okFinal + "/" + count);
            }
        }, "qqmax-repeat-send").start();
    }

    private static void postToast(final Context ctx, final String msg) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override public void run() { Kernel.toast(ctx, msg); }
        });
    }
}
