package com.quietgrid.app.games.nonogram

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quietgrid.app.ui.components.GroupedButtonOption
import com.quietgrid.app.ui.components.GroupedButtons
import com.quietgrid.app.ui.play.PlaySizeClass
import com.quietgrid.app.ui.play.isTablet
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.nonogram_input_mode_cross
import com.quietgrid.shared.resources.nonogram_input_mode_fill
import com.quietgrid.shared.resources.sudoku_undo
import org.jetbrains.compose.resources.stringResource

private val MINI_CELL_SIZE = 10.dp
private val MINI_CELL_SHAPE = RoundedCornerShape(2.dp)
private val ICON_CELL_SHAPE = RoundedCornerShape(percent = 20)
private val DOCK_TOP_PADDING = 6.dp
private val DOCK_BOTTOM_PADDING = 6.dp
private val DOCK_GAP = 8.dp
private val DOCK_MAX_WIDTH = 400.dp
private val SIDE_UNDO_HEIGHT = 48.dp
private val UNDO_SHAPE = RoundedCornerShape(percent = 50)
private const val DISABLED_ALPHA = 0.38f

private fun nonogramSwitchHeight(sizeClass: PlaySizeClass): Dp = if (sizeClass.isTablet) 64.dp else 56.dp

fun nonogramDockHeight(sizeClass: PlaySizeClass): Dp = DOCK_TOP_PADDING + nonogramSwitchHeight(sizeClass) + DOCK_BOTTOM_PADDING

@Composable
fun NonogramModeDock(
    sizeClass: PlaySizeClass,
    mode: NonogramInputMode,
    onModeChange: (NonogramInputMode) -> Unit,
    canUndo: Boolean,
    onUndo: () -> Unit,
) {
    val switchHeight = nonogramSwitchHeight(sizeClass)
    val iconSize = if (sizeClass.isTablet) 22.dp else 18.dp
    val modeSwitch: @Composable (Modifier) -> Unit = { modifier ->
        GroupedButtons(
            options = listOf(
                GroupedButtonOption(stringResource(Res.string.nonogram_input_mode_fill), icon = { NonogramModeIcon('#') }),
                GroupedButtonOption(stringResource(Res.string.nonogram_input_mode_cross), icon = { NonogramModeIcon('x') }),
            ),
            selectedIndex = if (mode == NonogramInputMode.CROSS) 1 else 0,
            onSelect = { index -> onModeChange(if (index == 1) NonogramInputMode.CROSS else NonogramInputMode.FILL) },
            modifier = modifier.height(switchHeight),
            iconSize = iconSize,
        )
    }
    if (sizeClass == PlaySizeClass.PhoneLandscape) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(DOCK_GAP)) {
            NonogramUndoButton(canUndo, onUndo, Modifier.fillMaxWidth().height(SIDE_UNDO_HEIGHT), showLabel = true)
            modeSwitch(Modifier.fillMaxWidth())
        }
    } else {
        Box(Modifier.fillMaxWidth().padding(top = DOCK_TOP_PADDING), contentAlignment = Alignment.TopCenter) {
            Row(
                Modifier.widthIn(max = DOCK_MAX_WIDTH).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DOCK_GAP),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NonogramUndoButton(canUndo, onUndo, Modifier.size(switchHeight), showLabel = false)
                modeSwitch(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun NonogramUndoButton(enabled: Boolean, onClick: () -> Unit, modifier: Modifier, showLabel: Boolean) {
    val label = stringResource(Res.string.sudoku_undo)
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.semantics { contentDescription = label },
        shape = UNDO_SHAPE,
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Row(
            Modifier.fillMaxSize().alpha(if (enabled) 1f else DISABLED_ALPHA),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.AutoMirrored.Outlined.Undo, contentDescription = null, modifier = Modifier.size(22.dp))
            if (showLabel) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}

@Composable
fun NonogramCluePicture(clue: String, cells: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            clue,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 9.sp, fontWeight = FontWeight.Black),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 2.dp),
        )
        cells.forEach { cell -> NonogramMiniCell(cell, Modifier.size(MINI_CELL_SIZE), MINI_CELL_SHAPE, 8.sp) }
    }
}

@Composable
private fun NonogramModeIcon(cell: Char) = NonogramMiniCell(cell, Modifier.fillMaxSize(), ICON_CELL_SHAPE, 14.sp)

@Composable
private fun NonogramMiniCell(cell: Char, modifier: Modifier, shape: Shape, markSize: TextUnit) {
    val filled = cell == '#'
    Box(
        modifier
            .background(if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface, shape)
            .border(1.dp, if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (cell == 'x') {
            Text(
                "×",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = markSize, lineHeight = markSize, fontWeight = FontWeight.Black),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
