package com.quietgrid.cli.wordguess

import kotlin.test.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test

class WordGuessTierBuilderTest {
    @Test
    fun `loadWordGuessBlocklist reads lowercased entries and is empty for a locale without a file`() {
        assertEquals(setOf("peter", "fucks"), loadWordGuessBlocklist("xx"))
        assertEquals(emptySet<String>(), loadWordGuessBlocklist("zz"))
    }

    @Test
    fun `loadWordGuessAnswerBlocklist reads its own file, apart from the shared blocklist`() {
        assertEquals(setOf("smith", "ready"), loadWordGuessAnswerBlocklist("xx"))
    }

    @Test
    fun `removeWordGuessBlocklisted drops blocklisted words and keeps order`() {
        val words = listOf("there", "Peter", "right", "fücks")
        assertEquals(listOf("there", "right"), removeWordGuessBlocklisted(words, setOf("peter", "fucks")))
    }

    @Test
    fun `filterWordGuessByDictionary keeps frequency order and drops words missing from the dictionary`() {
        val ranked = listOf("nicht", "peter", "weiss", "haben", "daddy")
        val dictionary = listOf("haben", "weiß", "nicht")
        assertEquals(listOf("nicht", "weiss", "haben"), filterWordGuessByDictionary(ranked, dictionary))
    }

    @Test
    fun `buildWordGuessTiers keeps only words of the requested length`() {
        val raw = listOf("apple", "grape", "kiwi", "mango", "fig")
        val tiers = buildWordGuessTiers(raw, wordLength = 5, commonSize = 10, fullSize = 10)
        assertEquals(listOf("apple", "grape", "mango"), tiers.full)
    }

    @Test
    fun `buildWordGuessTiers drops non-alphabetic tokens and de-duplicates while preserving frequency order`() {
        val raw = listOf("apple", "a1b2c", "apple", "grape")
        val tiers = buildWordGuessTiers(raw, wordLength = 5, commonSize = 10, fullSize = 10)
        assertEquals(listOf("apple", "grape"), tiers.full)
    }

    @Test
    fun `buildWordGuessTiers ascii-folds accented letters`() {
        val raw = listOf("café", "mango")
        val tiers = buildWordGuessTiers(raw, wordLength = 4, commonSize = 10, fullSize = 10)
        assertEquals(listOf("cafe"), tiers.full)
    }

    @Test
    fun `buildWordGuessTiers folds eszett to double-s, which can shift word length`() {
        val raw = listOf("weiß")
        val foldedLength = buildWordGuessTiers(raw, wordLength = 5, commonSize = 10, fullSize = 10)
        assertTrue("weiss" in foldedLength.full)
        val originalLength = buildWordGuessTiers(raw, wordLength = 4, commonSize = 10, fullSize = 10)
        assertTrue(originalLength.full.isEmpty())
    }

    @Test
    fun `buildWordGuessTiers' common tier is a prefix of the full tier, sized independently`() {
        val raw = (1..20).map { "w${it}xyz" }
        val fiveLetterWords = listOf("aaaaa", "bbbbb", "ccccc", "ddddd", "eeeee")
        val tiers = buildWordGuessTiers(fiveLetterWords, wordLength = 5, commonSize = 2, fullSize = 4)
        assertEquals(listOf("aaaaa", "bbbbb"), tiers.common)
        assertEquals(listOf("aaaaa", "bbbbb", "ccccc", "ddddd"), tiers.full)
    }

    @Test
    fun `buildWordGuessTiers' dictionary contains every filtered word regardless of tier size`() {
        val fiveLetterWords = listOf("aaaaa", "bbbbb", "ccccc")
        val tiers = buildWordGuessTiers(fiveLetterWords, wordLength = 5, commonSize = 1, fullSize = 1)
        assertEquals(setOf("aaaaa", "bbbbb", "ccccc"), tiers.dictionary)
    }

    @Test
    fun `sortWordGuessByRarity puts words with fewer rare letters first`() {
        val words = listOf("puzzle", "cotton", "kayak")
        val sorted = sortWordGuessByRarity(words, locale = "en")
        assertEquals(listOf("cotton", "kayak", "puzzle"), sorted)
    }

    @Test
    fun `sortWordGuessByRarity does not preserve input order for tied words`() {
        val words = (1..50).map { "w${it}zzzz" }
        val sorted = sortWordGuessByRarity(words, locale = "en")
        assertEquals(words.toSet(), sorted.toSet())
        assertTrue(sorted != words, "tie-break should shuffle rather than keep alphabetical/input order")
    }

    @Test
    fun `sortWordGuessByRarity is deterministic across runs`() {
        val words = listOf("zebra", "apple", "grape", "mango", "table", "chair")
        val first = sortWordGuessByRarity(words, locale = "en")
        val second = sortWordGuessByRarity(words, locale = "en")
        assertEquals(first, second)
    }

    @Test
    fun `sortWordGuessByRarity counts occurrences of accented rare letters after folding`() {
        val words = listOf("kayak", "café")
        val sorted = sortWordGuessByRarity(words, locale = "fr")
        assertEquals(listOf("café", "kayak"), sorted)
    }

    @Test
    fun `sortWordGuessByRarity does not filter for a locale with no rare-letter set`() {
        val words = listOf("zebra", "apple")
        val sorted = sortWordGuessByRarity(words, locale = "de")
        assertEquals(words.toSet(), sorted.toSet())
    }

    @Test
    fun `buildWordGuessTiers drops roman numerals`() {
        val tiers = buildWordGuessTiers(listOf("mdccc", "mango", "cdiii"), wordLength = 5, commonSize = 10, fullSize = 10)
        assertEquals(listOf("mango"), tiers.full)
    }

    @Test
    fun `removeWordGuessEnglishLoanwords drops uninflected words that are also English`() {
        val words = listOf("ready", "water", "terug")
        val kept = removeWordGuessEnglishLoanwords(words, uninflected = setOf("ready", "terug"), english = setOf("ready", "water"))
        assertEquals(listOf("water", "terug"), kept)
    }

    @Test
    fun `wideWordGuessPool keeps the order of the other words when one word is removed`() {
        val words = listOf("aaaaa", "bbbbb", "ccccc", "ddddd", "eeeee", "fffff", "ggggg")
        val full = wideWordGuessPool(WordGuessTieredWords(common = emptyList(), full = words, dictionary = words.toSet()))
        val withoutOne = wideWordGuessPool(WordGuessTieredWords(common = emptyList(), full = words - "ddddd", dictionary = words.toSet()))
        assertEquals(full - "ddddd", withoutOne)
    }

    @Test
    fun `wideWordGuessPool spreads out words that differ only in the last letter`() {
        val words = ('a'..'z').map { "mang$it" } + ('a'..'z').map { "riva$it" }
        val pool = wideWordGuessPool(WordGuessTieredWords(common = emptyList(), full = words, dictionary = words.toSet()))
        val mangPositions = pool.indices.filter { pool[it].startsWith("mang") }
        assertTrue(mangPositions.last() - mangPositions.first() > 25)
    }
}
