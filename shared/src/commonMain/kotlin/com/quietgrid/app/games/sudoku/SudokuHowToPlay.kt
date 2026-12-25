package com.quietgrid.app.games.sudoku

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EmojiEvents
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
import com.quietgrid.app.ui.howtoplay.TechniqueItem
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.how_to_play_controls_title
import com.quietgrid.shared.resources.how_to_play_goal_title
import com.quietgrid.shared.resources.how_to_play_rules_title
import com.quietgrid.shared.resources.how_to_play_scoring_title
import com.quietgrid.shared.resources.how_to_play_techniques_title
import com.quietgrid.shared.resources.how_to_play_tips_title
import com.quietgrid.shared.resources.how_to_play_wrong_move_title
import com.quietgrid.shared.resources.sudoku_how_to_play_controls
import com.quietgrid.shared.resources.sudoku_how_to_play_goal
import com.quietgrid.shared.resources.sudoku_how_to_play_scoring
import com.quietgrid.shared.resources.sudoku_how_to_play_wrong_move
import com.quietgrid.shared.resources.sudoku_rule_1_body
import com.quietgrid.shared.resources.sudoku_rule_1_title
import com.quietgrid.shared.resources.sudoku_rule_2_body
import com.quietgrid.shared.resources.sudoku_rule_2_title
import com.quietgrid.shared.resources.sudoku_rule_3_body
import com.quietgrid.shared.resources.sudoku_rule_3_title
import com.quietgrid.shared.resources.sudoku_technique_1_body
import com.quietgrid.shared.resources.sudoku_technique_1_title
import com.quietgrid.shared.resources.sudoku_technique_2_body
import com.quietgrid.shared.resources.sudoku_technique_2_title
import com.quietgrid.shared.resources.sudoku_technique_3_body
import com.quietgrid.shared.resources.sudoku_technique_3_title
import com.quietgrid.shared.resources.sudoku_tip_1_body
import com.quietgrid.shared.resources.sudoku_tip_1_title
import com.quietgrid.shared.resources.sudoku_tip_2_body
import com.quietgrid.shared.resources.sudoku_tip_2_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun SudokuHowToPlay(goalRes: StringResource = Res.string.sudoku_how_to_play_goal) {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(goalRes))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.sudoku_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.WarningAmber, stringResource(Res.string.how_to_play_wrong_move_title))
    BodyText(stringResource(Res.string.sudoku_how_to_play_wrong_move))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.sudoku_rule_1_title, Res.string.sudoku_rule_1_body)
    RuleRow(2, Res.string.sudoku_rule_2_title, Res.string.sudoku_rule_2_body)
    RuleRow(3, Res.string.sudoku_rule_3_title, Res.string.sudoku_rule_3_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_techniques_title)) {
        TechniqueItem(Res.string.sudoku_technique_1_title, Res.string.sudoku_technique_1_body)
        TechniqueItem(Res.string.sudoku_technique_2_title, Res.string.sudoku_technique_2_body)
        TechniqueItem(Res.string.sudoku_technique_3_title, Res.string.sudoku_technique_3_body)
    }

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_tips_title)) {
        TechniqueItem(Res.string.sudoku_tip_1_title, Res.string.sudoku_tip_1_body)
        TechniqueItem(Res.string.sudoku_tip_2_title, Res.string.sudoku_tip_2_body)
    }

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.sudoku_how_to_play_scoring))
    }
}
