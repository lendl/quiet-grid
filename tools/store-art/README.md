# Store art

Store screenshots are rendered from the real app, not drawn by hand.

## Tablet (Play) and iPhone/iPad (App Store) screenshots

1. Capture the app with Roborazzi (Robolectric, no emulator needed):

   ```sh
   ./gradlew :app:recordRoborazziDebug --tests "com.quietgrid.app.storeart.StoreArtCaptureTest"
   ```

   `app/src/test/java/com/quietgrid/app/storeart/StoreArtCaptureTest.kt` seeds demo data
   (a 10 day daily streak, Sudoku and Word Search history, a Sudoku Journey in progress, a few
   badges, a half-solved Star Battle board), launches the real `AppNavHost` and writes:

   - `captures/tablet-7/*.png`: 600x960dp portrait at xhdpi (1200x1920 px)
   - `captures/tablet-10/*.png`: 1280x800dp landscape at xhdpi (2560x1600 px)
   - `captures/iphone-69/*.png`: 440x956dp portrait at xxhdpi (1320x2868 px), the iPhone 6.9" size
   - `captures/ipad-13/*.png`: 1376x1032dp landscape at xhdpi (2752x2064 px), the iPad 13" size

   The iPhone and iPad captures use `IosLookalikeGraph`, which hides beta games and the Play Store
   rating button like the iOS app does. The test fails if the Games tab's "Coming Soon" section
   shows on an iOS device, or is missing on a tablet.

   The test is skipped by a normal `./gradlew test` run; it only runs under `recordRoborazziDebug`.

2. Frame the captures with a headline and a device outline:

   ```sh
   cd tools/store-art && npm install playwright && npx playwright install chromium
   node frame.mjs                      # every device
   node frame.mjs iphone-69 ipad-13    # only the App Store sizes
   ```

   Output lands in `out/<device>/`, at the exact store sizes: tablet-7 1200x1920, tablet-10
   2560x1600, iphone-69 1320x2868, ipad-13 2752x2064. Headlines live in the `shots` list at the
   top of `frame.mjs`; `08-privacy` is a text-only slide. iPhone and iPad shots get an iOS-style
   status bar.

3. Copy the results into the repo:

   - Play: `assets/tablet/7-inch/` and `assets/tablet/10-inch/`, and
     `fastlane/metadata/android/en-US/images/sevenInchScreenshots/01.png` ... `08.png` and
     `tenInchScreenshots/01.png` ... `08.png`
   - App Store: `fastlane/screenshots/ios/en-US/iphone-01-daily.png` ... `iphone-08-privacy.png`
     and `ipad-01-daily.png` ... `ipad-08-privacy.png` (the `App Store metadata` workflow uploads
     them; `deliver` orders them by file name within each size)

`captures/`, `out/` and `node_modules/` are gitignored.

## App Store header and search result images

The App Store (iOS 27 and later) shows a product page header and a search result image
("creative assets"). They are drawn art, not app captures, so they need no Roborazzi step:

```sh
cd tools/store-art
node creative.mjs            # out/creative/header.png and search-results.png
node creative.mjs --guides   # same, with Apple's art safe area drawn as a dashed box
```

- Header: 3840x1646 (21:9), key art inside the safe area 1646x661 at x 1097, y 493.
- Search results: 3840x2560 (3:2), key art inside the safe area 2168x1030 at x 836, y 765.
- Both are PNG without an alpha channel. They carry no text, so one image serves every language.

Copy `out/creative/header.png` and `search-results.png` to `fastlane/creative/ios/`. `deliver` does
not upload these: add them by hand in App Store Connect, on the version page under Product Page
Information, Header and Search Results. See Apple's
[creative assets specifications](https://developer.apple.com/help/app-store-connect/reference/app-information/creative-assets-specifications).

## Notes

- The App Store shots come from Robolectric, not the iOS simulator: the UI is the same Compose code,
  and a simulator capture would need demo-data and screen-opening hooks in the shipped iOS app.
  Body text renders in the Android system font instead of San Francisco.
- Emoji do not render under Robolectric, so Animal Doku is not used; the themes slide shows Star Battle
  in the Silk theme instead.
- The status bar (9:41, signal, battery) is drawn by the framing script; Robolectric captures have no
  system bars.
- Screenshots are English only. App Store Connect shows the primary language's screenshots for every
  other language.
