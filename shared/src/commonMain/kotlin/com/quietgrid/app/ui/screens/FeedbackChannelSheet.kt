package com.quietgrid.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.quietgrid.app.core.FeedbackLinks
import com.quietgrid.app.ui.components.tryOpen
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.feedback_channel_email
import com.quietgrid.shared.resources.feedback_channel_email_detail
import com.quietgrid.shared.resources.feedback_channel_github
import com.quietgrid.shared.resources.feedback_channel_github_detail
import com.quietgrid.shared.resources.feedback_channel_title
import com.quietgrid.shared.resources.ic_github
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackChannelSheet(links: FeedbackLinks?, onDismiss: () -> Unit, onOpened: () -> Unit = {}) {
    if (links == null) return
    val uriHandler = LocalUriHandler.current
    fun open(url: String) {
        if (uriHandler.tryOpen(url)) {
            onDismiss()
            onOpened()
        }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, bottom = 24.dp)) {
            Text(
                stringResource(Res.string.feedback_channel_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
            SupportRow(
                painterRes = Res.drawable.ic_github,
                label = stringResource(Res.string.feedback_channel_github),
                detail = stringResource(Res.string.feedback_channel_github_detail),
                external = true,
            ) { open(links.githubUrl) }
            SupportRow(
                icon = Icons.Filled.Mail,
                label = stringResource(Res.string.feedback_channel_email),
                detail = stringResource(Res.string.feedback_channel_email_detail),
                external = true,
            ) { open(links.emailUrl) }
        }
    }
}
