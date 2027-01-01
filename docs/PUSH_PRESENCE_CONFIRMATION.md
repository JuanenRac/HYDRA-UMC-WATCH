# Pushed alerts, operator presence and two-step confirmation

The watch side of three features that need the paired phone (HYDRA-UMC-ANDROID-CONTROL) and, for the last two, the server. The
watch checks every message below with the same parser as the rest of the protocol (`protocol/SyncMessage.kt`); the settings are in
`app/src/main/assets/watch.cfg`. Presence and confirmation are **off by default**.

## 1. Alerts pushed to the wrist (phone -> watch)

* Path `/hydra-umc/alert/v1`, body `{"type":"alert","severity":"CRITICAL|WARNING|INFO","message":"<1-280 characters>"}`.
* An alert is accepted on that path only (not on the assistant path) and only while `alerts.enabled` is on.
* The watch vibrates by severity, shows the alert marked as outdated once it is older than `alerts.stale_after_s`, and posts a
  notification: a critical one stays until opened (`alerts.critical_persistent`), a warning only when no screen exists, an info
  alert never.
* A critical alert has its own notifications and channel (with vibration), so a later alert does not replace it; the screen keeps
  the last three alerts and never drops a critical one for a less serious one.

## 2. Presence of the operator (watch -> phone)

* Path `/hydra-umc/presence/v1`, body `{"type":"presence_heartbeat","protocolVersion":1,"sequence":<n>,"intervalSeconds":<1-60>,"state":"PRESENT|LEFT"}`.
* Sent every `presence.interval_s` seconds while the operator has switched the presence on (a foreground service with a
  notification and a stop button); `sequence` rises by one per heartbeat, so a gap can be seen. Ending on purpose sends one last
  heartbeat with `LEFT`, so a deliberate leave is told apart from a loss. Heartbeats are never retried.
* The watch never decides what a lost heartbeat means: the phone passes it to the server (only while its relay switch is on) and
  the server decides (warn, slow down, pause, stop) behind its own switch.
* The phone brings the answer back on `/hydra-umc/presence-status/v1`:
  `{"type":"presence_status","protocolVersion":1,"sequence":<n>,"result":"confirmed|refused"}`. `refused` means that the server or
  the phone does not register the presence; when nobody can answer, no message is sent. The notification and the screen say
  "confirmed" only while such an answer is recent (three intervals, at least 15 s); otherwise they say waiting, not confirmed or
  refused, and losing the confirmation vibrates. Not tried on a real watch.

## 3. Two-step confirmation of a spoken order

* The assistant reply may carry `confirmationToken` (16-1024 characters of `A-Za-z0-9._~+/=-`) and `confirmationValiditySeconds`
  (1-300) next to `requiresConfirmation`. The token is held only in the memory of the live screen, for at most
  `confirm.max_validity_s`, and is never stored, notified or spoken.
* With `confirm.enabled`, the screen shows a button: the first tap arms it, a second tap not sooner than `confirm.min_gap_ms` and not
  later than `confirm.second_tap_window_s` sends once, never retried, on `/hydra-umc/voice-confirm/v1`:
  `{"type":"voice_confirm","requestId":"<new id>","confirms":"<id of the reply>","confirmationToken":"<token>"}`.
* The answer is expected as an assistant reply with the new `requestId`. The watch cannot move a robot: the phone must have a
  session and the reservation of the robot before it sends the confirmation to the server. A confirmation with no answer is
  reported as unknown, and a late answer is still shown.

## 4. Complication

`complication/RobotsComplicationService.kt` reads the last status kept on the watch and shows `robotsRunning` as a number, `!`
while `alarmActive` is true and `?` once the status is older than `complication.stale_after_s` (an alarm of the watch asks the
face to read again at that moment). `robotsRunning` (0-10000) and `alarmActive` are optional fields of the status of the phone;
without them the complication shows `-`. The status may also carry `stopRestored`, shown as a line on the screen.

`tile/RobotsTileService.kt` is a tile with the same summary and the same rules (read only, a tap opens the app); `tile.enabled = false` in
`watch.cfg` turns it off.
