package com.quietgrid.app.platform

import android.os.Build

actual val blackCatEmojiSupported: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
