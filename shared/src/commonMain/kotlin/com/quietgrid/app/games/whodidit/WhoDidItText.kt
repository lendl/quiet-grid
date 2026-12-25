package com.quietgrid.app.games.whodidit

import com.quietgrid.engine.whodidit.WHODIDIT_THEMES
import com.quietgrid.engine.whodidit.WhoDidItCategory
import com.quietgrid.engine.whodidit.WhoDidItClue
import com.quietgrid.engine.whodidit.WhoDidItMark
import com.quietgrid.engine.whodidit.WhoDidItPuzzleEntry
import com.quietgrid.engine.whodidit.WhoDidItRef
import com.quietgrid.engine.whodidit.WhoDidItSource
import com.quietgrid.engine.whodidit.WhoDidItStep
import com.quietgrid.engine.whodidit.WhoDidItTechnique
import com.quietgrid.engine.whodidit.WhoDidItTrait
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.whodidit_category_item
import com.quietgrid.shared.resources.whodidit_category_motive
import com.quietgrid.shared.resources.whodidit_category_place
import com.quietgrid.shared.resources.whodidit_category_suspect
import com.quietgrid.shared.resources.whodidit_crime_suspect
import com.quietgrid.shared.resources.whodidit_either_suspects_item
import com.quietgrid.shared.resources.whodidit_either_suspects_motive
import com.quietgrid.shared.resources.whodidit_either_suspects_place
import com.quietgrid.shared.resources.whodidit_hint_action_no
import com.quietgrid.shared.resources.whodidit_hint_action_yes
import com.quietgrid.shared.resources.whodidit_hint_body_clues
import com.quietgrid.shared.resources.whodidit_hint_body_grid
import com.quietgrid.shared.resources.whodidit_hint_body_statements
import com.quietgrid.shared.resources.whodidit_hint_clue_direct_title
import com.quietgrid.shared.resources.whodidit_hint_clue_propagation_title
import com.quietgrid.shared.resources.whodidit_hint_contradiction_title
import com.quietgrid.shared.resources.whodidit_hint_first
import com.quietgrid.shared.resources.whodidit_hint_incompatible_title
import com.quietgrid.shared.resources.whodidit_hint_liar_hypothesis_title
import com.quietgrid.shared.resources.whodidit_hint_single_title
import com.quietgrid.shared.resources.whodidit_hint_statement_check_title
import com.quietgrid.shared.resources.whodidit_hint_trait_direct_title
import com.quietgrid.shared.resources.whodidit_hint_transitive_title
import com.quietgrid.shared.resources.whodidit_rel1_item
import com.quietgrid.shared.resources.whodidit_rel1_item_either
import com.quietgrid.shared.resources.whodidit_rel1_item_not
import com.quietgrid.shared.resources.whodidit_rel1_motive
import com.quietgrid.shared.resources.whodidit_rel1_motive_either
import com.quietgrid.shared.resources.whodidit_rel1_motive_not
import com.quietgrid.shared.resources.whodidit_rel1_place
import com.quietgrid.shared.resources.whodidit_rel1_place_either
import com.quietgrid.shared.resources.whodidit_rel1_place_not
import com.quietgrid.shared.resources.whodidit_rel_item
import com.quietgrid.shared.resources.whodidit_rel_item_either
import com.quietgrid.shared.resources.whodidit_rel_item_not
import com.quietgrid.shared.resources.whodidit_rel_motive
import com.quietgrid.shared.resources.whodidit_rel_motive_either
import com.quietgrid.shared.resources.whodidit_rel_motive_not
import com.quietgrid.shared.resources.whodidit_rel_place
import com.quietgrid.shared.resources.whodidit_rel_place_either
import com.quietgrid.shared.resources.whodidit_rel_place_not
import com.quietgrid.shared.resources.whodidit_sentence
import com.quietgrid.shared.resources.whodidit_statement
import com.quietgrid.shared.resources.whodidit_subject_item
import com.quietgrid.shared.resources.whodidit_subject_motive
import com.quietgrid.shared.resources.whodidit_subject_place
import org.jetbrains.compose.resources.ResourceEnvironment
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.getStringArray

private class RelationRes(val plain: StringResource, val negated: StringResource, val either: StringResource)

private val SUSPECT_EITHERS: Map<WhoDidItCategory, StringResource> = mapOf(
    WhoDidItCategory.PLACE to Res.string.whodidit_either_suspects_place,
    WhoDidItCategory.ITEM to Res.string.whodidit_either_suspects_item,
    WhoDidItCategory.MOTIVE to Res.string.whodidit_either_suspects_motive,
)

private val RELATIONS: Map<WhoDidItCategory, RelationRes> = mapOf(
    WhoDidItCategory.PLACE to RelationRes(Res.string.whodidit_rel_place, Res.string.whodidit_rel_place_not, Res.string.whodidit_rel_place_either),
    WhoDidItCategory.ITEM to RelationRes(Res.string.whodidit_rel_item, Res.string.whodidit_rel_item_not, Res.string.whodidit_rel_item_either),
    WhoDidItCategory.MOTIVE to RelationRes(Res.string.whodidit_rel_motive, Res.string.whodidit_rel_motive_not, Res.string.whodidit_rel_motive_either),
)

private val FIRST_PERSON_RELATIONS: Map<WhoDidItCategory, RelationRes> = mapOf(
    WhoDidItCategory.PLACE to RelationRes(Res.string.whodidit_rel1_place, Res.string.whodidit_rel1_place_not, Res.string.whodidit_rel1_place_either),
    WhoDidItCategory.ITEM to RelationRes(Res.string.whodidit_rel1_item, Res.string.whodidit_rel1_item_not, Res.string.whodidit_rel1_item_either),
    WhoDidItCategory.MOTIVE to RelationRes(Res.string.whodidit_rel1_motive, Res.string.whodidit_rel1_motive_not, Res.string.whodidit_rel1_motive_either),
)

private val SUBJECTS: Map<WhoDidItCategory, StringResource> = mapOf(
    WhoDidItCategory.PLACE to Res.string.whodidit_subject_place,
    WhoDidItCategory.ITEM to Res.string.whodidit_subject_item,
    WhoDidItCategory.MOTIVE to Res.string.whodidit_subject_motive,
)

private val CATEGORY_LABELS: Map<WhoDidItCategory, StringResource> = mapOf(
    WhoDidItCategory.SUSPECT to Res.string.whodidit_category_suspect,
    WhoDidItCategory.PLACE to Res.string.whodidit_category_place,
    WhoDidItCategory.ITEM to Res.string.whodidit_category_item,
    WhoDidItCategory.MOTIVE to Res.string.whodidit_category_motive,
)

private val HINT_TITLES: Map<WhoDidItTechnique, StringResource> = mapOf(
    WhoDidItTechnique.CLUE_DIRECT to Res.string.whodidit_hint_clue_direct_title,
    WhoDidItTechnique.TRAIT_DIRECT to Res.string.whodidit_hint_trait_direct_title,
    WhoDidItTechnique.SINGLE to Res.string.whodidit_hint_single_title,
    WhoDidItTechnique.TRANSITIVE to Res.string.whodidit_hint_transitive_title,
    WhoDidItTechnique.CLUE_PROPAGATION to Res.string.whodidit_hint_clue_propagation_title,
    WhoDidItTechnique.INCOMPATIBLE to Res.string.whodidit_hint_incompatible_title,
    WhoDidItTechnique.STATEMENT_CHECK to Res.string.whodidit_hint_statement_check_title,
    WhoDidItTechnique.LIAR_HYPOTHESIS to Res.string.whodidit_hint_liar_hypothesis_title,
    WhoDidItTechnique.CONTRADICTION to Res.string.whodidit_hint_contradiction_title,
)

class WhoDidItText private constructor(
    private val environment: ResourceEnvironment,
    private val puzzle: WhoDidItPuzzleEntry,
    private val names: Map<WhoDidItCategory, List<String>>,
    private val placePreps: List<String>,
    private val categoryLabels: Map<WhoDidItCategory, String>,
    private val traitLabels: Map<WhoDidItTrait, String>,
) {
    private val themeDef = WHODIDIT_THEMES.first { it.id == puzzle.theme }
    private val caseRes = WHODIDIT_THEME_RES.getValue(puzzle.theme).cases[puzzle.case]

    private var themeTitleText = ""
    private var caseTitleText = ""
    private var caseQuestionText = ""
    private var clueTexts: List<String> = emptyList()
    private var statementTexts: List<String> = emptyList()

    private suspend fun loadFixedTexts(themeRes: WhoDidItThemeRes) {
        themeTitleText = str(themeRes.title)
        caseTitleText = str(caseRes.title)
        caseQuestionText = str(caseRes.question)
        clueTexts = puzzle.clues.map { renderBody(it, null) + "." }
        statementTexts = puzzle.statements.map { statement ->
            str(Res.string.whodidit_statement, entryName(WhoDidItRef(0, statement.s)), renderBody(statement.clue, statement.s))
        }
    }

    companion object {
        suspend fun load(environment: ResourceEnvironment, puzzle: WhoDidItPuzzleEntry): WhoDidItText {
            val themeRes = WHODIDIT_THEME_RES.getValue(puzzle.theme)
            val text = WhoDidItText(
                environment = environment,
                puzzle = puzzle,
                names = mapOf(
                    WhoDidItCategory.SUSPECT to getStringArray(environment, themeRes.suspects),
                    WhoDidItCategory.PLACE to getStringArray(environment, themeRes.places),
                    WhoDidItCategory.ITEM to getStringArray(environment, themeRes.items),
                    WhoDidItCategory.MOTIVE to getStringArray(environment, themeRes.motives),
                ),
                placePreps = getStringArray(environment, themeRes.placePreps),
                categoryLabels = CATEGORY_LABELS.mapValues { getString(environment, it.value) },
                traitLabels = WHODIDIT_TRAIT_RES.mapValues { getString(environment, it.value.label) },
            )
            text.loadFixedTexts(themeRes)
            return text
        }
    }

    private fun categoryOf(ref: WhoDidItRef) = WhoDidItCategory.entries[ref.category]

    private fun poolIndex(ref: WhoDidItRef) = puzzle.entries[ref.category][ref.slot]

    private fun cap(text: String) = text.replaceFirstChar { it.titlecase() }

    private suspend fun str(id: StringResource, vararg args: Any): String = getString(environment, id, *args)

    fun entryName(ref: WhoDidItRef): String = names.getValue(categoryOf(ref))[poolIndex(ref)]

    private fun inSentence(ref: WhoDidItRef): String {
        val name = entryName(ref)
        return if (categoryOf(ref) == WhoDidItCategory.MOTIVE) name.lowercase() else name
    }

    private fun args(ref: WhoDidItRef): List<String> =
        if (categoryOf(ref) == WhoDidItCategory.PLACE) listOf(placePreps[poolIndex(ref)], inSentence(ref))
        else listOf(inSentence(ref))

    fun categoryLabel(category: WhoDidItCategory): String = categoryLabels.getValue(category)

    private fun traitsOf(ref: WhoDidItRef): List<WhoDidItTrait> =
        themeDef.pools.getValue(categoryOf(ref))[poolIndex(ref)].sortedBy { it.ordinal }

    fun traitIcons(ref: WhoDidItRef): String =
        traitsOf(ref).joinToString("") { WHODIDIT_TRAIT_RES.getValue(it).icon }

    fun cardLines(ref: WhoDidItRef): List<String> =
        traitsOf(ref).map { trait -> "${WHODIDIT_TRAIT_RES.getValue(trait).icon} ${traitLabels.getValue(trait)}" }

    fun themeTitle(): String = themeTitleText

    fun caseTitle(): String = caseTitleText

    fun caseQuestion(): String = caseQuestionText

    private suspend fun culpritNoun() = str(caseRes.culpritNoun)

    private suspend fun subject(ref: WhoDidItRef): String =
        if (ref.category == 0) entryName(ref) else str(SUBJECTS.getValue(categoryOf(ref)), *args(ref).toTypedArray())

    private suspend fun sentence(subject: String, predicate: String) = cap(str(Res.string.whodidit_sentence, subject, predicate))

    private suspend fun relation(speakerFirstPerson: Boolean, other: WhoDidItRef, negated: Boolean): String {
        val table = if (speakerFirstPerson) FIRST_PERSON_RELATIONS else RELATIONS
        val rel = table.getValue(categoryOf(other))
        return str(if (negated) rel.negated else rel.plain, *args(other).toTypedArray())
    }

    private suspend fun renderBody(clue: WhoDidItClue, speaker: Int?): String {
        fun firstPerson(ref: WhoDidItRef) = speaker != null && ref.category == 0 && ref.slot == speaker
        return when (clue) {
            is WhoDidItClue.Same -> twoRef(clue.a, clue.b, false, ::firstPerson)
            is WhoDidItClue.NotSame -> twoRef(clue.a, clue.b, true, ::firstPerson)
            is WhoDidItClue.Either -> {
                if (clue.b.category == 0) {
                    val optionArgs = listOf(entryName(clue.b), entryName(clue.c)) + args(clue.a)
                    cap(str(SUSPECT_EITHERS.getValue(categoryOf(clue.a)), *optionArgs.toTypedArray()))
                } else {
                    val rel = (if (firstPerson(clue.a)) FIRST_PERSON_RELATIONS else RELATIONS).getValue(categoryOf(clue.b))
                    val text = str(rel.either, *(args(clue.b) + args(clue.c)).toTypedArray())
                    if (firstPerson(clue.a)) cap(text) else sentence(subject(clue.a), text).removeSuffix(".")
                }
            }
            is WhoDidItClue.HasTrait -> traitBody(clue.a, clue.trait, true, firstPerson(clue.a))
            is WhoDidItClue.LacksTrait -> traitBody(clue.a, clue.trait, false, firstPerson(clue.a))
            is WhoDidItClue.Crime -> crimeBody(clue.e)
            is WhoDidItClue.CrimeTrait -> {
                val traitRes = WHODIDIT_TRAIT_RES.getValue(clue.trait)
                sentence(culpritNoun(), str(traitRes.predicate)).removeSuffix(".")
            }
        }
    }

    private suspend fun twoRef(a: WhoDidItRef, b: WhoDidItRef, negated: Boolean, firstPerson: (WhoDidItRef) -> Boolean): String {
        val (subjectRef, other) = if (b.category < a.category) b to a else a to b
        val relationText = relation(firstPerson(subjectRef), other, negated)
        return if (firstPerson(subjectRef)) cap(relationText)
        else sentence(subject(subjectRef), relationText).removeSuffix(".")
    }

    private fun oppositeOf(trait: WhoDidItTrait): WhoDidItTrait? {
        val siblings = WhoDidItTrait.entries.filter { it.category == trait.category && it.dimension == trait.dimension }
        return if (siblings.size == 2) siblings.first { it != trait } else null
    }

    private suspend fun traitBody(ref: WhoDidItRef, trait: WhoDidItTrait, holds: Boolean, firstPerson: Boolean): String {
        val opposite = if (holds) null else oppositeOf(trait)
        val traitRes = WHODIDIT_TRAIT_RES.getValue(opposite ?: trait)
        val positive = holds || opposite != null
        return if (firstPerson) {
            cap(str(if (positive) traitRes.firstPerson else traitRes.firstPersonNeg))
        } else {
            sentence(subject(ref), str(if (positive) traitRes.predicate else traitRes.negPredicate)).removeSuffix(".")
        }
    }

    private suspend fun crimeBody(ref: WhoDidItRef): String = cap(
        when (categoryOf(ref)) {
            WhoDidItCategory.SUSPECT -> str(Res.string.whodidit_crime_suspect, entryName(ref), culpritNoun())
            WhoDidItCategory.PLACE -> str(caseRes.crimePlace, *args(ref).toTypedArray())
            WhoDidItCategory.ITEM -> str(caseRes.crimeItem, inSentence(ref))
            WhoDidItCategory.MOTIVE -> str(caseRes.crimeMotive, inSentence(ref))
        },
    )

    fun clue(index: Int): String = clueTexts[index]

    fun statement(index: Int): String = statementTexts[index]

    suspend fun reveal(): String {
        val culprit = WhoDidItRef(0, puzzle.culprit)
        fun owned(category: Int) = WhoDidItRef(category, puzzle.solution[category][puzzle.culprit])
        val suspectName = entryName(culprit)
        val placeArgs = args(owned(1))
        val item = inSentence(owned(2))
        return if (puzzle.categories.size > 3) {
            cap(str(caseRes.revealMotive, suspectName, placeArgs[0], placeArgs[1], item, inSentence(owned(3))))
        } else {
            cap(str(caseRes.reveal, suspectName, placeArgs[0], placeArgs[1], item))
        }
    }

    suspend fun hintTitle(step: WhoDidItStep): String = str(HINT_TITLES.getValue(step.technique))

    suspend fun hintBody(step: WhoDidItStep): String = renderHintBody(step)

    private suspend fun renderHintBody(step: WhoDidItStep): String {
        val clueNumbers = step.sources.filterIsInstance<WhoDidItSource.Clue>()
            .map { it.index + 1 }.distinct().sorted()
        val speakers = step.sources.filterIsInstance<WhoDidItSource.Statement>()
            .map { it.suspect }.distinct().map { entryName(WhoDidItRef(0, it)) }
        val parts = buildList {
            if (clueNumbers.isNotEmpty()) add(str(Res.string.whodidit_hint_body_clues, clueNumbers.joinToString(", ")))
            if (speakers.isNotEmpty()) add(str(Res.string.whodidit_hint_body_statements, speakers.joinToString(", ")))
        }
        return if (parts.isEmpty()) str(Res.string.whodidit_hint_body_grid) else parts.joinToString(" ")
    }

    suspend fun hintLead(step: WhoDidItStep): String =
        str(Res.string.whodidit_hint_first, str(HINT_TITLES.getValue(step.technique)), renderHintBody(step))

    suspend fun hintAction(step: WhoDidItStep): String? = when (whoDidItHintMark(step)) {
        WhoDidItMark.YES -> str(Res.string.whodidit_hint_action_yes)
        WhoDidItMark.NO -> str(Res.string.whodidit_hint_action_no)
        else -> null
    }
}
