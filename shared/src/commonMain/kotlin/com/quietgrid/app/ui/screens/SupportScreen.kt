package com.quietgrid.app.ui.screens

import androidx.compose.ui.platform.LocalUriHandler
import com.quietgrid.app.ui.components.tryOpen
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.quietgrid.app.LocalAppGraph
import com.quietgrid.app.core.HELP_WANTED_ITEMS
import com.quietgrid.app.core.HelpWantedItem
import com.quietgrid.app.core.PLAY_STORE_APP_URL
import com.quietgrid.app.core.PLAY_STORE_WEB_URL
import com.quietgrid.app.core.REPO_URL
import com.quietgrid.app.core.SUPPORT_EMAIL
import com.quietgrid.app.core.buildBugReportUrl
import com.quietgrid.app.core.buildFeatureRequestUrl
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.common_cancel
import com.quietgrid.shared.resources.help_wanted_disclaimer
import com.quietgrid.shared.resources.help_wanted_heading
import com.quietgrid.shared.resources.ic_github
import com.quietgrid.shared.resources.support_about_quiet_grid
import com.quietgrid.shared.resources.support_contact
import com.quietgrid.shared.resources.support_contributors
import com.quietgrid.shared.resources.support_licenses
import com.quietgrid.shared.resources.support_opens_github
import com.quietgrid.shared.resources.support_opens_github_issues
import com.quietgrid.shared.resources.support_privacy
import com.quietgrid.shared.resources.support_rate_on_play_store
import com.quietgrid.shared.resources.support_report_bug
import com.quietgrid.shared.resources.support_request_feature
import com.quietgrid.shared.resources.support_show_your_support
import com.quietgrid.shared.resources.support_show_your_support_subtitle
import com.quietgrid.shared.resources.support_source_code
import com.quietgrid.shared.resources.support_star_on_github
import com.quietgrid.shared.resources.support_version
import com.quietgrid.shared.resources.trust_clear_data
import com.quietgrid.shared.resources.trust_clear_data_message
import com.quietgrid.shared.resources.trust_clear_data_title
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val SUPPORT_ICON_COLOR = Color(0xFF60A5FA)
private val TRUST_ICON_COLOR = Color(0xFF34D399)
private val ABOUT_ICON_COLOR = Color(0xFFF472B6)

@Composable
fun SupportPageScreen() {
    val graph = LocalAppGraph.current
    val uriHandler = LocalUriHandler.current
    val appVersion = remember { graph.appInfo.versionName }
    fun openUrl(url: String): Boolean =
        uriHandler.tryOpen(url)

    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        SupportRow(Icons.Filled.BugReport, SUPPORT_ICON_COLOR, stringResource(Res.string.support_report_bug), stringResource(Res.string.support_opens_github_issues), external = true) { openUrl(buildBugReportUrl(appVersion)) }
        SupportRow(Icons.Filled.Lightbulb, SUPPORT_ICON_COLOR, stringResource(Res.string.support_request_feature), stringResource(Res.string.support_opens_github_issues), external = true) { openUrl(buildFeatureRequestUrl()) }
        SupportRow(Icons.Filled.Mail, SUPPORT_ICON_COLOR, stringResource(Res.string.support_contact), SUPPORT_EMAIL, external = true) { openUrl("mailto:$SUPPORT_EMAIL") }
        StaticSupportRow(Icons.Filled.Tag, SUPPORT_ICON_COLOR, stringResource(Res.string.support_version), appVersion)
    }
}

@Composable
fun TrustPageScreen(onOpenInfo: (String) -> Unit) {
    val uriHandler = LocalUriHandler.current
    val graph = LocalAppGraph.current
    val scope = rememberCoroutineScope()
    var showClearDialog by remember { mutableStateOf(false) }
    fun openUrl(url: String): Boolean =
        uriHandler.tryOpen(url)

    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        SupportRow(Icons.Filled.PrivacyTip, TRUST_ICON_COLOR, stringResource(Res.string.support_privacy), "") { onOpenInfo("privacy") }
        SupportRow(painterRes = Res.drawable.ic_github, iconTint = TRUST_ICON_COLOR, label = stringResource(Res.string.support_source_code), detail = stringResource(Res.string.support_opens_github), external = true) { openUrl(REPO_URL) }
        SupportRow(Icons.Filled.Gavel, TRUST_ICON_COLOR, stringResource(Res.string.support_licenses), "") { onOpenInfo("licenses") }
        SupportRow(Icons.Filled.Delete, TRUST_ICON_COLOR, stringResource(Res.string.trust_clear_data), "") { showClearDialog = true }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(stringResource(Res.string.trust_clear_data_title)) },
            text = { Text(stringResource(Res.string.trust_clear_data_message)) },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        graph.statsRepository.clearAll()
                        graph.sessionRepository.clear()
                        graph.playHistoryRepository.clear()
                    }
                    showClearDialog = false
                }) { Text(stringResource(Res.string.trust_clear_data)) }
            },
            dismissButton = {
                OutlinedButton(onClick = { showClearDialog = false }) { Text(stringResource(Res.string.common_cancel)) }
            },
        )
    }
}

@Composable
fun AboutPageScreen(onOpenInfo: (String) -> Unit) {
    val uriHandler = LocalUriHandler.current
    fun openUrl(url: String) {
        uriHandler.tryOpen(url)
    }

    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        SupportRow(Icons.Filled.Info, ABOUT_ICON_COLOR, stringResource(Res.string.support_about_quiet_grid), "") { onOpenInfo("about") }
        SupportRow(Icons.Filled.People, ABOUT_ICON_COLOR, stringResource(Res.string.support_contributors), "") { onOpenInfo("contributors") }
        if (HELP_WANTED_ITEMS.isNotEmpty()) {
            HelpWantedSection(modifier = Modifier.padding(top = 16.dp), onOpenUrl = ::openUrl)
        }
    }
}

@Composable
private fun HelpWantedSection(modifier: Modifier = Modifier, onOpenUrl: (String) -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(Res.string.help_wanted_heading), style = MaterialTheme.typography.titleSmall)
        Text(
            stringResource(Res.string.help_wanted_disclaimer),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(Modifier.padding(top = 8.dp)) {
            HorizontalDivider()
            HELP_WANTED_ITEMS.forEach { item ->
                HelpWantedRow(item, onClick = { onOpenUrl(item.url) })
            }
        }
    }
}

@Composable
private fun HelpWantedRow(item: HelpWantedItem, onClick: () -> Unit) {
    SupportRow(
        label = stringResource(item.titleRes),
        detail = stringResource(item.blurbRes),
        external = true,
        onClick = onClick,
    )
}

@Composable
fun ShowYourSupportSection(modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    fun openUrl(url: String): Boolean =
        uriHandler.tryOpen(url)
    fun openRateApp() {
        if (!openUrl(PLAY_STORE_APP_URL)) openUrl(PLAY_STORE_WEB_URL)
    }
    val onRate = { openRateApp() }
    val onStar = { openUrl(REPO_URL); Unit }

    Column(modifier) {
        Text(stringResource(Res.string.support_show_your_support), style = MaterialTheme.typography.titleSmall)
        Text(
            stringResource(Res.string.support_show_your_support_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 12.dp, top = 2.dp),
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SupportCallToActionButton(
                label = stringResource(Res.string.support_rate_on_play_store),
                icon = Icons.Filled.PlayArrow,
                modifier = Modifier.weight(1f),
                onClick = onRate,
            )
            SupportCallToActionButton(
                label = stringResource(Res.string.support_star_on_github),
                iconRes = Res.drawable.ic_github,
                modifier = Modifier.weight(1f),
                onClick = onStar,
            )
        }
    }
}

@Composable
private fun SupportCallToActionButton(
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconRes: DrawableResource? = null,
    onClick: () -> Unit,
) {
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color = MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null)
        } else if (iconRes != null) {
            Icon(painter = painterResource(iconRes), contentDescription = null)
        }
        Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

@Composable
private fun SupportRowIcon(icon: ImageVector?, painterRes: DrawableResource?, tint: Color) {
    if (icon == null && painterRes == null) return
    Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) {
        when {
            icon != null -> Icon(icon, contentDescription = null, tint = tint)
            painterRes != null -> Icon(painter = painterResource(painterRes), contentDescription = null, tint = tint)
        }
    }
}

@Composable
private fun StaticSupportRow(icon: ImageVector, iconTint: Color, label: String, detail: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SupportRowIcon(icon, null, iconTint)
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(bottom = 2.dp))
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SupportRow(
    icon: ImageVector? = null,
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    label: String,
    detail: String,
    painterRes: DrawableResource? = null,
    external: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SupportRowIcon(icon, painterRes, iconTint)
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(bottom = 2.dp))
            if (detail.isNotEmpty()) {
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Icon(
            imageVector = if (external) Icons.AutoMirrored.Filled.OpenInNew else Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
