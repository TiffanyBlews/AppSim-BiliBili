# 相对原仓库（Acrab-Agentic-Labs/AppSim-BiliBili）的改动与修复记录

本分支（`fix/video-community-bugs`）基于上游 `Acrab-Agentic-Labs/AppSim-BiliBili`（`main` / `fcbd402`）维护，记录本团队针对 GUI Agent 评测中复现的 App 缺陷所做的全部修复。

## 第一轮修复（`a2a3a27`，2026-11-24）

修复 Bilibili 视频社区核心流程与状态一致性缺陷：

| 文件 | 修复内容 |
|---|---|
| `GamePresenter.kt` | 修复搜索匹配逻辑，支持按空白/标点分词匹配标题与 UP 主名（原实现要求整串连续子串命中，导致“作者 + 片名”返回 0 条）。 |
| `MainActivity.kt`、`VideoTab.kt`、`RecommendedVideoItem.kt` | 修复视频播放页下方相关推荐卡片点击回调为空的问题，接入 `onNavigateToVideo` 跳转并按 `currentVideoId` 重建播放状态。 |
| `FavoriteStore.kt`（新增）、`CollectPresenter.kt`、`CollectTab.kt`、`VideoPresenter.kt`、`InteractionButtonsSection.kt` | 使用 `SharedPreferences("video_favorites")` 持久化收藏状态，打通播放页与「我的收藏」页面状态同步，避免退出重进后重置为静态素材列表。 |
| `CollectVideoItem.kt`、`VideoInfoSection.kt`、`VideoPlayerSharedSection.kt` | 修复收藏页卡片硬编码显示 `03:45` 的问题，改为展示每条视频的实际时长，并同步展示准确的总时长信息。 |

## 第二轮修复（2026-11-30）：系统返回键拦截（`BackHandler`）

### 修复背景
在人工复核 Bilibili 失败轨迹（如 `C4`、`D3` 等）时，发现当 Agent 触发 Android 系统返回键（`navigate_back`）时，虽然当前处于搜索页、搜索结果页、视频播放页、收藏页、历史记录页或设置子页，但 App 会直接结束 `MainActivity` 退回系统桌面，导致路径中断甚至在最近任务/桌面误切到其他应用。

### 具体改动
- `app/src/main/java/com/example/bilibili_sim/MainActivity.kt`：引入 Compose `androidx.activity.compose.BackHandler`，当任意子页面标志（`showVideoTab`、`showGameTab`、`showSearchTab`、`showCollectTab`、`showHistoryTab`、`showSettingTab`、`showMessageSettingTab`、`showPushSettingTab`、`showUpTab`、`showConcernTab`、`showVipTab`、`showPersonTab`、`showLoadTab`、`showAccountProfileTab`、`showUnderDevelopmentTab`）为激活状态时，拦截系统返回键并按与应用内返回按钮一致的层级回退，不再直接退出 App。

### 验证记录
- 确定性 GUI 验收：进入搜索页后执行系统 `Back`（`keyevent 4`），前台包名保持 `com.example.bilibili_sim` 并返回首页。
- 端到端回归：配合 M3A 与题面修复，Bilibili 原先失败的 8 道视频扩展题（`C1`/`C3`/`C4`/`D3`/`E3`/`F1`/`F3`/`F4`）在 Qwen4 Max 上达到 **8/8（100%）** 首次通过。

## 第三轮增强（2026-12-08）：激活「播放设置」二级页与推送/消息开关持久化

### 改动背景
- 设置页中已有「播放设置」入口但点击无响应（原 `SettingTab.kt` 走入 `TODO` 分支），导致无法像 YouTube 端一样在设置里配置全局画质与连播/循环偏好。
- 原 `PushSettingTab.kt` 每次进入都会硬编码将 `push_settings.json` 重置为 `{"chat_message": true}`，且除「聊天消息」与「消息提醒」外其余开关无本地持久化与 JSON 落盘。

### 具体改动
| 文件 | 改动内容 |
|---|---|
| `BiliSettingsStore.kt`（新增） | 基于 `SharedPreferences("bili_settings_store")` 持久化全部 8 个推送开关、2 个消息开关及 5 项播放偏好，并同步写出完整 `files/push_settings.json`、`files/message_settings.json`、`files/playback_settings.json`（保留原 `chat_message` / `message_reminder` 顶层字段兼容旧题）。 |
| `PlaybackSettingTab.kt`（新增） | 激活「播放设置」二级页，支持 Wi-Fi 默认画质、移动网络默认画质（自动/高画质/省流模式）、自动连播、单视频循环与定时关闭（不开启/15分钟/30分钟/60分钟）。 |
| `PushSettingTab.kt`、`MessageSettingTab.kt` | 接入 `BiliSettingsStore` 初始化与状态写回，不再退出重置或覆写 `chat_message = true`。 |
| `BilibiliAutoTestLogger.kt` | 新增 `PUSH_SWITCH_CHANGED`、`PLAYBACK_SETTINGS_PAGE_ENTERED`、`PLAYBACK_SETTING_CHANGED` 日志标签。 |
| `SettingTab.kt`、`MainActivity.kt` | 接入「播放设置」页面导航、系统返回键 `BackHandler` 与底部栏隐藏逻辑。 |
