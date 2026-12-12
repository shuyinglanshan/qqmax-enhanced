package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * 聊天内搜索（接入内核搜索）。
 *
 * 逆向 M2.5 得到的调用链：
 *   IKernelSearchService.searchMsgWithKeywords(ArrayList, SearchMsgWithKeywordsParams, IOperateCallback)
 *   SearchMsgWithKeywordsParams(int chatType, String peerUid, int searchFields, int pageLimit)
 *   MsgSearchField: CONTENT=0x1, FILENAME=0x2, SENDER=0x4
 *   结果经 IKernelSearchListener.onSearchMsgKeywordsResult(SearchMsgKeywordsResult) 回传
 *   SearchMsgItem: msgRecord / msgId / msgSeq / msgTime / sender* / fieldText / fieldType
 */
public final class MsgSearchPage {

    private MsgSearchPage() {
    }

    public static final String KEY = "chat_search";

    private static final int FIELD_CONTENT = 0x1;
    private static final int FIELD_SENDER = 0x4;
    private static final int PAGE_LIMIT = 30;
    private static final long WAIT_MS = 4000L;

    public static boolean enabled() {
        try {
            return Cfg.getBool(KEY, true);
        } catch (Throwable t) {
            return true;
        }
    }

    public static void show(final Context ctx, final String peerUid, final int chatType) {
        if (!enabled()) {
            Kernel.toast(ctx, "聊天内搜索已在设置中关闭");
            return;
        }
        final android.app.Dialog dialog = new android.app.Dialog(ctx);
        dialog.requestWindowFeature(1);

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(StdUi.BG);

        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(StdUi.dp(ctx, 20), StdUi.dp(ctx, 14), StdUi.dp(ctx, 12), StdUi.dp(ctx, 8));
        TextView title = new TextView(ctx);
        title.setText("搜索聊天记录");
        title.setTextColor(StdUi.TITLE);
        title.setTextSize(16f);
        bar.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView close = new TextView(ctx);
        close.setText("关闭");
        close.setTextColor(StdUi.ACCENT);
        close.setTextSize(13f);
        close.setGravity(Gravity.CENTER);
        close.setPadding(StdUi.dp(ctx, 10), StdUi.dp(ctx, 6), StdUi.dp(ctx, 10), StdUi.dp(ctx, 6));
        close.setClickable(true);
        close.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        bar.addView(close);
        root.addView(bar);

        final EditText input = new EditText(ctx);
        input.setHint("输入关键词（内容或发送者）");
        input.setHintTextColor(StdUi.HINT);
        input.setTextColor(StdUi.TITLE);
        input.setTextSize(14f);
        input.setSingleLine(true);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        GradientDrawable ibg = new GradientDrawable();
        ibg.setColor(StdUi.CARD);
        ibg.setCornerRadius(StdUi.dp(ctx, 10));
        input.setBackground(ibg);
        input.setPadding(StdUi.dp(ctx, 12), StdUi.dp(ctx, 8), StdUi.dp(ctx, 12), StdUi.dp(ctx, 8));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(-1, -2);
        ilp.leftMargin = StdUi.dp(ctx, 20);
        ilp.rightMargin = StdUi.dp(ctx, 20);
        input.setLayoutParams(ilp);
        root.addView(input);

        final TextView status = new TextView(ctx);
        status.setText("");
        status.setTextColor(StdUi.HINT);
        status.setTextSize(11f);
        status.setPadding(StdUi.dp(ctx, 20), StdUi.dp(ctx, 6), StdUi.dp(ctx, 20), StdUi.dp(ctx, 4));
        root.addView(status);

        /*
         * 显式「搜索」按钮。
         *
         * 手表输入法对 IME_ACTION_SEARCH 的响应不可靠 ——
         * 实测按回车并不能触发 onEditorAction，
         * 导致输完关键词没有任何反应。加一个实体按钮最稳。
         */
        final TextView searchBtn = new TextView(ctx);
        searchBtn.setText("搜索");
        searchBtn.setTextColor(0xFFFFFFFF);
        searchBtn.setTextSize(14f);
        searchBtn.setGravity(Gravity.CENTER);
        GradientDrawable sbg = new GradientDrawable();
        sbg.setColor(StdUi.ACCENT);
        sbg.setCornerRadius(StdUi.dp(ctx, 10));
        searchBtn.setBackground(sbg);
        searchBtn.setPadding(0, StdUi.dp(ctx, 10), 0, StdUi.dp(ctx, 10));
        searchBtn.setClickable(true);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
        slp.leftMargin = StdUi.dp(ctx, 20);
        slp.rightMargin = StdUi.dp(ctx, 20);
        slp.topMargin = StdUi.dp(ctx, 8);
        searchBtn.setLayoutParams(slp);
        root.addView(searchBtn);

        final ScrollView sv = new ScrollView(ctx);
        sv.setFillViewport(true);
        final LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(StdUi.dp(ctx, 20), 0, StdUi.dp(ctx, 20), StdUi.dp(ctx, 12));
        sv.addView(body, new LinearLayout.LayoutParams(-1, -2));
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

        dialog.setContentView(BackNav.wrap(ctx, root, new Runnable() {
            @Override public void run() { dialog.dismiss(); }
        }));
        if (dialog.getWindow() != null) {
            android.view.WindowManager.LayoutParams a = dialog.getWindow().getAttributes();
            a.width = ViewGroup.LayoutParams.MATCH_PARENT;
            a.height = ViewGroup.LayoutParams.MATCH_PARENT;
            dialog.getWindow().setAttributes(a);
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(StdUi.BG));
        }
        dialog.show();

        final String[] lastQuery = new String[]{""};
        final int[] pageLimit = new int[]{PAGE_LIMIT};
        final boolean[] loading = new boolean[]{false};

        /*
         * ===== 线程模型（修正 CalledFromWrongThreadException）=====
         *
         * 上一版把整段逻辑塞进一个 Runnable，然后
         *     new Thread(search).start()
         * 丢到后台线程执行 —— 而它里面直接调
         *     body.removeAllViews() / status.setText()
         * 这些都是 View 操作，必须在创建 View 的线程（主线程）执行。
         * 实测崩溃：
         *   ViewRootImpl$CalledFromWrongThreadException:
         *   Only the original thread that created a view hierarchy can touch its views.
         *   at MsgSearchPage$3.run(MsgSearchPage.java:152)
         *
         * 现在严格分层：
         *   runSearch()  —— 主线程：读输入、更新状态、清结果区、发起后台请求
         *   doSearch()   —— 后台线程：只碰内核，绝不碰 View
         *   sink 回调    —— doSearch 内部已 post 回主线程
         */
        final Runnable runSearch = new Runnable() {
            @Override public void run() {
                String q = input.getText() == null ? "" : input.getText().toString().trim();
                if (q.isEmpty()) {
                    body.removeAllViews();
                    status.setText("");
                    pageLimit[0] = PAGE_LIMIT;
                    lastQuery[0] = "";
                    return;
                }
                if (loading[0]) return;
                loading[0] = true;
                lastQuery[0] = q;
                status.setText("搜索中…");
                body.removeAllViews();
                final String query = q;
                new Thread(new Runnable() {
                    @Override public void run() {
                        doSearch(ctx, query, peerUid, chatType, pageLimit[0], new ResultSink() {
                            @Override public void onResult(final List<Object> items,
                                                           final boolean hasMore) {
                                /* doSearch 已把回调 post 到主线程，可安全操作 View */
                                loading[0] = false;
                                render(ctx, body, items, peerUid, chatType, dialog);
                                status.setText(items.isEmpty() ? "没有找到匹配的消息"
                                        : ("共 " + items.size() + " 条"
                                                + (hasMore ? "，继续下滑加载更多" : "")));
                                if (!hasMore) pageLimit[0] = items.size();
                            }
                            @Override public void onError(final String msg) {
                                loading[0] = false;
                                status.setText("搜索失败：" + msg);
                            }
                        });
                    }
                }, "qqmax-msgsearch").start();
            }
        };

        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable e) {
                String cur = e == null ? "" : e.toString().trim();
                if (!cur.equals(lastQuery[0])) pageLimit[0] = PAGE_LIMIT;
            }
        });

        input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override public boolean onEditorAction(TextView v, int actionId, android.view.KeyEvent ev) {
                /* 已在主线程：直接跑，内部自己开后台线程 */
                runSearch.run();
                return true;
            }
        });

        searchBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                runSearch.run();
            }
        });

        sv.setOnScrollChangeListener(new View.OnScrollChangeListener() {
            @Override public void onScrollChange(View v, int sx, int sy, int osx, int osy) {
                try {
                    View child = sv.getChildAt(0);
                    if (child == null) return;
                    if (sv.getScrollY() + sv.getHeight() + StdUi.dp(ctx, 40) >= child.getMeasuredHeight()
                            && lastQuery[0].trim().length() > 0
                            && !loading[0] && pageLimit[0] > 0) {
                        pageLimit[0] += PAGE_LIMIT;
                        runSearch.run();
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    interface ResultSink {
        void onResult(List<Object> items, boolean hasMore);
        void onError(String msg);
    }

    /**
     * 把 sink 回调统一切回主线程。
     *
     * doSearch 运行在后台线程，而 sink 内部会操作 View。
     * 任何直接调用（包括错误分支）都会抛
     * CalledFromWrongThreadException，所以全部走这里。
     */
    private static void postError(final ResultSink sink, final String msg) {
        new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() {
            @Override public void run() {
                try { sink.onError(msg); } catch (Throwable ignored) {}
            }
        });
    }

    private static void doSearch(final Context ctx, final String keyword,
                                 final String peerUid, final int chatType,
                                 final int pageLimit, final ResultSink sink) {
        try {
            final ClassLoader cl = HostCl.get();
            /*
             * ===== 服务获取路径（修正「内核搜索服务不可用」）=====
             *
             * 上一版找的是 com.tencent.qqnt.kernel.api.impl.SearchService，
             * 但那个类是 BaseService 子类、实现的是 **ISearchService**
             * （只有 searchBuddyChatInfo / searchStranger 这类），
             * 根本没有 searchMsgWithKeywords —— 所以永远拿不到、永远报不可用。
             *
             * 正确的目标是原生 IKernelSearchService（方法名不混淆），
             * 获取路径与既有的 nativeKernelMsgService() 完全一致：
             *
             *   KernelServiceUtil.g()  -> IQQNTWrapperSession
             *   session.getSearchService() -> IKernelSearchService
             *
             * 逆向确认：
             *   IQQNTWrapperSession.getSearchService()Lcom/tencent/qqnt/kernel/nativeinterface/IKernelSearchService;
             */
            Object svc = null;
            Class<?> svcCls = null;
            try {
                Object session = kernelSession();
                if (session != null) {
                    Method gs = null;
                    for (Method m : session.getClass().getMethods()) {
                        if ("getSearchService".equals(m.getName())
                                && m.getParameterTypes().length == 0) {
                            gs = m;
                            break;
                        }
                    }
                    if (gs != null) {
                        gs.setAccessible(true);
                        Object v = gs.invoke(session);
                        if (v != null) {
                            svc = v;
                            svcCls = v.getClass();
                        }
                    }
                }
            } catch (Throwable t) {
                Kernel.log("[聊天搜索] 取 session 搜索服务失败: " + t);
            }
            /* 兜底：直接找任何提供 searchMsgWithKeywords 的类 */
            if (svc == null) {
                for (String name : new String[]{
                        "com.tencent.qqnt.kernel.nativeinterface.IKernelSearchServiceProxy",
                        "com.tencent.qqnt.kernel.api.impl.SearchService"}) {
                    try {
                        Class<?> c = HostCl.c(name);
                        Object inst = singleton(c);
                        if (inst != null && hasSearchMsgMethod(c)) {
                            svc = inst;
                            svcCls = c;
                            break;
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            if (svc == null) {
                postError(sink, "内核搜索服务不可用");
                return;
            }
            Kernel.log("[聊天搜索] 服务=" + svcCls.getName());

            Class<?> paramsCls = HostCl.c("com.tencent.qqnt.kernel.nativeinterface.SearchMsgWithKeywordsParams");
            Constructor<?> ctor = paramsCls.getConstructor(int.class, String.class, int.class, int.class);
            Object params = ctor.newInstance(chatType <= 0 ? 1 : chatType,
                    peerUid == null ? "" : peerUid, FIELD_CONTENT | FIELD_SENDER, pageLimit);

            final CountDownLatch latch = new CountDownLatch(1);
            final List<Object> box = new ArrayList<Object>();
            final boolean[] hasMore = new boolean[]{false};

            Class<?> listenerCls = HostCl.c("com.tencent.qqnt.kernel.nativeinterface.IKernelSearchListener");
            Object listener = Proxy.newProxyInstance(cl, new Class<?>[]{listenerCls},
                    new InvocationHandler() {
                        @Override public Object invoke(Object proxy, Method method, Object[] a) {
                            try {
                                if ("onSearchMsgKeywordsResult".equals(method.getName())
                                        && a != null && a.length >= 1 && a[0] != null) {
                                    Object items = Refl.getField(a[0], "resultItems");
                                    if (items instanceof List) {
                                        box.clear();
                                        box.addAll((List<?>) items);
                                    }
                                    Object hm = Refl.getField(a[0], "hasMore");
                                    if (hm instanceof Boolean) hasMore[0] = ((Boolean) hm).booleanValue();
                                    latch.countDown();
                                }
                            } catch (Throwable ignored) {
                            }
                            return defaultValue(method);
                        }
                    });
            try {
                Method add = svcCls.getMethod("addKernelSearchListener", listenerCls);
                add.setAccessible(true);
                add.invoke(svc, listener);
            } catch (Throwable t) {
                Kernel.log("[聊天搜索] 注册监听器失败: " + t);
            }

            ArrayList<String> keywords = new ArrayList<String>();
            keywords.add(keyword);

            final String[] submitErr = new String[]{null};
            Class<?> opCbCls = HostCl.c("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback");
            Object opCb = Proxy.newProxyInstance(cl, new Class<?>[]{opCbCls},
                    new InvocationHandler() {
                        @Override public Object invoke(Object proxy, Method method, Object[] a) {
                            if ("onResult".equals(method.getName())
                                    && a != null && a.length >= 2 && a[0] instanceof Number) {
                                int code = ((Number) a[0]).intValue();
                                if (code != 0) submitErr[0] = String.valueOf(a[1]);
                            }
                            return defaultValue(method);
                        }
                    });

            Method search = null;
            for (Method m : svcCls.getMethods()) {
                if (m.getName().equals("searchMsgWithKeywords")
                        && m.getParameterTypes().length == 3) {
                    search = m;
                    break;
                }
            }
            if (search == null) {
                postError(sink, "内核缺少 searchMsgWithKeywords");
                return;
            }
            search.setAccessible(true);
            search.invoke(svc, keywords, params, opCb);

            latch.await(WAIT_MS, TimeUnit.MILLISECONDS);

            final List<Object> out = new ArrayList<Object>(box);
            final boolean more = hasMore[0];
            final String err = submitErr[0];
            new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() {
                @Override public void run() {
                    try {
                        if (out.isEmpty() && err != null) sink.onError(err);
                        else sink.onResult(out, more);
                    } catch (Throwable ignored) {
                    }
                }
            });
        } catch (Throwable t) {
            Kernel.log("[聊天搜索] 搜索异常: " + t);
            final String msg = String.valueOf(t);
            new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() {
                @Override public void run() {
                    try { sink.onError(msg); } catch (Throwable ignored) {}
                }
            });
        }
    }

    /** 取 IQQNTWrapperSession（与 QqKernel.nativeKernelMsgService 同一路径） */
    private static Object kernelSession() {
        try {
            Class<?> util = HostCl.c("com.tencent.qqnt.msg.KernelServiceUtil");
            for (Method m : util.getDeclaredMethods()) {
                if (!java.lang.reflect.Modifier.isStatic(m.getModifiers())
                        || m.getParameterTypes().length != 0) {
                    continue;
                }
                String rt = m.getReturnType().getName();
                if (rt.contains("Session")) {
                    m.setAccessible(true);
                    Object v = m.invoke(null);
                    if (v != null) {
                        return v;
                    }
                }
            }
        } catch (Throwable t) {
            Kernel.log("[聊天搜索] 取 session 失败: " + t);
        }
        return null;
    }

    /** 该类是否有 searchMsgWithKeywords */
    private static boolean hasSearchMsgMethod(Class<?> c) {
        try {
            for (Method m : c.getMethods()) {
                if ("searchMsgWithKeywords".equals(m.getName())) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static Object singleton(Class<?> c) {
        for (String f : new String[]{"INSTANCE", "a", "Companion"}) {
            try {
                java.lang.reflect.Field fd = c.getDeclaredField(f);
                fd.setAccessible(true);
                Object v = fd.get(null);
                if (v != null && c.isInstance(v)) return v;
            } catch (Throwable ignored) {
            }
        }
        try {
            for (Method m : c.getDeclaredMethods()) {
                if (m.getParameterTypes().length == 0
                        && c.isAssignableFrom(m.getReturnType())
                        && java.lang.reflect.Modifier.isStatic(m.getModifiers())) {
                    m.setAccessible(true);
                    Object v = m.invoke(null);
                    if (v != null && c.isInstance(v)) return v;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Constructor<?> ct = c.getDeclaredConstructor();
            ct.setAccessible(true);
            return ct.newInstance();
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Object defaultValue(Method method) {
        Class<?> rt = method.getReturnType();
        if (rt == boolean.class) return Boolean.FALSE;
        if (rt == int.class) return Integer.valueOf(0);
        if (rt == long.class) return Long.valueOf(0L);
        if (rt == float.class) return Float.valueOf(0f);
        if (rt == double.class) return Double.valueOf(0d);
        if (rt == short.class) return Short.valueOf((short) 0);
        if (rt == byte.class) return Byte.valueOf((byte) 0);
        if (rt == char.class) return Character.valueOf((char) 0);
        return null;
    }

    private static void render(final Context ctx, LinearLayout body, List<Object> items,
                               final String curPeerUid, final int curChatType,
                               final android.app.Dialog dialog) {
        body.removeAllViews();
        if (items == null || items.isEmpty()) return;
        List<Object> byContent = new ArrayList<Object>();
        List<Object> bySender = new ArrayList<Object>();
        for (Object it : items) {
            int ft = Refl.getInt(it, "fieldType", 1);
            if ((ft & FIELD_SENDER) != 0 && (ft & FIELD_CONTENT) == 0) bySender.add(it);
            else byContent.add(it);
        }
        if (!byContent.isEmpty()) {
            body.addView(StdUi.section(ctx, "内容匹配 · " + byContent.size()));
            for (Object it : byContent) body.addView(row(ctx, it, curPeerUid, curChatType, dialog));
        }
        if (!bySender.isEmpty()) {
            body.addView(StdUi.section(ctx, "发送者匹配 · " + bySender.size()));
            for (Object it : bySender) body.addView(row(ctx, it, curPeerUid, curChatType, dialog));
        }
    }

    private static View row(final Context ctx, final Object item,
                            final String curPeerUid, final int curChatType,
                            final android.app.Dialog dialog) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(StdUi.CARD);
        bg.setCornerRadius(StdUi.dp(ctx, 10));
        box.setBackground(bg);
        box.setPadding(StdUi.dp(ctx, 10), StdUi.dp(ctx, 8), StdUi.dp(ctx, 10), StdUi.dp(ctx, 8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = StdUi.dp(ctx, 5);
        box.setLayoutParams(lp);

        LinearLayout head = new LinearLayout(ctx);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);

        String nick = firstNonEmpty(Refl.getString(item, "senderCard"),
                Refl.getString(item, "senderNick"),
                Refl.getString(item, "senderRemark"),
                Refl.getString(item, "senderUid"));
        TextView name = new TextView(ctx);
        name.setText(nick == null || nick.isEmpty() ? "(未知)" : nick);
        name.setTextColor(StdUi.ACCENT);
        name.setTextSize(12f);
        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        head.addView(name, new LinearLayout.LayoutParams(0, -2, 1f));

        long t = Refl.getLong(item, "msgTime", 0L);
        if (t > 0) {
            TextView time = new TextView(ctx);
            long ms = t < 100000000000L ? t * 1000L : t;
            time.setText(new java.text.SimpleDateFormat("MM-dd HH:mm",
                    java.util.Locale.CHINA).format(new java.util.Date(ms)));
            time.setTextColor(StdUi.HINT);
            time.setTextSize(10f);
            head.addView(time);
        }
        box.addView(head);

        String text = Refl.getString(item, "fieldText");
        if (text == null || text.trim().isEmpty()) {
            text = MsgText.extractText(Refl.getField(item, "msgRecord"));
        }
        TextView content = new TextView(ctx);
        content.setText(text == null ? "" : text.trim());
        content.setTextColor(StdUi.TITLE);
        content.setTextSize(13f);
        content.setMaxLines(3);
        content.setEllipsize(android.text.TextUtils.TruncateAt.END);
        content.setPadding(0, StdUi.dp(ctx, 3), 0, 0);
        box.addView(content);

        box.setClickable(true);
        box.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                jumpTo(ctx, item, curPeerUid, curChatType, dialog);
            }
        });
        return box;
    }

    private static void jumpTo(Context ctx, Object item, String curPeerUid,
                               int curChatType, android.app.Dialog dialog) {
        try {
            String uid = curPeerUid;
            int type = curChatType;
            Object rec = Refl.getField(item, "msgRecord");
            if (uid == null || uid.trim().isEmpty()) {
                uid = Refl.getString(rec, "peerUid");
                int ct = Refl.getInt(rec, "chatType", 0);
                if (ct > 0) type = ct;
            }
            if (uid == null || uid.trim().isEmpty()) {
                Kernel.toast(ctx, "无法定位会话");
                return;
            }
            String nick = firstNonEmpty(Refl.getString(rec, "peerName"),
                    Refl.getString(item, "senderNick"), uid);
            long uin = Refl.getLong(rec, "peerUin", 0L);
            Kernel.log("[聊天搜索] 跳到 uid=" + uid + " type=" + type + " uin=" + uin);
            boolean ok = com.tencent.qqlitepro.http.QqKernel.openChatByUid(
                    ctx, uid, nick, type <= 0 ? 1 : type, uin);
            if (ok) dialog.dismiss();
            else Kernel.toast(ctx, "打开会话失败");
        } catch (Throwable t) {
            Kernel.log("[聊天搜索] 跳转失败: " + t);
            Kernel.toast(ctx, "跳转失败：" + t.getMessage());
        }
    }

    private static String firstNonEmpty(String... vals) {
        if (vals == null) return null;
        for (String v : vals) {
            if (v != null && !v.trim().isEmpty()) return v;
        }
        return null;
    }
}
