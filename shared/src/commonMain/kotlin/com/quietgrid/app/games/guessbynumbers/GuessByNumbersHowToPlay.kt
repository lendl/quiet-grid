package com.quietgrid.app.games.guessbynumbers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.quietgrid.app.ui.howtoplay.Accordion
import com.quietgrid.app.ui.howtoplay.BodyText
import com.quietgrid.app.ui.howtoplay.RuleRow
import com.quietgrid.app.ui.howtoplay.SectionHeader
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.guessbynumbers_exact_label
import com.quietgrid.shared.resources.guessbynumbers_how_to_play_controls
import com.quietgrid.shared.resources.guessbynumbers_how_to_play_goal
import com.quietgrid.shared.resources.guessbynumbers_how_to_play_scoring
import com.quietgrid.shared.resources.guessbynumbers_matches_label
import com.quietgrid.shared.resources.guessbynumbers_rule_1_body
import com.quietgrid.shared.resources.guessbynumbers_rule_1_title
import com.quietgrid.shared.resources.guessbynumbers_rule_2_body
import com.quietgrid.shared.resources.guessbynumbers_rule_2_title
import com.quietgrid.shared.resources.guessbynumbers_rule_3_body
import com.quietgrid.shared.resources.guessbynumbers_rule_3_title
import com.quietgrid.shared.resources.guessbynumbers_rule_4_body
import com.quietgrid.shared.resources.guessbynumbers_rule_4_title
import com.quietgrid.shared.resources.how_to_play_controls_title
import com.quietgrid.shared.resources.how_to_play_goal_title
import com.quietgrid.shared.resources.how_to_play_rules_title
import com.quietgrid.shared.resources.how_to_play_scoring_title
import org.jetbrains.compose.resources.stringResource

@Composable
private fun GuessByNumbersExample() {
    Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        "wrong".forEach { letter -> GuessByNumbersLetterTile(letter = letter, isActiveRow = false) }
        GuessByNumbersNumberChip(stringResource(Res.string.guessbynumbers_matches_label), 4)
        GuessByNumbersNumberChip(stringResource(Res.string.guessbynumbers_exact_label), 2)
    }
}

@Composable
fun GuessByNumbersHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.guessbynumbers_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.guessbynumbers_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.guessbynumbers_rule_1_title, Res.string.guessbynumbers_rule_1_body)
    RuleRow(2, Res.string.guessbynumbers_rule_2_title, Res.string.guessbynumbers_rule_2_body)
    GuessByNumbersExample()
    RuleRow(3, Res.string.guessbynumbers_rule_3_title, Res.string.guessbynumbers_rule_3_body)
    RuleRow(4, Res.string.guessbynumbers_rule_4_title, Res.string.guessbynumbers_rule_4_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.guessbynumbers_how_to_play_scoring))
    }
}
