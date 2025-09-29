package com.example.telemetrylab.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.metrics.performance.JankStats
import com.example.telemetrylab.data.model.TelemetryStats
import com.example.telemetrylab.service.JankStatsTracker

@Composable
 fun StatsPanel(frameStats: TelemetryStats ,jankStats: JankStatsTracker.JankStatsData?= null) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "📊 Performance Stats",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(12.dp))
            StatRow("Frame Rate", "${frameStats.currentFrameRate} Hz")
            StatRow("Avg Latency", "${frameStats.averageLatency.format(2)} ms")
            StatRow("Total Frames", frameStats.totalFrames.toString())

            // JankStats data
            jankStats?.let {
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                StatRow("Jank %", "${it.jankPercentage.format(2)}%")
                StatRow("Janky Frames", "${it.jankyFrames}/${it.totalFramesTracked}")
                StatRow("Last Frame", "${it.lastFrameDuration} ms")

            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontWeight = FontWeight.Medium)
        Text(value)
    }
}

private fun Double.format(digits: Int) = "%.${digits}f".format(this)