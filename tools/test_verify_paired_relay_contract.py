# =============================================================================
# HYDRA-UMC-WATCH - tools/test_verify_paired_relay_contract.py
# Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
# GPL-3.0-or-later - see LICENSE
# =============================================================================
"""The paired relay check: it passes on two matching repositories, fails on a drifted path and skips without the phone."""
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import verify_paired_relay_contract as check  # noqa: E402

GRADLE = 'applicationId = "com.hydraumc.control"\nimplementation(libs.play.services.wearable)\n'
MANIFEST = 'com.google.android.gms.wearable.MESSAGE_RECEIVED android:pathPrefix="/hydra-umc/"'


def repo(base: Path, name: str, code: str) -> Path:
    root = base / name
    (root / "app" / "src" / "main" / "java").mkdir(parents=True)
    (root / "docs").mkdir()
    (root / "app" / "build.gradle.kts").write_text(GRADLE, encoding="utf-8")
    (root / "app" / "src" / "main" / "AndroidManifest.xml").write_text(MANIFEST, encoding="utf-8")
    (root / "docs" / "watch_relay_contract.json").write_text("{}", encoding="utf-8")
    (root / "app" / "src" / "main" / "java" / "WatchRelay.kt").write_text(code, encoding="utf-8")
    return root


class PairedRelayContractTests(unittest.TestCase):
    PHONE = 'val a = "/hydra-umc/voice-turn/v1"; postWatchVoiceTurn(turn); getWatchSystemStatus()'

    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.base = Path(folder.name)

    def test_matching_repositories_pass(self):
        watch = repo(self.base, "w", 'val a = "/hydra-umc/voice-turn/v1"')
        phone = repo(self.base, "p", self.PHONE)
        self.assertIn("=PASS", check.verify(watch, phone))

    def test_a_path_only_one_side_knows_fails(self):
        watch = repo(self.base, "w", 'val a = "/hydra-umc/voice-turn/v1"; val b = "/hydra-umc/presence-status/v1"')
        phone = repo(self.base, "p", self.PHONE)
        with self.assertRaises(SystemExit):
            check.verify(watch, phone)

    def test_without_the_phone_repository_it_says_it_skipped(self):
        watch = repo(self.base, "w", "")
        self.assertIn("=SKIP", check.verify(watch, self.base / "nowhere"))


if __name__ == "__main__":
    unittest.main()
