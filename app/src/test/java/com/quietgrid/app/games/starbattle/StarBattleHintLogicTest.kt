package com.quietgrid.app.games.starbattle

import com.quietgrid.app.ui.components.HintSpotlightTone
import com.quietgrid.engine.starbattle.StarBattleBand
import com.quietgrid.engine.starbattle.StarBattleBlocks
import com.quietgrid.engine.starbattle.StarBattleChainLink
import com.quietgrid.engine.starbattle.StarBattleContradiction
import com.quietgrid.engine.starbattle.StarBattleContradictionKind
import com.quietgrid.engine.starbattle.StarBattleHint
import com.quietgrid.engine.starbattle.StarBattleSquare
import com.quietgrid.engine.starbattle.StarBattleStep
import com.quietgrid.engine.starbattle.StarBattleTechnique
import com.quietgrid.engine.starbattle.StarBattleUnit
import com.quietgrid.engine.starbattle.StarBattleUnitKind
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.starbattle_blocks_intro_title
import com.quietgrid.shared.resources.starbattle_blocks_shared_body
import com.quietgrid.shared.resources.starbattle_blocks_square_body
import com.quietgrid.shared.resources.starbattle_blocks_square_out_body
import com.quietgrid.shared.resources.starbattle_blocks_square_star_body
import com.quietgrid.shared.resources.starbattle_chain_conclusion_body
import com.quietgrid.shared.resources.starbattle_chain_conclusion_title
import com.quietgrid.shared.resources.starbattle_chain_forced_body
import com.quietgrid.shared.resources.starbattle_chain_forced_title
import com.quietgrid.shared.resources.starbattle_chain_stuck_few_body
import com.quietgrid.shared.resources.starbattle_chain_stuck_room_body
import com.quietgrid.shared.resources.starbattle_chain_stuck_title
import com.quietgrid.shared.resources.starbattle_chain_suppose_body
import com.quietgrid.shared.resources.starbattle_chain_suppose_title
import com.quietgrid.shared.resources.starbattle_hint_band_empty_body
import com.quietgrid.shared.resources.starbattle_hint_band_full_body
import com.quietgrid.shared.resources.starbattle_hint_blocks_out_body
import com.quietgrid.shared.resources.starbattle_hint_blocks_place_body
import com.quietgrid.shared.resources.starbattle_hint_chain_body
import com.quietgrid.shared.resources.starbattle_hint_chain_long_body
import com.quietgrid.shared.resources.starbattle_hint_confined_to_line_body
import com.quietgrid.shared.resources.starbattle_hint_cover_body
import com.quietgrid.shared.resources.starbattle_hint_forced_body
import com.quietgrid.shared.resources.starbattle_hint_line_confined_to_region_body
import com.quietgrid.shared.resources.starbattle_hint_lines_fill_regions_body
import com.quietgrid.shared.resources.starbattle_hint_regions_fill_lines_body
import com.quietgrid.shared.resources.starbattle_hint_room_body
import com.quietgrid.shared.resources.starbattle_technique_chain
import com.quietgrid.shared.resources.starbattle_technique_cover
import com.quietgrid.shared.resources.starbattle_technique_forced
import com.quietgrid.shared.resources.starbattle_technique_group
import com.quietgrid.shared.resources.starbattle_technique_pairing
import com.quietgrid.shared.resources.starbattle_technique_room
import com.quietgrid.shared.resources.starbattle_technique_triple
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test

private fun row(index: Int) = StarBattleUnit(StarBattleUnitKind.ROW, index)
private fun column(index: Int) = StarBattleUnit(StarBattleUnitKind.COLUMN, index)
private fun region(index: Int) = StarBattleUnit(StarBattleUnitKind.REGION, index)

private val CHAIN_STEP = StarBattleStep.Elimination(
    listOf(0 to 0),
    StarBattleTechnique.CHAIN,
    chainDepth = 1,
    contradiction = StarBattleContradiction(listOf(region(3)), StarBattleContradictionKind.NO_ROOM, listOf(3 to 3)),
    forced = listOf(StarBattleChainLink(2 to 3, row(2), listOf(2 to 3))),
)

private val CHAIN_HINT = StarBattleHint.Deduction(
    CHAIN_STEP,
    openCells = setOf(3 to 2, 3 to 3),
    chainOpenCells = setOf(2 to 1, 2 to 3, 2 to 5, 3 to 2, 3 to 3),
)

private val BLOCKS_HINT = StarBattleHint.Deduction(
    StarBattleStep.Elimination(
        listOf(0 to 2, 1 to 0, 1 to 1),
        StarBattleTechnique.BLOCKS,
        blocks = StarBattleBlocks(
            units = listOf(row(0)),
            squares = listOf(
                StarBattleSquare(0, 0, listOf(0 to 0, 0 to 1), null, listOf(1 to 0, 1 to 1)),
                StarBattleSquare(0, 4, listOf(0 to 4, 0 to 5), null, emptyList()),
            ),
            shared = listOf(0 to 2),
        ),
    ),
    openCells = setOf(0 to 0, 0 to 1, 0 to 2, 0 to 4, 0 to 5),
)

private val BLOCKS_PLACEMENT_HINT = StarBattleHint.Deduction(
    StarBattleStep.Placement(
        listOf(0 to 4),
        StarBattleTechnique.BLOCKS,
        listOf(row(0)),
        StarBattleBlocks(
            units = listOf(row(0)),
            squares = listOf(
                StarBattleSquare(0, 0, listOf(0 to 0, 0 to 1), null, emptyList()),
                StarBattleSquare(0, 3, listOf(0 to 4), 0 to 4, emptyList()),
            ),
            shared = emptyList(),
        ),
    ),
    openCells = setOf(0 to 0, 0 to 1, 0 to 4),
)

private fun elimination(
    sources: List<StarBattleUnit>,
    targets: List<StarBattleUnit>,
    technique: StarBattleTechnique = StarBattleTechnique.CONFINEMENT,
) = StarBattleHint.Deduction(StarBattleStep.Elimination(listOf(0 to 0), technique, sources = sources, targets = targets), setOf(1 to 1))

private fun contradictionHint(technique: StarBattleTechnique, chainDepth: Int = 0) = StarBattleHint.Deduction(
    StarBattleStep.Elimination(
        listOf(1 to 1),
        technique,
        chainDepth = chainDepth,
        contradiction = StarBattleContradiction(listOf(row(2)), StarBattleContradictionKind.TOO_FEW_CELLS, listOf(2 to 5)),
    ),
    openCells = setOf(2 to 0, 2 to 1, 2 to 2, 2 to 5),
)

private fun bandHint(crossingFull: Boolean) = StarBattleHint.Deduction(
    StarBattleStep.Elimination(
        listOf(2 to 4),
        StarBattleTechnique.MIXED_COUNTING,
        sources = listOf(row(2), row(3)),
        targets = listOf(region(2)),
        band = StarBattleBand(listOf(row(2), row(3)), listOf(region(3)), listOf(region(2)), crossingFull),
    ),
    openCells = setOf(2 to 4),
)

class StarBattleHintLogicTest {
    @Test
    fun `a chain has a frame to suppose, one per forced star, one when stuck and one to conclude`() {
        assertEquals(4, starBattleDetailFrameCount(CHAIN_HINT))
        assertEquals(0, starBattleDetailFrameCount(elimination(listOf(region(0)), listOf(row(3)))))
        assertEquals(0, starBattleDetailFrameCount(StarBattleHint.Reveal(1, 1)))
    }

    @Test
    fun `chain frame copy names the unit each frame is about`() {
        assertEquals(
            StarBattleHintCopy(Res.string.starbattle_chain_suppose_title, Res.string.starbattle_chain_suppose_body),
            starBattleDetailFrameCopy(CHAIN_HINT, 0),
        )
        assertEquals(
            StarBattleHintCopy(Res.string.starbattle_chain_forced_title, Res.string.starbattle_chain_forced_body, listOf(listOf(row(2)))),
            starBattleDetailFrameCopy(CHAIN_HINT, 1),
        )
        assertEquals(
            StarBattleHintCopy(Res.string.starbattle_chain_stuck_title, Res.string.starbattle_chain_stuck_room_body, listOf(listOf(region(3)))),
            starBattleDetailFrameCopy(CHAIN_HINT, 2),
        )
        assertEquals(
            StarBattleHintCopy(Res.string.starbattle_chain_conclusion_title, Res.string.starbattle_chain_conclusion_body),
            starBattleDetailFrameCopy(CHAIN_HINT, 3),
        )
    }

    @Test
    fun `a chain that leaves a unit too few cells gets the too-few stuck copy`() {
        val tooFew = CHAIN_HINT.copy(step = CHAIN_STEP.copy(contradiction = CHAIN_STEP.contradiction?.copy(kind = StarBattleContradictionKind.TOO_FEW_CELLS)))
        assertEquals(Res.string.starbattle_chain_stuck_few_body, starBattleDetailFrameCopy(tooFew, 2).bodyRes)
    }

    @Test
    fun `the suppose frame shows a numbered faded star on the tried cell`() {
        val highlight = starBattleDetailFrameHighlight(CHAIN_HINT, HINT_TEST_REGIONS, 0)
        assertEquals(listOf(0 to 0), highlight.starCells)
        assertTrue(highlight.numberedStars)
        assertTrue(highlight.crossCells.isEmpty())
        assertEquals(HintSpotlightTone.FOCUS, highlight.toneOf(0 to 0))
        assertEquals(HintSpotlightTone.CONTEXT, highlight.toneOf(1 to 1))
        assertEquals(HintSpotlightTone.DIMMED, highlight.toneOf(7 to 7))
    }

    @Test
    fun `a forced frame crosses the open cells the stars rule out and adds the forced star`() {
        val highlight = starBattleDetailFrameHighlight(CHAIN_HINT, HINT_TEST_REGIONS, 1)
        assertEquals(listOf(0 to 0, 2 to 3), highlight.starCells)
        assertEquals(setOf(2 to 1, 2 to 5), highlight.crossCells)
        assertEquals(HintSpotlightTone.FOCUS, highlight.toneOf(2 to 1))
        assertEquals(HintSpotlightTone.CONTEXT, highlight.toneOf(2 to 7))
    }

    @Test
    fun `the stuck frame crosses the open cells the stars took from the broken unit`() {
        val highlight = starBattleDetailFrameHighlight(CHAIN_HINT, HINT_TEST_REGIONS, 2)
        assertEquals(listOf(0 to 0, 2 to 3), highlight.starCells)
        assertEquals(setOf(3 to 2), highlight.crossCells)
        assertEquals(HintSpotlightTone.FOCUS, highlight.toneOf(3 to 3))
        assertEquals(HintSpotlightTone.CONTEXT, highlight.toneOf(2 to 2))
    }

    @Test
    fun `the conclusion frame drops the faded stars and crosses the tried cell`() {
        val highlight = starBattleDetailFrameHighlight(CHAIN_HINT, HINT_TEST_REGIONS, 3)
        assertTrue(highlight.starCells.isEmpty())
        assertEquals(setOf(0 to 0), highlight.crossCells)
    }

    @Test
    fun `the chain summary shows a faded star on the tried cell and no X marks`() {
        val highlight = starBattleHintHighlight(CHAIN_HINT, HINT_TEST_REGIONS)
        assertEquals(listOf(0 to 0), highlight.starCells)
        assertTrue(highlight.crossCells.isEmpty())
        assertEquals(HintSpotlightTone.FOCUS, highlight.toneOf(3 to 2))
    }

    @Test
    fun `a cover check crosses the cells the faded star would rule out`() {
        val highlight = starBattleHintHighlight(contradictionHint(StarBattleTechnique.COVER), HINT_TEST_REGIONS)
        assertEquals(listOf(1 to 1), highlight.starCells)
        assertEquals(setOf(2 to 0, 2 to 1, 2 to 2), highlight.crossCells)
        assertEquals(HintSpotlightTone.FOCUS, highlight.toneOf(2 to 5))
        assertEquals(HintSpotlightTone.CONTEXT, highlight.toneOf(2 to 7))
    }

    @Test
    fun `blocks have an intro frame, one per square and one for shared cells`() {
        assertEquals(4, starBattleDetailFrameCount(BLOCKS_HINT))
        assertEquals(Res.string.starbattle_blocks_intro_title, starBattleDetailFrameCopy(BLOCKS_HINT, 0).titleRes)
        assertEquals(Res.string.starbattle_blocks_square_out_body, starBattleDetailFrameCopy(BLOCKS_HINT, 1).bodyRes)
        assertEquals(Res.string.starbattle_blocks_square_body, starBattleDetailFrameCopy(BLOCKS_HINT, 2).bodyRes)
        assertEquals(Res.string.starbattle_blocks_shared_body, starBattleDetailFrameCopy(BLOCKS_HINT, 3).bodyRes)
        assertEquals(listOf(listOf(row(0))), starBattleDetailFrameCopy(BLOCKS_HINT, 1).unitArgs)
    }

    @Test
    fun `a square frame spotlights its square and crosses what it rules out`() {
        val highlight = starBattleDetailFrameHighlight(BLOCKS_HINT, HINT_TEST_REGIONS, 1)
        assertEquals(setOf(1 to 0, 1 to 1), highlight.crossCells)
        assertEquals(HintSpotlightTone.FOCUS, highlight.toneOf(0 to 0))
        assertEquals(HintSpotlightTone.FOCUS, highlight.toneOf(1 to 1))
        assertEquals(HintSpotlightTone.CONTEXT, highlight.toneOf(0 to 4))
        assertEquals(HintSpotlightTone.DIMMED, highlight.toneOf(1 to 4))
    }

    @Test
    fun `the shared frame crosses the cells two squares share`() {
        val highlight = starBattleDetailFrameHighlight(BLOCKS_HINT, HINT_TEST_REGIONS, 3)
        assertEquals(setOf(0 to 2), highlight.crossCells)
    }

    @Test
    fun `a blocks placement shows the star in the square that has one cell left`() {
        assertEquals(3, starBattleDetailFrameCount(BLOCKS_PLACEMENT_HINT))
        assertEquals(Res.string.starbattle_blocks_square_star_body, starBattleDetailFrameCopy(BLOCKS_PLACEMENT_HINT, 2).bodyRes)
        assertEquals(listOf(0 to 4), starBattleDetailFrameHighlight(BLOCKS_PLACEMENT_HINT, HINT_TEST_REGIONS, 2).starCells)
        assertEquals(Res.string.starbattle_hint_blocks_place_body, starBattleHintCopy(BLOCKS_PLACEMENT_HINT).bodyRes)
        assertEquals(Res.string.starbattle_hint_blocks_out_body, starBattleHintCopy(BLOCKS_HINT).bodyRes)
    }

    @Test
    fun `forced copy names its unit and its highlight shows the stars`() {
        val hint = StarBattleHint.Deduction(StarBattleStep.Placement(listOf(2 to 4), StarBattleTechnique.FORCED_PLACEMENT, listOf(column(4))), setOf(2 to 4))
        assertEquals(
            StarBattleHintCopy(Res.string.starbattle_technique_forced, Res.string.starbattle_hint_forced_body, listOf(listOf(column(4)))),
            starBattleHintCopy(hint),
        )
        val highlight = starBattleHintHighlight(hint, HINT_TEST_REGIONS)
        assertEquals(listOf(2 to 4), highlight.starCells)
        assertEquals(HintSpotlightTone.CONTEXT, highlight.toneOf(0 to 4))
        assertEquals(HintSpotlightTone.DIMMED, highlight.toneOf(2 to 3))
    }

    @Test
    fun `elimination copy picks the sentence for the source and target shape`() {
        assertEquals(Res.string.starbattle_hint_confined_to_line_body, starBattleHintCopy(elimination(listOf(region(0)), listOf(row(3)))).bodyRes)
        assertEquals(Res.string.starbattle_hint_regions_fill_lines_body, starBattleHintCopy(elimination(listOf(region(0), region(3)), listOf(row(2), row(3)))).bodyRes)
        assertEquals(Res.string.starbattle_hint_line_confined_to_region_body, starBattleHintCopy(elimination(listOf(row(3)), listOf(region(3)))).bodyRes)
        assertEquals(Res.string.starbattle_hint_lines_fill_regions_body, starBattleHintCopy(elimination(listOf(column(0), column(1)), listOf(region(1), region(4)))).bodyRes)
        assertEquals(listOf(listOf(row(3)), listOf(region(3))), starBattleHintCopy(elimination(listOf(row(3)), listOf(region(3)))).unitArgs)
    }

    @Test
    fun `pairing sizes get their own titles`() {
        val sources = listOf(region(0), region(3))
        val targets = listOf(row(2), row(3))
        assertEquals(Res.string.starbattle_technique_pairing, starBattleHintCopy(elimination(sources, targets, StarBattleTechnique.PAIRING)).titleRes)
        assertEquals(Res.string.starbattle_technique_triple, starBattleHintCopy(elimination(sources, targets, StarBattleTechnique.TRIPLE_PAIRING)).titleRes)
        assertEquals(Res.string.starbattle_technique_group, starBattleHintCopy(elimination(sources, targets, StarBattleTechnique.LARGE_PAIRING)).titleRes)
    }

    @Test
    fun `cover, room and chain copy name the unit that breaks`() {
        assertEquals(
            StarBattleHintCopy(Res.string.starbattle_technique_cover, Res.string.starbattle_hint_cover_body, listOf(listOf(row(2)))),
            starBattleHintCopy(contradictionHint(StarBattleTechnique.COVER)),
        )
        assertEquals(Res.string.starbattle_technique_room, starBattleHintCopy(contradictionHint(StarBattleTechnique.TOUCH)).titleRes)
        assertEquals(Res.string.starbattle_hint_room_body, starBattleHintCopy(contradictionHint(StarBattleTechnique.TOUCH)).bodyRes)
        val short = starBattleHintCopy(contradictionHint(StarBattleTechnique.CHAIN, chainDepth = 1))
        assertEquals(Res.string.starbattle_technique_chain, short.titleRes)
        assertEquals(Res.string.starbattle_hint_chain_body, short.bodyRes)
        assertEquals(Res.string.starbattle_hint_chain_long_body, starBattleHintCopy(contradictionHint(StarBattleTechnique.CHAIN, chainDepth = 3)).bodyRes)
    }

    @Test
    fun `band copy names the band and the regions that lose cells`() {
        val empty = starBattleHintCopy(bandHint(crossingFull = false))
        assertEquals(Res.string.starbattle_hint_band_empty_body, empty.bodyRes)
        assertEquals(listOf(listOf(row(2), row(3)), listOf(region(2))), empty.unitArgs)
        assertEquals(Res.string.starbattle_hint_band_full_body, starBattleHintCopy(bandHint(crossingFull = true)).bodyRes)
    }

    @Test
    fun `an X on a star's cell becomes a wrong mark hint`() {
        val star = HINT_TEST_STARS.first()
        val session = createStarBattleSession(HINT_TEST_PUZZLE).withCell(star.first, star.second, StarBattleCellState.MARKED)
        assertEquals(StarBattleHint.WrongMark(star.first, star.second), findStarBattleSessionHint(session))
    }

    @Test
    fun `locked wrong cells count as X marks`() {
        val cells = List(8) { row -> List(8) { col -> if (row to col in HINT_TEST_STARS) StarBattleCellState.EMPTY else StarBattleCellState.LOCKED_WRONG } }
        val hint = assertIs<StarBattleHint.Deduction>(findStarBattleCellsHint(HINT_TEST_PUZZLE, cells))
        assertEquals(StarBattleTechnique.FORCED_PLACEMENT, hint.step.technique)
    }

    @Test
    fun `no hint once the puzzle is over`() {
        val session = createStarBattleSession(HINT_TEST_PUZZLE).copy(status = StarBattleStatus.WON)
        assertNull(findStarBattleSessionHint(session))
    }

    @Test
    fun `applying an elimination marks only empty cells`() {
        val cells = createStarBattleSession(HINT_TEST_PUZZLE).withCell(0, 1, StarBattleCellState.LOCKED_WRONG).cells
        val hint = StarBattleHint.Deduction(StarBattleStep.Elimination(listOf(0 to 0, 0 to 1), StarBattleTechnique.CONFINEMENT), emptySet())
        val after = applyStarBattleHintToCells(cells, hint)
        assertEquals(StarBattleCellState.MARKED, after[0][0])
        assertEquals(StarBattleCellState.LOCKED_WRONG, after[0][1])
    }

    @Test
    fun `applying a placement locks every star it names`() {
        val cells = createStarBattleSession(HINT_TEST_PUZZLE).cells
        val hint = StarBattleHint.Deduction(StarBattleStep.Placement(listOf(0 to 0, 0 to 5), StarBattleTechnique.FORCED_PLACEMENT, listOf(row(0))), emptySet())
        val after = applyStarBattleHintToCells(cells, hint)
        assertEquals(StarBattleCellState.LOCKED_CORRECT, after[0][0])
        assertEquals(StarBattleCellState.LOCKED_CORRECT, after[0][5])
    }

    @Test
    fun `wrong X marks are dropped and the rest kept`() {
        val star = HINT_TEST_STARS.first()
        val other = (0 until 8).map { star.first to it }.first { it !in HINT_TEST_STARS }
        val cells = createStarBattleSession(HINT_TEST_PUZZLE)
            .withCell(star.first, star.second, StarBattleCellState.MARKED)
            .withCell(other.first, other.second, StarBattleCellState.MARKED)
            .cells
        val cleaned = withoutWrongStarBattleMarks(HINT_TEST_PUZZLE, cells)
        assertEquals(StarBattleCellState.EMPTY, cleaned[star.first][star.second])
        assertEquals(StarBattleCellState.MARKED, cleaned[other.first][other.second])
    }
}
