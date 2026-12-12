# Difficulty standard

This page defines what Easy, Medium, Hard and Expert mean in every game, and the rules each game's grader (`classify*Difficulty` in `:engine`) must follow. A tier describes what a solver at that level can do. It is not "what feels hard to us" and not "how many steps the solver took". When a game's grader and this page disagree, the grader is wrong.

## The reference solver

Each tier is defined by one imagined solver who:

- solves in their head and by marking cells, without notes on paper, and without undo as a search tool,
- knows the game's techniques up to their tier (the per-game tables below) and nothing above it,
- can follow one what-if at a time, up to the depth their tier allows,
- never guesses: every placement follows from a technique or a what-if that ends in a visible break.

| Tier | What the solver does |
|---|---|
| Easy | Looks at one row, column or region (or line, cage, clue) at a time, plus the cover check: "a piece here would cover every open cell of that region". Every move is visible by looking at one unit. |
| Medium | Also checks room ("a piece here leaves that region space for one star, and it needs two", including two neighbouring rows or columns together) and pairs two units ("these two regions fill these two rows"). No what-ifs. |
| Hard | Also counts three units together, uses blocks and fixed totals, and uses what-ifs up to depth 3. |
| Expert | Knows every technique in the game's table, including the rare ones, and uses what-ifs up to depth 5. |

A puzzle that the Expert solver cannot finish is not Expert. It is rejected.

## What-ifs

A what-if is: place one piece as a test, follow the moves that test forces, and drop the test when something visibly breaks.

- **Depth** is the number of pieces the test forces after the first one, up to the break. Testing a star that immediately leaves a region with no room is depth 0. Testing a star that forces two more stars before a column breaks is depth 2.
- **Limits:** Easy and Medium 0 (no what-ifs). Hard 3. Expert 5.
- **One at a time:** no what-if inside a what-if.
- **Visible break:** the test must end in something the player can see: a unit with too few open cells for what it still needs, two pieces that break a placement rule, a clue that can no longer be met.
- **Forced moves inside a what-if** are only the game's simplest placement technique (a unit with exactly as many open cells as pieces it needs). A what-if that needs a harder technique inside it counts as one depth deeper for each such step.

Why 3 and 5: a person holds about four things in mind at once (Cowan, "The magical number 4 in short-term memory", 2001). Depth 3 keeps the whole test in mind. Depth 5 is the most an expert follows before it turns into bookkeeping. Treat both as starting values to adjust with play data, not as fixed truths.

## Grading rules for every game

1. **Grade by the hardest thing the puzzle requires.** The tier comes from the hardest technique the reference solver must use and the deepest what-if they must follow. How often a technique is used does not raise the tier. Counts may order puzzles inside a tier (Journey ratings), never move them between tiers.
2. **Size is not difficulty.** A bigger board has more steps, not harder ones. Any tier may use any size the game allows. A tier may set a size range for layout reasons, never to stand in for difficulty.
3. **The grader must know every technique in the game's table.** A grader that lacks a technique falls back to a what-if or a deeper search, and overrates the puzzle. Before a tier boundary depends on a what-if, the techniques below it must all be implemented.
4. **Easy and simple checks must not count as what-ifs.** If a test breaks at depth 0, it is a cover check (Easy) or a room check (Medium), not a what-if.
5. **Prefer the easiest route.** At every step the grader uses the easiest technique available, so a puzzle is never rated by a harder path than a solver would take.
6. **Every puzzle has one solution** and is solvable by its tier's reference solver from start to end. Uniqueness may be checked with a fast exact counter, but the tier always comes from the technique solver.
7. **Search width orders puzzles inside a tier.** When a what-if is needed, the number of cells a solver could reasonably try at that point (the open cells in the smallest unit that still needs a piece) is recorded. Fewer choices means easier to find. This orders the Journey; it does not move tiers.

## Per-game technique tables

Each game lists its techniques from easiest to hardest and the first tier that may need each one. "Missing" means the grader does not implement it yet, which is a bug under rule 3.

### Star Battle (2 and 3 stars)

| Technique | What the solver sees | First tier | In grader |
|---|---|---|---|
| Forced star | A row, column or region has exactly as many open cells as stars it still needs. | Easy | `FORCED_PLACEMENT` |
| Structural confinement | A region lies in one row or column, so the rest of that line is out. | Easy | `STRUCTURAL_CONFINEMENT` |
| Confinement | A region's open cells lie in one row or column (or a line's open cells in one region). | Easy | `CONFINEMENT` |
| Cover check | A star here would leave a row, column or region with fewer open cells than stars it needs. | Easy | `COVER` |
| Room check | A star here would leave a row, column, region or two neighbouring rows or columns without room for their stars, once no-touching is counted. | Medium | `TOUCH` |
| Pairing, 2 units | 2 regions fill exactly 2 rows or columns (or the reverse). | Medium | `PAIRING` |
| Pairing, 3 units | 3 regions fill exactly 3 rows or columns. | Hard | `TRIPLE_PAIRING` |
| 2×2 blocks | A region, line or pair of lines whose open cells fit in exactly as many 2×2 squares as stars it needs holds one star per square. Cells that touch a whole square, other cells in a square, and cells shared by two squares are out. | Hard | `BLOCKS` |
| What-if, depth 1 to 3 | | Hard | `CHAIN` (`chainDepth` = depth) |
| Pairing, 4 to 6 units | 4 to 6 regions fill exactly that many rows or columns. | Expert | `LARGE_PAIRING` |
| Mixed counting | A band of rows (or columns) holds some regions whole; the stars left over must come from the regions that cross it, so a region that has to spend all its stars there loses its cells outside. | Expert | `MIXED_COUNTING` |
| What-if, depth 4 to 5 | | Expert | `CHAIN` |

The grader follows this page since the change that added it: tiers come from the hardest step (`starBattleStepTier`), what-ifs stop at depth 5 and always take the shallowest one available, and every tier may use any board size the game allows (9 to 10 for two stars, 13 for three stars). Known gaps:

- No three-star board solves without room checks, so three-star Easy is empty. Three-star Hard and Expert boards are slow to generate.

### Animal Doku (one queen per row, column and region, no touching)

| Technique | What the solver sees | First tier | In grader |
|---|---|---|---|
| Single | A row, column or region has one open cell. | Easy | `SINGLETON` |
| Structural confinement | A region lies in one row or column. | Easy | `STRUCTURAL_CONFINEMENT` |
| Confinement | A region's open cells lie in one row or column (or the reverse). | Easy | `CONFINEMENT` |
| Cover check | A queen here would leave a row, column or region with no open cell. | Easy | `CHAIN` with no forced queens (`chainDepth` 1) |
| Pairing, 2 units | | Medium | `PAIRING_2` |
| Pairing, 3 units | | Hard | `PAIRING_3` |
| What-if, depth 1 to 3 | | Hard | `CHAIN` (depth = `chainDepth - 1`) |
| Pairing, 4 to 6 units | | Expert | `PAIRING_4_PLUS` |
| What-if, depth 4 to 5 | | Expert | `CHAIN` |

The grader follows this page (`animalDokuStepTier`). Board sizes per tier (`ANIMALDOKU_SIZES_BY_DIFFICULTY`) only steer the generator; the tier itself never depends on size. With one queen per unit there is no room check beyond the cover check, so Medium starts at pairing.

### Other games

Not audited yet. Each game gets its own table and gap list here before its grader changes.

## Checking a game against this page

1. Write the game's table: techniques, first tier, and whether the grader has each one.
2. Implement missing techniques up to Expert, easiest first.
3. Change `classify*Difficulty` to grade by hardest technique and deepest what-if, with the depth limits above.
4. Dry-run a regrade of the bank (`regrade --game <id>` without `--write`) and review how many puzzles move and a few examples from each move.
5. Only then write the bank, rebuild ratings and the Journey, and run `./gradlew :cli:bankTest`.
