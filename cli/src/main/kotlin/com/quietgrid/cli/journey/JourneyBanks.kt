package com.quietgrid.cli.journey

import com.quietgrid.engine.animaldoku.AnimalDokuPuzzleEntry
import com.quietgrid.engine.animaldoku.animalDokuRawScore
import com.quietgrid.engine.animaldoku.animalDokuReplayCandidates
import com.quietgrid.engine.animaldoku.solveAnimalDoku
import com.quietgrid.engine.animaldoku.transformed
import com.quietgrid.engine.arrowescape.ArrowEscapePuzzleEntry
import com.quietgrid.engine.arrowescape.arrowEscapeRawScore
import com.quietgrid.engine.arrowescape.arrowEscapeReplayCandidates
import com.quietgrid.engine.arrowescape.solveArrowEscape
import com.quietgrid.engine.arrowescape.toPiece
import com.quietgrid.engine.arrowescape.transformed
import com.quietgrid.engine.blockescape.BlockEscapePuzzleEntry
import com.quietgrid.engine.blockescape.blockEscapeMinMoves
import com.quietgrid.engine.blockescape.blockEscapeRawScore
import com.quietgrid.engine.circuit.CircuitPuzzleEntry
import com.quietgrid.engine.circuit.circuitRawScore
import com.quietgrid.engine.circuit.circuitShapes
import com.quietgrid.engine.circuit.solveCircuit
import com.quietgrid.engine.circuit.toBoard
import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry
import com.quietgrid.engine.cryptarithm.cryptarithmRawScore
import com.quietgrid.engine.cryptarithm.cryptarithmReplayCandidates
import com.quietgrid.engine.cryptarithm.gradeCryptarithm
import com.quietgrid.engine.cryptarithm.transformed
import com.quietgrid.engine.hashi.HashiPuzzleEntry
import com.quietgrid.engine.hashi.hashiRawScore
import com.quietgrid.engine.hashi.solveHashi
import com.quietgrid.engine.hashi.toBoard
import com.quietgrid.engine.links.LinksPuzzleEntry
import com.quietgrid.engine.links.linksRawScore
import com.quietgrid.engine.links.solveLinks
import com.quietgrid.engine.matchingpairs.MatchingPairsPuzzleEntry
import com.quietgrid.engine.matchingpairs.matchingPairsProblems
import com.quietgrid.engine.matchingpairs.matchingPairsRawScore
import com.quietgrid.engine.matchingpairs.matchingPairsReplayCandidates
import com.quietgrid.engine.matchingpairs.transformed
import com.quietgrid.cli.wordswap.WORDSWAP_LOCALES
import com.quietgrid.cli.wordswap.wordSwapBankFile
import com.quietgrid.engine.wordswap.WordSwapPuzzleEntry
import com.quietgrid.engine.wordswap.solveWordSwap
import com.quietgrid.engine.wordswap.wordSwapRawScore
import com.quietgrid.engine.killersudoku.KillerCageLayout
import com.quietgrid.engine.killersudoku.KillerSudokuPuzzleEntry
import com.quietgrid.engine.killersudoku.killerSudokuRawScore
import com.quietgrid.engine.killersudoku.killerSudokuReplayCandidates
import com.quietgrid.engine.killersudoku.traceKillerSolve
import com.quietgrid.engine.killersudoku.transformed
import com.quietgrid.engine.journey.GridTransform
import com.quietgrid.engine.journey.JourneyRatingScale
import com.quietgrid.engine.nonogram.NonogramPuzzleEntry
import com.quietgrid.engine.nonogram.analyzeNonogramEntry
import com.quietgrid.engine.nonogram.nonogramRawScore
import com.quietgrid.engine.nonogram.nonogramReplayCandidates
import com.quietgrid.engine.nonogram.transformed
import com.quietgrid.engine.starbattle.StarBattlePuzzleEntry
import com.quietgrid.engine.starbattle.countStarBattleSolutions
import com.quietgrid.engine.starbattle.starBattleRawScore
import com.quietgrid.engine.starbattle.starBattleReplayCandidates
import com.quietgrid.engine.starbattle.transformed
import com.quietgrid.engine.sudoku.SudokuPuzzleEntry
import com.quietgrid.engine.sudoku.gradeSudoku
import com.quietgrid.engine.sudoku.sudokuRawScore
import com.quietgrid.engine.sudoku.sudokuReplayCandidates
import com.quietgrid.engine.sudoku.transformed
import com.quietgrid.engine.takuzu.TakuzuPuzzleEntry
import com.quietgrid.engine.takuzu.takuzuHasOneSolution
import com.quietgrid.engine.takuzu.takuzuRawScore
import com.quietgrid.engine.takuzu.takuzuReplayCandidates
import com.quietgrid.engine.takuzu.transformed
import kotlinx.serialization.KSerializer

val JOURNEY_GAMES = listOf(
    "animaldoku", "arrowescape", "starbattle", "sudoku", "minisudoku", "killersudoku", "takuzu", "nonogram",
    "blockescape", "circuit", "links", "wordswap", "matchingpairs", "hashi", "cryptarithm",
)

val JOURNEY_TRACKS: List<String> = JOURNEY_GAMES + WORDSWAP_LOCALES.filter { it != "en" }.map { "wordswap_$it" }

class JourneyBank<T>(
    val game: String,
    val files: List<String>,
    val serializer: KSerializer<T>,
    val id: (T) -> String,
    val difficulty: (T) -> String,
    val rating: (T) -> Int?,
    val withRating: (T, Int?) -> T,
    val rawScore: (T) -> Long,
    val replayCandidates: (T) -> List<GridTransform>,
    val transformed: (T, GridTransform) -> T,
    val solves: (T) -> Boolean,
    val keepSiblings: Boolean,
    val scale: String = game,
    val stopCapByTier: Map<String, Int> = emptyMap(),
)

fun <T> JourneyBank<T>.replayRating(entry: T, transform: GridTransform, scale: JourneyRatingScale): Int? {
    val moved = transformed(entry, transform)
    return if (solves(moved)) scale.rate(rawScore(moved)) else null
}

fun journeyBank(game: String): JourneyBank<*> = when {
    game.startsWith("wordswap_") -> wordSwapJourneyBank(game, game.removePrefix("wordswap_"))
    else -> journeyGameBank(game)
}

private fun wordSwapJourneyBank(game: String, locale: String): JourneyBank<WordSwapPuzzleEntry> = JourneyBank(
    game = game,
    files = listOf(wordSwapBankFile(locale)),
    serializer = WordSwapPuzzleEntry.serializer(),
    id = { it.id },
    difficulty = { it.difficulty },
    rating = { it.rating },
    withRating = { entry, rating -> entry.copy(rating = rating) },
    rawScore = ::wordSwapRawScore,
    replayCandidates = { emptyList() },
    transformed = { entry, _ -> entry },
    solves = { solveWordSwap(it).solved },
    keepSiblings = false,
    scale = "wordswap",
)

private fun journeyGameBank(game: String): JourneyBank<*> = when (game) {
    "animaldoku" -> JourneyBank(
        game = game,
        files = listOf("animaldoku_puzzles.json"),
        serializer = AnimalDokuPuzzleEntry.serializer(),
        id = { it.id },
        difficulty = { it.difficulty },
        rating = { it.rating },
        withRating = { entry, rating -> entry.copy(rating = rating) },
        rawScore = ::animalDokuRawScore,
        replayCandidates = ::animalDokuReplayCandidates,
        transformed = { entry, t -> entry.transformed(t) },
        solves = { solveAnimalDoku(it.size, it.regions).solved },
        keepSiblings = true,
    )
    "arrowescape" -> JourneyBank(
        game = game,
        files = Difficulty.entries.map { "arrowescape_puzzles_${it.key}.json" },
        serializer = ArrowEscapePuzzleEntry.serializer(),
        id = { it.id },
        difficulty = { it.difficulty },
        rating = { it.rating },
        withRating = { entry, rating -> entry.copy(rating = rating) },
        rawScore = ::arrowEscapeRawScore,
        replayCandidates = ::arrowEscapeReplayCandidates,
        transformed = { entry, t -> entry.transformed(t) },
        solves = { solveArrowEscape(it.pieces.map { piece -> piece.toPiece() }, it.rows, it.cols).solvable },
        keepSiblings = true,
    )
    "starbattle" -> JourneyBank(
        game = game,
        files = listOf("starbattle_puzzles.json"),
        serializer = StarBattlePuzzleEntry.serializer(),
        id = { it.id },
        difficulty = { it.difficulty },
        rating = { it.rating },
        withRating = { entry, rating -> entry.copy(rating = rating) },
        rawScore = ::starBattleRawScore,
        replayCandidates = ::starBattleReplayCandidates,
        transformed = { entry, t -> entry.transformed(t) },
        solves = { countStarBattleSolutions(it.size, it.k, it.regions) == 1 },
        keepSiblings = true,
    )
    "sudoku", "minisudoku" -> JourneyBank(
        game = game,
        files = listOf("${game}_puzzles.json"),
        serializer = SudokuPuzzleEntry.serializer(),
        id = { it.id },
        difficulty = { it.difficulty },
        rating = { it.rating },
        withRating = { entry, rating -> entry.copy(rating = rating) },
        rawScore = ::sudokuRawScore,
        replayCandidates = ::sudokuReplayCandidates,
        transformed = { entry, t -> entry.transformed(t) },
        solves = { gradeSudoku(it.givens) != null },
        keepSiblings = false,
    )
    "killersudoku" -> JourneyBank(
        game = game,
        files = listOf("killersudoku_puzzles.json"),
        serializer = KillerSudokuPuzzleEntry.serializer(),
        id = { it.id },
        difficulty = { it.difficulty },
        rating = { it.rating },
        withRating = { entry, rating -> entry.copy(rating = rating) },
        rawScore = ::killerSudokuRawScore,
        replayCandidates = ::killerSudokuReplayCandidates,
        transformed = { entry, t -> entry.transformed(t) },
        solves = { traceKillerSolve(KillerCageLayout(it.cages)).solved },
        keepSiblings = false,
    )
    "takuzu" -> JourneyBank(
        game = game,
        files = listOf("takuzu_puzzles.json"),
        serializer = TakuzuPuzzleEntry.serializer(),
        id = { it.id },
        difficulty = { it.difficulty },
        rating = { it.rating },
        withRating = { entry, rating -> entry.copy(rating = rating) },
        rawScore = ::takuzuRawScore,
        replayCandidates = ::takuzuReplayCandidates,
        transformed = { entry, t -> entry.transformed(t) },
        solves = ::takuzuHasOneSolution,
        keepSiblings = false,
    )
    "nonogram" -> JourneyBank(
        game = game,
        files = listOf("nonogram_puzzles.json"),
        serializer = NonogramPuzzleEntry.serializer(),
        id = { it.id },
        difficulty = { it.difficulty },
        rating = { it.rating },
        withRating = { entry, rating -> entry.copy(rating = rating) },
        rawScore = ::nonogramRawScore,
        replayCandidates = ::nonogramReplayCandidates,
        transformed = { entry, t -> entry.transformed(t) },
        solves = { analyzeNonogramEntry(it) != null },
        keepSiblings = false,
    )
    "blockescape" -> JourneyBank(
        game = game,
        files = listOf("blockescape_puzzles.json"),
        serializer = BlockEscapePuzzleEntry.serializer(),
        id = { it.id },
        difficulty = { it.difficulty },
        rating = { it.rating },
        withRating = { entry, rating -> entry.copy(rating = rating) },
        rawScore = ::blockEscapeRawScore,
        replayCandidates = { emptyList() },
        transformed = { entry, _ -> entry },
        solves = { blockEscapeMinMoves(it.blocks) != null },
        keepSiblings = false,
    )
    "circuit" -> JourneyBank(
        game = game,
        files = listOf("circuit_puzzles.json"),
        serializer = CircuitPuzzleEntry.serializer(),
        id = { it.id },
        difficulty = { it.difficulty },
        rating = { it.rating },
        withRating = { entry, rating -> entry.copy(rating = rating) },
        rawScore = ::circuitRawScore,
        replayCandidates = { emptyList() },
        transformed = { entry, _ -> entry },
        solves = { solveCircuit(it.toBoard(), circuitShapes(it)).solved },
        keepSiblings = false,
    )
    "links" -> JourneyBank(
        game = game,
        files = listOf("links_puzzles.json"),
        serializer = LinksPuzzleEntry.serializer(),
        id = { it.id },
        difficulty = { it.difficulty },
        rating = { it.rating },
        withRating = { entry, rating -> entry.copy(rating = rating) },
        rawScore = ::linksRawScore,
        replayCandidates = { emptyList() },
        transformed = { entry, _ -> entry },
        solves = { solveLinks(it.size, it.endpoints).solved },
        keepSiblings = false,
    )
    "wordswap" -> wordSwapJourneyBank(game, "en")
    "matchingpairs" -> JourneyBank(
        game = game,
        files = listOf("matchingpairs_puzzles.json"),
        serializer = MatchingPairsPuzzleEntry.serializer(),
        id = { it.id },
        difficulty = { it.difficulty },
        rating = { it.rating },
        withRating = { entry, rating -> entry.copy(rating = rating) },
        rawScore = ::matchingPairsRawScore,
        replayCandidates = ::matchingPairsReplayCandidates,
        transformed = { entry, t -> entry.transformed(t) },
        solves = { matchingPairsProblems(it).isEmpty() },
        keepSiblings = false,
    )
    "hashi" -> JourneyBank(
        game = game,
        files = listOf("hashi_puzzles.json"),
        serializer = HashiPuzzleEntry.serializer(),
        id = { it.id },
        difficulty = { it.difficulty },
        rating = { it.rating },
        withRating = { entry, rating -> entry.copy(rating = rating) },
        rawScore = ::hashiRawScore,
        replayCandidates = { emptyList() },
        transformed = { entry, _ -> entry },
        solves = { solveHashi(it.toBoard()).solved },
        keepSiblings = false,
    )
    "cryptarithm" -> JourneyBank(
        game = game,
        files = listOf("cryptarithm_puzzles.json"),
        serializer = CryptarithmPuzzleEntry.serializer(),
        id = { it.id },
        difficulty = { it.difficulty },
        rating = { it.rating },
        withRating = { entry, rating -> entry.copy(rating = rating) },
        rawScore = ::cryptarithmRawScore,
        replayCandidates = ::cryptarithmReplayCandidates,
        transformed = { entry, t -> entry.transformed(t) },
        solves = { gradeCryptarithm(it).grade == it.difficulty },
        keepSiblings = false,
        stopCapByTier = mapOf("easy" to 20),
    )
    else -> error("No journey for game '$game'. Expected one of: ${JOURNEY_GAMES.joinToString()}")
}
