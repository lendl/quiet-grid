package com.quietgrid.app.ui.yearreview

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser

private const val LOGO_SIZE = 72f
private const val LOGO_ORIGIN = 18f
private const val TILE_SIZE = 21.09f
private const val TILE_RADIUS = 5.34f
private const val SEVEN = "M39.27 46.75 43.21 38.71H38.71V37.01H45.34V38.71L41.52 46.75Z"
private const val STAR = "M65.95,36.14 L67.63,40.16 L71.97,40.51 L68.66,43.35 L69.67,47.59 L65.95,45.32 L62.23,47.59 L63.24,43.35 L59.93,40.51 L64.28,40.16 Z"
private const val LETTER = "M37.70 70.36 40.79 61.24H43.31L46.39 70.36H44.32L43.71 68.50H40.37L39.76 70.36ZM40.90 66.85H43.18L41.79 62.54H42.30Z"
private const val ARROW = "M60.47,64.83 H70.28 M67.43,61.35 L71.23,64.83 L67.43,68.31"
private val TILE_COLORS = listOf(Color.White, Color(0xFFE6DDFB))
private val GOLD_COLORS = listOf(Color(0xFFFFD978), Color(0xFFFFA83C))
private val GLYPH = Color(0xFF6A2BE0)
private val TILE_SHADE = Color(0xFF1A0550)

@Composable
fun QuietGridLogo(modifier: Modifier = Modifier) {
    val glyphs = remember { listOf(SEVEN, STAR, LETTER, ARROW).map { PathParser().parsePathString(it).toPath() } }
    Canvas(modifier) {
        scale(size.minDimension / LOGO_SIZE, pivot = Offset.Zero) {
            drawRoundRect(
                Brush.linearGradient(listOf(Color(0xFF8A4BFF), Color(0xFF4A12B8)), Offset.Zero, Offset(LOGO_SIZE, LOGO_SIZE)),
                size = Size(LOGO_SIZE, LOGO_SIZE),
                cornerRadius = CornerRadius(17f),
            )
            drawRoundRect(Color.White.copy(alpha = 0.28f), size = Size(LOGO_SIZE, LOGO_SIZE), cornerRadius = CornerRadius(17f), style = Stroke(2f))
            translate(-LOGO_ORIGIN, -LOGO_ORIGIN) { drawLogoTiles(glyphs) }
        }
    }
}

private fun DrawScope.drawLogoTiles(glyphs: List<Path>) {
    drawLogoTile(31.5f, 31.5f, TILE_COLORS)
    drawPath(glyphs[0], GLYPH)
    drawLogoTile(55.41f, 31.5f, TILE_COLORS)
    drawPath(glyphs[1], GLYPH)
    drawLogoTile(31.5f, 55.41f, TILE_COLORS)
    drawPath(glyphs[2], GLYPH)
    rotate(10f, Offset(66.8f, 64.83f)) {
        drawLogoTile(56.25f, 54.28f, GOLD_COLORS)
        drawPath(glyphs[3], Color(0xFF3A1590), style = Stroke(2.28f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

private fun DrawScope.drawLogoTile(x: Float, y: Float, colors: List<Color>) {
    val tile = Size(TILE_SIZE, TILE_SIZE)
    drawRoundRect(TILE_SHADE.copy(alpha = 0.25f), Offset(x, y + 1.2f), tile, CornerRadius(TILE_RADIUS))
    drawRoundRect(Brush.verticalGradient(colors, y, y + TILE_SIZE), Offset(x, y), tile, CornerRadius(TILE_RADIUS))
}
