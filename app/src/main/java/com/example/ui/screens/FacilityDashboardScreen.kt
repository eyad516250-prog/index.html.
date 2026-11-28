package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.localization.tr
import com.example.model.FacilityConnectionConfig
import com.example.model.FacilityOverallStatus
import com.example.model.FacilityThresholds
import com.example.ui.FacilityDashboardUiState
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
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UrgentRed
import com.example.ui.theme.UrgentRedBorder
import com.example.ui.theme.UrgentRedContainer

@Composable
fun FacilityDashboardScreen(
    lang: AppLanguage,
    ownerEmail: String,
    uiState: FacilityDashboardUiState,
    onRefresh: () -> Unit,
    onSaveSettings: (FacilityConnectionConfig, FacilityThresholds) -> Boolean,
    onSaveFloorplanUri: (String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSettingsDialog by remember { mutableStateOf(false) }

    if (showSettingsDialog) {
        FacilitySettingsDialog(
            lang = lang,
            currentConfig = uiState.config,
            currentThresholds = uiState.thresholds,
            urlError = uiState.urlValidationError,
            onDismiss = { showSettingsDialog = false },
            onSave = { cfg, th ->
                if (onSaveSettings(cfg, th)) {
                    showSettingsDialog = false
                }
            }
        )
    }

    val telemetry = uiState.telemetry
    val config = uiState.config
    val thresholds = uiState.thresholds

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LightBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Top Owner Header & Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = config.facilityName.ifBlank {
                                tr(lang, "لوحة تحكم المنشأة", "Facility Dashboard")
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = NavyPrimary
                        )
                        Text(
                            text = ownerEmail,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showSettingsDialog = true },
                            modifier = Modifier.testTag("facility_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = tr(lang, "إعدادات المنشأة", "Facility settings"),
                                tint = NavyPrimary
                            )
                        }
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("facility_refresh_button")
                        ) {
                            if (uiState.isRefreshing) {
                                CircularProgressIndicator(
                                    color = NavyPrimary,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = tr(lang, "تحديث البيانات", "Refresh telemetry"),
                                    tint = NavyPrimary
                                )
                            }
                        }
                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("facility_signout_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Logout,
                                contentDescription = tr(lang, "تسجيل الخروج", "Sign out"),
                                tint = NavyPrimary
                            )
                        }
                    }
                }
            }

            // 1. General Status & Facility Map
            item {
                GeneralStatusSection(
                    lang = lang,
                    uiState = uiState,
                    onOpenSettings = { showSettingsDialog = true },
                    onSaveFloorplanUri = onSaveFloorplanUri
                )
            }

            // 2. Sensor Readings & Threshold Comparison + Timeline
            item {
                SensorReadingsSection(
                    lang = lang,
                    telemetry = telemetry,
                    thresholds = thresholds
                )
            }

            // 3. Status Analysis & Potential Impacts
            item {
                AnalysisAndImpactsSection(
                    lang = lang,
                    telemetry = telemetry
                )
            }

            // 4. ESP32-CAM Live Stream
            item {
                Esp32CamCard(
                    lang = lang,
                    config = config,
                    telemetry = telemetry
                )
            }

            // 5. Robot & Charging Card
            item {
                RobotAndChargingCard(
                    lang = lang,
                    telemetry = telemetry
                )
            }

            // 6. Alerts & Event Log
            item {
                FacilityEventsSection(
                    lang = lang,
                    telemetry = telemetry
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun GeneralStatusSection(
    lang: AppLanguage,
    uiState: FacilityDashboardUiState,
    onOpenSettings: () -> Unit,
    onSaveFloorplanUri: (String) -> Unit
) {
    val telemetry = uiState.telemetry
    val (statusLabel, statusBg, statusFg) = statusVisuals(telemetry.overallStatus, lang)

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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = NavyPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = tr(lang, "الحالة العامة", "General Status"),
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyPrimary
                    )
                }
                LabelTagChip(text = statusLabel, containerColor = statusBg, contentColor = statusFg)
            }

            if (!telemetry.activeAlertTitleAr.isNullOrBlank()) {
                val isDanger = telemetry.overallStatus == FacilityOverallStatus.DANGER
                Surface(
                    color = if (isDanger) UrgentRedContainer else CalmOrangeContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (isDanger) UrgentRedBorder else CalmOrangeBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = tr(
                            lang,
                            "أبرز تنبيه نشط: ${telemetry.activeAlertTitleAr}",
                            "Active Alert: ${telemetry.activeAlertTitleEn ?: telemetry.activeAlertTitleAr}"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDanger) UrgentRed else NavyPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MiniStatusChip(
                    label = tr(lang, "اتصال الروبوت", "Robot Link"),
                    value = if (telemetry.robotConnected) tr(lang, "متصل", "Online") else tr(lang, "غير متصل", "Offline"),
                    modifier = Modifier.weight(1f)
                )
                MiniStatusChip(
                    label = tr(lang, "محطات المراقبة", "Monitoring Stations"),
                    value = if (telemetry.isConnected) {
                        "${telemetry.connectedStations} / ${telemetry.totalStations}"
                    } else {
                        tr(lang, "غير متصل", "Offline")
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = tr(
                    lang,
                    "وقت آخر تحديث للبيانات: ${telemetry.lastUpdated ?: "لا توجد بيانات متصلة حاليًا"}",
                    "Last data update: ${telemetry.lastUpdated ?: "No live telemetry connected"}"
                ),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )

            if (uiState.config.telemetryUrl.isBlank()) {
                OutlinedButton(
                    onClick = onOpenSettings,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = null,
                        tint = NavyPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr(lang, "ربط بيانات المنشأة والكاميرا والحدود", "Configure Facility Stream & Thresholds"),
                        color = NavyPrimary
                    )
                }
            }

            HorizontalDivider(color = BorderHairline)

            FacilityMapCard(
                lang = lang,
                config = uiState.config,
                telemetry = telemetry,
                onFloorplanSelected = onSaveFloorplanUri
            )
        }
    }
}

@Composable
private fun SensorReadingsSection(
    lang: AppLanguage,
    telemetry: com.example.model.FacilityTelemetrySnapshot,
    thresholds: FacilityThresholds
) {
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
                    imageVector = Icons.Outlined.Sensors,
                    contentDescription = null,
                    tint = NavyPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = tr(lang, "قراءات الحساسات", "Sensor Readings"),
                    style = MaterialTheme.typography.titleLarge,
                    color = NavyPrimary
                )
            }

            // Temperature & Humidity Card
            Surface(
                color = LightBackground,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                            Icon(
                                imageVector = Icons.Outlined.Thermostat,
                                contentDescription = null,
                                tint = NavyPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = tr(lang, "الحرارة والرطوبة", "Temperature & Humidity"),
                                style = MaterialTheme.typography.titleMedium,
                                color = NavyPrimary
                            )
                        }
                        if (telemetry.temperatureC == null) {
                            LabelTagChip(tr(lang, "غير متصل", "Offline"), SurfaceMuted, TextMuted)
                        } else if (telemetry.isTempHumidityStale) {
                            LabelTagChip(tr(lang, "قراءة قديمة", "Stale"), CalmOrangeContainer, CalmOrange)
                        }
                    }

                    if (telemetry.temperatureC != null || telemetry.humidityPct != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MiniStatusChip(
                                label = tr(lang, "الحرارة (الحد ${thresholds.maxTempC.toInt()}°C)", "Temp (Limit ${thresholds.maxTempC.toInt()}°C)"),
                                value = telemetry.temperatureC?.let { "$it °C" } ?: "—",
                                modifier = Modifier.weight(1f)
                            )
                            MiniStatusChip(
                                label = tr(lang, "الرطوبة (الحد الأدنى ${thresholds.minHumidityPct.toInt()}%)", "Humidity (Min ${thresholds.minHumidityPct.toInt()}%)"),
                                value = telemetry.humidityPct?.let { "$it %" } ?: "—",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Text(
                            text = tr(
                                lang,
                                "المصدر: ${telemetry.tempHumiditySource ?: "—"} • الوقت: ${telemetry.tempHumidityTimestamp ?: "—"}",
                                "Source: ${telemetry.tempHumiditySource ?: "—"} • Time: ${telemetry.tempHumidityTimestamp ?: "—"}"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    } else {
                        Text(
                            text = tr(
                                lang,
                                "لا توجد قراءات حرارة أو رطوبة متصلة حاليًا.",
                                "No temperature or humidity readings connected currently."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Flame Sensor Card
            Surface(
                color = LightBackground,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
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
                            Icon(
                                imageVector = Icons.Outlined.LocalFireDepartment,
                                contentDescription = null,
                                tint = CalmOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = tr(lang, "حالة حساس اللهب", "Flame Sensor Status"),
                                style = MaterialTheme.typography.titleMedium,
                                color = NavyPrimary
                            )
                        }
                        when {
                            telemetry.flameDetected == null -> LabelTagChip(tr(lang, "غير متصل", "Offline"), SurfaceMuted, TextMuted)
                            telemetry.isFlameStale -> LabelTagChip(tr(lang, "قراءة قديمة", "Stale"), CalmOrangeContainer, CalmOrange)
                            telemetry.flameDetected -> LabelTagChip(tr(lang, "رصد لهب", "Flame Detected"), UrgentRedContainer, UrgentRed)
                            else -> LabelTagChip(tr(lang, "طبيعي", "Clear"), ConfirmedGreenBg, ConfirmedGreen)
                        }
                    }
                    if (telemetry.flameDetected != null) {
                        Text(
                            text = tr(
                                lang,
                                "الحساس: ${telemetry.flameSensorName ?: "—"} • الوقت: ${telemetry.flameTimestamp ?: "—"}",
                                "Sensor: ${telemetry.flameSensorName ?: "—"} • Time: ${telemetry.flameTimestamp ?: "—"}"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    } else {
                        Text(
                            text = tr(lang, "حساس اللهب غير متصل حاليًا.", "Flame sensor is currently offline."),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Gas & Air Quality Sensors
            if (telemetry.gasReadings.isEmpty()) {
                Surface(
                    color = LightBackground,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = tr(
                            lang,
                            "حساسات الغازات وجودة الهواء غير متصلة حاليًا.",
                            "Gas and air-quality sensors are currently offline."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                telemetry.gasReadings.forEach { gas ->
                    val ratio = (gas.value / gas.threshold.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
                    val isOver = gas.value >= gas.threshold
                    Surface(
                        color = LightBackground,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (isOver) UrgentRedBorder else BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${gas.sensorName} (${gas.gasLabel})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NavyPrimary
                                )
                                if (gas.isStale) {
                                    LabelTagChip(tr(lang, "قراءة قديمة", "Stale"), CalmOrangeContainer, CalmOrange)
                                } else {
                                    Text(
                                        text = "${gas.value} ${gas.unit}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isOver) UrgentRed else NavyPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            LinearProgressIndicator(
                                progress = { ratio },
                                color = if (isOver) UrgentRed else NavyPrimary,
                                trackColor = SurfaceMuted,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "حد التنبيه: ${gas.threshold} ${gas.unit} • المصدر: ${gas.source} • الوقت: ${gas.timestamp}",
                                    "Alert limit: ${gas.threshold} ${gas.unit} • Source: ${gas.source} • Time: ${gas.timestamp}"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            SensorTimelineChart(lang = lang, points = telemetry.historyPoints)
        }
    }
}

@Composable
private fun AnalysisAndImpactsSection(
    lang: AppLanguage,
    telemetry: com.example.model.FacilityTelemetrySnapshot
) {
    val analysis = telemetry.analysis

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
                    text = tr(lang, "تحليل الحالة والأضرار المحتملة", "Status Analysis & Potential Impacts"),
                    style = MaterialTheme.typography.titleLarge,
                    color = NavyPrimary
                )
            }

            if (analysis == null) {
                Surface(
                    color = SurfaceMuted,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = tr(
                            lang,
                            "لا تتوفر قراءات مقاسة حاليًا لإجراء تحليل الحالة. يُعرض التحليل فقط عند اتصال الحساسات بالمنشأة.",
                            "No measured readings are currently connected for status analysis. Analysis appears only when facility sensors are connected."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                // Measured Reading Basis Box
                Surface(
                    color = NavyContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = tr(lang, "القراءة المقاسة (البيانات الفعلية):", "Measured Reading Basis:"),
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyPrimary
                        )
                        Text(
                            text = tr(lang, analysis.basisDescriptionAr, analysis.basisDescriptionEn),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                // Analysis & Probability Box
                val (riskLabel, riskBg, riskFg) = statusVisuals(analysis.riskLevel, lang)
                Surface(
                    color = CalmOrangeContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CalmOrangeBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr(lang, "التحليل والاحتمالات", "Analysis & Probability"),
                                style = MaterialTheme.typography.titleMedium,
                                color = NavyPrimary
                            )
                            LabelTagChip(riskLabel, riskBg, riskFg)
                        }
                        Text(
                            text = tr(lang, analysis.summaryAr, analysis.summaryEn),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NavyPrimary
                        )
                        Text(
                            text = tr(
                                lang,
                                "سبب التقييم: ${analysis.reasonAr}",
                                "Assessment reason: ${analysis.reasonEn}"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        HorizontalDivider(color = CalmOrangeBorder)

                        Text(
                            text = tr(lang, "الأضرار المحتملة", "Potential Impacts"),
                            style = MaterialTheme.typography.titleMedium,
                            color = NavyPrimary
                        )
                        val impacts = if (lang == AppLanguage.AR) {
                            analysis.potentialImpactsAr
                        } else {
                            analysis.potentialImpactsEn
                        }
                        impacts.forEach { impact ->
                            Text(
                                text = "• $impact",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }

                        Text(
                            text = tr(
                                lang,
                                "وقت تحديث التحليل: ${analysis.updatedAt}",
                                "Analysis updated at: ${analysis.updatedAt}"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FacilityEventsSection(
    lang: AppLanguage,
    telemetry: com.example.model.FacilityTelemetrySnapshot
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = Modifier.fillMaxWidth()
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
                    imageVector = Icons.Outlined.EventNote,
                    contentDescription = null,
                    tint = NavyPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = tr(lang, "التنبيهات وسجل الأحداث", "Alerts & Event Log"),
                    style = MaterialTheme.typography.titleLarge,
                    color = NavyPrimary
                )
            }

            if (telemetry.events.isEmpty()) {
                Surface(
                    color = SurfaceMuted,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = tr(
                            lang,
                            "لا توجد أحداث أو تنبيهات مسجلة من المنشأة حاليًا.",
                            "No facility alerts or events recorded currently."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                telemetry.events.forEach { ev ->
                    Surface(
                        color = LightBackground,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderHairline),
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
                                text = tr(
                                    lang,
                                    "المصدر: ${ev.source} • الوقت: ${ev.timestamp}",
                                    "Source: ${ev.source} • Time: ${ev.timestamp}"
                                ),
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

@Composable
private fun FacilitySettingsDialog(
    lang: AppLanguage,
    currentConfig: FacilityConnectionConfig,
    currentThresholds: FacilityThresholds,
    urlError: Boolean,
    onDismiss: () -> Unit,
    onSave: (FacilityConnectionConfig, FacilityThresholds) -> Unit
) {
    var facilityName by remember { mutableStateOf(currentConfig.facilityName) }
    var telemetryUrl by remember { mutableStateOf(currentConfig.telemetryUrl) }
    var camName by remember { mutableStateOf(currentConfig.esp32CamName) }
    var camUrl by remember { mutableStateOf(currentConfig.esp32CamUrl) }
    var maxTemp by remember { mutableStateOf(currentThresholds.maxTempC.toString()) }
    var minHumidity by remember { mutableStateOf(currentThresholds.minHumidityPct.toString()) }
    var maxGas by remember { mutableStateOf(currentThresholds.maxGasPpm.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = tr(lang, "إعدادات اتصال المنشأة والحدود", "Facility Connection & Thresholds"),
                color = NavyPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = facilityName,
                    onValueChange = { facilityName = it },
                    label = { Text(tr(lang, "اسم المنشأة", "Facility Name")) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = telemetryUrl,
                    onValueChange = { telemetryUrl = it },
                    label = { Text(tr(lang, "رابط بيانات الحساسات (HTTPS/HTTP JSON)", "Telemetry JSON URL (HTTPS/HTTP)")) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = camName,
                    onValueChange = { camName = it },
                    label = { Text(tr(lang, "اسم أو موقع ESP32-CAM", "ESP32-CAM Name / Location")) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = camUrl,
                    onValueChange = { camUrl = it },
                    label = { Text(tr(lang, "رابط بث ESP32-CAM", "ESP32-CAM Stream URL")) },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = maxTemp,
                        onValueChange = { maxTemp = it },
                        label = { Text(tr(lang, "حد الحرارة °C", "Max °C")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxGas,
                        onValueChange = { maxGas = it },
                        label = { Text(tr(lang, "حد الغاز ppm", "Max ppm")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = minHumidity,
                    onValueChange = { minHumidity = it },
                    label = { Text(tr(lang, "الحد الأدنى للرطوبة %", "Min Humidity %")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                if (urlError) {
                    Text(
                        text = tr(
                            lang,
                            "يرجى إدخال روابط تبدأ بـ https:// أو http:// بشكل صحيح.",
                            "Please enter valid URLs starting with https:// or http://."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = UrgentRed
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cfg = currentConfig.copy(
                        facilityName = facilityName,
                        telemetryUrl = telemetryUrl,
                        esp32CamName = camName,
                        esp32CamUrl = camUrl
                    )
                    val th = FacilityThresholds(
                        maxTempC = maxTemp.toDoubleOrNull() ?: currentThresholds.maxTempC,
                        minHumidityPct = minHumidity.toDoubleOrNull() ?: currentThresholds.minHumidityPct,
                        maxGasPpm = maxGas.toDoubleOrNull() ?: currentThresholds.maxGasPpm
                    )
                    onSave(cfg, th)
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
            ) {
                Text(tr(lang, "حفظ", "Save"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr(lang, "إلغاء", "Cancel"), color = NavyPrimary)
            }
        }
    )
}

@Composable
private fun MiniStatusChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = LightBackground,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = NavyPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun statusVisuals(
    status: FacilityOverallStatus,
    lang: AppLanguage
): Triple<String, Color, Color> =
    when (status) {
        FacilityOverallStatus.NORMAL -> Triple(
            tr(lang, "طبيعي", "Normal"),
            ConfirmedGreenBg,
            ConfirmedGreen
        )
        FacilityOverallStatus.WARNING -> Triple(
            tr(lang, "تحذير", "Warning"),
            CalmOrangeContainer,
            CalmOrange
        )
        FacilityOverallStatus.DANGER -> Triple(
            tr(lang, "خطر", "Danger"),
            UrgentRedContainer,
            UrgentRed
        )
        FacilityOverallStatus.OFFLINE -> Triple(
            tr(lang, "غير متصل", "Offline"),
            SurfaceMuted,
            TextMuted
        )
    }
