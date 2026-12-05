# QQMax 增强模块 2.0.0 · 反馈页自动识别崩溃日志 + BackNav 堆叠修复 + 版本号升 2.0.0

**versionName 2.0.0 / versionCode 14，新 MD5：cc6464a08df3ab1efe3196b0daea124f**（基线 09c0de07… 即 1.2.5/13，testkey 同证书可直接覆盖安装；成品改名交付为 `QQMax_module_2.0.0.apk`，不再覆盖 1.2.5 同名文件）

本轮三件事：①「问题反馈」页加「自动识别最近的崩溃日志」按钮；②修设置主页「✕ 退出」重复堆叠；③版本号按 lan 新口径升 2.0.0/14。

## 一、自动识别按钮（classes5 · FeedbackPage）

**按钮位置**：反馈页（`com.tencent.qqlitepro.ui.FeedbackPage.show`）的「崩溃日志（仅功能异常可附）」卡片内，插在卡片标题正下方（卡片子视图 index 1）、日志条目列表之上。样式与该页现行规格一致：TextView 按钮，文案「自动识别最近的崩溃日志」，13sp 本页强调蓝（-0xff6601，即 0xFF0099FF，与「关闭」「提交反馈」同色系），背景为日志行同款 GradientDrawable（填充 -0xe3e3e4、圆角 8dp、1dp 蓝色描边），上下内边距 8dp、居中。点击监听为新增类 `FeedbackPage$8`（捕获与手动行点击 `FeedbackPage$3` 完全相同的 ctx / entries / selEntry / rowList）。

**日志来源与条目切分口径（与页面现有列表完全一致，未另起解析）**：列表数据来自 `CrashLog.readEntries()`（classes8），它读宿主崩溃日志文件（信息页标注路径 `/storage/emulated/0/Android/data/com.tencent.qqlite/files/crash/crash.log`，由 `CrashLog.crashFile()` 定位）：按行扫描，`detectKind()` 命中标题行即开新条目（`[模块异常]` / `[异常]` / `[启动]` 前缀行，或含 `==========` 的分隔头），`========== END` / `===== END` 收尾；kind=「启动」的记录在 flushEntry 阶段被丢弃、不进列表；条目按 `kind|title` 去重（保留首次出现）；文件为追加写（append），故**列表顺序 = 文件顺序 = 旧 → 新，末尾即最近**。按钮直接复用页面已加载的同一份 entries 列表，不重读文件、无第二套口径。

**崩溃判定规则（两档，从列表末尾向前扫）**：
- 第一档「真崩溃」：kind ∈ {未捕获异常（`========== CRASH` 头）、宿主崩溃（Watchdog）、宿主闪退、模块异常、异常}——都是带异常堆栈/崩溃标记的条目。命中即选，提示「已附上最近一条崩溃日志（时间）」。
- 第二档（仅当全表无第一档时）：kind ∈ {宿主卡死、应用卡死、主线程卡顿}——卡死/卡顿类异常事件（带线程堆栈，非崩溃），命中提示「已附上最近一条异常日志（时间）」以示区别。
- 永不充数：kind=「启动耗时」（如截图里 `[启动耗时] 启动耗时 32239 ms`）、「原始日志」（全文兜底条目）不在任何一档内；两档皆无命中、或条目列表为空（文件不存在/读不到时 readEntries 返回空表）→ 只弹提示「**未找到崩溃日志**」，不改选中态。点击处理全程 try/catch，异常同样落到该提示，按钮不会把页面点崩。

**选中效果与手动完全一致**：命中后写同一个 `selEntry[0] = 目标下标`，并逐行调用与 `FeedbackPage$3` 点击相同的 `styleLogRow(ctx, row, entry, k == 目标)` 重绘（● + 蓝描边高亮）。提交逻辑（`FeedbackPage$7` 在提交时读 selEntry/entries）零改动，手动点行选择保持原样。

## 二、设置主页「✕ 退出」重复堆叠修复（classes10 · BackNav / HomeRows / BasicRows / M3x）

**触发路径（据 lan 截图定谳）**：主页顶部「增强模块设置」标题块 +「✕ 退出」行整组出现 3 份且逐层缩进——壳页面重进/重建时，`renderMenu` 渲染进了一个嵌在上一份页面树里的 group，旧页的标题块与退出行没有被清掉，新页又在内层重建一份，于是每进一次主页就多裹一层 [标题块 + 退出行]。原有守卫失效的原因与 xi2.9 会话搜索栏那次同类：HomeRows 的幂等只靠子树文本扫描 + `BackNav.hasBar` 子树查 tag，标记/残留一旦落在当前 group 的父级包装层上就永远查不到、拦不住。

**修法（三层）**：
1. **注入标记上移**：BackNav 新增 `INJECTED` WeakHashMap 标记（`markInjected/isInjected`）——标记存在类里而不占 View 的 tag 槽（tag 槽已被手势的 SHELL_TAG 占用，这正是旧守卫会丢标记的原因之一）；HomeRows / BasicRows 注入完成时打标，重复投递时配合原文本扫描双查。
2. **注入前查整棵树 + 祖先链**：HomeRows.insertRows / BasicRows.appendRows 开头先跑 `BackNav.pruneStaleShell(group)`：从当前页 group 沿父链上溯（≤12 层），每一层里凡是不在「通往当前页」路径上、子树中却带 BAR_TAG 的子视图，整棵剪除——BAR_TAG 只存在于我们注入过的壳页面，宿主 UI 不带此标记，剪的必然是上一轮渲染的残留（旧标题块、旧退出行、旧行一并清掉）。**对已堆叠的存量页面同样有效**：装上本版后进一次主页即自愈。
3. **收尾去重**：注入与 `M3x.skinSettingsList` 之后再跑 `BackNav.dedupeBars(group)`（保留最上方一份 bar，其余移除）；skinSettingsList 自身也加了直子级 bar 去重（保留第一个）。重复投递提前返回的分支同样执行 prune + dedupe，不再是「发现重复就什么都不做」。

改动以 Java 源码修改后重编译、家族级 smali 合并回当前 dex：重编全树与基线逐文件对照（忽略 .line）差异恰为 AccountPage / BackNav / BasicRows / HomeRows / M3x 五个文件，其余家族逐字节沿用基线 smali。

## 三、版本号 2.0.0 / code 14

- AndroidManifest.xml 二进制原地补丁：versionCode 类型化数值 13 → 14；versionName 串池条目 `1.2.5` → `2.0.0`（UTF-16 等长替换，文件长度不变）。aapt2 badging 与 apktool 解包双向核对为 2.0.0 / 14。
- 信息页版本显示本就动态读 versionName，自动显示 **v2.0.0**；其两处兜底文案 `"v1.2.5"` 同步改为 `"v2.0.0"`（classes9 SettingsInjector，smali 对照恰好这两行）。
- 展示性写死字符串：classes10 AccountPage 的分类副标题「QQMax 增强模块 1.2.5 新增」→「QQMax 增强模块 2.0.0 新增」。全包检索：成品 dex 中 `1.2.5` 残留 0。
- **功能性常量未动**：SettingsInjector 的 `MODULE_VER`（"1.2.4"，版本比较逻辑用）与 classes9 里其余 `1.2.4` 字样逐字保留，不属展示文案。

## 验包结果

- 逐条目 MD5 对照：仅 AndroidManifest.xml、classes5.dex、classes9.dex、classes10.dex 与 META-INF 三件签名文件变化，其余 24 个条目逐字节一致，各条目压缩方式保持不变（resources.arsc 仍 STORED）。
- apksigner verify：v1/v2/v3 均 true，证书 SHA-256 a40da80a… 与基线一致；aapt2 badging：com.tencent.qqlitepro，versionName 2.0.0 / versionCode 14。
- apktool 解包 0 报错，apktool.yml 核对 2.0.0 / 14。
- 宽参审计（fix273/audit_wide.py，全包 dexdump）：1394 条宽参 invoke 寄存器列表与参数宽度全匹配，0 不符；全包 dexdump Invalid register 0。
- 新代码实存：classes5 中 `FeedbackPage$8`（含 isCrashKind/isFaultKind/onClick）与 show() 内的按钮构建 + `$8.<init>` 调用点在最终 dex 中可查；classes10 中 pruneStaleShell/dedupeBars/markInjected/isInjected 实存；功能锚点 CmiLevel/WebMute/ChatMenuSkin/GroupInvite/InputStatus 等逐项在册（本轮未动任何功能类，注册清单 21 项保持）。
- 无遥测新增（xtctoolkit 全包计数与基线同为 3，均为作者基线自带、未改动）；官方群门禁未带回；BulletinPublish / publishGroupBulletin 仍 0 残留。

## 复测清单

1. **自动识别**：先造一条真崩溃（或等下一次崩溃后），打开问题反馈页，点「自动识别最近的崩溃日志」——应自动高亮选中最近一条崩溃类条目（不是启动耗时那条），并弹「已附上最近一条崩溃日志（时间）」；提交后附带的就是这条。若日志里只有启动耗时记录，点按钮应只弹「未找到崩溃日志」、选中态不变。
2. **堆叠自愈**：直接覆盖安装本版，进设置主页——标题块与「✕ 退出」应只剩一份；反复进出主页/基础设置多次（主页→基础设置→返回→再进主页），恒为一份，不再逐层缩进。
3. **版本**：模块信息页版本显示 v2.0.0；设置里分类副标题显示「QQMax 增强模块 2.0.0 新增」；系统应用信息里版本 2.0.0，可直接覆盖 1.2.5 安装。
4. **回归**：主页各行（多账号切换/扫码获取CK/群助手/群邀请处理等）点击照常；基础设置开关照常；右滑返回与「✕/‹」钮照常；反馈页手动点行选日志、提交反馈照常。

工作区：`~/workspace/qqmax/crashpick/`（src/ 为本轮 classes10 Java 源码快照，work/ 为构建过程件）。
