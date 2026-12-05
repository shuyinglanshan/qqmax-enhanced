# QQMax 增强模块 1.2.5「入口补齐」报告（同版修订）

**⚠️ 以本报告的新 MD5 为准**：`QQMax_module_1.2.5.apk`，MD5 **`c6fad3f35943a222ffaeec4bfab5fc9e`**（2,071,370 字节）。
按 lan 要求**版本号不升**：仍为 versionName **1.2.5** / versionCode **13**，同版补入口。
与上一包区分：灰包修复包 MD5 `149370e0…`（已留存 `mod125entry/prev-fixed-149370e0.apk` 备查）是「功能在、但模块设置主页找不到入口」的那一版；本包在此基础上只动入口面，功能实现（多账号配方、网页禁言全链）一字未改。下载/安装前先对 MD5，对不上就是拿错包。

日期：2026-12-04。承接 `module-125-report.md`、`module-125-fix-report.md`。

## lan 反馈的问题

lan 装好 1.2.5 后打开的是模块自己的「增强模块设置」主页（标题「增强模块设置」，下面依次是 基础设置 / 定时消息 / 关键词回复 / 自动回复 / …），在里面找不到新功能开关。原因属实：1.2.5 把唯一的设置入口行「多账号与禁言」加在了**宿主 QQ 的设置页**（`SettingsActivity.buildCategories`），模块自己的主页里没有任何痕迹；单人禁言则只有群聊长按菜单、本就没有开关行。lan 的预期是在模块设置主页能找到入口——本次按此补齐，并按 lan 追加要求把宿主设置页那行一并撤掉。

## 最终入口清单（本包）

| 功能 | 入口 | 说明 |
|---|---|---|
| 多账号切换 | **模块「增强模块设置」主页 →「多账号切换」行** | 本次新增（见下） |
| 网页登录获取 CK | **模块「增强模块设置」主页 →「网页登录获取CK」行** | 本次新增（见下） |
| 单人禁言 / 全员禁言 / 踢人 | 群聊内长按成员头像/昵称的菜单 | 1.2.5 原样保留。**禁言没有全局开关**，它是对某个群成员的操作，只能在群聊里对着人用 |
| 登录页选号 | QQ 登录页点「切换账号」 | 1.2.5 原样保留（这是登录流程本身的功能，不是设置入口行） |
| ~~宿主 QQ 设置页「多账号与禁言」行~~ | **已撤销** | 1.2.5 曾加在宿主 `SettingsActivity.buildCategories`，本包按 lan 要求不再注册该 hook，宿主设置页不再出现这一行 |

## 两行加在哪、点开是什么

模块设置主页由模块自家类 `com.tencent.qqlitepro.hook.SettingsInjector.renderMenu` 逐行构建（`navRow(标题, 副标题, 页号)` + 分隔线）。本次没有改模块原类（classes9 逐字节未动），而是延续 1.2.5 的架构、只改我们自己的 classes10：新增 `HomeRows` 类，在 `QqMax125.installSettings`（与模块设置外壳同一时机、由 MainHook 补丁点调用）里 hook 住 `renderMenu`，在其渲染完成后把两行插进列表：

- **位置**：紧跟第一行「基础设置」之后（子视图序号 4 起，行与行之间按主页原规格补分隔线），即主页从上往下变成：增强模块设置（标题）/ 基础设置 / **多账号切换** / **网页登录获取CK** / 定时消息 / 关键词回复 / …。选这个位置是因为这两项是 1.2.5 的招牌新功能，放在首行之后最容易被看到，且不打乱原有行的相对顺序。
- **行规格**：照 `SettingsInjector.navRow` 本体逐项复刻——横向行、上下内边距 16dp、左右 20dp、标题 16sp 用模块 TITLE 色、副标题 12sp 用 navRow 同款副标题色、右侧「›」箭头用 HINT 色 22sp、分隔线同 `addDivider` 规格（0x1fffffff、1dp 高、左右缩进 20dp）。视觉上与相邻原生行一致。
- **「多账号切换」**（副标题「切换已登录账号 / 登录新账号」）：点击打开 1.2.5 已实现的 `AccountPage.show`——就是原宿主设置页那行打开的同一个功能页（账号列表/切换/删除/添加新账号，以及页内的网页 CK 管理），没有另写一套选号 UI。
- **「网页登录获取CK」**（副标题「单人禁言所需的 CK，扫码获取」）：点击直接拉起 1.2.5 已实现的 `WebLoginUI.show`（应用内 WebView 加载 qun.qq.com 登录页，扫码后自动收割三域名 Cookie 存档），不用再等到群里点禁言时才发现没 CK。
- **防重复**：`renderMenu` 每次渲染都先清空容器再逐行构建，hook 只在渲染完成后插入，返回主页/重进主页不会叠行。

## 门禁语义

与主页其他行保持一致、不留后门：模块主页本身要过作者加群门禁才渲染得出来（`buildMenu` 在渲染前查 `MainHook.isGroupPassed()`，未过只弹原版提示）；两行的点击处理再各自复查一次门禁，未过弹模块原有的 `NOT_IN_GROUP_TIP`，与 1.2.5 设置行、与模块自家分类的点击行为完全一致。宿主设置页行撤销后，`EntryHooks.installSettings` 不再被调用（dexdump 实证：`EntryHooks;.installSettings` 调用点 0 处；`EntryHooks;.install` 仍 1 处，即登录页选号 + 长按菜单的门禁后功能 hook 不受影响）。

## 改动面（与上一修复包逐项对照）

- 39 个条目逐个 MD5 对照：**只有 `classes10.dex` 与签名三件套不同**，其余 35 个条目（含 AndroidManifest、classes.dex–classes9、resources.arsc、全部 res/assets）与 `149370e0…` 修复包**逐字节一致**。版本号因此原样保持 1.2.5 / 13（Manifest 未动）。
- classes10.dex：89 类 → **96 类**。变化只有两处源码：新增 `HomeRows`（+6 个内部类）；`QqMax125.installSettings` 改为注册 HomeRows、停注册宿主分类 hook。其余 88 个类的 .class 输入与 1.2.5 构建时完全相同（沿用 mod125/classes 原编译产物，只增量编译了这两个源文件）。

## 打包规范复核（沿用灰包修复管线）

以 `149370e0…` 修复包为底包逐条目重组：每个条目的压缩方式照底包原样（`resources.arsc` 与 res 图片 **STORED 不压缩**、其余 DEFLATE）、不写任何 extra field（全包实测 0）、`zipalign -p 4` 对齐、同一把 AOSP testkey 重签 v1/v2/v3。不会再出灰包的依据与上次相同：arsc STORED + 4 字节对齐（zipalign -c 通过）。

## 验包证据（本机已验）

- `apksigner verify -v`：**v1 / v2 / v3 均为 true**（testkey）。
- `aapt2 dump badging`：`package='com.tencent.qqlitepro' versionCode='13' versionName='1.2.5'`——版本未升，符合 lan 要求。
- **`apktool d` 完整解包：退出码 0、日志零报错**，`smali_classes10` 中 `HomeRows*.smali` 实存（7 个文件）。
- 最终包 classes10.dex 字符串实存：`多账号切换`、`网页登录获取CK`、两条副标题、`renderMenu`、`com.tencent.qqlitepro.hook.SettingsInjector` 均命中；dex 类总数 96。
- 宽参审计（fix273/audit_wide.py，针对新 classes10 的 dexdump）：30 条宽参 invoke 全部寄存器列表与参数宽度匹配，**0 处不符**；smali 回组装（apktool 解包即含）无 Invalid register。
- `assets/xposed_init` 与底包逐字节一致，仍指向 `com.tencent.qqlitepro.MainHook`。

## 给 lan 的复测动作

1. 先核对 MD5 是 **`c6fad3f35943a222ffaeec4bfab5fc9e`** 再装（手机里若留着 `149370e0…` 那包，先删掉避免混淆；安装仍照老规矩：与原版 1.2.4 签名不同、不能覆盖，但与上一版 1.2.5 同为 testkey 签名，**可以直接覆盖上一版 1.2.5**）。
2. 打开 QQ → 模块「增强模块设置」主页：在「基础设置」下面应紧接着看到两行——**「多账号切换」**（副标题「切换已登录账号 / 登录新账号」）和 **「网页登录获取CK」**（副标题「单人禁言所需的 CK，扫码获取」）。
3. 点「多账号切换」应打开账号页（账号列表、切换、添加新账号）；点「网页登录获取CK」应直接拉起网页登录页，扫码后 CK 自动保存。
4. 顺带确认撤销生效：宿主 QQ 自己的设置页里应**不再**出现「多账号与禁言」那一行。
5. 原 6 项功能实测清单（多账号切换全链、登录页选号、单人禁言全链等，见 `module-125-report.md`）继续有效，照旧验。
