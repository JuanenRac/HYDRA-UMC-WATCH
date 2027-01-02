# Changelog

All notable changes to this project are documented here.

## [Unreleased]

### Added

- The alerts, presence, two-step confirmation and tile switches can be set from the phone app, which sends them when the person presses its button. `settings.accept_from_phone = false` in `watch.cfg` keeps the file as the only word on them. It needs a phone app that sends them; not tried on a real watch.

### Fixed

- Any valid message of the phone counts as a sign of it, so a safety limit can be changed as soon as the limits arrive.
- The Gradle distribution is checked against its SHA-256.
- The CHANGELOG states the tool versions the repository really uses.
- The presence notification no longer says that the plant knows you are in the cell unless the server has just answered a heartbeat: it says waiting, not confirmed or refused, and it vibrates when the confirmation is lost. It needs a phone app that sends the answer back.
- A confirmed order with no answer is reported as unknown ("check the robot before repeating it"), and a late answer is still shown.
- The highest motion preset is tightened step by step from the wrist (fast, medium, slow) instead of asking for the next faster one first.
- A change of a limit, a status or a security request that gets no answer says so, and the last known status stays on the screen meanwhile.
- The watch face asks again when the number of robots expires, so it shows "?" instead of an old count.
- An answer of the assistant no longer wipes the status, and the alarm mark, of the watch face and the tile.
- A later alert no longer replaces a critical one, on the screen or among the notifications, and a notification touched with the app open is removed.
- A critical alert uses its own channel with vibration and asks for it as an alarm, so it can vibrate with the app closed (not tried on a real watch).
- The text of the order stays on the screen between the two taps of the confirmation.
- The notice that the server is stopped only because it restarted comes inside the status too, so it shows when the app is opened or refreshed.
- The check of the relay contract with the phone app reads the current files and compares every path; without the phone repository it says that it was skipped.
- The updater by cable compares versions of three and four numbers and reads the installed version.

### Removed

- The setting `updates.require_release_signature`, which nothing read.

- The README files in the eight languages state the current number of automated tests, 274.

## [0.4.0] - Readable buttons, a stricter version guard and a release start check

### Changed

- The emulator check waits 75 seconds before it takes its screenshot, so the picture shows the first screen of the app and not the start-up of the system.

- READMEs: the safety note says which real machines motion commands have moved (a 3D printer and a pick and place machine, not a CNC or a laser).

### Added

- A picture of the first screen in the README, in the eight languages, from the Wear OS emulator.
- Workflow `Release APK starts` (`.github/workflows/release-smoke.yml`, with `tools/release_smoke.sh`): builds the release APK, signs it with a throwaway key made in the run, starts it twice in an emulator and fails when the app closes. It runs on pull requests that change the app or its build, and by hand. No release key is in it.

### Fixed

- **The version code guard no longer passes when it cannot read the version of the latest release:** a refused read or a release without a readable version is now a failure.
- **Button texts are no longer cut:** the buttons of the watch screen were fixed circles, so a phrase such as "Speak to HYDRA..." was cut. They are now pills as wide as the list, which grow with their text, and the list keeps a side margin that is larger on a round screen. A new test draws the whole screen in the eight languages, round and square, and fails if any text overflows.

## [0.3.9] - Signed-manifest flash status and more watch tests

### Added

- Test the relay listener service on the JVM.
- Test the release feed JSON and the watch-face complication.
- Test the exact limits of the presence heartbeat interval, the alert policy and the complication summary: the 1 and 60 second bounds, the millisecond before and at each limit, a clock that goes back, a repeated start or stop, and every severity without the permission.

### Changed

- The lock of the shared tools records the current text of `tools/status_lights.py` and `tools/universal_readme_check.py`.
- The name and e-mail of the author are now in the file headers.

- **The security status can show that the flash with a signed update manifest is allowed:** the sentence for `updateManifest.flashEnabled` (the option the server and the phone app now have, off by default) is in the status card in the eight languages, so a phone that lists it as lowered is shown as a line instead of a bare id. It stays read only: the watch can only show it, never turn it on or off. Tests cover the id, the attention level, the round trip and the sentence in every language. Whether the phone sends the id is open: its status builder does not list it yet.
- **The instrumented permission test knows the update permission:** the list of permissions the watch app may ask for now includes the one used to hand a verified update to the system installer, so the emulator tests pass again.
- **The shared project tool is refreshed:** `doctor` counts a CHANGELOG note written right under the version heading, and the ecosystem release check reports a clear problem when `repositories` is not a list.
- **The README is regenerated from its source:** the iOS app is listed as SwiftUI in the related repositories, in the eight languages.

## [0.3.8] - Hardening and fixes

- **The shared tool lock no longer names the removed workflow:** `tools/shared_tools.lock.json` drops `dashboard-dispatch.yml`, which is not part of the repository any more.

- **No workflow runs on a timer any more:** the scheduled triggers (and the notice sent to the central dashboard, where there was one) are removed, so GitHub Actions only works on the software of this repository when it changes or when a person starts it.

- **The watch app can be updated from the server of the cell, through the phone, with no GitHub:** when the phone says the server holds a newer version, the watch shows a button; pressing it brings the app over from the phone, and it is installed only when you press again and Android confirms. The file is accepted only when it matches the announced SHA-256, is this app, is signed with the same certificate as the installed one and has a higher version code. It needs the new phone app and a server with `appUpdates.enabled`. Not tried on a real watch.

- **The watch shows four safety limits of the server and can change them in the safe direction:** a new button asks the phone for whether the jog must be armed, whether a reservation must name its controller, whether the motion request of version 2.0 is on and the highest preset it allows. Each line changes with two deliberate taps; the phone applies the change only when it does not lower a protection and otherwise answers that it has to be done in the phone app, where it asks for a typed word and the unlock of the phone. The message and its vectors are in the shared relay contract; eight languages and unit tests. Not tried with a real watch and phone.

## [0.3.7] - The update to the new version installs again

- The update from 0.3.5 now installs: the version code was not raised in 0.3.6, so Android refused it as not newer than the installed app. This version raises it.

## [0.3.6] - The Gradle libraries are updated

- The Gradle libraries are updated (Compose BOM 2026.09.00, AGP 9.5.2, Gradle 9.9.1), and the app compiles against API level 37.1, which the new Compose libraries require; `targetSdk` stays 35.
- **The README says that the presence heartbeat is passed on:** the relay of the phone and the rule of the server exist, both optional and off by default.

## [0.3.5]

- **The notice of a newer version is not renewed by the same version:** a notice for the version already kept no longer rewrites its arrival instant, so it expires three days after it first arrived instead of being kept alive by every repeat.
- **A line on the screen when the server is stopped only because it restarted:** the phone tells whether the stop the server kept across a restart is still waiting for an administrator (a new read-only message, `stop_restored_status`, version 1, on `/hydra-umc/stop-restored/v1`). The watch shows one line in its own language, without sound or vibration, and clears it when the phone says the stop is released or the connection closed. It is shown only while the screen is open: it is not kept, not held for a later screen and not notified. Another version and a flag that is not true or false are refused, and the message is accepted on its own path only. The rules are in the shared contract file with four refused vectors, and the texts are in the eight languages.

- **The note on the release-signature switch is now accurate:** `updates.require_release_signature` in `watch.cfg` is read and tested, but the watch downloads and installs nothing (it has no Internet permission), so the switch has no effect yet; `watch.cfg` now says so instead of describing a refusal that never happens. The checker it will use is unchanged.
- **The watch app no longer asks for the Internet permission and keeps no backup:** it has no connection of its own (everything goes through the paired phone), so the permission is removed from the manifest and from the list the installed-app test allows, and `allowBackup` is off so the last relayed answer and the release notice do not enter a backup.
- **The line about a newer release is on by default now:** `updates.notice_enabled` in `watch.cfg` and the built-in default of `WatchConfig` (`releaseNoticeEnabled`) change from off to on, and so does the default of the relay routing. The phone app sends the notice by default, but the watch only took it when its own switch was on too, so with the shipped defaults the line never reached the screen. It stays a switch: `updates.notice_enabled = false` turns it off. The watch is still only a relay of the phone: no new permission, nothing is downloaded or installed, and the line is shown without sound, vibration or notification. The tests that fixed the old default now fix the new one.

- Build version synchronized with `hydra-umc.project.json` and the repository-native version source.

## [0.3.4]

- **The app compiles against Android API level 37:** the newer Compose libraries need it to build; the behaviour on the watch (`targetSdk 35`, `minSdk 30`) does not change.
- **A line on the screen when the phone knows of a newer release, off by default:** the watch is a relay of the phone and does not look at the release feed itself, so the phone looks at it (the rules that decide what is a newer, trusted release stay in the phone app) and sends a read-only message, `release_notice` (version 1, the number of the release as two to four groups of digits), on `/hydra-umc/release-notice/v1`. The watch takes it only when `updates.notice_enabled = true` in `watch.cfg` (the shipped value is `false`; the alerts option does not switch it on) and shows one line in its own language, for example "New version available: 0.5.2", without sound, vibration or notification. The number is kept apart from the last reply or status for three days and an older number never replaces a newer one, so the line is there the next time the screen opens. Nothing is downloaded or installed from the watch. Another protocol version, a text instead of a number, one group, five groups and a number with anything after it are refused, and the message is accepted on its own path only. The rules are in the shared contract file with two valid and six refused vectors, and the line is in the eight languages.
- **The common words of the apps come from the SDK:** the eight `strings.xml` files carry the `common_<id>` lines that `tools/i18n_common.py render android` writes (100 words in all, written once in HYDRA-UMC-SDK), and the strings of the app that said exactly the same word point at them (`@string/common_<id>`), so the word cannot be written differently here and in the other apps. `tools/extra_checks.py` checks that the lines are the ones of the SDK when the SDK is at hand; the strings that differ in form or in meaning (capitals, a longer wording) stay as they are.
- **The SDK pin and the shared tools are up to date:** the SDK dependency names the newest release tag, and the shared tools are the canonical copies again.
- **A downloaded release can be checked against its signature, with a switch that is off by default:** `watch/update/ReleaseSignature.kt` applies the digest rule of the phone app (the `sha256:` digest of the release feed must match the bytes; a feed without one cannot be compared) and, only when `updates.require_release_signature = true` in `watch.cfg`, also the Ed25519 signature of the release (`<asset>.sig`, base64, over the exact bytes) against the pinned public key of the releases; a missing, malformed or invalid signature is refused. Ed25519 is plain Kotlin on the platform BigInteger and SHA-512, with no library and no private key. Nothing changes while the switch is off. The tests check RFC 8032 test 1, a signature made by the Python reference of the firmware tools, signatures made by the JDK with keys generated in the test, and every verdict; the switch is read by `WatchConfig` and tested.

- **A line on the screen with the phase and the percent of a flash cycle of a board:** the phone reads `canota_progress` from the server (it sends it only to administrators) and pushes it on `/hydra-umc/canota-progress/v1` as a new read-only message, `canota_progress_status` (version 1, a phase of the cycle and a percent from 0 to 100 or none). The watch shows one line in its own language, for example "Sending the image, 40 %", without sound or vibration, and clears it two minutes after the cycle ends. It is shown only while the screen is open: it is not kept (it would replace the last reply or status), not held for a later screen and not notified. A phase this watch does not know, another version and a percent outside 0 to 100 are refused, and the message is accepted on its own path only. The rules are in the shared contract file with five refused vectors, and the texts are in the eight languages.
- **The Wear OS emulator checks run on their own:** the start-up check and the instrumented tests on a round Wear OS emulator now run once a week and on a pull request to main that changes the app or its build files (they were started by hand only), with a Gradle cache and a newer run of the same pull request cancelling the older one. They never run on a push.

- Build version synchronized with `hydra-umc.project.json` and the repository-native version source.

## [0.3.3] - Touches through an overlay ignored, a coverage floor of 69 percent, tests of the notifications and instrumented Wear OS tests

- **README: the platform statement:** a note says that where the README speaks of the CM5 it means the pilot bench that runs today, and that the target platform of HYDRA-UMC, an NVIDIA Jetson Orin NX 16 GB, is a design that has not been built or tested.
- **The unit tests have a coverage floor of 69 %:** the manual `Android coverage` workflow measured 69.9 % of the lines (912 of 1305) twice with the same result, `tools/coverage_floor.json` holds that value rounded down, and the workflow now fails when the total falls below it (`tools/kotlin_coverage.py --floor-file`). Tooling only: no behaviour changes.

- **Touches through an overlay are ignored (on by default):** the screen of the watch drops a touch while another app draws over it. `security.filter_obscured_touches` in `watch.cfg` turns it off. The tile and the presence service are tested on the JVM (`ServicesTest`: presence stays off unless the settings switch it on, the stop action ends it, the tile says unknown, the robots running or the alarm).

- **The line coverage of the unit tests can be measured on demand:** `./gradlew -PhydraUmcCoverage=true testDebugUnitTest createDebugUnitTestCoverageReport` runs the tests with the JaCoCo agent of the Android Gradle plugin (told to include the classes Robolectric loads, or the app shows as never run), and `python tools/kotlin_coverage.py` prints the share of lines run and the files with the most lines no test runs. The manual workflow `android-coverage.yml` does both on a CI runner. No floor is set: a floor comes from a measured value.

- **The notifications are tested:** `AlertNotifierTest` (5 tests) and `RelayNotifierTest` (3 tests) check, with Robolectric, that an alert is posted only as the policy decides, that a critical one stays in the shade when the watch is set so, that the channel is created once with high importance, and that an answer is posted only with no screen open and with the permission.

- **The words of a relayed message and the preferences store are tested:** `RelayTextAndStoreTest` (8 tests, on Robolectric) checks that a known error code of a reply or a status is told in the own words of the watch (headline and detail), that no code or an unknown one keeps the text of the phone, that a code with a headline and no detail keeps the detail of the phone, the one-line summary, and the preferences store (text with its instant, replacement, removal that leaves other keys, a new store of the same name reads what was kept and another name does not).
- **Instrumented tests on a Wear OS emulator (manual workflow):** `app/src/androidTest` holds five checks that need a real Wear OS system and `wear-instrumented.yml` runs them on a round Wear OS 3 emulator: the application ID shared with the phone app for the Data Layer, that the app declares itself a watch app, that it asks only for the permissions of its list (and none for location, contacts, storage, camera or body sensors) and that its launcher activity is the main activity of the app.
- **Build tooling and libraries brought up to date:** the Android Gradle plugin, Kotlin, the Gradle wrapper, the complication, tile and protolayout libraries, kotlinx-serialization and Robolectric move to their newer stable releases with no change in behaviour. The Compose BOM and `core-ktx` stay on their current versions because the newer ones require compiling against a newer Android SDK.

## [0.3.2] - The README says what the tile and the status fields are: the tile with the last state is listed (it was built but missing from the feature list and said to be unbuilt), and the complication no longer says the phone does not... (and 1 more changes)

- **The README says what the tile and the status fields are:** the tile with the last state is listed (it was built but missing from the feature list and said to be unbuilt), and the complication no longer says the phone does not send the number of robots running and the alarm: the phone app sends both with the status it relays. Still not tried on a real watch.

- **The version the phone reports is judged by the same rule as the phone's own update check:** the companion version status accepted only three numbers, so a phone app on a four-component version (`0.8.0.1`) would have been refused. It now uses the shared Kotlin module (`tools/sync_sdk_kotlin.py` keeps the pinned copy identical to the SDK, checked by the validator); a pre-release label or a `v` prefix on the wire is still refused.

## [0.3.1] - The build test of the repository compiles only on CI or when allowed: for the stacks that compile (rust, go, android, flutter, firmware-c), tools/buildtest.py prints BUILDTEST=SKIPPED with exit status 2 on a plain PC, never a... (and 3 more changes)

- **The build test of the repository compiles only on CI or when allowed:** for the stacks that compile (`rust`, `go`, `android`, `flutter`, `firmware-c`), `tools/build_test.py` prints `BUILD_TEST=SKIPPED` with exit status 2 on a plain PC, never a pass; `ALLOW_LOCAL_BUILD=1` allows it and a CI runner always may. The `python` and `node` stacks are not locked.

- **The watch never stops anything by itself:** the README, the architecture picture and the roadmap (in the eight languages) no longer announce a wireless E-STOP button. The only place for a stop is the physical button of the cell; the watch confirms it and warns of it when the server reports it, as a Critical alert with its own vibration. The app has no stop control and the `EStopCommand` message is parsed and ignored.
- **A tile with the last state:** `tile/RobotsTileService.kt` draws the same summary as the complication (robots running, `!` for an alarm, `?` once the state is older than `complication.stale_after_s`, `-` when the phone has not said) from the state kept on the watch, is redrawn when a new status arrives, and a tap only opens the app. `tile.enabled` in `watch.cfg` turns it off. Built by the manual binaries workflow; not tried on a real watch.
- **Smaller release build with R8:** the release variant now shrinks and obfuscates the code; `app/proguard-rules.pro` keeps the generated serializers of the protocol messages so the phone messages still decode.

## [0.3.0] - Push alerts with vibration by severity, an optional presence heartbeat, a two-step confirmation for voice orders and a watch face complication with the robots running

- **Alerts pushed by the phone:** the watch accepts an `alert` on `/hydra-umc/alert/v1` (only while `alerts.enabled` is on), vibrates by severity, shows it marked as outdated once it is older than `alerts.stale_after_s`, and posts a notification: a critical alert stays until opened, a warning only when no screen exists, an info alert never (`transport/AlertPolicy.kt`, `transport/AlertNotifier.kt`). The sender on the phone is still to be written.
- **Presence of the operator, off by default:** with `presence.enabled = true` a button starts a foreground service that sends a numbered `presence_heartbeat` every `presence.interval_s` seconds and one last with the state `left` when the operator ends it on purpose (`transport/PresenceHeartbeatPolicy.kt`, `transport/PresenceHeartbeatService.kt`). The watch never decides what a lost heartbeat means; that belongs to the server, which has no such rule yet.
- **Two-step confirmation of a spoken order, off by default:** with `confirm.enabled = true` a reply that asks for confirmation and brings a token is offered as a button; a first tap arms it and a second one inside the window sends a `voice_confirm` once, never retried (`transport/TwoStepConfirmation.kt`). The token lives only in the memory of the screen, is capped by `confirm.max_validity_s` and is removed from everything the watch stores or holds. The relay on the phone and in the server is still to be written.
- **A watch-face complication with the robots running or the alarm:** `complication/RobotsComplicationService.kt` shows the number of running robots, `!` while an alarm is active and `?` once the last state is older than `complication.stale_after_s`; it never invents a count the phone did not give. The status gains the optional `robotsRunning` and `alarmActive` fields, which the phone does not send yet.
- **The settings of these features are in a file:** `app/src/main/assets/watch.cfg` (every number kept inside its range, a broken line keeps the default, presence and confirmation off), read by `WatchConfig`.
- The strings of the new features are in the eight languages, and `docs/PUSH_PRESENCE_CONFIRMATION.md` describes the messages the phone and the server have still to handle.

## [0.2.9] - The last reply or status is kept on the watch and a message that arrives with no screen is shown as a notification, with an ambient mode

- **The last reply or status is kept on the watch:** `transport/LastRelayStore.kt` stores it with the instant it arrived; a screen created later shows it already marked as last known and possibly outdated, by the same rule as a live one, and the voice button stays withheld until the phone is heard from again.
- **A message that arrives with no screen is shown as a notification:** an answer always, a status only when it is not nominal, and only when the operator has allowed notifications (asked once on Wear OS 4 and later); opening the app removes the notification.
- **Ambient mode:** while the watch is in ambient mode the screen draws only the last state, whether it is outdated and the time, with no buttons.
- A tile and a complication that read the kept state are not built yet: they need extra Wear OS libraries and a watch to try them on.
- Unused imports of the build helper removed.

## [0.2.8] - The watch can ask the phone for the security status of the server, read only, from a button, and the screen is tested with Robolectric

- **A button asks the phone for the security status:** **Server security** sends an empty request on `/hydra-umc/server-security-request/v1` (retried like the status request) and the answer of the phone is shown as before. HYDRA-UMC-ANDROID-CONTROL now answers it, and the vectors of the message are in `watch_relay_contract.json`, identical in both repositories. The button is in the eight languages.


- **The watch can show the security status of the server, read only:** a new message `server_security_status` on its own path (`/hydra-umc/server-security/v1`) carries the options that are on a value that lowers the protection, how many are fixed by the environment, the active clients and the failed sign-ins. The watch checks it (version, at most 16 ids of the form `section.key`, counts from 0 to 100000, 8 KiB at most), shows it in its own language without speaking or vibrating, and has no message that writes anything. The sender is the paired phone, which is still to be written (see `docs/SERVER_SECURITY_STATUS.md`).

- **The screen is tested with Robolectric:** six tests start the main screen, relay a status from the phone and check what is shown, that a known error code is shown in the language of the watch, that an answer nobody asked for is ignored and that voice stays withheld until the phone has been heard from.

## [0.2.7] - The relay contract as a shared file with the phone app, the scripts naming the package once and the universal README

- **The relay contract is a shared file:** `docs/watch_relay_contract.json` (identical in the phone app repository) lists valid and invalid messages and the limits, and a test runs every one of them through the parser of the watch.

- **README in the universal layout:** the README and its seven translations follow the layout that the four families share (22 sections in a fixed order), with an architecture picture and a repository-structure picture drawn from `docs/architecture.json` and `docs/structure.json`; the CI validator checks both pictures and the file tree.

- **The layout of the README is checked in the CI:** the validator runs `tools/universal_readme_check.py` and lists, as a warning, what differs from the universal layout of the README.
- `run.sh` and `run.bat` name the package and the activity once, in variables, like the update scripts.
- The README in the eight languages lists the three groups of JUnit tests that `build` runs (`haptics`, `protocol`, `transport`) and no longer says that `-PhydraUmcReadOnly=true` protects the version: the Gradle build never changes it, and the flag has no effect.

## [0.2.6] - A reply that arrives with the screen gone is no longer lost

- **A reply that arrives with the screen gone is no longer lost.** On Wear OS the activity is destroyed as soon as the wrist is lowered; the listener service only sent a local broadcast, which then had no receiver. The service now holds the newest messages in `RelayInbox` (at most 8, none older than 10 minutes, nothing held while the screen exists) and the screen shows them when it is created again; an answer is shown even though the question was asked before the screen was created, and a held message is neither spoken nor vibrated, because it is not news any more. Checked on a plain JVM (9 tests); the Android glue has not been tried on a real watch, and no notification is posted yet.
- Cleanups: the strings `tagline` and `voice_captured` that nothing used are gone from the eight languages, and the test button of the screen plays through the haptic player of the activity instead of building a second one inside the composable.
- Building no longer changes the version; raising it is the explicit `bump` command (`python tools/hydra_project_tool.py bump`). The build scripts only report the version they built, and CI fails if a build script runs a bump.
- The banner follows the animated style of the ecosystem banners, with the name, the kind and the technologies of the project.
- Added `tools/hydra_project_tool.py`: the same `validate`, `test`, `version`, `status` and `bump` commands in every repository. The checks run with `HYDRA_UMC_CI=1` and fail if the version changes; only `bump` changes it.

## [0.2.5] - Messages from the phone can no longer escape the parser

- **Message type:** a message whose `type` was an object or a list raised an `IllegalArgumentException` instead of the parser's own error, so a listener that catches only the parse error was taken down by one such message. It is now a parse error.
- **Size:** a message longer than 8 KB is refused before it is parsed; a deeply nested document used to overflow the stack (an `Error`, which no handler of the parse error catches).
- **Blank replies:** a reply made only of blanks and longer than the 500 character limit was cut to "blanks plus an ellipsis" and accepted; blankness is now checked before the cut.
- 15 new tests: wrong field types, exact limits of every field, request id and companion version formats, unknown fields, round trip of quotes and non-Latin text, and what the relay forwards.

## [0.2.4] - Reliable voice replies, level-driven haptics, working run and update scripts

- **Voice replies:** the watch remembers the request it is waiting on, ignores a late answer to an older question (it used to be shown and spoken as the answer to the newest one) and, after 20 seconds without an answer, says the phone is unavailable and vibrates instead of staying on "sending". An answer longer than the 500 characters the watch shows (the Server allows 600) is cut with an ellipsis instead of being dropped.
- **Haptics:** the vibration now follows the message level (a critical Server temperature gives the critical pattern, warning and offline give the warning pattern) instead of a single soft pulse for everything without an error code.
- **Protocol:** an unknown status level from a newer sender falls back to "attention" instead of discarding the whole message.
- **Text to speech:** the first reply that arrives while the speech engine is still starting is spoken as soon as it is ready instead of being lost, and the freshness timer only runs while the screen is visible.
- **Scripts:** `run.sh`/`run.bat` and `update-from-github.sh`/`.bat` used the watch package name for the launch and the update check, but the app is installed under the shared application id `com.hydraumc.control`, so the app never launched and the updater always reported "not installed". They now use the real component, and the updater refuses a device that is not a watch because the phone and watch share the id. `gradlew` is executable in the repository.
- **Manifest:** the app is no longer declared standalone (voice and status need the paired phone today), and its maturity reads functional.
- **Docs:** the README no longer advertises the wireless E-STOP with a latency figure (it is planned, not built), the directory tree lists only real folders, the confirmation flow is documented as not wired yet, and outdated code comments are corrected (70 tests).

## [0.2.3] - Portuguese interface and README, translation parity tests

- **Portuguese interface:** the watch app is now available in Portuguese (`values-pt/strings.xml`, all 22 strings), picked automatically when the watch language is Portuguese; the interface now covers 8 languages and a README in Portuguese (`README_por.md`) joins the other translations.
- **Translation tests:** `LocalizedStringsTest` checks that every language file defines exactly the English keys and the same format specifiers, so a missing string or a broken placeholder fails the unit tests instead of showing up on the wrist (64 tests).
- **Docs:** the test count in the README was out of date and is corrected.

## [0.2.2] - Companion gate

- The voice button is disabled, with a hint in all seven languages, until the phone companion has sent a message, and again once its last message is stale; the status refresh stays available.

## [0.2.1] - Real haptics wired to actual relay events

- `HapticAlertPlayer` was only ever reachable from a manual "test" button -
  no real event actually triggered a vibration pattern. `MainActivity` now
  plays a real pattern on every real outcome it already surfaces: an
  `AssistantReply`/`SystemStatus` arriving with a known `errorCode` (e.g.
  `connection_unavailable`/`offline`) plays the WARNING pattern, one
  arriving clean plays INFO, and a relay send failing locally because no
  paired phone is currently reachable (voice turn or status request) plays
  WARNING too - the same real "connection lost" condition, just detected on
  the watch instead of reported by the phone. No new patterns invented;
  this only wires the existing CRITICAL/WARNING/INFO waveforms to real,
  already-implemented events.

## [0.2.0] - Pure WatchRelayRouting.decide() extracted, paired-phone relay, voice-ready surface and real haptics

- **New `WatchRelayRouting.decide()`** (`transport/WatchRelayRouting.kt`) -
  found on code review:
  `WatchRelayListenerService.onMessageReceived()` inlined its own routing
  decision (path filter -> parse -> message-type filter) directly in the
  one Android-framework-coupled class under `transport/`, unlike
  `RelayRetryPolicy`/`LastKnownStateCache`, which this project's own
  README explains were deliberately extracted into pure, JVM-testable
  classes for exactly this reason. `onMessageReceived()` is now a thin
  Android adapter calling this pure decision function. 6 new JVM unit
  tests (no emulator/watch needed): a real forwarded `AssistantReply`/
  `SystemStatus`, an unrelated path dropped, malformed bytes dropped, a
  message failing real protocol validation dropped, and a real,
  validly-parseable message of the wrong type (`EStopCommand`) dropped
  even on a matching relay path. `./gradlew test` passes.

- **CI compilation** - imported the existing `SyncMessage.toJson` extension
  into `WatchRelayTransport`, so the Data Layer voice-turn payload compiles
  correctly on a clean GitHub Actions runner.

- **Paired phone relay** - `WatchRelayTransport` and
  `WatchRelayListenerService` now use the official Wear OS Data Layer for
  bounded voice turns and system-status cards. Android Control owns the
  encrypted Server session; no Server JWT or Voice UI token reaches Watch.
- **Release-pairing protection** - Watch and Android Control deliberately use
  the same application ID and require the same signing certificate, as
  enforced by Data Layer. Added an ignored release-key configuration template.

- **Voice-ready Watch surface** - explicit microphone permission and system
  speech recognition are available from **Speak to HYDRA-UMC**. Recognised
  text is sent through the paired authenticated gateway; replies/status are
  displayed and can be spoken locally. Voice still cannot actuate a robot.
- **AI/status contract** - `voice_turn`, `assistant_reply` and
  `system_status` now carry bounded text, correlation IDs, status levels and
  confirmation metadata. `docs/VOICE_AI_PROTOCOL.md` defines the safe route
  through HYDRA-UMC-VOICE-UI and the Cognitive Node.
- **Real on-watch haptics** - `HapticAlertPlayer.kt` now sends the existing,
  tested severity waveforms to Wear OS's actual `Vibrator` service. The home
  screen includes a deliberately informational **Test haptic alert** button
  for provisioning checks; it has no server connection and cannot issue an
  E-STOP or any robot command.
- Added the matching Android resources in English, Japanese and Chinese.

- New `app/src/main/res/values-zh/strings.xml` and
  `app/src/main/res/values-ja/strings.xml` - full translation of all 3
  string resources (`app_name`, `tagline`, `status_placeholder`). No code
  changes needed - Android resolves the new locale folders automatically
  once they exist, same as sibling repo HYDRA-UMC-ANDROID-CONTROL.
  Verified with a real Python XML parse: 3/3 keys present in `values/`,
  `values-zh/`, and `values-ja/` alike, zero gaps.
- New `README_zho.md` / `README_jpn.md` documentation translations, plus
  the 5 existing README files' language selectors updated to link them.

---

## [0.1.9] - A real cancellation gate, and error text no longer stuck in English

- `cancelPendingRetries()` only ever called
  `Handler.removeCallbacksAndMessages(null)`, which cancels a `Runnable`
  already queued on that Handler but can never touch a Play Services
  `getCapability()`/`sendMessage()` call already in flight - that
  listener's own callback fired regardless, and on a retryable failure
  would schedule a brand-new retry via `Handler.postDelayed` AFTER
  cancellation already ran, exactly as if it had never happened. Add
  `CancellationGate` (new, real, JVM-testable-on-its-own class, same
  convention as `RelayRetryPolicy`/`pickCompanionNode`): every in-flight
  Play Services listener now captures its own generation before starting
  and refuses to invoke its result or schedule anything further once
  that generation is stale.
- `AssistantReply`/`SystemStatus` gained an optional `errorCode`
  field - a stable, never-translated protocol identifier for
  HYDRA-UMC-ANDROID-CONTROL's own WatchVoiceRelayService system-error
  fallback text (a connection timeout, no paired Server session, ...),
  which that phone generates locally, in English, with no access to
  this watch's own locale - as opposed to a real AI reply's own `text`,
  which is already correctly localized upstream and needs no
  translation here. A known `errorCode` is now resolved to a real
  localized string from this app's own 7-language `strings.xml`
  (`errorCodeToStringRes()`/`errorCodeToDetailStringRes()`) instead of
  ever speaking/showing the phone's own English fallback text. `null`
  (every real AI reply, and any code an older/newer build doesn't
  recognize) keeps using the message's own `text`/`headline`/`detail`
  exactly as before.
- Add real regression coverage: `CancellationGateTest` (the exact
  before/after-resolve cancellation scenario described above) and `ErrorCodesTest`, plus new `SyncMessageTest`
  cases covering `errorCode`'s backward/forward compatibility (a message
  with no `errorCode` at all, a real known one, and an unrecognized
  future one all parse correctly).

## [0.1.8] - Relay only ever sends to a verified companion node, and cancels retries on close

Found on code review, P2:

- **Companion-verified node selection.** `WatchRelayTransport.send()`
  picked `connectedNodes.firstOrNull()` - ANY connected node, with no
  proof it was actually running the companion app. Two connected nodes,
  only one with HYDRA-UMC-ANDROID-CONTROL installed, could send to the
  wrong one. Now queries a real `CapabilityClient` for the
  `hydra_umc_phone_companion` capability (declared in HYDRA-UMC-ANDROID-
  CONTROL's own new `res/values/wear.xml`) and only ever picks from
  nodes that capability actually verified - `pickCompanionNode()`
  additionally prefers a nearby (directly Bluetooth-reachable) node over
  a cloud-relayed one when more than one qualifies.
- **Retry cancellation on lifecycle teardown.** A deferred retry
  (`sendWithRetry`'s own `handler.postDelayed`) had no way to be
  cancelled - only a max-attempt counter bounded it, so a pending retry
  from before the screen closed still fired later against an already-
  destroyed `MainActivity`. New `WatchRelayTransport.cancelPendingRetries()`,
  called from `MainActivity.onDestroy()`.
- 4 new tests (`PickCompanionNodeTest`) covering no-nodes, a single node,
  nearby-preferred-over-relayed, and the no-nodes-nearby fallback.

Verified with `./gradlew testDebugUnitTest assembleDebug` (this repo's
own real build command) - all unit tests pass and the debug APK builds.
The paired HYDRA-UMC-ANDROID-CONTROL side was also verified with its own
`./gradlew assembleDebug` after adding the new capability declaration.

## [0.1.7]

- **Fixed CI**: the 0.1.6 French/Italian string additions contained
  unescaped apostrophes from real elisions (`l'alerte`, `L'autorisation`,
  `n'est`, `l'état`, `l'accesso`, `l'autorizzazione`, `l'input`) - valid
  well-formed XML (caught nothing in the earlier `xml.dom.minidom` check),
  but Android's own string-resource format requires an apostrophe inside
  string content to be escaped as `\'`, and AAPT2 failed
  `:app:mergeDebugResources` with "Invalid unicode escape sequence" on
  every one of them. Escaped all 8 occurrences across `values-fr/` and
  `values-it/`. Verified: `./gradlew test` - BUILD SUCCESSFUL.

## [0.1.6]

- **UI localization gap closed** - `app/src/main/res/values-ja` and
  `values-zh` were each missing 5 of the 17 real string keys (`voice_sending`,
  `voice_phone_unavailable`, `status_refresh`, `status_loading`,
  `status_phone_unavailable`), added later to the English base without a
  matching translation pass; both now translate all 17. `values-es`,
  `values-fr`, `values-de`, and `values-it` did not exist at all - the app
  silently fell back to English on those locales despite the rest of the
  HYDRA-UMC ecosystem shipping all 7 languages. Added full real translations
  for all four, bringing HYDRA-UMC-WATCH to the same 7-language coverage as
  every other UI in the ecosystem.

## [0.1.5] - Made Gradle read-only for versioning; build.bat/build.sh are the sole release flow

- **`app/build.gradle.kts`** - previously bumped `version.properties` at
  Gradle CONFIGURATION time on *any* real task (`assembleDebug`,
  `installDebug`, `compileDebugKotlin`, ...), guarded only by
  `-PhydraUmcReadOnly=true`/`HYDRA_UMC_CI=1`. A plain dev build run
  without that flag silently advanced the native version with no
  matching manifest/CHANGELOG update - the exact version-mirror drift
  class this ecosystem's convention exists to prevent. Gradle now only
  *reads* `version.properties`; it never writes it.
- **`build.bat`/`build.sh`** - now the sole source of a real version
  bump: `bump_manifest_version.py` (native version + manifest) and the
  new `bump_version_code.py` (the separate, always-monotonic Android
  `versionCode`) run first, then Gradle runs with
  `-PhydraUmcReadOnly=true` - now purely informational, since Gradle
  itself no longer has bump logic to suppress, but kept so a build
  invoked with the old flag still behaves as expected.
- `CI_VALIDATION=PASS`.

## [0.1.4] - Real relay reconnection policy and last-known-state cache

- **`transport/RelayRetryPolicy.kt`** (new) - a real, pure exponential-backoff
  policy (`delayBeforeAttemptMs()`/`shouldRetry()`) for a relay send, capped
  at a real maximum delay rather than growing unbounded. No Android
  dependency - testable on a plain JVM, same standard as `SyncMessage.kt`/
  `HapticPatterns.kt`.
- **`transport/LastKnownStateCache.kt`** (new) - a real cache of the most
  recently received `AssistantReply`/`SystemStatus`/`Alert`, with real
  staleness tracking (`isStale()`/`ageMs()`) so an old cached state is never
  presented as a current one - the exact risk called out for a relayed
  `Alert` on a since-disconnected watch.
- **`WatchRelayTransport`** now retries a failed send (most commonly: no
  paired phone node connected yet) using `RelayRetryPolicy`'s own delays via
  a real `android.os.Handler`, instead of failing on the first attempt.
- **`MainActivity`** now records every real relayed status/reply into a
  `LastKnownStateCache` (5-minute staleness window) and shows a real
  "last known - may be outdated" indicator once it goes stale, rather than
  leaving an old status looking indistinguishable from a fresh one.
- New `status_stale` string resource, added to `values/`, `values-ja/` and
  `values-zh/`.
- 15 new JUnit tests (`RelayRetryPolicyTest.kt`: 8, `LastKnownStateCacheTest.kt`: 7)
  = 33 total, all passing (`./gradlew testDebugUnitTest`), wired into
  `build.sh`/`build.bat` alongside the existing suite. `assembleDebug` also
  verified real end to end as part of the same build.

## [0.1.2] - Real v0: haptic alert patterns and the sync-message protocol

- **`app/src/main/java/com/hydraumc/watch/haptics/AlertSeverity.kt`** /
  **`HapticPatterns.kt`** - the "Haptic Alerts" Key Feature: a real,
  differentiated vibration waveform per severity (`CRITICAL`/`WARNING`/`INFO`),
  in the on/off-duration-pair format `VibrationEffect.createWaveform()`
  expects. Plain data, no `Vibrator` API call - testable on a plain JVM,
  no watch hardware needed.
- **`app/src/main/java/com/hydraumc/watch/protocol/SyncMessage.kt`** - the
  message shapes carried over the "WebSocket Sync" arrow in the Wearable
  Sync Flow diagram: a `kotlinx.serialization`-backed sealed class
  (`EStopCommand`, `Alert`) with real JSON encode/decode and explicit,
  readable errors for malformed/unknown messages - independent of
  actually opening the socket.
- 12 real JUnit tests (`HapticPatternsTest.kt`, `SyncMessageTest.kt`),
  wired into `build.sh`/`build.bat` via `./gradlew testDebugUnitTest`.
- Added the `kotlinx-serialization-json` dependency and Kotlin
  serialization Gradle plugin (small, justified addition for the real
  protocol codec above).
- **Fixed a real version-drift bug**: the version bump used to live in two
  places at once - `app/build.gradle.kts` bumped `version.properties`
  itself at Gradle configuration time (so *any* Gradle invocation, not
  just a real build, silently advanced it), while `build.sh`/`build.bat`
  also called `bump_manifest_version.py` separately. Between the two,
  `hydra-umc.project.json` had drifted 2 real builds behind
  `version.properties` with no way to catch up automatically. Fixed by
  making `build.sh`/`build.bat` the single source of the real bump
  (`bump_manifest_version.py` for `versionMajor`/`Minor`/`Patch` in
  lockstep with the manifest, `bump_version_code.py` for `versionCode`),
  then invoking Gradle with `-PhydraUmcReadOnly=true` so its own
  version-bump code path - which still exists, for
  `tools/build_test.py`'s compile-only CI check - stays inert during a
  real build.
- Added the no-autoclose-on-double-click behavior common to the rest of
  the ecosystem's scripts.

Still out of scope: the real WebSocket transport (opening the connection
to HYDRA-UMC-SERVER, pairing/auth), wiring the vibration patterns above
into the actual `Vibrator` service call, and the glanceable status screen
itself - all need a running server and/or a real watch/emulator to
exercise end to end.

## [0.0.0] - Initial scaffolding

- **Standalone Wear OS Gradle project** (`settings.gradle.kts`,
  `build.gradle.kts`, `gradle/libs.versions.toml`) - same Gradle 9.7.0 /
  Kotlin 2.2.10 / AGP 9.3.1 toolchain pin as sibling repo
  HYDRA-UMC-ANDROID-CONTROL, reused rather than reinvented.
- **`app/build.gradle.kts`** - real app module: `applicationId
  com.hydraumc.watch`, `minSdk 30` (Wear OS 3 baseline), `compileSdk 36`,
  `targetSdk 35`, the same version-bump block as
  ANDROID-CONTROL adapted to this module.
- **`MainActivity.kt`** - a real Jetpack Compose for Wear OS screen
  (`androidx.wear.compose.material` - Wear's own `MaterialTheme` /
  `Scaffold` / `TimeText`, distinct from the handheld
  `androidx.compose.material3` the phone app uses) rendering the app name,
  live `BuildConfig.VERSION_NAME`, and a pairing-status placeholder.
- **`AndroidManifest.xml`** - declares `android.hardware.type.watch` and
  `com.google.android.wearable.standalone` so the app runs on-wrist
  without requiring a paired phone companion to launch.
- **`build.sh` / `build.bat`** - `gradlew assembleDebug`.
- **`run.sh` / `run.bat`** - `gradlew installDebug` + `adb shell am start`
  against a connected device/emulator.
- The real safety-dashboard features described in the README (wireless
  E-STOP, differentiated haptics, live swarm status, JWT pairing) are the
  next milestone - they need a real WebSocket connection to
  HYDRA-UMC-SERVER.
