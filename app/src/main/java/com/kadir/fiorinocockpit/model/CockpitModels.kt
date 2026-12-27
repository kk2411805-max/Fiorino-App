package com.kadir.fiorinocockpit.model

enum class DataSourceMode {
    GPS_LIVE,
    SIMULATION
}

data class CockpitUiState(
    val speedKmh: Int = 0,
    val rpm: Int? = null,
    val coolantTempC: Int? = null,
    val batteryVoltage: Float? = null,
    val fuelLevelPercent: Int? = null,
    val isSimulationActive: Boolean = false,
    val dataSourceMode: DataSourceMode = DataSourceMode.GPS_LIVE,
    val hasLocationPermission: Boolean = false,
    val gpsAccuracyMeters: Float? = null,
    val statusMessage: String = "GPS bekleniyor"
)
