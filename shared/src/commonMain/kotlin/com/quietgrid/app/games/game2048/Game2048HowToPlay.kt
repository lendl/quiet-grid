package com.quietgrid.app.games.game2048

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.quietgrid.app.ui.howtoplay.Accordion
import com.quietgrid.app.ui.howtoplay.BodyText
import com.quietgrid.app.ui.howtoplay.RuleRow
import com.quietgrid.app.ui.howtoplay.SectionHeader
import com.quietgrid.app.ui.howtoplay.TechniqueItem
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.game2048_how_to_play_controls
import com.quietgrid.shared.resources.game2048_how_to_play_goal
import com.quietgrid.shared.resources.game2048_how_to_play_scoring
import com.quietgrid.shared.resources.game2048_rule_1_body
import com.quietgrid.shared.resources.game2048_rule_1_title
import com.quietgrid.shared.resources.game2048_rule_2_body
import com.quietgrid.shared.resources.game2048_rule_2_title
import com.quietgrid.shared.resources.game2048_rule_3_body
import com.quietgrid.shared.resources.game2048_rule_3_title
import com.quietgrid.shared.resources.game2048_rule_4_body
import com.quietgrid.shared.resources.game2048_rule_4_title
import com.quietgrid.shared.resources.game2048_tip_1_body
import com.quietgrid.shared.resources.game2048_tip_1_title
import com.quietgrid.shared.resources.game2048_tip_2_body
import com.quietgrid.shared.resources.game2048_tip_2_title
import com.quietgrid.shared.resources.game2048_tip_3_body
import com.quietgrid.shared.resources.game2048_tip_3_title
import com.quietgrid.shared.resources.how_to_play_controls_title
import com.quietgrid.shared.resources.how_to_play_goal_title
import com.quietgrid.shared.resources.how_to_play_rules_title
import com.quietgrid.shared.resources.how_to_play_scoring_title
import com.quietgrid.shared.resources.how_to_play_tips_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun Game2048HowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.game2048_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.game2048_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.game2048_rule_1_title, Res.string.game2048_rule_1_body)
    RuleRow(2, Res.string.game2048_rule_2_title, Res.string.game2048_rule_2_body)
    RuleRow(3, Res.string.game2048_rule_3_title, Res.string.game2048_rule_3_body)
    RuleRow(4, Res.string.game2048_rule_4_title, Res.string.game2048_rule_4_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_tips_title)) {
        TechniqueItem(Res.string.game2048_tip_1_title, Res.string.game2048_tip_1_body)
        TechniqueItem(Res.string.game2048_tip_2_title, Res.string.game2048_tip_2_body)
        TechniqueItem(Res.string.game2048_tip_3_title, Res.string.game2048_tip_3_body)
    }

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.game2048_how_to_play_scoring))
    }
}
