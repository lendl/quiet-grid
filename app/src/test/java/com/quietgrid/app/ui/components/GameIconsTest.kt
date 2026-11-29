package com.quietgrid.app.ui.components

import androidx.compose.ui.graphics.Color
import com.quietgrid.app.core.GameId
import com.quietgrid.app.games.GameRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameIconsTest {

    @Test
    fun `every game has a glyph`() {
        GameId.entries.forEach { id ->
            assertTrue("$id glyph", GameRegistry.of(id).iconGlyph.isNotEmpty())
        }
    }

    @Test
    fun `word guess shows guessed letters in its rows`() {
        val letters = GameRegistry.of(GameId.WORDGUESS).iconGlyph.filterIsInstance<GlyphText>()
        assertEquals("CATCAR", letters.joinToString("") { it.text })
        assertTrue(letters.all { it.size >= 5f })
    }

    @Test
    fun `pencil glyph colors stay grayscale`() {
        val tile = Color(0xFFE0E0E0)
        val ink = Color(0xFF1A1A1A)
        GlyphPaint.entries.forEach { paint ->
            val color = glyphPaintColor(paint, tile = tile, ink = ink, isPencilTheme = true)
            assertTrue("$paint $color", color.red == color.green && color.green == color.blue)
        }
    }

    @Test
    fun `cutout shapes take the tile color so the glyph reads as a hole`() {
        val tile = Color(0xFFC25E3C)
        assertEquals(tile, glyphPaintColor(GlyphPaint.CUTOUT, tile = tile, ink = Color.White, isPencilTheme = false))
    }
}
