package com.quietgrid.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.common_close
import com.quietgrid.shared.resources.how_to_play_quick_play
import com.quietgrid.shared.resources.quick_start_examples_title
import com.quietgrid.shared.resources.quick_start_title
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

data class QuickStartContent(
    val goalRes: StringResource,
    val bulletRes: List<StringResource>,
    val examples: List<QuickStartExample> = emptyList(),
    val hookRes: StringResource,
    val rules: List<QuickRule> = emptyList(),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickStartSheet(content: QuickStartContent, onDismiss: () -> Unit, onQuickPlay: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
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

            OutlinedGlowButton(
                onClick = onQuickPlay,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp),
            ) {
                Text(stringResource(Res.string.how_to_play_quick_play), fontWeight = FontWeight.Bold)
            }
        }
    }
}
