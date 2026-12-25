package com.quietgrid.app.games.cryptarithm

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.quietgrid.app.ui.howtoplay.Accordion
import com.quietgrid.app.ui.howtoplay.BodyText
import com.quietgrid.app.ui.howtoplay.RuleRow
import com.quietgrid.app.ui.howtoplay.SectionHeader
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.cryptarithm_how_to_play_controls
import com.quietgrid.shared.resources.cryptarithm_how_to_play_goal
import com.quietgrid.shared.resources.cryptarithm_how_to_play_scoring
import com.quietgrid.shared.resources.cryptarithm_how_to_play_tricks_title
import com.quietgrid.shared.resources.cryptarithm_how_to_play_wrong_move
import com.quietgrid.shared.resources.cryptarithm_rule_no_leading_zero_body
import com.quietgrid.shared.resources.cryptarithm_rule_no_leading_zero_title
import com.quietgrid.shared.resources.cryptarithm_rule_one_digit_body
import com.quietgrid.shared.resources.cryptarithm_rule_one_digit_title
import com.quietgrid.shared.resources.cryptarithm_rule_order_body
import com.quietgrid.shared.resources.cryptarithm_rule_order_title
import com.quietgrid.shared.resources.cryptarithm_rule_same_letter_body
import com.quietgrid.shared.resources.cryptarithm_rule_same_letter_title
import com.quietgrid.shared.resources.cryptarithm_trick_leading_one_body
import com.quietgrid.shared.resources.cryptarithm_trick_leading_one_title
import com.quietgrid.shared.resources.cryptarithm_trick_reversal_body
import com.quietgrid.shared.resources.cryptarithm_trick_reversal_title
import com.quietgrid.shared.resources.cryptarithm_trick_units_body
import com.quietgrid.shared.resources.cryptarithm_trick_units_title
import com.quietgrid.shared.resources.cryptarithm_trick_zero_one_body
import com.quietgrid.shared.resources.cryptarithm_trick_zero_one_title
import com.quietgrid.shared.resources.how_to_play_controls_title
import com.quietgrid.shared.resources.how_to_play_goal_title
import com.quietgrid.shared.resources.how_to_play_rules_title
import com.quietgrid.shared.resources.how_to_play_scoring_title
import com.quietgrid.shared.resources.how_to_play_wrong_move_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun CryptarithmHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.cryptarithm_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.cryptarithm_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.WarningAmber, stringResource(Res.string.how_to_play_wrong_move_title))
    BodyText(stringResource(Res.string.cryptarithm_how_to_play_wrong_move))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.cryptarithm_rule_one_digit_title, Res.string.cryptarithm_rule_one_digit_body)
    RuleRow(2, Res.string.cryptarithm_rule_same_letter_title, Res.string.cryptarithm_rule_same_letter_body)
    RuleRow(3, Res.string.cryptarithm_rule_no_leading_zero_title, Res.string.cryptarithm_rule_no_leading_zero_body)
    RuleRow(4, Res.string.cryptarithm_rule_order_title, Res.string.cryptarithm_rule_order_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Lightbulb, stringResource(Res.string.cryptarithm_how_to_play_tricks_title))
    RuleRow(1, Res.string.cryptarithm_trick_leading_one_title, Res.string.cryptarithm_trick_leading_one_body)
    RuleRow(2, Res.string.cryptarithm_trick_reversal_title, Res.string.cryptarithm_trick_reversal_body)
    RuleRow(3, Res.string.cryptarithm_trick_zero_one_title, Res.string.cryptarithm_trick_zero_one_body)
    RuleRow(4, Res.string.cryptarithm_trick_units_title, Res.string.cryptarithm_trick_units_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.cryptarithm_how_to_play_scoring))
    }
}
