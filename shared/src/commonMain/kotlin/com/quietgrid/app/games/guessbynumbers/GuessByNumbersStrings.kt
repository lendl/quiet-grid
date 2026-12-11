package com.quietgrid.app.games.guessbynumbers

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStartExample
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.guessbynumbers_difficulty_desc_easy
import com.quietgrid.shared.resources.guessbynumbers_difficulty_desc_expert
import com.quietgrid.shared.resources.guessbynumbers_difficulty_desc_hard
import com.quietgrid.shared.resources.guessbynumbers_difficulty_desc_medium
import com.quietgrid.shared.resources.guessbynumbers_exact_label
import com.quietgrid.shared.resources.guessbynumbers_matches_label
import com.quietgrid.shared.resources.guessbynumbers_quickstart_bullet_1
import com.quietgrid.shared.resources.guessbynumbers_quickstart_bullet_2
import com.quietgrid.shared.resources.guessbynumbers_quickstart_example_1_hint
import com.quietgrid.shared.resources.guessbynumbers_quickstart_example_1_word
import com.quietgrid.shared.resources.guessbynumbers_quickstart_goal
import com.quietgrid.shared.resources.guessbynumbers_quickstart_hook
import com.quietgrid.shared.resources.guessbynumbers_rule_1_title
import com.quietgrid.shared.resources.guessbynumbers_rule_2_title
import com.quietgrid.shared.resources.guessbynumbers_rule_3_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

fun guessByNumbersDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.guessbynumbers_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.guessbynumbers_difficulty_desc_medium
    Difficulty.HARD -> Res.string.guessbynumbers_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.guessbynumbers_difficulty_desc_expert
}

private val guessByNumbersExampleVisual: @Composable () -> Unit = {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        "wrong".forEach { letter -> GuessByNumbersLetterTile(letter = letter, isActiveRow = false) }
        GuessByNumbersNumberChip(stringResource(Res.string.guessbynumbers_matches_label), 4)
        GuessByNumbersNumberChip(stringResource(Res.string.guessbynumbers_exact_label), 2)
    }
}

val GuessByNumbersQuickStart = QuickStartContent(
    goalRes = Res.string.guessbynumbers_quickstart_goal,
    bulletRes = listOf(Res.string.guessbynumbers_quickstart_bullet_1, Res.string.guessbynumbers_quickstart_bullet_2),
    examples = listOf(
        QuickStartExample(
            Res.string.guessbynumbers_quickstart_example_1_word,
            Res.string.guessbynumbers_quickstart_example_1_hint,
            visual = guessByNumbersExampleVisual,
        ),
    ),
    hookRes = Res.string.guessbynumbers_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.guessbynumbers_rule_1_title) { GuessByNumbersNumberChip(stringResource(Res.string.guessbynumbers_matches_label), 4) },
        QuickRule(Res.string.guessbynumbers_rule_2_title) { GuessByNumbersNumberChip(stringResource(Res.string.guessbynumbers_exact_label), 2) },
        QuickRule(Res.string.guessbynumbers_rule_3_title) { GuessByNumbersTenGuessesPicture() },
    ),
    tryIt = GuessByNumbersTryIt,
)

@Composable
private fun GuessByNumbersTenGuessesPicture() {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(2) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(5) { Box(Modifier.size(8.dp).background(MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(2.dp))) }
            }
        }
    }
}
