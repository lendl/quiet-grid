# UI guidelines

Quiet Grid is a calm puzzle app for Android phones and tablets, with iOS coming. These are the UI rules for the whole app. Sections 1 to 10 apply to every screen. Section 11 adds the detailed layout rules for play screens.

The tone in one line: **every action gets a clear answer, and nothing shouts.**

## 1. The app works and feels the same everywhere

- A pattern that exists on one page works the same on every other page: the same component, the same placement, the same motion, the same wording. Lists, tabs, grouped buttons, sheets, dialogs, empty pages, loaders and back behave identically wherever they appear.
- The only exception is the active game's board and dock, which follow the game's own rules inside the shared play scaffold (section 11).
- Something new reuses an existing pattern first. If none fits, build it once as a shared component (`ui/components/`, `ui/play/`) and use it everywhere, instead of a one-off version on one page.
- If an existing page doesn't match the pattern, that page is the bug: fix it instead of copying it.

## 2. Platform components and conventions

- Start from Material 3 components and the app theme (`ui/theme/Theme.kt`). Follow each platform's habits: system Back and predictive back on Android, the back swipe on iOS, sheets and dialogs that close like the platform's own.
- Keep iOS in mind: shared UI shouldn't depend on Android-only behavior, so it can map to iOS conventions later.
- Touch targets are at least 48dp (44pt on iOS), even when the icon is smaller.
- Every screen works in Dark, Light and Pencil (grayscale). State is never shown by color alone.
- Text survives large system font sizes without overlapping or being cut off.
- Numbers and letters on a board's cells use one size across the whole board, whatever the value. The size comes from the cell, not from the system text size, so they grow and shrink with the board. They never wrap to a second line, and shrink only if a value would not fit at that size. Use `BoardCellText` and `boardTextSize` (`ui/components/BoardCellText.kt`), or `FeedbackText(boardCell = true)` for cells with correct/incorrect feedback.

## 3. Feedback the player can notice

Every valid input gets an answer, and the player must be able to **notice** that answer given how they made the input.

- **Immediate.** A tap, drag or key gets a visible response right away (pressed state, selection, or the result). Something that does nothing on tap looks disabled.
- **Visible where the player is looking.** The answer appears where the player's eyes and hands are, and isn't hidden by the input itself. If the finger covers the target (holding or dragging on a cell), show the answer next to the finger or somewhere else on screen as well, not only under the finger.
- **More than one sense where it helps.** Vibration is a bonus, never the only signal. Every haptic has a visual partner, so the feedback still works with vibration off.
- **Waiting is shown.** When something takes longer than a moment (about 250 ms), show a loader in the place where the result will appear. Use the shared loader (`PuzzleLoadingIndicator`), which waits before appearing so fast loads never flash. A button that started something can't be pressed twice.
- **Wrong is different from ignored.** An invalid move gets the game's quiet wrong-move feedback; it never silently does nothing. A temporarily unavailable control looks disabled.
- **Errors are plain.** A short sentence where the content would be, with a way out ("Try again"). No codes, no red banners.

## 4. Motion and haptics

- Motion explains what happened; it never decorates. No idle bouncing, looping glows or pulsing to grab attention.
- Keep it short and soft (about 150 to 300 ms), small distances, no overshoot, no shaking screens, no flashing.
- **Things that move for one action move together**, with the same timing and direction. For example, when content can be swiped between tabs, the highlight in the grouped buttons follows the finger during the swipe instead of jumping when the page changes. A new input during an animation continues from where things are now.
- One effect per action. Don't stack a spin, a glow and a sound on one move.
- **Reduce motion** is always honored (`rememberReduceMotion()`): decorative motion goes away, and motion that shows what happened becomes short or instant. Section 11.9 lists what counts as decorative on play screens.
- Haptics use the three existing levels of `Haptics` (`rememberHapticController()`): `tapFeedback`, `correctFeedback` and `incorrectFeedback`, once per action. They follow the app setting and the system setting.

## 5. Two options: grouped buttons

- A choice between two (or a few) options of the same kind is one grouped control: one rounded track, options side by side, the selected one raised. Never two loose buttons or a dropdown.
- Every grouped control is `GroupedButtons` (`ui/components/GroupedButtons.kt`), styled like the game page's Play, Rules, Stats and Settings pill: a surface track with the selected option on a darker pill that slides between options. It is used on the game page tabs, the Stats page (Overview / Logs), the Logs filter (All / Solo / Challenger), Who Did It's info tabs, Sudoku's mode switch and the play mode docks. Long chip rows for picking a category or a game stay chips.
- With up to three short options, every option shows its label. With more options, or when space is tight, pass `expandSelected = true`: unselected options show only their icon and the selected one adds its label (game page tabs, Who Did It).
- When the options follow a swipeable pager, pass `selectionPosition` (the pager's page plus its offset), so the selected pill follows the finger instead of jumping halfway.
- In play docks, use `PlayModeDock` when the dock is only a mode switch (Minesweeper Reveal / Flag). When the switch shares the dock with a tool, use `GroupedButtons` inside the game's dock (Nonogram: Undo beside Fill / Mark empty).
- In a play dock, each mode gets an icon drawn from the game's own cells (the same tiles as its rules-peek pictures), next to its label. When the labels don't fit beside their icons (narrow sideways panels), every option in the control stacks its icon over a smaller label together, so the control never mixes the two layouts and labels are never cut.
- The selected option is visible without color (raised surface), and every option has the same height. An option that is temporarily unavailable is dimmed.
- A single on/off setting is a switch. More than four options, or long labels, become a list or sheet.

## 6. Every device size and orientation

- Every screen works on small and normal phones upright and sideways, and on tablets in landscape and upright. Play screens use the six layouts in section 11.8.
- Layouts depend on the space the screen actually gets, not on the device model, so split screen, foldables and rotation just work.
- On wide screens, don't stretch a phone column: cap the width or use two panes.
- Nothing tappable under system bars, camera cutouts or the keyboard.
- Rotating or resizing keeps the player's state (puzzle, selection, zoom, open sheet, scroll position).

## 7. Inputs must work together

- Each gesture on a surface has one meaning. Before adding a gesture, check it against every other gesture on the same surface: tap, long-press, drag, swipe, pinch-zoom, scroll and system back.
- Gestures that could be confused are told apart by finger count or direction, never by guessing from timing. For example: two fingers always zoom and pan, one finger belongs to the game, so swipe-to-move and pinch-zoom never fight.
- A tap and a long-press on the same thing never both fire, and a touch that moves becomes a drag, not a tap.
- Board gestures stay clear of the system back and home gestures, and swipes on a board never switch pages or tabs.
- Every gesture-only action also has a visible button or menu, because hidden gestures are hard to find.

## 8. Empty pages

- A page that can be empty (no mixes, no stats yet, no daily games picked) explains what will be there and offers the next step, instead of showing a blank page.
- The Mixes page's empty state is the reference: a title, one or two sentences on what the page is for, an example of what it will look like, and one button to start ("Create a mix"). Build every empty page with `EmptyPageLayout` and `EmptyPageExampleCard` (`ui/components/EmptyPageLayout.kt`); the game page's Stats tab (`GameStatsEmptyState`) is the second user.
- Every empty page uses that same layout, so they feel the same across the app.

## 9. Crashes

- After a crash, the next launch shows one calm, generic popup: "Quiet Grid closed unexpectedly", whether the puzzle progress was kept, and two buttons, **Send report** and **Not now**. It shows once, never during play.
- The app has no internet permission, so the report goes through the system share sheet (email or any app), and the player sends it themselves. It holds only technical details (error trace, app and OS version, device, the screen that was open), never personal data, and the player can see it before sending.
- If the app crashes again right at startup, offer to start fresh without the saved puzzle, so a broken save can't lock the player out.
- Errors that don't crash the app use the plain error message from section 3, not this popup.
- How it works: `CrashRecorder` (`platform/`) writes the report synchronously when the app crashes (Android: the default uncaught exception handler, installed in `QuietGridApplication`; iOS: `setUnhandledExceptionHook`). A crash before the app has run for `STARTUP_GRACE_MS` counts as a startup crash. Two in a row make the next launch show only the popup, with **Start fresh**, without loading the rest of the app. `CrashReportViewModel` and `CrashReportDialog` (`ui/crash/`) show it from `QuietGridApp`, and skip it when the launch opens a puzzle directly.

## 10. Calm tone

- Quiet by default: muted secondary text, few borders and cards, one emphasized element at a time. Celebrate at the end of a puzzle, not during it.
- No pressure (timers, counters) unless the mode is about pressure, no sounds the player didn't turn on, no pop-ups or nagging during play.
- Copy is short, kind and plain, using the established terms (puzzle, unfinished, lost, grid).

## 11. Play screens

Every game's play screen follows these rules, including any game added later. They come from the quiet play screen redesign, and the design is on the [design canvas](https://claude.ai/artifact/TnpKeiwouK7Qysx8HePNVW).

Read this section before building or changing any `games/<id>/*PlayScreen.kt`. If a game seems to need an exception, ask the user first instead of inventing a one-off layout.

### 11.1 Build on the shared scaffold

- Use `GamePlayScaffold` (`ui/play/GamePlayScaffold.kt`) for every play screen. Never hand-build a header `Row`, timer line, hint `Card`, end-puzzle button or `EndPuzzleDialog` inside a game package. The scaffold owns all of them.
- The game passes only:
  - `timer`: `PlayTimer.Elapsed(seconds)` for normal play, `PlayTimer.Countdown(seconds)` for timed modes such as Challenger, or `null`.
  - `difficulty`: the difficulty of the loaded puzzle, read from the session, not from the route. The resume route always carries `EASY`.
  - `hint` (`PlayHintAction`) for the button and `hintMessage` (`PlayHintMessage(title, body)`) for the text, if the game has hints. The scaffold draws and places the card.
  - `notice` (`PlayHintMessage`) for a short message the game raises by itself, such as Nonogram's "Row 7 can't match its clue anymore". It uses the hint card's place, shows only while no hint card shows, and its ✕ hides it. Pass `noticesEnabled = true` whenever notices can appear, so the sideways and tablet layouts keep room for the card even with hints turned off.
  - `info`: a `List<InfoItem>` for the strip. Hearts (`heartsInfo(...)`, or `InfoItem.Lives` for custom ones) go in this list too: the scaffold moves them to the top bar in the upright layouts and keeps them in the strip sideways.
  - `board`, and `dock` for controls. Leave `dock` out when the game has no controls. Sideways phones then have no right panel: the strip items and the hint share one column beside the board.
  - `boardAspectRatio` (width / height, default `1f`) and `dockHeight` (default `0.dp`) when the defaults don't fit.
  - `boardViewportFillsPage = true` for a zoomable board without a dock that should use the whole page when zoomed (Arrow Escape). The zoom viewport then runs from under the top bar (beside the rail on sideways phones) to the screen edges, with nothing floating over it upright: the info strip is left out there, the hearts sit in the top bar, a Daily or Mix label moves to the top of the ⋮ menu, and any other `info` item shows only sideways. Sideways, the strip (on tablets the side panel) floats over the viewport on a soft fade. The floating strip still takes its own touches, so a piece hidden under it can't be tapped by mistake. At rest the board sits exactly where it would without the flag, in every layout and with left-handed layout on: the scaffold hands its place to `PuzzleBoardContainer` through `LocalBoardRestingInsets`, and `FinishFold` folds that same area.
  - `wideDock = true` when the dock needs width sideways (keyboards, long text panels), and `dockRole = DockRole.DragSource` when the player drags pieces out of it.
  - `phonePortraitOnly = true` for games with an on-screen keyboard: phones (smallest width under 600dp) stay upright while the game is open, and tablets still rotate. The previous orientation comes back when the player leaves. This wins over the player's rotation setting on phones, so list the game in `PHONE_PORTRAIT_ONLY_GAMES` (`core/GameCatalog.kt`) too.
  - `finishing` (the ViewModel's `finishing` flow, collected as state) so the board folds into its center when the puzzle ends and the result medallion grows out of that spot. Add `foldRows` and `foldCols` with the grid size when the board is a grid; other boards fold as a default grid. Challenger and Endless runs leave it out.
- `onEndPuzzle` is called after the player confirms the scaffold's End puzzle dialog, or right away when the player turned that confirmation off.
- Challenger and Endless variants use the same scaffold. Their hearts, tier or best score go in `info`, and their countdown goes in `timer`.
- Reuse the shared pieces before writing your own: `heartsInfo(...)` for lives, `puzzleLanguageInfo(...)` for the puzzle language flag, `PlayModeDock` with `playModeDockHeight` (one `GroupedButtonOption` with an icon per mode) for a dock that is only a mode switch, `GroupedButtons` for a mode switch inside a bigger dock, `PlayHintAction(enabled = ...)` when the hint is temporarily unavailable.
- Never special-case a game by name in shared code.

### 11.2 Five slots, always in this order

1. **Top bar:** back on the left, then the hearts in upright layouts (games with lives), the timer centered, then Hint, Rules (?) and the ⋮ menu on the right.
   - Never show the game name.
   - A game without hints leaves the hint icon out, and so does a game whose player turned hints off (app-wide or for that game). Rules and ⋮ keep their positions.
   - End puzzle lives in the ⋮ menu, not as its own icon.
   - When the timer is off (app-wide or for that game), the center stays empty and nothing shifts. A countdown always shows.
2. **Info strip:** one line of muted text with what the player needs to see (lives when sideways, theme, score / target, mines left, words found, puzzle language). It always keeps its height, even when empty (the one exception is a game with `boardViewportFillsPage`, which has no strip in the upright layouts). The strip adds the `·` separators itself, and only the first item marked `emphasized` is emphasized.
3. **Board:** centered on the whole page when it fits, otherwise as close to the middle as it can get without touching the strip or the dock. It stays put.
   - A board made of cells sharing grid lines (Sudoku, Takuzu, Minesweeper) sits in the framed board card. A board of separate tiles with gaps between them (2048, Chimp Test, Sequence Memory, N-Back, Word Swap, Word Guess, Matching Pairs), or one with its own shape (Nonogram clues, Arrow Escape, Block Fill), passes `showFrame = false`. Without a frame, `flashTrigger` shows nothing: show a wrong move on the tile itself.
4. **Dock:** the game's tools and input (pad, keyboard, tray, word list, mode switch), near the thumb. Its height is fixed per game and layout (`dockHeight = { sizeClass -> ... }`). Labelled tools (icon over a short label) sit in one row, toggles show their on state with the primary container tint.
5. **Overlays:** the hint card and the rules peek. They never push the layout, and only one shows at a time: opening one closes the other first (the hint card hides, its board highlight stays).

### 11.3 Difficulty

The play screen never shows the difficulty when the player just picked it. It shows it only when the player didn't choose it: a Daily puzzle (`Daily · <date> · <difficulty>`) or a Mix draw (`<difficulty>`). The scaffold adds these items to the front of the strip from `LocalPlayContext`, which `AppNavHost` provides. With `boardViewportFillsPage` they show at the top of the ⋮ menu instead in the upright layouts. Games only pass `difficulty`.

### 11.4 Hints

- The hint card is a header line (lightbulb, title, close ✕) with the body under it. The ✕ hides only the card: the board highlight stays until the player's next move. The hint button then shows the card again, and tapping it while the card shows turns the hint off.
- The title always shows in full and wraps to more lines when it needs to. It is never cut to make room for the description.
- The hint never covers the board or the dock unless the player asks for more:
  - **Upright:** it drops down from under the top bar, over the info strip and the empty space above the board. When the text doesn't fit (small phones), the description gets shorter first: it ends with "…" or disappears, with an expand arrow. Tapping the card expands it over the board, and tapping again collapses it.
  - **Sideways phone:** it sits in a column between the board and the right panel. When a centered board would leave less than 160 for that column, the board sits next to the rail instead (it still never moves during play). If even that column is under 160 (small phones), the card also covers the panel. A game without a dock has no panel: the strip items stack at the top of the column beside the board, and the hint fills the space under them.
  - **Landscape tablet:** a fixed area at the top of the side panel, between the strip and the dock, with larger text.
- No animation on the hint card.

### 11.5 Rules peek

- The ? button toggles a card that drops down under the top bar (beside the rail when sideways). The board and dock behind it dim. Any tap or Back closes it.
- The card shows the game's picture rules side by side: a small drawing of each rule with a short title, separated by thin dividers, then a "Full rules" button that opens the game's Rules page (`Routes.RULES`, the same content as the Rules tab, with a back arrow to the puzzle). It deliberately isn't the game page itself: its Play tab could start or resume a second copy of the running puzzle.
- Picture rules come from `QuickStartContent.rules` (`QuickRule(titleRes) { drawing }`). Draw each one with the game's own cell colors, about 40 high. Games without picture rules fall back to the quick-start text (goal, bullets, tip).
- Every new game sets `quickStart` on its `GameDefinition` (`games/<id>/<Name>Definition.kt`, registered in `games/GameRegistry.kt`) and should get 2 or 3 picture rules, plus 1 to 3 first-open steps (below).

#### First-open quick start

- The first time a player opens a game's page, `QuickStartSheet` (`ui/components/QuickStartSheet.kt`) shows the game's `QuickStartContent.steps`: 1 to 3 steps the player pages through with a swipe or Back and Next, with step dots under them. On the last step, Next becomes Quick Play, which starts an Easy puzzle. Closing the sheet in any way marks it as seen (`quickStartSeenGameIds`), so it never comes back by itself.
- Each step (`QuickStep(titleRes, bodyRes) { drawing }`) is a picture, a bold title and one or two short sentences. The picture is one of the game's rule drawings (about 40 high), and the sheet scales it up. Draw a new one in the game's `QuickRules` file, in the same style, only when no rule picture fits.
- Teach only what the first puzzle needs, in the order the player meets it. The last step says how the puzzle is solved or won.
- No try-it boards, bullet lists or examples in the sheet.

### 11.6 Dock types

A dock is one of two types. Pick the type from how the player uses the dock, never from which game it is.

| Type | How to recognize it | Examples | Where it sits |
| --- | --- | --- | --- |
| Controls (default) | The player taps it to act on the selected cell or the game: buttons, toggles, number pad, keyboard, word list. | Sudoku pad, Word Guess keyboard, Word Search list, Minesweeper Reveal / Flag | Under the board when upright (phone and tablet), in the right panel when sideways and on landscape tablets. |
| Drag source | The player drags items **out of** the dock **onto** the board: pieces, tiles, letters, cards. | Block Fill tray. Any future game with draggable pieces, tiles or cards. | Always **directly next to the board**, so the drag stays short: under it when upright (phone and tablet), a column right beside it when sideways and on landscape tablets, never in a separate panel. The info strip sits above the board. Items are drawn at a size close to the board's cells. |

When a dock mixes both (draggable pieces plus a few buttons), it's a drag source, and the buttons go with the pieces in the same column.

Pass `dockRole = DockRole.DragSource` for a drag source. Block Fill (`BlockFillPlayLayout`) is the reference: it keeps the drag state above the scaffold and draws the floating piece on top of it.

### 11.7 Hard rules

- **The grid never moves during play.** Nothing that appears or disappears (hints, messages, errors, toggles) may change the board's position or size. The scaffold enforces this: the board's box depends only on the window size, and dock content that doesn't fit is clipped.
- **The grid gets its full size first, after the dock.** Set `dockHeight` to what the essential controls need, and no more. When a list doesn't fit, cut it off and put the rest behind a button such as "All words". Never shrink the grid to fit optional content.
- **Lists show what's left first.** In any list of targets (words, items), unfound entries come first and found ones go last, crossed out and muted. Each group is sorted alphabetically (`wordsInPlayOrder`).
- **Lists never scroll in place.** A list shows what fits and fades out at the bottom. An "All words · n left" button opens a sheet with "To find" first and "Found" after.
- **Quiet look:** muted text in the strip, no cards, borders or banners around the header, no always-visible rules or tips (not even in the tablet panel), no decorative motion during play.

### 11.8 Size classes

The scaffold measures the space it actually gets (after system bars and the app's own chrome) and picks the layout from that, so rotation, split screen and foldables switch automatically. The thresholds live in `ui/play/PlayLayout.kt`. Games must look right in all six layouts. The dock receives the `PlaySizeClass`, so it can arrange itself per layout.

| Layout | `PlaySizeClass` | When (dp, measured area) | What changes |
| --- | --- | --- | --- |
| Small phone, upright | `Compact` | not tablet, not sideways, height < 700 | Top bar 52, strip 32, 44dp icon buttons. Long lists shrink to one line plus a button that opens a sheet. The dock keeps only essential controls. |
| Normal phone, upright | `Medium` | not tablet, not sideways, height >= 700 | Top bar 56, strip 40, 48dp icon buttons. The dock sits under the board. Lists get a fixed box with the rest behind "All words". |
| Small phone, sideways | `PhoneLandscape` | height < 480 and width > height, width < 700 | Rail on the left (back, timer, hint, rules, ⋮). The board fills the full height. The right panel is 168 wide: strip items stacked at the top, controls in one compact column below. |
| Normal phone, sideways | `PhoneLandscape` | height < 480 and width > height, width >= 700 | Same rail. The right panel is 196 wide, with room for a 3x3 pad, a tray column, or a list in 2 to 4 columns. |
| Tablet, landscape | `TabletLandscape` | width >= 600, height >= 480, width > height | Top bar 80, 64dp icon buttons, 20sp timer, text about a third larger (hint title 20, body 18). The board sits on the left at full height, with a side panel on the right (36% of the width, at most 440) for the strip, the hint and the dock. |
| Tablet, upright | `TabletPortrait` | width >= 600, height >= 480, height >= width | Same larger sizes. The board takes the full width at the top, and the dock goes under it. |

Unfolded foldables count as tablets. A phone turned sideways never gets the tablet layout.

### 11.9 Player preferences

Timer, hint button, screen rotation, keep screen awake, vibration, check lines as you go, reduce motion, left-handed layout, pinch to zoom and confirm before End puzzle each have an app-wide default in Settings and an optional per-game override on the game page's Settings tab (`GamePreferencesRepository`, `ui/screens/GamePreferencesSection.kt`). `AppNavHost` resolves them per game with `playPreferencesFor(gameId)` and hands them down through `ProvideGamePlayPreferences` on every play and result route (including Challenger and Endless), which also sets `LocalHapticsEnabled`, `LocalReduceMotion` and `LocalPinchZoomEnabled`. The scaffold applies the timer, hint, rotation, left-handed and End puzzle ones itself, and `BoardEntrance`, `FeedbackText`, `PuzzleBoardContainer` and `ConfettiBurst` follow the locals. Play screens read `LocalGamePlayPreferences` only for game-specific behavior, such as `showMistakes` in the games listed in `MISTAKE_CHECK_GAMES`.

- **Left-handed layout** mirrors the sideways layouts (sideways phone and tablet landscape): the rail or top-bar chrome and the panel swap sides, and the rules peek opens on the panel side. The scaffold does this by laying out in the opposite direction and restoring the original direction inside the board, dock, strip, rail and hint card, so board content never mirrors.
- **Reduce motion** covers decorative motion only: the board entrance, spins and shakes, confetti, the end-of-puzzle fold and the result screen entrance. Moves that show what happened (2048 tiles sliding, Arrow Escape arrows leaving) still animate. Use `rememberReduceMotion()`, which also honors the system animation setting, instead of reading `systemAnimationsDisabled` directly.
- **Check lines as you go** off skips line checking entirely: no spin or lock for a right line, no flag, shake or buzz for a wrong one, and a wrong line costs no score. Only the finished puzzle is checked. Hiding just the wrong-line flag would still give mistakes away, because a finished line that doesn't spin must be wrong. The ViewModel passes `showMistakes` into its finalize-validation step, which then checks no lines.

## Checklists

### Any UI change

- [ ] Works and looks the same as the same pattern on other pages, using the shared component.
- [ ] Every valid input gets an answer the player can notice, also with vibration off and with the finger covering the target.
- [ ] Anything slow shows the shared loader and can't be started twice.
- [ ] Things that move for one action move together; reduce motion is honored.
- [ ] Two-way choices use `GroupedButtons`, and a pill next to a pager follows the swipe.
- [ ] Works on all phone and tablet sizes, upright and sideways, and keeps state on rotation.
- [ ] No gesture conflicts with another gesture on the same surface, and gesture-only actions have a visible alternative.
- [ ] Empty pages use `EmptyPageLayout`, like the Mixes empty state.
- [ ] Looks right in Dark, Light and Pencil.
- [ ] Text on board cells is one size for every value and never wraps, also with the longest value the game can reach.

### A new or changed play screen

- [ ] Uses `GamePlayScaffold`, with no custom header, timer, end button or end dialog.
- [ ] Has `QuickStartContent` set as `quickStart` on its `GameDefinition`, with 2 or 3 picture rules in `rules` and 1 to 3 first-open steps in `steps`.
- [ ] Passes `difficulty` from the session. The strip shows only game state, never the title.
- [ ] The hint, if the game has one, uses `hint` / `hintMessage`, and its `GameDefinition` sets `capabilities = GameCapabilities(hints = true)` so its Settings tab offers the hint preference. Likewise set `pinchZoom = true` if its board is zoomable and `mistakeCheck = true` if it flags wrong lines.
- [ ] The dock type fits how the player uses it.
- [ ] `dockHeight` covers the essential controls, and nothing in the dock grows past its box.
- [ ] Checked in all six layouts: small and normal phone each upright and sideways, and tablet in landscape and upright. `GamePlayScaffoldTest` shows how to cover them with Robolectric qualifiers.
- [ ] New strings are only in the default `values/strings.xml` (in `shared/src/commonMain/composeResources/`), per the localization rule in `CLAUDE.md`.
