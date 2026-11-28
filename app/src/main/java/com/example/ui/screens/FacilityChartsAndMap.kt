package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.localization.AppLanguage
import com.example.localization.tr
import com.example.model.FacilityConnectionConfig
import com.example.model.FacilityOverallStatus
import com.example.model.FacilityTelemetrySnapshot
import com.example.model.SensorHistoryPoint
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CalmOrange
import com.example.ui.theme.LightBackground
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File

@Composable
fun FacilityMapCard(
    lang: AppLanguage,
    config: FacilityConnectionConfig,
    telemetry: FacilityTelemetrySnapshot,
    onFloorplanSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showFloorplan by remember { mutableStateOf(config.floorplanUri.isNotBlank()) }
    val context = LocalContext.current
    var floorplanBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                onFloorplanSelected(uri.toString())
                showFloorplan = true
            }
        }
    )

    LaunchedEffect(config.floorplanUri) {
        floorplanBitmap = if (config.floorplanUri.isNotBlank()) {
            withContext(Dispatchers.IO) {
                runCatching {
                    val parsed = Uri.parse(config.floorplanUri)
                    context.contentResolver.openInputStream(parsed)?.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    }
                }.getOrNull()
            }
        } else {
            null
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !showFloorplan,
                onClick = { showFloorplan = false },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Map,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text(tr(lang, "خريطة الموقع", "Site Map")) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = NavyPrimary,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White
                )
            )

            FilterChip(
                selected = showFloorplan,
                onClick = { showFloorplan = true },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text(tr(lang, "مخطط المنشأة", "Facility Floorplan")) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = NavyPrimary,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White
                )
            )
        }

        if (!showFloorplan) {
            FacilityOsmMapView(
                lat = config.facilityLat,
                lon = config.facilityLon,
                facilityName = config.facilityName.ifBlank { tr(lang, "موقع المنشأة", "Facility Site") },
                robotLat = telemetry.robotLat,
                robotLon = telemetry.robotLon,
                robotName = telemetry.robotName ?: tr(lang, "الروبوت", "Robot"),
                robotConnected = telemetry.robotConnected,
                overallStatus = telemetry.overallStatus,
                lang = lang,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceMuted),
                contentAlignment = Alignment.Center
            ) {
                val bmp = floorplanBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = tr(lang, "مخطط المنشأة", "Facility floorplan"),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = tr(
                                lang,
                                "لم يتم تحميل مخطط منشأة بعد.",
                                "No facility floorplan uploaded yet."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Outlined.UploadFile,
                    contentDescription = null,
                    tint = NavyPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr(lang, "اختيار صورة مخطط المنشأة", "Select Facility Floorplan Image"),
                    color = NavyPrimary
                )
            }
        }
    }
}

@Composable
private fun FacilityOsmMapView(
    lat: Double,
    lon: Double,
    facilityName: String,
    robotLat: Double?,
    robotLon: Double?,
    robotName: String,
    robotConnected: Boolean,
    overallStatus: FacilityOverallStatus,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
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
            val center = GeoPoint(lat, lon)
            mv.controller.setZoom(15.5)
            mv.controller.setCenter(center)

            val facilityMarker = Marker(mv).apply {
                position = center
                title = facilityName
                snippet = when (overallStatus) {
                    FacilityOverallStatus.NORMAL -> tr(lang, "الحالة: طبيعي", "Status: Normal")
                    FacilityOverallStatus.WARNING -> tr(lang, "الحالة: تحذير", "Status: Warning")
                    FacilityOverallStatus.DANGER -> tr(lang, "الحالة: خطر", "Status: Danger")
                    FacilityOverallStatus.OFFLINE -> tr(lang, "الحالة: غير متصل", "Status: Offline")
                }
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            mv.overlays.add(facilityMarker)

            if (robotConnected && robotLat != null && robotLon != null) {
                val robotMarker = Marker(mv).apply {
                    position = GeoPoint(robotLat, robotLon)
                    title = robotName
                    snippet = tr(lang, "موقع الروبوت النشط", "Active Robot Position")
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                mv.overlays.add(robotMarker)
            }

            mv.invalidate()
        },
        modifier = modifier
    )
}

@Composable
fun SensorTimelineChart(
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
                text = tr(lang, "السجل الزمني لتغيّر القراءات", "Sensor Reading Timeline"),
                style = MaterialTheme.typography.titleMedium,
                color = NavyPrimary
            )

            if (points.size < 2) {
                Text(
                    text = tr(
                        lang,
                        "لا توجد بيانات زمنية متصلة لعرض الرسم البياني حاليًا.",
                        "No connected time-series readings available for charting currently."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    LegendDot(color = NavyPrimary, label = tr(lang, "الحرارة (°C)", "Temp (°C)"))
                    LegendDot(color = CalmOrange, label = tr(lang, "الغاز (ppm)", "Gas (ppm)"))
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    val tempVals = points.mapNotNull { it.temperatureC?.toFloat() }
                    val gasVals = points.mapNotNull { it.gasValue?.toFloat() }

                    val gridColor = Color(0xFFE2E8F0)
                    for (i in 0..3) {
                        val y = size.height * (i / 3f)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.5f
                        )
                    }

                    if (tempVals.size >= 2) {
                        drawSeries(
                            values = tempVals,
                            lineColor = NavyPrimary,
                            width = size.width,
                            height = size.height
                        )
                    }
                    if (gasVals.size >= 2) {
                        drawSeries(
                            values = gasVals,
                            lineColor = CalmOrange,
                            width = size.width,
                            height = size.height
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = points.first().label,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Text(
                        text = points.last().label,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSeries(
    values: List<Float>,
    lineColor: Color,
    width: Float,
    height: Float
) {
    val minVal = values.minOrNull() ?: 0f
    val maxVal = values.maxOrNull() ?: 1f
    val range = (maxVal - minVal).takeIf { it > 0.01f } ?: 1f
    val stepX = width / (values.size - 1).coerceAtLeast(1)

    val path = Path()
    values.forEachIndexed { idx, value ->
        val x = idx * stepX
        val norm = (value - minVal) / range
        val y = height - (norm * (height * 0.8f) + height * 0.1f)
        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
        drawCircle(color = lineColor, radius = 5f, center = Offset(x, y))
    }
    drawPath(
        path = path,
        color = lineColor,
        style = Stroke(width = 4f, cap = StrokeCap.Round)
    )
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .background(color, RoundedCornerShape(50))
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}
