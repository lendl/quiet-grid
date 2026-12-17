package com.quietgrid.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.quietgrid.app.core.GameId
import com.quietgrid.app.games.GameRegistry
import com.quietgrid.app.games.guessbynumbers.GuessByNumbersLetterTile
import com.quietgrid.app.games.guessbynumbers.GuessByNumbersNumberChip
import com.quietgrid.app.games.wordguess.WordGuessTile
import com.quietgrid.engine.wordguess.LetterState
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.animaldoku_how_to_play_controls
import com.quietgrid.shared.resources.animaldoku_how_to_play_goal
import com.quietgrid.shared.resources.animaldoku_how_to_play_wrong_move
import com.quietgrid.shared.resources.animaldoku_rule_1_body
import com.quietgrid.shared.resources.animaldoku_rule_1_title
import com.quietgrid.shared.resources.animaldoku_rule_2_body
import com.quietgrid.shared.resources.animaldoku_rule_2_title
import com.quietgrid.shared.resources.animaldoku_rule_3_body
import com.quietgrid.shared.resources.animaldoku_rule_3_title
import com.quietgrid.shared.resources.animaldoku_rule_4_body
import com.quietgrid.shared.resources.animaldoku_rule_4_title
import com.quietgrid.shared.resources.arrowescape_how_to_play_controls
import com.quietgrid.shared.resources.arrowescape_how_to_play_goal
import com.quietgrid.shared.resources.arrowescape_how_to_play_wrong_move
import com.quietgrid.shared.resources.arrowescape_rule_1_body
import com.quietgrid.shared.resources.arrowescape_rule_1_title
import com.quietgrid.shared.resources.arrowescape_rule_2_body
import com.quietgrid.shared.resources.arrowescape_rule_2_title
import com.quietgrid.shared.resources.arrowescape_rule_3_body
import com.quietgrid.shared.resources.arrowescape_rule_3_title
import com.quietgrid.shared.resources.blockescape_how_to_play_controls
import com.quietgrid.shared.resources.blockescape_how_to_play_goal
import com.quietgrid.shared.resources.blockescape_how_to_play_scoring
import com.quietgrid.shared.resources.blockescape_how_to_play_wrong_move
import com.quietgrid.shared.resources.blockescape_rule_1_body
import com.quietgrid.shared.resources.blockescape_rule_1_title
import com.quietgrid.shared.resources.blockescape_rule_2_body
import com.quietgrid.shared.resources.blockescape_rule_2_title
import com.quietgrid.shared.resources.blockescape_rule_3_body
import com.quietgrid.shared.resources.blockescape_rule_3_title
import com.quietgrid.shared.resources.blockfill_how_to_play_controls
import com.quietgrid.shared.resources.blockfill_how_to_play_goal
import com.quietgrid.shared.resources.blockfill_how_to_play_scoring
import com.quietgrid.shared.resources.blockfill_how_to_play_wrong_move
import com.quietgrid.shared.resources.blockfill_rule_1_body
import com.quietgrid.shared.resources.blockfill_rule_1_title
import com.quietgrid.shared.resources.blockfill_rule_2_body
import com.quietgrid.shared.resources.blockfill_rule_2_title
import com.quietgrid.shared.resources.blockfill_rule_3_body
import com.quietgrid.shared.resources.blockfill_rule_3_title
import com.quietgrid.shared.resources.blockfill_rule_4_body
import com.quietgrid.shared.resources.blockfill_rule_4_title
import com.quietgrid.shared.resources.blockfill_tip_1_body
import com.quietgrid.shared.resources.blockfill_tip_1_title
import com.quietgrid.shared.resources.blockfill_tip_2_body
import com.quietgrid.shared.resources.blockfill_tip_2_title
import com.quietgrid.shared.resources.chimp_how_to_play_controls
import com.quietgrid.shared.resources.chimp_how_to_play_goal
import com.quietgrid.shared.resources.chimp_how_to_play_scoring
import com.quietgrid.shared.resources.chimp_how_to_play_wrong_move
import com.quietgrid.shared.resources.chimp_rule_1_body
import com.quietgrid.shared.resources.chimp_rule_1_title
import com.quietgrid.shared.resources.chimp_rule_2_body
import com.quietgrid.shared.resources.chimp_rule_2_title
import com.quietgrid.shared.resources.chimp_rule_3_body
import com.quietgrid.shared.resources.chimp_rule_3_title
import com.quietgrid.shared.resources.chimp_rule_4_body
import com.quietgrid.shared.resources.chimp_rule_4_title
import com.quietgrid.shared.resources.chimp_tip_group_body
import com.quietgrid.shared.resources.chimp_tip_group_title
import com.quietgrid.shared.resources.chimp_tip_scan_body
import com.quietgrid.shared.resources.chimp_tip_scan_title
import com.quietgrid.shared.resources.circuit_how_to_play_controls
import com.quietgrid.shared.resources.circuit_how_to_play_goal
import com.quietgrid.shared.resources.cryptarithm_how_to_play_goal
import com.quietgrid.shared.resources.cryptarithm_how_to_play_controls
import com.quietgrid.shared.resources.cryptarithm_how_to_play_wrong_move
import com.quietgrid.shared.resources.cryptarithm_rule_one_digit_title
import com.quietgrid.shared.resources.cryptarithm_rule_one_digit_body
import com.quietgrid.shared.resources.cryptarithm_rule_same_letter_title
import com.quietgrid.shared.resources.cryptarithm_rule_same_letter_body
import com.quietgrid.shared.resources.cryptarithm_rule_no_leading_zero_title
import com.quietgrid.shared.resources.cryptarithm_rule_no_leading_zero_body
import com.quietgrid.shared.resources.cryptarithm_rule_order_title
import com.quietgrid.shared.resources.cryptarithm_rule_order_body
import com.quietgrid.shared.resources.cryptarithm_how_to_play_tricks_title
import com.quietgrid.shared.resources.cryptarithm_trick_leading_one_title
import com.quietgrid.shared.resources.cryptarithm_trick_leading_one_body
import com.quietgrid.shared.resources.cryptarithm_trick_reversal_title
import com.quietgrid.shared.resources.cryptarithm_trick_reversal_body
import com.quietgrid.shared.resources.cryptarithm_trick_zero_one_title
import com.quietgrid.shared.resources.cryptarithm_trick_zero_one_body
import com.quietgrid.shared.resources.cryptarithm_trick_units_title
import com.quietgrid.shared.resources.cryptarithm_trick_units_body
import com.quietgrid.shared.resources.cryptarithm_how_to_play_scoring
import com.quietgrid.shared.resources.circuit_how_to_play_scoring
import com.quietgrid.shared.resources.circuit_how_to_play_wrong_move
import com.quietgrid.shared.resources.circuit_rule_1_body
import com.quietgrid.shared.resources.circuit_rule_1_title
import com.quietgrid.shared.resources.circuit_rule_2_body
import com.quietgrid.shared.resources.circuit_rule_2_title
import com.quietgrid.shared.resources.circuit_rule_3_body
import com.quietgrid.shared.resources.circuit_rule_3_title
import com.quietgrid.shared.resources.circuit_rule_4_body
import com.quietgrid.shared.resources.circuit_rule_4_title
import com.quietgrid.shared.resources.game2048_how_to_play_controls
import com.quietgrid.shared.resources.game2048_how_to_play_goal
import com.quietgrid.shared.resources.game2048_how_to_play_scoring
import com.quietgrid.shared.resources.game2048_rule_1_body
import com.quietgrid.shared.resources.game2048_rule_1_title
import com.quietgrid.shared.resources.game2048_rule_2_body
import com.quietgrid.shared.resources.game2048_rule_2_title
import com.quietgrid.shared.resources.game2048_rule_3_body
import com.quietgrid.shared.resources.game2048_rule_3_title
import com.quietgrid.shared.resources.game2048_rule_4_body
import com.quietgrid.shared.resources.game2048_rule_4_title
import com.quietgrid.shared.resources.game2048_tip_1_body
import com.quietgrid.shared.resources.game2048_tip_1_title
import com.quietgrid.shared.resources.game2048_tip_2_body
import com.quietgrid.shared.resources.game2048_tip_2_title
import com.quietgrid.shared.resources.game2048_tip_3_body
import com.quietgrid.shared.resources.game2048_tip_3_title
import com.quietgrid.shared.resources.guessbynumbers_exact_label
import com.quietgrid.shared.resources.guessbynumbers_how_to_play_controls
import com.quietgrid.shared.resources.guessbynumbers_how_to_play_goal
import com.quietgrid.shared.resources.guessbynumbers_how_to_play_scoring
import com.quietgrid.shared.resources.guessbynumbers_matches_label
import com.quietgrid.shared.resources.guessbynumbers_rule_1_body
import com.quietgrid.shared.resources.guessbynumbers_rule_1_title
import com.quietgrid.shared.resources.guessbynumbers_rule_2_body
import com.quietgrid.shared.resources.guessbynumbers_rule_2_title
import com.quietgrid.shared.resources.guessbynumbers_rule_3_body
import com.quietgrid.shared.resources.guessbynumbers_rule_3_title
import com.quietgrid.shared.resources.guessbynumbers_rule_4_body
import com.quietgrid.shared.resources.guessbynumbers_rule_4_title
import com.quietgrid.shared.resources.hashi_how_to_play_controls
import com.quietgrid.shared.resources.hexminesweeper_rule_2_body
import com.quietgrid.shared.resources.hashi_how_to_play_goal
import com.quietgrid.shared.resources.hashi_how_to_play_scoring
import com.quietgrid.shared.resources.hashi_how_to_play_wrong_move
import com.quietgrid.shared.resources.hashi_rule_1_body
import com.quietgrid.shared.resources.hashi_rule_1_title
import com.quietgrid.shared.resources.hashi_rule_2_body
import com.quietgrid.shared.resources.hashi_rule_2_title
import com.quietgrid.shared.resources.hashi_rule_3_body
import com.quietgrid.shared.resources.hashi_rule_3_title
import com.quietgrid.shared.resources.hashi_rule_4_body
import com.quietgrid.shared.resources.hashi_rule_4_title
import com.quietgrid.shared.resources.how_to_play_controls_title
import com.quietgrid.shared.resources.how_to_play_goal_title
import com.quietgrid.shared.resources.how_to_play_icon_forfeit_description
import com.quietgrid.shared.resources.how_to_play_icon_forfeit_label
import com.quietgrid.shared.resources.how_to_play_icon_hint_description
import com.quietgrid.shared.resources.how_to_play_icon_hint_label
import com.quietgrid.shared.resources.how_to_play_icon_shuffle_description
import com.quietgrid.shared.resources.how_to_play_icon_shuffle_label
import com.quietgrid.shared.resources.how_to_play_in_game_icons_title
import com.quietgrid.shared.resources.how_to_play_rules_title
import com.quietgrid.shared.resources.how_to_play_scoring_title
import com.quietgrid.shared.resources.how_to_play_techniques_title
import com.quietgrid.shared.resources.how_to_play_tips_title
import com.quietgrid.shared.resources.how_to_play_wrong_move_title
import com.quietgrid.shared.resources.killersudoku_how_to_play_controls
import com.quietgrid.shared.resources.killersudoku_how_to_play_goal
import com.quietgrid.shared.resources.killersudoku_how_to_play_scoring
import com.quietgrid.shared.resources.killersudoku_how_to_play_wrong_move
import com.quietgrid.shared.resources.killersudoku_rule_1_body
import com.quietgrid.shared.resources.killersudoku_rule_1_title
import com.quietgrid.shared.resources.killersudoku_rule_2_body
import com.quietgrid.shared.resources.killersudoku_rule_2_title
import com.quietgrid.shared.resources.killersudoku_rule_3_body
import com.quietgrid.shared.resources.killersudoku_rule_3_title
import com.quietgrid.shared.resources.killersudoku_technique_1_body
import com.quietgrid.shared.resources.killersudoku_technique_1_title
import com.quietgrid.shared.resources.killersudoku_technique_2_body
import com.quietgrid.shared.resources.killersudoku_technique_2_title
import com.quietgrid.shared.resources.killersudoku_technique_3_body
import com.quietgrid.shared.resources.killersudoku_technique_3_title
import com.quietgrid.shared.resources.links_how_to_play_controls
import com.quietgrid.shared.resources.links_how_to_play_goal
import com.quietgrid.shared.resources.links_how_to_play_scoring
import com.quietgrid.shared.resources.links_how_to_play_wrong_move
import com.quietgrid.shared.resources.matchingpairs_how_to_play_controls
import com.quietgrid.shared.resources.matchingpairs_how_to_play_goal
import com.quietgrid.shared.resources.matchingpairs_how_to_play_scoring
import com.quietgrid.shared.resources.matchingpairs_how_to_play_wrong_move
import com.quietgrid.shared.resources.matchingpairs_rule_1_body
import com.quietgrid.shared.resources.matchingpairs_rule_1_title
import com.quietgrid.shared.resources.matchingpairs_rule_2_body
import com.quietgrid.shared.resources.matchingpairs_rule_2_title
import com.quietgrid.shared.resources.matchingpairs_rule_3_body
import com.quietgrid.shared.resources.matchingpairs_rule_3_title
import com.quietgrid.shared.resources.matchingpairs_tip_1_body
import com.quietgrid.shared.resources.matchingpairs_tip_1_title
import com.quietgrid.shared.resources.matchingpairs_tip_2_body
import com.quietgrid.shared.resources.matchingpairs_tip_2_title
import com.quietgrid.shared.resources.links_rule_1_body
import com.quietgrid.shared.resources.links_rule_1_title
import com.quietgrid.shared.resources.links_rule_2_body
import com.quietgrid.shared.resources.links_rule_2_title
import com.quietgrid.shared.resources.links_rule_3_body
import com.quietgrid.shared.resources.links_rule_3_title
import com.quietgrid.shared.resources.minesweeper_how_to_play_chord
import com.quietgrid.shared.resources.minesweeper_how_to_play_controls
import com.quietgrid.shared.resources.minesweeper_how_to_play_flag_mode
import com.quietgrid.shared.resources.minesweeper_how_to_play_goal
import com.quietgrid.shared.resources.minesweeper_how_to_play_scoring
import com.quietgrid.shared.resources.minesweeper_how_to_play_wrong_move
import com.quietgrid.shared.resources.minesweeper_rule_1_body
import com.quietgrid.shared.resources.minesweeper_rule_1_title
import com.quietgrid.shared.resources.minesweeper_rule_2_body
import com.quietgrid.shared.resources.minesweeper_rule_2_title
import com.quietgrid.shared.resources.minesweeper_rule_3_body
import com.quietgrid.shared.resources.minesweeper_rule_3_title
import com.quietgrid.shared.resources.minesweeper_rule_4_body
import com.quietgrid.shared.resources.minesweeper_rule_4_title
import com.quietgrid.shared.resources.minesweeper_technique_1_body
import com.quietgrid.shared.resources.minesweeper_technique_1_title
import com.quietgrid.shared.resources.minesweeper_technique_2_body
import com.quietgrid.shared.resources.minesweeper_technique_2_title
import com.quietgrid.shared.resources.minesweeper_technique_3_body
import com.quietgrid.shared.resources.minesweeper_technique_3_title
import com.quietgrid.shared.resources.minesweeper_tip_1_body
import com.quietgrid.shared.resources.minesweeper_tip_1_title
import com.quietgrid.shared.resources.minesweeper_tip_2_body
import com.quietgrid.shared.resources.minesweeper_tip_2_title
import com.quietgrid.shared.resources.minesweeper_tip_3_body
import com.quietgrid.shared.resources.minesweeper_tip_3_title
import com.quietgrid.shared.resources.minisudoku_how_to_play_goal
import com.quietgrid.shared.resources.nback_how_to_play_controls
import com.quietgrid.shared.resources.nback_how_to_play_goal
import com.quietgrid.shared.resources.nback_how_to_play_scoring
import com.quietgrid.shared.resources.nback_rule_1_body
import com.quietgrid.shared.resources.nback_rule_1_title
import com.quietgrid.shared.resources.nback_rule_2_body
import com.quietgrid.shared.resources.nback_rule_2_title
import com.quietgrid.shared.resources.nback_rule_3_body
import com.quietgrid.shared.resources.nback_rule_3_title
import com.quietgrid.shared.resources.nback_rule_4_body
import com.quietgrid.shared.resources.nback_rule_4_title
import com.quietgrid.shared.resources.nback_tip_1_body
import com.quietgrid.shared.resources.nback_tip_1_title
import com.quietgrid.shared.resources.nback_tip_2_body
import com.quietgrid.shared.resources.nback_tip_2_title
import com.quietgrid.shared.resources.nback_tip_3_body
import com.quietgrid.shared.resources.nback_tip_3_title
import com.quietgrid.shared.resources.nonogram_how_to_play_controls
import com.quietgrid.shared.resources.nonogram_how_to_play_goal
import com.quietgrid.shared.resources.nonogram_how_to_play_scoring
import com.quietgrid.shared.resources.nonogram_rule_1_body
import com.quietgrid.shared.resources.nonogram_rule_1_title
import com.quietgrid.shared.resources.nonogram_rule_2_body
import com.quietgrid.shared.resources.nonogram_rule_2_title
import com.quietgrid.shared.resources.nonogram_rule_3_body
import com.quietgrid.shared.resources.nonogram_rule_3_title
import com.quietgrid.shared.resources.nonogram_rule_4_body
import com.quietgrid.shared.resources.nonogram_rule_4_title
import com.quietgrid.shared.resources.nonogram_technique_1_body
import com.quietgrid.shared.resources.nonogram_technique_1_title
import com.quietgrid.shared.resources.nonogram_technique_2_body
import com.quietgrid.shared.resources.nonogram_technique_2_title
import com.quietgrid.shared.resources.nonogram_technique_3_body
import com.quietgrid.shared.resources.nonogram_technique_3_title
import com.quietgrid.shared.resources.sequencememory_how_to_play_controls
import com.quietgrid.shared.resources.sequencememory_how_to_play_goal
import com.quietgrid.shared.resources.sequencememory_how_to_play_scoring
import com.quietgrid.shared.resources.sequencememory_how_to_play_wrong_move
import com.quietgrid.shared.resources.sequencememory_rule_1_body
import com.quietgrid.shared.resources.sequencememory_rule_1_title
import com.quietgrid.shared.resources.sequencememory_rule_2_body
import com.quietgrid.shared.resources.sequencememory_rule_2_title
import com.quietgrid.shared.resources.sequencememory_rule_3_body
import com.quietgrid.shared.resources.sequencememory_rule_3_title
import com.quietgrid.shared.resources.sequencememory_tip_1_body
import com.quietgrid.shared.resources.sequencememory_tip_1_title
import com.quietgrid.shared.resources.sequencememory_tip_2_body
import com.quietgrid.shared.resources.sequencememory_tip_2_title
import com.quietgrid.shared.resources.starbattle_how_to_play_controls
import com.quietgrid.shared.resources.starbattle_how_to_play_goal
import com.quietgrid.shared.resources.starbattle_how_to_play_wrong_move
import com.quietgrid.shared.resources.starbattle_rule_1_body
import com.quietgrid.shared.resources.starbattle_rule_1_title
import com.quietgrid.shared.resources.starbattle_rule_2_body
import com.quietgrid.shared.resources.starbattle_rule_2_title
import com.quietgrid.shared.resources.starbattle_rule_3_body
import com.quietgrid.shared.resources.starbattle_rule_3_title
import com.quietgrid.shared.resources.starbattle_rule_4_body
import com.quietgrid.shared.resources.starbattle_rule_4_title
import com.quietgrid.shared.resources.sudoku_how_to_play_controls
import com.quietgrid.shared.resources.sudoku_how_to_play_goal
import com.quietgrid.shared.resources.sudoku_how_to_play_scoring
import com.quietgrid.shared.resources.sudoku_how_to_play_wrong_move
import com.quietgrid.shared.resources.sudoku_rule_1_body
import com.quietgrid.shared.resources.sudoku_rule_1_title
import com.quietgrid.shared.resources.sudoku_rule_2_body
import com.quietgrid.shared.resources.sudoku_rule_2_title
import com.quietgrid.shared.resources.sudoku_rule_3_body
import com.quietgrid.shared.resources.sudoku_rule_3_title
import com.quietgrid.shared.resources.sudoku_technique_1_body
import com.quietgrid.shared.resources.sudoku_technique_1_title
import com.quietgrid.shared.resources.sudoku_technique_2_body
import com.quietgrid.shared.resources.sudoku_technique_2_title
import com.quietgrid.shared.resources.sudoku_technique_3_body
import com.quietgrid.shared.resources.sudoku_technique_3_title
import com.quietgrid.shared.resources.sudoku_tip_1_body
import com.quietgrid.shared.resources.sudoku_tip_1_title
import com.quietgrid.shared.resources.sudoku_tip_2_body
import com.quietgrid.shared.resources.sudoku_tip_2_title
import com.quietgrid.shared.resources.takuzu_how_to_play_controls
import com.quietgrid.shared.resources.takuzu_how_to_play_goal
import com.quietgrid.shared.resources.takuzu_how_to_play_scoring
import com.quietgrid.shared.resources.takuzu_how_to_play_wrong_move
import com.quietgrid.shared.resources.takuzu_rule_1_body
import com.quietgrid.shared.resources.takuzu_rule_1_title
import com.quietgrid.shared.resources.takuzu_rule_2_body
import com.quietgrid.shared.resources.takuzu_rule_2_title
import com.quietgrid.shared.resources.takuzu_rule_3_body
import com.quietgrid.shared.resources.takuzu_rule_3_title
import com.quietgrid.shared.resources.takuzu_technique_1_body
import com.quietgrid.shared.resources.takuzu_technique_1_title
import com.quietgrid.shared.resources.takuzu_technique_2_body
import com.quietgrid.shared.resources.takuzu_technique_2_title
import com.quietgrid.shared.resources.takuzu_technique_3_body
import com.quietgrid.shared.resources.takuzu_technique_3_title
import com.quietgrid.shared.resources.takuzu_technique_4_body
import com.quietgrid.shared.resources.takuzu_technique_4_title
import com.quietgrid.shared.resources.takuzu_technique_5_body
import com.quietgrid.shared.resources.takuzu_technique_5_title
import com.quietgrid.shared.resources.takuzu_tip_watch_flashes_body
import com.quietgrid.shared.resources.takuzu_tip_watch_flashes_title
import com.quietgrid.shared.resources.themeclear_how_to_play_controls
import com.quietgrid.shared.resources.themeclear_how_to_play_goal
import com.quietgrid.shared.resources.themeclear_rule_1_body
import com.quietgrid.shared.resources.themeclear_rule_1_title
import com.quietgrid.shared.resources.themeclear_rule_2_body
import com.quietgrid.shared.resources.themeclear_rule_2_title
import com.quietgrid.shared.resources.themeclear_rule_3_body
import com.quietgrid.shared.resources.themeclear_rule_3_title
import com.quietgrid.shared.resources.themeclear_tip_1_body
import com.quietgrid.shared.resources.themeclear_tip_1_title
import com.quietgrid.shared.resources.themeclear_tip_2_body
import com.quietgrid.shared.resources.themeclear_tip_2_title
import com.quietgrid.shared.resources.themeclear_tip_3_body
import com.quietgrid.shared.resources.themeclear_tip_3_title
import com.quietgrid.shared.resources.whodidit_how_to_play_controls
import com.quietgrid.shared.resources.whodidit_how_to_play_goal
import com.quietgrid.shared.resources.whodidit_how_to_play_wrong_move
import com.quietgrid.shared.resources.whodidit_rule_1_body
import com.quietgrid.shared.resources.whodidit_rule_1_title
import com.quietgrid.shared.resources.whodidit_rule_2_body
import com.quietgrid.shared.resources.whodidit_rule_2_title
import com.quietgrid.shared.resources.whodidit_rule_3_body
import com.quietgrid.shared.resources.whodidit_rule_3_title
import com.quietgrid.shared.resources.whodidit_rule_4_body
import com.quietgrid.shared.resources.whodidit_rule_4_title
import com.quietgrid.shared.resources.wordguess_how_to_play_controls
import com.quietgrid.shared.resources.wordguess_how_to_play_goal
import com.quietgrid.shared.resources.wordguess_how_to_play_scoring
import com.quietgrid.shared.resources.wordguess_rule_1_body
import com.quietgrid.shared.resources.wordguess_rule_1_title
import com.quietgrid.shared.resources.wordguess_rule_2_body
import com.quietgrid.shared.resources.wordguess_rule_2_title
import com.quietgrid.shared.resources.wordguess_rule_3_body
import com.quietgrid.shared.resources.wordguess_rule_3_title
import com.quietgrid.shared.resources.wordguess_tip_1_body
import com.quietgrid.shared.resources.wordguess_tip_1_title
import com.quietgrid.shared.resources.wordguess_tip_2_body
import com.quietgrid.shared.resources.wordguess_tip_2_title
import com.quietgrid.shared.resources.wordsearch_how_to_play_controls
import com.quietgrid.shared.resources.wordsearch_how_to_play_goal
import com.quietgrid.shared.resources.wordsearch_how_to_play_scoring
import com.quietgrid.shared.resources.wordsearch_how_to_play_wrong_move
import com.quietgrid.shared.resources.wordsearch_rule_1_body
import com.quietgrid.shared.resources.wordsearch_rule_1_title
import com.quietgrid.shared.resources.wordsearch_rule_2_body
import com.quietgrid.shared.resources.wordsearch_rule_2_title
import com.quietgrid.shared.resources.wordsearch_rule_3_body
import com.quietgrid.shared.resources.wordsearch_rule_3_title
import com.quietgrid.shared.resources.wordsearch_rule_4_body
import com.quietgrid.shared.resources.wordsearch_rule_4_title
import com.quietgrid.shared.resources.wordsearch_tip_1_body
import com.quietgrid.shared.resources.wordsearch_tip_1_title
import com.quietgrid.shared.resources.wordsearch_tip_2_body
import com.quietgrid.shared.resources.wordsearch_tip_2_title
import com.quietgrid.shared.resources.wordswap_how_to_play_controls
import com.quietgrid.shared.resources.wordswap_how_to_play_goal
import com.quietgrid.shared.resources.wordswap_how_to_play_scoring
import com.quietgrid.shared.resources.wordswap_how_to_play_wrong_move
import com.quietgrid.shared.resources.wordswap_rule_1_body
import com.quietgrid.shared.resources.wordswap_rule_1_title
import com.quietgrid.shared.resources.wordswap_rule_2_body
import com.quietgrid.shared.resources.wordswap_rule_2_title
import com.quietgrid.shared.resources.wordswap_rule_3_body
import com.quietgrid.shared.resources.wordswap_rule_3_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun HowToPlayScreen(gameId: GameId) {
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        when (gameId) {
            GameId.CHIMPTEST -> ChimpTestHowToPlay()
            GameId.TAKUZU -> TakuzuHowToPlay()
            GameId.NONOGRAM -> NonogramHowToPlay()
            GameId.MINESWEEPER -> MinesweeperHowToPlay()
            GameId.SUDOKU -> SudokuHowToPlay()
            GameId.WORDSEARCH -> WordSearchHowToPlay()
            GameId.BLOCKFILL -> BlockFillHowToPlay()
            GameId.WORDGUESS -> WordGuessHowToPlay()
            GameId.ANIMALDOKU -> AnimalDokuHowToPlay()
            GameId.ARROWESCAPE -> ArrowEscapeHowToPlay()
            GameId.GAME_2048 -> Game2048HowToPlay()
            GameId.STARBATTLE -> StarBattleHowToPlay()
            GameId.WHODIDIT -> WhoDidItHowToPlay()
            GameId.GUESSBYNUMBERS -> GuessByNumbersHowToPlay()
            GameId.NBACK -> NBackHowToPlay()
            GameId.THEMECLEAR -> ThemeClearHowToPlay()
            GameId.SEQUENCEMEMORY -> SequenceMemoryHowToPlay()
            GameId.HASHI -> HashiHowToPlay()
            GameId.LINKS -> LinksHowToPlay()
            GameId.BLOCKESCAPE -> BlockEscapeHowToPlay()
            GameId.WORDSWAP -> WordSwapHowToPlay()
            GameId.CIRCUIT -> CircuitHowToPlay()
            GameId.KILLERSUDOKU -> KillerSudokuHowToPlay()
            GameId.MINISUDOKU -> SudokuHowToPlay(goalRes = Res.string.minisudoku_how_to_play_goal)
            GameId.MATCHINGPAIRS -> MatchingPairsHowToPlay()
            GameId.HEXMINESWEEPER -> MinesweeperHowToPlay(numbersBodyRes = Res.string.hexminesweeper_rule_2_body)
            GameId.CRYPTARITHM -> CryptarithmHowToPlay()
        }

        HorizontalDivider(Modifier.padding(vertical = 20.dp))
        InGameIconsAccordion(gameId)
    }
}

@Composable
private fun SectionHeader(icon: ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 12.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun BodyText(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun RuleRow(number: Int, titleRes: StringResource, bodyRes: StringResource) {
    Row(Modifier.padding(top = if (number == 1) 0.dp else 10.dp)) {
        Box(
            Modifier.size(28.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Text(number.toString(), color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelMedium)
        }
        Column(Modifier.padding(start = 12.dp)) {
            Text(stringResource(titleRes), style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(bodyRes), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun Accordion(title: String, content: @Composable () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().clickable { expanded = !expanded },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Icon(
            if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    if (expanded) {
        Column(Modifier.padding(top = 12.dp)) { content() }
    }
}

@Composable
private fun TechniqueItem(titleRes: StringResource, bodyRes: StringResource) {
    Column(Modifier.padding(vertical = 6.dp)) {
        Text(stringResource(titleRes), style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(bodyRes), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun InGameIconsAccordion(gameId: GameId) {
    Accordion(stringResource(Res.string.how_to_play_in_game_icons_title)) {
        if (GameRegistry.of(gameId).capabilities.hints) {
            InGameIconRow(Icons.Outlined.Lightbulb, Res.string.how_to_play_icon_hint_label, Res.string.how_to_play_icon_hint_description)
        }
        InGameIconRow(Icons.Outlined.Flag, Res.string.how_to_play_icon_forfeit_label, Res.string.how_to_play_icon_forfeit_description)
        if (gameId == GameId.THEMECLEAR) {
            InGameIconRow(Icons.Filled.Shuffle, Res.string.how_to_play_icon_shuffle_label, Res.string.how_to_play_icon_shuffle_description)
        }
    }
}

@Composable
private fun InGameIconRow(icon: ImageVector, labelRes: StringResource, descriptionRes: StringResource) {
    Row(Modifier.padding(vertical = 7.dp)) {
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        }
        Column(Modifier.padding(start = 12.dp)) {
            Text(stringResource(labelRes), style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(descriptionRes), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ChimpTestHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.chimp_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.chimp_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.WarningAmber, stringResource(Res.string.how_to_play_wrong_move_title))
    BodyText(stringResource(Res.string.chimp_how_to_play_wrong_move))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.chimp_rule_1_title, Res.string.chimp_rule_1_body)
    RuleRow(2, Res.string.chimp_rule_2_title, Res.string.chimp_rule_2_body)
    RuleRow(3, Res.string.chimp_rule_3_title, Res.string.chimp_rule_3_body)
    RuleRow(4, Res.string.chimp_rule_4_title, Res.string.chimp_rule_4_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_tips_title)) {
        TechniqueItem(Res.string.chimp_tip_scan_title, Res.string.chimp_tip_scan_body)
        TechniqueItem(Res.string.chimp_tip_group_title, Res.string.chimp_tip_group_body)
    }

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.chimp_how_to_play_scoring))
    }
}

@Composable
private fun TakuzuHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.takuzu_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.takuzu_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.WarningAmber, stringResource(Res.string.how_to_play_wrong_move_title))
    BodyText(stringResource(Res.string.takuzu_how_to_play_wrong_move))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.takuzu_rule_1_title, Res.string.takuzu_rule_1_body)
    RuleRow(2, Res.string.takuzu_rule_2_title, Res.string.takuzu_rule_2_body)
    RuleRow(3, Res.string.takuzu_rule_3_title, Res.string.takuzu_rule_3_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_techniques_title)) {
        TechniqueItem(Res.string.takuzu_technique_1_title, Res.string.takuzu_technique_1_body)
        TechniqueItem(Res.string.takuzu_technique_2_title, Res.string.takuzu_technique_2_body)
        TechniqueItem(Res.string.takuzu_technique_3_title, Res.string.takuzu_technique_3_body)
        TechniqueItem(Res.string.takuzu_technique_4_title, Res.string.takuzu_technique_4_body)
        TechniqueItem(Res.string.takuzu_technique_5_title, Res.string.takuzu_technique_5_body)
    }

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_tips_title)) {
        TechniqueItem(Res.string.takuzu_tip_watch_flashes_title, Res.string.takuzu_tip_watch_flashes_body)
    }

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.takuzu_how_to_play_scoring))
    }
}

@Composable
private fun NonogramHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.nonogram_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.nonogram_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.nonogram_rule_1_title, Res.string.nonogram_rule_1_body)
    RuleRow(2, Res.string.nonogram_rule_2_title, Res.string.nonogram_rule_2_body)
    RuleRow(3, Res.string.nonogram_rule_3_title, Res.string.nonogram_rule_3_body)
    RuleRow(4, Res.string.nonogram_rule_4_title, Res.string.nonogram_rule_4_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_techniques_title)) {
        TechniqueItem(Res.string.nonogram_technique_1_title, Res.string.nonogram_technique_1_body)
        TechniqueItem(Res.string.nonogram_technique_2_title, Res.string.nonogram_technique_2_body)
        TechniqueItem(Res.string.nonogram_technique_3_title, Res.string.nonogram_technique_3_body)
    }

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.nonogram_how_to_play_scoring))
    }
}

@Composable
private fun MinesweeperHowToPlay(numbersBodyRes: StringResource = Res.string.minesweeper_rule_2_body) {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.minesweeper_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.minesweeper_how_to_play_controls))
    Box(Modifier.padding(top = 8.dp)) { BodyText(stringResource(Res.string.minesweeper_how_to_play_flag_mode)) }
    Box(Modifier.padding(top = 8.dp)) { BodyText(stringResource(Res.string.minesweeper_how_to_play_chord)) }

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.WarningAmber, stringResource(Res.string.how_to_play_wrong_move_title))
    BodyText(stringResource(Res.string.minesweeper_how_to_play_wrong_move))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.minesweeper_rule_1_title, Res.string.minesweeper_rule_1_body)
    RuleRow(2, Res.string.minesweeper_rule_2_title, numbersBodyRes)
    RuleRow(3, Res.string.minesweeper_rule_3_title, Res.string.minesweeper_rule_3_body)
    RuleRow(4, Res.string.minesweeper_rule_4_title, Res.string.minesweeper_rule_4_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_techniques_title)) {
        TechniqueItem(Res.string.minesweeper_technique_1_title, Res.string.minesweeper_technique_1_body)
        TechniqueItem(Res.string.minesweeper_technique_2_title, Res.string.minesweeper_technique_2_body)
        TechniqueItem(Res.string.minesweeper_technique_3_title, Res.string.minesweeper_technique_3_body)
    }

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_tips_title)) {
        TechniqueItem(Res.string.minesweeper_tip_1_title, Res.string.minesweeper_tip_1_body)
        TechniqueItem(Res.string.minesweeper_tip_2_title, Res.string.minesweeper_tip_2_body)
        TechniqueItem(Res.string.minesweeper_tip_3_title, Res.string.minesweeper_tip_3_body)
    }

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.minesweeper_how_to_play_scoring))
    }
}

@Composable
private fun Game2048HowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.game2048_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.game2048_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.game2048_rule_1_title, Res.string.game2048_rule_1_body)
    RuleRow(2, Res.string.game2048_rule_2_title, Res.string.game2048_rule_2_body)
    RuleRow(3, Res.string.game2048_rule_3_title, Res.string.game2048_rule_3_body)
    RuleRow(4, Res.string.game2048_rule_4_title, Res.string.game2048_rule_4_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_tips_title)) {
        TechniqueItem(Res.string.game2048_tip_1_title, Res.string.game2048_tip_1_body)
        TechniqueItem(Res.string.game2048_tip_2_title, Res.string.game2048_tip_2_body)
        TechniqueItem(Res.string.game2048_tip_3_title, Res.string.game2048_tip_3_body)
    }

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.game2048_how_to_play_scoring))
    }
}

@Composable
private fun SequenceMemoryHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.sequencememory_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.sequencememory_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.WarningAmber, stringResource(Res.string.how_to_play_wrong_move_title))
    BodyText(stringResource(Res.string.sequencememory_how_to_play_wrong_move))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.sequencememory_rule_1_title, Res.string.sequencememory_rule_1_body)
    RuleRow(2, Res.string.sequencememory_rule_2_title, Res.string.sequencememory_rule_2_body)
    RuleRow(3, Res.string.sequencememory_rule_3_title, Res.string.sequencememory_rule_3_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_tips_title)) {
        TechniqueItem(Res.string.sequencememory_tip_1_title, Res.string.sequencememory_tip_1_body)
        TechniqueItem(Res.string.sequencememory_tip_2_title, Res.string.sequencememory_tip_2_body)
    }

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.sequencememory_how_to_play_scoring))
    }
}

@Composable
private fun NBackHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.nback_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.nback_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.nback_rule_1_title, Res.string.nback_rule_1_body)
    RuleRow(2, Res.string.nback_rule_2_title, Res.string.nback_rule_2_body)
    RuleRow(3, Res.string.nback_rule_3_title, Res.string.nback_rule_3_body)
    RuleRow(4, Res.string.nback_rule_4_title, Res.string.nback_rule_4_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_tips_title)) {
        TechniqueItem(Res.string.nback_tip_1_title, Res.string.nback_tip_1_body)
        TechniqueItem(Res.string.nback_tip_2_title, Res.string.nback_tip_2_body)
        TechniqueItem(Res.string.nback_tip_3_title, Res.string.nback_tip_3_body)
    }

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.nback_how_to_play_scoring))
    }
}

@Composable
private fun ThemeClearHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.themeclear_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.themeclear_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.themeclear_rule_1_title, Res.string.themeclear_rule_1_body)
    RuleRow(2, Res.string.themeclear_rule_2_title, Res.string.themeclear_rule_2_body)
    RuleRow(3, Res.string.themeclear_rule_3_title, Res.string.themeclear_rule_3_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_tips_title)) {
        TechniqueItem(Res.string.themeclear_tip_1_title, Res.string.themeclear_tip_1_body)
        TechniqueItem(Res.string.themeclear_tip_2_title, Res.string.themeclear_tip_2_body)
        TechniqueItem(Res.string.themeclear_tip_3_title, Res.string.themeclear_tip_3_body)
    }
}

@Composable
private fun SudokuHowToPlay(goalRes: StringResource = Res.string.sudoku_how_to_play_goal) {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(goalRes))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.sudoku_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.WarningAmber, stringResource(Res.string.how_to_play_wrong_move_title))
    BodyText(stringResource(Res.string.sudoku_how_to_play_wrong_move))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.sudoku_rule_1_title, Res.string.sudoku_rule_1_body)
    RuleRow(2, Res.string.sudoku_rule_2_title, Res.string.sudoku_rule_2_body)
    RuleRow(3, Res.string.sudoku_rule_3_title, Res.string.sudoku_rule_3_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_techniques_title)) {
        TechniqueItem(Res.string.sudoku_technique_1_title, Res.string.sudoku_technique_1_body)
        TechniqueItem(Res.string.sudoku_technique_2_title, Res.string.sudoku_technique_2_body)
        TechniqueItem(Res.string.sudoku_technique_3_title, Res.string.sudoku_technique_3_body)
    }

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_tips_title)) {
        TechniqueItem(Res.string.sudoku_tip_1_title, Res.string.sudoku_tip_1_body)
        TechniqueItem(Res.string.sudoku_tip_2_title, Res.string.sudoku_tip_2_body)
    }

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.sudoku_how_to_play_scoring))
    }
}

@Composable
private fun KillerSudokuHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.killersudoku_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.killersudoku_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.WarningAmber, stringResource(Res.string.how_to_play_wrong_move_title))
    BodyText(stringResource(Res.string.killersudoku_how_to_play_wrong_move))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.killersudoku_rule_1_title, Res.string.killersudoku_rule_1_body)
    RuleRow(2, Res.string.killersudoku_rule_2_title, Res.string.killersudoku_rule_2_body)
    RuleRow(3, Res.string.killersudoku_rule_3_title, Res.string.killersudoku_rule_3_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_techniques_title)) {
        TechniqueItem(Res.string.killersudoku_technique_1_title, Res.string.killersudoku_technique_1_body)
        TechniqueItem(Res.string.killersudoku_technique_2_title, Res.string.killersudoku_technique_2_body)
        TechniqueItem(Res.string.killersudoku_technique_3_title, Res.string.killersudoku_technique_3_body)
    }

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.killersudoku_how_to_play_scoring))
    }
}

@Composable
private fun WordSearchHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.wordsearch_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.wordsearch_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.WarningAmber, stringResource(Res.string.how_to_play_wrong_move_title))
    BodyText(stringResource(Res.string.wordsearch_how_to_play_wrong_move))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.wordsearch_rule_1_title, Res.string.wordsearch_rule_1_body)
    RuleRow(2, Res.string.wordsearch_rule_2_title, Res.string.wordsearch_rule_2_body)
    RuleRow(3, Res.string.wordsearch_rule_3_title, Res.string.wordsearch_rule_3_body)
    RuleRow(4, Res.string.wordsearch_rule_4_title, Res.string.wordsearch_rule_4_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_tips_title)) {
        TechniqueItem(Res.string.wordsearch_tip_1_title, Res.string.wordsearch_tip_1_body)
        TechniqueItem(Res.string.wordsearch_tip_2_title, Res.string.wordsearch_tip_2_body)
    }

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.wordsearch_how_to_play_scoring))
    }
}

@Composable
private fun BlockFillHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.blockfill_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.blockfill_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.WarningAmber, stringResource(Res.string.how_to_play_wrong_move_title))
    BodyText(stringResource(Res.string.blockfill_how_to_play_wrong_move))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.blockfill_rule_1_title, Res.string.blockfill_rule_1_body)
    RuleRow(2, Res.string.blockfill_rule_2_title, Res.string.blockfill_rule_2_body)
    RuleRow(3, Res.string.blockfill_rule_3_title, Res.string.blockfill_rule_3_body)
    RuleRow(4, Res.string.blockfill_rule_4_title, Res.string.blockfill_rule_4_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_tips_title)) {
        TechniqueItem(Res.string.blockfill_tip_1_title, Res.string.blockfill_tip_1_body)
        TechniqueItem(Res.string.blockfill_tip_2_title, Res.string.blockfill_tip_2_body)
    }

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.blockfill_how_to_play_scoring))
    }
}

@Composable
private fun WordGuessColorExample() {
    Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        WordGuessTile(letter = 'C', state = LetterState.CORRECT, isActiveRow = false, animateOnReveal = false, revealDelayMs = 0L)
        WordGuessTile(letter = 'R', state = LetterState.PRESENT, isActiveRow = false, animateOnReveal = false, revealDelayMs = 0L)
        WordGuessTile(letter = 'A', state = LetterState.ABSENT, isActiveRow = false, animateOnReveal = false, revealDelayMs = 0L)
    }
}

@Composable
private fun WordGuessHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.wordguess_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.wordguess_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.wordguess_rule_1_title, Res.string.wordguess_rule_1_body)
    WordGuessColorExample()
    RuleRow(2, Res.string.wordguess_rule_2_title, Res.string.wordguess_rule_2_body)
    RuleRow(3, Res.string.wordguess_rule_3_title, Res.string.wordguess_rule_3_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_tips_title)) {
        TechniqueItem(Res.string.wordguess_tip_1_title, Res.string.wordguess_tip_1_body)
        TechniqueItem(Res.string.wordguess_tip_2_title, Res.string.wordguess_tip_2_body)
    }

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.wordguess_how_to_play_scoring))
    }
}

@Composable
private fun AnimalDokuHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.animaldoku_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.animaldoku_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.WarningAmber, stringResource(Res.string.how_to_play_wrong_move_title))
    BodyText(stringResource(Res.string.animaldoku_how_to_play_wrong_move))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.animaldoku_rule_1_title, Res.string.animaldoku_rule_1_body)
    RuleRow(2, Res.string.animaldoku_rule_2_title, Res.string.animaldoku_rule_2_body)
    RuleRow(3, Res.string.animaldoku_rule_3_title, Res.string.animaldoku_rule_3_body)
    RuleRow(4, Res.string.animaldoku_rule_4_title, Res.string.animaldoku_rule_4_body)
}

@Composable
private fun ArrowEscapeHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.arrowescape_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.arrowescape_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.WarningAmber, stringResource(Res.string.how_to_play_wrong_move_title))
    BodyText(stringResource(Res.string.arrowescape_how_to_play_wrong_move))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.arrowescape_rule_1_title, Res.string.arrowescape_rule_1_body)
    RuleRow(2, Res.string.arrowescape_rule_2_title, Res.string.arrowescape_rule_2_body)
    RuleRow(3, Res.string.arrowescape_rule_3_title, Res.string.arrowescape_rule_3_body)
}

@Composable
private fun MatchingPairsHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.matchingpairs_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.matchingpairs_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.WarningAmber, stringResource(Res.string.how_to_play_wrong_move_title))
    BodyText(stringResource(Res.string.matchingpairs_how_to_play_wrong_move))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.matchingpairs_rule_1_title, Res.string.matchingpairs_rule_1_body)
    RuleRow(2, Res.string.matchingpairs_rule_2_title, Res.string.matchingpairs_rule_2_body)
    RuleRow(3, Res.string.matchingpairs_rule_3_title, Res.string.matchingpairs_rule_3_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_tips_title)) {
        TechniqueItem(Res.string.matchingpairs_tip_1_title, Res.string.matchingpairs_tip_1_body)
        TechniqueItem(Res.string.matchingpairs_tip_2_title, Res.string.matchingpairs_tip_2_body)
    }

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.matchingpairs_how_to_play_scoring))
    }
}

@Composable
private fun HashiHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.hashi_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.hashi_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.WarningAmber, stringResource(Res.string.how_to_play_wrong_move_title))
    BodyText(stringResource(Res.string.hashi_how_to_play_wrong_move))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.hashi_rule_1_title, Res.string.hashi_rule_1_body)
    RuleRow(2, Res.string.hashi_rule_2_title, Res.string.hashi_rule_2_body)
    RuleRow(3, Res.string.hashi_rule_3_title, Res.string.hashi_rule_3_body)
    RuleRow(4, Res.string.hashi_rule_4_title, Res.string.hashi_rule_4_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.hashi_how_to_play_scoring))
    }
}

@Composable
private fun CryptarithmHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.cryptarithm_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.cryptarithm_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.WarningAmber, stringResource(Res.string.how_to_play_wrong_move_title))
    BodyText(stringResource(Res.string.cryptarithm_how_to_play_wrong_move))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.cryptarithm_rule_one_digit_title, Res.string.cryptarithm_rule_one_digit_body)
    RuleRow(2, Res.string.cryptarithm_rule_same_letter_title, Res.string.cryptarithm_rule_same_letter_body)
    RuleRow(3, Res.string.cryptarithm_rule_no_leading_zero_title, Res.string.cryptarithm_rule_no_leading_zero_body)
    RuleRow(4, Res.string.cryptarithm_rule_order_title, Res.string.cryptarithm_rule_order_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Lightbulb, stringResource(Res.string.cryptarithm_how_to_play_tricks_title))
    RuleRow(1, Res.string.cryptarithm_trick_leading_one_title, Res.string.cryptarithm_trick_leading_one_body)
    RuleRow(2, Res.string.cryptarithm_trick_reversal_title, Res.string.cryptarithm_trick_reversal_body)
    RuleRow(3, Res.string.cryptarithm_trick_zero_one_title, Res.string.cryptarithm_trick_zero_one_body)
    RuleRow(4, Res.string.cryptarithm_trick_units_title, Res.string.cryptarithm_trick_units_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.cryptarithm_how_to_play_scoring))
    }
}

@Composable
private fun CircuitHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.circuit_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.circuit_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.WarningAmber, stringResource(Res.string.how_to_play_wrong_move_title))
    BodyText(stringResource(Res.string.circuit_how_to_play_wrong_move))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.circuit_rule_1_title, Res.string.circuit_rule_1_body)
    RuleRow(2, Res.string.circuit_rule_2_title, Res.string.circuit_rule_2_body)
    RuleRow(3, Res.string.circuit_rule_3_title, Res.string.circuit_rule_3_body)
    RuleRow(4, Res.string.circuit_rule_4_title, Res.string.circuit_rule_4_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.circuit_how_to_play_scoring))
    }
}

@Composable
private fun LinksHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.links_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.links_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.WarningAmber, stringResource(Res.string.how_to_play_wrong_move_title))
    BodyText(stringResource(Res.string.links_how_to_play_wrong_move))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.links_rule_1_title, Res.string.links_rule_1_body)
    RuleRow(2, Res.string.links_rule_2_title, Res.string.links_rule_2_body)
    RuleRow(3, Res.string.links_rule_3_title, Res.string.links_rule_3_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.links_how_to_play_scoring))
    }
}

@Composable
private fun BlockEscapeHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.blockescape_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.blockescape_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.WarningAmber, stringResource(Res.string.how_to_play_wrong_move_title))
    BodyText(stringResource(Res.string.blockescape_how_to_play_wrong_move))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.blockescape_rule_1_title, Res.string.blockescape_rule_1_body)
    RuleRow(2, Res.string.blockescape_rule_2_title, Res.string.blockescape_rule_2_body)
    RuleRow(3, Res.string.blockescape_rule_3_title, Res.string.blockescape_rule_3_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.blockescape_how_to_play_scoring))
    }
}

@Composable
private fun WordSwapHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.wordswap_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.wordswap_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.WarningAmber, stringResource(Res.string.how_to_play_wrong_move_title))
    BodyText(stringResource(Res.string.wordswap_how_to_play_wrong_move))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.wordswap_rule_1_title, Res.string.wordswap_rule_1_body)
    RuleRow(2, Res.string.wordswap_rule_2_title, Res.string.wordswap_rule_2_body)
    RuleRow(3, Res.string.wordswap_rule_3_title, Res.string.wordswap_rule_3_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.wordswap_how_to_play_scoring))
    }
}

@Composable
private fun StarBattleHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.starbattle_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.starbattle_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.WarningAmber, stringResource(Res.string.how_to_play_wrong_move_title))
    BodyText(stringResource(Res.string.starbattle_how_to_play_wrong_move))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.starbattle_rule_1_title, Res.string.starbattle_rule_1_body)
    RuleRow(2, Res.string.starbattle_rule_2_title, Res.string.starbattle_rule_2_body)
    RuleRow(3, Res.string.starbattle_rule_3_title, Res.string.starbattle_rule_3_body)
    RuleRow(4, Res.string.starbattle_rule_4_title, Res.string.starbattle_rule_4_body)
}

@Composable
private fun GuessByNumbersExample() {
    Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        "wrong".forEach { letter -> GuessByNumbersLetterTile(letter = letter, isActiveRow = false) }
        GuessByNumbersNumberChip(stringResource(Res.string.guessbynumbers_matches_label), 4)
        GuessByNumbersNumberChip(stringResource(Res.string.guessbynumbers_exact_label), 2)
    }
}

@Composable
private fun GuessByNumbersHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.guessbynumbers_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.guessbynumbers_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.guessbynumbers_rule_1_title, Res.string.guessbynumbers_rule_1_body)
    RuleRow(2, Res.string.guessbynumbers_rule_2_title, Res.string.guessbynumbers_rule_2_body)
    GuessByNumbersExample()
    RuleRow(3, Res.string.guessbynumbers_rule_3_title, Res.string.guessbynumbers_rule_3_body)
    RuleRow(4, Res.string.guessbynumbers_rule_4_title, Res.string.guessbynumbers_rule_4_body)

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    Accordion(stringResource(Res.string.how_to_play_scoring_title)) {
        BodyText(stringResource(Res.string.guessbynumbers_how_to_play_scoring))
    }
}

@Composable
private fun WhoDidItHowToPlay() {
    SectionHeader(Icons.Outlined.EmojiEvents, stringResource(Res.string.how_to_play_goal_title))
    BodyText(stringResource(Res.string.whodidit_how_to_play_goal))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.PanTool, stringResource(Res.string.how_to_play_controls_title))
    BodyText(stringResource(Res.string.whodidit_how_to_play_controls))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.WarningAmber, stringResource(Res.string.how_to_play_wrong_move_title))
    BodyText(stringResource(Res.string.whodidit_how_to_play_wrong_move))

    HorizontalDivider(Modifier.padding(vertical = 20.dp))
    SectionHeader(Icons.Outlined.Description, stringResource(Res.string.how_to_play_rules_title))
    RuleRow(1, Res.string.whodidit_rule_1_title, Res.string.whodidit_rule_1_body)
    RuleRow(2, Res.string.whodidit_rule_2_title, Res.string.whodidit_rule_2_body)
    RuleRow(3, Res.string.whodidit_rule_3_title, Res.string.whodidit_rule_3_body)
    RuleRow(4, Res.string.whodidit_rule_4_title, Res.string.whodidit_rule_4_body)
}
