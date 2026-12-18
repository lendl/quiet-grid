package com.quietgrid.app.games.cryptarithm

import com.quietgrid.engine.cryptarithm.CryptarithmHint
import com.quietgrid.engine.cryptarithm.CryptarithmOperator
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry
import com.quietgrid.engine.cryptarithm.CryptarithmStep
import com.quietgrid.engine.cryptarithm.CryptarithmTechnique
import com.quietgrid.engine.cryptarithm.equations
import com.quietgrid.engine.cryptarithm.formatCryptarithmEquation
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.cryptarithm_hint_broken_body
import com.quietgrid.shared.resources.cryptarithm_hint_broken_title
import com.quietgrid.shared.resources.cryptarithm_hint_dead_end_body
import com.quietgrid.shared.resources.cryptarithm_hint_dead_end_title
import com.quietgrid.shared.resources.cryptarithm_hint_derived_body
import com.quietgrid.shared.resources.cryptarithm_hint_fixed_body
import com.quietgrid.shared.resources.cryptarithm_hint_fixed_plain_body
import com.quietgrid.shared.resources.cryptarithm_hint_free_choice_body
import com.quietgrid.shared.resources.cryptarithm_hint_removed_body
import com.quietgrid.shared.resources.cryptarithm_hint_removed_plain_body
import com.quietgrid.shared.resources.cryptarithm_hint_what_if_body
import com.quietgrid.shared.resources.cryptarithm_hint_what_if_direct_body
import com.quietgrid.shared.resources.cryptarithm_hint_what_if_stuck_body
import com.quietgrid.shared.resources.cryptarithm_technique_carry_cases
import com.quietgrid.shared.resources.cryptarithm_technique_carry_chain
import com.quietgrid.shared.resources.cryptarithm_technique_case_check
import com.quietgrid.shared.resources.cryptarithm_technique_casting_out_nines
import com.quietgrid.shared.resources.cryptarithm_technique_column_check
import com.quietgrid.shared.resources.cryptarithm_technique_column_work_out
import com.quietgrid.shared.resources.cryptarithm_technique_divisibility
import com.quietgrid.shared.resources.cryptarithm_technique_free_choice
import com.quietgrid.shared.resources.cryptarithm_technique_leading_one
import com.quietgrid.shared.resources.cryptarithm_technique_letter_pair
import com.quietgrid.shared.resources.cryptarithm_technique_odd_and_even
import com.quietgrid.shared.resources.cryptarithm_technique_only_digit_left
import com.quietgrid.shared.resources.cryptarithm_technique_only_letter_left
import com.quietgrid.shared.resources.cryptarithm_technique_power_digits
import com.quietgrid.shared.resources.cryptarithm_technique_reversal
import com.quietgrid.shared.resources.cryptarithm_technique_same_digit_numbers
import com.quietgrid.shared.resources.cryptarithm_technique_size_check
import com.quietgrid.shared.resources.cryptarithm_technique_squares
import com.quietgrid.shared.resources.cryptarithm_technique_units_digit
import com.quietgrid.shared.resources.cryptarithm_technique_what_if
import com.quietgrid.shared.resources.cryptarithm_technique_work_it_out
import com.quietgrid.shared.resources.cryptarithm_technique_zero_and_one
import org.jetbrains.compose.resources.StringResource

data class CryptarithmHintCopy(val titleRes: StringResource, val bodyRes: StringResource, val args: List<Any>)

data class CryptarithmHighlight(val equations: Set<Int>, val letters: Set<Char>)

fun cryptarithmTechniqueTitleRes(technique: CryptarithmTechnique): StringResource = when (technique) {
    CryptarithmTechnique.ONLY_DIGIT_LEFT -> Res.string.cryptarithm_technique_only_digit_left
    CryptarithmTechnique.ONLY_LETTER_LEFT -> Res.string.cryptarithm_technique_only_letter_left
    CryptarithmTechnique.WORK_IT_OUT -> Res.string.cryptarithm_technique_work_it_out
    CryptarithmTechnique.COLUMN_WORK_OUT -> Res.string.cryptarithm_technique_column_work_out
    CryptarithmTechnique.COLUMN_CHECK -> Res.string.cryptarithm_technique_column_check
    CryptarithmTechnique.LEADING_ONE -> Res.string.cryptarithm_technique_leading_one
    CryptarithmTechnique.REVERSAL -> Res.string.cryptarithm_technique_reversal
    CryptarithmTechnique.ZERO_AND_ONE -> Res.string.cryptarithm_technique_zero_and_one
    CryptarithmTechnique.SQUARES -> Res.string.cryptarithm_technique_squares
    CryptarithmTechnique.UNITS_DIGIT -> Res.string.cryptarithm_technique_units_digit
    CryptarithmTechnique.ODD_AND_EVEN -> Res.string.cryptarithm_technique_odd_and_even
    CryptarithmTechnique.LETTER_PAIR -> Res.string.cryptarithm_technique_letter_pair
    CryptarithmTechnique.CARRY_CASES -> Res.string.cryptarithm_technique_carry_cases
    CryptarithmTechnique.SIZE_CHECK -> Res.string.cryptarithm_technique_size_check
    CryptarithmTechnique.CASE_CHECK -> Res.string.cryptarithm_technique_case_check
    CryptarithmTechnique.SAME_DIGIT_NUMBERS -> Res.string.cryptarithm_technique_same_digit_numbers
    CryptarithmTechnique.DIVISIBILITY -> Res.string.cryptarithm_technique_divisibility
    CryptarithmTechnique.CASTING_OUT_NINES -> Res.string.cryptarithm_technique_casting_out_nines
    CryptarithmTechnique.CARRY_CHAIN -> Res.string.cryptarithm_technique_carry_chain
    CryptarithmTechnique.POWER_DIGITS -> Res.string.cryptarithm_technique_power_digits
    CryptarithmTechnique.WHAT_IF -> Res.string.cryptarithm_technique_what_if
    CryptarithmTechnique.FREE_CHOICE -> Res.string.cryptarithm_technique_free_choice
}

private fun cryptarithmDisplayText(ascii: String): String =
    ascii.replace("sqrt(", "√(").map { char ->
        CryptarithmOperator.entries.firstOrNull { it.ascii == char }?.display ?: char
    }.joinToString("")

fun cryptarithmHintMessage(hint: CryptarithmHint, entry: CryptarithmPuzzleEntry): CryptarithmHintCopy {
    val equations = entry.equations()
    val line = { index: Int -> formatCryptarithmEquation(equations[index], display = true) }
    return when (hint) {
        is CryptarithmHint.BrokenEquation ->
            CryptarithmHintCopy(Res.string.cryptarithm_hint_broken_title, Res.string.cryptarithm_hint_broken_body, emptyList())
        is CryptarithmHint.DeadEnd ->
            CryptarithmHintCopy(Res.string.cryptarithm_hint_dead_end_title, Res.string.cryptarithm_hint_dead_end_body, listOf(hint.letter.toString()))
        is CryptarithmHint.FreeChoice -> CryptarithmHintCopy(
            Res.string.cryptarithm_technique_free_choice,
            Res.string.cryptarithm_hint_free_choice_body,
            listOf(hint.letter.toString(), hint.digit),
        )
        is CryptarithmHint.Step -> stepCopy(hint.step, line)
    }
}

private fun stepCopy(step: CryptarithmStep, line: (Int) -> String): CryptarithmHintCopy {
    val title = cryptarithmTechniqueTitleRes(step.technique)
    val equation = step.equationIndex.takeIf { it >= 0 }
    val derived = step.derivedText
    val fixed = step.fixed.entries.minByOrNull { it.key }
    val removed = step.removed.entries.minByOrNull { it.key }
    return when {
        step.technique == CryptarithmTechnique.WHAT_IF -> whatIfCopy(step, line)
        derived != null && equation != null ->
            CryptarithmHintCopy(title, Res.string.cryptarithm_hint_derived_body, listOf(line(equation), cryptarithmDisplayText(derived)))
        fixed != null && equation != null ->
            CryptarithmHintCopy(title, Res.string.cryptarithm_hint_fixed_body, listOf(line(equation), fixed.key.toString(), fixed.value))
        fixed != null ->
            CryptarithmHintCopy(title, Res.string.cryptarithm_hint_fixed_plain_body, listOf(fixed.key.toString(), fixed.value))
        removed != null && equation != null -> CryptarithmHintCopy(
            title,
            Res.string.cryptarithm_hint_removed_body,
            listOf(line(equation), removed.key.toString(), removed.value.sorted().joinToString(", ")),
        )
        else -> CryptarithmHintCopy(
            title,
            Res.string.cryptarithm_hint_removed_plain_body,
            listOf(removed?.key?.toString().orEmpty(), removed?.value.orEmpty().sorted().joinToString(", ")),
        )
    }
}

private fun whatIfCopy(step: CryptarithmStep, line: (Int) -> String): CryptarithmHintCopy {
    val title = cryptarithmTechniqueTitleRes(CryptarithmTechnique.WHAT_IF)
    val tested = step.removed.entries.firstOrNull()
    val letter = (step.testedLetter ?: tested?.key)?.toString().orEmpty()
    val digit = step.testedDigit ?: tested?.value?.firstOrNull() ?: 0
    val broken = step.brokenEquationIndex
    return when {
        broken == null -> CryptarithmHintCopy(title, Res.string.cryptarithm_hint_what_if_stuck_body, listOf(letter, digit))
        step.forced.isEmpty() ->
            CryptarithmHintCopy(title, Res.string.cryptarithm_hint_what_if_direct_body, listOf(letter, digit, line(broken)))
        else -> CryptarithmHintCopy(
            title,
            Res.string.cryptarithm_hint_what_if_body,
            listOf(letter, digit, step.forced.joinToString(", ") { "${it.first} = ${it.second}" }, line(broken)),
        )
    }
}

fun cryptarithmHintHighlight(hint: CryptarithmHint): CryptarithmHighlight = when (hint) {
    is CryptarithmHint.BrokenEquation -> CryptarithmHighlight(setOf(hint.equationIndex), emptySet())
    is CryptarithmHint.DeadEnd -> CryptarithmHighlight(emptySet(), setOf(hint.letter))
    is CryptarithmHint.FreeChoice -> CryptarithmHighlight(emptySet(), setOf(hint.letter))
    is CryptarithmHint.Step -> CryptarithmHighlight(
        equations = setOfNotNull(hint.step.equationIndex.takeIf { it >= 0 }, hint.step.brokenEquationIndex),
        letters = hint.step.fixed.keys + hint.step.removed.keys + setOfNotNull(hint.step.testedLetter),
    )
}
