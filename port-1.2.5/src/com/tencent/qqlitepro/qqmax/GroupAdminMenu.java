package com.tencent.qqlitepro.qqmax;

import android.content.Context;
import android.view.View;

import java.lang.reflect.Method;
import java.util.ArrayList;

/**
 * Long-press a group member's nickname/avatar widget: admin actions menu.
 * Module-build version of the built-in GroupAdminMenu — same items and
 * same routes, but the kernel services are reached reflectively
 * (see Kernel) instead of through compile-time host interfaces:
 *  - member mute/unmute: WEB admin API (WebMute) — the kernel's own
 *    setMemberShutUp command is rejected server-side for this product
 *    (-10122), so those items call qun_info/set_group_shutup instead.
 *  - whole-group mute: IKernelGroupService.setGroupShutUp (host's own route)
 *  - kick: IGroupService.kickMember
 * The built-in's extra 「分享群聊」 row is not carried over (it was a
 * xi2.7.1 add-on, not part of the mute feature set).
 * Menu style: the host-style full-screen dark list (StyledMenu).
 */
public final class GroupAdminMenu {

    private static final String[] ITEMS = {
            "禁言 10 分钟", "禁言 1 小时", "禁言 1 天",
            "禁言 7 天", "禁言 30 天", "自定义禁言时长…",
            "解除禁言", "全员禁言", "解除全员禁言", "踢出群聊"
    };
    private static final int[] PRESET_SECONDS = {600, 3600, 86400, 604800, 2592000};
    private static final int[] ITEM_ICONS = {
            android.R.drawable.ic_lock_silent_mode, android.R.drawable.ic_lock_silent_mode,
            android.R.drawable.ic_lock_silent_mode, android.R.drawable.ic_lock_silent_mode,
            android.R.drawable.ic_lock_silent_mode, android.R.drawable.ic_menu_edit,
            android.R.drawable.ic_lock_silent_mode_off, android.R.drawable.ic_lock_lock,
            android.R.drawable.ic_menu_revert, android.R.drawable.ic_menu_close_clear_cancel
    };

    private GroupAdminMenu() {}

    public static void attach(Object widget, Object record) {
        if (widget == null || record == null) return;
        try {
            if (Refl.getInt(record, "chatType", 0) != 2) return;
            String uid = Refl.getString(record, "senderUid");
            long groupCode = Refl.getLong(record, "peerUin", 0L);
            if (uid == null || uid.length() == 0 || groupCode == 0) return;
            long memberUin = Refl.getLong(record, "senderUin", 0L);
            String cardName = Refl.getString(record, "sendMemberName");
            String name = cardName;
            if (name == null || name.length() == 0) name = Refl.getString(record, "sendNickName");
            if (name == null || name.length() == 0) name = uid;
            if (cardName == null) cardName = "";
            boolean self = MemberCard.isSelf(uid, memberUin);
            Object nick = Refl.call(widget, "getNickWidget");
            if (nick instanceof View) {
                View view = (View) nick;
                Cfg.setAppContext(view.getContext());
                view.setLongClickable(true);
                view.setOnLongClickListener(
                        new AdminLongClick(groupCode, uid, memberUin, name, cardName, self));
            }
        } catch (Throwable th) {
            Kernel.log("GroupAdminMenu.attach failed: " + th);
        }
    }

    private static final int KIND_CARD_OTHER = 100;
    private static final int KIND_CARD_SELF = 101;
    private static final int KIND_LEVEL = 102;

    private static final class AdminLongClick implements View.OnLongClickListener {
        private final long groupCode;
        private final String uid;
        private final long memberUin;
        private final String name;
        private final String cardName;
        private final boolean self;

        AdminLongClick(long groupCode, String uid, long memberUin, String name,
                       String cardName, boolean self) {
            this.groupCode = groupCode;
            this.uid = uid;
            this.memberUin = memberUin;
            this.name = name;
            this.cardName = cardName;
            this.self = self;
        }

        @Override
        public boolean onLongClick(View v) {
            final Context context = v.getContext();
            try {
                // Base mute/kick items keep their original kinds
                // (0..9); the card-name item is appended per target:
                //  - self: 「改我的群昵称…」 always (no admin needed)
                //  - others: 「改群昵称…」 when we are owner/admin;
                //    when the local role check cannot be performed
                //    the item still shows and the server decides.
                final ArrayList<String> labels = new ArrayList<String>();
                final ArrayList<Integer> icons = new ArrayList<Integer>();
                final ArrayList<Integer> kinds = new ArrayList<Integer>();
                // Member level (read-only): once fetched, the item
                // shows the level itself; before that it is the
                // entry that fetches and shows the detail dialog.
                Integer lv = MemberLevel.cached(groupCode, uid, memberUin);
                labels.add(lv != null ? ("群等级：LV" + lv.intValue())
                        : "查看群等级…");
                icons.add(Integer.valueOf(android.R.drawable.ic_menu_info_details));
                kinds.add(Integer.valueOf(KIND_LEVEL));
                for (int i = 0; i < ITEMS.length; i++) {
                    labels.add(ITEMS[i]);
                    icons.add(Integer.valueOf(ITEM_ICONS[i]));
                    kinds.add(Integer.valueOf(i));
                }
                if (self) {
                    labels.add("改我的群昵称…");
                    icons.add(Integer.valueOf(android.R.drawable.ic_menu_edit));
                    kinds.add(Integer.valueOf(KIND_CARD_SELF));
                } else {
                    Boolean admin = MemberCard.selfIsAdmin(groupCode);
                    if (admin == null || admin.booleanValue()) {
                        labels.add("改群昵称…");
                        icons.add(Integer.valueOf(android.R.drawable.ic_menu_edit));
                        kinds.add(Integer.valueOf(KIND_CARD_OTHER));
                    }
                }
                String[] itemArr = labels.toArray(new String[labels.size()]);
                int[] iconArr = new int[icons.size()];
                for (int i = 0; i < icons.size(); i++) iconArr[i] = icons.get(i).intValue();
                StyledMenu.show(context, "管理成员：" + name, itemArr, iconArr,
                        new StyledMenu.OnPick() {
                            @Override
                            public void onPick(int which) {
                                if (which < 0 || which >= kinds.size()) return;
                                int kind = kinds.get(which).intValue();
                                if (kind >= 0 && kind < PRESET_SECONDS.length) {
                                    WebMute.mute(context, groupCode, memberUin,
                                            PRESET_SECONDS[kind]);
                                } else if (kind == 5) {
                                    showCustomDuration(context, groupCode, memberUin);
                                } else if (kind == 6) {
                                    WebMute.mute(context, groupCode, memberUin, 0);
                                } else if (kind == 7) {
                                    doGroupShutUp(context, groupCode, true);
                                } else if (kind == 8) {
                                    doGroupShutUp(context, groupCode, false);
                                } else if (kind == 9) {
                                    confirmKick(context, groupCode, uid, name);
                                } else if (kind == KIND_LEVEL) {
                                    MemberLevel.showDetail(context, groupCode,
                                            uid, memberUin, name);
                                } else if (kind == KIND_CARD_OTHER) {
                                    // Web endpoint wants the QQ number,
                                    // not the NT uid.
                                    MemberCard.promptRename(context, groupCode,
                                            memberUin, cardName, false);
                                } else if (kind == KIND_CARD_SELF) {
                                    long selfUin = memberUin > 0 ? memberUin
                                            : MemberCard.selfUin();
                                    MemberCard.promptRename(context, groupCode,
                                            selfUin, cardName, true);
                                }
                            }
                        });
            } catch (Throwable th) {
                Kernel.log("menu failed: " + th);
                Kernel.toast(context, "打开管理菜单失败：" + th.getMessage());
            }
            return true;
        }
    }

    private static void showCustomDuration(final Context ctx, final long groupCode,
                                           final long memberUin) {
        DarkInput.show(ctx, "自定义禁言时长", "输入数字，再选单位", "", false, true,
                new DarkInput.OnOk() {
                    @Override
                    public void onOk(String text) {
                        long value;
                        try {
                            value = Long.parseLong(text.trim());
                        } catch (Throwable t) {
                            Kernel.toast(ctx, "请输入数字");
                            return;
                        }
                        if (value <= 0) {
                            Kernel.toast(ctx, "时长必须大于 0");
                            return;
                        }
                        showUnitPicker(ctx, groupCode, memberUin, value);
                    }
                });
    }

    private static void showUnitPicker(final Context ctx, final long groupCode,
                                       final long memberUin, final long value) {
        StyledMenu.show(ctx, "选择单位（数量：" + value + "）",
                new String[]{"分钟", "小时", "天"},
                new int[]{android.R.drawable.ic_menu_recent_history,
                        android.R.drawable.ic_menu_recent_history,
                        android.R.drawable.ic_menu_recent_history},
                new StyledMenu.OnPick() {
                    @Override
                    public void onPick(int which) {
                        long mult = which == 0 ? 60L : which == 1 ? 3600L : 86400L;
                        long seconds = value * mult;
                        if (seconds > Integer.MAX_VALUE) {
                            Kernel.toast(ctx, "时长太大了");
                            return;
                        }
                        WebMute.mute(ctx, groupCode, memberUin, (int) seconds);
                    }
                });
    }

    static void doGroupShutUp(final Context ctx, long groupCode, final boolean shutUp) {
        try {
            Object svc = Kernel.nativeGroup();
            if (svc == null) {
                Kernel.toast(ctx, "群服务不可用，操作失败");
                return;
            }
            Method m = Kernel.findMethod(svc.getClass(), "setGroupShutUp", 3);
            if (m == null) {
                Kernel.toast(ctx, "群服务不可用，操作失败");
                return;
            }
            Class<?> cbType = m.getParameterTypes()[2];
            Object cb = Kernel.opCallback(cbType, new Kernel.OpResult() {
                @Override
                public void onResult(int code, String msg) {
                    if (code == 0) {
                        Kernel.toast(ctx, shutUp ? "已开启全员禁言" : "已解除全员禁言");
                    } else {
                        Kernel.toast(ctx, "操作失败(" + code + ")：" + msg);
                    }
                }
            });
            Kernel.call(m, svc, Long.valueOf(groupCode), Boolean.valueOf(shutUp), cb);
        } catch (Throwable th) {
            Kernel.log("doGroupShutUp failed: " + th);
            Kernel.toast(ctx, "操作失败：" + th.getMessage());
        }
    }

    static void confirmKick(final Context ctx, final long groupCode, final String uid,
                            final String name) {
        StyledMenu.show(ctx, "确定将「" + name + "」移出本群？",
                new String[]{"踢出群聊", "取消"},
                new int[]{android.R.drawable.ic_menu_close_clear_cancel,
                        android.R.drawable.ic_menu_revert},
                new StyledMenu.OnPick() {
                    @Override
                    public void onPick(int which) {
                        if (which == 0) doKick(ctx, groupCode, uid);
                    }
                });
    }

    static void doKick(final Context ctx, long groupCode, String uid) {
        try {
            Object svc = Kernel.groupApi();
            if (svc == null) {
                Kernel.toast(ctx, "群服务不可用，踢人失败");
                return;
            }
            Method m = Kernel.findMethod(svc.getClass(), "kickMember", 5);
            if (m == null) {
                Kernel.toast(ctx, "群服务不可用，踢人失败");
                return;
            }
            Class<?> cbType = m.getParameterTypes()[4];
            Object cb = Kernel.opCallback(cbType, new Kernel.OpResult() {
                @Override
                public void onResult(int code, String msg) {
                    if (code == 0) {
                        Kernel.toast(ctx, "已踢出群聊");
                    } else {
                        Kernel.toast(ctx, "踢出失败(" + code + ")：" + msg);
                    }
                }
            });
            ArrayList<String> uids = new ArrayList<String>();
            uids.add(uid);
            Kernel.call(m, svc, Long.valueOf(groupCode), uids, Boolean.FALSE, "", cb);
        } catch (Throwable th) {
            Kernel.log("doKick failed: " + th);
            Kernel.toast(ctx, "踢出失败：" + th.getMessage());
        }
    }
}
