package com.quietgrid.app.ui.play

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.quietgrid.app.ui.components.GroupedButtonOption
import com.quietgrid.app.ui.components.GroupedButtons

fun playModeDockHeight(sizeClass: PlaySizeClass): Dp = playModeButtonHeight(sizeClass) + 12.dp

private fun playModeButtonHeight(sizeClass: PlaySizeClass): Dp = when {
    sizeClass.isTablet -> 60.dp
    sizeClass == PlaySizeClass.PhoneLandscape -> 52.dp
    else -> 48.dp
}

@Composable
fun PlayModeDock(
    sizeClass: PlaySizeClass,
    options: List<GroupedButtonOption>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxWidth().padding(top = 6.dp), contentAlignment = Alignment.TopCenter) {
        GroupedButtons(
            options = options,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            modifier = Modifier.widthIn(max = 320.dp).fillMaxWidth().height(playModeButtonHeight(sizeClass)),
            iconSize = if (sizeClass.isTablet) 22.dp else 18.dp,
        )
    }
}
