package com.example.telemetrylab.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.telemetrylab.data.model.TelemetryStats
import com.example.telemetrylab.data.repository.TelemetryRepository
import com.example.telemetrylab.domain.StartTelemetryUseCase
import com.example.telemetrylab.domain.StopTelemetryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel

class TelemetryViewModel @Inject constructor(
    private val startTelemetryUseCase: StartTelemetryUseCase,
    private val stopTelemetryUseCase: StopTelemetryUseCase,
    private val repository: TelemetryRepository
) : ViewModel(){

    val frameStats:StateFlow<TelemetryStats> = repository.frameStats
    var computeLoad by mutableStateOf(2)
        private set
    var isRunning by mutableStateOf(false)
        private set

    fun onComputeLoadChanged(newLoad:Int){
        computeLoad = newLoad.coerceIn(1..5)
        if (isRunning){
            stopTelemetry()
            startTelemetry()
        }
    }

    fun toggleTelemetry(){
        if (isRunning){
            stopTelemetry()
        }else{
            startTelemetry()
        }
    }

    private fun startTelemetry(){
        isRunning = true
        viewModelScope.launch {
            startTelemetryUseCase(computeLoad)
        }
    }

    private fun stopTelemetry(){
        isRunning = false
        viewModelScope.launch {
            stopTelemetryUseCase()
        }
    }
}