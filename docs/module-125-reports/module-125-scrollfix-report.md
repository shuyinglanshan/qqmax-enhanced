# QQMax 增强模块 1.2.5（滚动修复 + 群等级推倒重做）— MD5 e5b00c7b66d0bc0dd11a5c960d9bb2e6

新 MD5：**e5b00c7b66d0bc0dd11a5c960d9bb2e6**（与上一包 87c73f02… 区分）。版本号仍 **1.2.5 / versionCode 13**（lan 定死不升）。testkey 签名，与本系列 1.2.5 各包同证书可互相覆盖；仍不能覆盖原作者原版 1.2.4，装过原版的须先卸载。LSPosed 只勾宿主 com.tencent.qqlite。本包同交付两件事：A.「文件原始信息」弹窗滚动修复（classes9）；B. 群等级推倒重做（classes10，单列于第二节）。

---

## 一、「文件原始信息」弹窗划不动

### 先说清一个出处矛盾（如实记录）

lan 截图里的弹窗分节文案「—— 伪装文件识别 —— 识别结果：普通文件/图片（未检出伪装）」「—— 载体信息 —— 类型：图片」，经对**当前模块 APK 全部 dex 做原始字节检索**：这些字符串**不在模块包的任何 dex 中**（0 命中）。它们只存在于**内置版**的移植源码（`port/src/momoi/mod/qqpro/qqmax/LongPressExtra.java` 的 detailText + FakeMedia，宿主 classes7）——也就是说截图那套分节文案是内置版详情弹窗的措辞。模块自家的「文件原始信息」弹窗是原模块 classes9 里的 `UiPatcher.showFakeFileInfoDialog`（白卡片，标题同为「文件原始信息」，正文 5 行：文件名/文件格式/文件大小/文件 MD5/上传时间），与截图标题一致、且与内置版那套是**同一种脆弱构造**（见下）。本轮按任务口径修模块自家这一处（及其同胞「文件详情」弹窗），根因与修法对两边同理；若 lan 真机上打开的确实是模块这一处，装本包复测即可；若打开的是内置版弹窗，请回主线走 xi2.8.1 那条（主代理已在并行处理）。

### 根因（代码证据，非套用内置版结论）

模块两个文件弹窗（`showFakeFileInfoDialog`、「文件详情」`showFileDetailDialog`）构造完全同构：

- 正文是 ScrollView 包一个竖排 LinearLayout（逐行 addView 文本行），结构本身没错；
- ScrollView 的 LayoutParams 是 `LinearLayout.LayoutParams(-1, 0, weight=1.0f)`——**高度 0 + 权重 1，全程没有任何显式高度上限**；
- 弹窗窗口在 `setContentView` **之前**调 `window.setLayout(-1, -1)` 想让窗口全屏。

于是滚动是否成立，完全押在一条脆弱链上：窗口拿到精确全屏高 → 根 LinearLayout 精确高 → 权重把剩余高度分给 ScrollView → ScrollView 才知道自己的视口高。一旦这条链任一环给出 AT_MOST（手表小屏主题/窗口度量差异即可触发），ScrollView 会被按内容全高量出来：它自认为内容全可见、**无可滚动**，超出的行（MD5 等）落在可视区外且没有任何手势能到达——与 lan「到中间就断了、下面划不动」的症状严丝合缝。触摸拦截一项已排除：弹窗内无手势拦截层，根容器也未设拦截，问题纯在度量。

### 修法（smali 层，只动 classes9 的这两处）

把两个弹窗 ScrollView 的 LayoutParams 从 `(MATCH_PARENT, 0, weight=1)` 改为 `(MATCH_PARENT, 屏幕高 − dp(170), 下限钳 180px)` 的**确定像素高**（2 参构造，无权重）：

- 高度来源：`ctx.getResources().getDisplayMetrics().heightPixels − UiPatcher.dp(ctx, 170f)`，170dp 预留给标题行+路径行+进度区+按钮行，弹窗总高因此恒不超屏幕；结果小于 180px 时钳到 180px。
- ScrollView 拿到确定视口高后，内容（5 行信息）超高时按原生机制纵向滚动，手表小屏滑动手势可达底部 MD5 行；窗口 `setLayout(-1,-1)` 未动。
- 寄存器安全逐个核过：第一处借已死的 v6（高度槽）/v10（权重槽）；第二处 v10=0 在后面还被按钮行当 orientation/padding 用、v13=-2 也还活着，故改用已死的 v11（内容容器，挂进 ScrollView 后再无读取）+ v14（权重槽）。两处改后寄存器都在后续代码重写前不被误读；smali 组装 0 报错。

### 回归面

- classes9 的 UiPatcher 里用「ScrollView + weight 布局」的只有这两个文件弹窗，均已修；同主题（0x1030130）的第三个弹窗是编辑框弹窗（showEditDialog2），构造不同，未动。
- SettingsInjector 等其他弹窗组件不在本次范围、未动。
- classes10 本轮因群等级重做整树重编（见第二节），其余类与上一包源码一致（类集对照：仅等级家族增删 + HomeRows 两个无引用孤儿内层类随全量重编自然消失，已核实基线 dex 中无任何类引用它们）。

### 复测动作

随便找个文件/图片，长按打开「文件原始信息」：应能一路划到底看到「文件 MD5」行；「文件详情」弹窗同理。弹窗总高不超过屏幕，标题与关闭按钮始终可见。

---

## 二、群等级推倒重做（lan 指令：全删旧代码，只用服务器那个）

### 删了哪些（最终 dex 实证消失）

- 类：`GroupLevelStore` 全家（11 个类：本体 + Entry/GroupData + 8 个内部类）、`WebLevel` 全家（4 个类：本体 + Member/Sink + 1 个内部类）——最终 classes10 中类名 0 命中。
- 数据源与字符串：网页成员列表接口 `search_group_members`（0 命中）、网页 overlay、内核 MemberInfo.memberLevel 本地兜底、LV1 隔离/转正、sweep 确认轮、双源对照与来源标注，全部随类删除。
- 持久化键：`qqmax125_levels`、`qqmax125_lv1` 不再有任何读写方；新实现首次抓取时一次性清空这两个旧 SharedPreferences（键名字符串仅出现在这段清理代码里：levels 2 处、lv1 1 处，属预期残留，不是数据源）。
- 顺带收紧：徽章侧删掉了原先 MemberInfo.memberLevel≥2 的本地兜底分支——服务器没返回就不显示，不再有任何本地值冒充。

### 新实现（一个类：ServerLevel）

调用链一句话：**进群/名牌绑定时收集见过的成员 uid↔uin → 后台串行调内核扩展接口 `IKernelGroupService.getMemberExtInfo`（GroupMemberExtReq，filter 全开）直问服务器 → 返回什么记什么（level/point/专属头衔/昵称）→ 徽章与详情只读这份结果。**

- 时机：群消息名牌绑定时按需触发一次（每批 50 人，问过的 uin 本会话内不重复问）；长按详情打开时若该成员还没结果，强制再问服务器一次（12 秒超时兜底）。
- 缓存：仅一层内存缓存（进程重启即清），**不落盘、不取大、不补偿、不合并、不标注来源**。
- 服务器没返回/返回空：不显示徽章；详情明示「群等级：服务器未返回等级」。
- 保留不动：名牌融合胶囊的渲染位置与放法（LV 与头衔共存）、「群等级徽章」开关 show_group_level_badge（默认开、即时生效）；详情仍显示 LV/群积分/专属头衔/昵称（昵称兜底链 名片→昵称→QQ 号保留）与 QQ 号，删掉了旧的原始值对照区与一切来源字样。

### 复测动作

1. 进任意群：名牌徽章 LV 应与手机 QQ 里该成员的群等级一致（以服务器为准；刚进群可能要等一两秒、下一条消息绑定时才出现）。
2. 长按某成员 → 查看群等级：详情数值应与徽章一致，且无任何「来源：网页/内核」之类标注；若该成员服务器没给等级，详情应直说「服务器未返回等级」、徽章不显示。
3. 汐颜那位成员重点复核：旧版误报 LV1 的多源逻辑已整套删除，本版只认服务器返回值。

---

## 三、验包结果（全套）

- apksigner：v1/v2/v3 全部通过；证书 SHA-256 a40da80a59d170caa950cf15c18c454d47a39b26989d8b640ecd745ba71bf5dc（testkey，与本系列同证书）。
- aapt2 badging：com.tencent.qqlitepro，versionCode 13，versionName 1.2.5。
- 逐条目对照：与上一包（87c73f02…）相比，内容变化**只有 classes9.dex 与 classes10.dex** 两项（META-INF 签名文件除外）；全部条目压缩方式与基线一致、无 extra field；resources.arsc 与 res 图片保持 STORED；zipalign -p 4 已执行。
- apktool 完整解包：0 报错。
- 宽参审计（audit_wide.py）：classes9/classes10 共检查，无不符（0 条宽参 invoke 不匹配）。
- 最终 dex 关键字实证：`getMemberExtInfo` 在（2 处）；`GroupLevelStore`/`WebLevel`/`search_group_members` 均为 0；新类 ServerLevel 全家在（6 个类）。
- 打包管线：arsc/图片 STORED、无 extra field、zipalign -p 4、testkey 重签 v1/v2/v3；classes10 以当前 APK 内 dex 为基线（全量源码树 = trio/src 并集，已验证完整）重编。

## 四、未验证与注意

- 本包未真机验证：滚动修复与等级新链都需 lan 真机复测（动作见上两节）。
- 等级接口 getMemberExtInfo 的宿主存在性已由 m26sync 轮实证；本轮未改其反射配方（与旧 GroupLevelStore.fetchExt 逐行同源），仅换了数据管理层。
- 若真机上等级仍异常，下一步应抓模块日志 `[群等级]` 行（新实现每次服务器返回都会打 group/asked/got 与逐人 level/point），按日志定位是服务器没回还是接口调用失败，不再叠加任何本地兜底。
