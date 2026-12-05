# QQMax 增强模块 1.2.5 · chatstyle 轮报告

**新 MD5：b25657ece1b7587bf522e4f2f07406c5**（基线 7a8395d7aecb07f565492f2dd717d641；versionName 仍 1.2.5 / versionCode 仍 13；产物 `~/workspace/qqmax/QQMax_module_1.2.5.apk` 已覆盖，可直接覆盖上一版 1.2.5 安装）

本轮共六件事：①聊天界面 M3 化取证与落地；②按 lan 要求移除改群昵称（自己+别人）；③修群等级时有时无；④按 M2.6 原仓库全链重查公告发布失败；⑤追加：群邀请面板加载超时；⑥追加：输入状态双向不准。四份调研底稿在 `~/workspace/qqmax/chatstyle/research/`（chat-ui-m26.md / level-coverage-gaps.md / bulletin-m26-chain.md / invite-chain.md / input-status-chain.md）。

---

## 一、聊天界面 M3 化：宿主自带大半，只补长按菜单改版

**取证结论（jadx 双版逐类 diff + dexdump 指令对照）**：M2.6 聊天页的 M3 观感**不是 zhx57 新造的，是 momoi 本体层**，且在 lan 的宿主（M2.5 线）里**全部实存、数值逐项相同**——标题栏 `#FF000000 → #00000000` 上下渐变（无毛玻璃，无任何 Blur 证据）、气泡对方 `#FF242424`／己方 `#FF277AF7` 圆角 10dp、引用块、内联输入区、浮动回底气泡、名牌周边偏好，两版 Settings 默认值逐项一致。**这些模块一律不动**：宿主已在 cell bind 高频路径上做气泡改制，模块再 hook 只会叠加每-cell 重绘。

M2.6 增量层在聊天页只有 4 项，模块处置如下：

| 项 | 状态 |
|---|---|
| 表情回应 chips（底 #434343、圆角 8dp、计数 11sp） | 模块已 1:1 移植（上一轮），不动 |
| 输入状态进标题栏 | 模块已移植（本轮另有修复，见第六节），不动 |
| **长按菜单改版** | **本轮落地（新类 ChatMenuSkin）** |
| 撤回灰条链接化（「撤回」二字变蓝可点） | 不做：要在灰条 cell bind 高频路径挂 span，误挂/重复挂风险中，纯视觉收益小；宿主防撤回链与模块不是同一条，边界在此 |

**ChatMenuSkin 落地方式**：after-hook 宿主实存的 `momoi.mod.qqpro.hook.style.LongPressMenu.build(...)`，对返回的菜单 View 树做**一次性改制**（菜单打开级频率，不碰任何渲染热路径），数值照 M2.6 改版：容器换 `GradientDrawable(#242424, 圆角 22dp)` + 1dp `#404040` 描边 + clipToOutline；菜单 ScrollView 关纵向滚动条；行改扁平——清掉行自己的卡片底与 margin、换 M3 ripple + 0.96 按压反馈、padding 18/12dp、图标 22dp、图标与文字间距 16dp、文字 **15sp 粗体**，普通项 `#F2F2F2`、原本就是红色的破坏项改 M3 error `#F12522`。回退齐全：基础设置「QQMax 增强」节新增开关「聊天长按菜单改版」（key `chat_menu_skin`，默认开），且改制连续失败 3 次自动停用本进程。模块自家的 StyledMenu（管理员菜单等）同步对齐：行文字改 15sp 粗体、加同款 ripple + 0.96 按压。

**边界逐项说明**：聊天页整体纯色底色——M2.6 未改（只有用户自选图片背景 + 0.35 压暗层），模块不擅自给消息列表刷黑；输入框本体底色/圆角——momoi 未改（宿主原生），不动；消息分隔线、滚动条样式——两版均无此改造。**一句话：lan 在 M2.6 里看到的聊天界面，宿主本来就在渲染，本轮补的是唯一缺的长
...[truncated 12549 chars]