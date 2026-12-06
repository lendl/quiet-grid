# Nonogram play screen redesign: implementation guide

Status: built on 2026-12-06. All five phases went in as one change, not one PR per phase. See "Implementation notes" at the end for where the build differs from this plan.
Design canvas: https://claude.ai/artifact/DsA4MpbwxDpJE5JevPoAUF (screens 2 to 9).

The goal is a nonogram board that is easier to read and harder to mess up: clear clue tiles, lines every 5 cells, feedback for each clue number, a calmer drag, undo, and live mistake feedback. The work also prepares the board for 15x15 grids.

Read `docs/ui-guidelines.md` section 11 before you start. Everything here stays inside `GamePlayScaffold`, and the grid never moves.

## Before the redesign

| Area | Before | File |
| --- | --- | --- |
| Clues | Plain 13 sp text next to the grid. A finished line fades to 30% alpha | `games/nonogram/NonogramGrid.kt` |
| Cells | Each cell has its own rounded 1 dp border. No 5-cell guides | `NonogramGrid.kt` |
| Focus | Nothing shows which row or column you are working on | none |
| Drag | Paints every cell the finger crosses, in any direction, and overwrites filled cells and crosses | `NonogramGrid.kt` gesture, `applyNonogramPaint` in `NonogramLogic.kt` |
| Undo | None. Sudoku, Killer Sudoku and Who Did It have one | none |
| Mistakes | None. `mistakeCheck` is off in `NonogramDefinition` | `NonogramDefinition.kt` |
| Auto crosses | Done: a finished line fills its empty cells with crosses (`autoFillCompletedLines`) | `NonogramLogic.kt` |

Grid sizes in the bank (after `dc6faee5`): Easy 10x5, Medium 10x5 and 10x10, Hard 10x10 and 15x15 (86 puzzles), Expert 10x10 and 15x15 (69 puzzles). `nonogramSizesForDifficulty` already makes 15x15 for Hard and Expert. The longest clues are 5 numbers in a row and 5 in a column on 10-wide grids, and 7 and 7 on 15x15. Before the redesign, both play screens passed `zoomable = false`, so 15x15 puzzles had very small cells.

## Phases

The plan was one PR per phase, in order. Because 15x15 puzzles were already in the bank, phase 5 was needed right away.

### Phase 1: board look (screens 2, 5 and 6)

All changes are in `NonogramBoard` (`NonogramGrid.kt`).

1. **Clue tiles.** Each row clue and each column clue gets its own rounded tile (6 dp radius) with the numbers inside:
   - Row tile: fills the clue column, height = cell size, 2 dp inset top and bottom, 4 dp gap to the grid. Numbers end-aligned, 7 dp apart.
   - Column tile: width = cell size, 2 dp inset left and right, numbers stacked and bottom-aligned, 4 dp gap to the grid.
   - Default tile color: `surfaceContainerHigh`. Number color: `onSurface`, bold.
   - Clue text size scales with the cell: 14 sp at 28 dp cells and up, 13 sp from 22 dp, 11 sp below that. Measure the clue area with the chosen size, as the code does today with `textMeasurer`.
2. **Grid lines.** Draw the grid as one surface instead of 100 bordered boxes:
   - 1 dp `outlineVariant` lines between cells.
   - 2 dp `onSurfaceVariant` lines after every 5th row and column (for 10x5 that means only the row line).
   - 2 dp `onSurface` outer frame, 3 dp corner radius.
   - Draw the lines in one `Canvas` (`drawBehind`) under the cell layer. That is also faster than 100 bordered `Box`es.
   - A filled cell is `primary`, inset 1 dp, 2 dp radius. A cross is a drawn ×, not a text glyph, in `onSurfaceVariant`, about 40% of the cell.
3. **Active row and column.** Keep `activeCell: Pair<Int, Int>?` in `NonogramPlayViewModel`. Set it on every tap and on the last cell of a drag, and clear it when a hint shows. It is UI state only and is not persisted. While it is set:
   - The row tile and the column tile use `primaryContainer`, with numbers in `onPrimaryContainer`.
   - Empty cells in that row and column get a light `primary` tint (about 6% alpha) over `surface`.
   - Hint colors win over this tint. The paint order is: fill, hint target, hint evidence, active line, surface.
4. **Finished lines.** A finished tile turns `surfaceContainer` and its numbers `onSurfaceVariant` at 50% alpha. The whole tile no longer fades with `alpha(0.3f)`, so the numbers stay legible.
5. **Pencil theme.** Use only `MaterialTheme.colorScheme` colors and no hardcoded hex values, so `LocalIsPencilTheme` needs no extra branch. Check that the active tint stays visible in Pencil.

Acceptance: the board is fully on screen in all six layouts of section 11.8. The 28 dp and 25 dp cell targets came from the old 4-number rows. With the 5-number rows now in the bank, expect about 25 dp cells on a 390 dp phone. Check this on a device.

### Phase 2: per-number clue progress (screen 2)

Clue numbers that are certainly placed get struck through and muted, before the whole line is done.

1. **Engine first** (CLAUDE.md "Shared puzzle engine"). Add the following to `engine/src/commonMain/kotlin/com/quietgrid/engine/nonogram/NonogramSolver.kt`:

   ```kotlin
   fun nonogramClueProgress(line: List<NonogramCellValue>, clues: List<Int>): List<Boolean>?
   ```

   - It returns `null` when `enumerateLinePlacements` finds no placement, which means the line contradicts its clue (phase 4 uses this).
   - Otherwise clue `k` is `true` when every placement starts block `k` at the same index `s` and cells `s until s + clues[k]` are all filled (`== 1`).
   - A clue of `[0]` is `true` once the line has no filled cell and no empty cell left.
   - Cost: `enumerateLinePlacements` is fine for 10 and 15 cells, but compute it once per changed line, not on every recomposition. Cache the results per line in the ViewModel and recompute only the row and column of each changed cell.
2. **App.** `NonogramBoard` takes `rowProgress: List<List<Boolean>?>` and `colProgress: List<List<Boolean>?>`. A `true` number is drawn with `TextDecoration.LineThrough` in `onSurfaceVariant` at 50% alpha.
3. **Tests** (`engine/src/commonTest`, `kotlin.test`), one scenario each, with literal lines (no generators, no randomness):
   - a fully solved line marks every clue
   - a block pinned by a cross and the edge is marked, while a floating block of the same length is not
   - two clues of the same length with only the first one fixed
   - a contradicting line returns `null`
   - a `[0]` clue

### Phase 3: calmer drag, and undo (screens 3 and 4)

1. **Lock the drag to one line.** In the `pointerInput` gesture in `NonogramGrid.kt`, decide the axis after the touch slop (a larger `|dx|` means the row, otherwise the column) and keep it until the finger lifts. Cells are taken on that axis from the start cell to the finger's projected position, so a wobble into the next row is ignored. Moving back shrinks the run.
2. **Preview, then commit.** While dragging, keep the run in local state and draw those cells as a 45% alpha fill (Fill mode) or a faint × (Cross mode). Call `onDragPaint` once on lift with the whole run. That makes one drag one undo step, and the board does not recompose for every cell.
3. **Counter chip.** Above the finger, show the run length in a small `inverseSurface` chip with `inverseOnSurface` bold text, 15 sp. It only shows while dragging and draws in the board's overlay layer, so the grid doesn't move.
4. **Only change empty cells.** `applyNonogramPaint` skips cells that are not `null`. The drag value still comes from the input mode: a drag in Fill mode never turns crosses into fills, and the reverse holds too. A single tap keeps toggling as today (`cycleForMode`).
5. **Undo.**
   - Add `canUndo` and `onUndo()` to `NonogramPlayViewModel`, the same way as `KillerSudokuViewModel`: a snapshot stack of `NonogramSession`, capped at 50, pushed before each tap or drag commit. The stack is not persisted.
   - A hint reveal also pushes a snapshot, but undo does not refund `hintsUsed`.
   - Auto crosses from `autoFillCompletedLines` belong to the move that caused them, so one undo removes both.
6. **Dock.** Show Undo to the left of the Fill / Cross switch, sized like the switch. Grow the switch so each option is at least 48 dp tall on phones. Reuse the existing `sudoku_undo` string, or add a shared `play_undo` key if a review prefers that. Undo is greyed out when the stack is empty. Keep `dockHeight` fixed per size class (section 11.2) and check the sideways phone panel at 168 dp wide. There Undo goes above the switch.
7. **Tests** (`app/src/test`, fakes from `testutil/`, no `mockkObject`):
   - a drag over a filled cell in Cross mode leaves it filled
   - one undo after a drag that finished a line restores both the run and the auto crosses
   - undo is unavailable on a fresh puzzle

### Phase 4: mistake feedback (screen 4)

1. Set `mistakeCheck = true` in `NonogramDefinition.capabilities`. The game Settings tab then shows the existing "Check lines as you go" toggle (`GameToggle.MISTAKES`, read from `LocalGamePlayPreferences.current.showMistakes`).
2. When the toggle is on, a line whose `nonogramClueProgress` is `null` is wrong:
   - Its tile uses `errorContainer` with a 1.5 dp `error` border, and its numbers turn `error`.
   - The border keeps the state visible without relying on color, which matters in Pencil.
   - When the toggle is off, nothing changes visually.
3. When a line first becomes wrong, show the scaffold's hint-card slot with the message "Row 7 can't match its clue anymore" and a short reason. Don't add a new overlay. New strings stay English only (CLAUDE.md "Localization during development"). The card hides after the next move that doesn't break a line.
4. This only checks against the clues, never against the stored solution, so a different valid solution is never called wrong. Leave the solution check to the hint.
5. Mistake counting for stats (`accuracyTracked`) stays out of scope.

### Phase 5: big grids (screens 7 to 9)

With dense clues (7 numbers per line), a 15x15 grid fits but gets 18 dp cells on a 390 dp phone and 16 dp on a 360 dp phone. That is too small to tap. So:

1. Set `pinchZoom = true` in `NonogramDefinition.capabilities` and pass `zoomable = preferences.pinchZoom && puzzle.cols > 10` to `PuzzleBoardContainer` in both `NonogramPlayScreen` and `NonogramChallengerPlayScreen`.
2. **Pinned clues.** Zoom and pan only the cell layer. Draw the row clue column and the column clue band outside the zoom, and give them the same scale and the same offset on one axis each. Then the clues for the visible rows and columns always show. `ZoomableBoardSurface` reports `onVisibleBoundsChange`, so use that to offset the clue layers.
3. **Overview.** At zoom levels above 1, show a 45 dp minimap in the bottom right corner above the dock. It shows the board in grey with the visible area outlined in `primary`.
4. Use single-finger drag for painting and two fingers for pan and zoom: pass `singleFingerPan = false`.
5. The generator change for 15x15 (`nonogramSizesForDifficulty`) is already done. Its grading and bank checks stay a separate task.

## Out of scope

- Lives or hearts like the reference apps. Quiet Grid tracks mistakes in stats, not with a game over.
- Translations. Run one translation pass for all new keys when the redesign ships.

## Checks for each PR

- `./gradlew compileDebugKotlin` and `./gradlew assembleDebug`
- `./gradlew :shared:testAndroidHostTest` and `./gradlew '-Pquietgrid.ios=true' :shared:compileKotlinIosSimulatorArm64` (the board code lives in `shared/src`)
- Phase 2 also: `./gradlew :engine:test`. `:cli:bankTest` is not needed, because the new function changes neither solving nor grading
- The `docs/ui-guidelines.md` checklist, in all six layouts

## Implementation notes

Where the build differs from the plan above, and why:

- **Clue progress.** The engine has no `enumerateLinePlacements`. `solveNonogramLine` now also returns `fixedStarts`: the start of each block when exactly one start fits, otherwise -1. `nonogramClueProgress` (`engine/.../nonogram/NonogramClueProgress.kt`) marks a clue when its block has a fixed start and all of its cells are filled. Solving and grading results don't change.
- **Mistake reason.** `nonogramLineConflict` gives the short reason for a wrong line: more filled cells than the clue adds up to, a filled block longer than any clue number, or no way to place the blocks.
- **Progress cache.** `NonogramClueProgressCache` (`NonogramLogic.kt`) recomputes only the rows and columns whose cells changed since the last board.
- **Mistake card.** `GamePlayScaffold` has a new `notice` parameter. It shows a game message in the hint card's place, only while no hint card is showing, and its ✕ hides it. `noticesEnabled` keeps room for that card in the sideways phone and tablet landscape layouts. So the card also works when the player has turned hints off.
- **Hints and undo.** A Nonogram hint only highlights cells and never changes the board, so it pushes no undo step. Undo keeps the current `hintsUsed`, so a hint is never refunded.
- **Zoom.** `NonogramBoard` handles zoom itself rather than through `PuzzleBoardContainer` and `ZoomableBoardSurface`, because only the cell layer may zoom while the clues stay pinned. Zoom is on when the grid is wider than 10 cells and the pinch-zoom preference is on. Two fingers zoom and pan, one finger paints.
- **Overview.** The minimap sits in the empty top-left corner between the two clue bands instead of in the bottom right corner, so it never covers cells.
- **Dock.** `nonogramDockHeight` replaces `playModeDockHeight`. The switch is 56 dp tall on phones (48 dp per option) and 64 dp on tablets. Undo reuses the `sudoku_undo` string.
- **Challenger.** Challenger also gets undo, the active line, clue progress and the error-coloured wrong-line tiles. It gets no mistake card.
- **Full-size board.** The board has no frame card around it (`showFrame = false`), because the clue tiles already give it its shape. It passes its real shape to the scaffold (`rememberNonogramBoardAspectRatio`), so the grid takes the full width or height instead of a square slot. The padding around the board went from 12 dp to 2 dp.
- **Grid edge.** The outer edge is drawn like the every-5 lines (2 dp `onSurfaceVariant`, square corners), not as a 2 dp `onSurface` frame with rounded corners. It follows the grid when zoomed, so the edge of the visible area never looks like the edge of the grid.
- **Clue text.** All copies of a clue number share one measured text layout, so every number is drawn with an explicit decoration (`LineThrough` or `None`). Otherwise a strike-through from one number shows up on the others.
- **Untranslated strings.** The new `nonogram_mistake_*` keys are English only, until the translation pass.
