package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.LocationOff
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.EgyptData
import com.example.localization.AppLanguage
import com.example.localization.tr
import com.example.model.EgyptGovernorate
import com.example.model.OfficialAlert
import com.example.ui.DispacitoUiState
import com.example.ui.components.AlertStatusChip
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CalmOrange
import com.example.ui.theme.LightBackground
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import java.io.File
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiskMapScreen(
    state: DispacitoUiState,
    onLocationPermissionResult: (Boolean) -> Unit,
    onSetLocationSharing: (Boolean) -> Unit,
    onSelectGovernorate: (EgyptGovernorate) -> Unit,
    onSetRadiusKm: (Int) -> Unit,
    onOpenAlertDetail: (OfficialAlert) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val context = LocalContext.current
    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = onLocationPermissionResult
    )

    val isOnline = remember(state.selectedGovernorate, state.mapRadiusKm) {
        isNetworkAvailable(context)
    }
    var searchQuery by remember { mutableStateOf("") }
    var dropdownExpanded by remember { mutableStateOf(false) }

    val filteredGovernorates = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            EgyptGovernorate.entries
        } else {
            val q = searchQuery.trim().lowercase(Locale.ROOT)
            EgyptGovernorate.entries.filter {
                it.nameAr.contains(q) || it.nameEn.lowercase(Locale.ROOT).contains(q)
            }
        }
    }

    val (refLat, refLon) = state.referenceCoordinates()
    val activeAlerts = state.activeAlertsInRange()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LightBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 700.dp)
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = tr(lang, "خريطة المخاطر — مصر", "Risk Map — Egypt"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = NavyPrimary
                )
            }

            // Location Consent & Manual Governorate Selector
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (state.userLocation.sharingEnabled) {
                                    Icons.Outlined.MyLocation
                                } else {
                                    Icons.Outlined.LocationOff
                                },
                                contentDescription = null,
                                tint = NavyPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = tr(lang, "الموقع والمنطقة", "Location & Area"),
                                style = MaterialTheme.typography.titleMedium,
                                color = NavyPrimary
                            )
                        }

                        Text(
                            text = tr(
                                lang,
                                "نطلب إذن الموقع التقريبي فقط لعرض مكانك مقارنة بأقرب تنبيه أو حادث مُعلن في مصر ومساعدتك على الابتعاد عن نطاق الخطر. يمكنك إيقاف مشاركة الموقع أو اختيار المحافظة يدويًا في أي وقت.",
                                "We request approximate location only to display your position relative to declared incidents in Egypt and help you stay clear of risk areas. Sharing is optional and you can select any governorate manually."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        if (state.locationUnavailableNotice) {
                            Text(
                                text = tr(
                                    lang,
                                    "تعذر تحديد موقعك حاليًا. يمكنك اختيار المحافظة والمنطقة يدويًا أدناه.",
                                    "Unable to determine your location right now. You can select your governorate and area manually below."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = CalmOrange
                            )
                        }

                        if (!state.userLocation.permissionGranted) {
                            Button(
                                onClick = {
                                    locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NavyPrimary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("grant_location_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MyLocation,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(tr(lang, "السماح بتحديد الموقع", "Allow Location Access"))
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (state.userLocation.sharingEnabled) {
                                        tr(lang, "مشاركة الموقع: مفعّلة", "Location sharing: On")
                                    } else {
                                        tr(lang, "مشاركة الموقع: متوقفة", "Location sharing: Off")
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NavyPrimary
                                )
                                Switch(
                                    checked = state.userLocation.sharingEnabled,
                                    onCheckedChange = onSetLocationSharing,
                                    colors = SwitchDefaults.colors(
                                        checkedTrackColor = NavyPrimary,
                                        checkedThumbColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("location_sharing_switch")
                                )
                            }
                        }

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = {
                                searchQuery = it
                                dropdownExpanded = true
                            },
                            label = { Text(tr(lang, "ابحث عن محافظة في مصر", "Search Egyptian Governorate")) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = NavyPrimary
                                )
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        ExposedDropdownMenuBox(
                            expanded = dropdownExpanded,
                            onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                        ) {
                            OutlinedTextField(
                                value = tr(
                                    lang,
                                    state.selectedGovernorate.nameAr,
                                    state.selectedGovernorate.nameEn
                                ),
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(tr(lang, "المحافظة المختارة يدويًا", "Selected Governorate")) },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            )

                            ExposedDropdownMenu(
                                expanded = dropdownExpanded,
                                onDismissRequest = { dropdownExpanded = false }
                            ) {
                                filteredGovernorates.forEach { gov ->
                                    DropdownMenuItem(
                                        text = { Text(tr(lang, gov.nameAr, gov.nameEn)) },
                                        onClick = {
                                            dropdownExpanded = false
                                            searchQuery = ""
                                            onSelectGovernorate(gov)
                                        }
                                    )
                                }
                            }
                        }

                        Text(
                            text = tr(lang, "نطاق العرض على الخريطة:", "Map Range:"),
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyPrimary
                        )

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                25 to tr(lang, "25 كم", "25 km"),
                                50 to tr(lang, "50 كم", "50 km"),
                                100 to tr(lang, "100 كم", "100 km"),
                                500 to tr(lang, "كل مصر", "All Egypt")
                            ).forEach { (km, label) ->
                                FilterChip(
                                    selected = state.mapRadiusKm == km,
                                    onClick = { onSetRadiusKm(km) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NavyPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Real OpenStreetMap Interactive View (or clear offline notice)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (!isOnline) {
                            Surface(
                                color = SurfaceMuted,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, BorderHairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CloudOff,
                                        contentDescription = null,
                                        tint = CalmOrange,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = tr(
                                            lang,
                                            "تعذر تحميل خريطة OpenStreetMap لعدم توفر اتصال بالإنترنت حاليًا. يمكنك اختيار المحافظة يدويًا من القائمة أعلاه.",
                                            "Unable to load OpenStreetMap tiles without an active internet connection. You can still select a governorate manually above."
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NavyPrimary
                                    )
                                }
                            }
                        }

                        OsmEgyptMapView(
                            refLat = refLat,
                            refLon = refLon,
                            radiusKm = state.mapRadiusKm,
                            showUserMarker = state.userLocation.permissionGranted &&
                                state.userLocation.sharingEnabled &&
                                state.userLocation.latitude != null &&
                                state.userLocation.longitude != null,
                            userLat = state.userLocation.latitude,
                            userLon = state.userLocation.longitude,
                            alerts = activeAlerts,
                            lang = lang,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(310.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )

                        Text(
                            text = tr(
                                lang,
                                "مزود الخريطة: OpenStreetMap • عدد التنبيهات ضمن النطاق: ${activeAlerts.size}",
                                "Map Provider: OpenStreetMap • Active alerts in range: ${activeAlerts.size}"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )

                        Surface(
                            color = NavyContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Shield,
                                    contentDescription = null,
                                    tint = NavyPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = tr(
                                        lang,
                                        "لا تُعرض مسارات إخلاء إلا إذا أعلنتها جهة مختصة. اتبع تعليمات الجهات المختصة.",
                                        "Evacuation routes are shown only when declared by an official authority. Follow instructions from official authorities."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NavyPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Active alerts list below map with distance, source & update time
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = tr(
                                lang,
                                "التنبيهات والحوادث المتاحة في النطاق",
                                "Available Alerts & Incidents in Range"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = NavyPrimary
                        )

                        if (activeAlerts.isEmpty()) {
                            Text(
                                text = tr(
                                    lang,
                                    "لا توجد تنبيهات نشطة في هذا النطاق حاليًا.",
                                    "No active alerts in this range currently."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        } else {
                            activeAlerts.forEach { alert ->
                                val distKm = EgyptData.distanceKm(refLat, refLon, alert.lat, alert.lon).toInt()
                                Card(
                                    onClick = { onOpenAlertDetail(alert) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = LightBackground),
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
                                            Text(
                                                text = tr(lang, alert.hazardTypeAr, alert.hazardTypeEn),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = NavyPrimary,
                                                modifier = Modifier.weight(1f)
                                            )
                                            AlertStatusChip(status = alert.status, lang = lang)
                                        }
                                        Text(
                                            text = tr(
                                                lang,
                                                "المسافة التقريبية: $distKm كم • المصدر: ${alert.sourceName} • التحديث: ${alert.updatedAt}",
                                                "Approx. distance: $distKm km • Source: ${alert.sourceName} • Updated: ${alert.updatedAt}"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OsmEgyptMapView(
    refLat: Double,
    refLon: Double,
    radiusKm: Int,
    showUserMarker: Boolean,
    userLat: Double?,
    userLon: Double?,
    alerts: List<OfficialAlert>,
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

            val zoom = when {
                radiusKm <= 25 -> 11.5
                radiusKm <= 50 -> 10.2
                radiusKm <= 100 -> 9.0
                else -> 6.2
            }
            val centerPoint = GeoPoint(refLat, refLon)
            mv.controller.setZoom(zoom)
            mv.controller.setCenter(centerPoint)

            // Draw search range circle when not All Egypt
            if (radiusKm < 500) {
                val circle = Polygon(mv).apply {
                    points = Polygon.pointsAsCircle(centerPoint, radiusKm * 1000.0)
                    fillPaint.color = android.graphics.Color.argb(24, 13, 33, 63)
                    outlinePaint.color = android.graphics.Color.rgb(13, 33, 63)
                    outlinePaint.strokeWidth = 3f
                }
                mv.overlays.add(circle)
            }

            if (showUserMarker && userLat != null && userLon != null) {
                val userMarker = Marker(mv).apply {
                    position = GeoPoint(userLat, userLon)
                    title = tr(lang, "موقعك الحالي", "Your Location")
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                mv.overlays.add(userMarker)
            }

            alerts.forEach { alert ->
                val distKm = EgyptData.distanceKm(refLat, refLon, alert.lat, alert.lon).toInt()
                val marker = Marker(mv).apply {
                    position = GeoPoint(alert.lat, alert.lon)
                    title = tr(lang, alert.hazardTypeAr, alert.hazardTypeEn)
                    snippet = tr(
                        lang,
                        "${alert.locationAr} • $distKm كم • ${alert.sourceName}",
                        "${alert.locationEn} • $distKm km • ${alert.sourceName}"
                    )
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                mv.overlays.add(marker)
            }

            mv.invalidate()
        },
        modifier = modifier
    )
}

private fun isNetworkAvailable(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}
