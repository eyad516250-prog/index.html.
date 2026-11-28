package com.example.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.PrecisionManufacturing
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.VideocamOff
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.localization.AppLanguage
import com.example.localization.tr
import com.example.model.FacilityConnectionConfig
import com.example.model.FacilityTelemetrySnapshot
import com.example.model.RobotPowerState
import com.example.ui.components.LabelTagChip
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CalmOrange
import com.example.ui.theme.CalmOrangeContainer
import com.example.ui.theme.ConfirmedGreen
import com.example.ui.theme.ConfirmedGreenBg
import com.example.ui.theme.LightBackground
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UrgentRed
import com.example.ui.theme.UrgentRedContainer

@Composable
fun Esp32CamCard(
    lang: AppLanguage,
    config: FacilityConnectionConfig,
    telemetry: FacilityTelemetrySnapshot,
    modifier: Modifier = Modifier
) {
    var expandedFullscreen by remember { mutableStateOf(false) }
    val camName = config.esp32CamName.ifBlank { tr(lang, "كاميرا ESP32-CAM", "ESP32-CAM Unit") }
    val isLive = telemetry.camStreamActive && config.esp32CamUrl.isNotBlank()

    if (expandedFullscreen && isLive) {
        Dialog(
            onDismissRequest = { expandedFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                color = Color.Black,
                modifier = Modifier.fillMaxSize()
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    SafeStreamWebView(
                        url = config.esp32CamUrl,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        color = Color.Black.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(18.dp)
                    ) {
                        IconButton(onClick = { expandedFullscreen = false }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = tr(lang, "إغلاق التكبير", "Close fullscreen"),
                                tint = Color.White
                            )
                        }
                    }
                    Surface(
                        color = Color.Black.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "$camName • ${telemetry.camLastFrameAt ?: ""}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = modifier.fillMaxWidth()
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
                        imageVector = if (isLive) Icons.Outlined.Videocam else Icons.Outlined.VideocamOff,
                        contentDescription = null,
                        tint = NavyPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = camName,
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyPrimary
                    )
                }

                LabelTagChip(
                    text = if (isLive) tr(lang, "متصل — مباشر", "Connected — Live")
                    else tr(lang, "غير متصل", "Offline"),
                    containerColor = if (isLive) ConfirmedGreenBg else SurfaceMuted,
                    contentColor = if (isLive) ConfirmedGreen else TextMuted
                )
            }

            if (isLive) {
                SafeStreamWebView(
                    url = config.esp32CamUrl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(14.dp))
                )

                Text(
                    text = tr(
                        lang,
                        "وقت آخر صورة وصلت: ${telemetry.camLastFrameAt ?: "—"}",
                        "Last frame received: ${telemetry.camLastFrameAt ?: "—"}"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )

                OutlinedButton(
                    onClick = { expandedFullscreen = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("expand_esp32_cam_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Fullscreen,
                        contentDescription = null,
                        tint = NavyPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(tr(lang, "تكبير الفيديو", "Expand Video"), color = NavyPrimary)
                }
            } else {
                // Never show an old cached frame as live when stream stops
                Surface(
                    color = SurfaceMuted,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VideocamOff,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = tr(lang, "البث غير متاح حاليًا", "Stream currently unavailable"),
                            style = MaterialTheme.typography.titleMedium,
                            color = NavyPrimary
                        )
                        Text(
                            text = tr(
                                lang,
                                "لا يتم عرض أي صورة قديمة عند انقطاع البث المباشر.",
                                "No cached frame is shown when live streaming is offline."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SafeStreamWebView(
    url: String,
    modifier: Modifier = Modifier
) {
    val sanitizedUrl = remember(url) {
        val trimmed = url.trim()
        val parsed = runCatching { android.net.Uri.parse(trimmed) }.getOrNull()
        val scheme = parsed?.scheme?.lowercase(java.util.Locale.ROOT)
        if ((scheme == "https" || scheme == "http") && !parsed.host.isNullOrBlank()) trimmed else null
    }

    if (sanitizedUrl == null) return

    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val scheme = request?.url?.scheme?.lowercase(java.util.Locale.ROOT)
                        return scheme != "https" && scheme != "http"
                    }
                }
                settings.javaScriptEnabled = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                @Suppress("DEPRECATION")
                settings.allowFileAccessFromFileURLs = false
                @Suppress("DEPRECATION")
                settings.allowUniversalAccessFromFileURLs = false
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                loadUrl(sanitizedUrl)
            }
        },
        update = { wv ->
            if (wv.url != sanitizedUrl) {
                wv.loadUrl(sanitizedUrl)
            }
        },
        modifier = modifier
    )
}

@Composable
fun RobotAndChargingCard(
    lang: AppLanguage,
    telemetry: FacilityTelemetrySnapshot,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = modifier.fillMaxWidth()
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
                        imageVector = Icons.Outlined.PrecisionManufacturing,
                        contentDescription = null,
                        tint = NavyPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = tr(lang, "الروبوت والشحن", "Robot & Charging"),
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyPrimary
                    )
                }

                LabelTagChip(
                    text = if (telemetry.robotConnected) {
                        tr(lang, "متصل", "Connected")
                    } else {
                        tr(lang, "غير متصل", "Offline")
                    },
                    containerColor = if (telemetry.robotConnected) ConfirmedGreenBg else SurfaceMuted,
                    contentColor = if (telemetry.robotConnected) ConfirmedGreen else TextMuted
                )
            }

            if (!telemetry.robotConnected && telemetry.batteryPct == null) {
                Surface(
                    color = SurfaceMuted,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = tr(
                            lang,
                            "الروبوت غير متصل حاليًا. ستظهر نسبة البطارية وحالة الطاقة وسجل الشحن فور وصول بيانات فعلية من وحدة التحكم.",
                            "Robot is currently offline. Battery percentage, power status, and charging logs will appear once live telemetry is received."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                Text(
                    text = tr(
                        lang,
                        "الروبوت: ${telemetry.robotName ?: "—"} • الموقع: ${telemetry.robotLocationAr ?: "—"}",
                        "Robot: ${telemetry.robotName ?: "—"} • Location: ${telemetry.robotLocationEn ?: "—"}"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyPrimary
                )

                val pct = telemetry.batteryPct
                if (pct != null) {
                    val (powerText, powerBg, powerFg) = when (telemetry.powerState) {
                        RobotPowerState.OPERATING -> Triple(
                            tr(lang, "يعمل", "Operating"),
                            ConfirmedGreenBg,
                            ConfirmedGreen
                        )
                        RobotPowerState.CHARGING -> Triple(
                            tr(lang, "يشحن", "Charging"),
                            CalmOrangeContainer,
                            CalmOrange
                        )
                        RobotPowerState.NEEDS_CHARGING -> Triple(
                            tr(lang, "يحتاج إلى الشحن", "Needs Charging"),
                            UrgentRedContainer,
                            UrgentRed
                        )
                        RobotPowerState.UNKNOWN -> Triple(
                            tr(lang, "غير محدد", "Unknown"),
                            SurfaceMuted,
                            TextMuted
                        )
                    }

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
                                imageVector = Icons.Outlined.BatteryChargingFull,
                                contentDescription = null,
                                tint = powerFg,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.headlineSmall,
                                color = NavyPrimary
                            )
                        }
                        LabelTagChip(text = powerText, containerColor = powerBg, contentColor = powerFg)
                    }

                    LinearProgressIndicator(
                        progress = { (pct.coerceIn(0, 100)) / 100f },
                        color = powerFg,
                        trackColor = SurfaceMuted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }

                Text(
                    text = tr(
                        lang,
                        "آخر تحديث للبطارية: ${telemetry.batteryUpdatedAt ?: "—"}",
                        "Last battery update: ${telemetry.batteryUpdatedAt ?: "—"}"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )

                // Show remaining operating time ONLY when provided by actual telemetry
                val remMin = telemetry.remainingOperatingMinutes
                if (remMin != null) {
                    Text(
                        text = tr(
                            lang,
                            "مدة التشغيل المتبقية: $remMin دقيقة",
                            "Remaining operating time: $remMin min"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NavyPrimary
                    )
                }

                if (telemetry.chargingLog.isNotEmpty()) {
                    HorizontalDivider(color = BorderHairline)
                    Text(
                        text = tr(lang, "سجل الشحن واستهلاك الطاقة:", "Charging & Power Log:"),
                        style = MaterialTheme.typography.titleMedium,
                        color = NavyPrimary
                    )
                    telemetry.chargingLog.forEach { entry ->
                        Surface(
                            color = LightBackground,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderHairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tr(lang, entry.descriptionAr, entry.descriptionEn),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = entry.timestamp,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                                Text(
                                    text = "${entry.batteryPct}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NavyPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
