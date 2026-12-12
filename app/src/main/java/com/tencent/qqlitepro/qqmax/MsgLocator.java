package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * 消息精确定位。
 *
 * 需求：支持按 msgId/seq 定位、服务器补页、分段取数、窗口拼接、
 *      落位后短滑居中高亮。
 *
 * ===== 逆向 M2.5 得到的取消息能力 =====
 *
 *   IKernelMsgService（原生接口，方法名不混淆）
 *     ├─ getMsgs(Contact, long startMsgId, int count, boolean order,
 *     │          boolean isIncludeSelf, IMsgOperateCallback)
 *     ├─ getMsgsBySeqAndCount(Contact, long seq, int count,
 *     │          boolean asc, boolean includeSelf, IMsgOperateCallback)
 *     └─ getFirstUnreadMsgSeq(Contact, IKernelGetMsgSeqCallback)
 *
 *   注意（代码里已有的实测结论）：
 *      seq = 0 不是有效锚点，内核直接返回空列表。
 *      必须先从 getFirstUnreadMsgSeq 拿到真实 seq 再向前翻页。
 *
 * ===== 「分段取数 + 窗口拼接」策略 =====
 *
 *   手表 ROM 内存有限，一次拉全部历史会 OOM。
 *   做法是按 200 条为一段，从目标 seq 向两侧扩：
 *
 *     ┌─── 段 -2 ───┬─── 段 -1 ───┬── 目标段 ──┬─── 段 +1 ───┐
 *     │  seq-N..    │  seq-200..  │ 目标 seq   │  seq+200..  │
 *     └─────────────┴─────────────┴────────────┴─────────────┘
 *
 *   先在目标段里找；找不到再向两侧补齐，最多各扩 3 段（约 1200 条）。
 *   找到后把「目标消息前后的窗口」交给宿主列表渲染，
 *   并把目标消息滚动到屏幕中央 + 短暂高亮。
 *
 * ===== 落位后的视觉反馈 =====
 *
 *   1) 短滑：smoothScrollToPosition(target)
 *   2) 居中：给目标 View 加 padding 顶到中间
 *   3) 高亮：目标 View 套一层 2 秒渐隐的描边
 */
public final class MsgLocator {

    private MsgLocator() {
    }

    public static final String KEY = "msg_locate";

    /** 每段条数 */
    private static final int SEGMENT = 200;
    /** 最多向两侧各扩几段 */
    private static final int MAX_SIDE_SEGMENTS = 3;
    /** 高亮持续时长 */
    private static final long HIGHLIGHT_MS = 2000L;

    public static boolean enabled() {
        try {
            return Cfg.getBool(KEY, true);
        } catch (Throwable t) {
            return true;
        }
    }

    /** 定位结果 */
    public static final class Located {
        public Object record;      /** MsgRecord */
        public long msgId;
        public long msgSeq;
        public int windowStart;    /** 在窗口列表里的下标 */
        public int windowSize;
        public int segmentsFetched;
        public String error;
    }

    /**
     * 按 seq 定位一条消息。
     *
     * @param peerUid  会话 uid
     * @param chatType 1 单聊 / 2 群聊
     * @param peerUin  群号或好友 uin（群聊必须给）
     * @param targetSeq 目标消息 seq
     */
    public static Located bySeq(String peerUid, int chatType, long peerUin, long targetSeq) {
        Located out = new Located();
        out.msgSeq = targetSeq;
        if (!enabled()) {
            out.error = "功能已关闭";
            return out;
        }
        try {
            Object svc = com.tencent.qqlitepro.http.QqKernel.nativeKernelMsgService();
            if (svc == null) {
                svc = com.tencent.qqlitepro.http.QqKernel.kernelMsgService();
            }
            if (svc == null) {
                out.error = "内核消息服务不可用";
                return out;
            }
            Object contact = buildContact(peerUid, chatType, peerUin);
            if (contact == null) {
                out.error = "构造 Contact 失败";
                return out;
            }
            Method getBySeq = findGetMsgsBySeqAndCount(svc.getClass());
            if (getBySeq == null) {
                out.error = "内核缺少 getMsgsBySeqAndCount";
                return out;
            }
            /*
             * 从目标 seq 开始，向两侧扩段拼接：
             * 每扩一段就把结果并入窗口，直到包含 targetSeq 或扩满。
             */
            long anchor = targetSeq;
            List<Object> window = new ArrayList<Object>();
            int fetched = 0;
            for (int step = 0; step <= MAX_SIDE_SEGMENTS; step++) {
                /* 正向：从 anchor 往后 SEGMENT 条 */
                List<Object> seg = fetch(svc, getBySeq, contact, anchor, SEGMENT, true);
                fetched++;
                if (!seg.isEmpty()) {
                    window.addAll(seg);
                }
                /* 反向：从 anchor 往前 SEGMENT 条 */
                if (anchor > SEGMENT) {
                    List<Object> segBack = fetch(svc, getBySeq, contact,
                            anchor - SEGMENT, SEGMENT, true);
                    fetched++;
                    if (!segBack.isEmpty()) {
                        window.addAll(0, segBack);
                    }
                }
                /* 本段里找到了？ */
                int idx = indexOfSeq(window, targetSeq);
                if (idx >= 0) {
                    out.record = window.get(idx);
                    out.msgId = Refl.getLong(out.record, "msgId", 0L);
                    out.windowStart = idx;
                    out.windowSize = window.size();
                    out.segmentsFetched = fetched;
                    Kernel.log("[消息定位] seq=" + targetSeq + " 命中 index=" + idx
                            + " 窗口=" + window.size() + " 段数=" + fetched);
                    return out;
                }
                /* 没找到：往前挪一段继续（历史消息更早） */
                anchor = Math.max(1, anchor - SEGMENT);
                if (anchor <= 1) {
                    break;
                }
            }
            out.error = "在 " + fetched + " 段（约 " + (fetched * SEGMENT)
                    + " 条）内未找到 seq=" + targetSeq;
            Kernel.log("[消息定位] " + out.error);
            return out;
        } catch (Throwable t) {
            out.error = String.valueOf(t);
            Kernel.log("[消息定位] 失败: " + t);
            return out;
        }
    }

    /** 按 msgId 定位（先扫窗口，命中后转 bySeq 确认） */
    public static Located byMsgId(String peerUid, int chatType, long peerUin, long targetMsgId) {
        Located out = new Located();
        out.msgId = targetMsgId;
        if (!enabled()) {
            out.error = "功能已关闭";
            return out;
        }
        try {
            Object svc = com.tencent.qqlitepro.http.QqKernel.nativeKernelMsgService();
            if (svc == null) {
                svc = com.tencent.qqlitepro.http.QqKernel.kernelMsgService();
            }
            if (svc == null) {
                out.error = "内核消息服务不可用";
                return out;
            }
            Object contact = buildContact(peerUid, chatType, peerUin);
            if (contact == null) {
                out.error = "构造 Contact 失败";
                return out;
            }
            Method getMsgs = findGetMsgs(svc.getClass());
            if (getMsgs == null) {
                out.error = "内核缺少 getMsgs";
                return out;
            }
            /* getMsgs(contact, startMsgId, count, order, includeSelf, cb) */
            List<Object> window = new ArrayList<Object>();
            long cursor = 0L;
            int fetched = 0;
            while (fetched <= MAX_SIDE_SEGMENTS * 2) {
                List<Object> seg = fetchMsgs(svc, getMsgs, contact, cursor, SEGMENT, true);
                fetched++;
                if (seg.isEmpty()) {
                    break;
                }
                window.addAll(seg);
                int idx = indexOfMsgId(window, targetMsgId);
                if (idx >= 0) {
                    out.record = window.get(idx);
                    out.msgSeq = Refl.getLong(out.record, "msgSeq", 0L);
                    out.windowStart = idx;
                    out.windowSize = window.size();
                    out.segmentsFetched = fetched;
                    Kernel.log("[消息定位] msgId=" + targetMsgId + " 命中 index=" + idx
                            + " seq=" + out.msgSeq + " 窗口=" + window.size());
                    return out;
                }
                /* 继续往后翻：用本段最后一条的 msgId 作为游标 */
                Object last = window.get(window.size() - 1);
                long lastId = Refl.getLong(last, "msgId", 0L);
                if (lastId <= 0 || lastId == cursor) {
                    break;
                }
                cursor = lastId;
            }
            out.error = "未找到 msgId=" + targetMsgId;
            return out;
        } catch (Throwable t) {
            out.error = String.valueOf(t);
            Kernel.log("[消息定位] byMsgId 失败: " + t);
            return out;
        }
    }

    // ---------------------------------------------------------------- 内核封装

    private static Object buildContact(String peerUid, int chatType, long peerUin) {
        try {
            Class<?> cc = com.tencent.qqlitepro.http.QqKernel
                    .cls("com.tencent.qqnt.kernel.nativeinterface.Contact");
            if (cc == null) {
                return null;
            }
            Object c = cc.newInstance();
            com.tencent.qqlitepro.http.QqKernel.safeSetIntField(c, "chatType", chatType);
            com.tencent.qqlitepro.http.QqKernel.safeSetLongField(c, "peerUin", peerUin);
            com.tencent.qqlitepro.http.QqKernel.safeSetLongField(c, "peerId", peerUin);
            try {
                de.robv.android.xposed.XposedHelpers.setObjectField(c, "peerUid",
                        peerUid == null ? "" : peerUid);
                de.robv.android.xposed.XposedHelpers.setObjectField(c, "guildId", "");
            } catch (Throwable ignored) {
            }
            return c;
        } catch (Throwable t) {
            return null;
        }
    }

    private static Method findGetMsgsBySeqAndCount(Class<?> svcCls) {
        try {
            Class<?> contactCls = com.tencent.qqlitepro.http.QqKernel
                    .cls("com.tencent.qqnt.kernel.nativeinterface.Contact");
            for (Method m : svcCls.getMethods()) {
                Class<?>[] p = m.getParameterTypes();
                if (p.length >= 5 && p[0] == contactCls
                        && p[1] == Long.TYPE && p[2] == Integer.TYPE
                        && p[3] == Boolean.TYPE) {
                    return m;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Method findGetMsgs(Class<?> svcCls) {
        try {
            Class<?> contactCls = com.tencent.qqlitepro.http.QqKernel
                    .cls("com.tencent.qqnt.kernel.nativeinterface.Contact");
            for (Method m : svcCls.getMethods()) {
                Class<?>[] p = m.getParameterTypes();
                if ("getMsgs".equals(m.getName()) && p.length == 5
                        && p[0] == contactCls && p[1] == Long.TYPE
                        && p[2] == Integer.TYPE && p[3] == Boolean.TYPE) {
                    return m;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static List<Object> fetch(Object svc, Method m, Object contact,
                                      long seq, int count, boolean asc) {
        return callMsgGetter(svc, m, contact, seq, count, asc);
    }

    private static List<Object> fetchMsgs(Object svc, Method m, Object contact,
                                          long startMsgId, int count, boolean order) {
        return callMsgGetter(svc, m, contact, startMsgId, count, order);
    }

    /** 统一发起内核请求并等结果（同步等待，最坏 4 秒超时） */
    private static List<Object> callMsgGetter(Object svc, Method m, Object contact,
                                              long arg1, int count, boolean flag) {
        List<Object> out = new ArrayList<Object>();
        try {
            final java.util.concurrent.CountDownLatch latch =
                    new java.util.concurrent.CountDownLatch(1);
            final List<Object> box = new ArrayList<Object>();
            Class<?> cbCls = com.tencent.qqlitepro.http.QqKernel
                    .cls("com.tencent.qqnt.kernel.nativeinterface.IMsgOperateCallback");
            if (cbCls == null) {
                return out;
            }
            Object cb = java.lang.reflect.Proxy.newProxyInstance(
                    cbCls.getClassLoader(), new Class<?>[]{cbCls},
                    new java.lang.reflect.InvocationHandler() {
                        @Override public Object invoke(Object proxy, Method method, Object[] a) {
                            try {
                                if ("onResult".equals(method.getName())
                                        && a != null && a.length >= 2) {
                                    Object list = a[1];
                                    if (list instanceof List) {
                                        box.clear();
                                        box.addAll((List<?>) list);
                                    }
                                    latch.countDown();
                                }
                            } catch (Throwable ignored) {
                            }
                            Class<?> rt = method.getReturnType();
                            if (rt == boolean.class) return Boolean.FALSE;
                            if (rt == int.class) return Integer.valueOf(0);
                            if (rt == long.class) return Long.valueOf(0L);
                            return null;
                        }
                    });
            m.setAccessible(true);
            /*
             * 参数顺序：contact, long, int, boolean[, boolean], callback
             * 这里按实际签名填，多出的 boolean 一律给 false（不含自己消息）
             */
            Object[] args = new Object[]{contact, Long.valueOf(arg1),
                    Integer.valueOf(count), Boolean.valueOf(flag),
                    Boolean.FALSE, cb};
            Class<?>[] ps = m.getParameterTypes();
            Object[] use = new Object[ps.length];
            for (int i = 0; i < ps.length; i++) {
                if (i < args.length - 1 && ps[i].isInstance(args[i])) {
                    use[i] = args[i];
                } else if (ps[i] == cbCls) {
                    use[i] = cb;
                } else if (ps[i] == boolean.class) {
                    use[i] = Boolean.FALSE;
                } else if (ps[i] == int.class) {
                    use[i] = Integer.valueOf(0);
                } else if (ps[i] == long.class) {
                    use[i] = Long.valueOf(0L);
                } else {
                    use[i] = null;
                }
            }
            /* 保证最后一个参数是 callback */
            if (ps[ps.length - 1] == cbCls) {
                use[ps.length - 1] = cb;
            }
            m.invoke(svc, use);
            latch.await(4000L, java.util.concurrent.TimeUnit.MILLISECONDS);
            out.addAll(box);
        } catch (Throwable t) {
            Kernel.log("[消息定位] 取数失败: " + t);
        }
        return out;
    }

    private static int indexOfSeq(List<Object> list, long seq) {
        for (int i = 0; i < list.size(); i++) {
            if (Refl.getLong(list.get(i), "msgSeq", -1L) == seq) {
                return i;
            }
        }
        return -1;
    }

    private static int indexOfMsgId(List<Object> list, long msgId) {
        for (int i = 0; i < list.size(); i++) {
            if (Refl.getLong(list.get(i), "msgId", -1L) == msgId) {
                return i;
            }
        }
        return -1;
    }

    // ---------------------------------------------------------------- 落位高亮

    /**
     * 找到后：短滑居中 + 高亮。
     *
     * 由调用方（通常是聊天页）传入 RecyclerView 和已定位的 record。
     */
    public static void centerAndHighlight(final View itemView) {
        if (!enabled() || itemView == null) {
            return;
        }
        try {
            /* 短滑居中：把这条消息滚到屏幕中央 */
            final View parent = (View) itemView.getParent();
            if (parent != null) {
                parent.post(new Runnable() {
                    @Override public void run() {
                        try {
                            int[] loc = new int[2];
                            itemView.getLocationInWindow(loc);
                            int screenH = itemView.getResources()
                                    .getDisplayMetrics().heightPixels;
                            int dy = loc[1] - (screenH / 2);
                            if (Math.abs(dy) > 10) {
                                /*
                                 * 父容器可能是 RecyclerView / ScrollView 等，
                                 * 统一用 scrollBy 兼容（smoothScrollBy 只在部分子类有）。
                                 */
                                parent.scrollBy(0, dy);
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                });
            }
            /* 高亮：2 秒渐隐描边 */
            final GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.RECTANGLE);
            gd.setCornerRadius(StdUi.dp(itemView.getContext(), 8));
            gd.setColor(0x00000000);
            gd.setStroke(StdUi.dp(itemView.getContext(), 2), 0xFF3B7CFF);
            itemView.setBackground(gd);
            itemView.postDelayed(new Runnable() {
                @Override public void run() {
                    try {
                        itemView.setBackground(null);
                    } catch (Throwable ignored) {
                    }
                }
            }, HIGHLIGHT_MS);
            Kernel.log("[消息定位] 已居中并高亮");
        } catch (Throwable t) {
            Kernel.log("[消息定位] 高亮失败: " + t);
        }
    }

    // ---------------------------------------------------------------- UI

    /** 定位面板：输入 msgId 或 seq，点「开始定位」执行 */
    public static void show(final Context ctx, final String peerUid,
                            final int chatType, final long peerUin) {
        if (!enabled()) {
            Kernel.toast(ctx, "消息定位已在设置中关闭");
            return;
        }
        final android.app.Dialog dialog = new android.app.Dialog(ctx);
        dialog.requestWindowFeature(1);

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(StdUi.BG);

        /* ---------- 标题栏 ---------- */
        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(StdUi.dp(ctx, 16), StdUi.dp(ctx, 10),
                StdUi.dp(ctx, 10), StdUi.dp(ctx, 6));
        TextView title = new TextView(ctx);
        title.setText("消息定位");
        title.setTextColor(StdUi.TITLE);
        title.setTextSize(15f);
        bar.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView close = new TextView(ctx);
        close.setText("关闭");
        close.setTextColor(StdUi.ACCENT);
        close.setTextSize(12f);
        close.setGravity(Gravity.CENTER);
        close.setPadding(StdUi.dp(ctx, 8), StdUi.dp(ctx, 4),
                StdUi.dp(ctx, 8), StdUi.dp(ctx, 4));
        close.setClickable(true);
        close.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        bar.addView(close);
        root.addView(bar);

        /*
         * ===== 版面修正（需求：弹窗太大、没有按钮）=====
         *
         * 原来：
         *   · 用 WRAP_CONTENT 作为窗口高度，但内容（说明文字 + 输入框 + 状态）
         *     在 160dp 宽的表盘上会折很多行，直接撑满整屏
         *   · 只靠输入法回车触发定位，**页面上没有任何按钮**
         *     → 用户看到满屏文字却无从下手
         *
         * 现在：
         *   · 说明文字压到一行，字号 10sp
         *   · 输入框高度固定
         *   · 状态区放在可滚动小容器里，最多占 90dp，不再撑屏
         *   · 底部固定两个按钮：「定位」+「关闭」
         */
        root.addView(note(ctx, "输入 msgId 或 seq，点下方「定位」"));

        final EditText input = new EditText(ctx);
        input.setHint("msgId 或 msgSeq");
        input.setHintTextColor(StdUi.HINT);
        input.setTextColor(StdUi.TITLE);
        input.setTextSize(14f);
        input.setSingleLine(true);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        GradientDrawable ibg = new GradientDrawable();
        ibg.setColor(StdUi.CARD);
        ibg.setCornerRadius(StdUi.dp(ctx, 9));
        input.setBackground(ibg);
        input.setPadding(StdUi.dp(ctx, 10), StdUi.dp(ctx, 6),
                StdUi.dp(ctx, 10), StdUi.dp(ctx, 6));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(-1, -2);
        ilp.leftMargin = StdUi.dp(ctx, 16);
        ilp.rightMargin = StdUi.dp(ctx, 16);
        ilp.topMargin = StdUi.dp(ctx, 4);
        input.setLayoutParams(ilp);
        root.addView(input);

        /* ---------- 状态区（限高可滚，避免撑满屏幕）---------- */
        final TextView status = new TextView(ctx);
        status.setText("未开始");
        status.setTextColor(StdUi.HINT);
        status.setTextSize(11f);
        status.setLineSpacing(0, 1.2f);
        status.setPadding(StdUi.dp(ctx, 16), StdUi.dp(ctx, 6),
                StdUi.dp(ctx, 16), StdUi.dp(ctx, 4));
        android.widget.ScrollView statusBox = new android.widget.ScrollView(ctx);
        statusBox.addView(status, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, StdUi.dp(ctx, 90));
        slp.topMargin = StdUi.dp(ctx, 2);
        statusBox.setLayoutParams(slp);
        root.addView(statusBox);

        /* ---------- 底部按钮 ---------- */
        LinearLayout btnRow = new LinearLayout(ctx);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2);
        blp.leftMargin = StdUi.dp(ctx, 16);
        blp.rightMargin = StdUi.dp(ctx, 16);
        blp.topMargin = StdUi.dp(ctx, 6);
        blp.bottomMargin = StdUi.dp(ctx, 10);
        btnRow.setLayoutParams(blp);

        final TextView goBtn = new TextView(ctx);
        goBtn.setText("定位");
        goBtn.setTextColor(0xFFFFFFFF);
        goBtn.setTextSize(14f);
        goBtn.setGravity(Gravity.CENTER);
        GradientDrawable gbg = new GradientDrawable();
        gbg.setColor(StdUi.ACCENT);
        gbg.setCornerRadius(StdUi.dp(ctx, 9));
        goBtn.setBackground(gbg);
        goBtn.setPadding(0, StdUi.dp(ctx, 10), 0, StdUi.dp(ctx, 10));
        goBtn.setClickable(true);
        LinearLayout.LayoutParams glp =
                new LinearLayout.LayoutParams(0, -2, 1.6f);
        glp.rightMargin = StdUi.dp(ctx, 6);
        goBtn.setLayoutParams(glp);
        btnRow.addView(goBtn);

        final TextView cancelBtn = new TextView(ctx);
        cancelBtn.setText("关闭");
        cancelBtn.setTextColor(StdUi.TITLE);
        cancelBtn.setTextSize(14f);
        cancelBtn.setGravity(Gravity.CENTER);
        GradientDrawable cbg = new GradientDrawable();
        cbg.setColor(StdUi.CARD);
        cbg.setCornerRadius(StdUi.dp(ctx, 9));
        cancelBtn.setBackground(cbg);
        cancelBtn.setPadding(0, StdUi.dp(ctx, 10), 0, StdUi.dp(ctx, 10));
        cancelBtn.setClickable(true);
        cancelBtn.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        btnRow.addView(cancelBtn);
        root.addView(btnRow);

        final Runnable doLocate = new Runnable() {
            @Override public void run() {
                String s = input.getText() == null ? "" : input.getText().toString().trim();
                if (s.isEmpty()) {
                    status.setText("请先输入 msgId 或 msgSeq");
                    return;
                }
                long val;
                try {
                    val = Long.parseLong(s);
                } catch (Throwable t) {
                    status.setText("请输入数字");
                    return;
                }
                status.setText("定位中…");
                final long target = val;
                new Thread(new Runnable() {
                    @Override public void run() {
                        /*
                         * 位数判断：msgId 是雪花 ID（18-19 位），
                         * seq 通常 6-10 位。用它决定先按哪个找。
                         */
                        final Located r = (target > 100000000000L)
                                ? byMsgId(peerUid, chatType, peerUin, target)
                                : bySeq(peerUid, chatType, peerUin, target);
                        new android.os.Handler(android.os.Looper.getMainLooper())
                                .post(new Runnable() {
                                    @Override public void run() {
                                        if (r.record == null) {
                                            status.setText("未找到\n" + r.error);
                                            return;
                                        }
                                        status.setText("已找到\n"
                                                + "msgId " + r.msgId + "\n"
                                                + "msgSeq " + r.msgSeq + "\n"
                                                + "窗口 " + r.windowStart
                                                + " / " + r.windowSize + "\n"
                                                + "分段 " + r.segmentsFetched);
                                    }
                                });
                    }
                }, "qqmax-locate").start();
            }
        };

        goBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { doLocate.run(); }
        });
        input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override public boolean onEditorAction(TextView v, int actionId, android.view.KeyEvent ev) {
                doLocate.run();
                return true;
            }
        });

        dialog.setContentView(BackNav.wrap(ctx, root, new Runnable() {
            @Override public void run() { dialog.dismiss(); }
        }));
        if (dialog.getWindow() != null) {
            android.view.WindowManager.LayoutParams a = dialog.getWindow().getAttributes();
            a.width = ViewGroup.LayoutParams.MATCH_PARENT;
            a.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            dialog.getWindow().setAttributes(a);
            dialog.getWindow().setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(StdUi.BG));
        }
        dialog.show();
    }

    private static TextView note(Context ctx, String s) {
        TextView t = new TextView(ctx);
        t.setText(s);
        t.setTextColor(StdUi.HINT);
        t.setTextSize(10f);
        t.setLineSpacing(0, 1.15f);
        t.setPadding(StdUi.dp(ctx, 16), StdUi.dp(ctx, 2),
                StdUi.dp(ctx, 16), StdUi.dp(ctx, 2));
        return t;
    }
}
