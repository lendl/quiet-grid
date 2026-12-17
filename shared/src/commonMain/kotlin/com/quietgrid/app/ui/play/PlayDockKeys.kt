package com.quietgrid.app.ui.play

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val PAD_KEY_SHAPE = RoundedCornerShape(10.dp)
private val DOCK_TOOL_SHAPE = RoundedCornerShape(14.dp)
private val DOCK_TOOL_MAX_WIDTH = 120.dp

@Composable
fun PadKey(
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val contentColor = when {
        active -> MaterialTheme.colorScheme.onPrimary
        enabled -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = PAD_KEY_SHAPE,
        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        contentColor = contentColor,
        border = if (active) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
fun RowScope.DockTool(
    icon: ImageVector,
    labelRes: StringResource,
    iconSize: Dp,
    labelSize: TextUnit,
    modifier: Modifier = Modifier,
    checked: Boolean? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val active = checked == true
    val contentColor = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
        active -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val toolModifier = modifier.weight(1f, fill = false).widthIn(max = DOCK_TOOL_MAX_WIDTH).fillMaxWidth().fillMaxHeight()
    val color = if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val content: @Composable () -> Unit = {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(iconSize))
            Text(
                stringResource(labelRes),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = labelSize, fontWeight = FontWeight.Medium),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    if (checked == null) {
        Surface(onClick = onClick, enabled = enabled, modifier = toolModifier, shape = DOCK_TOOL_SHAPE, color = color, contentColor = contentColor, content = content)
    } else {
        Surface(
            checked = checked,
            onCheckedChange = { onClick() },
            enabled = enabled,
            modifier = toolModifier,
            shape = DOCK_TOOL_SHAPE,
            color = color,
            contentColor = contentColor,
            content = content,
        )
    }
}
