// engine/src/commonMain/kotlin/com/quietgrid/engine/animaldoku/AnimalDokuDifficulty.kt
package com.quietgrid.engine.animaldoku

import com.quietgrid.engine.core.Difficulty

val ANIMALDOKU_SIZES_BY_DIFFICULTY: Map<Difficulty, List<Int>> = mapOf(
    Difficulty.EASY to listOf(4, 5, 6),
    Difficulty.MEDIUM to listOf(7, 8),
    Difficulty.HARD to listOf(8, 9),
    Difficulty.EXPERT to listOf(9, 10),
)

const val ANIMALDOKU_HARD_MIN_REGION_SIZE = 3
const val ANIMALDOKU_EXPERT_MIN_REGION_SIZE = 4
const val ANIMALDOKU_EXPERT_MIN_LARGEST_REGION_SHARE = 0.25

private val ANIMALDOKU_TIERS = listOf(Difficulty.EASY, Difficulty.MEDIUM, Difficulty.HARD, Difficulty.EXPERT)

data class AnimalDokuSolveProfile(
    val tierRank: Int,
    val maxWhatIfDepth: Int,
    val expertRepeats: Int,
    val hardRepeats: Int,
    val mediumRepeats: Int,
    val coverRepeats: Int,
    val confinementRepeats: Int,
    val stepsBeforeFirstPlacement: Int,
)

fun animalDokuWhatIfDepth(step: AnimalDokuSolveStep): Int =
    if (step.technique == AnimalDokuTechnique.CHAIN) step.chainDepth - 1 else 0

fun animalDokuStepTier(step: AnimalDokuSolveStep): Int = when (step.technique) {
    AnimalDokuTechnique.SINGLETON, AnimalDokuTechnique.STRUCTURAL_CONFINEMENT, AnimalDokuTechnique.CONFINEMENT -> 0
    AnimalDokuTechnique.PAIRING_2 -> 1
    AnimalDokuTechnique.PAIRING_3 -> 2
    AnimalDokuTechnique.PAIRING_4_PLUS -> 3
    AnimalDokuTechnique.CHAIN -> when (animalDokuWhatIfDepth(step)) {
        0 -> 0
        in 1..ANIMALDOKU_HARD_MAX_WHAT_IF_DEPTH -> 2
        else -> 3
    }
}

fun analyzeSolveResult(result: AnimalDokuSolveResult): AnimalDokuSolveProfile {
    val tiers = result.steps.map(::animalDokuStepTier)
    val firstPlacement = result.steps.indexOfFirst { it.technique == AnimalDokuTechnique.SINGLETON }
    return AnimalDokuSolveProfile(
        tierRank = tiers.maxOrNull() ?: 0,
        maxWhatIfDepth = result.steps.maxOfOrNull(::animalDokuWhatIfDepth) ?: 0,
        expertRepeats = tiers.count { it == 3 },
        hardRepeats = tiers.count { it == 2 },
        mediumRepeats = tiers.count { it == 1 },
        coverRepeats = result.steps.count { it.technique == AnimalDokuTechnique.CHAIN && animalDokuWhatIfDepth(it) == 0 },
        confinementRepeats = result.steps.count { it.technique == AnimalDokuTechnique.CONFINEMENT },
        stepsBeforeFirstPlacement = if (firstPlacement == -1) result.steps.size else firstPlacement,
    )
}

fun classifyAnimalDokuDifficulty(result: AnimalDokuSolveResult): Difficulty? {
    if (!result.solved) return null
    return ANIMALDOKU_TIERS[analyzeSolveResult(result).tierRank]
}

fun animalDokuRegionSizes(size: Int, regions: List<List<Int>>): IntArray {
    val sizes = IntArray(size)
    for (row in regions) for (region in row) sizes[region]++
    return sizes
}

fun meetsAnimalDokuRegionShape(difficulty: Difficulty, size: Int, regions: List<List<Int>>): Boolean {
    val sizes = animalDokuRegionSizes(size, regions)
    return when (difficulty) {
        Difficulty.HARD -> sizes.min() >= ANIMALDOKU_HARD_MIN_REGION_SIZE
        Difficulty.EXPERT -> sizes.min() >= ANIMALDOKU_EXPERT_MIN_REGION_SIZE &&
            sizes.max() >= ANIMALDOKU_EXPERT_MIN_LARGEST_REGION_SHARE * size * size
        else -> true
    }
}

fun minAnimalDokuRegionSize(difficulty: Difficulty): Int = when (difficulty) {
    Difficulty.HARD -> ANIMALDOKU_HARD_MIN_REGION_SIZE
    Difficulty.EXPERT -> ANIMALDOKU_EXPERT_MIN_REGION_SIZE
    else -> 1
}

fun classifyAnimalDokuPuzzle(size: Int, regions: List<List<Int>>, result: AnimalDokuSolveResult): Difficulty? {
    val difficulty = classifyAnimalDokuDifficulty(result) ?: return null
    return if (meetsAnimalDokuRegionShape(difficulty, size, regions)) difficulty else null
}
