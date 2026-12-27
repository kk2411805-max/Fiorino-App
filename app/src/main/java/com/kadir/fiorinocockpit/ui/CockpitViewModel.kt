package com.kadir.fiorinocockpit.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kadir.fiorinocockpit.model.CockpitUiState
import com.kadir.fiorinocockpit.model.DataSourceMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CockpitViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CockpitUiState())
    val uiState: StateFlow<CockpitUiState> = _uiState.asStateFlow()

    private var simulationJob: Job? = null

    fun setLocationPermission(granted: Boolean) {
        _uiState.update { state ->
            val nextStatus = when {
                state.isSimulationActive -> "Simulasyon aktif"
                granted -> "GPS bekleniyor"
                else -> "Konum izni gerekli"
            }
            state.copy(
                hasLocationPermission = granted,
                statusMessage = nextStatus
            )
        }
    }

    fun updateGpsSpeed(speedKmh: Int, accuracyMeters: Float?) {
        if (_uiState.value.isSimulationActive) return
        val safeSpeed = speedKmh.coerceIn(0, 260)
        _uiState.update { state ->
            state.copy(
                speedKmh = safeSpeed,
                gpsAccuracyMeters = accuracyMeters,
                dataSourceMode = DataSourceMode.GPS_LIVE,
                statusMessage = if (safeSpeed > 0) "Canli GPS aktif" else "GPS hazir (0 km/s)"
            )
        }
    }

    fun toggleSimulation() {
        if (_uiState.value.isSimulationActive) {
            stopSimulation()
        } else {
            startSimulation()
        }
    }

    private fun startSimulation() {
        simulationJob?.cancel()
        _uiState.update {
            it.copy(
                isSimulationActive = true,
                dataSourceMode = DataSourceMode.SIMULATION,
                statusMessage = "Simulasyon aktif"
            )
        }
        simulationJob = viewModelScope.launch {
            val profile = listOf(0, 18, 36, 54, 72, 90, 104, 82, 58, 30, 12, 0)
            var index = 0
            while (true) {
                val speed = profile[index % profile.size]
                val simRpm = if (speed == 0) 820 else (1100 + speed * 28).coerceAtMost(4200)
                _uiState.update { state ->
                    state.copy(
                        speedKmh = speed,
                        rpm = simRpm,
                        coolantTempC = 86,
                        batteryVoltage = 14.2f,
                        fuelLevelPercent = 68,
                        isSimulationActive = true,
                        dataSourceMode = DataSourceMode.SIMULATION,
                        statusMessage = "Simulasyon aktif"
                    )
                }
                index++
                delay(900L)
            }
        }
    }

    private fun stopSimulation() {
        simulationJob?.cancel()
        simulationJob = null
        _uiState.update { state ->
            state.copy(
                speedKmh = 0,
                rpm = null,
                coolantTempC = null,
                batteryVoltage = null,
                fuelLevelPercent = null,
                isSimulationActive = false,
                dataSourceMode = DataSourceMode.GPS_LIVE,
                statusMessage = if (state.hasLocationPermission) "GPS bekleniyor" else "Konum izni gerekli"
            )
        }
    }

    override fun onCleared() {
        simulationJob?.cancel()
        super.onCleared()
    }
}
