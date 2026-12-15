package com.quietgrid.app.games.themeclear

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.themeclear_difficulty_desc_easy
import com.quietgrid.shared.resources.themeclear_difficulty_desc_expert
import com.quietgrid.shared.resources.themeclear_difficulty_desc_hard
import com.quietgrid.shared.resources.themeclear_difficulty_desc_medium
import com.quietgrid.shared.resources.themeclear_quickstart_bullet_1
import com.quietgrid.shared.resources.themeclear_quickstart_bullet_2
import com.quietgrid.shared.resources.themeclear_quickstart_bullet_3
import com.quietgrid.shared.resources.themeclear_quickstart_goal
import com.quietgrid.shared.resources.themeclear_quickstart_hook
import com.quietgrid.shared.resources.themeclear_quickstep_1_body
import com.quietgrid.shared.resources.themeclear_quickstep_1_title
import com.quietgrid.shared.resources.themeclear_quickstep_2_body
import com.quietgrid.shared.resources.themeclear_quickstep_2_title
import com.quietgrid.shared.resources.themeclear_rule_1_title
import com.quietgrid.shared.resources.themeclear_rule_2_title
import com.quietgrid.shared.resources.themeclear_rule_3_title
import com.quietgrid.app.platform.defaultLanguage
import org.jetbrains.compose.resources.StringResource

val THEMECLEAR_SUPPORTED_LOCALES = setOf("en", "nl", "de", "es", "fr", "it", "pl", "pt")

fun currentThemeClearLocale(puzzleLanguageOverride: String): String {
    val candidate = puzzleLanguageOverride.ifEmpty { defaultLanguage() }
    return if (candidate in THEMECLEAR_SUPPORTED_LOCALES) candidate else "en"
}

fun themeClearDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.themeclear_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.themeclear_difficulty_desc_medium
    Difficulty.HARD -> Res.string.themeclear_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.themeclear_difficulty_desc_expert
}

val ThemeClearQuickStart = QuickStartContent(
    goalRes = Res.string.themeclear_quickstart_goal,
    bulletRes = listOf(
        Res.string.themeclear_quickstart_bullet_1,
        Res.string.themeclear_quickstart_bullet_2,
        Res.string.themeclear_quickstart_bullet_3,
    ),
    hookRes = Res.string.themeclear_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.themeclear_rule_1_title) { ThemeClearAnyOrderPicture() },
        QuickRule(Res.string.themeclear_rule_2_title) { ThemeClearThemeWordPicture() },
        QuickRule(Res.string.themeclear_rule_3_title) { ThemeClearTakeBackPicture() },
    ),
    steps = listOf(
        QuickStep(Res.string.themeclear_quickstep_1_title, Res.string.themeclear_quickstep_1_body) { ThemeClearAnyOrderPicture() },
        QuickStep(Res.string.themeclear_quickstep_2_title, Res.string.themeclear_quickstep_2_body) { ThemeClearTakeBackPicture() },
    ),
)
