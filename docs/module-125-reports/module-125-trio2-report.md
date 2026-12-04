MD5 faa7d398104205c6f92028c17163da81 —— QQMax 增强模块 1.2.5（versionName 1.2.5 / versionCode 13 不变）三问题修复报告（trio2）

基线：f96a072f…（module-125-regress-report.md）。本轮只换 classes10.dex（家族级 smali 合并：仅 10 个改动家族从新编译替换，其余 172 类与基线逐字节同源），classes1–9、resources.arsc、res 逐条目 MD5 与基线全同（仅 classes10.dex 与签名文件变化）。testkey 签名（证书 SHA-256 a40da80a…），apksigner v1/v2/v3 全过，aapt2 读数 1.2.5/13，apktool 解包 0 报错，classes10 宽参审计 6,064 条 invoke 0 不匹配（classes1–9 与上轮全包 95,858 条 0 不符的基线逐字节相同），smali 组装 0 Invalid register。功能注册清单审计（regress 报告 20 项）逐项复核全在册，另加本轮 9 个新增点复核全在册。门禁语义未动，无新增上报。**仍须先卸载旧版再装（testkey 不能覆盖作者原版 1.2.4；覆盖本模块自己的旧版可直接装）。**

---

## 问题一：改群昵称（自己/别人）提示「修改失败(4)：no login」

### 根因（CK 有效性链逐段查实）

服务器 ec=4 / em「no login」= 这份 CK 在服务器看来根本没登录。沿链查到三处真实断点：

1. **收割漏了 qinfo.clt.qq.com 的 cookie**（证据：WebLoginUI 收割域名表 COOKIE_URLS 只有 qun.qq.com / qq.com / ptlogin2.qq.com）。set_group_card 端点就住在 qinfo.clt.qq.com 上，而 CookieManager 按 host 返回 cookie——只问 qun.qq.com 时，作用域在 clt.qq.com 的 cookie 键根本读不到，收割出的 CK 可能缺键，拿去请求就撞 no login。
2. **发送前零校验**（证据：旧 WebCard 拿到 CK 直接发）：手填 CK 缺 uin/skey 这类关键键、或 CK 是另一个账号的，都要等服务器回 ec=4 才知道，且旧规则「ec≠0 绝不拉页」把唯一的自愈路径（重新扫码）也堵死了——那条规则是为权限类拒绝定的，对「凭据已死」不适用。
3. bkn 本身没问题：一直由同一份 CK 的 skey（p_skey 兜底）算 hash33，本轮保持。

### 修法（WebCard / AutoCk / WebLoginUI）

- **收割补域**：COOKIE_URLS 加入 `https://qinfo.clt.qq.com`，四域按 qun → qinfo → qq.com → ptlogin2 顺序逐名合并（先到先得，与原三域规则一致）。
- **CK 结构化**：AutoCk.Cred 新增解析出的 ckUin、来源标记（手填 / WebView 账号）、hasSkey；新增 `missingKeys()`（缺 uin 或缺 skey/p_skey 时逐项点名）与 `invalidate()`（精准清掉被判死的那一份：WebView 账号走 WebAccounts.remove、手填清 webmute_ck，其他账号不动）。
- **发送前校验**：缺键直接提示「CK 缺少 XX 字段，请粘贴完整 Cookie 或重新网页登录」，不再发出去撞 4；改自己时再查一致性——CK 的 uin 与当前登录 QQ 不一致则拦下并明示两个账号（尾号），清掉错账号 CK 并拉登录页请用当前账号重扫。
- **失败语义按 ec 分界（规则边界写死在代码注释）**：
  - **ec=4（或 em 含 no login）→ 凭据失效**：作废这份 CK → 拉起 WebLoginUI 扫码重登 → 页面关闭时若已有可用 CK，**自动重试本次改名一次**；重试再撞 4 只报原文，不再循环拉页；ec=4 时也不再试第二个 host（同一份 CK 只会同样答案）。
  - **其他 ec≠0 → 会话有效但被拒（权限等）**：维持原规则——只报服务器原文，绝不拉页、不动 CK。
  - **完全没 CK**：与禁言同款拉登录页，登录成功后同样自动重试一次（此前要点第二次）。

### 复测清单 ①

改群昵称（改自己、改任意成员各一次）：
- 若 CK 已失效：应自动弹出网页登录页 → 扫码 → 关页后自动重试并提示修改成功，不用再点第二次；
- 若 CK 有效：直接成功；
- 故意粘一份缺字段的 CK：应直接提示缺什么，不再出现 (4) no login。

---

## 问题二：有 chips 的消息，长按「查看表情回应」却显示暂无

### 根因

chips 与查看器读的不是同一条记录（证据：代码对照）。chips 的 record 来自消息 cell 绑定 hook（适配器的活记录，emojiLikesList 完整）；查看器的 record 来自 LongPressMenu.build 的 args[2]，是另一条实例——它的 emojiLikesList 可以为空。查看器旧逻辑只信菜单记录：本地列表为空就直接弹「暂无表情回应」，于是出现「气泡下 chips 明明有、长按查看却没有」。另有一个次级毛病：内核名单回调 code=0 但名单为空、人数却 >0 时，明细只显示光秃秃的人数，没有任何标注。

### 修法（ReactionChips / EmojiReact）

- **所见即所查**：ReactionChips 每次绑定时把解析出的 likes 快照存入静态缓存（key = peerUid|msgSeq，并附 peerUid|id:msgId 双键，上限 300 条 LRU；捕获点在 chips 开关与 chatType 判断之前——关了 chips 也照样捕获，含「绑定过且为空」的事实）。
- 查看器 snapshot 在菜单记录 likes 为空时回退查这份绑定快照，非空即采用，并打日志 `[表情回应] 查看器数据来源=气泡绑定记录`；本地列表非空时绝不显示暂无。内核 getMsgEmojiLikesList 退回纯 enrich 角色（只补昵称）。
- 名单回调成功但为空且人数 >0 → 按未取到名单处理，明细行标注「回应者名单未取到，仅显示人数」。

### 复测清单 ②

找一条气泡下有 chips 的消息 → 长按 →「查看表情回应」：应直接列出表情种类与各自人数（昵称名单拉到则附名单，拉不到有明确标注），不再出现「暂无表情回应」。

---

## 问题三：群等级徽章仍不显示

### 与 M2.6 原版逐项对表结论（先排除两个怀疑）

拿 M2.6 的反编译结构与当前实现逐项对过：

- **解析层级无误**：任务书怀疑的「level 藏在子对象」不成立——宿主 GroupMemberExtListResult.memberLevelInfo 是 ArrayList\<MemberExtInfo\>，MemberExtInfo 的 uin/level/point/specialTitle/nickName/strName 全在顶层，我们的 parseResults 读法与之逐字段一致。
- **请求配方一致**：filter 六字段置 1、sourceType=0、uinList=ArrayList\<Long\>、groupCode=long，与 M2.6 的 CurrentMemberInfo 相同。
- **唯一未对齐项 = 服务对象来源**：M2.6 走 `KernelServiceUtil.g()` → 会话的 getGroupService()；我们此前走 KernelServiceUtil.b() 的 impl 再 getService()。理论上指向同一内核服务，但这是链上唯一没对齐的一环。

### 修法（ServerLevel / Kernel / MemberLevel / EntryHooks / GroupLevelBadge）

1. **服务路线对齐 M2.6**：Kernel 新增 sessionGroup()（g() → getGroupService()），callExt 改为会话路线优先、nativeGroup() 兜底，日志打印实际服务类名与 route。
2. **诊断进弹窗（不再依赖 logcat）**：ServerLevel 每群留存 ext 状态（未触发 / 已请求待回调 / 回调 code / 超时）、最近一次回调 code 与返回总人数、以及**原始返回映射（uin → 原始 Item，含 level=0 的行，与正式缓存分开存）**。长按「查看群等级」弹窗底部新增「—— 诊断（ext 原始返回）——」段：直接写该成员的原始 level/point/头衔/昵称，或明确状态（未触发 / 等回调 / 超时 / code 异常 / 返回名单里没有该成员 / 原始 level=0 服务器即如此返回）。lan 一张截图即可定谳。
3. **打开会话即触发全量拉取**：新增 WatchAIOFragment.onResume hook（宿主 dex 已核实该类自带 onResume；当前会话取 momoi CurrentContactKt.getCurrentContact()，已核实返回 native Contact）→ 群聊时先经 api 层 getAllMemberList 枚举全群成员**身份**（只取 uid/uin 教给缓存，绝不读其中的 memberLevel——等级仍只来自 ext 服务器返回，不引入第二数据源），再 ensureFetch 全量问 ext；每群 60 秒节流，枚举不可用时退回对已知成员发问并日志注明。此前只靠新消息 cell 绑定触发，满屏老消息时根本不发问。

### 复测清单 ③

- 进任意群聊：等几秒看消息名牌是否出现 LV 徽章（打开会话已自动全量拉取，不需要等新消息）；
- 若仍无徽章：长按任意成员 →「查看群等级」，把弹窗截图发回——弹窗里已有 ext 原始返回与管线状态，凭截图即可定谳，不用导 logcat。

---

## 构建与验包证据

- 源码：`~/workspace/qqmax/trio2/src/`（基线 regress/src 全量 + 本轮 10 文件改动）；构建：javac --release 8（Temurin 21）→ d8（build-tools 37）→ baksmali/smali 回装 035 → **家族级合并**（全量重编的码形漂移会波及未改类，故按 trio 轮先例只替换 EntryHooks/EmojiReact/WebCard/AutoCk/WebLoginUI/ReactionChips/Kernel/ServerLevel/MemberLevel/GroupLevelBadge 十个家族，其余类用基线 smali 原样；已核实无家族外代码引用这些家族的匿名内部类，家族内编号自洽）→ repack10（逐条目保留压缩方式，resources.arsc STORED）→ zipalign -p 4 → apksigner testkey。
- 归一化 smali 对照：语义 diff 严格限于上述 10 个家族 + 5 个新增类（EntryHooks$6、ReactionChips$LikeSnap、ServerLevel$4/$5、WebCard$Outcome），无家族丢失。
- 逐条目对照基线：仅 classes10.dex（c539c956… → ad43b038…）与签名三件变化，其余全同。
- classes10 类数 187（基线 182 + 新增 5）。
