package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * 找群 / 申请加群。
 *
 * ===== 逆向 M2.5 得到的加群能力 =====
 *
 *   IKernelGroupService.reqToJoinGroup(ReqToGroup, IOperateCallback)
 *
 *   ReqToGroup {
 *       long   groupCode      群号
 *       String applyMsg       申请附言
 *       String auth           验证答案（需要验证时）
 *       int    sourceId       来源 id（找群场景填 0 即可）
 *       int    sourceSubId    来源子 id
 *       String token          邀请 token（通过链接加群时用）
 *   }
 *
 *   IKernelGroupService.getJoinGroupNoVerifyFlag(groupCode, callback)
 *     检查该群是否免验证 —— 免验证时直接 reqToJoinGroup 就会成功
 *
 *   IKernelGroupService.getJoinGroupLink(GroupLinkReq, IGetJoinGroupLinkCallback)
 *     取官方加群链接（兜底方案：直接跳网页）
 *
 * ===== 交互 =====
 *
 * 输入群号 → 点「申请加入」→
 *   1) 先 getJoinGroupNoVerifyFlag 看是否免验证
 *   2) 免验证：直接 reqToJoinGroup（附言用默认）
 *   3) 需要验证：展开「验证答案」输入框，填完再提交
 *   4) 都失败：提示可复制群号去手动搜索
 */
public final class FindGroup {

    private FindGroup() {
    }

    public static final String KEY = "find_group";

    public static boolean enabled() {
        try {
            return Cfg.getBool(KEY, true);
        } catch (Throwable t) {
            return true;
        }
    }

    public static void show(final Context ctx) {
        if (!enabled()) {
            Kernel.toast(ctx, "找群功能已在设置中关闭");
            return;
        }
        final android.app.Dialog dialog = new android.app.Dialog(ctx);
        dialog.requestWindowFeature(1);

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(StdUi.BG);

        /* 标题栏 */
        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(StdUi.dp(ctx, 20), StdUi.dp(ctx, 14),
                StdUi.dp(ctx, 12), StdUi.dp(ctx, 8));
        TextView title = new TextView(ctx);
        title.setText("找群 / 申请加群");
        title.setTextColor(StdUi.TITLE);
        title.setTextSize(16f);
        bar.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView close = new TextView(ctx);
        close.setText("关闭");
        close.setTextColor(StdUi.ACCENT);
        close.setTextSize(13f);
        close.setGravity(Gravity.CENTER);
        close.setPadding(StdUi.dp(ctx, 10), StdUi.dp(ctx, 6),
                StdUi.dp(ctx, 10), StdUi.dp(ctx, 6));
        close.setClickable(true);
        close.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        bar.addView(close);
        root.addView(bar);

        ScrollView sv = new ScrollView(ctx);
        sv.setFillViewport(true);
        LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(StdUi.dp(ctx, 20), 0, StdUi.dp(ctx, 20), StdUi.dp(ctx, 16));
        sv.addView(body, new LinearLayout.LayoutParams(-1, -2));
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

        body.addView(note(ctx, "输入群号即可直接申请加入，不需要先搜索。\n"
                + "需要验证的群会要求填写答案。"));

        /* 群号 */
        final EditText groupInput = input(ctx, "群号（纯数字）");
        groupInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        body.addView(groupInput, inputLp(ctx));

        /* 验证答案（默认隐藏） */
        final EditText authInput = input(ctx, "验证答案（如需）");
        authInput.setVisibility(View.GONE);
        body.addView(authInput, inputLp(ctx));

        /* 申请附言 */
        final EditText msgInput = input(ctx, "申请附言（可留空）");
        body.addView(msgInput, inputLp(ctx));

        final TextView status = new TextView(ctx);
        status.setText("");
        status.setTextColor(StdUi.HINT);
        status.setTextSize(11f);
        status.setLineSpacing(0, 1.25f);
        status.setPadding(0, StdUi.dp(ctx, 10), 0, StdUi.dp(ctx, 6));
        body.addView(status);

        final TextView joinBtn = button(ctx, "申请加入", true);
        joinBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String gs = groupInput.getText() == null ? ""
                        : groupInput.getText().toString().trim();
                if (gs.isEmpty()) {
                    status.setText("请先输入群号");
                    return;
                }
                long code;
                try {
                    code = Long.parseLong(gs);
                } catch (Throwable t) {
                    status.setText("群号必须是数字");
                    return;
                }
                String auth = authInput.getText() == null ? ""
                        : authInput.getText().toString().trim();
                String msg = msgInput.getText() == null ? ""
                        : msgInput.getText().toString().trim();
                status.setText("正在检查是否免验证…");
                new Thread(new Runnable() {
                    @Override public void run() {
                        boolean noVerify = checkNoVerify(code);
                        if (!noVerify && auth.isEmpty()) {
                            post(new Runnable() {
                                @Override public void run() {
                                    authInput.setVisibility(View.VISIBLE);
                                    authInput.requestFocus();
                                    status.setText("该群需要验证，请填写验证答案后再次点「申请加入」");
                                }
                            });
                            return;
                        }
                        post(new Runnable() {
                            @Override public void run() {
                                status.setText("正在提交申请…");
                            }
                        });
                        final String result = requestJoin(code, auth, msg);
                        post(new Runnable() {
                            @Override public void run() {
                                status.setText(result);
                            }
                        });
                    }
                }, "qqmax-joingroup").start();
            }
        });
        body.addView(joinBtn, btnLp(ctx));

        final TextView openBtn = button(ctx, "复制群号", false);
        openBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    String gs = groupInput.getText() == null ? ""
                            : groupInput.getText().toString().trim();
                    if (gs.isEmpty()) {
                        return;
                    }
                    android.content.ClipboardManager cm =
                            (android.content.ClipboardManager) ctx.getSystemService(
                                    Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(android.content.ClipData.newPlainText("group", gs));
                        status.setText("群号已复制，可到宿主里搜索");
                    }
                } catch (Throwable ignored) {
                }
            }
        });
        body.addView(openBtn, btnLp(ctx));

        dialog.setContentView(BackNav.wrap(ctx, root, new Runnable() {
            @Override public void run() { dialog.dismiss(); }
        }));
        if (dialog.getWindow() != null) {
            android.view.WindowManager.LayoutParams a = dialog.getWindow().getAttributes();
            a.width = ViewGroup.LayoutParams.MATCH_PARENT;
            a.height = ViewGroup.LayoutParams.MATCH_PARENT;
            dialog.getWindow().setAttributes(a);
            dialog.getWindow().setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(StdUi.BG));
        }
        dialog.show();
    }

    private static void post(Runnable r) {
        new android.os.Handler(android.os.Looper.getMainLooper()).post(r);
    }

    /** 检查免验证（拿不到结果时保守认为是「需要验证」） */
    private static boolean checkNoVerify(long groupCode) {
        try {
            Object svc = com.tencent.qqlitepro.qqmax.Kernel.nativeGroup();
            if (svc == null) {
                svc = com.tencent.qqlitepro.qqmax.Kernel.sessionGroup();
            }
            if (svc == null) {
                return false;
            }
            Method m = null;
            for (Method mm : svc.getClass().getMethods()) {
                if ("getJoinGroupNoVerifyFlag".equals(mm.getName())) {
                    m = mm;
                    break;
                }
            }
            if (m == null) {
                return false;
            }
            final boolean[] noVerify = new boolean[]{false};
            final java.util.concurrent.CountDownLatch latch =
                    new java.util.concurrent.CountDownLatch(1);
            Class<?> cbCls = m.getParameterTypes()[m.getParameterTypes().length - 1];
            Object cb = java.lang.reflect.Proxy.newProxyInstance(
                    cbCls.getClassLoader(), new Class<?>[]{cbCls},
                    new java.lang.reflect.InvocationHandler() {
                        @Override public Object invoke(Object proxy, Method method, Object[] a) {
                            try {
                                /*
                                 * 回调签名可能是 (int code, long group, boolean noVerify)
                                 * 或 (int code, String msg)，按参数类型找 boolean。
                                 */
                                if (a != null) {
                                    for (Object o : a) {
                                        if (o instanceof Boolean) {
                                            noVerify[0] = ((Boolean) o).booleanValue();
                                            break;
                                        }
                                    }
                                }
                            } catch (Throwable ignored) {
                            }
                            latch.countDown();
                            Class<?> rt = method.getReturnType();
                            if (rt == boolean.class) return Boolean.FALSE;
                            if (rt == int.class) return Integer.valueOf(0);
                            if (rt == long.class) return Long.valueOf(0L);
                            return null;
                        }
                    });
            m.setAccessible(true);
            /* 参数：(groupCode, callback) 或 (groupCode, long, String, callback) */
            Class<?>[] ps = m.getParameterTypes();
            Object[] args = new Object[ps.length];
            for (int i = 0; i < ps.length; i++) {
                if (ps[i] == long.class) args[i] = Long.valueOf(groupCode);
                else if (ps[i] == int.class) args[i] = Integer.valueOf(0);
                else if (ps[i] == cbCls) args[i] = cb;
                else if (ps[i] == String.class) args[i] = "";
                else args[i] = null;
            }
            m.invoke(svc, args);
            latch.await(2, java.util.concurrent.TimeUnit.SECONDS);
            return noVerify[0];
        } catch (Throwable t) {
            Kernel.log("[找群] 检查免验证失败: " + t);
            return false;
        }
    }

    /** 提交加群申请，返回给用户看的结果文本 */
    private static String requestJoin(long groupCode, String auth, String applyMsg) {
        try {
            Object svc = com.tencent.qqlitepro.qqmax.Kernel.nativeGroup();
            if (svc == null) {
                svc = com.tencent.qqlitepro.qqmax.Kernel.sessionGroup();
            }
            if (svc == null) {
                return "内核群服务不可用";
            }
            Class<?> reqCls = HostCl.c(
                    "com.tencent.qqnt.kernel.nativeinterface.ReqToGroup");
            Object req = reqCls.newInstance();
            try {
                de.robv.android.xposed.XposedHelpers.setObjectField(req, "groupCode",
                        Long.valueOf(groupCode));
                de.robv.android.xposed.XposedHelpers.setObjectField(req, "auth",
                        auth == null ? "" : auth);
                de.robv.android.xposed.XposedHelpers.setObjectField(req, "applyMsg",
                        applyMsg == null || applyMsg.isEmpty()
                                ? "申请加入群聊" : applyMsg);
                de.robv.android.xposed.XposedHelpers.setObjectField(req, "sourceId",
                        Integer.valueOf(0));
                de.robv.android.xposed.XposedHelpers.setObjectField(req, "sourceSubId",
                        Integer.valueOf(0));
                de.robv.android.xposed.XposedHelpers.setObjectField(req, "token", "");
            } catch (Throwable t) {
                Kernel.log("[找群] 填充 ReqToGroup 失败: " + t);
            }

            Method m = null;
            for (Method mm : svc.getClass().getMethods()) {
                if ("reqToJoinGroup".equals(mm.getName())
                        && mm.getParameterTypes().length == 2) {
                    m = mm;
                    break;
                }
            }
            if (m == null) {
                return "内核缺少 reqToJoinGroup";
            }
            final int[] code = new int[]{-1};
            final String[] msg = new String[]{""};
            final java.util.concurrent.CountDownLatch latch =
                    new java.util.concurrent.CountDownLatch(1);
            Class<?> cbCls = m.getParameterTypes()[1];
            Object cb = java.lang.reflect.Proxy.newProxyInstance(
                    cbCls.getClassLoader(), new Class<?>[]{cbCls},
                    new java.lang.reflect.InvocationHandler() {
                        @Override public Object invoke(Object proxy, Method method, Object[] a) {
                            try {
                                if (a != null && a.length >= 2
                                        && a[0] instanceof Number) {
                                    code[0] = ((Number) a[0]).intValue();
                                    msg[0] = String.valueOf(a[1]);
                                } else if (a != null && a.length >= 1
                                        && a[0] instanceof Number) {
                                    code[0] = ((Number) a[0]).intValue();
                                }
                            } catch (Throwable ignored) {
                            }
                            latch.countDown();
                            Class<?> rt = method.getReturnType();
                            if (rt == boolean.class) return Boolean.FALSE;
                            if (rt == int.class) return Integer.valueOf(0);
                            if (rt == long.class) return Long.valueOf(0L);
                            return null;
                        }
                    });
            m.setAccessible(true);
            m.invoke(svc, req, cb);
            latch.await(8, java.util.concurrent.TimeUnit.SECONDS);
            Kernel.log("[找群] 申请结果 code=" + code[0] + " msg=" + msg[0]);
            if (code[0] == 0) {
                return "申请已提交，等待管理员审批。\n（可在「群邀请处理」里查看结果）";
            }
            if (code[0] == -1) {
                return "已提交，但未收到内核回执。\n请稍后在群列表里确认。";
            }
            return "申请失败（code=" + code[0] + "）\n" + msg[0];
        } catch (Throwable t) {
            Kernel.log("[找群] 申请异常: " + t);
            return "申请异常：" + t;
        }
    }

    // ---------------------------------------------------------------- UI 辅助

    private static EditText input(Context ctx, String hint) {
        EditText e = new EditText(ctx);
        e.setHint(hint);
        e.setHintTextColor(StdUi.HINT);
        e.setTextColor(StdUi.TITLE);
        e.setTextSize(14f);
        e.setSingleLine(true);
        e.setImeOptions(EditorInfo.IME_ACTION_NEXT);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(StdUi.CARD);
        bg.setCornerRadius(StdUi.dp(ctx, 10));
        e.setBackground(bg);
        e.setPadding(StdUi.dp(ctx, 12), StdUi.dp(ctx, 8),
                StdUi.dp(ctx, 12), StdUi.dp(ctx, 8));
        return e;
    }

    private static LinearLayout.LayoutParams inputLp(Context ctx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = StdUi.dp(ctx, 8);
        return lp;
    }

    private static TextView button(Context ctx, String text, boolean primary) {
        TextView b = new TextView(ctx);
        b.setText(text);
        b.setTextColor(primary ? 0xFFFFFFFF : StdUi.ACCENT);
        b.setTextSize(14f);
        b.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(primary ? StdUi.ACCENT : StdUi.CARD);
        bg.setCornerRadius(StdUi.dp(ctx, 10));
        b.setBackground(bg);
        b.setPadding(0, StdUi.dp(ctx, 11), 0, StdUi.dp(ctx, 11));
        b.setClickable(true);
        return b;
    }

    private static LinearLayout.LayoutParams btnLp(Context ctx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = StdUi.dp(ctx, 10);
        return lp;
    }

    private static TextView note(Context ctx, String s) {
        TextView t = new TextView(ctx);
        t.setText(s);
        t.setTextColor(StdUi.HINT);
        t.setTextSize(11f);
        t.setLineSpacing(0, 1.25f);
        t.setPadding(0, StdUi.dp(ctx, 4), 0, StdUi.dp(ctx, 4));
        return t;
    }
}
