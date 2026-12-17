package com.quietgrid.app.games.cryptarithm

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quietgrid.app.ui.components.QuickRule
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.QuickStep
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LAYOUT_LINES
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.cryptarithm_quickstart_bullet_1
import com.quietgrid.shared.resources.cryptarithm_quickstart_bullet_2
import com.quietgrid.shared.resources.cryptarithm_quickstart_bullet_3
import com.quietgrid.shared.resources.cryptarithm_quickstart_goal
import com.quietgrid.shared.resources.cryptarithm_quickstart_hook
import com.quietgrid.shared.resources.cryptarithm_quickstep_1_body
import com.quietgrid.shared.resources.cryptarithm_quickstep_1_title
import com.quietgrid.shared.resources.cryptarithm_quickstep_2_body
import com.quietgrid.shared.resources.cryptarithm_quickstep_2_title
import com.quietgrid.shared.resources.cryptarithm_rule_no_leading_zero_title
import com.quietgrid.shared.resources.cryptarithm_rule_one_digit_title
import com.quietgrid.shared.resources.cryptarithm_rule_same_letter_title

private val PICTURE_WIDTH = 64.dp
private val PICTURE_HEIGHT = 40.dp
private val STEP_PICTURE_SIZE = 84.dp

private val STEP_ENTRY = CryptarithmPuzzleEntry(
    id = "cryptarithm-quickstep",
    difficulty = "easy",
    layout = CRYPTARITHM_LAYOUT_LINES,
    lines = listOf("C + C = DF"),
    givens = mapOf("C" to 7),
    solution = mapOf("C" to 7, "D" to 1, "F" to 4),
)

@Composable
private fun CryptarithmPicture(top: String, bottom: @Composable () -> Unit) {
    Box(Modifier.size(PICTURE_WIDTH, PICTURE_HEIGHT), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(top, fontSize = 14.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            bottom()
        }
    }
}

@Composable
private fun DigitLine(text: String, color: Color = MaterialTheme.colorScheme.primary) {
    Text(text, fontSize = 14.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold, color = color)
}

@Composable
fun CryptarithmOneDigitPicture() {
    CryptarithmPicture("C  D  F") { DigitLine("3  5  8") }
}

@Composable
fun CryptarithmSameLetterPicture() {
    CryptarithmPicture("C + C") { DigitLine("4 + 4") }
}

@Composable
fun CryptarithmNoLeadingZeroPicture() {
    val error = MaterialTheme.colorScheme.error
    val primary = MaterialTheme.colorScheme.primary
    CryptarithmPicture("CD") {
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(color = error, textDecoration = TextDecoration.LineThrough)) { append("0") }
                withStyle(SpanStyle(color = primary)) { append("5") }
            },
            fontSize = 14.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun CryptarithmStepPicture(digits: Map<Char, Int>, selected: Char?) {
    val grid = remember { cryptarithmGlyphGrid(STEP_ENTRY) }
    CryptarithmBoard(
        grid = grid,
        digits = digits,
        selected = selected,
        highlight = null,
        lineEvents = emptyList(),
        flash = null,
        onLetter = {},
        modifier = Modifier.size(STEP_PICTURE_SIZE),
    )
}

val CryptarithmQuickStart = QuickStartContent(
    goalRes = Res.string.cryptarithm_quickstart_goal,
    bulletRes = listOf(
        Res.string.cryptarithm_quickstart_bullet_1,
        Res.string.cryptarithm_quickstart_bullet_2,
        Res.string.cryptarithm_quickstart_bullet_3,
    ),
    hookRes = Res.string.cryptarithm_quickstart_hook,
    rules = listOf(
        QuickRule(Res.string.cryptarithm_rule_one_digit_title) { CryptarithmOneDigitPicture() },
        QuickRule(Res.string.cryptarithm_rule_same_letter_title) { CryptarithmSameLetterPicture() },
        QuickRule(Res.string.cryptarithm_rule_no_leading_zero_title) { CryptarithmNoLeadingZeroPicture() },
    ),
    steps = listOf(
        QuickStep(Res.string.cryptarithm_quickstep_1_title, Res.string.cryptarithm_quickstep_1_body) {
            CryptarithmStepPicture(mapOf('C' to 7, 'D' to 1), selected = 'D')
        },
        QuickStep(Res.string.cryptarithm_quickstep_2_title, Res.string.cryptarithm_quickstep_2_body) {
            CryptarithmStepPicture(mapOf('C' to 7, 'D' to 1, 'F' to 4), selected = 'F')
        },
    ),
)
