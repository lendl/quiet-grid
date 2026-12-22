package com.quietgrid.app.core

const val SUPPORT_EMAIL = "quiet-grid@outlook.com"
const val REPO_URL = "https://github.com/lendl/quiet-grid"
const val ISSUES_URL = "$REPO_URL/issues"
const val DISCUSSIONS_URL = "$REPO_URL/discussions"
const val PLAY_STORE_APP_URL = "market://details?id=com.quietgrid.app"
const val PLAY_STORE_WEB_URL = "https://play.google.com/store/apps/details?id=com.quietgrid.app"
const val APP_STORE_ID = "6838225931"
const val APP_STORE_REVIEW_URL = "https://apps.apple.com/app/id$APP_STORE_ID?action=write-review"

enum class ReviewStore { PLAY_STORE, APP_STORE }

data class StoreReview(val store: ReviewStore, val urls: List<String>)

val playStoreReview = StoreReview(ReviewStore.PLAY_STORE, listOf(PLAY_STORE_APP_URL, PLAY_STORE_WEB_URL))
val appStoreReview = StoreReview(ReviewStore.APP_STORE, listOf(APP_STORE_REVIEW_URL))

private const val HEX_DIGITS = "0123456789ABCDEF"

private fun isUnreservedByte(value: Int): Boolean =
    value in 'A'.code..'Z'.code || value in 'a'.code..'z'.code || value in '0'.code..'9'.code ||
        value == '-'.code || value == '.'.code || value == '_'.code || value == '~'.code

fun encodeUrlComponent(value: String): String = buildString {
    value.encodeToByteArray().forEach { byte ->
        val unsigned = byte.toInt() and 0xFF
        if (isUnreservedByte(unsigned)) {
            append(unsigned.toChar())
        } else {
            append('%')
            append(HEX_DIGITS[unsigned shr 4])
            append(HEX_DIGITS[unsigned and 0xF])
        }
    }
}

data class FeedbackDraft(val title: String, val body: String) {
    val githubIssueUrl: String
        get() = "$ISSUES_URL/new?title=${encodeUrlComponent(title)}&body=${encodeUrlComponent(body)}"

    val emailUrl: String
        get() = buildEmailUrl(title, body.lines().joinToString("\n") { it.removePrefix("## ") })

    val links: FeedbackLinks
        get() = FeedbackLinks(githubIssueUrl, emailUrl)
}

data class FeedbackLinks(val githubUrl: String, val emailUrl: String)

fun buildEmailUrl(subject: String, body: String): String {
    val fullSubject = "Quiet Grid: ${subject.trim()}".trim()
    val crlfBody = body.replace("\r\n", "\n").replace("\n", "\r\n")
    return "mailto:$SUPPORT_EMAIL?subject=${encodeUrlComponent(fullSubject)}&body=${encodeUrlComponent(crlfBody)}"
}

fun buildDiscussionLinks(discussionUrl: String, question: String, appVersion: String): FeedbackLinks = FeedbackLinks(
    githubUrl = discussionUrl,
    emailUrl = buildEmailUrl(question, listOf("", "", "Version: $appVersion").joinToString("\n")),
)

fun buildBugReport(appVersion: String, system: String, device: String): FeedbackDraft = FeedbackDraft(
    "[Bug] ",
    listOf(
        "## What happened",
        "",
        "Describe the problem you ran into.",
        "",
        "## Steps to reproduce",
        "",
        "1. ",
        "2. ",
        "3. ",
        "",
        "## Expected behavior",
        "",
        "Describe what you expected instead.",
        "",
        "## App",
        "",
        "Version: $appVersion",
        "System: $system",
        "Device: $device",
    ).joinToString("\n"),
)

fun buildFeatureRequest(): FeedbackDraft = FeedbackDraft(
    "[Feature] ",
    listOf(
        "## What would help",
        "",
        "Describe the feature or improvement you would like to see.",
        "",
        "## Why it would help",
        "",
        "Share the problem it would solve or what would feel better.",
    ).joinToString("\n"),
)

fun buildPuzzleReport(
    gameKey: String,
    difficultyKey: String,
    puzzleId: String?,
    dailyDate: String?,
    result: String,
    appVersion: String,
    appLanguage: String,
    system: String,
    device: String,
): FeedbackDraft = FeedbackDraft(
    listOfNotNull("[Puzzle]", gameKey, difficultyKey, puzzleId).joinToString(" "),
    listOfNotNull(
        "## What went wrong",
        "",
        "Describe the problem (for example: more than one solution, a correct move was rejected, a clue looks wrong).",
        "",
        "## Puzzle",
        "",
        "Game: $gameKey",
        "Difficulty: $difficultyKey",
        "Puzzle: ${puzzleId ?: "generated"}",
        dailyDate?.let { "Daily: $it" },
        "Result: $result",
        "",
        "## App",
        "",
        "Version: $appVersion",
        "Language: $appLanguage",
        "System: $system",
        "Device: $device",
    ).joinToString("\n"),
)

fun buildThemeWordsReport(
    gameKey: String,
    themeId: String,
    locale: String,
    added: List<String>,
    removed: List<String>,
    appVersion: String,
): FeedbackDraft {
    fun section(heading: String, words: List<String>): List<String> =
        if (words.isEmpty()) emptyList() else listOf("## $heading", "") + words.map { "- $it" } + ""
    return FeedbackDraft(
        "[Theme words] $themeId ($locale)",
        (
            listOf(
                "## Theme",
                "",
                "Theme: $themeId",
                "Language: $locale",
                "Game: $gameKey",
                "",
            ) +
                section("Add", added) +
                section("Remove", removed) +
                listOf(
                    "## Notes",
                    "",
                    "Anything else about these words (optional).",
                    "",
                    "## App",
                    "",
                    "Version: $appVersion",
                )
            ).joinToString("\n"),
    )
}
