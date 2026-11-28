package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.localization.AppLanguage
import com.example.localization.tr
import com.example.model.AirQualityZonePoint
import com.example.model.FirefighterMissionTelemetry
import com.example.model.FirefighterThresholds
import com.example.model.SensorHistoryPoint
import com.example.model.ThermalZonePoint
import com.example.ui.components.LabelTagChip
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CalmOrange
import com.example.ui.theme.ConfirmedGreen
import com.example.ui.theme.ConfirmedGreenBg
import com.example.ui.theme.LightBackground
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PreliminaryBlue
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UrgentRed
import com.example.ui.theme.UrgentRedBorder
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File

@Composable
fun ThermalHeatMapCard(
    lang: AppLanguage,
    zones: List<ThermalZonePoint>,
    modifier: Modifier = Modifier
) {
    Surface(
        color = LightBackground,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = modifier
            .fillMaxWidth()
            .testTag("firefighter_thermal_heatmap")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Outlined.Thermostat, contentDescription = null, tint = CalmOrange, modifier = Modifier.size(18.dp))
                Text(
                    text = tr(lang, "خريطة الحرارة من قراءات درجة الحرارة", "Thermal Heat Map"),
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyPrimary
                )
            }

            if (zones.isEmpty()) {
                Text(
                    text = tr(lang, "البيانات غير كافية للتقييم — لا توجد قراءات مناطق حرارية متصلة.", "Insufficient data — no connected thermal zone readings."),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                ) {
                    val count = zones.size
                    val cols = count.coerceAtMost(4)
                    val rows = (count + cols - 1) / cols
                    val gap = 10f
                    val cellW = (size.width - gap * (cols - 1)) / cols
                    val cellH = (size.height - gap * (rows - 1)) / rows

                    zones.forEachIndexed { idx, z ->
                        val r = idx / cols
                        val c = idx % cols
                        val ratio = (z.temperatureC / z.thresholdC.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1.3f)
                        val color = when {
                            ratio >= 1.0f -> UrgentRed.copy(alpha = 0.85f)
                            ratio >= 0.75f -> CalmOrange.copy(alpha = 0.80f)
                            else -> ConfirmedGreen.copy(alpha = 0.68f)
                        }
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(c * (cellW + gap), r * (cellH + gap)),
                            size = Size(cellW, cellH),
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                    }
                }

                zones.forEach { z ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(lang, z.zoneNameAr, z.zoneNameEn),
                                style = MaterialTheme.typography.bodySmall,
                                color = NavyPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${z.sensorType} • ${calibrationLabel(lang, z.calibrationStatus)} • ${z.timestamp}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        Text(
                            text = "${z.temperatureC} ${z.unit}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (z.temperatureC >= z.thresholdC) UrgentRed else NavyPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AirQualityPollutionMapCard(
    lang: AppLanguage,
    zones: List<AirQualityZonePoint>,
    modifier: Modifier = Modifier
) {
    Surface(
        color = LightBackground,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = modifier
            .fillMaxWidth()
            .testTag("firefighter_air_quality_map")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Outlined.Air, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                Text(
                    text = tr(lang, "خريطة جودة الهواء والتلوث (الغازات)", "Air Quality & Gas Pollution Map"),
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyPrimary
                )
            }

            if (zones.isEmpty()) {
                Text(
                    text = tr(lang, "البيانات غير كافية للتقييم — لا توجد قراءات حساسات غازات متصلة.", "Insufficient data — no connected gas sensor readings."),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            } else {
                zones.forEach { z ->
                    val ratio = (z.value / z.threshold.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
                    val isOver = z.value >= z.threshold
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (isOver) UrgentRedBorder else BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${tr(lang, z.zoneNameAr, z.zoneNameEn)} • ${z.gasLabel}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NavyPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${z.value} ${z.unit}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isOver) UrgentRed else NavyPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { ratio },
                                color = if (isOver) UrgentRed else CalmOrange,
                                trackColor = SurfaceMuted,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "حد التنبيه: ${z.threshold} ${z.unit} • ${z.sensorType} • المعايرة: ${calibrationLabel(lang, z.calibrationStatus)} • ${z.timestamp}",
                                    "Limit: ${z.threshold} ${z.unit} • ${z.sensorType} • Calibration: ${calibrationLabel(lang, z.calibrationStatus)} • ${z.timestamp}"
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
fun FirefighterEnvTimelineChart(
    lang: AppLanguage,
    points: List<SensorHistoryPoint>,
    modifier: Modifier = Modifier
) {
    Surface(
        color = LightBackground,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = tr(lang, "تغيّر الحرارة والرطوبة والغازات بمرور الوقت", "Temperature, Humidity & Gas Trends Over Time"),
                style = MaterialTheme.typography.titleMedium,
                color = NavyPrimary
            )

            if (points.size < 2) {
                Text(
                    text = tr(lang, "لا توجد سلسلة زمنية متصلة لعرض الرسم البياني حاليًا.", "No connected time-series points available currently."),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ChartLegendItem(color = NavyPrimary, label = tr(lang, "الحرارة", "Temp"))
                    ChartLegendItem(color = PreliminaryBlue, label = tr(lang, "الرطوبة", "Humidity"))
                    ChartLegendItem(color = CalmOrange, label = tr(lang, "الغازات", "Gas"))
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                ) {
                    val tempVals = points.mapNotNull { it.temperatureC?.toFloat() }
                    val humVals = points.mapNotNull { it.humidityPct?.toFloat() }
                    val gasVals = points.mapNotNull { it.gasValue?.toFloat() }

                    val grid = Color(0xFFE2E8F0)
                    for (i in 0..3) {
                        val y = size.height * (i / 3f)
                        drawLine(grid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5f)
                    }

                    if (tempVals.size >= 2) drawEnvLine(tempVals, NavyPrimary, size.width, size.height)
                    if (humVals.size >= 2) drawEnvLine(humVals, PreliminaryBlue, size.width, size.height)
                    if (gasVals.size >= 2) drawEnvLine(gasVals, CalmOrange, size.width, size.height)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(points.first().label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text(points.last().label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawEnvLine(
    values: List<Float>,
    color: Color,
    width: Float,
    height: Float
) {
    val minVal = values.minOrNull() ?: 0f
    val maxVal = values.maxOrNull() ?: 1f
    val range = (maxVal - minVal).takeIf { it > 0.01f } ?: 1f
    val stepX = width / (values.size - 1).coerceAtLeast(1)
    val path = Path()
    values.forEachIndexed { idx, v ->
        val x = idx * stepX
        val y = height - (((v - minVal) / range) * (height * 0.8f) + height * 0.1f)
        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
        drawCircle(color = color, radius = 4.5f, center = Offset(x, y))
    }
    drawPath(path = path, color = color, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
}

@Composable
private fun ChartLegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(modifier = Modifier.size(9.dp).background(color, RoundedCornerShape(50)))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
fun FirefighterMissionMapCard(
    lang: AppLanguage,
    telemetry: FirefighterMissionTelemetry,
    thresholds: FirefighterThresholds,
    modifier: Modifier = Modifier
) {
    val hasWatchGps = telemetry.watch.connected && telemetry.watch.gpsLat != null && telemetry.watch.gpsLon != null
    val hasIncidentGps = telemetry.incidentLat != null && telemetry.incidentLon != null
    val hasRobotGps = telemetry.robotConnected && telemetry.robotLat != null && telemetry.robotLon != null
    val hasStations = telemetry.monitoringStations.isNotEmpty()
    val hasAnyCoord = hasWatchGps || hasIncidentGps || hasRobotGps || hasStations

    Surface(
        color = LightBackground,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Outlined.Map, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                Text(
                    text = tr(lang, "خريطة الحادث والروبوت ومحطات المراقبة", "Mission, Robot & Monitoring Stations Map"),
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyPrimary
                )
            }

            if (!hasAnyCoord) {
                Text(
                    text = tr(
                        lang,
                        "لا تتوفر إحداثيات GPS متصلة للحادث أو رجل الإطفاء أو الروبوت أو محطات المراقبة حاليًا.",
                        "No live GPS coordinates available for incident, firefighter, robot, or monitoring stations currently."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            } else {
                val centerLat = telemetry.incidentLat ?: telemetry.watch.gpsLat ?: telemetry.robotLat
                    ?: telemetry.monitoringStations.first().lat
                val centerLon = telemetry.incidentLon ?: telemetry.watch.gpsLon ?: telemetry.robotLon
                    ?: telemetry.monitoringStations.first().lon

                val context = LocalContext.current
                val mapView = remember {
                    Configuration.getInstance().apply {
                        userAgentValue = context.packageName
                        osmdroidBasePath = File(context.cacheDir, "osmdroid")
                        osmdroidTileCache = File(context.cacheDir, "osmdroid/tiles")
                    }
                    MapView(context).apply {
                        setTileSource(TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)
                    }
                }

                DisposableEffect(Unit) {
                    mapView.onResume()
                    onDispose {
                        mapView.onPause()
                        mapView.onDetach()
                    }
                }

                AndroidView(
                    factory = { mapView },
                    update = { mv ->
                        mv.overlays.clear()
                        mv.controller.setZoom(15.0)
                        mv.controller.setCenter(GeoPoint(centerLat, centerLon))

                        if (hasIncidentGps) {
                            mv.overlays.add(
                                Marker(mv).apply {
                                    position = GeoPoint(telemetry.incidentLat!!, telemetry.incidentLon!!)
                                    title = tr(lang, telemetry.incidentLabelAr ?: "موقع الحادث", telemetry.incidentLabelEn ?: "Incident Site")
                                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                }
                            )
                        }
                        if (hasWatchGps) {
                            mv.overlays.add(
                                Marker(mv).apply {
                                    position = GeoPoint(telemetry.watch.gpsLat!!, telemetry.watch.gpsLon!!)
                                    title = tr(lang, "رجل الإطفاء", "Firefighter")
                                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                }
                            )
                        }
                        if (hasRobotGps) {
                            mv.overlays.add(
                                Marker(mv).apply {
                                    position = GeoPoint(telemetry.robotLat!!, telemetry.robotLon!!)
                                    title = telemetry.robotName ?: tr(lang, "الروبوت", "Robot")
                                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                }
                            )
                        }
                        telemetry.monitoringStations.forEach { st ->
                            mv.overlays.add(
                                Marker(mv).apply {
                                    position = GeoPoint(st.lat, st.lon)
                                    title = tr(lang, st.nameAr, st.nameEn)
                                    snippet = if (st.connected) tr(lang, "متصل", "Online") else tr(lang, "غير متصل", "Offline")
                                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                }
                            )
                        }
                        mv.invalidate()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }

            if (telemetry.monitoringStations.isNotEmpty()) {
                telemetry.monitoringStations.forEach { st ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${tr(lang, st.nameAr, st.nameEn)} • ${st.lastContactAt ?: "—"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = NavyPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        LabelTagChip(
                            text = if (st.connected) tr(lang, "متصلة", "Online") else tr(lang, "غير متصلة", "Offline"),
                            containerColor = if (st.connected) ConfirmedGreenBg else SurfaceMuted,
                            contentColor = if (st.connected) ConfirmedGreen else TextMuted
                        )
                    }
                }
            }

            // Readings vs configured environmental threshold comparison
            if (telemetry.envTempC != null || telemetry.envHumidityPct != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = tr(lang, "حرارة الموقع (حد ${thresholds.maxEnvTempC}°C)", "Site Temp (Limit ${thresholds.maxEnvTempC}°C)"),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            Text(
                                text = telemetry.envTempC?.let { "$it °C" } ?: "—",
                                style = MaterialTheme.typography.titleMedium,
                                color = if ((telemetry.envTempC ?: 0.0) >= thresholds.maxEnvTempC) UrgentRed else NavyPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = tr(lang, "الرطوبة (حد أدنى ${thresholds.minEnvHumidityPct}%)", "Humidity (Min ${thresholds.minEnvHumidityPct}%)"),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            Text(
                                text = telemetry.envHumidityPct?.let { "$it %" } ?: "—",
                                style = MaterialTheme.typography.titleMedium,
                                color = NavyPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
