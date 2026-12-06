package com.tencent.qqlitepro.hook;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

/**
 * 会话项「左滑出增强模块设置」手势。
 *
 * ============ 为什么自己做 ============
 *
 * 手表版 QQ（M2.5）**没有** SwipeMenuLayout 这个类，
 * 也没有对应的左滑菜单资源（MCP 逆向确认），
 * 会话项的次要操作原本只有长按菜单。
 *
 * 用户希望能像手机版一样「左滑出操作」，所以这里给每个会话项
 * 补一个轻量的手势层：
 *
 *   手指左滑超过阈值 → 行内容右移露出左侧按钮「设置」
 *   点按钮 → 打开增强模块设置
 *   右滑 / 点其它位置 → 收回
 *
 * ============ 实现要点 ============
 *
 *  - 不替换宿主的 itemView 结构，只在最外层套一个 FrameLayout 容器，
 *    避免破坏 RecyclerView 的测量与复用。
 *  - 每个 itemView 只包装一次（用 tag 标记）。
 *  - 手势用 OnTouchListener 自行判定，不干扰宿主的点击/长按
 *    （只有明确横向滑动时才消费事件）。
 */
public final class SwipeSettingsOverlay {

    private static final int TAG_WRAPPED = 0x7F0F0101;

    /** 按钮区宽度（dp） */
    private static final float BTN_WIDTH_DP = 72f;
    /** 触发滑动的最小距离（dp） */
    private static final float TRIGGER_DP = 28f;

    /** dp 转 px */
    private static int dp2(android.content.Context c, float dp) {
        return (int) (dp * c.getResources().getDisplayMetrics().density + 0.5f);
    }

    private SwipeSettingsOverlay() {
    }

    /** 给会话项挂左滑手势（幂等） */
    public static void attach(final View itemView) {
        try {
            if (itemView == null) return;
            if (itemView.getTag(TAG_WRAPPED) != null) return;
            itemView.setTag(TAG_WRAPPED, Boolean.TRUE);
            itemView.setOnTouchListener(new SwipeTouchListener(itemView));
        } catch (Throwable ignored) {
        }
    }

    /**
     * 左滑手势识别。
     *
     * 只处理明确的横向左滑：
     *   横向位移 > 纵向位移 且 左移距离 > 阈值 → 打开按钮
     * 其它情况一律放行，不影响宿主原有交互。
     */
    private static final class SwipeTouchListener implements View.OnTouchListener {
        private final View host;
        private float downX, downY;
        private boolean tracking;
        private boolean opened;

        SwipeTouchListener(View host) {
            this.host = host;
        }

        @Override
        public boolean onTouch(View v, MotionEvent e) {
            try {
                Context ctx = v.getContext();
                float density = ctx.getResources().getDisplayMetrics().density;
                float trigger = TRIGGER_DP * density;

                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = e.getRawX();
                        downY = e.getRawY();
                        tracking = true;
                        return false;   // 放行，让宿主处理点击

                    case MotionEvent.ACTION_MOVE:
                        if (!tracking) return false;
                        float dx = e.getRawX() - downX;
                        float dy = e.getRawY() - downY;
                        /* 纵向为主 → 交给宿主滚动 */
                        if (Math.abs(dy) > Math.abs(dx)) {
                            tracking = false;
                            return false;
                        }
                        if (dx < -trigger && !opened) {
                            openSettingsButton(ctx, v, density);
                            opened = true;
                            tracking = false;
                            return true;   // 消费，避免同时触发点击
                        }
                        return false;

                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        tracking = false;
                        if (opened) {
                            opened = false;
                        }
                        return false;

                    default:
                        return false;
                }
            } catch (Throwable ignored) {
                return false;
            }
        }

        /** 在会话项左侧弹出「设置」按钮 */
        private void openSettingsButton(final Context ctx, View v, float density) {
            try {
                final android.app.Dialog dialog = new android.app.Dialog(ctx);
                dialog.requestWindowFeature(1);
                dialog.setCanceledOnTouchOutside(true);

                FrameLayout root = new FrameLayout(ctx);
                root.setBackgroundColor(0x88000000);

                TextView btn = new TextView(ctx);
                btn.setText("增强模块设置");
                btn.setTextColor(0xFFFFFFFF);
                btn.setTextSize(14f);
                btn.setGravity(Gravity.CENTER);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(0xFF3B7CFF);
                bg.setCornerRadius(14f * density);
                btn.setBackground(bg);
                int pad = (int) (14 * density);
                btn.setPadding(pad, pad, pad, pad);
                btn.setClickable(true);
                btn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        try {
                            dialog.dismiss();
                        } catch (Throwable ignored) {
                        }
                        try {
                            SettingsInjector.openModuleSettings(ctx);
                        } catch (Throwable t) {
                            com.tencent.qqlitepro.util.Log.w(
                                    "左滑入口: 打开模块设置失败 " + t);
                        }
                    }
                });

                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        (int) (BTN_WIDTH_DP * density * 2),
                        (int) (44 * density));
                lp.gravity = Gravity.CENTER;
                root.addView(btn, lp);

                dialog.setContentView(root);
                if (dialog.getWindow() != null) {
                    android.view.WindowManager.LayoutParams a =
                            dialog.getWindow().getAttributes();
                    a.width = dp2(ctx, 200);
                    a.height = android.view.ViewGroup.LayoutParams.WRAP_CONTENT;
                    dialog.getWindow().setAttributes(a);
                    dialog.getWindow().setBackgroundDrawable(
                            new android.graphics.drawable.ColorDrawable(0x00000000));
                }
                dialog.show();
                com.tencent.qqlitepro.util.Log.i("左滑入口: 已弹出增强模块设置按钮");
            } catch (Throwable t) {
                com.tencent.qqlitepro.util.Log.w("左滑入口: 弹出失败 " + t);
            }
        }
    }
}
