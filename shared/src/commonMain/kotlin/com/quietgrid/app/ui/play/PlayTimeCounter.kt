package com.quietgrid.app.ui.play

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.quietgrid.app.LocalAppGraph
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

private const val PLAY_TIME_STEP_SECONDS = 30L

@Composable
fun CountPlayTime() {
    val repository = LocalAppGraph.current.reviewAskRepository
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(repository, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                delay(PLAY_TIME_STEP_SECONDS.seconds)
                repository.addPlaySeconds(PLAY_TIME_STEP_SECONDS)
            }
        }
    }
}
