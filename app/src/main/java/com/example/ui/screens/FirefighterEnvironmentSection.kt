package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.PrecisionManufacturing
import androidx.compose.material.icons.outlined.SolarPower
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.VideocamOff
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.localization.AppLanguage
import com.example.localization.tr
import com.example.model.FacilityOverallStatus
import com.example.model.FirefighterConnectionConfig
import com.example.model.FirefighterMissionTelemetry
import com.example.model.FirefighterThresholds
import com.example.model.RobotPowerState
import com.example.ui.components.AlertStatusChip
import com.example.ui.components.LabelTagChip
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CalmOrange
import com.example.ui.theme.CalmOrangeBorder
import com.example.ui.theme.CalmOrangeContainer
import com.example.ui.theme.ConfirmedGreen
import com.example.ui.theme.ConfirmedGreenBg
import com.example.ui.theme.LightBackground
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PreliminaryBlue
import com.example.ui.theme.PreliminaryBlueBg
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UrgentRed
import com.example.ui.theme.UrgentRedBorder
import com.example.ui.theme.UrgentRedContainer

@Composable
fun EnvironmentAndMissionSection(
    lang: AppLanguage,
    config: FirefighterConnectionConfig,
    telemetry: FirefighterMissionTelemetry,
    thresholds: FirefighterThresholds,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("firefighter_environment_mission_section"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section Header + Thermal Heat Map + Air Quality Map + Time-Series + Mission Map
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            border = BorderStroke(1.dp, BorderHairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Analytics,
                        contentDescription = null,
                        tint = NavyPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = tr(lang, "تحليل البيئة والمهمة", "Environment & Mission Analysis"),
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyPrimary
                    )
                }

                MultiSensorAnalysisPanel(lang = lang, telemetry = telemetry)
                FlameDetectionSubCard(lang = lang, telemetry = telemetry)
                ThermalHeatMapCard(lang = lang, zones = telemetry.thermalZones)
                AirQualityPollutionMapCard(lang = lang, zones = telemetry.airQualityZones)
                FirefighterEnvTimelineChart(lang = lang, points = telemetry.historyPoints)
                FirefighterMissionMapCard(lang = lang, telemetry = telemetry, thresholds = thresholds)
            }
        }

        // ESP32-CAM Live Stream Card
        FirefighterEsp32CamCard(lang = lang, config = config, telemetry = telemetry)

        // Robot, Battery, Charging & Solar Power Card
        RobotAndSolarCard(lang = lang, telemetry = telemetry)

        // Water & Foam Suppression System Card
        SuppressionSystemCard(lang = lang, telemetry = telemetry)

        // Incident GPS & Dispatch Messages Card
        IncidentAndDispatchCard(lang = lang, telemetry = telemetry)

        // Separated AWRS Data Card
        AwrsSeparatedCard(lang = lang, telemetry = telemetry)

        // Chronological Events & Alerts Timeline
        MissionEventsTimelineCard(lang = lang, telemetry = telemetry)
    }
}

@Composable
private fun MultiSensorAnalysisPanel(
    lang: AppLanguage,
    telemetry: FirefighterMissionTelemetry
) {
    val analysis = telemetry.multiSensorAnalysis
    if (analysis == null || !analysis.sufficientData) {
        Surface(
            color = SurfaceMuted,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BorderHairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = tr(lang, "التحليل المجمّع متعدد الحساسات", "Multi-Sensor Combined Analysis"),
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyPrimary
                )
                Text(
                    text = tr(lang, "البيانات غير كافية للتقييم.", "Insufficient data for assessment."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
        return
    }

    val (riskText, riskBg, riskFg) = when (analysis.riskLevel) {
        FacilityOverallStatus.DANGER -> Triple(tr(lang, "خطر", "Danger"), UrgentRedContainer, UrgentRed)
        FacilityOverallStatus.WARNING -> Triple(tr(lang, "تحذير", "Warning"), CalmOrangeContainer, CalmOrange)
        FacilityOverallStatus.NORMAL -> Triple(tr(lang, "مستقر", "Normal"), ConfirmedGreenBg, ConfirmedGreen)
        FacilityOverallStatus.OFFLINE -> Triple(tr(lang, "غير متاح", "Unavailable"), SurfaceMuted, TextMuted)
    }

    Surface(
        color = LightBackground,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr(lang, "التحليل المجمّع متعدد الحساسات", "Multi-Sensor Combined Analysis"),
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyPrimary,
                    modifier = Modifier.weight(1f)
                )
                LabelTagChip(riskText, riskBg, riskFg)
            }

            // Explicit Measured Reading Facts Box
            Surface(
                color = NavyContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = tr(
                            lang,
                            "القراءات المقاسة المستند إليها: ${analysis.basedOnInputsAr.joinToString("، ")}",
                            "Measured Inputs Used: ${analysis.basedOnInputsEn.joinToString(", ")}"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyPrimary
                    )
                    val facts = if (lang == AppLanguage.AR) analysis.measuredFactsAr else analysis.measuredFactsEn
                    facts.forEach { fact ->
                        Text(text = "• $fact", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }

            // Explicit Probabilistic / Non-diagnostic Analysis Box
            Surface(
                color = CalmOrangeContainer,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CalmOrangeBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = tr(lang, "التحليل والاحتمال (يستدعي التحقق)", "Analysis & Probability (Verification Required)"),
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyPrimary
                    )
                    Text(
                        text = tr(lang, analysis.summaryAr, analysis.summaryEn),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NavyPrimary
                    )
                    val notes = if (lang == AppLanguage.AR) analysis.probabilisticNotesAr else analysis.probabilisticNotesEn
                    notes.forEach { note ->
                        Text(text = "• $note", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Text(
                        text = tr(
                            lang,
                            "المصدر: ${analysis.source} • آخر تحديث: ${analysis.updatedAt}",
                            "Source: ${analysis.source} • Updated: ${analysis.updatedAt}"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun FlameDetectionSubCard(
    lang: AppLanguage,
    telemetry: FirefighterMissionTelemetry
) {
    val detected = telemetry.flameDetected
    Surface(
        color = if (detected == true) UrgentRedContainer else LightBackground,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (detected == true) UrgentRedBorder else BorderHairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Outlined.LocalFireDepartment, contentDescription = null, tint = CalmOrange, modifier = Modifier.size(18.dp))
                    Text(
                        text = tr(lang, "كشف اللهب وحالة التنبيه", "Flame Detection & Alert Status"),
                        style = MaterialTheme.typography.titleMedium,
                        color = NavyPrimary
                    )
                }
                LabelTagChip(
                    text = when (detected) {
                        true -> tr(lang, "رصد لهب", "Flame Detected")
                        false -> tr(lang, "طبيعي", "Clear")
                        null -> tr(lang, "غير متصل", "Offline")
                    },
                    containerColor = when (detected) {
                        true -> UrgentRedContainer
                        false -> ConfirmedGreenBg
                        null -> SurfaceMuted
                    },
                    contentColor = when (detected) {
                        true -> UrgentRed
                        false -> ConfirmedGreen
                        null -> TextMuted
                    }
                )
            }
            Text(
                text = if (detected != null) {
                    tr(
                        lang,
                        "الحساس: ${telemetry.flameSensorName ?: "—"} • الوقت: ${telemetry.flameTimestamp ?: "—"} • المعايرة: ${calibrationLabel(lang, telemetry.flameCalibration)}",
                        "Sensor: ${telemetry.flameSensorName ?: "—"} • Time: ${telemetry.flameTimestamp ?: "—"} • Calibration: ${calibrationLabel(lang, telemetry.flameCalibration)}"
                    )
                } else {
                    tr(lang, "حساس اللهب غير متصل حاليًا.", "Flame sensor is currently offline.")
                },
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun FirefighterEsp32CamCard(
    lang: AppLanguage,
    config: FirefighterConnectionConfig,
    telemetry: FirefighterMissionTelemetry
) {
    var expanded by remember { mutableStateOf(false) }
    val camName = config.esp32CamName.ifBlank { tr(lang, "كاميرا ESP32-CAM للمهمة", "Mission ESP32-CAM") }
    val isLive = telemetry.esp32CamActive && config.esp32CamUrl.isNotBlank()

    if (expanded && isLive) {
        Dialog(
            onDismissRequest = { expanded = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(color = Color.Black, modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.fillMaxSize()) {
                    SafeStreamWebView(url = config.esp32CamUrl, modifier = Modifier.fillMaxSize())
                    Surface(
                        color = Color.Black.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.align(Alignment.TopEnd).padding(18.dp)
                    ) {
                        IconButton(onClick = { expanded = false }) {
                            Icon(Icons.Outlined.Close, contentDescription = tr(lang, "إغلاق", "Close"), tint = Color.White)
                        }
                    }
                }
            }
        }
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(if (isLive) Icons.Outlined.Videocam else Icons.Outlined.VideocamOff, contentDescription = null, tint = NavyPrimary)
                    Text(text = camName, style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                }
                LabelTagChip(
                    text = if (isLive) tr(lang, "بث متصل", "Live") else tr(lang, "غير متصل", "Offline"),
                    containerColor = if (isLive) ConfirmedGreenBg else SurfaceMuted,
                    contentColor = if (isLive) ConfirmedGreen else TextMuted
                )
            }

            if (isLive) {
                SafeStreamWebView(
                    url = config.esp32CamUrl,
                    modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(12.dp))
                )
                Text(
                    text = tr(lang, "آخر وقت وصول للصورة: ${telemetry.esp32CamLastFrameAt ?: "—"}", "Last frame arrival: ${telemetry.esp32CamLastFrameAt ?: "—"}"),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                OutlinedButton(
                    onClick = { expanded = true },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.Fullscreen, contentDescription = null, tint = NavyPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr(lang, "تكبير البث", "Expand Stream"), color = NavyPrimary)
                }
            } else {
                Surface(
                    color = SurfaceMuted,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = tr(
                            lang,
                            "البث غير متاح حاليًا — لا تُعرض صور قديمة عند انقطاع الكاميرا.",
                            "Stream currently unavailable — no stale frames displayed while offline."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RobotAndSolarCard(
    lang: AppLanguage,
    telemetry: FirefighterMissionTelemetry
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.PrecisionManufacturing, contentDescription = null, tint = NavyPrimary)
                    Text(
                        text = tr(lang, "الروبوت والبطارية والطاقة الشمسية", "Robot, Battery & Solar Power"),
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyPrimary
                    )
                }
                LabelTagChip(
                    text = if (telemetry.robotConnected) tr(lang, "متصل", "Online") else tr(lang, "غير متصل", "Offline"),
                    containerColor = if (telemetry.robotConnected) ConfirmedGreenBg else SurfaceMuted,
                    contentColor = if (telemetry.robotConnected) ConfirmedGreen else TextMuted
                )
            }

            if (!telemetry.robotConnected && telemetry.robotBatteryPct == null) {
                Text(
                    text = tr(lang, "الروبوت غير متصل حاليًا — بيانات البطارية والشحن غير متاحة.", "Robot offline — battery and charging telemetry unavailable."),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            } else {
                Text(
                    text = "${telemetry.robotName ?: "—"} • ${tr(lang, telemetry.robotLocationAr ?: "—", telemetry.robotLocationEn ?: "—")}",
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyPrimary
                )
                val pct = telemetry.robotBatteryPct
                if (pct != null) {
                    val stateText = when (telemetry.robotPowerState) {
                        RobotPowerState.OPERATING -> tr(lang, "يعمل", "Operating")
                        RobotPowerState.CHARGING -> tr(lang, "يشحن", "Charging")
                        RobotPowerState.NEEDS_CHARGING -> tr(lang, "يحتاج إلى الشحن", "Needs Charging")
                        RobotPowerState.UNKNOWN -> tr(lang, "غير محدد", "Unknown")
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Outlined.BatteryChargingFull, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                            Text(text = "$pct% • $stateText", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                        }
                        Text(text = telemetry.robotBatteryUpdatedAt ?: "—", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    LinearProgressIndicator(
                        progress = { (pct.coerceIn(0, 100)) / 100f },
                        color = NavyPrimary,
                        trackColor = SurfaceMuted,
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50))
                    )
                }
            }

            HorizontalDivider(color = BorderHairline)

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Outlined.SolarPower, contentDescription = null, tint = CalmOrange, modifier = Modifier.size(18.dp))
                Text(
                    text = tr(lang, "الطاقة الشمسية والشحن الشمسي", "Solar Power & Charging"),
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyPrimary
                )
            }
            if (!telemetry.solar.available) {
                Text(
                    text = tr(lang, "بيانات الطاقة الشمسية غير متاحة حاليًا.", "Solar power telemetry is not currently available."),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            } else {
                Text(
                    text = tr(
                        lang,
                        "الجهد: ${telemetry.solar.panelVoltageV ?: "—"} V • القدرة: ${telemetry.solar.solarPowerW ?: "—"} W • الشحن: ${if (telemetry.solar.chargingActive == true) "نشط" else "متوقف"} • ${telemetry.solar.updatedAt ?: "—"}",
                        "Voltage: ${telemetry.solar.panelVoltageV ?: "—"} V • Power: ${telemetry.solar.solarPowerW ?: "—"} W • Charging: ${if (telemetry.solar.chargingActive == true) "Active" else "Idle"} • ${telemetry.solar.updatedAt ?: "—"}"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = NavyPrimary
                )
            }
        }
    }
}

@Composable
private fun SuppressionSystemCard(
    lang: AppLanguage,
    telemetry: FirefighterMissionTelemetry
) {
    val sup = telemetry.suppression
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.WaterDrop, contentDescription = null, tint = PreliminaryBlue)
                Text(
                    text = tr(lang, "نظام الإخماد المائي والرغوي", "Water & Foam Suppression System"),
                    style = MaterialTheme.typography.titleLarge,
                    color = NavyPrimary
                )
            }

            if (!sup.waterConnected && !sup.foamConnected) {
                Text(
                    text = tr(lang, "أنظمة الإخماد المائي والرغوي غير متصلة بالنظام حاليًا.", "Water and foam suppression systems are currently disconnected."),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            } else {
                Text(
                    text = tr(
                        lang,
                        "الإخماد المائي: ${if (sup.waterConnected) "متصل (ضغط ${sup.waterPressureBar ?: "—"} بار • الصمام ${if (sup.waterValveOpen == true) "مفتوح" else "مغلق"})" else "غير متصل"}",
                        "Water System: ${if (sup.waterConnected) "Connected (${sup.waterPressureBar ?: "—"} bar • Valve ${if (sup.waterValveOpen == true) "Open" else "Closed"})" else "Offline"}"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NavyPrimary
                )
                Text(
                    text = tr(
                        lang,
                        "النظام الرغوي: ${if (sup.foamConnected) "متصل (المستوى ${sup.foamLevelPct ?: "—"}% • ${if (sup.foamActive == true) "نشط" else "جاهز"})" else "غير متصل"}",
                        "Foam System: ${if (sup.foamConnected) "Connected (Level ${sup.foamLevelPct ?: "—"}% • ${if (sup.foamActive == true) "Active" else "Standby"})" else "Offline"}"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NavyPrimary
                )
                Text(
                    text = tr(lang, "المصدر: ${sup.source ?: "—"} • الوقت: ${sup.updatedAt ?: "—"}", "Source: ${sup.source ?: "—"} • Time: ${sup.updatedAt ?: "—"}"),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun IncidentAndDispatchCard(
    lang: AppLanguage,
    telemetry: FirefighterMissionTelemetry
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.Campaign, contentDescription = null, tint = CalmOrange)
                Text(
                    text = tr(lang, "موقع الحادث ورسائل الإبلاغ المرسلة", "Incident GPS & Dispatched Alerts"),
                    style = MaterialTheme.typography.titleLarge,
                    color = NavyPrimary
                )
            }

            Text(
                text = if (telemetry.incidentLat != null && telemetry.incidentLon != null) {
                    tr(
                        lang,
                        "الحادث: ${telemetry.incidentLabelAr ?: "موقع البلاغ"} (${String.format("%.5f", telemetry.incidentLat)}, ${String.format("%.5f", telemetry.incidentLon)})",
                        "Incident: ${telemetry.incidentLabelEn ?: "Incident GPS"} (${String.format("%.5f", telemetry.incidentLat)}, ${String.format("%.5f", telemetry.incidentLon)})"
                    )
                } else {
                    tr(lang, "لا توجد إحداثيات حادث مسجلة حاليًا.", "No incident GPS coordinates registered currently.")
                },
                style = MaterialTheme.typography.bodyMedium,
                color = NavyPrimary
            )

            if (telemetry.dispatchMessages.isEmpty()) {
                Text(
                    text = tr(lang, "لا توجد رسائل أو تنبيهات مرسلة حاليًا.", "No dispatched alerts or messages currently."),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            } else {
                telemetry.dispatchMessages.forEach { msg ->
                    Surface(
                        color = if (msg.isUrgent) UrgentRedContainer else LightBackground,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (msg.isUrgent) UrgentRedBorder else BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(text = tr(lang, msg.messageAr, msg.messageEn), style = MaterialTheme.typography.bodySmall, color = NavyPrimary)
                            Text(text = "${msg.recipient} • ${msg.timestamp}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AwrsSeparatedCard(
    lang: AppLanguage,
    telemetry: FirefighterMissionTelemetry
) {
    val awrs = telemetry.awrs
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, PreliminaryBlue.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("firefighter_awrs_separated_card")
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Layers, contentDescription = null, tint = PreliminaryBlue)
                    Text(
                        text = tr(lang, "بيانات AWRS", "AWRS Data"),
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyPrimary
                    )
                }
                LabelTagChip(
                    text = tr(lang, "منفصلة عن تحليل الخطر الأساسي", "Separated from Core Hazard Analysis"),
                    containerColor = PreliminaryBlueBg,
                    contentColor = PreliminaryBlue
                )
            }

            if (!awrs.available) {
                Text(
                    text = tr(lang, "بيانات AWRS غير متاحة حاليًا.", "AWRS data is currently unavailable."),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            } else {
                Text(
                    text = "${awrs.unitName ?: "AWRS"} — ${tr(lang, awrs.statusTextAr ?: "", awrs.statusTextEn ?: "")}",
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                val summary = tr(lang, awrs.metricsSummaryAr.orEmpty(), awrs.metricsSummaryEn.orEmpty())
                if (summary.isNotBlank()) {
                    Text(text = summary, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Text(
                    text = tr(lang, "المصدر: ${awrs.source ?: "—"} • التحديث: ${awrs.updatedAt ?: "—"}", "Source: ${awrs.source ?: "—"} • Updated: ${awrs.updatedAt ?: "—"}"),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun MissionEventsTimelineCard(
    lang: AppLanguage,
    telemetry: FirefighterMissionTelemetry
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.EventNote, contentDescription = null, tint = NavyPrimary)
                Text(
                    text = tr(lang, "الخط الزمني للأحداث والتنبيهات", "Events & Alerts Timeline"),
                    style = MaterialTheme.typography.titleLarge,
                    color = NavyPrimary
                )
            }

            if (telemetry.events.isEmpty()) {
                Text(
                    text = tr(lang, "لا توجد أحداث مسجلة حاليًا.", "No events recorded currently."),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            } else {
                telemetry.events.forEach { ev ->
                    Surface(
                        color = LightBackground,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr(lang, ev.titleAr, ev.titleEn),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NavyPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                AlertStatusChip(status = ev.status, lang = lang)
                            }
                            Text(
                                text = tr(lang, "المصدر: ${ev.source} • الوقت: ${ev.timestamp}", "Source: ${ev.source} • Time: ${ev.timestamp}"),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}
