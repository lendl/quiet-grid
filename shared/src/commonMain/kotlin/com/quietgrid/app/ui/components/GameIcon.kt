package com.quietgrid.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import com.quietgrid.app.core.GameId
import com.quietgrid.app.games.GameRegistry
import com.quietgrid.app.ui.theme.LocalIsPencilTheme
import com.quietgrid.app.ui.theme.rememberPlusJakartaSans

private const val GLYPH_UNITS = 24f
private const val GLYPH_FRACTION = 28f / 44f
const val CORNER_FRACTION = 12f / 44f
private val PENCIL_TILE_COLOR = Color(0xFFE0E0E0)
private val PENCIL_INK_COLOR = Color(0xFF1A1A1A)
private val TILE_INK_COLOR = Color.White
private val DEEP_INK = Color(0xFF120330)
private val SHADOW_INK = Color(0xFF1A0550)
private val RAISED_TOP = Color.White
private val RAISED_BOTTOM = Color(0xFFE6DDFB)
private val ACCENT_TOP = Color(0xFFFFD978)
private val ACCENT_BOTTOM = Color(0xFFFFA83C)
private val LINE_ACCENT_COLOR = Color(0xFFFFC857)
private const val TILE_LIGHT_MIX = 0.22f
private const val TILE_DEEP_MIX = 0.28f
private const val CUTOUT_DEEP_MIX = 0.55f
private const val ON_RAISED_DEEP_MIX = 0.35f
private val RAISED_SHADOWS = listOf(0.9f to 0.12f, 0.5f to 0.22f)

data class GlyphFill(val top: Color, val bottom: Color = top, val raised: Boolean = false)

fun gameIconTileBrush(tile: Color, isPencilTheme: Boolean, size: Size): Brush =
    if (isPencilTheme) {
        SolidColor(tile)
    } else {
        Brush.linearGradient(
            listOf(lerp(tile, Color.White, TILE_LIGHT_MIX), lerp(tile, DEEP_INK, TILE_DEEP_MIX)),
            start = Offset.Zero,
            end = Offset(size.width, size.height),
        )
    }

fun DrawScope.drawGameIconTile(tile: Color, isPencilTheme: Boolean) {
    drawRoundRect(gameIconTileBrush(tile, isPencilTheme, size), cornerRadius = CornerRadius(size.minDimension * CORNER_FRACTION))
}

fun playfulGlyphFill(paint: GlyphPaint, host: GlyphPaint?, tile: Color): GlyphFill {
    val onRaised = paint == GlyphPaint.MARK || paint == GlyphPaint.CUTOUT
    return when {
        onRaised && host == GlyphPaint.ACCENT -> GlyphFill(lerp(tile, DEEP_INK, CUTOUT_DEEP_MIX))
        onRaised && host == GlyphPaint.NEUTRAL -> GlyphFill(lerp(tile, DEEP_INK, ON_RAISED_DEEP_MIX))
        else -> when (paint) {
            GlyphPaint.ACCENT -> GlyphFill(ACCENT_TOP, ACCENT_BOTTOM, raised = true)
            GlyphPaint.NEUTRAL -> GlyphFill(RAISED_TOP, RAISED_BOTTOM, raised = true)
            GlyphPaint.LINE_ACCENT -> GlyphFill(LINE_ACCENT_COLOR, raised = true)
            GlyphPaint.MARK -> GlyphFill(Color.White)
            GlyphPaint.CUTOUT -> GlyphFill(lerp(tile, DEEP_INK, CUTOUT_DEEP_MIX))
            GlyphPaint.EMPTY -> GlyphFill(Color.White.copy(alpha = 0.2f))
            GlyphPaint.SMALL -> GlyphFill(Color.White.copy(alpha = 0.75f))
            GlyphPaint.LINE -> GlyphFill(Color.White.copy(alpha = 0.65f))
        }
    }
}

fun glyphHosts(shapes: List<GlyphShape>, paths: Map<GlyphPath, Path>): List<GlyphPaint?> =
    shapes.mapIndexed { index, shape ->
        val point = when (shape) {
            is GlyphRect -> null
            is GlyphText -> Offset(shape.x, shape.y)
            is GlyphOval -> Offset(shape.cx, shape.cy)
            is GlyphPath -> paths.getValue(shape).getBounds().center
        }
        point?.let { p ->
            shapes.subList(0, index).filterIsInstance<GlyphRect>()
                .lastOrNull { Rect(it.x, it.y, it.x + it.width, it.y + it.height).contains(p) }
                ?.paint
        }
    }

fun glyphPaintColor(paint: GlyphPaint, tile: Color, ink: Color, isPencilTheme: Boolean): Color {
    fun tint(alpha: Float, pencilAlpha: Float): Color = ink.copy(alpha = if (isPencilTheme) pencilAlpha else alpha).compositeOver(tile)
    return when (paint) {
        GlyphPaint.ACCENT, GlyphPaint.MARK, GlyphPaint.LINE_ACCENT -> ink
        GlyphPaint.CUTOUT -> tile
        GlyphPaint.NEUTRAL -> tint(0.42f, 0.3f)
        GlyphPaint.EMPTY -> tint(0.18f, 0.08f)
        GlyphPaint.SMALL, GlyphPaint.LINE -> tint(0.6f, 0.45f)
    }
}

fun flatGlyphColor(paint: GlyphPaint, flat: Color): Color? = when (paint) {
    GlyphPaint.CUTOUT -> null
    GlyphPaint.ACCENT, GlyphPaint.MARK, GlyphPaint.LINE_ACCENT -> flat
    GlyphPaint.NEUTRAL -> flat.copy(alpha = flat.alpha * 0.6f)
    GlyphPaint.SMALL, GlyphPaint.LINE -> flat.copy(alpha = flat.alpha * 0.8f)
    GlyphPaint.EMPTY -> flat.copy(alpha = flat.alpha * 0.3f)
}

fun gameIconTile(gameId: GameId, isPencilTheme: Boolean): Color? =
    if (isPencilTheme) PENCIL_TILE_COLOR else GameRegistry.of(gameId).iconHue

fun glyphPathsFor(gameId: GameId): Map<GlyphPath, Path> =
    GameRegistry.of(gameId).iconGlyph.filterIsInstance<GlyphPath>().associateWith { PathParser().parsePathString(it.pathData).toPath() }

@Composable
fun GameIcon(gameId: GameId, size: Dp, modifier: Modifier = Modifier) {
    val isPencilTheme = LocalIsPencilTheme.current
    val tile = gameIconTile(gameId, isPencilTheme) ?: MaterialTheme.colorScheme.primary
    val paths = remember(gameId) { glyphPathsFor(gameId) }
    val textMeasurer = rememberTextMeasurer()
    val fontFamily = rememberPlusJakartaSans()

    Canvas(modifier.size(size)) {
        drawGameIconTile(tile, isPencilTheme)
        drawGameGlyph(gameId, tile, isPencilTheme, textMeasurer, paths, fontFamily)
    }
}

fun DrawScope.drawGameGlyph(
    gameId: GameId,
    tile: Color,
    isPencilTheme: Boolean,
    textMeasurer: TextMeasurer,
    paths: Map<GlyphPath, Path>,
    fontFamily: FontFamily,
    flatColor: Color? = null,
) {
    val ink = if (isPencilTheme) PENCIL_INK_COLOR else TILE_INK_COLOR
    val glyphSize = size.minDimension * GLYPH_FRACTION
    val unit = glyphSize / GLYPH_UNITS
    val origin = Offset((size.width - glyphSize) / 2, (size.height - glyphSize) / 2)

    val shapes = GameRegistry.of(gameId).iconGlyph
    val playful = flatColor == null && !isPencilTheme
    val hosts = if (playful) glyphHosts(shapes, paths) else emptyList()

    shapes.forEachIndexed { index, shape ->
        val fill = when {
            flatColor != null -> GlyphFill(flatGlyphColor(shape.paint, flatColor) ?: return@forEachIndexed)
            playful -> playfulGlyphFill(shape.paint, hosts[index], tile)
            else -> GlyphFill(glyphPaintColor(shape.paint, tile, ink, isPencilTheme))
        }
        when (shape) {
            is GlyphText -> {
                val fontSize = (shape.size * unit).toSp()
                val layout = textMeasurer.measure(
                    shape.text,
                    TextStyle(
                        color = fill.top,
                        fontSize = fontSize,
                        lineHeight = fontSize,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (shape.letterSpacing * unit).toSp(),
                        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both),
                    ),
                )
                drawText(
                    layout,
                    topLeft = Offset(
                        origin.x + shape.x * unit - layout.size.width / 2f,
                        origin.y + shape.y * unit - layout.size.height / 2f,
                    ),
                )
            }
            else -> translate(origin.x, origin.y) {
                scale(unit, unit, pivot = Offset.Zero) {
                    if (fill.raised) {
                        RAISED_SHADOWS.forEach { (drop, alpha) ->
                            translate(0f, drop) { drawGlyphShape(shape, paths, SolidColor(SHADOW_INK.copy(alpha = alpha))) }
                        }
                    }
                    val bounds = glyphBounds(shape, paths)
                    val brush = if (fill.top == fill.bottom) SolidColor(fill.top) else Brush.verticalGradient(listOf(fill.top, fill.bottom), bounds.top, bounds.bottom)
                    drawGlyphShape(shape, paths, brush)
                }
            }
        }
    }
}

private fun glyphBounds(shape: GlyphShape, paths: Map<GlyphPath, Path>): Rect = when (shape) {
    is GlyphRect -> Rect(shape.x, shape.y, shape.x + shape.width, shape.y + shape.height)
    is GlyphOval -> Rect(shape.cx - shape.rx, shape.cy - shape.ry, shape.cx + shape.rx, shape.cy + shape.ry)
    is GlyphPath -> paths.getValue(shape).getBounds()
    is GlyphText -> Rect.Zero
}

private fun DrawScope.drawGlyphShape(shape: GlyphShape, paths: Map<GlyphPath, Path>, brush: Brush) {
    when (shape) {
        is GlyphRect -> drawRoundRect(
            brush = brush,
            topLeft = Offset(shape.x, shape.y),
            size = Size(shape.width, shape.height),
            cornerRadius = CornerRadius(shape.radius),
        )
        is GlyphOval -> drawOval(
            brush = brush,
            topLeft = Offset(shape.cx - shape.rx, shape.cy - shape.ry),
            size = Size(shape.rx * 2, shape.ry * 2),
        )
        is GlyphPath -> {
            val path = paths.getValue(shape)
            val strokeWidth = shape.strokeWidth
            if (strokeWidth != null) {
                drawPath(path, brush = brush, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
            } else {
                drawPath(path, brush = brush)
            }
        }
        is GlyphText -> Unit
    }
}
