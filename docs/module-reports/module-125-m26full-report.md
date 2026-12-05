MD5 0931466ad313608196b69dd711b971fd —— QQMax 增强模块 1.2.5（versionName 1.2.5 / versionCode 13 不变）M2.6 差集补齐报告（m26full）

基线：62da1022…（module-125-mailcard-report.md）。本轮只换 classes10.dex（家族级 smali 合并：新增 Haptics / EmotionPanel / BulletinPublish 三个家族共 20 个 smali 文件，改动 BasicRows / EntryHooks 两个家族共 12 个文件，其余 175 个文件与基线逐字节同源；classes1–9、resources.arsc、res 逐条目 MD5 与基线全同，仅 classes10.dex 与签名三件变化，resources.arsc 仍 STORED、无 extra field）。testkey 签名（证书 SHA-256 a40da80a…），apksigner v1/v2/v3 全过，aapt2 读数 1.2.5/13，apktool 完整解包 0 报错，classes10 宽参审计 6,859 条 invoke 0 不匹配，dexdump 0 Invalid register。功能注册清单（regress 的 20 项 + trio2 的 9 个新增点 + rename/mailcard 两轮复核项）逐项复核：本轮未动任何既有 hook 注册点（归一化对照证明改动严格限于上述 5 个家族），全部在册；本轮新增注册点 4 处（见第三节）已在最终 dex 实证。无新增上报；门禁语义未动（恒通过维持 mailcard 轮状态）；未改任何既有配置键名。**仍须先卸载旧版再装（testkey 不能覆盖作者原版 1.2.4；覆盖本模块自己的旧版可直接装）。**

---

## 一、盘点方法与差集清单

盘点来源：①zhx57/qqmax 仓库 README（网页拉取成功；GitHub API 当时被限流，发行说明以本地已下载的 M2.6 包 v20261204-052405 实测为准，与上轮 m26sync 的差集表交叉核对）；②M2.6 包本体全类表与定点 jadx 反编译（本轮新反编译 SystemEmotionSixColumn、FavEmotionRecentOrder、GroupBulletinApi、SystemEmotionFragment、FavEmotionFragment、SystemAndEmojiEmotionInfo，并以 dexdump 核对了 IKernelGroupService.publishGroupBulletin 的确切签名与各数据类的真实字段名）。

上轮 m26sync 已移植 5 项（群等级确认管线、表情回应 chips、连续发送、本地收藏、全部标为已读），本轮面对的剩余差集与处置：

| M2.6 功能 | 处置 | 说明 |
|---|---|---|
| 公告编辑/发布（BulletinEditorActivity + GroupBulletinApi.publish） | ✅ **本轮移植** | 实证其写路径是内核接口 publishGroupBulletin（非网页写接口、非手写 SSO），见第三节 |
| 系统表情六列（SystemEmotionSixColumn） | ✅ **本轮移植** | 机制逐行核对后以反射复现 |
| 收藏表情最近排序（FavEmotionRecentOrder，pref EmojiFavSort） | ✅ **本轮移植** | 同上 |
| 长按触觉反馈（long_press_haptics） | ✅ **本轮移植** | 挂模块既有长按菜单构建点 |
| AI 助手全套 | ⏸ 单列卡点（见第四节） | 18 个专属类、独立子系统，本轮不硬塞 |
| 输入状态显示（InputStatus） | ⏸ 未移植 | 其渲染走 M2.6 自家标题栏 Sink 接口，模块侧（原生标题栏）无稳定挂载点，硬挂只会错位/闪烁 |
| 左滑消息回复（MessageGestures） | ⏸ 未移植 | 手表小屏与滚动/返回手势冲突风险高，长按菜单已有回复路径，价值低 |
| 好友分组（BuddyGroups） | ⏸ 未移植 | 联系人列表数据源改造，工作量大且回归面广 |
| 临时会话列表（TempChatInbox） | ⏸ 未移植 | 会话列表数据源改造，风险高 |
| 通知回复（NotificationReplyService） | ⏸ 未移植 | 涉及宿主通知组件，超出 Xposed hook 稳妥范围 |
| 会话/设置搜索 | ⏸ 未移植 | 整套搜索 UI，体量大 |
| 视频流式播放（VideoStreamPlay） | ⏸ 未移植 | 改宿主视频播放链，需真机专项验证 |
| 图片表冠缩放（WearImageControls） | ⏸ 未移植 | 模块图片链已重（预览再发送/伪媒体），叠加风险高收益低 |
| 群助手聚合页 | ⏸ 未移植 | 与模块现有群管理长按菜单重叠度高 |
| 群邀请页（GroupInviteApi/Page） | ⏸ 未移植 | 价值中低 |
| 宿主 UI 类（主页导航、材质化界面、主题/深浅色、M3 设置重做、存储空间页、设置导出导入等 README 项） | ⏸ 不适用 | momoi 宿主界面层功能，非模块形态可移植范畴；模块宿主自带 M2.5 线界面 |
| **KeepAlive / MSF 保活全套** | ❌ **硬排除** | 红线，只列不做 |
| **群精华设置/取消（GroupEssenceApi，SSO + 手写 protobuf）** | ❌ **硬排除** | 红线（SSO 代操作），且手表版大概率撞 -10122 |
| **反检测（隐藏 root/调试/模拟器/VPN 检测上报，README「通知与系统」）** | ❌ **硬排除** | 风控绕过类，红线 |
| 作者基建/遥测类 | ❌ **硬排除** | M2.6 未见新增此类项；模块侧排除线不变 |

## 二、本轮移植的 4 项（入口与用法）

1. **公告发布**（新类 BulletinPublish）：入口在**群资料页**，「群公告」行正下方新增一行「发布群公告」（与「改自己的群昵称」行同页、同挂载法：原生树 + 显示树双路补插，幂等）。点开 → 深色输入框填公告正文（多行、纯文本）→ 确定后走内核 `IKernelGroupService.publishGroupBulletin(groupCode, p_skey, GroupBulletinPublishReq{text, pinned=0, picInfo=空, oldFeedsId=""}, IOperateCallback)` 发出，回调 code=0 toast「公告发布成功」，否则原样报服务器 code 与消息。psKey 取模块既有网页 CK 里的 p_skey（与禁言/改名片同一份 CK，`AutoCk.resolve()`）；CK 里没有 p_skey 时明确提示先去扫码获取 CK，不发空请求。权限由服务器判定（群主/管理员），非管理员会被服务器拒绝并看到原文。服务实例走 trio2 已验证的会话路线（sessionGroup 优先、nativeGroup 兜底）。
2. **系统表情六列**（新类 EmotionPanel 的一半）：打开聊天页的系统表情面板即自动生效——网格换 6 列 GridLayoutManager、按屏宽重算单元格尺寸（写适配器 gridSize）、单元格图片改 FIT_CENTER 满格、并把**全部系统表情**（QQSysFaceUtil 伴生对象 h()/j() 枚举）补进列表最前面（原面板只带子集）。开关：模块「基础设置」页「QQMax 增强」节 →「系统表情六列」，键 `emotion_six_columns`，默认开，即时生效（下次打开面板）。
3. **收藏表情最近排序**（EmotionPanel 另一半）：在收藏表情面板点用某个表情后，它的使用时间被记进本地（SharedPreferences `qqmax125_emoji_recent`，上限 200 条，纯本地不上传）；面板重开/数据刷新时列表按「最近用过的在前、没用过的保持原序」重排；新收藏的表情首次出现时自动标为最新，排到最前。开关：基础设置「QQMax 增强」节 →「收藏表情最近排序」，键 `fav_emotion_recent`，默认开。
4. **长按触觉反馈**（新类 Haptics）：长按任意消息弹出长按菜单的那一刻震动一下（25ms 单次）。挂载点与模块长按菜单行同源（momoi LongPressMenu.build 的 after-hook），所有消息类型都触发。开关：基础设置「QQMax 增强」节 →「长按触觉反馈」，键 `long_press_haptics`，默认开。

实现形态说明：表情两项的宿主类字段名是混淆单字母（已 dexdump 实证：SystemEmotionGridAdapter 的 List 字段与 int 字段各只有一个、FavEmotionGridAdapter 只有一个 List 字段、SystemAndEmojiEmotionInfo 两 int 字段依次为 emotionType/code），模块代码一律**按类型定位字段**、RecyclerView 只经反射调用、其 OnChildAttachStateChangeListener（接口）用动态代理——不硬编码混淆名，宿主小版本字段改名时也能自适应。挂载点为两 Fragment 的 Y_0（onCreateWatchView）after-hook + onResume 补挂（数据异步到达时靠打开/恢复两次补应用 + 350ms/1200ms 两次延迟重试兜底）。

## 三、注册清单审计（本轮新增点）

| 新增注册点 | 位置（最终 dex 实证） |
|---|---|
| Haptics.install → LongPressMenu.build hook | EntryHooks.install 调用链 + Haptics 类族（2 文件） |
| EmotionPanel.install → SystemEmotionFragment / FavEmotionFragment 的 Y_0 + onResume hook | EntryHooks.install 调用链 + EmotionPanel 类族（10 文件） |
| BulletinPublish.install → SettingFrame.Y_0 / Y hook | EntryHooks.install 调用链 + BulletinPublish 类族（8 文件） |
| 基础设置 3 个新开关行 | BasicRows 原生行与手工兜底行两路均已加（长按触觉反馈/系统表情六列/收藏表情最近排序） |

既有 29+ 项注册点：本轮 classes10 归一化对照证明未改动其任何文件，classes1–9 逐字节未动，全部保持在册。

## 四、AI 助手全套：卡点单列（未移植原因）

M2.6 的 AI 助手是独立子系统：`momoi/mod/qqpro/hook/ai/` 下 18 个顶层类（AiAssistantActivity、AiReplyActivity、AiSettingsActivity 三个完整 Activity，AiClient 流式客户端，AiTools 工具调用框架，AiStore/AiPrefs 独立存储与配置，AiComposer/AiMessageView/AiTopBar 等整套自绘 UI，另有 TextEnhancer 文本润色）。移植到模块形态需要：①在 Xposed 环境里无宿主 Activity 注册地新建整套聊天 UI 与配置页；②AiTools 的工具执行（代查消息/资料等）深度绑 M2.6 宿主内的服务封装，模块侧要逐个换成自有 Kernel 反射链重写；③流式渲染与会话存储要与模块既有配置体系重新对接。三项都是「一轮专项」的量，硬塞进本轮只能交半成品，故按任务口径单列卡点、建议单开一轮。部分覆盖现状：模块已有 1.2.4 自带的 AI 总结与关键词 AI 回复（走模块自有 AI 配置），日常总结类需求不缺位。

## 五、新增功能总计数（lan 要的数字）

以**原版 1.2.4 为基线**，本系列历轮给模块新增的功能（逐项有报告出处）：

**新增功能（本轮前 12 个）**
1. 多账号切换（module-125-report）
2. 扫码获取 CK（原名网页登录获取CK，rename 轮改名；module-125-report/entry）
3. 单人禁言·网页版（module-125-report）
4. 改群昵称（改自己 + 管理员改成员，网页端点；features2/cardfix）
5. 群资料页「改自己的群昵称」行（cardfix/grouprow）
6. 图片预览再发送（features2；含多图/图文混发修正）
7. 群等级徽章 + 长按等级详情（levelbadge 起，含后续服务器管线重做；level-react 的查看等级并入此项）
8. 查看消息表情回应（level-react）
9. 表情回应 chips 常驻显示（m26sync）
10. 连续发送（m26sync）
11. 本地消息收藏（m26sync）
12. 全部标为已读（m26sync）

**本轮再加 4 个**
13. 公告发布（群资料页行 → 内核接口）
14. 系统表情六列（+ 补齐全部系统表情）
15. 收藏表情最近排序
16. 长按触觉反馈

**修复/恢复类（不计入新增数）1 个**：QQ 邮箱会话卡片（作者在 1.2.4 亲手掏空成存根，mailcard 轮从 1.2.2 移植完整实现恢复）。
**移除类 1 个**：官方群门禁（mailcard 轮按 lan 令移除）。

**结论数字：增强模块 1.2.5 至今共新增功能 16 个（此前 12 + 本轮 4），另有恢复 1 个、移除门禁 1 个。**

## 六、真机复测清单

1. **公告发布**：以群主/管理员身份进任意群 → 群资料页应在「群公告」行下方看到「发布群公告」→ 点开填一段文字 → 确定后应 toast「公告发布成功」，去群公告页确认新公告在列；换普通成员身份再发一次，应被服务器拒绝并显示原文（预期行为）。CK 未获取时点发布应提示先扫码获取 CK。
2. **系统表情六列**：聊天页打开系统表情面板——应为 6 列、表情明显变多（经典小黄脸全量）；关基础设置里「系统表情六列」后重开面板应恢复原列数。
3. **收藏表情最近排序**：收藏面板里点用一个排在后面的表情发送 → 退出重进收藏面板，它应排到最前；新收藏一个表情，它应出现在最前；关开关后不再重排。
4. **长按触觉反馈**：长按任意消息，菜单弹出时应有一下短震；关基础设置里「长按触觉反馈」后长按不再震。
5. **回归顺手点**：多账号切换、单人禁言、改群昵称、群等级徽章、查看表情回应、图片预览再发送各点一次（本轮未动其代码，classes10 其余家族逐字节未动，classes1–9 未动）。

工作目录：`~/workspace/qqmax/m26full/`（源码 src/ 为 rename/src 全量 + 本轮 3 新类与 2 文件改动；work/ 内有基线包 prev-62da1022.apk、合并 smali 树与验包产物）。
