package com.quietgrid.engine.cryptarithm

const val CRYPTARITHM_MAX_FREE_CHOICES = 2

val CRYPTARITHM_MIN_STEPS: Map<String, Int> = mapOf("easy" to 3, "medium" to 5, "hard" to 7, "expert" to 9)

val CRYPTARITHM_TIERS: List<String> = listOf("easy", "medium", "hard", "expert")

data class CryptarithmSolveProfile(
    val tierRank: Int,
    val realSteps: Int,
    val trickSteps: Int,
    val chainedTricks: Int,
    val maxWhatIfDepth: Int,
    val whatIfs: Int,
    val maxSearchWidth: Int,
    val freeChoices: Int,
    val trickTypes: Set<CryptarithmTechnique>,
)

fun cryptarithmFreeChoiceHolds(puzzle: CryptarithmPuzzle, state: CryptarithmSolverState): Boolean {
    val fixed = state.fixedMap()
    val candidates = state.candidateMap()
    return state.openLetters.all { letter ->
        state.candidates(letter).all { digit ->
            findCryptarithmSolution(puzzle, fixed + (letter to digit), candidates) != null
        }
    }
}

fun analyzeCryptarithmSolveResult(result: CryptarithmSolveResult): CryptarithmSolveProfile {
    val real = result.steps.filter { it.technique != CryptarithmTechnique.FREE_CHOICE }
    val tricks = real.filter { it.technique.isTrick }
    val whatIfs = real.filter { it.technique == CryptarithmTechnique.WHAT_IF }
    return CryptarithmSolveProfile(
        tierRank = real.maxOfOrNull(::cryptarithmStepTier) ?: 0,
        realSteps = real.size,
        trickSteps = tricks.size,
        chainedTricks = tricks.count { it.chainedFrom != null },
        maxWhatIfDepth = whatIfs.maxOfOrNull { it.whatIfDepth } ?: 0,
        whatIfs = whatIfs.size,
        maxSearchWidth = whatIfs.maxOfOrNull { it.searchWidth } ?: 0,
        freeChoices = result.steps.size - real.size,
        trickTypes = tricks.map { it.technique }.toSet(),
    )
}

fun classifyCryptarithmGrade(result: CryptarithmSolveResult): String? {
    if (!result.solved || !result.freeChoiceHolds) return null
    return CRYPTARITHM_TIERS[analyzeCryptarithmSolveResult(result).tierRank]
}

fun meetsCryptarithmShape(grade: String, profile: CryptarithmSolveProfile, carries: Int, wordSum: Boolean = false): Boolean {
    if (profile.realSteps < (CRYPTARITHM_MIN_STEPS[grade] ?: return false)) return false
    if (profile.freeChoices > CRYPTARITHM_MAX_FREE_CHOICES) return false
    if (wordSum) return profile.freeChoices == 0
    return when (grade) {
        "easy" -> profile.trickSteps == 0 && profile.whatIfs == 0 && carries <= 1
        "medium" -> profile.trickSteps <= 1
        "hard" -> profile.trickSteps <= 2
        "expert" -> profile.trickSteps >= 2 && profile.chainedTricks >= 1
        else -> false
    }
}

fun cryptarithmCarries(puzzle: CryptarithmPuzzle): Int =
    puzzle.equations.count { equation -> (stackedSides(equation)?.second?.letters?.length ?: 0) >= 2 }

data class CryptarithmGrading(
    val grade: String?,
    val profile: CryptarithmSolveProfile,
    val shapeOk: Boolean,
    val answers: Int,
    val result: CryptarithmSolveResult,
)

fun cryptarithmAllowsFreeChoice(difficulty: String): Boolean = difficulty == "easy" || difficulty == "medium"

fun gradeCryptarithm(entry: CryptarithmPuzzleEntry): CryptarithmGrading {
    val puzzle = cryptarithmCanonicalForm(entry).puzzle(entry)
    val result = solveCryptarithm(puzzle, allowFreeChoice = cryptarithmAllowsFreeChoice(entry.difficulty))
    val answers = countCryptarithmSolutions(puzzle, cap = 2)
    val profile = analyzeCryptarithmSolveResult(result)
    val grade = classifyCryptarithmGrade(result)?.takeUnless { (it == "hard" || it == "expert") && answers != 1 }
    val shapeOk = grade != null && meetsCryptarithmShape(grade, profile, cryptarithmCarries(puzzle), puzzle.isWordSum)
    return CryptarithmGrading(grade, profile, shapeOk, answers, result)
}
