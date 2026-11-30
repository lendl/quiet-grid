package com.quietgrid.app.core

import org.jetbrains.compose.resources.StringResource

data class HelpWantedItem(val titleRes: StringResource, val blurbRes: StringResource, val url: String)

val HELP_WANTED_ITEMS: List<HelpWantedItem> = emptyList()
