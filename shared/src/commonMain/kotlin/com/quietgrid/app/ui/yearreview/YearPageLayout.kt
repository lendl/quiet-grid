package com.quietgrid.app.ui.yearreview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.movableContentWithReceiverOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quietgrid.app.ui.theme.rememberPlusJakartaSans
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.year_review_number
import org.jetbrains.compose.resources.stringResource

val SHORT_PAGE_HEIGHT = 560.dp
private val FULL_BOARD_PAGE_HEIGHT = 760.dp
private const val BOARD_HEIGHT_SHARE = 0.44f
private const val SHORT_BOARD_HEIGHT_SHARE = 0.38f
private const val LATE_DELAY = 1.5f
private const val LATE_SECONDS = 0.45f

@Composable
fun BookText(
    text: String,
    size: TextUnit,
    paper: BookPaper,
    modifier: Modifier = Modifier,
    weight: FontWeight = FontWeight.ExtraBold,
    soft: Boolean = false,
    align: TextAlign = TextAlign.Start,
    lines: Int = Int.MAX_VALUE,
) {
    Text(
        text,
        modifier = modifier,
        color = if (soft) paper.soft else paper.ink,
        maxLines = lines,
        style = TextStyle(
            fontFamily = rememberPlusJakartaSans(),
            fontWeight = weight,
            fontSize = size,
            lineHeight = size * if (soft) 1.42f else 1.14f,
            letterSpacing = if (soft) 0.sp else size * -0.02f,
            textAlign = align,
        ),
    )
}

fun Modifier.late(reveal: Reveal, delay: Float = LATE_DELAY): Modifier = graphicsLayer {
    val shown = reveal.at(delay, LATE_SECONDS)
    alpha = shown
    translationY = (1f - shown) * 14.dp.toPx()
}

@Composable
fun PuzzlePage(
    number: Int,
    puzzleName: String,
    title: String,
    paper: BookPaper,
    modifier: Modifier = Modifier,
    board: (@Composable (Modifier) -> Unit)? = null,
    text: @Composable ColumnScope.() -> Unit,
) {
    val currentBoard by rememberUpdatedState(board)
    val currentText by rememberUpdatedState(text)
    val boardSlot = remember { movableContentOf { currentBoard?.invoke(Modifier) } }
    val textSlot = remember { movableContentWithReceiverOf<ColumnScope> { currentText() } }
    val hasBoard = board != null
    BoxWithConstraints(modifier.fillMaxSize().padding(start = 26.dp, end = 20.dp, top = 20.dp)) {
        val wide = maxWidth > maxHeight
        val short = maxHeight < SHORT_PAGE_HEIGHT
        val boardHeight = maxHeight * if (maxHeight < FULL_BOARD_PAGE_HEIGHT) SHORT_BOARD_HEIGHT_SHARE else BOARD_HEIGHT_SHARE
        Column(Modifier.fillMaxSize()) {
            PageHeader(number, puzzleName, paper)
            if (wide) {
                Row(Modifier.fillMaxSize().padding(top = 10.dp, bottom = 52.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    if (hasBoard) {
                        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) { boardSlot() }
                    }
                    Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState())) {
                        PageTitle(title, paper, 24.sp)
                        Spacer(Modifier.height(10.dp))
                        textSlot()
                    }
                }
            } else {
                Column(Modifier.fillMaxSize().padding(bottom = 52.dp).verticalScroll(rememberScrollState())) {
                    PageTitle(title, paper, if (short) 25.sp else 32.sp, Modifier.padding(top = 12.dp))
                    Spacer(Modifier.height(if (short) 12.dp else 18.dp))
                    if (hasBoard) {
                        Box(Modifier.fillMaxWidth().heightIn(max = boardHeight), contentAlignment = Alignment.Center) { boardSlot() }
                        Spacer(Modifier.height(if (short) 14.dp else 22.dp))
                    }
                    textSlot()
                }
            }
        }
    }
}

@Composable
private fun PageHeader(number: Int, puzzleName: String, paper: BookPaper) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            BookText(stringResource(Res.string.year_review_number, number), 13.sp, paper, lines = 1)
            BookText(puzzleName, 13.sp, paper, weight = FontWeight.SemiBold, soft = true, lines = 1)
        }
        Box(Modifier.padding(top = 8.dp).fillMaxWidth().height(2.dp).background(paper.ink))
    }
}

@Composable
fun PageTitle(title: String, paper: BookPaper, size: TextUnit, modifier: Modifier = Modifier, align: TextAlign = TextAlign.Start) =
    BookText(title, size, paper, modifier.semantics { heading() }, align = align)

@Composable
fun PageResult(value: String, body: String, paper: BookPaper, reveal: Reveal, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().late(reveal)) {
        BookText(value, 27.sp, paper)
        BookText(body, 17.sp, paper, Modifier.padding(top = 8.dp), weight = FontWeight.Medium, soft = true)
    }
}
