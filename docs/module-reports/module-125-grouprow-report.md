# QQMax 增强模块 1.2.5「群资料页行修复 + 图片预览真多图」报告（同版修订）

**⚠️ 以本报告的新 MD5 为准**：`QQMax_module_1.2.5.apk`，MD5 **`7529ad16cabd9765ea0b738893049e4c`**（2,091,850 字节）。
按 lan 要求**版本号仍不升**：versionName **1.2.5** / versionCode **13**。
与上一包区分：上一包 MD5 `f0dba967…`（已留存 `grouprow/prev-f0dba967.apk` 备查）修了改名片/预览上下文；本包修两件事：**① 群资料页「改自己的群昵称」行不显示 → 双层挂载根治 + 全分支诊断日志；② 图片预览再发送落实完整多图语义（逐张切换/逐张删除/发送带张数/逐张发送汇总）**。与上一包同为 testkey 签名，可直接覆盖安装上一版 1.2.5。

日期：2026-12-04。承接 `module-125-cardfix-report.md`。改动源码在 `grouprow/src/`（重写 `GroupInfoCardRow.java`、`PicPreview.java`，其余类未动）。

---

## 一、群资料页新行不显示：根因（附证据）

### 1. 页面定位没有错位——证据链

- lan 截图的行序「总结历史 / 搜索聊天记录 / 群公告 / 群成员 / 修改群名 / 群聊设置 / 退出群」是 `com.tencent.watch.aio_impl.ui.frames.SettingFrame` 独有的指纹：前三行不是宿主原生条目，而是 momoi 在 `SettingFrame.onViewCreated_0_1` 里依次调 `SummaryHistoryKt.addSummaryHistoryEntry`、`ChatSearchKt.addChatSearchEntry`、`GroupBulletinKt.addGroupBulletinEntry` 追加的（宿主 classes1 `SettingFrame.smali` 实查）；后四行与 `SettingFrame.Y_0` 内联构建的条目类顺序逐行一致：`GroupMemberItem`（群成员）→ `GroupNameSettingItem`（修改群名，仅群主/管理员）→ `GroupSettingItem`（群聊设置）→ `ExitGroupItem`（退出群）。
- 内置版 xi2.7.7 往里加过开关行的 `TroopSettingFragment` 是**另一张页**（群设置子页），行集合与截图完全对不上，排除。
- cardfix 参照的宿主 smali 与干净底包 M2.5 的 `SettingFrame` 逐项一致（方法表与字符串集合 diff 为空），不存在「参照了错误宿主构建」的问题；`Y_0(LayoutInflater, ViewGroup, Bundle):View` 实存，字段 `j`（条目列表）、`i`（ScrollView）在 Y_0 内构建并渲染（条目 `createView()` 逐个 addView 进 ScrollView 内的 LinearLayout）。

### 2. 注册链没有断——最终 dex 实查

上一包 classes10 中 `MainHook → QqMax125.install → EntryHooks.install → GroupInfoCardRow.install` 调用点齐全（dexdump 实证），与同批已在 lan 设备生效的长按菜单功能同一注册路径、同一门禁后时机；`GroupInfoCardRow` 的编译产物与源码逐项一致（字段名 `j`/`i`、锚点文字、类名后缀判断均无误）。

### 3. 真正的失效层：插入从未在显示树上生效，且旧代码三处静默返回使事后无法区分

把显示链完整追完后确认，旧实现的单点设计有两处硬伤：

- **它只改「原生视图树」，而 lan 看到的页面是被重建过的**。框架入口是 `SettingFrame.Y(...)`：它先调 `Y_0` 建原生树，随后在 momoi 的 `useM3Settings` 开启时调 `M3SettingsRedesignKt.rebuildSettingFrame(原生ScrollView)`——**丢弃原生树**，把原生容器里的行逐个 `harvestRow()` 收割后重建成一张全新的 M3 卡片再显示；momoi 自家的三行（总结历史等）根本不在原生树里，而是 onViewCreated 阶段**迟到注入**原生容器、再由 rebuild 时挂上的 `OnHierarchyChangeListener`（`attachLateInjections` → `prependRow`）镜像进卡片。也就是说这张页的「行」有两条进入显示的通道（建树时收割 / 迟到镜像），旧实现只押了第一条。
- **押注的那条通道上，`inject()` 有三个分支是静默 return**（字段 `j` 读不到/不是 List、群页判定为假、ScrollView/容器形状不符），不留任何日志；而其余分支（群号解析失败、锚点未命中、布局不符、异常）都有日志。静态复核表明：只要行真的插进原生容器，后续收割（`harvestRow` 只要求行内有非空 TextView）、`buildList`/`buildItem`（无任何按标题过滤，图标有默认兜底）、以及 M3 关闭时的 `CardMarginUnifyKt.normalizeListCards`（只调边距、不删行）**全部是无过滤直通**——行理应出现在卡片里。它没出现，只能说明插入动作本身在 lan 设备上死在了某个静默分支里（或其等价情形），而**恰恰因为静默，事后无法再区分是哪一支**。这是旧实现的设计缺陷，不是一次性的手误。

### 4. 修法：双层挂载 + 全分支日志（本包）

`GroupInfoCardRow` 重写，两个挂载点、互相兜底、处处留痕（日志统一 `[群资料页]` 前缀，标签 `QQMaxPort`）：

1. **原生层（保留并补全日志）**：after-hook `SettingFrame.Y_0`，仍向原生容器锚点行（「修改群名」，回退「群成员」）之后插入同规格新行；但每个分支都落日志：条目列表的实际类名清单与群页判定、容器类名/子数/**扫到的全部行文字**、群号两个候选键（`key_bundle_chat_uin`/`key_bundle_peer_id`）的原值与取值结果、锚点命中位置。安装时还逐个日志 `Y`/`Y_0` 的查找结果。
2. **显示层（新增，决定性兜底）**：after-hook `SettingFrame.Y(...)`，拿其**返回值（真正被显示的那棵树）**做校验补插：先全树扫描文字，若已有「改自己的群昵称」→ 记一条「显示树已有，无需补插」结束；否则在显示树里定位锚点行所在的 (父容器, 下标)——算法对原生 LinearLayout 与 M3 卡片通用（找「子树只含一个已知行标题且含锚点文字」的最深叶子行）——把新行直接插进**显示树**锚点之后，并回扫一遍文字落日志（含父容器类名：下次一看日志就知道中的是 M3 卡片还是原生树）。这一层与上游任何一环的成败无关：原生插入成功时它自动跳过，失败时它把行补到用户真正看到的页面上。
3. 点击行为不变（`DarkInput` → `WebCard` 网页改名片）；群号改为点击时可再解析一次（挂载时解析不到不再连带丢行）。

## 二、图片预览再发送：完整多图语义

### 1. 数据流查实（先核对、后写码）

对模块自家 `MediaPickerHook`（classes9）smali 实查：

- 选图 Intent 由 `buildPickIntent()` 构建：`ACTION_GET_CONTENT` + `EXTRA_ALLOW_MULTIPLE=true`，MIME 为 image/* + video/*；
- 一次多选返回**一个** Intent，其 ClipData 携带全部 Uri；`handleResult → onPicked` **每次选图只回调一次**、拿到的是整批列表（模块自己的 `pickedUris` 也是读 ClipData 全量）。**不存在多次单图回调**，因此无需跨回调聚合——本包 `pickedUris` 与模块口径一致，整批 Uri 一次进同一个预览。
- 唯一的聚合缺口在旧实现自己身上：预览已打开时第二批到达，旧代码会把第二批**直接发送**（不给看）。本包改为**并入当前预览会话**（追加到批次尾部、重建缩略图条、Toast 报总张数），会话不存在时才回退直发并记日志。

### 2. 逐项落实

| 要求 | 落实 | 证据点 |
|---|---|---|
| 全部图片进同一个预览 | onPicked 整批 ClipData 一次接管，`PreviewSession` 持整批 `files/videos` 列表 | `takeOver → prepare` 全量复制；日志「took over pick of N file(s)」 |
| 逐张切换看大图 | 缩略图条点击切换（索引按点击时在条中的实际位置解析，删图重建后不错位）；标题栏实时「预览 i / N · 文件名」 | `PreviewSession.render/buildThumbs` |
| 每张可单独移除 | 按钮栏新增「删除本张」：从批次移除当前张（文件/视频标记同步移除），删空即等同取消（一张不发）；删后自动钳制当前下标并重建缩略图条 | `PreviewSession.removeCurrent`，日志「已从预览移除: …，剩余 N 张」 |
| 底部显示张数 | 发送按钮文案恒为「发送 (N)」，随追加/删除实时更新 | `render()` 内 `sendBtn.setText("发送 (" + files.size() + ")")` |
| 按顺序逐张发送、一张失败不吞其余 | 发送改为 `sendEach`：整批共用一次 `createContact`，随后**逐张**建元素（图 `createPicElement` / 视频 `createVideoElement`）+ 单元素 `sendMsg`，与单图同一条 QqKernel 链；每张结果（成功/失败 code+msg/超时未确认）单独记 `[图片预览]` 日志并计数，异常只计该张失败、循环继续 | `PicPreview.sendEach` |
| 终局汇总 | Toast 汇总：全成「已发送 N 张」；混合结果如「已发送 2 张，失败 1 张」「…，1 张超时未确认（请看会话确认）」；取消仍是一张不发 + 「已取消发送」 | `sendEach` 尾部 summary 拼装 |
| 内存控制 | 大图区只解码当前一张（切换前 recycle 上一张，采样上限 1024、RGB_565）；缩略图一律 160px 采样小图，重建/关闭时全量 recycle | `FrameLayoutHolder.show/recycle`、`PreviewSession.recycleThumbs` |
| 返回继续多选 | **原口径不存在**：系统选择器返回即关闭、原流程没有「回去再选」的入口，故预览不提供此按钮；等效能力由「预览期间第二批自动并入」覆盖（见上） | `buildPickIntent` 无相关参数，`onPicked` 为一次性回调 |

## 三、改动面与打包验包（本机已验）

- 改动面：与上一包逐条目 MD5 对照，39 个条目中**只有 `classes10.dex` 与签名三件套不同**，其余 35 个逐字节一致（Manifest 未动）。classes10：120 类 → **123 类**（`GroupInfoCardRow` 3→5 类、`PicPreview` 12→13 类，其余 105 类沿用原编译产物增量合并）。
- 打包沿用灰包修复管线：逐条目按原压缩方式重组（`resources.arsc` 与 res 图片 **STORED**、全包 extra field 实测 **0**）、`zipalign -p 4`（`-c` 校验通过）、同一把 AOSP testkey 重签。
- `apksigner verify -v`：**v1 / v2 / v3 均为 true**。
- `aapt2 dump badging`：`package='com.tencent.qqlitepro' versionCode='13' versionName='1.2.5'`——未升版。
- **`apktool d` 完整解包：退出码 0、零报错**；新 `GroupInfoCardRow`/`PicPreview` smali 实存。
- smali 3.0.3 回组装 classes10：成功、123 类、**无 Invalid register**；宽参审计（fix273/audit_wide.py）：45 条宽参 invoke **全部匹配、0 处不符**。
- 最终 dex 实存核查：`GroupInfoCardRow.ensureDisplayed / findRowSlot`、`PicPreview.PreviewSession.appendBatch / removeCurrent / sendEach` 方法与 `[群资料页] Y-ensure`、`删除本张`、`批量发送完成` 等日志/文案字符串均命中；`EntryHooks → GroupInfoCardRow.install()` 注册点未动。

## 四、已知限制（如实说明）

- 群资料页根因中「具体死在哪个静默分支」无法从旧包事后定谳（旧代码在那三支没留日志，这正是本包补全日志的原因）；本包以显示树补插兜底——无论旧故障在哪一层，新行都会出现在实际显示的页面上；若仍不显示，`[群资料页]` 日志会把页面类名、条目清单、显示树全部文字与父容器类名一并给出，可一锤定音。
- 显示树补插进行 M3 卡片时，新行用的是原生行布局（与卡片内 M3 行样式略有差异），功能与点击不受影响；原生插入成功时（收割通道正常）则显示的是收割后的标准 M3 行。
- 多图发送改为逐张成消息（与单图发送同形态）：多选 3 张发送后会话里是 3 条图片消息，而不是 1 条多图消息——这是「逐张走原发送链 + 逐张可问责」的既定口径。
- 网页改名片仍以 lan 真机 CK 与服务器返回为准（见 cardfix 报告），本包未动该链。

## 五、给 lan 的真机复测清单

0. 先核对 MD5 是 **`7529ad16cabd9765ea0b738893049e4c`** 再装（与上一版 1.2.5 同签名，可直接覆盖）。
1. **群资料页新行**：进任意群的资料页（截图那页）→「修改群名」下面应出现**「改自己的群昵称」**→ 点开输新名提交（先确保已在模块主页「网页登录获取CK」登录过）。自己不是管理员的群里应出现在「群成员」下面。若仍不显示：回传 logcat 里标签 `QQMaxPort` 的 **`[群资料页]`** 开头日志行（从「条目列表」和「Y-ensure: 显示树根」那几行开始整段回传）。
2. **多图预览**：聊天里点「相册」**一次多选 3 张图** → 预览应显示第 1 张、标题「预览 1 / 3」、底部按钮「发送 (3)」→ 点缩略图逐张看大图 → 切到中间一张点「删除本张」（应剩 2 张、按钮变「发送 (2)」）→ 点发送 → 会话里应只出现 **2 张图且顺序与预览一致**，Toast 报「已发送 2 张」。
3. **多图取消**：再多选 2 张 → 预览里点「取消」→ 会话里一张都不应出现。
4. **单图回归**：只选 1 张 → 预览正常（无缩略图条）、发送成功。
5. 顺带回归：长按改名片（自己/管理员改成员）、单人禁言、多账号切换照旧可用。
