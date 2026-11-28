package com.example.model

enum class FacilityOverallStatus {
    NORMAL,
    WARNING,
    DANGER,
    OFFLINE
}

enum class RobotPowerState {
    OPERATING,
    CHARGING,
    NEEDS_CHARGING,
    UNKNOWN
}

data class FacilityThresholds(
    val maxTempC: Double = 45.0,
    val minHumidityPct: Double = 20.0,
    val maxGasPpm: Double = 300.0
)

data class FacilityConnectionConfig(
    val facilityName: String = "",
    val telemetryUrl: String = "",
    val esp32CamUrl: String = "",
    val esp32CamName: String = "",
    val facilityLat: Double = 30.0444,
    val facilityLon: Double = 31.2357,
    val floorplanUri: String = ""
)

data class GasSensorReading(
    val sensorName: String,
    val gasLabel: String,
    val value: Double,
    val unit: String,
    val threshold: Double,
    val source: String,
    val timestamp: String,
    val isStale: Boolean
)

data class SensorHistoryPoint(
    val label: String,
    val temperatureC: Double?,
    val humidityPct: Double?,
    val gasValue: Double?
)

data class RobotChargingLogEntry(
    val timestamp: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val batteryPct: Int
)

data class FacilityEventEntry(
    val id: String,
    val timestamp: String,
    val titleAr: String,
    val titleEn: String,
    val source: String,
    val severity: FacilityOverallStatus,
    val status: AlertStatus
)

data class FacilityAnalysisResult(
    val riskLevel: FacilityOverallStatus,
    val summaryAr: String,
    val summaryEn: String,
    val reasonAr: String,
    val reasonEn: String,
    val potentialImpactsAr: List<String>,
    val potentialImpactsEn: List<String>,
    val basisDescriptionAr: String,
    val basisDescriptionEn: String,
    val updatedAt: String
)

data class FacilityTelemetrySnapshot(
    val isConnected: Boolean = false,
    val overallStatus: FacilityOverallStatus = FacilityOverallStatus.OFFLINE,
    val activeAlertTitleAr: String? = null,
    val activeAlertTitleEn: String? = null,
    val lastUpdated: String? = null,
    val totalStations: Int = 0,
    val connectedStations: Int = 0,
    val temperatureC: Double? = null,
    val humidityPct: Double? = null,
    val tempHumiditySource: String? = null,
    val tempHumidityTimestamp: String? = null,
    val isTempHumidityStale: Boolean = false,
    val flameSensorName: String? = null,
    val flameDetected: Boolean? = null,
    val flameTimestamp: String? = null,
    val isFlameStale: Boolean = false,
    val gasReadings: List<GasSensorReading> = emptyList(),
    val historyPoints: List<SensorHistoryPoint> = emptyList(),
    val robotName: String? = null,
    val robotLocationAr: String? = null,
    val robotLocationEn: String? = null,
    val robotConnected: Boolean = false,
    val robotLat: Double? = null,
    val robotLon: Double? = null,
    val batteryPct: Int? = null,
    val powerState: RobotPowerState = RobotPowerState.UNKNOWN,
    val batteryUpdatedAt: String? = null,
    val remainingOperatingMinutes: Int? = null,
    val chargingLog: List<RobotChargingLogEntry> = emptyList(),
    val camStreamActive: Boolean = false,
    val camLastFrameAt: String? = null,
    val events: List<FacilityEventEntry> = emptyList(),
    val analysis: FacilityAnalysisResult? = null
)
