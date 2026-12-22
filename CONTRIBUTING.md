# Contributing to Quiet Grid

Thanks for wanting to help. Quiet Grid is a small project with one maintainer, so a little coordination up front saves everyone time.

## Ways to help

- **Report a bug.** Use **Report bug** on the Support screen (it fills in your app version), **Report a problem** in the ⋮ menu of a result screen (it also fills in the exact puzzle), or open a [bug report](https://github.com/lendl/quiet-grid/issues/new?template=bug_report.yml). Each of these in the app lets you pick GitHub or email, so no GitHub account is needed.
- **Share an idea.** Small improvements can go in a [feature request](https://github.com/lendl/quiet-grid/issues/new?template=feature_request.yml). New games and bigger changes belong in [Discussions > Ideas](https://github.com/lendl/quiet-grid/discussions/categories/ideas).
- **Suggest theme words.** The theme words sheet in Word Search and Theme Clear can open a prefilled issue or email.
- **Improve a translation.** See [Translations](#translations) below.
- **Send code.** See below.

## Sending code

- For anything beyond a small fix, open an issue or discussion first and wait for a reply. This matters most for **new games**: they're a big commitment to review and maintain, and it would be a shame to build one that doesn't fit.
- Quiet Grid stays **offline, ad-free and account-free**. Changes that add network access, analytics, ads, sign-in or new permissions won't be merged.
- Keep each pull request to one change, and include before and after screenshots for anything visible.
- The Android and iOS apps share one codebase. Screens, games and data live in `shared/src/commonMain` and must build for both, so use no `java.*` or `android.*` APIs there. You don't need a Mac: `./gradlew '-Pquietgrid.ios=true' :shared:compileKotlinIosSimulatorArm64` compiles the iOS side on Windows and Linux too, and CI builds and starts the iOS app on a simulator. See [`docs/ios.md`](docs/ios.md).
- Build setup and puzzle generation are in [`docs/DEVELOPMENT.md`](docs/DEVELOPMENT.md), and how to run the tests is in [`docs/testing.md`](docs/testing.md).

## Translations

Quiet Grid is available in English, Dutch, German, French, Spanish, Portuguese, Polish and Italian.

- Fixes to existing translations are always welcome.
- Recent features are often English-only on purpose while they're still changing. They get translated once they're ready.
- To add a new language, open an issue first. Besides the app's `strings.xml`, a new language also needs an iOS `iosApp/iosApp/<lang>.lproj/InfoPlist.strings` file and store listing text for Google Play (`fastlane/metadata/android/`) and the App Store (`fastlane/metadata/ios/`).

## License

Quiet Grid is licensed under the [GNU General Public License v3.0](LICENSE). By submitting a contribution, you agree that it's released under the same license.

## Code of conduct

Everyone taking part is expected to follow the [Code of Conduct](CODE_OF_CONDUCT.md).
