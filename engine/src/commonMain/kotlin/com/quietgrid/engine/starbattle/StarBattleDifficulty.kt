package com.quietgrid.engine.starbattle

const val STARBATTLE_STARS = 2
val STARBATTLE_STAR_COUNTS: Set<Int> = setOf(2, 3)
const val STARBATTLE_MIN_REGION_SIZE = 4
const val STARBATTLE_TWO_STAR_MIN_SIZE = 9
const val STARBATTLE_THREE_STAR_SIZE = 13
const val STARBATTLE_THREE_STAR_MIN_REGION_SIZE = 6

val STARBATTLE_SIZES_BY_GRADE: Map<String, List<Int>> = mapOf(
    "easy" to listOf(9, 10),
    "medium" to listOf(9, 10),
    "hard" to listOf(9, 10),
    "expert" to listOf(9, 10),
)

fun starBattleSizesFor(stars: Int, grade: String): List<Int> =
    if (stars == 3) listOf(STARBATTLE_THREE_STAR_SIZE) else STARBATTLE_SIZES_BY_GRADE.getValue(grade)

private fun starBattleMinSize(stars: Int): Int =
    if (stars == 3) STARBATTLE_THREE_STAR_SIZE else STARBATTLE_TWO_STAR_MIN_SIZE

private val STARBATTLE_GRADE_ORDER = listOf("easy", "medium", "hard", "expert")

data class StarBattleSolveProfile(
    val tierRank: Int,
    val maxChainDepth: Int,
    val expertRepeats: Int,
    val hardRepeats: Int,
    val chainRepeats: Int,
    val touchRepeats: Int,
    val confinementRepeats: Int,
    val maxSearchWidth: Int,
    val stepsBeforeFirstPlacement: Int,
)

fun starBattleStepTier(step: StarBattleSolveStep): Int = when (step.technique) {
    StarBattleTechnique.FORCED_PLACEMENT, StarBattleTechnique.STRUCTURAL_CONFINEMENT, StarBattleTechnique.CONFINEMENT,
    StarBattleTechnique.COVER -> 0
    StarBattleTechnique.TOUCH, StarBattleTechnique.PAIRING -> 1
    StarBattleTechnique.TRIPLE_PAIRING, StarBattleTechnique.BLOCKS -> 2
    StarBattleTechnique.CHAIN -> if (step.chainDepth <= STARBATTLE_HARD_MAX_WHAT_IF_DEPTH) 2 else 3
    StarBattleTechnique.LARGE_PAIRING, StarBattleTechnique.MIXED_COUNTING -> 3
}

fun analyzeStarBattleSolveResult(result: StarBattleSolveResult): StarBattleSolveProfile {
    val tiers = result.steps.map(::starBattleStepTier)
    val chainSteps = result.steps.filter { it.technique == StarBattleTechnique.CHAIN }
    val firstPlacement = result.steps.indexOfFirst { it.technique == StarBattleTechnique.FORCED_PLACEMENT }
    return StarBattleSolveProfile(
        tierRank = tiers.maxOrNull() ?: 0,
        maxChainDepth = chainSteps.maxOfOrNull { it.chainDepth } ?: 0,
        expertRepeats = tiers.count { it == 3 },
        hardRepeats = tiers.count { it == 2 },
        chainRepeats = chainSteps.size,
        touchRepeats = result.steps.count { it.technique == StarBattleTechnique.TOUCH },
        confinementRepeats = result.steps.count { it.technique == StarBattleTechnique.CONFINEMENT },
        maxSearchWidth = chainSteps.maxOfOrNull { it.searchWidth } ?: 0,
        stepsBeforeFirstPlacement = if (firstPlacement == -1) result.steps.size else firstPlacement,
    )
}

fun classifyStarBattleGrade(result: StarBattleSolveResult): String? {
    if (!result.solved) return null
    return STARBATTLE_GRADE_ORDER[analyzeStarBattleSolveResult(result).tierRank]
}

fun starBattleGradeRank(grade: String?): Int = STARBATTLE_GRADE_ORDER.indexOf(grade)

fun meetsStarBattleRegionShape(grade: String, size: Int, regions: List<List<Int>>, stars: Int = STARBATTLE_STARS): Boolean {
    if (starBattleGradeRank(grade) < starBattleGradeRank("hard")) return true
    val sizes = IntArray(size)
    for (row in regions) for (region in row) sizes[region]++
    val minimum = if (stars == 3) STARBATTLE_THREE_STAR_MIN_REGION_SIZE else STARBATTLE_MIN_REGION_SIZE
    return sizes.min() >= minimum
}

fun classifyStarBattlePuzzle(size: Int, stars: Int, regions: List<List<Int>>, result: StarBattleSolveResult): String? {
    val grade = classifyStarBattleGrade(result) ?: return null
    if (size < starBattleMinSize(stars)) return null
    return grade.takeIf { meetsStarBattleRegionShape(it, size, regions, stars) }
}
