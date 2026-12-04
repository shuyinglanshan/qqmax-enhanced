# QQMax 增强模块 1.2.5 · 群等级返工报告（批量取数 + 名牌 LV 徽章常驻显示）

- 本版 MD5：**5ddc29e1f365599a41526bff7f6ab779**（覆盖同名 `QQMax_module_1.2.5.apk`；上一版 4ffe61fe…，versionName 仍 1.2.5 / versionCode 仍 13，按 lan 要求不升版）
- 签名：QQ Max 同一 AOSP testkey，v1/v2/v3 全过；与上一版 1.2.5 同签名，可直接覆盖安装
- 改动范围：只有 classes10.dex 变化（逐条目 MD5 对照：仅 classes10.dex + 签名三件套不同；resources.arsc 与 res 图片保持 STORED、无 extra field、zipalign -p 4）；类数 138 → 147（新增 GroupLevelStore×6、GroupLevelBadge×5、HomeRows$6/$6$1；删除旧 MemberLevel 的 $Info/$2/$1$1 与 HomeRows$5$1；MemberLevel / EntryHooks / HomeRows 本体原地替换）

## 一、旧数据源错在哪（证据链）

旧实现（上一版 MemberLevel.fetch）：走 `Kernel.nativeGroup()` 拿到**原生层** `IKernelGroupService` CppProxy，对**单个 uid** 调 `getMemberInfoForMqq`，直接采信返回的 `MemberInfo.memberLevel`。字段本身没选错，错在取数路径与对原始值的无条件信任，三条实证：

1. **绕开了宿主的 api 层**。宿主自己的两条成员信息链——AIO 聊天 cell 的昵称数据源 `NickNameAbility.doInjectBusinessData`、momoi 的 `CurrentMemberInfo.get`——都走 Java api 层 `KernelServiceUtil.b()` 即 `IGroupService.getMemberInfoForMqq`（在宿主 classes3/classes1 反汇编实证），没有任何一处直调 native CppProxy。模块是全场唯一绕路的。
2. **单人查询取的是内核本地成员记录**：未同步进本地缓存的成员直接查无此人（lan 反馈「别人的群等级看不了」），而已缓存记录的 memberLevel 又不保证新鲜（lan 反馈「等级错了」）。
3. **宿主作者本人就不信任单次查询的原始值**：momoi 的 `CurrentMemberInfo`（classes1 反汇编实证）在 api 层取回 MemberInfo 后，要再算 `best = max(原始 memberLevel, SharedPreferences "qqpro_levels" 中 peerUid_uid 存量值, 会话缓存值)`，把 best 写回 MemberInfo.memberLevel、更大时落盘，并打日志 `CurrentMemberInfo: uid= raw= stored= best=`。即在这个宿主上，单次查询的 memberLevel 常为旧值/0 是已知现象，旧实现却把 raw 当真值直用——这就是「等级错了」的直接来源。

字段定性（宿主 classes1 `MemberInfo` 全数值字段逐个核对）：`memberLevel`（int）= 群等级 LV——momoi 名牌徽章渲染器 `GroupAvatarHookKt.levelTagSpan(MemberInfo)` 正是读它拼「LV」+值（classes4 反汇编实证），与网页端群成员列表 `qun.qq.com` 返回的每成员 `lv`（等级（积分））语义对应；其余字段均非群等级：`globalGroupLevel/globalGroupPoint` = 全局群等级/积分（跨群体系）、`creditLevel` = 信用等级、`bigClubLevel` = 大会员等级、`memberTitleId/memberSpecialTitle` = 专属头衔。新实现每次批量取数都会在日志里并列打出前 5 名成员的这组字段（[群等级] 样本行），万一真机数值仍对不上，一份 logcat 即可定谳到底哪个字段与手机 QQ 的 LV 一致。

## 二、新数据源与批量缓存设计（GroupLevelStore）

- **取数**：api 层 `IGroupService.getAllMemberList(groupCode, forceRefresh=true, IGroupMemberListCallback)` 一次性全量同步整个群（与 LLOneBot 等 NT 客户端取全群成员同一入口；宿主 api 层 GroupService 实存此方法，classes1 实证）。回调 `onResult` 的 `GroupMemberListResult.infos`（HashMap<uid, MemberInfo>）整表入库。若该方法缺失或未拿到数据，自动降级为 api 层 `getMemberInfoForMqq` 对**已登记发言者 uid 的批量查询**（不再逐个单查，也不再走 native CppProxy）。
- **缓存**：按群存 GroupData：`byUid`（uid → Entry）+ `uidByUin`（uin → uid）双索引——MemberInfo 自带 uid 与 uin 两字段，长按菜单手里同时有 senderUid 与 senderUin，任一标识都能命中，uid/uin 对应就此打通。Entry 保留 level（memberLevel）、群名片、昵称（nick）、备注、头衔（memberSpecialTitle）、身份（MemberRole 值，4=群主/3=管理员，与 momoi/LLOneBot 口径一致；顺带修正上一版详情里 role 映射靠枚举名的脆弱写法）、QQ 号、入群/最后发言时间，以及诊断用的 globalGroupLevel/globalGroupPoint/creditLevel/bigClubLevel。
- **失效口径**：TTL 10 分钟。进群/切群时聊天 cell 绑定（bindAvatar/bindNick）会登记当前群与发言者，缓存缺失或过期即触发异步全量刷新；长按查详情时若数据过期会先强制刷新再弹窗。绝不永久陈旧。
- **长按菜单**：保留原「查看群等级」项与详情弹窗，数据源换成同一份 GroupLevelStore 缓存——与徽章共用同一数值，不可能不一致。菜单标签的等级也读缓存。
- 全程只读：除成员列表查询本身外不写内核、不新增任何上报。

## 三、徽章挂载链与样式（GroupLevelBadge，核心新呈现）

- **为何 momoi 现成徽章从没生效**：`levelTagSpan` 的调用点 `oneLineNick` 受 momoi `Settings.getShowMemberLevel()` 门控，该 BooleanPref 的**默认值实证为 false**（classes2 Settings `<clinit>` 中构造参数为 0），宿主里没有任何地方替 lan 打开它。所以徽章链是现成的，只是开关默认关着。
- **挂载点**：不去拨 momoi 的设置（避免与宿主设置页互相打架），模块直接 hook 文本合成层 `GroupAvatarHookKt.oneLineNick(MemberInfo, CharSequence)` 与 `twoLineNick(MemberInfo, CharSequence, TextPaint, int)` 的返回
...[truncated 2112 chars]