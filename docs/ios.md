# Quiet Grid on iOS

Quiet Grid runs on iPhone and iPad from the same codebase as the Android app, through Kotlin
Multiplatform (KMP) for shared code and Compose Multiplatform (CMP) for the UI. The App Store
release steps are step 7 of the local `docs/RELEASE.md`.

## Key facts

- **Modules.** `:engine` and `:shared` are KMP modules. `:shared` holds the app code (screens,
  navigation, ViewModels, data) for both platforms. `:app` is the Android shell (Activity,
  manifest, widgets, WorkManager). `iosApp/` holds the XcodeGen spec and the SwiftUI host. CMP was
  chosen over a SwiftUI rewrite, which would duplicate the whole UI and every future game.
- **No Mac.** Every iOS link, simulator run, signing step and upload runs on GitHub-hosted macOS
  runners. Builds are checked on a real iPad through TestFlight. iPhone screen sizes, the notch and
  haptics (iPads have no haptic motor) are never checked on a real device.
- **Devices.** iPhone and iPad, iOS 18.0 and later (iPhone XS/XR and newer). iPad reuses the Android
  tablet layouts.
- **Xcode.** `ios-engine`, `ios-app` and `testflight` run on GitHub's `xcode-27` runner label
  (macOS 27, Apple Silicon), and `.github/actions/select-xcode-27` picks the newest stable Xcode 27
  there. The `macos-26` label never gets Xcode 27: GitHub ties each image to one Xcode major
  version. From April 2027, App Store Connect only accepts builds made with the iOS 27 SDK.
- **Framework integration.** The Xcode pre-build script runs
  `./gradlew -Pquietgrid.ios=true :shared:embedAndSignAppleFrameworkForXcode`, so one `xcodebuild`
  call builds the Kotlin code and the app.
- **Signing.** Xcode automatic signing with an App Store Connect API key
  (`-allowProvisioningUpdates`); Apple holds the distribution certificate. Automatic signing needs
  at least one registered device (the iPad), or the archive fails with "Your team has no devices
  from which to generate a provisioning profile". If cloud signing fails, the fallback is fastlane
  with a stored `.p12` certificate.
- **Scope.** Every non-beta game, Journey, badges, mixes, stats, daily puzzles and daily puzzle
  reminders. Beta games are hidden on iOS. Home-screen widgets are Android only; on iOS they would
  need WidgetKit in Swift.
- **Dependency injection.** Plain constructor wiring (`AppGraph`). Koin was rejected: a missing
  binding fails only at runtime, and without an iPhone, runtime failures are found late.
- **F-Droid.** iOS targets are opt-in through the Gradle property `quietgrid.ios=true`. Default
  builds declare JVM and Android targets only, so F-Droid's Linux build never downloads
  Kotlin/Native.
- **Privacy.** The app has no INTERNET permission and collects nothing; the App Store privacy label
  is "Data Not Collected". `iosApp/iosApp/PrivacyInfo.xcprivacy` declares the required-reason APIs:
  file timestamps (`C617.1`), system boot time (`35F9.1`) and UserDefaults (`CA92.1`).

## Building for iOS

iOS targets are only declared when the Gradle property `quietgrid.ios=true` is passed. Without it,
`:engine` and `:shared` build for the JVM and Android only, and no Kotlin/Native toolchain is
downloaded.

- Compile the engine for iPhone: `./gradlew -Pquietgrid.ios=true :engine:compileKotlinIosArm64`
- Run the engine tests on the iPhone simulator (macOS only):
  `./gradlew -Pquietgrid.ios=true :engine:iosSimulatorArm64Test`
- Windows: compiling for iOS works (Kotlin builds Apple klibs on Windows), so iOS compile errors
  show up locally:
  `./gradlew '-Pquietgrid.ios=true' :engine:compileKotlinIosArm64 :engine:compileTestKotlinIosSimulatorArm64`.
  Quote the flag in PowerShell, which otherwise splits `-Pquietgrid.ios=true` at the dot. The first
  run downloads the Kotlin/Native toolchain (about 600 MB) into `%USERPROFILE%\.konan`. Linking and
  running the iOS tests need macOS, so CI does that.
- `:shared`'s Android side always builds; its iOS side (framework `Shared`) only with the flag.
  `compileDebugKotlin` compiles it for Android only. Run its own tests with
  `./gradlew :shared:testAndroidHostTest`, and compile its iOS side on Windows with
  `./gradlew '-Pquietgrid.ios=true' :shared:compileKotlinIosSimulatorArm64`.
- `iosApp/project.yml` is the XcodeGen spec of the iOS app (bundle ID `com.quietgrid.app`, iOS
  18.0, iPhone and iPad), with the SwiftUI host in `iosApp/iosApp/`. The `.xcodeproj` and
  `Info.plist` are generated on CI and never committed.

## CI

- The iOS jobs live in `.github/workflows/ios-checks.yml` ("iOS checks"), not in `ci.yml`, so a
  normal push to `main` only runs the Android build, lint, tests and detekt, plus a compile of the
  shared code for iOS on Ubuntu (`ios-compile` in `ci.yml`, no Mac needed). `main` may be broken between
  releases; it only has to be right when a version is made. The iOS checks run on a push to `main`
  that changes `iosApp/project.yml` (every version bump does, since `MARKETING_VERSION` lives there)
  and by hand from the Actions tab (Run workflow), for example before tagging a release.
- The `ios-engine` job compiles the engine for iPhone and runs the engine tests and the `:shared`
  tests on the simulator.
  The `:shared` tests run here, not in `ios-app`, so the screenshot jobs can start as soon as the
  app is built.
- The `ios-app` job (`xcode-27`) generates the project, builds the app for the simulator and uploads
  the built app (`ios-simulator-app`). It links the Kotlin framework in its own Gradle step first,
  with a 5 GB heap like the TestFlight job, so the log shows each Gradle task as it runs (xcodebuild
  holds back the Gradle output until the end); the Xcode build then finds the framework built.
- The `ios-app-screenshots` job (`macos-26`) is a matrix of three runners, one per shot
  (`iphone-newest`, `iphone-newest-fr` launched in French, `ipad-newest`), picked with the
  script's `SHOT` variable, so the three simulator boots run side by side instead of one after the
  other. Each installs that app on the newest iOS there (iOS 26), fails if the app process is gone
  15 seconds later, and uploads its screenshot as the artifact `ios-skeleton-screenshots-<shot>`
  (the name is kept from the skeleton days). It runs on `macos-26` because the
  CoreSimulator service on the `xcode-27` image stalls for minutes (simulator boots and `simctl`
  calls time out), so the app gets no start check on iOS 27 until that image works.
- The `ios-app-ios18` job (`macos-15`) installs the same app on an iOS 18 iPhone simulator only
  (`IOS18=only`, so it repeats none of the iOS 26 shots), which is required, and uploads
  `ios-skeleton-screenshots-ios18`.
- `.github/scripts/ios-simulator-screenshots.sh` gives every `simctl` call a time limit, retries
  calls that abort (exit 134), goes on with the next simulator after a failure and fails at the
  end with the list of failed simulators. Every run saves `simctl list --json` into the screenshot
  artifact, and a failed simulator adds the CoreSimulator logs and the simulator processes.
- When the app is gone after those 15 seconds, the script saves the crash evidence into the
  screenshot artifact and prints it in collapsed groups in the job log: the exception lines and the
  first and last lines of the app's stderr, the crash text the app recorded in its user defaults
  (`crash_report_text`), the system log of the last 3 minutes, and any `.ips` crash report. The
  first group usually names the exception.

## Platform behaviour

- Safe areas: on iOS, Compose's `WindowInsets.systemBars` covers the whole safe area, left and
  right included (the notch side of an iPhone in landscape). The app's `Scaffold`, top bars and
  bottom bar use the Material defaults, which pad for `systemBars`, so screens need no inset code of
  their own. `WindowInsets.displayCutout` on iOS covers only the notch side, not both.
- Orientation: the rotation setting locks the orientation on iPhone. iPadOS ignores orientation
  locks for apps that support multitasking (Split View, Stage Manager), so on iPad the setting has
  no effect. The setting rows stay on both.
- Language: the in-app Language dropdown works on iOS as on Android. `IosAppLanguage` writes the
  pick to `AppleLanguages` in the app's own defaults ("System" removes it), which iOS reads as the
  app's language. Compose `Locale.current` and `defaultLanguage()` read `NSLocale.preferredLanguages`
  on each call, so `rememberAppRestart()` rebuilds the UI without a process restart: it bumps
  `IosAppGraph.uiGeneration`, `IosApp` re-keys the whole tree on it and clears that generation's
  ViewModel store, and the app opens on its start screen in the new language. Do not read
  `NSBundle.mainBundle.preferredLocalizations` or `NSLocale.currentLocale` for the language: both are
  fixed at launch. The same choice also shows in the Settings app (Settings > Quiet Grid > Language)
  because the bundle has one `<lang>.lproj/InfoPlist.strings` per app language (`iosApp/iosApp/`);
  add one for every new app language. iOS only shows that Settings option when the device has more
  than one preferred language, which is why the in-app picker is needed. When the first device
  language has no translation (for example Frisian, then Dutch), the strings fall back to English,
  as on Android.
- Reminders: daily reminders are local notifications planned 7 days ahead, with the text worked out
  when they are planned (iOS has no hook when a notification fires), and planned again whenever the
  app becomes active. Tapping one opens the Daily tab.
- Lifecycle and storage: `AppForeground` follows the iOS app lifecycle, so the timer stops while the
  app is in the background. The database and DataStore live in Application Support.
- Shared UI differences: `AppGraph.betaGamesOffered` (beta games and the beta toggle) is off on iOS.
  `AppGraph.storeReview` picks the rate button in the account drawer: "Rate on Play Store" on
  Android, "Rate on App Store" on iOS (opens `APP_STORE_REVIEW_URL` in `core/SupportLinks.kt`, built
  from `APP_STORE_ID`, the numeric Apple ID from App Store Connect > App Information). App Review
  rejects apps that point to another platform's store, so iOS must never show the Play Store link.

## Strings and puzzle banks

All user-visible strings live in `shared/src/commonMain/composeResources/values*/strings.xml`, the
puzzle banks in `shared/src/commonMain/composeResources/files/`. `:app` depends on `:shared` and
reads both from there: the `syncSharedStrings` task copies the string files into its generated
resources (so `R.string.*` keeps working), and `:shared` packages its Compose resources, so the
banks reach the APK under `assets/composeResources/com.quietgrid.shared.resources/files/`.

- `:shared`'s `generateThemeCounts` task builds `files/theme_counts.json` (theme counts per game,
  tier and locale, from the Word Search and Theme Clear banks) into
  `shared/build/generated/themeCounts/composeResources`, which is the Compose resources directory of
  `androidMain` and `iosMain`, so both platforms bundle it next to the banks. It is never committed.
- The shared files write `'` and `"` without backslashes, because Compose resources shows a
  backslash literally; `syncSharedStrings` adds the `\'` and `\"` escapes Android needs and fails on
  a backslash-escaped quote. Lint checks the copied strings (`checkGeneratedSources`).
- The `checkLegacyResourcePaths` task fails the Android build if anything is put back in
  `app/src/main/assets/` or `app/src/main/res/values*/strings.xml`. The CLI writes to the bank
  folder by default (`ASSETS_DIR` in `cli/`).

## TestFlight

The `TestFlight` workflow (`.github/workflows/testflight.yml`) runs on every `v*` tag push, and by
hand from the Actions tab on `main`. It checks that the signing secrets are set, archives the app
with automatic signing, and uploads it to TestFlight. On a tag it first checks that the tag is
`v` plus `MARKETING_VERSION`, and afterwards a second job submits the build to the App Store (see
below); a run started by hand stops after the upload. The build number is
`<run number>.<run attempt>`, so a re-run still gets a new number. If a step fails, the logs are
uploaded as the artifact `testflight-logs`. The app icon is
`iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/AppIcon.png` (1024x1024, no alpha channel: App
Store Connect rejects transparent icons).

## App Store listing

- The text lives in `fastlane/metadata/ios/<locale>/` in fastlane `deliver`'s layout. The locale
  folders use App Store Connect's codes: `en-US`, `de-DE`, `es-ES`, `fr-FR`, `it`, `nl-NL`, `pl`,
  `pt-BR`. The store name is "Quiet Grid: Logic Puzzles" ("Quiet Grid" was taken); the home-screen
  name stays "Quiet Grid".
- The screenshots live in `fastlane/screenshots/ios/en-US/`; the other languages show the English
  ones. See `tools/store-art/README.md` for how they are made.
- Check the text with `python .github/scripts/check_app_store_metadata.py fastlane/metadata/ios`. It
  checks Apple's character limits, the exact store name, and the locale folders. It also rejects
  HTML, other platforms, widgets, permissions and beta games. A locale's `release_notes.txt`
  ("What's New") gets the same checks with a 4000-character limit. With
  `--release-version <x.y.z>` every locale must have one, and it must contain that version number,
  so old notes are never submitted. Its tests are in
  `.github/scripts/test_check_app_store_metadata.py`.
- Versions: `MARKETING_VERSION` in `iosApp/project.yml` must equal `versionName` in
  `app/build.gradle.kts`; CI's "Build, Lint & Test" job fails otherwise
  (`.github/scripts/check-version-match.sh`). The build number comes from the TestFlight run.
- The `App Store metadata` workflow (`.github/workflows/app-store-metadata.yml`) runs that check,
  then uploads the text, the categories and the screenshots with `fastlane deliver` to the version
  in `MARKETING_VERSION`, creating that version if needed. It never uploads a build. It runs on
  `ubuntu-latest`: `deliver` only calls the App Store Connect API here, and Mac runners can be
  scarce.
  - Started by hand (only on `main`), it submits only when the `submit` box is ticked. Use that when
    a tag's build reached TestFlight but its submit job failed: it needs no new build.
  - Called by the `TestFlight` workflow on a tag (`submit: true`), it checks the release notes with
    `--release-version` and withdraws a review that is still in progress. It waits until Apple has
    processed the newest build of the version, picks that build and submits it for review with
    automatic release. The export compliance answer comes from `ITSAppUsesNonExemptEncryption` in
    the Info.plist; the job also sends it, with the content rights answer, as
    `--submission_information`. The time limit is 2 hours instead of 30 minutes, for Apple's
    processing.
  - `deliver` submits the newest build of the version. If a build of the same version was
    uploaded by hand before the tag, it may pick that one while the tag's build is still being
    processed. Both come from the same code, so this does no harm.
- The repo is the source of truth: text edited by hand in App Store Connect is overwritten on the
  next run.
- If `deliver` stops with `No data` in `fetch_app_store_review_detail`, the version has no App
  Review Information yet. Fill it in on the version page in App Store Connect, then run the
  workflow again. The text may already be uploaded at that point, but the screenshots are not.
- If `deliver` rejects a screenshot size, upload the 16 screenshots by hand and add
  `--skip_screenshots true` to the workflow's `deliver` call.

## Apple account

- App Store Connect app: bundle ID `com.quietgrid.app`, SKU `quietgrid`, primary language English
  (U.S.), Apple ID in `APP_STORE_ID`. Available everywhere except China mainland, where games need a
  government license.
- The CI workflows sign in with a team API key with the Admin role (App Store Connect > Users and
  Access > Integrations > App Store Connect API). GitHub holds it as the secrets
  `APP_STORE_CONNECT_KEY_ID`, `APP_STORE_CONNECT_ISSUER_ID` and `APP_STORE_CONNECT_KEY_P8` (the whole
  text of the `.p8` file), plus the variable `APPLE_TEAM_ID` (developer.apple.com > Membership
  details). A new key replaces all three secrets.
- If the workflows fail with a 403, check App Store Connect > Business for new agreements to accept.
