# QQMax 增强模块 1.2.5 更新报告

日期：2026-12-04。基线：lan 提供的模块 1.2.4（`QQMax_____1.2.4_3_d03s.apk`，MD5 `db6351e4…`，包名 `com.tencent.qqlitepro`，versionCode 12，9 个 dex，Xposed 入口 `assets/xposed_init` → `com.tencent.qqlitepro.MainHook`，宿主 `com.tencent.qqlite`）。

本次把 QQ Max 内置版（xi 系列）里已验证的两个功能反向移植进模块本身：**① QQ 本体多账号登录/切换；② 单人禁言（网页接口）**。成品：`QQMax_module_1.2.5.apk`，versionName **1.2.5** / versionCode **13**，MD5 **`3c1c7d6074d985c907b1a2e79e4b6c0f`**，2.0 MB。

## 包体构成（改动面）

- 原 9 个 dex 中 **8 个逐字节未动**（classes.dex、classes2–5、classes7–9 与原包 cmp 一致）；`AndroidManifest.xml` 只改 versionName/versionCode（等长字符串原地改 + 整数属性改值，其余字节不动）。
- **classes6.dex 定点补丁两处**（MainHook 所在 dex，baksmali 前后 diff 确认只有 `MainHook.smali` 与 `MainHook$3.smali` 变化，且仅为插入块）：
  1. `MainHook$3.run()` 末尾（模块自己的 `SettingsInjector.patch(...)` 调用之后）：新增一段独立 try/catchall 包裹的调用 `QqMax125.installSettings(hostClassLoader)`。
  2. `MainHook.retryLateInstalls()` 开头（`sHostCl` 非空校验之后）：同样隔离地调用 `QqMax125.install(hostClassLoader)`。
- **新增 classes10.dex**：全部新代码，89 个类，包名 `com.tencent.qqlitepro.qqmax.*`（AccountSwitcher / AccountPicker / AccountPage / WebMute / WebLoginUI / WebAccounts / AutoCk / GroupAdminMenu / EntryHooks / QqMax125 / Kernel / Cfg / Refl / HostCl / DarkInput / DarkConfirm / StyledMenu / StageLog）。Xposed API 只作编译期桩，运行时由框架提供，未打进包里。
- 作者原有的门禁、强制公告、遥测等逻辑**原样未动**；本次没有新增任何上报/遥测代码。

## 功能一：QQ 本体多账号登录/切换

移植方式（语义与内置版 fix21–25 完全一致，挂载改 Xposed hook）：

- **切换配方不变**：MSF `getLoginedAccountList` 取账号库 → 逐个补 `_isLogined/_nickName/_faceUrl/_loginTime` 等属性 → `setLastLoginUin` + `setSortAccountList` → `MobileQQ.createNewRuntime` 翻转运行时；切换确认成功后自动重启应用进程（AlarmManager 拉起 + killProcess）；加号添加新账号走宿主原生扫码登录页。差异仅在于：内置版是同进程直调宿主类，模块版把全部宿主类引用改走**宿主 ClassLoader**（新增 `HostCl` 持有 MainHook 传入的宿主 CL），业务代码逐行对应内置版。
- **入口 1（设置页）**：hook 宿主 `moye.wearqq.SettingsActivity.buildCategories`——正是模块自带 `SettingsInjector` 注入「增强模块设置」用的同一个方法——在返回列表末尾追加一个 `SettingsCategory`，名称「多账号与禁言」，点击打开本功能页（多账号切换 + 网页 CK 管理，界面与流程照内置版设置页：账号卡片切换/删除、添加新账号、网页 CK 填写、网页登录获取 CK、网页 CK 账号切换）。
- **入口 2（登录页）**：hook 宿主登录页「切换账号」按钮的合成监听类 `d.c.k.a.c.b.a.onClick(View)`（内置版当年就是往这个方法里插的调用点）做前置 hook：有可切换账号时弹账号选择器并吞掉原生跳转；无可切账号时放行，宿主原生逻辑跳扫码登录（即加号语义）。
- 删除账号走宿主 `ILoginApi.removeAccount`，与内置版一致。

## 功能二：单人禁言（必达项）+ 全员禁言/踢人（顺带）

- **挂载点**：群聊消息长按菜单的注入改为两级 hook——主：宿主 `momoi.mod.qqpro.hook.aio_cell.GroupAvatarHook.bindAvatar(widget, record)` 后置 hook（内置版的 `GroupAdminMenu.attach` 本来就插在这个方法头，两边语义对齐）；兜底：`BaseWatchItemCell.i(View, item)` 后置 hook（模块自带 UiPatcher 的绑定点），从 item 的 `d` 字段取 MsgRecord、在视图树里找 AIOCellGroupWidget。菜单项：禁言 10 分钟 / 1 小时 / 1 天 / 7 天 / 30 天 / 自定义时长 / 解除禁言 / 全员禁言 / 解除全员禁言 / 踢出群聊（内置版 xi2.7.1 后加的「分享群聊」一行未带，那是内置版增项、非模块 1.2.4 语义）。
- **单人禁言走网页接口，不走内核**：内核 SSO 禁言对手表版未开放（-10122）这条死路没有碰。流程与内置版已验证路径一致：CK 取自 WebView 登录 `qun.qq.com` 收割（`WebLoginUI` 照搬：加载 member.html、扫码后收割三域名 Cookie 存档、多账号切换）；**点禁言发现没 CK 时直接拉起网页登录页，扫码保存后回来即可用；已有 CK 被服务器拒（ec≠0）绝不拉页**；解析 skey/p_skey → bkn = hash33 → POST `set_group_shutup`（qinfo.clt.qq.com 主、qun.qq.com 备）；成败以服务器返回的 `ec` 为准回 Toast。手填 CK（`webmute_ck`）优先于收割 CK，与内置版一致。
- 全员禁言/踢人走宿主内核接口的**反射调用**（模块里不能直调宿主类，按方法名+参数个数在宿主 GroupService 上查找 `setGroupShutUp`/`kickMember`，结果回调走动态代理），成败同样以宿主/服务器回执为准。与单人禁言分开：这两项依赖群主/管理员权限与宿主接口可用性，不影响单人禁言的网页路径。

## 配置与存储（与内置版的差异说明）

- 任务书要求「沿用模块自己的存储体系」——核查后：模块自带的 `util/Config` 用的就是宿主 `filesDir/qqlite_settings.json`，与内置版 `Cfg` 是**同一个文件同一套键**。因此新代码直接沿用内置版的键名与格式：`webmute_ck`、`webview_accounts`（JSON 数组：uin/ck/ts）、`webview_active_uin`，并保留 `webview_ck`/`webview_ck_ts` 旧键镜像。效果：同一台设备上内置版和模块版的网页 CK 互通，无迁移成本；差异为零，特此说明。

## 门禁语义（按模块原语义）

模块原有流程：门禁（加群校验）未过时只注入设置页外壳（`SettingsInjector` 在 `handleLoadPackage` 里延迟 3 秒就跑，早于门禁），功能 hook 全部等门禁通过后才装（`retryLateInstalls` 由门禁通过后的 Activity onResume 驱动）。本次严格照此：

- 设置行「多账号与禁言」随外壳一起出现（门禁前可见）；**点击时先查 `MainHook.isGroupPassed()`，未过门禁弹模块原有的 `NOT_IN_GROUP_TIP` 拒绝**，与模块自家「增强模块设置」的点击行为完全一致。
- 登录页选号、长按禁言菜单这两个功能 hook 只在 `retryLateInstalls`（门禁通过后）里注册，**门禁未过不可用**，与模块其他功能 hook 的待遇相同。

## 签名与安装注意事项（重要）

- 我们没有模块作者 TraeWork 的私钥，本版用 QQ Max 同一 **AOSP testkey** 签名（证书 SHA-256 `a40da80a…`，与内置版 QQ Max 相同）。
- 因此**不能覆盖安装原版 1.2.4**：必须先在系统里卸载原模块，再安装本版 1.2.5。
- LSPosed/Xposed 启用方式不变：启用模块、作用域仍只勾宿主 **`com.tencent.qqlite`**，然后重启宿主/设备生效。模块自身的门禁（加群）流程与原版完全一致，本版没有绕过也没有改动。

## 验包证据（本机已验）

- `apksigner verify -v`：**v1 / v2 / v3 均为 true**，签名证书为 AOSP testkey。
- `aapt2 dump badging`：`package='com.tencent.qqlitepro' versionCode='13' versionName='1.2.5'`，minSdk 21 / targetSdk 30 与原版一致。
- `assets/xposed_init` 内容仍为 `com.tencent.qqlitepro.MainHook`。
- dex 对比：8 个原 dex 与原包逐字节一致；classes6 仅两处插入（baksmali diff 实证）；classes10 为新代码（89 类）。
- 关键挂载点/字符串在最终 dex 中实存：`buildCategories`、`SettingsCategory`、`多账号与禁言`、`d.c.k.a.c.b.a`（登录页监听类）、`GroupAvatarHook`、`set_group_shutup`、`getLoginedAccountList`、`createNewRuntime`、`qqlite_settings.json`。
- 宽参审计（fix273/audit_wide.py）：classes10 共 33 条宽参 invoke、classes6 共 15 条，**全部寄存器列表与参数宽度匹配，0 处不符**；无 Invalid register（smali 3.0.3 回组装成功即含此校验）。

## 待 lan 在 LSPosed 环境实测清单（本机无 Xposed 环境，未验）

1. **多账号切换全链**：设置页出现「多账号与禁言」行 → 账号页列出 MSF 账号库全部号 → 切换 → 自动重启 → 冷启动落在新号会话；删除账号；添加新账号（扫码）后入列。
2. **登录页选号**：退出登录到登录页 → 点「切换账号」→ 弹选择器选号切换成功；账号库为空/无可切账号时放行原生扫码。
3. **单人禁言全链**（需群主/管理员身份）：群聊长按成员 → 无 CK 时点禁言应直接拉起网页登录页 → 扫码 → 自动保存 → 回来再点禁言成功（Toast 以服务器 ec 为准）；预设五档 + 自定义 + 解除各验一次；有 CK 被拒时不应再拉登录页。
4. **顺带项**：全员禁言/解除、踢人各验一次（宿主内核反射路径，未过则只影响这两项，不影响单人禁言）。
5. **门禁回归**：未过加群门禁时点「多账号与禁言」应弹原版提示且功能不可用；过门禁后一切正常；模块原有其他功能（防撤回、群发等）不受影响。
6. 网页 CK 与内置版互通：若同机装过内置版 QQ Max 且存过网页 CK，模块版应直接可用、无需重新扫码。
