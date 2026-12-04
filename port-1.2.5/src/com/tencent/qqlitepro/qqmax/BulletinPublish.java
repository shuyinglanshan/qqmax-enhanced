package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

/**
 * M2.6 port: publish group bulletins （公告编辑/发布）. M2.6's
 * BulletinEditorActivity ultimately calls the NT kernel directly:
 *   IKernelGroupService.publishGroupBulletin(
 *       long groupCode, String psKey, GroupBulletinPublishReq req,
 *       IOperateCallback cb)
 * with req.text / req.pinned(int) / req.picInfo(empty) /
 * req.oldFeedsId(""). The psKey argument is the qun.qq.com p_skey
 * from the web CK — the module already harvests and stores that
 * exact CK for web mute / group cards, so no new credential flow
 * is needed. This is a plain kernel API call (same family as
 * getMemberExtInfo, which works on this host), NOT a hand-rolled
 * SSO command.
 *
 * Entry: a 「发布群公告」 row on the host group-info page
 * (SettingFrame), mounted with the same two-path approach as
 * GroupInfoCardRow (native tree in Y_0, displayed tree in Y),
 * anchored right after the native 「群公告」 row. Publishing is
 * permission-checked by the server (group owner/admin); the
 * kernel callback's code/message is surfaced verbatim in a toast.
 */
public final class BulletinPublish {
    private BulletinPublish() {}

    private static final int ROW_LAYOUT = 0x7e0c01a6;
    private static final int ROW_TEXT_ID = 0x7e0902cc;
    private static final int ROW_ICON_ID = 0x7e090455;
    private static final int ICON_FALLBACK = 0x7e0805c3;
    private static final String ROW_TAG = "qqmax125_bulletin_row";
    private static final String ROW_TEXT = "发布群公告";
    private static final String ANCHOR_PRIMARY = "群公告";
    private static final String ANCHOR_FALLBACK = "修改群名";
    private static final String[] KNOWN_TITLES = {
            "总结历史", "搜索聊天记录", "群公告", "群成员",
            "修改群名", "群聊设置", "退出群", "改自己的群昵称", ROW_TEXT};

    private static boolean installed;

    public static synchronized void install(ClassLoader cl) {
        if (installed) return;
        installed = true;
        try {
            Class<?> frameCls = HostCl.c(
                    "com.tencent.watch.aio_impl.ui.frames.SettingFrame");
            Method y0 = findViewBuilder(frameCls, "Y_0");
            Method y = findViewBuilder(frameCls, "Y");
            if (y0 == null && y == null) {
                installed = false;
                Kernel.log("[发布公告] SettingFrame.Y/Y_0 均未找到，挂载放弃");
                return;
            }
            if (y0 != null) {
                XposedBridge.hookMethod(y0, new XC_MethodHook() {
                    @Override protected void afterHookedMethod(MethodHookParam param) {
                        try {
                            injectOriginal(param.thisObject);
                        } catch (Throwable t) {
                            Kernel.log("[发布公告] Y_0 注入异常: " + t);
                        }
                    }
                });
            }
            if (y != null) {
                XposedBridge.hookMethod(y, new XC_MethodHook() {
                    @Override protected void afterHookedMethod(MethodHookParam param) {
                        try {
                            Object r = param.getResult();
                            if (r instanceof View) {
                                ensureDisplayed(param.thisObject, (View) r);
                            }
                        } catch (Throwable t) {
                            Kernel.log("[发布公告] 显示树补插异常: " + t);
                        }
                    }
                });
            }
            Kernel.log("[发布公告] 群资料页行 hook 已装");
        } catch (Throwable t) {
            installed = false;
            Kernel.log("[发布公告] mount unavailable: " + t);
        }
    }

    private static Method findViewBuilder(Class<?> cls, String name) {
        for (Method m : cls.getDeclaredMethods()) {
            if (m.getName().equals(name) && m.getParameterTypes().length == 3
                    && View.class.isAssignableFrom(m.getReturnType())) {
                return m;
            }
        }
        return null;
    }

    // ---------- shared page facts (same evidence rules as GroupInfoCardRow) ----------

    private static boolean checkGroupPage(Object frame) {
        Object itemsObj = Refl.getField(frame, "j");
        if (!(itemsObj instanceof List)) return false;
        for (Object it : (List<?>) itemsObj) {
            if (it == null) continue;
            String n = it.getClass().getName();
            if (n.endsWith("setting.GroupMemberItem")
                    || n.endsWith("setting.GroupSettingItem")
                    || n.endsWith("setting.GroupNameSettingItem")
                    || n.endsWith("setting.ExitGroupItem")) {
                return true;
            }
        }
        return false;
    }

    private static long groupCodeOf(Object frame) {
        try {
            Method g = frame.getClass().getMethod("getArguments");
            Object args = g.invoke(frame);
            if (args instanceof Bundle) {
                Bundle b = (Bundle) args;
                long v = parsePositive(b.getString("key_bundle_chat_uin"));
                long fallback = parsePositive(b.getString("key_bundle_peer_id"));
                return v > 0 ? v : fallback;
            }
        } catch (Throwable t) {
            Kernel.log("[发布公告] read arguments failed: " + t);
        }
        return 0L;
    }

    private static long parsePositive(String s) {
        if (s == null) return 0L;
        try {
            long v = Long.parseLong(s.trim());
            return v > 0 ? v : 0L;
        } catch (Throwable t) {
            return 0L;
        }
    }

    // ---------- path 1: native tree ----------

    private static void injectOriginal(Object frame) {
        if (frame == null || !checkGroupPage(frame)) return;
        Object svObj = Refl.getField(frame, "i");
        if (!(svObj instanceof ScrollView)) return;
        ScrollView sv = (ScrollView) svObj;
        if (sv.getChildCount() == 0 || !(sv.getChildAt(0) instanceof ViewGroup)) return;
        ViewGroup container = (ViewGroup) sv.getChildAt(0);
        for (int i = 0; i < container.getChildCount(); i++) {
            if (ROW_TAG.equals(container.getChildAt(i).getTag())) return;
        }
        int childIndex = childIndexOfText(container, ANCHOR_PRIMARY);
        if (childIndex < 0) childIndex = childIndexOfText(container, ANCHOR_FALLBACK);
        if (childIndex < 0) {
            Kernel.log("[发布公告] Y_0: 锚点行未命中（群公告/修改群名均无）");
            return;
        }
        View row = buildRow(container, frame, groupCodeOf(frame));
        if (row == null) return;
        container.addView(row, childIndex + 1);
        Kernel.log("[发布公告] Y_0: 新行已插入原生容器");
    }

    // ---------- path 2: displayed tree ----------

    private static void ensureDisplayed(Object frame, View displayed) {
        if (frame == null || displayed == null) return;
        if (!checkGroupPage(frame)) return;
        LinkedHashSet<String> titles = new LinkedHashSet<String>();
        collectTitles(displayed, titles, 0, new int[]{0});
        if (titles.contains(ROW_TEXT)) return;
        Slot slot = findRowSlot(displayed, 0);
        if (slot == null) {
            Kernel.log("[发布公告] Y-ensure: 显示树未找到锚点行，已扫文字=" + titles);
            return;
        }
        View row = buildRow(slot.parent, frame, groupCodeOf(frame));
        if (row == null) return;
        slot.parent.addView(row, slot.index + 1);
        Kernel.log("[发布公告] Y-ensure: 新行已补入显示树, 锚=" + slot.anchor);
    }

    private static final class Slot {
        ViewGroup parent;
        int index;
        String anchor;
        int depth;
    }

    private static Slot findRowSlot(View node, int depth) {
        if (!(node instanceof ViewGroup) || depth > 14) return null;
        ViewGroup vg = (ViewGroup) node;
        Slot best = null;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            LinkedHashSet<String> sub = new LinkedHashSet<String>();
            collectTitles(child, sub, 0, new int[]{0});
            String anchor = null;
            if (sub.contains(ANCHOR_PRIMARY)) anchor = ANCHOR_PRIMARY;
            else if (sub.contains(ANCHOR_FALLBACK)) anchor = ANCHOR_FALLBACK;
            if (anchor != null && countKnown(sub) == 1) {
                Slot s = new Slot();
                s.parent = vg;
                s.index = i;
                s.anchor = anchor;
                s.depth = depth;
                if (best == null || s.depth >= best.depth) best = s;
            }
            Slot deeper = findRowSlot(child, depth + 1);
            if (deeper != null && (best == null || deeper.depth >= best.depth)) {
                best = deeper;
            }
        }
        return best;
    }

    private static int countKnown(LinkedHashSet<String> titles) {
        int n = 0;
        for (String k : KNOWN_TITLES) if (titles.contains(k)) n++;
        return n;
    }

    private static void collectTitles(View node, LinkedHashSet<String> out,
                                      int depth, int[] budget) {
        if (node == null || depth > 16 || budget[0] > 400) return;
        budget[0]++;
        if (node instanceof TextView) {
            CharSequence t = ((TextView) node).getText();
            if (t != null) {
                String s = t.toString().trim();
                if (s.length() > 0) out.add(s);
            }
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectTitles(vg.getChildAt(i), out, depth + 1, budget);
            }
        }
    }

    private static int childIndexOfText(ViewGroup container, String want) {
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            View byId = child.findViewById(ROW_TEXT_ID);
            if (byId instanceof TextView) {
                CharSequence t = ((TextView) byId).getText();
                if (t != null && want.equals(t.toString())) return i;
            }
        }
        return -1;
    }

    // ---------- row + publish flow ----------

    private static View buildRow(ViewGroup parent, Object frame,
                                 final long groupCode) {
        Context ctx = parent.getContext();
        View row;
        try {
            row = LayoutInflater.from(ctx).inflate(ROW_LAYOUT, parent, false);
        } catch (Throwable t) {
            Kernel.log("[发布公告] 行布局 inflate 失败: " + t);
            return null;
        }
        TextView tv = (TextView) row.findViewById(ROW_TEXT_ID);
        ImageView iv = (ImageView) row.findViewById(ROW_ICON_ID);
        if (tv == null || iv == null) return null;
        tv.setText(ROW_TEXT);
        iv.setImageResource(ICON_FALLBACK);
        row.setTag(ROW_TAG);
        final WeakReference<Object> frameRef = new WeakReference<Object>(frame);
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                final Context c = v.getContext();
                long gc = groupCode;
                Object f = frameRef.get();
                if (gc <= 0 && f != null) gc = groupCodeOf(f);
                if (gc <= 0) {
                    Kernel.toast(c, "发布公告失败：拿不到群号");
                    return;
                }
                final long group = gc;
                DarkInput.show(c, ROW_TEXT, "输入公告内容（纯文本）", "",
                        true, false, new DarkInput.OnOk() {
                            @Override public void onOk(String text) {
                                String body = text == null ? "" : text.trim();
                                if (body.length() == 0) {
                                    Kernel.toast(c, "公告内容为空，已取消");
                                    return;
                                }
                                publish(c, group, body);
                            }
                        });
            }
        });
        return row;
    }

    private static void publish(final Context ctx, final long groupCode,
                                final String text) {
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    AutoCk.Cred cred = AutoCk.resolve();
                    String pskey = cred == null ? ""
                            : cookieValue(cred.cookieHeader, "p_skey");
                    if (pskey.length() == 0) {
                        Kernel.toast(ctx, "发布公告失败：CK 里没有 p_skey，"
                                + "请先到模块设置里扫码获取CK");
                        return;
                    }
                    Object svc = Kernel.sessionGroup();
                    if (svc == null) svc = Kernel.nativeGroup();
                    if (svc == null) {
                        Kernel.toast(ctx, "发布公告失败：群服务不可用");
                        return;
                    }
                    Method m = Kernel.findMethod(
                            svc.getClass(), "publishGroupBulletin", 4);
                    if (m == null) {
                        Kernel.toast(ctx, "发布公告失败：宿主没有公告发布接口");
                        return;
                    }
                    ClassLoader hcl = svc.getClass().getClassLoader();
                    Class<?> reqCls = Class.forName(
                            "com.tencent.qqnt.kernel.nativeinterface.GroupBulletinPublishReq",
                            false, hcl);
                    Class<?> picCls = Class.forName(
                            "com.tencent.qqnt.kernel.nativeinterface.GroupBulletinPicInfo",
                            false, hcl);
                    Class<?> cbCls = Class.forName(
                            "com.tencent.qqnt.kernel.nativeinterface.IOperateCallback",
                            false, hcl);
                    Object req = reqCls.getConstructor().newInstance();
                    Object pic = picCls.getConstructor().newInstance();
                    Refl.setField(pic, "id", "");
                    Refl.setField(pic, "width", Integer.valueOf(0));
                    Refl.setField(pic, "height", Integer.valueOf(0));
                    Refl.setField(req, "text", text);
                    Refl.setField(req, "pinned", Integer.valueOf(0));
                    Refl.setField(req, "picInfo", pic);
                    Refl.setField(req, "oldFeedsId", "");
                    Object cb = Kernel.opCallback(cbCls, new Kernel.OpResult() {
                        @Override public void onResult(int code, String msg) {
                            Kernel.log("[发布公告] 回调 code=" + code
                                    + " msg=" + msg);
                            if (code == 0) {
                                Kernel.toast(ctx, "公告发布成功");
                            } else {
                                Kernel.toast(ctx, "公告发布失败(" + code + ")"
                                        + (msg == null || msg.length() == 0
                                                ? "" : "：" + msg));
                            }
                        }
                    });
                    Kernel.call(m, svc, Long.valueOf(groupCode), pskey, req, cb);
                    Kernel.log("[发布公告] 已发出 publishGroupBulletin, gc="
                            + groupCode);
                } catch (Throwable t) {
                    Kernel.log("[发布公告] 发布异常: " + t);
                    Kernel.toast(ctx, "发布公告失败：" + t.getMessage());
                }
            }
        }, "qqmax125-bulletin-publish").start();
    }

    private static String cookieValue(String cookieHeader, String name) {
        if (cookieHeader == null) return "";
        String[] parts = cookieHeader.split(";");
        for (String p : parts) {
            String s = p.trim();
            int eq = s.indexOf('=');
            if (eq > 0 && s.substring(0, eq).trim().equals(name)) {
                return s.substring(eq + 1).trim();
            }
        }
        return "";
    }
}
