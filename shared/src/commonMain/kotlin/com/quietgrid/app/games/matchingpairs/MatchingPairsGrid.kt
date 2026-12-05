package com.quietgrid.app.games.matchingpairs

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.quietgrid.app.ui.components.rememberReduceMotion
import com.quietgrid.engine.matchingpairs.MatchingPairsFace
import com.quietgrid.engine.matchingpairs.MatchingPairsPlay
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.matchingpairs_card_face_down
import com.quietgrid.shared.resources.matchingpairs_card_face_up
import com.quietgrid.shared.resources.matchingpairs_card_matched
import org.jetbrains.compose.resources.stringResource

private val GAP = 6.dp
private const val FLIP_MS = 220
private const val MATCH_HOLD_MS = 450
private const val MATCH_FADE_MS = 260
private const val CORNER_SCALE = 0.14f
private const val CAMERA_DISTANCE = 12f

@Composable
fun MatchingPairsGrid(
    rows: Int,
    cols: Int,
    faces: List<MatchingPairsFace>,
    play: MatchingPairsPlay,
    onCardTap: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = rememberMatchingPairsPalette()
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val cardSize = min((maxWidth - GAP * (cols - 1)) / cols, (maxHeight - GAP * (rows - 1)) / rows)
        Column(verticalArrangement = Arrangement.spacedBy(GAP)) {
            repeat(rows) { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(GAP)) {
                    repeat(cols) { col ->
                        val position = row * cols + col
                        MatchingPairsCard(
                            number = position + 1,
                            face = faces[play.layout[position]],
                            faceUp = play.matched[position] || position in play.open,
                            matched = play.matched[position],
                            size = cardSize,
                            palette = palette,
                            onTap = { onCardTap(position) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchingPairsCard(
    number: Int,
    face: MatchingPairsFace,
    faceUp: Boolean,
    matched: Boolean,
    size: Dp,
    palette: MatchingPairsPalette,
    onTap: () -> Unit,
) {
    val reduceMotion = rememberReduceMotion()
    val rotation by animateFloatAsState(if (faceUp) 180f else 0f, tween(if (reduceMotion) 0 else FLIP_MS), label = "flip")
    val alpha by animateFloatAsState(
        if (matched) 0f else 1f,
        tween(
            durationMillis = if (reduceMotion) 0 else MATCH_FADE_MS,
            delayMillis = if (matched) FLIP_MS + MATCH_HOLD_MS else 0,
        ),
        label = "matched",
    )
    val shape = RoundedCornerShape(size * CORNER_SCALE)
    val showingFace = rotation > 90f
    val description = when {
        matched -> stringResource(Res.string.matchingpairs_card_matched, number)
        faceUp -> stringResource(Res.string.matchingpairs_card_face_up, number)
        else -> stringResource(Res.string.matchingpairs_card_face_down, number)
    }
    val cameraDistance = with(LocalDensity.current) { CAMERA_DISTANCE * density }
    Box(
        Modifier
            .size(size)
            .graphicsLayer {
                rotationY = rotation
                this.cameraDistance = cameraDistance
                this.alpha = alpha
            }
            .background(if (showingFace) palette.face else palette.back, shape)
            .clickable(enabled = !matched, onClick = onTap)
            .semantics { contentDescription = description },
    ) {
        if (showingFace) {
            MatchingPairsFaceContent(face, palette, Modifier.graphicsLayer { rotationY = 180f })
        } else {
            MatchingPairsCardBack(palette)
        }
    }
}
