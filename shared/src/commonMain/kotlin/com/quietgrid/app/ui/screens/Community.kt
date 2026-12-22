package com.quietgrid.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.quietgrid.app.core.CommunityAsk
import com.quietgrid.app.core.DISCUSSIONS_URL
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.community_answer_detail
import com.quietgrid.shared.resources.community_browse
import com.quietgrid.shared.resources.community_browse_detail
import com.quietgrid.shared.resources.community_heading
import com.quietgrid.shared.resources.community_note
import org.jetbrains.compose.resources.stringResource

@Composable
fun CommunitySection(
    ask: CommunityAsk?,
    onAnswer: (discussionUrl: String, question: String) -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(Res.string.community_heading), style = MaterialTheme.typography.titleSmall)
        Text(
            stringResource(Res.string.community_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(Modifier.padding(top = 8.dp)) {
            HorizontalDivider()
            if (ask != null) {
                val question = stringResource(ask.questionRes)
                SupportRow(
                    label = question,
                    detail = stringResource(Res.string.community_answer_detail),
                    external = true,
                ) { onAnswer(ask.url, question) }
            }
            SupportRow(
                label = stringResource(Res.string.community_browse),
                detail = stringResource(Res.string.community_browse_detail),
                external = true,
            ) { onOpenUrl(DISCUSSIONS_URL) }
        }
    }
}
