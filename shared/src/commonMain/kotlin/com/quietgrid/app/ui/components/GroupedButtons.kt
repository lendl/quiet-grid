package com.quietgrid.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

data class GroupedButtonOption(
    val label: String,
    val icon: (@Composable () -> Unit)? = null,
    val enabled: Boolean = true,
    val testTag: String? = null,
)

data class GroupedButtonSpan(val start: Float, val end: Float)

private const val SELECTED_EXTRA_WEIGHT = 1.2f
private const val DISABLED_ALPHA = 0.38f
private const val STACKED_ICON_SCALE = 0.8f
private const val SELECTION_MOVE_MS = 200
private const val LABEL_FADE_START = 0.5f
private val TRACK_SHAPE = RoundedCornerShape(percent = 50)
private val TRACK_PADDING = 4.dp
private val OPTION_GAP = 4.dp
private val OPTION_PADDING = 6.dp
private val ICON_LABEL_GAP = 8.dp
private val FALLBACK_HEIGHT = 40.dp

fun groupedButtonCloseness(index: Int, position: Float): Float = (1f - abs(index - position)).coerceIn(0f, 1f)

fun groupedButtonSpans(width: Float, gap: Float, count: Int, expandSelected: Boolean, position: Float): List<GroupedButtonSpan> {
    val weights = List(count) { index -> 1f + if (expandSelected) SELECTED_EXTRA_WEIGHT * groupedButtonCloseness(index, position) else 0f }
    val unit = (width - gap * (count - 1)).coerceAtLeast(0f) / weights.sum()
    var start = 0f
    return weights.map { weight ->
        val span = GroupedButtonSpan(start, start + weight * unit)
        start = span.end + gap
        span
    }
}

fun groupedButtonIndicator(spans: List<GroupedButtonSpan>, position: Float): GroupedButtonSpan {
    val clamped = position.coerceIn(0f, (spans.size - 1).toFloat())
    val from = floor(clamped).toInt()
    val to = minOf(from + 1, spans.lastIndex)
    val fraction = clamped - from
    fun mix(a: Float, b: Float) = a + (b - a) * fraction
    return GroupedButtonSpan(mix(spans[from].start, spans[to].start), mix(spans[from].end, spans[to].end))
}

@Composable
fun GroupedButtons(
    options: List<GroupedButtonOption>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    expandSelected: Boolean = false,
    selectionPosition: (() -> Float)? = null,
    iconSize: Dp = 20.dp,
    role: Role = Role.RadioButton,
) {
    val reduceMotion = rememberReduceMotion()
    val animatedPosition by animateFloatAsState(
        selectedIndex.toFloat(),
        if (reduceMotion) snap() else tween(SELECTION_MOVE_MS),
        label = "groupedButtonsSelection",
    )
    val position: () -> Float = selectionPosition ?: { animatedPosition }
    val indicatorColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val density = LocalDensity.current
    val gapPx = with(density) { OPTION_GAP.toPx() }
    val measurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelLarge

    BoxWithConstraints(
        modifier
            .clip(TRACK_SHAPE)
            .background(MaterialTheme.colorScheme.surface)
            .padding(TRACK_PADDING)
            .selectableGroup(),
    ) {
        val optionWidth = (maxWidth - OPTION_GAP * (options.size - 1)) / options.size - OPTION_PADDING * 2
        val stacked = !expandSelected && options.any { option ->
            option.icon != null &&
                with(density) { measurer.measure(option.label, labelStyle, maxLines = 1).size.width.toDp() } + iconSize + ICON_LABEL_GAP > optionWidth
        }
        Layout(
            modifier = Modifier.fillMaxSize().drawBehind {
                val indicator = groupedButtonIndicator(groupedButtonSpans(size.width, gapPx, options.size, expandSelected, position()), position())
                drawRoundRect(
                    color = indicatorColor,
                    topLeft = Offset(indicator.start, 0f),
                    size = Size(indicator.end - indicator.start, size.height),
                    cornerRadius = CornerRadius(size.height / 2),
                )
            },
            content = {
                options.forEachIndexed { index, option ->
                    GroupedButtonItem(
                        option = option,
                        selected = index == selectedIndex,
                        onClick = { if (index != selectedIndex) onSelect(index) },
                        role = role,
                        iconSize = iconSize,
                        stacked = stacked,
                        expandSelected = expandSelected,
                        closeness = { groupedButtonCloseness(index, position()) },
                    )
                }
            },
        ) { measurables, constraints ->
            val width = constraints.maxWidth
            val height = if (constraints.hasBoundedHeight) constraints.maxHeight else FALLBACK_HEIGHT.roundToPx()
            val spans = groupedButtonSpans(width.toFloat(), gapPx, measurables.size, expandSelected, position())
            val placeables = measurables.mapIndexed { index, measurable ->
                val spanWidth = (spans[index].end - spans[index].start).roundToInt().coerceAtLeast(0)
                measurable.measure(Constraints.fixed(spanWidth, height))
            }
            layout(width, height) {
                placeables.forEachIndexed { index, placeable -> placeable.place(spans[index].start.roundToInt(), 0) }
            }
        }
    }
}

@Composable
private fun GroupedButtonItem(
    option: GroupedButtonOption,
    selected: Boolean,
    onClick: () -> Unit,
    role: Role,
    iconSize: Dp,
    stacked: Boolean,
    expandSelected: Boolean,
    closeness: () -> Float,
) {
    val contentColor = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
    Box(
        Modifier
            .clip(TRACK_SHAPE)
            .then(if (option.testTag != null) Modifier.testTag(option.testTag) else Modifier)
            .then(if (expandSelected && !selected) Modifier.semantics { contentDescription = option.label } else Modifier)
            .selectable(selected = selected, enabled = option.enabled, role = role, onClick = onClick)
            .padding(horizontal = if (option.icon != null && stacked) 2.dp else OPTION_PADDING)
            .alpha(if (option.enabled) 1f else DISABLED_ALPHA),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            when {
                expandSelected -> Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    option.icon?.let { icon -> Box(Modifier.size(iconSize), contentAlignment = Alignment.Center) { icon() } }
                    Text(
                        option.label,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .graphicsLayer { alpha = ((closeness() - LABEL_FADE_START) / (1f - LABEL_FADE_START)).coerceIn(0f, 1f) }
                            .layout { measurable, constraints ->
                                val placeable = measurable.measure(constraints.copy(minWidth = 0))
                                val shown = (placeable.width * closeness()).roundToInt()
                                layout(shown, placeable.height) { placeable.placeRelative(0, 0) }
                            }
                            .padding(start = if (option.icon != null) ICON_LABEL_GAP else 0.dp),
                    )
                }
                stacked && option.icon != null -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
                ) {
                    Box(Modifier.size(iconSize * STACKED_ICON_SCALE), contentAlignment = Alignment.Center) { option.icon.invoke() }
                    Text(option.label, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                else -> Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    option.icon?.let { icon ->
                        Box(Modifier.size(iconSize), contentAlignment = Alignment.Center) { icon() }
                        Spacer(Modifier.width(ICON_LABEL_GAP))
                    }
                    Text(
                        option.label,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
            }
        }
    }
}
