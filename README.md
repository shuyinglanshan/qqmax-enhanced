# QQMax 增强模块

Xposed 模块，宿主：**QQ 手表版**（`com.tencent.qqlite`）

| 项 | 值 |
|---|---|
| 模块包名 | `com.tencent.qqlite` → 注入目标 `com.tencent.qqlite` |
| 模块自身包名 | `com.tencent.qqlitepro` |
| 版本 | 2.0.0 (versionCode 13) |
| SDK | minSdk 21 / targetSdk 30 / compileSdk 34 |
| 技术栈 | 纯 Java + 原生 View（无 AndroidX / 无 Compose） |

## 仓库结构

```
.
├── app/                 ← 唯一源码与构建模块
│   └── src/main/
│       ├── java/com/tencent/qqlitepro/
│       │   ├── hook/        核心 hook（设置注入、UI 补丁、反撤回…）
│       │   ├── qqmax/       2.0.0 移植功能（47 个类）
│       │   ├── ui/          全屏页面（内测、反馈、公告、群分享…）
│       │   ├── bubble/      气泡主题
│       │   ├── http/        QqKernel（宿主接口封装，核心）
│       │   └── util/        配置、日志、崩溃捕获
│       └── res/
├── archive/             ← 归档（不参与构建，详见 archive/README.md）
├── CHANGELOG-1.2.5.md
├── CHANGELOG-2.0.0.md
├── README.md
├── LICENSE
├── build.gradle / settings.gradle / gradle.properties
└── gradlew / gradle/
```

> **源码唯一来源是 `app/`**。
> `archive/port-2.0.0/` 里虽有同名的 46 个文件，但那是移植前的原始快照，
> 内容已分叉，不要当作源码副本同步。

## 构建

```bash
./gradlew assembleDebug
# 产物：app/build/outputs/apk/debug/app-debug.apk
```

**环境要求**（本仓库面向 aarch64 Linux）：

1. `local.properties` 需要 `sdk.dir=<android-sdk 路径>`
2. `gradle.properties` 需要指定本地 aapt2（AGP 默认下载 x86_64 版，aarch64 跑不了）：
   ```properties
   android.aapt2FromMavenOverride=/path/to/android-sdk/build-tools/34.0.0/aapt2
   ```
3. git clone 后需 `chmod +x gradlew`

## 功能

### 聊天增强
- **防撤回**：强制阻止（红边 + 已撤回角标）/ 原文还原（注入灰条）双模式
- **消息气泡**：导入 `.zip` 九宫格气泡包，替换聊天背景
- **定时消息**：按时自动发送
- **关键词回复 / 自动回复**：支持 AI，GET/POST 可选
- **URL 转语音发送**、**任意格式文件发送**（伪图片/伪语音/分片）
- **消息统计**：群成员发言排行，时间段为「今天 0 点 → N 天后 0 点」，N 限 1-7
- **群公告全量显示**：hook fetch/flatten/downloadImage 解除条数限制
- **群精华消息**：设置/取消/查看，支持全部消息类型（含媒体），
  只能取消自己设置的（`markedBy` 校验）

### 群与联系人
- **群聊邀请**：hook `FriendSelectFragment.c0` 捕获选中列表 + 自调 `inviteToGroup`
- **群助手**：跨群聚合、消息屏蔽档位
- **群邀请处理**：待处理入群邀请与申请，同意/拒绝
- **多账号切换**、**扫码获取CK**（网页群管理禁言用）

### 其他
- **QQ 动态**：定时点赞/评论，支持黑名单
- **QQ 邮箱**：主界面置顶卡片
- **本地收藏**：长按消息收藏到本地
- **全部标为已读**
- **AI 总结**：自定义模型，GET/POST 可选
- **下载管理**
- **本地 HTTP API**（默认端口可配）
- **插件系统**：JS 脚本扩展（Rhino 引擎）
- **内测资格申请**
- **问题反馈**：自动附带崩溃日志

## 开发者注意

### 宿主类引用
本模块通过反射调用宿主（QQ 手表版）内部类，宿主版本变化会导致 hook 失效。
所有宿主侧字符串常量集中在各 hook 类的顶部，便于适配。

**已确认的正确入口**：

| 用途 | 正确写法 | 错误写法（曾用过） |
|---|---|---|
| 跳转主界面 | `com.tencent.qqnt.watch.app.JumpActivity`<br>+ `watch.action.MAINACTIVITY` | `mainframe.MainActivity`<br>+ `mainframe.impl.MAINACTIVITY` |

### 不要引入 AndroidX
模块 UI 全部用原生 View 手写。历史上曾尝试用 Compose 重写以验证可行性，
结论是不值得：

- APK 2.2MB → 9.3MB
- 手表 ROM 普遍裁掉 `autofill` 系统服务，Compose 创建视图时必然抛
  `IllegalStateException: Autofill service could not be located.`
  （`AndroidComposeView.autofillSupported()` 只判断 `SDK_INT >= 26`，
  不检查服务是否存在），必须额外用 Xposed hook 绕过
- Compose 自带 Ripple，与既有界面手感不一致

相关代码已全部移除。若确需 `FileProvider` 之类的能力，
参考 `UpdateFileProvider.java` —— 158 行自研实现，不依赖 androidx。

### 配置持久化
`util/Config.java` 里的每个 `KEY_*` 常量都必须在 `applyJson()` 与
序列化两侧同时出现，否则会出现「写了不读」或「读了不写」。
历史 bug：新增 key 只加写入未加读取，表现为重启后设置丢失。

## 许可

见 [LICENSE](LICENSE)。
