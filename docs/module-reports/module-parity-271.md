# QQ Max xi2.7.1 对齐报告：删除群管理 + 与「Xposed 启用 QQMax增强模块 1.2.4」的功能对齐

> 基线：QQ_Max_xi2.7.apk（M2.5-xi2.7 / code 2470）。产物：QQ_Max_xi2.7.1.apk
> （M2.5-xi2.7.1 / code 2471）。方法：全集 = module-analysis.md 的 F01–F31 +
> module-124-diff.md 的 1.2.4 新增清单，逐项过。宿主类存在性证据来自对宿主
> 8 个 dex 的已定义类全量解析（40,748 个类，工具 parity/list_classes.py，
> 结果 parity/host-defined.txt）——本轮多项旧结论被该证据修正（见 F15）。

## 1. 删除群管理（fix11 的那套）

删除对象（源码归档在 `removed271/`，不再参与构建）：

| 对象 | 内容 |
|---|---|
| `GroupManageUI.java`（572 行） | 群管理页：网页版群列表/成员列表/删成员/成员禁言页/批量退群/批量解散/批量全员禁言/批量管理 |
| `WebGroup.java`（308 行） | 群管理页专属的网页群接口（群列表/成员列表/删成员） |
| `KernelGroup.java`（108 行） | 群管理专属内核动作：解散 destroyGroup、退群 quitGroup、批量 run/runBatch、全员禁言 run 通道 |

删除的入口：
- 设置主页「群管理（群列表 / 成员管理 / 解散退群 / 批量管理）」导航行（QQMaxSettingsUI）。
- 群聊长按成员菜单的「解散群聊」「退出群聊」两项（GroupAdminMenu，原走 KernelGroup）。

**保留（lan 点名的单人禁言及同菜单功能，未误删）**：
- 单人禁言：长按菜单预设 10 分钟/1 小时/1 天/7 天/30 天 + 自定义时长 + 解除禁言，走 **WebMute**（网页接口）——WebMute 类完整保留。
- 全员禁言/解除全员禁言：长按菜单项保留，走宿主内核 `IKernelGroupService.setGroupShutUp`（GroupAdminMenu.doGroupShutUp），不经 KernelGroup。
- 踢出群聊：保留，走 `IGroupService.kickMember`。
- WebMute 的 CK 来源 AutoCk/WebLoginUI/WebAccounts 保留（注释中对 WebGroup 的提及已清理）。
- KernelGroup 与 IKernelGroupService 不是一回事：后者是宿主内核接口，BulletinAll（群公告全量）与 GroupAdminMenu 全员禁言都在用，未动。

回归证据：
- 最终 APK 的 **10 个 dex 全部**做字符串检索 `qqmax/GroupManageUI|qqmax/WebGroup|qqmax/KernelGroup`：**均为 0**（类型描述符与 Class.forName 字面量都在 dex 字符串池内，一并覆盖）。
- 本轮全部宿主 smali 树（s-classes/2/3/4/8）与 classes7 合并树同样 grep：0 引用。
- 被删功能无 manifest/资源入口（纯代码 UI），无残留启动路径。
- 设置页入口（QQMaxSettings.attach）、长按菜单（GroupAdminMenu）、多账号（AccountSwitcher/AccountPicker）类在最终 classes7 中齐全（见 §6）。

顺带（lan 的 1.2.4 对齐要求）：长按菜单原「解散/退出」的位置补了 1.2.4 的
「分享群聊」项（见 §2 表）。

## 2. 功能对齐总表

状态说明：✅ 已对齐（含本轮新落地）｜🟡 部分对齐（差异写明）｜❌ 无法落地（证据确凿）｜🚫 主动排除（既定线）

| 功能 | 模块行为（1.2.4 启用后） | 内置现状（xi2.7.1） | 本次动作 | 证据 / 原因 |
|---|---|---|---|---|
| F01 防撤回 | mode1 拦截删除+渲染还原；mode2 放行但记录原文 | ✅ 与模块一致（fix25 已移植语义：shouldBlockDelete/restoreForRender/markDeleted），配置键 enabled/mode 同名同默认 | 核对无差异，未动逻辑 | AntiRecall.java 与模块 MsgCache 行为对照（module-analysis §5.2） |
| F02 灰条原文 | mode2 时灰条注入被撤回原文（patchGrayTipCell） | ✅ 本轮落地 | 新增 classes2 挂载点 WatchGrayTipsCell.d（头存 item、尾在 setText 后追加原文）；宿主 bind 每次重写文本，回收复用不会残留（等效模块的 resetGrayTipsStyle） | 目标类在 classes2 已定义类清单命中；补丁点已验（§6） |
| F03 徽标/红边 | BaseCell 绑定后打红边框+角标（已编辑/伪图/伪语音） | 🟡 文字标记已落地；红边框未复刻 | 新增 classes3 挂载点 BaseWatchItemCell.i → CellStyle：已编辑文本替换+「（已编辑）」、伪媒体角标以文字徽标呈现 | 红边框需改气泡背景 drawable，该 drawable 在宿主中被回收 cell 共享，强改会串色；文字标记承载同一信息，无此风险——取舍已记录 |
| F04 长按编辑 | 长按菜单加「编辑」行，本地改显示文本并打已编辑标 | ✅ 本轮落地 | 新增 classes4 挂载点 LongPressMenu.build（头存 fragment/record/item、唯一 return 前注入行）→ LongPressExtra + CellStyle.EDITED；条件同模块（有文本、未撤回、非自己消息） | 差异：模块的 EDITED_TEXT 随 MsgCache 落盘，内置版为内存态（重启失效，点编辑时 Toast 明示） |
| F05 波形防崩 | PttAudioWaveView 数据类型守卫 | ✅ 已移植（WaveGuard），本轮未动 | 核对无差异 | — |
| F06 伪图片 | 任意文件封装 PNG（QQLMIMG 标记+JSON 元信息）发送，>20MB 分片 | ✅ 本轮落地且线兼容 | FakeMedia：封装格式逐字节按 1.2.4 FakeImage 复刻（PNG 前缀+IEND 后 MAGIC `QQLMIMG`+U16BE 长度+JSON{n,m,s,t,sh,i,c,fs,fm}+原文，分片阈值 20MB 同模块）；发送走宿主 IMsgApi.createPicElement（与模块 QqKernel 同一工厂），回退手工 PicElement | jadx124 FakeImage 源码逐项对照 |
| F07 伪语音 | 文件封装为 .amr（QQLMFAKE 开头）按语音发送；URL 转语音 | ✅ 本轮落地且线兼容 | FakeMedia.wrapVoice/sendVoiceUrl，格式按 1.2.4 FakeVoice 复刻；发送走 createPttElement/手工 PttElement | jadx124 FakeVoice 源码对照 |
| F08 伪媒体接收还原 + 文件详情 | 识别伪媒体→下载原文件→分片归集→MD5 校验还原到 downloads；长按菜单有文件详情/还原行 | ✅ 本轮落地（还原触发条件有差异，见右） | FakeMedia.onIncoming（Hook.call(1) 入站分发）+ 角标识别（fileName qqlpi_/qqlpis_ 前缀 + 本地文件解析双路）+ .parts 归集与全量 MD5 校验；LongPressExtra 加「文件详情」（文件名/MD5/大小/路径/尺寸/时长）与「伪媒体：还原原文件」行 | 差异：模块在识别后主动调 getRichMediaElement 拉原文件；内置版在本地文件可解析时还原（宿主图片下载完成后即可，长按菜单还原行可重试），未实现主动 RichMedia 拉取——宿主 RichMediaElementGetReq 类存在（已定义类命中），其请求构造/回调字段未在本轮核实完，不硬塞 |
| F09 后缀 | 1.2.4 多规则+分会话白名单 | ✅ xi2.7 已升级至 1.2.4 语义 | 本轮核对无差异 | module-124-diff §3 |
| F10 自动回复 | 私聊自动回复+白名单+艾特选项+60s 冷却 | ✅ 已移植，键名/默认值一致 | 核对无差异 | ReplyHook |
| F11 关键词回复 | 多规则 关键词\|回复\|会话 | ✅ 已移植 | 核对无差异 | ReplyHook |
| F12 关键词 AI | 命中关键词走 OpenAI 兼容接口生成回复 | ✅ 已移植（keyword_ai_* 键一致） | 核对无差异 | AiSummary.keywordReply 路径 |
| F13 定时消息 | 多规则+旧单规则，30s 轮询，防同日重复 | ✅ 已移植；本轮把轮询改为睡到分钟边界（见 §4），触发语义（HH:mm 匹配+按日去重）不变 | 优化 | TaskScheduler |
| F14 AI 总结 | 接管宿主 Summarizer，未配置沿用原生 | ✅ 已移植，挂载点与模块精确签名一致 | 核对无差异 | module-analysis §2.11 目标核对 ✔ |
| F15 翻译 | 替换 Translator.translate 为自定义网关+有道回退 | ✅ **本轮落地** | 新增 classes3 挂载点 Translator.translate 头：translate_enabled（默认开）时走 TranslateHook（corexwear 网关优先、有道网页回退、原 Function1 回调回填），否则放行原生 | **旧分析结论错误已纠正**：1.2.2 分析称宿主无 Translator 类；本轮已定义类全量扫描（40,748 类）证实 `Lmomoi/mod/qqpro/hook/translate/Translator;` 在 classes3 中定义且 translate(String,String,Function1) 签名与模块期望一致——即模块在该宿主上本就能装上，内置版现已等效 |
| F16 系统媒体选择器 | 接管 + 面板相册格→系统选择器（多选），回传后插入输入框或内核发送 | ✅ 本轮落地（发送走内核路径） | 新增 classes8 挂载点 MenuFrame.onViewCreated（接管相册格，含延迟重试接管）+ classes4 挂载点 WatchAIOFragment.onActivityResult（消费自有请求码，复制文件后按当前会话 CurrentContactKt 内核发送图片/视频）；system_media_picker 双点门控同模块 | 差异：模块优先把图片以 ImageTag 令牌写回内联输入框（需输入法打开态），失败才内核发送；内置版直接内核发送，结果等效（消息发出），少了「先进输入框预览」一步 |
| F17 原生选择器桥接 | 把宿主选人 Fragment 编程式拉起，供模块设置页选会话/选人 | 🟡 等效替代 | 未移植桥接本体。理由：它是模块**设置 UI 的内部基础设施**（无独立用户功能），其用途（给白名单/规则选会话）在内置设置页由直填 uid 完成，配置结果一致；桥接的目标 Fragment 在宿主存在（已定义类命中），但把全部 uid 输入框改造成编程式导航选人属于 UI 重构而非功能缺口 | module-analysis §2.7 依赖关系 |
| F18 加好友入口 | 陌生人/临时会话聊天设置页注入「添加好友」，点击发申请 | ✅ 本轮落地 | SettingFrame 挂载路径（已有 QQMaxSettings.attach）扩展：chatType=100 的会话设置页加「添加好友」行；另在设置主页加「添加好友」页（uid/uin 输入）。发送按 1.2.4 QqKernel.sendFriendRequest 的已验证配方：ReqToFriend(11 参构造) + IBuddyService 的 (ReqToFriend, IOperateCallback) 方法 | jadx124 QqKernel 9500 行起的配方逐项对照 |
| F19 好友验证问答 | 对方设问答时原生流程无法答题，模块在提交点弹窗问答案 | ✅ 本轮落地（提问时机不同） | AddFriend.requestFlow：先经 IKernelBuddyService 设置类调用读 addFriendSetting/question，setting=1 时弹 DarkInput 显示问题，答案随 ReqToFriend 一并发；setting=2 明确提示拒绝 | 差异：模块是在原生搜索加好友流程的 emit 点拦截弹窗；内置版没有复刻那条原生搜索流程，问答发生在自己的申请入口内——到达服务端的调用相同 |
| F20 图片长按保存 | 图片查看器长按保存到 Pictures/QQ Max | ✅ 已移植；本轮补视频目录 | PicSaver 按媒体类型分流 image_save_dir / video_save_dir（见 1.2.4 新项） | MediaPager 挂载点不变 |
| F21 临时会话 | 强制显示 + 发送放行（chatType 1→100）；1.2.4 改为快照+插件渲染 | 🟡 发送放行已落地；列表渲染未落地 | TempChat：入站 chatType=100 的记录学习 peerUid 并落盘（对应模块 TEMP_CHAT_PREF/known），发送时在 MsgServiceImpl 头补丁（SuffixHook 同点）把已知临时会话 Contact 的 chatType 1→100，与模块日志行为一致；temp_chat_enabled 默认开（1.2.4 getter 恒 DEFAULT_ENABLED=true） | 未落地部分证据：1.2.4 源码自述「卡片渲染已交由插件」——渲染依赖 JS 插件运行时 + PluginAPI.hook（见 F26），内置形态无等效；1.2.2 的数据源/渲染多点 hook 在 1.2.4 已被作者弃用，不按旧版复刻 |
| F22 群公告全量 | 全局监听+分页拉全量公告 | ✅ 已移植（BulletinAll），键 bulletin_all_enabled 一致 | 核对无差异 | — |
| F23 QQ 邮箱 | JavaMail IMAPS 收信/轮询/未读/通知，SMTP 发信，邮箱页 UI，会话卡片 | ✅ 本轮落地核心（卡片除外，见右） | MailCore：验证（imap.qq.com:993 授权码）→ mail_verified；轮询写 mail_unread_count/mail_last_uid/mail_inbox_cache（键与模块一致）；新邮件通知受 mail_dnd 控制；SMTP smtp.qq.com:465 发信；设置页含账号/验证/收件箱/写信。**JavaMail 库（javax.mail+com.sun.mail+javax.activation，375 类）从模块 APK 整包搬入宿主新增 classes9.dex** | 卡片：1.2.4 作者已停用 ChatCardInjector（CARD_RENDER_ENABLED=false），故「不渲染卡片」正是与 1.2.4 启用效果一致。差异：正文 HTML 模块经 /mail_html 渲染 IMAP 正文，内置版 /mail_html 以缓存列表页替代，未做按需正文拉取 |
| F24 QQ 动态 | 定时点赞/评论，白名单（1.2.2）→黑名单（1.2.4），每日上限 | ✅ 本轮落地（宿主通道） | 新增 classes.dex 挂载点 QZoneFeedAdapter.onBindViewHolder（模块自用的捕获点之一）捕获 (host, feed)；调度挂 TaskScheduler 分钟循环：qq_dynamic_time 每日 + qq_dynamic_interval 间隔双模式；执行走宿主 QzoneActions.toggleLike / QzoneCommentThread（模块的通道 1）；**qq_dynamic_blacklist 按 1.2.4 语义**；like/comment 上限与按日去重落盘（防 toggleLike 误取消赞） | 未用模块通道 2（QZone Web API）：其票据（pskey 等）获取路线与已证伪的自动 CK 路线同源，见 auto-ck-findings；不影响功能达成 |
| F25 HTTP API | 进程内 HTTP 服务（默认 8081，全网卡、无鉴权）+ 管理后台 | ✅ 本轮落地核心路由（绑定范围有意收紧） | HttpApi：/api/version、/api/config（GET/POST）、/api/sessions、/api/stats、/send_msg、/send_reply_msg、/set_whitelist、/get_sessions_info、/ 与 /admin 管理页、/mail_html（转 MailCore）。**有意差异：只绑 127.0.0.1**——模块全网卡无鉴权等于同局域网任何人可发消息/改配置，内置版不复刻该风险，本机脚本调用不受影响 | 未覆盖路由：/get_friend_requests、/handle_friend_request、/get_group_requests 等申请处理类与 /send_image、/send_video、/get_msg_history、/ban_all_status——这些依赖模块 QqKernel 的申请/历史封装，内置版的对应能力已在 UI 侧提供（加好友/群统计），HTTP 侧本轮未逐个补 |
| F26 插件系统 | Rhino JS 插件：filesDir/qqlite_plugins，plugins_enabled 启停，PluginAPI 全套（含 hook()） | 🟡 核心已落地，hook() 不可等效 | **Rhino 引擎（org.mozilla.javascript，633 类）从模块 APK 整包搬入宿主新增 classes10.dex**；PluginCore 实现加载/启停/导入/删除/重载 UI 与 API：log/toast/registerFeature/getSetting/setSetting/onMessage/sendText/sendImage；onMessage 由 Hook.call(1) 分发 | hook(className, methodName, callback) 是 Xposed 运行时定义性能力，smali 改包只能在构建期改方法、无运行时任意 hook 等效——PluginCore 中该 API 保留签名并返回 false+日志，插件调用不崩。受此影响的下游：1.2.4 临时会话插件渲染（见 F21） |
| F29 文本可选 | hook 框架 TextView.setTextIsSelectable/setText，全局长按复制面板+链接识别 | ❌ 无法落地（证据确凿） | 未移植 | 目标类 `android.widget.TextView` 是系统 framework 类，**不在宿主任何 dex 的已定义类中**（40,748 类全量清单零命中属 framework 包），改包只能改 APK 内 dex，改不了 framework；模块靠 Xposed 的框架类 hook 实现。在气泡 TextView 上强行 setTextIsSelectable(true) 会与宿主长按菜单冲突，未采用 |
| 1.2.4 群消息统计 | 聊天左滑面板「消息数据」：按 seq 全量回扫群历史统计发言 | ✅ 本轮落地（入口不同） | GroupStats：IMsgService.getMsgsBySeqAndCount(Contact, seq, 200, true, IMsgOperateCallback) 自最新观测 seq 向后翻页（≤40 页），按 group_stat_days（默认 3，钳制 1–7 同 1.2.4）过滤、按 senderUid 计数并取群名片，group_toast_enabled 控制完成提示；入口在设置页「群消息统计」 | 证据：模块 dex 字符串含 getMsgsBySeqAndCount/getMsgsBySeqRange/getFirstUnreadMsgSeq；宿主 MsgServiceImpl 中同名方法实存（classes7 树 smali 已核）。差异：模块入口在聊天面板且天然有当前 seq，内置版从全局设置页进入，需先在该群收到过消息取得 seq 样本（无样本时明确提示） |
| 1.2.4 分享群聊 | 群设置页入口，复制「群名/群号/加群链接」到剪贴板 | 🟡 本地部分已落地 | 长按成员菜单加「分享群聊」项：复制群名（可取时）+群号到剪贴板并 Toast，同模块文案路径 | 加群链接部分**落在排除线**：1.2.4 的链接由 FeedbackApi.fetchGroupJoinUrl 向作者服务器换取（见 §3），不复刻；模块文案尾巴的官方群广告同样不带 |
| 1.2.4 蓝奏云下载 | 聊天中蓝奏云链接点击→模块内解析直链下载 | ✅ 本轮落地（入口不同） | LanzouDl：解析算法按 1.2.4 util/Lanzou 复刻（分享页 sign/ajaxdata→POST /ajaxm.php action=downprocess→dom+url 拼直链），下载到 download_dir；入口为设置页「蓝奏云下载」（粘贴链接+提取码） | 未复刻聊天内点击拦截：那是框架级点击 hook，宿主聊天链接点击分发没有可直改的单一宿主方法点；解析与下载本体一致 |
| 1.2.4 视频保存目录 | video_save_dir 分流宿主 MediaSave | ✅ 本轮落地 | PicSaver 按媒体类型分流 video_save_dir（见 F20） | 模块是 hook momoi MediaSave.toGallery 做全局重定向，内置版作用于已移植的长按保存路径 |
| 1.2.4 动态黑名单 | qq_dynamic_whitelist 改黑名单语义 | ✅ 随 F24 落地 | QqDynamic 用 qq_dynamic_blacklist 过滤 | — |
| 1.2.4 临时会话重写 | 快照管理+插件渲染 | 🟡 见 F21 | 发送放行已落地，渲染未落地（插件依赖） | 同 F21 证据 |
| RV 布局竞态兜底 | MainHook 全局拦截 RecyclerView IndexOutOfBounds | ❌ 无法落地 | 未移植 | hook 的是 framework RecyclerView 内部，与 F29 同理不在 APK dex 内 |

## 3. 主动排除（既定线，不是对齐遗漏）

- F27 风控绕过、F28 MSF 保活、F30 强制公告、F31 官方群门禁：lan 之前定过的线。
- 1.2.4 的 QqMaxReporter 遥测上报（QQ 号+昵称外发作者服务器）：排除。
- 群精华（设为精华/精华列表）：1.2.4 实现是把消息内容 POST 到作者服务器代操作，排除。
- 内测/反馈/公告页（Beta/Feedback/Notice）：作者分发基建，排除。
- 分享群聊的加群链接：经作者服务器 FeedbackApi 换取，按同一线排除（本地文案部分已落地，见 §2）。

## 4. 优化清单（不改变功能语义）

| 优化 | 改动 | 为什么不改变语义 |
|---|---|---|
| Refl 反射缓存 | findField/call 的类层次查找结果（含 miss）进 ConcurrentHashMap 缓存（miss 用哨兵字段） | 返回的 Field/Method 与逐次查找完全一致，只是免去重复遍历类层次；消息热路径（防撤回/回复系每条消息多次反射）受益最大 |
| TaskScheduler 轮询收敛 | 固定 20s 轮询 → 睡到下一分钟边界 +1.5s（每小时唤醒 ~180→~60 次）；QqDynamic.tick 搭同一循环 | 定时规则按 HH:mm 匹配+按日去重，分钟粒度唤醒不改变触发结果；动态任务的每日/间隔判定也在 tick 内按时间戳判定 |
| 设置入口行重试收敛 | QQMaxSettings.attach 原固定 0/800/2000ms 三次全树遍历 → 首次成功即停，失败才按 800/1600ms 退避重试（≤3 次） | 终点状态一致（一行、tag 去重），只是主线程少走两遍视图树 |
| Cfg 配置缓存 | （原有）按文件 stamp（mtime^length）缓存，本轮 HttpApi/新功能统一经 Cfg 读写，未新增重复 IO | 读写语义不变 |
| BulletinAll | 事件驱动（监听回调+单次 12s 超时兜底），无轮询，本轮未动 | — |

## 5. 设置 UI 对齐

设置主页新增与模块设置页对应的分区入口：QQ动态、QQ邮箱、插件管理、群消息统计、
发送文件（模块的「发送文件」页，含分片开关/下载目录/URL 转语音）、蓝奏云下载、
添加好友、更多设置（HTTP API 开关与端口、系统选择器、临时会话）；基础设置页补
视频保存目录与翻译开关。配置键全部与模块同名同默认（qqlite_settings.json）。
模块设置页的选人/选会话控件走 F17 原生桥接，内置版为直填 uid（见 §2 F17）。

## 6. 验包结果（QQ_Max_xi2.7.1.apk）

- 包名 `com.tencent.qqlite`，**versionName `M2.5-xi2.7.1`，versionCode 2471**（> xi2.7 的 2470，可覆盖装）。
- 大小 50,418,123 字节，MD5 `a51872ff764fcb4e4b15530f8dccb984`。
- 签名：apksigner verify **v1/v2/v3 均为 true**；证书 AOSP testkey（SHA-256 `a40da80a…`），与 xi2.7 一致。
- dex 对比（vs xi2.7）：classes5/classes6 **逐字节相同**；classes/2/3/4/7/8 为本轮补丁版；
  **新增 classes9.dex（JavaMail 375 类）与 classes10.dex（Rhino 633 类）**；包内每个 dex 的 MD5
  与构建产物逐一一致，manifest 与补丁产物一致。
- 重复类检查：classes9、classes10 的已定义类集合与宿主 40,748 类、彼此之间**交集均为 0**
  （parity/c9.txt、c10.txt 与 host-defined.txt 求交），不会触发类重复加载错误。
- classes7：移植类 239 个（xi2.7 为 182），新类 HttpApi/TranslateHook/GrayTip/CellStyle/
  LongPressExtra/MediaPicker/QqDynamic/AddFriend/TempChat/GroupStats/LanzouDl/FakeMedia/
  MailCore/PluginCore/ShareGroup 等齐全；已删三类为 0（见 §1）；invoke 总数 8437
  （dexdump 口径，xi2.7 同口径 6459）；各组装日志 **0 条 Invalid register**（短格式寄存器
  均 ≤v15：灰条 p1/p2、气泡 p1/p2、翻译 p1–p3、onActivityResult p0–p3、菜单 build 经
  move-object/from16 转入 v0–v2、MenuFrame p0/p1、FeedAdapter p0/p2，逐处核对）。
- 新增挂载点在最终包内逐个命中：classes2 的 callGrayHead/callGrayTail、classes3 的
  callCellHead/callCellTail/callTranslate、classes4 的 menuHead/menuTail/actResult、
  classes8 的 menuFrame、classes.dex 的 feedBind（字符串检索计数 ≥1 且与补丁脚本断言一致）。
- 头存尾用单出口核实（外援 Q1）：WatchGrayTipsCell.d、BaseWatchItemCell.i 各只有 1 个
  return-void，LongPressMenu.build 只有 1 个 return-object，尾部补丁必经且取值后立即
  remove()，三方法不递归——无串话残留路径。

## 7. 外援审计（gpt-6.2-sol，apikey.casa）

本轮接口已恢复，一轮审计完成，回答原文完整存 `ext-audit-xi271.txt`（只喂了变更
摘要与三个问题，无任何账号/密钥/CK）。三问结论与采纳：
- Q1 头存尾用竞态：外援指出须核实所有退出路径——已逐个核实为单出口（见 §6），现设计安全，采纳其核实要求、不改栈式。
- Q2 新增 dex：外援提示查重复类/类加载可见性——已做定义类集合求交（交集 0，见 §6），采纳。
- Q3 删除零引用是否足够：外援指出还要查动态引用与宿主资源——已补 grep 全部宿主 smali 树（0 引用），被删功能无 manifest/资源入口，采纳。
本地核实意见与原文分开写在同一文件后半。

## 8. 未真机验证（重要）

以下均未在真机验证，须 lan 实测（本轮无设备）：
1. 覆盖安装 xi2.7 → xi2.7.1；新增 classes9/classes10 在目标手表系统上的冷启动加载。
2. 删群管理后：设置页无「群管理」行；长按菜单只剩禁言/全员禁言/踢人/分享群聊，且单人禁言全链（CK→网页接口）照常。
3. F02/F03：mode2 撤回后灰条是否显示原文；已编辑标记与伪媒体角标显示。
4. F04：长按菜单「编辑」行是否出现、编辑后气泡是否更新（菜单容器定位是启发式：取可点击子项最多的 ViewGroup）。
5. F15：翻译替换是否生效（Translator.translate 的 Function1 回调形状以反射 invoke 为准）。
6. F16：相册格接管与选择器回传发送（MenuFrame 单元格文本定位「相册」+ 延迟重试）。
7. F18/F19：好友申请服务端回执、问答流程（IKernelBuddyService 设置调用的方法名靠形状扫描）。
8. F21：临时会话发送放行（chatType 学习样本来自入站 100 类型记录）。
9. F23：邮箱验证/轮询/SMTP（需真实授权码）；classes9 的 JavaMail 在 ART 上运行。
10. F24：动态捕获与 toggleLike（QZoneAdapterHost 是否实现 IAdapterHost 以宿主为准）、评论构造反射。
11. F25：HTTP API 在 127.0.0.1:8081 的路由可用性（手表上需本机客户端访问）。
12. F26：Rhino 在 ART 上的解释执行、插件 API 调用；classes10 加载。
13. F06–F08：伪媒体发送的 PicElement/PttElement 工厂在当前宿主的可用性、接收端本地路径解析、与模块版互发互认。
14. 群统计：getMsgsBySeqAndCount 的 seq 语义（以最新观测 seq 回扫）在当前内核版本的实际返回。
15. 蓝奏云：解析对当前蓝奏云页面结构的有效性（sign/ajaxdata 变量名以 1.2.4 算法为准）。
16. xi2.7 遗留待验项（多账号全链等）状态不变。
