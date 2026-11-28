package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.NotificationImportant
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.localization.tr
import com.example.model.FirefighterConnectionConfig
import com.example.model.FirefighterMissionTelemetry
import com.example.model.FirefighterThresholds
import com.example.model.MotionFallStatus
import com.example.model.SensorCalibrationStatus
import com.example.model.WatchMetricReading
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
fun WatchReadingsCard(
    lang: AppLanguage,
    telemetry: FirefighterMissionTelemetry,
    thresholds: FirefighterThresholds,
    modifier: Modifier = Modifier
) {
    val watch = telemetry.watch
    val canShowLiveReadings = telemetry.serverConnected && telemetry.payloadVerified && watch.connected

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = modifier
            .fillMaxWidth()
            .testTag("firefighter_watch_readings_card")
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Watch,
                        contentDescription = null,
                        tint = NavyPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = tr(lang, "قراءات الساعة", "Smartwatch Readings"),
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyPrimary
                    )
                }

                LabelTagChip(
                    text = when {
                        !telemetry.payloadVerified -> tr(lang, "مرفوض أمنيًا", "Rejected")
                        canShowLiveReadings -> tr(lang, "متصل", "Connected")
                        else -> tr(lang, "غير متصل", "Disconnected")
                    },
                    containerColor = when {
                        !telemetry.payloadVerified -> UrgentRedContainer
                        canShowLiveReadings -> ConfirmedGreenBg
                        else -> SurfaceMuted
                    },
                    contentColor = when {
                        !telemetry.payloadVerified -> UrgentRed
                        canShowLiveReadings -> ConfirmedGreen
                        else -> TextMuted
                    }
                )
            }

            // Monitoring vs Medical Diagnosis Notice
            Surface(
                color = NavyContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = tr(
                        lang,
                        "مؤشرات مراقبة ميدانية فقط وفق الحدود المضبوطة، وليست تشخيصًا طبيًا.",
                        "Field monitoring indicators against configured limits only — not a medical diagnosis."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = NavyPrimary,
                    modifier = Modifier.padding(10.dp)
                )
            }

            if (!canShowLiveReadings) {
                Surface(
                    color = SurfaceMuted,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = tr(
                                lang,
                                "الساعة غير متصلة حاليًا أو تعذر الوصول للخادم — البيانات غير متاحة.",
                                "Watch is currently disconnected or server unreachable — data unavailable."
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = NavyPrimary
                        )
                        Text(
                            text = tr(
                                lang,
                                "عند انقطاع الاتصال لا تُعرض أي قراءات سابقة على أنها قراءات حالية.",
                                "When disconnected, no prior reading is shown as current."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                // Vital Threshold Breach Alerts
                telemetry.vitalBreaches.forEach { breach ->
                    Surface(
                        color = if (breach.isUrgent) UrgentRedContainer else CalmOrangeContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (breach.isUrgent) UrgentRedBorder else CalmOrangeBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = tr(lang, breach.titleAr, breach.titleEn),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (breach.isUrgent) UrgentRed else NavyPrimary
                            )
                            Text(
                                text = tr(lang, breach.reasonAr, breach.reasonEn),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            if (breach.readingText.isNotBlank()) {
                                Text(
                                    text = breach.readingText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NavyPrimary
                                )
                            }
                        }
                    }
                }

                // Manual SOS Status
                Surface(
                    color = if (watch.sosActive) UrgentRedContainer else LightBackground,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (watch.sosActive) UrgentRedBorder else BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationImportant,
                            contentDescription = null,
                            tint = if (watch.sosActive) UrgentRed else TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(lang, "تنبيه الاستغاثة اليدوي (SOS)", "Manual SOS Distress"),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (watch.sosActive) UrgentRed else NavyPrimary
                            )
                            Text(
                                text = if (watch.sosActive) {
                                    tr(
                                        lang,
                                        "مُفعّل يدويًا • الوقت: ${watch.sosTriggeredAt ?: "—"} ${watch.sosNote.orEmpty()}",
                                        "Manually activated • Time: ${watch.sosTriggeredAt ?: "—"} ${watch.sosNote.orEmpty()}"
                                    )
                                } else {
                                    tr(lang, "غير مُفعّل", "Not activated")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                // Heart Rate
                WatchMetricTile(
                    lang = lang,
                    icon = Icons.Outlined.FavoriteBorder,
                    title = tr(lang, "معدل ضربات القلب (الحد ${thresholds.maxHeartRateBpm} bpm)", "Heart Rate (Limit ${thresholds.maxHeartRateBpm} bpm)"),
                    reading = watch.heartRate,
                    unavailableText = tr(lang, "غير متاح", "Unavailable"),
                    isAlert = (watch.heartRate?.value ?: 0.0) >= thresholds.maxHeartRateBpm
                )

                // Motion / Fall / Immobility
                MotionStatusTile(lang = lang, telemetry = telemetry, thresholds = thresholds)

                // Watch Temperature (only if supported)
                WatchMetricTile(
                    lang = lang,
                    icon = Icons.Outlined.Thermostat,
                    title = tr(lang, "درجة الحرارة من الساعة (الحد ${thresholds.maxWatchTempC}°C)", "Watch Temperature (Limit ${thresholds.maxWatchTempC}°C)"),
                    reading = watch.temperature,
                    unavailableText = if (watch.temperatureSupported) {
                        tr(lang, "غير متاحة حاليًا", "Currently unavailable")
                    } else {
                        tr(lang, "غير مدعومة على هذا الجهاز", "Not supported on this device")
                    },
                    isAlert = (watch.temperature?.value ?: 0.0) >= thresholds.maxWatchTempC
                )

                // SpO2 Oxygen Level (only if connected sensor supports it)
                WatchMetricTile(
                    lang = lang,
                    icon = Icons.Outlined.Air,
                    title = tr(lang, "مستوى الأكسجين SpO₂ (الحد الأدنى ${thresholds.minSpo2Pct}%)", "Oxygen Level SpO₂ (Min ${thresholds.minSpo2Pct}%)"),
                    reading = watch.oxygenSpo2,
                    unavailableText = if (watch.oxygenSupported) {
                        tr(lang, "قراءة الأكسجين غير متاحة حاليًا", "Oxygen reading unavailable")
                    } else {
                        tr(lang, "لا يوجد حساس أكسجين متصل يدعم هذا القياس", "No connected SpO₂ sensor supports this reading")
                    },
                    isAlert = watch.oxygenSpo2 != null && watch.oxygenSpo2.value <= thresholds.minSpo2Pct
                )

                // Firefighter GPS Location
                Surface(
                    color = LightBackground,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = NavyPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(lang, "موقع رجل الإطفاء (GPS)", "Firefighter Location (GPS)"),
                                style = MaterialTheme.typography.titleMedium,
                                color = NavyPrimary
                            )
                            Text(
                                text = if (watch.gpsLat != null && watch.gpsLon != null) {
                                    "${String.format("%.5f", watch.gpsLat)}, ${String.format("%.5f", watch.gpsLon)} • ${watch.gpsUpdatedAt ?: "—"}"
                                } else {
                                    tr(lang, "خدمة الموقع غير متاحة من الساعة حاليًا.", "GPS location currently unavailable from watch.")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WatchMetricTile(
    lang: AppLanguage,
    icon: ImageVector,
    title: String,
    reading: WatchMetricReading?,
    unavailableText: String,
    isAlert: Boolean
) {
    Surface(
        color = LightBackground,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (isAlert && reading != null && !reading.isStale) UrgentRedBorder else BorderHairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                    Text(text = title, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                }
                if (reading != null) {
                    LabelTagChip(
                        text = when {
                            reading.isStale -> tr(lang, "قراءة قديمة", "Stale")
                            reading.isLive -> tr(lang, "مباشرة", "Live")
                            else -> tr(lang, "مسجلة", "Recorded")
                        },
                        containerColor = when {
                            reading.isStale -> CalmOrangeContainer
                            reading.isLive -> ConfirmedGreenBg
                            else -> PreliminaryBlueBg
                        },
                        contentColor = when {
                            reading.isStale -> CalmOrange
                            reading.isLive -> ConfirmedGreen
                            else -> PreliminaryBlue
                        }
                    )
                }
            }

            if (reading == null) {
                Text(text = unavailableText, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            } else {
                Text(
                    text = "${reading.value} ${reading.unit}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = if (isAlert && !reading.isStale) UrgentRed else NavyPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = tr(
                        lang,
                        "الوقت: ${reading.timestamp} • المصدر: ${reading.source} • الحساس: ${reading.sensorType} • المعايرة: ${calibrationLabel(lang, reading.calibrationStatus)}",
                        "Time: ${reading.timestamp} • Source: ${reading.source} • Sensor: ${reading.sensorType} • Calibration: ${calibrationLabel(lang, reading.calibrationStatus)}"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun MotionStatusTile(
    lang: AppLanguage,
    telemetry: FirefighterMissionTelemetry,
    thresholds: FirefighterThresholds
) {
    val w = telemetry.watch
    val statusText = when (w.motionStatus) {
        MotionFallStatus.ACTIVE_MOVING -> tr(lang, "حركة نشطة", "Active Movement")
        MotionFallStatus.STATIONARY -> tr(lang, "ثبات مؤقت", "Stationary")
        MotionFallStatus.IMMOBILITY_ALERT -> tr(lang, "عدم حركة متواصل", "Prolonged Immobility Alert")
        MotionFallStatus.FALL_DETECTED -> tr(lang, "رصد حالة سقوط", "Fall Detected")
        MotionFallStatus.OFFLINE -> tr(lang, "غير متاح", "Unavailable")
    }
    val isUrgent = w.motionStatus == MotionFallStatus.FALL_DETECTED || w.motionStatus == MotionFallStatus.IMMOBILITY_ALERT

    Surface(
        color = LightBackground,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (isUrgent) UrgentRedBorder else BorderHairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Outlined.DirectionsRun, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                    Text(
                        text = tr(lang, "الحركة وحالة السقوط (حد الثبات ${thresholds.immobilityAlertSec} ث)", "Motion & Fall State (Limit ${thresholds.immobilityAlertSec}s)"),
                        style = MaterialTheme.typography.titleMedium,
                        color = NavyPrimary
                    )
                }
                LabelTagChip(
                    text = if (w.isMotionLive) tr(lang, "مباشرة", "Live") else tr(lang, "مسجلة", "Recorded"),
                    containerColor = if (w.isMotionLive) ConfirmedGreenBg else SurfaceMuted,
                    contentColor = if (w.isMotionLive) ConfirmedGreen else TextMuted
                )
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.titleMedium,
                color = if (isUrgent) UrgentRed else NavyPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = tr(
                    lang,
                    "الوقت: ${w.motionTimestamp ?: "—"} • المصدر: ${w.motionSource ?: "—"} • الحساس: ${w.motionSensorType ?: "—"} • المعايرة: ${calibrationLabel(lang, w.motionCalibration)}",
                    "Time: ${w.motionTimestamp ?: "—"} • Source: ${w.motionSource ?: "—"} • Sensor: ${w.motionSensorType ?: "—"} • Calibration: ${calibrationLabel(lang, w.motionCalibration)}"
                ),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EspPipelineSectionCard(
    lang: AppLanguage,
    config: FirefighterConnectionConfig,
    telemetry: FirefighterMissionTelemetry,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = modifier
            .fillMaxWidth()
            .testTag("firefighter_esp_pipeline_card")
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Memory,
                    contentDescription = null,
                    tint = NavyPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = tr(lang, "ربط ESP وتدفق البيانات الآمن", "ESP Connection & Secure Data Pipeline"),
                    style = MaterialTheme.typography.titleLarge,
                    color = NavyPrimary
                )
            }

            // Explicit pipeline flow: Watch Sensors -> ESP -> Secure Server/API -> Firefighters Portal
            Surface(
                color = LightBackground,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                FlowRow(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PipelineStepBadge(
                        label = tr(lang, "حساسات الساعة", "Watch Sensors"),
                        active = telemetry.watch.connected
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier
                            .size(16.dp)
                            .align(Alignment.CenterVertically)
                    )
                    PipelineStepBadge(
                        label = "ESP",
                        active = telemetry.espDevices.any { it.connected }
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier
                            .size(16.dp)
                            .align(Alignment.CenterVertically)
                    )
                    PipelineStepBadge(
                        label = tr(lang, "خادم آمن / API", "Secure Server / API"),
                        active = telemetry.serverConnected && telemetry.payloadVerified
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier
                            .size(16.dp)
                            .align(Alignment.CenterVertically)
                    )
                    PipelineStepBadge(
                        label = tr(lang, "صفحة رجال الإطفاء", "Firefighters Portal"),
                        active = true
                    )
                }
            }

            if (!telemetry.payloadVerified && !telemetry.verificationFailureAr.isNullOrBlank()) {
                Surface(
                    color = UrgentRedContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, UrgentRedBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Security,
                            contentDescription = null,
                            tint = UrgentRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = tr(
                                lang,
                                telemetry.verificationFailureAr,
                                telemetry.verificationFailureEn ?: telemetry.verificationFailureAr
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = UrgentRed
                        )
                    }
                }
            } else if (telemetry.serverConnected) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        tint = ConfirmedGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = tr(
                            lang,
                            "تم التحقق من هوية الجهاز والحساب • آخر مزامنة: ${telemetry.lastServerSyncAt ?: "—"}",
                            "Device & account identity verified • Last sync: ${telemetry.lastServerSyncAt ?: "—"}"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = ConfirmedGreen
                    )
                }
            } else {
                Text(
                    text = if (config.serverApiUrl.isBlank()) {
                        tr(
                            lang,
                            "لم يتم ربط عنوان الخادم الآمن / واجهة API بعد. اضبط الرابط ومعرّفات الأجهزة من الإعدادات.",
                            "No secure server / API endpoint configured yet. Set endpoint URL and paired device IDs in Settings."
                        )
                    } else {
                        tr(
                            lang,
                            "تعذر الاتصال بالخادم — حالة الأجهزة: غير متصل.",
                            "Server unreachable — device status: Offline."
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            if (telemetry.espDevices.isNotEmpty()) {
                HorizontalDivider(color = BorderHairline)
                telemetry.espDevices.forEach { dev ->
                    Surface(
                        color = LightBackground,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Devices,
                                    contentDescription = null,
                                    tint = NavyPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = "${dev.deviceId} — ${tr(lang, dev.roleLabelAr, dev.roleLabelEn)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = tr(
                                            lang,
                                            "آخر اتصال: ${dev.lastContactAt ?: "—"} • التحقق: ${if (dev.deviceVerified && dev.accountVerified) "مطابق" else "غير مطابق"}",
                                            "Last contact: ${dev.lastContactAt ?: "—"} • Auth: ${if (dev.deviceVerified && dev.accountVerified) "Verified" else "Failed"}"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                    if (!dev.sensorType.isNullOrBlank()) {
                                        Text(
                                            text = tr(
                                                lang,
                                                "الحساس: ${dev.sensorType} • المعايرة: ${calibrationLabel(lang, dev.calibrationStatus)}",
                                                "Sensor: ${dev.sensorType} • Calibration: ${calibrationLabel(lang, dev.calibrationStatus)}"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.size(6.dp))
                            LabelTagChip(
                                text = if (dev.connected) tr(lang, "متصل", "Online") else tr(lang, "غير متصل", "Offline"),
                                containerColor = if (dev.connected) ConfirmedGreenBg else SurfaceMuted,
                                contentColor = if (dev.connected) ConfirmedGreen else TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PipelineStepBadge(label: String, active: Boolean) {
    LabelTagChip(
        text = label,
        containerColor = if (active) ConfirmedGreenBg else SurfaceMuted,
        contentColor = if (active) ConfirmedGreen else TextMuted
    )
}

fun calibrationLabel(lang: AppLanguage, status: SensorCalibrationStatus): String =
    when (status) {
        SensorCalibrationStatus.CALIBRATED -> tr(lang, "معاير", "Calibrated")
        SensorCalibrationStatus.DUE -> tr(lang, "تحتاج معايرة", "Calibration Due")
        SensorCalibrationStatus.UNVERIFIED -> tr(lang, "غير متحقق", "Unverified")
        SensorCalibrationStatus.UNKNOWN -> tr(lang, "غير متاحة", "Not reported")
    }
