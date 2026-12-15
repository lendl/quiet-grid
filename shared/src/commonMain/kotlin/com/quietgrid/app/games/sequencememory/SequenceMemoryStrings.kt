package com.quietgrid.app.games.sequencememory

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.sequencememory_difficulty_desc_easy
import com.quietgrid.shared.resources.sequencememory_difficulty_desc_expert
import com.quietgrid.shared.resources.sequencememory_difficulty_desc_hard
import com.quietgrid.shared.resources.sequencememory_difficulty_desc_medium
import com.quietgrid.shared.resources.sequencememory_quickstart_bullet_1
import com.quietgrid.shared.resources.sequencememory_quickstart_bullet_2
import com.quietgrid.shared.resources.sequencememory_quickstart_bullet_3
import com.quietgrid.shared.resources.sequencememory_quickstart_goal
import com.quietgrid.shared.resources.sequencememory_quickstart_hook
import com.quietgrid.shared.resources.sequencememory_quickstep_1_body
import com.quietgrid.shared.resources.sequencememory_quickstep_1_title
import com.quietgrid.shared.resources.sequencememory_quickstep_2_body
import com.quietgrid.shared.resources.sequencememory_quickstep_2_title
import com.quietgrid.shared.resources.sequencememory_rule_1_title
import com.quietgrid.shared.resources.sequencememory_rule_2_title
import com.quietgrid.shared.resources.sequencememory_rule_3_title
import org.jetbrains.compose.resources.StringResource

fun sequenceMemoryDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.sequencememory_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.sequencememory_difficulty_desc_medium
    Difficulty.HARD -> Res.string.sequencememory_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.sequencememory_difficulty_desc_expert
}

val SequenceMemoryQuickStart = QuickStartContent(
    goalRes = Res.string.sequencememory_quickstart_goal,
    bulletRes = listOf(
        Res.string.sequencememory_quickstart_bullet_1,
        Res.string.sequencememory_quickstart_bullet_2,
        Res.string.sequencememory_quickstart_bullet_3,
    ),
    hookRes = Res.string.sequencememory_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.sequencememory_rule_1_title) { SequenceWatchPicture() },
        QuickRule(Res.string.sequencememory_rule_2_title) { SequenceRepeatPicture() },
        QuickRule(Res.string.sequencememory_rule_3_title) { SequenceGrowPicture() },
    ),
    steps = listOf(
        QuickStep(Res.string.sequencememory_quickstep_1_title, Res.string.sequencememory_quickstep_1_body) { SequenceWatchPicture() },
        QuickStep(Res.string.sequencememory_quickstep_2_title, Res.string.sequencememory_quickstep_2_body) { SequenceGrowPicture() },
    ),
)
