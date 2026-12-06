# DeepSeek Platform Widget 📊

[English](#english) | [中文](#中文)

> Real-time DeepSeek API balance, usage, and cache hit rate — on your Android home screen

<img width="770" alt="screenshot" src="https://github.com/user-attachments/assets/5c60f054-412c-47bd-9581-7750d9c192fa" />
<img width="766" height="428" alt="image" src="https://github.com/user-attachments/assets/968dd095-80e8-4afb-8e36-dc7a74a58ddf" />

## English

### Features

- ✅ **Account login** — email + password → Bearer Token, no manual API key
- ✅ **Balance · Today Cost · Month Cost** — three-panel summary at a glance
- ✅ **Per-model + tool breakdown** — Flash / Pro / Tools toggle with Token, cache rate, cost, requests; the Tools page shows web search calls, parsed pages, TTS characters, ASR duration and today's tool cost
- ✅ **Granted balance included** — total balance = topped-up + granted (bonus) wallet
- ✅ **Cache hit rate** with color coding — 🟢 ≥90% · 🟡 ≥80% · 🔴 <80%
- ✅ **Timezone-aware stats** — configurable usage timezone (device / Beijing / UTC)
- ✅ **Cached display** — no flicker when switching apps or refreshing
- ✅ **Auto re-login** — 401 triggers silent token refresh
- ✅ **Auto-refresh every 30 min** — or tap to refresh instantly
- ✅ **Encrypted storage** — credentials in AES-256-GCM EncryptedSharedPreferences
- ✅ **GitHub Actions** — CI builds APK on every push

## Widget Areas & Interaction

| Area | Location | Action |
|------|----------|--------|
| **Summary** (Balance · Today · Month) | Upper half | **Tap → Refresh** |
| **Model / Tool Detail** (Token · Cache · Cost · Requests / Tool usage) | Lower half | **Tap → Toggle Flash / Pro / Tools** |

> The two areas are separated by a horizontal divider. Tap the top to pull fresh data from DeepSeek; tap the bottom to cycle through Flash → Pro → Tools. The Tools page shows: web search calls (次), parsed pages (页), today's tool cost (¥), TTS characters (字), ASR duration (s/m/h).

## Quick Start

1. **Download APK** from [Releases](https://github.com/MCwasd/deepseek-platform-widget/releases/latest) (or the latest CI artifact)
2. **Install** on Android 8.0+
3. **Long press** home → Add widget → **DeepSeek Dashboard**
4. **Login** with your DeepSeek platform email + password
5. Tap the widget and it's ready to go

## Data Sources

DeepSeek Platform API endpoints, all authenticated via account login Bearer Token:

| API | Returns |
|-----|---------|
| `POST /auth-api/v0/users/login` | Login → Bearer Token (email + password) |
| `GET /api/v0/users/get_user_summary` | Balance + available token estimation |
| `GET /api/v0/usage/by_api_key/amount?start=&end=&tz=` | Per-model token breakdown + `function_series` (calls/pages/characters/seconds) |
| `GET /api/v0/usage/by_api_key/cost?start=&end=&tz=` | Per-model and per-tool cost breakdown (currency blocks) |

Cache hit rate = `cache_hit / (cache_hit + cache_miss) × 100%`

> 📌 **2026-08 platform update**: usage endpoints migrated to `by_api_key` with `start/end/tz` params; `summary.monthly_costs` is deprecated — monthly cost/tokens are now computed from the new endpoints. API Keys are no longer accepted as Bearer on platform web APIs (use account login token). Pricing moved to peak/valley (Beijing 9:00-12:00, 14:00-18:00 peak; off-peak at half price) effective 2026-08-17.
>
> 📌 **2026-11 / 2026-12 updates**: platform added billable app APIs — Search/Fetch (¥5 per 1,000 calls; tool calls triggered inside model requests are free since 2026-11-18 12:00), file parsing/OCR (¥1.5 per 1,000 pages), TTS (¥3 per 10k chars, limited-time ¥1.5) and ASR (¥0.78/hour, limited-time ¥0.39). These appear in `functions` / `function_series` (unit = call/page/character/second). Models are now `deepseek-flash` (V4.1-Flash, vision included) and `deepseek-v4-pro`; the old Vision model was retired and merged into Flash. The widget clamps usage queries to past dates (≤31 days) to avoid the platform returning empty series.

## Tech Stack

- **Language:** Kotlin · **Min SDK:** 26 · **Target SDK:** 34
- **Widget:** AppWidgetProvider + WorkManager
- **HTTP:** OkHttp 4.12 · **JSON:** Gson
- **Auth:** Login → Bearer Token, auto-refresh on 401
- **Encryption:** AndroidX EncryptedSharedPreferences (AES-256-GCM)
- **Build:** Gradle 8.2 + AGP 8.2.0 · **CI:** GitHub Actions

## Build from Source

```bash
git clone https://github.com/MCwasd/deepseek-platform-widget.git
cd deepseek-platform-widget
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/
```

Debug keystore included (`debug.keystore`, alias `debug`, password `android`).

For release builds, add `keystore.properties` at project root:

```properties
storeFile=/path/to/release.keystore
storePassword=***
keyAlias=release
keyPassword=***
```

## Project Structure

```
├── app/
│   └── src/main/
│       ├── java/com/tiramisu/deepseekwidget/
│       │   ├── DeepSeekWidget.kt          # AppWidgetProvider + render
│       │   ├── DeepSeekApiClient.kt       # All Platform API calls (by_api_key endpoints)
│       │   ├── DeepSeekPricing.kt         # Official pricing parser (reserved, not enabled)
│       │   ├── DeepSeekData.kt            # WidgetDisplayData + ModelData + ToolSummary
│       │   ├── DeepSeekAccountManager.kt  # Login + token lifecycle
│       │   ├── DeepSeekWidgetConfig.kt    # Config activity (email+password + timezone)
│       │   └── WidgetUpdateWorker.kt      # WorkManager periodic update
│       └── res/
│           ├── layout/widget_layout.xml   # RemoteViews layout
│           ├── layout/config_layout.xml   # Login config UI
│           └── xml/widget_info.xml        # Widget metadata
├── build.gradle.kts
├── settings.gradle.kts
└── .github/workflows/build-apk.yml        # CI (GitHub Actions)
```

## Privacy

- Credentials stored **locally** (EncryptedSharedPreferences, AES-256-GCM)
- All API calls go **directly** to `platform.deepseek.com`
- **No** analytics, telemetry, or third-party servers

## License

MIT — see [LICENSE](LICENSE)

---

## 中文

### 功能介绍

- ✅ **账号登录** — 邮箱 + 密码获取 Bearer Token，无需手动填写 API Key
- ✅ **三栏总览** — 余额 / 今日花费 / 本月累计
- ✅ **模型 + 工具详析** — Flash / Pro / Tools 三态切换，显示 Token、缓存率、花费、请求数；Tools 页显示网页搜索次数、文件解析页数、语音合成字数、语音识别时长与今日工具开销
- ✅ **余额含赠送** — 总余额 = 充值余额 + 赠送余额
- ✅ **缓存命中率颜色** — ≥90% 绿 · ≥80% 黄 · <80% 红
- ✅ **时区设置** — 配置页可选设备/北京/UTC，影响今日/本月统计边界
- ✅ **缓存显示** — 切应用不闪，刷新失败保留上次数据
- ✅ **自动重登** — 401 过期自动用缓存密码重新登录
- ✅ **每 30 分钟自动刷新** — 也可点击手动刷新
- ✅ **AES-256-GCM 加密存储** — 账号密码仅存手机本地
- ✅ **CI 自动构建** — 推送即自动编译 APK

## 交互区域说明

| 区域 | 位置 | 操作 |
|------|------|------|
| **上半区** — 余额 / 今日 / 本月 | 分割线以上 | **点击 → 刷新数据** |
| **下半区** — Token / 缓存率 / 开销 / 请求 / 工具 | 分割线以下 | **点击 → Flash / Pro / Tools 循环切换** |

> Tool 页依次显示：网页搜索（次）、文件解析（页）、今日开销（¥）、语音合成（字）、语音识别（s/m/h）。

## 快速开始

1. 从 [Releases](https://github.com/MCwasd/deepseek-platform-widget/releases/latest) 下载 APK（或使用最新 CI Artifact）
2. 安装到 Android 8.0+ 手机
3. 长按桌面 → 小组件 → **DeepSeek 仪表盘**
4. 输入 DeepSeek 平台邮箱 + 密码登录
5. 点击小组件即可使用

## 数据来源

DeepSeek 平台接口，均通过账号登录 Bearer Token 认证：

| 接口 | 获取数据 |
|------|---------|
| `auth-api/v0/users/login` | 登录获取 Bearer Token（邮箱+密码） |
| `api/v0/users/get_user_summary` | 余额、可用 Token 估算 |
| `api/v0/usage/by_api_key/amount?start=&end=&tz=` | 按模型拆分 Token 明细 + `function_series`（次/页/字/秒） |
| `api/v0/usage/by_api_key/cost?start=&end=&tz=` | 按模型、按工具拆分费用（多币种分组） |

> 📌 **2026-08 平台更新**：用量接口迁移到 `by_api_key`（`start/end/tz` 参数），`summary.monthly_costs` 已弃用——本月费用/Token 由新接口自行汇总；平台 web 接口不再接受 API Key 作 Bearer（需账号登录 Token）。2026-08-17 起实施峰谷定价（北京时间周一至周五 9:00-12:00、14:00-18:00 高峰，其余为闲时，闲时半价）。
>
> 📌 **2026-11 / 2026-12 平台更新**：新增计费项 Search/Fetch（¥5/千次，2026-11-18 12:00 起模型内触发的工具调用免费）、文件解析/OCR（¥1.5/千页）、TTS（¥3/万字符，限时 ¥1.5）、ASR（¥0.78/小时，限时 ¥0.39）。这些数据在 `functions` / `function_series`（unit = call/page/character/second）。模型现为 `deepseek-flash`（V4.1-Flash，含视觉）与 `deepseek-v4-pro`，旧 Vision 模型已下线并入 Flash。用量查询已限制在过去 ≤31 天，避免平台返回空 series。

## 自行编译

```bash
git clone https://github.com/MCwasd/deepseek-platform-widget.git
cd deepseek-platform-widget
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/
```

## 隐私说明

密码加密存手机，请求直连 DeepSeek 服务器，无任何第三方中转。

## 许可证

MIT
