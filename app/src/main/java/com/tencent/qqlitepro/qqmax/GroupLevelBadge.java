package com.tencent.qqlitepro.qqmax;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.ReplacementSpan;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

/**
 * Always-on "LV{n}" capsule on group-chat nameplates (1.2.5
 * level-badge rework, lan's core request: 直接显示群等级，像手机 QQ
 * 名牌旁的深蓝胶囊「LV17 汐颜」).
 *
 * Mount point: momoi's own nameplate text composers —
 * GroupAvatarHookKt.oneLineNick(MemberInfo, CharSequence) (set
 * synchronously in bindNick) and twoLineNick(MemberInfo,
 * CharSequence, TextPaint, int) (re-set from a posted layout
 * lambda). Both feed the nick TextView of the ACTUAL displayed
 * AIO cell (the same chain momoi's own levelTagSpan hangs off),
 * so appending to their return value lands on the displayed tree,
 * not on a discarded one (the group-profile M3 lesson).
 *
 * Why momoi's built-in tag never showed for lan: levelTagSpan is
 * gated by momoi Settings.getShowMemberLevel(), a BooleanPref
 * whose default is false (verified in Settings <clinit>), and
 * nothing in the module host turns it on. This class does not
 * fight that pref: if a result already carries an "LV<digit>" tag
 * (momoi's pref on), it is left untouched.
 *
 * PLACEMENT REWORK (title-occlusion fix): the first version of
 * this badge appended a second, independent capsule at the very
 * END of the composed nameplate text. Host-code evidence for why
 * that was wrong: momoi FUSES the member title and the level
 * into ONE capsule segment — levelTagSpan's text is literally
 * "LV{level} {title}" (title = memberSpecialTitle, else 群主 /
 * 管理员 by role), wrapped in a single RadiusBackgroundSpan
 * (a ReplacementSpan) + RelativeSizeSpan. That segment sits at
 * the START of the line (other members, one-line mode), at the
 * END (self, one-line mode), or alone on the SECOND line
 * (two-line mode; only there does momoi pre-ellipsize the name).
 * Appending our capsule after the full, un-truncated card name
 * made three segments compete for the watch's fixed nameplate
 * width, and the title marking ended up squeezed out — exactly
 * what lan reported. The badge now goes where momoi itself
 * puts the level:
 *  - Title segment present: insert "LV{n} " at the segment's
 *    start. momoi sets its tag spans with SPAN_INCLUSIVE_EXCLUSIVE
 *    (0x11, start-inclusive — verified in levelTagSpan smali),
 *    so the insertion is ABSORBED into momoi's own capsule,
 *    reproducing its native fused "LV{n} 群主" rendering with
 *    the per-role colours intact. Absorption is verified at
 *    runtime; if a host build ever stops absorbing, the module
 *    falls back to styling the inserted text with its own
 *    TagSpan at the same spot. Either way the title text and
 *    its spans are fully preserved and the LV sits immediately
 *    before the title — end-truncation can only eat the card
 *    name, never the title or the LV.
 *  - No title segment (plain member): the module's own capsule
 *    goes to the line start (other members) or the line end
 *    (self), mirroring momoi's own placement convention.
 *
 * Data: CmiLevel ONLY — the M2.6 CurrentMemberInfo pipeline
 * port (miuiX round, lan's order to use that repository's
 * implementation): the badge renders confirmedLevel() exactly
 * like M2.6's levelTagSpan does. An unconfirmed member -> NO
 * badge (a bare LV1 stays hidden until the pipeline's re-check
 * confirms it). Chatstyle round: once the pipeline confirms,
 * the badge is also pushed onto the still-visible cell via
 * BADGE_CB / refreshCells, not only on the next bind.
 *
 * Switch: qqlite_settings.json key "show_group_level_badge"
 * (default true), toggled from the module home page row
 * 「群等级徽章」 (HomeRows).
 */
public final class GroupLevelBadge {
    private GroupLevelBadge() {}

    public static final String KEY = "show_group_level_badge";
    private static final int BG = 0xFF2E4BD7; // deep blue capsule, phone-QQ style

    private static boolean installed;
    private static volatile long activeGroup;

    /** 当前活跃群号（0 表示不在群会话）。供 GroupAssistant 判断能否直开原生群助手。 */
    public static long activeGroupPublic() {
        return activeGroup;
    }
    private static volatile ClassLoader hostCl;
    private static volatile String selfUidCache;
    private static final HashMap<String, Boolean> LOGGED =
            new HashMap<String, Boolean>();

    /** "reason" / "reason:group" keys already logged once
     *  (no-badge diagnostics, caps the per-bind spam). */
    private static final HashSet<String> REASON_LOGGED =
            new HashSet<String>();

    public static boolean enabled() {
        return Cfg.getBool(KEY, true);
    }

    public static synchronized void install(final ClassLoader cl) {
        if (installed) return;
        installed = true;
        hostCl = cl;
        try {
            Class<?> kt = Class.forName(
                    "momoi.mod.qqpro.hook.aio_cell.GroupAvatarHookKt", false, cl);
            Class<?> miType = Class.forName(
                    "com.tencent.qqnt.kernel.nativeinterface.MemberInfo", false, cl);

            Method oneLine = kt.getDeclaredMethod("oneLineNick",
                    miType, CharSequence.class);
            oneLine.setAccessible(true);
            XposedBridge.hookMethod(oneLine, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        Object r = transform(param.args[0], param.getResult());
                        if (r != null) param.setResult(r);
                    } catch (Throwable t) {
                        Kernel.log("[群等级] oneLineNick 徽章异常: " + t);
                    }
                }
            });

            Method twoLine = kt.getDeclaredMethod("twoLineNick",
                    miType, CharSequence.class, TextPaint.class, int.class);
            twoLine.setAccessible(true);
            XposedBridge.hookMethod(twoLine, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        Object r = transform(param.args[0], param.getResult());
                        if (r != null) param.setResult(r);
                    } catch (Throwable t) {
                        Kernel.log("[群等级] twoLineNick 徽章异常: " + t);
                    }
                }
            });

            // Track the group being bound so lookups know which
            // group's cache applies; bindNick runs before the
            // composers inside the same bind pass. Best-effort: the
            // bindAvatar hook in EntryHooks also feeds onGroupSeen.
            try {
                Class<?> hookCls = Class.forName(
                        "momoi.mod.qqpro.hook.aio_cell.GroupAvatarHook", false, cl);
                Method bindNick = hookCls.getDeclaredMethod("bindNick",
                        Class.forName("com.tencent.watch.aio_impl.cell.BaseCellWidget", false, cl),
                        Class.forName("com.tencent.qqnt.kernel.nativeinterface.MsgRecord", false, cl),
                        miType);
                bindNick.setAccessible(true);
                XposedBridge.hookMethod(bindNick, new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        onGroupSeen(param.args[1]);
                        registerCell(param.args[0], param.args[2]);
                    }
                });
            } catch (Throwable t) {
                Kernel.log("[群等级] bindNick 追踪 hook 不可用（靠 bindAvatar）: " + t);
            }
            Kernel.log("[群等级] 徽章 hook 已装: oneLineNick/twoLineNick");
        } catch (Throwable t) {
            installed = false;
            Kernel.log("[群等级] 徽章 hook 装载失败: " + t);
        }
    }

    /** Records the group whose conversation page is in front
     *  (trio2: fed by the WatchAIOFragment resume hook in
     *  EntryHooks, so lookups know the group even before any cell
     *  of it binds). */
    public static void noteGroup(long group) {
        if (group <= 0) return;
        if (activeGroup != group) {
            Kernel.log("[群等级] 进入会话 group=" + group);
        }
        activeGroup = group;
        CmiLevel.setActiveGroup(group);
    }

    /**
     * Pipeline callback (chatstyle coverage fix, G2). M2.6 needs
     * no refresh: its member table loads synchronously when the
     * conversation opens, so the first bind already hits. The
     * module's prime is asynchronous, so first binds routinely
     * miss; with the old no-op callback the confirmed level then
     * waited for the user to scroll the cell off and back. Now a
     * confirmation re-composes the nameplate of any still-visible
     * cell registered for that member (see registerCell): the
     * cell's CURRENT text is re-run through composeBadge, guarded
     * by an exact text match so a recycled cell (now showing
     * someone else) is never touched. Any failure disables the
     * refresh after a few strikes; binds keep working as before.
     */
    private static final CmiLevel.Callback BADGE_CB =
            new CmiLevel.Callback() {
                @Override public void onResult(CmiLevel.Rec rec) {
                    if (rec == null || rec.uid == null) return;
                    try {
                        long g = activeGroup;
                        if (g <= 0) return;
                        if (CmiLevel.confirmedLevel(g, rec.uid) <= 0) {
                            return;
                        }
                        refreshCells(rec.uid, g);
                    } catch (Throwable ignored) {}
                }
            };

    private static final android.os.Handler BADGE_MAIN =
            new android.os.Handler(android.os.Looper.getMainLooper());

    private static final class CellRef {
        final java.lang.ref.WeakReference<android.widget.TextView> tv;
        final String plainText;
        final long group;
        CellRef(android.widget.TextView v, String plain, long g) {
            tv = new java.lang.ref.WeakReference<android.widget.TextView>(v);
            plainText = plain;
            group = g;
        }
    }

    private static final HashMap<String, java.util.ArrayList<CellRef>> CELLS =
            new HashMap<String, java.util.ArrayList<CellRef>>();
    private static int refreshErrors;

    /** Registers a bound cell's nameplate view for a possible
     *  post-confirmation refresh. Called from the bindNick
     *  after-hook; the capture is posted briefly because the
     *  two-line composer re-sets the text from a posted lambda
     *  after bindNick returns. Best-effort throughout: any
     *  mismatch simply means no refresh for that cell. */
    static void registerCell(Object widgetObj, Object memberInfo) {
        try {
            if (!(widgetObj instanceof android.view.View)) return;
            if (memberInfo == null || refreshErrors > 5) return;
            final String uid = strOf(memberInfo, "uid");
            if (uid.length() == 0) return;
            final String nick = strOf(memberInfo, "nick");
            final String card = strOf(memberInfo, "cardName");
            final long group = activeGroup;
            final android.view.View widget = (android.view.View) widgetObj;
            widget.postDelayed(new Runnable() {
                @Override public void run() {
                    try {
                        android.widget.TextView tv =
                                findNickView(widget, nick, card);
                        if (tv == null) return;
                        CharSequence t = tv.getText();
                        if (t == null || t.length() == 0) return;
                        String plain = t.toString();
                        if (hasLvTag(plain)) return; // already badged
                        synchronized (CELLS) {
                            int total = 0;
                            for (java.util.ArrayList<CellRef> l
                                    : CELLS.values()) total += l.size();
                            if (total > 400) CELLS.clear();
                            java.util.ArrayList<CellRef> list =
                                    CELLS.get(uid);
                            if (list == null) {
                                list = new java.util.ArrayList<CellRef>();
                                CELLS.put(uid, list);
                            }
                            list.clear(); // one live cell per member
                            list.add(new CellRef(tv, plain, group));
                        }
                    } catch (Throwable ignored) {}
                }
            }, 80L);
        } catch (Throwable ignored) {}
    }

    /** Finds the nameplate TextView inside a bound cell: a short
     *  TextView whose text carries the member's nick or card. */
    private static android.widget.TextView findNickView(
            android.view.View root, String nick, String card) {
        java.util.ArrayList<android.widget.TextView> found =
                new java.util.ArrayList<android.widget.TextView>();
        collectTextViews(root, found);
        android.widget.TextView single = null;
        for (android.widget.TextView tv : found) {
            CharSequence t = tv.getText();
            if (t == null) continue;
            String s = t.toString();
            if (s.length() == 0 || s.length() > 48) continue;
            if (single == null) single = tv; else single = null;
            if ((nick.length() > 0 && s.contains(nick))
                    || (card.length() > 0 && s.contains(card))) {
                return tv;
            }
        }
        // Exactly one short TextView in the cell: it is the
        // nameplate by elimination (message bodies are separate,
        // longer views and were filtered by length above).
        return single;
    }

    private static void collectTextViews(android.view.View v,
            java.util.ArrayList<android.widget.TextView> out) {
        if (v instanceof android.widget.TextView) {
            out.add((android.widget.TextView) v);
        }
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectTextViews(vg.getChildAt(i), out);
            }
        }
    }

    /** Re-composes the nameplate of the registered on-screen
     *  cell for uid after the pipeline confirms its level. */
    private static void refreshCells(final String uid, final long group) {
        BADGE_MAIN.post(new Runnable() {
            @Override public void run() {
                if (refreshErrors > 5) return;
                java.util.ArrayList<CellRef> list;
                synchronized (CELLS) {
                    java.util.ArrayList<CellRef> l = CELLS.get(uid);
                    list = l == null ? null
                            : new java.util.ArrayList<CellRef>(l);
                }
                if (list == null) return;
                int level = CmiLevel.confirmedLevel(group, uid);
                if (level <= 0) return;
                for (CellRef ref : list) {
                    try {
                        if (ref.group != group) continue;
                        android.widget.TextView tv = ref.tv.get();
                        if (tv == null) continue;
                        CharSequence now = tv.getText();
                        if (now == null) continue;
                        // Recycled or since re-bound cells show
                        // different text: never touch them.
                        if (!now.toString().equals(ref.plainText)) {
                            continue;
                        }
                        Object r = composeBadge(uid, group, level, now);
                        if (r != null) {
                            tv.setText((CharSequence) r);
                            Kernel.log("[群等级] 确认后回刷在屏 cell uid="
                                    + uid + " LV" + level);
                        }
                    } catch (Throwable t) {
                        refreshErrors++;
                        if (refreshErrors == 6) {
                            Kernel.log("[群等级] 在屏回刷多次失败，已停用: "
                                    + t);
                        }
                    }
                }
            }
        });
    }

    /** Called from the bindAvatar after-hook (EntryHooks): records
     *  which group is being bound, so lookups know whose server
     *  answers apply. Chatstyle coverage fix (G1): this also
     *  aligns CmiLevel's active group — previously only the
     *  conversation-resume path (noteGroup) did, so when binds
     *  arrived without a preceding resume alignment (or the
     *  resume contact parse failed silently), the badge held the
     *  right group while the pipeline held another, and get()
     *  answered best-known forever without ever queueing the
     *  member. setActiveGroup is a no-op when already aligned. */
    public static void onGroupSeen(Object record) {
        try {
            if (record == null) return;
            if (Refl.getInt(record, "chatType", 0) != 2) return;
            long group = Refl.getLong(record, "peerUin", 0);
            if (group <= 0) return;
            if (activeGroup != group) {
                Kernel.log("[群等级] 绑定群 group=" + group);
            }
            activeGroup = group;
            if (CmiLevel.activeGroup() != group) {
                CmiLevel.setActiveGroup(group);
            }
        } catch (Throwable ignored) {}
    }

    private static Object transform(Object memberInfo, Object result) {
        if (memberInfo == null || !(result instanceof CharSequence)) return null;
        if (!enabled()) return null;
        CharSequence cs = (CharSequence) result;
        String text = cs.toString();
        if (text.length() == 0) return null;

        String uid = strOf(memberInfo, "uid");
        long uin = Refl.getLong(memberInfo, "uin", 0);
        long group = activeGroup;
        if (hasLvTag(text)) {
            // momoi's fused tag already has LV — nothing to draw.
            // Coverage fix (chatstyle round, G9): the seed is fed
            // BEFORE this early return from now on. The old order
            // starved the pipeline for any member whose nameplate
            // text itself contains "LV<digit>" (a card name like
            // "LV3 队长"): the scan cannot tell momoi's tag from
            // the member's own text, and the member was never
            // registered, so no badge could ever appear.
            if (group > 0 && uid.length() > 0) {
                CmiLevel.noteMember(group, CmiLevel.fromHost(memberInfo));
            }
            return null;
        }
        int level = 0;
        if (group <= 0) {
            // No group bind seen yet on this thread's cells:
            // without a group there is no cache to read. Log it
            // once per process so a dead bind-tracking hook is
            // visible instead of silent.
            boolean firstNoGroup;
            synchronized (REASON_LOGGED) {
                firstNoGroup = REASON_LOGGED.add("noGroup");
            }
            if (firstNoGroup) {
                Kernel.log("[群等级] 无徽章原因：尚未追踪到当前群（activeGroup=0）");
            }
        }
        if (group > 0) {
            // M2.6 pipeline (CmiLevel = CurrentMemberInfo port):
            // the badge shows confirmedLevel() and nothing else;
            // an unconfirmed member is handed to the pipeline,
            // whose answer lands on a later bind.
            CmiLevel.Rec seed = CmiLevel.fromHost(memberInfo);
            int confirmed = CmiLevel.confirmedLevel(group, uid);
            if (confirmed > 0) {
                level = confirmed;
            } else {
                CmiLevel.get(group, uid, seed, BADGE_CB);
            }
        }
        if (level <= 0) {
            // Once per group per process: distinguishes "cache
            // empty (fetch pending / failed)" from "server said
            // nothing" in the log; CmiLevel's own [群等级]
            // lines carry the request/callback facts.
            boolean firstNoData = false;
            if (group > 0) {
                synchronized (REASON_LOGGED) {
                    firstNoData = REASON_LOGGED.add("noData:" + group);
                }
            }
            if (firstNoData) {
                Kernel.log("[群等级] 无徽章原因：group=" + group
                        + " 该成员等级尚未确认（CMI 管线处理中，看后续日志）");
            }
            return null; // not confirmed -> no badge (M2.6 semantics)
        }
        return composeBadge(uid, group, level, cs);
    }

    /** The capsule composition itself (shared by the bind-time
     *  transform and the post-confirmation on-screen refresh). */
    private static Object composeBadge(String uid, long group,
                                       int level, CharSequence cs) {
        String label = "LV" + level;

        SpannableStringBuilder sb = new SpannableStringBuilder(cs);
        Object tagSpan = findTagSpan(sb);
        String placement;
        if (tagSpan != null) {
            // Title segment present: fuse the LV into it, exactly
            // like momoi's own "LV{n} {title}" text. Insert at the
            // segment start; momoi's spans are start-inclusive, so
            // its capsule absorbs the LV (verified right after).
            int s0 = sb.getSpanStart(tagSpan);
            sb.insert(s0, label + " ");
            if (sb.getSpanStart(tagSpan) == s0) {
                placement = "fused"; // absorbed into momoi's capsule
            } else {
                // Not absorbed on this host build: style the LV
                // ourselves at the same spot, title untouched.
                sb.setSpan(new TagSpan(label), s0, s0 + label.length(),
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                placement = "beforeTitle";
            }
        } else if (isSelf(uid)) {
            // momoi convention: self tag goes after the name.
            sb.append(" ");
            int start = sb.length();
            sb.append(label);
            sb.setSpan(new TagSpan(label), start, sb.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            placement = "selfEnd";
        } else {
            // momoi convention: others' tag goes before the name.
            sb.insert(0, label + " ");
            sb.setSpan(new TagSpan(label), 0, label.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            placement = "head";
        }
        String key = group + ":" + uid + ":" + level + ":" + placement;
        synchronized (LOGGED) {
            if (LOGGED.size() > 500) LOGGED.clear();
            if (!LOGGED.containsKey(key)) {
                LOGGED.put(key, Boolean.TRUE);
                Kernel.log("[群等级] 徽章 group=" + group + " uid=" + uid
                        + " LV" + level + " pos=" + placement);
            }
        }
        return sb;
    }

    /**
     * Finds momoi's title segment: the range of its
     * RadiusBackgroundSpan (a ReplacementSpan) in the composed
     * nameplate text. That segment carries the 群主 / 管理员 /
     * 专属头衔 text. Falls back to a lone ReplacementSpan whose
     * text is a known title, in case a host build renames the
     * span class. Returns the span object or null.
     */
    private static Object findTagSpan(Spanned spanned) {
        try {
            ReplacementSpan[] spans = spanned.getSpans(0, spanned.length(),
                    ReplacementSpan.class);
            if (spans == null || spans.length == 0) return null;
            Object lone = null;
            for (Object s : spans) {
                if (s == null) continue;
                if ("momoi.mod.qqpro.lib.RadiusBackgroundSpan"
                        .equals(s.getClass().getName())) {
                    return s;
                }
                lone = s;
            }
            if (spans.length == 1 && lone != null) {
                int a = spanned.getSpanStart(lone);
                int b = spanned.getSpanEnd(lone);
                if (a >= 0 && b > a && b <= spanned.length()) {
                    String t = spanned.subSequence(a, b).toString();
                    if (t.equals("群主") || t.equals("管理员")
                            || t.length() <= 12) {
                        return lone;
                    }
                }
            }
            return null;
        } catch (Throwable t) {
            return null;
        }
    }

    /** Mirrors momoi's own self check (SelfContact.peerUid). */
    private static boolean isSelf(String uid) {
        if (uid == null || uid.length() == 0) return false;
        String self = selfUidCache;
        if (self == null) {
            self = "";
            try {
                ClassLoader cl = hostCl;
                if (cl != null) {
                    Class<?> kt = Class.forName(
                            "momoi.mod.qqpro.hook.action.SelfContactKt",
                            false, cl);
                    Object contact = kt.getMethod("getSelfContact")
                            .invoke(null);
                    if (contact != null) {
                        self = strOf(contact, "peerUid");
                    }
                }
            } catch (Throwable ignored) {}
            if (self.length() > 0) selfUidCache = self;
        }
        return self.length() > 0 && self.equals(uid);
    }

    private static String strOf(Object o, String name) {
        try {
            String v = Refl.getString(o, name);
            return v == null ? "" : v;
        } catch (Throwable t) {
            return "";
        }
    }

    private static boolean hasLvTag(String text) {
        for (int i = 0; i + 2 < text.length(); i++) {
            if (text.charAt(i) == 'L' && text.charAt(i + 1) == 'V'
                    && Character.isDigit(text.charAt(i + 2))) {
                return true;
            }
        }
        return false;
    }

    /** Deep-blue rounded capsule with white bold text, drawn as a
     *  ReplacementSpan so it survives the TextView's own layout and
     *  cell recycling (the text is rebuilt on every bind). */
    static final class TagSpan extends ReplacementSpan {
        private final String label;

        TagSpan(String label) { this.label = label; }

        private TextPaint tagPaint(Paint src) {
            TextPaint p = new TextPaint(src);
            p.setTextSize(src.getTextSize() * 0.82f);
            p.setColor(0xFFFFFFFF);
            p.setFakeBoldText(true);
            p.setAntiAlias(true);
            return p;
        }

        private float padX(Paint p) { return p.getTextSize() * 0.5f; }

        @Override
        public int getSize(Paint paint, CharSequence text, int start,
                           int end, Paint.FontMetricsInt fm) {
            TextPaint p = tagPaint(paint);
            if (fm != null) p.getFontMetricsInt(fm);
            return (int) (p.measureText(label) + padX(p) * 2 + 0.5f);
        }

        @Override
        public void draw(Canvas canvas, CharSequence text, int start,
                         int end, float x, int top, int y, int bottom,
                         Paint paint) {
            TextPaint p = tagPaint(paint);
            float w = p.measureText(label) + padX(p) * 2;
            Paint.FontMetrics fm = p.getFontMetrics();
            float padY = p.getTextSize() * 0.14f;
            float rectTop = y + fm.ascent - padY;
            float rectBottom = y + fm.descent + padY;
            Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
            bg.setColor(BG);
            bg.setStyle(Paint.Style.FILL);
            float r = (rectBottom - rectTop) / 2f;
            canvas.drawRoundRect(new RectF(x, rectTop, x + w, rectBottom),
                    r, r, bg);
            canvas.drawText(label, x + padX(p), y, p);
        }
    }
}
