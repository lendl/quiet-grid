package com.quietgrid.app.ui.components

import com.quietgrid.app.core.badges.BadgeDef
import com.quietgrid.app.core.badges.BadgeIcon
import com.quietgrid.app.core.badges.JourneyStage
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.badge_all_journeys_desc
import com.quietgrid.shared.resources.badge_all_journeys_name
import com.quietgrid.shared.resources.badge_animaldoku_top_of_the_herd_desc
import com.quietgrid.shared.resources.badge_animaldoku_top_of_the_herd_name
import com.quietgrid.shared.resources.badge_arrowescape_no_bumps_desc
import com.quietgrid.shared.resources.badge_arrowescape_no_bumps_name
import com.quietgrid.shared.resources.badge_blockescape_clear_way_desc
import com.quietgrid.shared.resources.badge_blockescape_clear_way_name
import com.quietgrid.shared.resources.badge_blockfill_clean_board_desc
import com.quietgrid.shared.resources.badge_blockfill_clean_board_name
import com.quietgrid.shared.resources.badge_blockfill_three_at_once_desc
import com.quietgrid.shared.resources.badge_blockfill_three_at_once_name
import com.quietgrid.shared.resources.badge_blockfill_two_at_once_desc
import com.quietgrid.shared.resources.badge_blockfill_two_at_once_name
import com.quietgrid.shared.resources.badge_chapter_one_desc
import com.quietgrid.shared.resources.badge_chapter_one_name
import com.quietgrid.shared.resources.badge_chimptest_sixteen_desc
import com.quietgrid.shared.resources.badge_chimptest_sixteen_name
import com.quietgrid.shared.resources.badge_chimptest_twelve_desc
import com.quietgrid.shared.resources.badge_chimptest_twelve_name
import com.quietgrid.shared.resources.badge_chimptest_twenty_desc
import com.quietgrid.shared.resources.badge_chimptest_twenty_name
import com.quietgrid.shared.resources.badge_circuit_live_wire_desc
import com.quietgrid.shared.resources.badge_circuit_live_wire_name
import com.quietgrid.shared.resources.badge_every_star_desc
import com.quietgrid.shared.resources.badge_every_star_name
import com.quietgrid.shared.resources.badge_expert_of_many_desc
import com.quietgrid.shared.resources.badge_expert_of_many_name
import com.quietgrid.shared.resources.badge_full_tour_desc
import com.quietgrid.shared.resources.badge_full_tour_name
import com.quietgrid.shared.resources.badge_game2048_1024_desc
import com.quietgrid.shared.resources.badge_game2048_1024_name
import com.quietgrid.shared.resources.badge_game2048_2048_desc
import com.quietgrid.shared.resources.badge_game2048_2048_name
import com.quietgrid.shared.resources.badge_game2048_4096_desc
import com.quietgrid.shared.resources.badge_game2048_4096_name
import com.quietgrid.shared.resources.badge_guessbynumbers_cracked_open_desc
import com.quietgrid.shared.resources.badge_guessbynumbers_cracked_open_name
import com.quietgrid.shared.resources.badge_guessbynumbers_few_clues_desc
import com.quietgrid.shared.resources.badge_guessbynumbers_few_clues_name
import com.quietgrid.shared.resources.badge_guessbynumbers_three_clues_desc
import com.quietgrid.shared.resources.badge_guessbynumbers_three_clues_name
import com.quietgrid.shared.resources.badge_journey_end_desc
import com.quietgrid.shared.resources.badge_journey_end_name
import com.quietgrid.shared.resources.badge_killersudoku_cage_keeper_desc
import com.quietgrid.shared.resources.badge_killersudoku_cage_keeper_name
import com.quietgrid.shared.resources.badge_links_unbroken_desc
import com.quietgrid.shared.resources.badge_links_unbroken_name
import com.quietgrid.shared.resources.badge_minesweeper_clean_sweep_desc
import com.quietgrid.shared.resources.badge_minesweeper_clean_sweep_name
import com.quietgrid.shared.resources.badge_minesweeper_every_flag_desc
import com.quietgrid.shared.resources.badge_minesweeper_every_flag_name
import com.quietgrid.shared.resources.badge_minesweeper_wide_open_desc
import com.quietgrid.shared.resources.badge_minesweeper_wide_open_name
import com.quietgrid.shared.resources.badge_minisudoku_small_summit_desc
import com.quietgrid.shared.resources.badge_minisudoku_small_summit_name
import com.quietgrid.shared.resources.badge_mixed_bag_desc
import com.quietgrid.shared.resources.badge_mixed_bag_name
import com.quietgrid.shared.resources.badge_nonogram_full_picture_desc
import com.quietgrid.shared.resources.badge_nonogram_full_picture_name
import com.quietgrid.shared.resources.badge_picked_back_up_desc
import com.quietgrid.shared.resources.badge_picked_back_up_name
import com.quietgrid.shared.resources.badge_pumpkin_patch_desc
import com.quietgrid.shared.resources.badge_pumpkin_patch_name
import com.quietgrid.shared.resources.badge_sequencememory_sixteen_desc
import com.quietgrid.shared.resources.badge_sequencememory_sixteen_name
import com.quietgrid.shared.resources.badge_sequencememory_twelve_desc
import com.quietgrid.shared.resources.badge_sequencememory_twelve_name
import com.quietgrid.shared.resources.badge_sequencememory_twenty_desc
import com.quietgrid.shared.resources.badge_sequencememory_twenty_name
import com.quietgrid.shared.resources.badge_slow_and_steady_desc
import com.quietgrid.shared.resources.badge_slow_and_steady_name
import com.quietgrid.shared.resources.badge_starbattle_night_owl_desc
import com.quietgrid.shared.resources.badge_starbattle_night_owl_name
import com.quietgrid.shared.resources.badge_starry_road_desc
import com.quietgrid.shared.resources.badge_starry_road_name
import com.quietgrid.shared.resources.badge_sudoku_summit_desc
import com.quietgrid.shared.resources.badge_sudoku_summit_name
import com.quietgrid.shared.resources.badge_takuzu_even_keel_desc
import com.quietgrid.shared.resources.badge_takuzu_even_keel_name
import com.quietgrid.shared.resources.badge_themeclear_deep_and_spotless_desc
import com.quietgrid.shared.resources.badge_themeclear_deep_and_spotless_name
import com.quietgrid.shared.resources.badge_themeclear_deep_theme_desc
import com.quietgrid.shared.resources.badge_themeclear_deep_theme_name
import com.quietgrid.shared.resources.badge_themeclear_spotless_desc
import com.quietgrid.shared.resources.badge_themeclear_spotless_name
import com.quietgrid.shared.resources.badge_wordguess_in_three_desc
import com.quietgrid.shared.resources.badge_wordguess_in_three_name
import com.quietgrid.shared.resources.badge_wordguess_in_two_desc
import com.quietgrid.shared.resources.badge_wordguess_in_two_name
import com.quietgrid.shared.resources.badge_wordguess_last_line_desc
import com.quietgrid.shared.resources.badge_wordguess_last_line_name
import com.quietgrid.shared.resources.badge_wordsearch_bright_eyes_desc
import com.quietgrid.shared.resources.badge_wordsearch_bright_eyes_name
import com.quietgrid.shared.resources.badge_wordsearch_every_corner_desc
import com.quietgrid.shared.resources.badge_wordsearch_every_corner_name
import com.quietgrid.shared.resources.badge_wordsearch_hidden_word_desc
import com.quietgrid.shared.resources.badge_wordsearch_hidden_word_name
import com.quietgrid.shared.resources.badge_hashi_far_shore_desc
import com.quietgrid.shared.resources.badge_hashi_far_shore_name
import com.quietgrid.shared.resources.badge_matchingpairs_perfect_recall_desc
import com.quietgrid.shared.resources.badge_matchingpairs_perfect_recall_name
import com.quietgrid.shared.resources.badge_wordswap_word_perfect_desc
import com.quietgrid.shared.resources.badge_wordswap_word_perfect_name
import org.jetbrains.compose.resources.StringResource

class BadgeText(val nameRes: StringResource, val descRes: StringResource)

private val JOURNEY_TEXT: Map<JourneyStage, BadgeText> = mapOf(
    JourneyStage.CHAPTER_ONE to BadgeText(Res.string.badge_chapter_one_name, Res.string.badge_chapter_one_desc),
    JourneyStage.JOURNEY_END to BadgeText(Res.string.badge_journey_end_name, Res.string.badge_journey_end_desc),
    JourneyStage.EVERY_STAR to BadgeText(Res.string.badge_every_star_name, Res.string.badge_every_star_desc),
)

private val BADGE_TEXT: Map<String, BadgeText> = mapOf(
    "full_tour" to BadgeText(Res.string.badge_full_tour_name, Res.string.badge_full_tour_desc),
    "expert_of_many" to BadgeText(Res.string.badge_expert_of_many_name, Res.string.badge_expert_of_many_desc),
    "mixed_bag" to BadgeText(Res.string.badge_mixed_bag_name, Res.string.badge_mixed_bag_desc),
    "all_journeys" to BadgeText(Res.string.badge_all_journeys_name, Res.string.badge_all_journeys_desc),
    "starry_road" to BadgeText(Res.string.badge_starry_road_name, Res.string.badge_starry_road_desc),
    "slow_and_steady" to BadgeText(Res.string.badge_slow_and_steady_name, Res.string.badge_slow_and_steady_desc),
    "picked_back_up" to BadgeText(Res.string.badge_picked_back_up_name, Res.string.badge_picked_back_up_desc),
    "pumpkin_patch" to BadgeText(Res.string.badge_pumpkin_patch_name, Res.string.badge_pumpkin_patch_desc),
    "sudoku_summit" to BadgeText(Res.string.badge_sudoku_summit_name, Res.string.badge_sudoku_summit_desc),
    "killersudoku_cage_keeper" to BadgeText(Res.string.badge_killersudoku_cage_keeper_name, Res.string.badge_killersudoku_cage_keeper_desc),
    "minisudoku_small_summit" to BadgeText(Res.string.badge_minisudoku_small_summit_name, Res.string.badge_minisudoku_small_summit_desc),
    "animaldoku_top_of_the_herd" to BadgeText(Res.string.badge_animaldoku_top_of_the_herd_name, Res.string.badge_animaldoku_top_of_the_herd_desc),
    "arrowescape_no_bumps" to BadgeText(Res.string.badge_arrowescape_no_bumps_name, Res.string.badge_arrowescape_no_bumps_desc),
    "starbattle_night_owl" to BadgeText(Res.string.badge_starbattle_night_owl_name, Res.string.badge_starbattle_night_owl_desc),
    "takuzu_even_keel" to BadgeText(Res.string.badge_takuzu_even_keel_name, Res.string.badge_takuzu_even_keel_desc),
    "nonogram_full_picture" to BadgeText(Res.string.badge_nonogram_full_picture_name, Res.string.badge_nonogram_full_picture_desc),
    "blockescape_clear_way" to BadgeText(Res.string.badge_blockescape_clear_way_name, Res.string.badge_blockescape_clear_way_desc),
    "circuit_live_wire" to BadgeText(Res.string.badge_circuit_live_wire_name, Res.string.badge_circuit_live_wire_desc),
    "links_unbroken" to BadgeText(Res.string.badge_links_unbroken_name, Res.string.badge_links_unbroken_desc),
    "wordswap_word_perfect" to BadgeText(Res.string.badge_wordswap_word_perfect_name, Res.string.badge_wordswap_word_perfect_desc),
    "matchingpairs_perfect_recall" to BadgeText(Res.string.badge_matchingpairs_perfect_recall_name, Res.string.badge_matchingpairs_perfect_recall_desc),
    "hashi_far_shore" to BadgeText(Res.string.badge_hashi_far_shore_name, Res.string.badge_hashi_far_shore_desc),
    "minesweeper_clean_sweep" to BadgeText(Res.string.badge_minesweeper_clean_sweep_name, Res.string.badge_minesweeper_clean_sweep_desc),
    "minesweeper_every_flag" to BadgeText(Res.string.badge_minesweeper_every_flag_name, Res.string.badge_minesweeper_every_flag_desc),
    "minesweeper_wide_open" to BadgeText(Res.string.badge_minesweeper_wide_open_name, Res.string.badge_minesweeper_wide_open_desc),
    "wordsearch_hidden_word" to BadgeText(Res.string.badge_wordsearch_hidden_word_name, Res.string.badge_wordsearch_hidden_word_desc),
    "wordsearch_every_corner" to BadgeText(Res.string.badge_wordsearch_every_corner_name, Res.string.badge_wordsearch_every_corner_desc),
    "wordsearch_bright_eyes" to BadgeText(Res.string.badge_wordsearch_bright_eyes_name, Res.string.badge_wordsearch_bright_eyes_desc),
    "wordguess_last_line" to BadgeText(Res.string.badge_wordguess_last_line_name, Res.string.badge_wordguess_last_line_desc),
    "wordguess_in_three" to BadgeText(Res.string.badge_wordguess_in_three_name, Res.string.badge_wordguess_in_three_desc),
    "wordguess_in_two" to BadgeText(Res.string.badge_wordguess_in_two_name, Res.string.badge_wordguess_in_two_desc),
    "guessbynumbers_cracked_open" to BadgeText(Res.string.badge_guessbynumbers_cracked_open_name, Res.string.badge_guessbynumbers_cracked_open_desc),
    "guessbynumbers_few_clues" to BadgeText(Res.string.badge_guessbynumbers_few_clues_name, Res.string.badge_guessbynumbers_few_clues_desc),
    "guessbynumbers_three_clues" to BadgeText(Res.string.badge_guessbynumbers_three_clues_name, Res.string.badge_guessbynumbers_three_clues_desc),
    "themeclear_spotless" to BadgeText(Res.string.badge_themeclear_spotless_name, Res.string.badge_themeclear_spotless_desc),
    "themeclear_deep_theme" to BadgeText(Res.string.badge_themeclear_deep_theme_name, Res.string.badge_themeclear_deep_theme_desc),
    "themeclear_deep_and_spotless" to BadgeText(Res.string.badge_themeclear_deep_and_spotless_name, Res.string.badge_themeclear_deep_and_spotless_desc),
    "blockfill_two_at_once" to BadgeText(Res.string.badge_blockfill_two_at_once_name, Res.string.badge_blockfill_two_at_once_desc),
    "blockfill_three_at_once" to BadgeText(Res.string.badge_blockfill_three_at_once_name, Res.string.badge_blockfill_three_at_once_desc),
    "blockfill_clean_board" to BadgeText(Res.string.badge_blockfill_clean_board_name, Res.string.badge_blockfill_clean_board_desc),
    "game2048_1024" to BadgeText(Res.string.badge_game2048_1024_name, Res.string.badge_game2048_1024_desc),
    "game2048_2048" to BadgeText(Res.string.badge_game2048_2048_name, Res.string.badge_game2048_2048_desc),
    "game2048_4096" to BadgeText(Res.string.badge_game2048_4096_name, Res.string.badge_game2048_4096_desc),
    "chimptest_twelve" to BadgeText(Res.string.badge_chimptest_twelve_name, Res.string.badge_chimptest_twelve_desc),
    "chimptest_sixteen" to BadgeText(Res.string.badge_chimptest_sixteen_name, Res.string.badge_chimptest_sixteen_desc),
    "chimptest_twenty" to BadgeText(Res.string.badge_chimptest_twenty_name, Res.string.badge_chimptest_twenty_desc),
    "sequencememory_twelve" to BadgeText(Res.string.badge_sequencememory_twelve_name, Res.string.badge_sequencememory_twelve_desc),
    "sequencememory_sixteen" to BadgeText(Res.string.badge_sequencememory_sixteen_name, Res.string.badge_sequencememory_sixteen_desc),
    "sequencememory_twenty" to BadgeText(Res.string.badge_sequencememory_twenty_name, Res.string.badge_sequencememory_twenty_desc),
)

fun badgeText(def: BadgeDef): BadgeText {
    val icon = def.icon
    return if (icon is BadgeIcon.Journey) JOURNEY_TEXT.getValue(icon.stage) else BADGE_TEXT.getValue(def.id)
}
