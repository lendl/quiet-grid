package com.quietgrid.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.contributors_title
import com.quietgrid.shared.resources.support_info_about_body_1
import com.quietgrid.shared.resources.support_info_about_body_2
import com.quietgrid.shared.resources.support_info_about_heading_1
import com.quietgrid.shared.resources.support_info_about_heading_2
import com.quietgrid.shared.resources.support_info_about_intro
import com.quietgrid.shared.resources.support_info_about_title
import com.quietgrid.shared.resources.support_info_licenses_body_1
import com.quietgrid.shared.resources.support_info_licenses_body_2
import com.quietgrid.shared.resources.support_info_licenses_body_3
import com.quietgrid.shared.resources.support_info_licenses_heading_1
import com.quietgrid.shared.resources.support_info_licenses_heading_2
import com.quietgrid.shared.resources.support_info_licenses_heading_3
import com.quietgrid.shared.resources.support_info_licenses_intro
import com.quietgrid.shared.resources.support_info_licenses_title
import com.quietgrid.shared.resources.support_info_privacy_body_1
import com.quietgrid.shared.resources.support_info_privacy_body_2
import com.quietgrid.shared.resources.support_info_privacy_body_3
import com.quietgrid.shared.resources.support_info_privacy_heading_1
import com.quietgrid.shared.resources.support_info_privacy_heading_2
import com.quietgrid.shared.resources.support_info_privacy_heading_3
import com.quietgrid.shared.resources.support_info_privacy_intro
import com.quietgrid.shared.resources.support_info_privacy_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private data class InfoSection(val heading: StringResource, val body: StringResource)
private data class InfoContent(val title: StringResource, val intro: StringResource, val sections: List<InfoSection>)

private val EXTRA_TITLES = mapOf(
    "contributors" to Res.string.contributors_title,
)

fun supportInfoTitleRes(key: String): StringResource? = INFO_CONTENT[key]?.title ?: EXTRA_TITLES[key]

private val INFO_CONTENT = mapOf(
    "privacy" to InfoContent(
        title = Res.string.support_info_privacy_title,
        intro = Res.string.support_info_privacy_intro,
        sections = listOf(
            InfoSection(Res.string.support_info_privacy_heading_1, Res.string.support_info_privacy_body_1),
            InfoSection(Res.string.support_info_privacy_heading_2, Res.string.support_info_privacy_body_2),
            InfoSection(Res.string.support_info_privacy_heading_3, Res.string.support_info_privacy_body_3),
        ),
    ),
    "about" to InfoContent(
        title = Res.string.support_info_about_title,
        intro = Res.string.support_info_about_intro,
        sections = listOf(
            InfoSection(Res.string.support_info_about_heading_1, Res.string.support_info_about_body_1),
            InfoSection(Res.string.support_info_about_heading_2, Res.string.support_info_about_body_2),
        ),
    ),
    "licenses" to InfoContent(
        title = Res.string.support_info_licenses_title,
        intro = Res.string.support_info_licenses_intro,
        sections = listOf(
            InfoSection(Res.string.support_info_licenses_heading_1, Res.string.support_info_licenses_body_1),
            InfoSection(Res.string.support_info_licenses_heading_2, Res.string.support_info_licenses_body_2),
            InfoSection(Res.string.support_info_licenses_heading_3, Res.string.support_info_licenses_body_3),
        ),
    ),
)

@Composable
fun SupportInfoScreen(key: String) {
    if (key == "contributors") {
        ContributorsScreen()
        return
    }
    val content = INFO_CONTENT[key] ?: return
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text(stringResource(content.intro), style = MaterialTheme.typography.bodyMedium)
        content.sections.forEach { section ->
            Text(
                stringResource(section.heading),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
            )
            Text(stringResource(section.body), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
