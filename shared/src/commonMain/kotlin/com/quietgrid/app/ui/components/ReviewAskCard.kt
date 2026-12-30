package com.quietgrid.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.quietgrid.app.LocalAppGraph
import com.quietgrid.app.core.REPO_URL
import com.quietgrid.app.core.StoreReview
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.common_close
import com.quietgrid.shared.resources.ic_github
import com.quietgrid.shared.resources.review_ask_github_body
import com.quietgrid.shared.resources.review_ask_rate
import com.quietgrid.shared.resources.review_ask_store_body
import com.quietgrid.shared.resources.review_ask_title
import com.quietgrid.shared.resources.support_star_on_github
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private enum class ReviewAskState { WAITING, SHOWN, HIDDEN }

@Composable
fun ReviewAskCard(eligible: Boolean, modifier: Modifier = Modifier) {
    val graph = LocalAppGraph.current
    var state by rememberSaveable { mutableStateOf(ReviewAskState.WAITING) }
    LaunchedEffect(eligible) {
        if (!eligible || state != ReviewAskState.WAITING) return@LaunchedEffect
        val beQuiet = graph.settingsRepository.settings.first().beQuiet
        state = if (graph.reviewAskRepository.claimAsk(beQuiet)) ReviewAskState.SHOWN else ReviewAskState.HIDDEN
    }
    if (state != ReviewAskState.SHOWN) return
    ReviewAskContent(storeReview = graph.storeReview, onClose = { state = ReviewAskState.HIDDEN }, modifier = modifier)
}

@Composable
fun ReviewAskContent(storeReview: StoreReview?, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    Box(
        modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp)),
    ) {
        Column(Modifier.padding(start = 16.dp, top = 14.dp, end = 48.dp, bottom = 14.dp)) {
            Text(stringResource(Res.string.review_ask_title), style = MaterialTheme.typography.titleSmall)
            Text(
                stringResource(if (storeReview != null) Res.string.review_ask_store_body else Res.string.review_ask_github_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
            FilledTonalButton(
                onClick = {
                    if (storeReview != null) storeReview.urls.firstOrNull { uriHandler.tryOpen(it) } else uriHandler.tryOpen(REPO_URL)
                    onClose()
                },
                modifier = Modifier.padding(top = 10.dp),
            ) {
                if (storeReview != null) {
                    Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                } else {
                    Icon(painterResource(Res.drawable.ic_github), contentDescription = null, modifier = Modifier.size(18.dp))
                }
                Text(
                    stringResource(if (storeReview != null) Res.string.review_ask_rate else Res.string.support_star_on_github),
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
        IconButton(onClick = onClose, modifier = Modifier.align(Alignment.TopEnd)) {
            Icon(Icons.Filled.Close, contentDescription = stringResource(Res.string.common_close))
        }
    }
}
