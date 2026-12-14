package com.quietgrid.app.games.animaldoku

import com.quietgrid.engine.animaldoku.ANIMALDOKU_SIZES_BY_DIFFICULTY
import com.quietgrid.engine.starbattle.STARBATTLE_SIZES_BY_GRADE
import com.quietgrid.engine.starbattle.STARBATTLE_THREE_STAR_SIZE
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

class AnimalDokuRegionPaletteTest {

    @Test
    fun `every region of the largest animal doku or two-star grid gets its own color and animal`() {
        val largestGrid = (ANIMALDOKU_SIZES_BY_DIFFICULTY.values.flatten() + STARBATTLE_SIZES_BY_GRADE.values.flatten()).max()
        assertTrue(ANIMALDOKU_REGION_PALETTE_LIGHT.size >= largestGrid)
        assertTrue(ANIMALDOKU_REGION_PALETTE_DARK.size >= largestGrid)
        assertTrue(ANIMAL_EMOJI_PALETTE.size >= largestGrid)
    }

    @Test
    fun `a thirteen-region three-star board gets thirteen different colors in both themes`() {
        val regions = List(STARBATTLE_THREE_STAR_SIZE) { row -> List(STARBATTLE_THREE_STAR_SIZE) { row } }

        assertEquals(STARBATTLE_THREE_STAR_SIZE, animalDokuRegionColorIndices(regions, isDarkTheme = false).toSet().size)
        assertEquals(STARBATTLE_THREE_STAR_SIZE, animalDokuRegionColorIndices(regions, isDarkTheme = true).toSet().size)
    }

    @Test
    fun `forbidden pairs are ordered and point inside their palette`() {
        listOf(
            ANIMALDOKU_FORBIDDEN_PAIRS_LIGHT to ANIMALDOKU_REGION_PALETTE_LIGHT.size,
            ANIMALDOKU_FORBIDDEN_PAIRS_DARK to ANIMALDOKU_REGION_PALETTE_DARK.size,
        ).forEach { (pairs, size) ->
            assertTrue(pairs.isNotEmpty())
            pairs.forEach { (a, b) -> assertTrue(a < b && b < size, "$a-$b") }
        }
    }
}
