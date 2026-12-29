<!-- =============================================================================
HYDRA-UMC-WATCH - Wear OS companion: status cards, haptic alerts and a voice relay
Copyright (C) JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
GPL-3.0-or-later - see LICENSE
============================================================================= -->

<p align="center">
  <img src="images/HYDRA_UMC_BANNER.svg" alt="HYDRA-UMC-WATCH banner" width="100%">
</p>

# ⌚ HYDRA-UMC-WATCH

<p align="center"><a href="README.md">🇺🇸 English</a> | <a href="README_spa.md">🇪🇸 Español</a> | <a href="README_fra.md">🇫🇷 Français</a> | <a href="README_ita.md">🇮🇹 Italiano</a> | <a href="README_deu.md">🇩🇪 Deutsch</a> | 🇨🇳 <b>简体中文</b> | <a href="README_jpn.md">🇯🇵 日本語</a> | <a href="README_por.md">🇵🇹 Português</a></p>

### ⌚ Wear OS 伴侣应用:状态卡片、触觉提醒和语音中继(没有无线 E-STOP)

<p align="center">
  <img src="https://img.shields.io/badge/License-GPL%203.0--or--later-blue.svg" alt="GPL 3.0 or later">
  <img src="https://img.shields.io/badge/Platform-Wear%20OS-4285F4.svg" alt="Platform">
  <img src="https://img.shields.io/badge/Feature-Voice%20%26%20haptics-blue.svg" alt="Feature">
  <img src="https://img.shields.io/badge/Tests-224%20passing-2ea44f.svg" alt="Tests">
  <img src="https://img.shields.io/badge/Version-0.3.9-0f6cbd.svg" alt="Version">
  <img src="https://img.shields.io/badge/Maturity-functional-0F6CBD.svg" alt="Maturity">
</p>

---

> **安全与安防现状:**本生态系统不是经认证的安全系统。目前尚无硬件 E-STOP 通路,没有由固件强制执行的限位或联锁;运动指令仅在一台 3D 打印机和一台贴片机上驱动过真实机器(未在 CNC 或激光机上),这里的任何停止都不是安全功能;固件映像使用 CRC-32 和 Ed25519 签名校验,发布构建会拒绝已公开的开发密钥(中继之后的 URTC 引导程序不再使用共享密钥:主板用公钥表校验 Ed25519 记录,扩展板只有在主板确认了该确切映像之后才会安装它);TLS 与双向 TLS 均为可选项,默认关闭;自制电路板尚未组装或测试。在依赖此处任何说法来保障人身安全之前,请先阅读[安全基线](https://github.com/JuanenRac/HYDRA-UMC-DOCS/blob/main/docs/SECURITY_BASELINE.md)和[威胁模型](https://github.com/JuanenRac/HYDRA-UMC-DOCS/blob/main/docs/THREAT_MODEL.md)。

---

## 📋 速览

| | |
|---|---|
| 版本 | `0.3.9` |
| 成熟度 | 可用 |
| 测试 | 224 (`./gradlew testDebugUnitTest`) |
| 技术栈 | Kotlin / Wear OS |
| 目标 | Wear OS 手表（与手机配对） |
| 真实硬件 | 仅模拟：使用模拟器、替身或仿真测试；此版本没有在真实硬件上运行的记录 |

**跳转：** [概述](#-概述) · [架构](#-架构) · [安全与防护](#-安全与防护) · [快速开始](#-快速开始) · [测试](#-测试) · [仓库结构](#-仓库结构) · [相关项目](#-相关项目)

## 🚦 项目状态

每一行是本仓库的一个部分，灯号表示它今天做到了哪一步。内容依据仓库能够展示的证据（测试、构建、运行），而不是计划。

🟢 已完成并验证 · 🟡 可用，有已知限制 · 🟠 部分完成或尚未验证 · 🔴 未完成或不可用

| 领域 | 状态 | 在这里的含义 |
|---|---|---|
| 软件 | 🟡 | 主要用途可用；本 README 中的诚实性检查列出了仍然缺少的内容 |
| 测试 | 🟢 | 224 项自动测试，每次变更都会运行 |
| 真实硬件 | 🟠 | 仅模拟：使用模拟器、替身或仿真测试；此版本没有在真实硬件上运行的记录 |
| 接口与协议 | 🟡 | 提供的路由或消息已有文档，并用客户端测试过；尚未被所有客户端使用 |
| 集成 | 🟠 | 其消息和路由已对照 SDK 的共享契约检查；尚未与真实设备一起运行 |
| 安全性 | 🟡 | 访问控制、输入限制或签名已实现并在计算机上测试；项目之外无人审查过 |
| 部署 | 🟠 | 每个发布版本都会发布已签名的 APK；此版本没有在手机或手表上安装的记录 |
| 更新 | 🟠 | 通过安装发布版本的已签名 APK 来更新；在设备上更新已安装应用没有记录 |
| 停止与安全 | 🟠 | 停止路径及其限制已实现并用模拟器测试；从未在真实机器上运行，这也不是经过认证的安全系统 |
| 语言与无障碍 | 🟡 | 界面及其帮助有八种语言；键盘和屏幕阅读器的使用尚未测试 |
| 文档 | 🟢 | 八种语言的 README，每次变更都会与清单核对 |

## 🎯 概述

**HYDRA-UMC-WATCH** 是面向工厂操作员的腕上伴侣。它在手腕上显示一目了然的状态和警报信息,并通过配对手机中继简短的语音交互。它不是安全设备:没有无线 E-STOP,也尚未在实体手表上运行过。

它是一款独立的 Wear OS 应用（Kotlin + Jetpack Compose for Wear），复用
与兄弟仓库 HYDRA-UMC-ANDROID-CONTROL 相同的 Gradle/Kotlin 工具链，而非
另起炉灶。

### 关键特性：
* ✅ **真实 v0 —— 触觉模式与同步协议：** `haptics/HapticPatterns.kt` 为每种告警严重程度（严重/警告/信息）定义了一个真实且各不相同的振动模式；`protocol/SyncMessage.kt` 定义并（反）序列化了下方 SERVER<->WATCH 同步流程中 `EStopCommand`/`Alert` 消息的真实结构。两者都是纯 Kotlin 代码，可测试——运行或测试都不需要手表硬件、模拟器，或者打开的 WebSocket。
* 🛑 **物理 E-STOP：手表只负责确认和提醒（已决定）** —— 手表没有自己的停止按钮，也从不自行停止任何设备。当 SERVER 报告物理 E-STOP 已被按下时，手表以带有专属振动的严重警报显示。`EStopCommand` 消息仍只是一个无人发送的协议类型：应用会解析它并忽略它。
* 📳 **触觉告警** —— 针对不同告警类型（严重、警告、信息）的差异化振动模式，通过 Android 真实的 `Vibrator`/`VibratorManager` 服务播放。*（已实现——`haptics/HapticAlertPlayer.kt`；与本应用其余部分一样，尚未在真实 Wear OS 设备上验证。）*
* 🎙️ **语音** —— 按住说话：明确请求 `RECORD_AUDIO` 权限、使用系统语音识别 intent（`RecognizerIntent`）进行转录、将转录内容作为受限的 `voice_turn` 同步消息中继给 HYDRA-UMC-ANDROID-CONTROL，并在手表上通过本地 `TextToSpeech` 回复。*（已实现——`MainActivity.kt`；语音绝不能直接操控机器人，见下文架构部分，完整的端到端消息流程和安全边界见 [docs/VOICE_AI_PROTOCOL.md](docs/VOICE_AI_PROTOCOL.md)。）*
* ⌚ **一目了然的状态：** **刷新状态**按钮通过已配对的 Data Layer 向 HYDRA-UMC-ANDROID-CONTROL 中继一个受限的状态请求；返回的 `system_status` 卡片在过时后会显示"最后已知——可能已过时"的提示。*（已实现——`MainActivity.kt`/`WatchRelayTransport.requestSystemStatus()`；通过手机中继按需拉取，而非手表到服务器的直接推送套接字，且尚未在真实 Wear OS 设备上验证。）*
* 📊 **服务器安全状态（只读）：** 配对的手机可以发送服务器安全选项及其连接历史所显示的内容（取值降低了防护的选项、由环境固定的选项、活跃客户端和登录失败）。手表以自己的语言显示；它无法更改任何内容，也不会播报或振动。参见 `docs/SERVER_SECURITY_STATUS.md`。 点击“服务器安全”按钮即可向配对手机请求。
* 🔐 **JWT Auth** 与 HYDRA-UMC-SERVER 基于 JWT 的配对。*（计划中。）*
* ✅ **独立的 Wear OS 工具链** —— 一个真实的 Gradle/Kotlin/Compose-for-Wear 应用，能够构建出可用的调试 APK。*（已实现——见下方"构建与发布"）*
* 🔁 **中继重连策略** —— `transport/RelayRetryPolicy.kt` 是一个真实的、纯粹的指数退避策略，用于处理失败的中继发送（例如尚未配对手机的情况），并设有一个有上限的最大延迟；一旦屏幕关闭，任何待处理的重试都会被立即取消，绝不会针对已销毁的 Activity 触发。*（已实现）*
* 🧭 **经 companion 验证的节点选择** —— `WatchRelayTransport` 现在通过真实的 `CapabilityClient` 查询发送（`hydra_umc_phone_companion`，在 HYDRA-UMC-ANDROID-CONTROL 自身的 `res/values/wear.xml` 中声明），而不再是 `connectedNodes.firstOrNull()`——一个未安装 companion 应用的已连接节点绝不会被意外选中；当有多个符合条件的节点时，会优先选择就近（可直接通过蓝牙访问）的节点，而非经云端中转的节点。*（已实现 —— `pickCompanionNode()`）*
* 🗂️ **最后已知状态缓存** —— `transport/LastKnownStateCache.kt` 会跟踪最后一次中继的状态/告警的真实过时程度，确保旧数据永远不会被当作最新数据显示。*（已实现）*
* 📥 **中继收件箱** — `transport/RelayInbox.kt`:在 Wear OS 上,手腕一放下屏幕就会被销毁,此时到达的回复没有接收者而丢失。监听服务现在会保留最新的消息(最多 8 条,不超过 10 分钟),屏幕重新创建时显示它们,不朗读也不振动。 *(已实现;未在真实手表上试过)*
* 🔔 **保留最后状态、环境屏幕与通知** — `transport/LastRelayStore.kt` 在手表上保存最后一条回复或状态及其到达时间；稍后创建的屏幕会按与实时数据相同的规则把它标为“最后已知状态 - 可能已过时”，并且在再次收到手机的消息之前语音按钮保持禁用。没有屏幕时到达的消息还会显示为通知（`transport/RelayNotifier.kt`：回复总是通知，状态仅在不是正常时通知，并且仅在操作员于 Wear OS 4 及更高版本允许通知后，权限只询问一次）。手表处于环境模式时，屏幕只绘制最后状态、是否已过时以及时间，没有按钮。*（已实现；未在真实手表上试过。下一条中的磁贴读取同一保存状态。）*
* 🚨 **手机推送的警报** —— 手机通过 `/hydra-umc/alert/v1` 转发 `alert`；手表校验后按严重程度振动，超过 `alerts.stale_after_s` 后标记为已过时再显示。严重警报还会成为一条直到被打开才消失的通知（`transport/AlertPolicy.kt`、`transport/AlertNotifier.kt`）；警告仅在没有屏幕时通知；提示从不通知。在 `app/src/main/assets/watch.cfg` 中用 `alerts.enabled` 开启。*（已实现，并在普通 JVM 上检查；手机端的发送方和服务器的事件尚未编写；未在真实手表上试过。）*
* 🫀 **操作员在岗（死人开关），默认关闭** —— 设置 `presence.enabled = true` 后，一个按钮启动前台服务，每 `presence.interval_s` 秒发送一次编号递增的 `presence_heartbeat`；操作员主动结束时再发一次状态为 `left` 的心跳（`transport/PresenceHeartbeatPolicy.kt`、`transport/PresenceHeartbeatService.kt`）。心跳丢失后做什么（减速、暂停）由服务器决定，绝不由手表决定。*（手表端已实现，手机上的可选转发和服务器的可选规则也已实现，两者默认关闭；未在真实手表上试过。）*
* ✌️ **语音指令的两步确认，默认关闭** —— 设置 `confirm.enabled = true` 后，要求确认并带有令牌的回复会显示为按钮：第一次点按进入待确认，第二次（不早于 `confirm.min_gap_ms`，不晚于 `confirm.second_tap_window_s`）只发送一次 `voice_confirm`，不重试（`transport/TwoStepConfirmation.kt`）。令牌只存在于屏幕的内存中，最长 `confirm.max_validity_s`，绝不保存。手机必须有会话和机器人的预约，否则什么都不会发生。*（手表一侧已实现；手机和服务器中的确认转发尚未编写。）*
* 🕘 **显示运行中机器人或警报的表盘组件** —— `complication/RobotsComplicationService.kt` 在表盘上显示运行中的机器人数量，警报期间显示 `!`，最后状态超过 `complication.stale_after_s` 时显示 `?`；手机没有提供的数字它绝不会编造（状态中的 `robotsRunning` 与 `alarmActive`）。*（已实现；手机应用会随其转发的状态一并发送这两个字段；未在真实手表上试过。）*
* 🧩 **显示最后状态的磁贴** — `tile/RobotsTileService.kt` 根据手表上保存的状态绘制与表盘复杂功能相同的摘要（运行中的机器人数、报警时显示 `!`、状态超过 `complication.stale_after_s` 时显示 `?`、手机尚未提供时显示 `-`），收到新状态时会重新绘制，点按只会打开应用；可在 `watch.cfg` 中用 `tile.enabled` 关闭。*（已实现；已在工作流的手动构建运行中构建；未在真实手表上试过。）*
* 🌐 **8 语言界面：** `app/src/main/res/values-xx/strings.xml` 涵盖英语、西班牙语、法语、德语、意大利语、日语、中文和葡萄牙语，并根据手表的系统语言自动选择；`LocalizedStringsTest` 会检查每个语言文件的键和格式占位符与英语完全一致，因此缺失的字符串或损坏的占位符会让构建失败，而不是出现在手腕上。*（已实现）*

## 🧩 在 HYDRA-UMC 中的角色

**HYDRA-UMC-WATCH** 是 HYDRA-UMC 控制应用的 Wear OS 配套应用：它显示最后已知的系统状态及其时效，为每个警报级别播放不同的振动，并通过配对的手机转发语音请求。它不保存任何服务器凭据，也不提供无线紧急停止。

> **平台：** 本 README 中的 CM5 指的是目前正在运行的试验台；HYDRA-UMC 的目标平台是 NVIDIA Jetson Orin NX 16 GB，这是尚未制造或测试的设计。

## 🏛️ 架构

<p align="center">
  <img src="images/architecture.svg" alt="HYDRA-UMC-WATCH architecture" width="100%">
</p>

<details>
<summary>图表的文本版本（Mermaid）</summary>

```mermaid
flowchart LR
    SERVER["HYDRA-UMC-SERVER"] --> WS["WebSocket Sync"]
    WS --> WATCH["HYDRA-UMC-WATCH"]
    SERVER -- 物理 E-STOP 已按下 --> WATCH
    SERVER -- Critical Alert --> WATCH
    WATCH -- Haptic Feedback --> OPERATOR["Plant Operator"]
```

</details>

### 可穿戴同步流程

*这是与 Server 建立直接 WebSocket 之后的目标架构。今天真实且经过测试的
路径是通过已配对的手机中继：Watch -> Data Layer -> HYDRA-UMC-ANDROID-CONTROL
-> 已认证的 HYDRA-UMC-SERVER/Voice UI，再返回——参见下方架构部分，以及
该真实端到端流程的 [docs/VOICE_AI_PROTOCOL.md](docs/VOICE_AI_PROTOCOL.md)。
手表本身从不持有 Server 凭据；手表到服务器的直接 WebSocket 仍是受硬件限制的未来工作。手表从不自行停止任何设备，只确认或提示物理 E-STOP。*

### 架构与设计决策

* **为何这是一款独立的 Wear OS 应用，而非手机应用的一项功能。** 手表运行在自己独立的操作系统进程上——它不能只是 HYDRA-UMC-ANDROID-CONTROL 的一种 UI 模式，它需要自己的清单文件、自己的构建，以及自己的（约束条件严格得多的）UI，用于一目了然的状态显示。
* **为何 `minSdk 30`（Wear OS 3）低于手机应用自身的 minSdk。** 这是刻意针对当前 Wear OS 3+ 硬件世代，而非旧款 Wear OS 2 设备——与支持较旧手机的 HYDRA-UMC-ANDROID-CONTROL 不同，一款配套手表应用需要支持的现实硬件基础要窄得多。
* **为何触觉模式与同步协议先于 WebSocket 连接落地。** 定义双方必须一致的振动波形和消息结构，是真正的纯 Kotlin 工作——编写和测试都不需要打开的套接字、已配对的服务器，或者物理手表。真正打开那条连接是下一步。
* **为何重连策略和最后已知状态缓存是各自独立的纯模块，而非内嵌在 `WatchRelayTransport` 中。** 两者都是真实的、解耦的 Kotlin 类（`RelayRetryPolicy`、`LastKnownStateCache`），可以在普通 JVM 上测试，无需手表、模拟器或已配对的手机——这与 `HapticPatterns.kt`/`SyncMessage.kt` 已经确立的标准相同。`WatchRelayTransport` 本身仍然是那个精简的、必然依赖 Android 的部分，实际负责调度重试或记录接收到的消息，而不是底层策略运算逻辑所在之处。
* **为何过时的缓存状态会被标记，而不是被隐藏。** 完全隐藏旧状态会导致手表表盘在手机连接不稳定——真正的风险时刻——时恰好一片空白。清晰地标记为"最后已知——可能已过时"能让操作员保持知情，同时不会让几分钟前的读数被误当作实时数据。
* **这如何融入生态系统的其余部分。** 与 HYDRA-UMC-ANDROID-CONTROL 和 HYDRA-UMC-IOS-CONTROL 配对，作为一目了然的手腕端配套设备——它不是取代二者中的任何一个，而是一个快速状态查看 的界面。

### 不依赖 Google Play 的更新方式

本项目不通过 Google Play 分发。可重复的更新路径是通过 ADB 安装 GitHub
Release 的 APK：

```bash
# 在项目根目录下，手表已配对且已开启 Wireless debugging
update-from-github.bat    # Windows
./update-from-github.sh   # Linux / macOS / WSL
```

该脚本会读取 GitHub 上的 `releases/latest`，要求使用稳定的
`vMAJOR.MINOR.PATCH` 标签，检查已安装的版本，请求操作员明确确认，然后
下载并调用 `adb install -r`。它绝不会触碰仓库版本号、清单文件或
`CHANGELOG.md`。对于没有可用 ADB 路径的设备，也记录了一种手动的、尽力
而为的安装方式（直接在手表上用包安装器打开下载的 APK）。完整流程、
发布 APK 的必需命名，以及发布签名配置，参见
[docs/GITHUB_ADB_UPDATES.md](docs/GITHUB_ADB_UPDATES.md)。

一旦配套版本状态消息接通，`HYDRA-UMC-ANDROID-CONTROL` 就可以告知操作员
存在新的手表版本——这仅仅是信息性的，绝不能在手表本身上安装任何东西。
该消息结构参见
[docs/COMPANION_VERSION_PROTOCOL.md](docs/COMPANION_VERSION_PROTOCOL.md)。

## 🖼️ 屏幕截图

在测试台上使用虚构的示例数据截取，背后没有真实的安装。

<p align="center">
  <img src="images/screenshots/home.png" alt="首屏" width="100%">
</p>

<p align="center"><em>应用在 Wear OS 模拟器上的首屏，尚未与服务器配对。</em></p>

## 🔒 安全与防护

| 威胁 | 防御 | 位置 |
|---|---|---|
| 其他应用或陌生人的手机向手表发送消息 | 中继使用 Wear OS 数据层，它只在包名和签名证书相同的 APK 之间传输；目标通过能力查询选择，从不猜测已连接的节点 | `WatchRelayTransport.kt` |
| 被盗或丢失的手表获得服务器访问权 | 手表从不持有服务器凭据：由配对手机上的应用完成认证，手表只转发有界的协议消息 | `SyncMessage.kt`, `docs/VOICE_AI_PROTOCOL.md` |
| 在手机不在范围内时提供、随后失败的操作 | 手机配套应用没有最近的消息时，经由它的操作会被隐藏；刷新从不受限，因为这正是获取心跳的方式；旧状态会标明为旧，而不是隐藏 | `CriticalActionGate.kt`, `LastKnownStateCache.kt` |

**它绝不做的事：** 充当紧急停止。无线急停按钮和直连服务器是需要硬件的后续工作。

## 🚀 快速开始

需要带有随附 Gradle 包装器可接受的 JDK 的 Android SDK，以及运行 Wear OS 3 或更高版本的手表或模拟器。

```bash
./build.sh               # Linux, macOS (build.bat on Windows)
./run.sh                 # installs the debug app on the connected watch and starts it
./update-from-github.sh  # installs the newest release by ADB, without Google Play
```

## 🧪 测试

运行 `./gradlew testDebugUnitTest` 会执行 224 个自动测试。 不需要硬件，也不需要这台机器以外的任何东西。

CI 运行 `HYDRA_UMC_CI=1 python tools/ci_validate.py`，检查清单、文档、八个 README 和图片。

## 🏗️ 构建与发布

需要 JDK 21、Android SDK（`local.properties` → `sdk.dir`，已被
gitignore——请指向你自己的 SDK 安装路径），以及用于 `run` 的 Wear OS
设备或模拟器。

```bash
# Linux/macOS
chmod +x gradlew   # 仅需一次
./build.sh
./run.sh            # 需要连接的 Wear OS 设备/模拟器

# Windows
build.bat
run.bat
```

`build` 绝不会更改版本号（只有 `python tools/hydra_project_tool.py bump` 会提升它），运行真实的 JUnit 测试套件（`haptics`、`protocol`、`transport`），并将
调试版 APK 编译到 `app/build/outputs/apk/debug/app-debug.apk`——全部在
一次 Gradle 调用中完成（脚本仍会传入 `-PhydraUmcReadOnly=true`，但它已不再起作用：
Gradle 构建从不更改版本号）。
`run` 通过 `gradlew installDebug` 安装该 APK，并使用 `adb`
启动 `MainActivity`。

真实示例——这两个版本递增脚本由显式的 `bump` 命令运行，也可以独立运行（运行时会修改版本文件）：

```bash
python3 bump_manifest_version.py   # 例如 "HYDRA-UMC version: v0.1.2 -> v0.1.3"
python3 bump_version_code.py       # 例如 "versionCode: 12 -> 13"
```

## 📂 仓库结构

<p align="center">
  <img src="images/repository-structure.svg" alt="Repository structure of HYDRA-UMC-WATCH" width="100%">
</p>

<details>
<summary>目录树的文本版本</summary>

```text
HYDRA-UMC-WATCH/
├── tools/                                源代码
│   ├── build_test.py                     不产生变更的 CI 检查：契约验证 + assembleDebug
│   ├── ci_validate.py                    CI 使用的清单/CHANGELOG/文档校验
│   ├── verify_paired_relay_contract.py   Watch<->Android Control 之间 Data Layer 安全边界的静态检查
│   ├── _doc_policy.py                    家族共享的文档规则 (HYDRA-UMC-SDK 的副本,保持同步)
│   ├── _readme_parity.py                 检查八个 README 结构一致 (HYDRA-UMC-SDK 的副本,保持同步)
│   ├── hydra_project_tool.py             每个仓库相同的命令: validate、test、ci、version、status、bump
│   └── extra_build_steps.py              除共享构建测试外,本仓库自己的构建步骤 (自带的单元测试)
├── app/
├── gradle/
├── docs/                                 文档与安全协议
├── images/                               README 横幅和截图
├── .github/                              CI 工作流和 Issue 模板
├── build.gradle.kts                      根 Gradle 构建
├── settings.gradle.kts                   模块接入
├── gradlew / gradlew.bat                 Gradle wrapper 启动器
├── hydra-umc.project.json                生态系统清单（版本、构建/健康元数据）
├── keystore.properties.example           已被 gitignore 的发布签名配置模板
├── bump_manifest_version.py              同时递增 major/minor/patch 和清单文件
├── bump_version_code.py                  Android versionCode 计数器递增（仅由显式 `bump` 命令运行）
├── build.sh / build.bat                  验证并构建（构建不会更改版本）
├── build-test.sh / build-test.bat        tools/build_test.py 的不产生变更的包装脚本
├── run.sh / run.bat                      真实运行：gradlew installDebug + adb launch
├── CHANGELOG.md                          每个版本的变更
├── test.sh                               运行测试
├── update-from-github.bat                通过 ADB 安装最新版本
└── update-from-github.sh                 通过 ADB 安装最新版本
```

</details>

## 🗺️ 路线图与已知限制

**当前已知限制**

**今天的真实进展：** 已通过 Android `Vibrator` 服务播放本地告警，已实现显式
麦克风权限与系统语音识别、可见转写和本地文字转语音；还具有经过测试的
`voice_turn`、`assistant_reply`、`system_status`、`EStopCommand`、`Alert`
及配套版本状态等类型化消息。官方 Wear OS Data Layer 通过 HYDRA-UMC-ANDROID-CONTROL
将受限语音请求和状态卡请求转发到已认证的 Server 与 Voice UI。

**集成边界：** 已配对 Android 应用保留加密的 Server JWT；Server 保留 Voice UI 令牌。
Data Layer 要求两端 APK 使用相同包名和签名证书。语音绝不能直接驱动机器人；涉及运动的回复必须要求确认，物理 E-STOP 保持独立。

**仍待完成：** 在真实 Wear OS 设备上验证配对、无线传输、麦克风/扬声器和端到端状态；实时 CM5 遥测仍是受硬件限制的独立工作。

## 🌍 语言

本 README 和仓库文档提供八种语言：英语、西班牙语、德语、法语、意大利语、日语、中文和葡萄牙语（葡萄牙）。它们同时编写，并由 CI 检查八个文件拥有相同的章节和相同的链接。

## 🔗 相关项目

本项目是同一作者(JuanenRac / Electro Hobby 3D)打造的 HYDRA-UMC 机器人生态系统的一部分。值得了解,因为某个请求实际上可能是关于这些项目之一,而非本仓库本身。

**直接相关**
- **[HYDRA-UMC-ANDROID-CONTROL](https://github.com/JuanenRac/HYDRA-UMC-ANDROID-CONTROL)** — 具有生物识别登录和配对 Wear OS 伴侣应用的原生 Android 控制应用 —— 本可穿戴设备配对的伴侣应用。
- **[HYDRA-UMC-IOS-CONTROL](https://github.com/JuanenRac/HYDRA-UMC-IOS-CONTROL)** — 具有实时 WebSocket 同步的 iOS/iPadOS 控制应用(SwiftUI) —— 本可穿戴设备配对的伴侣应用。
- **[HYDRA-UMC-VOICE-UI](https://github.com/JuanenRac/HYDRA-UMC-VOICE-UI)** — 具备受限、需确认的 Watch 中继的真实语音前端(VAD + 意图解析) —— 发送本可穿戴设备以触觉提醒形式呈现的 voice_turn 消息。

**生态系统中的其他项目**

*核心硬件与平台*
- **[HYDRA-UMC](https://github.com/JuanenRac/HYDRA-UMC)** — 机器人手臂主板设计——NVIDIA Jetson Orin NX 主机 + 双核 STM32H757(CM5 保留为试验台),目标是通过 CAN-OTA/SPI-OTA 协调最多 8 条工具臂(固件处于早期阶段,尚无已组装的电路板)。
- **[HYDRA-UMC-OS](https://github.com/JuanenRac/HYDRA-UMC-OS)** — 面向 CM5 的可复现 Raspberry Pi OS 产品层——只读代理、经过验证的配置/配置文件、WiFi 首次配网。
- **[HYDRA-UMC-SDK](https://github.com/JuanenRac/HYDRA-UMC-SDK)** — 每个桥接都据此校验自身指令的共享 JSON-Schema 契约与软件作业门限边界(并非经认证的安全功能)。
- **[HYDRA-UMC-CONNECTOR-HUB](https://github.com/JuanenRac/HYDRA-UMC-CONNECTOR-HUB)** — 面向外部机器连接器的声明式适配器清单注册与校验工具；把 SDK 自身的契约理念扩展到外部机器，而不取代工业网关类项目。

*核心后端与客户端*
- **[HYDRA-UMC-SERVER](https://github.com/JuanenRac/HYDRA-UMC-SERVER)** — 每个控制客户端真正通信的真实无头后端(REST/WebSocket)。
- **[HYDRA-UMC-STUDIO](https://github.com/JuanenRac/HYDRA-UMC-STUDIO)** — 具有实时多机器人 3D 可视化的网页控制面板。
- **[HYDRA-UMC-SUITE](https://github.com/JuanenRac/HYDRA-UMC-SUITE)** — 面向多台服务器的桌面(PySide6)集群指挥中心，打包为独立可执行文件。
- **[HYDRA-UMC-DSI](https://github.com/JuanenRac/HYDRA-UMC-DSI)** — 面向机载 7 英寸 DSI 触摸屏的原生触控界面，直接嵌入 CM5 本体。
- **[HYDRA-UMC-EDITOR-URDF](https://github.com/JuanenRac/HYDRA-UMC-EDITOR-URDF)** — 将完成的模型推送到 STUDIO 自身目录的桌面版图形化 URDF 创建/编辑工具。
- **[HYDRA-UMC-EDITOR-STL](https://github.com/JuanenRac/HYDRA-UMC-EDITOR-STL)** — 桌面 STL 模型编辑器，在 HYDRA-UMC-EDITOR-URDF 编辑的同一模型目录中变换/替换/移除/添加真实部件。
- **[HYDRA-UMC-BRIDGE-AMR](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-AMR)** — 通过 VDA 5050 MQTT 发布者为 AGV/AMR 车队提供的协调边界(仅针对仿真车队测试)。
- **[HYDRA-UMC-BRIDGE-CNC](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-CNC)** — 具备 GRBL 状态/控制字节访问能力的高层 CNC 单元协调器(仅针对模拟器测试)。
- **[HYDRA-UMC-BRIDGE-DROIDS](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-DROIDS)** — 面向足式/人形机器人的协调边界,带有 Boston Dynamics Spot 指令发送器(仅针对模拟器测试)。
- **[HYDRA-UMC-BRIDGE-LASER](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-LASER)** — 读取 3 路钥匙/外壳/联锁 GPIO 信号的激光单元协调器(仅针对模拟芯片测试;无法使激光器上膛或发射)。
- **[HYDRA-UMC-BRIDGE-OPENPNP](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-OPENPNP)** — 面向 OpenPnP 贴片机板级流程的安全高层协调器。
- **[HYDRA-UMC-BRIDGE-PRINTER3D](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-PRINTER3D)** — 面向 Moonraker/Klipper 3D 打印机的安全协调边界，具备真实的受控作业指令。
- **[HYDRA-UMC-BRIDGE-ROS2](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-ROS2)** — 带有惰性导入 rclpy ROS 2 传输层的协调器(尚未在 ROS 2 环境中运行)。
- **[HYDRA-UMC-BRIDGE-UAV](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-UAV)** — 面向搭载摄像头的无人机的协调边界,带有 MAVLink 指令发送器(仅针对模拟器测试)。

*URTC 工具平台*
- **[URTC](https://github.com/JuanenRac/URTC)** — 面向实体 Universal Robot Tool Controller 板卡的固件，通过 CAN 总线支持 25 种以上工具配置。
- **[URTC-FLASHER](https://github.com/JuanenRac/URTC-FLASHER)** — 面向 URTC 板卡的桌面图形烧录工具，支持 CAN-OTA 以及全芯片 SWD/JTAG。
- **[URTC-TESTER](https://github.com/JuanenRac/URTC-TESTER)** — 面向 URTC 板卡的桌面实时 CAN 总线诊断工具，每种工具配置对应一个面板。
- **[URTC-WEB-STUDIO](https://github.com/JuanenRac/URTC-WEB-STUDIO)** — 通过 Web Serial API 实现的浏览器版 URTC-TESTER 替代方案，无需本地安装。
- **[URTC-GATEWAY](https://github.com/JuanenRac/URTC-GATEWAY)** — URTC CAN 总线前的网关：允许的标识符列表、速率限制和会话密钥；软件已在计算机上测试，尚未在真实总线上测试。

*视觉 AI 节点(Hailo-8)*
- **[HYDRA-UMC-VISION-NODE](https://github.com/JuanenRac/HYDRA-UMC-VISION-NODE)** — 面向 Hailo-8 视觉流水线的集成中枢，具备逐阶段的真实硬件就绪检测。
- **[HYDRA-UMC-DETECTION-HEF](https://github.com/JuanenRac/HYDRA-UMC-DETECTION-HEF)** — 具备 Hailo 架构/校验和安全加载验证的真实编译模型注册表。
- **[HYDRA-UMC-VISION-STREAMER](https://github.com/JuanenRac/HYDRA-UMC-VISION-STREAMER)** — 具备真实 HailoRT 集成边界的真实 GStreamer 流水线 + MediaMTX 配置生成器。
- **[HYDRA-UMC-VISUAL-SERVOING-API](https://github.com/JuanenRac/HYDRA-UMC-VISUAL-SERVOING-API)** — 以区域状态为授权条件的 Position-Based Visual Servoing 修正律;尚无摄像头位姿估计。
- **[HYDRA-UMC-SAFETY-ZONES](https://github.com/JuanenRac/HYDRA-UMC-SAFETY-ZONES)** — 从文件读取物体位置的 v0 区域入侵、校准新鲜度与 E-STOP 请求逻辑;没有检测器为其供数,也尚未连接任何物理 E-STOP。

*认知 AI 节点(Hailo-10)*
- **[HYDRA-UMC-COGNITIVE-NODE](https://github.com/JuanenRac/HYDRA-UMC-COGNITIVE-NODE)** — 面向 Hailo-10 认知流水线(LLM/VLA/语音编排)的集成中枢。
- **[HYDRA-UMC-VLA-ENGINE](https://github.com/JuanenRac/HYDRA-UMC-VLA-ENGINE)** — 面向 Vision-Language-Action 模型的真实动作 token 编解码与轨迹生成。
- **[HYDRA-UMC-SEMANTIC-PLANNER](https://github.com/JuanenRac/HYDRA-UMC-SEMANTIC-PLANNER)** — 基于真实规则的任务分解，以及针对 MCU 错误码的语义化错误恢复。
- **[HYDRA-UMC-DOCS-QA](https://github.com/JuanenRac/HYDRA-UMC-DOCS-QA)** — 面向本生态系统自身 Markdown 文档的真实纯标准库 TF-IDF 文档检索。
- **[HYDRA-UMC-LOCAL-TECHNICIAN](https://github.com/JuanenRac/HYDRA-UMC-LOCAL-TECHNICIAN)** — 面向生态系统自身的本地、按策略门控的 AI 维护技师——观察、诊断并提出修复建议;两个最高风险等级目前特意尚未实现。

*编排与集群*
- **[HYDRA-UMC-ORCHESTRATOR](https://github.com/JuanenRac/HYDRA-UMC-ORCHESTRATOR)** — 具备真实 gRPC/Protobuf 健康报告契约与任务状态机的集成中枢。
- **[HYDRA-UMC-JOB-DISPATCHER](https://github.com/JuanenRac/HYDRA-UMC-JOB-DISPATCHER)** — 基于真实 HTTP API 的真实优先级任务队列，支持去重。
- **[HYDRA-UMC-NODE-HEALING](https://github.com/JuanenRac/HYDRA-UMC-NODE-HEALING)** — 具备重试/退避与身份不匹配检测的真实基于 gRPC 的车队健康看门狗。
- **[HYDRA-UMC-PATH-PLANNER-3D](https://github.com/JuanenRac/HYDRA-UMC-PATH-PLANNER-3D)** — 具备真实障碍物/工作空间碰撞校验的真实基于 RRT 的三维路径规划器。
- **[HYDRA-UMC-SWARM-SYNC](https://github.com/JuanenRac/HYDRA-UMC-SWARM-SYNC)** — 经过多单元收敛属性测试的真实 CRDT LWW-Element-Map 状态同步。

*数字孪生与仿真*
- **[HYDRA-UMC-TWIN](https://github.com/JuanenRac/HYDRA-UMC-TWIN)** — 面向数字孪生引擎的集成中枢，具备真实的版本兼容性同步契约。
- **[HYDRA-UMC-HIL-BRIDGE](https://github.com/JuanenRac/HYDRA-UMC-HIL-BRIDGE)** — 在仿真与真实硬件之间带有软件碰撞联锁的硬件在环路由器(未在真实硬件上测试)。
- **[HYDRA-UMC-PHYSICS-REPLICA](https://github.com/JuanenRac/HYDRA-UMC-PHYSICS-REPLICA)** — 面向真实 URDF 子集的真实正向运动学与关节限位校验。
- **[HYDRA-UMC-SYNTHETIC-DATA-GEN](https://github.com/JuanenRac/HYDRA-UMC-SYNTHETIC-DATA-GEN)** — 具备 YOLO/COCO 标注导出功能的真实程序化 2D 场景生成器。

*数据与分析*
- **[HYDRA-UMC-DATALAKE](https://github.com/JuanenRac/HYDRA-UMC-DATALAKE)** — 具备真实数据摄入/查询 HTTP API 的真实 sqlite3 时序数据存储。
- **[HYDRA-UMC-ANOMALY-DETECTOR](https://github.com/JuanenRac/HYDRA-UMC-ANOMALY-DETECTOR)** — 具备漂移监测能力的真实 FFT + 统计基线异常检测器。
- **[HYDRA-UMC-PRODUCTION-REPORTS](https://github.com/JuanenRac/HYDRA-UMC-PRODUCTION-REPORTS)** — 基于 DATALAKE 历史数据的真实 OEE/可用率计算，支持可复现的 CSV 导出。
- **[HYDRA-UMC-TELEMETRY-COLLECTOR](https://github.com/JuanenRac/HYDRA-UMC-TELEMETRY-COLLECTOR)** — 面向 DATALAKE 的真实 CAN/WebSocket 数据摄入管道，支持序列去重。

*工业网关*
- **[HYDRA-UMC-GATEWAY-INDUSTRIAL](https://github.com/JuanenRac/HYDRA-UMC-GATEWAY-INDUSTRIAL)** — 中继至工业协议的集成中枢，具备真实的指令白名单/背压控制层。
- **[HYDRA-UMC-OPCUA-SERVER](https://github.com/JuanenRac/HYDRA-UMC-OPCUA-SERVER)** — 经真实二进制协议客户端会话验证的真实 OPC-UA 地址空间。
- **[HYDRA-UMC-MQTT-BROKER](https://github.com/JuanenRac/HYDRA-UMC-MQTT-BROKER)** — 具备可选按客户端认证与主题 ACL 的真实 MQTT 代理。
- **[HYDRA-UMC-MTCONNECT-ADAPTER](https://github.com/JuanenRac/HYDRA-UMC-MTCONNECT-ADAPTER)** — 具备降级模式输出的真实 MTConnect `/probe` 与 `/current` XML 端点。

*辅助工具与生态系统运维*
- **[HYDRA-UMC-DASHBOARD-AI](https://github.com/JuanenRac/HYDRA-UMC-DASHBOARD-AI)** — 基于 DATALAKE/ANOMALY-DETECTOR 的智能摘要与异常高亮面板，具备诚实的统计回退机制。
- **[HYDRA-UMC-TOOL-CLI](https://github.com/JuanenRac/HYDRA-UMC-TOOL-CLI)** — 具备真实、稳定退出码契约的车队 CLI，是 HYDRA-UMC-SERVER 自身 API 的真实在线客户端。
- **[URTC-SMART-RACK](https://github.com/JuanenRac/URTC-SMART-RACK)** — 面向板卡安装机架的固件，具备真实的工具 ID 解码与 Smart Idle 预热逻辑。
- **[URTC-VISION-TOOL](https://github.com/JuanenRac/URTC-VISION-TOOL)** — 面向热成像/RGB 检测工具头的固件及真实 Python 视觉伴侣程序。
- **[HYDRA-UMC-UPDATER](https://github.com/JuanenRac/HYDRA-UMC-UPDATER)** — 发现、克隆并更新本生态系统中每个仓库的管理类桌面工具。
- **[HYDRA-UMC-OS-REBUILDER](https://github.com/JuanenRac/HYDRA-UMC-OS-REBUILDER)** —— 构建即刻可烧录、预装生态系统最新版本的 CM5 镜像的 Windows/Linux 桌面工具,具备类似 Raspberry Pi Imager 风格的首次启动 Wi-Fi/用户/SSH 配置。
- **[HYDRA-UMC-OPS-AGENT](https://github.com/JuanenRac/HYDRA-UMC-OPS-AGENT)** — 维护事件协调器：一个低权限的边缘角色采集经过脱敏的库存/健康快照，一个控制面角色以只读方式渲染它，并请求某个 AI 提供方给出诊断建议——从不应用补丁，也从不部署任何内容。
- **[HYDRA-UMC-DEV-SERVER](https://github.com/JuanenRac/HYDRA-UMC-DEV-SERVER)** — 可复现的开发主机（Raspberry Pi 5 / CM5），保存整个生态系统的源代码，并在持久队列下运行有界的构建/测试任务；这是专用的开发角色，明确区别于运行中的 CM5。

## 📚 文档

更多阅读：

* [生态系统的安全基线](https://github.com/JuanenRac/HYDRA-UMC-DOCS/blob/main/docs/SECURITY_BASELINE.md)
* [生态系统的威胁模型](https://github.com/JuanenRac/HYDRA-UMC-DOCS/blob/main/docs/THREAT_MODEL.md)
* [本仓库的更新日志](CHANGELOG.md)
* [本仓库的许可证](LICENSE.md)

## 🤝 参与贡献与社区

* 提交 pull request 之前，请运行 `HYDRA_UMC_CI=1 py -3 tools/ci_validate.py`（或 `HYDRA_UMC_CI=1 python3 tools/ci_validate.py`）：它必须输出 `CI_VALIDATION=PASS`。此检查不要运行 `build.sh` 或 `build.bat`；构建不是检查。
* 八个 README 由 HYDRA-UMC-DOCS 中的同一个源生成；请勿手工编辑。修改源文件，再用 `tools/make_readmes.py` 重新生成。
* 不要在 README 中声称尚未运行过的内容：属实时请写“仅模拟”或“尚未在硬件上试过”。
* 请参阅 [CONTRIBUTING.md](CONTRIBUTING.md)、[行为准则](CODE_OF_CONDUCT.md)、[SECURITY.md](SECURITY.md) 和 [SUPPORT.md](SUPPORT.md)。

## 👤 作者

**JuanenRac (Electro Hobby 3D)** · electrohobby3d@gmail.com

## 📜 许可证

GPL-3.0-or-later - [LICENSE](LICENSE).
