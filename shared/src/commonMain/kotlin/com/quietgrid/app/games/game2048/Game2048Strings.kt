package com.quietgrid.app.games.game2048

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.game2048_difficulty_desc_easy
import com.quietgrid.shared.resources.game2048_difficulty_desc_expert
import com.quietgrid.shared.resources.game2048_difficulty_desc_hard
import com.quietgrid.shared.resources.game2048_difficulty_desc_medium
import com.quietgrid.shared.resources.game2048_endless_rules_goal
import com.quietgrid.shared.resources.game2048_endless_rules_hook
import com.quietgrid.shared.resources.game2048_quickstart_bullet_1
import com.quietgrid.shared.resources.game2048_quickstart_bullet_2
import com.quietgrid.shared.resources.game2048_quickstart_bullet_3
import com.quietgrid.shared.resources.game2048_quickstart_goal
import com.quietgrid.shared.resources.game2048_quickstart_hook
import com.quietgrid.shared.resources.game2048_quickstep_1_body
import com.quietgrid.shared.resources.game2048_quickstep_2_body
import com.quietgrid.shared.resources.game2048_rule_1_title
import com.quietgrid.shared.resources.game2048_rule_2_title
import com.quietgrid.shared.resources.game2048_rule_3_title
import org.jetbrains.compose.resources.StringResource

fun game2048DifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.game2048_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.game2048_difficulty_desc_medium
    Difficulty.HARD -> Res.string.game2048_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.game2048_difficulty_desc_expert
}

val Game2048QuickStart = QuickStartContent(
    goalRes = Res.string.game2048_quickstart_goal,
    bulletRes = listOf(
        Res.string.game2048_quickstart_bullet_1,
        Res.string.game2048_quickstart_bullet_2,
        Res.string.game2048_quickstart_bullet_3,
    ),
    hookRes = Res.string.game2048_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.game2048_rule_1_title) { Game2048SlidePicture() },
        QuickRule(Res.string.game2048_rule_2_title) { Game2048MergePicture() },
        QuickRule(Res.string.game2048_rule_3_title) { Game2048OneMergePicture() },
    ),
    steps = listOf(
        QuickStep(Res.string.game2048_rule_1_title, Res.string.game2048_quickstep_1_body) { Game2048SlidePicture() },
        QuickStep(Res.string.game2048_rule_2_title, Res.string.game2048_quickstep_2_body) { Game2048MergePicture() },
    ),
)

val Game2048EndlessQuickStart = Game2048QuickStart.copy(
    goalRes = Res.string.game2048_endless_rules_goal,
    hookRes = Res.string.game2048_endless_rules_hook,
)
