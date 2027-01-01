package com.quietgrid.app.ui.yearreview

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quietgrid.app.core.yearreview.YearReview
import com.quietgrid.app.ui.components.pressScale
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.year_review_card_hidden
import com.quietgrid.shared.resources.year_review_card_hide
import com.quietgrid.shared.resources.year_review_card_subtitle
import com.quietgrid.shared.resources.year_review_card_title
import org.jetbrains.compose.resources.stringResource

data class YearReviewEntry(val review: YearReview, val cardHidden: Boolean, val hideCard: () -> Unit)

@Composable
fun rememberYearReviewEntry(): YearReviewEntry? {
    val viewModel = yearReviewViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val review = state.review ?: return null
    return YearReviewEntry(review, state.cardHidden, viewModel::hideCard)
}

@Composable
fun YearReviewHomeCard(entry: YearReviewEntry, onOpen: () -> Unit, onHide: () -> Unit, showHiddenNote: Boolean, modifier: Modifier = Modifier) {
    val review = entry.review
    if (entry.cardHidden) {
        if (showHiddenNote) {
            Text(
                stringResource(Res.string.year_review_card_hidden, review.year),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
            )
        }
        return
    }
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier
            .fillMaxWidth()
            .pressScale(interactionSource)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(interactionSource = interactionSource, indication = LocalIndication.current, onClick = onOpen)
            .heightIn(min = 64.dp)
            .padding(start = 14.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(40.dp).background(Color(0xFF1A1F28), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Celebration, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(24.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(Res.string.year_review_card_title, review.year),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                stringResource(Res.string.year_review_card_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        IconButton(onClick = {
            onHide()
            entry.hideCard()
        }) {
            Icon(Icons.Filled.Close, contentDescription = stringResource(Res.string.year_review_card_hide, review.year))
        }
    }
}
