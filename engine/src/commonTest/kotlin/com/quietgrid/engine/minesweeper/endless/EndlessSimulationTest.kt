package com.quietgrid.engine.minesweeper.endless

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.Test
import kotlin.random.Random

private const val CLEARS_PER_RUN = 40

private val simulated by lazy { simulateEndlessRun(CLEARS_PER_RUN, Random(1)) }

class EndlessSimulationTest {
    private val world get() = simulated.world

    @Test
    fun `a seeded run never gets stuck`() {
        assertFalse(simulated.stuck)
    }

    @Test
    fun `a seeded run never hits a mine`() {
        assertFalse(simulated.hitMine)
    }

    @Test
    fun `a seeded run never needs the last path`() {
        assertEquals(0, simulated.stats.lastPathHits)
    }

    @Test
    fun `a seeded run strands no section`() {
        assertEquals(0, simulated.strandedSections)
    }

    @Test
    fun `a seeded run clears the sections it was asked to`() {
        assertTrue(simulated.sectionsCleared >= CLEARS_PER_RUN, "cleared ${simulated.sectionsCleared}")
    }

    @Test
    fun `a seeded run ends with no stalled section`() {
        assertEquals(emptySet(), endlessStalledSections(world))
    }

    @Test
    fun `a seeded run keeps every opening within the cap`() {
        assertTrue(simulated.largestOpening <= ENDLESS_OPENING_CAP, "largest opening ${simulated.largestOpening}")
    }

    @Test
    fun `unbuilt sections of a seeded run have nothing revealed`() {
        val leaked = world.sections.values.filter { it.state == SectionState.UNBUILT }
            .filter { section -> section.pos.cells().any { world.cellStateAt(it) == EndlessCellState.REVEALED } }
        assertEquals(emptyList(), leaked.map { it.pos })
    }

    @Test
    fun `open sections of a seeded run have built neighbours`() {
        val exposed = world.sections.values.filter { it.state == SectionState.OPEN }
            .filter { section -> section.pos.sideNeighbors().any { world.stateOf(it) == SectionState.UNBUILT } }
        assertEquals(emptyList(), exposed.map { it.pos })
    }

    @Test
    fun `built sections of a seeded run can be solved from a neighbour`() {
        val sealed = world.sections.values.filter { it.state == SectionState.BUILT }.filterNot { section ->
            section.pos.sideNeighbors().any { neighbor ->
                world.stateOf(neighbor).let { it == SectionState.OPEN || it == SectionState.BUILT } &&
                    solveEndlessSection(world, section.pos, EndlessEntry.FromSection(neighbor)).solved
            }
        }
        assertEquals(emptyList(), sealed.map { it.pos })
    }

    @Test
    fun `a long run saves in about a hundred characters per section`() {
        val world = simulateEndlessRun(CLEARS_PER_RUN, Random(11)).world

        val json = Json.encodeToString(ListSerializer(String.serializer()), encodeEndlessSections(world))

        assertTrue(json.length / world.sections.size <= 120, "${json.length / world.sections.size} chars per section")
    }

    @Test
    fun `encoded sections decode to the same world`() {
        val world = simulateEndlessRun(10, Random(4)).world

        assertEquals(world, decodeEndlessSections(encodeEndlessSections(world)))
    }

    @Test
    fun `a broken section string does not decode`() {
        assertNull(decodeEndlessSections(listOf("0,0,2,1,abc")))
        assertNull(decodeEndlessSections(listOf("nonsense")))
    }

    @Test
    fun `the bot never offers a mine or a closed cell`() {
        val random = Random(3)
        var world = startEndlessRun(WorldCell(4, 4), random).world
        repeat(30) {
            val moves = nextEndlessBotMoves(world, random)
            for (cell in moves) {
                assertEquals(false, world.mineAt(cell))
                assertEquals(SectionState.OPEN, world.stateOf(cell.section))
                world = revealEndlessCell(world, cell).world
            }
            if (endlessNeedsSettle(world)) world = settleEndlessWorld(world, random).world
        }
    }

    @Test
    fun `no move exists when nothing is open`() {
        assertNull(nextEndlessBotMove(allSafeWorld(1, emptyMap()), Random(1)))
    }
}
