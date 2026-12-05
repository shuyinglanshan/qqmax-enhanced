# QQMax 增强模块 1.2.5 · 回归修复报告（regress 轮）

新包 MD5：**f96a072fa26538a68cfedb6082148ec1**（覆盖 `~/workspace/qqmax/QQMax_module_1.2.5.apk`；上一包 e5b00c7b… 作废，留存于 `regress/work/prev-e5b00c7b.apk`）
版本仍为 1.2.5 / versionCode 13（lan 定死不升），testkey 签名（证书 SHA-256 a40da80a…），可直接覆盖同系列 1.2.5 旧包。

本轮只动 classes10 一个 dex（源码改 3 个文件：ServerLevel / GroupLevelBadge / EmojiReact），classes9（含文件弹窗滚动修复）与其余全部条目逐字节未动。

---

## 症状一：群等级徽章干脆不显示了

### 逐段实证（最终 dex 层面，先证伪「接线断裂」）

把链路五段逐段在当前包（e5b00c7b）的最终 dex 里核完，**接线全部完好**：

1. 名牌合成 hook 在：GroupLevelBadge.install 由 EntryHooks.install 调用（dex 实存），hook 的是 oneLineNick/twoLineNick；
2. 徽章读的等级来源已正确接到新 ServerLevel：transform 内 `ServerLevel.noteIdentity / itemFor / ensureFetch` 三处调用实存，旧 GroupLevelStore 全包 0 引用（删除干净）；
3. 触发点在：onGroupSeen 由 bindAvatar 后置 hook（EntryHooks$2）+ bindNick hook 双路喂入，MemberLevel 详情走 fetchUins→ServerLevel；
4. ext 配方与宿主结构逐项核对无误（对照 ref-m26 的 jadx 产物：GroupMemberExtReq / MemberExtInfoFilter / GroupMemberExtListResult.memberLevelInfo / MemberExtInfo 字段名全对，回调 onResult(int,String,result) 与读取方式一致；M2.6 官方配方同源）；
5. 开关 show_group_level_badge 读取正常（Cfg.getBoolean，缺省 true；BasicRows 开关行同键实存）。

**关键事实：ext 这条数据源从未被真机证明返回过数据。** 历轮真机上看到的等级值全部来自已删的本地/网页源；ext 失败一直被其他源掩盖。推倒重做后 ext 成为唯一源，它的失败第一次暴露出来。

### 真断点：ServerLevel 自身的健壮性设计（不是接线，是「一次失败、永久死亡」）

1. **永久闩锁**：`extUnavailable` 是个一旦置位永不复位的布尔——nativeGroup 为空 / 方法缺失 / 回调构建失败，任一**瞬时**失败即整进程永久禁用 ext。冷启动刚进群时内核群服务最可能还没就绪，首批请求恰好最易撞这一枪。
2. **asked 毒化**：pump 在**调用之前**就把整批成员写入 asked 集；失败/超时后 ensureFetch 永远不再问这些人（只有详情的 fetchUins 强问，但同样撞闩锁）。即第一次失败 = 这批人本进程内再无机会。
3. **迟到回调被丢弃**：回调只写 resultBox，pump 等满 10 秒就放弃——服务器慢一点，答案回来也没人接。
4. 三者叠加的最可能真机剧本：冷启动首进群 → 首批 ext 请求撞服务未就绪/超时 → 闩锁+毒化双杀 → 整个进程再无任何徽章，且全程无一条日志能指认断点（旧版这条链几乎不打日志）。

### 修法（ServerLevel 重写健壮性语义 + 全链日志）

- 永久闩锁 → **60 秒冷却**（extBackoffUntil），且只有结构性缺失（服务/方法/回调构建失败）才触发；超时与服务器错误码**不**闩锁任何东西；
- asked 改为**回调 code==0 后才标记**；失败批次不标记、按群 15 秒失败节流后可由后续绑定/进群自动重试；强制查询（详情 fetchUins）无视节流；
- 回调改为**直接写缓存**：onResult 一到就解析并写入 GroupData.results，迟到答案也落袋，pump 的 10 秒等待只管节奏；
- 全链补 [群等级] 日志：触发查询（群/已知/待问数）→ 发出请求（群/人数/服务类名）→ 回调成功（code/返回人数）→ 服务器返回逐人原值（uin/level/point/title）→ 写入缓存（本批存入/缓存总数）→ 失败原因（超时/异常 code/冷却中）；徽章侧补节流版「无徽章原因」日志（未追踪到群 / 缓存暂无该成员）与「绑定群」日志。**下次若再报无徽章，一段 logcat 即可定谳是哪一段断的**——若日志显示「发出请求 + 回调成功 + 返回 N 人 + 写入缓存」，而某成员不在返回列表里，那才是服务器真没返回（按 lan 的规矩，这种情况才允许不显示）。

## 症状二：长按菜单里「查看表情回应」消失了

### 实证结论：注册没丢、代码没丢，与 trio 版语义等价

- 最终 dex 里 EmojiReact 类族（9 类）实存，EntryHooks.install → EmojiReact.install 调用实存，install 里对 LongPressMenu.build 的 hook 逻辑与 trio 版逐行一致；
- 对当前包与 trio 包的 EmojiReact / EntryHooks 做归一化 smali diff：**语义差异为零**（仅标签编号、nop、StringBuilder 构造风格、寄存器分配不同）；classes9 的 UiPatcher/ChatCardInjector 与 trio 版也仅弹窗尺寸一处差异。整树重编没有漏注册、没有覆盖。

### 真断点：EmojiReact 独有的 snapshot 前置门（与能用的行唯一的行為分叉）

把同一菜单里**还在**的行（收藏/连续发送，走 MenuRow 框架）与 EmojiReact 对比，找到唯一分叉：

- MenuRow 系：菜单建好后只要有容器有 record 就注入，容器没就绪还有重试；
- EmojiReact（trio 版起就如此）：在注入与重试循环**之前**先做一次 `snapshot(record)`——要求当场能从 record 读出 msgSeq>0 且 peerUid 非空，**读不到就静默 return，重试一次都不安排**。record 在菜单刚建好那一刻字段未就绪（或该消息的 record 形态不同）时，这一行就整场消失，且无任何日志。

这也解释了为何 trio 版在 lan 手里「还在」而这版「不见」：两版代码等价，差别在命中前置门的概率——不是重编丢了行，是这道门一直在赌 record 的就绪时机。

### 修法

- snapshot **移进重试循环**：每次尝试（即时 + 60/180/360/600/1000/1600ms 共 7 次）都重新 snapshot，record 一就绪即可注入，与 MenuRow 系行为对齐；
- 每道门补 [表情回应] 日志：参数不足 / 结果非 View / record 为空 / snapshot 失败（带 record 类名 + msgSeq + peerUid 原值，5 秒节流）/ 容器未找到（将重试）；install 日志带上实际 hook 到的方法签名。

---

## 1.2.5 功能注册清单审计（最终 dex 逐项核对，防再回归）

审计对象 = 本轮最终包 f96a072f 的 classes6/classes9/classes10 反汇编。结论：**全部在册，无缺失**（其中 5 项的接线方式与直觉不同，逐项注明实际注册点）。

| 功能 | 载体类（最终 dex 实存） | 注册/调用点（最终 dex 实存） | 结果 |
|---|---|---|---|
| 多账号切换（主页行） | AccountSwitcher / AccountPage / AccountPicker | classes6 MainHook$3.run → QqMax125.installSettings → HomeRows.install；HomeRows 行点击 → AccountPage | ✓ |
| 登录页选号 | AccountPicker | EntryHooks$3（登录页 hook）→ AccountPicker | ✓ |
| 网页登录获取 CK | WebLoginUI / WebAccounts / AutoCk | HomeRows$12 行点击 → WebLoginUI；基础设置节同行 | ✓ |
| 单人禁言（网页接口） | WebMute | GroupAdminMenu$2 / $AdminLongClick$1 → WebMute | ✓ |
| 全员禁言 / 踢人 / 管理员改成员昵称 | GroupAdminMenu | EntryHooks 长按链 → GroupAdminMenu（内核反射） | ✓ |
| 改自己群昵称（网页端点） | WebCard（set_group_card 端点实存） | MemberCard$1 → WebCard | ✓ |
| 群资料页「我的群昵称」行 | GroupInfoCardRow | EntryHooks.install → GroupInfoCardRow.install | ✓ |
| 群等级徽章 | GroupLevelBadge | EntryHooks.install → GroupLevelBadge.install；transform → ServerLevel.itemFor/ensureFetch/noteIdentity | ✓（本轮修健壮性+日志） |
| 群等级详情（长按查看） | MemberLevel | GroupAdminMenu$AdminLongClick → MemberLevel；MemberLevel → ServerLevel.fetchUins | ✓ |
| 等级数据源 | ServerLevel（getMemberExtInfo 调用实存） | GroupLevelBadge / MemberLevel 触发 | ✓（本轮重做失败语义） |
| 查看表情回应 | EmojiReact（9 类） | EntryHooks.install → EmojiReact.install → hook LongPressMenu.build | ✓（本轮修前置门） |
| 表情回应 chips（常驻） | ReactionChips | 无 install() 设计：EntryHooks$4/$5 绑定 hook 直调 ReactionChips.onBind | ✓ |
| 图片预览再发送 | PicPreview | EntryHooks.install → PicPreview.install | ✓ |
| 图片预览开关行 | BasicRows / PicPreview（键 image_preview_before_send，BasicRows 2 处、PicPreview 2 处实存） | QqMax125.installSettings → BasicRows.install | ✓ |
| 连续发送 | RepeatSend | EntryHooks.install → RepeatSend.install → MenuRow.install 接菜单 | ✓ |
| 本地收藏 | LocalFavs | EntryHooks.install → LocalFavs.install → MenuRow.install 接菜单 | ✓ |
| 全部已读 | MarkAllRead | 无 install() 设计：HomeRows$8 主页行点击 → MarkAllRead.ask | ✓ |
| 模块主页行（多账号/网页CK） | HomeRows | MainHook$3 → installSettings → HomeRows.install | ✓ |
| 基础设置页「QQMax 增强」节开关行 | BasicRows（等级徽章/图片预览两开关） | installSettings → BasicRows.install | ✓ |
| 文件原始信息弹窗滚动修复 | classes9 UiPatcher.showFakeFileInfoDialog | classes9 本轮逐字节未动（MD5 f9cdae05… 与上包同） | ✓ |

整树重编防丢类核对：新 classes10 类清单与当前包 **182 = 182 逐项同名**；归一化 smali diff 显示只有 ServerLevel / GroupLevelBadge / EmojiReact 三个家族有差异，其余 174 个文件语义零变化。

## 验包结果

- apksigner verify 通过（v1/v2/v3），证书 SHA-256 a40da80a…（testkey，与本系列一致，可覆盖旧 1.2.5）；
- aapt2 badging：com.tencent.qqlitepro，versionName 1.2.5 / versionCode 13 ✓；
- apktool 解包 0 报错；
- 逐条目对照（对 e5b00c7b 包）：28 条目中仅 classes10.dex 与 META-INF 签名三件套变化，其余 24 条目 MD5 + 压缩方式全同（resources.arsc / 图片保持 STORED，灰包管线未变）；
- 宽参审计：全包 95,858 条 invoke，寄存器数 = 参数宽度 **0 不匹配**；smali 回装 0 报错、0 Invalid register；
- classes10 dex 版本 035（与历轮一致，d8 出 037 后经 smali 回装）；回装往返归一化一致。

## 复测清单（lan）

1. **群等级**：覆盖装新包 → 重启宿主 QQ → 进任意活跃群聊：消息名牌应出现 LV 徽章（首次进群可能要等几秒、滑几条消息后陆续出现——进群先查一轮，绑定新消息时补显）。若仍无徽章，请回传 logcat 里 `[群等级]` 开头的行（触发/发出请求/回调/写入缓存/无徽章原因各一行，一段就能定谳）；长按群成员 →「查看群等级」详情应显示服务器等级，或明示「服务器未返回等级」。
2. **查看表情回应**：长按任意一条**文本消息** → 菜单里应有「查看表情回应」一行，点开能看到回应明细（谁回了什么表情）；若某条消息仍没有，回传 `[表情回应]` 开头的日志行（会写明 snapshot 失败的字段原值）。
3. 顺带扫一眼别丢功能：设置页主页「多账号切换 / 网页登录获取CK」两行在、基础设置页「QQMax 增强」节两个开关在、发图有预览确认、长按有收藏/连续发送两行——审计表已在 dex 层全核过，真机只需眼过一遍。

工作区：`~/workspace/qqmax/regress/`（src 为本轮源码，work/ 存旧包、审计与中间产物）。
