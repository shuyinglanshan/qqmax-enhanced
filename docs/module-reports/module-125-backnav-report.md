# QQMax 增强模块 1.2.5 · 模块自家页面补返回手段报告

**新包 MD5：7060a30edd4efdeac11419a8db352411**（`~/workspace/qqmax/QQMax_module_1.2.5.apk`，versionName 1.2.5 / versionCode 13 不变；基线包 91517f38…；testkey 签名，证书 a40da80a… 与历代 1.2.5 包一致，可直接覆盖）

## 结论

按 lan 要求，给模块自家页面补了双保险返回手段：**右滑返回手势 + 可见的返回/关闭按钮**，两样都做了。实现统一收口在一个新类 `BackNav`（classes10），没有每个页面各写一份：手势判定（位移 > 屏宽 25% 且横向位移 > 2× 纵向位移）、让行判定、按钮/标题栏构建全在 BackNav 里，各页面只接一行包装/一行标题栏。本轮是全局 UI 改造，**不计新增功能数，仍为 21 项**。

两条路径的返回动作与系统返回完全同义：

- 设置壳页面（主页/基础设置，作者 SettingsInjector 渲染进宿主 SettingsActivity）：按钮与手势都调用宿主 Activity 的 `onBackPressed()`——作者壳自己 hook 了它做分页返回/退出设置，所以走的就是系统返回键的原路，只是绕开了失灵的边缘手势系统。
- 模块自己的 Dialog 页面：按钮与手势执行该页自己的关闭/返回动作（多账号页子页先回主页、主页才关闭，与页内原有 ‹ 语义一致）。

## 接入页面清单

| 页面 | 承载 | 按钮 | 手势 | 返回动作 |
|---|---|---|---|---|
| 增强模块设置主页 | 作者壳 renderMenu（宿主 SettingsActivity） | ✅ 顶栏「✕ 退出」（作者页头之下） | ✅ 壳手势 hook | onBackPressed（退出设置） |
| 基础设置 | 作者壳 buildFang | ✅ 顶栏「‹ 返回」 | ✅ 壳手势 hook | onBackPressed（回主页） |
| 多账号页（主页） | 模块 Dialog（全屏） | ✅ 页头「✕」 | ✅ SwipeLayout | 关闭 Dialog |
| 多账号页 → 多账号切换（子页） | 同上 | ✅ 页头「‹」（原有，改走 BackNav 规格） | ✅ | 回多账号主页 |
| 多账号页 → 网页CK账号切换（子页） | 同上 | ✅ 页头「‹」（同上） | ✅ | 回多账号主页 |
| 扫码获取CK 页 | 模块 Dialog（全屏，WebView） | ✅ 标题行「✕」（新增；原底部「关闭」保留） | ✅（WebView 可横滚时让行） | 关闭 Dialog |
| 群助手 | 模块 Dialog 面板 | ✅ 标题栏「✕」（原底部「关闭」保留） | ✅ | 关闭面板 |
| 群邀请处理 | 模块 Dialog 面板 | ✅ 标题栏「✕」（原底部「关闭」保留） | ✅ | 关闭面板 |
| 本地收藏 | 模块 Dialog 面板 | ✅ 标题栏「✕」（原底部「关闭」保留） | ✅ | 关闭面板 |

共 **7 个页面/面板（含多账号 2 个子页共 9 个界面状态）**，按钮与手势双接入。

样式：字形按钮 48dp 触控区，字形色 #7AA5F8（lan 指定图标蓝）；Dialog 页用居中标题栏（标题 20sp M3x 页标题规格、左侧字形钮、右侧 48dp 占位保持标题居中）；壳页面顶栏 46dp 高、整条可点、M3x 按压反馈。M3x.skinSettingsList 已同步：带 BAR_TAG 的顶栏像页头一样留在卡片外，不会被装进设置卡片。

## 实现要点

- **Dialog 页手势**：`BackNav.SwipeLayout`（FrameLayout）在 `dispatchTouchEvent` 里被动观察触摸流——阈值未到之前事件原样下发给子视图，子视图一点不饿；越过阈值时先给子视图补发一个 CANCEL 收尾按压态，再执行返回，并吞掉该流剩余事件。
- **壳页面手势**：`BackNav.install()`（由 QqMax125.installSettings 装载）hook 宿主 `Activity.dispatchTouchEvent`。只有被 `arm()` 登记过的 Activity、且其 decor 树里仍找得到被标记的壳页面根（renderMenu/buildFang 的 group 打了 SHELL_TAG）时才工作；DOWN 时复查标记不在就永久注销该 Activity 的跟踪。Dialog 是独立窗口，触摸不经过 Activity，这条 hook 不会和 Dialog 页的手势打架。
- **异常兜底**：hook 装载失败只记日志（按钮仍可用）；wrap 失败返回原内容视图（页面照常打开）；顶栏注入失败被各页自己的 try/catch 吞掉（页面照常渲染）；手势观察全程 try/catch，观察者异常绝不影响事件下发。

## 冲突让行处理

- **判定方式**：DOWN 时对触摸点做命中测试，取最深命中视图并沿祖先链回溯到观察根；任一层命中让行条件则整条手势流让行（不触发返回）。
- **让行条件**：① `SeekBar`（含子类）——滑杆拖动不触发返回；② 任一视图 `canScrollHorizontally(±1)` 为真——横向可滚的列表/容器、横向溢出可滚的文本框、以及 **CK 页的 WebView**（网页自身可横向滚动时让给网页；登录页不可横滚时右滑照常关闭）；③ 类名含 ViewPager 的分页容器。
- **纵向滚动**：触发条件要求横向主导（|dx| > 2|dy|），列表上下滑永远不会误触。
- **聊天页左滑回复**：是宿主聊天页上的**左滑**，方向相反、页面不在本轮观察范围（BackNav 从不观察聊天页），零冲突。
- **系统边缘手势**：本轮不拦截、不替换系统手势，原来能用的设备行为不变；新增的右滑是内容区手势，与边缘手势起点不同，互不影响。

## 未接入（边界说明）

| 页面/弹窗 | 原因 |
|---|---|
| 群等级详情 | 走 DarkConfirm.showInfo 信息弹窗，自带按钮关闭路径，按边界不强加 |
| 账号选择器 AccountPicker | 选择型弹窗，自带取消路径 |
| DarkInput / DarkConfirm / 图片预览再发送 | 工具型弹窗，均有明确的确认/取消按钮 |
| 群助手「消息设置」小面板 | 自带「取消」行 |
| 会话搜索 / 好友分组 / 表情回应查看器 | 是对宿主列表 UI 的 hook 增强，不是模块自家页面，无独立页面可加 |

## 构建与验包

- 基线：当前包 91517f38… 内 classes10 的 Java 源码快照（nobulletin/src）+ 本轮改动，javac（Temurin 21，-source 8）→ d8（build-tools 37）→ baksmali → smali 组装 classes10 → 灰包管线重打包（逐条目保压缩方式）→ zipalign → testkey 签名。
- 源码/dex 对照：与已交付 91517f38 的 classes10 smali 全树对照，未改动的家族逐字节一致；EntryHooks 仅 .line 行号与标签命名差异（上一轮 smali 级删除的残留，语义等价，BulletinPublish 检索 0）；新增类恰为 BackNav 家族 6 个 + 各接入页新增的匿名类 10 个，无多余类、无丢失类。
- 逐条目 MD5 对照：仅 classes10.dex 与 META-INF 三件签名文件变化，其余 24 个条目逐字节一致，resources.arsc 保持 STORED。
- apksigner：v1/v2/v3 均通过，证书 SHA-256 a40da80a… 与基线一致；aapt2 badging：1.2.5 / 13。
- apktool 解包 0 报错；BackNav 6 类及全部接入调用点在最终 dex 实存（QqMax125→install、HomeRows/BasicRows→topBar+arm、AccountPage→wrap、WebLoginUI→glyphButton+wrap、GroupAssistant/GroupInvite/LocalFavs→titleBar+wrap）。
- 宽参审计：9,587 条 invoke，0 不匹配；dexdump Invalid register 0。
- 功能注册清单复核：21 项功能注册点逐项在册（本轮只加 BackNav，不动任何功能项）；classes10 内遥测字符串 0（xtctoolkit 仅存在于未改动的作者基线 dex 中，逐字节未动）；官方群门禁未带回（classes9 未动，classes10 的门禁移除逻辑与基线等价）；BulletinPublish / publishGroupBulletin 全 dex 0 残留（上一轮移除保持）。

## 复测清单

1. 设置主页：页头下方出现「✕ 退出」顶栏，点它退出设置页；在页面内容区大幅右滑（超过屏宽 1/4）同样退出。
2. 基础设置：顶栏「‹ 返回」点击回主页；右滑同样回主页；在页面里上下滑列表不误触；拖动页面内滑杆类控件不触发返回。
3. 多账号页：主页页头有「✕」可关；进「多账号切换」子页后右滑回主页（不是直接关）、再右滑才关闭；子页页头「‹」照常。
4. 扫码获取CK 页：标题行「✕」可关；网页不可横滚时右滑可关；若网页内容可横向滚动，右滑优先滚网页（用「✕」关）。
5. 群助手 / 群邀请处理 / 本地收藏：标题栏左侧「✕」可关，面板内右滑可关，原底部「关闭」照常可用；面板内上下滑列表不误触。
6. 回归：聊天页左滑回复照常；在聊天页右滑不触发任何返回（不在观察范围）；系统边缘手势在其他应用/页面行为不变。
7. 若某页顶栏未出现或手势无反应，回传 logcat 中 `[BackNav]` 与 `QQMax125` 开头的日志行定位。
