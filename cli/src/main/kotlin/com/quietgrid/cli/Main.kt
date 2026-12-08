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
import com.quietgrid.cli.starbattle.generateStarBattleK1PuzzleForTier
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
import com.quietgrid.engine.starbattle.STARBATTLE_K2_SIZES_BY_GRADE
import com.quietgrid.engine.starbattle.classifyStarBattleK2Grade
import com.quietgrid.engine.starbattle.meetsStarBattleK2RegionShape
import com.quietgrid.engine.sudoku.SudokuPuzzleEntry
import com.quietgrid.engine.takuzu.TakuzuPuzzleEntry
import com.quietgrid.engine.themeclear.toBankEntry
import com.quietgrid.engine.whodidit.WhoDidItPuzzleEntry
import com.quietgrid.engine.wordsearch.toBankEntry
import com.quietgrid.engine.wordsearch.toPuzzleEntry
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
        "Usage: generate --game <id> --difficulty <d> [--count <n>] [--out <dir>] [--locale <l>] [--fill-to <n>] [--threads <n>] [--theme <id>] [--shape <id|all>] [--season <id>] [--size <n>]"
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
            else -> error("Regrade not implemented for game '$game'")
        }
        return
    }

    if (args.getOrNull(0) == "journey") {
        val journey = com.quietgrid.cli.journey.parseJourneyArgs(args)
        com.quietgrid.cli.journey.runJourney(journey.game, journey.outDir, journey.scalesPath)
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
            val entries = (1..command.count).mapNotNull {
                val candidate = generateTakuzuPuzzle(size = 6, targetDifficulty = difficulty, idPrefix = "t6") ?: return@mapNotNull null
                if (state.hasTried(candidate.solution)) return@mapNotNull null
                state.recordTried(candidate.solution, "valid")
                candidate
            }
            state.save()
            appendPuzzleEntries("${command.outDir}/takuzu_puzzles.json", entries, TakuzuPuzzleEntry.serializer()) { it.solution }
            println("Generated ${entries.size}/${command.count} takuzu puzzles at $difficulty into ${command.outDir}/takuzu_puzzles.json")
        }
        "nonogram" -> {
            val state = GenerationState("${command.outDir}/.generation-state/nonogram.json")
            val entries = com.quietgrid.cli.nonogram.generateNonogramBatch(difficulty, command.count, command.threads, state)
            state.save()
            appendPuzzleEntries("${command.outDir}/nonogram_puzzles.json", entries, com.quietgrid.engine.nonogram.NonogramPuzzleEntry.serializer()) { it.solution.toString() }
            println("Generated ${entries.size}/${command.count} nonogram puzzles at $difficulty into ${command.outDir}/nonogram_puzzles.json")
        }
        "sudoku" -> {
            val state = GenerationState("${command.outDir}/.generation-state/sudoku.json")
            val entries = (1..command.count).mapNotNull {
                val candidate = generateSudokuPuzzle(difficulty, idPrefix = "s9") ?: return@mapNotNull null
                val dedupeKey = candidate.givens.toString()
                if (state.hasTried(dedupeKey)) return@mapNotNull null
                state.recordTried(dedupeKey, "valid")
                candidate
            }
            state.save()
            appendPuzzleEntries("${command.outDir}/sudoku_puzzles.json", entries, SudokuPuzzleEntry.serializer()) { it.givens.toString() }
            println("Generated ${entries.size}/${command.count} sudoku puzzles at $difficulty into ${command.outDir}/sudoku_puzzles.json")
        }
        "killersudoku" -> {
            val state = GenerationState("${command.outDir}/.generation-state/killersudoku.json")
            val outFile = "${command.outDir}/killersudoku_puzzles.json"
            val existingIds = readPuzzleEntries(outFile, KillerSudokuPuzzleEntry.serializer()).map { it.id }.toSet()
            val startedAt = System.currentTimeMillis()
            val results = generateKillerSudokuBatch(difficulty, command.count, command.threads, maxAttempts = command.count * 60) {
                it.id !in existingIds && !state.hasTried(it.id)
            }
            results.forEach { result ->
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
            }
            state.save()
            appendPuzzleEntries(outFile, results.map { it.entry }, KillerSudokuPuzzleEntry.serializer()) { it.id }
            println("Generated ${results.size}/${command.count} killersudoku puzzles at $difficulty in ${System.currentTimeMillis() - startedAt}ms into $outFile")
        }
        "minisudoku" -> {
            val state = GenerationState("${command.outDir}/.generation-state/minisudoku.json")
            val entries = (1..command.count).mapNotNull {
                val candidate = generateMiniSudokuPuzzle(difficulty) ?: return@mapNotNull null
                val dedupeKey = candidate.givens.toString()
                if (state.hasTried(dedupeKey)) return@mapNotNull null
                state.recordTried(dedupeKey, "valid")
                candidate
            }
            state.save()
            appendPuzzleEntries("${command.outDir}/minisudoku_puzzles.json", entries, SudokuPuzzleEntry.serializer()) { it.givens.toString() }
            println("Generated ${entries.size}/${command.count} mini sudoku puzzles at $difficulty into ${command.outDir}/minisudoku_puzzles.json")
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
            val startedAt = System.currentTimeMillis()
            val entries = com.quietgrid.cli.wordsearch.generateWordSearchForQuotas(difficulty, locale, quotas, command.threads, maxAttempts = requested * 30, themes = themes) {
                !state.hasTried(it.id) && it.id !in existingIds
            }
            entries.forEach { state.recordTried(it.id, "valid") }
            state.save()
            appendPuzzleEntries(outFile, entries.map { it.toBankEntry() }, serializer) { it.id }
            val shortfall = quotas.mapValues { (themeId, quota) -> quota - entries.count { it.themeId == themeId } }.filterValues { it > 0 }
            println("Generated ${entries.size}/$requested wordsearch puzzles ($locale/$difficulty) in ${System.currentTimeMillis() - startedAt}ms into $outFile")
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

            val answerEntries = com.quietgrid.cli.wordguess.generateWordGuessAnswerEntries(locale, difficulty, tiers5, tiers6, command.count, state)
            state.save()
            appendPuzzleEntries(
                "${command.outDir}/wordguess_puzzles.json",
                answerEntries,
                com.quietgrid.engine.wordguess.WordGuessPuzzleEntry.serializer(),
            ) { "${it.locale}:${it.difficulty}:${it.word}" }

            val dictionaryWords = com.quietgrid.cli.wordguess.buildWordGuessTiers(hunspellWords, wordLength = 5).dictionary +
                com.quietgrid.cli.wordguess.buildWordGuessTiers(hunspellWords, wordLength = 6).dictionary
            com.quietgrid.cli.wordguess.appendWordGuessDictionary("${command.outDir}/wordguess_dictionary.json", locale, dictionaryWords)

            println("Generated ${answerEntries.size}/${command.count} wordguess answers ($locale/$difficulty) + ${dictionaryWords.size} dictionary words into ${command.outDir}")
        }
        "animaldoku" -> {
            val sizes = ANIMALDOKU_SIZES_BY_DIFFICULTY.getValue(difficulty)
            val state = GenerationState("${command.outDir}/.generation-state/animaldoku.json")
            val maxTotalAttempts = command.count * 30
            val entries = mutableListOf<AnimalDokuPuzzleEntry>()
            var attempts = 0
            while (entries.size < command.count && attempts < maxTotalAttempts) {
                attempts++
                val size = sizes.random()
                val solution = generateSolutionPermutation(size) ?: continue
                val solutionKey = "$size:$difficulty:${solution.joinToString(",")}"
                if (state.hasTried(solutionKey)) continue
                val candidate = generateAnimalDokuPuzzleForSolution(size, solution, difficulty, idPrefix = "ad$size")
                state.recordTried(solutionKey, if (candidate != null) "valid" else "failed")
                if (candidate != null) entries += candidate
            }
            state.save()
            appendPuzzleEntries("${command.outDir}/animaldoku_puzzles.json", entries, AnimalDokuPuzzleEntry.serializer()) { it.id }
            println("Generated ${entries.size}/${command.count} animaldoku puzzles at $difficulty into ${command.outDir}/animaldoku_puzzles.json")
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
            val maxTotalAttempts = command.count * 30
            val entries = mutableListOf<ArrowEscapePuzzleEntry>()
            var attempts = 0
            while (entries.size < command.count && attempts < maxTotalAttempts) {
                attempts++
                val silhouette = silhouettes?.random()
                val generated = if (silhouette != null) {
                    generateArrowEscapeSilhouettePuzzle(silhouette, difficulty) ?: continue
                } else {
                    val size = sizes.random()
                    generateArrowEscapePuzzle(size, size, difficulty) ?: continue
                }
                if (state.hasTried(generated.dedupeKey)) continue
                state.recordTried(generated.dedupeKey, "valid")
                val profile = generated.profile
                println("arrowescape audit: difficulty=$difficulty pieces=${profile.pieceCount} rounds=${profile.rounds} freeShare=${"%.2f".format(profile.freeShare)} trailShare=${"%.2f".format(profile.trailShare)} borderExitShare=${"%.2f".format(profile.borderExitShare)}")
                val idPrefix = generated.shape?.let { "ae-$it-${generated.rows}x${generated.cols}" } ?: "ae${generated.rows}"
                entries += toEntry("$idPrefix-${entries.size}-${System.nanoTime()}", generated)
            }
            state.save()
            appendPuzzleEntries(bankFile, entries, ArrowEscapePuzzleEntry.serializer()) { it.id }
            println("Generated ${entries.size}/${command.count} arrowescape puzzles at $difficulty into $bankFile")
        }
        "starbattle" -> {
            val entries = mutableListOf<StarBattlePuzzleEntry>()
            val k1Source = when (difficulty) {
                Difficulty.EASY -> Difficulty.MEDIUM
                Difficulty.MEDIUM -> Difficulty.HARD
                Difficulty.HARD -> Difficulty.EXPERT
                Difficulty.EXPERT -> null
            }
            val k2TargetCount = when (difficulty) {
                Difficulty.MEDIUM, Difficulty.HARD -> kotlin.math.ceil(command.count * 0.3).toInt()
                Difficulty.EXPERT -> command.count
                Difficulty.EASY -> 0
            }
            if (k2TargetCount > 0) {
                var k2Attempts = 0
                val maxK2Attempts = command.count * 30
                while (entries.size < k2TargetCount && k2Attempts < maxK2Attempts) {
                    k2Attempts++
                    val size = STARBATTLE_K2_SIZES_BY_GRADE.getValue(difficulty.key).random()
                    val solution = generateStarBattleSolution(size, 2) ?: continue
                    val initialRegions = growStarBattleRegions(size, solution) ?: continue
                    val repaired = repairStarBattleRegionsTowardUniqueSolution(size, 2, solution, initialRegions, maxRepairAttempts = 400) ?: continue
                    var grade = classifyStarBattleK2Grade(repaired.solveResult)
                    var finalRegions = repaired.regions
                    if (grade != difficulty.key && (difficulty == Difficulty.MEDIUM || difficulty == Difficulty.HARD)) {
                        val softened = softenStarBattleTowardGrade(size, 2, solution, repaired.regions, repaired.solveResult, difficulty.key)
                        grade = classifyStarBattleK2Grade(softened.solveResult)
                        finalRegions = softened.regions
                    }
                    if (grade != difficulty.key) continue
                    if (!meetsStarBattleK2RegionShape(difficulty.key, size, finalRegions)) continue
                    entries += StarBattlePuzzleEntry(
                        id = "sbk2$size-${solution.joinToString("_") { it.joinToString(",") }}-${finalRegions.joinToString("") { it.joinToString("") }}",
                        size = size,
                        difficulty = difficulty.key,
                        k = 2,
                        regions = finalRegions,
                        solution = solution,
                    )
                }
            }
            if (k1Source != null && entries.size < command.count) {
                var k1Attempts = 0
                val maxK1Attempts = command.count * 30
                while (entries.size < command.count && k1Attempts < maxK1Attempts) {
                    k1Attempts++
                    val size = ANIMALDOKU_SIZES_BY_DIFFICULTY.getValue(k1Source).random()
                    val entry = generateStarBattleK1PuzzleForTier(size, k1Source, difficulty.key, idPrefix = "sbk1$size") ?: continue
                    entries += entry
                }
            }
            appendPuzzleEntries("${command.outDir}/starbattle_puzzles.json", entries, StarBattlePuzzleEntry.serializer()) { it.id }
            println("Generated ${entries.size}/${command.count} starbattle puzzles at $difficulty into ${command.outDir}/starbattle_puzzles.json")
        }
        "hashi" -> {
            val state = GenerationState("${command.outDir}/.generation-state/hashi.json")
            val entries = mutableListOf<HashiPuzzleEntry>()
            var attempts = 0
            while (entries.size < command.count && attempts < command.count * 10) {
                attempts++
                val candidate = generateHashiPuzzle(difficulty) ?: continue
                if (state.hasTried(candidate.id)) continue
                state.recordTried(candidate.id, "valid")
                entries += candidate
            }
            state.save()
            appendPuzzleEntries("${command.outDir}/hashi_puzzles.json", entries, HashiPuzzleEntry.serializer()) { it.id }
            println("Generated ${entries.size}/${command.count} hashi puzzles at $difficulty into ${command.outDir}/hashi_puzzles.json")
        }
        "wordswap" -> {
            val outFile = "${command.outDir}/${com.quietgrid.cli.wordswap.wordSwapBankFile(command.locale)}"
            val existing = readPuzzleEntries(outFile, com.quietgrid.engine.wordswap.WordSwapPuzzleEntry.serializer())
            val seenSolutions = existing.mapTo(HashSet()) { it.solution }
            val requested = command.fillTo?.let { target -> maxOf(0, target - existing.count { it.difficulty == difficulty.key }) } ?: command.count
            val entries = java.util.Collections.synchronizedList(mutableListOf<com.quietgrid.engine.wordswap.WordSwapPuzzleEntry>())
            val attempts = java.util.concurrent.atomic.AtomicInteger()
            val maxAttempts = requested * 400
            val workers = (1..command.threads).map { worker ->
                Thread {
                    val random = Random(System.nanoTime() + worker)
                    while (entries.size < requested && attempts.incrementAndGet() < maxAttempts) {
                        val candidate = com.quietgrid.cli.wordswap.generateWordSwapPuzzle(difficulty, command.locale, random) ?: continue
                        synchronized(seenSolutions) {
                            if (entries.size < requested && seenSolutions.add(candidate.solution)) entries += candidate
                        }
                    }
                }.also { it.start() }
            }
            workers.forEach { it.join() }
            appendPuzzleEntries(outFile, entries.toList(), com.quietgrid.engine.wordswap.WordSwapPuzzleEntry.serializer()) { it.id }
            println("Generated ${entries.size}/$requested wordswap puzzles at $difficulty into $outFile (${attempts.get()} attempts)")
        }
        "circuit" -> {
            val state = GenerationState("${command.outDir}/.generation-state/circuit.json")
            val outFile = "${command.outDir}/circuit_puzzles.json"
            val existing = readPuzzleEntries(outFile, CircuitPuzzleEntry.serializer())
            val existingIds = existing.map { it.id }.toSet()
            val requested = command.fillTo?.let { target -> maxOf(0, target - existing.count { it.difficulty == difficulty.key }) } ?: command.count
            val sizes = com.quietgrid.engine.circuit.CIRCUIT_TIERS.getValue(difficulty).sizes
            command.size?.let { require(it in sizes) { "Circuit $difficulty boards are ${sizes.first} to ${sizes.last} tiles wide, not $it" } }
            val entries = mutableListOf<CircuitPuzzleEntry>()
            val attempts = java.util.concurrent.atomic.AtomicInteger()
            val workers = (1..command.threads).map {
                Thread {
                    while (synchronized(entries) { entries.size } < requested && attempts.incrementAndGet() <= requested * 10) {
                        val candidate = generateCircuitPuzzle(difficulty, size = command.size) ?: continue
                        synchronized(entries) {
                            if (entries.size >= requested || candidate.id in existingIds || state.hasTried(candidate.id)) return@synchronized
                            state.recordTried(candidate.id, "valid")
                            entries += candidate
                            appendPuzzleEntries(outFile, listOf(candidate), CircuitPuzzleEntry.serializer()) { it.id }
                            state.save()
                            println("circuit $difficulty ${candidate.rows}x${candidate.cols}: ${entries.size}/$requested")
                        }
                    }
                }.also { it.start() }
            }
            workers.forEach { it.join() }
            println("Generated ${entries.size}/$requested circuit puzzles at $difficulty into $outFile")
        }
        "links" -> {
            val state = GenerationState("${command.outDir}/.generation-state/links.json")
            val outFile = "${command.outDir}/links_puzzles.json"
            val existing = readPuzzleEntries(outFile, LinksPuzzleEntry.serializer())
            val existingIds = existing.map { it.id }.toSet()
            val requested = command.fillTo?.let { target -> maxOf(0, target - existing.count { it.difficulty == difficulty.key }) } ?: command.count
            val entries = mutableListOf<LinksPuzzleEntry>()
            var attempts = 0
            while (entries.size < requested && attempts < requested * 10) {
                attempts++
                val candidate = generateLinksPuzzle(difficulty) ?: continue
                if (candidate.id in existingIds || state.hasTried(candidate.id)) continue
                state.recordTried(candidate.id, "valid")
                entries += candidate
            }
            state.save()
            appendPuzzleEntries(outFile, entries, LinksPuzzleEntry.serializer()) { it.id }
            println("Generated ${entries.size}/$requested links puzzles at $difficulty into $outFile")
        }
        "matchingpairs" -> {
            val outFile = "${command.outDir}/matchingpairs_puzzles.json"
            val existingIds = readPuzzleEntries(outFile, MatchingPairsPuzzleEntry.serializer()).map { it.id }.toSet()
            val entries = generateMatchingPairsBatch(difficulty, command.count, command.size, Random.Default)
                .filter { it.id !in existingIds }
            appendPuzzleEntries(outFile, entries, MatchingPairsPuzzleEntry.serializer()) { it.id }
            println("Generated ${entries.size}/${command.count} matchingpairs puzzles at $difficulty into $outFile")
        }
        "blockescape" -> {
            val outFile = "${command.outDir}/blockescape_puzzles.json"
            val existing = readPuzzleEntries(outFile, BlockEscapePuzzleEntry.serializer())
            val existingIds = existing.map { it.id }.toMutableSet()
            val requested = command.fillTo?.let { target -> maxOf(0, target - existing.count { it.difficulty == difficulty.key }) } ?: command.count
            val entries = mutableListOf<BlockEscapePuzzleEntry>()
            var attempts = 0
            while (entries.size < requested && attempts < requested * 10) {
                attempts++
                val candidate = generateBlockEscapeEntry(difficulty) ?: continue
                if (!existingIds.add(candidate.id)) continue
                entries += candidate
            }
            appendPuzzleEntries(outFile, entries, BlockEscapePuzzleEntry.serializer()) { it.id }
            println("Generated ${entries.size}/$requested blockescape puzzles at $difficulty into $outFile")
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
            val startedAt = System.currentTimeMillis()
            for ((themeId, quota) in quotas) {
                var added = 0
                var attempts = 0
                while (added < quota && attempts < quota * 5) {
                    attempts++
                    val generated = generator.generate(difficulty, locale, themeId) ?: continue
                    if ((perTheme[generated.themeId] ?: 0) >= com.quietgrid.cli.themeclear.THEMECLEAR_MAX_PUZZLES_PER_THEME) continue
                    if (state.hasTried(generated.id)) continue
                    state.recordTried(generated.id, "valid")
                    entries += generated
                    perTheme.merge(generated.themeId, 1, Int::plus)
                    added++
                }
            }
            state.save()
            appendPuzzleEntries(outFile, entries.map { it.toBankEntry() }, serializer) { it.id }
            println("Generated ${entries.size}/$requested themeclear puzzles ($locale/$difficulty) in ${System.currentTimeMillis() - startedAt}ms into $outFile")
            val shortfall = quotas.filterKeys { it != null }
                .mapValues { (themeId, quota) -> quota - entries.count { it.themeId == themeId } }
                .filterValues { it > 0 }
            if (shortfall.isNotEmpty()) println("Themes still short: $shortfall")
        }
        "whodidit" -> {
            val state = GenerationState("${command.outDir}/.generation-state/whodidit.json")
            val outFile = "${command.outDir}/whodidit_puzzles.json"
            val startedAt = System.currentTimeMillis()
            val entries = mutableListOf<WhoDidItPuzzleEntry>()
            var attempts = 0
            while (entries.size < command.count && attempts < command.count * 5) {
                attempts++
                val candidate = generateWhoDidItPuzzle(difficulty, command.theme, Random.Default) ?: continue
                if (state.hasTried(candidate.id)) continue
                state.recordTried(candidate.id, "valid")
                entries += candidate
            }
            state.save()
            appendPuzzleEntries(outFile, entries, WhoDidItPuzzleEntry.serializer()) { it.id }
            println("Generated ${entries.size}/${command.count} whodidit puzzles at ${difficulty.key} in ${System.currentTimeMillis() - startedAt}ms into $outFile")
        }
        else -> error("Unknown or not-yet-wired game '${command.game}'.")
    }
}
