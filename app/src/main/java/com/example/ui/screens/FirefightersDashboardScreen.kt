package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.localization.tr
import com.example.model.FirefighterConnectionConfig
import com.example.model.FirefighterMissionTelemetry
import com.example.model.FirefighterProfile
import com.example.model.FirefighterRole
import com.example.model.FirefighterThresholds
import com.example.ui.FirefighterAuthUiState
import com.example.ui.FirefighterPortalUiState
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class FirefighterSectionFilter {
    ALL,
    WATCH_AND_ESP,
    ENVIRONMENT_AND_MISSION
}

@Composable
fun FirefightersDashboardScreen(
    lang: AppLanguage,
    authState: FirefighterAuthUiState,
    portalState: FirefighterPortalUiState,
    onSelectFirefighter: (String) -> Unit,
    onSaveProfile: (FirefighterProfile) -> Boolean,
    onSaveProfilePhoto: (String) -> Unit,
    onSaveConnectionAndThresholds: (FirefighterConnectionConfig, FirefighterThresholds) -> Boolean,
    onClearUrlError: () -> Unit,
    onRefresh: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeFilter by remember { mutableStateOf(FirefighterSectionFilter.ALL) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val activeProfile = portalState.activeProfile()
    val canEdit = portalState.canEditSelectedProfile(authState.signedInEmail, authState.isSignedInSupervisor)
    val telemetry = portalState.telemetry

    if (showEditProfileDialog && canEdit) {
        EditFirefighterProfileDialog(
            lang = lang,
            profile = activeProfile,
            onDismiss = { showEditProfileDialog = false },
            onPickPhoto = onSaveProfilePhoto,
            onSave = { updated ->
                if (onSaveProfile(updated)) {
                    showEditProfileDialog = false
                }
            }
        )
    }

    if (showSettingsDialog) {
        FirefighterSettingsDialog(
            lang = lang,
            currentConfig = portalState.config,
            currentThresholds = portalState.thresholds,
            urlError = portalState.urlValidationError,
            onDismiss = {
                onClearUrlError()
                showSettingsDialog = false
            },
            onSave = { cfg, th ->
                if (onSaveConnectionAndThresholds(cfg, th)) {
                    showSettingsDialog = false
                }
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LightBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 740.dp)
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header + Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(lang, "غرفة متابعة رجال الإطفاء", "Firefighters Operations"),
                            style = MaterialTheme.typography.headlineMedium,
                            color = NavyPrimary
                        )
                        Text(
                            text = "${authState.signedInEmail ?: ""} • ${
                                if (authState.isSignedInSupervisor) tr(lang, "مشرف", "Supervisor")
                                else tr(lang, "رجل إطفاء", "Firefighter")
                            }",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showSettingsDialog = true },
                            modifier = Modifier.testTag("firefighter_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = tr(lang, "إعدادات الخادم والحدود", "Server & Threshold Settings"),
                                tint = NavyPrimary
                            )
                        }
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("firefighter_refresh_button")
                        ) {
                            if (portalState.isRefreshing) {
                                CircularProgressIndicator(color = NavyPrimary, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = tr(lang, "تحديث", "Refresh"),
                                    tint = NavyPrimary
                                )
                            }
                        }
                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("firefighter_signout_button")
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

            // Authorized Team Member Switcher (shown if more than 1 authorized member)
            if (authState.allowlist.size > 1) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        authState.allowlist.sorted().forEach { memberEmail ->
                            val memberName = portalState.profilesByEmail[memberEmail]?.name?.takeIf { it.isNotBlank() }
                                ?: memberEmail
                            val selected = portalState.selectedFirefighterEmail.equals(memberEmail, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectFirefighter(memberEmail) },
                                label = { Text(memberName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NavyPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // 1. Most Important Alert Banner (Pinned at Top)
            item {
                PriorityAlertBanner(lang = lang, telemetry = telemetry)
            }

            // 2. Firefighter Profile Card (Pinned at Top)
            item {
                FirefighterProfileCard(
                    lang = lang,
                    profile = activeProfile,
                    telemetry = telemetry,
                    canEdit = canEdit,
                    onEditClick = { showEditProfileDialog = true }
                )
            }

            // Section Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = activeFilter == FirefighterSectionFilter.ALL,
                        onClick = { activeFilter = FirefighterSectionFilter.ALL },
                        label = { Text(tr(lang, "عرض الكل", "All Sections")) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = activeFilter == FirefighterSectionFilter.WATCH_AND_ESP,
                        onClick = { activeFilter = FirefighterSectionFilter.WATCH_AND_ESP },
                        label = { Text(tr(lang, "الساعة و ESP", "Watch & ESP")) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = activeFilter == FirefighterSectionFilter.ENVIRONMENT_AND_MISSION,
                        onClick = { activeFilter = FirefighterSectionFilter.ENVIRONMENT_AND_MISSION },
                        label = { Text(tr(lang, "تحليل البيئة والمهمة", "Environment & Mission")) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            if (activeFilter == FirefighterSectionFilter.ALL || activeFilter == FirefighterSectionFilter.WATCH_AND_ESP) {
                item {
                    WatchReadingsCard(
                        lang = lang,
                        telemetry = telemetry,
                        thresholds = portalState.thresholds
                    )
                }
                item {
                    EspPipelineSectionCard(
                        lang = lang,
                        config = portalState.config,
                        telemetry = telemetry
                    )
                }
            }

            if (activeFilter == FirefighterSectionFilter.ALL || activeFilter == FirefighterSectionFilter.ENVIRONMENT_AND_MISSION) {
                item {
                    EnvironmentAndMissionSection(
                        lang = lang,
                        config = portalState.config,
                        telemetry = telemetry,
                        thresholds = portalState.thresholds
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun PriorityAlertBanner(
    lang: AppLanguage,
    telemetry: FirefighterMissionTelemetry
) {
    val topBreach = telemetry.vitalBreaches.firstOrNull { it.isUrgent } ?: telemetry.vitalBreaches.firstOrNull()
    val flameUrgent = telemetry.flameDetected == true
    val rejected = !telemetry.payloadVerified

    val (bg, border, fg, title, subtitle) = when {
        rejected -> listOf(
            UrgentRedContainer,
            UrgentRedBorder,
            UrgentRed,
            tr(lang, "تحذير أمني: رفض بيانات غير متحققة", "Security Warning: Unverified Payload Rejected"),
            tr(lang, telemetry.verificationFailureAr ?: "", telemetry.verificationFailureEn ?: "")
        )
        topBreach != null -> listOf(
            if (topBreach.isUrgent) UrgentRedContainer else CalmOrangeContainer,
            if (topBreach.isUrgent) UrgentRedBorder else CalmOrangeBorder,
            if (topBreach.isUrgent) UrgentRed else NavyPrimary,
            tr(lang, topBreach.titleAr, topBreach.titleEn),
            "${tr(lang, topBreach.reasonAr, topBreach.reasonEn)} ${topBreach.readingText}"
        )
        flameUrgent -> listOf(
            UrgentRedContainer,
            UrgentRedBorder,
            UrgentRed,
            tr(lang, "أبرز تنبيه: رصد لهب في موقع المهمة", "Top Alert: Active Flame Signal Detected"),
            tr(lang, "الحساس: ${telemetry.flameSensorName ?: "—"} • ${telemetry.flameTimestamp ?: "—"}", "Sensor: ${telemetry.flameSensorName ?: "—"} • ${telemetry.flameTimestamp ?: "—"}")
        )
        telemetry.watch.connected && telemetry.serverConnected -> listOf(
            ConfirmedGreenBg,
            BorderHairline,
            ConfirmedGreen,
            tr(lang, "الحالة العامة: الساعة والخادم متصلان", "Status: Watch & Server Connected"),
            tr(lang, "آخر تحديث للساعة: ${telemetry.watch.lastUpdateAt ?: "—"}", "Last watch update: ${telemetry.watch.lastUpdateAt ?: "—"}")
        )
        else -> listOf(
            SurfaceMuted,
            BorderHairline,
            TextSecondary,
            tr(lang, "أبرز حالة: لا توجد بيانات متصلة حاليًا", "Status: Currently Offline"),
            tr(lang, "لم تصل قراءات فعلية من الساعة أو الخادم بعد.", "No live readings received from watch or server yet.")
        )
    }

    Surface(
        color = bg as Color,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, border as Color),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("firefighter_priority_alert_banner")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.NotificationsActive,
                contentDescription = null,
                tint = fg as Color,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title as String, style = MaterialTheme.typography.titleMedium, color = fg, fontWeight = FontWeight.Bold)
                Text(text = subtitle as String, style = MaterialTheme.typography.bodySmall, color = NavyPrimary)
            }
        }
    }
}

@Composable
private fun FirefighterProfileCard(
    lang: AppLanguage,
    profile: FirefighterProfile,
    telemetry: FirefighterMissionTelemetry,
    canEdit: Boolean,
    onEditClick: () -> Unit
) {
    val context = LocalContext.current
    var avatarBitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(profile.photoUri) {
        avatarBitmap = if (profile.photoUri.isNotBlank()) {
            withContext(Dispatchers.IO) {
                runCatching {
                    val parsed = Uri.parse(profile.photoUri)
                    context.contentResolver.openInputStream(parsed)?.use { BitmapFactory.decodeStream(it) }
                }.getOrNull()
            }
        } else {
            null
        }
    }

    val watchConnected = telemetry.serverConnected && telemetry.payloadVerified && telemetry.watch.connected

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("firefighter_profile_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(NavyContainer),
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = avatarBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = tr(lang, "الصورة الشخصية لرجل الإطفاء", "Firefighter profile photo"),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = tr(lang, "صورة افتراضية", "Default avatar"),
                            tint = NavyPrimary,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = profile.name.ifBlank { tr(lang, "الاسم غير مُدخل بعد", "Name not set yet") },
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyPrimary
                    )
                    Text(
                        text = tr(
                            lang,
                            "الرتبة: ${profile.rank.ifBlank { "—" }} • السن: ${profile.age?.toString() ?: "—"}",
                            "Rank: ${profile.rank.ifBlank { "—" }} • Age: ${profile.age?.toString() ?: "—"}"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = profile.email,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }

            HorizontalDivider(color = BorderHairline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Outlined.Watch, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                    Text(
                        text = tr(
                            lang,
                            "آخر تحديث للساعة: ${telemetry.watch.lastUpdateAt ?: "—"}",
                            "Watch last update: ${telemetry.watch.lastUpdateAt ?: "—"}"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
                LabelTagChip(
                    text = if (watchConnected) tr(lang, "الساعة متصلة", "Watch Connected") else tr(lang, "الساعة غير متصلة", "Watch Offline"),
                    containerColor = if (watchConnected) ConfirmedGreenBg else SurfaceMuted,
                    contentColor = if (watchConnected) ConfirmedGreen else TextMuted
                )
            }

            if (canEdit) {
                OutlinedButton(
                    onClick = onEditClick,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_firefighter_profile_button")
                ) {
                    Icon(Icons.Outlined.Edit, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr(lang, "تعديل بيانات الملف الشخصي", "Edit Profile Details"), color = NavyPrimary)
                }
            } else {
                Text(
                    text = tr(
                        lang,
                        "للعرض فقط — تعديل هذا الملف متاح لصاحب الحساب أو المشرف.",
                        "View only — editing this profile requires account ownership or supervisor permission."
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun EditFirefighterProfileDialog(
    lang: AppLanguage,
    profile: FirefighterProfile,
    onDismiss: () -> Unit,
    onPickPhoto: (String) -> Unit,
    onSave: (FirefighterProfile) -> Unit
) {
    var name by remember { mutableStateOf(profile.name) }
    var ageText by remember { mutableStateOf(profile.age?.toString() ?: "") }
    var rank by remember { mutableStateOf(profile.rank) }
    var watchDeviceId by remember { mutableStateOf(profile.pairedWatchDeviceId) }
    var espNodeId by remember { mutableStateOf(profile.pairedEspNodeId) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) onPickPhoto(uri.toString())
        }
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(lang, "تعديل ملف رجل الإطفاء", "Edit Firefighter Profile"), color = NavyPrimary) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.PhotoCamera, contentDescription = null, tint = NavyPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr(lang, "تغيير الصورة الشخصية", "Choose Profile Photo"), color = NavyPrimary)
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(tr(lang, "الاسم", "Name")) }, singleLine = true)
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { ageText = it },
                    label = { Text(tr(lang, "السن", "Age")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(value = rank, onValueChange = { rank = it }, label = { Text(tr(lang, "الرتبة", "Rank")) }, singleLine = true)
                OutlinedTextField(
                    value = watchDeviceId,
                    onValueChange = { watchDeviceId = it },
                    label = { Text(tr(lang, "معرّف الساعة المقترنة", "Paired Watch Device ID")) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = espNodeId,
                    onValueChange = { espNodeId = it },
                    label = { Text(tr(lang, "معرّف عقدة ESP المقترنة", "Paired ESP Node ID")) },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        profile.copy(
                            name = name,
                            age = ageText.toIntOrNull(),
                            rank = rank,
                            pairedWatchDeviceId = watchDeviceId,
                            pairedEspNodeId = espNodeId
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
            ) {
                Text(tr(lang, "حفظ", "Save"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr(lang, "إلغاء", "Cancel"), color = NavyPrimary) }
        }
    )
}

@Composable
private fun FirefighterSettingsDialog(
    lang: AppLanguage,
    currentConfig: FirefighterConnectionConfig,
    currentThresholds: FirefighterThresholds,
    urlError: Boolean,
    onDismiss: () -> Unit,
    onSave: (FirefighterConnectionConfig, FirefighterThresholds) -> Unit
) {
    var apiUrl by remember { mutableStateOf(currentConfig.serverApiUrl) }
    var authToken by remember { mutableStateOf(currentConfig.authToken) }
    var camName by remember { mutableStateOf(currentConfig.esp32CamName) }
    var camUrl by remember { mutableStateOf(currentConfig.esp32CamUrl) }
    var expectedWatchId by remember { mutableStateOf(currentConfig.expectedWatchDeviceId) }
    var expectedEspId by remember { mutableStateOf(currentConfig.expectedEspDeviceId) }
    var maxHr by remember { mutableStateOf(currentThresholds.maxHeartRateBpm.toString()) }
    var minSpo2 by remember { mutableStateOf(currentThresholds.minSpo2Pct.toString()) }
    var maxWatchTemp by remember { mutableStateOf(currentThresholds.maxWatchTempC.toString()) }
    var maxEnvTemp by remember { mutableStateOf(currentThresholds.maxEnvTempC.toString()) }
    var maxGas by remember { mutableStateOf(currentThresholds.maxGasPpm.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(lang, "إعدادات الخادم و ESP والحدود", "Server, ESP & Threshold Settings"), color = NavyPrimary) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = apiUrl,
                    onValueChange = { apiUrl = it },
                    label = { Text(tr(lang, "رابط الخادم الآمن / API", "Secure Server / API URL")) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = authToken,
                    onValueChange = { authToken = it },
                    label = { Text(tr(lang, "رمز المصادقة Bearer Token (اختياري)", "Auth Bearer Token (optional)")) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = expectedWatchId,
                    onValueChange = { expectedWatchId = it },
                    label = { Text(tr(lang, "معرّف جهاز الساعة المتوقع", "Expected Watch Device ID")) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = expectedEspId,
                    onValueChange = { expectedEspId = it },
                    label = { Text(tr(lang, "معرّف عقدة ESP المتوقعة", "Expected ESP Device ID")) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = camName,
                    onValueChange = { camName = it },
                    label = { Text(tr(lang, "اسم كاميرا ESP32-CAM", "ESP32-CAM Name")) },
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
                        value = maxHr,
                        onValueChange = { maxHr = it },
                        label = { Text(tr(lang, "حد النبض bpm", "Max HR")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minSpo2,
                        onValueChange = { minSpo2 = it },
                        label = { Text(tr(lang, "أدنى SpO₂ %", "Min SpO₂")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = maxWatchTemp,
                        onValueChange = { maxWatchTemp = it },
                        label = { Text(tr(lang, "حرارة الساعة °C", "Watch °C")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxEnvTemp,
                        onValueChange = { maxEnvTemp = it },
                        label = { Text(tr(lang, "حرارة البيئة °C", "Env °C")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = maxGas,
                    onValueChange = { maxGas = it },
                    label = { Text(tr(lang, "حد الغاز ppm", "Max Gas ppm")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                if (urlError) {
                    Text(
                        text = tr(lang, "يرجى إدخال روابط تبدأ بـ https:// أو http:// بشكل صحيح.", "Enter valid https:// or http:// URLs."),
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
                        serverApiUrl = apiUrl,
                        authToken = authToken,
                        esp32CamName = camName,
                        esp32CamUrl = camUrl,
                        expectedWatchDeviceId = expectedWatchId,
                        expectedEspDeviceId = expectedEspId
                    )
                    val th = currentThresholds.copy(
                        maxHeartRateBpm = maxHr.toIntOrNull() ?: currentThresholds.maxHeartRateBpm,
                        minSpo2Pct = minSpo2.toIntOrNull() ?: currentThresholds.minSpo2Pct,
                        maxWatchTempC = maxWatchTemp.toDoubleOrNull() ?: currentThresholds.maxWatchTempC,
                        maxEnvTempC = maxEnvTemp.toDoubleOrNull() ?: currentThresholds.maxEnvTempC,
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
            TextButton(onClick = onDismiss) { Text(tr(lang, "إلغاء", "Cancel"), color = NavyPrimary) }
        }
    )
}
