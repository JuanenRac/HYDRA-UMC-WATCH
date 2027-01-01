#!/usr/bin/env python3
# =============================================================================
# HYDRA-UMC-WATCH - Paired phone relay contract verification
# Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
# GPL-3.0-or-later - see LICENSE
# =============================================================================
"""Statically verify the Watch/Android Data Layer safety boundary.

It is intentionally independent of a physical watch. Pairing, radio and STT
still need hardware evidence, but a source drift must not silently change a
path, package ID or listener declaration before that phase.

Both repositories have to be side by side; without the phone repository there is
nothing to compare with and the check says that it was skipped.
"""

from __future__ import annotations

import json
import re
import sys
from pathlib import Path


ROOT = Path(__file__).resolve().parent.parent
APPLICATION_ID = 'applicationId = "com.hydraumc.control"'
PATH_LITERAL = re.compile(r'"(/hydra-umc/[a-z0-9/-]+/v[0-9]+)"')


def fail(message: str) -> None:
    print(f"PAIRED_RELAY_CONTRACT=FAIL {message}", file=sys.stderr)
    raise SystemExit(1)


def read(path: Path) -> str:
    try:
        return path.read_text(encoding="utf-8")
    except OSError as exc:
        fail(f"cannot read {path}: {exc}")


def require(text: str, fragment: str, description: str) -> None:
    if fragment not in text:
        fail(description)


def sources(root: Path) -> str:
    return "\n".join(read(p) for p in sorted((root / "app" / "src" / "main" / "java").rglob("*.kt")))


def verify(root: Path, android: Path) -> str:
    """Returns the PASS line, or SKIP when the phone repository is not there; exits with FAIL on a drift."""
    if not (android / "app" / "build.gradle.kts").is_file():
        return f"PAIRED_RELAY_CONTRACT=SKIP {android.name} is not next to this repository: nothing to compare with"
    require(read(root / "app" / "build.gradle.kts"), APPLICATION_ID, "Watch applicationId must match Android Control")
    require(read(android / "app" / "build.gradle.kts"), APPLICATION_ID, "Android Control applicationId changed")
    for repo, owner in ((root, "Watch"), (android, "Android Control")):
        require(read(repo / "app" / "build.gradle.kts"), "libs.play.services.wearable", f"{owner} lacks the official Wear Data Layer dependency")
        manifest = read(repo / "app" / "src" / "main" / "AndroidManifest.xml")
        require(manifest, "com.google.android.gms.wearable.MESSAGE_RECEIVED", f"{owner} lacks a Wear message listener")
        require(manifest, 'android:pathPrefix="/hydra-umc/"', f"{owner} listener path prefix drifted")
    contract = "docs/watch_relay_contract.json"
    if json.loads(read(root / contract)) != json.loads(read(android / contract)):
        fail(f"{contract} differs between the two repositories")
    watch_code, phone_code = sources(root), sources(android)
    watch_paths, phone_paths = set(PATH_LITERAL.findall(watch_code)), set(PATH_LITERAL.findall(phone_code))
    if not watch_paths:
        fail("no relay path found in the watch")
    if watch_paths != phone_paths:
        fail(f"relay paths differ: only in the watch {sorted(watch_paths - phone_paths)}, only in the phone {sorted(phone_paths - watch_paths)}")
    relay = "".join(read(p) for p in sorted((android / "app" / "src" / "main" / "java").rglob("WatchRelay*.kt"))
                    ) + "".join(read(p) for p in sorted((android / "app" / "src" / "main" / "java").rglob("WatchVoiceRelayService.kt")))
    require(relay, "postWatchVoiceTurn(turn)", "voice route must use Server relay")
    require(relay, "getWatchSystemStatus()", "status route must use Server")
    if "postRobotCommand" in relay or "sendAtomicCommand" in relay:
        fail("Watch relay must not invoke robot control")
    return f"PAIRED_RELAY_CONTRACT=PASS package=com.hydraumc.control paths={len(watch_paths)} robot_commands=0"


def main() -> int:
    print(verify(ROOT, ROOT.parent / "HYDRA-UMC-ANDROID-CONTROL"))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
