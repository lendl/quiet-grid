package com.quietgrid.app.games.wordguess

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStartExample
import com.quietgrid.engine.wordguess.LetterState
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.wordguess_quickrule_absent
import com.quietgrid.shared.resources.wordguess_quickrule_correct
import com.quietgrid.shared.resources.wordguess_quickrule_present
import com.quietgrid.shared.resources.wordguess_quickstart_bullet_1
import com.quietgrid.shared.resources.wordguess_quickstart_bullet_2
import com.quietgrid.shared.resources.wordguess_quickstart_example_1_hint
import com.quietgrid.shared.resources.wordguess_quickstart_example_1_word
import com.quietgrid.shared.resources.wordguess_quickstart_example_2_hint
import com.quietgrid.shared.resources.wordguess_quickstart_example_2_word
import com.quietgrid.shared.resources.wordguess_quickstart_example_3_hint
import com.quietgrid.shared.resources.wordguess_quickstart_example_3_word
import com.quietgrid.shared.resources.wordguess_quickstart_goal
import com.quietgrid.shared.resources.wordguess_quickstart_hook

private fun wordGuessExampleVisual(word: String, highlightIndex: Int, highlightState: LetterState): @Composable () -> Unit = {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        word.forEachIndexed { index, letter ->
            val state = if (index == highlightIndex) highlightState else null
            WordGuessTile(letter = letter, state = state, isActiveRow = false, animateOnReveal = false, revealDelayMs = 0L)
        }
    }
}

val WordGuessQuickStart = QuickStartContent(
    goalRes = Res.string.wordguess_quickstart_goal,
    bulletRes = listOf(Res.string.wordguess_quickstart_bullet_1, Res.string.wordguess_quickstart_bullet_2),
    examples = listOf(
        QuickStartExample(
            Res.string.wordguess_quickstart_example_1_word,
            Res.string.wordguess_quickstart_example_1_hint,
            visual = wordGuessExampleVisual("COLOR", 2, LetterState.CORRECT),
        ),
        QuickStartExample(
            Res.string.wordguess_quickstart_example_2_word,
            Res.string.wordguess_quickstart_example_2_hint,
            visual = wordGuessExampleVisual("LIGHT", 1, LetterState.PRESENT),
        ),
        QuickStartExample(
            Res.string.wordguess_quickstart_example_3_word,
            Res.string.wordguess_quickstart_example_3_hint,
            visual = wordGuessExampleVisual("BROWN", 0, LetterState.ABSENT),
        ),
    ),
    hookRes = Res.string.wordguess_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.wordguess_quickrule_correct) { WordGuessQuickRulePicture("ART", 1, LetterState.CORRECT) },
        QuickRule(Res.string.wordguess_quickrule_present) { WordGuessQuickRulePicture("LIT", 1, LetterState.PRESENT) },
        QuickRule(Res.string.wordguess_quickrule_absent) { WordGuessQuickRulePicture("BRO", 0, LetterState.ABSENT) },
    ),
    tryIt = WordGuessTryIt,
)
