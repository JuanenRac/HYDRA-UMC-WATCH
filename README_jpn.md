<!-- =============================================================================
HYDRA-UMC-WATCH - Wear OS companion: status cards, haptic alerts and a voice relay
Copyright (C) JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
GPL-3.0-or-later - see LICENSE
============================================================================= -->

<p align="center">
  <img src="images/HYDRA_UMC_BANNER.svg" alt="HYDRA-UMC-WATCH banner" width="100%">
</p>

# ⌚ HYDRA-UMC-WATCH

<p align="center"><a href="README.md">🇺🇸 English</a> | <a href="README_spa.md">🇪🇸 Español</a> | <a href="README_fra.md">🇫🇷 Français</a> | <a href="README_ita.md">🇮🇹 Italiano</a> | <a href="README_deu.md">🇩🇪 Deutsch</a> | <a href="README_zho.md">🇨🇳 简体中文</a> | 🇯🇵 <b>日本語</b> | <a href="README_por.md">🇵🇹 Português</a></p>

### ⌚ Wear OS コンパニオン:状態カード、触覚アラート、音声リレー(無線 E-STOP はなし)

<p align="center">
  <img src="https://img.shields.io/badge/License-GPL%203.0--or--later-blue.svg" alt="GPL 3.0 or later">
  <img src="https://img.shields.io/badge/Platform-Wear%20OS-4285F4.svg" alt="Platform">
  <img src="https://img.shields.io/badge/Feature-Voice%20%26%20haptics-blue.svg" alt="Feature">
  <img src="https://img.shields.io/badge/Tests-224%20passing-2ea44f.svg" alt="Tests">
  <img src="https://img.shields.io/badge/Version-0.3.9-0f6cbd.svg" alt="Version">
  <img src="https://img.shields.io/badge/Maturity-functional-0F6CBD.svg" alt="Maturity">
</p>

---

> **安全性とセキュリティの現状:** このエコシステムは認証された安全システムではありません。ハードウェアの E-STOP 経路、ファームウェアが強制する制限やインターロックはまだありません。動作コマンドで実機が動いたのは 3D プリンターとピックアンドプレース機だけで(CNC やレーザーは未実施)、ここでの停止はいずれも安全機能ではありません。ファームウェアイメージは CRC-32 と Ed25519 署名で検査し、リリースビルドは公開済みの開発用鍵を拒否します(リレーの先の URTC のブートローダーは共有鍵を使わなくなりました。メイン基板が公開鍵の表に対して Ed25519 のレコードを検証し、拡張ボードはメイン基板がそのイメージ自体を確認した場合にだけイメージをインストールします)。TLS と相互 TLS は任意で、既定では無効です。独自基板はまだ実装も試験もされていません。ここに書かれた内容を人の安全のために頼る前に、[セキュリティベースライン](https://github.com/JuanenRac/HYDRA-UMC-DOCS/blob/main/docs/SECURITY_BASELINE.md)と[脅威モデル](https://github.com/JuanenRac/HYDRA-UMC-DOCS/blob/main/docs/THREAT_MODEL.md)をお読みください。

---

## 📋 ひと目で

| | |
|---|---|
| バージョン | `0.3.9` |
| 成熟度 | 機能する |
| テスト | 224 (`./gradlew testDebugUnitTest`) |
| 技術 | Kotlin / Wear OS |
| 対象 | Wear OS ウォッチ（スマートフォンとペアリング） |
| 実機での確認 | シミュレーションのみ：エミュレーター、模擬部品、シミュレーターで試験済み。このバージョンについて実機での動作記録はありません |

**移動：** [概要](#-概要) · [アーキテクチャ](#-アーキテクチャ) · [セキュリティと安全](#-セキュリティと安全) · [クイックスタート](#-クイックスタート) · [テスト](#-テスト) · [リポジトリの構成](#-リポジトリの構成) · [関連プロジェクト](#-関連プロジェクト)

## 🚦 プロジェクトの状況

各行はこのリポジトリの一部分で、信号は今日どこまで進んでいるかを示します。計画ではなく、リポジトリが示せるもの（テスト、ビルド、実行）に基づいて書かれています。

🟢 完了・検証済み · 🟡 動作する（既知の制限あり） · 🟠 一部のみ、または未検証 · 🔴 未実装または動作しない

| 領域 | 状態 | ここでの意味 |
|---|---|---|
| ソフトウェア | 🟡 | 主な目的では動作します。足りない点はこの README の正直さの確認に書かれています |
| テスト | 🟢 | 自動テスト 224 件。変更のたびに実行されます |
| 実機 | 🟠 | シミュレーションのみ：エミュレーター、模擬部品、シミュレーターで試験済み。このバージョンについて実機での動作記録はありません |
| インターフェースとプロトコル | 🟡 | 提供するルートやメッセージは文書化され、クライアントで試験済みです。すべてのクライアントがまだ使ったわけではありません |
| 連携 | 🟠 | メッセージとルートは SDK の共通契約に照らして検証されていますが、実機と一緒に動かしたことはありません |
| セキュリティ | 🟡 | アクセス制御、入力の制限、署名のいずれかは実装されコンピューター上で試験済みですが、プロジェクト外の誰もレビューしていません |
| デプロイ | 🟠 | リリースごとに署名付き APK を公開しますが、この版でスマートフォンや時計に入れた記録はありません |
| アップデート | 🟠 | リリースの署名付き APK を入れて更新します。インストール済みアプリの更新を実機で行った記録はありません |
| 停止と安全 | 🟠 | 停止経路とその制限は実装されシミュレーターで試験済みですが、実機で動かしたことはなく、認証された安全システムではありません |
| 言語とアクセシビリティ | 🟡 | インターフェースとヘルプは 8 言語ですが、キーボード操作とスクリーンリーダーでの利用は試していません |
| ドキュメント | 🟢 | 8 言語の README。変更のたびにマニフェストと照合されます |

## 🎯 概要

**HYDRA-UMC-WATCH** は、プラントオペレーター向けの手首の相棒です。状態とアラートの情報を手首で一目で確認でき、短い音声のやり取りをペアリング済みのスマートフォン経由で中継します。安全装置ではなく、無線 E-STOP はなく、物理的なウォッチ上ではまだ実行していません。

Kotlin + Jetpack Compose for Wear で構築された独立した Wear OS アプリ
であり、新しいツールチェーンを導入するのではなく、兄弟リポジトリ
HYDRA-UMC-ANDROID-CONTROL と同じ Gradle/Kotlin ツールチェーンを再利用
しています。

### 主な機能：
* ✅ **実装済み v0 —— ハプティックパターンと同期プロトコル：** `haptics/HapticPatterns.kt` はアラートの重大度（重大/警告/情報）ごとに実際の、区別された振動パターンを定義します。`protocol/SyncMessage.kt` は下記の SERVER<->WATCH 同期フローにおける `EStopCommand`/`Alert` メッセージの実際の形を定義し、（デ）シリアライズします。どちらも純粋な Kotlin でテスト可能です——実行にもテストにも、ウォッチのハードウェア、エミュレーター、開かれた WebSocket は一切不要です。
* 🛑 **物理 E-STOP：ウォッチは確認と警告のみ（決定済み）** — ウォッチには独自の停止ボタンがなく、自らは何も停止しません。物理 E-STOP が押されたことを SERVER が通知すると、ウォッチは専用の振動付きの重大アラートとして表示します。`EStopCommand` メッセージは何も送信しないプロトコル型のままで、アプリは解析して無視します。
* 📳 **ハプティックアラート** — さまざまなアラートタイプ（重大、警告、情報）向けの差別化された振動パターン。Androidの実際の`Vibrator`/`VibratorManager`サービス経由で再生。*（実装済み——`haptics/HapticAlertPlayer.kt`。このアプリの他部分と同様、実際のWear OSデバイスではまだ未検証です。）*
* 🎙️ **音声** — タップして話す：明示的な`RECORD_AUDIO`権限リクエスト、文字起こしのためのシステム音声認識インテント（`RecognizerIntent`）、文字起こし結果を境界付きの`voice_turn`同期メッセージとしてHYDRA-UMC-ANDROID-CONTROLへ中継、そしてウォッチ上でのローカル`TextToSpeech`応答。*（実装済み——`MainActivity.kt`。音声がロボットを直接作動させることは決してありません。下記アーキテクチャおよび完全なエンドツーエンドのメッセージフローと安全境界については [docs/VOICE_AI_PROTOCOL.md](docs/VOICE_AI_PROTOCOL.md) を参照。）*
* ⌚ **一目でわかるステータス：** **ステータス更新**ボタンが、ペアリングされた Data Layer 経由で境界付きのステータス要求を HYDRA-UMC-ANDROID-CONTROL に中継します。返された `system_status` カードは、陳腐化すると「最終既知——古い可能性あり」の表示とともに示されます。*（実装済み——`MainActivity.kt`/`WatchRelayTransport.requestSystemStatus()`。電話のリレー経由のプル型であり、ウォッチからサーバーへの直接プッシュソケットではなく、実際の Wear OS デバイスではまだ未検証です。）*
* 📊 **サーバーのセキュリティ状態（読み取り専用）：** ペアリングされたスマートフォンは、サーバーのセキュリティオプションと接続履歴の内容（保護を下げる値になっているオプション、環境で固定されたオプション、アクティブなクライアント、サインイン失敗）を送れます。ウォッチは自分の言語で表示し、何も変更できず、音声も振動もしません。`docs/SERVER_SECURITY_STATUS.md` を参照してください。 ボタン「サーバーのセキュリティ」でペアリングされたスマートフォンに要求します。
* 🔐 **JWT Auth** HYDRA-UMC-SERVER との JWT ベースのペアリング。*（計画中。）*
* ✅ **独立した Wear OS ツールチェーン** — 動作するデバッグ APK をビルドする実際の Gradle/Kotlin/Compose-for-Wear アプリ。*（実装済み——下記の「ビルドとリリース」を参照）*
* 🔁 **リレー再接続ポリシー** — `transport/RelayRetryPolicy.kt` は、リレー送信が失敗した場合（例えばまだペアリングされたスマートフォンがない場合）のための、実装済みの純粋な指数バックオフポリシーであり、上限付きの最大遅延に制限されています。保留中の再試行は画面が閉じられた時点で確実にキャンセルされ、破棄済みのアクティビティに対して発火することは決してありません。*（実装済み）*
* 🧭 **コンパニオン検証済みノード選択** — `WatchRelayTransport` は、`connectedNodes.firstOrNull()` ではなく、実際の `CapabilityClient` クエリ（HYDRA-UMC-ANDROID-CONTROL 自身の `res/values/wear.xml` で宣言されている `hydra_umc_phone_companion`）経由で送信します——コンパニオンアプリがインストールされていない2つ目の接続ノードが誤って選ばれることは決してありません。複数の候補が有効な場合、クラウド経由で中継されるノードよりも、近く（Bluetooth で直接到達可能）にあるノードが優先されます。*（実装済み — `pickCompanionNode()`）*
* 🗂️ **最終既知状態キャッシュ** — `transport/LastKnownStateCache.kt` は、最後に中継されたステータス/アラートの実際の陳腐化を追跡し、古い情報が最新のものとして表示されることを防ぎます。*（実装済み）*
* 📥 **リレー受信箱** — `transport/RelayInbox.kt`: Wear OS では手首を下げるとすぐに画面が破棄され、その間に届いた返信は受信者がなく失われていました。リスナーサービスが最新のメッセージ(最大 8 件、10 分より古いものは除く)を保持し、画面が再び作られたときに、読み上げや振動なしで表示します。 *(実装済み、実機の時計では未検証)*
* 🔔 **最後の状態の保持、アンビエント画面、通知** — `transport/LastRelayStore.kt` が最後の応答またはステータスを到着時刻とともにウォッチに保存します。後から作られた画面は、ライブの値と同じ規則で「最終確認情報 - 古い可能性があります」と表示し、スマートフォンから再び応答があるまで音声ボタンは無効のままです。画面がないときに届いたメッセージは通知としても表示されます（`transport/RelayNotifier.kt`：応答は常に、ステータスは通常でないときだけ、Wear OS 4 以降で操作者が通知を許可した場合のみ。許可は1回だけ求めます）。ウォッチがアンビエントモードのときは、最後の状態、古いかどうか、時刻だけをボタンなしで描画します。*（実装済み。実機では未確認。次の項目のタイルが同じ保存済みの状態を読みます。）*
* 🚨 **スマートフォンから届く警報** — スマートフォンが `/hydra-umc/alert/v1` で `alert` を中継し、ウォッチは検証して重大度ごとに振動し、`alerts.stale_after_s` を過ぎたものは古いと印を付けて表示します。重大な警報は開くまで残る通知にもなります（`transport/AlertPolicy.kt`、`transport/AlertNotifier.kt`）。警告は画面がないときだけ、情報は通知しません。`app/src/main/assets/watch.cfg` の `alerts.enabled` で有効にします。*（実装済みで通常の JVM で確認済み。スマートフォン側の送信とサーバーのイベントはまだ未実装。実機では未確認。）*
* 🫀 **作業者の在席（デッドマン）、既定ではオフ** — `presence.enabled = true` にするとボタンでフォアグラウンドサービスが始まり、`presence.interval_s` 秒ごとに番号が増える `presence_heartbeat` を送り、作業者が意図して終了したときは状態 `left` の最後の1通を送ります（`transport/PresenceHeartbeatPolicy.kt`、`transport/PresenceHeartbeatService.kt`）。ハートビートが途切れたときの動作（減速、一時停止）を決めるのはサーバーであり、ウォッチではありません。*（ウォッチ側に加え、スマートフォンでの任意の中継とサーバーの任意の規則も実装済みで、どちらも初期状態でオフ。実機では未確認。）*
* ✌️ **音声指示の2段階確認、既定ではオフ** — `confirm.enabled = true` にすると、確認を求めトークンを伴う応答がボタンとして表示されます。1回目のタップで待機状態になり、2回目（`confirm.min_gap_ms` より早くなく、`confirm.second_tap_window_s` より遅くない）で `voice_confirm` を1回だけ、再送なしで送ります（`transport/TwoStepConfirmation.kt`）。トークンは画面のメモリ内にだけ、最長 `confirm.max_validity_s` 保持され、保存されません。スマートフォンにセッションとロボットの予約がなければ何も起こりません。*（ウォッチ側は実装済み。スマートフォンとサーバーでの確認の中継は未実装。）*
* 🕘 **稼働中のロボット数または警報のコンプリケーション** — `complication/RobotsComplicationService.kt` は文字盤に稼働中のロボット数を表示し、警報中は `!`、最後の状態が `complication.stale_after_s` より古いと `?` を表示します。スマートフォンが伝えない数は作りません（状態の `robotsRunning` と `alarmActive`）。*（実装済み。スマートフォンのアプリは中継する状態とともにこの2つの項目を送ります。実機では未確認。）*
* 🧩 **最後の状態のタイル** — `tile/RobotsTileService.kt` は、ウォッチに保存された状態から、コンプリケーションと同じ要約（稼働中のロボット数、アラーム時は `!`、状態が `complication.stale_after_s` より古いと `?`、スマートフォンから何も届いていなければ `-`）を描画します。新しい状態が届くと再描画され、タップするとアプリが開くだけです。`watch.cfg` の `tile.enabled` でオフにできます。*（実装済み。ワークフローの手動ビルド実行でビルド済み。実機のウォッチでは未確認。）*
* 🌐 **8言語対応UI：** `app/src/main/res/values-xx/strings.xml` が英語・スペイン語・フランス語・ドイツ語・イタリア語・日本語・中国語・ポルトガル語に対応し、時計のシステム言語から自動的に選ばれる。`LocalizedStringsTest` が、各言語ファイルに英語とまったく同じキーと書式指定子があることを確認するため、文字列の欠落や壊れたプレースホルダーは手首に表示される前にビルドで失敗する。*（実装済み）*

## 🧩 HYDRA-UMC での役割

**HYDRA-UMC-WATCH** は HYDRA-UMC コントローラーアプリの Wear OS コンパニオンです。最後に分かっているシステム状態をその経過時間とともに表示し、警報の重大度ごとに異なる振動を再生し、ペアリングしたスマートフォン経由で音声リクエストを中継します。サーバーの認証情報は持たず、無線の非常停止も提供しません。

> **プラットフォーム：** この README の「CM5」は、現在動作している試験用ベンチを指します。HYDRA-UMC の目標プラットフォームは NVIDIA Jetson Orin NX 16 GB ですが、これは製作も試験もされていない設計です。

## 🏛️ アーキテクチャ

<p align="center">
  <img src="images/architecture.svg" alt="HYDRA-UMC-WATCH architecture" width="100%">
</p>

<details>
<summary>図のテキスト版（Mermaid）</summary>

```mermaid
flowchart LR
    SERVER["HYDRA-UMC-SERVER"] --> WS["WebSocket Sync"]
    WS --> WATCH["HYDRA-UMC-WATCH"]
    SERVER -- 物理 E-STOP 押下 --> WATCH
    SERVER -- Critical Alert --> WATCH
    WATCH -- Haptic Feedback --> OPERATOR["Plant Operator"]
```

</details>

### ウェアラブル同期フロー

*Server との直接 WebSocket が実現した場合の目標アーキテクチャです。今日
実際にテスト済みの経路はペアリングされたスマートフォン経由です：
Watch -> Data Layer -> HYDRA-UMC-ANDROID-CONTROL -> 認証済みの
HYDRA-UMC-SERVER/Voice UI、そして折り返し——下記アーキテクチャおよび
その実際のエンドツーエンドフローについては
[docs/VOICE_AI_PROTOCOL.md](docs/VOICE_AI_PROTOCOL.md) を参照。ウォッチ
自体が Server の認証情報を保持することは決してありません。ウォッチから
サーバーへの直接 WebSocket は、ハードウェアに依存する将来の作業です。ウォッチは自ら何も停止せず、物理 E-STOP を確認・通知するだけです。*

### アーキテクチャと設計上の決定

* **スマートフォンアプリの一機能ではなく、独立した Wear OS アプリである理由。** ウォッチは独自の OS 上で独自の独立したプロセスを実行します——それは HYDRA-UMC-ANDROID-CONTROL の UI モードにはなり得ず、独自のマニフェスト、独自のビルド、そして一目でわかるステータス表示 のための独自の（はるかに制約の多い）UI を必要とします。
* **`minSdk 30`（Wear OS 3）がスマートフォンアプリ自身の minSdk よりも低い理由。** これは意図的に現在の Wear OS 3+ ハードウェア世代を対象としており、古い Wear OS 2 デバイスは対象外です——古いスマートフォンをサポートする HYDRA-UMC-ANDROID-CONTROL とは異なり、コンパニオンウォッチアプリがサポートすべき現実的なハードウェア基盤ははるかに狭いものです。
* **ハプティックパターンと同期プロトコルが WebSocket 接続より先に実装される理由。** 双方が合意すべき振動波形とメッセージの形を定義することは、実際の純粋な Kotlin の作業です——記述にもテストにも、開かれたソケット、ペアリングされたサーバー、物理的なウォッチは一切不要です。その接続を実際に開くことが次のステップです。
* **再接続ポリシーと最終既知状態キャッシュが、`WatchRelayTransport` 内にインラインで実装されるのではなく、それぞれ独立した純粋なモジュールである理由。** どちらも実際の、疎結合な Kotlin クラス（`RelayRetryPolicy`、`LastKnownStateCache`）であり、ウォッチ、エミュレーター、ペアリングされたスマートフォンなしに、通常の JVM 上でテスト可能です——これは `HapticPatterns.kt`/`SyncMessage.kt` がすでに確立した基準と同じです。`WatchRelayTransport` 自体は、実際に再試行をスケジュールしたり受信メッセージを記録したりする、必然的に Android 依存の薄い部分のままであり、基盤となるポリシーのロジックが存在する場所ではありません。
* **古くなったキャッシュ状態が、隠されるのではなく明示される理由。** 古いステータスを完全に非表示にすると、電話接続が不安定な——まさに真のリスクの瞬間に——ウォッチの画面が空白のままになってしまいます。「最終既知——古い可能性あり」と明確に表示することで、数分前の読み取り値を最新のものとして扱わせることなく、オペレーターに情報を伝え続けます。
* **エコシステムの他の部分との関係。** HYDRA-UMC-ANDROID-CONTROL および HYDRA-UMC-IOS-CONTROL とペアリングされる、一目でわかる手首上のコンパニオンデバイスです——どちらの代替でもなく、クイックステータス確認 のためのインターフェースです。

### GOOGLE PLAY を使わない更新方法

本プロジェクトは Google Play では配布されていません。反復可能な更新経路は、
ADB でインストールする GitHub Release の APK です：

```bash
# プロジェクトルートから、ウォッチをペアリングし Wireless debugging を有効にした状態で
update-from-github.bat    # Windows
./update-from-github.sh   # Linux / macOS / WSL
```

このスクリプトは GitHub の `releases/latest` を読み取り、安定した
`vMAJOR.MINOR.PATCH` タグを要求し、既にインストール済みのバージョンを
確認し、オペレーターの明示的な確認を求めた上で、APK をダウンロードして
`adb install -r` を実行します。リポジトリのバージョン、マニフェスト、
`CHANGELOG.md` には一切触れません。使える ADB 経路がないデバイス向けに、
ダウンロードした APK をウォッチ上のパッケージインストーラーで直接開く
手動でのベストエフォートなインストール手順も文書化されています。完全な
手順、リリース APK の必須命名規則、リリース署名の設定については
[docs/GITHUB_ADB_UPDATES.md](docs/GITHUB_ADB_UPDATES.md) を参照してください。

`HYDRA-UMC-ANDROID-CONTROL` は、コンパニオンバージョンステータスメッセージが
接続された時点で、新しいウォッチのリリースが存在することをオペレーターに
通知できます——これは情報提供のみであり、ウォッチ自体に何かをインストール
することは決してありません。そのメッセージ形式については
[docs/COMPANION_VERSION_PROTOCOL.md](docs/COMPANION_VERSION_PROTOCOL.md)
を参照してください。

## 🖼️ スクリーンショット

テストベンチで架空のサンプルデータを使って撮影したもので、実際の設備は接続されていません。

<p align="center">
  <img src="images/screenshots/home.png" alt="最初の画面" width="100%">
</p>

<p align="center"><em>Wear OS エミュレーターでのアプリの最初の画面です。まだサーバーとペアリングしていません。</em></p>

## 🔒 セキュリティと安全

| 脅威 | 防御 | 場所 |
|---|---|---|
| 別のアプリや他人のスマートフォンがウォッチにメッセージを送る | 中継には Wear OS の Data Layer を使います。これは同じパッケージ名と署名証明書を持つ APK 同士の通信だけを運び、宛先は接続中のノードを推測するのではなく capability の問い合わせで選びます | `WatchRelayTransport.kt` |
| 盗難または紛失したウォッチからサーバーに入られる | ウォッチはサーバーの認証情報を持ちません。認証はペアリングしたスマートフォンのアプリが行い、ウォッチは上限付きのプロトコルメッセージを中継するだけです | `SyncMessage.kt`, `docs/VOICE_AI_PROTOCOL.md` |
| スマートフォンが圏外のときに表示され、後で失敗する操作 | コンパニオンのスマートフォンから最近のメッセージが無い間は、それを経由する操作は表示されません。更新は生存確認を得る手段なので制限されず、古い状態は隠さず「古い」と示して表示されます | `CriticalActionGate.kt`, `LastKnownStateCache.kt` |

**絶対にしないこと：** 非常停止の代わりになること。無線の非常停止ボタンとサーバーへの直接接続は、ハードウェアを必要とする今後の作業です。

## 🚀 クイックスタート

同梱の Gradle ラッパーが受け付ける JDK を備えた Android SDK と、Wear OS 3 以降のウォッチまたはエミュレーターが必要です。

```bash
./build.sh               # Linux, macOS (build.bat on Windows)
./run.sh                 # installs the debug app on the connected watch and starts it
./update-from-github.sh  # installs the newest release by ADB, without Google Play
```

## 🧪 テスト

`./gradlew testDebugUnitTest` で自動テスト 224 件を実行します。 ハードウェアも、このマシンの外にあるものも必要ありません。

CI は `HYDRA_UMC_CI=1 python tools/ci_validate.py` を実行し、マニフェスト、文書、8 つの README、図を検査します。

## 🏗️ ビルドとリリース

JDK 21、Android SDK（`local.properties` → `sdk.dir`、gitignore 対象
——ご自身の SDK インストール先を指定してください）、および `run` 用の
Wear OS デバイスまたはエミュレーターが必要です。

```bash
# Linux/macOS
chmod +x gradlew   # 初回のみ
./build.sh
./run.sh            # 接続された Wear OS デバイス/エミュレーターが必要です

# Windows
build.bat
run.bat
```

`build` はバージョンを変更せず（バージョンを上げるのは `python tools/hydra_project_tool.py bump` だけです）、
実際の JUnit テストスイート（`haptics`、`protocol`、`transport`）を実行し、デバッグ版
APK を `app/build/outputs/apk/debug/app-debug.apk` にコンパイルします
——これらすべてが 1 回の Gradle 呼び出しの中で行われます（スクリプトは今も
`-PhydraUmcReadOnly=true` を渡しますが、もう効果はありません。Gradle のビルドは
バージョンを変更しません）。`run` は
`gradlew installDebug` 経由でこの APK をインストールし、`adb` を使用して
`MainActivity` を起動します。

実際の例 —— この 2 つのバージョン増加スクリプトは単独でも実行でき、
Gradle を起動せずにビルドが何をするかを確認するのに便利です：

```bash
python3 bump_manifest_version.py   # 例："HYDRA-UMC version: v0.1.2 -> v0.1.3"
python3 bump_version_code.py       # 例："versionCode: 12 -> 13"
```

## 📂 リポジトリの構成

<p align="center">
  <img src="images/repository-structure.svg" alt="Repository structure of HYDRA-UMC-WATCH" width="100%">
</p>

<details>
<summary>ツリーのテキスト版</summary>

```text
HYDRA-UMC-WATCH/
├── tools/                                ソースコード
│   ├── build_test.py                     変更を加えない CI チェック：契約検証 + assembleDebug
│   ├── ci_validate.py                    CI が使用するマニフェスト/CHANGELOG/ドキュメント検証
│   ├── verify_paired_relay_contract.py   Watch<->Android Control 間の Data Layer 安全境界の静的検証
│   ├── _doc_policy.py                    ファミリー共通のドキュメント規則 (HYDRA-UMC-SDK のコピーで、同期を維持)
│   ├── _readme_parity.py                 8つの README が同じ構造であることの検査 (HYDRA-UMC-SDK のコピーで、同期を維持)
│   ├── hydra_project_tool.py             すべてのリポジトリで共通のコマンド: validate、test、ci、version、status、bump
│   └── extra_build_steps.py              共通のビルドテストに加えた、このリポジトリ固有のビルド手順 (独自のユニットテスト)
├── app/
├── gradle/
├── docs/                                 ドキュメントと安全プロトコル
├── images/                               README のバナーとスクリーンショット
├── .github/                              CI ワークフローと Issue テンプレート
├── build.gradle.kts                      ルート Gradle ビルド
├── settings.gradle.kts                   モジュール接続
├── gradlew / gradlew.bat                 Gradle wrapper ランチャー
├── hydra-umc.project.json                エコシステムマニフェスト（バージョン、ビルド/健全性メタデータ）
├── keystore.properties.example           gitignore 対象のリリース署名設定のテンプレート
├── bump_manifest_version.py              major/minor/patch とマニフェストを同時に増加させる
├── bump_version_code.py                  Android 独自の versionCode カウンターを増加させる
├── build.sh / build.bat                  実際のビルド：バージョンを増加させ、テストを実行し、assembleDebug
├── build-test.sh / build-test.bat        tools/build_test.py 用の、変更を加えないラッパー
├── run.sh / run.bat                      実際の実行：gradlew installDebug + adb launch
├── CHANGELOG.md                          各バージョンの変更点
├── test.sh                               テストを実行
├── update-from-github.bat                ADB で最新リリースをインストール
└── update-from-github.sh                 ADB で最新リリースをインストール
```

</details>

## 🗺️ ロードマップと既知の制限

**現時点の既知の制限**

**現在実装済み：** Android の `Vibrator` サービスによるローカルアラート再生、
明示的なマイク許可とシステム音声認識、可視の文字起こしとローカル音声合成、
さらに `voice_turn`、`assistant_reply`、`system_status`、`EStopCommand`、
`Alert`、コンパニオンのバージョン状態のためのテスト済み型付きメッセージです。公式 Wear OS Data Layer は、制限された音声ターンと状態カード要求を HYDRA-UMC-ANDROID-CONTROL 経由で認証済み Server と Voice UI に中継します。

**統合の境界：** ペアリング済み Android アプリは暗号化された Server JWT を保持し、Server は Voice UI トークンを保持します。Data Layer は両方の APK に同じパッケージ名と署名証明書を要求します。音声でロボットを直接動作させることは決してなく、移動に関係する応答は確認を要求し、物理 E-STOP は独立して維持されます。

**まだ先にあるもの：** 実機 Wear OS でのペアリング、無線転送、マイク/スピーカー、エンドツーエンド状態の検証です。CM5 ライブテレメトリーは、ハードウェアに依存する別作業です。

## 🌍 言語

この README とリポジトリの文書は、英語・スペイン語・ドイツ語・フランス語・イタリア語・日本語・中国語・ポルトガル語（ポルトガル）の 8 言語で提供されています。8 つのファイルは同時に書かれ、同じ節と同じリンクを持つことを CI が確認します。

## 🔗 関連プロジェクト

本プロジェクトは、同じ作者(JuanenRac / Electro Hobby 3D)による HYDRA-UMC ロボティクスエコシステムの一部です。リクエストが実はこの中のどれかについてのものである可能性があるため、知っておく価値があります。

**直接関連**
- **[HYDRA-UMC-ANDROID-CONTROL](https://github.com/JuanenRac/HYDRA-UMC-ANDROID-CONTROL)** — 生体認証ログインとペアリングされた Wear OS コンパニオンを備えたネイティブ Android 制御アプリ ——本ウェアラブルがペアリングするコンパニオンアプリ。
- **[HYDRA-UMC-IOS-CONTROL](https://github.com/JuanenRac/HYDRA-UMC-IOS-CONTROL)** — リアルタイム WebSocket 同期を備えた iOS/iPadOS 制御アプリ(SwiftUI) ——本ウェアラブルがペアリングするコンパニオンアプリ。
- **[HYDRA-UMC-VOICE-UI](https://github.com/JuanenRac/HYDRA-UMC-VOICE-UI)** — 確認ゲート付きの限定的な Watch リレーを備えた、実際の音声フロントエンド(VAD + 意図解析) ——本ウェアラブルが触覚アラートとして表示する voice_turn メッセージを送信する。

**エコシステムの他のプロジェクト**

*コアハードウェア&プラットフォーム*
- **[HYDRA-UMC](https://github.com/JuanenRac/HYDRA-UMC)** — ロボットアームのマザーボードの設計——NVIDIA Jetson Orin NX ホスト + デュアルコア STM32H757(CM5 はパイロット試験台として残る)、CAN-OTA/SPI-OTA 経由で最大 8 本のツールアームを統括することを目指す(ファームウェアは初期段階で、実装済みの基板はまだない)。
- **[HYDRA-UMC-OS](https://github.com/JuanenRac/HYDRA-UMC-OS)** — CM5 向けの再現可能な Raspberry Pi OS プロダクト層——読み取り専用エージェント、検証済み設定/プロファイル、WiFi 初回接続プロビジョニング。
- **[HYDRA-UMC-SDK](https://github.com/JuanenRac/HYDRA-UMC-SDK)** — すべてのブリッジが自身のコマンドを検証する共有 JSON-Schema 契約とソフトウェアのジョブゲート境界(認証済みの安全機能ではない)。
- **[HYDRA-UMC-CONNECTOR-HUB](https://github.com/JuanenRac/HYDRA-UMC-CONNECTOR-HUB)** — 外部マシン用コネクタのための宣言的アダプターマニフェストのレジストリとバリデーター。SDK 自身の契約という発想を外部マシンにまで拡張し、産業用ゲートウェイ系のプロジェクトを置き換えることはありません。

*コアバックエンド&クライアント*
- **[HYDRA-UMC-SERVER](https://github.com/JuanenRac/HYDRA-UMC-SERVER)** — すべての制御クライアントが実際に通信する、本物のヘッドレスバックエンド(REST/WebSocket)。
- **[HYDRA-UMC-STUDIO](https://github.com/JuanenRac/HYDRA-UMC-STUDIO)** — リアルタイムのマルチロボット 3D 可視化を備えたウェブ制御ダッシュボード。
- **[HYDRA-UMC-SUITE](https://github.com/JuanenRac/HYDRA-UMC-SUITE)** — 複数のサーバーを同時に扱えるデスクトップ(PySide6)スウォームコマンドセンター、スタンドアロン実行ファイルとしてパッケージ化。
- **[HYDRA-UMC-DSI](https://github.com/JuanenRac/HYDRA-UMC-DSI)** — 本体搭載の 7 インチ DSI タッチスクリーン向けネイティブタッチ UI、CM5 自体に組み込み。
- **[HYDRA-UMC-EDITOR-URDF](https://github.com/JuanenRac/HYDRA-UMC-EDITOR-URDF)** — 完成したモデルを STUDIO 自身のカタログへ送信するデスクトップ用グラフィカル URDF 作成/編集ツール。
- **[HYDRA-UMC-EDITOR-STL](https://github.com/JuanenRac/HYDRA-UMC-EDITOR-STL)** — HYDRA-UMC-EDITOR-URDF も編集する同じモデルカタログ内で、実在するパーツを変換/置換/削除/追加するデスクトップ STL モデルエディタ。
- **[HYDRA-UMC-BRIDGE-AMR](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-AMR)** — VDA 5050 MQTT パブリッシャーによる AGV/AMR フリートの調整境界(エミュレートしたフリートに対してのみテスト済み)。
- **[HYDRA-UMC-BRIDGE-CNC](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-CNC)** — GRBL ステータス/制御バイトへのアクセスを持つ、CNC セルの高レベルコーディネーター(エミュレーターに対してのみテスト済み)。
- **[HYDRA-UMC-BRIDGE-DROIDS](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-DROIDS)** — Boston Dynamics Spot コマンド送信機能を持つ、脚型/ヒューマノイドドロイドの調整境界(エミュレーターに対してのみテスト済み)。
- **[HYDRA-UMC-BRIDGE-LASER](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-LASER)** — キー/筐体/インターロックの GPIO 信号 3 系統を読み取るレーザーセルのコーディネーター(模擬チップに対してのみテスト済み。レーザーの武装や発射はできない)。
- **[HYDRA-UMC-BRIDGE-OPENPNP](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-OPENPNP)** — OpenPnP ピックアンドプレースの基板フローを安全に統括する高レベルコーディネーター。
- **[HYDRA-UMC-BRIDGE-PRINTER3D](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-PRINTER3D)** — 実際にゲート制御されたジョブコマンドを持つ、Moonraker/Klipper 3D プリンター向けの安全な調整境界。
- **[HYDRA-UMC-BRIDGE-ROS2](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-ROS2)** — 遅延インポートの rclpy ROS 2 トランスポートを持つコーディネーター(ROS 2 環境ではまだ実行していない)。
- **[HYDRA-UMC-BRIDGE-UAV](https://github.com/JuanenRac/HYDRA-UMC-BRIDGE-UAV)** — MAVLink コマンド送信機能を持つ、カメラ搭載 UAV の調整境界(エミュレーターに対してのみテスト済み)。

*URTC ツールプラットフォーム*
- **[URTC](https://github.com/JuanenRac/URTC)** — 物理的な Universal Robot Tool Controller 基板向けファームウェア、CAN バス経由の 25 以上のツールプロファイル。
- **[URTC-FLASHER](https://github.com/JuanenRac/URTC-FLASHER)** — URTC 基板用のデスクトップ GUI 書き込みツール、CAN-OTA およびフルチップ SWD/JTAG。
- **[URTC-TESTER](https://github.com/JuanenRac/URTC-TESTER)** — URTC 基板向けのデスクトップ CAN バスライブ診断ツール、ツールプロファイルごとに 1 パネル。
- **[URTC-WEB-STUDIO](https://github.com/JuanenRac/URTC-WEB-STUDIO)** — Web Serial API を使ったブラウザベースの URTC-TESTER の代替、ローカルインストール不要。
- **[URTC-GATEWAY](https://github.com/JuanenRac/URTC-GATEWAY)** — URTC の CAN バスの前に置くゲートウェイ：許可する識別子のリスト、レート制限、セッション鍵。コンピューター上でテスト済みで、実際のバスではまだ試していません。

*ビジョン AI ノード(Hailo-8)*
- **[HYDRA-UMC-VISION-NODE](https://github.com/JuanenRac/HYDRA-UMC-VISION-NODE)** — Hailo-8 ビジョンパイプラインの統合ハブ、段階ごとの実際のハードウェア準備状況チェック付き。
- **[HYDRA-UMC-DETECTION-HEF](https://github.com/JuanenRac/HYDRA-UMC-DETECTION-HEF)** — Hailo アーキテクチャ/チェックサムによる安全読み込み検証を備えた、実際のコンパイル済みモデルレジストリ。
- **[HYDRA-UMC-VISION-STREAMER](https://github.com/JuanenRac/HYDRA-UMC-VISION-STREAMER)** — 実際の HailoRT 統合境界を持つ、実際の GStreamer パイプライン + MediaMTX 設定生成器。
- **[HYDRA-UMC-VISUAL-SERVOING-API](https://github.com/JuanenRac/HYDRA-UMC-VISUAL-SERVOING-API)** — ゾーン状態を条件に承認する Position-Based Visual Servoing 補正則。カメラによる姿勢推定はまだない。
- **[HYDRA-UMC-SAFETY-ZONES](https://github.com/JuanenRac/HYDRA-UMC-SAFETY-ZONES)** — ファイルから物体位置を受け取る、ゾーン侵入・キャリブレーション鮮度・E-STOP 要求の v0 ロジック。検出器は接続されておらず、物理 E-STOP もまだ配線されていない。

*コグニティブ AI ノード(Hailo-10)*
- **[HYDRA-UMC-COGNITIVE-NODE](https://github.com/JuanenRac/HYDRA-UMC-COGNITIVE-NODE)** — Hailo-10 コグニティブパイプライン(LLM/VLA/音声オーケストレーション)の統合ハブ。
- **[HYDRA-UMC-VLA-ENGINE](https://github.com/JuanenRac/HYDRA-UMC-VLA-ENGINE)** — Vision-Language-Action モデル向けの、実際のアクショントークンのエンコード/デコードと軌道生成。
- **[HYDRA-UMC-SEMANTIC-PLANNER](https://github.com/JuanenRac/HYDRA-UMC-SEMANTIC-PLANNER)** — MCU エラーコードに対する、実際のルールベースのタスク分解と意味的エラー復旧。
- **[HYDRA-UMC-DOCS-QA](https://github.com/JuanenRac/HYDRA-UMC-DOCS-QA)** — このエコシステム自身の Markdown ドキュメントに対する、標準ライブラリのみの実際の TF-IDF 文書検索。
- **[HYDRA-UMC-LOCAL-TECHNICIAN](https://github.com/JuanenRac/HYDRA-UMC-LOCAL-TECHNICIAN)** — エコシステム自身のための、ローカルでポリシーゲート付きのAIメンテナンス技術者 — 観察、診断し、修正を提案する;最上位の2つのリスクレベルは意図的にまだ実装されていない。

*オーケストレーション&スウォーム*
- **[HYDRA-UMC-ORCHESTRATOR](https://github.com/JuanenRac/HYDRA-UMC-ORCHESTRATOR)** — 実際の gRPC/Protobuf ヘルスレポート契約とミッションステートマシンを持つ統合ハブ。
- **[HYDRA-UMC-JOB-DISPATCHER](https://github.com/JuanenRac/HYDRA-UMC-JOB-DISPATCHER)** — 実際の HTTP API 上に構築された、優先度ベースの実際のジョブキュー(重複排除付き)。
- **[HYDRA-UMC-NODE-HEALING](https://github.com/JuanenRac/HYDRA-UMC-NODE-HEALING)** — リトライ/バックオフとアイデンティティ不一致検出を備えた、実際の gRPC ベースのフリートヘルスウォッチドッグ。
- **[HYDRA-UMC-PATH-PLANNER-3D](https://github.com/JuanenRac/HYDRA-UMC-PATH-PLANNER-3D)** — 実際の障害物/ワークスペース衝突検証を備えた、実際の RRT ベースの 3D 経路プランナー。
- **[HYDRA-UMC-SWARM-SYNC](https://github.com/JuanenRac/HYDRA-UMC-SWARM-SYNC)** — 複数セルの収束についてプロパティテストされた、実際の CRDT LWW-Element-Map 状態同期。

*デジタルツイン&シミュレーション*
- **[HYDRA-UMC-TWIN](https://github.com/JuanenRac/HYDRA-UMC-TWIN)** — 実際のバージョン互換性同期契約を持つ、デジタルツインエンジンの統合ハブ。
- **[HYDRA-UMC-HIL-BRIDGE](https://github.com/JuanenRac/HYDRA-UMC-HIL-BRIDGE)** — シミュレーションと実機の間にソフトウェアの衝突インターロックを備えたハードウェア・イン・ザ・ループのルーター(実機なしでテスト済み)。
- **[HYDRA-UMC-PHYSICS-REPLICA](https://github.com/JuanenRac/HYDRA-UMC-PHYSICS-REPLICA)** — 実際の URDF サブセットに対する、実際の順運動学と関節限界検証。
- **[HYDRA-UMC-SYNTHETIC-DATA-GEN](https://github.com/JuanenRac/HYDRA-UMC-SYNTHETIC-DATA-GEN)** — YOLO/COCO アノテーションのエクスポート機能を持つ、実際のプロシージャル 2D シーンジェネレーター。

*データ&分析*
- **[HYDRA-UMC-DATALAKE](https://github.com/JuanenRac/HYDRA-UMC-DATALAKE)** — 実際の取り込み/クエリ HTTP API を備えた、実際の sqlite3 ベースの時系列ストア。
- **[HYDRA-UMC-ANOMALY-DETECTOR](https://github.com/JuanenRac/HYDRA-UMC-ANOMALY-DETECTOR)** — ドリフト監視を備えた、実際の FFT + 統計ベースラインによる異常検知器。
- **[HYDRA-UMC-PRODUCTION-REPORTS](https://github.com/JuanenRac/HYDRA-UMC-PRODUCTION-REPORTS)** — DATALAKE の履歴に対する実際の OEE/稼働率計算、再現可能な CSV エクスポート付き。
- **[HYDRA-UMC-TELEMETRY-COLLECTOR](https://github.com/JuanenRac/HYDRA-UMC-TELEMETRY-COLLECTOR)** — シーケンス重複排除機能を備えた、DATALAKE への実際の CAN/WebSocket 取り込みパイプライン。

*産業用ゲートウェイ*
- **[HYDRA-UMC-GATEWAY-INDUSTRIAL](https://github.com/JuanenRac/HYDRA-UMC-GATEWAY-INDUSTRIAL)** — 実際のコマンド許可リスト/バックプレッシャー層を持つ、産業用プロトコルへ中継する統合ハブ。
- **[HYDRA-UMC-OPCUA-SERVER](https://github.com/JuanenRac/HYDRA-UMC-OPCUA-SERVER)** — 実際のバイナリプロトコルクライアントセッションで検証された、実際の OPC-UA アドレス空間。
- **[HYDRA-UMC-MQTT-BROKER](https://github.com/JuanenRac/HYDRA-UMC-MQTT-BROKER)** — クライアント単位のオプション認証とトピック ACL を備えた、実際の MQTT ブローカー。
- **[HYDRA-UMC-MTCONNECT-ADAPTER](https://github.com/JuanenRac/HYDRA-UMC-MTCONNECT-ADAPTER)** — 縮退モード出力を備えた、実際の MTConnect `/probe` および `/current` XML エンドポイント。

*補完ツール&エコシステム運用*
- **[HYDRA-UMC-DASHBOARD-AI](https://github.com/JuanenRac/HYDRA-UMC-DASHBOARD-AI)** — 誠実な統計フォールバックを備えた、DATALAKE/ANOMALY-DETECTOR 上のスマートサマリーと異常ハイライトパネル。
- **[HYDRA-UMC-TOOL-CLI](https://github.com/JuanenRac/HYDRA-UMC-TOOL-CLI)** — 実際の安定した終了コード契約を持つフリート CLI、HYDRA-UMC-SERVER 自身の API の本物のライブクライアント。
- **[URTC-SMART-RACK](https://github.com/JuanenRac/URTC-SMART-RACK)** — 実際の工具 ID デコードと Smart Idle 予熱ロジックを備えた、基板搭載ラック用ファームウェア。
- **[URTC-VISION-TOOL](https://github.com/JuanenRac/URTC-VISION-TOOL)** — サーマル/RGB 検査ツールヘッド向けの、ファームウェアと実際の Python ビジョンコンパニオン。
- **[HYDRA-UMC-UPDATER](https://github.com/JuanenRac/HYDRA-UMC-UPDATER)** — このエコシステム内のすべてのリポジトリを検出・クローン・更新する、管理用デスクトップツール。
- **[HYDRA-UMC-OS-REBUILDER](https://github.com/JuanenRac/HYDRA-UMC-OS-REBUILDER)** — エコシステムの最新バージョンをプリロードした、書き込み可能なCM5イメージを構築するWindows/Linuxデスクトップツール。Raspberry Pi Imager方式の初回起動Wi-Fi/ユーザー/SSH設定を備える。
- **[HYDRA-UMC-OPS-AGENT](https://github.com/JuanenRac/HYDRA-UMC-OPS-AGENT)** — 保守インシデントコーディネーター: 低権限のエッジ役割がサニタイズされたインベントリ/ヘルスのスナップショットを収集し、コントロールプレーン役割がそれを読み取り専用でレンダリングして AI プロバイダーに診断の提案を依頼します - パッチを適用することも、何かをデプロイすることも決してありません。
- **[HYDRA-UMC-DEV-SERVER](https://github.com/JuanenRac/HYDRA-UMC-DEV-SERVER)** — 再現可能な開発ホスト（Raspberry Pi 5 / CM5）。エコシステムのソースコードを保管し、永続キューのもとで境界の明確なビルド/テストタスクを実行する。運用中の CM5 とは明確に異なる、開発専用の役割。

## 📚 ドキュメント

さらに読むには：

* [エコシステムのセキュリティ基準](https://github.com/JuanenRac/HYDRA-UMC-DOCS/blob/main/docs/SECURITY_BASELINE.md)
* [エコシステムの脅威モデル](https://github.com/JuanenRac/HYDRA-UMC-DOCS/blob/main/docs/THREAT_MODEL.md)
* [このリポジトリの変更履歴](CHANGELOG.md)
* [このリポジトリのライセンス](LICENSE.md)

## 🤝 コントリビュートとコミュニティ

* プルリクエストの前に `HYDRA_UMC_CI=1 py -3 tools/ci_validate.py`（または `HYDRA_UMC_CI=1 python3 tools/ci_validate.py`）を実行してください。`CI_VALIDATION=PASS` と表示される必要があります。この確認に `build.sh` や `build.bat` は使わないでください。ビルドは検査ではありません。
* 8 つの README は HYDRA-UMC-DOCS の 1 つのソースから書かれます。手で編集しないでください。ソースを変更し、`tools/make_readmes.py` で書き直します。
* 実行していないことを README に書かないでください。事実であれば「シミュレーションのみ」「実機では未確認」と書きます。
* [CONTRIBUTING.md](CONTRIBUTING.md)、[行動規範](CODE_OF_CONDUCT.md)、[SECURITY.md](SECURITY.md)、[SUPPORT.md](SUPPORT.md) を参照してください。

## 👤 作者

**JuanenRac (Electro Hobby 3D)** · electrohobby3d@gmail.com

## 📜 ライセンス

GPL-3.0-or-later - [LICENSE](LICENSE).
