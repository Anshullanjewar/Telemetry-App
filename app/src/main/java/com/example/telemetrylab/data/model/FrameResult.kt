package com.example.telemetrylab.data.model

data class FrameResult(
    val frameId: Long,
    val processingTime: Long,
    val result: Float,
    val timestamp: Long = System.currentTimeMillis()
)