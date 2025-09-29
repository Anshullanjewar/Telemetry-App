package com.example.telemetrylab.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.telemetrylab.data.model.FrameResult

@Composable
 fun FrameList(frames: List<FrameResult>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.height(200.dp)) {
            Text(
                "Recent Frames",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(16.dp)
            )
            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(frames.reversed(), key = { it.frameId }) { frame ->
                    FrameListItem(frame)
                }
            }
        }
    }
}

@Composable
 fun FrameListItem(frame: FrameResult) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Frame ${frame.frameId}")
            Text(
                "${frame.processingTime} ms",
                color = getLatencyColor(frame.processingTime),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private fun getLatencyColor(latency: Long): Color {
    return when {
        latency > 30 -> Color.Red
        latency > 20 -> Color(0xFFFFA500) // Orange
        else -> Color.Green
    }
}