package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.content.Intent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

/**
 * Conversation search bar — port of M2.6's ChatsSearchBar
 * (miuiX round), core behaviour.
 *
 * M2.6 hooks its host's ChatListFragment view factory and
 * wraps the chat-list root: a search field above the list,
 * typing filters the already-loaded conversations by peer
 * name, tapping a result (or Enter) opens that chat. This
 * host's fragment is com.tencent.qqnt.watch.chat.ui
 * .ChatListFragment; the module hooks every declared method
 * of it that returns a View and takes a ViewGroup (the view
 * factory, whatever its obfuscated name) and installs the
 * same wrap: [search card][results panel][original root].
 * Filtering enumerates the RecyclerView adapter's items
 * reflectively (getItemCount + getItem(int), falling back to
 * a List field) and matches the display-name fields the host
 * items carry (sendName / remark / nickName / peerName /
 * title / name). Opening a chat reuses the host's own
 * MainActivity open-chat intent (same extras as the group
 * assistant's). M2.6's scroll-collapse and back-key polish
 * are not reproduced. Switch: chats_search (default on).
 */
public final class ChatsSearch {
    private ChatsSearch() {}

    public static final String KEY = "chats_search";
    private static final String BAR_TAG = "qqmax125_chats_search";

    public static boolean enabled() {
        try { return Cfg.getBool(KEY, true); }
        catch (Throwable t) { return true; }
    }

    public static void install(ClassLoader cl) {
        try {
            Class<?> cls = HostCl.c(
                    "com.tencent.qqnt.watch.chat.ui.ChatListFragment");
            int hooked = 0;
            for (Method m : cls.getDeclaredMethods()) {
                if (m.getReturnType() != View.class) continue;
                boolean hasGroup = false;
                for (Class<?> p : m.getParameterTypes()) {
                    if (p == ViewGroup.class) hasGroup = true;
                }
                if (!hasGroup) continue;
                m.setAccessible(true);
                XposedBridge.hookMethod(m, new XC_MethodHook() {
                    @Override protected void afterHookedMethod(
                            MethodHookParam p) {
                        try {
                            if (p.getResult() instanceof View) {
                                wrap((View) p.getResult());
                            }
                        } catch (Throwable t) {
                            Kernel.log("[会话搜索] wrap 异常: " + t);
                        }
                    }
                });
                hooked++;
            }
            Kernel.log("[会话搜索] ChatsSearch 已装载 工厂方法=" + hooked);
        } catch (Throwable t) {
            Kernel.log("[会话搜索] install 失败: " + t);
        }
    }

    private static void wrap(final View root) {
        if (!enabled() || root == null) return;
        if (root.findViewWithTag(BAR_TAG) != null) return;
        if (!(root.getParent() instanceof ViewGroup)) return;
        final ViewGroup parent = (ViewGroup) root.getParent();
        final int idx = parent.indexOfChild(root);
        final Context ctx = root.getContext();

        final LinearLayout wrapBox = new LinearLayout(ctx);
        wrapBox.setOrientation(LinearLayout.VERTICAL);
        wrapBox.setTag(BAR_TAG);

        LinearLayout card = M3x.card(ctx);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.setMargins(M3x.dp(ctx, 8), M3x.dp(ctx, 6),
                M3x.dp(ctx, 8), M3x.dp(ctx, 2));
        card.setLayoutParams(cardLp);
        card.setPadding(M3x.dp(ctx, 12), M3x.dp(ctx, 2),
                M3x.dp(ctx, 12), M3x.dp(ctx, 2));

        final EditText input = new EditText(ctx);
        input.setHint("搜索会话");
        input.setHintTextColor(M3x.HINT);
        input.setTextColor(M3x.TEXT);
        input.setTextSize(14f);
        input.setSingleLine(true);
        input.setBackground(null);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        card.addView(input, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        wrapBox.addView(card);

        final LinearLayout results = new LinearLayout(ctx);
        results.setOrientation(LinearLayout.VERTICAL);
        results.setVisibility(View.GONE);
        wrapBox.addView(results);

        parent.removeView(root);
        wrapBox.addView(root, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        parent.addView(wrapBox, idx, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        final List<Object[]> matches = new ArrayList<Object[]>();
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s,
                    int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s,
                    int a, int b, int c) {}
            @Override public void afterTextChanged(Editable e) {
                refresh(ctx, root, results, matches,
                        e == null ? "" : e.toString().trim());
            }
        });
        input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override public boolean onEditorAction(TextView v, int actionId,
                                                    KeyEvent ev) {
                if (!matches.isEmpty()) {
                    openChat(ctx, matches.get(0));
                    input.setText("");
                    return true;
                }
                return false;
            }
        });
        Kernel.log("[会话搜索] 搜索栏已装");
    }

    private static void refresh(final Context ctx, View root,
                                LinearLayout results,
                                final List<Object[]> matches, String q) {
        matches.clear();
        results.removeAllViews();
        if (q.length() == 0) {
            results.setVisibility(View.GONE);
            return;
        }
        View rv = findRecycler(root);
        if (rv == null) {
            results.setVisibility(View.GONE);
            return;
        }
        List<Object> items = adapterItems(rv);
        String needle = q.toLowerCase();
        for (Object it : items) {
            String name = displayName(it);
            if (name == null) continue;
            if (name.toLowerCase().contains(needle)) {
                matches.add(new Object[]{it, name});
                if (matches.size() >= 12) break;
            }
        }
        if (matches.isEmpty()) {
            results.setVisibility(View.GONE);
            return;
        }
        for (final Object[] m : matches) {
            TextView row = M3x.text(ctx, (String) m[1], M3x.TEXT, 14f);
            row.setPadding(M3x.dp(ctx, 20), M3x.dp(ctx, 9),
                    M3x.dp(ctx, 12), M3x.dp(ctx, 9));
            row.setBackground(M3x.rippleBg(M3x.CARD_HIGH, 10, ctx));
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    openChat(ctx, m);
                }
            });
            results.addView(row);
        }
        results.setVisibility(View.VISIBLE);
    }

    private static void openChat(Context ctx, Object[] match) {
        try {
            Object item = match[0];
            int chatType = Refl.getInt(item, "chatType", 0);
            if (chatType == 0) {
                Object ct = Refl.call(item, "getChatType");
                if (ct instanceof Number) chatType = ((Number) ct).intValue();
            }
            String peerUid = Refl.getString(item, "peerUid");
            String peerUin = Refl.getString(item, "peerUin");
            if (peerUid == null) {
                Object v = Refl.call(item, "getPeerUid");
                if (v != null) peerUid = String.valueOf(v);
            }
            if (peerUin == null) {
                Object v = Refl.call(item, "getPeerUin");
                if (v != null) peerUin = String.valueOf(v);
            }
            Intent it = new Intent();
            /*
             * 逆向宿主 AndroidManifest 确认：
             *   - com.tencent.qqlite.MainActivity 不存在（manifest 无此 activity）
             *   - com.tencent.qqnt.watch.mainframe.impl.MAINACTIVITY 不存在
             *   - 正确的是 action com.tencent.qqnt.watch.action.MAINACTIVITY，
             *     挂在 com.tencent.qqnt.watch.app.JumpActivity 上
             */
            it.setClassName(ctx, "com.tencent.qqnt.watch.app.JumpActivity");
            it.setAction("com.tencent.qqnt.watch.action.MAINACTIVITY");
            it.putExtra("open_chatfragment", true);
            it.putExtra("tab_index", 0);
            it.putExtra("entrance", 6);
            if (peerUid != null) it.putExtra("key_peerId", peerUid);
            if (peerUin != null) it.putExtra("key_peerUin", peerUin);
            it.putExtra("key_chat_type", chatType == 0 ? 1 : chatType);
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(it);
        } catch (Throwable t) {
            Kernel.log("[会话搜索] 打开会话失败: " + t);
        }
    }

    private static String displayName(Object item) {
        if (item == null) return null;
        String[] fields = {"sendName", "remark", "nickName",
                "peerName", "title", "name"};
        for (String f : fields) {
            String v = Refl.getString(item, f);
            if (v != null && v.trim().length() > 0) return v;
        }
        String[] getters = {"getSendName", "getRemark",
                "getNickName", "getPeerName", "getTitle"};
        for (String g : getters) {
            Object v = Refl.call(item, g);
            if (v != null && String.valueOf(v).trim().length() > 0) {
                return String.valueOf(v);
            }
        }
        return null;
    }

    private static View findRecycler(View v) {
        if (v.getClass().getName().equals(
                "androidx.recyclerview.widget.RecyclerView")) {
            return v;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                View r = findRecycler(g.getChildAt(i));
                if (r != null) return r;
            }
        }
        return null;
    }

    private static List<Object> adapterItems(View rv) {
        List<Object> out = new ArrayList<Object>();
        try {
            Method ga = rv.getClass().getMethod("getAdapter");
            Object adapter = ga.invoke(rv);
            if (adapter == null) return out;
            Method count = null;
            Method getItem = null;
            Class<?> c = adapter.getClass();
            while (c != null && (count == null || getItem == null)) {
                for (Method m : c.getDeclaredMethods()) {
                    if (m.getName().equals("getItemCount")
                            && m.getParameterTypes().length == 0) {
                        count = m;
                    }
                    if (m.getName().equals("getItem")
                            && m.getParameterTypes().length == 1
                            && m.getParameterTypes()[0] == int.class
                            && m.getReturnType() == Object.class) {
                        getItem = m;
                    }
                }
                c = c.getSuperclass();
            }
            if (count != null && getItem != null) {
                count.setAccessible(true);
                getItem.setAccessible(true);
                int n = ((Number) count.invoke(adapter)).intValue();
                for (int i = 0; i < n && i < 500; i++) {
                    Object it = getItem.invoke(adapter, Integer.valueOf(i));
                    if (it != null) out.add(it);
                }
                return out;
            }
            // Fallback: a List field on the adapter.
            c = adapter.getClass();
            while (c != null) {
                for (Field f : c.getDeclaredFields()) {
                    if (List.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        Object v = f.get(adapter);
                        if (v instanceof List) {
                            out.addAll((List<?>) v);
                            return out;
                        }
                    }
                }
                c = c.getSuperclass();
            }
        } catch (Throwable t) {
            Kernel.log("[会话搜索] 枚举会话失败: " + t);
        }
        return out;
    }
}
