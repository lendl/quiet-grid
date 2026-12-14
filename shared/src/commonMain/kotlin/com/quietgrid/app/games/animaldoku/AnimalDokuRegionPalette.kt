package com.quietgrid.app.games.animaldoku

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.quietgrid.app.ui.theme.LocalIsDarkTheme
import com.quietgrid.engine.animaldoku.assignRegionColors

val ANIMALDOKU_REGION_PALETTE_LIGHT = listOf(
    Color(0xFF56B4E9), Color(0xFF0072B2), Color(0xFF009E73), Color(0xFFCC79A7),
    Color(0xFFE69F00), Color(0xFF882255), Color(0xFF9C7A00), Color(0xFF999999), Color(0xFFD55E00),
    Color(0xFF4B0092),
    Color(0xFF882D17), Color(0xFFB2DF8A), Color(0xFFFCCDE5),
)

val ANIMALDOKU_REGION_PALETTE_DARK = listOf(
    Color(0xFFE69F00), Color(0xFF56B4E9), Color(0xFF009E73), Color(0xFFF0E442),
    Color(0xFF0072B2), Color(0xFFD55E00), Color(0xFFCC79A7), Color(0xFF999999), Color(0xFF882255),
    Color(0xFFB2DF8A),
    Color(0xFFDDDDDD), Color(0xFF882D17), Color(0xFF4B0092),
)

val ANIMALDOKU_FORBIDDEN_PAIRS_LIGHT: Set<Pair<Int, Int>> = setOf(
    6 to 8, 3 to 7, 2 to 7, 2 to 3, 4 to 8, 0 to 3, 4 to 6, 1 to 3, 2 to 5,
    0 to 1, 3 to 5,
    3 to 8, 1 to 2,
    3 to 12, 5 to 10,
)

val ANIMALDOKU_FORBIDDEN_PAIRS_DARK: Set<Pair<Int, Int>> = setOf(
    6 to 7, 2 to 7, 2 to 6, 0 to 3, 0 to 5, 1 to 6, 4 to 6, 2 to 8, 1 to 4, 6 to 8, 7 to 8, 4 to 8, 1 to 7,
    5 to 6, 2 to 4,
    7 to 10, 5 to 11, 8 to 11, 8 to 12,
)

private const val STANDARD_REGION_COLOR_COUNT = 10
private const val REGION_ALPHA_LIGHT = 0.85f
private const val REGION_ALPHA_DARK = 0.55f

fun animalDokuRegionColorIndices(regions: List<List<Int>>, isDarkTheme: Boolean): List<Int> {
    val palette = if (isDarkTheme) ANIMALDOKU_REGION_PALETTE_DARK else ANIMALDOKU_REGION_PALETTE_LIGHT
    val forbiddenPairs = if (isDarkTheme) ANIMALDOKU_FORBIDDEN_PAIRS_DARK else ANIMALDOKU_FORBIDDEN_PAIRS_LIGHT
    val regionCount = (regions.flatten().maxOrNull() ?: -1) + 1
    val paletteSize = regionCount.coerceIn(STANDARD_REGION_COLOR_COUNT, palette.size)
    return assignRegionColors(regions, paletteSize, forbiddenPairs)
}

@Composable
fun rememberAnimalDokuRegionColors(regions: List<List<Int>>): List<Color> {
    val isDarkTheme = LocalIsDarkTheme.current
    val palette = if (isDarkTheme) ANIMALDOKU_REGION_PALETTE_DARK else ANIMALDOKU_REGION_PALETTE_LIGHT
    val alpha = if (isDarkTheme) REGION_ALPHA_DARK else REGION_ALPHA_LIGHT
    val assignment = remember(regions, isDarkTheme) { animalDokuRegionColorIndices(regions, isDarkTheme) }
    return assignment.map { palette[it].copy(alpha = alpha) }
}
