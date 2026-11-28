package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.EgyptData
import com.example.localization.AppLanguage
import com.example.localization.tr
import com.example.model.AlertSeverity
import com.example.model.AlertsLoadState
import com.example.model.EgyptGovernorate
import com.example.model.NewsItem
import com.example.model.NewsLoadState
import com.example.model.OfficialAlert
import com.example.model.WeatherLoadState
import com.example.ui.DispacitoUiState
import com.example.ui.components.AlertStatusChip
import com.example.ui.components.LabelTagChip
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CalmOrange
import com.example.ui.theme.CalmOrangeContainer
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
fun CitizenScreen(
    state: DispacitoUiState,
    onSelectGovernorate: (EgyptGovernorate) -> Unit,
    onAreaTextChange: (String) -> Unit,
    onApplyAreaFilter: () -> Unit,
    onRefreshAlerts: () -> Unit,
    onRefreshNews: () -> Unit,
    onRefreshWeather: () -> Unit,
    onOpenAlertDetail: (OfficialAlert) -> Unit,
    onOpenNewsDetail: (NewsItem) -> Unit,
    onOpenRiskMap: () -> Unit,
    onLocationPermissionResult: (Boolean) -> Unit,
    onNotificationPermissionResult: (Boolean) -> Unit,
    onToggleSoundVibration: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val context = LocalContext.current

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = onLocationPermissionResult
    )

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = onNotificationPermissionResult
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LightBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = tr(lang, "المواطن — مصر", "Citizen — Egypt"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = NavyPrimary
                    )
                    GovernorateAndAreaCard(
                        lang = lang,
                        selectedGovernorate = state.selectedGovernorate,
                        selectedArea = state.selectedArea,
                        locationGranted = state.userLocation.permissionGranted,
                        locationSharing = state.userLocation.sharingEnabled,
                        locationUnavailableNotice = state.locationUnavailableNotice,
                        onSelectGovernorate = onSelectGovernorate,
                        onAreaTextChange = onAreaTextChange,
                        onApplyAreaFilter = onApplyAreaFilter,
                        onRequestLocation = {
                            locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }
                    )
                }
            }

            // 1. Official Alerts
            item {
                OfficialAlertsSection(
                    state = state,
                    onRefreshAlerts = onRefreshAlerts,
                    onOpenAlertDetail = onOpenAlertDetail,
                    onToggleSoundVibration = { wantEnable ->
                        if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !state.notificationPermissionGranted) {
                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onToggleSoundVibration(wantEnable)
                        }
                    }
                )
            }

            // 2. Fire News in Egypt
            item {
                EgyptFireNewsSection(
                    lang = lang,
                    selectedGovernorate = state.selectedGovernorate,
                    newsState = state.newsState,
                    onSelectGovernorate = onSelectGovernorate,
                    onRefreshNews = onRefreshNews,
                    onOpenNewsDetail = onOpenNewsDetail
                )
            }

            // 3. Weather & Safety Tips
            item {
                WeatherPreparednessSection(
                    lang = lang,
                    weatherState = state.weatherState,
                    onRefreshWeather = onRefreshWeather
                )
            }

            // 4. Live Interactive Map
            item {
                MapEntrySection(
                    lang = lang,
                    selectedGovernorate = state.selectedGovernorate,
                    activeAlertCount = state.activeAlertsInRange().size,
                    mapRadiusKm = state.mapRadiusKm,
                    onOpenRiskMap = onOpenRiskMap
                )
            }

            // 5. Radio & Coverage Sources
            item {
                RadioCoverageSection(
                    lang = lang,
                    onOpenUrl = { url ->
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GovernorateAndAreaCard(
    lang: AppLanguage,
    selectedGovernorate: EgyptGovernorate,
    selectedArea: String,
    locationGranted: Boolean,
    locationSharing: Boolean,
    locationUnavailableNotice: Boolean,
    onSelectGovernorate: (EgyptGovernorate) -> Unit,
    onAreaTextChange: (String) -> Unit,
    onApplyAreaFilter: () -> Unit,
    onRequestLocation: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = NavyPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = tr(lang, "موقعك ومنطقتك في مصر", "Your Location & Area in Egypt"),
                        style = MaterialTheme.typography.titleMedium,
                        color = NavyPrimary
                    )
                }

                if (!locationGranted || !locationSharing) {
                    TextButton(
                        onClick = onRequestLocation,
                        modifier = Modifier.testTag("citizen_use_location_button")
                    ) {
                        Text(
                            text = tr(lang, "تحديد موقعي", "Use My Location"),
                            color = CalmOrange
                        )
                    }
                }
            }

            if (locationUnavailableNotice) {
                Text(
                    text = tr(
                        lang,
                        "تعذر تحديد موقعك حاليًا. يمكنك اختيار المحافظة والمنطقة يدويًا أدناه.",
                        "Unable to determine your location right now. You can choose your governorate and area manually below."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = CalmOrange
                )
            }

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = tr(lang, selectedGovernorate.nameAr, selectedGovernorate.nameEn),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(tr(lang, "المحافظة", "Governorate")) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .testTag("governorate_dropdown")
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    EgyptGovernorate.entries.forEach { gov ->
                        DropdownMenuItem(
                            text = { Text(tr(lang, gov.nameAr, gov.nameEn)) },
                            onClick = {
                                expanded = false
                                onSelectGovernorate(gov)
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = selectedArea,
                onValueChange = onAreaTextChange,
                label = { Text(tr(lang, "المنطقة أو الحي (اختياري)", "Area or District (Optional)")) },
                placeholder = { Text(tr(lang, "مثال: مدينة نصر، المعادي...", "e.g., Nasr City, Maadi...")) },
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = onApplyAreaFilter) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = tr(lang, "تصفية حسب المنطقة", "Filter by area"),
                            tint = NavyPrimary
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("area_input_field")
            )
        }
    }
}

@Composable
private fun OfficialAlertsSection(
    state: DispacitoUiState,
    onRefreshAlerts: () -> Unit,
    onOpenAlertDetail: (OfficialAlert) -> Unit,
    onToggleSoundVibration: (Boolean) -> Unit
) {
    val lang = state.language
    val activeInRange = state.activeAlertsInRange()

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
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = NavyPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = tr(lang, "التنبيهات الرسمية", "Official Alerts"),
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyPrimary
                    )
                }
                TextButton(onClick = onRefreshAlerts) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = tr(lang, "تحديث التنبيهات", "Refresh alerts"),
                        tint = NavyPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            when (val alertsState = state.alertsState) {
                is AlertsLoadState.Loading -> {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            color = NavyPrimary,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.5.dp
                        )
                        Text(
                            text = tr(lang, "جارٍ التحقق من التنبيهات الرسمية...", "Checking official alerts..."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
                is AlertsLoadState.Unavailable -> {
                    Surface(
                        color = SurfaceMuted,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = tr(lang, "تعذر تحديث التنبيهات الآن", "Unable to update alerts right now"),
                                style = MaterialTheme.typography.titleMedium,
                                color = NavyPrimary
                            )
                            val lastAt = alertsState.lastSuccessAt
                            Text(
                                text = if (lastAt != null) {
                                    tr(lang, "آخر تحديث متاح: $lastAt", "Last available update: $lastAt")
                                } else {
                                    tr(lang, "لا يتوفر وقت تحديث سابق.", "No previous update available.")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
                is AlertsLoadState.Success -> {
                    if (activeInRange.isEmpty()) {
                        Surface(
                            color = SurfaceMuted,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, BorderHairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = tr(
                                        lang,
                                        "لا توجد تنبيهات نشطة في منطقتك حاليًا",
                                        "No active alerts in your area currently"
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = tr(
                                        lang,
                                        "النطاق: ${state.selectedGovernorate.nameAr} (${state.mapRadiusKm} كم) • آخر تحديث: ${alertsState.lastSuccessAt}",
                                        "Range: ${state.selectedGovernorate.nameEn} (${state.mapRadiusKm} km) • Last updated: ${alertsState.lastSuccessAt}"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    } else {
                        activeInRange.forEach { alert ->
                            val isUrgent = alert.severity == AlertSeverity.URGENT
                            Card(
                                onClick = { onOpenAlertDetail(alert) },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isUrgent) UrgentRedContainer else CalmOrangeContainer
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (isUrgent) UrgentRedBorder else CalmOrange.copy(alpha = 0.4f)
                                ),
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
                                            text = tr(lang, alert.hazardTypeAr, alert.hazardTypeEn),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (isUrgent) UrgentRed else NavyPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        AlertStatusChip(status = alert.status, lang = lang)
                                    }
                                    Text(
                                        text = tr(
                                            lang,
                                            "الموقع: ${alert.locationAr} • الجهة المُصدرة: ${alert.issuingAuthorityAr}",
                                            "Location: ${alert.locationEn} • Authority: ${alert.issuingAuthorityEn}"
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = tr(
                                            lang,
                                            "وقت الإصدار: ${alert.issuedAt} • آخر تحديث: ${alert.updatedAt}",
                                            "Issued: ${alert.issuedAt} • Updated: ${alert.updatedAt}"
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

            HorizontalDivider(color = BorderHairline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsActive,
                        contentDescription = null,
                        tint = NavyPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = tr(
                                lang,
                                "صوت واهتزاز التنبيهات الرسمية العاجلة فقط",
                                "Sound & vibration for official urgent alerts only"
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyPrimary
                        )
                        Text(
                            text = tr(
                                lang,
                                "يُفعّل بعد إذن الإشعارات ولا ينطلق من الأخبار أو التوقعات.",
                                "Active after notification permission; never triggered by news or forecasts."
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
                Switch(
                    checked = state.urgentAlertSoundVibrationEnabled,
                    onCheckedChange = onToggleSoundVibration,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = NavyPrimary,
                        checkedThumbColor = Color.White
                    ),
                    modifier = Modifier.testTag("urgent_sound_vibration_switch")
                )
            }
        }
    }
}

@Composable
private fun EgyptFireNewsSection(
    lang: AppLanguage,
    selectedGovernorate: EgyptGovernorate,
    newsState: NewsLoadState,
    onSelectGovernorate: (EgyptGovernorate) -> Unit,
    onRefreshNews: () -> Unit,
    onOpenNewsDetail: (NewsItem) -> Unit
) {
    val quickGovernorates = remember {
        listOf(
            EgyptGovernorate.CAIRO,
            EgyptGovernorate.GIZA,
            EgyptGovernorate.ALEXANDRIA,
            EgyptGovernorate.QALYUBIA,
            EgyptGovernorate.SHARQIA,
            EgyptGovernorate.DAKAHLIA,
            EgyptGovernorate.GHARBIA,
            EgyptGovernorate.SUEZ,
            EgyptGovernorate.ASYUT,
            EgyptGovernorate.ASWAN
        )
    }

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
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Newspaper,
                        contentDescription = null,
                        tint = NavyPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = tr(lang, "الأخبار في مصر", "Fire News in Egypt"),
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyPrimary
                    )
                }
                TextButton(
                    onClick = onRefreshNews,
                    modifier = Modifier.testTag("refresh_news_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = tr(lang, "تحديث الأخبار", "Refresh news"),
                        tint = NavyPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(tr(lang, "تحديث", "Refresh"), color = NavyPrimary)
                }
            }

            LabelTagChip(
                text = tr(
                    lang,
                    "أخبار صحفية من مصادر مصرية — منفصلة عن التنبيهات الرسمية",
                    "Egyptian Press Reports — Separate from Official Alerts"
                ),
                containerColor = NavyContainer,
                contentColor = NavyPrimary
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickGovernorates.forEach { gov ->
                    FilterChip(
                        selected = selectedGovernorate == gov,
                        onClick = { onSelectGovernorate(gov) },
                        label = {
                            Text(
                                text = tr(lang, gov.nameAr, gov.nameEn),
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            when (newsState) {
                is NewsLoadState.Loading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = NavyPrimary,
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = tr(lang, "جارٍ جلب الأخبار من المصادر المصرية...", "Fetching news from Egyptian sources..."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
                is NewsLoadState.Unavailable -> {
                    Surface(
                        color = SurfaceMuted,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CloudOff,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = tr(lang, "تعذر تحديث الأخبار الآن", "Unable to update news right now"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NavyPrimary
                                )
                            }
                            Text(
                                text = if (newsState.lastSuccessAt != null) {
                                    tr(
                                        lang,
                                        "آخر تحديث ناجح: ${newsState.lastSuccessAt}",
                                        "Last successful update: ${newsState.lastSuccessAt}"
                                    )
                                } else {
                                    tr(
                                        lang,
                                        "لم يتم تسجيل تحديث ناجح سابق.",
                                        "No prior successful update recorded."
                                    )
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
                is NewsLoadState.Success -> {
                    if (newsState.items.isEmpty()) {
                        Surface(
                            color = SurfaceMuted,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, BorderHairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = tr(
                                        lang,
                                        "لا توجد أخبار حرائق قريبة حاليًا",
                                        "No nearby fire news currently"
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = tr(
                                        lang,
                                        "المصدر: ${newsState.feedSourceName} • آخر تحديث: ${newsState.lastSuccessAt}",
                                        "Feed: ${newsState.feedSourceName} • Last updated: ${newsState.lastSuccessAt}"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                    } else {
                        Text(
                            text = tr(
                                lang,
                                "المصدر: ${newsState.feedSourceName} • آخر تحديث: ${newsState.lastSuccessAt}",
                                "Feed: ${newsState.feedSourceName} • Updated: ${newsState.lastSuccessAt}"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            newsState.items.forEach { item ->
                                Card(
                                    onClick = { onOpenNewsDetail(item) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = LightBackground),
                                    border = BorderStroke(1.dp, BorderHairline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = item.headline,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = NavyPrimary
                                        )
                                        Text(
                                            text = tr(
                                                lang,
                                                "المصدر: ${item.sourceName} • المنطقة: ${item.governorateAr}، مصر",
                                                "Source: ${item.sourceName} • Area: ${item.governorateEn}, Egypt"
                                            ),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = tr(
                                                lang,
                                                "تاريخ ووقت النشر: ${item.publishedAt}",
                                                "Published: ${item.publishedAt}"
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
        }
    }
}

@Composable
private fun WeatherPreparednessSection(
    lang: AppLanguage,
    weatherState: WeatherLoadState,
    onRefreshWeather: () -> Unit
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
                        imageVector = Icons.Outlined.WbSunny,
                        contentDescription = null,
                        tint = CalmOrange,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = tr(lang, "الطقس ونصائح السلامة", "Weather & Safety Tips"),
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyPrimary
                    )
                }
                TextButton(onClick = onRefreshWeather) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = tr(lang, "تحديث الطقس", "Refresh weather"),
                        tint = NavyPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            LabelTagChip(
                text = tr(
                    lang,
                    "توقعات جوية لليوم والـ48 ساعة القادمة — ليست حقائق مؤكدة أو تنبيهات رسمية",
                    "Today & 48h Forecast — Not Confirmed Facts or Official Alerts"
                ),
                containerColor = CalmOrangeContainer,
                contentColor = CalmOrange
            )

            when (weatherState) {
                is WeatherLoadState.Loading -> {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            color = CalmOrange,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.5.dp
                        )
                        Text(
                            text = tr(lang, "جارٍ تحديث توقعات الطقس...", "Updating weather forecast..."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
                is WeatherLoadState.Unavailable -> {
                    Surface(
                        color = SurfaceMuted,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = tr(lang, "تعذر تحديث توقعات الطقس الآن", "Unable to update weather forecast now"),
                                style = MaterialTheme.typography.titleMedium,
                                color = NavyPrimary
                            )
                            if (weatherState.lastSuccessAt != null) {
                                Text(
                                    text = tr(
                                        lang,
                                        "آخر تحديث ناجح: ${weatherState.lastSuccessAt}",
                                        "Last successful update: ${weatherState.lastSuccessAt}"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
                is WeatherLoadState.Success -> {
                    val f = weatherState.forecast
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
                            Text(
                                text = tr(lang, "الموقع: ${f.areaLabelAr}", "Location: ${f.areaLabelEn}"),
                                style = MaterialTheme.typography.titleMedium,
                                color = NavyPrimary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                WeatherMetricChip(
                                    label = tr(lang, "اليوم (عظمى / صغرى)", "Today (High / Low)"),
                                    value = "${f.todayMaxTempC.toInt()}° / ${f.todayMinTempC.toInt()}°C",
                                    modifier = Modifier.weight(1f)
                                )
                                WeatherMetricChip(
                                    label = tr(lang, "الـ48 ساعة القادمة", "Next 48 Hours"),
                                    value = if (f.next48hMaxTempC != null && f.next48hMinTempC != null) {
                                        "${f.next48hMaxTempC.toInt()}° / ${f.next48hMinTempC.toInt()}°C"
                                    } else {
                                        "—"
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                WeatherMetricChip(
                                    label = tr(lang, "أقصى رياح (48س)", "Max Wind (48h)"),
                                    value = "${(f.next48hMaxWindKmh ?: f.todayMaxWindKmh).toInt()} km/h",
                                    modifier = Modifier.weight(1f)
                                )
                                WeatherMetricChip(
                                    label = tr(lang, "أدنى رطوبة اليوم", "Today Min Humidity"),
                                    value = f.todayMinHumidityPct?.let { "$it%" } ?: "—",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Text(
                                text = tr(
                                    lang,
                                    "المصدر: ${f.sourceName} • وقت التحديث: ${f.lastUpdated}",
                                    "Source: ${f.sourceName} • Updated: ${f.lastUpdated}"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = BorderHairline)

            Text(
                text = tr(lang, "نصائح قصيرة مرتبطة بالطقس:", "Weather-Linked Safety Tips:"),
                style = MaterialTheme.typography.titleMedium,
                color = NavyPrimary
            )

            val tips = buildWeatherTips(lang, weatherState)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                tips.forEach { tip ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BatteryChargingFull,
                            contentDescription = null,
                            tint = CalmOrange,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(17.dp)
                        )
                        Text(
                            text = tip,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            Surface(
                color = SurfaceMuted,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = tr(
                            lang,
                            "نصائح سلامة عامة — وليست تعليمات رسمية صادرة عن جهة مختصة.",
                            "General safety tips — not official directives issued by an emergency authority."
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

private fun buildWeatherTips(lang: AppLanguage, weatherState: WeatherLoadState): List<String> {
    val forecast = (weatherState as? WeatherLoadState.Success)?.forecast
    val maxTemp = listOfNotNull(forecast?.todayMaxTempC, forecast?.next48hMaxTempC).maxOrNull() ?: 26.0
    val maxWind = listOfNotNull(forecast?.todayMaxWindKmh, forecast?.next48hMaxWindKmh).maxOrNull() ?: 20.0

    val list = mutableListOf<String>()
    if (maxTemp >= 28.0) {
        list.add(
            tr(
                lang,
                "تجنب ترك الأجهزة الإلكترونية والبطاريات المحمولة داخل سيارة ساخنة أو تحت الشمس المباشرة.",
                "Avoid leaving electronics and portable power banks inside a hot car or under direct sunlight."
            )
        )
    } else {
        list.add(
            tr(
                lang,
                "احفظ الأجهزة الإلكترونية والبطاريات المحمولة بعيدًا عن الشمس المباشرة ومصادر الحرارة.",
                "Keep electronics and portable power banks away from direct sunlight and heat sources."
            )
        )
    }

    if (maxWind >= 30.0) {
        list.add(
            tr(
                lang,
                "مع نشاط الرياح المتوقع، تجنب إشعال المخلفات أو النيران المكشوفة في الأماكن المفتوحة.",
                "With higher winds expected, avoid open burning or outdoor flames."
            )
        )
    }

    list.add(
        tr(
            lang,
            "أبقِ مخارج المنزل والممرات خالية من المعوقات واحتفظ بشاحن احتياطي مشحون.",
            "Keep exits and hallways clear and maintain a charged backup power bank."
        )
    )
    return list
}

@Composable
private fun WeatherMetricChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SurfaceWhite,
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

@Composable
private fun MapEntrySection(
    lang: AppLanguage,
    selectedGovernorate: EgyptGovernorate,
    activeAlertCount: Int,
    mapRadiusKm: Int,
    onOpenRiskMap: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = NavyPrimary),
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
                    imageVector = Icons.Outlined.Map,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = tr(lang, "الخريطة", "Risk Map"),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }
            Text(
                text = tr(
                    lang,
                    "التركيز الحالي: ${selectedGovernorate.nameAr} (نطاق ${mapRadiusKm} كم) • التنبيهات المتاحة: $activeAlertCount",
                    "Current focus: ${selectedGovernorate.nameEn} (${mapRadiusKm} km range) • Available alerts: $activeAlertCount"
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.88f)
            )
            Button(
                onClick = onOpenRiskMap,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CalmOrange,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("open_risk_map_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Map,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr(lang, "فتح الخريطة التفاعلية", "Open Interactive Map"),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun RadioCoverageSection(
    lang: AppLanguage,
    onOpenUrl: (String) -> Unit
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
                    imageVector = Icons.Outlined.Radio,
                    contentDescription = null,
                    tint = NavyPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = tr(lang, "الراديو ومصادر التغطية", "Radio & Coverage Sources"),
                    style = MaterialTheme.typography.titleLarge,
                    color = NavyPrimary
                )
            }

            LabelTagChip(
                text = tr(
                    lang,
                    "وسيلة متابعة إضافية — وليست مصدرًا تلقائيًا لإنذارات الطوارئ",
                    "Follow-Up Coverage Only — Not an Automatic Emergency Alert Source"
                ),
                containerColor = NavyContainer,
                contentColor = NavyPrimary
            )

            EgyptData.publicCoverageSources.forEach { station ->
                Surface(
                    onClick = { onOpenUrl(station.url) },
                    shape = RoundedCornerShape(12.dp),
                    color = LightBackground,
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = tr(lang, station.nameAr, station.nameEn),
                                style = MaterialTheme.typography.titleMedium,
                                color = NavyPrimary
                            )
                            Text(
                                text = tr(lang, station.providerAr, station.providerEn),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = tr(lang, station.noteAr, station.noteEn),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = tr(lang, "فتح الرابط", "Open link"),
                            tint = NavyPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
