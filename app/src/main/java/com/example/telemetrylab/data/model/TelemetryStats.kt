package com.example.telemetrylab.data.model

data class  TelemetryStats(
    val currentFrameRate: Int = 0,
    val averageLatency: Double = 0.0,
    val totalFrames: Long = 0,
    val recentFrames: List<FrameResult> = emptyList(),
    val isPowerSaveMode: Boolean = false
)