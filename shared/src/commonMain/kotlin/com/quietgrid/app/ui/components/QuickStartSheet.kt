package com.quietgrid.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.common_close
import com.quietgrid.shared.resources.how_to_play_quick_play
import com.quietgrid.shared.resources.quick_start_examples_title
import com.quietgrid.shared.resources.quick_start_title
import com.quietgrid.shared.resources.quick_start_try_it_solved
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

data class QuickStartExample(
    val wordRes: StringResource,
    val hintRes: StringResource,
    val visual: (@Composable () -> Unit)? = null,
)

data class QuickRule(
    val titleRes: StringResource,
    val visual: @Composable () -> Unit,
)

class TryItState(firstLineRes: StringResource) {
    var lineRes by mutableStateOf(firstLineRes)
    var solved by mutableStateOf(false)
        private set

    fun markSolved() {
        solved = true
    }
}

class TryItExample(
    val firstLineRes: StringResource,
    val boardMaxWidth: Dp = TRY_IT_BOARD_MAX_WIDTH,
    val board: @Composable (TryItState) -> Unit,
)

data class QuickStartContent(
    val goalRes: StringResource,
    val bulletRes: List<StringResource>,
    val examples: List<QuickStartExample> = emptyList(),
    val hookRes: StringResource,
    val rules: List<QuickRule> = emptyList(),
    val tryIt: TryItExample? = null,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickStartSheet(content: QuickStartContent, onDismiss: () -> Unit, onQuickPlay: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = content.tryIt != null)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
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

            Text(
                stringResource(content.goalRes),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
            )

            val tryIt = content.tryIt
            if (tryIt != null) {
                TryItBlock(tryIt)
            } else {
                content.bulletRes.forEach { bulletRes ->
                    Row(Modifier.padding(top = 10.dp)) {
                        Text("•", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            stringResource(bulletRes),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 10.dp),
                        )
                    }
                }

                if (content.examples.isNotEmpty()) {
                    HorizontalDivider(Modifier.padding(vertical = 16.dp))
                    Text(stringResource(Res.string.quick_start_examples_title), style = MaterialTheme.typography.titleSmall)
                    content.examples.forEach { example ->
                        Column(Modifier.padding(top = 10.dp)) {
                            if (example.visual != null) {
                                example.visual.invoke()
                            } else {
                                Text(stringResource(example.wordRes), style = MaterialTheme.typography.titleSmall)
                            }
                            Text(
                                stringResource(example.hintRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = if (example.visual != null) 6.dp else 0.dp),
                            )
                        }
                    }
                }

                Text(
                    stringResource(content.hookRes),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 20.dp, bottom = 20.dp),
                )
            }

            OutlinedGlowButton(
                onClick = onQuickPlay,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp),
            ) {
                Text(stringResource(Res.string.how_to_play_quick_play), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun TryItBlock(example: TryItExample) {
    val state = remember(example) { TryItState(example.firstLineRes) }
    Column(
        Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.widthIn(max = example.boardMaxWidth).fillMaxWidth(), contentAlignment = Alignment.Center) {
            example.board(state)
        }
        val messageRes = if (state.solved) Res.string.quick_start_try_it_solved else state.lineRes
        Row(
            Modifier.padding(top = 14.dp).heightIn(min = 44.dp).semantics { liveRegion = LiveRegionMode.Polite },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (state.solved) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 8.dp).size(20.dp),
                )
            }
            Text(
                stringResource(messageRes),
                style = MaterialTheme.typography.bodyMedium,
                color = if (state.solved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (state.solved) FontWeight.SemiBold else null,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private val TRY_IT_BOARD_MAX_WIDTH = 220.dp
