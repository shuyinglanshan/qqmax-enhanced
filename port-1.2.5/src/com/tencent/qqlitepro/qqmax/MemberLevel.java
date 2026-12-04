package com.tencent.qqlitepro.qqmax;

import android.content.Context;

/**
 * Long-press "查看群等级" entry point (1.2.5 server-level rework).
 *
 * Single source: ServerLevel — the kernel extension interface
 * getMemberExtInfo asked the server directly. The menu label and
 * this dialog read exactly what the badge (GroupLevelBadge)
 * reads, so all three always show the same number: the server's.
 *
 * Opening the detail re-asks the server once for this member;
 * whatever comes back is shown verbatim (level, and point /
 * special title when the server included them). When the server
 * returns nothing for the member, the dialog says so —
 * 「服务器未返回等级」 — and no local value is ever substituted.
 */
public final class MemberLevel {
    private MemberLevel() {}

    /** Server level for the menu label; null when the server has
     *  not returned one (the menu then shows a neutral label and
     *  the detail fetch resolves it). */
    public static Integer cached(long groupCode, String uid, long uin) {
        return ServerLevel.levelFor(groupCode, uid, uin);
    }

    public static void showDetail(final Context ctx, final long groupCode,
                                  final String uid, final long memberUin,
                                  final String fallbackName) {
        if (ctx == null || memberUin <= 0) {
            if (ctx != null) Kernel.toast(ctx, "查询群等级失败：成员信息不完整");
            return;
        }
        ServerLevel.noteIdentity(groupCode, uid, memberUin);
        // Fast path: the server already answered for this member
        // in this session — show it without another round trip.
        if (ServerLevel.itemFor(groupCode, uid, memberUin) != null) {
            show(ctx, groupCode, uid, memberUin, fallbackName);
            return;
        }
        Kernel.toast(ctx, "正在向服务器查询群等级…");
        final java.util.concurrent.atomic.AtomicBoolean shown =
                new java.util.concurrent.atomic.AtomicBoolean(false);
        final Runnable settle = new Runnable() {
            @Override public void run() {
                if (!shown.compareAndSet(false, true)) return;
                show(ctx, groupCode, uid, memberUin, fallbackName);
            }
        };
        java.util.ArrayList<Long> one = new java.util.ArrayList<Long>();
        one.add(Long.valueOf(memberUin));
        ServerLevel.fetchUins(groupCode, one, settle);
        // Hard timeout: settle with whatever the server gave (or
        // the explicit "not returned" wording) instead of hanging.
        new android.os.Handler(android.os.Looper.getMainLooper())
                .postDelayed(settle, 12000);
    }

    private static void show(Context ctx, long groupCode, String uid,
                             long uin, String fallbackName) {
        ServerLevel.Item it = ServerLevel.itemFor(groupCode, uid, uin);
        String uinStr = String.valueOf(uin);
        String name = firstNonEmpty(it != null ? it.nick : null,
                fallbackName, uinStr);
        String title = (name != null ? name : "群成员") + " 的群等级";
        StringBuilder sb = new StringBuilder();
        if (it != null && it.level > 0) {
            sb.append("群等级：LV").append(it.level);
            if (it.point >= 0) {
                sb.append("\n群积分：").append(it.point);
            }
            if (it.title != null && it.title.length() > 0) {
                sb.append("\n专属头衔：").append(it.title);
            }
        } else {
            sb.append("群等级：服务器未返回等级");
        }
        String nickShown = firstNonEmpty(it != null ? it.nick : null,
                fallbackName, uinStr);
        sb.append("\n昵称：").append(nickShown != null ? nickShown : "（未知）");
        sb.append("\nQQ：").append(uin);
        // trio2: the ext raw answer (or the exact pipeline state)
        // goes into the dialog itself — one screenshot settles
        // what the server returned, no logcat export needed.
        sb.append("\n\n—— 诊断（ext 原始返回）——\n");
        sb.append(ServerLevel.diag(groupCode, uid, uin));
        Kernel.log("[群等级] 详情 group=" + groupCode + " uin=" + uin
                + " level=" + (it != null ? it.level : 0)
                + " point=" + (it != null ? it.point : -1));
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
