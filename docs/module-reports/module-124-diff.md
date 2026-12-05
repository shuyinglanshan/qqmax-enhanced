# QQMax 增强模块 1.2.4 vs 1.2.2 Diff 报告 + xi2.7 移植记录

> 方法：jadx 1.5.1 全量反编译两版（1.2.2 单 dex；1.2.4 共 9 个 dex），对自有包
> `com.tencent.qqlitepro` 做类清单 / 方法签名 / 字符串常量三路对比，关键结论逐个回读源码核对。
> 证据目录：`~/workspace/qqmax/m124/`（jadx122 / jadx124 / apk122 / apk124）。
> 外援审计：已按 lan 授权向 apikey.casa 发起两轮审计（diff 结论 + 新代码），但该站 chat 接口
> 当时整体 503，未取得回答，全过程与原文见 `~/workspace/qqmax/ext-audit-xi27.txt`。

## 0. 版本概况

| | 1.2.2 | 1.2.4 |
|---|---|---|
| versionName / code | 1.2.2 / 9 | 1.2.4 / 12 |
| 包名 | com.tencent.qqlitepro | 不变 |
| dex | 单个 classes.dex（2.78MB） | 9 个 dex（合计约 3.9MB） |
| 自有顶层类文件（jadx） | 45 | 60 |
| targetSdk | 30 | 30（不变） |

## 1. 新增 / 删除类

**新增（真实类）**：
- `net/QqMaxReporter`、`net/FeedbackApi` —— 作者服务器 `qm.xtctoolkit.top` 通道
- `ui/BetaPage`、`ui/BetaDetailPage`、`ui/FeedbackPage`、`ui/NoticePage` —— 内测/反馈/公告页
- `util/CrashLog`、`util/Ctx`、`util/FileDownloader`、`util/Lanzou`、`util/Reflect`、`util/Storage` —— 工具类

**删除**：无功能类删除（仅 1 个合成类 `http/QqKernel$$ExternalSyntheticApiModelOutline0` 消失）。

## 2. 实质变化（按功能）

### 2.1 作者基建（新增，全部不移植）
- **QqMaxReporter（遥测心跳）**：每 180 秒向 `https://qm.xtctoolkit.top/qqmax/api` 上报 QQ 号 + 昵称
  （硬编码 REPORT_KEY 签名；MainHook 字符串自述「5 分钟内未获取到昵称，放弃本次上报（不会用 QQ 号代替）」）。
  属作者侧数据收集，**排除**（同 F30 线，且涉及用户 QQ 号外发）。
- **FeedbackApi**：同服务器的反馈提交 + **群精华接口** `/api/essence`。1.2.4 的「设为精华/取消精华/
  精华列表」是把消息 elements、发送者等 POST 到作者服务器实现的，**不是本地内核调用**——依赖作者
  服务器且要上传消息内容，**排除**。
- **BetaPage/BetaDetailPage（内测版本申请/取消资格）、NoticePage（公告轮询 + 未读角标）、
  FeedbackPage（问题反馈 + 附带崩溃日志）**：全是作者分发通道，**排除**（同 F30/F31 线）。
- **官方群门禁重做**（MainHook）：快速重试 25 次、内核推送实时命中即注入、设置页「立即检测」手动
  重检、门禁状态行。属 F31 作者门禁，**排除**（内置版从来不需要门禁）。

### 2.2 被作者停用的功能
- **ChatCardInjector 被掏空**：1.2.4 中 `CARD_RENDER_ENABLED = false`、`patch()` 为空实现、
  `refreshChatList()` 空方法——**QQ 邮箱会话卡片（F23 的卡片部分）在 1.2.4 实际停用**。
  QqMailManager 本体仍在且变大（1208→1686 行，邮箱页改走网页正文解析），只是卡片不渲染了。
  内置版本来就未移植邮箱（F23），无影响，仅记录作者动向。

### 2.3 Config 新增键（util/Config 1467→1998 行）
| 键 | 用途 |
|---|---|
| `catgirl_peers` | 单后缀的会话白名单（条目以 \u001f 分隔，首个 `|` 字段为 peerUid，空=全部） |
| `catgirl_suffix_rules` | 后缀多规则：每行 `后缀<TAB>会话列表`，第一条命中生效 |
| `group_stat_days` / `group_toast_enabled` | 群消息统计天数 / 群统计提示开关 |
| `image_save_dir` / `video_save_dir` | 图片 / 视频保存目录自定义（含 SAF 树 URI → 路径映射） |
| `temp_chat_enabled` | 临时会话功能开关 |
| `qq_dynamic_whitelist` → `qq_dynamic_blacklist` | QQ 动态名单语义反转：白名单改黑名单 |

### 2.4 QqKernel 大改（6585→9995 行）
- **临时会话整套重写**：快照（snapshot）式管理 + 未读/置顶/免打扰标记落盘；字符串自述
  「（消息回调/数据源捕获/好友校验/发送放行/清未读）· 卡片渲染已交由插件」——渲染交给 JS 插件，
  更深地依赖 Xposed + 插件运行时。
- **groupMsgStats(groupCode, days, StatsProgress) + stopGroupMsgStats**：按消息 seq 全量扫描群
  历史做发言统计（带进度/ETA/可停止），入口在聊天左滑面板「消息数据」（UiPatcher 注入）。
- **setLongNick / setLongNickViaHostWrapper**：经 `IProfileService` 改个性签名——先按混淆名 `n`
  (String, IOperateCallback) 找，找不到回退宿主包装层（MobileQQ.peekAppRuntime →
  getRuntimeService(IKernelService) → getProfileService）再按 (String, 接口) 形状扫描。
- 其它：`autoMarkRead`、群信息 `getGroupAllInfoEx`/`getGroupInfoRobust` 健壮化、昵称截获
  （ContactRepo hook）、官方群确认缓存。`recallMsg`、`approveFriendRequest` 等旧方法在 jadx 中
  变成未反编译状态（方法体存在，jadx 放弃），不是删除。

### 2.5 UiPatcher 新增注入（3631→5659 行）
- 长按菜单「设为精华/取消精华」行 + 群精华入口 —— 走作者服务器（见 2.1），不移植。
- **分享群聊**：群设置页注入入口，取群信息生成加群链接复制到剪贴板。
- **修改个性签名入口**：注入宿主资料页 SelfEditProfileFragment（宿主类在 M2.5 存在，已核对）。
- **动态点赞昵称显示**：hook QZoneFeedAdapter 显示点赞人昵称 + 点赞查看器（F24 周边）。
- **宿主媒体保存路径重定向**：hook momoi `MediaSave.toGallery`，按 image/video_save_dir 分流
  （宿主 MediaSave 类在 M2.5 存在，已核对）。
- **全局蓝奏云链接识别**：聊天中蓝奏云链接点击 → 模块内解析直链下载（util/Lanzou + FileDownloader）。
- 聊天左滑面板注入「消息数据」（群统计入口）；ChatListFragment 实例捕获（供导航）。
- RecyclerView 布局竞态兜底在 MainHook（拦截 IndexOutOfBounds 崩溃）。

### 2.6 无语义变化的部分
防撤回（MsgListenerHook/MsgCache）、自动/关键词回复、AI 总结、定时消息、翻译、伪媒体
（FakeImage/FakeVoice）、HTTP API、插件引擎：只有日志文案与内部重构层面的变化，功能语义与
1.2.2 一致——这些功能 fix25 已按 1.2.2 移植，**不需要重移**。PluginEngine/PluginAPI 变大
（788→1160 / 1208→1482 行）主要是配合临时会话插件渲染与新 API 暴露。SettingsInjector
10297→15719 行的大增量基本由上述新页面（精华/统计/临时会话/内测/反馈/蓝奏云/保存路径）构成。

## 3. 本次（xi2.7）实际移植

基线 = fix25 成品（只换 classes7.dex + AndroidManifest.xml，其余 7 个 dex 与 fix25 逐字节一致）。
移植源码在 `port/src/momoi/mod/qqpro/qqmax/`（batch30：`port/sources30.txt`、classes30batch、smali-new30）。

1. **F09 后缀升级到 1.2.4 语义**（SuffixHook 重写）：
   - 新增 `apply(ArrayList, Object contact)`：从 Contact.peerUid 取目标会话；
     先查 `catgirl_suffix_rules` 多规则（第一条命中生效），无规则时走旧单后缀 +
     `catgirl_peers` 白名单（空=全部）。匹配器兼容模块原格式（\u001f 分隔、`uid|…` 条目）
     与本包设置页的逗号分隔写法。
   - smali 挂载点：MsgServiceImpl 的 5 处调用（sendMsg ×3、sendMsgWithMsgId、sendMsg_0）
     全部改为传 p1（Contact）；sendMsg_0 因 .registers 20、p4=v18 短格式超限，改用
     move-object/from16 v0/v1 + invoke-static/range。组装日志 0 条 Invalid register。
   - 设置页（基础设置 → 消息后缀）新增：后缀生效会话 uid、后缀多规则两个编辑行。
2. **修改个性签名**（新类 ProfileNick，1.2.4 新功能）：
   - 反射链与原模块一致（MobileQQ → peekAppRuntime → IKernelService → getProfileService），
   - 方法挑选做了三级加固（"n"+IOperateCallback → 任意名+IOperateCallback 类型 →
     (String, 接口) 且接口含 (int,…) 首参方法），避免裸形状误中其它写方法；
   - 后台线程 + Proxy 回调 + 12 秒超时；入口在基础设置 →「我的资料 → 修改个性签名」。
   - ⚠ 本地移植 ≠ 服务端放行：签名最终是否生效以服务器回调 code 与实际显示为准，未真机验证。
3. **图片保存目录自定义**（PicSaver，1.2.4 的 image_save_dir）：
   - 长按保存图片时读 `image_save_dir`，非空用自定义目录，空仍为默认 Pictures/QQ Max；
     设置页新增「图片保存目录」编辑行。video_save_dir 未移植（本包无视频保存功能可挂）。

## 4. 未移植及原因

| 功能 | 原因 |
|---|---|
| 群精华（设为精华/精华列表） | 1.2.4 实现依赖作者服务器代操作且上传消息内容（FeedbackApi /api/essence），排除 |
| QqMaxReporter 心跳上报 | 作者遥测（上报 QQ 号/昵称），排除 |
| 内测页/公告页/反馈页/门禁重做 | 作者分发基建（F30/F31 线），排除 |
| 群消息统计 groupMsgStats | 需按 seq 全量扫群历史（数千行扫描/进度/缓存逻辑），且统计口径依赖内核历史接口在手表版的完整度，未验证前不硬塞；后续可单独立项 |
| 临时会话（F21） | 1.2.4 改为快照 + 插件渲染，深依赖 Xposed/JS 插件运行时，smali 内置无等效 |
| 分享群聊 | 加群链接生成依赖群信息字段在手表版的可用性未核实，价值低，本轮未做 |
| 动态点赞昵称/点赞查看器 | F24（QQ 动态自动任务）本体未移植，单独挂昵称显示无入口数据流 |
| 蓝奏云链接识别下载 | 全局链接点击拦截是框架级 hook，内置 smali 无等效挂载点 |
| RV 布局竞态兜底 | hook 的是框架 RecyclerView，内置版无法全局等效 |
| F03/F04/F06–F08/F15–F19/F23–F26/F29（1.2.2 时未移植项） | 1.2.4 未改变其落地条件（宿主缺类/依赖 Xposed/量大），维持原评估；F27/F28/F30/F31 为硬排除线，不做 |

## 5. 多账号与单人禁言保留确认

- **多账号**：AccountSwitcher / AccountPicker 类在最终 classes7.dex 中齐全（182 个 qqmax smali）；
  其宿主挂载点所在的 classes2.dex（设置页入口行）与 classes4.dex（登录页按钮）与 fix25
  **逐字节 MD5 一致**（见 §6），未被本轮改动触碰。
- **单人禁言**：WebMute 类齐全；长按菜单挂载点所在 classes4.dex、群管理页 GroupManageUI
  （classes7 内）均在；classes7 之外全部 dex 与 fix25 一致。禁言仍走网页 CK 接口
  （须群主/管理员，服务器说了算；内核单人禁言被服务端按产品拒绝 -10122 的结论不变）。

## 6. 验包结果（QQ_Max_xi2.7.apk）

- 包名 `com.tencent.qqlite`，**versionName `M2.5-xi2.7`，versionCode 2470**（> fix25 的 2469，可覆盖装）。
- 大小 49,747,590 字节，**MD5 `d50b013d0cfedf05f90e6fad691e3daa`**。
- 签名：apksigner verify 通过，**v1/v2/v3 均为 true**；证书为 AOSP testkey
  （SHA-256 `a40da80a59d170caa950cf15c18c454d47a39b26989d8b640ecd745ba71bf5dc`），与 fix25 完全一致。
- dex 对比（vs fix25）：classes.dex/2/3/4/5/6/8 **逐字节相同**，仅 classes7.dex 不同；
  包内 classes7.dex MD5 `81905901c3918f31a57b278b88dc587b` 与构建产物 classes7-v31.dex 一致；
  包内 AndroidManifest.xml 与补丁产物一致（MD5 `7159e094878c12f05e2ec367dce4e516`）。
- 最终 classes7 反汇编复核：移植类 182 个 smali 齐全（含新类 ProfileNick×3、SuffixHook、
  AccountSwitcher/AccountPicker/WebMute/GroupManageUI 全套）；SuffixHook 新签名调用点 5 处都在；
  invoke 总数 6417（fix25 为 6152，增量与新代码量相符）；组装日志 **0 条 Invalid register**。
- manifest 改版走字符串池追加法（patch_manifest.py，断言旧 versionCode=2469、旧
  versionName=M2.5-xi2.6-fix25 后才写入），未用 apktool 重打包。

## 7. 未真机验证（重要）

以下均未在真机验证，须 lan 实测：
1. 覆盖安装 fix25 → xi2.7 是否顺利（同证书 + code 2470，理论可覆盖）。
2. 后缀多规则/白名单：分会话生效是否符合预期（peerUid 取值来自 Contact 字段反射）。
3. 修改个性签名：IProfileService 在当前宿主上的方法名/回调 code、服务器是否接受。
4. 图片保存目录：自定义目录的写入权限（公共目录外路径可能被系统限制）。
5. fix25 遗留待验项（多账号切换全链、fix19 无 CK 拉登录页等）仍未验，本轮未改变其状态。
