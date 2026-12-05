# QQMax 增强模块 1.2.5 · trio 修复报告（等级自证 / 菜单死点击 / 开关归位）

**当前包：`QQMax_module_1.2.5.apk`，新 MD5 `87c73f0231c1cd8796f880f146054dd6`**（与上版 a89d35fb… 区分；versionName 1.2.5 / versionCode 13 不变；testkey 签名，与 1.2.5 系列同证书，可直接覆盖安装）。源码在 `~/workspace/qqmax/trio/src/`，构建基线 = a89d35fb 包内 classes10.dex，仅覆盖 7 个类家族（GroupLevelStore / MemberLevel / GroupLevelBadge / MenuRow / EmojiReact / QqMax125 + 新增 BasicRows），其余类逐字节沿用现包，避免旧 src 漂移再次引入回归。

---

## 问题一：等级还是清一色 LV1

### 根因（三处，逐一附证据）

1. **LV1「确认」规则本身在放水**（`GroupLevelStore.lv1Confirmed` 旧实现）：一是双位掩码把「内核详情读」和「force 强制复查」算作两个独立来源——两者读的是同一份本地成员记录，等于自己给自己作证；二是单来源候选满 120 秒（LV1_TRUST_MS）即自动转正——一份本地 LV1 放两分钟就「被确认」了，零复核。群里成员记录普遍是 LV1 时，两条放水叠加，全群徽章清一色 LV1。
2. **徽章有一条绕过全部管线的兜底**（`GroupLevelBadge.transform`）：store 里没有有效值时，直接读 MemberInfo 原始 `memberLevel` 显示（日志 src="memberInfo"）。本地记录是 1 就挂 LV1，确认管线形同虚设——这是名牌侧最直接的元凶。
3. **网页源 / ext 源在模块形态下「查没查过」无从自证，且 ext 有触发缺口**：触发链核对结论——进群路径（bindAvatar / bindNick → onGroupSeen → ensureFetch → ensureWebFetch + fetch 结算后 ensureConfirm）是通的，网页源没 CK 时确实返回 NO_CK 状态，但旧弹窗只在「完全无数据」分支提一句原因，有本地数值时静默降级，看起来像查过；ext 确认轮只在 fetch 结算时被动触发，数据 fresh 时进群不再触发、每群每进程 5 轮上限耗尽后未确认成员就此停摆——管线存在，但可达性靠运气。

### 修法（按「让数值自证 + 不许假显示」）

- **LV1 确认规则收紧为单一标准**：`lv1Confirmed` 改为仅当网页源（webLevel==1）或扩展接口（extLevel==1）本身返回 1 才算确认；掩码/时间窗口只留作诊断，不再参与显示判定。
- **徽章本地兜底只显示 >1**：MemberInfo 兜底改为 `miLevel >= 2` 才显示，LV1 永不经兜底上牌。
- **ext 补可达触发**：`onGroupSeen`（进群/绑定必经）每次都补调一次 `ensureConfirm`（内建 45 秒节流与轮次上限，不增加实际请求量），确认轮不再只靠 fetch 副作用。
- **源状态全程留痕**：GroupData 新增网页成功人数与 ext 状态机（未触发 / 已返回 N 人 / 返回失败 / 超时 / 不可用），fetchExt 每条出口都落状态。
- **详情弹窗加常设「原始值对照」区**：无论有没有结论都显示——网页 lv.level / lv.point、扩展接口 level / point、内核 memberLevel、globalGroupLevel / globalGroupPoint、creditLevel / bigClubLevel，外加一行「来源状态：网页 X；扩展接口 Y」，其中网页无 CK 明示为「未启用：未登录 CK」。下次一张弹窗截图即可定谳。

## 问题二：新功能点了没反应（收藏消息 / 连续发送）

### 根因（附证据）

新行与能用的原生行**点击分发顺序正好相反**。MenuRow（收藏/连发共用）与 EmojiReact（查看表情回应，同批同病）的旧点击处理是**先 dismiss 菜单、再 `v.post(handler)`**；宿主原生行（LongPressMenu.rowFor 的 smali 实证）是**先同步执行 action、再 dismiss()**。菜单视图一旦被 dismiss 而 detach，`View.post` 的 Runnable 会滞留在该 View 的 RunQueue 中、等视图重新 attach 才执行——菜单不会再 attach，于是 handler 永不运行：无 Toast、无弹窗、无日志，完美静默的死点击。两个放大因素：旧 MenuRow 的 catch 只记日志不弹 Toast；RepeatSend 的文本提取在其自身 try/catch 之外，异常也会被这一层静默吞掉。「全部标为已读」是主页行、走 Handler(Looper).post 而非 v.post，本无此病——但它在当前包里另有缺失（见问题三根因 2），本轮一并恢复。

### 修法

- MenuRow 与 EmojiReact 的点击统一改为**同步先执行 handler、后 dismiss**（与宿主原生行同序）；handler 全程 try/catch，异常落 `[长按菜单]` 日志并 Toast 人话原因；每次点击本身也记一条 `[长按菜单] 点击「…」` 日志，回溯有据。
- 逐项核对结论：收藏消息 → LocalFavs.save 自带成功/失败 Toast，之前是根本没跑到；连续发送 → start() 必弹次数输入框（DarkInput），非文本消息有 Toast 说明；查看表情回应 → 同序修复；全部标为已读 → 随 HomeRows 恢复（见下）。

## 问题三：预览开关没找到

### 根因（双层，附证据）

1. 开关行原本只放在模块主页（HomeRows 插在「基础设置」行下方的主页列表），**基础设置页内从来没有**——lan 进页内找自然找不到。
2. **更严重的一层**：当前包 a89d35fb 的 `QqMax125.installSettings` 是按一份漂移的旧 src 重编译的，它调用的是 `EntryHooks.installSettings`（宿主 QQ 设置页分类——lan 早已明确要求撤掉、只放模块设置内），而 **`HomeRows.install()` 在整个包里无人调用**。也就是说当前包里模块主页的整排自有行（多账号切换 / 网页登录获取CK / 群等级徽章 / 图片预览再发送 / 表情回应常驻 / 本地收藏 / 全部标为已读）**整体缺失**——这才是「没找到」的完整原因（对照证据：入口定稿版基线 dex 的 installSettings 只调 HomeRows.install；现包 dex 调的是 EntryHooks.installSettings）。

### 修法

- `QqMax125.installSettings` 恢复为入口定稿版语义：`HomeRows.install()` + 新增 `BasicRows.install()`，**不再注册宿主设置分类 hook**。
- 新增 BasicRows：after-hook 基础设置页构建器 `SettingsInjector.buildFang`，反射调用该页**自家**的 `section / addDivider / switchRow` 追加一节「QQMax 增强」+ 两个开关行（图片预览再发送、群等级徽章），与该页原有开关完全同规格（真 Switch 控件、同卡片底色与分节样式），回调经 Proxy 实现其 ThConsumer、写 Cfg 同键并 Toast；反射任一环失败时降级为同规格手工行（颜色/字号照 switchRowState 复刻），不会出现「页内没行」。
- **主页两行保留**：主页与基础设置页两处开关读写的是同一配置键（`image_preview_before_send` / `show_group_level_badge`），且两处都在页面构建时现读现写，状态天然同步，不存在两处不一致。

## 验包（全套通过）

- apksigner verify：v1/v2/v3 均 true，证书为 AOSP testkey（SHA-256 a40da80a…），与 1.2.5 系列同证书可覆盖装。
- aapt2 dump badging：com.tencent.qqlitepro，versionName 1.2.5 / versionCode 13。
- apktool 解包：exit 0，0 报错。
- 逐条目对照（vs a89d35fb 包）：内容变化仅 classes10.dex 一项；无新增/删除条目；resources.arsc 保持 STORED（compress_type 0→0），灰包管线未破。
- classes10.dex：194 类（192 − 2 个已删除的旧 post-Runnable 匿名类 + 4 个 BasicRows 新类）；宽参审计 197 条含宽参 invoke、寄存器数与参数宽度 0 不符；Invalid register 0 条。
- 新代码实存核验：dex 内可检出 BasicRows 类、buildFang/switchRow 反射串、「原始值对照」「未启用：未登录 CK」「[长按菜单]」等新字符串；合并后 QqMax125.smali 实证调用 HomeRows.install + BasicRows.install、且无 EntryHooks.installSettings 调用；lv1Confirmed smali 实证为 webLevel==1 || extLevel==1。
- 门禁语义不变、不新增任何上报（本轮改动类内无新增网络调用；ext/网页请求均为既有等级数据源）。

## 复测清单（请 lan 按序验）

1. **等级对照区**：进任意群，长按任意成员 →「查看群等级」打开详情，拍下弹窗下半部「原始值对照」区发回——重点看汐颜那行：网页 / 扩展接口 / memberLevel 各是多少、来源状态行怎么写的。预期：未经网页或 ext 确认的成员不再挂 LV1 徽章（可能暂时没徽章，这是本轮的预期行为，不是新 bug）；若已登录 CK，来源状态应显示「网页 已拉取（共 N 人）」。
2. **菜单点击反馈**：长按一条文本消息 → 点「收藏消息」应立刻有「已收藏到本地」类 Toast；点「连续发送」应立刻弹出次数输入框；点「查看表情回应」应打开名单弹窗。任一无反应，把 logcat 里 `[长按菜单]` 开头的日志行发回。
3. **基础设置页开关**：打开模块「增强模块设置」→「基础设置」，页内应多出一节「QQMax 增强」，含「图片预览再发送」「群等级徽章」两个带真开关的行；拨动后回模块主页核对同名行状态应一致（同键同步）。顺带确认主页整排自有行（多账号切换 / 网页登录获取CK / 本地收藏 / 全部标为已读等）已全部回来。

## 备注

- 今晚 20:56 的一次性推送任务（push-module-125-to-fork-tonight）正文里写的还是旧 MD5 a89d35fb… 与旧报告名，需同步改为本版 MD5 `87c73f02…` 与本报告 module-125-trio-report.md 后再执行。
- 旧包留存：`~/workspace/qqmax/trio/work/prev-a89d35fb.apk`。
