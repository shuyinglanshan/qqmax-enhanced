MD5 62da10227dbbbf5abc1ec8e9cdd43052 —— QQMax 增强模块 1.2.5（versionName 1.2.5 / versionCode 13 不变）邮箱会话卡片修复 + 官方群门禁移除报告（mailcard）

基线：47c4e6e0…（module-125-rename-report.md）。本轮换 classes6.dex 与 classes9.dex（家族级 smali 合并），其余 dex 与 resources.arsc、res 逐条目 MD5 与基线全同（逐条目对照仅 classes6.dex、classes9.dex 与签名三件变化，resources.arsc 仍 STORED、无 extra field）。testkey 签名（证书 SHA-256 a40da80a…），apksigner v1/v2/v3 全过，aapt2 读数 1.2.5/13，apktool 完整解包 0 报错，classes6+classes9 宽参审计 370 条宽参 invoke 0 不匹配，smali 组装 0 Invalid register。归一化 smali 对照（同一 baksmali 3.0.3 反汇编基线与新 dex）：classes6 仅 MainHook.smali 两处方法体变化；classes9 仅 ChatCardInjector 家族（存根 1 类 → 37 类）、QqKernel.smali 一处方法体、SettingsInjector.smali 一处调用 nop，其余文件逐字节同源。功能注册清单（rename 报告的 20 项 + trio2 的 9 个新增点）逐项复核：注册点所在的 classes10 与 MainHook 的 handleLoadPackage / onGatePassed 安装链本轮逐字节未动（MainHook diff 严格限于两个 toast 方法体），全部在册；门禁相关项按本轮要求标注为「已移除」（见第二节清单）。无新增上报；强制公告（ForceNoticeInjector）与作者遥测（QqMaxReporter）本轮均未动。**仍须先卸载旧版再装（testkey 不能覆盖作者原版 1.2.4；覆盖本模块自己的旧版可直接装）。**

---

## 一、QQ 邮箱会话卡片不显示：断点与修复

### 断点（证据）

不是键不一致、不是注册缺失，而是**实现本体根本不存在**：

- 开关侧完好：设置页「QQ邮箱功能」开关写 `Config.setMailEnabled()`（与模块其他开关同文件同机制落盘），并调 `ChatCardInjector.setMailEnabled(z)`；卡片侧读的也是同一个 `Config.mailEnabled()`。键与读写两端在最终 dex 逐项核对一致。
- 注入侧是空壳：当前包 classes9 里的 `com.tencent.qqlitepro.hook.ChatCardInjector` 是作者在 **1.2.4 里亲手掏空的存根**——常量 `CARD_RENDER_ENABLED = false`，`patch()` / `refreshChatList()` / `setMailEnabled()` / `installActivityPauseMenuDismiss()` 全部是空方法。MainHook 的调用点都在（`ChatCardInjector.patch(classLoader)` 等齐全且被注册调用），但调进去什么都不发生。这与本项目早先的 module-124-diff.md 第 2.2 节记录完全吻合：「ChatCardInjector 被掏空……QQ 邮箱会话卡片在 1.2.4 实际停用」（当时只记录未处理，因为内置版未移植邮箱；模块侧 lan 一直没用这个开关，直到本轮开启才暴露）。
- 对照原版：1.2.2 的 ChatCardInjector 是 1683 行完整实现（hook `RecyclerView.setAdapter` → 识别会话列表适配器（类名含 Recent/WatchRecent/Chats 或首项为 RecentContactChatItem）→ 在 0 号位插一个 CARD_TYPE=-10 的卡片槽，getItemCount +1、onCreateViewHolder/onBindViewHolder 在卡片位短路自绘，点卡片打开模块邮箱页）。

### 修法

把 1.2.2 的 ChatCardInjector 全家（37 个 smali 文件）以 smali 级移植进 classes9，替换存根。移植前做了全量引用核对：

- 家族对模块自身的 17 个方法引用、全部字段引用、43 个类型引用逐项在当前包 10 个 dex 里查实存在，**只差一个**：1.2.2 的 D8 合成桥类 `QqKernel$$ExternalSyntheticApiModelOutline0.m(Consumer, Object)`（仅 1 处调用，语义就是 `consumer.accept(obj)`）。处理：该调用点直接改写为 `Consumer.accept` 的 invoke-interface，不引入外来类。
- 1.2.4 存根比 1.2.2 多出的 4 个 API（`anyActivityPublic` / `mainRecyclerView` / `installActivityPauseMenuDismiss` / `invalidatePlanCache`）在当前包里有真实调用方（PluginAPI、QzoneDynamicHook、QqKernel、MainHook），全部保留：`anyActivityPublic` 用存根原实现（基于家族已有的 `allActivities()`），`mainRecyclerView` 及其 `sMainRecyclerView` 字段原样保留，其余两个保留存根的空实现（与基线行为一致）。移植后最终 dex 实证：家族 37 类齐全，`CARD_RENDER_ENABLED` 0 残留，`patch()` / `refreshChatList()` / `setMailEnabled()` 均为真实代码。

### 显示条件（说清）

- 开关开 → 会话列表顶部（0 号位）出现「QQ 邮箱」卡片；**不需要先配置邮箱**：未配置时卡片副文案显示「未配置QQ邮箱信息」，点卡片打开模块邮箱管理页去配置；配置后显示未读数/最新邮件摘要（数据来自模块邮箱轮询写入的 Config 邮箱收件箱字段）。
- 开关关 → `isTarget()` 转假，getItemCount 不再 +1，卡片位消失（双向都成立：注入 hook 只决定「占不占位」，占位与否每次绑定都实时读开关缓存，开关切换时 `setMailEnabled` 同步刷新缓存并触发列表刷新，不用重启宿主）。
- 前置：卡片注入发生在模块功能全量安装之后（MainHook 安装链内），本轮第二节门禁移除后安装不再受官方群状态影响。

## 二、官方群门禁移除

### 原判定逻辑与拦截范围（查实）

- 校验本体：`QqKernel.queryOfficialGroupState(timeout)`，官方群号 **801524531**。判定顺序：进程内已确认标记 → 本地落盘确认记录（SharedPreferences `qqlitepro_gate / official_group_confirmed_at`，30 天有效）→ 内核群列表查该群号 → 会话列表扫描该群会话 → 群资料查询交叉验证；返回 TRUE（已加入）/ FALSE（确认未加入）/ null（数据未就绪不下结论）。
- 拦截点：`MainHook.handleLoadPackage` 在装完「状态 + 设置入口」后判断 `sGroupPassed`：未通过则只启动门禁校验（`startGroupGate`：注册内核推送回调、hook Activity.onResume 反复重校验、快速重试 25 次）然后**直接 return，一个功能 hook 都不装**；只有校验通过（`onGatePassed`）才回头全量安装全部功能。未通过且复核确认后弹提示「您尚未加入官方群聊，请前往模块界面扫码进群后重启应用」；通过时弹「已加入官方群聊，模块功能已生效」（受「官方群加入提示」开关控制）。设置页另有门禁状态行（官方群状态 +「立即检测」按钮，走 `MainHook.recheckGroupNow`），模块自家 MainActivity 有状态显示与「刷新官方群门禁」按钮（仅信息展示，其可见性读 `isGroupPassed()`）。
- 消费方全表（最终 dex 检索）：`queryOfficialGroupState` 的调用方只有 MainHook 家族（初始门禁、快速重试、手动重检、复核）与 QqKernel 自己的 `hasOfficialGroupSession`（无外部功能调用）；HttpApiServer / PluginAPI 不查门禁。**强制公告（ForceNoticeInjector）不依赖门禁校验，两者代码不耦合**，本轮未动公告。

### 移除方式（恒通过 + 摘除提示）

1. **校验恒通过**：`QqKernel.queryOfficialGroupState(J)` 方法体整体替换为 `return Boolean.TRUE`（最终 dex 反汇编实证：方法体仅剩 `sget-object Boolean.TRUE; return-object`）。所有校验路径（初始、重试、手动重检、复核）自此恒通过，`onGatePassed` 在宿主就绪后即触发全量安装，功能不再受是否在官方群影响；本地确认记录的读写、群列表预热等残余代码仍在但只走恒真分支，无实际作用。
2. **加群/门禁提示摘除**：`MainHook.toastNotInGroupTip()` 与 `MainHook.toastGateResult(String)` 两个方法体整体置空（return-void）。前者是「未加入官方群」提示的唯一出口，后者是全部门禁类 toast 的唯一出口（已加入生效提示、手动重检的未加入/无法确认提示都走它）；调用点仍在但被调方为空操作，最终 dex 实证两方法 registers 已收至最小、无任何 Thread/Toast 代码。diff 严格限于这两个方法体，同类的 `toastUpdateNoticeIfOutdated`（更新提示，非门禁）未动。
3. **设置页门禁状态行摘除**：SettingsInjector 里 `addGateStatusRow(...)` 的唯一调用点替换为 nop（方法本体保留为死代码，永不再被调用）；设置页不再出现「官方群状态 / 立即检测」卡片。
4. 保留未动并说明：「官方群加入提示」开关（Config.groupToastEnabled）仍在基础设置页，但它控制的 toast 已随门禁一并摘除，开关现为空操作；模块自家 MainActivity 里的官方群号/二维码/「刷新官方群门禁」按钮属作者信息页，不拦截任何功能（其按钮在门禁恒通过后按原逻辑自动隐藏），本轮未动，如需连信息页一起清可再开一轮。作者遥测 QqMaxReporter 未新增、未恢复、未改动。

### 验证证据

- 最终 dex 中 `queryOfficialGroupState` 方法体 = 返回 Boolean.TRUE 两条指令（dexdump 实证）；`hasOfficialGroupSession` 委托它，恒真。
- 最终 dex 中 `addGateStatusRow` 的 invoke 计数 1 → 0；两个 toast 方法体为空。
- 归一化 diff 证明 classes6 仅 MainHook 两方法体、classes9 仅 QqKernel 一方法体 + SettingsInjector 一处 nop + ChatCardInjector 家族变化，门禁摘除未波及任何功能安装链（handleLoadPackage / checkGroupAndInstall / onGatePassed 本体逐字节未动）。

## 三、复测清单

1. **邮箱卡片（开）**：模块设置里开「QQ邮箱功能」→ 回到 QQ 会话列表，顶部应出现「QQ 邮箱」卡片（未配置邮箱时副文案为「未配置QQ邮箱信息」）；点卡片应打开模块邮箱管理页。
2. **邮箱卡片（关）**：关掉开关 → 回会话列表，卡片应消失（不用重启宿主）。
3. **门禁移除**：功能全量生效与是否加入官方群 801524531 无关（退群/未加群状态下重启宿主，功能照常注入）；启动时不再出现「已加入官方群聊，模块功能已生效」提示，更不会出现「尚未加入官方群聊」提示；模块设置页里不再有「官方群状态 / 立即检测」卡片。
4. 顺带回归：多账号切换、扫码获取 CK、单人禁言、群等级徽章、查看表情回应等既有功能各点一次，确认不受影响。

工作目录：`~/workspace/qqmax/mailcard/`（新旧 dex、反汇编树、核验输出都在里面）。
