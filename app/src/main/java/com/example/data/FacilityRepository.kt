package com.example.data

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AlertStatus
import com.example.model.FacilityAnalysisResult
import com.example.model.FacilityConnectionConfig
import com.example.model.FacilityEventEntry
import com.example.model.FacilityOverallStatus
import com.example.model.FacilityTelemetrySnapshot
import com.example.model.FacilityThresholds
import com.example.model.GasSensorReading
import com.example.model.RobotChargingLogEntry
import com.example.model.RobotPowerState
import com.example.model.SensorHistoryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

private val Context.facilityConfigStore: DataStore<Preferences> by preferencesDataStore(
    name = "dispacito_facility_config"
)

class FacilityRepository(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val facilityNameKey = stringPreferencesKey("facility_name")
    private val telemetryUrlKey = stringPreferencesKey("telemetry_url")
    private val camUrlKey = stringPreferencesKey("esp32_cam_url")
    private val camNameKey = stringPreferencesKey("esp32_cam_name")
    private val facilityLatKey = doublePreferencesKey("facility_lat")
    private val facilityLonKey = doublePreferencesKey("facility_lon")
    private val floorplanUriKey = stringPreferencesKey("floorplan_uri")
    private val maxTempKey = doublePreferencesKey("threshold_max_temp")
    private val minHumidityKey = doublePreferencesKey("threshold_min_humidity")
    private val maxGasKey = doublePreferencesKey("threshold_max_gas")

    val connectionConfig: Flow<FacilityConnectionConfig> = context.facilityConfigStore.data.map { prefs ->
        FacilityConnectionConfig(
            facilityName = prefs[facilityNameKey].orEmpty(),
            telemetryUrl = prefs[telemetryUrlKey].orEmpty(),
            esp32CamUrl = prefs[camUrlKey].orEmpty(),
            esp32CamName = prefs[camNameKey].orEmpty(),
            facilityLat = prefs[facilityLatKey] ?: 30.0444,
            facilityLon = prefs[facilityLonKey] ?: 31.2357,
            floorplanUri = prefs[floorplanUriKey].orEmpty()
        )
    }

    val thresholds: Flow<FacilityThresholds> = context.facilityConfigStore.data.map { prefs ->
        FacilityThresholds(
            maxTempC = prefs[maxTempKey] ?: 45.0,
            minHumidityPct = prefs[minHumidityKey] ?: 20.0,
            maxGasPpm = prefs[maxGasKey] ?: 300.0
        )
    }

    fun isValidHttpUrl(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return true
        val uri = runCatching { Uri.parse(trimmed) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase(Locale.ROOT)
        return (scheme == "https" || scheme == "http") && !uri.host.isNullOrBlank()
    }

    suspend fun saveConnectionConfig(config: FacilityConnectionConfig) {
        context.facilityConfigStore.edit { prefs ->
            prefs[facilityNameKey] = config.facilityName.trim()
            prefs[telemetryUrlKey] = config.telemetryUrl.trim()
            prefs[camUrlKey] = config.esp32CamUrl.trim()
            prefs[camNameKey] = config.esp32CamName.trim()
            prefs[facilityLatKey] = config.facilityLat
            prefs[facilityLonKey] = config.facilityLon
            prefs[floorplanUriKey] = config.floorplanUri
        }
    }

    suspend fun saveFloorplanUri(rawUri: String) {
        val persistedPath = withContext(Dispatchers.IO) {
            runCatching {
                val parsed = Uri.parse(rawUri)
                val destFile = java.io.File(context.filesDir, "facility_floorplan.img")
                context.contentResolver.openInputStream(parsed)?.use { input ->
                    destFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                if (destFile.exists() && destFile.length() > 0L) {
                    Uri.fromFile(destFile).toString()
                } else {
                    rawUri
                }
            }.getOrDefault(rawUri)
        }
        context.facilityConfigStore.edit { prefs ->
            prefs[floorplanUriKey] = persistedPath
        }
    }

    suspend fun saveThresholds(thresholds: FacilityThresholds) {
        context.facilityConfigStore.edit { prefs ->
            prefs[maxTempKey] = thresholds.maxTempC
            prefs[minHumidityKey] = thresholds.minHumidityPct
            prefs[maxGasKey] = thresholds.maxGasPpm
        }
    }

    suspend fun fetchTelemetry(
        config: FacilityConnectionConfig,
        thresholds: FacilityThresholds
    ): FacilityTelemetrySnapshot = withContext(Dispatchers.IO) {
        val camReachable = checkCameraStreamReachable(config.esp32CamUrl)
        val nowStamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH).format(Date())

        if (config.telemetryUrl.isBlank() || !isValidHttpUrl(config.telemetryUrl)) {
            return@withContext FacilityTelemetrySnapshot(
                isConnected = false,
                overallStatus = FacilityOverallStatus.OFFLINE,
                camStreamActive = camReachable,
                camLastFrameAt = if (camReachable) nowStamp else null
            )
        }

        val jsonText = runCatching {
            val req = Request.Builder()
                .url(config.telemetryUrl)
                .header("User-Agent", "DispacitoFacilityClient/1.0")
                .build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) throw IllegalStateException("HTTP ${res.code}")
                res.body?.string().orEmpty()
            }
        }.getOrNull()

        if (jsonText.isNullOrBlank()) {
            return@withContext FacilityTelemetrySnapshot(
                isConnected = false,
                overallStatus = FacilityOverallStatus.OFFLINE,
                camStreamActive = camReachable,
                camLastFrameAt = if (camReachable) nowStamp else null
            )
        }

        return@withContext runCatching {
            parseTelemetryJson(jsonText, thresholds, camReachable, nowStamp)
        }.getOrElse {
            FacilityTelemetrySnapshot(
                isConnected = false,
                overallStatus = FacilityOverallStatus.OFFLINE,
                camStreamActive = camReachable,
                camLastFrameAt = if (camReachable) nowStamp else null
            )
        }
    }

    private suspend fun checkCameraStreamReachable(rawUrl: String): Boolean = withContext(Dispatchers.IO) {
        if (rawUrl.isBlank() || !isValidHttpUrl(rawUrl)) return@withContext false
        runCatching {
            val req = Request.Builder()
                .url(rawUrl)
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
        thresholds: FacilityThresholds,
        camReachable: Boolean,
        nowStamp: String
    ): FacilityTelemetrySnapshot {
        val root = JSONObject(rawJson)
        val lastUpdated = root.optString("updatedAt", nowStamp)
        val totalStations = root.optInt("totalStations", 0)
        val connectedStations = root.optInt("connectedStations", 0)

        val tempObj = root.optJSONObject("environment")
        val tempC = tempObj?.takeIf { it.has("temperatureC") }?.optDouble("temperatureC")
        val humidityPct = tempObj?.takeIf { it.has("humidityPct") }?.optDouble("humidityPct")
        val tempSource = tempObj?.optString("source")?.takeIf { it.isNotBlank() }
        val tempTs = tempObj?.optString("timestamp")?.takeIf { it.isNotBlank() } ?: lastUpdated
        val tempStale = tempObj?.optBoolean("isStale", false) ?: false

        val flameObj = root.optJSONObject("flame")
        val flameDetected = flameObj?.takeIf { it.has("detected") }?.optBoolean("detected")
        val flameName = flameObj?.optString("sensorName")?.takeIf { it.isNotBlank() }
        val flameTs = flameObj?.optString("timestamp")?.takeIf { it.isNotBlank() } ?: lastUpdated
        val flameStale = flameObj?.optBoolean("isStale", false) ?: false

        val gasList = mutableListOf<GasSensorReading>()
        val gasArr = root.optJSONArray("gases")
        if (gasArr != null) {
            for (i in 0 until gasArr.length()) {
                val g = gasArr.optJSONObject(i) ?: continue
                gasList.add(
                    GasSensorReading(
                        sensorName = g.optString("sensorName", "Sensor ${i + 1}"),
                        gasLabel = g.optString("gas", "Gas"),
                        value = g.optDouble("value", 0.0),
                        unit = g.optString("unit", "ppm"),
                        threshold = g.optDouble("threshold", thresholds.maxGasPpm),
                        source = g.optString("source", "Station"),
                        timestamp = g.optString("timestamp", lastUpdated),
                        isStale = g.optBoolean("isStale", false)
                    )
                )
            }
        }

        val history = mutableListOf<SensorHistoryPoint>()
        val histArr = root.optJSONArray("history")
        if (histArr != null) {
            for (i in 0 until histArr.length()) {
                val h = histArr.optJSONObject(i) ?: continue
                history.add(
                    SensorHistoryPoint(
                        label = h.optString("time", ""),
                        temperatureC = if (h.has("temperatureC")) h.optDouble("temperatureC") else null,
                        humidityPct = if (h.has("humidityPct")) h.optDouble("humidityPct") else null,
                        gasValue = if (h.has("gasValue")) h.optDouble("gasValue") else null
                    )
                )
            }
        }

        val robotObj = root.optJSONObject("robot")
        val robotName = robotObj?.optString("name")?.takeIf { it.isNotBlank() }
        val robotLocAr = robotObj?.optString("locationAr")?.takeIf { it.isNotBlank() }
        val robotLocEn = robotObj?.optString("locationEn")?.takeIf { it.isNotBlank() }
        val robotConnected = robotObj?.optBoolean("connected", false) ?: false
        val robotLat = robotObj?.takeIf { it.has("lat") }?.optDouble("lat")
        val robotLon = robotObj?.takeIf { it.has("lon") }?.optDouble("lon")
        val batteryPct = robotObj?.takeIf { it.has("batteryPct") }?.optInt("batteryPct")
        val remainingMinutes = robotObj?.takeIf { it.has("remainingMinutes") && !it.isNull("remainingMinutes") }
            ?.optInt("remainingMinutes")
        val batteryUpdatedAt = robotObj?.optString("batteryUpdatedAt")?.takeIf { it.isNotBlank() }
        val powerState = when (robotObj?.optString("powerState")?.uppercase(Locale.ROOT)) {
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
                        id = e.optString("id", "ev_$i"),
                        timestamp = e.optString("timestamp", lastUpdated),
                        titleAr = e.optString("titleAr", e.optString("title", "")),
                        titleEn = e.optString("titleEn", e.optString("title", "")),
                        source = e.optString("source", "Facility Monitor"),
                        severity = sev,
                        status = st
                    )
                )
            }
        }

        val analysis = evaluateStatusAndImpacts(
            tempC = tempC,
            humidityPct = humidityPct,
            flameDetected = flameDetected,
            gasReadings = gasList,
            thresholds = thresholds,
            updatedAt = lastUpdated
        )

        val overall = if (connectedStations == 0 && !robotConnected && tempC == null && gasList.isEmpty()) {
            FacilityOverallStatus.OFFLINE
        } else {
            analysis.riskLevel
        }

        val activeAlertAr = when (overall) {
            FacilityOverallStatus.DANGER -> analysis.reasonAr
            FacilityOverallStatus.WARNING -> analysis.reasonAr
            else -> null
        }
        val activeAlertEn = when (overall) {
            FacilityOverallStatus.DANGER -> analysis.reasonEn
            FacilityOverallStatus.WARNING -> analysis.reasonEn
            else -> null
        }

        return FacilityTelemetrySnapshot(
            isConnected = true,
            overallStatus = overall,
            activeAlertTitleAr = activeAlertAr,
            activeAlertTitleEn = activeAlertEn,
            lastUpdated = lastUpdated,
            totalStations = totalStations,
            connectedStations = connectedStations,
            temperatureC = tempC,
            humidityPct = humidityPct,
            tempHumiditySource = tempSource,
            tempHumidityTimestamp = tempTs,
            isTempHumidityStale = tempStale,
            flameSensorName = flameName,
            flameDetected = flameDetected,
            flameTimestamp = flameTs,
            isFlameStale = flameStale,
            gasReadings = gasList,
            historyPoints = history,
            robotName = robotName,
            robotLocationAr = robotLocAr,
            robotLocationEn = robotLocEn,
            robotConnected = robotConnected,
            robotLat = robotLat,
            robotLon = robotLon,
            batteryPct = batteryPct,
            powerState = powerState,
            batteryUpdatedAt = batteryUpdatedAt,
            remainingOperatingMinutes = remainingMinutes,
            chargingLog = chargingLogs,
            camStreamActive = camReachable,
            camLastFrameAt = if (camReachable) nowStamp else null,
            events = events,
            analysis = analysis
        )
    }

    private fun evaluateStatusAndImpacts(
        tempC: Double?,
        humidityPct: Double?,
        flameDetected: Boolean?,
        gasReadings: List<GasSensorReading>,
        thresholds: FacilityThresholds,
        updatedAt: String
    ): FacilityAnalysisResult {
        val highTemp = tempC != null && tempC >= thresholds.maxTempC
        val lowHumidity = humidityPct != null && humidityPct <= thresholds.minHumidityPct
        val gasOver = gasReadings.filter { it.value >= it.threshold }
        val flameActive = flameDetected == true

        val riskLevel = when {
            flameActive || gasOver.any { it.value >= it.threshold * 1.35 } -> FacilityOverallStatus.DANGER
            highTemp || gasOver.isNotEmpty() || lowHumidity -> FacilityOverallStatus.WARNING
            else -> FacilityOverallStatus.NORMAL
        }

        val reasonsAr = mutableListOf<String>()
        val reasonsEn = mutableListOf<String>()
        val impactsAr = mutableListOf<String>()
        val impactsEn = mutableListOf<String>()

        if (flameActive) {
            reasonsAr.add("رصد حساس اللهب إشارة لهب نشطة.")
            reasonsEn.add("Flame sensor detected an active flame signal.")
            impactsAr.add("احتمال يستدعي التحقق: تضرر المعدات أو المواد القابلة للاشتعال في نطاق الحساس.")
            impactsEn.add("Potential risk requiring verification: damage to nearby equipment or flammable materials.")
        }
        if (highTemp) {
            reasonsAr.add("تجاوزت درجة الحرارة المقاسة (${tempC}°C) الحد المضبوط (${thresholds.maxTempC}°C).")
            reasonsEn.add("Measured temperature (${tempC}°C) exceeded configured threshold (${thresholds.maxTempC}°C).")
            impactsAr.add("احتمال يستدعي التحقق: إجهاد حراري للمكونات الكهربائية أو المخزون الحساس للحرارة.")
            impactsEn.add("Potential risk requiring verification: thermal stress on electrical equipment or heat-sensitive inventory.")
        }
        if (gasOver.isNotEmpty()) {
            val first = gasOver.first()
            reasonsAr.add("تجاوزت قراءة ${first.gasLabel} (${first.value} ${first.unit}) الحد المحدد (${first.threshold} ${first.unit}).")
            reasonsEn.add("${first.gasLabel} reading (${first.value} ${first.unit}) exceeded threshold (${first.threshold} ${first.unit}).")
            impactsAr.add("احتمال يستدعي التحقق: تجمع غازات أو تراجع جودة الهواء يستلزم تهوية وفحصًا ميدانيًا.")
            impactsEn.add("Potential risk requiring verification: gas accumulation or air-quality degradation requiring ventilation and inspection.")
        }
        if (lowHumidity) {
            reasonsAr.add("انخفاض الرطوبة النسبية (${humidityPct}%) دون الحد المضبوط (${thresholds.minHumidityPct}%).")
            reasonsEn.add("Relative humidity (${humidityPct}%) is below configured threshold (${thresholds.minHumidityPct}%).")
        }

        if (reasonsAr.isEmpty()) {
            reasonsAr.add("جميع القراءات المتاحة ضمن الحدود المضبوطة للمنشأة.")
            reasonsEn.add("All available readings are within configured facility thresholds.")
            impactsAr.add("لا توجد مؤشرات حالية على أضرار محتملة بناءً على القراءات المتاحة.")
            impactsEn.add("No current indicators of potential impact based on available readings.")
        }

        val basisAr = buildString {
            append("استند التقييم إلى ")
            if (tempC != null) append("الحرارة (${tempC}°C) ")
            if (humidityPct != null) append("والرطوبة (${humidityPct}%) ")
            if (gasReadings.isNotEmpty()) append("وقراءات الغازات (${gasReadings.size}) ")
            if (flameDetected != null) append("وحساس اللهب.")
        }.trim()

        val basisEn = buildString {
            append("Assessment based on ")
            if (tempC != null) append("temperature (${tempC}°C) ")
            if (humidityPct != null) append("humidity (${humidityPct}%) ")
            if (gasReadings.isNotEmpty()) append("${gasReadings.size} gas sensor(s) ")
            if (flameDetected != null) append("and flame sensor state.")
        }.trim()

        return FacilityAnalysisResult(
            riskLevel = riskLevel,
            summaryAr = when (riskLevel) {
                FacilityOverallStatus.DANGER -> "حالة خطر: يستلزم التحقق الفوري من القراءات المتجاوزة للحدود."
                FacilityOverallStatus.WARNING -> "حالة تحذير: توجد مؤشرات تتطلب المتابعة والتحقق."
                FacilityOverallStatus.NORMAL -> "الوضع العام مستقر ضمن الحدود المضبوطة."
                FacilityOverallStatus.OFFLINE -> "غير متصل."
            },
            summaryEn = when (riskLevel) {
                FacilityOverallStatus.DANGER -> "Danger status: immediate verification required for threshold-exceeding readings."
                FacilityOverallStatus.WARNING -> "Warning status: readings require monitoring and verification."
                FacilityOverallStatus.NORMAL -> "Overall facility status is within configured limits."
                FacilityOverallStatus.OFFLINE -> "Offline."
            },
            reasonAr = reasonsAr.joinToString(" "),
            reasonEn = reasonsEn.joinToString(" "),
            potentialImpactsAr = impactsAr,
            potentialImpactsEn = impactsEn,
            basisDescriptionAr = basisAr,
            basisDescriptionEn = basisEn,
            updatedAt = updatedAt
        )
    }
}
