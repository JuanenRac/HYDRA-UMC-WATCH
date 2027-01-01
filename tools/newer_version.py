#!/usr/bin/env python3
# =============================================================================
# HYDRA-UMC-WATCH - tools/newer_version.py
# Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
# GPL-3.0-or-later - see LICENSE
# =============================================================================
"""Used by update-from-github: exits with 0 when the release tag is newer than the installed version, 1 when it is not or cannot be read.

A version has three or four groups of digits (0.7.9, 0.8.0.1); a missing fourth group counts as 0. The text of the installed version may
come with the spaces that `adb shell dumpsys` writes around it.
"""
from __future__ import annotations

import re
import sys

PATTERN = re.compile(r"v?(\d+)\.(\d+)\.(\d+)(?:\.(\d+))?")


def parse(text: str) -> tuple[int, ...] | None:
    match = PATTERN.fullmatch(text.strip())
    return tuple(int(part or 0) for part in match.groups()) if match else None


def is_newer(installed: str, tag: str) -> bool:
    old, new = parse(installed), parse(tag)
    return bool(old and new and new > old)


if __name__ == "__main__":
    raise SystemExit(0 if len(sys.argv) == 3 and is_newer(sys.argv[1], sys.argv[2]) else 1)
