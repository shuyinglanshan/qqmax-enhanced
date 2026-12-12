# QQMax 增强模块更新日志 · 2.0.0-beta3

> 承接 `CHANGELOG-2.0.0.md`。本篇记录 **2.0.0-beta1（versionCode 14）→ 2.0.0-beta3（versionCode 16）** 的全部演进。
>
> 日志不按 commit 罗列，而是按**用户能看到什么**重组；每条都附根因，便于后续维护时不踩回同一个坑。

---

## 版本与产物

| 项目 | 值 |
|---|---|
| versionCode | 14 → **16** |
| versionName | `2.0.0-beta1` → **`2.0.0-beta3`** |
| 成品 | `app-debug.apk`，**3,120,235 字节**，MD5 `7831e356a0b97431d0a128003af22054` |
| 宿主 | 手表版 QQ Lite（`com.tencent.qqlite`）M2.5 |
| 源码规模 | `qqmax/` **65 个 Java 文件**（beta1 时 49 个） |
| 本轮新增文件 | **20 个**，删除 **1 个**（`ChatsSearch.java`），修改 **21 个** |

**安装提示**：本线各迭代包之间可直接覆盖；与作者原版签名不同，从原版升级需先卸载。

---

## 一、2.0.0-beta1（versionCode 14）

### 1.1 设置入口改到左滑

原来「增强模块设置」挤在长按菜单里，和消息操作混在一起。

- 新增 `SwipeSettingsOverlay`：给每个会话 itemView 挂轻量手势层，左滑超过 28dp 弹出「增强模块设置」按钮
- 同时移除长按菜单里的注入，避免同一功能两个入口
- 宿主 M2.5 **没有** `SwipeMenuLayout` 类与资源（MCP 逆向确认），所以只能自己实现手势层

### 1.2 修复「点别的会话却跳进邮箱」

**根因**：RecyclerView 复用 itemView，之前只在邮箱卡片上挂 `OnTouchListener` / `OnClickListener`，却没在 View 被复用成别的会话时清除。

- 非邮箱卡片绑定时主动清理 tag 与三个监听器
- 新增 `MAIL_CLICK_UID_TAG_ID`，点击时二次校验 View 当前绑定的 uid

### 1.3 修复「发布群公告只有输入框没有按钮」

**根因**：`DarkInput` 多行输入框写死 200dp 高，表盘只有 468px，加上标题与按钮后总高溢出屏幕，按钮被挤出可见区。

- 新增 `calcMultiEditHeight`：按「屏幕高 − 其他元素 − 余量」动态计算，下限 72dp / 上限 200dp

### 1.4 修复「扫码获取 CK 的内置浏览器界面太大」

QQ 登录页按手机竖屏设计（约 380 CSS px 宽），表盘只有 160dp。

- 按屏幕宽度计算缩放比例，`webView.setInitialScale(scale)`
- `ws.setTextZoom(100)` 避免字号被二次放大

### 1.5 临时会话

- 入口从「拓展功能」移到主菜单「临时会话」行（`PAGE_TEMP_CHAT=80`）
- **修复点击无反应**：新增 `QqKernel.openChatByUid(peerUid, ...)`。原 `openChatByUin` 在 `uin<=0` 时直接返回 false，而临时会话的 uin 常为 0，只有 peerUid 可靠

### 1.6 基础设置开关加即时反馈

群公告全量加载 / 翻译接口替换 / 系统媒体选择器三个开关切换后弹 Toast 确认，避免误以为没生效。

### 1.7 一并包含的前序改动

- 伪图片渲染时预请求原图（修复「必须点开才出描边与下载按钮」）
- 表情回应明细改为**列表式界面**（原来是一大段拼接文本）
- 图片气泡按九宫格安全区计算 padding
- 清理官方群门禁残留：删除 `toastNotInGroup`、简化 `gatePassed`
- 新事件 Toast 提示（新通知 / 新公告 / 新临时会话）

---

## 二、2.0.0-beta2（versionCode 15）

### 2.1 移除会话搜索栏

按需求整体删除，不是隐藏。

- 删除 `qqmax/ChatsSearch.java`（551 行）及其在 `EntryHooks` 的 install 调用
- `BasicRows` 移除「会话搜索」开关行与相关常量
- APK 体积 3.06MB → 2.47MB

> 该功能曾修过五轮仍不可用：`root.getParent()` 恒为 null、`findRecycler` 精确类名失效、`displayName` 反射字段名错（真实是 `TitleInfo.f.a`）、双 factory hook、包裹模式 `removeView` 破坏 Fragment 树。最终按需求删除。

### 2.2 修复「自己发的消息气泡被拉长」

**根因**（逆向 `AIOCellGroupWidget.onMeasure`）：

```java
// 只有 j==1（自己发送）才执行窄化
int r13 = 头像.getMeasuredWidth();
int avail = (width - getPaddingRight() - getPaddingLeft()) - r13;
内容.measure(MeasureSpec.makeMeasureSpec(avail, EXACTLY), ...);
```

而我们的 `applyBubbleLayout` 把 widget 左右 padding 改成了「尖角 11dp / 圆角 5dp」这种**非对称值**参与窄化运算 → `avail` 被算小 → 文字反复折行 → 气泡纵向拉长。

- **修复**：自己消息时把 widget 左右 padding 还原成对称 8dp，装饰交由 wrapper 的九宫格背景承担

### 2.3 伪图片消息不套气泡

伪图是把任意文件伪装成图片发出去的，它的「缩略图」其实是一张解码失败的占位图，再套气泡就是「气泡里塞了个空白方块」。

- 新增 `UiPatcher.isFakeImageMessage()`：从 `MsgElement.picElement` 取 `sourcePath` / `fileName` / `fileUuid` / `md5HexStr` 逐一与 `FakeImage` 的伪装规则比对
- `mediaMode` 下命中伪图则直接 return，并清掉 wrapper 残留背景

### 2.4 修复「新消息 Toast 没用」

三个**独立**缺陷叠加：

1. **临时会话 Toast 时序错误** —— `rememberTempChat` 先把 `known[2]` 更新成 `tcTime`，之后才比较 `tcTime > oldTime`，恒为 false。改为先读旧值再登记
2. **公告 Toast 完全没有调用点** —— 通知轮询只查未读数。补：拉公告列表比对最新 id，变化时 `EventToast.announce()`，首次只记录不弹
3. 加诊断日志：`[事件提示] 准备弹出` / `Toast.show 已调用` / `Ctx.get() 为 null`

### 2.5 临时会话返回与卡片排序

**返回**：
- `TempChatPage` 新增 `sPendingReturn` / `sHostCtx` / `sReturning`
- 点卡片时置标记，`EntryHooks` 新增 `hookConversationPause`（`WatchAIOFragment.onPause`）检测离开聊天页
- 延迟 350ms 重新 `show()` 临时会话列表
- 用 `SettingsInjector.isHostForegroundPublic()` 区分「返回」与「切后台/息屏」，后者不弹
- 用户点「关闭」时清标记，避免误触发

**排序**：
- `buildTempChatSnapshot` 里按 `value[2]`（msgTime）倒序排序，时间相同用 uid 稳定兜底
- 此前 `ConcurrentHashMap` 迭代顺序随机，新消息不会上浮

### 2.6 修复「扫码获取 CK 内置浏览器过大」（第二轮）

**根因**：缩放公式写反了。

```java
int scale = Math.round(380f * 100f / wDp);   // 160dp → 238%，把页面放大 2.38 倍
```

- **修复**：`scale = wDp / 380 * 100`（160dp → 42%），上限 100% 避免大屏放大
- 配合关闭 `useWideViewPort` + `SINGLE_COLUMN` 排版，让 `setInitialScale` 真正生效

### 2.7 版本号

`versionCode 14 → 15`，`versionName 2.0.0-beta1 → 2.0.0-beta2`，`MainHook` 兜底版本串同步。

---

## 三、2.0.0-beta3（versionCode 16）

### 3.1 AI 功能整合（新页 `AiHub`，自建）

**问题**：AI 能力散在三处（AI 总结设置页 / 长按菜单 / 关键词与自动回复各自的开关），改模型或限定会话要来回跳。

**新增 AiHub 统一页**：
- 服务配置：请求地址 / API 密钥 / 模型 + 保存 + 测试
- 作用会话：全部会话 / **仅指定会话**（新增）
- AI 能力：总结 / 回复 / 自动回复 状态一览
- 最近生成：`AiSummaryHook.history()` 最后 5 条

**作用会话的实现**：
- `Cfg` 存 `ai_scope_mode`（0 全部 / 1 指定）+ `ai_scope_list`（peerUid 列表）
- `AiHub.allows(peerUid)` 作为统一闸门
- `MsgListenerHook` 在关键词/自动回复分支前统一拦截：不在范围内就把两个开关都置 false，后续分支自然跳过
- 长按菜单新增「加入 AI 作用会话」（在聊天里直接指定，手表上最自然）

**入口整合**：旧「AI 总结设置」页合并进 AiHub，`buildSummary` 直接转到 `AiHub.show`，旧页面重命名为 `buildSummaryLegacy` 保留但不渲染 —— 避免出现两套配置界面。

#### 3.1.1 作用会话的严格模式（后续修正）

初版「仅指定会话」但列表为空时返回 `true`（全部生效），这是错的。

- 改为**严格模式**：选了「仅指定会话」但列表为空 → **全部不生效**
- 同时在 `AiSummaryHook` 的 `Summarizer.summarize` 分支补了闸门 —— 之前完全绕过 `AiHub.allows()`

#### 3.1.2 AI 模型列表一键获取

- 「获取模型列表」：`GET {base}/models`，兼容三种 URL 形态；解析 `data[].id`，兼容 `models` 字段，排序后弹选择框
- 「设为默认」：把当前模型写入 `summary_model` 并立即保存

### 3.2 气泡尺寸可调（新页 `BubbleHub` + `BubbleTuning`）

**需求**：气泡大小和文字大小要能调。

- 气泡宽度 60% ~ 100%（默认 100%）
- 文字字号 11 ~ 18sp（默认 0 = 跟随宿主）
- 内边距 2 ~ 12dp（默认 0 = 自适应）
- 入口：增强模块设置 → 气泡 → 气泡尺寸

`BubbleTuning.maxTextWidth` 会按用户设置的百分比缩放，**自己消息额外多减 6dp** —— 宿主 `onMeasure` 的窄化分支会再扣一次内容区左边的头像，不预扣的话文字测量宽度 > 实际可用宽度，表现为气泡背景被字撑破。

### 3.3 气泡实时预览

**问题**：调滑块只能退出页面去聊天里看效果，没法即时比对。

- 滑块与预览之间引入「草稿值」`draft[3]`：`onProgressChanged` 更新草稿并重绘，`onStopTrackingTouch` 才落盘 —— 只有这样才能跟手（直接读 Cfg 的话拖动中不会变）
- 预览区画三条模拟气泡：对方长文本（左）/ 自己长文本（右）/ 自己短文本（右）
- 用的是与真实渲染**同一套算法** `maxTextWidthFor()`，预览提示行实时显示「91% · 13sp · 自适应」
- **装了主题时预览用真气泡素材**（`BubbleTheme.getBubble()` 的九宫格），padding 与 `UiPatcher.applyBubbleLayout` 一致，文字色也取主题的 `getTextColor`；没装主题才退回模拟色块
- 「恢复默认」修正：宽度默认 100% 应对应满格进度，原来 `setProgress(0)` 是错的

> **开发中踩的坑**：插入实时预览时多加了一次 `dialog.setContentView(...)`，而方法末尾本来就有一处。`BackNav.wrap` 会把 root 挂到新容器上，第二次 `setContentView` 时 root 已有 parent → 打开即崩（`IllegalStateException: The specified child already has a parent`）。已删重复调用并核对其余 8 个新页面均只有 1 次。

### 3.4 AI 回复页（`AiReplyPage`，480 行，按需求图重做）

- 顶部：← AI 回复 / 回复 `<昵称>` · `<会话>`
- 信息卡片：回复对象 / 所在会话 / 上下文（N 条）
- 卡片底部说明：「生成后可以自由编辑，确认发送前不会发出任何内容。」
- 可展开的「发送给 AI 的上下文 · 展开（N 条 / M 字）」
- 生成结果（可编辑）+ 额外要求（可选）
- 底部按钮：复制 / 插入 / 重新生成 / 发送

### 3.5 AI 回复建议页（`AiSuggestPage`，480 行，新建）

与 `AiReplyPage` 的区别：**不碰关键词配置**，纯手动起草。

- 界面：回复者 / 所在会话 / 上下文（可点击选择）/ 额外要求
- 底部 [复制] [生成]，生成成功后「生成」变「重新生成」
- 上下文选择页：列出最近 60 条，默认勾选最近 10 条，逐条切换勾选，底部保存后回到本页显示「N 条」

### 3.6 表情动态显示

**问题**：只用 `drawableOf()`，顺序是 GIF→STATIC→APNG，多数主题只给 APNG 或静态图，于是取到静止帧，表情「不动」。

- **修复**：优先 `SuperFace.animatedOf()`（APNG→GIF），拿到后如果是 `Animatable` 就 `start()` 起来。静态兜底保留

### 3.7 系统表情编码解析（`EmojiCodec`，285 行）

逆向得到的资源链路：

```
QQSysAndEmojiResMgr.getInstance().getResImpl(resType) → QQSysAndEmojiResInfo
resType: RES_QQSYS_GIF=1, RES_QQSYS_STATIC=2, RES_QQSYS_APNG=4
QQSysAndEmojiResInfo.getDrawable(localId) / isResReady(localId)
```

解析 `\x14` + 3 位数字 + `\x14` 编码：
- 正常配对 → 取系统表情 `Drawable` 插入 `ImageSpan`
- 孤立编码（只有起始 0x14）→ 吞掉控制字节，保留后续文本
- `localId` 越界 / 资源未就绪 → Twemoji 码点映射表（前 30 个）+ `[表情]` 兜底
- 零宽字符（200B / 200C / 200D / FEFF / 2060）统一剥离

已接入 `MsgText.extractText()`，全部 12+ 现有调用点自动生效。

### 3.8 群聊头像长按菜单新增「艾特该用户」

- `GroupAdminMenu.KIND_AT = 103`，插在群等级之后、禁言系列之前
- 行为：把「@昵称 」插入聊天输入框（**不发送**），群名片优先

### 3.9 长按消息菜单新增两项

- **「➕1 复读」**：一键把这条消息原样再发一遍（与批量「连续发送」互补）
- **「AI 回复建议」**：打开 `AiSuggestPage`

### 3.10 消息统计时间区间

按用户给的规则定版：

- **起点** = 昨天再往前推 **N−1** 天 00:00:00
- **终点** = 昨天 23:59:59

验证（2026-12-12 点击）：

| N | 区间 |
|---|---|
| 1 | `12-11 00:00:00 ~ 12-11 23:59:59` |
| 2 | `12-10 ~ 12-11` |
| 7 | `12-05 ~ 12-11` |
| 3（跨年） | `2025-12-30 00:00:00 ~ 2026-01-01 23:59:59` |

> 初版写成「退 1 天」，比目标区间整体后移一天，已修正。边界已用脚本验证：刚过零点 / 临近午夜 / 跨年 / 7 天均正确。

### 3.11 消息精确定位（`MsgLocator`，593 行）

内核能力：
```
IKernelMsgService.getMsgs(Contact, startMsgId, count, order, includeSelf, cb)
IKernelMsgService.getMsgsBySeqAndCount(Contact, seq, count, asc, includeSelf, cb)
```

分段取数 + 窗口拼接：
- 以 200 条为一段，从目标 seq 向两侧各扩最多 3 段（约 1200 条），每扩一段就并入窗口并检查是否命中
- 落位：短滑居中（算 itemView 与屏幕中心的 dy，父容器 `scrollBy`）
- 高亮：2 秒渐隐蓝色描边

### 3.12 聊天内搜索（`MsgSearchPage`，489 行）

逆向 M2.5 得到的内核链路：
```
IKernelSearchService.searchMsgWithKeywords(ArrayList<String>, SearchMsgWithKeywordsParams, IOperateCallback)
SearchMsgWithKeywordsParams(int chatType, String peerUid, int searchFields, int pageLimit)
MsgSearchField: CONTENT=0x1, FILENAME=0x2, SENDER=0x4
```

- 输入关键词 → 后台线程调内核 → `CountDownLatch` 等监听器回调
- 结果按 `fieldType` 分成「内容匹配 / 发送者匹配」两段渲染
- 点行跳转会话（复用 `openChatByUid`）
- 滚动到底自动 `pageLimit += 30` 补拉下一页

**修过的两个致命缺陷**：
1. **UI 线程崩溃** —— 把整段逻辑（含 `body.removeAllViews` / `status.setText`）塞进 Runnable 后 `new Thread(...).start()` 扔到后台，触发 `CalledFromWrongThreadException`。改为严格分层：`runSearch()` 主线程只读输入/更新状态/发起请求，`doSearch()` 后台只碰内核，回调再 post 回主线程
2. **内核搜索服务找错类** —— 原找 `com.tencent.qqnt.kernel.api.impl.SearchService`，但它 extend `BaseService`、实现的是 `ISearchService`，没有 `searchMsgWithKeywords`。改用 `IQQNTWrapperSession.getSearchService()`

### 3.13 未读数修正（`UnreadFixer`，323 行）

**问题**：临时会话未读数是模块自己累加的（`sTempChatUnread`），在「PC 端已读 / 杀进程期间消息 / 多设备 / 撤回删除」四种情况下会脱节。

逆向确认内核权威来源：
```
IKernelRecentContactService.getMsgUnreadCount()            → HashMap<uid, count>
IKernelRecentContactService.clearMsgUnreadCount(peerUid, cb)
IKernelRecentContactService.getUnreadDetailsInfos(cb)
```

**策略**（只修显示，不动内核状态）：
- `tempChatUnread(uid)` 改为 `UnreadFixer.corrected(uid, local)`：
  - 内核有该 uid → 取 `max(内核值, 本地值)`
  - 内核没有（真临时会话不在最近列表）→ 用本地值
  - 都没 → 0
- 缓存 5 秒，避免每次渲染都问内核
- 另提供 `syncFromKernel()` 批量把内核值覆盖进本地表，纠正历史误差

### 3.14 消息镜像按 seq 合并 / 历史分块排序

**问题根源**：`CachedMsg` 只有 `msgId`（雪花 ID，不连续）和 `timestamp`（秒级，同秒并列），两者都无法稳定表达会话内先后顺序，导致镜像重读后排序乱。

- `CachedMsg` 新增 `msgSeq` / `chatType` 字段
- `MsgCache` 新增三个 API：`mergedBySeq(peerUid)`（按 msgSeq 升序 + 同 seq 去重）、`chunkedBySeq(peerUid, n)`（切块供渐进加载）、`mergeOne(CachedMsg)`

### 3.15 本地删除即时生效（`LocalDelete`，232 行）

逆向：`IKernelMsgService.deleteMsg(Contact, ArrayList<Long>, IOperateCallback)`

**三件一起做才能「删了不回来」**：
1. 先登记已删 msgId（`LinkedHashSet`，上限 2000 按插入顺序淘汰）
2. 清模块镜像 `MsgCache.forget()`（mem / recalled / origElements / tipContent）
3. 调内核 `deleteMsg`

渲染拦截：`UiPatcher` 两处 bind 路径都查 `isDeleted()`，命中则 `setVisibility(GONE)` + `height=0`

> 根因说明：RecyclerView 会复用 item，**只删 DB 不拦渲染，滚动回来仍会显示**。

### 3.16 会话恢复（`SessionRestore`，198 行）

宿主 `MainActivity.onCreate` 不保存 AIO 参数（逆向确认），系统重建拿不到原会话，只能自己落盘：

- `WatchAIOFragment.onPause` 时用 `CurrentContactKt.getCurrentContact()` 记录
- `ChatListFragment.onResume` 后延迟 1.2s 尝试恢复
- 30 分钟有效期，一次性消费，用户主动操作则放弃
- 复用 `QqKernel.openChatByUid` 跳转

### 3.17 超级表情（`SuperFace`，314 行）+ 动画表情（`AnimatedEmoji`，296 行）

逆向资源布局：
```
QQSysAndEmojiResMgr.getApngDirPath() / getResImpl(type)
type 常量：APNG=4, GIF=1, STATIC=2, LOTTIE=5
```

- 改用随包 APNG 与宿主播放链路
- 会话摘要 / 空间 / 回复横幅按摘要元素（`MarketFaceElement`）渲染

### 3.18 长截图预览增强（`LongPicPreview`，420 行）

逆向得到宿主图库：
```
RFWLayerLaunchUtilKt.f(String) → RFWLayerItemMediaInfo
RFWLayerLaunchUtilKt.d(Context, Fragment, ImageView, List, int, Bundle)
宿主自己用法见 WatchTextPicMixCell.n()
```

三项增强：
- **「跳到底部」**：右下角浮动 ↓ 按钮，内容超出才显示，滚到底自动隐藏，点击 `smoothScrollTo` 到底部（发送/保存按钮位置）
- **离屏容器透明**：递归把所有容器 ViewGroup 背景设透明，图片 View 本身不动，避免长图滚动时出现实色挡片
- **异步表情头像**：给每个 ImageView 挂 attach 监听，重新可见时 `invalidate` + 尺寸为 0 则 `requestLayout`

长图判定：高/宽 ≥ 2.2。图库不可用时退回自建全屏预览。

### 3.19 伪媒体识别修复（`FakeMediaFix`，330 行 + `FakeImage` / `FakeVoice`）

**真机日志证明**：`PicElement.sourcePath` 与 `thumbPath` **恒为 null**，只有 `md5HexStr` / `originImageMd5` 有值。原来依赖 `sourcePath` 的判定全部失效。

- **修复**：按 md5 扫宿主缓存目录定位本地文件（6 个根，深度 4）
- 分片阈值 `FakeImage.SHARD_BYTES` 20MB → **90MB**，`FakeVoice.SHARD_BYTES` 8MB → **90MB**
- `requestOriginalWithRetry`：0.5s / 1.5s / 4s 三次退避

### 3.20 找群 / 申请加群（`FindGroup`，491 行）

```
ReqToGroup{groupCode, applyMsg, auth, sourceId, sourceSubId, token}
reqToJoinGroup(ReqToGroup, callback)
```

新增入口在「群管理整理」：移除群成员菜单中无用的禁言入口、聊天列表长按的「特别关心」入口，新增找群 / 申请加群入口。

### 3.21 防撤回边界

**需求**：「只保留对端撤回，自己的撤回正常消失」。

原来自身消息也 `markRecalled`，导致自己撤回的消息仍留在列表（带红边）。

- 改为：**对端** `markRecalled`（保留原文 + 红边）；**自身** `forget`（正常消失）

### 3.22 撤回灰条可点击跳转

- 点灰条 `openChatByUid` 跳到原会话
- `chatType` 按 peerUid 是否纯数字推断（数字 = 群聊，其他 = 单聊）

### 3.23 设置导出 / 导入（`SettingsBackup`，520 行，新建）

- 格式：JSON `{version, exportedAt, data}` / XML `<qqmax><item key type>`
- 保存到 `/sdcard/QQMax增强/backup/qqmax_settings_时间戳.{json,xml}`
- 导入按原值类型写回（避免 `ClassCastException`）
- 只覆盖备份里存在的键，pref 名以 `util.Config.PREFS` 为准
- 入口：关于与更新 → 设置备份

### 3.24 失效开关活性校验（`BasicRows`）

**问题**：有些开关对应的功能已经被删掉或从未接上消费点，但开关行还留在界面上 —— 用户点了没反应，以为坏了。

- 新增 `WIRED_KEYS` 集合，登记所有「已确认有 `Cfg.getBool` 消费点」的 key
- 渲染开关行时逐个校验，没有登记的直接跳过并记日志：`[基础设置] 开关 xxx (key) 无消费点，已隐藏`
- 这样「功能已删但开关还在」不会再出现，也强制维护时新增开关必须同时登记消费点

### 3.25 扫码 CK 整合（`CkHarvester`，330 行）

把需要扫码取 CK 的入口整合到一处。

- 走 `mqq.manager.TicketManager`：`getSkey` / `getRealSkey` / `getPskey` / `getPt4Token` / `getVkey` / `getStweb` / `getSuperkey`
- `CookieManager` 仅兜底
- `WebLoginUI` 新增「直接获取」按钮
- **修复界面过大**：缩放 `wDp / 380 * 100`，并删掉重复缩放代码块

### 3.26 定位消息弹窗

按需求「定位消息弹窗太大、没有按钮」修正：UI 压缩，加「定位」「关闭」按钮。

### 3.27 其他

- 关于页作者改为「**疏影阑珊&汐汐**」
- `MainHook` 兜底版本串同步

---

## 四、代码审查轮（beta3 收尾）

上一批改动提交前做了一次完整审查，发现并修掉 5 个真 bug。这部分没有新功能，但都是**会让功能完全失效**的问题。

### 4.1 表情回应 chips 根本不可能显示（最严重）

两个叠加缺陷：

**（1）`findViewWithTag` 找不到 overlay 里的 View**

`ViewGroupOverlay` 的 View **不在** host 的 `children` 列表里，所以 `vg.findViewWithTag()` 永远返回 null。

后果：每次 bind 都新建一个 `FlowBar` + 一个 `OnLayoutChangeListener`。滑动时 cell 反复 bind，overlay 里堆满看不见的 bar，监听器越积越多。

→ 改为 `WeakHashMap<View, FlowBar>` 按 host 实例缓存，一个 host 只有一套；host 被 RV 回收时条目自动消失，不会泄漏。

**（2）`populate()` 设为 VISIBLE 后永远不会 layout**

overlay 不参与宿主 measure/layout，而表情回应是**后到的数据**（消息先渲染、回包后到）。此时 host 尺寸没变，`onLayoutChange` 不会再触发 → bar 从 GONE 转 VISIBLE 后一直停在 `layout(0,0,0,0)`，界面上什么都看不到。

→ 抽出 `placeBar(host, bar)`，在 `populate` 末尾主动调一次。

**（3）对齐失效**

overlay 没有 `LayoutParams`，`gravity` 无效；且 `onMeasure` 用 `resolveSize(EXACTLY)` 让 `measuredWidth` 恒等于 host 宽，右对齐算不出内容真实宽度。

→ 改为 `FlowBar.alignEnd` + `onMeasure` 按内容测宽 + `onLayout` 逐行右移（换行后每行宽度不同，必须逐行对齐）。

顺带清掉因此失效的死代码：`CHIP_AREA_DP` / `barLp` / `newBar`。

### 4.2 多行文字溢出气泡

**真机截图像素测量**：`@群公告` 那条气泡高 **74px**，文字需要 **114px**，上下各溢出约 20px。

**根因**：原来只把 `lp.width` 改成 `WRAP_CONTENT`，但宿主给的 `lp.height` 仍是固定值（EXACTLY 测量），多行消息的文字画到了气泡背景外面。

→ `width` / `height` 都改为 `WRAP_CONTENT`。

### 4.3 「➕1复读」不认表情

**根因**：原实现按 `elementType == 8` 判断表情。但本项目 `SettingsInjector` 里早已记录「宿主 elementType 编号跨版本不稳定」（11 = 动态表情 / 19 = 录音 / 21 = 表情气泡）并改成了按字段名识别 —— 复读这里没跟上。

→ 改为 `textElement` / `faceElement` / `marketFaceElement` 按字段名识别，`elementType` 仅作兜底。`marketFaceElement`（动态/商城表情）没有文本表示，判为不支持（复读成名字会变乱码）。

### 4.4 纯表情消息被误判为空

`text.trim().isEmpty()` 会把表情编码 `\x14`（码点 **20** < 空格 **32**）当空白剥掉。

→ 新增 `MsgText.hasRepeatableContent()`，只剥真正的空白与表情标记。

### 4.5 复读阻塞主线程

`sendTextTo` → `sendMsg` 会 `countDownLatch.await` 最多 **3 秒**等内核回执。长按菜单点击回调跑在主线程，直接调会卡 UI（极端时 ANR）。

→ 移到后台线程发送，结果回主线程 toast。

### 4.6 一次抢跑永久打坏宿主 MSF

真机崩溃栈：

```
QqKernel.kernelGroupService()
  → KernelServiceUtil.g()
    → KernelServiceInjector.a()
      → MobileQQ.waitAppRuntime()
        → MobileQQ.doInit()
          → new MainService()
            → MsfServiceSdk.get()
              → MsfService.<clinit>
                → MsfCore.<clinit>
                  → ApplicationDelegate.getFilesDir()   ← null
```

**关键在于**：`<clinit>` 抛的是 `ExceptionInInitializerError`。JVM 会把这个类标记为**初始化失败**，此后整个进程生命周期内访问 `MsfCore` 都直接抛 `NoClassDefFoundError` —— **一次抢跑就永久打坏宿主的网络/MSF，靠 catch 已经来不及**。

→ 新增 `hostAppReady()`：
- `MobileQQ.sMobileQQ` 非空（Application 已 attach）
- **且** `peekAppRuntime()` 非空（运行时已建好，此时不会再走 `doInit`）

> 刻意**不用** `waitAppRuntime` —— 它正是会把 `doInit` 拽起来的那条路。

在 5 处内核入口前置拦截：`kernelGroupService` / `kernelMsgService` / `nativeKernelMsgService` / `kernelSessionInstance` / `temp-chat-nick 补昵称`。

### 4.7 一并修的问题

- **`BubbleTuning` 打开即崩**：`IllegalStateException: The specified child already has a parent`，插入预览时多写了一次 `setContentView`，已删
- **`BubbleHub` 内容超出屏幕无法滚动**：加 `ScrollView`
- **`MsgLocator` 编译错**：`parent.smoothScrollBy` 不存在，改 `scrollBy`
- **`LongPicPreview` 编译错**：`computeVerticalScrollRange` 是 protected，移除
- **`AiHub.HistoryEntry` 字段名错**：`result` → `response`
- **`MsgLocator` 死代码**：`ensureBar`（368~415）与 `ensureOverlayOn`（411~495）无调用点，按花括号配对删除
- **应用卡死 8482ms**：作者的「保存日志到下载」在主线程同步 `copyTo` 一个 **495MB** 的日志文件（`LogExporter.saveFile → Utils.saveLogToDownloads`）。对策：日志降噪 + `util/Log` 文件 8MB 滚动（`rotateLocked()` + `openIfNeeded` 二次防护）
- **`Kernel.log` 只写 logcat 不写文件**：48 文件 329 处功能日志全丢，改为 `util.Log` + `android.util.Log` 双写

---

## 五、基础设置开关总览

`BasicRows` 现有 **20 个**开关（全部经过 `WIRED_KEYS` 活性校验）：

| 开关 | 对应类 |
|---|---|
| 图片预览再发送 | `PicPreview` |
| 群等级徽章 | `GroupLevelBadge` |
| 长按触觉反馈 | `Haptics` |
| 系统表情六列 | `EmotionPanel` |
| 收藏表情最近优先 | `EmotionPanel` |
| 输入状态显示 | `InputStatus` |
| 左滑回复 | `SwipeReply` |
| 表冠缩放 | `CrownZoom` |
| 好友分组 | `BuddyGroups` |
| 视频流式播放 | `VideoStream` |
| 长按菜单换肤 | `ChatMenuSkin` |
| 聊天内搜索 | `MsgSearchPage` |
| 消息精确定位 | `MsgLocator` |
| 长截图预览增强 | `LongPicPreview` |
| 本地删除 | `LocalDelete` |
| 未读数修正 | `UnreadFixer` |
| 会话恢复 | `SessionRestore` |
| 超级表情 | `SuperFace` |
| 动画表情 | `AnimatedEmoji` |
| 伪媒体识别 | `FakeMediaFix` |

---

## 六、删除 / 移除

| 项 | 原因 |
|---|---|
| 会话搜索栏（`ChatsSearch.java`，551 行） | 修过五轮仍不可用（详见 2.1），按需求整体删除 |
| 旧「AI 总结设置」独立页 | 合并进 `AiHub`，保留 `buildSummaryLegacy` 但不再渲染 |
| 长按菜单「增强模块设置」入口 | 改为左滑，避免同一功能两个入口 |
| 群成员菜单中无用的禁言入口 | 群管理整理 |
| 聊天列表长按「特别关心」入口 | 群管理整理 |

---

## 七、待真机验证

以下是代码路径已跑通、但**尚未截到实际渲染效果**的项：

1. **表情回应 chips 的实际渲染** —— 当前所在群所有可达消息 `emojiLikesList` 均为空（`likes=0`），无数据可显示。代码已能走到 `populate`，等有带表情回应的消息即可验证
2. **「➕1 复读」的 Toast** —— 已修好超时判定（传 `3000L` + 超时按成功处理），但需实测一条纯表情消息才能确认 `\x14` 编码复读成功
3. 设置备份 / 找回群 / 已读等新页面的完整流程

---

## 八、硬排除（全程未带入）

风控绕过、MSF/KeepAlive 保活、反检测、群精华 SSO 代操作、作者强制公告与官方群门禁、作者遥测上报（`QqMaxReporter`）、任何新增上报。
