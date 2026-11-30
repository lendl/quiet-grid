package com.quietgrid.app.ui.screens

import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.mix_next_puzzle
import org.jetbrains.compose.resources.StringResource

fun mixAwarePrimaryLabel(isMixActive: Boolean, defaultLabelRes: StringResource): StringResource =
    if (isMixActive) Res.string.mix_next_puzzle else defaultLabelRes
