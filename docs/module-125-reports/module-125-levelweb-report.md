# QQMax 增强模块 1.2.5 · 群等级网页源返工 + 徽章挡头衔修复 + 图文混发修复 + 预览开关（levelweb）

**新包 MD5：bbbb34116e16fb2adf36c823bbb2b1b6**（`~/workspace/qqmax/QQMax_module_1.2.5.apk`，覆盖同名文件；与上一包 5ddc29e1f365599a41526bff7f6ab779 区分。版本号仍 1.2.5 / versionCode 13，lan 要求不升。testkey 签名，与本系列各包同证书可互相覆盖；仍不可覆盖原作者 1.2.4，LSPosed 只勾宿主 com.tencent.qqlite。）

**数据源定谳结论（一句话）**：群等级改以 qun.qq.com 网页端成员列表的 `mems[].lv.level` 为权威源——该端点经三份独立开源实现 + 一份原始抓包样本交叉核对，与手机 QQ 客户端显示同源；内核 `memberLevel` 降为无网页数据时的兜底，且详情弹窗明示来源，数值来源从此自证，不再靠猜字段。

---

## 1. 网页端点核对证据（写代码前先核对，三方一致）

- 端点：`POST https://qun.qq.com/cgi-bin/qun_mgr/search_group_members`
- 参数：表单 `gc=<群号>`、`st/end` 分页窗（单页 ≤40）、`sort=0`、`bkn=hash33(skey)`；Referer `https://qun.qq.com/member.html`；Cookie 用模块已存的网页 CK 原文（与单人禁言、网页改名片同一套 CK 体系，WebMute/WebCard 同款）。
- 独立来源：① Greasyfork 群成员导出脚本、② 掘金抓包分析文、③ 腾讯云社区导出文——端点、参数名、分页方式三方一致。
- 原始抓包样本（博客园 jsonpath 解析文）实证返回结构：`mems[]` 每成员含 `uin / nick / card / role`（0 群主 / 1 管理员 / 2 成员）`/ join_time / last_speak_time`，**等级在 `lv` 对象里：`lv = {"point": 群积分, "level": 群等级}`**；顶层有 `ec / search_count / count / levelname`。解析以 `lv.level` 为主、裸 `level` 仅兜底——这是与前两轮的关键区别：等级不是裸字段。

## 2. 双源策略（徽章与详情同口径）

- **权威源**：有 CK 且网页拉取成功 → 网页 `lv.level`（含群积分 `lv.point`）。
- **降级源**：无 CK / CK 被服务器拒（ec≠0）/ 网络失败 → 内核 `getAllMemberList` 的 `memberLevel`（上一轮的 api 层全量同步保留）。
- **来源标注**：长按详情弹窗等级行直接写「群等级：LV{n}（网页数据）」或「（本地数据）」；降级时再按失败原因补一行：无 CK 提示去模块主页「网页登录获取CK」登录、被拒写「网页等级被服务器拒绝，已用本地数据」、网络失败写「网页等级拉取失败，已用本地数据」。lan 看弹窗即知数值出自哪条路。
- **缓存**：双源合并——网页结果存独立 overlay（按 uin），投影覆盖内核条目；内核刷新不清网页层；网页失败不清空已有缓存、不显示假 LV。TTL 10 分钟沿用，失败尝试 60 秒节流。网页拉取全程静默，**绝不自动弹扫码页劫持聊天界面**（与禁言的拉页策略不同，此处只标注状态）。
- **一次性对照日志**：双源齐全的前 5 名成员打一行
  `[群等级] 对照 group=… uin=… nick=… webLevel=… webPoint=… | memberLevel=… globalGroupLevel=… globalGroupPoint=… creditLevel=… bigClubLevel=…`
  若日后发现某个内核字段与网页 level 恒等，可据此切回本地源（本轮不预判）。

## 3. 详情昵称为空修复

截图实证 bug：成员「汐颜」名牌有名字，长按详情「昵称：（空）」。已改兜底链：**群名片（card）→ 昵称（nick）→ 备注 → 名牌传入名 → QQ 号**，昵称行恒显示，全空才显示「（未知）」；弹窗标题名走同一条链。身份行：内核 role（4 群主 / 3 管理员）优先，网页 role（0/1）兜底。

## 4. 徽章挡头衔：根因与新位置

**根因（宿主 smali 实证）**：momoi 把头衔与等级**融合成一个胶囊段**——`levelTagSpan` 文本 = 专属头衔（memberSpecialTitle）→ 否则 role 的「群主」/「管理员」，`showMemberLevel` 开且等级 >0 时文本为 `"LV{level} {头衔}"`，整段套一个 RadiusBackgroundSpan（ReplacementSpan）+ RelativeSizeSpan，span flags 实证 0x11（起始 inclusive）。位置：一行模式他人在行首、自己在行尾；两行模式独占第二行，且**只有两行模式对名片做预截断**。旧模块徽章把独立胶囊**追加在整行最末尾**，与头衔段之间隔着未预截断的完整名片文本，手表 412px 固定行宽下三段争位，头衔段被挤出可视区——与 lan 观察一致。

**新位置（照 momoi 自己的放法）**：
- 有头衔段 → 在段起始处插入 `"LV{n} "`，靠起始 inclusive 被 momoi 胶囊吸收，还原其原生融合胶囊「LV{n} 群主」（按身份配色原样保留）；插入后校验 span 起点，未被吸收才对 LV 段套模块自己的 TagSpan 兜底（pos 日志记 `fused` / `beforeTitle`）。
- 无头衔段（普通成员）→ 他人 LV 放行首、自己放行尾（self 判定走宿主 SelfContact.peerUid，与 momoi 同口径），日志记 `head` / `selfEnd`。
- 只在 span 边界插入，原文本全部 span 一个不丢；截断永远先吃名片文本，头衔与 LV 不会被截掉。徽章数据源同步换成第 2 节的双源 `effectiveLevel()`（网页优先）。

## 5. 图文混发：宿主原口径与修复

**原口径（原模块 MediaPickerHook jadx 实证）**：onPicked 复制文件、建元素后分流——**图片不直发**，走 `previewImages(menuObj, elements)` **暂存进输入框**：首选 momoi InlineInput，把每个元素包成 ImageTag span、以「[图片]」标签形态插入输入框 EditText 光标处，与已输入文字共存；次选 moye IMEOperation 的 `extraMsg` + `openIME()`；两路都失败才落到 `sendElements` 直发。**视频从不暂存、恒直发**。暂存的标签与文字在用户按宿主发送键时才被一起消费、组合成图文消息发出——文字的消费时机是发送键，不是选图时。

**旧接管的破坏**：模块预览吞掉 onPicked 后一律走自家纯图片直发，输入框里的文字被留在原地单独成句，组合与时机全变。

**本轮修复**（PicPreview）：
- 预览点「发送」时先在主线程读输入框状态（InlineInput 的 EditText 全文减去 ImageTag span 覆盖的「[图片]」标签段，剩余非空即有待发文字）：
  - **有文字（或状态不可读）** → 把预览中保留下来的图片元素**交回原模块自己的 `previewImages()` 暂存**（同一套 InlineInput 标签 / IMEOperation 兜底 / 直发最后手段），视频仍走直发（与原口径一致）；暂存成功 Toast 提示「图片已放入输入框，点发送键与文字一起发出」。文字全程不被模块读取改动，消费时机与原版完全一致。
  - **已知输入框为空** → 维持现有多图预览直发行为不变。
- 预览点「取消」→ 什么都不暂存、不发送，输入框文字原样保留（构造上即如此，模块从不碰输入框）。

## 6. 图片预览开关（本轮新增可见行）

- 位置：模块主页「增强模块设置」→「基础设置」行下方，与「群等级徽章」开关行紧邻（其下一行），同规格（标题+副标题+右侧「已开启/已关闭」状态字，点击切换）。
- 标题「图片预览再发送」，副标题「选图后先预览确认；关掉则走原版发送流程」。
- 绑定已有配置键 `image_preview_before_send`（默认开），经 Cfg 写 `qqlite_settings.json`，与其它开关同落盘方式。
- **即时生效，不用重启**：PicPreview 在每次选图接管前现读该键；关掉时 before-hook 直接放行，onPicked 完全走宿主原流程（不弹预览、不接管发送、图文口径原样）。

## 7. 验包（全套通过）

- apksigner：v1 / v2 / v3 均 true，证书 AOSP testkey（SHA-256 a40da80a…），verify exit 0。
- aapt2 badging：com.tencent.qqlitepro，versionName 1.2.5，versionCode 13。
- apktool 2.10.0 完整解包：exit 0，日志 0 error / 0 exception。
- 逐条目对照旧包：39 条目一一对应，内容变化**只有 classes10.dex**（签名三件套除外）；resources.arsc 与 res/* 全部 STORED（防灰包管线：repack.py 保原压缩方式 + zipalign -p 4 + 无多余 extra field）。
- classes10 类 diff：147 → 158，新增 11 类全部为本轮预期（WebLevel 本体+3 内部类、GroupLevelStore$4/$5、MemberLevel$2、PicPreview$7$2/$9、HomeRows$7/$7$1），**零类消失**；基线为当前包内提取的 dex（779c3a2b…），未用旧 work 目录。
- 宽参审计：6 个改动类中所有含 J/D 宽参的 invoke 逐条核对寄存器配对，0 不符；新调用点在最终 dex 实存（PicPreview.pendingTextState / stageBatch 回调 previewImages、GroupLevelStore.ensureWebFetch、HomeRows 图片预览开关行字面量与 picPreviewRow 均已 grep 实证）。

## 8. 改动文件（classes10 内 6 个类）

WebLevel（新，网页源拉取）、GroupLevelStore（双源合并+对照日志）、MemberLevel（双源等待详情+昵称兜底链+来源标注）、GroupLevelBadge（effectiveLevel+融合位置）、PicPreview（图文混发口径+暂存回交）、HomeRows（图片预览开关行）。其余 dex 与资源逐字节未动。

## 9. 复测清单（lan）

1. **先确认 CK**：模块主页「增强模块设置」→「网页登录获取CK」，确认已登录（没登录先扫码）。这是网页等级源的前提。
2. **徽章对照**：进群 1018 看「汐颜」等成员名牌 LV，与手机 QQ 同群显示对照；再看几个老成员，LV 应明显不再是清一色 LV1。
3. **长按详情**：长按「汐颜」消息 → 群等级行应带「（网页数据）」标注、昵称显示「汐颜」不再为空；若显示「（本地数据）」，按弹窗补注的原因处理（多半是 CK 未登录）。
4. **头衔与 LV 同时在**：找群主/管理员发言，看名牌行：应是融合胶囊「LV{n} 群主/管理员」（或 LV 紧挨头衔），头衔不再被挡；普通成员 LV 在名牌行首。
5. **图文混发**：输入框先打几个字 → 再选图 → 预览 → 点发送：图片应进入输入框（出现「[图片]」标签），文字还在；按发送键后，会话里出现与原版一致的图文消息。再试一次：打字 → 选图 → 预览点「取消」→ 输入框文字应原样还在、什么都没发出去。
6. **预览开关**：模块主页关掉「图片预览再发送」→ 选图应直接走原版流程、无预览弹层；重新打开 → 选图恢复预览。即时生效，不用重启。
7. **纯图多选**：输入框为空时多选 2–3 张图 → 预览（可删图）→ 发送，行为与上一版一致（逐张直发+汇总 Toast）。

注：徽章是绑定时合成的，进群后新绑定的消息才带新 LV/新位置；已显示的历史消息不回刷，下滑或新消息即见效。
