# QQMax 增强模块 1.2.5「改名片走网页 + 群资料页入口 + 图片预览修复」报告（同版修订）

**⚠️ 以本报告的新 MD5 为准**：`QQMax_module_1.2.5.apk`，MD5 **`f0dba96742f435d5e37e73f8e8b1d3ca`**（2,087,754 字节）。
按 lan 要求**版本号仍不升**：versionName **1.2.5** / versionCode **13**。
与上一包区分：上一包 MD5 `9af21776…`（已留存 `cardfix/prev-9af21776.apk` 备查）是「三功能补齐」版；本包修三件事：**① 改群昵称被内核拒（-10122）→ 改走网页接口；② 群资料页加「改自己的群昵称」行；③ 图片预览打不开（Toast「预览打开失败，已取消发送」）→ 修上下文获取并补全日志**。与上一包同为 testkey 签名，可直接覆盖安装上一版 1.2.5。

日期：2026-12-04。承接 `module-125-features2-report.md`。改动源码在 `cardfix/src/`（新增 `WebCard.java`、`GroupInfoCardRow.java`，改写 `MemberCard.java`，改动 `GroupAdminMenu.java`、`EntryHooks.java`、`PicPreview.java`）。

---

## 一、网页端改群名片接口查实（先核对、后写码）

任务书里的候选 `qun.qq.com/cgi-bin/qun_mgr/set_group_card` **没有查到任何公开实现佐证**（多轮检索 + grep.app 代码搜索均无命中），没有采用。真正有据的是同属 QQ 群网页管理体系的 **qun_info 家族**端点——与本模块已在真机跑通的网页禁言（`qun_info/set_group_shutup`，见 WebMute）同一家族、同一域名、同一 CK/bkn 体系：

**端点**：`POST https://qinfo.clt.qq.com/cgi-bin/qun_info/set_group_card`（备用同路径 `https://qun.qq.com`，与 WebMute 相同的双 host 顺序）

**三份相互独立的开源实现交叉核对（结论一致）**：

| 来源 | 端点 | 关键参数 |
|---|---|---|
| pandolia/qqbot `qqbot/groupmanager.py` 的 `GroupSetCard` | `http://qinfo.clt.qq.com/cgi-bin/qun_info/set_group_card`，Referer `http://qinfo.clt.qq.com/member.html` | `gc`=群号、`u`=目标 QQ 号、`name`=名片、`bkn`；`expectedCodes=(0,)`（以返回 JSON 的 `ec` 判成败）；名片传空时省略 `name`（=清除名片） |
| hexsum/Mojo-Webqq `lib/Mojo/Webqq/Model/Remote/_set_group_member_card.pm` | 同上端点 | 参数为 (群、目标 QQ、名片) |
| DawnNights/py-pcqq `core/protocol/webapi/offical_api.py` 的 `set_group_card` | `https://qinfo.clt.qq.com/cgi-bin/qun_info/set_group_card` | `u`、`gc`、`bkn`、`src=qinfo_v3`、`name`；注释给出返回样例：成功 `{'ec': 0, 'errcode': 0, 'em': 'ok'}`，失败如 `{'ec': 3, 'errcode': 0, 'em': ''}` |

**参数表（本包实际发送）**：

| 参数 | 值 | 说明 |
|---|---|---|
| `gc` | 群号（数字） | — |
| `u` | 目标成员 **QQ 号**（数字） | 注意不是 NT uid；长按菜单改用消息记录里的 `senderUin`，改自己用当前登录 QQ 号 |
| `name` | 新群名片（URL 编码） | 本包 UI 仍拦截空名，不做「清除名片」 |
| `src` | `qinfo_v3` | 按 py-pcqq 的现行实现带上 |
| `bkn` | `hash33(skey)` | 与 WebMute 完全相同的算法与 CK 来源 |

**返回码语义**：JSON `ec == 0` 为成功；`ec != 0` 为失败，`em` 在服务器给出时即失败原因。本包解析 `ec`/`em`：失败 Toast 显示「修改失败(ec)：em」，`em` 为空时回退显示服务器原始返回（截断），不编造原因。Referer 用 `http://qinfo.clt.qq.com/member.html`（pandolia 实现的原值）。

---

## 二、问题一修复：改群昵称改走网页接口

- **内核调用已彻底移除**：`MemberCard` 重写，`modifyMemberCardName` 的反射调用与签名校验全删。最终 dex 实测：`modifyMemberCardName` 字符串在新 classes10 中 **0 次出现**，不会再撞 -10122。
- 新增 `WebCard`（与 `WebMute` 同构）：后台线程 → `AutoCk.resolve()` 取 CK → 双 host 依次 POST → 解析 `ec`/`em` 判成败。CK 纪律与禁言完全一致：
  - 完全没有 CK → 拉起 `WebLoginUI` 网页登录扫码页，保存后 Toast 提示再点一次（不自动重试）；
  - 有 CK 但被服务器拒（ec≠0）→ **绝不拉登录页**，Toast 照实显示服务器的 ec/em；
  - CK 里没有 skey → 明示「请粘贴完整 Cookie」。
- 长按菜单两项保留（「改群昵称…」/「改我的群昵称…」，同注入点、同显隐规则）；输入仍走既有 `DarkInput`（改别人预填其当前名片、改自己预填自己名片）。成功 Toast 保留刷新提示（新消息或重进会话后显示新名片）。
- 非管理员改他人：菜单项本地显隐不变（判断失败时仍显示），最终由服务器裁决、原因照实 Toast。

## 三、问题二修复：群资料页加「改自己的群昵称」行

**页面定位证据（宿主 smali 实查）**：lan 截图那页是 `com.tencent.watch.aio_impl.ui.frames.SettingFrame`：

- 其 `Y_0(LayoutInflater, ViewGroup, Bundle)` 构建字段 `j`（`AbsSettingItem` 列表）并逐项 `createView()` 渲染进 ScrollView（字段 `i`）内的 LinearLayout；
- 群聊（chatType=2）时的条目类顺序为：`GroupMemberItem`（群成员）、`GroupNameSettingItem`（修改群名，**仅当自己是群主/管理员时才出现**）、`GroupSettingItem`（群聊设置）、`ExitGroupItem`；截图上方的总结历史/搜索聊天记录/群公告是 momoi 另行注入的行，不在本列表内；
- 每行视图由 `AbsSettingItem.createView` 用布局 `0x7e0c01a6` 充气：图标 `ImageView` id `0x7e090455`、文字 `TextView` id `0x7e0902cc`；`GroupNameSettingItem` 的图标资源为 `0x7e0805c3`（铅笔）、文字资源 `0x7e12026c`（「修改群名」，已在宿主 resources.arsc 核对）；
- 群号来源：Fragment 参数 `key_bundle_chat_uin`（优先，数字校验），回退 `key_bundle_peer_id`。

**实现**（新增 `GroupInfoCardRow`，在 `EntryHooks.install` 里与既有功能同等待遇注册，门禁后才装）：after-hook `SettingFrame.Y_0` → 确认是群页（条目列表含群条目类，私聊设置页不碰）→ 在渲染出的行里按文字找「修改群名」行（找不到则回退锚定「群成员」行）→ 用**同一布局资源、同一图标**充气新行「改自己的群昵称」，插到锚点行之后、打 tag 防重复插入。点击 → `DarkInput`（此页没有消息记录可读当前名片，预填为空）→ `WebCard` 提交（目标=自己的 QQ 号）。全程异常只记日志（`[群资料页]` 前缀，含插入位置与群号），不影响原页显示。

## 四、问题三修复：图片预览打不开

**Toast 出处（代码实查）**：那句「预览打开失败，已取消发送」只在 `PicPreview.prepare()` 主线程 Runnable 里、包住 `showPreview()` 的 catch 中打印——即文件复制已成功、是**构建/显示对话框这一步抛了异常**，且旧代码只把异常 `toString()` 记进日志、没带堆栈，Toast 把具体原因吞了。

**假设逐一核查**：
- ①「预览用 startActivity 拉模块 Activity」——**排除**：代码自始就是宿主进程内的 `Dialog`（与 AccountPage/WebLoginUI 同款路线），不存在未声明 Activity 的问题；
- ②「图片路径/URI 不可读」——**排除为本次主因**：复制失败走的是另一条 Toast（「未读取到所选文件」），lan 遇到的是复制之后、显示之前的失败；
- ③「视图构建/显示异常被笼统吞掉」——**成立，根因在上下文**：旧 `contextFrom()` 先试菜单对象 `getContext()`，失败就退到 `topActivity()`（靠反射 `ActivityThread.mActivities`，受隐藏 API 限制不可靠），再失败就用 `Cfg.getAppContext()` 的**应用上下文**去 `new Dialog(...).show()`——应用上下文没有窗口 token，`show()` 必抛 `BadTokenException`，正好对应「预览根本没打开、图也没发」。旁证：模块自己的 `MediaPickerHook.onPicked` 通篇也只用 `MsgCache.appContext()` 做 Toast（它根本不弹窗）；而模块里所有能正常弹出的 UI（DarkInput/WebLoginUI/AccountPage）拿到的都是来自 View 的 Activity 上下文——PicPreview 是唯一一个从菜单对象/应用上下文取上下文的弹窗。旧构建在 lan 设备上的确切异常类名留在其设备日志里（旧代码只记了 toString、无堆栈），本包已按下面的方式根治并补全日志，下次若再失败，日志会给出完整堆栈。

**修法**：
1. **上下文四通道**（新 `resolveActivity()`）：菜单对象 `getContext()` 解包 ContextWrapper → 模块选择器自己的 `resultHost(菜单对象)`（它就是模块用来拉起系统选择器的宿主对象，可为 Activity/Fragment/View）→ **新增 `Activity.onResume` 追踪的前台 Activity**（install 时挂载，不依赖反射隐藏 API）→ 旧 ActivityThread 反射兜底。任一通道拿到未 finishing 的 Activity 才接管；
2. **拿不到 Activity 时不再吞图**：记 `[图片预览] 无法获得可用的 Activity 上下文（四通道均失败），已放行模块原流程` 并返回不接管，选图走模块原流程，不再出现「没发出去还只给一句失败」；
3. **全程日志**（模块既有日志通道 `Kernel.log`，logcat 标签 `QQMaxPort`，统一 `[图片预览]` 前缀）：接管、开始构建（带文件数与上下文类名）、视图构建完成、预览已显示各一条；失败记**异常类名+消息+前 10 帧堆栈+cause**。Toast 文案保留人话版不变；
4. 最终 dex 调用链实证：`PicPreview.install` 含 onPicked 与 onResume 双挂载；`takeOver → resolveActivity`（dexdump 可见调用点）；`prepare → showPreview → Dialog.show()` 链完整；发送仍走原 `Qk.createContact/createPicElement/createVideoElement/sendMsg` 链未动。

## 五、改动面与打包验包（本机已验）

- 改动面：与上一包逐条目 MD5 对照，39 个条目中**只有 `classes10.dex` 与签名三件套不同**，其余 35 个逐字节一致（Manifest 未动）。classes10：112 类 → **120 类**（新增 WebCard 5 + GroupInfoCardRow 3、MemberCard 删内核回调 −1、PicPreview +1、其余不变）。
- 打包沿用灰包修复管线：逐条目重组（`resources.arsc` 与 res 图片 **STORED**、全包 extra field 实测 **0**）、`zipalign -p 4`、同一把 AOSP testkey 重签。
- `apksigner verify -v`：**v1 / v2 / v3 均为 true**。
- `aapt2 dump badging`：`package='com.tencent.qqlitepro' versionCode='13' versionName='1.2.5'`——未升版。
- **`apktool d` 完整解包：退出码 0、零报错**；`WebCard`/`GroupInfoCardRow`/`MemberCard` 新 smali 实存。
- smali 3.0.3 回组装 classes10：成功、120 类、**无 Invalid register**；宽参审计（fix273/audit_wide.py）：43 条宽参 invoke **全部匹配、0 处不符**（含 `WebCard.setCard` 与 `MemberCard.promptRename` 的双 long 参数 invoke-static/range 寄存器数实测正确）。
- 最终 dex 字符串/调用点实存：`qun_info/set_group_card`、`改自己的群昵称`、`key_bundle_chat_uin`、`[图片预览]` 系列日志串、`EntryHooks → GroupInfoCardRow.install()` 调用点、`MemberCard.promptRename → WebCard.setCard` 调用点均命中；`modifyMemberCardName` 为 0 命中。

## 六、已知限制（如实说明）

- **网页接口无法在本机用 lan 的真账号验证**：端点与参数靠三份公开实现交叉核对 + 与已跑通的网页禁言同体系，成败最终以 lan 真机上服务器返回的 ec/em 为准；若 ec 非 0，Toast 会原样带回，把 Toast 原文回传即可继续定位。
- 改名片走的是网页 CK 对应账号的身份：CK 登录的账号须与当前要操作的身份一致（与网页禁言同一注意事项）。
- 群资料页新行在「修改群名」行不存在时（自己非管理员的群）回退插在「群成员」行之后；两个锚点都找不到时只记日志、不插入，不影响原页。
- 群资料页入口没有当前名片预填（该页无消息记录可读），长按菜单入口仍有预填。
- 图片预览的根因结论中，旧构建的确切异常类名未能从 lan 的 Toast 截图取得（旧日志无堆栈）；本包已用四通道上下文 + 全堆栈日志根治与兜底，若仍失败可按日志一锤定音。

## 七、给 lan 的真机复测清单

0. 先核对 MD5 是 **`f0dba96742f435d5e37e73f8e8b1d3ca`** 再装（与上一版 1.2.5 同签名，可直接覆盖）。
1. **先确保 CK 已登录**：模块主页「网页登录获取CK」扫码登录一次（与禁言共用同一个 CK；没 CK 时点改名也会自动拉起登录页，登录完再点一次即可）。
2. **群资料页新行**：进任意群的资料页（截图那页）→「修改群名」下面应多一行**「改自己的群昵称」**→ 点开输新名 → Toast 应为已修改；发条新消息或重进会话看自己名片已变。自己不是管理员的群里，这一行应出现在「群成员」下面。
3. **长按改别人**：管理员号在群里长按某成员 →「改群昵称…」→ 改名 → 不应再出现 -10122；对方发新消息看名片已变。普通成员号改别人应被服务器拒、Toast 带回原因。
4. **长按改自己**：长按自己 →「改我的群昵称…」→ 改名成功（同 2 的效果）。
5. **图片预览**：聊天里点「相册」选 1 张图 → **应直接弹出全屏预览** → 点「发送」图片正常发出；再选一次点「取消」不发。若仍失败：回传 logcat 里标签 `QQMaxPort` 的 **`[图片预览]`** 开头日志行（尤其是「预览打开失败:」那条的堆栈），不要只回 Toast。
6. 顺带回归：单人禁言（网页接口）、全员禁言、踢人、多账号切换照旧可用。
