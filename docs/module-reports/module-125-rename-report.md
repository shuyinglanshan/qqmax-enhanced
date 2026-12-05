MD5 47c4e6e08083905daf04de22eb9400ed —— QQMax 增强模块 1.2.5（versionName 1.2.5 / versionCode 13 不变）改名 + 主页去重 + 保存提示统一报告（rename）

基线：faa7d398…（module-125-trio2-report.md）。本轮只换 classes10.dex（家族级 smali 合并：仅 HomeRows / WebLoginUI / AccountPage / WebMute / WebCard 五个家族从新编译替换，家族文件集 59 个与基线逐个同名、内类编号未漂移；归一化 smali 对照确认语义变化严格限于这五个家族的 21 个文件，其余 166 个文件与基线语义等价；五个家族的内部类无家族外引用，家族外对它们的引用只有 AccountPage.show / HomeRows.install / WebCard.setCard / WebMute.mute 四个未改签名的方法）。classes1–9、resources.arsc、res 逐条目 MD5 与基线全同（逐条目对照仅 classes10.dex 与签名三件变化，resources.arsc 仍 STORED）。testkey 签名（证书 SHA-256 a40da80a…），apksigner v1/v2/v3 全过，aapt2 读数 1.2.5/13，apktool 解包 0 报错，classes10 宽参审计 6,041 条 invoke 0 不匹配（基线为 6,064 条 0 不符；条数差来自重编家族内 javac 的 StringBuilder 构造码形变体，语义已逐项核对等价），smali 组装 0 Invalid register。功能注册清单（regress 的 20 项 + trio2 的 9 个新增点）逐项复核：本轮未动任何 hook 注册点，QqMax125 / BasicRows / EntryHooks 等注册文件与基线逐字节同源。门禁语义未动，无新增上报。**仍须先卸载旧版再装（testkey 不能覆盖作者原版 1.2.4；覆盖本模块自己的旧版可直接装）。**

---

## 一、改名：「网页登录获取CK」→「扫码获取CK」

落点清单（源码 + 最终 dex 双向核对）：

| 位置 | 改动 |
|---|---|
| 模块主页行（HomeRows） | 标题「网页登录获取CK」→「扫码获取CK」；副标题「单人禁言所需的 CK，扫码获取」→「禁言 / 改昵称所需的 CK，扫码获取」（CK 现共用于网页禁言与改群昵称两处） |
| 扫码页标题（WebLoginUI） | 页头大标题同步改「扫码获取CK」 |
| 多帐号页（AccountPage「多账号与禁言」） | 同名行标题改「扫码获取CK」；上方说明文案里的「网页登录获取CK」同步改「扫码获取CK」 |
| 禁言/改名拉页提示（WebMute / WebCard） | 「先在网页登录获取 CK」→「先扫码获取 CK」 |

行的位置、点击行为、跳转目标都没动。最终 dex 全包检索旧标题字符串「网页登录获取CK」**0 残留**（AccountPage 里仍有的「网页禁言」「网页登录 CK」「网页CK账号切换」是其他功能名，不在改名范围）。

## 二、主页两行重复：查实结论与处理

**代码层查实（静态证据）：**
- 我们的行全包只有**一个**注入点：HomeRows 对 SettingsInjector.renderMenu 的一个 after-hook（最终 dex 里 renderMenu 只被 HomeRows 引用，别无分号）；注册侧有 QqMax125 的 SETTINGS_DONE 原子门 + HomeRows 自己的 installed 标记双重防重，install 不会被调两次。
- renderMenu 本体第一条就是 removeAllViews()（宿主 classes9 smali 实证）：页面重渲染（重进主页、子页返回）永远是先清空再重建，**重渲染本身不可能叠加**。
- 唯一缺口：HomeRows.insertRows 是**无条件插入**——同为本模块注入器的 BasicRows 从第一天就有「先按标题扫描、在则跳过」的防重门，HomeRows 独缺。若 hook 回调在运行时被重复投递到同一次已渲染好的视图上（LSPosed 双投递/重入这类静态层无法证实也无法证伪的情形），全场只有 HomeRows 的行会叠出第二份，与 lan 所见「往下翻还有一份」吻合的唯一代码级解释在此。

**处理：** 给 insertRows 补上与 BasicRows 同款的标题扫描幂等门：插入前先递归查主页里有没有「多账号切换」行，在则整批跳过并打日志（`home rows already present, skip insert`）。renderMenu 清空重建后查不到、照常插入；回调重复投递时查得到、直接跳过——任何机制下主页每行至多一份。

**第二处同名出现位置（如实说明，不删）：** 点主页「多账号切换」打开的 AccountPage「多账号与禁言」页内也有同名两行。那不是主页的第二份，而是工具页本体：其「多账号切换」行是进入 QQ 账号列表的唯一入口，「扫码获取CK」行与粘贴 CK 框、「网页CK账号切换」同属一组 CK 工具，各有实际跳转、功能不冗余，故保留，本轮已同步改名。另外基础设置页内的「图片预览再发送 / 群等级徽章」开关（BasicRows）与主页开关行同键同步是 trio 轮按 lan 要求定的双入口设计、自带防重门，也不在此列。

## 三、保存提示重复：两条保存链走向与统一

**查实的保存链（改前）：**
- **扫码链（WebLoginUI）**：登录落地后自动收割最多触发 3 次（onPageFinished 即时 + 800ms/2500ms 两次延迟重试），每次都 upsert 存盘；旧提示规则是「CK 串变了就弹」，一次登录内 cookie 逐步补齐会让串变化 → 「已保存并启用账号 ****xxxx 的CK」**可以弹两次**；状态行同时写「已自动保存…可以关闭本页了」，可底部还杵着一个主按钮「保存CK」——点了又是存一次 + 再弹一次（manual 必弹）。这就是 lan 说的「有一个保存提示，另一个又要保存」。还没完：从禁言/改名流程拉起此页时，关页后调用方 onClose **再**播报一次「已保存 CK，再点一次禁言即可 / 已保存 CK，正在自动重试改群昵称…」——同一次保存最多三层播报。
- **多帐号页链（AccountPage）**：粘贴 CK（DarkInput「保存」）→ Cfg.saveAll 静默存盘、**全程零提示**，与扫码链的连环弹正好相反，口径完全不一致；「网页CK账号切换」设为当前是存盘 + 一条 Toast（正常）；QQ 账号切换是确认弹窗 → 进度状态 → 结果 Toast（确认与结果播报，不是保存询问）。

**统一后（一次保存，一条提示）：**
- WebLoginUI：每页只弹一次保存提示——由最先落存的那次触发（自动或手动）弹出「已保存并启用账号 ****xxxx 的CK」，之后的重复收割照常静默 upsert、只刷新状态行；首次保存后「保存CK」按钮变「完成」，点它只关页，不再存、不再弹。
- WebMute / WebCard 关页提示：去掉「已保存 CK，」前缀，只播报各自的下一步（「再点一次禁言即可」「正在自动重试改群昵称…」），保存本身只由 WebLoginUI 播报一次。
- 粘贴 CK：保存后补一条「CK 已保存」，与扫码链同口径（一次动作、一条提示）。
- QQ 账号切换的确认弹窗与结果 Toast 维持原样（那是切换确认与结果，不是保存询问/二次保存）。

## 四、两条流程全程审计（打开行 → 扫码/选号 → 保存 → 返回主页）

**发现并已修（除上两节外）：**
- AccountPage 切换账号成功但自动重启失败的分支：旧顺序是先往状态行写「自动重启失败…」再调 showAccounts 重建页面，消息写在被丢弃的旧视图上、页面里根本看不到（只剩 Toast 里的半句）。已改为先重建、后写状态。

**逐项查过、确认没问题（未改）：**
- WebLoginUI.show 开头会 dismiss 旧页并同步触发其 onClose——但 WebMute、WebCard 两处拉页前都有 isShowing() 防叠页检查，主页/AccountPage 入口在全屏登录页打开期间被 Dialog 挡住点不到，未构成实际的重复回调路径。
- 延迟收割的两个 postDelayed 在页面已关时被 tryHarvest 的 dialog==null 守卫拦截，不会往已销毁的 WebView 上写状态。
- AccountSwitcher 的 onProgress/onDone 是单一分发点（异常已吞），无重复回调；切换中按钮禁用与 acctSwitching 互斥在位。
- 粘贴 CK 保存后 showMain 立即重渲染，行副标题即时变「已填写（点开修改）」，无状态不刷新；主页行是静态文案行、无动态状态，返回主页不存在状态过期问题；WebLoginUI 关页后 AccountPage 的 onClose 会重渲染主页（showMain/showWebAccounts），CK 状态行（已启用账号）即时更新。
- 切换成功路径的状态行与 Toast 同文并存：状态行是页面内持久信息、Toast 是即时播报，且成功即重启、页面转瞬即逝，实际感知为一条提示，保留并在此说明。

**没查到/无法查的（如实）：** 本轮无真机运行时验证；LSPosed 在 lan 设备上是否真的发生过回调双投递，静态层无法证实/证伪——第二节的幂等门对「发生」与「未发生」两种情况都成立。除上述一项 AccountPage 状态顺序问题外，两条流程未再查到空指针、重复回调或保存后不刷新类问题。

## 五、复测清单

1. 开模块主页：「扫码获取CK」标题已变、副标题为「禁言 / 改昵称所需的 CK，扫码获取」；整页从头翻到底，每行只出现一次（反复进出主页、进子页再返回，也不应叠加）。
2. 点「扫码获取CK」扫码登录：保存提示只弹一次；保存后底部主按钮变「完成」，点它直接关页、不再弹保存提示。
3. 从群里点禁言（无 CK 时）拉起扫码页：保存提示只在登录页里弹一次，关页后只剩「再点一次禁言即可」。
4. 多帐号页粘贴 CK 保存：弹一条「CK 已保存」，行状态变「已填写」。
5. 多帐号切换、网页CK账号切换、改群昵称各走一次，确认行为与上版一致（本轮只动提示文案与播报次数，不动业务链）。

构建：源码 `~/workspace/qqmax/rename/src/`（基线 trio2/src + 本轮 5 文件改动）；javac --release 8（Temurin 21）→ d8（build-tools 37）→ baksmali/smali 家族级合并 → repack（逐条目保留压缩方式）→ zipalign -p 4 → apksigner testkey。
