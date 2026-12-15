package com.quietgrid.app.games.circuit

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.engine.circuit.CircuitHint
import com.quietgrid.engine.circuit.CircuitTechnique
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.circuit_difficulty_desc_easy
import com.quietgrid.shared.resources.circuit_difficulty_desc_expert
import com.quietgrid.shared.resources.circuit_difficulty_desc_hard
import com.quietgrid.shared.resources.circuit_difficulty_desc_medium
import com.quietgrid.shared.resources.circuit_hint_body_dead_end
import com.quietgrid.shared.resources.circuit_hint_body_edge_match
import com.quietgrid.shared.resources.circuit_hint_body_fallback
import com.quietgrid.shared.resources.circuit_hint_body_mistake
import com.quietgrid.shared.resources.circuit_hint_body_no_loop
import com.quietgrid.shared.resources.circuit_hint_body_what_if
import com.quietgrid.shared.resources.circuit_hint_title_mistake
import com.quietgrid.shared.resources.circuit_hint_title_turn
import com.quietgrid.shared.resources.circuit_quickstart_bullet_1
import com.quietgrid.shared.resources.circuit_quickstart_bullet_2
import com.quietgrid.shared.resources.circuit_quickstart_bullet_3
import com.quietgrid.shared.resources.circuit_quickstart_goal
import com.quietgrid.shared.resources.circuit_quickstart_hook
import com.quietgrid.shared.resources.circuit_quickstep_1_body
import com.quietgrid.shared.resources.circuit_quickstep_2_body
import com.quietgrid.shared.resources.circuit_quickstep_2_title
import com.quietgrid.shared.resources.circuit_rule_1_title
import com.quietgrid.shared.resources.circuit_rule_2_title
import com.quietgrid.shared.resources.circuit_rule_3_title
import org.jetbrains.compose.resources.StringResource

fun circuitDifficultyDescriptionRes(difficulty: Difficulty): StringResource = when (difficulty) {
    Difficulty.EASY -> Res.string.circuit_difficulty_desc_easy
    Difficulty.MEDIUM -> Res.string.circuit_difficulty_desc_medium
    Difficulty.HARD -> Res.string.circuit_difficulty_desc_hard
    Difficulty.EXPERT -> Res.string.circuit_difficulty_desc_expert
}

fun circuitHintTitleRes(hint: CircuitHint): StringResource =
    if (hint.isMistake) Res.string.circuit_hint_title_mistake else Res.string.circuit_hint_title_turn

fun circuitHintBodyRes(hint: CircuitHint): StringResource = when {
    hint.isMistake -> Res.string.circuit_hint_body_mistake
    else -> when (hint.technique) {
        CircuitTechnique.EDGE_MATCH -> Res.string.circuit_hint_body_edge_match
        CircuitTechnique.NO_LOOP -> Res.string.circuit_hint_body_no_loop
        CircuitTechnique.DEAD_END -> Res.string.circuit_hint_body_dead_end
        CircuitTechnique.CONTRADICTION -> Res.string.circuit_hint_body_what_if
        null -> Res.string.circuit_hint_body_fallback
    }
}

val CircuitQuickStart = QuickStartContent(
    goalRes = Res.string.circuit_quickstart_goal,
    bulletRes = listOf(
        Res.string.circuit_quickstart_bullet_1,
        Res.string.circuit_quickstart_bullet_2,
        Res.string.circuit_quickstart_bullet_3,
    ),
    hookRes = Res.string.circuit_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.circuit_rule_1_title) { CircuitJoinPicture() },
        QuickRule(Res.string.circuit_rule_2_title) { CircuitNoLooseEndsPicture() },
        QuickRule(Res.string.circuit_rule_3_title) { CircuitNoLoopsPicture() },
    ),
    steps = listOf(
        QuickStep(Res.string.circuit_rule_1_title, Res.string.circuit_quickstep_1_body) { CircuitJoinPicture() },
        QuickStep(Res.string.circuit_quickstep_2_title, Res.string.circuit_quickstep_2_body) { CircuitNoLooseEndsPicture() },
    ),
)
