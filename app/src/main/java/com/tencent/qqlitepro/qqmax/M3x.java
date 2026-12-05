package com.tencent.qqlitepro.qqmax;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;

/**
 * MIUIX-style (M2.6 "M3") design layer for the module's own UI.
 *
 * zhx57/qqmax (M2.6) contains no Miuix library: its settings UI
 * is momoi's hand-rolled native-View "M3" layer
 * (momoi.mod.qqpro.lib.material.M3 / FeatureUi / M3Card /
 * M3ListItem / M3Switch), whose look — pure-black surface,
 * large-radius grouped cards, small group titles, capsule
 * switches — is the MIUIX/HyperOS-style appearance lan asked
 * to mirror. Every value below is taken from that layer's
 * decompiled constants (research/miuiX-style-spec.md):
 *
 *   surface #000000, card #242424, raised #434343,
 *   text #F2F2F2, secondary #80FFFFFF, hint #66FFFFFF,
 *   group title #787E96, divider #393939, primary #277AF7,
 *   primaryContainer #338FE4, error #F12522, ripple #1FFFFFFF,
 *   switch off-track #505050; card radius 16dp (settings
 *   groups 20dp), dialog card radius 24dp, row min height
 *   56dp (compact 46dp), row padding 16/8 (compact 12/6),
 *   title 17sp medium (compact 14sp), subtitle 14sp (compact
 *   11sp), page title 20sp, group title 14sp bold, divider
 *   1dp with 54dp start indent, switch 49x28dp thumb 20dp.
 *
 * The watch runs API 30, so M2.6's dynamic-color branch never
 * engages there; these hard-coded dark defaults ARE what M2.6
 * shows on the watch.
 */
public final class M3x {
    private M3x() {}

    // ------------------------------------------------ tokens

    /*
     * ===== 色板已对齐「原版模块设置」真值 =====
     *
     * 取值直接来自 SettingsInjector（1.2.4 原版）的同名常量：
     *   TITLE      = -855051   = 0xFFF2F3F5
     *   HINT       = -7696488  = 0xFF8A8F98
     *   ACCENT     = -12878593 = 0xFF3B7CFF
     *   SURFACE_CONTAINER = -14606554 = 0xFF212526
     *
     * 之前这里用的是 Material 3 衍生色（CARD #242424、HINT 66%白 等），
     * 与主菜单并存时能看出明显色差（尤其副标题偏灰白、卡片偏亮）。
     * 统一后，移植页与原版页共用同一套颜色。
     */
    /** 页面底色（原版为纯黑系） */
    public static final int SURFACE = 0xFF111316;
    /** 卡片/容器色（= 原版 SURFACE_CONTAINER） */
    public static final int CARD = 0xFF212526;
    /** 更高一层的容器（用于嵌套卡片） */
    public static final int CARD_HIGH = 0xFF2A2E31;
    /** 主文字（= 原版 TITLE） */
    public static final int TEXT = 0xFFF2F3F5;
    /** 副标题（= 原版 ROW_SUB） */
    public static final int SUB = 0xFF9AA0A6;
    /** 提示文字（= 原版 HINT） */
    public static final int HINT = 0xFF8A8F98;
    /** 分组标题 */
    public static final int GROUP_TITLE = 0xFF8A8F98;
    /** 分割线 */
    public static final int DIVIDER = 0xFF2A2D31;
    /** 主色（= 原版 ACCENT） */
    public static final int PRIMARY = 0xFF3B7CFF;
    public static final int PRIMARY_CONTAINER = 0xFF3B7CFF;
    /** 错误/危险 */
    public static final int ERROR = 0xFFFF5A5F;
    /** 按压高亮（原版行**不使用** Ripple，此常量仅供需要的地方） */
    public static final int RIPPLE = 0x1FFFFFFF;
    public static final int SWITCH_OFF = 0xFF505050;
    public static final int DIM = 0x99000000;

    public static int dp(Context ctx, float f) {
        return (int) (f * ctx.getResources().getDisplayMetrics().density + 0.5f);
    }

    public static GradientDrawable rounded(int color, float radiusDp, Context ctx) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(ctx, radiusDp));
        return d;
    }

    /** Card background with the M3 press ripple on top. */
    public static RippleDrawable rippleBg(int color, float radiusDp, Context ctx) {
        return new RippleDrawable(ColorStateList.valueOf(RIPPLE),
                rounded(color, radiusDp, ctx), null);
    }

    /** M3 press feedback: quick scale-down to 0.985 and back. */
    public static void pressFeedback(final View v) {
        pressFeedback(v, 0.985f);
    }

    /** Press feedback with an explicit press scale (M2.6's
     *  long-press menu rows use 0.96). */
    public static void pressFeedback(final View v, final float scale) {
        /*
         * ===== 按维护要求停用按压反馈 =====
         *
         * 原实现给行加了「按下缩小到 0.985 → 松开弹回」的动画，
         * 视觉上就是"新加的行点一下会动、原来的行不动"。
         * 维护者要求统一为原版外观 —— 原有行没有任何按压反馈，
         * 所以这里改成空实现（保留方法签名，调用点不用改）。
         *
         * 如需恢复，把下面注释掉的代码放开即可。
         */
        /*
        v.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View view, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    view.animate().scaleX(scale).scaleY(scale)
                            .setDuration(90).start();
                } else if (e.getAction() == MotionEvent.ACTION_UP
                        || e.getAction() == MotionEvent.ACTION_CANCEL) {
                    view.animate().scaleX(1f).scaleY(1f)
                            .setDuration(160).start();
                }
                return false;
            }
        });
        */
    }

    // ------------------------------------------------ text helpers

    public static TextView text(Context ctx, String s, int color, float sp) {
        TextView tv = new TextView(ctx);
        tv.setText(s);
        tv.setTextColor(color);
        tv.setTextSize(sp);
        tv.setIncludeFontPadding(false);
        return tv;
    }

    public static TextView titleText(Context ctx, String s, float sp) {
        TextView tv = text(ctx, s, TEXT, sp);
        tv.setTypeface(android.graphics.Typeface.create(
                "sans-serif-medium", android.graphics.Typeface.NORMAL));
        return tv;
    }

    /** Group title above a card (FeatureUi style: 14sp bold,
     *  #787E96, padding 4/14/4/6). */
    public static TextView groupTitle(Context ctx, String s) {
        TextView tv = text(ctx, s, GROUP_TITLE, 14);
        tv.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(ctx, 4), dp(ctx, 14), dp(ctx, 4), dp(ctx, 6));
        return tv;
    }

    // ------------------------------------------------ rows
    //
    // uifix round: the row builders below were re-aligned to
    // the AUTHOR's own row spec (SettingsInjector.navRow /
    // switchRowState / text(), read from the shipped classes9
    // smali) after lan reported our M3-styled rows clashing
    // with the module's native rows:
    //   nav row    padding 20dp H x 16dp V, title 16sp regular
    //              #F2F3F5 (8dp right pad), subtitle 12sp
    //              #9AA0A6, chevron 22sp #8A8F98
    //   switch row title 15sp regular #F2F3F5, subtitle 11sp
    //              #9AA0A6, switch = plain android Switch at
    //              0.88 scale with the author's tint lists
    //              (createSwitch/styleM3Switch)
    // Titles no longer get maxLines(1)+ellipsize: the author's
    // text() sets neither, so a long title takes the full row
    // width instead of being cut to "图片预览再…".

    /** Author's row text colours (SettingsInjector constants). */
    public static final int ROW_TITLE = 0xFFF2F3F5;
    public static final int ROW_SUB = 0xFF9AA0A6;
    public static final int ROW_HINT = 0xFF8A8F98;

    public interface OnToggle {
        void onToggle(boolean now);
    }

    /** Vertical card container (settings-group flavour: radius
     *  20dp, #242424, no padding — rows carry their own). */
    static final String CARD_TAG = "m3x_card";

    public static LinearLayout card(Context ctx) {
        LinearLayout card = new LinearLayout(ctx);
        card.setTag(CARD_TAG);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(rounded(CARD, 20, ctx));
        card.setClipToOutline(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(ctx, 3);
        lp.bottomMargin = dp(ctx, 3);
        card.setLayoutParams(lp);
        return card;
    }

    /** In-card divider, aligned to the author's addDivider:
     *  1dp, #1FFFFFFF, 20dp margins on both sides. */
    public static View divider(Context ctx) {
        View v = new View(ctx);
        v.setBackgroundColor(0x1FFFFFFF);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(ctx, 1)));
        lp.setMarginStart(dp(ctx, 20));
        lp.setMarginEnd(dp(ctx, 20));
        v.setLayoutParams(lp);
        return v;
    }

    private static LinearLayout rowShell(Context ctx, String title, String sub,
                                         boolean switchStyle) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        if (switchStyle) {
            row.setPadding(dp(ctx, 16), dp(ctx, 10), dp(ctx, 16), dp(ctx, 10));
        } else {
            row.setPadding(dp(ctx, 20), dp(ctx, 16), dp(ctx, 20), dp(ctx, 16));
        }
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        /*
         * 按维护要求：不加 Ripple 水波纹背景。
         * 原有 1.2.4 的行是纯色底、点下去只有系统默认选择态，
         * 新加的行若带 Ripple 会明显"多一层反馈"。
         */

        LinearLayout texts = new LinearLayout(ctx);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView t = text(ctx, title, ROW_TITLE, switchStyle ? 15 : 16);
        t.setPadding(0, 0, dp(ctx, 8), 0);
        texts.addView(t);
        if (sub != null && sub.length() > 0) {
            TextView s = text(ctx, sub, ROW_SUB, switchStyle ? 11 : 12);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.topMargin = dp(ctx, 2);
            texts.addView(s, slp);
        }
        row.addView(texts);
        return row;
    }

    /** Navigation row with the author's chevron spec
     *  (›, 22sp, #8A8F98, centered). */
    public static View navRow(Context ctx, String title, String sub,
                              View.OnClickListener click) {
        LinearLayout row = rowShell(ctx, title, sub, false);
        TextView chevron = text(ctx, "›", ROW_HINT, 22);
        chevron.setGravity(Gravity.CENTER);
        row.addView(chevron, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        if (click != null) {
            row.setClickable(true);
            row.setOnClickListener(click);
            pressFeedback(row);
        }
        return row;
    }

    /**
     * A plain android.widget.Switch dressed exactly like the
     * author's createSwitch/styleM3Switch output: 0.88 scale,
     * track tint checked #3B7CFF / unchecked #3C3B3F, thumb
     * tint checked white / unchecked #9AA0A6.
     */
    public static android.widget.Switch styledSwitch(Context ctx,
                                                       boolean checked) {
        android.widget.Switch sw = new android.widget.Switch(ctx);
        try {
            int[][] states = new int[][]{
                    new int[]{android.R.attr.state_checked},
                    new int[]{}
            };
            sw.setTrackTintList(new ColorStateList(states,
                    new int[]{0xFF3B7CFF, 0xFF3C3B3F}));
            sw.setThumbTintList(new ColorStateList(states,
                    new int[]{0xFFFFFFFF, 0xFF9AA0A6}));
            sw.setScaleX(0.88f);
            sw.setScaleY(0.88f);
        } catch (Throwable ignored) {}
        sw.setChecked(checked);
        return sw;
    }

    /** Switch row with the author's own switch widget (see
     *  styledSwitch). The whole row toggles; the switch itself
     *  is not clickable, so a tap anywhere on the row produces
     *  exactly one toggle event. */
    public static View switchRow(Context ctx, String title, String sub,
                                 boolean initial, final OnToggle onToggle) {
        LinearLayout row = rowShell(ctx, title, sub, true);
        final android.widget.Switch sw = styledSwitch(ctx, initial);
        sw.setClickable(false);
        sw.setFocusable(false);
        sw.setOnCheckedChangeListener(
                new android.widget.CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(
                            android.widget.CompoundButton button,
                            boolean isChecked) {
                        if (onToggle != null) onToggle.onToggle(isChecked);
                    }
                });
        row.addView(sw, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setClickable(true);
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                sw.setChecked(!sw.isChecked());
            }
        });
        pressFeedback(row);
        return row;
    }

    // ------------------------------------------------ M3Switch clone

    /**
     * Canvas-drawn switch replicating momoi's M3Switch: 49x28dp,
     * thumb 20dp always white, ON track primary #277AF7, OFF
     * track #505050, 200ms animated transition.
     */
    public static final class M3Switch extends View {
        private boolean checked;
        private float anim = 0f; // 0 = off, 1 = on
        private ValueAnimator animator;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        public M3Switch(Context ctx) {
            super(ctx);
            setMinimumWidth(dp(ctx, 49));
            setMinimumHeight(dp(ctx, 28));
        }

        public boolean isChecked() { return checked; }

        public void setChecked(boolean v) {
            checked = v;
            anim = v ? 1f : 0f;
            invalidate();
        }

        public void toggle() {
            checked = !checked;
            if (animator != null) animator.cancel();
            animator = ValueAnimator.ofFloat(anim, checked ? 1f : 0f);
            animator.setDuration(200);
            animator.addUpdateListener(
                    new ValueAnimator.AnimatorUpdateListener() {
                        @Override public void onAnimationUpdate(
                                ValueAnimator a) {
                            anim = ((Float) a.getAnimatedValue()).floatValue();
                            invalidate();
                        }
                    });
            animator.start();
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(), h = getHeight();
            float density = getResources().getDisplayMetrics().density;
            float thumbR = 10f * density;
            float trackR = h / 2f;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(lerpColor(SWITCH_OFF, PRIMARY, anim));
            canvas.drawRoundRect(0, 0, w, h, trackR, trackR, paint);
            float offX = 4f * density + thumbR;
            float onX = w - 4f * density - thumbR;
            float cx = offX + (onX - offX) * anim;
            paint.setColor(Color.WHITE);
            canvas.drawCircle(cx, h / 2f, thumbR, paint);
        }

        private static int lerpColor(int from, int to, float f) {
            int a = (int) (Color.alpha(from)
                    + (Color.alpha(to) - Color.alpha(from)) * f);
            int r = (int) (Color.red(from)
                    + (Color.red(to) - Color.red(from)) * f);
            int g = (int) (Color.green(from)
                    + (Color.green(to) - Color.green(from)) * f);
            int b = (int) (Color.blue(from)
                    + (Color.blue(to) - Color.blue(from)) * f);
            return Color.argb(a, r, g, b);
        }
    }

    // ------------------------------------------------ page skin

    /**
     * Re-skins an already-built settings list (the author's
     * SettingsInjector pages) into the M3 structure: black page,
     * rows grouped into #242424 radius-20 cards, in-card
     * dividers replaced with the M3 divider. Pure view-tree
     * surgery AFTER the page's own render: listeners live on the
     * row views and survive reparenting. Section labels (lone
     * TextView children) stay outside cards as group titles.
     * Fully defensive: any anomaly leaves the page untouched.
     */
    public static void skinSettingsList(ViewGroup group) {
        try {
            if (group == null) return;
            // Idempotence: HomeRows retries re-run this; a second
            // pass must not nest cards inside cards.
            for (int i = 0; i < group.getChildCount(); i++) {
                if (CARD_TAG.equals(group.getChildAt(i).getTag())) return;
            }
            // Idempotence (crashpick round): never leave two
            // BackNav top bars as direct children - keep the
            // first (topmost) and drop any later duplicates
            // before classifying.
            int firstBar = -1;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (BackNav.BAR_TAG.equals(group.getChildAt(i).getTag())) {
                    firstBar = i;
                    break;
                }
            }
            if (firstBar >= 0) {
                for (int i = group.getChildCount() - 1; i > firstBar; i--) {
                    if (BackNav.BAR_TAG.equals(group.getChildAt(i).getTag())) {
                        group.removeViewAt(i);
                    }
                }
            }
            Context ctx = group.getContext();
            // Page background: black on the list and its scroll parent.
            group.setBackgroundColor(SURFACE);
            ViewParentWalk(group);
            if (!(group instanceof LinearLayout)) return;
            LinearLayout root = (LinearLayout) group;
            if (root.getOrientation() != LinearLayout.VERTICAL) return;
            root.setPadding(dp(ctx, 12), dp(ctx, 10),
                    dp(ctx, 12), dp(ctx, 64));

            ArrayList<View> children = new ArrayList<View>();
            for (int i = 0; i < root.getChildCount(); i++) {
                children.add(root.getChildAt(i));
            }
            // Classify: a child is a "label" when it is a lone
            // TextView; a "divider" when it is a plain View with
            // height <= 2dp; everything else is a row.
            ArrayList<View> rebuilt = new ArrayList<View>();
            LinearLayout currentCard = null;
            boolean headerDone = false;
            for (int ci = 0; ci < children.size(); ci++) {
                View child = children.get(ci);
                if (isDividerLike(child, ctx)) {
                    root.removeView(child); // cards re-add their own
                    continue;
                }
                if (ci == 0 && isHeaderLike(child)) {
                    // Page header/title block: keep outside cards.
                    rebuilt.add(child);
                    headerDone = true;
                    continue;
                }
                if (BackNav.BAR_TAG.equals(child.getTag())) {
                    // BackNav top bar (backnav round): a page-level
                    // navigation affordance, not a settings row —
                    // keep it outside the cards wherever it sits,
                    // and break any open card run.
                    rebuilt.add(child);
                    currentCard = null;
                    headerDone = true;
                    continue;
                }
                TextView labelTv = labelTextOf(child);
                if (labelTv != null) {
                    // Section label -> group title styling.
                    labelTv.setTextColor(GROUP_TITLE);
                    labelTv.setTextSize(14);
                    labelTv.setTypeface(
                            android.graphics.Typeface.DEFAULT_BOLD);
                    labelTv.setPadding(dp(ctx, 4), dp(ctx, 14),
                            dp(ctx, 4), dp(ctx, 6));
                    rebuilt.add(child);
                    currentCard = null;
                    headerDone = true;
                    continue;
                }
                headerDone = true;
                if (currentCard == null) {
                    currentCard = card(ctx);
                    rebuilt.add(currentCard);
                } else {
                    currentCard.addView(divider(ctx));
                }
                root.removeView(child);
                // Strip the row's own outer margins so it sits
                // flush inside the card.
                ViewGroup.LayoutParams lp = child.getLayoutParams();
                if (lp instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams mlp =
                            (ViewGroup.MarginLayoutParams) lp;
                    mlp.setMargins(0, 0, 0, 0);
                    child.setLayoutParams(mlp);
                }
                currentCard.addView(child);
            }
            for (View v : rebuilt) {
                if (v.getParent() == root) root.removeView(v);
                root.addView(v);
            }
        } catch (Throwable t) {
            Kernel.log("[MIUIX] skinSettingsList 失败（页面保持原样）: " + t);
        }
    }

    private static void ViewParentWalk(ViewGroup group) {
        try {
            android.view.ViewParent p = group.getParent();
            int hops = 0;
            while (p instanceof View && hops++ < 5) {
                View v = (View) p;
                v.setBackgroundColor(SURFACE);
                if (v instanceof android.widget.ScrollView) break;
                p = v.getParent();
            }
        } catch (Throwable ignored) {}
    }

    /** Header heuristic: the first child counts as the page
     *  header when it holds a large (>= 19sp) TextView — the
     *  settings pages' title block. */
    private static boolean isHeaderLike(View v) {
        return maxTextSp(v) >= 19f;
    }

    private static float maxTextSp(View v) {
        float max = 0;
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            float sp = tv.getTextSize()
                    / tv.getResources().getDisplayMetrics().scaledDensity;
            max = Math.max(max, sp);
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                max = Math.max(max, maxTextSp(vg.getChildAt(i)));
            }
        }
        return max;
    }

    /** Section-label heuristic: exactly one TextView in the
     *  subtree, not clickable, no switch/checkbox inside.
     *  Returns that TextView (for restyling) or null. */
    private static TextView labelTextOf(View v) {
        if (v.isClickable()) return null;
        ArrayList<TextView> texts = new ArrayList<TextView>();
        collectTexts(v, texts);
        if (texts.size() != 1) return null;
        if (containsWidget(v, android.widget.Switch.class)
                || containsWidget(v, android.widget.CheckBox.class)
                || containsWidget(v, android.widget.EditText.class)) {
            return null;
        }
        return texts.get(0);
    }

    private static void collectTexts(View v, ArrayList<TextView> out) {
        if (v instanceof TextView) out.add((TextView) v);
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectTexts(vg.getChildAt(i), out);
            }
        }
    }

    private static boolean containsWidget(View v, Class<?> cls) {
        if (cls.isInstance(v)) return true;
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (containsWidget(vg.getChildAt(i), cls)) return true;
            }
        }
        return false;
    }

    private static boolean isDividerLike(View v, Context ctx) {
        if (v instanceof TextView) return false;
        if (v instanceof ViewGroup) return false;
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp == null) return false;
        return lp.height > 0 && lp.height <= dp(ctx, 2);
    }
}
