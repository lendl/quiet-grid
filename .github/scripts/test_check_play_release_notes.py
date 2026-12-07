import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

import check_play_release_notes as checker

LOCALES = ["de-DE", "en-US", "pl-PL"]


def write_notes(root: Path, text: str = "Version 1.17.0\n\n- Fixes\n", code: str = "47") -> None:
    for locale in LOCALES:
        folder = root / locale / "changelogs"
        folder.mkdir(parents=True)
        (folder / f"{code}.txt").write_text(text, encoding="utf-8")


class CheckPlayReleaseNotesTest(unittest.TestCase):
    def setUp(self):
        self._dir = tempfile.TemporaryDirectory()
        self.root = Path(self._dir.name)

    def tearDown(self):
        self._dir.cleanup()

    def test_notes_for_the_version_pass(self):
        write_notes(self.root)
        self.assertEqual(checker.check(self.root, "47", "1.17.0"), [])
        self.assertEqual(checker.main([str(self.root), "47", "1.17.0"]), 0)

    def test_missing_notes_for_the_version_code_fail(self):
        write_notes(self.root, code="46")
        self.assertEqual(
            checker.check(self.root, "47", "1.17.0"),
            [f"{locale}/changelogs/47.txt: missing" for locale in LOCALES],
        )
        self.assertEqual(checker.main([str(self.root), "47", "1.17.0"]), 1)

    def test_notes_over_500_characters_fail(self):
        write_notes(self.root)
        (self.root / "de-DE" / "changelogs" / "47.txt").write_text("Version 1.17.0\n" + "x" * 486, encoding="utf-8")
        self.assertEqual(checker.check(self.root, "47", "1.17.0"), ["de-DE/changelogs/47.txt: 501 characters, limit 500"])

    def test_counts_characters_not_bytes(self):
        write_notes(self.root)
        text = "Wersja 1.17.0\n" + "ą" * 486
        self.assertEqual(len(text), 500)
        (self.root / "pl-PL" / "changelogs" / "47.txt").write_text(text, encoding="utf-8")
        self.assertEqual(checker.check(self.root, "47", "1.17.0"), [])

    def test_notes_of_an_older_version_fail(self):
        write_notes(self.root)
        (self.root / "pl-PL" / "changelogs" / "47.txt").write_text("Wersja 1.16.0\n\n- Poprawki\n", encoding="utf-8")
        self.assertEqual(checker.check(self.root, "47", "1.17.0"), ["pl-PL/changelogs/47.txt: does not mention version 1.17.0"])

    def test_empty_notes_fail(self):
        write_notes(self.root)
        (self.root / "en-US" / "changelogs" / "47.txt").write_text("\n", encoding="utf-8")
        self.assertEqual(checker.check(self.root, "47", "1.17.0"), ["en-US/changelogs/47.txt: empty"])

    def test_no_locale_folders_fail(self):
        self.assertEqual(checker.check(self.root, "47", "1.17.0"), [f"{self.root}: no locale folders"])


if __name__ == "__main__":
    unittest.main()
