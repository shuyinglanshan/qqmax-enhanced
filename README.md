# QQMax 增强模块

Xposed 模块，宿主：QQ手表版（com.tencent.qqlite）

## 构建产物

| 文件 | 说明 |
|---|---|
| QQMax-v1.2.4.apk | release 签名版 |
| QQMax-v1.2.4-debug.apk | debug 版 |

## 主要功能

- 防撤回（强制阻止 / 原文还原）
- 消息气泡主题（导入 .zip 九宫格气泡包，替换聊天背景）
- 群精华消息（设置/取消/左滑查看，支持全部消息类型渲染）
- 群聊分享（复制模板 / 调用宿主发送群邀请卡片）
- 消息统计（近 N 天发言排行，带时间段模板复制）
- 通知附件下载（全屏进度页）
- 群公告全量显示（hook fetch/flatten/downloadImage）
- 官方群门禁（加群免重启识别，确认记录 30 天有效）
- 关键词回复 / 自动回复（支持 AI，GET/POST 可选）
- AI 总结（自定义模型，GET/POST 可选）
- QQ 动态定时点赞/评论
- 本地 HTTP API
- 插件系统（JS）
- 邮箱收发
- 内测资格申请

## 气泡主题包格式

放入 `/sdcard/QQMax增强/bubble/`：

```
主题.zip
├── aio_user_bg_nor.9.png   （必需，128×112 九宫格）
└── pack.json               （可选：{"name":"...","textColor":"0xFF..."}）
```

也支持已解包目录 / 素材包目录（一层嵌套自动识别）。

## 官方群

801524531
