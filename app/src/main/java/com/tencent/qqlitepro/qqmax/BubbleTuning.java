package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.view.View;
import android.widget.TextView;

/**
 * 气泡尺寸微调（需求：气泡大小 / 文字大小可调）。
 *
 * ===== 背景：自身消息气泡渲染异常 =====
 *
 * 逆向 AIOCellGroupWidget.onMeasure 得知，只有自己发送的消息（j==1）
 * 会走「窄化」分支：
 *
 *     int r13 = 头像.getMeasuredWidth();
 *     int avail = (width - getPaddingRight() - getPaddingLeft()) - r13;
 *     内容.measure(MeasureSpec.makeMeasureSpec(avail, EXACTLY), ...);
 *
 * 也就是说自己消息的可用宽度 = 总宽 - 左右 padding - 头像宽。
 * 上一轮已经把自己消息的 padding 归一到对称 8dp，但还有两个变量：
 *
 *   1) 头像宽 —— 不同主题/不同 cell 实现拿到的值不一样
 *   2) 文字大小 —— 字号越大，同样宽度下折行越多
 *
 * 两者叠加就会让某些消息被挤成很窄的一条，纵向拉得老长
 * （用户截图里的现象：自己的消息比别人的长很多）。
 *
 * ===== 本类做的事 =====
 *
 * 提供三个可调项，由设置页写入 Cfg，由 UiPatcher 在 bind 时读取：
 *
 *   bubble_width_pct   气泡宽度占屏宽的百分比（60% ~ 100%，默认 100%）
 *   bubble_text_sp     气泡内文字字号（11 ~ 18sp，默认 0 = 用宿主默认）
 *   bubble_pad_dp      气泡内边距（2 ~ 12dp，默认 0 = 用现有自适应逻辑）
 *
 * 宽度百分比直接作用于 maxWidth，是最直观的「气泡大小」；
 * 字号作用于内容 TextView，是最直观的「文字大小」。
 *
 * 关键：**只对文字消息生效**，媒体消息/伪图保持原样，
 * 避免把图片气泡也压小。
 */
public final class BubbleTuning {

    private BubbleTuning() {
    }

    public static final String KEY_WIDTH = "bubble_width_pct";
    public static final String KEY_TEXT = "bubble_text_sp";
    public static final String KEY_PAD = "bubble_pad_dp";

    /* 范围与默认值 */
    private static final int WIDTH_MIN = 60;
    private static final int WIDTH_MAX = 100;
    private static final int WIDTH_DEF = 100;
    private static final int TEXT_MIN = 11;
    private static final int TEXT_MAX = 18;
    private static final int TEXT_DEF = 0;     /* 0 = 宿主默认 */
    private static final int PAD_MIN = 2;
    private static final int PAD_MAX = 12;
    private static final int PAD_DEF = 0;      /* 0 = 自适应 */

    public static boolean enabled() {
        try {
            return Cfg.getBool("bubble_tuning", true);
        } catch (Throwable t) {
            return true;
        }
    }

    /** 气泡宽度百分比（60~100） */
    public static int widthPct() {
        try {
            int v = Cfg.getInt(KEY_WIDTH, WIDTH_DEF);
            if (v < WIDTH_MIN) v = WIDTH_MIN;
            if (v > WIDTH_MAX) v = WIDTH_MAX;
            return v;
        } catch (Throwable t) {
            return WIDTH_DEF;
        }
    }

    /** 文字字号 sp（0 表示不改） */
    public static int textSp() {
        try {
            int v = Cfg.getInt(KEY_TEXT, TEXT_DEF);
            if (v <= 0) return 0;
            if (v < TEXT_MIN) v = TEXT_MIN;
            if (v > TEXT_MAX) v = TEXT_MAX;
            return v;
        } catch (Throwable t) {
            return 0;
        }
    }

    /** 内边距 dp（0 表示用自适应逻辑） */
    public static int padDp() {
        try {
            int v = Cfg.getInt(KEY_PAD, PAD_DEF);
            if (v <= 0) return 0;
            if (v < PAD_MIN) v = PAD_MIN;
            if (v > PAD_MAX) v = PAD_MAX;
            return v;
        } catch (Throwable t) {
            return 0;
        }
    }

    public static void save(int widthPct, int textSp, int padDp) {
        try {
            java.util.Map<String, Object> patch = new java.util.HashMap<String, Object>();
            patch.put(KEY_WIDTH, Integer.valueOf(widthPct));
            patch.put(KEY_TEXT, Integer.valueOf(textSp));
            patch.put(KEY_PAD, Integer.valueOf(padDp));
            Cfg.saveAll(patch);
            Kernel.log("[气泡] 保存 width=" + widthPct + "% text=" + textSp
                    + "sp pad=" + padDp + "dp");
        } catch (Throwable t) {
            Kernel.log("[气泡] 保存失败: " + t);
        }
    }

    /**
     * 应用字号与内边距（由 UiPatcher 在 bind 后调用）。
     *
     * @param content 气泡内容 TextView；为 null 时忽略
     * @param wrapper 气泡背景容器；为 null 时忽略 padding
     * @param self    是否自己发送（自己消息额外做宽度修正）
     */
    public static void apply(Context ctx, TextView content, View wrapper, boolean self) {
        if (!enabled() || ctx == null) {
            return;
        }
        /* ---- 文字大小 ---- */
        try {
            int sp = textSp();
            if (sp > 0 && content != null) {
                /*
                 * 用 setTextSize(SP) 而不是像素值：
                 * 手表 ROM 的 density 各异，sp 才能跟随系统字体缩放。
                 */
                content.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, sp);
                Kernel.log("[气泡] 字号设为 " + sp + "sp");
            }
        } catch (Throwable ignored) {
        }

        /* ---- 内边距（仅当用户显式设置时覆盖自适应逻辑）---- */
        try {
            int pad = padDp();
            if (pad > 0 && wrapper != null) {
                int px = StdUi.dp(ctx, pad);
                wrapper.setPadding(px, px, px, px);
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * 计算文字最大宽度（含气泡宽度百分比）。
     *
     * 这个值会覆盖 UiPatcher 里原来写死的
     * `screenW - 44dp - 12dp - 5dp - 4dp`。
     *
     * 自己消息额外多减一点：宿主的窄化还要再扣一次头像宽度，
     * 不减的话文字会顶出气泡右边缘（这就是「自己消息渲染异常」的
     * 另一个表现：气泡背景被撑破）。
     */
    public static int maxTextWidth(Context ctx, boolean self) {
        try {
            int screenW = ctx.getResources().getDisplayMetrics().widthPixels;
            int w = screenW;
            /* 百分比宽度 */
            w = w * widthPct() / 100;
            /* 头像 + 间距 */
            w -= StdUi.dp(ctx, 44);
            /* 气泡九宫格安全区（尖角 + 圆角） */
            w -= StdUi.dp(ctx, 17);
            /* 余量 */
            w -= StdUi.dp(ctx, 4);
            /*
             * 自己消息：宿主 onMeasure 的窄化会再扣一次内容区左边的头像，
             * 这里预扣同样的量，避免文字测量宽度 > 实际可用宽度
             * 导致「气泡包不住字」。
             */
            if (self) {
                w -= StdUi.dp(ctx, 6);
            }
            return Math.max(StdUi.dp(ctx, 40), w);
        } catch (Throwable t) {
            return 0;
        }
    }

    // ---------------------------------------------------------------- UI

    public static void show(final Context ctx) {
        final android.app.Dialog dialog = new android.app.Dialog(ctx);
        dialog.requestWindowFeature(1);

        android.widget.LinearLayout root = new android.widget.LinearLayout(ctx);
        root.setOrientation(android.widget.LinearLayout.VERTICAL);
        root.setBackgroundColor(StdUi.BG);

        android.widget.LinearLayout bar = new android.widget.LinearLayout(ctx);
        bar.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        bar.setGravity(android.view.Gravity.CENTER_VERTICAL);
        bar.setPadding(StdUi.dp(ctx, 16), StdUi.dp(ctx, 12),
                StdUi.dp(ctx, 10), StdUi.dp(ctx, 8));
        android.widget.TextView title = new android.widget.TextView(ctx);
        title.setText("气泡尺寸");
        title.setTextColor(StdUi.TITLE);
        title.setTextSize(16f);
        bar.addView(title, new android.widget.LinearLayout.LayoutParams(0, -2, 1f));
        android.widget.TextView close = new android.widget.TextView(ctx);
        close.setText("完成");
        close.setTextColor(StdUi.ACCENT);
        close.setTextSize(12f);
        close.setGravity(android.view.Gravity.CENTER);
        close.setPadding(StdUi.dp(ctx, 8), StdUi.dp(ctx, 4),
                StdUi.dp(ctx, 8), StdUi.dp(ctx, 4));
        close.setClickable(true);
        final Runnable saveAndClose = new Runnable() {
            @Override public void run() { dialog.dismiss(); }
        };
        close.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { saveAndClose.run(); }
        });
        bar.addView(close);
        root.addView(bar);

        android.widget.ScrollView sv = new android.widget.ScrollView(ctx);
        final android.widget.LinearLayout body = new android.widget.LinearLayout(ctx);
        body.setOrientation(android.widget.LinearLayout.VERTICAL);
        body.setPadding(StdUi.dp(ctx, 16), 0, StdUi.dp(ctx, 16), StdUi.dp(ctx, 16));
        sv.addView(body, new android.widget.LinearLayout.LayoutParams(-1, -2));
        root.addView(sv, new android.widget.LinearLayout.LayoutParams(-1, 0, 1f));

        /* ==================== 实时预览（需求）==================== */
        /*
         * 在标题栏和滑块之间放一段「模拟聊天」：
         *   · 一条对方消息（左气泡）
         *   · 一条自己消息（右气泡）
         * 拖动任何滑块都立刻按新参数重绘，用户不必退出页面去聊天里看效果。
         *
         * 预览用的是与真实气泡**同一套**计算：
         *   maxTextWidth(self) 决定文字最大宽度
         *   textSp / padDp 决定字号与内边距
         * 所以「预览是什么样，聊天里就是什么样」。
         */
        final android.widget.LinearLayout previewBox = new android.widget.LinearLayout(ctx);
        previewBox.setOrientation(android.widget.LinearLayout.VERTICAL);
        previewBox.setPadding(0, StdUi.dp(ctx, 6), 0, StdUi.dp(ctx, 10));
        body.addView(previewBox);

        final android.widget.TextView previewHint = new android.widget.TextView(ctx);
        previewHint.setText("预览（实时）");
        previewHint.setTextColor(StdUi.HINT);
        previewHint.setTextSize(10f);
        previewHint.setPadding(0, 0, 0, StdUi.dp(ctx, 4));
        body.addView(previewHint);

        /* 预览用的示例文本：长短各一句，能同时看出折行与单行效果 */
        final String[] demoTexts = {
                "这条是比较长的示例消息，用来观察气泡被拉长或者变窄的效果。",
                "短消息"
        };

        /*
         * ===== 预览用的「草稿值」=====
         *
         * 滑块拖动过程中还没有 save 到 Cfg（save 在 onStopTrackingTouch 才做），
         * 如果预览直接读 widthPct()/textSp()/padDp()，拖动时不会有任何变化，
         * 必须松手才更新 —— 那就不是"实时预览"了。
         *
         * 所以这里维护一份草稿值：onProgressChanged 更新草稿并重绘，
         * onStopTrackingTouch 才落盘。两者分开，预览才能跟手。
         */
        final int[] draft = new int[]{widthPct(), textSp(), padDp()};

        final Runnable redrawPreview = new Runnable() {
            @Override public void run() {
                previewBox.removeAllViews();
                /* 对方消息（左） */
                previewBox.addView(buildDemoBubble(ctx, demoTexts[0], false,
                        draft[0], draft[1], draft[2]));
                /* 自己消息（右）—— 自身消息才是渲染问题的主体 */
                previewBox.addView(buildDemoBubble(ctx, demoTexts[0], true,
                        draft[0], draft[1], draft[2]));
                previewBox.addView(buildDemoBubble(ctx, demoTexts[1], true,
                        draft[0], draft[1], draft[2]));
                previewHint.setText("预览（实时）  " + draft[0] + "% · "
                        + (draft[1] == 0 ? "跟随宿主" : draft[1] + "sp") + " · "
                        + (draft[2] == 0 ? "自适应" : draft[2] + "dp"));
            }
        };
        redrawPreview.run();

        /*
         * 注意：不要在这里 setContentView。
         *
         * 方法末尾已经有一次 setContentView(BackNav.wrap(...))，
         * 这里再设一次会抛
         *   IllegalStateException: The specified child already has a parent.
         * （BackNav.wrap 会把 root 挂到新的容器上，第二次就冲突了）
         * —— 实测崩溃于 BubbleTuning 打开时。
         */

        /* 宽度 */
        body.addView(StdUi.section(ctx, "气泡宽度"));
        final android.widget.TextView widthVal = valueText(ctx, widthPct() + "%");
        body.addView(widthVal);
        final android.widget.SeekBar widthBar = seek(ctx, WIDTH_MIN, WIDTH_MAX,
                widthPct());
        widthBar.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(android.widget.SeekBar sb, int p, boolean fromUser) {
                widthVal.setText((WIDTH_MIN + p) + "%");
                /* 拖到哪预览就变到哪（实时） */
                draft[0] = WIDTH_MIN + p;
                redrawPreview.run();
            }
            @Override public void onStartTrackingTouch(android.widget.SeekBar sb) {}
            @Override public void onStopTrackingTouch(android.widget.SeekBar sb) {
                draft[0] = WIDTH_MIN + sb.getProgress();
                save(draft[0], draft[1], draft[2]);
            }
        });
        body.addView(widthBar);

        /* 文字大小 */
        body.addView(StdUi.section(ctx, "文字大小"));
        final android.widget.TextView textVal = valueText(ctx,
                textSp() == 0 ? "跟随宿主" : (textSp() + "sp"));
        body.addView(textVal);
        /* 0 表示跟随宿主，范围取 0..(TEXT_MAX-TEXT_MIN) */
        final android.widget.SeekBar textBar = seek(ctx, 0,
                TEXT_MAX - TEXT_MIN, Math.max(0, textSp() - TEXT_MIN + 1));
        textBar.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(android.widget.SeekBar sb, int p, boolean fromUser) {
                int v = p == 0 ? 0 : (TEXT_MIN + p - 1);
                textVal.setText(v == 0 ? "跟随宿主" : (v + "sp"));
                draft[1] = v;
                redrawPreview.run();
            }
            @Override public void onStartTrackingTouch(android.widget.SeekBar sb) {}
            @Override public void onStopTrackingTouch(android.widget.SeekBar sb) {
                int p = sb.getProgress();
                draft[1] = p == 0 ? 0 : (TEXT_MIN + p - 1);
                save(draft[0], draft[1], draft[2]);
            }
        });
        body.addView(textBar);

        /* 内边距 */
        body.addView(StdUi.section(ctx, "气泡内边距"));
        final android.widget.TextView padVal = valueText(ctx,
                padDp() == 0 ? "自适应" : (padDp() + "dp"));
        body.addView(padVal);
        final android.widget.SeekBar padBar = seek(ctx, 0,
                PAD_MAX - PAD_MIN, Math.max(0, padDp() - PAD_MIN + 1));
        padBar.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(android.widget.SeekBar sb, int p, boolean fromUser) {
                int v = p == 0 ? 0 : (PAD_MIN + p - 1);
                padVal.setText(v == 0 ? "自适应" : (v + "dp"));
                draft[2] = v;
                redrawPreview.run();
            }
            @Override public void onStartTrackingTouch(android.widget.SeekBar sb) {}
            @Override public void onStopTrackingTouch(android.widget.SeekBar sb) {
                int p = sb.getProgress();
                draft[2] = p == 0 ? 0 : (PAD_MIN + p - 1);
                save(draft[0], draft[1], draft[2]);
            }
        });
        body.addView(padBar);

        body.addView(note(ctx, "调整后需重新进入聊天页生效。\n"
                + "「跟随宿主 / 自适应」表示不覆盖宿主原有行为。\n"
                + "只对文字气泡生效，图片/视频气泡不受影响。"));

        android.widget.TextView reset = new android.widget.TextView(ctx);
        reset.setText("恢复默认");
        reset.setTextColor(StdUi.ACCENT);
        reset.setTextSize(13f);
        reset.setGravity(android.view.Gravity.CENTER);
        android.graphics.drawable.GradientDrawable rbg =
                new android.graphics.drawable.GradientDrawable();
        rbg.setColor(StdUi.CARD);
        rbg.setCornerRadius(StdUi.dp(ctx, 9));
        reset.setBackground(rbg);
        reset.setPadding(0, StdUi.dp(ctx, 10), 0, StdUi.dp(ctx, 10));
        reset.setClickable(true);
        android.widget.LinearLayout.LayoutParams rlp =
                new android.widget.LinearLayout.LayoutParams(-1, -2);
        rlp.topMargin = StdUi.dp(ctx, 10);
        reset.setLayoutParams(rlp);
        reset.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                draft[0] = WIDTH_DEF;
                draft[1] = TEXT_DEF;
                draft[2] = PAD_DEF;
                save(WIDTH_DEF, TEXT_DEF, PAD_DEF);
                widthBar.setProgress(WIDTH_DEF - WIDTH_MIN);   /* 100% → 满格 */
                textBar.setProgress(0);
                padBar.setProgress(0);
                widthVal.setText(WIDTH_DEF + "%");
                textVal.setText("跟随宿主");
                padVal.setText("自适应");
                redrawPreview.run();
                Kernel.toast(ctx, "已恢复默认");
            }
        });
        body.addView(reset);

        dialog.setContentView(BackNav.wrap(ctx, root, new Runnable() {
            @Override public void run() { dialog.dismiss(); }
        }));
        if (dialog.getWindow() != null) {
            android.view.WindowManager.LayoutParams a = dialog.getWindow().getAttributes();
            a.width = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
            a.height = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
            dialog.getWindow().setAttributes(a);
            dialog.getWindow().setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(StdUi.BG));
        }
        dialog.show();
    }

    /**
     * 构造一个"模拟气泡"用于实时预览。
     *
     * 尽量复刻真实气泡的关键约束：
     *   · 宽度按传入的 widthPct 算（与 UiPatcher 同一个算法）
     *   · 字号/内边距用传入的草稿值，未设置时给与真实气泡接近的默认值
     *   · 自己消息靠右，对方靠左
     *
     * @param self     true = 自己发送（右气泡）
     * @param widthPct 气泡宽度百分比（草稿值）
     * @param textSp   文字字号，0 = 跟随宿主
     * @param padDp    内边距，0 = 自适应
     */
    private static View buildDemoBubble(Context ctx, String text, boolean self,
                                        int widthPct, int textSp, int padDp) {
        /* 外层：控制靠左/靠右 */
        android.widget.LinearLayout outer = new android.widget.LinearLayout(ctx);
        outer.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        outer.setGravity(self ? android.view.Gravity.END
                : android.view.Gravity.START);
        android.widget.LinearLayout.LayoutParams olp =
                new android.widget.LinearLayout.LayoutParams(-1, -2);
        olp.topMargin = StdUi.dp(ctx, 6);
        outer.setLayoutParams(olp);

        /* 气泡本体 */
        android.widget.TextView bubble = new android.widget.TextView(ctx);
        bubble.setText(text);
        bubble.setTextColor(0xFFF2F3F5);
        bubble.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP,
                textSp > 0 ? textSp : 14f);
        bubble.setLineSpacing(0, 1.15f);

        /* 背景：优先用当前主题的真实气泡素材，没有才退回模拟色块 */
        android.graphics.drawable.Drawable realBubble = null;
        try {
            realBubble = com.tencent.qqlitepro.bubble.BubbleTheme
                    .getBubble(ctx, self ? 1 : 0);
        } catch (Throwable ignored) {
        }
        if (realBubble != null) {
            /*
             * ===== 用真实气泡渲染预览（需求）=====
             *
             * 用户已在「气泡商店」装了主题时，预览必须显示**那个主题**，
             * 否则调宽度/字号时看到的还是色块，与聊天里的实际效果对不上。
             *
             * 九宫格气泡直接当背景用：
             *   尖角侧留 11dp、圆角侧留 5dp、上下各 6dp
             * 这与 UiPatcher.applyBubbleLayout 的取值一致，
             * 所以预览的留白比例与真实气泡相同。
             */
            bubble.setBackground(realBubble);
            int padTip = StdUi.dp(ctx, 11);
            int padSide = StdUi.dp(ctx, 5);
            int padV = StdUi.dp(ctx, 6);
            int userPad = padDp > 0 ? StdUi.dp(ctx, padDp) : 0;
            if (userPad > 0) {
                bubble.setPadding(userPad, userPad, userPad, userPad);
            } else if (self) {
                /* 自己：右尖角 */
                bubble.setPadding(padSide, padV, padTip, padV);
            } else {
                /* 对方：左尖角 */
                bubble.setPadding(padTip, padV, padSide, padV);
            }
            /* 主题可能带指定文字颜色 */
            try {
                int tc = com.tencent.qqlitepro.bubble.BubbleTheme.getTextColor(ctx);
                if (tc != 0) {
                    bubble.setTextColor(tc);
                }
            } catch (Throwable ignored) {
            }
        } else {
            /* 没装主题：用与宿主一致的深灰/蓝色块做占位 */
            android.graphics.drawable.GradientDrawable bg =
                    new android.graphics.drawable.GradientDrawable();
            bg.setColor(self ? 0xFF2E6BD6 : 0xFF2A2D31);
            float[] radii;
            int r = StdUi.dp(ctx, 8);
            int tip = StdUi.dp(ctx, 2);
            if (self) {
                /* 右尖角 */
                radii = new float[]{r, r, tip, tip, r, r, r, r};
            } else {
                /* 左尖角 */
                radii = new float[]{tip, tip, r, r, r, r, r, r};
            }
            bg.setCornerRadii(radii);
            bubble.setBackground(bg);
        }

        /* 宽度上限：用同一套算法，额外代入草稿的 widthPct */
        int maxW = maxTextWidthFor(ctx, self, widthPct);
        if (maxW > 0) {
            bubble.setMaxWidth(maxW);
        }

        outer.addView(bubble, new android.widget.LinearLayout.LayoutParams(
                -2, -2));
        return outer;
    }

    /**
     * 与 {@link #maxTextWidth} 相同的算法，但允许代入草稿宽度。
     *
     * 预览需要这个重载：滑块还没保存时 Cfg 里仍是旧值，
     * 直接调 maxTextWidth 会拿到旧宽度，预览就不跟手了。
     */
    private static int maxTextWidthFor(Context ctx, boolean self, int widthPct) {
        try {
            int screenW = ctx.getResources().getDisplayMetrics().widthPixels;
            int w = screenW * widthPct / 100;
            w -= StdUi.dp(ctx, 44);   /* 头像 + 间距 */
            w -= StdUi.dp(ctx, 17);   /* 九宫格安全区 */
            w -= StdUi.dp(ctx, 4);    /* 余量 */
            if (self) {
                w -= StdUi.dp(ctx, 6); /* 自己消息的额外预扣 */
            }
            return Math.max(StdUi.dp(ctx, 40), w);
        } catch (Throwable t) {
            return 0;
        }
    }

    private static android.widget.TextView valueText(Context ctx, String s) {
        android.widget.TextView t = new android.widget.TextView(ctx);
        t.setText(s);
        t.setTextColor(StdUi.ACCENT);
        t.setTextSize(13f);
        t.setPadding(0, StdUi.dp(ctx, 2), 0, StdUi.dp(ctx, 2));
        return t;
    }

    private static android.widget.SeekBar seek(Context ctx, int min, int max, int val) {
        android.widget.SeekBar sb = new android.widget.SeekBar(ctx);
        sb.setMax(Math.max(1, max - min));
        int p = val - min;
        if (p < 0) p = 0;
        if (p > max - min) p = max - min;
        sb.setProgress(p);
        return sb;
    }

    private static android.widget.TextView note(Context ctx, String s) {
        android.widget.TextView t = new android.widget.TextView(ctx);
        t.setText(s);
        t.setTextColor(StdUi.HINT);
        t.setTextSize(10f);
        t.setLineSpacing(0, 1.25f);
        t.setPadding(0, StdUi.dp(ctx, 8), 0, 0);
        return t;
    }
}
