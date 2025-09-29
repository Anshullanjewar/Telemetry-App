package com.example.telemetrylab.service

import androidx.metrics.performance.FrameData
import androidx.metrics.performance.JankStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class JankStatsTracker : JankStats.OnFrameListener{
    private val _jankStats = MutableStateFlow(JankStatsData())

     val jankStats : StateFlow<JankStatsData> = _jankStats.asStateFlow()

    private val frameDurations = ArrayDeque<Long>()
    private var jankCount = 0
    private val jankThreshold = (16.67 * 1.5).toLong()

    override fun onFrame(frameData: FrameData) {
        val durationMs = frameData.frameDurationUiNanos / 1_000_000

        // Add to frame history
        frameDurations.addLast(durationMs)

        // Keep last 30 seconds of data (approx 1800 frames at 60fps)
        if (frameDurations.size > 1800) {
            frameDurations.removeFirst()
        }

        // Count janky frames
        if (durationMs > jankThreshold) {
            jankCount++
        }

        // Calculate jank percentage
        val jankPercentage = if (frameDurations.isNotEmpty()) {
            (jankCount.toDouble() / frameDurations.size) * 100
        } else {
            0.0
        }

        // Reset counter every 30 seconds (1800 frames)
        if (frameDurations.size % 1800 == 0) {
            jankCount = 0
        }

        // Update state
        _jankStats.value = JankStatsData(
            jankPercentage = jankPercentage,
            totalFramesTracked = frameDurations.size,
            jankyFrames = jankCount,
            lastFrameDuration = durationMs
        )
    }

    data class JankStatsData(
        val jankPercentage: Double = 0.0,
        val totalFramesTracked: Int = 0,
        val jankyFrames: Int = 0,
        val lastFrameDuration: Long = 0
    )
}