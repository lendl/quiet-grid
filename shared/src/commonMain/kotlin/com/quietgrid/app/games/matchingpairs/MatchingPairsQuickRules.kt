package com.quietgrid.app.games.matchingpairs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.quietgrid.engine.matchingpairs.MatchingPairsFace

private val MINI_CARD_SIZE = 22.dp
private val MINI_CARD_GAP = 4.dp
private val MINI_CARD_SHAPE = RoundedCornerShape(4.dp)
private val CAT = MatchingPairsFace(icon = "🐱")
private val FISH = MatchingPairsFace(icon = "🐠")

@Composable
fun MatchingPairsFlipPicture() {
    Row(horizontalArrangement = Arrangement.spacedBy(MINI_CARD_GAP)) {
        MiniCard(CAT)
        MiniCard(null)
        MiniCard(FISH)
    }
}

@Composable
fun MatchingPairsMatchPicture() {
    Row(horizontalArrangement = Arrangement.spacedBy(MINI_CARD_GAP)) {
        MiniCard(CAT, matched = true)
        MiniCard(CAT, matched = true)
    }
}

@Composable
fun MatchingPairsRememberPicture() {
    Row(horizontalArrangement = Arrangement.spacedBy(MINI_CARD_GAP)) {
        MiniCard(null)
        MiniCard(FISH)
        MiniCard(null)
    }
}

@Composable
private fun MiniCard(face: MatchingPairsFace?, matched: Boolean = false) {
    val palette = rememberMatchingPairsPalette()
    Box(
        Modifier
            .size(MINI_CARD_SIZE)
            .alpha(if (matched) 0.55f else 1f)
            .background(if (face == null) palette.back else palette.face, MINI_CARD_SHAPE),
    ) {
        if (face == null) MatchingPairsCardBack(palette) else MatchingPairsFaceContent(face, palette)
    }
}
