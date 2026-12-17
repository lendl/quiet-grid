package com.quietgrid.app.core

import com.quietgrid.app.platform.Keep
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.animaldoku_tagline
import com.quietgrid.shared.resources.animaldoku_title
import com.quietgrid.shared.resources.arrowescape_tagline
import com.quietgrid.shared.resources.arrowescape_title
import com.quietgrid.shared.resources.blockescape_tagline
import com.quietgrid.shared.resources.blockescape_title
import com.quietgrid.shared.resources.blockfill_tagline
import com.quietgrid.shared.resources.blockfill_title
import com.quietgrid.shared.resources.chimp_tagline
import com.quietgrid.shared.resources.chimp_title
import com.quietgrid.shared.resources.circuit_tagline
import com.quietgrid.shared.resources.circuit_title
import com.quietgrid.shared.resources.cryptarithm_tagline
import com.quietgrid.shared.resources.cryptarithm_title
import com.quietgrid.shared.resources.game2048_tagline
import com.quietgrid.shared.resources.game2048_title
import com.quietgrid.shared.resources.game_nonogram_name
import com.quietgrid.shared.resources.game_takuzu_name
import com.quietgrid.shared.resources.games_category_logic
import com.quietgrid.shared.resources.games_category_memory
import com.quietgrid.shared.resources.games_category_spatial
import com.quietgrid.shared.resources.games_category_word
import com.quietgrid.shared.resources.guessbynumbers_tagline
import com.quietgrid.shared.resources.guessbynumbers_title
import com.quietgrid.shared.resources.hashi_tagline
import com.quietgrid.shared.resources.hashi_title
import com.quietgrid.shared.resources.hexminesweeper_tagline
import com.quietgrid.shared.resources.hexminesweeper_title
import com.quietgrid.shared.resources.killersudoku_tagline
import com.quietgrid.shared.resources.killersudoku_title
import com.quietgrid.shared.resources.links_tagline
import com.quietgrid.shared.resources.links_title
import com.quietgrid.shared.resources.matchingpairs_tagline
import com.quietgrid.shared.resources.matchingpairs_title
import com.quietgrid.shared.resources.minesweeper_tagline
import com.quietgrid.shared.resources.minesweeper_title
import com.quietgrid.shared.resources.minisudoku_tagline
import com.quietgrid.shared.resources.minisudoku_title
import com.quietgrid.shared.resources.nback_tagline
import com.quietgrid.shared.resources.nback_title
import com.quietgrid.shared.resources.nonogram_tagline
import com.quietgrid.shared.resources.sequencememory_tagline
import com.quietgrid.shared.resources.sequencememory_title
import com.quietgrid.shared.resources.starbattle_tagline
import com.quietgrid.shared.resources.starbattle_title
import com.quietgrid.shared.resources.sudoku_tagline
import com.quietgrid.shared.resources.sudoku_title
import com.quietgrid.shared.resources.takuzu_tagline
import com.quietgrid.shared.resources.themeclear_tagline
import com.quietgrid.shared.resources.themeclear_title
import com.quietgrid.shared.resources.whodidit_tagline
import com.quietgrid.shared.resources.whodidit_title
import com.quietgrid.shared.resources.wordguess_tagline
import com.quietgrid.shared.resources.wordguess_title
import com.quietgrid.shared.resources.wordsearch_tagline
import com.quietgrid.shared.resources.wordsearch_title
import com.quietgrid.shared.resources.wordswap_tagline
import com.quietgrid.shared.resources.wordswap_title
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource

@Keep
@Serializable
enum class GameId(val key: String) {
    CHIMPTEST("chimptest"),
    TAKUZU("takuzu"),
    NONOGRAM("nonogram"),
    MINESWEEPER("minesweeper"),
    SUDOKU("sudoku"),
    WORDSEARCH("wordsearch"),
    BLOCKFILL("blockfill"),
    WORDGUESS("wordguess"),
    ANIMALDOKU("animaldoku"),
    ARROWESCAPE("arrowescape"),
    GAME_2048("2048"),
    STARBATTLE("starbattle"),
    GUESSBYNUMBERS("guessbynumbers"),
    NBACK("nback"),
    THEMECLEAR("themeclear"),
    WHODIDIT("whodidit"),
    SEQUENCEMEMORY("sequencememory"),
    HASHI("hashi"),
    KILLERSUDOKU("killersudoku"),
    MINISUDOKU("minisudoku"),
    LINKS("links"),
    BLOCKESCAPE("blockescape"),
    WORDSWAP("wordswap"),
    CIRCUIT("circuit"),
    MATCHINGPAIRS("matchingpairs"),
    HEXMINESWEEPER("hexminesweeper"),
    CRYPTARITHM("cryptarithm"),
}

enum class GameCategory(val labelRes: StringResource) {
    LOGIC(Res.string.games_category_logic),
    WORD(Res.string.games_category_word),
    MEMORY(Res.string.games_category_memory),
    SPATIAL(Res.string.games_category_spatial),
}

data class GameMeta(
    val id: GameId,
    val titleRes: StringResource,
    val taglineRes: StringResource,
    val categories: Set<GameCategory>,
    val beta: Boolean = false,
    val isNew: Boolean = false,
)

object GameCatalog {
    val games: List<GameMeta> = listOf(
        GameMeta(GameId.CHIMPTEST, Res.string.chimp_title, Res.string.chimp_tagline, setOf(GameCategory.MEMORY)),
        GameMeta(GameId.TAKUZU, Res.string.game_takuzu_name, Res.string.takuzu_tagline, setOf(GameCategory.LOGIC)),
        GameMeta(GameId.NONOGRAM, Res.string.game_nonogram_name, Res.string.nonogram_tagline, setOf(GameCategory.LOGIC)),
        GameMeta(GameId.MINESWEEPER, Res.string.minesweeper_title, Res.string.minesweeper_tagline, setOf(GameCategory.LOGIC)),
        GameMeta(GameId.SUDOKU, Res.string.sudoku_title, Res.string.sudoku_tagline, setOf(GameCategory.LOGIC)),
        GameMeta(GameId.MINISUDOKU, Res.string.minisudoku_title, Res.string.minisudoku_tagline, setOf(GameCategory.LOGIC)),
        GameMeta(GameId.WORDSEARCH, Res.string.wordsearch_title, Res.string.wordsearch_tagline, setOf(GameCategory.WORD)),
        GameMeta(GameId.BLOCKFILL, Res.string.blockfill_title, Res.string.blockfill_tagline, setOf(GameCategory.SPATIAL)),
        GameMeta(GameId.WORDGUESS, Res.string.wordguess_title, Res.string.wordguess_tagline, setOf(GameCategory.WORD)),
        GameMeta(GameId.ANIMALDOKU, Res.string.animaldoku_title, Res.string.animaldoku_tagline, setOf(GameCategory.LOGIC, GameCategory.SPATIAL)),
        GameMeta(GameId.ARROWESCAPE, Res.string.arrowescape_title, Res.string.arrowescape_tagline, setOf(GameCategory.SPATIAL)),
        GameMeta(GameId.GAME_2048, Res.string.game2048_title, Res.string.game2048_tagline, setOf(GameCategory.SPATIAL)),
        GameMeta(GameId.STARBATTLE, Res.string.starbattle_title, Res.string.starbattle_tagline, setOf(GameCategory.LOGIC, GameCategory.SPATIAL)),
        GameMeta(GameId.GUESSBYNUMBERS, Res.string.guessbynumbers_title, Res.string.guessbynumbers_tagline, setOf(GameCategory.WORD, GameCategory.LOGIC)),
        GameMeta(GameId.NBACK, Res.string.nback_title, Res.string.nback_tagline, setOf(GameCategory.MEMORY), beta = true),
        GameMeta(GameId.THEMECLEAR, Res.string.themeclear_title, Res.string.themeclear_tagline, setOf(GameCategory.WORD)),
        GameMeta(GameId.WHODIDIT, Res.string.whodidit_title, Res.string.whodidit_tagline, setOf(GameCategory.LOGIC), beta = true),
        GameMeta(GameId.SEQUENCEMEMORY, Res.string.sequencememory_title, Res.string.sequencememory_tagline, setOf(GameCategory.MEMORY)),
        GameMeta(GameId.HASHI, Res.string.hashi_title, Res.string.hashi_tagline, setOf(GameCategory.LOGIC, GameCategory.SPATIAL), isNew = true),
        GameMeta(GameId.LINKS, Res.string.links_title, Res.string.links_tagline, setOf(GameCategory.LOGIC, GameCategory.SPATIAL)),
        GameMeta(GameId.BLOCKESCAPE, Res.string.blockescape_title, Res.string.blockescape_tagline, setOf(GameCategory.LOGIC, GameCategory.SPATIAL)),
        GameMeta(GameId.WORDSWAP, Res.string.wordswap_title, Res.string.wordswap_tagline, setOf(GameCategory.WORD)),
        GameMeta(GameId.CIRCUIT, Res.string.circuit_title, Res.string.circuit_tagline, setOf(GameCategory.LOGIC, GameCategory.SPATIAL)),
        GameMeta(GameId.KILLERSUDOKU, Res.string.killersudoku_title, Res.string.killersudoku_tagline, setOf(GameCategory.LOGIC)),
        GameMeta(GameId.MATCHINGPAIRS, Res.string.matchingpairs_title, Res.string.matchingpairs_tagline, setOf(GameCategory.MEMORY), isNew = true),
        GameMeta(GameId.HEXMINESWEEPER, Res.string.hexminesweeper_title, Res.string.hexminesweeper_tagline, setOf(GameCategory.LOGIC), isNew = true),
        GameMeta(GameId.CRYPTARITHM, Res.string.cryptarithm_title, Res.string.cryptarithm_tagline, setOf(GameCategory.LOGIC), beta = true),
    )

    fun get(id: GameId): GameMeta = games.first { it.id == id }

    fun enabledGameIds(betaGamesEnabled: Boolean): Set<GameId> =
        games.filter { !it.beta || betaGamesEnabled }.map { it.id }.toSet()
}
