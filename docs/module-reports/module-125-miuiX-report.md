# QQMax 增强模块 1.2.5 · miuiX 大移植轮报告

**新包 MD5：7a8395d7aecb07f565492f2dd717d641**（`~/workspace/qqmax/QQMax_module_1.2.5.apk`，versionName 1.2.5 / versionCode 13 不变；基线包 0931466a…；testkey 签名，与 1.2.5 历代包同证书可直接覆盖）

本轮三件事：①群等级与表情回应换成 zhx57/qqmax（M2.6）的原实现移植；②功能差集逐项攻坚，新移植 8 项；③模块自家界面按 M2.6 的设计层规范统一换肤。外加 lan 本轮追加的两处真机问题修复（改群昵称不认手填 CK、发布群公告 server upload err）。验包全套通过：apksigner v1/v2/v3 verify OK；aapt2 badging 1.2.5/13；apktool 完整解包 0 报错；逐条目 MD5 对照——除 classes10.dex 与签名三件外其余条目与基线包逐字节一致（classes9 未动）；classes10 dexdump 0 Invalid register；宽参审计 9652 条 invoke 0 不匹配；功能注册清单审计（旧 29+ 项 + 本轮全部新增点）逐项在最终 dex 实存；ServerLevel 家族 8 个 smali 已从合并树删除且全 dex 无残留引用；全包无 qm.xtctoolkit 遥测字符串。

---

## 一、群等级与表情回应：换 M2.6 原实现

### 1.1 群等级：ServerLevel 单类方案 → M2.6 的 CurrentMemberInfo 完整管线（新类 CmiLevel）

按 lan 指令整体照搬 M2.6 的 `momoi.mod.qqpro.hook.CurrentMemberInfo`（1324 行 Kotlin）管线，Java 复刻为模块类 `CmiLevel`，常量与状态机逐项对齐：

- 取数双路：bulk detail（`IGroupService.getMemberInfoForMqq(force=false)` 批量）+ ext 直问（`IKernelGroupService.getMemberExtInfo`，会话路线 Kernel.sessionGroup() 优先、nativeGroup() 兜底，filter 为 memberLevelInfo* + specialTitle）；批量节奏 BATCH_DELAY 120ms / MAX_BATCH 50；ext 超时 TIMEOUT 10s、重试冷却 RETRY_COOLDOWN 30s、ext 退避 EXT_BACKOFF 10min。
- LV1 候选隔离复核：裸 LV1 须在 LV1_RECHECK 8s 后二次见到才确认（LV1_TRUST 120s），real>0 的成员跳过候选机；确认后 sweep 轮询（45s × ≤5 轮 × ≤50 人，idle 2 轮停）继续补齐。
- onDetail / onBulkReady 已按 M2.6 反编译坏码版（jadx --show-bad-code 还原）逐行核对语义：三键索引、per-uid 分流、force 复查决策、ext 交接、timeout 去留、onBulkReady 的 max(含 storedLevel) 判定与末尾 startSweep（sweep 唯一启动点）均与原版一致；fail() 改为每次刷新失败时间戳（原版语义）。
- 消费方全部切换：名牌徽章 GroupLevelBadge 改读 `CmiLevel.confirmedLevel`；长按详情 MemberLevel 整份重写（去掉上一轮的 ext 诊断段，未确认时显示「LV1 待确认（复核中）」/「尚未确认」，呈现以 M2.6 为准）；会话打开 onResume 改调 `CmiLevel.primeGroup` 全量拉取。旧 `ServerLevel.java` 已删除，源码与最终 dex 均无残留。

**取舍单列（按 lan 本轮指令）**：这套管线包含 lan 此前下令删掉的「已确认等级持久化取大」与 LV1 候选机制——本轮按 lan 明确要求「用该仓库的实现整体照搬」，两项机制随管线一并回归，持久化键改名为模块自有键 `qqmax125_levels` / `qqmax125_lv1`（不与宿主内置版的 qqpro_levels* 冲突）。适配差异（类注释有全文）：宿主 MemberInfo 以反射镜像 Rec 持有；宿主 CurrentGroupMembers 在本机型宿主（M2.5 线）只有旧 API（dexdump 实证），故成员注册表由模块自建（名牌绑定 / 会话 prime / 详情查询三路喂入）；get() 对非当前群改为立即回调已知最佳值，防止详情弹窗挂死（M2.6 原版此处静默丢弃）。

### 1.2 表情回应：chips 按 M2.6 对齐；查看器保留并注明取舍

- 气泡 chips（ReactionChips）已按 M2.6 的 MessageFeatures 实现对齐：新增 FlowBar（M2.6 的 ReactionFlowLayout 1:1 移植，横距 4dp / 纵距 3dp 换行流式布局）；chip 底恒 #434343 圆角 8dp、图标 16dp、计数 11sp（自己点过的显示强调蓝 #277AF7、否则副文字色）；populate 只渲染 likesCnt>0 的条目（与 M2.6 render 同源读 record.emojiLikesList）、bar topMargin 4dp、按发送者是否为自己设 gravity（自己 END / 他人 START）；去掉我们自加的 MAX_CHIPS 上限（M2.6 无上限）。bind 时的快照缓存保留（查看器兜底用）。
- 查看器（EmojiReact）：**取舍如实说明**——M2.6 没有自研表情查看器，其明细走宿主自有表面 + 同一内核接口（AIOEmoReplyApiNtImpl），模块形态下没有可照搬的查看器实现。故查看器保留模块现有实现（本地 emojiLikesList 为主、内核 getMsgEmojiLikesList 只补人名、chips 快照回退），并已按 M2.6 render 语义过滤 count<=0 条目；菜单行改 M3 样式。「只看不发」口径不变，发送路径 0 残留。

---

## 二、两处真机问题修复（lan 本轮追加）

### 2.1 改群昵称不认手填 CK

排查结论：手填 CK 的读写键、AutoCk 的手填优先逻辑本身无误；问题出在 trio2 轮加的 ec=4 自愈语义——服务器判「未登录」时会把 CK 整体作废并拉扫码页，手填 CK 也被一并清掉，于是表现为「明明填了 CK 还让扫码」。已按定死口径重构为**双源候选链**：

- AutoCk 新增 `manualOnly()`（仅手填）、`webviewOnly()`（仅收割）、`keySummary()`（只报 uin/skey/p_skey 有无与来源，不带值）。
- WebCard（改名片）与 WebMute（网页禁言）统一候选链：手填 → 收割依次尝试；账号不一致的候选只剔除不用、**永不删除手填 CK**（只有收割 CK 在被服务器判未登录时才作废）；候选缺键时跳过并点名缺哪个键（带 keySummary）；某源被判未登录自动换下一源；两源皆无可用 CK 才提示扫码，且文案明说原因。缺键提示从此点名到键，不再笼统报「请扫码获取CK」。

### 2.2 发布群公告失败（1）：server upload err

根因实证：M2.6 的 psKey 来自宿主票据服务——`GroupWebApi.psKey()` = `MobileQQ.peekAppRuntime().getManager(AppRuntime.TICKET_MANAGER).getPskey(当前uin, "qun.qq.com")`；上一轮移植用网页 CK 里的 p_skey 顶替是**错源**（手填 CK 常无 p_skey、且域名签发不一致），服务器遂报 upload err。宿主侧已验证 MobileQQ / TicketManager / TICKET_MANAGER 在宿主 dex 实存。已改 BulletinPublish：

- **psKey 最终来源链**：一级 = 宿主 TicketManager 票据服务按域名 "qun.qq.com" 取 psKey（M2.6 原取法，反射同名服务）；二级兜底 = 网页 CK 的 p_skey；两级皆空才报「票据无效」。
- 请求构造逐字段与 M2.6 核对一致（text、pinned=0、picInfo{id="",width=0,height=0}、oldFeedsId=""），未动。
- 失败提示改三分：含权限类关键词 → 「没权限（须群主/管理员）」；含票据/登录类 → 「票据无效，请重新登录」；其余 → 「服务器原文（code）：msg」，不再只透传 server upload err。

---

## 三、功能差集逐项处置表

基线：m26full 报告差集 11 项。本轮新移植 **8 项**，暂缓 3 项（均附硬证据）。

| # | 功能 | 处置 | 挂载 / 实现要点 |
|---|------|------|----------------|
| 1 | 输入状态显示 | ✅ 已移植 | 数据层 1:1：Proxy IKernelMsgListener 经 session.getMsgService().addKernelMsgListener 注册；丢弃自身推送、statusText 截 40 字、TTL 钳制 [1000,5000] 默认 4000、条目上限 16；渲染 after-hook RichTitlebar.build，副标题启发式定位（标题=最大字号 TextView），状态消失恢复原文。开关 input_status 默认开 |
| 2 | 左滑回复 | ✅ 已移植 | 与 chips 同 bind 点接入；状态机照 M2.6（dx<-slop*2 且横纵比 1.6 触发判定、translationX 钳制、抬手 ≤-56dp 触发）；回复走宿主原链 CurrentMsgList→MsgCapabilities→SummaryMessages→ReplyElementArg→IMEOperation.openIMEWithExtra（类名均在宿主实证）。开关 swipe_reply 默认开 |
| 3 | 好友分组 | ✅ 已移植 | 数据层 1:1：IKernelBuddyService 的 getBuddyListFromCache(KNOMAL) 先行 + getBuddyListV2 异步刷新，30s 节流、按账号重置。渲染：宿主 ContactListFragment.rebuild 本就用同一 momoi SectionHeaderItem 拼「好友/群聊」分段（dexdump 实证），模块 after-hook rebuild 捕获参数、对好友段原位套 M2.6 append() 分组算法（组名 · 人数标题、buddyUids 顺序、未覆盖余项段），数据到达后以捕获参数重跑 rebuild（等价 M2.6 的 refreshFriendGroups，本宿主无此方法）。开关 friend_groups 默认开 |
| 4 | 临时会话列表 | ⏸ 暂缓（单开一轮） | 硬证据：M2.6 实现 TempSessions 为 9,342 行 smali 单类，全量移植+审计的体量超过本轮其余 8 项之和；挂载点已实证存在（宿主 MainInnerFragment / MainFragment 在册，入口可挂）。本轮先行其余项，此项单开一轮做 |
| 5 | 通知回复 | ⏸ 暂缓（硬阻断） | 硬证据：M2.6 的 NotificationReplyService 须在 AndroidManifest 注册为 Service；计数实证——M2.6 包内注册 1 处、M2.5 宿主 0 处、本模块 0 处。Xposed 模块无法给宿主新增清单组件，模块自有进程又拿不到宿主内核会话，回复动作无从落地 |
| 6 | 会话搜索 | ✅ 已移植（核心） | hook ChatListFragment（com.tencent.qqnt.watch.chat.ui）全部「返回 View 且带 ViewGroup 参数」的视图工厂方法，包装根布局：顶部 M3 搜索卡 + 结果面板；过滤枚举 RecyclerView adapter 既有条目按显示名匹配（sendName/remark/nickName/peerName），点结果/回车走宿主 MainActivity 开聊 intent（与群助手同 extras）。M2.6 的滚动收起与返回键收起两处打磨未复刻。开关 chats_search 默认开 |
| 7 | 视频流式播放 | ✅ 已移植 | 关键发现：VideoPlayKt 与 VideoPlayerFragment 在本宿主 momoi 层实存但无人调用（M2.6 靠其补丁链调用）。模块从同一 bind 点（BaseWatchItemCell.i）按 M2.6 smali 实证取封面（WatchVideoGroupWidget 字段 m 的 RoundBubbleImageView），封面已有原生点击监听时才反射调用宿主自己的 attachVideoClick(cover, item) 接管；开关同步写回 momoi Settings.videoStreamPlay。开关 video_stream 默认开；**播放效果须真机验** |
| 8 | 表冠缩放 | ✅ 已移植 | WearImageControls 1:1：hook RFWMatrixImageView.onAttachedToWindow 装监听；滚轮事件 AXIS_SCROLL 系数 0.12 钳制 ±0.7、按键 {69,81,156}/+0.15 {70,157}/-0.15、zoom=scale*exp(factor) 钳制后 attacher.l(FFFZ) 缩放；链式保留宿主既有监听。开关 crown_zoom 默认开 |
| 9 | 群助手聚合页 | ✅ 已移植 | 数据层 1:1：getRecentContactListSnapShot(2) 快照、chatType==2 过滤、setGroupMsgMask 三档（ASSISTANT/NOTIFY/RECEIVE 枚举按名取）；进群 intent 与 M2.6 逐字一致；入口在模块主页新增行「群助手」（原生 TroopHelperActivity 可解析时另给原生入口），另含手输群号兜底。UI 为模块自有 M3 面板 |
| 10 | 群邀请处理 | ✅ 已移植 | 数据层 1:1：getSingleScreenNotifies(false, 0, 14) 拉取、isPendingInvite 判定（INVITED* 类型 + KUNHANDLE + groupCode>0）逐字照搬、operateSysNotify 同意/拒绝（KAGREE/KREFUSE 枚举按名取）；10s 超时文案与 M2.6 一致。入口在模块主页新增行「群邀请处理」，UI 为模块自有 M3 面板 |
| 11 | AI 助手全套 | ⏸ 暂缓（唯一功能性暂缓，单开一轮） | 硬证据：服务层可重建（七工具全走 KernelServiceUtil 公开服务 + M2.5 实存的 momoi CurrentMsgList/SummaryMessages，方法级 dexdump 逐项命中）；不可替代的是 UI 壳——其 3 个 Activity 继承的 momoi FeatureActivity 在 M2.5 宿主计数 = 0 且未在清单注册，Xposed 不能给宿主添清单组件。降级版（模块自有面板 + 服务层重建）是新写而非移植，体量单开一轮 |

硬排除维持：KeepAlive/MSF 保活、反检测、群精华 SSO、强制公告/官方群门禁（未带回）、一切遥测——均未带入。

**新增计数更新：16（此前定谳）+ 本轮 8（输入状态、左滑回复、好友分组、会话搜索、视频流式、表冠缩放、群助手、群邀请处理）= 共 24 项新增功能**（以原版 1.2.4 为基线；修复/恢复与移除不计入）。

---

## 四、MIUIX 风格规范取证与逐页改造

### 4.1 取证结论（重要更正）

从 M2.6 包体提取的实证：**M2.6 里没有 MIUIX/Miuix 库**。其设置界面是 momoi 自研的原生 View 设计层 `momoi.mod.qqpro.lib.material.M3`（开关偏好名 useM3Settings），纯原生 View 构建、无 layout XML、无 Compose；手表 API 30 不触发动态取色，实际显示即其硬编码深色默认值——lan 感知到的「MIUIX 风」就是这套 M3 层。本轮即按此规范 1:1 复刻到模块自有主题层 `M3x`。核心 token（来源：M2.6 反编译 M3 类常量）：

- 底色：窗口纯黑 #FF000000；卡片 #FF242424；抬升卡 #FF434343；主文字 #FFF2F2F2；副文字 #80FFFFFF；hint #66FFFFFF；分组标题 #FF787E96；分隔线 #FF393939；强调色 #FF277AF7；primaryContainer #FF338FE4；危险色 #FFF12522；ripple #1FFFFFFF；遮罩 #99000000。
- 几何：卡片圆角 16dp（分组卡 20dp）、对话框 24dp、按钮 16dp；页面边距 12dp、底部留白 64dp；重构页距屏边 8dp、卡内 padding 4dp、卡间 8dp；标准行 minH 56dp（padding 16/8、标题 17sp medium、副标题 14sp）；紧凑行 minH 46dp（标题 14sp、副标题 11sp）；分隔线 1dp 左缩进 54dp；行首圆形图标 30dp；尾箭头 18dp。
- 开关 M3Switch 自绘：49×28dp、thumb 20dp 恒白、ON 轨道强调蓝、OFF 轨道 #FF505050、200ms 动画。
- 字体层级：页大标题 20sp、分组标题 14sp 粗体、正文 16sp、字段标签 13sp、最小说明 11sp。

### 4.2 逐页改造清单（模块自家界面；宿主 QQ 本体界面未动）

- 新增主题层 M3x：token 常量、rounded/rippleBg、pressFeedback、card()（#242424 圆角 20）、divider()、navRow、switchRow、M3Switch（Canvas 自绘克隆）、skinSettingsList()（对作者 SettingsInjector 已渲染页面做视图树换肤；已加幂等守卫，防重试时卡片套卡片）。
- 增强模块设置主页（HomeRows）：7 行全改 M3x 构建 + 整页换肤；本轮新增「群助手」「群邀请处理」两行同风格。
- 基础设置页（BasicRows）：QQMax 增强节改 groupTitle + 卡片内 switchRow；开关由 5 个增至 10 个（新增输入状态/左滑回复/表冠缩放/好友分组/视频流式/会话搜索中的 5 个 + 视频流式，键名见处置表），全部走原 applyToggle 路径、键未改名。
- 弹窗组件：DarkInput（卡片圆角 24、确定按钮 FILLED 风）、DarkConfirm（圆角 24、危险按钮 ERROR 填充）。
- 功能页：多账号页 AccountPage、扫码页 WebLoginUI、本地收藏 LocalFavs、账号选择器 AccountPicker（圆角 16）、长按菜单 StyledMenu、图片预览 PicPreview（零散色值换 M3 token）均已换 M3 规格。
- 改 UI 未动任何功能与入口位置：行还是那些行、开关还是那些键，注册清单审计已逐项复核。

---

## 五、复测清单（请 lan 真机逐项验）

1. **群等级**：进一个群聊，看名牌旁徽章——成员等级应先显示已知值、数秒内经 bulk+ext 两轮确认收敛到真实 LV（注意 LV1 成员有约 8 秒候选复核期，期间详情显示「LV1 待确认（复核中）」属正常）；长按头像看详情弹窗的等级与 ext 积分；冷启动重进同群，等级应立即出现（持久化）。异常时回传 logcat 中 `[群等级]` 日志行。
2. **表情回应**：长按一条有回应的消息→「查看表情回应」，明细人数与名单应与气泡 chips 一致；chips 显示在气泡下方（自己的消息靠右、他人的靠左），只有计数 >0 的才显示；全程无发送动作。
3. **改群昵称（手填 CK）**：只填手填 CK（不扫码）→ 群资料页改自己名片、长按成员改其名片，均应直接成功不再提示扫码；若 CK 真缺键，提示会点名缺哪个键（uin/skey/p_skey）；手填 CK 被判未登录时不会被清掉，会自动改用扫码那份再试。
4. **发布群公告**：群主/管理员号在群资料页点「发布群公告」发布一条——应成功（psKey 已改走宿主票据服务）；普通成员号点发布应得到「没权限」类提示而非 server upload err。
5. **新功能逐项**（开关都在基础设置页「QQMax 增强」节、默认全开）：
   - 输入状态：私聊时对方打字，标题栏副标题出现「对方正在输入…」（或对方自定义状态文案）；
   - 左滑回复：聊天里左滑一条消息，松手应拉起带引用的输入框；
   - 好友分组：联系人页好友段应按 QQ 分组出现「组名 · 人数」小标题（首次打开先显示缓存分组、随后刷新）；
   - 会话搜索：会话列表顶部搜索框输入名字，能筛出会话并点开；
   - 视频流式：点开一个未下载的视频，应直接在线播放（此项最需要真机结论；若打不开请回传 logcat `[视频流式]` 行，并可先关开关恢复原行为）；
   - 表冠缩放：打开大图旋转表冠（或按音量键）应缩放；
   - 群助手：模块主页「群助手」行打开聚合页，能进群、能切「消息免打扰/屏蔽」档位；
   - 群邀请处理：模块主页「群邀请处理」行，有待处理邀请时能同意/拒绝（无邀请时显示空态属正常）。
6. **界面观感对照**：增强模块设置主页、基础设置页、多账号页、扫码页与各弹窗——应为纯黑底、深灰圆角卡片（20dp）、蓝色开关（49×28 自绘）、分组标题灰蓝色，与 M2.6 设置页观感一致；行与开关位置数量与之前一致（主页 9 行、基础设置增强节 10 个开关）。
7. 常规回归：多账号切换、单人禁言、图片预览再发送、邮箱卡片开关、全部标为已读各点一次确认未被本轮改动波及。

> 注：本包仍为 testkey 签名，不能覆盖原版 1.2.4（须先卸载原版）；1.2.5 历代包之间可直接覆盖。未真机验证项：上述全部新移植功能均为静态验包通过、待本清单复测。
