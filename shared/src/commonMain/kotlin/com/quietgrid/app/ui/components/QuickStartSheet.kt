package com.quietgrid.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.quietgrid.app.platform.PlatformBackHandler
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.common_back
import com.quietgrid.shared.resources.common_close
import com.quietgrid.shared.resources.how_to_play_quick_play
import com.quietgrid.shared.resources.quick_start_next
import com.quietgrid.shared.resources.quick_start_step_of
import com.quietgrid.shared.resources.quick_start_title
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs

val QUICK_RULE_PICTURE_HEIGHT = 40.dp

data class QuickRule(
    val titleRes: StringResource,
    val visual: @Composable () -> Unit,
)

data class QuickStep(
    val titleRes: StringResource,
    val bodyRes: StringResource,
    val visual: @Composable () -> Unit,
)

data class QuickStartContent(
    val goalRes: StringResource,
    val bulletRes: List<StringResource>,
    val hookRes: StringResource,
    val rules: List<QuickRule> = emptyList(),
    val steps: List<QuickStep>,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickStartSheet(content: QuickStartContent, onDismiss: () -> Unit, onQuickPlay: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        BoxWithConstraints {
            val pictureHeight = if (maxHeight < COMPACT_SHEET_HEIGHT) COMPACT_STEP_PICTURE_HEIGHT else STEP_PICTURE_HEIGHT
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
                Box(Modifier.fillMaxWidth()) {
                    Text(
                        stringResource(Res.string.quick_start_title),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.align(Alignment.CenterStart),
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.TopEnd)) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(Res.string.common_close))
                    }
                }
                QuickStartStepper(content.steps, pictureHeight, onQuickPlay, Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
private fun QuickStartStepper(steps: List<QuickStep>, pictureHeight: Dp, onQuickPlay: () -> Unit, modifier: Modifier = Modifier) {
    val pagerState = rememberPagerState(pageCount = { steps.size })
    val coroutineScope = rememberCoroutineScope()
    val reduceMotion = rememberReduceMotion()
    val goToPage: (Int) -> Unit = { page ->
        coroutineScope.launch {
            if (reduceMotion) pagerState.scrollToPage(page) else pagerState.animateScrollToPage(page)
        }
    }
    val page = pagerState.currentPage
    PlatformBackHandler(enabled = page > 0) { goToPage(pagerState.currentPage - 1) }

    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        TallestPageLayout(
            sizers = {
                steps.forEach { step ->
                    Box(Modifier.clearAndSetSemantics {}) { QuickStepPage(step, pictureHeight, stepLabel = "") }
                }
            },
            pager = {
                HorizontalPager(
                    state = pagerState,
                    pageSpacing = 24.dp,
                    verticalAlignment = Alignment.Top,
                ) { index ->
                    QuickStepPage(
                        step = steps[index],
                        pictureHeight = pictureHeight,
                        stepLabel = stringResource(Res.string.quick_start_step_of, index + 1, steps.size),
                    )
                }
            },
        )
        if (steps.size > 1) {
            StepDots(pagerState, steps.size, Modifier.padding(top = 20.dp))
        }
        Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).padding(end = 8.dp), contentAlignment = Alignment.CenterEnd) {
                if (page > 0) {
                    TextButton(onClick = { goToPage(pagerState.currentPage - 1) }) {
                        Text(stringResource(Res.string.common_back))
                    }
                }
            }
            if (page < steps.lastIndex) {
                OutlinedGlowButton(onClick = { goToPage(pagerState.currentPage + 1) }) {
                    Text(stringResource(Res.string.quick_start_next), fontWeight = FontWeight.Bold)
                }
            } else {
                OutlinedGlowButton(onClick = onQuickPlay) {
                    Text(stringResource(Res.string.how_to_play_quick_play), fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun QuickStepPage(step: QuickStep, pictureHeight: Dp, stepLabel: String, modifier: Modifier = Modifier) {
    val title = stringResource(step.titleRes)
    val body = stringResource(step.bodyRes)
    Column(
        modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = "$stepLabel. $title. $body" },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        QuickStepPicture(step.visual, Modifier.height(pictureHeight))
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp),
        )
        Text(
            body,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@Composable
private fun QuickStepPicture(visual: @Composable () -> Unit, modifier: Modifier = Modifier) {
    Layout(content = visual, modifier = modifier.fillMaxWidth()) { measurables, constraints ->
        val ruleHeight = QUICK_RULE_PICTURE_HEIGHT.roundToPx()
        val placeables = measurables.map { it.measure(Constraints(maxHeight = ruleHeight)) }
        val widest = placeables.maxOfOrNull { it.width } ?: 0
        val heightScale = constraints.maxHeight.toFloat() / ruleHeight
        val scale = if (widest > 0) minOf(heightScale, constraints.maxWidth.toFloat() / widest) else heightScale
        layout(constraints.maxWidth, constraints.maxHeight) {
            placeables.forEach { placeable ->
                placeable.placeWithLayer(
                    x = (constraints.maxWidth - placeable.width) / 2,
                    y = (constraints.maxHeight - placeable.height) / 2,
                ) {
                    scaleX = scale
                    scaleY = scale
                }
            }
        }
    }
}

@Composable
private fun TallestPageLayout(sizers: @Composable () -> Unit, pager: @Composable () -> Unit, modifier: Modifier = Modifier) {
    Layout(contents = listOf(sizers, pager), modifier = modifier) { (sizerMeasurables, pagerMeasurables), constraints ->
        val width = constraints.maxWidth
        val pageConstraints = Constraints(minWidth = width, maxWidth = width)
        val height = sizerMeasurables.maxOfOrNull { it.measure(pageConstraints).height } ?: 0
        val pagerPlaceables = pagerMeasurables.map { it.measure(Constraints.fixed(width, height)) }
        layout(width, height) {
            pagerPlaceables.forEach { it.place(0, 0) }
        }
    }
}

@Composable
private fun StepDots(pagerState: PagerState, count: Int, modifier: Modifier = Modifier) {
    val selectedColor = MaterialTheme.colorScheme.primary
    val idleColor = MaterialTheme.colorScheme.outlineVariant
    val position = pagerState.currentPage + pagerState.currentPageOffsetFraction
    Row(modifier.clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(count) { index ->
            val closeness = (1f - abs(position - index)).coerceIn(0f, 1f)
            Box(
                Modifier
                    .size(width = lerp(STEP_DOT_SIZE, STEP_DOT_SELECTED_WIDTH, closeness), height = STEP_DOT_SIZE)
                    .background(lerp(idleColor, selectedColor, closeness), CircleShape),
            )
        }
    }
}

private val STEP_PICTURE_HEIGHT = 120.dp
private val COMPACT_STEP_PICTURE_HEIGHT = 72.dp
private val COMPACT_SHEET_HEIGHT = 480.dp
private val STEP_DOT_SIZE = 8.dp
private val STEP_DOT_SELECTED_WIDTH = 20.dp
