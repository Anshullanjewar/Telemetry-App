package com.example.telemetrylab.domain

import com.example.telemetrylab.data.repository.TelemetryRepository
import javax.inject.Inject

class StopTelemetryUseCase @Inject constructor(private val repository: TelemetryRepository){
    operator fun invoke(){
        repository.stopTelemetry()
    }

}