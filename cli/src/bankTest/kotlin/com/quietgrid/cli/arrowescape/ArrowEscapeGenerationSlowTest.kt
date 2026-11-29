package com.quietgrid.cli.arrowescape

import com.quietgrid.engine.arrowescape.classifyArrowEscapeDifficulty
import com.quietgrid.engine.arrowescape.profileArrowEscapePuzzle
import com.quietgrid.engine.core.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.random.Random

class ArrowEscapeGenerationSlowTest {
    @Test
    fun `every tier generates at its largest board size and grades at that tier`() {
        Difficulty.entries.forEach { difficulty ->
            val size = arrowEscapeSizesForDifficulty(difficulty).last()
            val seed = size * 10 + difficulty.ordinal
            val generated = requireNotNull(generateArrowEscapePuzzle(size, size, difficulty, Random(seed))) {
                "seed $seed made no $difficulty ${size}x$size puzzle"
            }
            val profile = profileArrowEscapePuzzle(generated.pieces, size, size)
            assertEquals("$difficulty $size", difficulty, classifyArrowEscapeDifficulty(profile))
            assertEquals("$difficulty $size stored profile", generated.profile, profile)
        }
    }
}
