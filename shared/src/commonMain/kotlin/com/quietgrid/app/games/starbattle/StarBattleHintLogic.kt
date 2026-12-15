package com.quietgrid.app.games.starbattle

import com.quietgrid.engine.starbattle.StarBattleContradictionKind
import com.quietgrid.engine.starbattle.StarBattleHint
import com.quietgrid.engine.starbattle.StarBattlePuzzleEntry
import com.quietgrid.engine.starbattle.StarBattleStep
import com.quietgrid.engine.starbattle.StarBattleTechnique
import com.quietgrid.engine.starbattle.StarBattleUnit
import com.quietgrid.engine.starbattle.StarBattleUnitKind
import com.quietgrid.engine.starbattle.cells
import com.quietgrid.engine.starbattle.findStarBattleHint
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.starbattle_blocks_intro_body
import com.quietgrid.shared.resources.starbattle_blocks_intro_title
import com.quietgrid.shared.resources.starbattle_blocks_shared_body
import com.quietgrid.shared.resources.starbattle_blocks_shared_title
import com.quietgrid.shared.resources.starbattle_blocks_square_body
import com.quietgrid.shared.resources.starbattle_blocks_square_out_body
import com.quietgrid.shared.resources.starbattle_blocks_square_star_body
import com.quietgrid.shared.resources.starbattle_blocks_square_title
import com.quietgrid.shared.resources.starbattle_chain_conclusion_body
import com.quietgrid.shared.resources.starbattle_chain_conclusion_title
import com.quietgrid.shared.resources.starbattle_chain_forced_again_title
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
import com.quietgrid.shared.resources.starbattle_hint_reveal_body
import com.quietgrid.shared.resources.starbattle_hint_reveal_title
import com.quietgrid.shared.resources.starbattle_hint_room_body
import com.quietgrid.shared.resources.starbattle_hint_wrong_mark_body
import com.quietgrid.shared.resources.starbattle_hint_wrong_mark_title
import com.quietgrid.shared.resources.starbattle_technique_band
import com.quietgrid.shared.resources.starbattle_technique_blocks
import com.quietgrid.shared.resources.starbattle_technique_chain
import com.quietgrid.shared.resources.starbattle_technique_confinement
import com.quietgrid.shared.resources.starbattle_technique_cover
import com.quietgrid.shared.resources.starbattle_technique_forced
import com.quietgrid.shared.resources.starbattle_technique_group
import com.quietgrid.shared.resources.starbattle_technique_pairing
import com.quietgrid.shared.resources.starbattle_technique_room
import com.quietgrid.shared.resources.starbattle_technique_triple
import org.jetbrains.compose.resources.StringResource

private fun List<List<StarBattleCellState>>.replaceCell(row: Int, col: Int, value: StarBattleCellState): List<List<StarBattleCellState>> =
    mapIndexed { r, line -> if (r != row) line else line.mapIndexed { c, cell -> if (c != col) cell else value } }

private fun List<StarBattleUnit>.cellsIn(regions: List<List<Int>>): Set<Pair<Int, Int>> = flatMap { it.cells(regions) }.toSet()

fun isStarBattleSolved(puzzle: StarBattlePuzzleEntry, cells: List<List<StarBattleCellState>>): Boolean =
    cells.sumOf { line -> line.count { it == StarBattleCellState.LOCKED_CORRECT } } == puzzle.size * puzzle.k

fun withoutWrongStarBattleMarks(puzzle: StarBattlePuzzleEntry, cells: List<List<StarBattleCellState>>): List<List<StarBattleCellState>> =
    cells.mapIndexed { row, line ->
        line.mapIndexed { col, cell -> if (cell == StarBattleCellState.MARKED && col in puzzle.solution[row]) StarBattleCellState.EMPTY else cell }
    }

fun applyStarBattleHintToCells(cells: List<List<StarBattleCellState>>, hint: StarBattleHint): List<List<StarBattleCellState>> = when (hint) {
    is StarBattleHint.WrongMark -> cells.replaceCell(hint.row, hint.col, StarBattleCellState.EMPTY)
    is StarBattleHint.Reveal -> cells.replaceCell(hint.row, hint.col, StarBattleCellState.LOCKED_CORRECT)
    is StarBattleHint.Deduction -> when (val step = hint.step) {
        is StarBattleStep.Placement -> step.cells.fold(cells) { current, (row, col) -> current.replaceCell(row, col, StarBattleCellState.LOCKED_CORRECT) }
        is StarBattleStep.Elimination -> step.cells.fold(cells) { current, (row, col) ->
            if (current[row][col] == StarBattleCellState.EMPTY) current.replaceCell(row, col, StarBattleCellState.MARKED) else current
        }
    }
}

fun findStarBattleSessionHint(session: StarBattleSession): StarBattleHint? {
    if (session.status != StarBattleStatus.PLAYING) return null
    return findStarBattleCellsHint(session.puzzle, session.cells)
}

fun findStarBattleCellsHint(puzzle: StarBattlePuzzleEntry, cells: List<List<StarBattleCellState>>): StarBattleHint? {
    val placed = mutableSetOf<Pair<Int, Int>>()
    val excluded = mutableSetOf<Pair<Int, Int>>()
    cells.forEachIndexed { row, line ->
        line.forEachIndexed { col, cell ->
            when (cell) {
                StarBattleCellState.LOCKED_CORRECT -> placed.add(row to col)
                StarBattleCellState.MARKED, StarBattleCellState.LOCKED_WRONG -> excluded.add(row to col)
                StarBattleCellState.EMPTY -> Unit
            }
        }
    }
    return findStarBattleHint(puzzle, placed, excluded)
}

private val StarBattleHint.step: StarBattleStep?
    get() = (this as? StarBattleHint.Deduction)?.step

private val StarBattleHint.chain: StarBattleStep.Elimination?
    get() = (step as? StarBattleStep.Elimination)?.takeIf { it.technique == StarBattleTechnique.CHAIN }

fun starBattleHintHighlight(hint: StarBattleHint, regions: List<List<Int>>): StarBattleHintHighlight = when (hint) {
    is StarBattleHint.WrongMark -> StarBattleHintHighlight(focusCells = setOf(hint.row to hint.col))
    is StarBattleHint.Reveal -> StarBattleHintHighlight(focusCells = setOf(hint.row to hint.col), starCells = listOf(hint.row to hint.col))
    is StarBattleHint.Deduction -> when (val step = hint.step) {
        is StarBattleStep.Placement -> StarBattleHintHighlight(
            focusCells = hint.openCells + step.cells,
            unitCells = step.units.cellsIn(regions),
            starCells = step.cells,
        )
        is StarBattleStep.Elimination -> eliminationHighlight(hint, step, regions)
    }
}

private fun eliminationHighlight(hint: StarBattleHint.Deduction, step: StarBattleStep.Elimination, regions: List<List<Int>>): StarBattleHintHighlight {
    val contradiction = step.contradiction
    val blocks = step.blocks
    return when {
        contradiction != null -> {
            val tried = step.cells.single()
            val crosses = if (step.technique == StarBattleTechnique.CHAIN) emptySet() else hint.openCells - contradiction.openCells.toSet() - tried
            StarBattleHintHighlight(
                focusCells = hint.openCells + tried,
                unitCells = contradiction.units.cellsIn(regions),
                crossCells = crosses,
                starCells = listOf(tried),
            )
        }
        blocks != null -> StarBattleHintHighlight(
            focusCells = hint.openCells + step.cells,
            unitCells = blocks.units.cellsIn(regions),
            crossCells = step.cells.toSet(),
        )
        else -> StarBattleHintHighlight(
            focusCells = hint.openCells + step.cells,
            unitCells = (step.sources + step.targets).cellsIn(regions),
            crossCells = step.cells.toSet(),
        )
    }
}

private fun techniqueTitleRes(technique: StarBattleTechnique): StringResource = when (technique) {
    StarBattleTechnique.FORCED_PLACEMENT -> Res.string.starbattle_technique_forced
    StarBattleTechnique.STRUCTURAL_CONFINEMENT, StarBattleTechnique.CONFINEMENT -> Res.string.starbattle_technique_confinement
    StarBattleTechnique.COVER -> Res.string.starbattle_technique_cover
    StarBattleTechnique.TOUCH -> Res.string.starbattle_technique_room
    StarBattleTechnique.PAIRING -> Res.string.starbattle_technique_pairing
    StarBattleTechnique.TRIPLE_PAIRING -> Res.string.starbattle_technique_triple
    StarBattleTechnique.LARGE_PAIRING -> Res.string.starbattle_technique_group
    StarBattleTechnique.BLOCKS -> Res.string.starbattle_technique_blocks
    StarBattleTechnique.MIXED_COUNTING -> Res.string.starbattle_technique_band
    StarBattleTechnique.CHAIN -> Res.string.starbattle_technique_chain
}

fun starBattleHintCopy(hint: StarBattleHint): StarBattleHintCopy = when (hint) {
    is StarBattleHint.WrongMark -> StarBattleHintCopy(Res.string.starbattle_hint_wrong_mark_title, Res.string.starbattle_hint_wrong_mark_body)
    is StarBattleHint.Reveal -> StarBattleHintCopy(Res.string.starbattle_hint_reveal_title, Res.string.starbattle_hint_reveal_body)
    is StarBattleHint.Deduction -> {
        val titleRes = techniqueTitleRes(hint.step.technique)
        when (val step = hint.step) {
            is StarBattleStep.Placement -> {
                val bodyRes = if (step.technique == StarBattleTechnique.BLOCKS) Res.string.starbattle_hint_blocks_place_body else Res.string.starbattle_hint_forced_body
                StarBattleHintCopy(titleRes, bodyRes, listOf(step.units))
            }
            is StarBattleStep.Elimination -> eliminationCopy(titleRes, step)
        }
    }
}

private fun eliminationCopy(titleRes: StringResource, step: StarBattleStep.Elimination): StarBattleHintCopy {
    val contradiction = step.contradiction
    val blocks = step.blocks
    val band = step.band
    return when {
        contradiction != null -> {
            val bodyRes = when (step.technique) {
                StarBattleTechnique.COVER -> Res.string.starbattle_hint_cover_body
                StarBattleTechnique.TOUCH -> Res.string.starbattle_hint_room_body
                else -> if (step.chainDepth > 1) Res.string.starbattle_hint_chain_long_body else Res.string.starbattle_hint_chain_body
            }
            StarBattleHintCopy(titleRes, bodyRes, listOf(contradiction.units))
        }
        blocks != null -> StarBattleHintCopy(titleRes, Res.string.starbattle_hint_blocks_out_body, listOf(blocks.units))
        band != null -> {
            val bodyRes = if (band.crossingFull) Res.string.starbattle_hint_band_full_body else Res.string.starbattle_hint_band_empty_body
            StarBattleHintCopy(titleRes, bodyRes, listOf(band.lines, step.targets))
        }
        else -> {
            val fromRegions = step.sources.first().kind == StarBattleUnitKind.REGION
            val single = step.sources.size == 1
            val bodyRes = when {
                fromRegions && single -> Res.string.starbattle_hint_confined_to_line_body
                fromRegions -> Res.string.starbattle_hint_regions_fill_lines_body
                single -> Res.string.starbattle_hint_line_confined_to_region_body
                else -> Res.string.starbattle_hint_lines_fill_regions_body
            }
            StarBattleHintCopy(titleRes, bodyRes, listOf(step.sources, step.targets))
        }
    }
}

private val StarBattleStep.blocksInfo
    get() = when (this) {
        is StarBattleStep.Placement -> blocks
        is StarBattleStep.Elimination -> blocks
    }

fun starBattleDetailFrameCount(hint: StarBattleHint): Int {
    hint.chain?.let { return it.forced.size + 3 }
    val blocks = hint.step?.blocksInfo ?: return 0
    return 1 + blocks.squares.size + if (blocks.shared.isEmpty()) 0 else 1
}

fun starBattleDetailFrameCopy(hint: StarBattleHint, frame: Int): StarBattleHintCopy {
    hint.chain?.let { return chainFrameCopy(it, frame) }
    val blocks = hint.step?.blocksInfo ?: return starBattleHintCopy(hint)
    val units = listOf(blocks.units)
    if (frame == 0) return StarBattleHintCopy(Res.string.starbattle_blocks_intro_title, Res.string.starbattle_blocks_intro_body, units)
    val square = blocks.squares.getOrNull(frame - 1)
        ?: return StarBattleHintCopy(Res.string.starbattle_blocks_shared_title, Res.string.starbattle_blocks_shared_body, units)
    val bodyRes = when {
        square.star != null -> Res.string.starbattle_blocks_square_star_body
        square.ruledOut.isNotEmpty() -> Res.string.starbattle_blocks_square_out_body
        else -> Res.string.starbattle_blocks_square_body
    }
    return StarBattleHintCopy(Res.string.starbattle_blocks_square_title, bodyRes, units)
}

private fun chainFrameCopy(chain: StarBattleStep.Elimination, frame: Int): StarBattleHintCopy {
    val forced = chain.forced
    val contradiction = checkNotNull(chain.contradiction)
    return when {
        frame == 0 -> StarBattleHintCopy(Res.string.starbattle_chain_suppose_title, Res.string.starbattle_chain_suppose_body)
        frame <= forced.size -> StarBattleHintCopy(
            if (frame == 1) Res.string.starbattle_chain_forced_title else Res.string.starbattle_chain_forced_again_title,
            Res.string.starbattle_chain_forced_body,
            listOf(listOf(forced[frame - 1].unit)),
        )
        frame == forced.size + 1 -> StarBattleHintCopy(
            Res.string.starbattle_chain_stuck_title,
            if (contradiction.kind == StarBattleContradictionKind.TOO_FEW_CELLS) Res.string.starbattle_chain_stuck_few_body else Res.string.starbattle_chain_stuck_room_body,
            listOf(contradiction.units),
        )
        else -> StarBattleHintCopy(Res.string.starbattle_chain_conclusion_title, Res.string.starbattle_chain_conclusion_body)
    }
}

fun starBattleDetailFrameHighlight(hint: StarBattleHint, regions: List<List<Int>>, frame: Int): StarBattleHintHighlight {
    hint.chain?.let { return chainFrameHighlight(hint as StarBattleHint.Deduction, it, regions, frame) }
    val blocks = hint.step?.blocksInfo ?: return starBattleHintHighlight(hint, regions)
    val openCells = (hint as StarBattleHint.Deduction).openCells
    val unitCells = blocks.units.cellsIn(regions)
    if (frame == 0) return StarBattleHintHighlight(focusCells = openCells, unitCells = unitCells)
    val square = blocks.squares.getOrNull(frame - 1)
        ?: return StarBattleHintHighlight(focusCells = blocks.shared.toSet(), unitCells = unitCells, crossCells = blocks.shared.toSet())
    val star = listOfNotNull(square.star)
    return StarBattleHintHighlight(
        focusCells = (square.unitCells + square.ruledOut + star).toSet(),
        unitCells = unitCells + square.cells(regions.size),
        crossCells = square.ruledOut.toSet(),
        starCells = star,
    )
}

private fun chainFrameHighlight(
    hint: StarBattleHint.Deduction,
    chain: StarBattleStep.Elimination,
    regions: List<List<Int>>,
    frame: Int,
): StarBattleHintHighlight {
    val tried = chain.cells.single()
    val triedRegion = StarBattleUnit(StarBattleUnitKind.REGION, regions[tried.first][tried.second]).cells(regions).toSet()
    val forced = chain.forced
    val contradiction = checkNotNull(chain.contradiction)
    fun starsUpTo(count: Int) = listOf(tried) + forced.take(count).map { it.cell }
    fun openCellsIn(units: List<StarBattleUnit>) = units.cellsIn(regions).filter { it in hint.chainOpenCells }.toSet()

    return when {
        frame == 0 -> StarBattleHintHighlight(
            focusCells = setOf(tried),
            unitCells = triedRegion,
            starCells = listOf(tried),
            numberedStars = true,
        )
        frame <= forced.size -> {
            val link = forced[frame - 1]
            val open = openCellsIn(listOf(link.unit))
            val stars = starsUpTo(frame)
            StarBattleHintHighlight(
                focusCells = open + stars,
                unitCells = link.unit.cells(regions).toSet(),
                crossCells = open - link.unitOpenCells.toSet() - stars.toSet(),
                starCells = stars,
                numberedStars = true,
            )
        }
        frame == forced.size + 1 -> {
            val open = openCellsIn(contradiction.units)
            val stars = starsUpTo(forced.size)
            StarBattleHintHighlight(
                focusCells = open + stars,
                unitCells = contradiction.units.cellsIn(regions),
                crossCells = open - contradiction.openCells.toSet() - stars.toSet(),
                starCells = stars,
                numberedStars = true,
            )
        }
        else -> StarBattleHintHighlight(focusCells = setOf(tried), unitCells = triedRegion, crossCells = setOf(tried))
    }
}
