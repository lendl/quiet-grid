import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

import check_app_store_metadata as checker

VALID = {
    "name.txt": "Quiet Grid: Logic Puzzles",
    "subtitle.txt": "Calm puzzles, fully offline",
    "promotional_text.txt": "Sudoku, Nonogram and more.",
    "description.txt": "A calm collection of logic puzzles.\n\nNo ads, no account.",
    "keywords.txt": "sudoku,nonogram,word search",
    "privacy_url.txt": "https://example.com/privacy",
    "support_url.txt": "https://example.com/support",
}

CATEGORIES = {
    "primary_category.txt": "GAMES",
    "primary_first_sub_category.txt": "GAMES_PUZZLE",
    "primary_second_sub_category.txt": "GAMES_WORD",
}


def write_listing(root: Path, locales=checker.LOCALES) -> None:
    for name, text in CATEGORIES.items():
        (root / name).write_text(text + "\n", encoding="utf-8")
    for locale in locales:
        folder = root / locale
        folder.mkdir()
        for name, text in VALID.items():
            (folder / name).write_text(text + "\n", encoding="utf-8")


class CheckAppStoreMetadataTest(unittest.TestCase):
    def setUp(self):
        self._dir = tempfile.TemporaryDirectory()
        self.root = Path(self._dir.name)

    def tearDown(self):
        self._dir.cleanup()

    def test_valid_listing_passes(self):
        write_listing(self.root)
        self.assertEqual(checker.check(self.root), [])
        self.assertEqual(checker.main([str(self.root)]), 0)

    def test_counts_characters_not_bytes(self):
        write_listing(self.root)
        subtitle = "Ruhige Rätsel für Älteröööööö"
        self.assertEqual(len(subtitle), 29)
        self.assertGreater(len(subtitle.encode("utf-8")), 30)
        (self.root / "de-DE" / "subtitle.txt").write_text(subtitle + "\n", encoding="utf-8")
        self.assertEqual(checker.check(self.root), [])

    def test_subtitle_over_30_fails(self):
        write_listing(self.root)
        (self.root / "de-DE" / "subtitle.txt").write_text("x" * 31 + "\n", encoding="utf-8")
        self.assertEqual(checker.check(self.root), ["de-DE/subtitle.txt: 31 characters, limit 30"])
        self.assertEqual(checker.main([str(self.root)]), 1)

    def test_wrong_locale_folder_fails(self):
        locales = [code for code in checker.LOCALES if code != "it"] + ["it-IT"]
        write_listing(self.root, locales)
        errors = checker.check(self.root)
        self.assertTrue(any("it-IT" in e and "unexpected" in e for e in errors), errors)
        self.assertTrue(any(e.startswith("it:") and "missing" in e for e in errors), errors)

    def test_html_in_description_fails(self):
        write_listing(self.root)
        (self.root / "en-US" / "description.txt").write_text("<b>JOURNEY</b>\n", encoding="utf-8")
        errors = checker.check(self.root)
        self.assertTrue(any(e.startswith("en-US/description.txt") and "HTML" in e for e in errors), errors)

    def test_forbidden_word_fails(self):
        write_listing(self.root)
        (self.root / "fr-FR" / "description.txt").write_text("Continue from a home screen Widget.\n", encoding="utf-8")
        (self.root / "nl-NL" / "description.txt").write_text("Made for ANDROID.\n", encoding="utf-8")
        errors = checker.check(self.root)
        self.assertTrue(any(e.startswith("fr-FR/description.txt") and "widget" in e for e in errors), errors)
        self.assertTrue(any(e.startswith("nl-NL/description.txt") and "android" in e for e in errors), errors)

    def test_name_must_match(self):
        write_listing(self.root)
        (self.root / "pl" / "name.txt").write_text("Quiet Grid\n", encoding="utf-8")
        errors = checker.check(self.root)
        self.assertTrue(any(e.startswith("pl/name.txt") for e in errors), errors)

    def test_space_after_keyword_comma_fails(self):
        write_listing(self.root)
        (self.root / "es-ES" / "keywords.txt").write_text("sudoku, nonograma\n", encoding="utf-8")
        errors = checker.check(self.root)
        self.assertTrue(any(e.startswith("es-ES/keywords.txt") for e in errors), errors)

    def test_missing_file_fails(self):
        write_listing(self.root)
        (self.root / "pt-BR" / "support_url.txt").unlink()
        errors = checker.check(self.root)
        self.assertTrue(any(e.startswith("pt-BR/support_url.txt") and "missing" in e for e in errors), errors)

    def test_release_notes_with_android_only_item_fail(self):
        write_listing(self.root)
        (self.root / "it" / "release_notes.txt").write_text("- New Quick Play widget\n", encoding="utf-8")
        errors = checker.check(self.root)
        self.assertEqual(errors, ["it/release_notes.txt: contains forbidden word 'widget'"])

    def test_release_notes_over_4000_fail(self):
        write_listing(self.root)
        (self.root / "en-US" / "release_notes.txt").write_text("x" * 4001 + "\n", encoding="utf-8")
        self.assertEqual(checker.check(self.root), ["en-US/release_notes.txt: 4001 characters, limit 4000"])

    def test_submitting_without_release_notes_fails_in_every_locale(self):
        write_listing(self.root)
        errors = checker.check(self.root, release_version="1.16.0")
        self.assertEqual(
            errors,
            [f"{locale}/release_notes.txt: missing, needed to submit 1.16.0" for locale in checker.LOCALES],
        )
        self.assertEqual(checker.main([str(self.root), "--release-version", "1.16.0"]), 1)

    def test_submitting_with_release_notes_of_an_older_version_fails(self):
        write_listing(self.root)
        for locale in checker.LOCALES:
            (self.root / locale / "release_notes.txt").write_text("Version 1.16.0\n\n- Fixes\n", encoding="utf-8")
        (self.root / "pl" / "release_notes.txt").write_text("Wersja 1.15.0\n\n- Poprawki\n", encoding="utf-8")
        errors = checker.check(self.root, release_version="1.16.0")
        self.assertEqual(errors, ["pl/release_notes.txt: does not mention version 1.16.0"])

    def test_submitting_with_release_notes_for_the_version_passes(self):
        write_listing(self.root)
        for locale in checker.LOCALES:
            (self.root / locale / "release_notes.txt").write_text("Wersja 1.16.0\n\n- Poprawki\n", encoding="utf-8")
        self.assertEqual(checker.check(self.root, release_version="1.16.0"), [])
        self.assertEqual(checker.main([str(self.root), "--release-version", "1.16.0"]), 0)

    def test_missing_category_fails(self):
        write_listing(self.root)
        (self.root / "primary_category.txt").unlink()
        errors = checker.check(self.root)
        self.assertTrue(any(e.startswith("primary_category.txt") for e in errors), errors)


if __name__ == "__main__":
    unittest.main()
