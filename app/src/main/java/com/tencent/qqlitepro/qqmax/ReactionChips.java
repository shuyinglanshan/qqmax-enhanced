package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Inline reaction chips under the message bubble (M2.6-sync
 * port of M2.6's MessageFeatures.bind / "reactions").
 *
 * M2.6 renders a message's emojiLikesList as a row of chips
 * (face + count) directly under the bubble, by wrapping the
 * cell's content widget in a vertical container and keeping a
 * flow bar in the second slot. The module reproduces that
 * mechanism on the same mount points the admin menu already
 * uses (GroupAvatarHook.bindAvatar / BaseWatchItemCell.i, fed
 * from EntryHooks): on every bind, the AIOCellGroupWidget's
 * getContentWidget() is wrapped once (tagged, so recycled cells
 * reuse the wrap) and the bar is re-populated from the record.
 * Display only — chips are not clickable and nothing here sends
 * a reaction (the long-press 「查看表情回应」 detail view stays
 * the interactive surface). Toggle: Cfg "reaction_chips",
 * default on, with a switch row on the module home page.
 *
 * Face glyphs: unicode reactions (type 2) render their own
 * character; system faces (type 1) resolve a Drawable through
 * the host's own emotion utils (EmojiSpanUtils local-id mapping,
 * then QQSysFaceUtil / QQEmojiUtil — the same chain M2.6 uses),
 * all reflectively and best-effort: any failure falls back to a
 * text label instead of breaking the cell.
 */
public final class ReactionChips {
    private ReactionChips() {}

    public static final String KEY = "reaction_chips";
    private static final String WRAP_TAG = "qqmax125_chips_wrap";
    private static final int MAX_CHIPS = 6;

    public static boolean enabled() {
        try {
            return Cfg.getBool(KEY, true);
        } catch (Throwable t) {
            return true;
        }
    }

    private static final class Like {
        String emojiId;
        long emojiType;
        long count;
        boolean clickedByMe;
    }

    // ---------------------------------------------------------------
    // Bind-captured likes snapshot cache (trio2). The long-press
    // viewer (EmojiReact) reads its MsgRecord from the menu-build
    // call arguments — a different record instance than the one the
    // adapter binds into the cell, and on device that instance can
    // arrive WITHOUT its emojiLikesList while the cell record (the
    // very data the chips render) has it. So every bind also stores
    // the parsed likes here, keyed by peerUid|msgSeq (plus
    // peerUid|id:msgId when available), and the viewer falls back
    // to this cache: what the user sees under the bubble is what
    // the viewer can show. Capture runs for every bind, independent
    // of the chips switch and of chat type.
    // ---------------------------------------------------------------

    /** One parsed like entry, shared with the viewer. */
    public static final class LikeSnap {
        public String emojiId;
        public long emojiType;
        public long count;
        public boolean clickedByMe;
    }

    private static final int BIND_CACHE_MAX = 300;
    private static final java.util.LinkedHashMap<String, java.util.List<LikeSnap>>
            BIND_CACHE = new java.util.LinkedHashMap<String, java.util.List<LikeSnap>>(
                    64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(
                        java.util.Map.Entry<String, java.util.List<LikeSnap>> e) {
                    return size() > BIND_CACHE_MAX;
                }
            };

    /** Stores the likes parsed from a just-bound record (may be an
     *  empty list — "bound and had none" is a fact worth caching). */
    static void captureBind(Object record) {
        try {
            if (record == null) return;
            long seq = Refl.getLong(record, "msgSeq", 0);
            String peer = Refl.getString(record, "peerUid");
            if (seq <= 0 || peer == null || peer.length() == 0) return;
            List<Like> likes = snapshot(record);
            java.util.List<LikeSnap> snap = new java.util.ArrayList<LikeSnap>();
            for (Like l : likes) {
                LikeSnap s = new LikeSnap();
                s.emojiId = l.emojiId;
                s.emojiType = l.emojiType;
                s.count = l.count;
                s.clickedByMe = l.clickedByMe;
                snap.add(s);
            }
            long msgId = Refl.getLong(record, "msgId", 0);
            synchronized (BIND_CACHE) {
                BIND_CACHE.put(peer + "|" + seq, snap);
                if (msgId > 0) BIND_CACHE.put(peer + "|id:" + msgId, snap);
            }
        } catch (Throwable ignored) {}
    }

    /** Likes captured at bind time for one message, or null when
     *  this process never bound that message's cell. */
    public static java.util.List<LikeSnap> bindLikes(String peerUid,
                                                     long msgSeq, long msgId) {
        if (peerUid == null) return null;
        synchronized (BIND_CACHE) {
            java.util.List<LikeSnap> v = BIND_CACHE.get(peerUid + "|" + msgSeq);
            if (v == null && msgId > 0) {
                v = BIND_CACHE.get(peerUid + "|id:" + msgId);
            }
            return v;
        }
    }

    /** Called from EntryHooks' two cell-bind hooks. */
    public static void onBind(Object widget, Object record) {
        try {
            captureBind(record);
            if (!enabled()) {
                if (sChipDbg++ < 3) {
                    Kernel.log("[回应显示] 功能已关闭（reaction_chips=false）");
                }
                return;
            }
            if (!(widget instanceof View) || record == null) {
                return;
            }
            int ct = Refl.getInt(record, "chatType", 0);
            if (ct != 2) {
                return;
            }
            List<Like> likes = snapshot(record);
            /*
             * ===== 挂载目标修正（逆向确认后）=====
             *
             * content = getContentWidget() = AIOItemTextView（一个 TextView），
             * 不能作为容器。
             *
             * 正确目标是它的父容器 —— 但**不是** AIOCellGroupWidget 自己，
             * 而是更外层真正参与 RecyclerView 布局的那个 item 容器。
             *
             * 从 widget 向上找最近的、能容纳 overlay 的 ViewGroup：
             * 优先取 widget 本身（AIOCellGroupWidget 是 FrameLayout，
             * getOverlay 可用，且 onLayout 手写不影响 overlay 绘制）。
             */
            View host = (View) widget;
            View content = contentWidget(host);
            Context ctx = host.getContext();
            if (ctx == null) {
                return;
            }
            if (sChipDbg++ < 8) {
                Kernel.log("[回应显示] onBind host="
                        + host.getClass().getSimpleName()
                        + " content=" + (content == null ? "null"
                                : content.getClass().getSimpleName())
                        + " likes=" + likes.size());
            }
            FlowBar bar = ensureBarOn(ctx, host, content);
            if (bar == null) {
                return;
            }
            String sender = Refl.getString(record, "senderUid");
            populate(ctx, host, bar, likes, isSelf(sender));
        } catch (Throwable t) {
            Kernel.log("[回应显示] onBind failed: " + t);
        }
    }

    /** 诊断计数（只打前若干条，避免刷屏） */
    private static volatile int sChipDbg = 0;

    /**
     * 在 host（AIOCellGroupWidget）上挂 overlay 形式的表情回应条。
     *
     * ===== 上一版造成白色方块遮挡的根因（本版修正）=====
     *
     * 1) 无论有没有表情，都执行了 host.setPadding(bottom = barH + 4dp)。
     *    likes=0 时 populate() 只是把 bar 设为 GONE，
     *    但已经写进去的 padding **不会还原** ——
     *    host 底部被永久撑高一块，视觉上就是气泡右侧那块白色方块。
     *
     * 2) barH 为 0 时仍然执行 bar.layout(0, top, w, top + 0)，
     *    产生一个宽度铺满、高度 0 的异形覆盖层，
     *    在某些机型上会画出多余的背景/阴影。
     *
     * 3) 改 host 的 padding 会影响宿主的测量，
     *    而宿主 onLayout 是自己写的，padding 变化会让它的
     *    c/e/i 三个字段的摆放位置算错。
     *
     * ===== 现在的做法 =====
     *
     * 完全不改 host 的 padding。
     * chips 用 overlay 挂在 host 底部，靠 Visibility + 精确 layout 控制。
     * 高度不够时，用**宿主的下一格**自然下移不了 ——
     * 所以改用更保守但安全的方式：
     *   · bar 只在有数据时可见、有数据时才 layout
     *   · bar 的高度限制在一个合理范围（最多 2 行 chip）
     *   · 不挤占宿主布局：chips 覆盖在气泡下方 4dp 的留白里，
     *     与下一条消息之间的分隔由 RecyclerView 自身的 item 间距保证
     *
     * 这样彻底不会出现白块，代价是 chips 与下一格可能略近，
     * 但绝不破坏宿主渲染（优先保证不出视觉事故）。
     */
    private static FlowBar ensureBarOn(Context ctx, View host, View content) {
        try {
            if (!(host instanceof ViewGroup)) {
                return null;
            }
            ViewGroup vg = (ViewGroup) host;
            /*
             * ===== 必须用 WeakHashMap 而不是 findViewWithTag =====
             *
             * ViewGroupOverlay 里的 View **不是** host 的子 View，
             * 不在 children 列表里，所以 findViewWithTag 永远找不到它。
             * 上一版就是因此每次 bind 都新建一个 FlowBar、
             * 再 add 一个 OnLayoutChangeListener ——
             * 滑动时 cell 反复 bind，overlay 里堆满了看不见的 bar，
             * 监听器也越积越多（每个都遍历自己的 bar 去 measure）。
             *
             * 改成按 host 实例做弱引用缓存：
             *   · 同一个 host 只创建一次 bar 与一个监听器
             *   · host 被 RV 回收时条目自动消失，不会泄漏
             */
            FlowBar cached = sBarMap.get(vg);
            if (cached != null) {
                return cached;
            }
            final FlowBar bar = new FlowBar(ctx, dp(ctx, 4), dp(ctx, 3));
            bar.setClickable(false);
            bar.setTag(WRAP_TAG + "_bar");
            /*
             * 初始必须不可见：等到 populate() 确认有数据才显示。
             * 这一行是防白块的关键 —— 上一版新建出来就是 VISIBLE。
             */
            bar.setVisibility(View.GONE);

            ViewGroupOverlayCompat.addOverlay(vg, bar);
            sBarMap.put(vg, bar);

            final ViewGroup fhost = vg;
            vg.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override public void onLayoutChange(View v, int l, int t, int r, int b,
                                                     int ol, int ot, int or, int ob) {
                    placeBar(fhost, bar);
                }
            });
            return bar;
        } catch (Throwable t) {
            Kernel.log("[回应显示] ensureBarOn failed: " + t);
            return null;
        }
    }

    /**
     * 每个 host 一个 bar 的缓存。
     *
     * 用 WeakHashMap 而不是给 host 打 tag：host 是宿主自己的控件，
     * setTag(int, Object) 需要一个 application 段的资源 id，
     * 随便造一个可能与宿主冲突；WeakHashMap 既不会冲突也不会泄漏。
     * 访问全部发生在主线程（bind / layout 回调），无需额外同步。
     */
    private static final java.util.WeakHashMap<View, FlowBar> sBarMap =
            new java.util.WeakHashMap<View, FlowBar>();

    /**
     * 把 bar 摆到 host 底部内侧。
     *
     * ===== 为什么要单独一个方法 =====
     *
     * overlay 里的 View 不参与宿主的 measure / layout，
     * 位置全靠我们手动 layout()。
     *
     * 触发时机有两个：
     *   1) host 尺寸变化 → OnLayoutChangeListener
     *   2) bar 从 GONE 变 VISIBLE（populate 里）
     *
     * 只有 (1) 是不够的：表情回应是**后到的数据**
     * （消息先渲染、回包后到），此时 host 尺寸没变，
     * onLayoutChange 不会再触发 → chips 永远不显示。
     * 所以 populate 末尾也要主动调一次这里。
     */
    static void placeBar(View host, FlowBar bar) {
        try {
            if (host == null || bar == null) {
                return;
            }
            /* 没数据 / 不可见 → 不参与任何布局计算 */
            if (bar.getVisibility() != View.VISIBLE) {
                return;
            }
            int w = host.getWidth();
            int h = host.getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            int wSpec = View.MeasureSpec.makeMeasureSpec(
                    w, View.MeasureSpec.EXACTLY);
            int hSpec = View.MeasureSpec.makeMeasureSpec(
                    0, View.MeasureSpec.UNSPECIFIED);
            bar.measure(wSpec, hSpec);
            int barH = bar.getMeasuredHeight();
            if (barH <= 0) {
                /*
                 * 量不出高度（比如 chip 还没 attach）→ 直接不画，
                 * 避免画出 0 高度异形层。
                 */
                return;
            }
            /*
             * 对齐（自己消息靠右、对方靠左）由 FlowBar.onLayout 处理，
             * 这里只负责给定宽度与垂直位置。
             */
            /*
             * 摆到 host 底部内侧：底边与 host 底边对齐，
             * 不超出 host 范围（超出会被裁剪或画到别的 item 上）。
             */
            int size = Math.min(barH, h);
            int top = h - size;
            if (top < 0) {
                top = 0;
            }
            bar.layout(0, top, w, top + size);
        } catch (Throwable ignored) {
        }
    }

    private static String selfUidCache;

    /** Mirrors M2.6's alignToBubble self check (SelfContact). */
    private static boolean isSelf(String senderUid) {
        if (senderUid == null || senderUid.length() == 0) return false;
        String self = selfUidCache;
        if (self == null) {
            self = "";
            try {
                Class<?> kt = Class.forName(
                        "momoi.mod.qqpro.hook.action.SelfContactKt",
                        false, HostCl.get());
                Object contact = kt.getMethod("getSelfContact").invoke(null);
                if (contact != null) {
                    String v = Refl.getString(contact, "peerUid");
                    if (v != null) self = v;
                }
            } catch (Throwable ignored) {}
            if (self.length() > 0) selfUidCache = self;
        }
        return self.length() > 0 && self.equals(senderUid);
    }

    private static List<Like> snapshot(Object record) {
        List<Like> out = new ArrayList<Like>();
        Object list = Refl.getField(record, "emojiLikesList");
        if (list instanceof List) {
            for (Object item : (List<?>) list) {
                if (item == null) continue;
                Like e = new Like();
                e.emojiId = Refl.getString(item, "emojiId");
                if (e.emojiId == null) continue;
                e.emojiType = Refl.getLong(item, "emojiType", 0L);
                e.count = Refl.getLong(item, "likesCnt", 0L);
                e.clickedByMe = Boolean.TRUE.equals(
                        Refl.getField(item, "isClicked"));
                out.add(e);
            }
        }
        return out;
    }

    private static View contentWidget(View widget) {
        try {
            Method m = null;
            Class<?> c = widget.getClass();
            while (c != null && m == null) {
                try {
                    m = c.getDeclaredMethod("getContentWidget");
                } catch (NoSuchMethodException e) {
                    c = c.getSuperclass();
                }
            }
            if (m == null) return null;
            m.setAccessible(true);
            Object v = m.invoke(widget);
            return v instanceof View ? (View) v : null;
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * momoi's warpOnce, module edition: if the content's parent
     * is already our tagged vertical wrap, reuse its bar slot;
     * otherwise replace the content in its parent with the wrap
     * (same LayoutParams, same index) holding [content, bar].
     */

    /**
     * Overlay 兼容封装。
     *
     * ViewGroupOverlay 在 API 18+ 可用，但 add() 要求 View 没有父容器。
     * 我们的 FlowBar 是新建的、无父，所以直接 add 即可。
     *
     * 为什么用 overlay 而不是 addView：
     *   overlay 中的 View **不参与测量与布局**，
     *   位置由我们手动 layout() 决定。
     *   这对宿主自绘 onLayout 的 AIOCellGroupWidget 是唯一可行的插入方式
     *   —— 它按固定字段布局，任何 addView 都会被忽略。
     */
    private static final class ViewGroupOverlayCompat {
        static void addOverlay(ViewGroup host, View v) {
            try {
                if (android.os.Build.VERSION.SDK_INT >= 18) {
                    android.view.ViewGroupOverlay ov = host.getOverlay();
                    if (ov != null) {
                        /* 若已加过先移除，避免重复 */
                        try {
                            ov.remove(v);
                        } catch (Throwable ignored) {
                        }
                        ov.add(v);
                        return;
                    }
                }
            } catch (Throwable ignored) {
            }
            /*
             * 极旧版本兜底：直接 addView。
             * 会参与布局，但至少能显示出来。
             */
            try {
                host.addView(v, new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT));
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * M2.6 MessageFeatures.render + alignToBubble: only
     * likesCnt > 0 entries, bar hidden when none, aligned to
     * the bubble side (own messages END, others START).
     */
    private static void populate(Context ctx, View host, FlowBar bar,
                                 List<Like> likes, boolean self) {
        bar.removeAllViews();
        ArrayList<Like> shown = new ArrayList<Like>();
        if (likes != null) {
            for (Like e : likes) {
                if (e.count > 0) shown.add(e);
            }
        }
        if (shown.isEmpty()) {
            /*
             * 没有表情可显示：
             *   · bar 隐藏
             *   · **不写任何 padding**（上一版在这里漏了还原，造成白块）
             *   · 明确把自身尺寸归零，避免残留上一次的布局
             */
            bar.setVisibility(View.GONE);
            try {
                bar.layout(0, 0, 0, 0);
            } catch (Throwable ignored) {
            }
            return;
        }
        bar.setVisibility(View.VISIBLE);
        /*
         * ===== 对齐到气泡那一侧（需求）=====
         *
         * 自己发的消息气泡在右，回应条也应靠右；
         * 对方的靠左。
         *
         * bar 是 overlay 里的 View，没有 LayoutParams，
         * 所以不能靠 gravity —— 只能靠 FlowBar 自己的
         * paddingLeft 把它推到右边（onLayout 以 paddingLeft 为起点）。
         * 宽度在 placeBar 里量出来后会重设一次。
         */
        bar.alignEnd = self;
        if (!self) {
            bar.setPadding(0, 0, 0, 0);
        }
        /*
         * ===== 数量与溢出处理（需求：正确显示数量、多时自动换行）=====
         *
         * FlowBar 本身会按宽度自动换行（onMeasure 里逐行累加），
         * 所以这里**不再限制 chip 个数**（原来 MAX_CHIPS=6 会截断）。
         *
         * 但极端情况（比如 20 种不同表情）全铺出来会非常长，
         * 因此超过 MAX_CHIPS 时只显示前 MAX_CHIPS-个 + 一个「+N」，
         * 既不丢信息，也不会把气泡撑得太高。
         */
        int total = shown.size();
        int showCount = total;
        int overflow = 0;
        if (total > MAX_CHIPS) {
            showCount = MAX_CHIPS - 1;
            overflow = total - showCount;
        }
        for (int i = 0; i < showCount; i++) {
            bar.addView(chip(ctx, shown.get(i)));
        }
        if (overflow > 0) {
            bar.addView(overflowChip(ctx, overflow));
        }
        /*
         * 内容变了，主动摆一次。
         *
         * overlay 的 View 不参与宿主 measure/layout，
         * 而表情回应是**后到的数据**（消息先渲染、回包后到），
         * 此时 host 尺寸没变 → OnLayoutChangeListener 不会再触发。
         * 不在这里主动调一次，chips 从 GONE 转 VISIBLE 后
         * 会一直停在 layout(0,0,0,0)，界面上什么都看不到。
         */
        placeBar(host, bar);
    }

    /** 「+N」折叠提示（还有 N 种表情没铺出来） */
    private static View overflowChip(Context ctx, int n) {
        LinearLayout chip = new LinearLayout(ctx);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setClickable(false);
        chip.setPadding(dp(ctx, 6), dp(ctx, 2), dp(ctx, 6), dp(ctx, 2));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(M3x.CARD_HIGH);
        bg.setCornerRadius(dp(ctx, 8));
        chip.setBackground(bg);
        TextView tv = new TextView(ctx);
        tv.setText("+" + n);
        tv.setTextColor(M3x.SUB);
        tv.setTextSize(11);
        tv.setIncludeFontPadding(false);
        tv.setMaxLines(1);
        chip.addView(tv);
        return chip;
    }

    /** M2.6 MessageFeatures.chip: rounded surfaceContainerHigh
     *  (radiusSm 8dp) pill, 16dp icon, count in typeFootnote2
     *  (11sp) coloured primary when I reacted, onSurfaceVariant
     *  otherwise. */
    private static View chip(Context ctx, Like e) {
        int primary = e.clickedByMe ? M3x.PRIMARY : M3x.SUB;
        LinearLayout chip = new LinearLayout(ctx);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setClickable(false);
        chip.setPadding(dp(ctx, 6), dp(ctx, 2), dp(ctx, 6), dp(ctx, 2));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(M3x.CARD_HIGH);
        bg.setCornerRadius(dp(ctx, 8));
        chip.setBackground(bg);
        chip.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        Drawable face = resolveDrawable(e.emojiId, e.emojiType);
        if (face != null) {
            ImageView iv = new ImageView(ctx);
            iv.setImageDrawable(face);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            int s = dp(ctx, 16);
            chip.addView(iv, new LinearLayout.LayoutParams(s, s));
            TextView cnt = new TextView(ctx);
            cnt.setText(String.valueOf(e.count));
            cnt.setTextColor(primary);
            cnt.setTextSize(11);
            cnt.setIncludeFontPadding(false);
            cnt.setMaxLines(1);
            cnt.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.setMarginStart(dp(ctx, 3));
            chip.addView(cnt, clp);
        } else {
            TextView tv = new TextView(ctx);
            String glyph;
            if (e.emojiType == 2 && e.emojiId != null
                    && e.emojiId.length() > 0
                    && !isAllDigits(e.emojiId)) {
                glyph = e.emojiId; // unicode reaction renders itself
            } else {
                glyph = "表情";
            }
            tv.setText(glyph + " " + e.count);
            tv.setTextColor(primary);
            tv.setTextSize(11);
            tv.setIncludeFontPadding(false);
            chip.addView(tv);
        }
        return chip;
    }

    private static boolean isAllDigits(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) return false;
        }
        return s.length() > 0;
    }

    // ---------------- host emotion drawable chain (best effort) --------

    private static Drawable resolveDrawable(String emojiId, long emojiType) {
        try {
            if (emojiId == null || emojiType < 1 || emojiType > 2) {
                return null;
            }
            int numericId;
            try {
                numericId = Integer.parseInt(emojiId.trim());
            } catch (Throwable t) {
                return null; // unicode id: the text path renders it
            }
            int useId = numericId;
            // EmojiSpanUtils companion: server id -> local id.
            try {
                Class<?> esu = HostCl.c(
                        "com.tencent.qqnt.emotion.utils.EmojiSpanUtils");
                Object comp = staticField(esu, "a");
                if (comp != null) {
                    Method mm = findMethod(comp.getClass(), "a", 2);
                    if (mm != null) {
                        Object r = mm.invoke(comp, emojiId,
                                Integer.valueOf((int) emojiType));
                        if (r instanceof Number
                                && ((Number) r).intValue() >= 0) {
                            useId = ((Number) r).intValue();
                        }
                    }
                }
            } catch (Throwable ignored) {}
            if (emojiType == 1) {
                Class<?> fu = HostCl.c(
                        "com.tencent.qqnt.emotion.utils.QQSysFaceUtil");
                Object comp = staticField(fu, "a");
                if (comp != null) {
                    Method mm = findMethod(comp.getClass(), "d", 1);
                    if (mm != null) {
                        Object r = mm.invoke(comp, Integer.valueOf(useId));
                        if (r instanceof Drawable) return (Drawable) r;
                    }
                }
            } else {
                Class<?> eu = HostCl.c(
                        "com.tencent.qqnt.emotion.utils.QQEmojiUtil");
                Object comp = staticField(eu, "a");
                if (comp != null) {
                    Method mm = findMethod(comp.getClass(), "a", 1);
                    if (mm != null) {
                        Object r = mm.invoke(comp, Integer.valueOf(useId));
                        if (r instanceof Drawable) return (Drawable) r;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static Object staticField(Class<?> cls, String name) {
        try {
            Field f = cls.getDeclaredField(name);
            f.setAccessible(true);
            return f.get(null);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Method findMethod(Class<?> cls, String name, int params) {
        Class<?> c = cls;
        while (c != null) {
            for (Method m : c.getDeclaredMethods()) {
                if (m.getName().equals(name)
                        && m.getParameterTypes().length == params) {
                    m.setAccessible(true);
                    return m;
                }
            }
            c = c.getSuperclass();
        }
        return null;
    }

    private static int dp(Context ctx, float f) {
        return (int) (f * ctx.getResources().getDisplayMetrics().density + 0.5f);
    }

    /**
     * 1:1 port of M2.6's momoi.mod.qqpro.hook.enhance
     * .ReactionFlowLayout (MessageFeatures.kt): a wrapping flow
     * ViewGroup with fixed horizontal / vertical gaps, measuring
     * children row by row against the available width.
     */
    public static final class FlowBar extends ViewGroup {
        private final int hGap;
        private final int vGap;
        /**
         * true = 自己发的消息，chips 靠右对齐（与气泡同侧）。
         *
         * 为什么不用 Gravity / LayoutParams：
         * bar 挂在 ViewGroupOverlay 里，不在宿主的 children 列表，
         * 宿主的 LayoutParams、gravity 对它都不生效，
         * 位置完全由 onLayout 自己算 —— 所以对齐也只能在这里做。
         */
        boolean alignEnd = false;

        public FlowBar(Context context, int hGap, int vGap) {
            super(context);
            this.hGap = hGap;
            this.vGap = vGap;
            /*
             * ===== 必须显式透明（防白块）=====
             *
             * overlay 里的 View 如果没有明确背景，
             * 某些 ROM 会按默认窗口背景（白/浅灰）绘制，
             * 表现为气泡旁边出现一块实心方块。
             * 这里明确设为透明，杜绝这种情况。
             */
            setBackgroundColor(Color.TRANSPARENT);
        }

        @Override protected void onMeasure(int widthMeasureSpec,
                                           int heightMeasureSpec) {
            int size = MeasureSpec.getMode(widthMeasureSpec)
                    == MeasureSpec.UNSPECIFIED
                    ? getResources().getDisplayMetrics().widthPixels
                    : MeasureSpec.getSize(widthMeasureSpec);
            int avail = Math.max(size - getPaddingLeft() - getPaddingRight(), 1);
            int rowW = 0, totalW = 0, rowsH = 0, rowH = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == View.GONE) continue;
                measureChild(child, widthMeasureSpec, heightMeasureSpec);
                int cw = child.getMeasuredWidth();
                if (rowW > 0 && hGap + rowW + cw > avail) {
                    totalW = Math.max(totalW, rowW);
                    rowsH += rowH + vGap;
                    rowW = 0;
                    rowH = 0;
                }
                rowW += (rowW > 0 ? hGap : 0) + cw;
                rowH = Math.max(rowH, child.getMeasuredHeight());
            }
            /*
             * ===== 宽度必须按内容测量，不能 resolveSize 到 EXACTLY =====
             *
             * placeBar 传进来的是 EXACTLY(hostWidth)，
             * 若在这里用 resolveSize，measuredWidth 恒等于 host 宽度，
             * 右对齐就永远算不出内容真实宽度（多余的都是空白）。
             *
             * 所以：
             *   · 自己消息 → 仍然要 EXACTLY 整行宽（占满一行才能右对齐）
             *   · 对方消息 → 用内容宽度，AT_MOST 兜住上限
             */
            int contentW = getPaddingLeft() + getPaddingRight()
                    + Math.max(totalW, rowW);
            int mw;
            if (alignEnd) {
                mw = size;
            } else {
                mw = Math.min(contentW, size);
            }
            setMeasuredDimension(
                    mw,
                    resolveSize(getPaddingTop() + getPaddingBottom()
                            + rowsH + rowH, heightMeasureSpec));
        }

        @Override protected void onLayout(boolean changed, int l, int t,
                                          int r, int b) {
            int width = r - l;
            int leftBound = getPaddingLeft();
            int right = width - getPaddingRight();
            /*
             * 右对齐：先按「整行可用宽度」预演一遍换行，
             * 算出每一行各自的起始 x（= right - 该行总宽）。
             *
             * 不做预演而只整体平移是不行的 ——
             * chips 换行后每行宽度不同，必须逐行右对齐才好看。
             */
            int x = leftBound;
            int y = getPaddingTop();
            int rowH = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == View.GONE) continue;
                int cw = child.getMeasuredWidth();
                if (x > leftBound && hGap + x + cw > right) {
                    x = leftBound;
                    y += rowH + vGap;
                    rowH = 0;
                }
                if (x > leftBound) x += hGap;
                child.layout(x, y, x + cw, y + child.getMeasuredHeight());
                rowH = Math.max(rowH, child.getMeasuredHeight());
                x += cw;
            }
            if (alignEnd) {
                /*
                 * 逐行右移：把每一行的 children 整体平移到右边界。
                 * 行边界由 y 坐标区分（同一行的 child top 相同）。
                 */
                int i = 0;
                int n = getChildCount();
                while (i < n) {
                    View first = getChildAt(i);
                    if (first.getVisibility() == View.GONE) { i++; continue; }
                    int rowTop = first.getTop();
                    int rowRight = first.getRight();
                    int j = i;
                    for (; j < n; j++) {
                        View c = getChildAt(j);
                        if (c.getVisibility() == View.GONE) continue;
                        if (c.getTop() != rowTop) break;
                        rowRight = Math.max(rowRight, c.getRight());
                    }
                    int shift = right - rowRight;
                    if (shift > 0) {
                        for (int k = i; k < j; k++) {
                            View c = getChildAt(k);
                            if (c.getVisibility() == View.GONE) continue;
                            c.layout(c.getLeft() + shift, c.getTop(),
                                    c.getRight() + shift, c.getBottom());
                        }
                    }
                    i = j;
                }
            }
        }
    }
}
