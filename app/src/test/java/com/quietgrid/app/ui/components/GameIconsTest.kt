package com.quietgrid.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.quietgrid.app.core.GameId
import com.quietgrid.app.games.GameRegistry
import kotlin.test.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test

class GameIconsTest {

    @Test
    fun `every game has a glyph`() {
        GameId.entries.forEach { id ->
            assertTrue(GameRegistry.of(id).iconGlyph.isNotEmpty(), "$id glyph")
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
            assertTrue(color.red == color.green && color.green == color.blue, "$paint $color")
        }
    }

    @Test
    fun `cutout shapes take the tile color so the glyph reads as a hole`() {
        val tile = Color(0xFFC25E3C)
        assertEquals(tile, glyphPaintColor(GlyphPaint.CUTOUT, tile = tile, ink = Color.White, isPencilTheme = false))
    }

    @Test
    fun `word guess letters find the tile they sit on`() {
        val shapes = GameRegistry.of(GameId.WORDGUESS).iconGlyph
        val hosts = glyphHosts(shapes, emptyMap())
        val letterHosts = shapes.indices.filter { shapes[it] is GlyphText }.map { hosts[it] }
        assertEquals(
            listOf(GlyphPaint.NEUTRAL, GlyphPaint.ACCENT, GlyphPaint.EMPTY, GlyphPaint.ACCENT, GlyphPaint.ACCENT, GlyphPaint.EMPTY),
            letterHosts,
        )
    }

    @Test
    fun `guess by numbers digits find the circle they sit on`() {
        val shapes = GameRegistry.of(GameId.GUESSBYNUMBERS).iconGlyph
        val hosts = glyphHosts(shapes, emptyMap())
        val digitHosts = shapes.indices.filter { shapes[it] is GlyphText }.map { hosts[it] }
        assertEquals(listOf(GlyphPaint.ACCENT, GlyphPaint.NEUTRAL), digitHosts)
    }

    @Test
    fun `a letter on a yellow piece is drawn darker than the tile`() {
        val tile = Color(0xFF9C6B3A)
        val fill = playfulGlyphFill(GlyphPaint.CUTOUT, host = GlyphPaint.ACCENT, tile = tile)
        assertTrue(fill.top.luminance() < tile.luminance())
    }

    @Test
    fun `a mark on the bare tile stays white`() {
        val fill = playfulGlyphFill(GlyphPaint.MARK, host = GlyphPaint.EMPTY, tile = Color(0xFF9C6B3A))
        assertEquals(Color.White, fill.top)
    }
}
