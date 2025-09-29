package com.example.telemetrylab.ui.components

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.metrics.performance.JankStats
import androidx.metrics.performance.PerformanceMetricsState
import com.example.telemetrylab.service.JankStatsTracker

@Composable
fun JankStatsMonitor(onJankStatsUpdate: (JankStatsTracker.JankStatsData) -> Unit = {}
){

    val context = LocalContext.current
    val jankTracker = remember { JankStatsTracker() }

    DisposableEffect(Unit) {
        val window = (context as Activity).window
        val metricsStateHolder = PerformanceMetricsState.getHolderForHierarchy(window.decorView)
        val jankStats = JankStats.createAndTrack(window, jankTracker)
        // Set up the state holder (important for tracking)
        metricsStateHolder.state?.putState("TelemetryLab", "MainActivity")

        onDispose {
           // jankStats.jankStats.removeOnFrameListener(jankTracker)
        }
    }

    // Collect jank stats updates
    LaunchedEffect(jankTracker) {
        jankTracker.jankStats.collect { jankData ->
            onJankStatsUpdate(jankData)
        }
    }
}