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
            if (!enabled()) return;
            if (!(widget instanceof View) || record == null) return;
            if (Refl.getInt(record, "chatType", 0) != 2) return;
            List<Like> likes = snapshot(record);
            View content = contentWidget((View) widget);
            if (content == null) return;
            Context ctx = content.getContext();
            if (ctx == null) return;
            FlowBar bar = ensureBar(ctx, content);
            if (bar == null) return;
            String sender = Refl.getString(record, "senderUid");
            populate(ctx, bar, likes, isSelf(sender));
        } catch (Throwable t) {
            Kernel.log("[回应显示] onBind failed: " + t);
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
    private static FlowBar ensureBar(Context ctx, View content) {
        View parent = (View) content.getParent();
        if (!(parent instanceof ViewGroup)) return null;
        if (parent instanceof LinearLayout
                && WRAP_TAG.equals(parent.getTag())) {
            LinearLayout wrap = (LinearLayout) parent;
            if (wrap.getChildCount() >= 2
                    && wrap.getChildAt(1) instanceof FlowBar) {
                return (FlowBar) wrap.getChildAt(1);
            }
            FlowBar bar = newBar(ctx);
            wrap.addView(bar, barLp(ctx));
            return bar;
        }
        ViewGroup vg = (ViewGroup) parent;
        int index = vg.indexOfChild(content);
        if (index < 0) return null;
        ViewGroup.LayoutParams lp = content.getLayoutParams();
        vg.removeView(content);
        LinearLayout wrap = new LinearLayout(ctx);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setTag(WRAP_TAG);
        vg.addView(wrap, index, lp);
        wrap.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        FlowBar bar = newBar(ctx);
        wrap.addView(bar, barLp(ctx));
        return bar;
    }

    /** M2.6: the bar's LayoutParams carry topMargin 4dp and the
     *  bubble alignment gravity (set per bind in populate). */
    private static LinearLayout.LayoutParams barLp(Context ctx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(ctx, 4);
        return lp;
    }

    private static FlowBar newBar(Context ctx) {
        FlowBar bar = new FlowBar(ctx, dp(ctx, 4), dp(ctx, 3));
        bar.setClickable(false);
        return bar;
    }

    /** M2.6 MessageFeatures.render + alignToBubble: only
     *  likesCnt > 0 entries, bar hidden when none, aligned to
     *  the bubble side (own messages END, others START). */
    private static void populate(Context ctx, FlowBar bar,
                                 List<Like> likes, boolean self) {
        bar.removeAllViews();
        ArrayList<Like> shown = new ArrayList<Like>();
        if (likes != null) {
            for (Like e : likes) {
                if (e.count > 0) shown.add(e);
            }
        }
        if (shown.isEmpty()) {
            bar.setVisibility(View.GONE);
            return;
        }
        bar.setVisibility(View.VISIBLE);
        ViewGroup.LayoutParams blp = bar.getLayoutParams();
        if (blp instanceof LinearLayout.LayoutParams) {
            ((LinearLayout.LayoutParams) blp).gravity =
                    self ? Gravity.END : Gravity.START;
            bar.setLayoutParams(blp);
        }
        for (Like e : shown) {
            bar.addView(chip(ctx, e));
        }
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

        public FlowBar(Context context, int hGap, int vGap) {
            super(context);
            this.hGap = hGap;
            this.vGap = vGap;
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
            setMeasuredDimension(
                    resolveSize(getPaddingLeft() + getPaddingRight()
                            + Math.max(totalW, rowW), widthMeasureSpec),
                    resolveSize(getPaddingTop() + getPaddingBottom()
                            + rowsH + rowH, heightMeasureSpec));
        }

        @Override protected void onLayout(boolean changed, int l, int t,
                                          int r, int b) {
            int right = (r - l) - getPaddingRight();
            int x = getPaddingLeft();
            int y = getPaddingTop();
            int rowH = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == View.GONE) continue;
                int cw = child.getMeasuredWidth();
                if (x > getPaddingLeft() && hGap + x + cw > right) {
                    x = getPaddingLeft();
                    y += rowH + vGap;
                    rowH = 0;
                }
                if (x > getPaddingLeft()) x += hGap;
                child.layout(x, y, x + cw, y + child.getMeasuredHeight());
                rowH = Math.max(rowH, child.getMeasuredHeight());
                x += cw;
            }
        }
    }
}
