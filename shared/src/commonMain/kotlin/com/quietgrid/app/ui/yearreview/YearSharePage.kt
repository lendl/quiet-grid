package com.quietgrid.app.ui.yearreview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quietgrid.app.LocalAppGraph
import com.quietgrid.app.core.yearreview.YearReview
import com.quietgrid.app.ui.theme.LocalIsPencilTheme
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.year_review_share_button
import com.quietgrid.shared.resources.year_review_share_chooser
import com.quietgrid.shared.resources.year_review_share_failed
import com.quietgrid.shared.resources.year_review_share_preview
import com.quietgrid.shared.resources.year_review_share_title
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

private const val EXPORT_WIDTH_PX = 1080
private const val EXPORT_HEIGHT_PX = 1350
private const val CARD_RATIO = EXPORT_WIDTH_PX.toFloat() / EXPORT_HEIGHT_PX

@Composable
fun YearSharePage(review: YearReview, paper: BookPaper, reveal: Reveal, modifier: Modifier = Modifier) {
    val pictures = LocalAppGraph.current.pictureShare
    val scope = rememberCoroutineScope()
    val layer = rememberGraphicsLayer()
    val chooser = stringResource(Res.string.year_review_share_chooser)
    var busy by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }

    fun share() {
        if (busy) return
        busy = true
        failed = false
        scope.launch {
            try {
                failed = !pictures.share(layer.toImageBitmap(), chooser)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                failed = true
            } finally {
                busy = false
            }
        }
    }

    BoxWithConstraints(modifier.fillMaxSize().padding(start = 26.dp, end = 20.dp, top = 20.dp, bottom = 52.dp)) {
        if (maxWidth > maxHeight) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
                CardPreview(review, layer, Modifier.fillMaxHeight().late(reveal, CARD_DELAY))
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    PageTitle(stringResource(Res.string.year_review_share_title), paper, 26.sp)
                    ShareButton(busy, failed, paper, ::share)
                }
            }
        } else {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                PageTitle(stringResource(Res.string.year_review_share_title), paper, 28.sp, align = TextAlign.Center)
                Box(Modifier.weight(1f).fillMaxWidth().padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                    CardPreview(review, layer, Modifier.late(reveal, CARD_DELAY))
                }
                ShareButton(busy, failed, paper, ::share)
            }
        }
    }
}

private const val CARD_DELAY = 0.2f

@Composable
private fun CardPreview(review: YearReview, layer: GraphicsLayer, modifier: Modifier = Modifier) {
    val label = stringResource(Res.string.year_review_share_preview)
    val shape = RoundedCornerShape(12.dp)
    CapturedPicture(
        EXPORT_WIDTH_PX,
        EXPORT_HEIGHT_PX,
        layer,
        modifier.aspectRatio(CARD_RATIO).shadow(6.dp, shape).clip(shape).clearAndSetSemantics { contentDescription = label },
    ) { CompositionLocalProvider(LocalIsPencilTheme provides false) { YearShareCard(review) } }
}

@Composable
private fun ShareButton(busy: Boolean, failed: Boolean, paper: BookPaper, onShare: () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (failed) {
            BookText(stringResource(Res.string.year_review_share_failed), 15.sp, paper, weight = FontWeight.SemiBold, align = TextAlign.Center)
        }
        Button(onClick = onShare, enabled = !busy, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(20.dp))
            Text(stringResource(Res.string.year_review_share_button), modifier = Modifier.padding(start = 10.dp), fontWeight = FontWeight.Bold, fontSize = 17.sp)
        }
    }
}

@Composable
private fun CapturedPicture(widthPx: Int, heightPx: Int, layer: GraphicsLayer, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    BoxWithConstraints(modifier) {
        val scale = constraints.maxWidth.toFloat() / widthPx
        Box(
            Modifier.layout { measurable, _ ->
                val placeable = measurable.measure(Constraints.fixed(widthPx, heightPx))
                layout((widthPx * scale).roundToInt(), (heightPx * scale).roundToInt()) {
                    placeable.placeWithLayer(0, 0) {
                        scaleX = scale
                        scaleY = scale
                        transformOrigin = TransformOrigin(0f, 0f)
                    }
                }
            },
        ) {
            CompositionLocalProvider(LocalDensity provides Density(widthPx.toFloat() / CARD_WIDTH_DP, 1f)) {
                Box(
                    Modifier.fillMaxSize().drawWithContent {
                        layer.record { this@drawWithContent.drawContent() }
                        drawLayer(layer)
                    },
                ) { content() }
            }
        }
    }
}
