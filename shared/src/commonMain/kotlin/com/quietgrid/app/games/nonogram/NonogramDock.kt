package com.quietgrid.app.games.nonogram

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quietgrid.app.ui.components.GroupedButtonOption
import com.quietgrid.app.ui.play.PlayModeDock
import com.quietgrid.app.ui.play.PlaySizeClass
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.nonogram_input_mode_cross
import com.quietgrid.shared.resources.nonogram_input_mode_fill
import org.jetbrains.compose.resources.stringResource

private val MINI_CELL_SIZE = 10.dp
private val MINI_CELL_SHAPE = RoundedCornerShape(2.dp)
private val ICON_CELL_SHAPE = RoundedCornerShape(percent = 20)

@Composable
fun NonogramModeDock(sizeClass: PlaySizeClass, mode: NonogramInputMode, onModeChange: (NonogramInputMode) -> Unit) {
    PlayModeDock(
        sizeClass = sizeClass,
        options = listOf(
            GroupedButtonOption(stringResource(Res.string.nonogram_input_mode_fill), icon = { NonogramModeIcon('#') }),
            GroupedButtonOption(stringResource(Res.string.nonogram_input_mode_cross), icon = { NonogramModeIcon('x') }),
        ),
        selectedIndex = if (mode == NonogramInputMode.CROSS) 1 else 0,
        onSelect = { index -> onModeChange(if (index == 1) NonogramInputMode.CROSS else NonogramInputMode.FILL) },
    )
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
