package com.quietgrid.engine.starbattle

const val STARBATTLE_STARS = 2
val STARBATTLE_STAR_COUNTS: Set<Int> = setOf(2, 3)
const val STARBATTLE_MIN_REGION_SIZE = 4
const val STARBATTLE_TWO_STAR_MIN_SIZE = 9
const val STARBATTLE_THREE_STAR_SIZE = 13
const val STARBATTLE_THREE_STAR_MIN_REGION_SIZE = 6

const val STARBATTLE_MEDIUM_MIN_TOUCHES = 7
const val STARBATTLE_HARD_MIN_TOUCHES = 20
const val STARBATTLE_HARD_MIN_CHAINS = 1
const val STARBATTLE_EXPERT_MIN_CHAINS = 5

val STARBATTLE_SIZES_BY_GRADE: Map<String, List<Int>> = mapOf(
    "easy" to listOf(9, 10),
    "medium" to listOf(9, 10),
    "hard" to listOf(9, 10),
    "expert" to listOf(9, 10),
)

private val STARBATTLE_THREE_STAR_GRADES = setOf("hard", "expert")

fun starBattleSizesFor(stars: Int, grade: String): List<Int> =
    if (stars == 3) listOf(STARBATTLE_THREE_STAR_SIZE) else STARBATTLE_SIZES_BY_GRADE.getValue(grade)

private fun starBattleMinSize(stars: Int): Int =
    if (stars == 3) STARBATTLE_THREE_STAR_SIZE else STARBATTLE_TWO_STAR_MIN_SIZE

private val STARBATTLE_GRADE_ORDER = listOf("easy", "medium", "hard", "expert")

data class StarBattleSolveProfile(
    val hardestTechnique: StarBattleTechnique,
    val hardestTechniqueRepeats: Int,
    val maxChainDepth: Int,
    val chainRepeats: Int,
    val touchRepeats: Int,
    val confinementRepeats: Int,
    val stepsBeforeFirstPlacement: Int,
)

fun analyzeStarBattleSolveResult(result: StarBattleSolveResult): StarBattleSolveProfile {
    val hardestTechnique = result.steps.maxByOrNull { it.technique.ordinal }?.technique ?: StarBattleTechnique.FORCED_PLACEMENT
    val chainSteps = result.steps.filter { it.technique == StarBattleTechnique.CHAIN }
    val maxChainDepth = chainSteps.maxOfOrNull { it.chainDepth } ?: 0
    val hardestTechniqueRepeats = result.steps.count { it.technique == hardestTechnique }
    val touchRepeats = result.steps.count { it.technique == StarBattleTechnique.TOUCH }
    val confinementRepeats = result.steps.count { it.technique == StarBattleTechnique.CONFINEMENT }
    val firstPlacement = result.steps.indexOfFirst { it.technique == StarBattleTechnique.FORCED_PLACEMENT }
    val stepsBeforeFirstPlacement = if (firstPlacement == -1) result.steps.size else firstPlacement
    return StarBattleSolveProfile(
        hardestTechnique,
        hardestTechniqueRepeats,
        maxChainDepth,
        chainSteps.size,
        touchRepeats,
        confinementRepeats,
        stepsBeforeFirstPlacement,
    )
}

fun classifyStarBattleGrade(result: StarBattleSolveResult): String? {
    if (!result.solved) return null
    val profile = analyzeStarBattleSolveResult(result)
    return when {
        profile.chainRepeats >= STARBATTLE_EXPERT_MIN_CHAINS -> "expert"
        profile.chainRepeats >= STARBATTLE_HARD_MIN_CHAINS -> "hard"
        profile.touchRepeats >= STARBATTLE_HARD_MIN_TOUCHES -> "hard"
        profile.touchRepeats >= STARBATTLE_MEDIUM_MIN_TOUCHES -> "medium"
        else -> "easy"
    }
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
    if (stars == 3 && grade !in STARBATTLE_THREE_STAR_GRADES) return null
    return grade.takeIf { meetsStarBattleRegionShape(it, size, regions, stars) }
}
