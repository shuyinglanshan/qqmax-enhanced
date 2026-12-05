# QQMax 增强模块 1.2.5 · 信息页作者署名 + 版本显示修复

**新 MD5：09c0de07322c6b9fdf04a3c43d3dcecc**（基线 7060a30e…，版本号仍 1.2.5 / versionCode 13，testkey 同证书可覆盖历代 1.2.5 包）

## 改动（只动 classes9 的 SettingsInjector.buildAbout，即截图那一页）

1. **作者署名**：信息页「作者」行的值由硬编码字符串 `\u758f\u5f71\u9611\u73ca`（疏影阑珊）改为 `\u758f\u5f71\u9611\u73ca&\u6c50\u6c50`（**疏影阑珊&汐汐**），仅此一处展示文案。
   - 全包另有一处作者名在 classes6 `MainActivity` 的模块自带关于文本里（`作者:疏影阑珊\n官方群聊:801524531`），那是模块 App 本体页面、不是 lan 截图这一页，按「只改这一处」的口径**未动**。
2. **版本显示**：该页原把版本写死为 `"v1.2.4"`。已改为调用新增的 `SettingsInjector.aboutVersionText(Context)`：运行时经 `PackageManager.getPackageInfo("com.tencent.qqlitepro", 0).versionName` 动态读取模块自身版本，前缀拼 `"v"` 显示（当前包即显示 **v1.2.5**）；读不到/为空/异常时兜底返回 `"v1.2.5"`。外层原 catchall 兜底文案 `"v?"` 一并改为 `"v1.2.5"`。
   - 注：同类里还有一个功能性常量 `MODULE_VER`（由 `"1.2.4"` 解析，供版本比较逻辑用），属功能字符串、非展示，**未动**（最终 dex 中裸 `1.2.4` 仍在、`MODULE_VER` 在册）。

同页其余内容（崩溃日志路径、官方群聊 801524531、GPL-3.0、模块状态）逐字未动。

## 检索证据（最终成品包）

- classes9.dex：`疏影阑珊&汐汐` 命中 1；`v1.2.4` 命中 0；`aboutVersionText` 方法定义与 buildAbout 内调用点在 dexdump 中实存。
- smali 全树对照（基线 baksmali vs 新树）：**只有 SettingsInjector.smali 一个文件不同**，其余类逐字节同源。
- 逐条目 MD5 对照：仅 `classes9.dex` 与 META-INF 三件签名文件变化，其余条目（含 resources.arsc STORED、各 res 图片 STORED）与基线逐字节一致。

## 验包结果

- apksigner verify 通过（v1/v2/v3），证书 SHA-256 a40da80a… 与基线一致。
- aapt2 badging：com.tencent.qqlitepro，versionName 1.2.5 / versionCode 13。
- apktool 解包 0 报错。
- 宽参审计（fix273/audit_wide.py，全包 dex）：1394 条宽参 invoke 寄存器列表与参数宽度全匹配，0 不符；全部 dex dexdump 0 Invalid register。
- 功能注册清单 21 项在册（本轮仅改信息页展示代码 + 新增 1 个辅助方法，未触任何功能类；BackNav/CmiLevel/WebMute 等锚点类在最终 dex 实存）。
- 无新增遥测；官方群门禁未带回；BulletinPublish / publishGroupBulletin 仍 0 残留。

## 复测

装上后打开模块信息页应看到：版本「v1.2.5」、作者「疏影阑珊&汐汐」，其余行与之前一致。

工作区：`~/workspace/qqmax/author/`（work/ 为构建过程件，src/ 存本轮改后的 SettingsInjector.smali 快照）。
