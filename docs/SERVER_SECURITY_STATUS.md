<!-- =============================================================================
HYDRA-UMC-WATCH - The read-only security status of the server
Copyright (C) JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
GPL-3.0-or-later - see LICENSE
============================================================================= -->

# The security status of the server, on the wrist

The watch can show what the options of security of the server and its history of connections say. It is **read only**: the watch has no message that
writes an option, and the sender is the paired phone, which reads the server as an administrator. Nothing in this message can change anything.

## How it is asked and answered

The watch has a button, **Server security**, that sends the phone an empty request on `/hydra-umc/server-security-request/v1` (it may be retried: it is idempotent).
HYDRA-UMC-ANDROID-CONTROL reads `GET /api/admin/server-config` and `GET /api/connections/clients` with the session of the person who signed in on the phone
and answers on `/hydra-umc/server-security/v1`. An account that may not read them (the server answers `403`), a server that does not answer, or an answer without
the options is told to the watch as the same "offline" status card that a failed status request gets. The phone writes nothing to the server.

## The message

Path of the Data Layer: `/hydra-umc/server-security/v1`. Phone to watch, JSON with the type `server_security_status`:

```json
{"type": "server_security_status", "protocolVersion": 1, "loweredSwitches": ["health.open", "camera.open"], "lockedSwitches": 2, "activeClients": 3, "failedLogins": 1}
```

| Field | Meaning |
|---|---|
| `protocolVersion` | `1`. Any other value is refused. |
| `loweredSwitches` | The `section.key` ids of the options that are on their value that lowers the protection of the server (`health.open`, `connections.recordAddress`, `camera.open`, `websocket.allowQueryToken`, `logging.redactSecrets`, `camera.credentialsViaEnv`, `install.newInstallTls`, `updateManifest.flashEnabled`: the flash with a signed update manifest, shown only; the watch never turns it on or off). At most 16, no repeats, each `letters.letters`. An id this build does not know is shown as it is. Empty: every option is protected. |
| `lockedSwitches` | How many options the environment of the server fixes (0 to 100000). |
| `activeClients` | Clients with an active session in the history of connections (0 to 100000). |
| `failedLogins` | Failed sign-ins in the history (0 to 100000). |

A message longer than 8 KiB, or that breaks any rule above, is dropped. It is accepted only on its own path, and the paths of the assistant and of the
status do not accept it. The watch shows it as lines of text in its own language (it neither speaks nor vibrates: it is a glance, not an alert).

## Four safety limits, changed from the wrist only in the safe direction

Besides the read-only status above, the watch can ask for four safety limits of the server (`/hydra-umc/safety-limits-request/v1`) and the phone answers on
`/hydra-umc/safety-limits/v1` with a `safety_limits_status`: whether the jog must be armed, whether a reservation must name its controller, whether the motion
request of version 2.0 is on and the highest preset it allows (and, read only, the audit interval). Each line is a button: the first tap arms it, a second tap on
the same line (not sooner than half a second, not later than six seconds) sends a `safety_limits_change` on `/hydra-umc/safety-limits-change/v1`, once and never
retried. The phone applies it only when it does not lower a protection; a change that would lower one is answered with `needs_phone` and is made in the phone app,
which asks for a typed word and the unlock of the phone. The numbers (size of a jog, bed, ceilings of the tool speed) are changed on the phone. The vectors are in
`watch_relay_contract.json`; not tried with a real watch and phone.

## What is still open

The vectors of this message are in `watch_relay_contract.json`, which this repository and HYDRA-UMC-ANDROID-CONTROL keep identical; each runs them against its own
code. Not tried with a real watch and phone.
