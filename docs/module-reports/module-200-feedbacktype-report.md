# QQMax 增强模块 2.0.0 · 反馈类型加载失败诊断 + 设置主页标题卡堆叠修复

**versionName 2.0.0 / versionCode 14，新 MD5：626fbdbfce2863d780134e5bbd2eeafa**（基线 cc6464a0…，testkey 同证书可直接覆盖安装；成品仍交付 `QQMax_module_2.0.0.apk`）

本轮两件事：①反馈页「类型加载失败，点击重试」定谳 + 处置；②设置主页标题卡仍在堆叠（crashpick 轮没修中）——定位真实注入点并重修，附代码层模拟断言。

---

## 一、反馈类型加载失败：根因是作者服务器瞬时不可达，不是 2.0.0 改版号误伤

### 1. 类型列表从哪来（全远程，无本地默认集）

- 页面链：`FeedbackPage.show()`（classes5）构建页面后起后台线程 `fb-types` → `FeedbackPage$5.run()` 调 `FeedbackApi.getTypes()`（classes4）→ 主线程回调 `FeedbackPage$5$1.run()` 写界面。
- 请求构造（`FeedbackApi.get()` / `applyAuth()` 逐行核对）：
  - `GET https://qm.xtctoolkit.top/qqmax/api/feedback/types`（BASE 为类常量 `https://qm.xtctoolkit.top/qqmax`，路径 `/api/feedback/types`），**无查询参数、不带模块版本号/app 版本**（全类检索无 versionName/getPackageInfo/User-Agent 注入）；
  - 请求头仅三个：`X-QQMax-Key`（类内写死的静态值）、`X-QQMax-Ts`（当前毫秒 + 时钟偏移校准量）、`X-QQMax-Nonce`（随机串）；
  - 连接/读取超时各 10 秒，不跟随重定向；HTTP ≥ 400 一律返回 null（400 时先走 `handleClockSkew` 记录时钟偏移，但**本请求不重试**）；任何异常同样返回 null。
- 解析与失败呈现：响应 JSON 的 `types[]` 逐项取 `value`/`label`；返回 null 或空表 → `$5$1` 把类型栏写成红色（0xFFE57373 系）「**类型加载失败，点击重试**」。**原代码没有任何本地兜底**：接口一失败类型栏即不可用（默认选中值也为空）。

### 2. 与上一版 09c0de07（1.2.5 最后一版）的差异对照

对 09c0de07 与 cc6464a0 两包逐 dex 反汇编全树对照，反馈链路上全部差异如下，逐条定性：

| 位置 | 差异 | 定性 |
|---|---|---|
| classes4 全树（含 FeedbackApi、FbType、$1/$2） | **零差异**（逐文件字节级 smali 一致） | 无害——请求构造、鉴权头、解析逻辑与 23:25 正常时完全相同 |
| classes5 `FeedbackPage$5` / `$5$1` / `$1`–`$7` | 零差异 | 无害——类型加载线程与失败呈现未被触碰 |
| classes5 `FeedbackPage.smali` | 仅两处：①崩溃日志卡片内插入「自动识别」按钮构建段；②一处 catchall 标签重编号 | 无害——插入点在日志卡片区，不经过类型栏与类型线程 |
| classes5 新增 `FeedbackPage$8` | 自动识别按钮的点击监听 | 无害——只读 CrashLog 条目列表 |
| classes9 `SettingsInjector.smali` | 仅两行兜底文案 `"v1.2.5"` → `"v2.0.0"`（关于页版本显示） | 无害——与反馈链无交集；同 dex 其余文件零差异 |
| classes10 | AccountPage 副标题文案 1.2.5→2.0.0、BackNav/HomeRows/BasicRows/M3x（返回栏去重） | 无害——classes10 对 FeedbackApi/FeedbackPage 引用数为 0 |
| AndroidManifest | versionCode 13→14、versionName 串池等长替换 | 无害——且请求根本不携带版本信息，服务器无从按版本分发 |

结论：**2.0.0 的改版号与字符串替换没有碰到反馈链路的任何一环**，「1.2.5 被误替换」假设排除（FeedbackApi/FeedbackPage 两类中 `1.2.5`/`2.0.0` 字样均不存在）。

### 3. 服务器侧实测（证据链）

2026-12-04 23:58 CST，按包内代码的原样构造（同 URL、同三头、Ts 取当前毫秒、Nonce 随机）从本机向端点发了一次请求：

- **HTTP 200**，响应体：`{"ok":true,"types":[{"value":"bug","label":"功能异常"},{"value":"suggestion","label":"改进建议"},{"value":"complaint","label":"投诉举报"},{"value":"other","label":"其他"}],"maxFileSize":2097152,"allowedExt":[".txt"]}`——结构与 `getTypes()` 的解析口径完全吻合（types 数组 + value/label）。
- 即：端点当前存活且格式未变。结合 23:25 同设备同页面类型正常、23:54 失败、29 分钟后本机实测恢复，**23:54 那次失败是瞬时性的**（作者服务器短时不可达/报错，或当时设备网络抖动），客户端在该实现下对瞬时失败零容忍（无重试、无兜底、时钟类 400 也不重试），所以一次抖动就整栏变红。

### 4. 处置：补「远程失败回退内置默认类型集」（新增兜底，明示）

原代码无本地默认集，本轮**新增**一层兜底（性质在此明示，不是恢复原有行为）：

- `FeedbackApi.getTypes()` 改为包装：原方法改名 `getTypesRemote()` 逐字保留；新 `getTypes()` 先调远程，**结果为 null 或空表时才**回退 `defaultTypes()`，并打一条日志 `反馈API: types 接口失败，使用内置默认类型` 便于下次定谳。远程正常时行为与旧版逐字节等价。
- 默认集内容**不凭空编**：即第 3 节实测中服务器当前真实下发的四项，顺序、value、label 逐字一致——`bug/功能异常`、`suggestion/改进建议`、`complaint/投诉举报`、`other/其他`。默认选中第一项 `bug`，与远程成功时的原有行为一致（崩溃日志卡片的可见性联动也随之正常）。
- 反馈提交去向、提交内容、限频逻辑一律未动；不新增任何遥测（全包 `xtctoolkit` 字样计数与基线同为 7，均为作者基线自带）。

---

## 二、设置主页标题卡堆叠：上轮定位错了注入点，本轮按真实注入点重修

### 1. 上轮为什么没修中

- 标题卡的**真实注入点**是作者的 `SettingsInjector.renderMenu`（classes9）：它先 `group.removeAllViews()`，再把 `menuHeader()` 建的标题栏（「增强模块设置」标题 + 通知 chip + 角标）作为 child 0 加入。**标题卡不带 BAR_TAG**，BackNav 的栏是 HomeRows 随后另行插入的另一条链。
- crashpick 的 `pruneStaleShell` 沿祖先链剪除的是「**含有 BAR_TAG 的**兄弟子树」。堆叠态下，旧标题卡是旧页面 group 的**直接子视图**、与旧退出栏是并列兄弟——它自己的子树里没有 BAR_TAG，剪除条件永远匹配不到它。于是旧栏（及挂着栏的行卡片）被剪掉（本轮截图里退出行已单份，正是它起的作用），旧标题卡却一层留一张。
- 截图的逐级变窄是几何指纹：重渲染落进嵌在旧页面树里的新 group，每多嵌一层，换肤给页面加的左右 padding（12dp）就多裹一层——旧标题卡留在各自层级上，越旧越宽、越新越窄，与照片逐张比对吻合。`renderMenu` 对**它拿到的** group 必然先清后建，所以堆叠只可能发生在「清的容器 ≠ 旧标题卡所在的容器」时；group 的来源是宿主设置页的 `getGroup()` / 壳的 `sPageGroup`，不在我方可控范围——本轮改在我方渲染后钩子这一侧把不变量强制成立（下述）。

### 2. 本轮修法（源头烙印 + 全树清扫 + 空壳压平）

1. **出生烙印（classes9 定点补丁）**：`menuHeader()` 返回前给标题栏根视图打上专用 id `HeaderGuard.HEADER_ID = 0x51484B31`（`setId`）。用 id 不用 tag：标题栏的 tag 槽是作者自用的（其行视图拿 tag 存模式整数），且前几轮已证明这页上 tag 型守卫会丢标记。id 从出生即有，不存在「注入后补打、竞态漏打」。
2. **渲染后全树清扫（classes10 新增 `HeaderGuard`）**：HomeRows 的 renderMenu 后钩子在两条路径（正常插入 / 已存在跳过）末尾都调用 `HeaderGuard.sweep(group)`：
   - 从 live group 上溯到本窗口视图树根，全树收集带烙印 id 的标题卡，只保留 **live group 自己的那张**（兜底：live 内没有时保留全树第一张），其余逐张从父容器移除；
   - 同法处理 BackNav 栏：全树只保留 live group 内的第一条；
   - 祖先链上仍带 `SHELL_TAG`（BackNav.arm 的标记）的旧页面 group，在其陈旧子视图被清掉后把 padding 清零（空壳压平），消除逐级缩进的视觉残留；
   - 全程 try/catch，失败只记日志、页面保持原样；清扫有实际动作时打一条 `[HeaderGuard] sweep: removed …` 日志。
3. **实现方式的克制**：classes10 没有整树重编（新编译管线与出厂基线的 smali 存在良性漂移，如 `Object.toString` vs `CharSequence.toString` 的 invoke 接收者差异）。最终 classes10 = 基线 smali 树 + HomeRows 两处各加一行 `HeaderGuard.sweep` 调用 + 新增 HeaderGuard 一个类（由其 Java 源码编译）；classes9/classes4 均为基线 smali 定点编辑后重组。

### 3. 代码层模拟断言（本轮新增，上轮缺的就是这一步）

把生产源码 `HeaderGuard.java` 原样编译进一个 JVM harness（`~/workspace/qqmax/fbtype/harness/`，仅 View/ViewGroup/Kernel 用最小桩件替代，两个 tag 常量由构建脚本校验与生产 BackNav 字面量一致后内联），按截图几何搭两棵树、连续模拟 8 次主页渲染（每次渲染都在上一棵 live group 里嵌新 group + 新标题卡 + 新栏 + 皮肤 padding）：

- **无守卫树**：标题卡/退出栏计数随渲染次数 1→8 逐次增长（bug 复现成立）；
- **有守卫树**（每次渲染后跑生产 `sweep`）：每轮断言 **标题卡恒为 1、退出栏恒为 1**、存活标题卡是本轮 live 页自己的、所有陈旧壳祖先 padding 归零——8 轮全过；
- 末尾再跑一次 sweep：移除数 0/0/0（幂等成立）。
- 结果：`HARNESS RESULT: ALL PASS (8 cycles)`，完整输出存 `fbtype/harness/harness-result.txt`。

---

## 三、验包结果

- 逐条目 MD5 对照：仅 classes4.dex、classes9.dex、classes10.dex 与 META-INF 三件签名文件变化，其余 22 个条目逐字节一致；条目数 28=28，压缩方式全保留（resources.arsc 仍 STORED）。
- apksigner：v1/v2/v3 均 true，证书 SHA-256 a40da80a… 与基线一致；aapt2 badging 与 apktool 解包（0 报错）均核对 versionName 2.0.0 / versionCode 14。
- 宽参审计（fix273/audit_wide.py，全包 dexdump）：1394 条宽参 invoke 0 不匹配（与基线同数）；dexdump 全文 `Invalid register` 0。
- 最终 dex 实存核查：`FeedbackApi.getTypes` 调用点 1（FeedbackPage$5，未动）、`getTypesRemote`/`defaultTypes` 各 1、`HeaderGuard.sweep` 调用点 2（HomeRows 两条路径）、`0x51484B31` 常量 2 处（menuHeader 烙印 + HeaderGuard 定义）；功能锚点 CmiLevel/WebMute/ChatMenuSkin/GroupInvite/InputStatus/GroupAssistant/LocalFavs/AccountPage/BackNav/BasicRows/M3x 与自动识别按钮 `FeedbackPage$8` 逐项在册，注册清单 21 项保持；`BulletinPublish` 仍 0 残留；官方群门禁未带回。

## 四、复测清单

1. **标题卡**：直接覆盖安装本版，进设置主页——已堆出的旧标题卡应在**第一次进主页时即被清到只剩一张**（清扫对存量同样生效）；之后反复「进子页→返回主页」多次，标题卡恒为一张、页面不再逐级变窄；「✕ 退出」恒为一条。若仍异常，回传 logcat 中 `[HeaderGuard]` 行。
2. **反馈类型**：正常网络下打开问题反馈页，类型应直接加载出「功能异常 ▾」（走远程，与旧版无异）；飞行模式/断网下再打开，应显示同样的「功能异常 ▾」且可选出四种类型、能正常提交（此时走的是内置兜底，日志里有 `types 接口失败，使用内置默认类型` 一行）——断网时崩溃日志卡片应随默认选中「功能异常」正常显示。
3. **反馈页回归**：手动点行选崩溃日志、自动识别按钮、描述/联系方式输入、提交反馈，行为与上一版一致。
4. **常规回归**：主页各行、基础设置开关、右滑返回与「✕/‹」钮、多账号/扫码 CK 页打开关闭，均应与上一版一致。

工作区：`~/workspace/qqmax/fbtype/`（src/ 为本轮 classes10 Java 源码快照，含 HeaderGuard.java，下轮基线；harness/ 为模拟断言工程与结果；work/ 为构建过程件）。
