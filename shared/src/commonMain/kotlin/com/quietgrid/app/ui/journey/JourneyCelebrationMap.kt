package com.quietgrid.app.ui.journey

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.quietgrid.app.core.GameId
import com.quietgrid.app.ui.journey.map.JourneySceneCanvas
import com.quietgrid.app.ui.journey.map.journeySceneFor
import com.quietgrid.app.ui.journey.map.journeySceneSeed
import com.quietgrid.app.ui.journey.map.smoothRoadPath
import com.quietgrid.app.ui.theme.LocalResolvedTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val RAY_COUNT = 12

private const val STAR_SHARE = 0.55f

private const val STAR_INNER = 0.5f

private const val MIN_NUMBERED_RADIUS_DP = 9f

private const val NODE_SPACING_SHARE = 0.3f

private const val STOP_SPACING_SHARE = 0.42f

private const val LAST_STOP_SCALE = 1.3f

private const val HALO_SCALE = 1.55f

private const val HALO_ALPHA = 0.14f

private const val GLOW_ALPHA = 0.22f

private val LABEL_STAR_GAP = 4.dp

private val LABEL_STAR_RADIUS = 5.dp

private val LABEL_GAP = 11.dp

private val RAY_SHORT = 11.dp

private val RAY_LONG = 15.dp

private val RAY_INNER_GAP = 6.dp

private val RAY_WIDTH = 2.dp

private val RING_STROKE = 2.dp

private val GLOW_WIDTH = 11.dp

private val DOT_LIT_RADIUS = 3.6.dp

private val DOT_RADIUS = 3.dp

private val CHAPTER_NODE_RADIUS = 15.dp

private val STOP_RADIUS = 13.dp

@Composable
internal fun CelebrationMap(
    gameId: GameId,
    seedChapter: Int,
    nodes: List<CelebrationNode>,
    dotsBefore: List<Int>,
    accent: Color,
    onAccent: Color,
    rays: Boolean,
    timeline: CelebrationTimeline,
    elapsed: () -> Long,
    description: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val sceneKind = journeySceneFor(LocalResolvedTheme.current)
    val seed = remember(gameId, seedChapter) { journeySceneSeed(gameId.key, seedChapter) }
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
    BoxWithConstraints(modifier.clearAndSetSemantics { contentDescription = description }) {
        val mapWidth = maxWidth
        val mapHeight = maxHeight - MAP_TOP_ROOM
        val road = remember(nodes.size, dotsBefore, mapWidth, mapHeight) {
            celebrationRoad(nodes.size, mapWidth.value, mapHeight.value, dotsBefore)
        }
        val step = mapHeight.value / (nodes.size + 1)
        val radiusDp = if (dotsBefore.isEmpty()) {
            minOf(STOP_RADIUS.value, step * STOP_SPACING_SHARE)
        } else {
            minOf(CHAPTER_NODE_RADIUS.value, step * NODE_SPACING_SHARE)
        }
        JourneySceneCanvas(
            kind = sceneKind,
            layout = road.layout,
            doneCount = nodes.size,
            seed = seed,
            modifier = Modifier
                .padding(top = MAP_TOP_ROOM)
                .size(mapWidth, mapHeight),
        )
        Spacer(
            Modifier
                .fillMaxSize()
                .drawWithCache {
                    val glow = PathParser().parsePathString(smoothRoadPath(road.layout.full)).toPath()
                    val measure = PathMeasure().apply { setPath(glow, false) }
                    val lit = Path()
                    val radius = radiusDp.dp.toPx()
                    val lastRadius = radius * LAST_STOP_SCALE
                    val lastStar = polygonPath(starPolygon(Offset.Zero, lastRadius * STAR_SHARE, STAR_INNER))
                    val labelStar = polygonPath(starPolygon(Offset.Zero, LABEL_STAR_RADIUS.toPx(), STAR_INNER))
                    val numbers = nodes.map { node -> if (radiusDp >= MIN_NUMBERED_RADIUS_DP) textMeasurer.measure(node.label, labelStyle) else null }
                    val sides = nodes.map { node -> node.side?.let { textMeasurer.measure(it, labelStyle) } }
                    val glowStroke = Stroke(width = GLOW_WIDTH.value, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    onDrawBehind {
                        val t = elapsed()
                        translate(top = MAP_TOP_ROOM.toPx()) {
                            val progress = timeline.lightProgress(t)
                            if (progress > 0f) {
                                lit.reset()
                                measure.getSegment(0f, measure.length * progress, lit, true)
                                scale(density, pivot = Offset.Zero) { drawPath(lit, accent, alpha = GLOW_ALPHA, style = glowStroke) }
                            }
                            road.dots.forEach { dot ->
                                val center = Offset(dot.point.x * density, dot.point.y * density)
                                if (timeline.lit(t, dot.fraction)) {
                                    drawCircle(accent, DOT_LIT_RADIUS.toPx() * timeline.popScale(t, dot.fraction), center)
                                } else {
                                    drawCircle(colors.primaryContainer, DOT_RADIUS.toPx(), center)
                                }
                            }
                            road.layout.stops.forEachIndexed { index, point ->
                                val center = Offset(point.x * density, point.y * density)
                                val fraction = road.stopFractions[index]
                                val last = index == road.layout.stops.lastIndex
                                val nodeRadius = if (last) lastRadius else radius
                                val on = timeline.lit(t, fraction)
                                scale(timeline.popScale(t, fraction), pivot = center) {
                                    if (on) {
                                        drawCircle(accent, nodeRadius * HALO_SCALE, center, alpha = HALO_ALPHA)
                                        drawCircle(accent, nodeRadius, center)
                                    } else {
                                        drawCircle(colors.primaryContainer, nodeRadius, center)
                                    }
                                    val number = numbers[index]
                                    if (last && on) {
                                        translate(center.x, center.y) { drawPath(lastStar, onAccent) }
                                    } else if (number != null) {
                                        drawCentered(number, center, if (on) onAccent else colors.onPrimaryContainer)
                                    }
                                }
                                val side = sides[index]
                                if (side != null) {
                                    val reach = nodeRadius + LABEL_GAP.toPx() + if (last && rays) RAY_LONG.toPx() else 0f
                                    val tint = if (nodes[index].sideFull) accent else colors.onSurfaceVariant
                                    drawSideLabel(side, labelStar, center, reach, point.x >= road.layout.width / 2, tint)
                                }
                            }
                            val top = road.layout.stops.lastOrNull()
                            if (top != null) {
                                val center = Offset(top.x * density, top.y * density)
                                val ring = timeline.ring(t)
                                if (ring.alpha > 0f) {
                                    drawCircle(accent, lastRadius + ring.growthDp.dp.toPx(), center, alpha = ring.alpha, style = Stroke(RING_STROKE.toPx()))
                                }
                                val raysShown = timeline.rays(t)
                                if (rays && raysShown > 0f) drawRays(center, lastRadius, accent, raysShown)
                            }
                        }
                    }
                },
        )
    }
}

private fun DrawScope.drawCentered(text: TextLayoutResult, center: Offset, color: Color) {
    drawText(text, color = color, topLeft = center - Offset(text.size.width / 2f, text.size.height / 2f))
}

private fun DrawScope.drawSideLabel(text: TextLayoutResult, star: Path, center: Offset, reach: Float, toRight: Boolean, color: Color) {
    val starRadius = LABEL_STAR_RADIUS.toPx()
    val gap = LABEL_STAR_GAP.toPx()
    val textLeft = if (toRight) center.x + reach + 2 * starRadius + gap else center.x - reach - text.size.width
    val starX = if (toRight) center.x + reach + starRadius else textLeft - gap - starRadius
    translate(starX, center.y) { drawPath(star, color) }
    drawText(text, color = color, topLeft = Offset(textLeft, center.y - text.size.height / 2f))
}

private fun DrawScope.drawRays(center: Offset, radius: Float, color: Color, alpha: Float) {
    val inner = radius + RAY_INNER_GAP.toPx()
    repeat(RAY_COUNT) { k ->
        val angle = k * 2 * PI / RAY_COUNT
        val outer = radius + (if (k % 2 == 0) RAY_LONG else RAY_SHORT).toPx()
        val direction = Offset(cos(angle).toFloat(), sin(angle).toFloat())
        drawLine(color, center + direction * inner, center + direction * outer, RAY_WIDTH.toPx(), StrokeCap.Round, alpha = alpha)
    }
}
