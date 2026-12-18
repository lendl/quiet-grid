package com.quietgrid.app.games.cryptarithm

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.width
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.quietgrid.app.ui.play.DockTool
import com.quietgrid.app.ui.play.PadKey
import com.quietgrid.app.ui.play.PlaySizeClass
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.common_clear
import com.quietgrid.shared.resources.cryptarithm_notes
import com.quietgrid.shared.resources.cryptarithm_undo

private val MIN_TABLE_COLUMN = 48.dp
private val UPRIGHT_TOP_PADDING = 4.dp
private val TABLE_SHAPE = RoundedCornerShape(4.dp)
private val TABLE_LINE = 2.dp
private const val USED_KEY_ALPHA = 0.5f

class CryptarithmDockModel(
    val letters: List<Char>,
    val digits: Map<Char, Int>,
    val notes: Map<Char, Set<Int>>,
    val givens: Set<Char>,
    val selected: Char?,
    val usedBy: Map<Int, Char>,
    val lockedDigits: Set<Int>,
    val zeroAllowed: Boolean,
    val noteMode: Boolean,
    val canUndo: Boolean,
    val clearEnabled: Boolean,
    val onLetter: (Char) -> Unit,
    val onDigit: (Int) -> Unit,
    val onToggleNotes: () -> Unit,
    val onClear: () -> Unit,
    val onUndo: () -> Unit,
)

fun cryptarithmDockModel(
    session: CryptarithmSession,
    onLetter: (Char) -> Unit,
    onDigit: (Int) -> Unit,
    onToggleNotes: () -> Unit,
    onClear: () -> Unit,
    onUndo: () -> Unit,
): CryptarithmDockModel {
    val givens = session.puzzle.givens.keys
    val selected = session.selected
    val editable = selected != null && selected !in givens
    return CryptarithmDockModel(
        letters = session.puzzle.letters,
        digits = session.digits,
        notes = session.notes,
        givens = givens,
        selected = selected,
        usedBy = session.digits.entries.associate { it.value to it.key },
        lockedDigits = (0..9).filter { isCryptarithmDigitLocked(session, it) }.toSet(),
        zeroAllowed = isCryptarithmZeroAllowed(session),
        noteMode = session.noteMode,
        canUndo = session.undo.isNotEmpty(),
        clearEnabled = editable && (selected in session.digits || session.notes[selected].orEmpty().isNotEmpty()),
        onLetter = onLetter,
        onDigit = onDigit,
        onToggleNotes = onToggleNotes,
        onClear = onClear,
        onUndo = onUndo,
    )
}

fun cryptarithmTableBands(letterCount: Int, availableWidth: Dp): List<Int> {
    if (letterCount <= 0) return emptyList()
    val perBand = (availableWidth / MIN_TABLE_COLUMN).toInt().coerceAtLeast(1)
    val bands = (letterCount + perBand - 1) / perBand
    val base = letterCount / bands
    val extra = letterCount % bands
    return List(bands) { if (it < extra) base + 1 else base }
}

private class CryptarithmDockMetrics(
    val nominalWidth: Dp,
    val labelHeight: Dp,
    val boxHeight: Dp,
    val keyHeight: Dp,
    val toolHeight: Dp,
    val toolIconSize: Dp,
    val toolLabelSize: TextUnit,
    val keyTextSize: TextUnit,
    val letterTextSize: TextUnit,
    val gap: Dp,
)

private fun cryptarithmDockMetrics(sizeClass: PlaySizeClass): CryptarithmDockMetrics = when (sizeClass) {
    PlaySizeClass.Compact -> CryptarithmDockMetrics(320.dp, 28.dp, 34.dp, 40.dp, 44.dp, 20.dp, 11.sp, 18.sp, 18.sp, 6.dp)
    PlaySizeClass.Medium -> CryptarithmDockMetrics(360.dp, 32.dp, 40.dp, 48.dp, 52.dp, 22.dp, 11.sp, 20.sp, 20.sp, 8.dp)
    PlaySizeClass.PhoneLandscape -> CryptarithmDockMetrics(300.dp, 26.dp, 32.dp, 44.dp, 40.dp, 20.dp, 11.sp, 18.sp, 17.sp, 6.dp)
    PlaySizeClass.TabletLandscape -> CryptarithmDockMetrics(400.dp, 44.dp, 56.dp, 72.dp, 72.dp, 28.dp, 14.sp, 30.sp, 28.sp, 14.dp)
    PlaySizeClass.TabletPortrait -> CryptarithmDockMetrics(600.dp, 44.dp, 56.dp, 64.dp, 72.dp, 28.dp, 14.sp, 28.sp, 28.sp, 12.dp)
}

fun cryptarithmDockHeight(sizeClass: PlaySizeClass, letterCount: Int): Dp {
    val metrics = cryptarithmDockMetrics(sizeClass)
    val bands = cryptarithmTableBands(letterCount, metrics.nominalWidth).size
    return UPRIGHT_TOP_PADDING +
        (metrics.labelHeight + TABLE_LINE + metrics.boxHeight) * bands +
        metrics.keyHeight * 2 +
        metrics.toolHeight +
        metrics.gap * (bands + 2)
}

@Composable
fun CryptarithmDock(sizeClass: PlaySizeClass, model: CryptarithmDockModel, modifier: Modifier = Modifier) {
    val metrics = cryptarithmDockMetrics(sizeClass)
    val bands = cryptarithmTableBands(model.letters.size, metrics.nominalWidth)
    when (sizeClass) {
        PlaySizeClass.PhoneLandscape, PlaySizeClass.TabletLandscape -> BoxWithConstraints(modifier.fillMaxSize()) {
            val tableHeight = (metrics.labelHeight + TABLE_LINE + metrics.boxHeight) * bands.size
            val space = maxHeight - tableHeight - metrics.toolHeight - metrics.gap * (bands.size + 3)
            val keyHeight = min(metrics.keyHeight, (space / 2).coerceAtLeast(0.dp))
            CryptarithmDockColumn(model, metrics, bands, keyHeight, Modifier.fillMaxSize(), Arrangement.spacedBy(metrics.gap, Alignment.CenterVertically))
        }
        else -> CryptarithmDockColumn(
            model,
            metrics,
            bands,
            metrics.keyHeight,
            modifier.fillMaxWidth().padding(top = UPRIGHT_TOP_PADDING),
            Arrangement.spacedBy(metrics.gap),
        )
    }
}

@Composable
private fun CryptarithmDockColumn(
    model: CryptarithmDockModel,
    metrics: CryptarithmDockMetrics,
    bands: List<Int>,
    keyHeight: Dp,
    modifier: Modifier,
    arrangement: Arrangement.Vertical,
) {
    Column(modifier, verticalArrangement = arrangement) {
        var start = 0
        bands.forEach { size ->
            val bandLetters = model.letters.subList(start, start + size)
            start += size
            CryptarithmLetterTable(bandLetters, bands.max(), model, metrics)
        }
        listOf(1..5, listOf(6, 7, 8, 9, 0)).forEach { rowDigits ->
            Row(Modifier.fillMaxWidth().height(keyHeight), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rowDigits.forEach { digit -> CryptarithmDigitKey(digit, model, metrics.keyTextSize, Modifier.weight(1f).fillMaxHeight()) }
            }
        }
        Row(
            Modifier.fillMaxWidth().height(metrics.toolHeight),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
            DockTool(
                Icons.Outlined.Edit,
                Res.string.cryptarithm_notes,
                metrics.toolIconSize,
                metrics.toolLabelSize,
                checked = model.noteMode,
                onClick = model.onToggleNotes,
            )
            DockTool(
                Icons.AutoMirrored.Outlined.Backspace,
                Res.string.common_clear,
                metrics.toolIconSize,
                metrics.toolLabelSize,
                enabled = model.clearEnabled,
                onClick = model.onClear,
            )
            DockTool(
                Icons.AutoMirrored.Outlined.Undo,
                Res.string.cryptarithm_undo,
                metrics.toolIconSize,
                metrics.toolLabelSize,
                enabled = model.canUndo,
                onClick = model.onUndo,
            )
        }
    }
}

@Composable
private fun CryptarithmLetterTable(letters: List<Char>, slots: Int, model: CryptarithmDockModel, metrics: CryptarithmDockMetrics) {
    val colors = MaterialTheme.colorScheme
    val line = colors.onSurface
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        Row(
            Modifier
                .fillMaxWidth(letters.size.toFloat() / slots)
                .border(TABLE_LINE, line, TABLE_SHAPE)
                .clip(TABLE_SHAPE),
        ) {
            letters.forEachIndexed { index, letter ->
                if (index > 0) Box(Modifier.width(TABLE_LINE).height(metrics.labelHeight + TABLE_LINE + metrics.boxHeight).background(line))
                CryptarithmLetterCell(letter, model, metrics, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CryptarithmLetterCell(letter: Char, model: CryptarithmDockModel, metrics: CryptarithmDockMetrics, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val given = letter in model.givens
    val digit = model.digits[letter]
    val fill = when {
        letter == model.selected -> colors.primaryContainer
        given -> colors.surfaceVariant
        else -> Color.Transparent
    }
    Column(
        modifier.clickable(enabled = !given, role = Role.Button) { model.onLetter(letter) },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().height(metrics.labelHeight), contentAlignment = Alignment.Center) {
            Text(
                letter.toString(),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = metrics.letterTextSize,
                    lineHeight = metrics.letterTextSize,
                    fontWeight = FontWeight.Black,
                ),
                color = colors.onSurface,
                maxLines = 1,
            )
        }
        Box(Modifier.fillMaxWidth().height(TABLE_LINE).background(colors.onSurface))
        Box(Modifier.fillMaxWidth().height(metrics.boxHeight).background(fill), contentAlignment = Alignment.Center) {
            val notes = model.notes[letter].orEmpty()
            when {
                digit != null -> Text(
                    digit.toString(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = metrics.keyTextSize,
                        lineHeight = metrics.keyTextSize,
                        fontWeight = if (given) FontWeight.Black else FontWeight.Bold,
                    ),
                    color = if (given) colors.onSurface else colors.primary,
                    maxLines = 1,
                )
                notes.isNotEmpty() -> Text(
                    notes.sorted().joinToString(" "),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 11.sp, textAlign = TextAlign.Center),
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                )
            }
        }
    }
}

@Composable
private fun CryptarithmDigitKey(digit: Int, model: CryptarithmDockModel, textSize: TextUnit, modifier: Modifier) {
    val selected = model.selected
    val editable = selected != null && selected !in model.givens
    val holder = model.usedBy[digit]
    val enabled = editable &&
        digit !in model.lockedDigits &&
        (digit != 0 || model.zeroAllowed) &&
        (!model.noteMode || selected !in model.digits)
    val active = if (model.noteMode) digit in model.notes[selected].orEmpty() else holder != null && holder == selected
    PadKey(active = active, enabled = enabled, onClick = { model.onDigit(digit) }, modifier = modifier) {
        val dimmed = holder != null && holder != selected
        Column(Modifier.alpha(if (dimmed) USED_KEY_ALPHA else 1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                digit.toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontSize = textSize, lineHeight = textSize, fontWeight = FontWeight.Medium),
            )
            if (dimmed) {
                Text(
                    holder.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 10.sp, fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}
