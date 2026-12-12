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
| Easy | Looks at one row, column or region (or line, cage, clue) at a time. Every move is visible in that unit alone. |
| Medium | Also uses checks that span units: "a piece here would leave that region with no room". No counting of several units together, no what-ifs. |
| Hard | Also counts several units together (pairing, blocks, fixed totals) and uses what-ifs up to depth 3. |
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
4. **Easy and simple checks must not count as what-ifs.** If a test breaks at depth 0, it is a cross-unit check (Medium), not a what-if.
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
| Cross-unit check | A star here would leave a row, column or region without room for its stars. | Medium | `TOUCH` |
| Band check | A star here would leave two neighbouring rows or columns without room for their stars. | Medium | `TOUCH` |
| Pairing, 2 to 3 units | 2 or 3 regions fill exactly 2 or 3 rows or columns. | Hard | `PAIRING` |
| 2×2 blocks | A region (or band) whose open cells fit in exactly as many 2×2 squares as stars it needs holds one star per square. Cells that touch a whole square are out. | Hard | Missing |
| What-if, depth 1 to 3 | | Hard | `CHAIN` (depth = `chainDepth - 1`) |
| Pairing, 4 to 6 units | 4 to 6 regions fill exactly that many rows or columns. | Expert | `PAIRING` up to 4 only |
| Mixed counting | Regions and lines counted together to a fixed total. | Expert | Missing |
| What-if, depth 4 to 5 | | Expert | `CHAIN`, but allows up to depth 10 today |

Known gaps against this page (today's grader):

- Tiers use counts (`STARBATTLE_MEDIUM_MIN_TOUCHES`, `STARBATTLE_HARD_MIN_TOUCHES`, `STARBATTLE_EXPERT_MIN_CHAINS`), which breaks rule 1 and makes big boards look hard (rule 2). Most 3-star Hard boards need no what-if at all.
- 2×2 blocks and mixed counting are missing, and pairing stops at 4 units, so some what-ifs stand in for techniques a solver would use (rule 3).
- `MAX_CHAIN_PROPAGATION_DEPTH = 10` allows what-ifs deeper than 5.

### Animal Doku (one queen per row, column and region, no touching)

| Technique | What the solver sees | First tier | In grader |
|---|---|---|---|
| Single | A row, column or region has one open cell. | Easy | `SINGLETON` |
| Structural confinement | A region lies in one row or column. | Easy | `STRUCTURAL_CONFINEMENT` |
| Confinement | A region's open cells lie in one row or column (or the reverse). | Easy | `CONFINEMENT` |
| Cross-unit check | A queen here would leave a row, column or region with no open cell. | Medium | Missing (counted as a `CHAIN`) |
| Pairing, 2 to 3 units | 2 or 3 regions fill exactly 2 or 3 rows or columns. | Hard | `PAIRING_2`, `PAIRING_3` |
| What-if, depth 1 to 3 | | Hard | `CHAIN` (depth = `chainDepth - 1`) |
| Pairing, 4+ units | | Expert | `PAIRING_4_PLUS` |
| What-if, depth 4 to 5 | | Expert | `CHAIN`, but allows up to depth 10 today |

Known gaps against this page:

- The cross-unit check is missing, so every "a queen here empties that region" counts as a chain. Re-solving the old one-star Star Battle Hard boards (Animal Doku Expert boards) with that check added took the median chain count from 15 to 0, so many Animal Doku Hard and Expert boards are likely overrated.
- Hard and Expert need minimum chain counts (`ANIMALDOKU_HARD_MIN_CHAINS`, `ANIMALDOKU_EXPERT_MIN_CHAINS`), which breaks rule 1.
- Easy and Medium are tied to step counts and to 4 to 6 cell boards, which breaks rule 2.

### Other games

Not audited yet. Each game gets its own table and gap list here before its grader changes.

## Checking a game against this page

1. Write the game's table: techniques, first tier, and whether the grader has each one.
2. Implement missing techniques up to Expert, easiest first.
3. Change `classify*Difficulty` to grade by hardest technique and deepest what-if, with the depth limits above.
4. Dry-run a regrade of the bank (`regrade --game <id>` without `--write`) and review how many puzzles move and a few examples from each move.
5. Only then write the bank, rebuild ratings and the Journey, and run `./gradlew :cli:bankTest`.
