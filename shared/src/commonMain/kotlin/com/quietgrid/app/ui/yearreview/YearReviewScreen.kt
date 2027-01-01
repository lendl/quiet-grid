package com.quietgrid.app.ui.yearreview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quietgrid.app.appViewModel
import com.quietgrid.app.core.yearreview.YearReview
import com.quietgrid.app.ui.theme.LocalIsPencilTheme
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.year_review_close
import com.quietgrid.shared.resources.year_review_next_page
import com.quietgrid.shared.resources.year_review_not_ready
import com.quietgrid.shared.resources.year_review_page
import com.quietgrid.shared.resources.year_review_previous_page
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

private const val COVER = 0
private const val SOLVED = 1
private const val FIXED_PAGES = 3

@Composable
fun yearReviewViewModel(): YearReviewViewModel = appViewModel { graph ->
    YearReviewViewModel(
        history = graph.playHistoryRepository,
        badges = graph.badgeRepository,
        settings = graph.settingsRepository,
        milestones = { graph.journeyProgressDao.allMilestones() },
    )
}

@Composable
fun YearReviewScreen(onClose: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel = yearReviewViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val review = state.review
    if (review == null) {
        if (!state.loading) NotReady(onClose, modifier)
        return
    }
    LaunchedEffect(review.year) { viewModel.hideCard() }
    YearReviewDesk(review, onClose, modifier)
}

@Composable
fun YearReviewDesk(review: YearReview, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val book = rememberYearBookState(review.pages.size + FIXED_PAGES)
    BoxWithConstraints(modifier.fillMaxSize().background(deskColor())) {
        if (maxWidth > maxHeight && maxHeight < 560.dp) {
            Row(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxHeight().padding(start = 8.dp, top = 8.dp, bottom = 8.dp), contentAlignment = Alignment.Center) {
                    ReviewBook(review, book, Modifier.widthIn(max = 840.dp).fillMaxSize())
                }
                CloseButton(onClose)
            }
        } else {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.widthIn(max = 540.dp).fillMaxWidth(), contentAlignment = Alignment.CenterEnd) { CloseButton(onClose) }
                Box(Modifier.weight(1f).fillMaxWidth().padding(start = 10.dp, end = 10.dp, bottom = 14.dp), contentAlignment = Alignment.Center) {
                    ReviewBook(review, book, Modifier.widthIn(max = 540.dp).heightIn(max = 960.dp).fillMaxSize())
                }
            }
        }
    }
}

@Composable
private fun CloseButton(onClose: () -> Unit) {
    IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
        Icon(
            Icons.Filled.Close,
            contentDescription = stringResource(Res.string.year_review_close),
            tint = if (LocalIsPencilTheme.current) Color.Black else Color.White,
        )
    }
}

@Composable
private fun ReviewBook(review: YearReview, book: YearBookState, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    val papers = listOf(coverPaper(), solvedPaper()) + review.pages.map { paperOf(it) } + sharePaper()
    YearBook(book, paperOf = { papers[it] }, modifier) { page, reveal ->
        val paper = papers[page]
        Box(Modifier.fillMaxSize()) {
            when (page) {
                COVER -> CoverPage(review.year, paper, reveal, onOpen = { scope.launch { book.turnBy(1) } })
                SOLVED -> SolvedPage(review, page, paper, reveal)
                book.pageCount - 1 -> YearSharePage(review, paper, reveal)
                else -> PickedPage(review.pages[page - SOLVED - 1], page, paper, reveal)
            }
            if (page != COVER) {
                PageFooter(
                    page = page,
                    paper = paper,
                    canGoForward = page < book.pageCount - 1,
                    onTurn = { direction -> scope.launch { book.turnBy(direction) } },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}

@Composable
private fun PageFooter(page: Int, paper: BookPaper, canGoForward: Boolean, onTurn: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().padding(start = 14.dp, end = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = { onTurn(-1) }, modifier = Modifier.size(48.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.year_review_previous_page), tint = paper.soft)
        }
        BookText(stringResource(Res.string.year_review_page, page), 14.sp, paper, weight = FontWeight.SemiBold, soft = true, lines = 1)
        if (canGoForward) {
            IconButton(onClick = { onTurn(1) }, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = stringResource(Res.string.year_review_next_page), tint = paper.soft)
            }
        } else {
            Spacer(Modifier.size(48.dp))
        }
    }
}

@Composable
private fun NotReady(onClose: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(stringResource(Res.string.year_review_not_ready), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onClose, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(Res.string.year_review_close)) }
    }
}
