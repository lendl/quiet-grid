package com.quietgrid.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.quietgrid.app.core.StoreReview
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.account_preferences_section
import com.quietgrid.shared.resources.backup_section
import com.quietgrid.shared.resources.support_about_section
import com.quietgrid.shared.resources.support_support_section
import com.quietgrid.shared.resources.support_trust_section
import com.quietgrid.shared.resources.year_review_menu_subtitle
import com.quietgrid.shared.resources.year_review_title
import org.jetbrains.compose.resources.stringResource

private val SETTINGS_ICON_COLOR = Color(0xFFA78BFA)
private val YOUR_DATA_MENU_ICON_COLOR = Color(0xFF22D3EE)
private val SUPPORT_MENU_ICON_COLOR = Color(0xFF60A5FA)
private val TRUST_MENU_ICON_COLOR = Color(0xFF34D399)
private val ABOUT_MENU_ICON_COLOR = Color(0xFFF472B6)
private val YEAR_REVIEW_MENU_ICON_COLOR = Color(0xFFFBBF24)

@Composable
fun AccountDrawerContent(
    onOpenSettings: () -> Unit,
    onOpenYourData: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenTrust: () -> Unit,
    onOpenAbout: () -> Unit,
    storeReview: StoreReview?,
    yearReviewYear: Int? = null,
    onOpenYearReview: () -> Unit = {},
) {
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 24.dp),
    ) {
        SupportRow(Icons.Filled.Settings, SETTINGS_ICON_COLOR, stringResource(Res.string.account_preferences_section), "") { onOpenSettings() }
        SupportRow(Icons.Filled.Storage, YOUR_DATA_MENU_ICON_COLOR, stringResource(Res.string.backup_section), "") { onOpenYourData() }
        SupportRow(Icons.Filled.SupportAgent, SUPPORT_MENU_ICON_COLOR, stringResource(Res.string.support_support_section), "") { onOpenSupport() }
        SupportRow(Icons.Filled.VerifiedUser, TRUST_MENU_ICON_COLOR, stringResource(Res.string.support_trust_section), "") { onOpenTrust() }
        SupportRow(Icons.Filled.Info, ABOUT_MENU_ICON_COLOR, stringResource(Res.string.support_about_section), "") { onOpenAbout() }

        if (yearReviewYear != null) {
            HorizontalDivider(Modifier.padding(vertical = 16.dp))
            SupportRow(
                Icons.Filled.Celebration,
                YEAR_REVIEW_MENU_ICON_COLOR,
                stringResource(Res.string.year_review_title, yearReviewYear),
                stringResource(Res.string.year_review_menu_subtitle),
            ) { onOpenYearReview() }
        }

        HorizontalDivider(Modifier.padding(vertical = 16.dp))

        ShowYourSupportSection(storeReview)
    }
}
