package com.quietgrid.cli

import com.quietgrid.cli.animaldoku.generateAnimalDokuPuzzleForSolution
import com.quietgrid.cli.animaldoku.generateSolutionPermutation
import com.quietgrid.cli.arrowescape.generateArrowEscapePuzzle
import com.quietgrid.cli.arrowescape.generateArrowEscapeSilhouettePuzzle
import com.quietgrid.cli.arrowescape.loadArrowEscapeSilhouettes
import com.quietgrid.cli.arrowescape.toEntry
import com.quietgrid.cli.killersudoku.generateKillerSudokuBatch
import com.quietgrid.cli.minisudoku.generateMiniSudokuPuzzle
import com.quietgrid.cli.sudoku.generateSudokuPuzzle
import com.quietgrid.cli.takuzu.generateTakuzuPuzzle
import com.quietgrid.cli.whodidit.generateWhoDidItPuzzle
import com.quietgrid.cli.arrowescape.arrowEscapeSizesForDifficulty
import com.quietgrid.cli.circuit.generateCircuitPuzzle
import com.quietgrid.cli.hashi.generateHashiPuzzle
import com.quietgrid.cli.links.generateLinksPuzzle
import com.quietgrid.cli.matchingpairs.generateMatchingPairsBatch
import com.quietgrid.cli.blockescape.generateBlockEscapeEntry
import com.quietgrid.cli.starbattle.generateStarBattleSolution
import com.quietgrid.cli.starbattle.growStarBattleRegions
import com.quietgrid.cli.starbattle.repairStarBattleRegionsTowardUniqueSolution
import com.quietgrid.cli.starbattle.softenStarBattleTowardGrade
import com.quietgrid.engine.animaldoku.ANIMALDOKU_SIZES_BY_DIFFICULTY
import com.quietgrid.engine.animaldoku.AnimalDokuPuzzleEntry
import com.quietgrid.engine.arrowescape.ArrowEscapePuzzleEntry
import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.circuit.CircuitPuzzleEntry
import com.quietgrid.engine.hashi.HashiPuzzleEntry
import com.quietgrid.engine.links.LinksPuzzleEntry
import com.quietgrid.engine.matchingpairs.MatchingPairsPuzzleEntry
import com.quietgrid.engine.blockescape.BlockEscapePuzzleEntry
import com.quietgrid.engine.killersudoku.KillerSudokuPuzzleEntry
import com.quietgrid.engine.starbattle.StarBattlePuzzleEntry
import com.quietgrid.engine.starbattle.starBattleSizesFor
import com.quietgrid.engine.starbattle.STARBATTLE_STARS
import com.quietgrid.engine.starbattle.classifyStarBattleGrade
import com.quietgrid.engine.starbattle.classifyStarBattlePuzzle
import com.quietgrid.engine.starbattle.solveStarBattle
import com.quietgrid.engine.starbattle.starBattleRegionsInOneLine
import com.quietgrid.engine.starbattle.STARBATTLE_MAX_REGIONS_IN_ONE_LINE
import com.quietgrid.engine.starbattle.starBattleGradeRank
import com.quietgrid.cli.starbattle.hardenStarBattleTowardGrade
import com.quietgrid.engine.sudoku.SudokuPuzzleEntry
import com.quietgrid.engine.takuzu.TakuzuPuzzleEntry
import com.quietgrid.engine.themeclear.toBankEntry
import com.quietgrid.engine.whodidit.WhoDidItPuzzleEntry
import com.quietgrid.engine.wordsearch.toBankEntry
import com.quietgrid.engine.wordsearch.toPuzzleEntry
import kotlinx.serialization.KSerializer
import kotlin.random.Random

data class GenerateCommand(
    val game: String,
    val difficulty: String,
    val count: Int,
    val outDir: String,
    val locale: String,
    val fillTo: Int? = null,
    val threads: Int = Runtime.getRuntime().availableProcessors(),
    val theme: String? = null,
    val shape: String? = null,
    val season: String? = null,
    val size: Int? = null,
    val stars: Int? = null,
    val saveIntervalSeconds: Long = DEFAULT_SAVE_INTERVAL_SECONDS,
    val layout: String? = null,
    val stallMinutes: Long? = null,
)

private fun <T> GenerateCommand.generationRun(
    difficulty: Difficulty,
    bankPath: String,
    serializer: KSerializer<T>,
    target: Int = count,
    maxAttempts: Int? = null,
    state: GenerationState? = null,
    variant: String? = null,
    dedupeKey: (T) -> String,
) = GenerationRun(
    label = listOfNotNull(game, difficulty.key, variant).joinToString(" "),
    target = target,
    bankPath = bankPath,
    serializer = serializer,
    maxAttempts = maxAttempts,
    state = state,
    saveIntervalSeconds = saveIntervalSeconds,
    stallMillis = stallMinutes?.takeIf { it > 0 }?.let { it * 60_000 },
    dedupeKey = dedupeKey,
)

private fun requireFlag(args: Array<String>, flag: String): String {
    val index = args.indexOf(flag)
    require(index != -1 && index + 1 < args.size) { "Missing required flag $flag" }
    return args[index + 1]
}

private fun optionalFlag(args: Array<String>, flag: String, default: String): String {
    val index = args.indexOf(flag)
    return if (index != -1 && index + 1 < args.size) args[index + 1] else default
}

fun parseArgs(args: Array<String>): GenerateCommand {
    require(args.isNotEmpty() && args[0] == "generate") {
        "Usage: generate --game <id> --difficulty <d> [--count <n>] [--out <dir>] [--locale <l>] [--fill-to <n>] [--threads <n>] [--theme <id>] [--shape <id|all>] [--season <id>] [--size <n>] [--stars <n>] [--layout <lines|grid>] [--save-interval <seconds>] [--stall-minutes <n>]"
    }
    return GenerateCommand(
        game = requireFlag(args, "--game"),
        difficulty = requireFlag(args, "--difficulty"),
        count = optionalFlag(args, "--count", "1").toInt(),
        outDir = optionalFlag(args, "--out", ASSETS_DIR),
        locale = optionalFlag(args, "--locale", "en"),
        fillTo = optionalFlag(args, "--fill-to", "").toIntOrNull(),
        threads = optionalFlag(args, "--threads", "${Runtime.getRuntime().availableProcessors()}").toInt(),
        theme = optionalFlag(args, "--theme", "").ifEmpty { null },
        shape = optionalFlag(args, "--shape", "").ifEmpty { null },
        season = optionalFlag(args, "--season", "").ifEmpty { null },
        size = optionalFlag(args, "--size", "").toIntOrNull(),
        stars = optionalFlag(args, "--stars", "").toIntOrNull(),
        saveIntervalSeconds = optionalFlag(args, "--save-interval", "$DEFAULT_SAVE_INTERVAL_SECONDS").toLong(),
        layout = optionalFlag(args, "--layout", "").ifEmpty { null },
        stallMinutes = optionalFlag(args, "--stall-minutes", "").toLongOrNull(),
    )
}

private fun parseDifficulty(value: String): Difficulty =
    Difficulty.entries.find { it.key == value } ?: error("Unknown difficulty '$value'. Expected one of: ${Difficulty.entries.joinToString { it.key }}")

fun main(args: Array<String>) {
    if (args.getOrNull(0) == "validate") {
        val game = requireFlag(args, "--game")
        val path = optionalFlag(args, "--path", "$ASSETS_DIR/${game}_puzzles.json")
        when (game) {
            "nonogram" -> com.quietgrid.cli.nonogram.validateNonogramBank(path)
            else -> error("Validation not implemented for game '$game'")
        }
        return
    }

    if (args.getOrNull(0) == "inspect") {
        val game = requireFlag(args, "--game")
        val path = optionalFlag(args, "--path", "$ASSETS_DIR/${game}_puzzles.json")
        when (game) {
            "nonogram" -> com.quietgrid.cli.nonogram.inspectNonogramBank(path)
            else -> error("Inspect not implemented for game '$game'")
        }
        return
    }

    if (args.getOrNull(0) == "purge") {
        val game = requireFlag(args, "--game")
        val path = optionalFlag(args, "--path", "$ASSETS_DIR/${game}_puzzles.json")
        when (game) {
            "nonogram" -> {
                val removed = com.quietgrid.cli.nonogram.purgeDegenerateNonogramEntries(path)
                println("Purged degenerate nonogram entries from $path: $removed")
            }
            else -> error("Purge not implemented for game '$game'")
        }
        return
    }

    if (args.getOrNull(0) == "prune") {
        require(requireFlag(args, "--game") == "wordswap") { "prune only supports --game wordswap" }
        val locale = requireFlag(args, "--locale")
        require(locale in com.quietgrid.cli.wordswap.WORDSWAP_LOCALES) { "Unknown locale '$locale'" }
        com.quietgrid.cli.wordswap.runWordSwapPrune(locale, optionalFlag(args, "--out", ASSETS_DIR))
        return
    }

    if (args.getOrNull(0) == "regrade") {
        val game = requireFlag(args, "--game")
        val path = optionalFlag(args, "--path", "$ASSETS_DIR/${game}_puzzles.json")
        when (game) {
            "sudoku" -> com.quietgrid.cli.sudoku.runSudokuRegrade(path, write = "--write" in args)
            "minisudoku" -> com.quietgrid.cli.sudoku.runSudokuRegrade(path, write = "--write" in args) {
                com.quietgrid.engine.sudoku.gradeMiniSudoku(it)
            }
            "links" -> com.quietgrid.cli.links.runLinksRegrade(path, write = "--write" in args)
            "wordswap" -> com.quietgrid.cli.wordswap.runWordSwapRegrade(path, write = "--write" in args)
            "circuit" -> com.quietgrid.cli.circuit.runCircuitRegrade(path, write = "--write" in args)
            "starbattle" -> com.quietgrid.cli.starbattle.runStarBattleRegrade(path, write = "--write" in args)
            "animaldoku" -> com.quietgrid.cli.animaldoku.runAnimalDokuRegrade(path, write = "--write" in args)
            "cryptarithm" -> com.quietgrid.cli.cryptarithm.runCryptarithmRegrade(path, write = "--write" in args)
            else -> error("Regrade not implemented for game '$game'")
        }
        return
    }

    if (args.getOrNull(0) == "report") {
        val game = requireFlag(args, "--game")
        val path = optionalFlag(args, "--path", "$ASSETS_DIR/${game}_puzzles.json")
        when (game) {
            "cryptarithm" -> com.quietgrid.cli.cryptarithm.runCryptarithmReport(path)
            else -> error("Report not implemented for game '$game'")
        }
        return
    }

    if (args.getOrNull(0) == "journey") {
        val journey = com.quietgrid.cli.journey.parseJourneyArgs(args)
        com.quietgrid.cli.journey.runJourney(journey.game, journey.outDir, journey.scalesPath, journey.keepPlacesFrom)
        return
    }

    if (args.getOrNull(0) == "minesweeper-endless-bench") {
        val report = com.quietgrid.cli.minesweeper.runMinesweeperEndlessBench(
            sections = optionalFlag(args, "--sections", "100000").toInt(),
            runLength = optionalFlag(args, "--run-length", "80").toInt(),
            threads = optionalFlag(args, "--threads", "${Runtime.getRuntime().availableProcessors()}").toInt(),
            seed = optionalFlag(args, "--seed", "1").toLong(),
        )
        print(com.quietgrid.cli.minesweeper.formatEndlessBenchReport(report))
        return
    }

    val command = parseArgs(args)
    val difficulty = parseDifficulty(command.difficulty)

    when (command.game) {
        "takuzu" -> {
            val state = GenerationState("${command.outDir}/.generation-state/takuzu.json")
            command.generationRun(difficulty, "${command.outDir}/takuzu_puzzles.json", TakuzuPuzzleEntry.serializer(), maxAttempts = command.count, state = state) { it.solution }.execute {
                while (nextAttempt()) {
                    val candidate = generateTakuzuPuzzle(size = 6, targetDifficulty = difficulty, idPrefix = "t6") ?: run { reject("generator gave up"); continue }
                    if (claim(candidate.solution)) accept(candidate)
                }
            }
        }
        "nonogram" -> {
            val state = GenerationState("${command.outDir}/.generation-state/nonogram.json")
            command.generationRun(difficulty, "${command.outDir}/nonogram_puzzles.json", com.quietgrid.engine.nonogram.NonogramPuzzleEntry.serializer(), state = state) { it.solution.toString() }.execute {
                com.quietgrid.cli.nonogram.generateNonogramBatch(difficulty, command.count, command.threads, state, onAttempt = { countAttempt() }) {
                    accept(it, "${it.rows}x${it.cols}")
                }
            }
        }
        "sudoku" -> {
            val state = GenerationState("${command.outDir}/.generation-state/sudoku.json")
            command.generationRun(difficulty, "${command.outDir}/sudoku_puzzles.json", SudokuPuzzleEntry.serializer(), maxAttempts = command.count, state = state) { it.givens.toString() }.execute {
                while (nextAttempt()) {
                    val candidate = generateSudokuPuzzle(difficulty, idPrefix = "s9") ?: run { reject("generator gave up"); continue }
                    if (claim(candidate.givens.toString())) accept(candidate)
                }
            }
        }
        "killersudoku" -> {
            val state = GenerationState("${command.outDir}/.generation-state/killersudoku.json")
            val outFile = "${command.outDir}/killersudoku_puzzles.json"
            val existingIds = readPuzzleEntries(outFile, KillerSudokuPuzzleEntry.serializer()).map { it.id }.toSet()
            val maxAttempts = command.count * 60
            command.generationRun(difficulty, outFile, KillerSudokuPuzzleEntry.serializer(), maxAttempts = maxAttempts, state = state) { it.id }.execute {
                generateKillerSudokuBatch(
                    difficulty,
                    command.count,
                    command.threads,
                    maxAttempts = maxAttempts,
                    onAttempt = { countAttempt() },
                    onAccepted = { result ->
                        state.recordTried(result.entry.id, "valid")
                        state.recordDifficultyAudit(
                            DifficultyAuditEntry(
                                dedupeKey = result.entry.id,
                                difficulty = difficulty.key,
                                hardestTechnique = result.metrics.hardestTechnique?.name,
                                stepCount = result.metrics.stepCount,
                                score = result.metrics.score,
                                generatedAt = java.time.Instant.now().toString(),
                            ),
                        )
                        accept(result.entry)
                    },
                ) { it.id !in existingIds && !state.hasTried(it.id) }
            }
        }
        "minisudoku" -> {
            val state = GenerationState("${command.outDir}/.generation-state/minisudoku.json")
            command.generationRun(difficulty, "${command.outDir}/minisudoku_puzzles.json", SudokuPuzzleEntry.serializer(), maxAttempts = command.count, state = state) { it.givens.toString() }.execute {
                while (nextAttempt()) {
                    val candidate = generateMiniSudokuPuzzle(difficulty) ?: run { reject("generator gave up"); continue }
                    if (claim(candidate.givens.toString())) accept(candidate)
                }
            }
        }
        "wordsearch" -> {
            val locale = command.locale
            val season = command.season
            val serializer = com.quietgrid.engine.wordsearch.WordSearchBankEntry.serializer()
            val bankName = if (season != null) "wordsearch_${season}_puzzles" else "wordsearch_puzzles"
            val outFile = "${command.outDir}/${bankName}_${difficulty.key}.json"
            val bank = readPuzzleEntries(outFile, serializer).map { it.toPuzzleEntry(difficulty.key) }
            val themes = season?.let { com.quietgrid.cli.themes.loadSeasonalThemes(it) } ?: com.quietgrid.cli.themes.loadSharedThemes()
            val themeIds = themes.getValue(locale).map { it.themeId }
            val quotas = command.fillTo?.let { com.quietgrid.cli.wordsearch.wordSearchThemeDeficits(bank, locale, themeIds, it) }
                ?: List(command.count) { themeIds.random() }.groupingBy { it }.eachCount()
            val requested = quotas.values.sum()
            val stateName = if (season != null) "wordsearch-$season-$locale" else "wordsearch-$locale"
            val state = GenerationState("${command.outDir}/.generation-state/$stateName.json")
            val existingIds = bank.map { it.id }.toSet()
            val maxAttempts = requested * 30
            val entries = mutableListOf<com.quietgrid.engine.wordsearch.WordSearchPuzzleEntry>()
            val variant = listOfNotNull(locale, season).joinToString(" ")
            command.generationRun(difficulty, outFile, serializer, target = requested, maxAttempts = maxAttempts, state = state, variant = variant) { it.id }.execute {
                entries += com.quietgrid.cli.wordsearch.generateWordSearchForQuotas(
                    difficulty,
                    locale,
                    quotas,
                    command.threads,
                    maxAttempts = maxAttempts,
                    themes = themes,
                    onAttempt = { countAttempt() },
                    onAccepted = { entry ->
                        state.recordTried(entry.id, "valid")
                        accept(entry.toBankEntry(), "${entry.themeId} ${entry.rows}x${entry.cols}")
                    },
                ) { !state.hasTried(it.id) && it.id !in existingIds }
            }
            val shortfall = quotas.mapValues { (themeId, quota) -> quota - entries.count { it.themeId == themeId } }.filterValues { it > 0 }
            if (shortfall.isNotEmpty()) println("Themes still short: $shortfall")
        }
        "wordguess" -> {
            val locale = command.locale
            val hunspellWords = com.quietgrid.cli.wordguess.loadWordGuessHunspellWords(locale)
            val ranked = if (locale in com.quietgrid.cli.wordguess.WORDGUESS_FREQUENCY_RANKED_LOCALES) {
                com.quietgrid.cli.wordguess.filterWordGuessByDictionary(
                    com.quietgrid.cli.wordguess.loadWordGuessFrequencyWords(locale),
                    hunspellWords,
                )
            } else {
                com.quietgrid.cli.wordguess.sortWordGuessByRarity(hunspellWords, locale)
            }
            val withoutLoanwords = if (locale == "en") {
                ranked
            } else {
                com.quietgrid.cli.wordguess.removeWordGuessEnglishLoanwords(
                    ranked,
                    com.quietgrid.cli.wordguess.loadWordGuessUninflectedWords(locale),
                    com.quietgrid.cli.wordguess.loadWordGuessFrequencyWords("en")
                        .take(com.quietgrid.cli.wordguess.WORDGUESS_ENGLISH_REFERENCE_SIZE)
                        .mapTo(HashSet()) { com.quietgrid.cli.wordguess.asciiFoldWord(it).lowercase() },
                )
            }
            val raw = com.quietgrid.cli.wordguess.removeWordGuessBlocklisted(
                withoutLoanwords,
                com.quietgrid.cli.wordguess.loadWordGuessBlocklist(locale) +
                    com.quietgrid.cli.wordguess.loadWordGuessAnswerBlocklist(locale),
            )
            val tiers5 = com.quietgrid.cli.wordguess.buildWordGuessTiers(raw, wordLength = 5)
            val tiers6 = com.quietgrid.cli.wordguess.buildWordGuessTiers(raw, wordLength = 6)
            val state = GenerationState("${command.outDir}/.generation-state/wordguess-$locale.json")

            command.generationRun(
                difficulty,
                "${command.outDir}/wordguess_puzzles.json",
                com.quietgrid.engine.wordguess.WordGuessPuzzleEntry.serializer(),
                state = state,
                variant = locale,
            ) { "${it.locale}:${it.difficulty}:${it.word}" }.execute {
                com.quietgrid.cli.wordguess.generateWordGuessAnswerEntries(locale, difficulty, tiers5, tiers6, command.count, state).forEach {
                    countAttempt()
                    accept(it, it.word)
                }
            }

            val dictionaryWords = com.quietgrid.cli.wordguess.buildWordGuessTiers(hunspellWords, wordLength = 5).dictionary +
                com.quietgrid.cli.wordguess.buildWordGuessTiers(hunspellWords, wordLength = 6).dictionary
            com.quietgrid.cli.wordguess.appendWordGuessDictionary("${command.outDir}/wordguess_dictionary.json", locale, dictionaryWords)
            println("Wrote ${dictionaryWords.size} wordguess dictionary words ($locale) into ${command.outDir}/wordguess_dictionary.json")
        }
        "animaldoku" -> {
            val sizes = ANIMALDOKU_SIZES_BY_DIFFICULTY.getValue(difficulty)
            val state = GenerationState("${command.outDir}/.generation-state/animaldoku.json")
            command.generationRun(difficulty, "${command.outDir}/animaldoku_puzzles.json", AnimalDokuPuzzleEntry.serializer(), maxAttempts = command.count * 30, state = state) { it.id }.execute {
                while (nextAttempt()) {
                    val size = sizes.random()
                    val solution = generateSolutionPermutation(size) ?: run { reject("no solution"); continue }
                    val solutionKey = "$size:$difficulty:${solution.joinToString(",")}"
                    if (state.hasTried(solutionKey)) {
                        reject("already tried")
                        continue
                    }
                    val candidate = generateAnimalDokuPuzzleForSolution(size, solution, difficulty, idPrefix = "ad$size")
                    state.recordTried(solutionKey, if (candidate != null) "valid" else "failed")
                    if (candidate != null) accept(candidate, "${size}x$size") else reject("missed the difficulty")
                }
            }
        }
        "arrowescape" -> {
            val sizes = arrowEscapeSizesForDifficulty(difficulty)
            val silhouettes = command.shape?.let { shape ->
                val all = loadArrowEscapeSilhouettes()
                if (shape == "all") all.filter { it.season == null } else all.filter { it.id == shape }.ifEmpty {
                    error("Unknown arrowescape shape '$shape'. Expected one of: all, ${all.joinToString { it.id }}")
                }
            }
            val season = silhouettes?.mapNotNull { it.season }?.distinct()?.singleOrNull()
            val bankFile = "${command.outDir}/${if (season != null) "arrowescape_${season}_puzzles" else "arrowescape_puzzles_${difficulty.key}"}.json"
            val state = GenerationState("${command.outDir}/.generation-state/arrowescape.json")
            command.generationRun(difficulty, bankFile, ArrowEscapePuzzleEntry.serializer(), maxAttempts = command.count * 30, state = state, variant = command.shape) { it.id }.execute {
                while (nextAttempt()) {
                    val silhouette = silhouettes?.random()
                    val generated = when (silhouette) {
                        null -> sizes.random().let { size -> generateArrowEscapePuzzle(size, size, difficulty) }
                        else -> generateArrowEscapeSilhouettePuzzle(silhouette, difficulty)
                    } ?: run { reject("generator gave up"); continue }
                    if (!claim(generated.dedupeKey)) continue
                    val profile = generated.profile
                    println("arrowescape audit: difficulty=$difficulty pieces=${profile.pieceCount} rounds=${profile.rounds} freeShare=${"%.2f".format(profile.freeShare)} trailShare=${"%.2f".format(profile.trailShare)} borderExitShare=${"%.2f".format(profile.borderExitShare)}")
                    val idPrefix = generated.shape?.let { "ae-$it-${generated.rows}x${generated.cols}" } ?: "ae${generated.rows}"
                    accept(toEntry("$idPrefix-$found-${System.nanoTime()}", generated), "${generated.rows}x${generated.cols}")
                }
            }
        }
        "starbattle" -> {
            val stars = command.stars ?: STARBATTLE_STARS
            command.generationRun(difficulty, "${command.outDir}/starbattle_puzzles.json", StarBattlePuzzleEntry.serializer(), maxAttempts = command.count * 30, variant = "$stars-star") { it.id }.execute {
                while (nextAttempt()) {
                    val size = command.size ?: starBattleSizesFor(stars, difficulty.key).random()
                    val solution = generateStarBattleSolution(size, stars) ?: run { reject("no star layout"); continue }
                    val initialRegions = growStarBattleRegions(size, solution) ?: run { reject("regions did not grow"); continue }
                    val repaired = repairStarBattleRegionsTowardUniqueSolution(size, stars, solution, initialRegions, maxRepairAttempts = 400)
                        ?: run { reject("no unique solution"); continue }
                    var puzzle = repaired
                    val rank = starBattleGradeRank(classifyStarBattleGrade(puzzle.solveResult))
                    if (rank > starBattleGradeRank(difficulty.key)) {
                        puzzle = softenStarBattleTowardGrade(size, stars, solution, puzzle.regions, puzzle.solveResult, difficulty.key)
                    } else if (rank < starBattleGradeRank(difficulty.key)) {
                        puzzle = hardenStarBattleTowardGrade(size, stars, solution, puzzle, difficulty.key)
                    }
                    val grade = classifyStarBattlePuzzle(size, stars, puzzle.regions, puzzle.solveResult)
                    if (grade != difficulty.key) {
                        reject("ended up ${grade ?: "ungraded"}")
                        continue
                    }
                    if (starBattleRegionsInOneLine(puzzle.regions, solution) > STARBATTLE_MAX_REGIONS_IN_ONE_LINE) {
                        reject("too many regions keep their stars in one line")
                        continue
                    }
                    val finalRegions = puzzle.regions
                    val entry = StarBattlePuzzleEntry(
                        id = "sbk$stars$size-${solution.joinToString("_") { it.joinToString(",") }}-${finalRegions.joinToString("") { row -> row.joinToString("") { it.toString(36) } }}",
                        size = size,
                        difficulty = difficulty.key,
                        k = stars,
                        regions = finalRegions,
                        solution = solution,
                    )
                    accept(entry, "${size}x$size")
                }
            }
        }
        "cryptarithm" -> com.quietgrid.cli.cryptarithm.runCryptarithmGeneration(command, difficulty)
        "hashi" -> {
            val state = GenerationState("${command.outDir}/.generation-state/hashi.json")
            command.generationRun(difficulty, "${command.outDir}/hashi_puzzles.json", HashiPuzzleEntry.serializer(), maxAttempts = command.count * 10, state = state) { it.id }.execute {
                while (nextAttempt()) {
                    val candidate = generateHashiPuzzle(difficulty) ?: run { reject("generator gave up"); continue }
                    if (claim(candidate.id)) accept(candidate)
                }
            }
        }
        "wordswap" -> {
            val outFile = "${command.outDir}/${com.quietgrid.cli.wordswap.wordSwapBankFile(command.locale)}"
            val existing = readPuzzleEntries(outFile, com.quietgrid.engine.wordswap.WordSwapPuzzleEntry.serializer())
            val seenSolutions = existing.mapTo(HashSet()) { it.solution }
            val requested = command.fillTo?.let { target -> maxOf(0, target - existing.count { it.difficulty == difficulty.key }) } ?: command.count
            command.generationRun(
                difficulty,
                outFile,
                com.quietgrid.engine.wordswap.WordSwapPuzzleEntry.serializer(),
                target = requested,
                maxAttempts = requested * 400,
                variant = command.locale,
            ) { it.id }.execute {
                val workers = (1..command.threads).map { worker ->
                    Thread {
                        val random = Random(System.nanoTime() + worker)
                        while (nextAttempt()) {
                            val candidate = com.quietgrid.cli.wordswap.generateWordSwapPuzzle(difficulty, command.locale, random)
                                ?: run { reject("generator gave up"); continue }
                            val fresh = synchronized(seenSolutions) { seenSolutions.add(candidate.solution) }
                            if (fresh) accept(candidate) else reject("duplicate solution")
                        }
                    }.also { it.start() }
                }
                workers.forEach { it.join() }
            }
        }
        "circuit" -> {
            val state = GenerationState("${command.outDir}/.generation-state/circuit.json")
            val outFile = "${command.outDir}/circuit_puzzles.json"
            val existing = readPuzzleEntries(outFile, CircuitPuzzleEntry.serializer())
            val requested = command.fillTo?.let { target -> maxOf(0, target - existing.count { it.difficulty == difficulty.key }) } ?: command.count
            val sizes = com.quietgrid.engine.circuit.CIRCUIT_TIERS.getValue(difficulty).sizes
            command.size?.let { require(it in sizes) { "Circuit $difficulty boards are ${sizes.first} to ${sizes.last} tiles wide, not $it" } }
            command.generationRun(
                difficulty,
                outFile,
                CircuitPuzzleEntry.serializer(),
                target = requested,
                maxAttempts = requested * 10,
                state = state,
                variant = command.size?.let { "${it}x$it" },
            ) { it.id }.execute {
                val workers = (1..command.threads).map {
                    Thread {
                        while (nextAttempt()) {
                            val candidate = generateCircuitPuzzle(difficulty, size = command.size) ?: run { reject("generator gave up"); continue }
                            if (claim(candidate.id)) accept(candidate, "${candidate.rows}x${candidate.cols}")
                        }
                    }.also { it.start() }
                }
                workers.forEach { it.join() }
            }
        }
        "links" -> {
            val state = GenerationState("${command.outDir}/.generation-state/links.json")
            val outFile = "${command.outDir}/links_puzzles.json"
            val existing = readPuzzleEntries(outFile, LinksPuzzleEntry.serializer())
            val requested = command.fillTo?.let { target -> maxOf(0, target - existing.count { it.difficulty == difficulty.key }) } ?: command.count
            command.generationRun(difficulty, outFile, LinksPuzzleEntry.serializer(), target = requested, maxAttempts = requested * 10, state = state) { it.id }.execute {
                while (nextAttempt()) {
                    val candidate = generateLinksPuzzle(difficulty) ?: run { reject("generator gave up"); continue }
                    if (claim(candidate.id)) accept(candidate)
                }
            }
        }
        "matchingpairs" -> {
            val outFile = "${command.outDir}/matchingpairs_puzzles.json"
            command.generationRun(difficulty, outFile, MatchingPairsPuzzleEntry.serializer()) { it.id }.execute {
                generateMatchingPairsBatch(difficulty, command.count, command.size, Random.Default).forEach {
                    countAttempt()
                    accept(it)
                }
            }
        }
        "blockescape" -> {
            val outFile = "${command.outDir}/blockescape_puzzles.json"
            val existing = readPuzzleEntries(outFile, BlockEscapePuzzleEntry.serializer())
            val requested = command.fillTo?.let { target -> maxOf(0, target - existing.count { it.difficulty == difficulty.key }) } ?: command.count
            command.generationRun(difficulty, outFile, BlockEscapePuzzleEntry.serializer(), target = requested, maxAttempts = requested * 10) { it.id }.execute {
                while (nextAttempt()) {
                    val candidate = generateBlockEscapeEntry(difficulty) ?: run { reject("generator gave up"); continue }
                    accept(candidate)
                }
            }
        }
        "themeclear" -> {
            val locale = command.locale
            val generator = com.quietgrid.cli.themeclear.ThemeClearGenerator(com.quietgrid.cli.themeclear.loadThemeClearThemes(locale))
            val state = GenerationState("${command.outDir}/.generation-state/themeclear-$locale.json")
            val outFile = "${command.outDir}/themeclear_puzzles.json"
            val serializer = com.quietgrid.engine.themeclear.ThemeClearBankEntry.serializer()
            val perTheme = readPuzzleEntries(outFile, serializer)
                .filter { it.difficulty == difficulty.key && it.locale == locale }
                .groupingBy { it.themeId }
                .eachCount()
                .toMutableMap()
            val quotas: Map<String?, Int> = command.fillTo
                ?.let { com.quietgrid.cli.themeclear.themeClearThemeDeficits(perTheme, generator.themeIds, it).toMap<String?, Int>() }
                ?: mapOf(null to command.count)
            val requested = quotas.values.sum()
            val entries = mutableListOf<com.quietgrid.engine.themeclear.ThemeClearPuzzleEntry>()
            command.generationRun(difficulty, outFile, serializer, target = requested, state = state, variant = locale) { it.id }.execute {
                for ((themeId, quota) in quotas) {
                    var added = 0
                    var themeAttempts = 0
                    while (added < quota && themeAttempts < quota * 5) {
                        themeAttempts++
                        countAttempt()
                        val generated = generator.generate(difficulty, locale, themeId) ?: run { reject("generator gave up"); continue }
                        if ((perTheme[generated.themeId] ?: 0) >= com.quietgrid.cli.themeclear.THEMECLEAR_MAX_PUZZLES_PER_THEME) {
                            reject("theme full")
                            continue
                        }
                        if (!claim(generated.id) || !accept(generated.toBankEntry(), generated.themeId)) continue
                        entries += generated
                        perTheme.merge(generated.themeId, 1, Int::plus)
                        added++
                    }
                }
            }
            val shortfall = quotas.filterKeys { it != null }
                .mapValues { (themeId, quota) -> quota - entries.count { it.themeId == themeId } }
                .filterValues { it > 0 }
            if (shortfall.isNotEmpty()) println("Themes still short: $shortfall")
        }
        "whodidit" -> {
            val state = GenerationState("${command.outDir}/.generation-state/whodidit.json")
            val outFile = "${command.outDir}/whodidit_puzzles.json"
            command.generationRun(difficulty, outFile, WhoDidItPuzzleEntry.serializer(), maxAttempts = command.count * 5, state = state, variant = command.theme) { it.id }.execute {
                while (nextAttempt()) {
                    val candidate = generateWhoDidItPuzzle(difficulty, command.theme, Random.Default) ?: run { reject("generator gave up"); continue }
                    if (claim(candidate.id)) accept(candidate, candidate.theme)
                }
            }
        }
        else -> error("Unknown or not-yet-wired game '${command.game}'.")
    }
}
