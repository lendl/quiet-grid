// app/src/main/java/com/quietgrid/app/games/animaldoku/AnimalDokuGrid.kt
package com.quietgrid.app.games.animaldoku

import kotlin.time.Clock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.quietgrid.app.ui.theme.LocalIsPencilTheme
import kotlinx.coroutines.delay
import kotlin.math.floor
import kotlin.math.roundToInt

private const val DOUBLE_TAP_WINDOW_MS = 300L
private const val HINT_GHOST_ALPHA = 0.5f

private fun offsetToCell(offset: Offset, cellSizePx: Float, size: Int): Pair<Int, Int>? {
    val col = floor(offset.x / cellSizePx).toInt()
    val row = floor(offset.y / cellSizePx).toInt()
    if (row !in 0 until size || col !in 0 until size) return null
    return row to col
}

@Composable
fun AnimalDokuGrid(
    size: Int,
    regions: List<List<Int>>,
    cells: List<List<AnimalDokuCellState>>,
    onCellTap: (Int, Int) -> Unit,
    onCellDrag: (markAll: Boolean, visited: List<Pair<Int, Int>>) -> Unit,
    onCellDoubleTap: (Int, Int) -> Unit,
    hintHighlight: AnimalDokuHintHighlight? = null,
    emojiPalette: List<String> = ANIMAL_EMOJI_PALETTE,
) {
    val isPencilTheme = LocalIsPencilTheme.current
    val regionColors = rememberAnimalDokuRegionColors(regions)

    BoxWithConstraints(contentAlignment = Alignment.Center) {
        val cellSize = min(maxWidth / size, maxHeight / size)
        val cellSizePx = with(LocalDensity.current) { cellSize.toPx() }

        var lastTapCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
        var lastTapTimeMs by remember { mutableStateOf(0L) }
        val currentCells by rememberUpdatedState(cells)
        val borderColor = MaterialTheme.colorScheme.outline
        val thinBorderStrokeWidth = 1.dp
        val thickBorderStrokeWidth = 5.dp
        val hintScrimColor = if (isPencilTheme) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surface
        val hintContextAlpha = if (isPencilTheme) 0.08f else 0.35f
        val hintDimmedAlpha = if (isPencilTheme) 0.18f else 0.65f

        Box(
            Modifier
                .size(cellSize * size, cellSize * size)
                .pointerInput(size, cellSizePx) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val pointerId = down.id
                        val startCell = offsetToCell(down.position, cellSizePx, size)
                        val startCellState = startCell?.let { (r, c) -> currentCells[r][c] }
                        val startCellDraggable = startCellState == AnimalDokuCellState.EMPTY || startCellState == AnimalDokuCellState.MARKED
                        val markAll = startCellState == AnimalDokuCellState.EMPTY
                        val visited = linkedSetOf<Pair<Int, Int>>()
                        startCell?.let { visited.add(it) }

                        while (true) {
                            val event = awaitPointerEvent()
                            val change: PointerInputChange = event.changes.firstOrNull { it.id == pointerId } ?: break
                            if (!change.pressed) {
                                change.consume()
                                break
                            }
                            val cell = offsetToCell(change.position, cellSizePx, size)
                            if (cell != null && startCell != null && startCellDraggable && visited.add(cell) && visited.size > 1) {
                                onCellDrag(markAll, visited.toList())
                            }
                            change.consume()
                        }

                        if (startCell == null) return@awaitEachGesture

                        if (visited.size <= 1) {
                            val now = Clock.System.now().toEpochMilliseconds()
                            if (lastTapCell == startCell && now - lastTapTimeMs < DOUBLE_TAP_WINDOW_MS) {
                                lastTapCell = null
                                onCellDoubleTap(startCell.first, startCell.second)
                            } else {
                                lastTapCell = startCell
                                lastTapTimeMs = now
                                onCellTap(startCell.first, startCell.second)
                            }
                        }
                    }
                }
                .drawWithContent {
                    drawContent()
                    if (hintHighlight != null) {
                        drawHintScrim(hintHighlight, size, cellSizePx, hintScrimColor, hintContextAlpha, hintDimmedAlpha)
                    }
                    if (isPencilTheme) {
                        for (row in 0 until size) {
                            for (col in 0 until size) {
                                val region = regions[row][col]
                                val x = cellSizePx * col
                                val y = cellSizePx * row
                                if (col < size - 1) {
                                    drawLine(borderColor, Offset(x + cellSizePx, y), Offset(x + cellSizePx, y + cellSizePx), strokeWidth = thinBorderStrokeWidth.toPx())
                                }
                                if (row < size - 1) {
                                    drawLine(borderColor, Offset(x, y + cellSizePx), Offset(x + cellSizePx, y + cellSizePx), strokeWidth = thinBorderStrokeWidth.toPx())
                                }

                                val rightRegionDifferent = col < size - 1 && regions[row][col + 1] != region
                                val bottomRegionDifferent = row < size - 1 && regions[row + 1][col] != region
                                if (rightRegionDifferent) {
                                    drawLine(borderColor, Offset(x + cellSizePx, y), Offset(x + cellSizePx, y + cellSizePx), strokeWidth = thickBorderStrokeWidth.toPx())
                                }
                                if (bottomRegionDifferent) {
                                    drawLine(borderColor, Offset(x, y + cellSizePx), Offset(x + cellSizePx, y + cellSizePx), strokeWidth = thickBorderStrokeWidth.toPx())
                                }
                            }
                        }
                    }
                },
        ) {
            for (row in 0 until size) {
                for (col in 0 until size) {
                    val region = regions[row][col]
                    val cellState = cells[row][col]
                    val backgroundColor = if (isPencilTheme) MaterialTheme.colorScheme.surface else regionColors[region]

                    AnimalDokuAnimatedCell(
                        cellState = cellState,
                        region = region,
                        cellSize = cellSize,
                        backgroundColor = backgroundColor,
                        isPencilTheme = isPencilTheme,
                        emojiPalette = emojiPalette,
                        modifier = Modifier.offset(x = cellSize * col, y = cellSize * row),
                    )
                    if (hintHighlight != null && cellState == AnimalDokuCellState.EMPTY) {
                        val cellModifier = Modifier.offset(x = cellSize * col, y = cellSize * row).size(cellSize)
                        val ghostModifier = cellModifier.alpha(HINT_GHOST_ALPHA)
                        val animalIndex = hintHighlight.animalCells.indexOf(row to col)
                        if (row to col in hintHighlight.crossCells) {
                            Box(ghostModifier, contentAlignment = Alignment.Center) {
                                AnimalDokuXMark(cellSize, locked = false, isPencilTheme = isPencilTheme)
                            }
                        } else if (animalIndex >= 0) {
                            Box(ghostModifier, contentAlignment = Alignment.Center) {
                                AnimalDokuAnimalIcon(
                                    pose = AnimalDokuAnimalPose.FRONT_FACING,
                                    region = region,
                                    modifier = Modifier.size(cellSize * 0.7f),
                                    palette = emojiPalette,
                                )
                            }
                            if (hintHighlight.numberedAnimals) {
                                Box(cellModifier.padding(3.dp), contentAlignment = Alignment.BottomEnd) {
                                    AnimalDokuGhostOrderBadge(animalIndex + 1, cellSize)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawHintScrim(highlight: AnimalDokuHintHighlight, gridSize: Int, cellSizePx: Float, color: Color, contextAlpha: Float, dimmedAlpha: Float) {
    for (row in 0 until gridSize) {
        for (col in 0 until gridSize) {
            val alpha = when (highlight.toneOf(row to col)) {
                AnimalDokuHintTone.FOCUS -> continue
                AnimalDokuHintTone.CONTEXT -> contextAlpha
                AnimalDokuHintTone.DIMMED -> dimmedAlpha
            }
            val left = (cellSizePx * col).roundToInt().toFloat()
            val top = (cellSizePx * row).roundToInt().toFloat()
            val right = (cellSizePx * (col + 1)).roundToInt().toFloat()
            val bottom = (cellSizePx * (row + 1)).roundToInt().toFloat()
            drawRect(color.copy(alpha = alpha), Offset(left, top), Size(right - left, bottom - top))
        }
    }
}

@Composable
private fun AnimalDokuAnimatedCell(
    cellState: AnimalDokuCellState,
    region: Int,
    cellSize: Dp,
    backgroundColor: Color,
    isPencilTheme: Boolean,
    emojiPalette: List<String>,
    modifier: Modifier = Modifier,
) {
    val squish = remember { Animatable(1f) }
    var previousState by remember { mutableStateOf<AnimalDokuCellState?>(null) }
    LaunchedEffect(cellState) {
        if (previousState != null && previousState != cellState) {
            squish.snapTo(1f)
            squish.animateTo(
                targetValue = 1f,
                animationSpec = keyframes {
                    durationMillis = 220
                    1f at 0
                    0.88f at 70
                    1.05f at 140
                    1f at 220
                },
            )
        }
        previousState = cellState
    }

    Box(
        modifier
            .size(cellSize)
            .graphicsLayer(scaleX = squish.value, scaleY = squish.value)
            .padding(1.5.dp)
            .clip(RoundedCornerShape(percent = 22))
            .background(backgroundColor),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = cellState,
            transitionSpec = {
                when {
                    initialState == AnimalDokuCellState.EMPTY && targetState == AnimalDokuCellState.MARKED ->
                        (scaleIn(initialScale = 0.3f, animationSpec = tween(180)) + fadeIn(tween(180))) togetherWith
                            (scaleOut(targetScale = 0.3f, animationSpec = tween(100)) + fadeOut(tween(100)))
                    initialState == AnimalDokuCellState.MARKED && targetState == AnimalDokuCellState.EMPTY ->
                        fadeIn(tween(1)) togetherWith
                            (scaleOut(targetScale = 0.3f, animationSpec = tween(180)) + fadeOut(tween(180)))
                    targetState == AnimalDokuCellState.LOCKED_WRONG ->
                        (
                            scaleIn(
                                initialScale = 0.4f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                            ) + fadeIn(tween(120))
                            ) togetherWith fadeOut(tween(100))
                    else -> fadeIn(tween(150)) togetherWith fadeOut(tween(150))
                }
            },
            label = "animaldoku-cell-content",
        ) { state ->
            when (state) {
                AnimalDokuCellState.EMPTY -> Unit
                AnimalDokuCellState.MARKED -> AnimalDokuXMark(cellSize, locked = false, isPencilTheme = isPencilTheme)
                AnimalDokuCellState.LOCKED_WRONG -> AnimalDokuXMark(cellSize, locked = true, isPencilTheme = isPencilTheme)
                AnimalDokuCellState.LOCKED_CORRECT -> AnimalDokuCorrectReveal(region, cellSize, emojiPalette)
            }
        }
    }
}

@Composable
private fun AnimalDokuCorrectReveal(region: Int, cellSize: Dp, emojiPalette: List<String>) {
    var settled by remember { mutableStateOf(false) }
    val scale = remember { Animatable(0.7f) }
    LaunchedEffect(Unit) {
        delay(110)
        settled = true
        scale.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
    }
    AnimalDokuAnimalIcon(
        pose = if (settled) AnimalDokuAnimalPose.FRONT_FACING else AnimalDokuAnimalPose.PEEKING,
        region = region,
        modifier = Modifier.size(cellSize * 0.7f).graphicsLayer(scaleX = scale.value, scaleY = scale.value),
        palette = emojiPalette,
    )
}

@Composable
private fun AnimalDokuGhostOrderBadge(number: Int, cellSize: Dp) {
    val badgeSize = cellSize * 0.34f
    val fontSize = with(LocalDensity.current) { (badgeSize * 0.62f).toSp() }
    Box(
        Modifier
            .size(badgeSize)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            number.toString(),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            lineHeight = fontSize,
        )
    }
}

@Composable
private fun AnimalDokuXMark(cellSize: androidx.compose.ui.unit.Dp, locked: Boolean, isPencilTheme: Boolean) {
    val color = when {
        isPencilTheme -> Color.Black
        locked -> Color(0xFFD9534F)
        else -> Color.White
    }
    Icon(
        imageVector = Icons.Filled.Close,
        contentDescription = null,
        tint = color,
        modifier = Modifier.size(cellSize * 0.75f),
    )
}
