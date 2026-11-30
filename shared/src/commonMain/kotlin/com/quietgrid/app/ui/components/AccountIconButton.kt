package com.quietgrid.app.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.account_menu_content_description
import org.jetbrains.compose.resources.stringResource

@Composable
fun AccountIconButton(onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    IconButton(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = Modifier.pressScale(interactionSource),
    ) {
        Icon(Icons.Filled.Menu, contentDescription = stringResource(Res.string.account_menu_content_description))
    }
}
