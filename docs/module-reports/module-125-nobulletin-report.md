# QQMax 增强模块 1.2.5 · 移除「发布群公告」报告

**新包 MD5：91517f385995b09b8f02b692c04edb59**（`~/workspace/qqmax/QQMax_module_1.2.5.apk`，versionName 1.2.5 / versionCode 13 不变；基线包 b25657ec…；testkey 签名，与 1.2.5 历代包同证书可直接覆盖）

## 移除结论

按 lan 指令，模块的「发布群公告」功能整条摘除。发布群公告经两轮修复（psKey 改走宿主票据、按 M2.6 全链对齐）后真机仍失败，本次报错「群网页登录票据错误」，lan 决定整个功能不要了。摘除范围仅限模块自加的**发布**链：群资料页的「发布群公告」行入口、BulletinPublish 全部类与调用。宿主自带的群公告**查看**功能不在模块改动面内，未动。

## 移除清单

以基线包（b25657ec…）内 classes10.dex 为基线做 smali 级手术（工作区 `~/workspace/qqmax/nobulletin/`，源码快照同步落在 `nobulletin/src/`）：

| 项 | 处置 |
|---|---|
| `BulletinPublish.smali` 本体 | 删除 |
| `BulletinPublish$1`～`$9`、`$9$1`、`$Slot` 共 11 个卫星类 | 删除 |
| `EntryHooks` 中的 `BulletinPublish.install(cl)` 调用及其专属 try/catch 失败日志块 | 整段删除（保留 `:goto_e1` 标签落点，后续 CrownZoom 等安装段顺序不变） |
| `BulletinPublish.java`（源码快照）与 `EntryHooks.java` 的 install 块 | 同步删除，下轮源码基线干净 |

classes10 类数：287 → 275，正好 −12，与删除清单逐项对应。

## 残留检索证据（最终包实测）

- 最终 APK 全部 10 个 dex 逐个 strings 检索：`BulletinPublish` **0 命中**、`publishGroupBulletin` **0 命中**、`发布群公告` **0 命中**。
- 新 classes10.dex 的 dexdump 全文检索：`BulletinPublish` 0、`Invalid register` 0。
- 基线 dex 与新 dex 的 smali 全树对照（diff -rq）：除删除的 12 个 BulletinPublish 文件外，**只有 EntryHooks.smali 一处差异**（即 install 块摘除），其余 274 个文件逐字节同源。
- 源码快照（nobulletin/src）检索 `BulletinPublish` / `publishGroupBulletin`：0 命中。

## 周边功能复核（不受影响）

- 功能注册清单逐项核对最终 dex 类实存：群等级 CmiLevel / GroupLevelBadge / MemberLevel、群助手 GroupAssistant、群邀请 GroupInvite、长按管理菜单 GroupAdminMenu（禁言/踢人）、WebMute 网页禁言、EmojiReact / ReactionChips、ChatMenuSkin、InputStatus、ChatsSearch、BuddyGroups、VideoStream、CrownZoom、SwipeReply、LocalFavs、MarkAllRead、PicPreview、AccountSwitcher / AccountPage、HomeRows / BasicRows 全部在册；EntryHooks 剩余 12 个 install 调用完好。
- 群资料页周边：公告查看走宿主本体（模块从未改），「群公告」原生行与页面不受影响；发布行随 BulletinPublish 的行注入逻辑一并消失。
- 逐条目 MD5 对照（基线 vs 新包）：仅 classes10.dex 与 META-INF 三件签名文件变化，其余条目（含 classes9.dex、resources.arsc）逐字节一致；全部条目无 extra field，resources.arsc 保持 STORED。
- 官方群门禁未带回（classes9 逐字节未动）；遥测方面本轮零新增——全包仅 classes4.dex 有 3 处 `xtctoolkit` 字样，系原版 1.2.4 基线自带且该 dex 与基线逐字节一致，非本轮引入。

## 计数更新

新增功能计数 **22 → 21**：功能注册清单中「发布群公告」一项标注为「已按 lan 要求移除」（继改群昵称之后第二次按 lan 指令摘除移植功能）。其余 21 项不变。

## 验包全套（全过）

- apksigner verify：v1 / v2 / v3 全部 true，证书 SHA-256 a40da80a…（与基线同证书）。
- aapt2 badging：com.tencent.qqlitepro，versionName 1.2.5 / versionCode 13。
- apktool 完整解包：0 报错。
- 宽参审计（wideaudit）：新 classes10 共 9,339 条 invoke，**0 不匹配**。
- dexdump：0 Invalid register。
- 打包走灰包管线：逐条目保留原压缩方式、zipalign -p 4 后以 testkey 重签。

## 复测清单（请 lan 真机验）

1. 进任意群的群资料页：应**不再有「发布群公告」行**；点原生「群公告」行查看公告列表与详情应照常打开（宿主功能）。
2. 群资料页其余行（群成员、修改群名、退出群等）与模块行（QQMax 增强设置）显示、点击照常。
3. 常规回归点一遍：群等级徽章、长按菜单（禁言/踢人/查看表情回应）、群助手、群邀请处理、模块主页各行，均应与上一版一致。

> 注：本包仍为 testkey 签名，不能覆盖原版 1.2.4（须先卸载原版）；1.2.5 历代包之间可直接覆盖。本轮改动为纯删除，未真机验证，待上述清单复测。
