import sys
from pathlib import Path

LIMIT = 500


def check(root: Path, version_code: str, version_name: str) -> list[str]:
    locales = sorted(p.name for p in root.iterdir() if p.is_dir())
    if not locales:
        return [f"{root}: no locale folders"]
    errors = []
    for locale in locales:
        where = f"{locale}/changelogs/{version_code}.txt"
        path = root / locale / "changelogs" / f"{version_code}.txt"
        if not path.is_file():
            errors.append(f"{where}: missing")
            continue
        text = path.read_text(encoding="utf-8")
        if not text.strip():
            errors.append(f"{where}: empty")
            continue
        if len(text) > LIMIT:
            errors.append(f"{where}: {len(text)} characters, limit {LIMIT}")
        if version_name not in text:
            errors.append(f"{where}: does not mention version {version_name}")
    return errors


def main(argv: list[str]) -> int:
    if len(argv) != 3:
        print("usage: check_play_release_notes.py <metadata folder> <versionCode> <versionName>", file=sys.stderr)
        return 2
    root = Path(argv[0])
    errors = check(root, argv[1], argv[2])
    for error in errors:
        print(f"error: {error}")
    if errors:
        return 1
    print(f"ok: {sum(1 for p in root.iterdir() if p.is_dir())} locales")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
