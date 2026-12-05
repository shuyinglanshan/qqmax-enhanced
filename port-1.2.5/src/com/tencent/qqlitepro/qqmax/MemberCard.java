package com.tencent.qqlitepro.qqmax;

import android.content.Context;

/**
 * Features: rename a group member's card name （群昵称/群名片） and
 * rename one's own card name in the group.
 *
 * Route history: the first version called the host kernel's
 * IKernelGroupService.modifyMemberCardName. On the real device the
 * server rejected it with -10122 "Product does not have permission
 * to access cmd" — the same product wall that blocks the kernel
 * mute command for the watch build. The kernel call has therefore
 * been REMOVED; both renames now go through the web-admin API
 * (WebCard -> qun_info/set_group_card) using the module's existing
 * web-CK stack, exactly like the single-member mute (WebMute).
 * The web endpoint takes QQ numbers (uin), not NT uids, so callers
 * pass the target's uin here.
 *
 * Visibility: for other members the menu item is shown when the
 * signed-in account is owner/admin of the group (module's own
 * QqKernel.isGroupOwnerOrAdmin helper); when the role check cannot
 * be performed the item is still shown and the server decides —
 * its ec/em is toasted verbatim. For oneself the item always shows.
 *
 * Refresh note: the server reply (ec=0) confirms the change was
 * accepted; already-rendered message cells keep the name they were
 * bound with, so the new card name becomes visible on new messages
 * / after re-entering the conversation.
 */
public final class MemberCard {
    private MemberCard() {}

    private static volatile String cachedSelfUid;
    private static volatile long cachedSelfUidAt;

    /** The signed-in account's uid, cached for a minute (bind path is hot). */
    public static String selfUid() {
        long now = System.currentTimeMillis();
        if (cachedSelfUid != null && now - cachedSelfUidAt < 60000L) {
            return cachedSelfUid;
        }
        String uid = Qk.selfUid();
        if (uid != null && uid.length() > 0) {
            cachedSelfUid = uid;
            cachedSelfUidAt = now;
        }
        return uid == null ? "" : uid;
    }

    /** The signed-in account's QQ number, or 0 when unknown. */
    public static long selfUin() {
        try {
            String cur = AccountSwitcher.currentUin();
            if (cur != null && cur.length() > 0) return Long.parseLong(cur.trim());
        } catch (Throwable ignored) {}
        return 0L;
    }

    /** True when the long-pressed record belongs to the signed-in account. */
    public static boolean isSelf(String senderUid, long senderUin) {
        try {
            String self = selfUid();
            if (self.length() > 0 && self.equals(senderUid)) return true;
        } catch (Throwable ignored) {}
        try {
            if (senderUin > 0) {
                String cur = AccountSwitcher.currentUin();
                if (cur != null && cur.equals(String.valueOf(senderUin))) return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    /**
     * Whether the signed-in account is owner/admin of the group.
     * null = the check itself failed (caller should show the item
     * and let the server decide).
     */
    public static Boolean selfIsAdmin(long groupCode) {
        try {
            String self = selfUid();
            if (self.length() == 0) return null;
            return Qk.isOwnerOrAdmin(String.valueOf(groupCode), self);
        } catch (Throwable t) {
            return null;
        }
    }

    /** Input prompt (module's dark input dialog), then the web call. */
    public static void promptRename(final Context ctx, final long groupCode,
                                    final long targetUin, String currentCard,
                                    final boolean self) {
        DarkInput.show(ctx,
                self ? "改我的群昵称" : "修改群昵称",
                self ? "输入你在这个群的新昵称（群名片）" : "输入新的群昵称（群名片）",
                currentCard == null ? "" : currentCard,
                false, false,
                new DarkInput.OnOk() {
                    @Override public void onOk(String text) {
                        String name = text == null ? "" : text.trim();
                        if (name.length() == 0) {
                            Kernel.toast(ctx, "群昵称不能为空");
                            return;
                        }
                        WebCard.setCard(ctx, groupCode, targetUin, name, self);
                    }
                });
    }
}
