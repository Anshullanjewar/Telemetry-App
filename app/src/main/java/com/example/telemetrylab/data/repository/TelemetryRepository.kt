package com.example.telemetrylab.data.repository

import android.content.Context
import android.os.PowerManager
import com.example.telemetrylab.data.model.FrameResult
import com.example.telemetrylab.data.model.TelemetryStats
import com.example.telemetrylab.service.TelemetryService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.random.Random

class TelemetryRepository(private val context: Context){
    private val _frameStats = MutableStateFlow(TelemetryStats())
    val frameStats: StateFlow<TelemetryStats> = _frameStats.asStateFlow()

    private var computeJob : Job? = null
    private val repositoryScope = CoroutineScope(Dispatchers.Default)

    fun startTelemetry(computeLoad:Int){
        TelemetryService.startService(context, computeLoad)
        computeJob?.cancel()

        computeJob  = repositoryScope.launch {
            val powerSaveMode = isPowerSaveMode()
            val frameRate  = if (powerSaveMode) 10 else 20
            val actualLoad = if (powerSaveMode) max(1,computeLoad -1) else computeLoad
            val frameChannel = Channel<FrameResult>(Channel.UNLIMITED)

            launch {
                var frameId = 0L
                while (isActive){
                    val startTime = System.currentTimeMillis()
                    val result = performComputeWork(actualLoad)
                    val processingTime =System.currentTimeMillis() - startTime
                    frameChannel.send(FrameResult(frameId++,processingTime,result))
                    delay(1000L/frameRate)
                }
                frameChannel.close()
            }

            for(frame in frameChannel){
                updateStats(frame,powerSaveMode,frameRate)
            }
        }
    }

    fun stopTelemetry(){
        TelemetryService.stopService(context)
        computeJob?.cancel()
        computeJob = null
        _frameStats.update {it.copy(currentFrameRate = 0)}
    }
    private suspend fun performComputeWork(load:Int): Float{
        val array = FloatArray(256*256){Random.nextFloat()}
        val kernel = floatArrayOf(0.1f,0.1f,0.1f,0.1f,0.2f,0.1f,0.1f,0.1f,0.1f)

        var result = 0f
        repeat(load){
            result = convolve(array,kernel,256,256)
        }
        return result
    }

    private fun convolve(input: FloatArray, kernel: FloatArray, width: Int, height: Int): Float {
        val output = FloatArray(input.size)

        for (y in 0 until height) {
            for (x in 0 until width) {
                var sum = 0f
                for (ky in 0 until 3) {
                    for (kx in 0 until 3) {
                        val px = x + kx - 1
                        val py = y + ky - 1
                        if (px in 0 until width && py in 0 until height) {
                            sum += input[py * width + px] * kernel[ky * 3 + kx]
                        }
                    }
                }
                output[y * width + x] = sum
            }
        }
        return output.average().toFloat()
    }

    private fun updateStats(newFrame:FrameResult,isPowerSave:Boolean,frameRate:Int){
        _frameStats.update { current ->
            val recentFrames = (current.recentFrames + newFrame).takeLast(50)
            val avgLatency = if (recentFrames.isNotEmpty()){
                recentFrames.map { it.processingTime }.average()
            }
            else{
                0.0
            }
            current.copy(
                totalFrames = current.totalFrames + 1,
                averageLatency = avgLatency,
                recentFrames = recentFrames,
                currentFrameRate = frameRate,
                isPowerSaveMode = isPowerSave
            )
        }
    }

    private fun isPowerSaveMode(): Boolean {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return powerManager.isPowerSaveMode
    }
}