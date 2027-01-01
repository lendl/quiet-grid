package com.quietgrid.app.ui.yearreview

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.quietgrid.app.core.yearreview.YearPage
import com.quietgrid.app.ui.theme.LocalIsPencilTheme

data class BookPaper(val paper: Color, val back: Color, val ink: Color, val soft: Color, val shine: Float)

private val LIGHT_INK = Color(0xFF2A1468)
private val LIGHT_SOFT = Color(0xFF57498A)
private val DARK_INK = Color(0xFFF3EDFF)
private val DARK_SOFT = Color(0xFFB9ADD8)
private val PENCIL_INK = Color(0xFF1A1A1A)
private val PENCIL_SOFT = Color(0xFF4D4D4D)

private fun light(paper: Long, back: Long) = BookPaper(Color(paper), Color(back), LIGHT_INK, LIGHT_SOFT, shine = 0.55f)

private fun dark(paper: Long, back: Long) = BookPaper(Color(paper), Color(back), DARK_INK, DARK_SOFT, shine = 0.13f)

private class PaperPair(val light: BookPaper, val dark: BookPaper)

private val SOLVED_PAPER = PaperPair(light(0xFFFFFFFF, 0xFFFAF8FF), dark(0xFF16131F, 0xFF221E2E))
private val SHARE_PAPER = PaperPair(light(0xFFFFDDB0, 0xFFFFF0DC), dark(0xFF241A3D, 0xFF33264F))

private fun paperPairOf(page: YearPage): PaperPair = when (page) {
    is YearPage.FavoriteGames -> PaperPair(light(0xFFFFF3D6, 0xFFFFFAEC), dark(0xFF231C10, 0xFF31291A))
    is YearPage.DailyPuzzles -> PaperPair(light(0xFFFFD9E8, 0xFFFFECF3), dark(0xFF2B1421, 0xFF3C2030))
    is YearPage.GotFaster -> PaperPair(light(0xFFEAE2FF, 0xFFF5F0FF), dark(0xFF1D1635, 0xFF2A2149))
    is YearPage.ToughestWin -> PaperPair(light(0xFFDDF1FF, 0xFFEEF8FF), dark(0xFF10202C, 0xFF1B2F3E))
    is YearPage.StubbornPuzzle -> PaperPair(light(0xFFEDF3CF, 0xFFF7FAE8), dark(0xFF1F2512, 0xFF2E3620))
    is YearPage.FavoriteMoment -> PaperPair(light(0xFFFFE1CC, 0xFFFFF1E6), dark(0xFF2A1A11, 0xFF3A271C))
    is YearPage.BusiestDay -> PaperPair(light(0xFFD8EEF5, 0xFFECF7FA), dark(0xFF12252B, 0xFF1E343B))
    is YearPage.BestRun -> PaperPair(light(0xFFFFE7A8, 0xFFFFF4D6), dark(0xFF2A2110, 0xFF3A2F1A))
    is YearPage.Earned -> PaperPair(light(0xFFBDF0DC, 0xFFDDF7ED), dark(0xFF10261F, 0xFF1B382F))
}

private val COVER_LIGHT = BookPaper(Color(0xFF5B35D5), Color(0xFF8467E0), Color.White, Color(0xFFEDE6FF), shine = 0.4f)
private val COVER_DARK = BookPaper(Color(0xFF2A1668), Color(0xFF3B2385), Color.White, Color(0xFFEDE6FF), shine = 0.13f)
private val COVER_PENCIL = BookPaper(Color(0xFF3A3A3A), Color(0xFF6B6B6B), Color.White, Color(0xFFE6E6E6), shine = 0.3f)
private val PENCIL_PAPER = BookPaper(Color(0xFFFFFFFF), Color(0xFFF0F0F0), PENCIL_INK, PENCIL_SOFT, shine = 0.55f)

@Composable
fun isBookDark(): Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f

@Composable
fun deskColor(): Color = when {
    LocalIsPencilTheme.current -> Color(0xFFBDBDBD)
    isBookDark() -> Color(0xFF0D0A16)
    else -> Color(0xFF2A2140)
}

@Composable
fun coverPaper(): BookPaper = when {
    LocalIsPencilTheme.current -> COVER_PENCIL
    isBookDark() -> COVER_DARK
    else -> COVER_LIGHT
}

@Composable
fun solvedPaper(): BookPaper = themed(SOLVED_PAPER)

@Composable
fun sharePaper(): BookPaper = themed(SHARE_PAPER)

@Composable
fun paperOf(page: YearPage): BookPaper = themed(paperPairOf(page))

@Composable
private fun themed(pair: PaperPair): BookPaper = when {
    LocalIsPencilTheme.current -> PENCIL_PAPER
    isBookDark() -> pair.dark
    else -> pair.light
}
