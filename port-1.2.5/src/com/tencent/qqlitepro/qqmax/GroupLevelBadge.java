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
 * Data: ServerLevel ONLY — the kernel extension interface
 * getMemberExtInfo's server answer for this member (1.2.5
 * server-level rework; the whole multi-source store was deleted
 * on lan's order). The server has not returned a level -> NO
 * badge (never a local value, never a fake LV0). The badge
 * appears from the next bound message once the answer lands;
 * history cells that are not re-bound keep their old text
 * (stated in the report).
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
                    protected void beforeHookedMethod(MethodHookParam param) {
                        onGroupSeen(param.args[1]);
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
    }

    /** Called from the bindAvatar after-hook (EntryHooks): records
     *  which group is being bound, so lookups know whose server
     *  answers apply. */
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
        } catch (Throwable ignored) {}
    }

    private static Object transform(Object memberInfo, Object result) {
        if (memberInfo == null || !(result instanceof CharSequence)) return null;
        if (!enabled()) return null;
        CharSequence cs = (CharSequence) result;
        String text = cs.toString();
        if (text.length() == 0) return null;
        if (hasLvTag(text)) return null; // momoi's fused tag already has LV

        String uid = strOf(memberInfo, "uid");
        long uin = Refl.getLong(memberInfo, "uin", 0);
        long group = activeGroup;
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
            // Teach the server-level cache this member's
            // uid<->uin pair, then read the server's answer —
            // the ONLY value this badge may show.
            ServerLevel.noteIdentity(group, uid, uin);
            ServerLevel.Item it = ServerLevel.itemFor(group, uid, uin);
            if (it != null && it.level > 0) {
                level = it.level;
            } else {
                // Not asked yet (or the server returned nothing):
                // ask once for the members seen so far; the badge
                // lands on a later bind if the server answers.
                ServerLevel.ensureFetch(group, null);
            }
        }
        if (level <= 0) {
            // Once per group per process: distinguishes "cache
            // empty (fetch pending / failed)" from "server said
            // nothing" in the log; ServerLevel's own [群等级]
            // lines carry the request/callback facts.
            boolean firstNoData = false;
            if (group > 0) {
                synchronized (REASON_LOGGED) {
                    firstNoData = REASON_LOGGED.add("noData:" + group);
                }
            }
            if (firstNoData) {
                Kernel.log("[群等级] 无徽章原因：group=" + group
                        + " 缓存暂无该成员等级（已触发查询，看后续请求/回调日志）");
            }
            return null; // server has no level -> no badge
        }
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
