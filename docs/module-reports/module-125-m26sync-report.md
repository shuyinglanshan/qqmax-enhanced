# QQMax 增强模块 1.2.5 · M2.6 借鉴同步报告（2026-12-04）

**当前包 MD5：a89d35fb9a9fdf8fddda3a1ea27c49f5**（`~/workspace/qqmax/QQMax_module_1.2.5.apk`，版本号仍为 1.2.5 / versionCode 13 不升版；上一版 bbbb3411… 已留底在 `m26sync/work/prev-bbbb3411.apk`）

一句话结论：**群等级换成 M2.6 的确认管线**（内核扩展接口 getMemberExtInfo 直取服务器成员等级 + force 强制刷新 + LV1 不信任复核 + 已确认等级持久化取大），网页源降为并列对照源；另移植 4 项新功能：消息旁表情回应常驻显示、连续发送、本地消息收藏、全部标为已读。

---

## 一、参考包 M2.6 基本信息

| 项 | 值 |
|---|---|
| 文件 | `~/workspace/qqmax/ref-m26/QQMax_M2.6.apk`，50,110,690 字节 |
| MD5 | 9a0f1c98c5577f1efbac0db544213258 |
| 包名 / 版本 | **com.tencent.qqlite，versionName M2.6，versionCode 100185** |
| 形态 | **内置版整包形态**（宿主 QQ Lite + 魔改层打成一个 APK，6 个 dex、约 41MB dex），不是 Xposed 模块 |
| 魔改层 | 与我们宿主同一条 momoi/mod/qqpro 线（M2.5 → M2.6 的上游新版）+ moye wearqq 层；momoi 顶层类 481 个（M2.5 为 431 个），Settings 配置项 164 个（M2.5 为 153 个） |

形态差异的影响：它的大部分功能是直接写进宿主代码的（Activity、设置页、渲染链都在包内），模块侧只能以 Xposed hook + 自有代码复现机制，不能搬它的 dex；凡是深度绑宿主 UI 结构（独立 Activity 页、会话列表数据源、通知服务）的功能，移植成本和风险都显著更高，本轮取舍已按此原则执行。分析产物在 `~/workspace/qqmax/ref-m26/`（全类表、momoi 类表、关键类 jadx 反编译）。

## 二、群等级：完整链路对比与取舍

### M2.6 的链路（证据落到类与方法）

- **渲染层与 M2.5 相同**：`momoi.mod.qqpro.hook.aio_cell.GroupAvatarHookKt.levelTagSpan(MemberInfo)`（classes5.dex）——专属头衔优先、否则群主/管理员，`showMemberLevel` 开且等级 > 0 时融合为单个「LV{n} {头衔}」胶囊（RadiusBackgroundSpan + RelativeSizeSpan 0.8），oneLineNick 他人行首/自己行尾、twoLineNick 独占第二行。这与我们模块现行徽章（上轮已对齐的融合胶囊）一致，**渲染不动**。
- **真正的差异在等级确认管线**：M2.6 的 levelTagSpan 不再直读 memberLevel，改读 `CurrentMemberInfo.confirmedLevel(uid)`。M2.5 版该类只有 116 行（单人查询 + max(原始值, 持久值)）；M2.6 版 1324 行，是一整套管线（常量实测：BATCH_DELAY 120ms、MAX_BATCH 50、TIMEOUT 10s、RETRY_COOLDOWN 30s、EXT_BACKOFF 10min、REAL_LEVEL_MIN 2、LV1_RECHECK 8s、LV1_TRUST 120s、SWEEP 45s × ≤5 轮 × ≤50 人）：
  1. **批量明细**：api 层 `IGroupService.getMemberInfoForMqq(groupCode, uids, false, IGroupMemberListCallback)` 批量排队取 MemberInfo，先用全量名单 merge，≥2 直接采信；
  2. **forceDetail**：对已存为 LV1 但未信任的成员，用同一接口 **force=true** 强制服务器刷新重查（每批次只强制一次）；
  3. **扩展接口 fetchExt（核心新源）**：`IKernelGroupService.getMemberExtInfo(GroupMemberExtReq{groupCode, sourceType=0, uinList, MemberExtInfoFilter{memberLevelInfoUin/Level/Point/ActiveDay/Name=1, specialTitle=1}}, IGroupMemberExtCallback)` → `GroupMemberExtListResult.memberLevelInfo : List<MemberExtInfo{uin, level, point, activeDay, specialTitle, nickName}>`；结果以 max(ext.level, 已存值) 写回并采信（source="ext"），同时回填专属头衔；接口不可用冷却 10 分钟。**这就是群友说的「看群成员等级的接口」**；
  4. **持久化**：SharedPreferences `qqpro_levels` 只存 ≥2 的已确认等级、单调取大；LV1 候选单独存 `qqpro_levels_lv1` 带时间戳，须经复核（candidate → reverify → trust）才显示，裸 LV1 不显示；
  5. **全群 sweep**：在群内且开关开时每 45s 一轮、最多 5 轮，把未确认成员分批送进管线，全确认或无进展 2 轮即停。
- **为何与客户端显示一致**：ext 接口的 filter 字段就叫 memberLevelInfo*，返回的是 NT 内核给客户端成员资料用的同一份服务器成员等级信息；momoi 生产版以此为确认源，最终仍落到 MemberInfo.memberLevel——与名牌渲染同字段、同口径。我们另在宿主 M2.5 包内实证：GroupMemberExtReq / MemberExtInfoFilter / MemberExtInfo / GroupMemberExtListResult / IGroupMemberExtCallback 五个类与 `IKernelGroupService.getMemberExtInfo` 方法在当前宿主全部实存，模块可直接反射调用。

### 与模块旧实现的逐项对比

| 环节 | M2.6 | 模块旧实现（bbbb3411） | 取舍 |
|---|---|---|---|
| 等级字段 | MemberInfo.memberLevel（经确认） | 同字段 + 网页 lv.level | 字段同源，不变 |
| 主数据源 | 内核 ext 接口（服务器 memberLevelInfo，无需 CK） | 网页 search_group_members 的 lv.level（需 CK、分页） | **换成 ext 为主干**：无 CK 依赖、内核原生、批量 |
| 兜底/对照 | detail 批量 + force 刷新 | 内核 memberLevel 直读 | 采纳 force 刷新；网页保留为并列 max 源 + 对照（上轮已验与客户端一致，不浪费） |
| LV1 处理 | 候选隔离 + 复核 + 2 分钟信任窗，裸 LV1 不显示 | 网页/内核给 1 就显示 1（汐颜误报正是此症） | **采纳 M2.6 语义**（等价简化：双源命中，或老候选 + 任一新命中 → 确认） |
| 持久化 | qqpro_levels（≥2 取大）+ qqpro_levels_lv1 | 无（仅内存缓存 10 分钟） | **采纳**：模块侧 qqmax125_levels / qqmax125_lv1 |
| 后台确认 | 45s × ≤5 轮 sweep | 无 | 采纳节流参数；触发改为事件驱动（fetch 结算、网页结算、详情打开强制一轮），不另起定时器 |
| 渲染 | 融合胶囊 levelTagSpan | 融合胶囊（已对齐） | 不动 |
| 来源标注 | 无（只显示数字） | 网页/本地 + 对照行 | **保留并扩展**：网页数据 / 扩展接口 / 已确认缓存 / 本地数据 + 各源对照行，比 M2.6 更透明 |

### 本轮落地（GroupLevelStore / MemberLevel 改造）

- `Entry.effectiveLevel()` 改为全源取 max（内核 detail / ext / 已确认持久值 / 网页）；≥2 任一源即采信；恰为 1 时必须通过 LV1 确认（lv1Mask 记录报告过 1 的来源集合）才显示，否则徽章不显示、详情显示「LV1 待确认」——与 M2.6 confirmedLevel 对未信任 LV1 返回 0 同语义。
- 新增确认引擎 `ensureConfirm / ensureConfirmNow`：每轮先 ext 批量查（≤50 人，发言者优先），再对仍未确认者 force=true 明细复查；节流 45s、每群每进程 ≤5 轮（详情打开强制时 ≤8 轮）；ext 失败冷却 10 分钟。触发点：内核 fetch 结算、网页 fetch 结算、长按详情（三路等待 + 12s 超时兜底）。
- ext 结果同时回填群积分（point）与专属头衔（specialTitle）；详情弹窗新增 ext/持久值日志与对照行，群积分优先网页 point、其次 ext point。
- 已确认等级跨进程持久化（SharedPreferences，只存 ≥2、单调取大；LV1 候选存时间戳）；内核刷新时 ext/持久/信任位全部结转，不被新记录冲掉。
- 徽章渲染、网页源代码均未动；MemberLevel.cached/showDetail 签名未变，GroupAdminMenu 无感。

## 三、功能差集表（M2.6 有、模块没有）

| 功能 | 它的做法一句话 | 可移植性评估 |
|---|---|---|
| 群等级确认管线 | ext 接口 + force + LV1 复核 + 持久化 + sweep（见上） | ✅ 已移植（本轮核心） |
| 消息旁表情回应 | MessageFeatures.bind 把 emojiLikesList 渲染成气泡下 chips（只显示不发送） | ✅ 已移植 |
| 连续发送 | 长按选文本消息 → 次数页 → MessageSendQueue 逐条重发并汇总 | ✅ 已移植（对话框形态） |
| 本地消息收藏 | LocalMessageFavorites 本地存消息 + 收藏页 | ✅ 已移植 |
| 全部标为已读 | MarkAllReadItem 调 IMsgService.setAllC2CAndGroupMsgRead 一次清零 | ✅ 已移植（模块主页行） |
| AI 助手全套 | AiAssistantActivity/AiClient/AiTools/自定义 API 等整套聊天 UI + 工具调用 | ⏸ 体量过大；模块已有 AI 总结/关键词 AI；建议单独一轮 |
| 群精华设置/取消 | GroupEssenceApi 走 SSO + 手写 protobuf | ⏸ SSO 命令手表版大概率撞 -10122 产品墙（同单人禁言内核路），且 protobuf 移植成本高；其网页版精华入口可下轮用 WebView 补 |
| 公告编辑 | BulletinEditorActivity + announce 网页写接口 | ⏸ 写操作需 CK + 真机验证写路径；模块已有公告全量查看；下轮候选 |
| 输入状态显示 | InputStatus 监听对方输入状态并渲染到标题栏 | ⏸ 未找到模块侧稳定挂载点；下轮候选 |
| 左滑消息回复 | MessageGestures 手势分发链左滑触发回复 | ⏸ 手表小屏手势冲突风险高，长按已有回复路径，价值低 |
| 好友分组 | BuddyGroups 改好友/会话列表分组渲染 | ⏸ 列表数据源改造，工作量大 |
| 临时会话列表 | TempChat* 往会话列表注入临时会话分组 | ⏸ 会话列表数据源改造，风险高 |
| 通知回复 | NotificationReplyService 改通知样式支持直接回复 | ⏸ 涉及宿主通知组件，超出 hook 稳妥范围 |
| 会话/设置搜索 | ChatsSearchBar/KernelChatSearch 等整套搜索 UI | ⏸ 体量大 |
| 表情面板六列/收藏排序 | SystemEmotionSixColumn/FavEmotionRecentOrder | ⏸ 小项，下轮顺带候选 |
| 视频流式播放 | VideoStreamPlay/VideoPlayUrlFetcher 改视频播放链 | ⏸ 需真机专项验证 |
| 图片表冠缩放 | WearImageControls 挂其图片查看器 | ⏸ 模块图片链已重（预览/伪媒体），风险高收益低 |
| 群助手聚合页 | GroupAssistant 群内小工具聚合 | ⏸ 与模块群管菜单重叠度高，下轮评估 |
| 群邀请页 | GroupInviteApi/Page 分享邀请链 | ⏸ 价值中低 |
| 长按触觉反馈 | long_press_haptics 小开关 | ⏸ 小项，下轮顺带 |
| 导航自动隐藏/跟随系统主题/存储空间页 | 宿主主页 UI 行为与信息页 | ⏸ 手表端不适用或低价值 |
| 手填网页 CK | EnhanceFeatures 里手填 CK 入口 | — 模块已有等价（网页登录获取 CK + CK 链），不算差集 |
| **KeepAlive / MSF 保活全套** | hook/system/KeepAlive* | ❌ **硬排除**（任务红线），不移植 |
| 作者遥测/公告/门禁类 | M2.6 未见新增此类项；模块侧原有排除线不变 | ❌ 硬排除，不移植 |

## 四、已移植清单（各自入口）

1. **群等级 M2.6 管线**（无新入口，行为变化）：名牌徽章与长按「查看群等级」自动走新管线；详情弹窗来源标注新增「扩展接口」「已确认缓存」，LV1 未确认时显示「LV1 待确认」并自动触发复核。
2. **消息旁表情回应显示**（新类 ReactionChips）：群聊消息气泡下方常驻 chips（表情图/字形 + 人数，自己点过的为蓝色高亮；系统表情经宿主 EmojiSpanUtils/QQSysFaceUtil/QQEmojiUtil 取图，取不到降级文字）；挂载点复用既有 bindAvatar / BaseWatchItemCell.i 双通道，warp 机制照 M2.6（内容控件外包一层纵向容器，第二槽放回应条，带 tag 防重复包裹）。开关：模块主页「消息表情回应显示」（键 reaction_chips，默认开，即时生效）。只显示不发送，与长按「查看表情回应」明细互不影响。
3. **连续发送**（新类 RepeatSend + MenuRow）：长按任意消息 → 菜单行「连续发送」→ 数字输入框填次数（1–50，默认 3）→ 后台经模块自有 QqKernel 链（createContact + createTextElement + sendMsg）在**原会话**逐条重发，间隔 400ms，结束 toast 汇总成功数。仅文本消息（无文本时点行提示仅支持文本）——与 M2.6 的限制一致。
4. **本地消息收藏**（新类 LocalFavs）：长按消息 → 菜单行「收藏消息」存本地（文本或 [图片]/[文件] 等类型摘要 + 发送者 + 会话 + 时间，最新在前、上限 200 条，存模块私有 SharedPreferences qqmax125_favs，纯本地不上传）；模块主页新增行「本地收藏」打开列表，点条目可删除。
5. **全部标为已读**（新类 MarkAllRead）：模块主页新增行「全部标为已读」→ DarkConfirm 确认 → 调 IMsgService.setAllC2CAndGroupMsgRead 回调报结果 toast。与 M2.6 同一内核接口、同一确认文案口径；模块没有会话列表菜单，故入口放主页（遵循既定口径）。

长按菜单两行（连续发送/收藏消息）与既有「查看表情回应」共用同一 LongPressMenu.build 挂载模式（新类 MenuRow 统一实现注入/重试/去重），且与全部新功能一样位于门禁通过后的 late install 链内，门禁语义与既有功能一致；无任何新增上报。

## 五、未移植清单及原因

见差集表 ⏸/❌ 项。重点说明三条：**KeepAlive/MSF 保活**为硬排除（红线）；**群精华 SSO 版**大概率撞手表版 -10122 产品墙且需手写 protobuf，本轮跳过，其网页入口版列为下轮候选；**AI 助手全套**是独立子系统（聊天 UI + 工具框架 + 自定义 API 配置），硬塞一轮只会粗制滥造，建议单开一轮。其余 ⏸ 项按价值排序建议下轮顺序：公告编辑（网页写接口）→ 表情面板小项/触觉反馈 → 输入状态 → 群精华网页入口。

## 六、构建与验包

- 基线：以当前包（bbbb3411…）内 classes10.dex 为基线 baksmali，javac（--release 8，与基线同一编译风格）全量编译 qqmax 包 35 个源文件（含新增 6 个：GroupLevelStore/MemberLevel/Qk/HomeRows/EntryHooks 改动 + MsgText/MenuRow/ReactionChips/RepeatSend/LocalFavs/MarkAllRead 新增），d8 → smali 覆盖合并 → 回组装。classes10 类数 158 → **192**。
- 打包：repack.py 保原压缩方式换 dex（resources.arsc STORED=0 保持）、zipalign -p 4、testkey 重签 v1/v2/v3。
- 验包全套：apksigner verify v1/v2/v3 全 true；aapt2 badging = com.tencent.qqlitepro **1.2.5 / 13**；apktool 完整解包 exit 0、0 报错；**逐条目对照：与旧包仅 classes10.dex 与签名文件不同，其余条目逐字节一致、压缩方式零变化**；新类（ReactionChips/RepeatSend/LocalFavs/MarkAllRead/MenuRow/MsgText）与关键调用点（getMemberExtInfo、setAllC2CAndGroupMsgRead、memberLevelInfo、qqmax125_levels/lv1/favs、reaction_chips）在最终 dex 中实存；**宽参审计 183 条 invoke 全过、0 不符**；dexdump 无 Invalid register。
- 签名仍为 testkey：与上一版模块同证书，可直接覆盖安装上一版（不能覆盖原作者版，装过原版仍须先卸载）；LSPosed 勾选宿主 com.tencent.qqlite 不变。

## 七、真机复测清单（按顺序）

1. **群等级（重点）**：进任意大群看名牌徽章；找上轮误报 LV1 的成员（如「汐颜」）长按看详情——应显示真实等级且标注来源（扩展接口/网页数据/已确认缓存之一）；无 CK 状态下也应能出数（ext 不依赖 CK）。若某人显示「LV1 待确认」，等十几秒或退出重进该群再看，应转为 LV1 或更高（复核完成）。杀掉宿主重进群聊，已确认成员的等级应立即显示（持久化生效）。
2. **表情回应 chips**：找一条有表情回应的群消息，气泡下方应有 chips（图标+人数，自己点过的是蓝色）；关模块主页「消息表情回应显示」后新滑到的消息不再显示；长按「查看表情回应」明细照常。
3. **连续发送**：长按一条文本消息 →「连续发送」→ 填 3 → 本会话应连出 3 条相同文本并 toast「成功 3/3」；长按图片消息点该行应提示「仅支持文本消息」。
4. **本地收藏**：长按消息 →「收藏消息」→ toast 已收藏；模块主页「本地收藏」能看到该条（发送者/会话/时间齐全），点条目可删除；杀进程重开列表仍在。
5. **全部标为已读**：先留几个未读会话 → 模块主页「全部标为已读」→ 确认 → 回会话列表未读应清零（全局操作，注意别在有重要未读时误点）。
6. **回归顺手点**：多账号切换、单人禁言（CK 链）、改群名片、图片预览再发送开关与图文混发——本轮未动其代码，但 classes10 整体重组装，各点一下确认无回归。

