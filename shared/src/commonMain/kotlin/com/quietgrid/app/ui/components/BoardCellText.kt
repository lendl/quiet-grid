package com.quietgrid.app.ui.components

import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

private val BOARD_TEXT_MIN_SIZE = 6.sp
private val BOARD_TEXT_STEP = 0.5.sp

@Composable
fun boardTextSize(cellSize: Dp, fraction: Float): TextUnit =
    with(LocalDensity.current) { (cellSize * fraction).toSp() }

fun boardTextAutoSize(maxFontSize: TextUnit): TextAutoSize = TextAutoSize.StepBased(
    minFontSize = if (maxFontSize.value < BOARD_TEXT_MIN_SIZE.value) maxFontSize else BOARD_TEXT_MIN_SIZE,
    maxFontSize = maxFontSize,
    stepSize = BOARD_TEXT_STEP,
)

@Composable
fun BoardCellText(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    BasicText(
        text = text,
        modifier = modifier,
        style = style,
        softWrap = false,
        maxLines = 1,
        autoSize = boardTextAutoSize(style.fontSize),
    )
}
