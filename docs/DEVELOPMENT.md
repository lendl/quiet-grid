# Development

## Requirements

- [Android Studio](https://developer.android.com/studio) (or a JDK 17 + Android SDK setup for command-line builds)
- An Android emulator, or a physical Android device (minSdk 26 / Android 8.0+)

> This page covers the Android app. The iOS app builds from the same code on CI: see [`docs/ios.md`](ios.md).

## Build and run

```bash
./gradlew installDebug
```

Or open the project root in Android Studio and run the `app` configuration.

## Puzzle generation

Puzzle banks are generated offline by the `:cli` module (backed by shared rules in `:engine`) and committed as static assets — never generated on-device.

```bash
./gradlew :cli:run --args="generate --game <game> --difficulty <difficulty> [--count <n>] [--out <dir>] [--locale <locale>]"
```

| Flag | Required | Default | Notes |
| --- | --- | --- | --- |
| `--game` | yes | — | `takuzu`, `nonogram`, `sudoku`, `wordsearch`, `wordguess`, `animaldoku`, `arrowescape`, `starbattle`, `themeclear`, `hashi`, `links`, `blockescape`, `wordswap`, `circuit` |
| `--difficulty` | yes | — | `easy`, `medium`, `hard`, `expert` |
| `--count` | no | `1` | number of puzzles to attempt |
| `--out` | no | `shared/src/commonMain/composeResources/files` | output dir; merges into that game's `*_puzzles.json` |
| `--locale` | no | `en` | `wordsearch`, `wordguess` and `themeclear` only — `en`, `nl`, `de`, `fr`, `es`, `it`, `pl`, `pt` |
| `--fill-to` | no | — | `wordsearch` only — tops up every theme of `--locale` to at least this many puzzles for the difficulty (ignores `--count`) |
| `--threads` | no | all cores | `wordsearch` only — parallel generation attempts |
| `--save-interval` | no | `30` | seconds between bank writes while a run is going; `0` writes every puzzle as soon as it is found |
| `--stall-minutes` | no | off (`cryptarithm`: `5`) | ends the run cleanly after this many minutes without a new puzzle, so its closing steps still run; `0` turns it off |

Every run prints a line per puzzle found (count, attempt, elapsed time, estimated time left), a status line after each minute without news (attempts so far, time since the last puzzle, rejection reasons), and a summary at the end. Puzzles are merged into the bank at most `--save-interval` seconds after they are found, so stopping a long run keeps everything found up to the last save.

`nonogram` requires existing seed puzzles already present in `<out>/nonogram_puzzles.json` (variants are generated from those seeds). Generation is deduplicated per game (and per locale, for `wordsearch`/`wordguess`) via state files under `<out>/.generation-state/`.

Examples:

```bash
# 20 Dutch word search puzzles, medium difficulty
./gradlew :cli:run --args="generate --game wordsearch --difficulty medium --count 20 --locale nl"

# 10 hard sudoku puzzles
./gradlew :cli:run --args="generate --game sudoku --difficulty hard --count 10"

# top up every English expert word search theme to at least 30 puzzles
./gradlew :cli:run --args="generate --game wordsearch --difficulty expert --locale en --fill-to 30"
```

## Testing

See [`docs/testing.md`](testing.md) for the full test suite (unit, screenshot, coverage) and test infrastructure notes.

## Store art

Tablet store screenshots are generated from the real app rather than hand-made. See [`tools/store-art/README.md`](../tools/store-art/README.md). The phone screenshots, feature graphic and README banner came from an earlier version of the same pipeline that is no longer in the repo.
