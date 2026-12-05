# 1.2.5 移植源码（port-1.2.5）

本目录是 QQMax 增强模块 1.2.5 相对原版 1.2.4 新增的 16 项功能的移植源码（Java 参考源码，共 38 个文件，包名 `com.tencent.qqlitepro.qqmax`，对应 `docs/module-125-reports/module-125-m26full-report.md` 的 m26full 轮次）。

来源：`~/workspace/qqmax/m26full/src/` 全量。

说明：

- 这些源码是 smali 合并（classes10.dex）的 Java 参考实现，入口见 `QqMax125.java`（`installSettings` / `install`，由模块 MainHook 调用）。
- **未接入本仓库的 Gradle 构建**：`app/` 仍是上游原版模块工程；本目录仅作源码存档与对照，不参与编译，避免改动上游构建。
- 过程与审计细节见 `docs/module-125-reports/`（17 份报告，m26full 为最新总览）。
