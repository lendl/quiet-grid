# Testing strategy

## Commands

- All unit tests (app + engine + cli): `./gradlew test`
- App module only: `./gradlew :app:testDebugUnitTest`
- Engine/CLI only (plain JVM, no emulator): `./gradlew :engine:test :cli:test`
- Puzzle data checks: `./gradlew :cli:bankTest` (40 to 60 minutes). The tests in `cli/src/bankTest` check
  every committed puzzle bank, Journey file and word list. Run it after generating, regrading or editing
  a bank, and after engine changes to solving or grading. CI runs it in the `Puzzle bank checks` workflow
  only when the banks, `cli/`, `engine/` or the Gradle build files change, or when started by hand.
  CI splits it into parallel jobs with `-PbankTestShard=<arrowescape|words|grids|journey|journeyreplay|rest>`; you can
  run one part the same way, for example `./gradlew :cli:bankTest -PbankTestShard=grids` after a sudoku
  change. The shards are listed in `cli/build.gradle.kts`, and `rest` runs every package not named there.
  `journeyreplay` holds the replay checks of the slowest Journey tracks (`SLOW_REPLAY_TRACKS`, Star Battle
  and Killer Sudoku); every other track is checked in `journey`.
- Shared module (Android host): `./gradlew :shared:testAndroidHostTest`
- Single class: `./gradlew :app:testDebugUnitTest --tests "com.quietgrid.app.games.sudoku.*"`
- Single engine class: `./gradlew :engine:jvmTest --tests "com.quietgrid.engine.sudoku.*"`. `:engine:test`
  is only an alias for `:engine:jvmTest` and rejects `--tests`.
- Compile check only (fast): `./gradlew compileDebugKotlin`

## Writing tests

Every new or changed test follows these rules. Code review checks them; nothing enforces them automatically. Some older tests predate them. Bring a test into line when you touch it, rather than copying its pattern.

### What a unit test must be

- **Fast.** Milliseconds, not seconds. Nothing in `cli/src/test`, `engine/src/commonTest` or `app/src/test` needs `@Test(timeout = ...)`. A generator test that needs a big attempt budget or minutes of search belongs in `cli/src/bankTest`.
- **Isolated.** No network, real clock or global randomness. Disk only through a `TemporaryFolder` or `Files.createTempDirectory`.
- **Deterministic.** Same result on every run, in any order. No statistical asserts ("at least 5 of 20 attempts succeed"). No wall-clock asserts ("finishes in under 2 seconds"). If speed matters, assert a step or node count, or measure it in a bench.
- **Independent.** No test relies on another test running first, or on global state left behind.

### What makes it a good test

- **Test behaviour, not implementation.** Assert what comes out (the board, the session, the hint), not which functions were called. Don't use `verify`/`coVerify` to prove a behaviour; check its result instead.
- **One scenario per test, and the name says which.** If a name needs "and", or the body checks three unrelated rules, split it. The name must not promise more than the asserts check. A test named "is unique" asserts the solution count is 1, not just `solved`.
- **Arrange, Act, Assert.** Short setup, one action, then the checks. Move big fixtures into a `*TestFixtures.kt` file next to the test.
- **Cover edges.** Empty input, the smallest and largest supported sizes, board corners and edges, invalid moves, and every `Difficulty`, not just one.
- **Fail clearly.** Use the `kotlin.test` assertions (`assertTrue(cond)`, `assertEquals(expected, actual)`, `assertNotNull(x)`, `assertIs<T>(x)`). The Kotlin power-assert plugin is on for every test source set, so a failing assert prints the expression with the value of each part, and a plain `assertTrue(board.isSolved())` already says what went wrong. Inside a loop over cases (difficulties, a small table), add a message that names the case (`assertTrue(cond, "$difficulty")`), because the diagram doesn't show which pass failed. Prefer `assertEquals(emptyList(), items.filter { bad })` over `assertTrue(items.none { bad })`: the failure lists the bad items. `assertNotNull(x)` alone is not a check of `x`; use the value it returns (`val entry = assertNotNull(generate(...))`), and `assertIs<T>(x)` the same way, instead of `!!` afterwards.
- **Plain code.** No search loops in tests. `(1..50).firstNotNullOf { ... }` and `for` loops with a `succeeded` flag hide which input failed, and pass even when most inputs are broken. Pick one known input and assert on it. Iterating over `Difficulty.entries` or a small table of cases is fine.
- **No comments.** The no-comments rule for Kotlin applies to tests too. A test that needs explaining needs a better name or smaller fixture.

### What not to write

- Tests of constants, tuning values or config tables (`defaultMaxAttemptsFor(HARD) == 50`). They break on every tuning change and protect nothing.
- Tests of the framework: decoding a hand-written JSON string, checking that a Compose node with a fixed size has `width > 0`.
- Golden checks on exact drawing coordinates as the only test of a visual. Use a screenshot test if the look matters.
- Tests written to raise coverage. Spend the effort on generators, solvers, grading and session state.

### Randomness

- Every generator, and every helper it calls, takes `random: Random` (production can default it to `Random.Default`). Never call `Random.nextInt`, `.random()` or `.shuffled()` without an argument in generator code, and never seed from `System.nanoTime()`.
- Tests always pass `Random(<fixed seed>)`. If a seed stops producing a puzzle after a generator change, pick a new one; don't add retries.
- One seed, not a sweep. `for (seed in 1..20)` and `repeat(200) { ... ?: return@repeat }` are search loops too: the skip hides inputs that no longer work, and the sweep is slow. When a test needs an input with some property (a board that needs a guess, a tree with several answers), find a seed once with a throwaway script and write that seed in the test.
- Work split across threads gets one `Random(random.nextLong())` per task, created on the submitting thread.

### Generators

Each generator (`cli/` or `engine/`) has seeded tests for every `Difficulty` it supports (one test per check, each iterating `Difficulty.entries` over a lazily generated map is fine). Each shows:

1. **Solvable.** The game's own solver, or the technique solver the grader uses, finishes the puzzle.
2. **Unique,** for games that need it. The solution count (`countSolutions`, `countStarBattleSolutions`, ...) is exactly 1.
3. **In the right band.** The grader (`classify*Difficulty`) returns the requested difficulty. Checking the entry's `difficulty` string is not enough.

A new game's generator doesn't merge without these tests. A tier that takes more than about a second to generate (Block Escape Medium and Expert) is tested in `cli/src/bankTest` instead, in a `*GenerationSlowTest` class.

### Committed data

Anything that reads the committed banks, Journey files or word lists in `shared/src/commonMain/composeResources/files/` or `cli/src/main/resources/` belongs in `cli/src/bankTest` (`./gradlew :cli:bankTest`), not in the fast suites. Every bank gets a `*BankVerificationTest` there that checks unique ids, a solution count of 1 where the game requires it, and the stored difficulty against the grader. Fast tests use small hand-written fixtures instead.

### Dependencies: fakes, not global mocks

- Pass collaborators in through the constructor, with a production default where that keeps `appViewModel { ... }` call sites unchanged, and use a fake in tests. Shared fakes live in `app/src/test/java/com/quietgrid/app/testutil/`; a game's own fake (`FakeCircuitPuzzles`, ...) sits next to its tests in `app/src/test/java/com/quietgrid/app/games/<id>/`, usually built on `testutil/FakePuzzleSource`.
- Don't add `mockkObject(...)` calls on singletons such as `*PuzzleBank`. Each game's ViewModel takes a small per-game interface that the bank object implements (for example `interface CircuitPuzzles { suspend fun randomPuzzle(...) }` with `object CircuitPuzzleBank : CircuitPuzzles`), and tests pass a fake of it.
- Don't fake `BundledFiles` with bank JSON to feed the shared `*PuzzleBank` object: it caches what it reads, so one test's fixture leaks into the next. Where the bank reader itself is under test, give it a class (`open class ArrowEscapeBankReader`, with `object ArrowEscapePuzzleBank : ArrowEscapeBankReader()`) and build a fresh instance per test with a `BundledFiles` fake that encodes fixture entries (`ArrowEscapeBankLookupTest`).
- `mockk<BundledFiles>(relaxed = true)` is fine where `BundledFiles` is passed through but never read.

## Current coverage

- `:engine` — canonical puzzle rules, solving techniques, and difficulty scoring for sudoku, takuzu,
  nonogram, and wordsearch. The deepest and most systematic coverage in the repo
  (`engine/src/commonTest/kotlin/com/quietgrid/engine/`, shared by the JVM and iOS simulator runs).
- `:cli` — offline puzzle generators, arg parsing, JSON writers (`cli/src/test/kotlin/com/quietgrid/cli/`).
- `:app` data layer — `SessionRepository`/`StatsRepository`/`SettingsRepository`
  (`app/src/test/java/com/quietgrid/app/data/`). These take an injected `DataStore<Preferences>`
  rather than a `Context`, so tests run against a real DataStore backed by a JUnit `TemporaryFolder`
  — no Robolectric or emulator needed.
- `:app` session layer — `PuzzleSessionController` (the shared timer/save/finish state machine every
  game ViewModel wraps) and all 8 `*PlayViewModel` classes
  (`app/src/test/java/com/quietgrid/app/games/<id>/<Id>PlayViewModelTest.kt`): session-start wiring,
  `endPuzzle` → abandoned loss, and — where a fixture makes it deterministic — a real win path.
- `:app` per-game pure logic — every game now has at least one `*LogicTest.kt`
  (`app/src/test/java/com/quietgrid/app/games/<id>/`); Minesweeper, Sudoku, and Takuzu additionally
  split out `*RulesTest`/`*ValidationTest` and `*NextMoveTest` files where those are meaningfully
  separate concerns from the core session logic. Next-move hint algorithms are tested lightly
  (guard clauses plus 1-2 hand-verified fixtures) rather than exhaustively per-technique, except
  where the technique isn't covered by `:engine` at all (Minesweeper's constraint-solving hint
  logic and Takuzu's recovery-hint detection are both app-layer-only, so those got more careful
  fixture work — see the `GUARANTEED_SAFE_TILE` test in `MinesweeperNextMoveTest` and the
  triple/balance/duplicate-mismatch tests in `TakuzuNextMoveTest` for the pattern to extend).

- `:app` Compose behavior tests — run on the JVM via Robolectric (no emulator), living in `src/test`
  per the project convention (`androidTest` is reserved for real instrumented/device tests, which
  this repo doesn't have yet). `QuietGridAppTest` (`app/src/test/java/com/quietgrid/app/`) composes the whole shared app and checks the home tabs; `BottomNavBarTest` (`app/src/test/java/com/quietgrid/app/ui/components/`)
  is the first one and the template to copy for more: `@RunWith(RobolectricTestRunner::class)`,
  `createAndroidComposeRule<ComponentActivity>()`, semantic matchers (`onNodeWithText`) sourced from
  real string resources via `composeRule.activity.getString(...)` rather than hardcoded copy.

- `:app` screenshot tests — Compose Preview Screenshot Testing tool (host-side, LayoutLib-based, no
  emulator). Live in the `screenshotTest` source set, e.g.
  `app/src/screenshotTest/kotlin/com/quietgrid/app/ui/components/BottomNavBarScreenshotTest.kt`:
  a set of `@PreviewTest`-annotated `@Preview` composables (Light/Dark/Pencil theme + one large-font
  variant), wrapped in the real `QuietGridTheme`. Reference images live in
  `app/src/screenshotTestDebug/reference/` (committed to the repo, not gitignored — they're the
  golden images tests diff against).
  - Generate/update references: `./gradlew :app:updateDebugScreenshotTest`
  - Validate against references: `./gradlew :app:validateDebugScreenshotTest`
  - HTML diff report on failure: `app/build/reports/screenshotTest/preview/debug/index.html`

- **Coverage (Jacoco)** — all three modules have the `jacoco` plugin applied.
  - `:engine` / `:cli`: `./gradlew :engine:jacocoTestReport :cli:jacocoTestReport` →
    `<module>/build/reports/jacoco/test/html/index.html`. `:cli`'s `jacocoTestReport` has an explicit
    `dependsOn(tasks.named("test"))` — the community `jacoco` plugin does **not** auto-wire that
    dependency for plain `org.jetbrains.kotlin.jvm` modules the way it does for `java`/`java-library`
    projects, so running `jacocoTestReport` alone with no execution data present silently no-ops
    (shows as `SKIPPED`) rather than failing loudly. `:engine` is a Kotlin Multiplatform module, so
    its `jacocoTestReport` is registered by hand in `engine/build.gradle.kts`: it depends on
    `jvmTest`, reads `build/jacoco/jvmTest.exec` and the classes in `build/classes/kotlin/jvm/main`.
    Don't remove either module's `dependsOn`.
  - `:app`: uses AGP's own coverage integration instead (`enableUnitTestCoverage = true` on the
    `debug` build type in `app/build.gradle.kts`), which *does* correctly wire its own test
    dependency. Run `./gradlew :app:createDebugUnitTestCoverageReport` →
    `app/build/reports/coverage/test/debug/index.html`.

- **Dependency injection (plain constructors).** There is no Hilt or Dagger.
  - `AppGraph` (`shared/src/commonMain/kotlin/com/quietgrid/app/AppGraph.kt`, with `AndroidAppGraph` in `:app`) builds every app-wide instance
    once, as a synchronized `by lazy` property: the DataStore, the Room database and its DAOs, the
    repositories, the platform services and `AppForeground`. `AndroidAppGraph` adds the Android-only
    `DailyReminderScheduler`, `QuickPlaySource` and `QuickPlayWidgetUpdater`.
    `QuietGridApplication.graph` holds it.
  - Android entry points (the Activity, the worker, the widget) read it with `context.appGraph`.
    Composables read `LocalAppGraph.current`, which `MainActivity` provides around its content.
  - Screens create ViewModels with `appViewModel { graph -> XxxPlayViewModel(graph.sessionRepository,
    ..., difficulty, resume) }`, a thin wrapper over lifecycle's `viewModel { }`. It uses the current
    `ViewModelStoreOwner` (the navigation entry) and keys the ViewModel by class name, and the lambda
    runs only when the ViewModel is first created. Per-screen values such as `difficulty` and `resume`
    are plain constructor arguments. A ViewModel that needs saved state or navigation arguments takes
    `createSavedStateHandle()` from the lambda's `CreationExtras` receiver, never `SavedStateHandle()`.
  - `QuietGridWorkerFactory` builds `DailyReminderWorker` for WorkManager. WorkManager looks the
    worker up by its stored class name, so reminders scheduled by older builds keep firing.
  - Tests build ViewModels and repositories directly with their constructors and fakes or `mockk`; no
    DI framework is involved. A Robolectric test that needs the real wiring reads
    `ApplicationProvider.getApplicationContext<Context>().appGraph`. Composables under test that call
    `appViewModel` or read `LocalAppGraph` need
    `CompositionLocalProvider(LocalAppGraph provides context.appGraph)` (see
    `StoreArtCaptureTest`), or the `setContentWithGraph` helper in
    `app/src/test/java/com/quietgrid/app/ui/TestGraph.kt`. `AppGraphTest` and
    `QuietGridWorkerFactoryTest` cover the wiring.
  - `AppArchitectureTest` fails in these cases:
    - an `:app` file imports `dagger.*`, `javax.inject.*` or `androidx.hilt.*`;
    - production code builds an empty `SavedStateHandle()`;
    - a ViewModel takes a `Context`;
    - a file in the portable set (see CLAUDE.md) imports `android.*`, `java.*`, `javax.*` or an
      `androidx.*` package outside the allowlist;
    - a file in the portable set calls a JVM-only API that needs no import: `System.`, `Charsets.`,
      `Math.`, `Thread.`, `synchronized(`, `::class.java`, `.javaClass`, `String.format`, or
      `@Volatile` without `import kotlin.concurrent.Volatile`.

- **Storage and platform services** (the iOS port's step 5+6):
  - **Migrations.** `QuietGridMigrationTest` builds each older database version with raw SQL
    through `AndroidSQLiteDriver` and opens it with the current Room setup from `:shared`, so every
    migration runs on real data. It uses `@Config(application = Application::class)` so the real
    app's startup does not open the same database file.
  - **Storage files.** `QuietGridStorageTest` checks that the DataStore keeps the file the old
    `preferencesDataStore` delegate used, and reads a value written there.
  - **Saved formats.** `SavedDateFormatTest` pins every stored date and time to a literal copied
    from what the app writes: the session envelope, badge dates, quiet tips, the reminder time,
    history and daily keys. If one of these breaks, users' saved data would decode differently.
  - **Small checks.**
    - `TodayTest`: `today()` across time zones.
    - `BankStreamingTest`: the streaming bank decoders (Word Search locale fallback, Arrow Escape tier index and entry lookup) on small encoded fixtures.
    - `SupportLinksTest`: `encodeUrlComponent` and the support link URLs.
    - `AndroidPlatformTest`: the Android platform implementations. `ComposeResourcesOnAndroidTest` checks that the packaged Compose resources open on Android.

- **Store screenshots** — `StoreArtCaptureTest`
  (`app/src/test/java/com/quietgrid/app/storeart/StoreArtCaptureTest.kt`) is a Roborazzi capture
  class that seeds demo data and Robolectric-renders the real app at 7" and 10" tablet sizes (Play)
  and iPhone 6.9" and iPad 13" sizes (App Store, through `IosLookalikeGraph`, which hides beta games
  like the iOS app) into `tools/store-art/captures/<device>/*.png` for framing into store listing
  images. `app/build.gradle.kts` leaves the `storeart` package out of `testDebugUnitTest` unless a
  `recordRoborazzi*` task or `-Proborazzi.test.record=true` is on the command line, so normal runs
  don't start it at all. Run it with
  `./gradlew :app:recordRoborazziDebug --tests "com.quietgrid.app.storeart.StoreArtCaptureTest"`.
  See [`tools/store-art/README.md`](../tools/store-art/README.md) for the full capture-to-store-art
  pipeline.

## Not yet covered

Instrumented (`androidTest`) tests, end-to-end tests. Only one component has a behavior test
(`BottomNavBar`) and one has a screenshot test (`BottomNavBar` again) — everything else is
untested at those layers.

## Robolectric SDK pin

Robolectric 4.14 only supports up to API 35, but the app's `compileSdk`/`targetSdk` is 36 — without
a pin, any Robolectric test fails to even initialize (`Package targetSdkVersion=36 > maxSdkVersion=35`).
`app/src/test/resources/robolectric.properties` sets `sdk=35` globally so individual test classes
don't need a per-class `@Config(sdk = [35])`. Bump this file (or remove it) once Robolectric ships
API 36 support. `AppLocaleAndroid12Test` sets `@Config(sdk = [32])` on purpose: the in-app language
works differently before Android 13, so that path needs an older SDK.

## Test infrastructure specifics

- **Fakes over mocks by default.** `app/src/test/java/com/quietgrid/app/testutil/FakeStores.kt` holds
  shared `FakeSessionStore`/`FakeStatsStore` fakes of the `SessionStore`/`StatsStore` interfaces,
  reused across `PuzzleSessionControllerTest` and every game's ViewModel test.
- **MockK is used only where a fake isn't possible.** Game ViewModels read bundled puzzles through a
  per-game interface (`CircuitPuzzles`, `SudokuPuzzles`, ...) that the `*PuzzleBank` object implements
  and that the ViewModel takes as a constructor parameter defaulting to the bank. Tests pass a fake
  (see "Dependencies: fakes, not global mocks" above) instead of `mockkObject(XxxPuzzleBank)`.
  `BundledFiles` itself can stay `mockk<BundledFiles>(relaxed = true)` since the fake never reads it.
- **Never wrap a `*PlayViewModel` test in `runTest { }` / use `backgroundScope`.** Every game ViewModel
  wires `PuzzleSessionController` into `viewModelScope`, and `PuzzleSessionController.runTicker()` is a
  deliberate `while(true) { delay(1000); ... }` loop that runs for as long as a puzzle is open — that's
  correct production behavior, not a bug. `kotlinx-coroutines-test`'s `runTest` unconditionally drains
  `Dispatchers.Main` at the end of every test (regardless of what dispatcher you pass it as context), so
  if `Dispatchers.Main` is set to a `TestDispatcher` and a ViewModel's ticker is running on it, that final
  drain never terminates — the whole test JVM spins at ~100% CPU forever. Confirmed via a `jstack` thread
  dump stuck in `TestCoroutineScheduler.advanceUntilIdleOr` → `PuzzleSessionController.runTicker`.

  Instead, every `*PlayViewModelTest` uses a plain (non-suspend) `@Test fun`, installs
  `Dispatchers.Main` via `MainDispatcherRule` (`app/src/test/java/com/quietgrid/app/MainDispatcherRule.kt`,
  built on `UnconfinedTestDispatcher()`), collects `SharedFlow`s on `CoroutineScope(mainDispatcherRule.dispatcher)`
  instead of `backgroundScope`, and advances time by calling `mainDispatcherRule.dispatcher.scheduler.advanceTimeBy(x)`
  / `.runCurrent()` directly on the `TestCoroutineScheduler` — never the ambient `TestScope` extensions,
  and never `advanceUntilIdle()` in any form.
