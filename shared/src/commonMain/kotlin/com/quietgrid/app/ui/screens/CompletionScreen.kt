package com.quietgrid.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quietgrid.app.LocalAppGraph
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.difficultyColor
import com.quietgrid.app.core.tips.QuietTip
import com.quietgrid.app.games.GameRegistry
import com.quietgrid.app.games.gameDifficultyLabelRes
import com.quietgrid.app.ui.components.BadgePill
import com.quietgrid.app.ui.components.OutlinedGlowButton
import com.quietgrid.app.ui.components.ReviewAskCard
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.app.ui.components.rememberReduceMotion
import com.quietgrid.app.ui.seasonal.rememberHalloweenCharacter
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.completion_bounced_back_badge
import com.quietgrid.shared.resources.completion_first_score_body
import com.quietgrid.shared.resources.completion_first_score_eyebrow
import com.quietgrid.shared.resources.completion_first_score_title
import com.quietgrid.shared.resources.completion_flawless_badge
import com.quietgrid.shared.resources.completion_new_high_score_body
import com.quietgrid.shared.resources.completion_new_high_score_eyebrow
import com.quietgrid.shared.resources.completion_new_high_score_title
import com.quietgrid.shared.resources.completion_other_difficulty
import com.quietgrid.shared.resources.completion_play_again
import com.quietgrid.shared.resources.completion_score
import com.quietgrid.shared.resources.completion_solved_body
import com.quietgrid.shared.resources.completion_solved_eyebrow
import com.quietgrid.shared.resources.completion_solved_title
import com.quietgrid.shared.resources.completion_try_another_game
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompletionScreen(
    gameId: GameId,
    difficulty: Difficulty,
    score: Int,
    accuracyPct: Int,
    elapsedSeconds: Int,
    isFirstSolve: Boolean,
    isNewHighScore: Boolean,
    isMixActive: Boolean,
    onAddToMix: () -> Unit,
    onPlayAgain: () -> Unit,
    onOtherDifficulty: () -> Unit,
    onTryAnotherGame: () -> Unit,
    dailyDate: String? = null,
    onShareDaily: () -> Unit = {},
    onBackToDaily: () -> Unit = {},
    hasNextDaily: Boolean = false,
    onPlayNextDaily: () -> Unit = {},
    tip: QuietTip? = null,
    tipActions: QuietTipActions = QuietTipActions(),
    onPrimaryTapped: (early: Boolean) -> Unit = {},
    newBadgeId: String? = null,
    onOpenMilestones: () -> Unit = {},
) {
    val haptics = rememberHapticController()
    LaunchedEffect(Unit) { haptics.correctFeedback() }
    val eyebrowRes: StringResource
    val titleRes: StringResource
    val bodyRes: StringResource
    when {
        isNewHighScore -> {
            eyebrowRes = Res.string.completion_new_high_score_eyebrow
            titleRes = Res.string.completion_new_high_score_title
            bodyRes = Res.string.completion_new_high_score_body
        }
        isFirstSolve -> {
            eyebrowRes = Res.string.completion_first_score_eyebrow
            titleRes = Res.string.completion_first_score_title
            bodyRes = Res.string.completion_first_score_body
        }
        else -> {
            eyebrowRes = Res.string.completion_solved_eyebrow
            titleRes = Res.string.completion_solved_title
            bodyRes = Res.string.completion_solved_body
        }
    }
    val difficultyLabelRes = gameDifficultyLabelRes(gameId, difficulty)
    val accentColor = difficultyColor(difficulty)
    val isFlawless = GameRegistry.of(gameId).capabilities.flawlessEligible && accuracyPct == 100

    val highlight = remember { CompletionExtras.consume() }
    val picture = (highlight as? CompletionHighlight.Picture)?.solution?.takeIf { it.isNotEmpty() }
    val themeIcon = (highlight as? CompletionHighlight.ThemeIcon)?.icon
    val nbackBreakdown = highlight as? CompletionHighlight.NBackBreakdown
    val caseSolvedText = (highlight as? CompletionHighlight.CaseSolved)?.text?.takeIf { it.isNotEmpty() }
    val bestTile = (highlight as? CompletionHighlight.BestTile)?.tile

    val graph = LocalAppGraph.current
    val halloween = rememberHalloweenCharacter()?.takeIf { picture == null }
    val bodyText = stringResource(halloween?.lineRes?.takeIf { !isNewHighScore && !isFirstSolve } ?: bodyRes)

    val gameRecords by remember(graph, gameId) { graph.playHistoryRepository.recordsFor(gameId) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val currentWinTimestamp = remember(gameRecords) { gameRecords.maxOfOrNull { it.timestampMillis } ?: 0L }
    val didBounceBack = remember(gameRecords, difficulty, currentWinTimestamp) {
        bouncedBackFromSkid(gameRecords, difficulty, currentWinTimestamp)
    }

    val entrance = rememberResultEntrance()
    val reduceMotion = rememberReduceMotion()

    val links = if (dailyDate != null) {
        dailyResultLinks(hasNextDaily, onShareDaily, onBackToDaily, onTryAnotherGame)
    } else {
        buildList {
            if (!isMixActive) add(ResultLink(Res.string.completion_other_difficulty, onOtherDifficulty))
            add(ResultLink(Res.string.completion_try_another_game, onTryAnotherGame))
        }
    }
    val primaryAction: @Composable () -> Unit = {
        if (dailyDate != null) {
            DailyResultPrimaryButton(hasNextDaily, onPlayNextDaily, onShareDaily)
        } else {
            OutlinedGlowButton(
                onClick = {
                    if (!reduceMotion) onPrimaryTapped(!entrance.finished())
                    onPlayAgain()
                },
            ) {
                Text(
                    stringResource(mixAwarePrimaryLabel(isMixActive, Res.string.completion_play_again)),
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
    val scoreDescription = "${stringResource(Res.string.completion_score)} $score"

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val sideways = isSidewaysPhoneResult(maxWidth, maxHeight)
        val heroSize = if (sideways) WinHeroSize(96.dp, 72.dp, 30.sp) else WinHeroSize(130.dp, 96.dp, 40.sp)
        val heroFigure: @Composable (Boolean) -> Unit = { shared ->
            WinHeroFigure(picture, halloween, themeIcon, gameId, heroSize, entrance, shared)
        }
        val heroGlow = MaterialTheme.colorScheme.primary.takeIf { halloween == null }
        PinnedHeaderScrollLayout(
            header = {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 8.dp, end = 4.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    FlowRow(
                        Modifier
                            .weight(1f)
                            .padding(top = 8.dp)
                            .badgesFadeIn(entrance),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            Modifier
                                .border(1.dp, accentColor, CircleShape)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f), CircleShape)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(Modifier.size(10.dp).background(accentColor, CircleShape))
                            Text(stringResource(eyebrowRes), style = MaterialTheme.typography.labelMedium, color = accentColor)
                        }
                        if (isFlawless) {
                            BadgePill(
                                borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f),
                                textColor = MaterialTheme.colorScheme.tertiary,
                                emoji = "💯",
                                text = stringResource(Res.string.completion_flawless_badge),
                            )
                        }
                        if (didBounceBack) {
                            BadgePill(
                                borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f),
                                textColor = MaterialTheme.colorScheme.tertiary,
                                emoji = "💪",
                                text = stringResource(Res.string.completion_bounced_back_badge),
                            )
                        }
                    }
                    if (tip != null) {
                        QuietTipButton(
                            tip = tip,
                            actions = tipActions,
                            modifier = Modifier.badgesFadeIn(entrance),
                            ringWhen = { entrance.badgesAlpha() >= 1f },
                        )
                    }
                    ResultOverflowMenu(
                        gameId = gameId,
                        difficulty = difficulty,
                        onAddToMix = onAddToMix,
                        modifier = Modifier.badgesFadeIn(entrance),
                    )
                }
            },
        ) {
            if (sideways) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    WinHero(
                        glowSize = 112.dp,
                        glowColor = heroGlow,
                        entrance = entrance,
                        modifier = Modifier.size(112.dp),
                    ) { heroFigure(true) }
                    Column(Modifier.widthIn(max = 420.dp)) {
                        Text(stringResource(titleRes), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.riseIn(entrance, 0))
                        Text(
                            bodyText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp).riseIn(entrance, 1),
                        )
                        Text(
                            stringResource(difficultyLabelRes),
                            style = MaterialTheme.typography.labelLarge,
                            color = accentColor,
                            modifier = Modifier.padding(top = 4.dp).riseIn(entrance, 2),
                        )
                    }
                }

                Row(
                    Modifier.padding(top = 18.dp).riseIn(entrance, 3),
                    horizontalArrangement = Arrangement.spacedBy(22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CountUpScore(
                        score = score,
                        progress = { entrance.scoreProgress() },
                        modifier = Modifier.semantics { contentDescription = scoreDescription },
                    )
                    ResultMetaDivider(height = 40.dp)
                    WinMetaItems(gameId, elapsedSeconds, accuracyPct, bestTile)
                }
                Column(Modifier.riseIn(entrance, 4), horizontalAlignment = Alignment.CenterHorizontally) {
                    WinHighlights(caseSolvedText, nbackBreakdown)
                }
                if (newBadgeId != null) {
                    NewBadgeLine(newBadgeId, onOpenMilestones, Modifier.padding(top = 10.dp).badgesFadeIn(entrance))
                }

                CompactResultActions(links, Modifier.padding(top = 20.dp).riseIn(entrance, 5), primaryAction)
                ReviewAskCard(eligible = true, modifier = Modifier.padding(top = 20.dp).badgesFadeIn(entrance))
            } else {
                WinHero(
                    glowSize = 180.dp,
                    glowColor = heroGlow,
                    entrance = entrance,
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                ) { heroFigure(true) }

                Text(
                    stringResource(titleRes),
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp).riseIn(entrance, 0),
                )
                Text(
                    bodyText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 6.dp).riseIn(entrance, 1),
                )
                Text(
                    stringResource(difficultyLabelRes),
                    style = MaterialTheme.typography.labelLarge,
                    color = accentColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp).riseIn(entrance, 2),
                )

                Column(Modifier.padding(top = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        stringResource(Res.string.completion_score),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.riseIn(entrance, 3),
                    )
                    CountUpScore(score = score, progress = { entrance.scoreProgress() }, modifier = Modifier.riseIn(entrance, 4))

                    Row(
                        Modifier.padding(top = 14.dp).riseIn(entrance, 5),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        WinMetaItems(gameId, elapsedSeconds, accuracyPct, bestTile)
                    }
                    Column(Modifier.riseIn(entrance, 6), horizontalAlignment = Alignment.CenterHorizontally) {
                        WinHighlights(caseSolvedText, nbackBreakdown)
                    }
                    if (newBadgeId != null) {
                        NewBadgeLine(newBadgeId, onOpenMilestones, Modifier.padding(top = 14.dp).badgesFadeIn(entrance))
                    }
                }

                Box(Modifier.padding(top = 24.dp).riseIn(entrance, 7)) { primaryAction() }
                Row(
                    Modifier.fillMaxWidth().padding(top = 8.dp).riseIn(entrance, 8),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ResultLinkGroup(links)
                }
                ReviewAskCard(eligible = true, modifier = Modifier.padding(top = 20.dp).badgesFadeIn(entrance))
            }
        }
        ResultHeroFlight(entrance) { heroFigure(false) }
    }
}
