package com.quietgrid.app.games.wordguess

import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.engine.wordguess.LetterState
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.wordguess_quickrule_absent
import com.quietgrid.shared.resources.wordguess_quickrule_correct
import com.quietgrid.shared.resources.wordguess_quickrule_present
import com.quietgrid.shared.resources.wordguess_quickstart_bullet_1
import com.quietgrid.shared.resources.wordguess_quickstart_bullet_2
import com.quietgrid.shared.resources.wordguess_quickstart_goal
import com.quietgrid.shared.resources.wordguess_quickstart_hook
import com.quietgrid.shared.resources.wordguess_quickstep_1_body
import com.quietgrid.shared.resources.wordguess_quickstep_1_title
import com.quietgrid.shared.resources.wordguess_quickstep_2_body
import com.quietgrid.shared.resources.wordguess_rule_1_title

val WordGuessQuickStart = QuickStartContent(
    goalRes = Res.string.wordguess_quickstart_goal,
    bulletRes = listOf(Res.string.wordguess_quickstart_bullet_1, Res.string.wordguess_quickstart_bullet_2),
    hookRes = Res.string.wordguess_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.wordguess_quickrule_correct) { WordGuessQuickRulePicture("ART", 1, LetterState.CORRECT) },
        QuickRule(Res.string.wordguess_quickrule_present) { WordGuessQuickRulePicture("LIT", 1, LetterState.PRESENT) },
        QuickRule(Res.string.wordguess_quickrule_absent) { WordGuessQuickRulePicture("BRO", 0, LetterState.ABSENT) },
    ),
    steps = listOf(
        QuickStep(Res.string.wordguess_quickstep_1_title, Res.string.wordguess_quickstep_1_body) { WordGuessTypedRowPicture("CRANE") },
        QuickStep(Res.string.wordguess_rule_1_title, Res.string.wordguess_quickstep_2_body) {
            WordGuessScoredRowPicture(
                "CRANE",
                listOf(LetterState.CORRECT, LetterState.ABSENT, LetterState.PRESENT, LetterState.ABSENT, LetterState.ABSENT),
            )
        },
    ),
)
