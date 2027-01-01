# =============================================================================
# HYDRA-UMC-WATCH - tools/test_newer_version.py
# Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
# GPL-3.0-or-later - see LICENSE
# =============================================================================
"""Version comparison of the updater by cable, and that both scripts read the version `dumpsys` writes with leading spaces."""
import sys
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "tools"))
import newer_version  # noqa: E402


class NewerVersionTests(unittest.TestCase):
    def test_a_four_part_release_is_newer_than_a_three_part_one(self):
        self.assertTrue(newer_version.is_newer("0.7.9", "v0.8.0.1"))
        self.assertTrue(newer_version.is_newer("0.8.0.1", "v0.8.0.2"))

    def test_the_same_or_an_older_release_is_not_newer(self):
        self.assertFalse(newer_version.is_newer("0.8.0", "v0.8.0.0"))
        self.assertFalse(newer_version.is_newer("0.8.0.1", "v0.8.0"))
        self.assertFalse(newer_version.is_newer("0.8.0", "latest"))

    def test_the_indented_version_of_dumpsys_is_read(self):
        self.assertTrue(newer_version.is_newer("    0.3.9 ", "v0.4.0"))

    def test_the_scripts_accept_the_spaces_and_use_this_comparison(self):
        shell = (ROOT / "update-from-github.sh").read_text(encoding="utf-8")
        batch = (ROOT / "update-from-github.bat").read_text(encoding="utf-8")
        self.assertIn("s/^ *versionName=//p", shell)
        self.assertNotIn('/c:"^versionName="', batch)
        for script in (shell, batch):
            self.assertIn("newer_version.py", script)


if __name__ == "__main__":
    unittest.main()
