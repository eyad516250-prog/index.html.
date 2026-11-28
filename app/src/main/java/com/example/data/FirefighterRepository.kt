package com.example.data

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AirQualityZonePoint
import com.example.model.AlertStatus
import com.example.model.AwrsTelemetry
import com.example.model.DispatchMessageEntry
import com.example.model.EspDeviceStatus
import com.example.model.FacilityEventEntry
import com.example.model.FacilityOverallStatus
import com.example.model.FirefighterConnectionConfig
import com.example.model.FirefighterMissionTelemetry
import com.example.model.FirefighterProfile
import com.example.model.FirefighterRole
import com.example.model.FirefighterThresholds
import com.example.model.FirefighterVitalBreach
import com.example.model.MonitoringStationNode
import com.example.model.MotionFallStatus
import com.example.model.MultiSensorMissionAnalysis
import com.example.model.RobotChargingLogEntry
import com.example.model.RobotPowerState
import com.example.model.SensorCalibrationStatus
import com.example.model.SensorHistoryPoint
import com.example.model.SolarPowerStatus
import com.example.model.SuppressionSystemStatus
import com.example.model.ThermalZonePoint
import com.example.model.WatchMetricReading
import com.example.model.WatchTelemetry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

private val Context.firefighterDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "dispacito_firefighter_data"
)

class FirefighterRepository(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val supervisorsKey = stringSetPreferencesKey("ff_supervisors")
    private val profilesJsonKey = stringPreferencesKey("ff_profiles_json")

    private val serverApiUrlKey = stringPreferencesKey("ff_server_api_url")
    private val authTokenKey = stringPreferencesKey("ff_auth_token")
    private val camUrlKey = stringPreferencesKey("ff_esp32_cam_url")
    private val camNameKey = stringPreferencesKey("ff_esp32_cam_name")
    private val expectedWatchIdKey = stringPreferencesKey("ff_expected_watch_id")
    private val expectedEspIdKey = stringPreferencesKey("ff_expected_esp_id")

    private val maxHrKey = intPreferencesKey("ff_th_max_hr")
    private val maxWatchTempKey = doublePreferencesKey("ff_th_max_watch_temp")
    private val minSpo2Key = intPreferencesKey("ff_th_min_spo2")
    private val immobilitySecKey = intPreferencesKey("ff_th_immobility_sec")
    private val maxEnvTempKey = doublePreferencesKey("ff_th_max_env_temp")
    private val minEnvHumidityKey = doublePreferencesKey("ff_th_min_env_humidity")
    private val maxGasKey = doublePreferencesKey("ff_th_max_gas")

    val supervisorEmails: Flow<Set<String>> = context.firefighterDataStore.data.map { prefs ->
        prefs[supervisorsKey] ?: emptySet()
    }

    val profilesMap: Flow<Map<String, FirefighterProfile>> = context.firefighterDataStore.data.map { prefs ->
        parseProfilesMap(prefs[profilesJsonKey].orEmpty())
    }

    val connectionConfig: Flow<FirefighterConnectionConfig> = context.firefighterDataStore.data.map { prefs ->
        FirefighterConnectionConfig(
            serverApiUrl = prefs[serverApiUrlKey].orEmpty(),
            authToken = prefs[authTokenKey].orEmpty(),
            esp32CamUrl = prefs[camUrlKey].orEmpty(),
            esp32CamName = prefs[camNameKey].orEmpty(),
            expectedWatchDeviceId = prefs[expectedWatchIdKey].orEmpty(),
            expectedEspDeviceId = prefs[expectedEspIdKey].orEmpty()
        )
    }

    val thresholds: Flow<FirefighterThresholds> = context.firefighterDataStore.data.map { prefs ->
        FirefighterThresholds(
            maxHeartRateBpm = prefs[maxHrKey] ?: 165,
            maxWatchTempC = prefs[maxWatchTempKey] ?: 39.5,
            minSpo2Pct = prefs[minSpo2Key] ?: 92,
            immobilityAlertSec = prefs[immobilitySecKey] ?: 45,
            maxEnvTempC = prefs[maxEnvTempKey] ?: 55.0,
            minEnvHumidityPct = prefs[minEnvHumidityKey] ?: 18.0,
            maxGasPpm = prefs[maxGasKey] ?: 250.0
        )
    }

    fun isValidHttpUrl(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return true
        val uri = runCatching { Uri.parse(trimmed) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase(Locale.ROOT)
        return (scheme == "https" || scheme == "http") && !uri.host.isNullOrBlank()
    }

    suspend fun setEmailRole(rawEmail: String, role: FirefighterRole) {
        val normalized = rawEmail.trim().lowercase(Locale.ROOT)
        if (normalized.isEmpty()) return
        context.firefighterDataStore.edit { prefs ->
            val current = prefs[supervisorsKey] ?: emptySet()
            prefs[supervisorsKey] = if (role == FirefighterRole.SUPERVISOR) {
                current + normalized
            } else {
                current - normalized
            }
            val map = parseProfilesMap(prefs[profilesJsonKey].orEmpty()).toMutableMap()
            val existing = map[normalized] ?: FirefighterProfile(email = normalized)
            map[normalized] = existing.copy(role = role)
            prefs[profilesJsonKey] = serializeProfilesMap(map)
        }
    }

    suspend fun removeEmailMetadata(rawEmail: String) {
        val normalized = rawEmail.trim().lowercase(Locale.ROOT)
        context.firefighterDataStore.edit { prefs ->
            prefs[supervisorsKey] = (prefs[supervisorsKey] ?: emptySet()) - normalized
            val map = parseProfilesMap(prefs[profilesJsonKey].orEmpty()).toMutableMap()
            map.remove(normalized)
            prefs[profilesJsonKey] = serializeProfilesMap(map)
        }
    }

    suspend fun saveProfile(profile: FirefighterProfile) {
        val normalized = profile.email.trim().lowercase(Locale.ROOT)
        if (normalized.isEmpty()) return
        context.firefighterDataStore.edit { prefs ->
            val map = parseProfilesMap(prefs[profilesJsonKey].orEmpty()).toMutableMap()
            map[normalized] = profile.copy(
                email = normalized,
                name = profile.name.trim(),
                rank = profile.rank.trim(),
                firefighterId = profile.firefighterId.trim(),
                pairedWatchDeviceId = profile.pairedWatchDeviceId.trim(),
                pairedEspNodeId = profile.pairedEspNodeId.trim()
            )
            prefs[profilesJsonKey] = serializeProfilesMap(map)
        }
    }

    suspend fun persistProfilePhoto(email: String, rawUri: String): String {
        val normalized = email.trim().lowercase(Locale.ROOT)
        val persisted = withContext(Dispatchers.IO) {
            runCatching {
                val hash = MessageDigest.getInstance("SHA-256")
                    .digest(normalized.toByteArray())
                    .take(8)
                    .joinToString("") { "%02x".format(it) }
                val destFile = File(context.filesDir, "ff_avatar_$hash.img")
                val parsed = Uri.parse(rawUri)
                context.contentResolver.openInputStream(parsed)?.use { input ->
                    destFile.outputStream().use { output -> input.copyTo(output) }
                }
                if (destFile.exists() && destFile.length() > 0L) {
                    Uri.fromFile(destFile).toString()
                } else {
                    rawUri
                }
            }.getOrDefault(rawUri)
        }
        context.firefighterDataStore.edit { prefs ->
            val map = parseProfilesMap(prefs[profilesJsonKey].orEmpty()).toMutableMap()
            val existing = map[normalized] ?: FirefighterProfile(email = normalized)
            map[normalized] = existing.copy(photoUri = persisted)
            prefs[profilesJsonKey] = serializeProfilesMap(map)
        }
        return persisted
    }

    suspend fun saveConnectionConfig(config: FirefighterConnectionConfig) {
        context.firefighterDataStore.edit { prefs ->
            prefs[serverApiUrlKey] = config.serverApiUrl.trim()
            prefs[authTokenKey] = config.authToken.trim()
            prefs[camUrlKey] = config.esp32CamUrl.trim()
            prefs[camNameKey] = config.esp32CamName.trim()
            prefs[expectedWatchIdKey] = config.expectedWatchDeviceId.trim()
            prefs[expectedEspIdKey] = config.expectedEspDeviceId.trim()
        }
    }

    suspend fun saveThresholds(thresholds: FirefighterThresholds) {
        context.firefighterDataStore.edit { prefs ->
            prefs[maxHrKey] = thresholds.maxHeartRateBpm
            prefs[maxWatchTempKey] = thresholds.maxWatchTempC
            prefs[minSpo2Key] = thresholds.minSpo2Pct
            prefs[immobilitySecKey] = thresholds.immobilityAlertSec
            prefs[maxEnvTempKey] = thresholds.maxEnvTempC
            prefs[minEnvHumidityKey] = thresholds.minEnvHumidityPct
            prefs[maxGasKey] = thresholds.maxGasPpm
        }
    }

    suspend fun fetchMissionTelemetry(
        signedInEmail: String,
        allowlist: Set<String>,
        activeTargetEmail: String,
        activeProfile: FirefighterProfile,
        config: FirefighterConnectionConfig,
        thresholds: FirefighterThresholds
    ): FirefighterMissionTelemetry = withContext(Dispatchers.IO) {
        if (!allowlist.contains(signedInEmail.trim().lowercase(Locale.ROOT))) {
            return@withContext FirefighterMissionTelemetry(
                serverConnected = false,
                payloadVerified = false,
                verificationFailureAr = "الحساب غير مصرح له باستقبال بيانات رجال الإطفاء.",
                verificationFailureEn = "Account is not authorized to receive firefighter telemetry."
            )
        }

        val camReachable = checkCameraStreamReachable(config.esp32CamUrl)
        val nowStamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH).format(Date())

        val endpoint = buildString {
            append(config.serverApiUrl.trim())
            if (isNotEmpty() && activeTargetEmail.isNotBlank()) {
                val sep = if (contains("?")) "&" else "?"
                append("${sep}firefighterEmail=${Uri.encode(activeTargetEmail)}")
            }
        }

        if (config.serverApiUrl.isBlank() || !isValidHttpUrl(config.serverApiUrl)) {
            return@withContext FirefighterMissionTelemetry(
                serverConnected = false,
                esp32CamActive = camReachable,
                esp32CamLastFrameAt = if (camReachable) nowStamp else null
            )
        }

        val jsonText = runCatching {
            val builder = Request.Builder()
                .url(endpoint)
                .header("User-Agent", "DispacitoFirefighterClient/1.0")
            if (config.authToken.isNotBlank()) {
                builder.header("Authorization", "Bearer ${config.authToken.trim()}")
            }
            client.newCall(builder.build()).execute().use { res ->
                if (!res.isSuccessful) throw IllegalStateException("HTTP ${res.code}")
                res.body?.string().orEmpty()
            }
        }.getOrNull()

        if (jsonText.isNullOrBlank()) {
            return@withContext FirefighterMissionTelemetry(
                serverConnected = false,
                esp32CamActive = camReachable,
                esp32CamLastFrameAt = if (camReachable) nowStamp else null
            )
        }

        return@withContext runCatching {
            parseTelemetryJson(
                rawJson = jsonText,
                allowlist = allowlist,
                activeTargetEmail = activeTargetEmail,
                activeProfile = activeProfile,
                config = config,
                thresholds = thresholds,
                camReachable = camReachable,
                nowStamp = nowStamp
            )
        }.getOrElse {
            FirefighterMissionTelemetry(
                serverConnected = false,
                esp32CamActive = camReachable,
                esp32CamLastFrameAt = if (camReachable) nowStamp else null
            )
        }
    }

    private suspend fun checkCameraStreamReachable(rawUrl: String): Boolean = withContext(Dispatchers.IO) {
        if (rawUrl.isBlank() || !isValidHttpUrl(rawUrl)) return@withContext false
        runCatching {
            val req = Request.Builder()
                .url(rawUrl.trim())
                .header("Connection", "close")
                .get()
                .build()
            client.newCall(req).execute().use { res ->
                res.isSuccessful
            }
        }.getOrDefault(false)
    }

    private fun parseTelemetryJson(
        rawJson: String,
        allowlist: Set<String>,
        activeTargetEmail: String,
        activeProfile: FirefighterProfile,
        config: FirefighterConnectionConfig,
        thresholds: FirefighterThresholds,
        camReachable: Boolean,
        nowStamp: String
    ): FirefighterMissionTelemetry {
        val root = JSONObject(rawJson)
        val serverSyncAt = root.optString("updatedAt", nowStamp)

        // Verify payload device identity and account authorization before accepting readings
        val authObj = root.optJSONObject("verification")
        val payloadEmail = (authObj?.optString("accountEmail")
            ?: root.optString("firefighterEmail")).trim().lowercase(Locale.ROOT)
        val payloadWatchDeviceId = (authObj?.optString("watchDeviceId")
            ?: root.optJSONObject("watch")?.optString("deviceId")
            ?: "").trim()
        val payloadEspDeviceId = (authObj?.optString("espDeviceId")
            ?: root.optString("espDeviceId")
            ?: "").trim()

        val expectedWatch = activeProfile.pairedWatchDeviceId.ifBlank { config.expectedWatchDeviceId }
        val expectedEsp = activeProfile.pairedEspNodeId.ifBlank { config.expectedEspDeviceId }

        val emailAuthorized = payloadEmail.isNotEmpty() &&
            allowlist.contains(payloadEmail) &&
            (activeTargetEmail.isBlank() || payloadEmail == activeTargetEmail.trim().lowercase(Locale.ROOT))

        val watchIdOk = expectedWatch.isBlank() || payloadWatchDeviceId.equals(expectedWatch, ignoreCase = true)
        val espIdOk = expectedEsp.isBlank() || payloadEspDeviceId.equals(expectedEsp, ignoreCase = true)

        if (payloadEmail.isNotEmpty() && !emailAuthorized) {
            return FirefighterMissionTelemetry(
                serverConnected = true,
                lastServerSyncAt = serverSyncAt,
                payloadVerified = false,
                verificationFailureAr = "تم رفض البيانات: الحساب المرسل ($payloadEmail) غير مطابق أو غير مدرج بقائمة السماح.",
                verificationFailureEn = "Payload rejected: account ($payloadEmail) is not authorized in the allowlist.",
                esp32CamActive = camReachable,
                esp32CamLastFrameAt = if (camReachable) nowStamp else null
            )
        }

        if (!watchIdOk || !espIdOk) {
            return FirefighterMissionTelemetry(
                serverConnected = true,
                lastServerSyncAt = serverSyncAt,
                payloadVerified = false,
                verificationFailureAr = "تم رفض القراءات: معرف الجهاز أو عقدة ESP غير مطابق للجهاز المقترن المصرح به.",
                verificationFailureEn = "Payload rejected: Watch or ESP device ID does not match paired authorized hardware.",
                esp32CamActive = camReachable,
                esp32CamLastFrameAt = if (camReachable) nowStamp else null
            )
        }

        // Parse Watch telemetry (enforce disconnection rule: never present old readings as current when disconnected)
        val watchObj = root.optJSONObject("watch")
        val watchConnected = watchObj?.optBoolean("connected", false) ?: false
        val watchLastAt = watchObj?.optString("lastUpdateAt")?.takeIf { it.isNotBlank() }

        val hrReading = if (watchConnected) parseWatchMetric(watchObj?.optJSONObject("heartRate"), "bpm", serverSyncAt) else null
        val tempReading = if (watchConnected) parseWatchMetric(watchObj?.optJSONObject("temperature"), "°C", serverSyncAt) else null
        val spo2Reading = if (watchConnected) parseWatchMetric(watchObj?.optJSONObject("oxygenSpo2"), "%", serverSyncAt) else null

        val motionObj = watchObj?.optJSONObject("motion")
        val motionStatus = if (!watchConnected || motionObj == null) {
            MotionFallStatus.OFFLINE
        } else {
            when (motionObj.optString("status").uppercase(Locale.ROOT)) {
                "ACTIVE_MOVING", "MOVING" -> MotionFallStatus.ACTIVE_MOVING
                "STATIONARY" -> MotionFallStatus.STATIONARY
                "IMMOBILITY_ALERT", "NO_MOTION" -> MotionFallStatus.IMMOBILITY_ALERT
                "FALL_DETECTED", "FALL" -> MotionFallStatus.FALL_DETECTED
                else -> MotionFallStatus.OFFLINE
            }
        }

        val gpsObj = watchObj?.optJSONObject("gps")
        val watchLat = if (watchConnected && gpsObj?.has("lat") == true) gpsObj.optDouble("lat") else null
        val watchLon = if (watchConnected && gpsObj?.has("lon") == true) gpsObj.optDouble("lon") else null
        val watchGpsAt = if (watchConnected) gpsObj?.optString("updatedAt")?.takeIf { it.isNotBlank() } else null

        val sosObj = watchObj?.optJSONObject("sos")
        val sosActive = watchConnected && (sosObj?.optBoolean("active", false) ?: false)

        val watchTelemetry = WatchTelemetry(
            deviceId = payloadWatchDeviceId.ifBlank { expectedWatch.ifBlank { null } },
            linkedEmail = payloadEmail.ifBlank { activeTargetEmail.ifBlank { null } },
            connected = watchConnected,
            lastUpdateAt = watchLastAt,
            heartRate = hrReading,
            temperature = tempReading,
            oxygenSpo2 = spo2Reading,
            oxygenSupported = watchObj?.optBoolean("oxygenSupported", spo2Reading != null) ?: false,
            temperatureSupported = watchObj?.optBoolean("temperatureSupported", tempReading != null) ?: false,
            motionStatus = motionStatus,
            motionTimestamp = if (watchConnected) motionObj?.optString("timestamp")?.takeIf { it.isNotBlank() } else null,
            motionSource = if (watchConnected) motionObj?.optString("source")?.takeIf { it.isNotBlank() } else null,
            motionSensorType = if (watchConnected) motionObj?.optString("sensorType")?.takeIf { it.isNotBlank() } else null,
            motionCalibration = parseCalibration(motionObj?.optString("calibrationStatus")),
            isMotionLive = watchConnected && (motionObj?.optBoolean("isLive", false) ?: false),
            gpsLat = watchLat,
            gpsLon = watchLon,
            gpsUpdatedAt = watchGpsAt,
            sosActive = sosActive,
            sosTriggeredAt = if (sosActive) sosObj?.optString("triggeredAt")?.takeIf { it.isNotBlank() } else null,
            sosNote = if (sosActive) sosObj?.optString("note")?.takeIf { it.isNotBlank() } else null
        )

        val breaches = evaluateWatchBreaches(watchTelemetry, thresholds)

        // Parse ESP Pipeline devices
        val espDevices = mutableListOf<EspDeviceStatus>()
        val espArr = root.optJSONArray("espDevices")
        if (espArr != null) {
            for (i in 0 until espArr.length()) {
                val e = espArr.optJSONObject(i) ?: continue
                espDevices.add(
                    EspDeviceStatus(
                        deviceId = e.optString("deviceId", "ESP-${i + 1}"),
                        roleLabelAr = e.optString("roleAr", "عقدة ESP"),
                        roleLabelEn = e.optString("roleEn", "ESP Node"),
                        connected = e.optBoolean("connected", false),
                        lastContactAt = e.optString("lastContactAt").takeIf { it.isNotBlank() },
                        deviceVerified = e.optBoolean("deviceVerified", true),
                        accountVerified = e.optBoolean("accountVerified", true),
                        sensorType = e.optString("sensorType").takeIf { it.isNotBlank() },
                        calibrationStatus = parseCalibration(e.optString("calibrationStatus"))
                    )
                )
            }
        }

        // Parse Environmental & Mission data
        val envObj = root.optJSONObject("environment")
        val envTempC = envObj?.takeIf { it.has("temperatureC") }?.optDouble("temperatureC")
        val envHumidityPct = envObj?.takeIf { it.has("humidityPct") }?.optDouble("humidityPct")
        val envTimestamp = envObj?.optString("timestamp")?.takeIf { it.isNotBlank() }
        val envCalibration = parseCalibration(envObj?.optString("calibrationStatus"))

        val thermalZones = mutableListOf<ThermalZonePoint>()
        val thermalArr = root.optJSONArray("thermalZones")
        if (thermalArr != null) {
            for (i in 0 until thermalArr.length()) {
                val t = thermalArr.optJSONObject(i) ?: continue
                thermalZones.add(
                    ThermalZonePoint(
                        zoneNameAr = t.optString("zoneAr", "منطقة ${i + 1}"),
                        zoneNameEn = t.optString("zoneEn", "Zone ${i + 1}"),
                        temperatureC = t.optDouble("temperatureC", 0.0),
                        thresholdC = t.optDouble("thresholdC", thresholds.maxEnvTempC),
                        sensorType = t.optString("sensorType", "Thermal"),
                        unit = t.optString("unit", "°C"),
                        timestamp = t.optString("timestamp", serverSyncAt),
                        calibrationStatus = parseCalibration(t.optString("calibrationStatus"))
                    )
                )
            }
        }

        val airZones = mutableListOf<AirQualityZonePoint>()
        val airArr = root.optJSONArray("airQualityZones")
        if (airArr != null) {
            for (i in 0 until airArr.length()) {
                val a = airArr.optJSONObject(i) ?: continue
                airZones.add(
                    AirQualityZonePoint(
                        zoneNameAr = a.optString("zoneAr", "نطاق ${i + 1}"),
                        zoneNameEn = a.optString("zoneEn", "Zone ${i + 1}"),
                        gasLabel = a.optString("gas", "Gas"),
                        value = a.optDouble("value", 0.0),
                        unit = a.optString("unit", "ppm"),
                        threshold = a.optDouble("threshold", thresholds.maxGasPpm),
                        sensorType = a.optString("sensorType", "MQ Gas"),
                        timestamp = a.optString("timestamp", serverSyncAt),
                        calibrationStatus = parseCalibration(a.optString("calibrationStatus"))
                    )
                )
            }
        }

        val historyPoints = mutableListOf<SensorHistoryPoint>()
        val histArr = root.optJSONArray("history")
        if (histArr != null) {
            for (i in 0 until histArr.length()) {
                val h = histArr.optJSONObject(i) ?: continue
                historyPoints.add(
                    SensorHistoryPoint(
                        label = h.optString("time", ""),
                        temperatureC = if (h.has("temperatureC")) h.optDouble("temperatureC") else null,
                        humidityPct = if (h.has("humidityPct")) h.optDouble("humidityPct") else null,
                        gasValue = if (h.has("gasValue")) h.optDouble("gasValue") else null
                    )
                )
            }
        }

        val stations = mutableListOf<MonitoringStationNode>()
        val stationsArr = root.optJSONArray("monitoringStations")
        if (stationsArr != null) {
            for (i in 0 until stationsArr.length()) {
                val s = stationsArr.optJSONObject(i) ?: continue
                if (!s.has("lat") || !s.has("lon")) continue
                stations.add(
                    MonitoringStationNode(
                        id = s.optString("id", "st_$i"),
                        nameAr = s.optString("nameAr", s.optString("name", "محطة ${i + 1}")),
                        nameEn = s.optString("nameEn", s.optString("name", "Station ${i + 1}")),
                        lat = s.optDouble("lat"),
                        lon = s.optDouble("lon"),
                        connected = s.optBoolean("connected", false),
                        lastContactAt = s.optString("lastContactAt").takeIf { it.isNotBlank() }
                    )
                )
            }
        }

        val flameObj = root.optJSONObject("flame")
        val flameDetected = flameObj?.takeIf { it.has("detected") }?.optBoolean("detected")
        val flameSensorName = flameObj?.optString("sensorName")?.takeIf { it.isNotBlank() }
        val flameTimestamp = flameObj?.optString("timestamp")?.takeIf { it.isNotBlank() }
        val flameCalibration = parseCalibration(flameObj?.optString("calibrationStatus"))

        val robotObj = root.optJSONObject("robot")
        val robotConnected = robotObj?.optBoolean("connected", false) ?: false
        val robotPowerState = when (robotObj?.optString("powerState")?.uppercase(Locale.ROOT)) {
            "OPERATING" -> RobotPowerState.OPERATING
            "CHARGING" -> RobotPowerState.CHARGING
            "NEEDS_CHARGING" -> RobotPowerState.NEEDS_CHARGING
            else -> RobotPowerState.UNKNOWN
        }
        val chargingLogs = mutableListOf<RobotChargingLogEntry>()
        val chargeArr = robotObj?.optJSONArray("chargingLog")
        if (chargeArr != null) {
            for (i in 0 until chargeArr.length()) {
                val c = chargeArr.optJSONObject(i) ?: continue
                chargingLogs.add(
                    RobotChargingLogEntry(
                        timestamp = c.optString("timestamp", ""),
                        descriptionAr = c.optString("descriptionAr", c.optString("description", "")),
                        descriptionEn = c.optString("descriptionEn", c.optString("description", "")),
                        batteryPct = c.optInt("batteryPct", 0)
                    )
                )
            }
        }

        val solarObj = root.optJSONObject("solar")
        val solar = SolarPowerStatus(
            available = solarObj != null && (solarObj.has("panelVoltageV") || solarObj.has("solarPowerW")),
            panelVoltageV = solarObj?.takeIf { it.has("panelVoltageV") }?.optDouble("panelVoltageV"),
            solarPowerW = solarObj?.takeIf { it.has("solarPowerW") }?.optDouble("solarPowerW"),
            chargingActive = solarObj?.takeIf { it.has("chargingActive") }?.optBoolean("chargingActive"),
            updatedAt = solarObj?.optString("updatedAt")?.takeIf { it.isNotBlank() }
        )

        val supObj = root.optJSONObject("suppression")
        val suppression = SuppressionSystemStatus(
            waterConnected = supObj?.optBoolean("waterConnected", false) ?: false,
            waterPressureBar = supObj?.takeIf { it.has("waterPressureBar") }?.optDouble("waterPressureBar"),
            waterValveOpen = supObj?.takeIf { it.has("waterValveOpen") }?.optBoolean("waterValveOpen"),
            foamConnected = supObj?.optBoolean("foamConnected", false) ?: false,
            foamLevelPct = supObj?.takeIf { it.has("foamLevelPct") }?.optInt("foamLevelPct"),
            foamActive = supObj?.takeIf { it.has("foamActive") }?.optBoolean("foamActive"),
            updatedAt = supObj?.optString("updatedAt")?.takeIf { it.isNotBlank() },
            source = supObj?.optString("source")?.takeIf { it.isNotBlank() }
        )

        val awrsObj = root.optJSONObject("awrs")
        val awrs = AwrsTelemetry(
            available = awrsObj?.optBoolean("available", false) ?: false,
            unitName = awrsObj?.optString("unitName")?.takeIf { it.isNotBlank() },
            statusTextAr = awrsObj?.optString("statusAr")?.takeIf { it.isNotBlank() },
            statusTextEn = awrsObj?.optString("statusEn")?.takeIf { it.isNotBlank() },
            metricsSummaryAr = awrsObj?.optString("summaryAr")?.takeIf { it.isNotBlank() },
            metricsSummaryEn = awrsObj?.optString("summaryEn")?.takeIf { it.isNotBlank() },
            updatedAt = awrsObj?.optString("updatedAt")?.takeIf { it.isNotBlank() },
            source = awrsObj?.optString("source")?.takeIf { it.isNotBlank() }
        )

        val incObj = root.optJSONObject("incident")
        val incidentLat = incObj?.takeIf { it.has("lat") }?.optDouble("lat")
        val incidentLon = incObj?.takeIf { it.has("lon") }?.optDouble("lon")

        val dispatchMessages = mutableListOf<DispatchMessageEntry>()
        val msgArr = root.optJSONArray("dispatchMessages")
        if (msgArr != null) {
            for (i in 0 until msgArr.length()) {
                val m = msgArr.optJSONObject(i) ?: continue
                dispatchMessages.add(
                    DispatchMessageEntry(
                        id = m.optString("id", "msg_$i"),
                        timestamp = m.optString("timestamp", serverSyncAt),
                        recipient = m.optString("recipient", "Team"),
                        messageAr = m.optString("messageAr", m.optString("message", "")),
                        messageEn = m.optString("messageEn", m.optString("message", "")),
                        isUrgent = m.optBoolean("isUrgent", false)
                    )
                )
            }
        }

        val events = mutableListOf<FacilityEventEntry>()
        val evArr = root.optJSONArray("events")
        if (evArr != null) {
            for (i in 0 until evArr.length()) {
                val e = evArr.optJSONObject(i) ?: continue
                val sev = when (e.optString("severity").uppercase(Locale.ROOT)) {
                    "DANGER" -> FacilityOverallStatus.DANGER
                    "WARNING" -> FacilityOverallStatus.WARNING
                    "OFFLINE" -> FacilityOverallStatus.OFFLINE
                    else -> FacilityOverallStatus.NORMAL
                }
                val st = when (e.optString("status").uppercase(Locale.ROOT)) {
                    "CONFIRMED" -> AlertStatus.CONFIRMED
                    "PRELIMINARY" -> AlertStatus.PRELIMINARY
                    "ENDED" -> AlertStatus.ENDED
                    else -> AlertStatus.INVESTIGATING
                }
                events.add(
                    FacilityEventEntry(
                        id = e.optString("id", "ff_ev_$i"),
                        timestamp = e.optString("timestamp", serverSyncAt),
                        titleAr = e.optString("titleAr", e.optString("title", "")),
                        titleEn = e.optString("titleEn", e.optString("title", "")),
                        source = e.optString("source", "Firefighter API"),
                        severity = sev,
                        status = st
                    )
                )
            }
        }

        val multiAnalysis = buildMultiSensorAnalysis(
            envTempC = envTempC,
            envHumidityPct = envHumidityPct,
            thermalZones = thermalZones,
            airZones = airZones,
            flameDetected = flameDetected,
            watch = watchTelemetry,
            thresholds = thresholds,
            updatedAt = serverSyncAt
        )

        return FirefighterMissionTelemetry(
            serverConnected = true,
            lastServerSyncAt = serverSyncAt,
            payloadVerified = true,
            watch = watchTelemetry,
            vitalBreaches = breaches,
            espDevices = espDevices,
            monitoringStations = stations,
            envTempC = envTempC,
            envHumidityPct = envHumidityPct,
            envTimestamp = envTimestamp,
            envCalibration = envCalibration,
            thermalZones = thermalZones,
            airQualityZones = airZones,
            historyPoints = historyPoints,
            flameDetected = flameDetected,
            flameSensorName = flameSensorName,
            flameTimestamp = flameTimestamp,
            flameCalibration = flameCalibration,
            robotName = robotObj?.optString("name")?.takeIf { it.isNotBlank() },
            robotConnected = robotConnected,
            robotLocationAr = robotObj?.optString("locationAr")?.takeIf { it.isNotBlank() },
            robotLocationEn = robotObj?.optString("locationEn")?.takeIf { it.isNotBlank() },
            robotLat = robotObj?.takeIf { it.has("lat") }?.optDouble("lat"),
            robotLon = robotObj?.takeIf { it.has("lon") }?.optDouble("lon"),
            robotBatteryPct = robotObj?.takeIf { it.has("batteryPct") }?.optInt("batteryPct"),
            robotPowerState = robotPowerState,
            robotBatteryUpdatedAt = robotObj?.optString("batteryUpdatedAt")?.takeIf { it.isNotBlank() },
            robotRemainingMinutes = robotObj?.takeIf { it.has("remainingMinutes") && !it.isNull("remainingMinutes") }
                ?.optInt("remainingMinutes"),
            robotChargingLog = chargingLogs,
            solar = solar,
            suppression = suppression,
            awrs = awrs,
            incidentLat = incidentLat,
            incidentLon = incidentLon,
            incidentLabelAr = incObj?.optString("labelAr")?.takeIf { it.isNotBlank() },
            incidentLabelEn = incObj?.optString("labelEn")?.takeIf { it.isNotBlank() },
            dispatchMessages = dispatchMessages,
            events = events,
            esp32CamActive = camReachable,
            esp32CamLastFrameAt = if (camReachable) nowStamp else null,
            multiSensorAnalysis = multiAnalysis
        )
    }

    private fun parseWatchMetric(obj: JSONObject?, defaultUnit: String, fallbackTs: String): WatchMetricReading? {
        if (obj == null || !obj.has("value") || obj.isNull("value")) return null
        return WatchMetricReading(
            value = obj.optDouble("value"),
            unit = obj.optString("unit", defaultUnit),
            timestamp = obj.optString("timestamp", fallbackTs),
            source = obj.optString("source", "Watch via ESP"),
            sensorType = obj.optString("sensorType", "Watch Sensor"),
            calibrationStatus = parseCalibration(obj.optString("calibrationStatus")),
            isLive = obj.optBoolean("isLive", false),
            isStale = obj.optBoolean("isStale", false)
        )
    }

    private fun parseCalibration(raw: String?): SensorCalibrationStatus =
        when (raw?.trim()?.uppercase(Locale.ROOT)) {
            "CALIBRATED", "OK" -> SensorCalibrationStatus.CALIBRATED
            "DUE", "NEEDS_CALIBRATION" -> SensorCalibrationStatus.DUE
            "UNVERIFIED" -> SensorCalibrationStatus.UNVERIFIED
            else -> SensorCalibrationStatus.UNKNOWN
        }

    private fun evaluateWatchBreaches(
        watch: WatchTelemetry,
        thresholds: FirefighterThresholds
    ): List<FirefighterVitalBreach> {
        if (!watch.connected) return emptyList()
        val list = mutableListOf<FirefighterVitalBreach>()

        if (watch.sosActive) {
            list.add(
                FirefighterVitalBreach(
                    titleAr = "تنبيه استغاثة يدوي نشط (SOS)",
                    titleEn = "Manual SOS Distress Alert Active",
                    reasonAr = "تم تفعيل زر الاستغاثة اليدوي من ساعة رجل الإطفاء.",
                    reasonEn = "Manual SOS trigger activated on firefighter smartwatch.",
                    readingText = watch.sosTriggeredAt ?: "",
                    isUrgent = true
                )
            )
        }
        if (watch.motionStatus == MotionFallStatus.FALL_DETECTED) {
            list.add(
                FirefighterVitalBreach(
                    titleAr = "تنبيه: رصد حالة سقوط",
                    titleEn = "Alert: Fall Event Detected",
                    reasonAr = "أشار حساس الحركة إلى احتمالية سقوط تستلزم التحقق الفوري.",
                    reasonEn = "Motion sensor signaled a potential fall requiring immediate check.",
                    readingText = watch.motionTimestamp ?: "",
                    isUrgent = true
                )
            )
        } else if (watch.motionStatus == MotionFallStatus.IMMOBILITY_ALERT) {
            list.add(
                FirefighterVitalBreach(
                    titleAr = "تنبيه: عدم حركة ممتد",
                    titleEn = "Alert: Prolonged Immobility",
                    reasonAr = "تجاوز زمن الثبات الحد المضبوط (${thresholds.immobilityAlertSec} ثانية).",
                    reasonEn = "Stationary duration exceeded configured limit (${thresholds.immobilityAlertSec}s).",
                    readingText = watch.motionTimestamp ?: "",
                    isUrgent = true
                )
            )
        }

        val hr = watch.heartRate
        if (hr != null && !hr.isStale && hr.value >= thresholds.maxHeartRateBpm) {
            list.add(
                FirefighterVitalBreach(
                    titleAr = "تجاوز حد معدل ضربات القلب",
                    titleEn = "Heart Rate Limit Exceeded",
                    reasonAr = "القراءة المقاسة (${hr.value.toInt()} ${hr.unit}) تجاوزت الحد المضبوط (${thresholds.maxHeartRateBpm} bpm).",
                    reasonEn = "Measured reading (${hr.value.toInt()} ${hr.unit}) exceeded limit (${thresholds.maxHeartRateBpm} bpm).",
                    readingText = "${hr.value.toInt()} ${hr.unit} • ${hr.timestamp}",
                    isUrgent = true
                )
            )
        }

        val temp = watch.temperature
        if (temp != null && !temp.isStale && temp.value >= thresholds.maxWatchTempC) {
            list.add(
                FirefighterVitalBreach(
                    titleAr = "تجاوز حد حرارة الساعة",
                    titleEn = "Watch Temperature Limit Exceeded",
                    reasonAr = "القراءة المقاسة (${temp.value} ${temp.unit}) تجاوزت الحد المضبوط (${thresholds.maxWatchTempC}°C).",
                    reasonEn = "Measured reading (${temp.value} ${temp.unit}) exceeded limit (${thresholds.maxWatchTempC}°C).",
                    readingText = "${temp.value} ${temp.unit} • ${temp.timestamp}",
                    isUrgent = false
                )
            )
        }

        val spo2 = watch.oxygenSpo2
        if (spo2 != null && !spo2.isStale && spo2.value <= thresholds.minSpo2Pct) {
            list.add(
                FirefighterVitalBreach(
                    titleAr = "انخفاض مستوى الأكسجين عن الحد المضبوط",
                    titleEn = "Oxygen Level Below Threshold",
                    reasonAr = "القراءة المقاسة (${spo2.value.toInt()}%) دون الحد الأدنى (${thresholds.minSpo2Pct}%).",
                    reasonEn = "Measured reading (${spo2.value.toInt()}%) is below minimum (${thresholds.minSpo2Pct}%).",
                    readingText = "${spo2.value.toInt()}% • ${spo2.timestamp}",
                    isUrgent = true
                )
            )
        }
        return list
    }

    private fun buildMultiSensorAnalysis(
        envTempC: Double?,
        envHumidityPct: Double?,
        thermalZones: List<ThermalZonePoint>,
        airZones: List<AirQualityZonePoint>,
        flameDetected: Boolean?,
        watch: WatchTelemetry,
        thresholds: FirefighterThresholds,
        updatedAt: String
    ): MultiSensorMissionAnalysis {
        val inputsAr = mutableListOf<String>()
        val inputsEn = mutableListOf<String>()
        val factsAr = mutableListOf<String>()
        val factsEn = mutableListOf<String>()

        if (envTempC != null || thermalZones.isNotEmpty()) {
            val maxZoneTemp = (thermalZones.map { it.temperatureC } + listOfNotNull(envTempC)).maxOrNull()
            inputsAr.add("حساسات الحرارة")
            inputsEn.add("Temperature sensors")
            if (maxZoneTemp != null) {
                factsAr.add("أعلى حرارة مقاسة: ${maxZoneTemp}°C (الحد المضبوط ${thresholds.maxEnvTempC}°C).")
                factsEn.add("Peak measured temperature: ${maxZoneTemp}°C (limit ${thresholds.maxEnvTempC}°C).")
            }
        }
        if (envHumidityPct != null) {
            inputsAr.add("حساس الرطوبة")
            inputsEn.add("Humidity sensor")
            factsAr.add("الرطوبة النسبية المقاسة: ${envHumidityPct}%.")
            factsEn.add("Measured relative humidity: ${envHumidityPct}%.")
        }
        if (airZones.isNotEmpty()) {
            inputsAr.add("حساسات الغازات (${airZones.size})")
            inputsEn.add("Gas sensors (${airZones.size})")
            val peakGas = airZones.maxByOrNull { it.value / it.threshold.coerceAtLeast(1.0) }
            if (peakGas != null) {
                factsAr.add("أعلى قراءة غاز (${peakGas.gasLabel}): ${peakGas.value} ${peakGas.unit} مقابل حد ${peakGas.threshold} ${peakGas.unit}.")
                factsEn.add("Highest gas reading (${peakGas.gasLabel}): ${peakGas.value} ${peakGas.unit} vs limit ${peakGas.threshold} ${peakGas.unit}.")
            }
        }
        if (flameDetected != null) {
            inputsAr.add("حساس اللهب")
            inputsEn.add("Flame sensor")
            factsAr.add(
                if (flameDetected) "حساس اللهب يرصد إشارة لهب نشطة." else "حساس اللهب لا يرصد إشارة لهب."
            )
            factsEn.add(
                if (flameDetected) "Flame sensor reports an active flame signal." else "Flame sensor reports no active flame."
            )
        }
        if (watch.connected && watch.heartRate != null) {
            inputsAr.add("مؤشر الساعة")
            inputsEn.add("Watch vitals")
        }

        // Require at least 2 environmental/sensor domains before synthesizing multi-sensor assessment
        if (inputsAr.size < 2) {
            return MultiSensorMissionAnalysis(
                sufficientData = false,
                riskLevel = FacilityOverallStatus.OFFLINE,
                summaryAr = "البيانات غير كافية للتقييم.",
                summaryEn = "Insufficient data for assessment.",
                basedOnInputsAr = inputsAr,
                basedOnInputsEn = inputsEn,
                measuredFactsAr = factsAr,
                measuredFactsEn = factsEn,
                probabilisticNotesAr = emptyList(),
                probabilisticNotesEn = emptyList(),
                source = "تحليل البيئة والمهمة",
                updatedAt = updatedAt
            )
        }

        val highTemp = (envTempC != null && envTempC >= thresholds.maxEnvTempC) ||
            thermalZones.any { it.temperatureC >= it.thresholdC }
        val gasOver = airZones.any { it.value >= it.threshold }
        val flameOn = flameDetected == true

        val risk = when {
            flameOn || (highTemp && gasOver) -> FacilityOverallStatus.DANGER
            highTemp || gasOver || (envHumidityPct != null && envHumidityPct <= thresholds.minEnvHumidityPct) -> FacilityOverallStatus.WARNING
            else -> FacilityOverallStatus.NORMAL
        }

        val probsAr = mutableListOf<String>()
        val probsEn = mutableListOf<String>()
        if (flameOn || highTemp) {
            probsAr.add("احتمال يستدعي التحقق الميداني: ارتفاع حمل حراري في نطاق الرصد دون إثبات مصدر الاشتعال.")
            probsEn.add("Requires field verification: elevated thermal load detected; ignition cause is not confirmed by sensor values alone.")
        }
        if (gasOver) {
            probsAr.add("احتمال يستدعي التحقق الميداني: ارتفاع تركيز غازات يتطلب أجهزة قياس معايرة وتهوية وفحصًا موقعيًا.")
            probsEn.add("Requires field verification: elevated gas concentration detected; confirm with calibrated field meter before classifying leak source.")
        }
        if (probsAr.isEmpty()) {
            probsAr.add("لا تشير القراءات المتصلة حاليًا إلى تجاوز مركب للحدود المضبوطة.")
            probsEn.add("Connected multi-sensor readings do not currently indicate combined threshold breaches.")
        }

        val summaryAr = when (risk) {
            FacilityOverallStatus.DANGER -> "مؤشرات خطر مركبة تستلزم التحقق الميداني الفوري."
            FacilityOverallStatus.WARNING -> "مؤشرات تحذير في أكثر من نطاق تتطلب المتابعة."
            FacilityOverallStatus.NORMAL -> "القراءات البيئية المتاحة ضمن الحدود المضبوطة."
            FacilityOverallStatus.OFFLINE -> "البيانات غير كافية للتقييم."
        }
        val summaryEn = when (risk) {
            FacilityOverallStatus.DANGER -> "Combined hazard indicators require immediate field verification."
            FacilityOverallStatus.WARNING -> "Elevated indicators across sensor streams require monitoring."
            FacilityOverallStatus.NORMAL -> "Available environmental readings are within configured thresholds."
            FacilityOverallStatus.OFFLINE -> "Insufficient data for assessment."
        }

        return MultiSensorMissionAnalysis(
            sufficientData = true,
            riskLevel = risk,
            summaryAr = summaryAr,
            summaryEn = summaryEn,
            basedOnInputsAr = inputsAr,
            basedOnInputsEn = inputsEn,
            measuredFactsAr = factsAr,
            measuredFactsEn = factsEn,
            probabilisticNotesAr = probsAr,
            probabilisticNotesEn = probsEn,
            source = "محرك التجميع متعدد الحساسات",
            updatedAt = updatedAt
        )
    }

    private fun parseProfilesMap(raw: String): Map<String, FirefighterProfile> {
        if (raw.isBlank()) return emptyMap()
        return runCatching {
            val arr = JSONArray(raw)
            val result = mutableMapOf<String, FirefighterProfile>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val email = o.optString("email").trim().lowercase(Locale.ROOT)
                if (email.isEmpty()) continue
                val role = if (o.optString("role") == FirefighterRole.SUPERVISOR.name) {
                    FirefighterRole.SUPERVISOR
                } else {
                    FirefighterRole.FIREFIGHTER
                }
                result[email] = FirefighterProfile(
                    email = email,
                    firefighterId = o.optString("firefighterId", ""),
                    name = o.optString("name", ""),
                    age = if (o.has("age") && !o.isNull("age")) o.optInt("age") else null,
                    rank = o.optString("rank", ""),
                    photoUri = o.optString("photoUri", ""),
                    pairedWatchDeviceId = o.optString("pairedWatchDeviceId", ""),
                    pairedEspNodeId = o.optString("pairedEspNodeId", ""),
                    role = role
                )
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun serializeProfilesMap(map: Map<String, FirefighterProfile>): String {
        val arr = JSONArray()
        map.values.forEach { p ->
            val o = JSONObject()
            o.put("email", p.email)
            o.put("firefighterId", p.firefighterId)
            o.put("name", p.name)
            if (p.age != null) o.put("age", p.age) else o.put("age", JSONObject.NULL)
            o.put("rank", p.rank)
            o.put("photoUri", p.photoUri)
            o.put("pairedWatchDeviceId", p.pairedWatchDeviceId)
            o.put("pairedEspNodeId", p.pairedEspNodeId)
            o.put("role", p.role.name)
            arr.put(o)
        }
        return arr.toString()
    }
}
