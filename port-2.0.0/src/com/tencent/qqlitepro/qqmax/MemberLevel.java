package com.tencent.qqlitepro.qqmax;

import android.content.Context;

/**
 * Long-press "查看群等级" entry point (miuiX round: M2.6
 * CurrentMemberInfo pipeline).
 *
 * Data source: CmiLevel — the 1:1 Java port of M2.6's
 * CurrentMemberInfo confirmation pipeline. The menu label, this
 * dialog and the nameplate badge all read
 * CmiLevel.confirmedLevel(), so the three always agree, exactly
 * as in M2.6 where every surface reads the same confirmed map.
 *
 * Presentation follows M2.6: the confirmed level, the member's
 * special title and (when the ext fetch supplied it) the group
 * point. There is no diagnostic section anymore — M2.6 has none;
 * an unconfirmed member is reported as such, with the LV1
 * candidate state called out while its re-check is in flight.
 */
public final class MemberLevel {
    private MemberLevel() {}

    /** Confirmed level for the menu label; null while the
     *  pipeline has not confirmed one. */
    public static Integer cached(long groupCode, String uid, long uin) {
        int lv = CmiLevel.confirmedLevel(groupCode, uid);
        return lv > 0 ? Integer.valueOf(lv) : null;
    }

    public static void showDetail(final Context ctx, final long groupCode,
                                  final String uid, final long memberUin,
                                  final String fallbackName) {
        if (ctx == null || memberUin <= 0 || uid == null) {
            if (ctx != null) Kernel.toast(ctx, "查询群等级失败：成员信息不完整");
            return;
        }
        CmiLevel.setActiveGroup(groupCode);
        // Fast path: already confirmed — show it at once.
        if (CmiLevel.confirmedLevel(groupCode, uid) > 0) {
            show(ctx, groupCode, uid, memberUin, fallbackName);
            return;
        }
        Kernel.toast(ctx, "正在查询群等级…");
        final java.util.concurrent.atomic.AtomicBoolean shown =
                new java.util.concurrent.atomic.AtomicBoolean(false);
        final Runnable settle = new Runnable() {
            @Override public void run() {
                if (!shown.compareAndSet(false, true)) return;
                show(ctx, groupCode, uid, memberUin, fallbackName);
            }
        };
        CmiLevel.Rec seed = new CmiLevel.Rec();
        seed.uid = uid;
        seed.uin = memberUin;
        seed.group = groupCode;
        CmiLevel.get(groupCode, uid, seed, new CmiLevel.Callback() {
            @Override public void onResult(CmiLevel.Rec rec) {
                // Settle on the first callback that carries a
                // confirmed level; lesser answers keep waiting
                // until the hard timeout below.
                if (rec != null && rec.level > 0
                        && CmiLevel.confirmedLevel(groupCode, uid) > 0) {
                    settle.run();
                }
            }
        });
        // Hard timeout: settle with whatever the pipeline has
        // (or the explicit unconfirmed wording) instead of hanging.
        new android.os.Handler(android.os.Looper.getMainLooper())
                .postDelayed(settle, 12000);
    }

    private static void show(Context ctx, long groupCode, String uid,
                             long uin, String fallbackName) {
        int level = CmiLevel.confirmedLevel(groupCode, uid);
        CmiLevel.Rec rec = CmiLevel.confirmedRec(uid);
        if (rec == null) rec = CmiLevel.bestKnown(uid);
        String uinStr = String.valueOf(uin);
        String nick = rec != null ? firstNonEmpty(rec.card, rec.nick,
                rec.remark) : null;
        String name = firstNonEmpty(nick, fallbackName, uinStr);
        String title = (name != null ? name : "群成员") + " 的群等级";
        StringBuilder sb = new StringBuilder();
        if (level > 0) {
            sb.append("群等级：LV").append(level);
        } else if (CmiLevel.hasLv1Candidate(groupCode, uid)) {
            sb.append("群等级：LV1 待确认（复核中，确认后显示）");
        } else {
            sb.append("群等级：尚未确认（已触发查询，稍后重开可查看）");
        }
        long point = CmiLevel.extPoint(uid);
        if (point >= 0) {
            sb.append("\n群积分：").append(point);
        }
        if (rec != null && rec.title != null && rec.title.length() > 0) {
            sb.append("\n专属头衔：").append(rec.title);
        }
        String nickShown = firstNonEmpty(nick, fallbackName, uinStr);
        sb.append("\n昵称：").append(nickShown != null ? nickShown : "（未知）");
        sb.append("\nQQ：").append(uin);
        Kernel.log("[群等级] 详情 group=" + groupCode + " uin=" + uin
                + " confirmedLevel=" + level);
        DarkConfirm.showInfo(ctx, title, sb.toString());
    }

    /** MemberRole value: 4 = 群主, 3 = 管理员 (momoi / LLOneBot
     *  convention for NT MemberInfo.role). */
    static String roleName(int roleValue) {
        if (roleValue == 4) return "群主";
        if (roleValue == 3) return "管理员";
        return "成员";
    }

    private static String firstNonEmpty(String... values) {
        for (String v : values) {
            if (v != null && v.length() > 0) return v;
        }
        return null;
    }
}
