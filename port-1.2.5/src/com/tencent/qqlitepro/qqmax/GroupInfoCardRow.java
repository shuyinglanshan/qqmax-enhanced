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
 * Adds a 「改自己的群昵称」 row to the host's group info page
 * (SettingFrame: 总结历史 / 搜索聊天记录 / 群公告 / 群成员 / 修改群名 /
 * 群聊设置 / 退出群).
 *
 * Why two mount points (the f0dba967 build had only the first, and
 * the row never showed on lan's device):
 *
 *  - The page's framework entry is SettingFrame.Y(...), which calls
 *    Y_0(...) to build the native tree (items in field j, rendered
 *    into the LinearLayout inside the ScrollView in field i) and —
 *    when momoi's useM3Settings pref is on — then REPLACES that
 *    tree with M3SettingsRedesignKt.rebuildSettingFrame(...): a
 *    brand-new M3 card harvested from the native rows. momoi's own
 *    extra rows （总结历史/搜索/群公告） are not in the native tree
 *    either; they are appended later, from onViewCreated_0_1, and
 *    mirrored into the card by an OnHierarchyChangeListener.
 *  - The previous build inserted only into the native container in
 *    a Y_0 after-hook and trusted the harvest to carry the row
 *    over. Every downstream step is statically pass-through, so the
 *    insertion must have died at one of inject()'s SILENT early
 *    returns (items-not-a-list / group-page check / container
 *    shape) — indistinguishable afterwards precisely because those
 *    branches logged nothing.
 *
 * This build therefore:
 *  1. keeps the Y_0 insertion, but logs EVERY branch with the
 *     evidence needed to convict it (item class names, container
 *     child count and every row text scanned, both group-code
 *     candidates, anchor index);
 *  2. adds a Y(...) after-hook that inspects the ACTUALLY
 *     DISPLAYED view tree (the method's return value): if our row
 *     text is absent but the anchor row （修改群名， fallback 群成员）
 *     is present, it inserts the row directly into the displayed
 *     tree right after the anchor — covering the M3-rebuilt tree,
 *     the native tree, and any harvest/insertion failure upstream.
 *  Both paths are idempotent (tag + displayed-text check).
 */
public final class GroupInfoCardRow {
    private GroupInfoCardRow() {}

    private static final int ROW_LAYOUT = 0x7e0c01a6;
    private static final int ROW_TEXT_ID = 0x7e0902cc;
    private static final int ROW_ICON_ID = 0x7e090455;
    private static final int ICON_PENCIL = 0x7e0805c3; // GroupNameSettingItem's icon
    private static final String ROW_TAG = "qqmax125_mycard_row";
    private static final String ROW_TEXT = "改自己的群昵称";
    private static final String ANCHOR_PRIMARY = "修改群名";
    private static final String ANCHOR_FALLBACK = "群成员";
    private static final String[] KNOWN_TITLES = {
            "总结历史", "搜索聊天记录", "群公告", "群成员",
            "修改群名", "群聊设置", "退出群", ROW_TEXT};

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
                Kernel.log("[群资料页] SettingFrame.Y/Y_0 均未找到，挂载放弃"
                        + "（declared methods 已扫）");
                installed = false;
                return;
            }
            if (y0 != null) {
                XposedBridge.hookMethod(y0, new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        try {
                            injectOriginal(param.thisObject);
                        } catch (Throwable t) {
                            Kernel.log("[群资料页] Y_0 注入异常: " + t);
                        }
                    }
                });
                Kernel.log("[群资料页] hooked SettingFrame.Y_0 (native-tree row)");
            } else {
                Kernel.log("[群资料页] SettingFrame.Y_0 未找到，仅靠显示树补插");
            }
            if (y != null) {
                XposedBridge.hookMethod(y, new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        try {
                            Object r = param.getResult();
                            if (r instanceof View) {
                                ensureDisplayed(param.thisObject, (View) r);
                            } else {
                                Kernel.log("[群资料页] Y 返回值非 View: "
                                        + (r == null ? "null" : r.getClass().getName()));
                            }
                        } catch (Throwable t) {
                            Kernel.log("[群资料页] 显示树补插异常: " + t);
                        }
                    }
                });
                Kernel.log("[群资料页] hooked SettingFrame.Y (displayed-tree ensure)");
            } else {
                Kernel.log("[群资料页] SettingFrame.Y 未找到，显示树补插不可用");
            }
        } catch (Throwable t) {
            installed = false;
            Kernel.log("[群资料页] mount unavailable: " + t);
        }
    }

    private static Method findViewBuilder(Class<?> cls, String name) {
        Method found = null;
        for (Method m : cls.getDeclaredMethods()) {
            if (m.getName().equals(name) && m.getParameterTypes().length == 3
                    && View.class.isAssignableFrom(m.getReturnType())) {
                found = m;
                break;
            }
        }
        Kernel.log("[群资料页] 查找 " + name + "(3参/View): "
                + (found == null ? "未找到" : "命中 " + found));
        return found;
    }

    // ---------- shared page facts ----------

    /** True when field j marks this frame as a group page; logs the evidence either way. */
    private static boolean checkGroupPage(Object frame, String stage) {
        Object itemsObj = Refl.getField(frame, "j");
        if (itemsObj == null) {
            Kernel.log("[群资料页] " + stage + ": 字段 j 为 null，未判定页面类型");
            return false;
        }
        if (!(itemsObj instanceof List)) {
            Kernel.log("[群资料页] " + stage + ": 字段 j 不是 List，而是 "
                    + itemsObj.getClass().getName());
            return false;
        }
        List<?> items = (List<?>) itemsObj;
        StringBuilder names = new StringBuilder();
        boolean group = false;
        for (Object it : items) {
            if (it == null) continue;
            String n = it.getClass().getName();
            if (names.length() > 0) names.append(", ");
            names.append(n.substring(n.lastIndexOf('.') + 1));
            if (n.endsWith("setting.GroupMemberItem")
                    || n.endsWith("setting.GroupSettingItem")
                    || n.endsWith("setting.GroupNameSettingItem")
                    || n.endsWith("setting.ExitGroupItem")) {
                group = true;
            }
        }
        Kernel.log("[群资料页] " + stage + ": 条目列表(" + items.size() + ")=["
                + names + "], 群页=" + group);
        return group;
    }

    private static long groupCodeOf(Object frame) {
        try {
            Method g = frame.getClass().getMethod("getArguments");
            Object args = g.invoke(frame);
            if (args instanceof Bundle) {
                Bundle b = (Bundle) args;
                String rawUin = b.getString("key_bundle_chat_uin");
                String rawPeer = b.getString("key_bundle_peer_id");
                long v = parsePositive(rawUin);
                long fallback = parsePositive(rawPeer);
                Kernel.log("[群资料页] 群号候选: chat_uin=" + rawUin
                        + ", peer_id=" + rawPeer + " → 取 "
                        + (v > 0 ? v : fallback));
                return v > 0 ? v : fallback;
            }
            Kernel.log("[群资料页] getArguments 非 Bundle: "
                    + (args == null ? "null" : args.getClass().getName()));
        } catch (Throwable t) {
            Kernel.log("[群资料页] read arguments failed: " + t);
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

    // ---------- path 1: native tree (Y_0) ----------

    private static void injectOriginal(Object frame) {
        if (frame == null) {
            Kernel.log("[群资料页] Y_0: thisObject 为 null");
            return;
        }
        if (!checkGroupPage(frame, "Y_0")) {
            Kernel.log("[群资料页] Y_0: 非群页或条目不可读，跳过原生注入");
            return;
        }
        Object svObj = Refl.getField(frame, "i");
        if (!(svObj instanceof ScrollView)) {
            Kernel.log("[群资料页] Y_0: 字段 i 不是 ScrollView: "
                    + (svObj == null ? "null" : svObj.getClass().getName()));
            return;
        }
        ScrollView sv = (ScrollView) svObj;
        if (sv.getChildCount() == 0 || !(sv.getChildAt(0) instanceof ViewGroup)) {
            Kernel.log("[群资料页] Y_0: ScrollView 子节点异常, childCount="
                    + sv.getChildCount());
            return;
        }
        final ViewGroup container = (ViewGroup) sv.getChildAt(0);
        for (int i = 0; i < container.getChildCount(); i++) {
            if (ROW_TAG.equals(container.getChildAt(i).getTag())) {
                Kernel.log("[群资料页] Y_0: 新行已在原生容器中 (index " + i + ")，跳过");
                return;
            }
        }
        List<String> texts = rowTexts(container);
        Kernel.log("[群资料页] Y_0: 原生容器 " + container.getClass().getName()
                + " 子数=" + container.getChildCount() + ", 行文字=" + texts);
        int anchor = indexOfText(texts, ANCHOR_PRIMARY);
        String anchorName = ANCHOR_PRIMARY;
        if (anchor < 0) {
            anchor = indexOfText(texts, ANCHOR_FALLBACK);
            anchorName = ANCHOR_FALLBACK;
        }
        if (anchor < 0) {
            Kernel.log("[群资料页] Y_0: 锚点行未命中（修改群名/群成员均无），"
                    + "已扫行文字=" + texts);
            return;
        }
        long gc = groupCodeOf(frame);
        View row = buildRow(container, frame, gc);
        if (row == null) {
            Kernel.log("[群资料页] Y_0: 行构建失败（布局形状不符），已扫行文字=" + texts);
            return;
        }
        // texts[] is parallel to the children that carry ROW_TEXT_ID;
        // translate back to a child index.
        int childIndex = childIndexOfText(container, anchorName);
        container.addView(row, childIndex + 1);
        Kernel.log("[群资料页] Y_0: 新行已插入原生容器, 锚=" + anchorName
                + ", childIndex=" + childIndex + ", gc=" + gc);
    }

    // ---------- path 2: displayed tree (Y) ----------

    private static void ensureDisplayed(Object frame, View displayed) {
        if (frame == null || displayed == null) return;
        if (!checkGroupPage(frame, "Y-ensure")) {
            Kernel.log("[群资料页] Y-ensure: 非群页或条目不可读，跳过显示树补插");
            return;
        }
        LinkedHashSet<String> titles = new LinkedHashSet<String>();
        collectTitles(displayed, titles, 0, new int[]{0});
        Kernel.log("[群资料页] Y-ensure: 显示树根=" + displayed.getClass().getName()
                + ", 扫到文字=" + titles);
        if (titles.contains(ROW_TEXT)) {
            Kernel.log("[群资料页] Y-ensure: 显示树已有「" + ROW_TEXT + "」，无需补插");
            return;
        }
        Slot slot = findRowSlot(displayed, 0);
        if (slot == null) {
            Kernel.log("[群资料页] Y-ensure: 显示树未找到锚点行（修改群名/群成员），"
                    + "已扫文字=" + titles);
            return;
        }
        long gc = groupCodeOf(frame);
        View row = buildRow(slot.parent, frame, gc);
        if (row == null) {
            Kernel.log("[群资料页] Y-ensure: 行构建失败（布局形状不符），父容器="
                    + slot.parent.getClass().getName());
            return;
        }
        slot.parent.addView(row, slot.index + 1);
        LinkedHashSet<String> after = new LinkedHashSet<String>();
        collectTitles(displayed, after, 0, new int[]{0});
        Kernel.log("[群资料页] Y-ensure: 新行已补入显示树, 父容器="
                + slot.parent.getClass().getName() + ", 锚=" + slot.anchor
                + ", index=" + slot.index + ", gc=" + gc + ", 补后文字=" + after);
    }

    private static final class Slot {
        ViewGroup parent;
        int index;
        String anchor;
        int depth;
    }

    /**
     * Finds the (parent, childIndex) of the anchor row in an arbitrary
     * rendered tree: the deepest ViewGroup one of whose direct
     * children is a leaf row whose subtree carries exactly one known
     * row title, the anchor. Works for both the native LinearLayout
     * (children = layout-0x7e0c01a6 rows) and the M3 card (children =
     * M3ListItem rows + dividers).
     */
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

    /** All distinct non-empty TextView texts in the subtree (bounded walk). */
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

    // ---------- native-tree row helpers ----------

    /** Texts of the container children that carry the row-text view, in order. */
    private static List<String> rowTexts(ViewGroup container) {
        List<String> out = new ArrayList<String>();
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            View byId = child.findViewById(ROW_TEXT_ID);
            if (byId instanceof TextView) {
                CharSequence t = ((TextView) byId).getText();
                out.add(t == null ? "" : t.toString());
            }
        }
        return out;
    }

    private static int indexOfText(List<String> texts, String want) {
        for (int i = 0; i < texts.size(); i++) {
            if (want.equals(texts.get(i))) return i;
        }
        return -1;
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

    // ---------- row construction (shared) ----------

    private static View buildRow(ViewGroup parent, Object frame, final long groupCode) {
        Context ctx = parent.getContext();
        View row = LayoutInflater.from(ctx).inflate(ROW_LAYOUT, parent, false);
        TextView tv = (TextView) row.findViewById(ROW_TEXT_ID);
        ImageView iv = (ImageView) row.findViewById(ROW_ICON_ID);
        if (tv == null || iv == null) return null;
        tv.setText(ROW_TEXT);
        iv.setImageResource(ICON_PENCIL);
        row.setTag(ROW_TAG);
        final WeakReference<Object> frameRef = new WeakReference<Object>(frame);
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Context c = v.getContext();
                long gc = groupCode;
                Object f = frameRef.get();
                if (gc <= 0 && f != null) gc = groupCodeOf(f);
                long self = MemberCard.selfUin();
                if (self <= 0) {
                    Kernel.toast(c, "改群昵称失败：拿不到自己的 QQ 号");
                    return;
                }
                if (gc <= 0) {
                    Kernel.log("[群资料页] 点击时仍拿不到群号，放弃改名片");
                    Kernel.toast(c, "改群昵称失败：拿不到群号");
                    return;
                }
                MemberCard.promptRename(c, gc, self, "", true);
            }
        });
        return row;
    }
}
