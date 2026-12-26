"""Keep single-version requests isolated from other Gradle targets."""
import unittest
from unittest.mock import patch

from prepare_release import JAVA, build


class TargetTests(unittest.TestCase):
    @patch("prepare_release.subprocess.run")
    def test_single_version(self, run):
        expected = {
            "1.20.1": ["1201IncludeJar"],
            "1.21.1": ["1211IncludeJar", "neoforge1211IncludeJar"],
            **{mc: ["-p", "modern", f"-PminecraftTarget={mc}", "build"]
               for mc in ("26.3", "26.4", "26.4.1")},
        }
        self.assertEqual(set(expected), set(JAVA))
        for mc, tasks in expected.items():
            with self.subTest(minecraft=mc):
                run.reset_mock()
                build([mc], clean=False, offline=False)
                run.assert_called_once()
                self.assertEqual(run.call_args.args[0][1:], [*tasks, "--console=plain"])

    @patch("prepare_release.subprocess.run")
    def test_clean_build_for_actions(self, run):
        build(["1.21.1"], clean=True, offline=False)
        run.assert_called_once()
        self.assertEqual(run.call_args.args[0][1:], [
            "clean", "1211IncludeJar", "neoforge1211IncludeJar", "--console=plain"
        ])
