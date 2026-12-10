import re
import sys
from pathlib import Path

LOCALES = ["en-US", "de-DE", "es-ES", "fr-FR", "it", "nl-NL", "pl", "pt-BR", "sv", "da", "no", "fi", "cs", "hu"]

STORE_NAME = "Quiet Grid: Logic Puzzles"

LIMITS = {
    "name.txt": 30,
    "subtitle.txt": 30,
    "promotional_text.txt": 170,
    "description.txt": 4000,
    "keywords.txt": 100,
    "privacy_url.txt": None,
    "support_url.txt": None,
}

OPTIONAL_LIMITS = {
    "release_notes.txt": 4000,
}

CATEGORY_FILES = [
    "primary_category.txt",
    "primary_first_sub_category.txt",
    "primary_second_sub_category.txt",
]

FORBIDDEN = ["android", "google play", "f-droid", "widget", "permission", "n-back", "who did it"]

HTML_TAG = re.compile(r"<[A-Za-z/]")


def read(path: Path) -> str:
    text = path.read_text(encoding="utf-8")
    return text[:-1] if text.endswith("\n") else text


def check_file(locale: str, name: str, text: str) -> list[str]:
    where = f"{locale}/{name}"
    errors = []
    limit = LIMITS.get(name, OPTIONAL_LIMITS.get(name))
    if not text.strip():
        errors.append(f"{where}: empty")
    if limit is not None and len(text) > limit:
        errors.append(f"{where}: {len(text)} characters, limit {limit}")
    if name == "name.txt" and text != STORE_NAME:
        errors.append(f"{where}: must be exactly '{STORE_NAME}'")
    if HTML_TAG.search(text):
        errors.append(f"{where}: contains an HTML tag")
    lowered = text.lower()
    for word in FORBIDDEN:
        if word in lowered:
            errors.append(f"{where}: contains forbidden word '{word}'")
    if name == "keywords.txt" and ", " in text:
        errors.append(f"{where}: space after a comma")
    return errors


def check_release_notes(root: Path, release_version: str) -> list[str]:
    errors = []
    for locale in LOCALES:
        path = root / locale / "release_notes.txt"
        if not (root / locale).is_dir():
            continue
        if not path.is_file():
            errors.append(f"{locale}/release_notes.txt: missing, needed to submit {release_version}")
        elif release_version not in read(path):
            errors.append(f"{locale}/release_notes.txt: does not mention version {release_version}")
    return errors


def check(root: Path, release_version: str | None = None) -> list[str]:
    errors = []
    for name in CATEGORY_FILES:
        if not (root / name).is_file():
            errors.append(f"{name}: missing")
    folders = sorted(p.name for p in root.iterdir() if p.is_dir())
    for folder in folders:
        if folder not in LOCALES:
            errors.append(f"{folder}: unexpected locale folder")
    for locale in LOCALES:
        folder = root / locale
        if not folder.is_dir():
            errors.append(f"{locale}: locale folder missing")
            continue
        for name in LIMITS:
            path = folder / name
            if not path.is_file():
                errors.append(f"{locale}/{name}: missing")
                continue
            errors.extend(check_file(locale, name, read(path)))
        for name in OPTIONAL_LIMITS:
            path = folder / name
            if path.is_file():
                errors.extend(check_file(locale, name, read(path)))
    if release_version is not None:
        errors.extend(check_release_notes(root, release_version))
    return errors


def main(argv: list[str]) -> int:
    if len(argv) == 1:
        release_version = None
    elif len(argv) == 3 and argv[1] == "--release-version":
        release_version = argv[2]
    else:
        print("usage: check_app_store_metadata.py <metadata folder> [--release-version <x.y.z>]", file=sys.stderr)
        return 2
    errors = check(Path(argv[0]), release_version)
    for error in errors:
        print(f"error: {error}")
    if errors:
        return 1
    print(f"ok: {len(LOCALES)} locales")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
