package com.quietgrid.app.games.wordsearch

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.wordsearch_difficulty_desc_easy
import com.quietgrid.shared.resources.wordsearch_difficulty_desc_expert
import com.quietgrid.shared.resources.wordsearch_difficulty_desc_hard
import com.quietgrid.shared.resources.wordsearch_difficulty_desc_medium
import com.quietgrid.shared.resources.wordsearch_quickstart_bullet_1
import com.quietgrid.shared.resources.wordsearch_quickstart_bullet_2
import com.quietgrid.shared.resources.wordsearch_quickstart_bullet_3
import com.quietgrid.shared.resources.wordsearch_quickstart_goal
import com.quietgrid.shared.resources.wordsearch_quickstart_hook
import com.quietgrid.shared.resources.wordsearch_quickstep_1_body
import com.quietgrid.shared.resources.wordsearch_quickstep_2_body
import com.quietgrid.shared.resources.wordsearch_quickstep_2_title
import com.quietgrid.shared.resources.wordsearch_rule_1_title
import com.quietgrid.shared.resources.wordsearch_rule_2_title
import com.quietgrid.shared.resources.wordsearch_rule_3_title
import org.jetbrains.compose.resources.StringResource

fun wordSearchDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.wordsearch_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.wordsearch_difficulty_desc_medium
    Difficulty.HARD -> Res.string.wordsearch_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.wordsearch_difficulty_desc_expert
}

val WordSearchQuickStart = QuickStartContent(
    goalRes = Res.string.wordsearch_quickstart_goal,
    bulletRes = listOf(
        Res.string.wordsearch_quickstart_bullet_1,
        Res.string.wordsearch_quickstart_bullet_2,
        Res.string.wordsearch_quickstart_bullet_3,
    ),
    hookRes = Res.string.wordsearch_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.wordsearch_rule_1_title) { WordSearchStraightLinePicture() },
        QuickRule(Res.string.wordsearch_rule_2_title) { WordSearchLeftoverPicture() },
        QuickRule(Res.string.wordsearch_rule_3_title) { WordSearchReadingOrderPicture() },
    ),
    steps = listOf(
        QuickStep(Res.string.wordsearch_rule_1_title, Res.string.wordsearch_quickstep_1_body) { WordSearchStraightLinePicture() },
        QuickStep(Res.string.wordsearch_quickstep_2_title, Res.string.wordsearch_quickstep_2_body) { WordSearchLeftoverPicture() },
    ),
)
