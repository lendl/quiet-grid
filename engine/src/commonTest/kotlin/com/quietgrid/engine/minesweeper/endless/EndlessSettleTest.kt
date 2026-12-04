package com.quietgrid.engine.minesweeper.endless

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.Test
import kotlin.random.Random

class EndlessSettleTest {

    private val start = ENDLESS_START_SECTION

    private fun everyOpenSectionHasBuiltNeighbours(world: EndlessWorld): Boolean =
        world.sections.values.filter { it.state == SectionState.OPEN }
            .all { section -> section.pos.sideNeighbors().all { world.stateOf(it) != SectionState.UNBUILT } }

    private val southEast = SectionPos(1, 1)

    private fun cornerWorld(flagShared: Boolean = false): EndlessWorld {
        val hidden = "-".repeat(ENDLESS_SECTION_CELLS)
        val eastRows = List(ENDLESS_SECTION_SIZE) { row -> if (row >= 7) ".********" else "*********" }
        val southRows = List(ENDLESS_SECTION_SIZE) { row -> if (row == 0) "*******.." else "*********" }
        val southEastRows = List(ENDLESS_SECTION_SIZE) { row -> if (row == 0) "........." else ".????????" }
        fun cellsWithFlags(rows: List<String>) =
            if (flagShared) rows.joinToString("").map { if (it == '.') 'f' else '-' }.joinToString("") else hidden
        return islandWorld(3, safe = setOf(start), states = mapOf(start to SectionState.OPEN))
            .withSection(section(EAST, SectionState.BUILT, eastRows, cellsWithFlags(eastRows)))
            .withSection(section(SOUTH, SectionState.BUILT, southRows, cellsWithFlags(southRows)))
            .withSection(section(southEast, SectionState.UNBUILT, southEastRows))
    }

    @Test
    fun `settle builds a section an opening runs into and continues it`() {
        val revealed = revealEndlessCell(cornerWorld(), WorldCell(4, 4)).world
        assertTrue(endlessNeedsSettle(revealed))

        val result = settleEndlessWorld(revealed, Random(1)).world

        assertTrue(result.stateOf(southEast) != SectionState.UNBUILT)
        assertEquals(EndlessCellState.REVEALED, result.cellStateAt(WorldCell(9, 9)))
        assertTrue(endlessStalledSections(result).isEmpty())
    }

    @Test
    fun `a stalled opening behind flags is still built`() {
        val revealed = revealEndlessCell(cornerWorld(flagShared = true), WorldCell(4, 4)).world
        assertEquals(SectionState.BUILT, revealed.stateOf(EAST))
        assertEquals(SectionState.BUILT, revealed.stateOf(SOUTH))
        assertEquals(setOf(southEast), endlessStalledSections(revealed))

        val result = settleEndlessWorld(revealed, Random(1)).world

        assertTrue(result.stateOf(southEast) != SectionState.UNBUILT)
        assertEquals(EndlessCellState.REVEALED, result.cellStateAt(WorldCell(9, 9)))
    }

    private fun settledAfterClearingStart(): EndlessSettleResult {
        val random = Random(1)
        val started = startEndlessRun(WorldCell(4, 4), random).world
        return settleEndlessWorld(revealEverySafeCell(started, start), random)
    }

    @Test
    fun `after settle no section is stalled`() {
        assertEquals(emptySet(), endlessStalledSections(settledAfterClearingStart().world))
    }

    @Test
    fun `after settle every open section has built neighbours`() {
        assertTrue(everyOpenSectionHasBuiltNeighbours(settledAfterClearingStart().world))
    }

    private fun startedWithOpenStart(): Pair<EndlessWorld, Random> {
        val random = Random(1)
        val world = startEndlessRun(WorldCell(4, 4), random).world
        assertEquals(SectionState.OPEN, world.stateOf(start), "seed 1 no longer leaves the start section open")
        return world to random
    }

    @Test
    fun `first tap opens the start section`() {
        assertEquals(SectionState.OPEN, startEndlessRun(WorldCell(4, 4), Random(1)).world.stateOf(start))
    }

    @Test
    fun `first tap builds the neighbours of every open section`() {
        assertTrue(everyOpenSectionHasBuiltNeighbours(startEndlessRun(WorldCell(4, 4), Random(1)).world))
    }

    @Test
    fun `clearing a section marks it cleared`() {
        val result = settledAfterClearingStart()
        assertEquals(SectionState.CLEARED to true, result.world.stateOf(start) to (result.newlyCleared >= 1))
    }

    @Test
    fun `clearing a section flags its mines`() {
        val world = settledAfterClearingStart().world
        val mines = start.cells().filter { world.mineAt(it) == true }
        assertEquals(mines.map { EndlessCellState.FLAGGED }, mines.map { world.cellStateAt(it) })
    }

    @Test
    fun `clearing a section opens its neighbours`() {
        val world = settledAfterClearingStart().world
        val closed = start.sideNeighbors().filter { world.stateOf(it) != SectionState.OPEN && world.stateOf(it) != SectionState.CLEARED }
        assertEquals(emptyList(), closed)
    }

    @Test
    fun `a section built during the first clear gets level two`() {
        val (started, random) = startedWithOpenStart()
        val before = started.sections.values.filter { it.state != SectionState.UNBUILT }.map { it.pos }.toSet()
        val result = settleEndlessWorld(revealEverySafeCell(started, start), random)
        assertEquals(1, result.newlyCleared)
        val builtInSettle = result.world.sections.values.filter { it.state != SectionState.UNBUILT && it.pos !in before }
        assertTrue(builtInSettle.isNotEmpty(), "nothing was built during the settle")
        assertEquals(builtInSettle.map { 2 }, builtInSettle.map { it.level })
    }

    @Test
    fun `sections built before the first clear keep level one`() {
        val (started, random) = startedWithOpenStart()
        val result = settleEndlessWorld(revealEverySafeCell(started, start), random)
        assertEquals(start.sideNeighbors().map { 1 }, start.sideNeighbors().map { result.world.sections.getValue(it).level })
    }

    @Test
    fun `a neighbour already fully revealed clears right after it opens`() {
        val (started, random) = startedWithOpenStart()
        val east = started.sections.getValue(EAST)
        val eastRevealed = east.copy(cells = east.layout.map { if (it == '*') '-' else 'o' }.joinToString(""))
        val world = revealEverySafeCell(started.withSection(eastRevealed), start)

        val result = settleEndlessWorld(world, random)

        assertEquals(SectionState.CLEARED, result.world.stateOf(start))
        assertEquals(SectionState.CLEARED, result.world.stateOf(EAST))
        assertTrue(result.world.clearedCount >= 2)
        assertTrue(EAST.sideNeighbors().all { result.world.stateOf(it) != SectionState.UNBUILT })
        assertTrue(everyOpenSectionHasBuiltNeighbours(result.world))
    }

    @Test
    fun `clearing never opens a neighbour that cannot be solved from it`() {
        val base = islandWorld(3, safe = setOf(start, NORTH, SOUTH, WEST), states = mapOf(start to SectionState.OPEN))
        val revealedStart = base.sections.getValue(start).copy(cells = "o".repeat(ENDLESS_SECTION_CELLS))
        val world = base.withSection(revealedStart).withSection(section(EAST, SectionState.BUILT, List(ENDLESS_SECTION_SIZE) { row -> if (row == 8) "********." else "*********" }))

        val result = settleEndlessWorld(world, Random(1)).world

        assertEquals(SectionState.CLEARED, result.stateOf(start))
        assertEquals(SectionState.BUILT, result.stateOf(EAST))
        for (neighbor in listOf(NORTH, SOUTH, WEST)) {
            val state = result.stateOf(neighbor)
            assertTrue(state == SectionState.OPEN || state == SectionState.CLEARED)
        }
    }

    @Test
    fun `seeded runs repeat exactly`() {
        val first = startEndlessRun(WorldCell(2, 6), Random(5))
        val second = startEndlessRun(WorldCell(2, 6), Random(5))

        assertEquals(first.world, second.world)
        assertEquals(first.stats, second.stats)
    }
}
