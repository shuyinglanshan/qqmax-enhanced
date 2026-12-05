# QQMax 增强模块 1.2.5「灰包」修复报告

**⚠️ 以本报告的新 MD5 为准**：修复包 `QQMax_module_1.2.5.apk`，MD5 **`149370e058f60f3e1c36249c2e3b3142`**（2,071,370 字节）。旧包 MD5 `3c1c7d6074d985c907b1a2e79e4b6c0f` 是坏包，**不要再用**；重新下载时先对 MD5，对不上就是又下到旧包/传输损坏。versionName/versionCode 不变（1.2.5 / 13），功能代码零改动。

日期：2026-12-04。承接 `module-125-report.md`。

## 灰包根因（已查实）

**打包时 `resources.arsc` 被压缩了（DEFLATE），违反 APK 规范。** Android 要求 `resources.arsc` 必须以 STORED（不压缩）方式存放、由系统直接 mmap 读取；被压缩后，系统包管理器与 MT 管理器的 APK 解析在读资源表这一步失败，整包解析不出 → 显示灰色默认图标（灰包）、点安装也装不上。

1.2.5 上一版的打包 staging 步骤用了通用 `zip` 命令把目录整体压包，`zip` 默认把 `resources.arsc` 也一并压缩，还给每个条目附加了 Info-ZIP 的 UT/ux 扩展字段（extra field）——这两点都和原版 1.2.4（Gradle/aapt 标准管线产物）的结构不一致。其中**决定性的差异是 arsc 被压缩**；extra field 属不规范但通常不致命，本次一并清掉，与原版对齐。

排除项（都验过、都没问题）：本地坏包 MD5 与原报告一致 → 文件本身没在传输中损坏；zip CRC 全过、无重复条目、无 ZIP64；二进制 Manifest 可被 aapt2 正常解析；classes10.dex 可被 dexdump 正常读取（DEX 039 头完好）；旧包 apksigner 验签 v1/v2/v3 也全过——**问题只在打包结构，不在代码、不在签名、不在 dex**。

## 与原版 1.2.4 的结构对照（证据）

| 检查项 | 1.2.4 原版 | 1.2.5 旧包（坏） | 1.2.5 修复包 |
|---|---|---|---|
| `resources.arsc` 压缩方式 | STORED（不压缩） | **DEFLATE（压缩）✗** | STORED（不压缩）✓ |
| `resources.arsc` 数据偏移 4 字节对齐 | 是 | —（已压缩，无意义） | 是（offset 1343468） |
| 带 extra field 的条目数 | 0 | 36 | 0 |
| 条目总数 | 38 | 39（含新增 classes10.dex） | 39 |
| zipalign -c 校验 | 通过 | 通过 | 通过 |
| apksigner v1/v2/v3 | —（作者证书） | 全 true | 全 true（testkey） |

## 修了什么

只重做打包层，功能与代码零改动：

1. 从旧包中逐条目提取全部载荷（除旧签名三件套），**逐字节原样**重新组织 zip：每条目的压缩方式照 1.2.4 原版对应条目（`resources.arsc`、res 下 png/jpg 改 STORED，其余 DEFLATE），不写任何 extra field，条目顺序按原版顺序（classes10.dex 紧跟 classes9.dex）。
2. `zipalign -p 4` 对齐。
3. `apksigner` 用同一把 AOSP testkey 重签（v1/v2/v3）。
4. **载荷一致性证明**：修复包与旧坏包的全部 36 个非签名条目逐个 MD5 比对，**全部逐字节一致**——10 个 dex、Manifest、资源一个字节都没变，因此原报告的宽参审计、hook 点核查等结论全部继续有效，不存在回退。

## 复验结果（修复包）

- `apksigner verify -v`：**v1 / v2 / v3 均为 true**（testkey 证书同前）。
- `aapt2 dump badging`：`package='com.tencent.qqlitepro' versionCode='13' versionName='1.2.5'`，label「QQMax增强模块」、图标路径正常读出。
- `apkanalyzer apk summary`：正常读出 `com.tencent.qqlitepro  13  1.2.5`；`apkanalyzer manifest print` 可完整打印 Manifest。
- **`apktool d` 完整解包：退出码 0、日志零报错**，10 个 dex 全部反编译为 smali（含 smali_classes10），Manifest 与资源正常还原。
- `zipalign -c 4`：通过；`unzip -t`：无错误。
- 本机没有 MT 管理器同款解析器可直接复现灰包/消灰，以上以「arsc 已按规范 STORED+对齐 + 四套标准工具（aapt2 / apkanalyzer / apktool / apksigner）一致可解析」为据；最终以 lan 在 MT 里实测为准。

## 给 lan 的复测动作

1. **重新下载**本报告同批交付的 `QQMax_module_1.2.5.apk`，先核对 MD5 是 `149370e058f60f3e1c36249c2e3b3142`（MT 里长按文件→属性/校验里能看 MD5）；手机上若还留着旧坏包，先删掉再下，避免混淆。
2. 在 MT 管理器里看这个新包：应显示正常的应用图标和名称「QQMax增强模块」，点开能看到包信息（不再是灰包）。
3. 照原报告的老规矩安装：先卸载原版模块 1.2.4（签名不同不能覆盖），再装本包；LSPosed 里启用模块、作用域勾宿主 `com.tencent.qqlite`，重启宿主生效。
4. 装好后按 `module-125-report.md` 的 6 项实测清单继续验功能（多账号切换、登录页选号、单人禁言全链等），那部分与本次打包修复无关、仍待实测。

坏包样本留存在 `~/workspace/qqmax/diag125/bad-gray-125.apk` 备查，修复中间产物同在 `diag125/`。
