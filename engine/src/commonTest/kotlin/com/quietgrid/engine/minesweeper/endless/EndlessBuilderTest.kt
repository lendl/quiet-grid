package com.quietgrid.engine.minesweeper.endless

import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.test.Test
import kotlin.random.Random

class EndlessBuilderTest {

    private val start = ENDLESS_START_SECTION

    private fun openWithoutBuilding(world: EndlessWorld, pos: SectionPos): EndlessWorld =
        world.withSection(world.sections.getValue(pos).copy(state = SectionState.OPEN))

    private fun seenCells(world: EndlessWorld): Set<WorldCell> {
        val result = HashSet<WorldCell>()
        for (section in world.sections.values) for (cell in section.pos.cells()) {
            val state = world.cellStateAt(cell)
            if (state == EndlessCellState.REVEALED || state == EndlessCellState.KNOWN_MINE) {
                result.add(cell)
                result.addAll(cell.neighbors())
            }
        }
        return result
    }

    private fun buildAroundNorth(seed: Int): Pair<EndlessWorld, List<Pair<SectionPos, EndlessBuildResult>>> {
        val random = Random(seed)
        var world = startEndlessRun(WorldCell(4, 4), random).world
        if (world.stateOf(NORTH) == SectionState.BUILT) world = openWithoutBuilding(world, NORTH)
        val before = world
        val builds = mutableListOf<Pair<SectionPos, EndlessBuildResult>>()
        for (neighbor in NORTH.sideNeighbors()) {
            if (world.stateOf(neighbor) != SectionState.UNBUILT) continue
            val result = buildEndlessSection(world, neighbor, 2, random)
            builds += neighbor to result
            world = result.world
        }
        return before to builds
    }

    private val aroundNorth by lazy { buildAroundNorth(1) }
    private val builtWorld by lazy { aroundNorth.second.last().second.world }

    @Test
    fun `sections built around an open section never need the last path`() {
        assertEquals(emptyList(), aroundNorth.second.filter { it.second.stats.lastPathHits > 0 }.map { it.first })
    }

    @Test
    fun `a built section passes all its checks`() {
        for ((pos, result) in aroundNorth.second) {
            val gradeEntry = EndlessEntry.FromSection(pos.sideNeighbors().first { result.world.stateOf(it) == SectionState.OPEN })
            assertTrue(passesEndlessChecks(result.world, pos, endlessTargetsFor(2), gradeEntry, Random(0), lookAhead = false), "section $pos")
        }
    }

    @Test
    fun `the opening cap rejects an all-safe section`() {
        val world = allSafeWorld(3, mapOf(start to SectionState.OPEN))
        assertFalse(passesEndlessChecks(world, EAST, endlessTargetsFor(1), EndlessEntry.FromSection(start), Random(0), lookAhead = false, grade = false))
    }

    @Test
    fun `without the opening cap an all-safe section passes`() {
        val world = allSafeWorld(3, mapOf(start to SectionState.OPEN))
        assertTrue(
            passesEndlessChecks(world, EAST, endlessTargetsFor(1), EndlessEntry.FromSection(start), Random(0), lookAhead = false, grade = false, openingCap = null),
        )
    }

    @Test
    fun `built sections respect the opening cap`() {
        for ((pos, result) in aroundNorth.second) {
            val largest = largestEndlessOpeningThrough(result.world, pos)
            assertTrue(largest <= ENDLESS_OPENING_CAP, "section $pos opening $largest")
        }
    }

    @Test
    fun `halo mines never crowd an unbuilt section`() {
        val tap = WorldCell(4, 4)
        val world = rollEndlessSection(EndlessWorld.EMPTY, start, 1, 9, 9.0 / 81, Random(1), (tap.neighbors() + tap).toSet())
        for (section in world.sections.values.filter { it.state == SectionState.UNBUILT }) {
            assertTrue(section.layout.count { it == '*' } <= 3, "${section.pos}")
        }
    }

    @Test
    fun `the first opening is at most thirty cells`() {
        val started = startEndlessRun(WorldCell(4, 4), Random(1))
        assertTrue(largestEndlessOpeningThrough(started.world, ENDLESS_START_SECTION) <= 30)
    }

    @Test
    fun `a closed neighbour does not have to be enterable from the new section`() {
        val world = allSafeWorld(3, mapOf(start to SectionState.OPEN))
            .withSection(section(SectionPos(2, 0), SectionState.BUILT, List(ENDLESS_SECTION_SIZE) { row -> if (row == 8) "********." else "*********" }))

        assertTrue(
            passesEndlessChecks(world, EAST, endlessTargetsFor(1), EndlessEntry.FromSection(start), Random(0), lookAhead = false, openingCap = null),
        )
    }

    @Test
    fun `a section between two open neighbours needs only one way in`() {
        val northEast = SectionPos(1, -1)
        val wallFacingNorth = List(ENDLESS_SECTION_SIZE) { "*........" }
        val world = allSafeWorld(3, mapOf(start to SectionState.CLEARED, NORTH to SectionState.OPEN, EAST to SectionState.OPEN))
            .withSection(section(northEast, SectionState.BUILT, wallFacingNorth))

        assertFalse(solveEndlessSection(world, northEast, EndlessEntry.FromSection(NORTH)).solved)
        assertTrue(
            passesEndlessChecks(world, northEast, endlessTargetsFor(1), EndlessEntry.FromSection(NORTH), Random(0), lookAhead = false, grade = false, openingCap = null),
        )
    }

    @Test
    fun `a closed built neighbour can be the way in`() {
        val northEast = SectionPos(1, -1)
        val wallFacingSouth = List(ENDLESS_SECTION_SIZE) { row -> if (row == 8) "*********" else "........." }
        val world = allSafeWorld(3, mapOf(start to SectionState.CLEARED, NORTH to SectionState.BUILT, EAST to SectionState.OPEN))
            .withSection(section(northEast, SectionState.BUILT, wallFacingSouth))

        assertFalse(solveEndlessSection(world, northEast, EndlessEntry.FromSection(EAST)).solved)
        assertTrue(
            passesEndlessChecks(world, northEast, endlessTargetsFor(1), EndlessEntry.FromSection(EAST), Random(0), lookAhead = false, grade = false, openingCap = null),
        )
    }

    @Test
    fun `a failing look-ahead never forces the last path`() {
        val beyond = SectionPos(2, 0)
        val walled = List(ENDLESS_SECTION_SIZE) { row -> if (row == 8) "********." else "*********" }
        val base = allSafeWorld(3, mapOf(start to SectionState.OPEN))
        val world = EndlessWorld(base.sections - EAST)
            .withSection(section(beyond, SectionState.UNBUILT, walled))

        val result = buildEndlessSection(world, EAST, 1, Random(0), EndlessEntry.FromSection(start), openingCap = null)

        assertEquals(0, result.stats.lastPathHits)
        assertTrue(solveEndlessSection(result.world, EAST, EndlessEntry.FromSection(start)).solved)
    }

    @Test
    fun `a built section and its halo are fully fixed`() {
        for (section in builtWorld.sections.values.filter { it.state != SectionState.UNBUILT }) {
            assertTrue((section.pos.cells() + section.pos.halo()).all { builtWorld.mineAt(it) != null }, "${section.pos}")
        }
    }

    @Test
    fun `seen cells never change`() {
        val before = aroundNorth.first
        for (cell in seenCells(before)) assertEquals(before.mineAt(cell), builtWorld.mineAt(cell), "$cell")
    }

    @Test
    fun `only rebuildable cells change when a section is rebuilt`() {
        val candidate = assertNotNull(builtWorld.sections.values.firstOrNull { it.state == SectionState.BUILT && !builtWorld.isSeen(it.pos) })
        val allowed = rebuildableCells(builtWorld, candidate.pos)
        val result = assertNotNull(rebuildEndlessSection(builtWorld, candidate.pos, Random(1)))
        val changed = builtWorld.sections.values.flatMap { it.pos.cells() }
            .filter { cell -> builtWorld.mineAt(cell)?.let { it != result.mineAt(cell) } == true }
        assertEquals(emptyList(), changed.filter { it !in allowed })
    }

    @Test
    fun `seen cells are never rebuildable`() {
        val world = startEndlessRun(WorldCell(4, 4), Random(3)).world
        val seen = seenCells(world)

        for (section in world.sections.values) {
            if (section.state == SectionState.UNBUILT) continue
            assertTrue(rebuildableCells(world, section.pos).none { it in seen })
        }
    }

    @Test
    fun `a partly seen section keeps its unseen cells rebuildable`() {
        val base = allSafeWorld(2, mapOf(start to SectionState.OPEN))
        val east = base.sections.getValue(EAST)
        val revealedCell = WorldCell(13, 4)
        val cells = StringBuilder(east.cells).apply { set(revealedCell.localIndex, 'o') }.toString()
        val world = base.withSection(east.copy(cells = cells))

        val interior = EAST.cells().filter { (it.x - 9) in 1..7 && it.y in 1..7 }.toSet()
        val seen = (revealedCell.neighbors() + revealedCell).toSet()

        assertEquals(interior - seen, rebuildableCells(world, EAST))
    }

    @Test
    fun `rebuildable cells skip other sections and their halos`() {
        val northEast = SectionPos(1, -1)
        val world = EndlessWorld(allSafeWorld(2, mapOf(start to SectionState.OPEN)).sections - northEast)

        val expected = EAST.cells().filter { (it.x - 9) in 1..7 && it.y in 0..7 }.toSet() +
            (11..15).map { WorldCell(it, -1) }

        assertEquals(expected, rebuildableCells(world, EAST))
    }

    @Test
    fun `a rebuild without an open neighbour is refused`() {
        val beyond = SectionPos(2, 0)
        val world = allSafeWorld(3, mapOf(start to SectionState.CLEARED, EAST to SectionState.CLEARED))

        assertTrue(rebuildableCells(world, beyond).isNotEmpty())
        assertEquals(null, rebuildEndlessSection(world, beyond, Random(1)))
    }

    @Test
    fun `protected first-tap cells stay safe`() {
        val tap = WorldCell(8, 0)
        val world = startEndlessRun(tap, Random(1)).world
        assertEquals(emptyList(), (tap.neighbors() + tap).filter { world.mineAt(it) != false })
    }

    @Test
    fun `the first tap is revealed`() {
        val tap = WorldCell(8, 0)
        assertEquals(EndlessCellState.REVEALED, startEndlessRun(tap, Random(1)).world.cellStateAt(tap))
    }
}
