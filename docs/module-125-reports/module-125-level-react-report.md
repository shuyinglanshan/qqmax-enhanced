# QQMax 增强模块 1.2.5「查看群成员等级 + 查看表情回应」报告（同版修订）

**⚠️ 以本报告的新 MD5 为准**：`QQMax_module_1.2.5.apk`，MD5 **`4ffe61feda3e4ee9c42daa1add6b8d69`**（2,100,042 字节）。
按 lan 要求**版本号仍不升**：versionName **1.2.5** / versionCode **13**。
与上一包区分：上一包 MD5 `7529ad16…`（已留存 `levelreact/prev-7529ad16.apk` 备查）是「群资料页行修复 + 图片预览真多图」版；本包在此基础上只加两个**查看类**功能：**① 查看群成员等级；② 查看消息的表情回应明细**。与上一包同为 testkey 签名，可直接覆盖安装上一版 1.2.5。

日期：2026-12-04。承接 `module-125-grouprow-report.md`。改动源码在 `levelreact/src/`（新增 `MemberLevel.java`、`EmojiReact.java`，改动 `GroupAdminMenu.java`、`EntryHooks.java`、`Kernel.java` 仅加一个 `msgApi()` 取服务方法）。

> 口径说明：功能二按 lan 的澄清做的是**查看**表情回应（谁用哪个表情回应了这条消息），**不做发送/贴表情、不做取消回应**。构建过程中曾按「发送」口径产出过一个中间包（MD5 `ede73932…`），在交付前已按纠正口径重做并作废，最终 dex 中 `setMsgEmojiLikes` 字符串 **0 次出现**（本机实测），不存在任何贴表情代码路径。

---

## 一、功能一：查看群成员等级

### 1. 数据来源查实（先核对、后写码）

- 宿主 classes1 的 `com.tencent.qqnt.kernel.nativeinterface.MemberInfo` 字段表实查，含等级相关字段：`memberLevel:I`、`creditLevel:I`、`globalGroupLevel:I`、`globalGroupPoint:I`。
- **哪个字段是截图里的「LV17」**：宿主自带的 momoi 层 `GroupAvatarHookKt`（classes4）在渲染群聊名牌徽章时读的正是 `MemberInfo.memberLevel`，拼接方式就是 `"LV" + memberLevel`（可选再跟专属头衔/群主/管理员），且由其设置项 `Settings.getShowMemberLevel()` 开关控制；momoi 的 `CurrentMemberInfo`（classes1）同样读 `memberLevel`。即 **`memberLevel` 就是群等级**，语义由宿主自己的代码实证，不是猜测。
- 取数链路与内置版群统计（xi2.7.7）的补名链路同一条，已在宿主实证：
  `IKernelGroupService.getMemberInfoForMqq(long groupCode, ArrayList<String> uids, boolean, IGroupMemberListCallback)` → `onResult(int, String, GroupMemberListResult)` → `GroupMemberListResult.infos : HashMap<String, MemberInfo>`（classes2/3 smali 实查）；方法不存在时回退 `getAllMemberList(long, boolean, 同回调)`。模块侧经 `Kernel.nativeGroup()` 反射调用（与全员禁言同一服务实例路线）。

### 2. 呈现与入口

- **入口**：群聊长按成员昵称/头像 → 既有「管理成员」菜单（与禁言/改名片同一菜单、同一注入点）**第一项**：
  - 未查过时显示「查看群等级…」，点击后异步查询，弹详情对话框；
  - 查到后结果按（群，成员）缓存，之后再长按该成员，菜单第一项直接显示「群等级：LV17」，点击仍可打开详情刷新。
- **详情对话框**（`DarkConfirm.showInfo` 深色卡片）：群等级 LVx（`memberLevel=0` 时明示「暂无等级数据」，不编造）、群名片、昵称、专属头衔、身份（群主/管理员/成员，取 `MemberInfo.role` 枚举）、QQ 号、入群时间、最后发言时间——全部来自同一份 MemberInfo，取不到的字段不显示。
- 失败如实 Toast：群服务不可用 / 查询超时（8 秒）/ 服务器返回码与原文 / 未查到该成员，均带实际原因。
- **只读**：本功能没有任何写操作，不落盘新配置（等级缓存只在进程内存里）。

### 3. 群成员列表页徽章为什么没做（按任务书的取舍说明）

- 任务书的第二呈现点是「群成员列表行名字后追加 LV 徽章」。实查该页是 `com.tencent.qqnt.watch.troop.ui.member` 的 **MVI 状态驱动页**（Intent/State 类实存），行视图由状态整体渲染，没有 SettingFrame 那种稳定的「行构建后可补插」的视图注入点；硬挂的风险与 grouprow 那次「插错树」的故障同类，故本包不做列表页徽章。
- 另外说明一个查实结论：lan 截图里那种**聊天名牌旁的常驻 LV 徽章**，宿主的 momoi 层本身已经实现（见上，`GroupAvatarHookKt` + `showMemberLevel` 设置项），属于宿主自带能力，不是模块需要重造的轮子；模块这边补的是「随时长按就能查任意成员等级」的按需入口，两者不冲突。

## 二、功能二：查看表情回应明细（只看，不发）

### 1. 数据来源查实

- **本地记录（汇总粒度）**：宿主 classes1 `MsgRecord` 字段实查含 `emojiLikesList : ArrayList<MsgEmojiLikes>`；`MsgEmojiLikes`（classes2）字段为 `emojiId:String`、`emojiType:J`、`likesCnt:J`、`isClicked:Z`（自己是否回应过）。即每条消息本地就带有「哪个表情、几人回应」的汇总。
- **回应者名单（明细粒度）**：宿主 `IKernelMsgService` / `kernel.api.IMsgService`（classes1/4）实存
  `getMsgEmojiLikesList(Contact, long, String, long, String, boolean, int, IGProGetMsgEmojiLikesListCallback)`；
  参数名由该接口的 Kotlin 元数据实证依次为 `contact / msgSeq / emojiId / emojiType / cookie / bForward / number`（分页参数，首查传 `""`、true、100）；回调 `onGetMsgEmojiLikesList(int code, String msg, ArrayList<EmojiLikesUserInfo> users, String cookie, boolean, boolean)`，`EmojiLikesUserInfo`（classes2）字段为 `nickName / tinyId / headUrl`。`Contact` 的构造与宿主自家 `AIOEmoReplyApiNtImpl` 一致：`new Contact(record.chatType, record.peerUid, "")`。服务实例经 `KernelServiceUtil.c()` 取得（与 `Kernel.groupApi()` 用的 `b()` 同一个工具类，本包给 `Kernel` 加了对称的 `msgApi()`）。

### 2. 入口与呈现

- **入口**：聊天里长按任意一条消息 → 原生菜单末尾追加一行**「查看表情回应」**。挂载点是 momoi `LongPressMenu.build(...)`（args[0]=菜单 fragment、args[2]=MsgRecord），与模块自家 `UiPatcher` 注入编辑行用的是同一个点；原生行异步添加的问题沿用 UiPatcher 的延时重试表（60–1600ms 共 6 次）+ 文字查重，不会重复出行。`msgSeq<=0` 的非消息行（如灰条）不注入。
- **呈现**（模块自有深色对话框，`DarkConfirm.showInfo`，长文自动滚动）：
  - 该消息没有任何回应 → 明确弹「暂无表情回应」，不弹空窗；
  - 有回应 → 每个表情一块：第一行「表情本体 · N 人（我回应过时带「含我」）」，第二行是回应者昵称列表（`、`分隔；名单人数少于总数时尾注「等N人」）。
  - 表情本体渲染：`emojiType=2` 是 unicode 码点，直接渲染出表情本身；`emojiType=1` 是 QQ 系统表情（数字 face id），其图片在宿主表情资源里、模块侧取不到图，**以文字「系统表情 {id}」标注**，不冒充渲染。
- **粒度上限（如实）**：回应者名单最多拉取前 **6** 个表情（每个最多 100 人，单次回调超时 6 秒）；超出的表情与拉取失败的表情只显示人数，并在对话框尾注说明（「仅前 6 个表情拉取了名单」/「回应者名单未取到，仅显示人数」）。昵称取不到时以「QQ + tinyId」兜底，再取不到就不显示该人（人数仍以 `likesCnt` 为准）。
- 全程只读：唯一的内核调用是查询类 `getMsgEmojiLikesList`；最终 dex 中发送类接口 `setMsgEmojiLikes` **0 命中**。

## 三、改动面与打包验包（本机已验）

- 改动面：与上一包逐条目 MD5 对照，39 个条目中**只有 `classes10.dex` 与签名三件套不同**，其余 35 个逐字节一致（Manifest 未动）。classes10：123 类 → **138 类**（新增 `MemberLevel` 5 类、`EmojiReact` 10 类，其余为 `GroupAdminMenu`/`EntryHooks`/`Kernel` 的改版替换）。
- 打包沿用灰包修复管线：逐条目按原压缩方式重组（`resources.arsc` 与 res 图片 **STORED**、全包 extra field 实测 **0**）、`zipalign -p 4`（`-c` 校验通过）、同一把 AOSP testkey 重签。
- `apksigner verify -v`：**v1 / v2 / v3 均为 true**。
- `aapt2 dump badging`：`package='com.tencent.qqlitepro' versionCode='13' versionName='1.2.5'`——未升版。
- **`apktool d` 完整解包：退出码 0、零报错**；`MemberLevel`/`EmojiReact` 新 smali 实存（smali_classes10 共 138 个文件）。
- smali 3.0.3 回组装 classes10：成功、138 类、**无 Invalid register**；宽参审计（fix273/audit_wide.py）：70 条宽参 invoke **全部匹配、0 处不符**（含 `MemberLevel.showDetail` 的双 long 参数 `invoke-static/range {v1..v7}` 与 `MemberLevel.cached(J,String)` 的 `{v3,v4,v5}` 寄存器组实测正确）。
- 最终 dex 实存核查：`getMemberInfoForMqq`、`getMsgEmojiLikesList`、`onGetMsgEmojiLikesList`、`查看表情回应`、`暂无表情回应`、`群等级：LV`、`查看群等级…` 字符串均命中；`EntryHooks → EmojiReact.install()`、`GroupAdminMenu → MemberLevel.cached/showDetail`、`Kernel.msgApi` 调用点均实存；`setMsgEmojiLikes` 为 **0** 命中（发送路径不存在）。
- 两功能都注册在 `EntryHooks.install`（门禁通过后）里，与既有功能同等待遇；没有新增任何上报/遥测；没有新增配置键。

## 四、已知限制（如实说明）

- 两功能都依赖宿主内核在 lan 设备上的实际返回：群等级走的 `getMemberInfoForMqq` 与群统计补名是同一条已在内置版验证过的链路，把握较高；表情回应名单的 `getMsgEmojiLikesList` 本机无法用 lan 真账号验证，若该查询 cmd 在手表版上被产品权限拒绝（-10122 那类），对话框会降级为只显示本地汇总的人数，日志（标签 `QQMaxPort`，`[表情回应]` 前缀）里有失败码可回传定责。
- 群等级只在长按菜单里按需查 + 进程内缓存；宿主重启后缓存清空，需要重新查一次才会在菜单里直显 LV 值。
- 表情明细里系统表情（type=1）只能文字标注（见上）；unicode 表情（type=2）可直接显示本体。
- 群成员列表页的常驻 LV 徽章未做，理由见一.3；聊天名牌常驻徽章是宿主 momoi 自带能力（`showMemberLevel` 设置项），不在本包范围。

## 五、给 lan 的真机复测清单

0. 先核对 MD5 是 **`4ffe61feda3e4ee9c42daa1add6b8d69`** 再装（与上一版 1.2.5 同签名，可直接覆盖）。
1. **看群等级**：群聊里长按任意成员的昵称/头像 → 菜单第一项应是「查看群等级…」→ 点它 → 稍等弹出详情：第一行应为「群等级：LVx」，并带名片/昵称/入群时间等。再长按同一个人，菜单第一项应直接变成「群等级：LVx」。若失败，把 Toast 原文回传。
2. **看表情回应（有回应的消息）**：找一条在手机 QQ 上已有表情回应的消息（或先用别的客户端给某条消息贴几个回应）→ 在手表上长按这条消息 → 菜单末尾应有「查看表情回应」→ 点开应列出每个表情的人数和回应者昵称。若只有人数没有名单，回传 logcat 里 `[表情回应]` 开头的日志行。
3. **看表情回应（无回应的消息）**：长按一条没人回应的消息 → 点「查看表情回应」→ 应明确提示「暂无表情回应」。
4. **自己/他人消息都可看**：分别长按自己发的和别人发的消息，第 2 项入口都应出现。
5. 顺带回归：长按菜单原有项（禁言/改群昵称）、群资料页「改自己的群昵称」行、多图预览、多账号切换照旧可用。
