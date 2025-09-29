package com.example.telemetrylab.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.metrics.performance.JankStats
import com.example.telemetrylab.service.JankStatsTracker
import com.example.telemetrylab.ui.components.ComputeLoadSlider
import com.example.telemetrylab.ui.components.FrameList
import com.example.telemetrylab.ui.components.JankStatsMonitor
import com.example.telemetrylab.ui.components.PowerSaveBanner
import com.example.telemetrylab.ui.components.StatsPanel
import com.example.telemetrylab.ui.components.TelemetryToggle
import com.example.telemetrylab.viewModel.TelemetryViewModel

@Composable
fun MainScreen(modifier: Modifier = Modifier,viewModel: TelemetryViewModel = hiltViewModel()){
    val frameStats by viewModel.frameStats.collectAsState()
    var jankStats by remember { mutableStateOf<JankStatsTracker.JankStatsData?>(null) }

    // Integrate JankStats monitoring
    JankStatsMonitor { stats ->
        jankStats = stats
    }

    Column (
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ){
        if (frameStats.isPowerSaveMode){
            PowerSaveBanner()
        }

        ComputeLoadSlider(
            computeLoad = viewModel.computeLoad,
            onComputeLoadChanged = viewModel::onComputeLoadChanged
        )

        TelemetryToggle(
            isRunning = viewModel.isRunning,
            onToggle = viewModel::toggleTelemetry
        )

        StatsPanel(frameStats = frameStats, jankStats = jankStats)

        FrameList(frames = frameStats.recentFrames)
    }
}