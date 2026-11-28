package com.example.model

enum class FirefighterRole {
    FIREFIGHTER,
    SUPERVISOR
}

enum class SensorCalibrationStatus {
    CALIBRATED,
    DUE,
    UNVERIFIED,
    UNKNOWN
}

enum class MotionFallStatus {
    ACTIVE_MOVING,
    STATIONARY,
    IMMOBILITY_ALERT,
    FALL_DETECTED,
    OFFLINE
}

data class FirefighterProfile(
    val email: String = "",
    val firefighterId: String = "",
    val name: String = "",
    val age: Int? = null,
    val rank: String = "",
    val photoUri: String = "",
    val pairedWatchDeviceId: String = "",
    val pairedEspNodeId: String = "",
    val role: FirefighterRole = FirefighterRole.FIREFIGHTER
)

data class WatchMetricReading(
    val value: Double,
    val unit: String,
    val timestamp: String,
    val source: String,
    val sensorType: String,
    val calibrationStatus: SensorCalibrationStatus = SensorCalibrationStatus.UNKNOWN,
    val isLive: Boolean = false,
    val isStale: Boolean = false
)

data class WatchTelemetry(
    val deviceId: String? = null,
    val linkedEmail: String? = null,
    val connected: Boolean = false,
    val lastUpdateAt: String? = null,
    val heartRate: WatchMetricReading? = null,
    val temperature: WatchMetricReading? = null,
    val oxygenSpo2: WatchMetricReading? = null,
    val oxygenSupported: Boolean = false,
    val temperatureSupported: Boolean = false,
    val motionStatus: MotionFallStatus = MotionFallStatus.OFFLINE,
    val motionTimestamp: String? = null,
    val motionSource: String? = null,
    val motionSensorType: String? = null,
    val motionCalibration: SensorCalibrationStatus = SensorCalibrationStatus.UNKNOWN,
    val isMotionLive: Boolean = false,
    val gpsLat: Double? = null,
    val gpsLon: Double? = null,
    val gpsUpdatedAt: String? = null,
    val sosActive: Boolean = false,
    val sosTriggeredAt: String? = null,
    val sosNote: String? = null
)

data class EspDeviceStatus(
    val deviceId: String,
    val roleLabelAr: String,
    val roleLabelEn: String,
    val connected: Boolean,
    val lastContactAt: String?,
    val deviceVerified: Boolean,
    val accountVerified: Boolean,
    val sensorType: String? = null,
    val calibrationStatus: SensorCalibrationStatus = SensorCalibrationStatus.UNKNOWN
)

data class ThermalZonePoint(
    val zoneNameAr: String,
    val zoneNameEn: String,
    val temperatureC: Double,
    val thresholdC: Double,
    val sensorType: String,
    val unit: String,
    val timestamp: String,
    val calibrationStatus: SensorCalibrationStatus
)

data class AirQualityZonePoint(
    val zoneNameAr: String,
    val zoneNameEn: String,
    val gasLabel: String,
    val value: Double,
    val unit: String,
    val threshold: Double,
    val sensorType: String,
    val timestamp: String,
    val calibrationStatus: SensorCalibrationStatus
)

data class MonitoringStationNode(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val lat: Double,
    val lon: Double,
    val connected: Boolean,
    val lastContactAt: String?
)

data class SolarPowerStatus(
    val available: Boolean = false,
    val panelVoltageV: Double? = null,
    val solarPowerW: Double? = null,
    val chargingActive: Boolean? = null,
    val updatedAt: String? = null
)

data class SuppressionSystemStatus(
    val waterConnected: Boolean = false,
    val waterPressureBar: Double? = null,
    val waterValveOpen: Boolean? = null,
    val foamConnected: Boolean = false,
    val foamLevelPct: Int? = null,
    val foamActive: Boolean? = null,
    val updatedAt: String? = null,
    val source: String? = null
)

data class AwrsTelemetry(
    val available: Boolean = false,
    val unitName: String? = null,
    val statusTextAr: String? = null,
    val statusTextEn: String? = null,
    val metricsSummaryAr: String? = null,
    val metricsSummaryEn: String? = null,
    val updatedAt: String? = null,
    val source: String? = null
)

data class DispatchMessageEntry(
    val id: String,
    val timestamp: String,
    val recipient: String,
    val messageAr: String,
    val messageEn: String,
    val isUrgent: Boolean
)

data class MultiSensorMissionAnalysis(
    val sufficientData: Boolean,
    val riskLevel: FacilityOverallStatus,
    val summaryAr: String,
    val summaryEn: String,
    val basedOnInputsAr: List<String>,
    val basedOnInputsEn: List<String>,
    val measuredFactsAr: List<String>,
    val measuredFactsEn: List<String>,
    val probabilisticNotesAr: List<String>,
    val probabilisticNotesEn: List<String>,
    val source: String,
    val updatedAt: String
)

data class FirefighterThresholds(
    val maxHeartRateBpm: Int = 165,
    val maxWatchTempC: Double = 39.5,
    val minSpo2Pct: Int = 92,
    val immobilityAlertSec: Int = 45,
    val maxEnvTempC: Double = 55.0,
    val minEnvHumidityPct: Double = 18.0,
    val maxGasPpm: Double = 250.0
)

data class FirefighterConnectionConfig(
    val serverApiUrl: String = "",
    val authToken: String = "",
    val esp32CamUrl: String = "",
    val esp32CamName: String = "",
    val expectedWatchDeviceId: String = "",
    val expectedEspDeviceId: String = ""
)

data class FirefighterVitalBreach(
    val titleAr: String,
    val titleEn: String,
    val reasonAr: String,
    val reasonEn: String,
    val readingText: String,
    val isUrgent: Boolean
)

data class FirefighterMissionTelemetry(
    val serverConnected: Boolean = false,
    val lastServerSyncAt: String? = null,
    val payloadVerified: Boolean = true,
    val verificationFailureAr: String? = null,
    val verificationFailureEn: String? = null,
    val watch: WatchTelemetry = WatchTelemetry(),
    val vitalBreaches: List<FirefighterVitalBreach> = emptyList(),
    val espDevices: List<EspDeviceStatus> = emptyList(),
    val monitoringStations: List<MonitoringStationNode> = emptyList(),
    val envTempC: Double? = null,
    val envHumidityPct: Double? = null,
    val envTimestamp: String? = null,
    val envCalibration: SensorCalibrationStatus = SensorCalibrationStatus.UNKNOWN,
    val thermalZones: List<ThermalZonePoint> = emptyList(),
    val airQualityZones: List<AirQualityZonePoint> = emptyList(),
    val historyPoints: List<SensorHistoryPoint> = emptyList(),
    val flameDetected: Boolean? = null,
    val flameSensorName: String? = null,
    val flameTimestamp: String? = null,
    val flameCalibration: SensorCalibrationStatus = SensorCalibrationStatus.UNKNOWN,
    val robotName: String? = null,
    val robotConnected: Boolean = false,
    val robotLocationAr: String? = null,
    val robotLocationEn: String? = null,
    val robotLat: Double? = null,
    val robotLon: Double? = null,
    val robotBatteryPct: Int? = null,
    val robotPowerState: RobotPowerState = RobotPowerState.UNKNOWN,
    val robotBatteryUpdatedAt: String? = null,
    val robotRemainingMinutes: Int? = null,
    val robotChargingLog: List<RobotChargingLogEntry> = emptyList(),
    val solar: SolarPowerStatus = SolarPowerStatus(),
    val suppression: SuppressionSystemStatus = SuppressionSystemStatus(),
    val awrs: AwrsTelemetry = AwrsTelemetry(),
    val incidentLat: Double? = null,
    val incidentLon: Double? = null,
    val incidentLabelAr: String? = null,
    val incidentLabelEn: String? = null,
    val dispatchMessages: List<DispatchMessageEntry> = emptyList(),
    val events: List<FacilityEventEntry> = emptyList(),
    val esp32CamActive: Boolean = false,
    val esp32CamLastFrameAt: String? = null,
    val multiSensorAnalysis: MultiSensorMissionAnalysis? = null
)
