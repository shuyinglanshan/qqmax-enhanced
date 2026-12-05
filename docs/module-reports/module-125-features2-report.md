# QQMax 增强模块 1.2.5「三功能补齐」报告（同版修订）

**⚠️ 以本报告的新 MD5 为准**：`QQMax_module_1.2.5.apk`，MD5 **`9af21776ada6c30421f8a13487968be1`**（2,083,658 字节）。
按 lan 要求**版本号仍不升**：versionName **1.2.5** / versionCode **13**。
与上一定稿包区分：上一包 MD5 `c6fad3f3…`（已留存 `feat125/prev-final-c6fad3f3.apk` 备查）是「多账号 + 单人禁言 + 入口定稿」版；本包在此基础上只加三个功能：**① 图片预览再发送；② 管理员改群成员群昵称；③ 改自己的群昵称**。与上一包同为 testkey 签名，可直接覆盖安装上一版 1.2.5。

日期：2026-12-04。承接 `module-125-report.md`、`module-125-entry-report.md`。源码在 `feat125/src/com/tencent/qqlitepro/qqmax/`（新增 `PicPreview.java`、`MemberCard.java`、`Qk.java`，改动 `GroupAdminMenu.java`、`EntryHooks.java`）。

## 功能一：图片「预览再发送」

**挂载点（先查链路再选点）**：手表 QQ 里手动选图有两条路——
- **模块系统选择器（模块默认开启）**：聊天「+」面板点「相册」→ 模块 `MediaPickerHook` 接管，调起系统选择器 → 回图走 `WatchAIOFragment/MenuFrame.onActivityResult` → `MediaPickerHook.handleResult` → **`MediaPickerHook.onPicked(Object, Intent)`**。原逻辑在 onPicked 里复制文件、建 PicElement，然后优先把图片塞进宿主输入框做标签预览（只显示「[图片]」字样，看不到图）；塞不进去就**直接发送**（`QqKernel.sendMsg`），没有确认机会。
- **宿主原生相册（模块里关掉系统选择器时）**：moye 的 `GalleryMultiSelectState` 把所选图片暂存进 `IMEOperation.extraMsg` 并打开输入框，本来就有一步「先暂存、再手动发」，不是直发，本次不动。

本次 hook 的就是 **`MediaPickerHook.onPicked` 这一个入口**（本模块自家类、同类加载器，before-hook）：开启时吞掉原调用，按模块原口径把所选文件复制到 `filesDir/media_pick`，然后弹**全屏深色预览**：大图本体居中（多图时底部有缩略图条可点选切换，顶部显示「预览 i/N · 文件名」），底部「取消 / 发送」两颗大按钮。

- 点**发送**：复用模块自己的发送链——`QqKernel.createContact + createPicElement/createVideoElement + sendMsg`，与原直发回退路径产出的元素逐字一致，发完按 SendResult 回 Toast（成功/超时可能已提交/失败带 code 与原因）。
- 点**取消**：不发，只 Toast「已取消发送」。
- 视频文件混选时：预览区显示「视频文件 + 文件名」占位页，发送时照常走 createVideoElement 一并发。
- 图片解码用采样解码（主图最长边 ≤1024、缩略图 ≤160、RGB_565），手表内存下大图不 OOM；切换/关闭时回收上一张 Bitmap。
- 一个细节：`handleResult` 调 onPicked 前会把 `sHandlingResult` 置 true、本应由原 onPicked 复位；我们吞掉原调用后主动替它复位，否则 10 分钟窗口内的后续选图会被上游误丢。
- 会话定位：优先读 MediaPickerHook 记住的 `sChatType/sPeerUid`，缺失时用宿主 `CurrentContactKt.getCurrentContact()` 兜底（与模块自己的兜底同源）；**两者都拿不到时不吞原调用**，放行模块原流程（它还有自己的兜底），绝不吃掉用户的选图。
- 预览已打开时又来一批选图（连点）：不叠弹窗，这批按模块原行为直接发送并记日志。

**拦截范围（不会误伤）**：只有「系统选择器回图」这一条路经过 onPicked。伪媒体发送走 `UiPatcher/FakeImage` 的文件发送链、定时消息/关键词回复/群发走各自的 `QqKernel.sendMsg` 直调、拍照走 `CameraSendKt`——都不经 onPicked，全部不受影响。且确认发送时用的就是原直发同一套元素构建，下游行为不变。

**开关**：配置键 `image_preview_before_send`（`qqlite_settings.json`，默认开）。要关掉预览直发，把该键改成 `false` 即可，无需重装。

## 功能二：管理员改群成员群昵称（群名片）

**实现路线（查实后只选一条，做满）**：反编译宿主 classes2.dex 的 `com.tencent.qqnt.kernel.nativeinterface.IKernelGroupService`，确认存在标准 NT 内核方法：

```
void modifyMemberCardName(long groupCode, String memberUid, String cardName, IOperateCallback)
```

`IOperateCallback` 就是现成的 `onResult(int, String)`（与全员禁言/踢人共用的回调形态，`Kernel.opCallback` 直接复用）。服务实例走与全员禁言完全相同的路：`Kernel.nativeGroup()`（IGroupService 实现类 → `getService()`）。调用前还做了签名运行时校验（参数须为 long/String/String/回调，不符则中止并 Toast）。**内核路线可用且完整，网页 CK 路线未采用**（不留半成品）。

**入口**：群聊长按成员昵称/头像 → 原「管理成员」菜单（与「禁言」同一菜单、同一注入点）末尾追加 **「改群昵称…」**。

**显隐规则**：长按时若自己是本群群主/管理员（用模块自家 `QqKernel.isGroupOwnerOrAdmin` 判断，即群详情缓存 + 成员角色查询）才显示这一项；角色查询本身失败时仍显示、由服务器裁决。无论显隐，成败都以服务器回调为准：成功 Toast 提示，失败 Toast 原样带回 `失败(code)：msg`（如无权限会被服务器拒，照实显示）。

## 功能三：改自己的群昵称

同一内核能力对自己使用（`modifyMemberCardName` 里目标 uid 换成自己，服务器不要求管理员权限）。**入口**：群聊长按**自己**的昵称/头像 → 同一菜单末尾是 **「改我的群昵称…」**（按目标是自己还是他人自动区分文案；长按自己时这一项恒显示）。

**输入 UI**：模块既有的深色圆角输入弹窗（`DarkInput`，与自定义禁言时长同款），预填当前群名片（消息记录的 `sendMemberName`），空名拦截。

**刷新时机（如实说明）**：服务器回调 code=0 即已改成功；但**已经渲染出来的历史消息气泡仍显示旧名片**，新名片在新消息、或退出重进会话后显示。成功 Toast 里已带这句提示。

## 入口清单（lan 在哪点）

| 功能 | 入口 |
|---|---|
| 图片预览再发送 | 聊天里点「相册」选图（模块系统选择器）→ 回来自动弹全屏预览 → 底部「发送」才发、「取消」不发。无开关行，默认开；配置键 `image_preview_before_send=false` 可关 |
| 改群成员昵称 | 群聊长按**别人**的昵称/头像 → 菜单末尾「改群昵称…」（需自己是群主/管理员才显示） |
| 改自己的群昵称 | 群聊长按**自己**的昵称/头像 → 菜单末尾「改我的群昵称…」 |

## 共通约束落实

- 三功能都装在 `EntryHooks.install`（门禁通过后才注册）里，与 1.2.5 既有功能同等待遇，门禁未过不可用；长按菜单与预览均无门禁前入口。
- 没有新增任何上报/遥测；新代码只调内核群服务与模块自家 QqKernel。配置只新增一个可选键 `image_preview_before_send`，沿用 `qqlite_settings.json`。
- 改动面：与上一包逐条目 MD5 对照，39 个条目中**只有 `classes10.dex` 与签名三件套不同**，其余 35 个条目逐字节一致（Manifest 未动，版本原样）。classes10：96 类 → **112 类**（新增 PicPreview/MemberCard/Qk 共 16 个类文件，GroupAdminMenu/EntryHooks 为改版替换）。

## 打包与验包证据（本机已验）

打包沿用灰包修复管线：以上一定稿包为底逐条目重组（`resources.arsc` 与 res 图片 **STORED 不压缩**、全包 extra field 实测 0；META-INF 里的 JavaMail 资源文件逐字节保留、只换签名三件套）、`zipalign -p 4`、同一把 AOSP testkey 重签。

- `apksigner verify -v`：**v1 / v2 / v3 均为 true**（testkey）。
- `aapt2 dump badging`：`package='com.tencent.qqlitepro' versionCode='13' versionName='1.2.5'`——未升版。
- **`apktool d` 完整解包：退出码 0、零报错**；新类 smali 实存（PicPreview/MemberCard/Qk 及内部类共 16 个文件）。
- smali 3.0.3 回组装 classes10：成功、112 类、**无 Invalid register**。
- 宽参审计（fix273/audit_wide.py，针对新 classes10 的 dexdump）：37 条宽参 invoke **全部匹配、0 处不符**（含改名调用的 `invoke-static/range {v1..v6}` 长参传递）。
- 最终 dex 字符串/调用点实存：`modifyMemberCardName`、`改群昵称…`、`改我的群昵称…`、`image_preview_before_send`、`MediaPickerHook.onPicked` hook 注册日志串、`EntryHooks → PicPreview.install()` 调用点、`AdminLongClick → MemberCard.promptRename` 两处调用点均命中。
- `assets/xposed_init` 与底包逐字节一致，仍指向 `com.tencent.qqlitepro.MainHook`。

## 已知限制

- 预览只覆盖模块系统选择器路径；关掉模块系统选择器、用宿主原生相册时是宿主自己的输入框暂存流程，本功能不介入（也不会直发）。
- 预览的会话定位依赖 MediaPickerHook 的记录值/当前会话兜底；极端情况下两者都失效时自动放行原流程（原行为是输入框标签预览或直发），不会丢图。
- 改名片的本地显隐是「尽力判断」：角色缓存过期可能让菜单项与服务器裁决不一致，最终以服务器回调为准、失败原因照实 Toast。
- 改名成功后历史气泡不刷新名片（宿主按绑定时的数据渲染），重进会话或看新消息即是新名片。

## 给 lan 的真机复测清单

1. 先核对 MD5 是 **`9af21776ada6c30421f8a13487968be1`** 再装（与上一版 1.2.5 同签名，可直接覆盖；手机里 `c6fad3f3…` 那包不用留）。
2. **预览**：任意会话点「相册」选 1 张图 → 应弹全屏预览（能看到图本体）→ 点「取消」：不应发出；再选一次 → 点「发送」：图应正常发出。多选 2–3 张：底部缩略图能切换、一次全发。再选 1 个视频：预览显示视频占位、发送后视频正常发出。
3. **预览回归**：伪媒体发送一张图（原入口）应照旧直发、不弹预览；定时消息/关键词回复的图片不受影响。
4. **改别人昵称**：用群主/管理员号在群里长按某成员 → 菜单末尾应有「改群昵称…」→ 输入新名 → Toast 成功；让对方发条新消息（或重进会话）看名片已变。用普通成员号长按别人：不应出现这一项（或出现但提交被服务器拒并 Toast 原因）。
5. **改自己昵称**：长按自己 → 菜单末尾「改我的群昵称…」→ 改名成功；新发一条消息看自己名片已变。
6. 顺带回归：原菜单的禁言/全员禁言/踢人、多账号切换、网页登录获取CK 照旧可用。
