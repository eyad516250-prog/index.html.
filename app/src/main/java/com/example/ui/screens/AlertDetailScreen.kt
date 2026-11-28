package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.localization.tr
import com.example.model.AlertSeverity
import com.example.model.OfficialAlert
import com.example.ui.components.AlertStatusChip
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.LightBackground
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UrgentRed
import com.example.ui.theme.UrgentRedBorder

@Composable
fun AlertDetailScreen(
    lang: AppLanguage,
    alert: OfficialAlert?,
    onOpenRiskMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LightBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (alert == null) {
                item {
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
                            Text(
                                text = tr(lang, "لا توجد تنبيهات نشطة حاليًا", "No active alerts currently"),
                                style = MaterialTheme.typography.titleLarge,
                                color = NavyPrimary
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "تظهر هنا تفاصيل التنبيه الرسمي فور صدور تنبيه نشط من جهة مختصة.",
                                    "Official alert details appear here whenever an active alert is issued by a verified authority."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Button(
                                onClick = onOpenRiskMap,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NavyPrimary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(tr(lang, "فتح الخريطة", "Open Map"))
                            }
                        }
                    }
                }
            } else {
                val isUrgent = alert.severity == AlertSeverity.URGENT
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        border = BorderStroke(1.5.dp, if (isUrgent) UrgentRedBorder else BorderHairline),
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
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Shield,
                                        contentDescription = null,
                                        tint = if (isUrgent) UrgentRed else NavyPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = tr(lang, "تفاصيل التنبيه الرسمي", "Official Alert Details"),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isUrgent) UrgentRed else NavyPrimary
                                    )
                                }
                                AlertStatusChip(status = alert.status, lang = lang)
                            }

                            Text(
                                text = tr(lang, alert.hazardTypeAr, alert.hazardTypeEn),
                                style = MaterialTheme.typography.headlineSmall,
                                color = NavyPrimary
                            )

                            HorizontalDivider(color = BorderHairline)

                            DetailField(
                                label = tr(lang, "الموقع", "Location"),
                                value = tr(lang, "${alert.locationAr}، مصر", "${alert.locationEn}, Egypt")
                            )
                            DetailField(
                                label = tr(lang, "الجهة المُصدرة", "Issuing Authority"),
                                value = tr(lang, alert.issuingAuthorityAr, alert.issuingAuthorityEn)
                            )
                            DetailField(
                                label = tr(lang, "المصدر", "Source"),
                                value = alert.sourceName
                            )
                            DetailField(
                                label = tr(lang, "وقت الإصدار", "Issued At"),
                                value = alert.issuedAt
                            )
                            DetailField(
                                label = tr(lang, "آخر تحديث", "Last Updated"),
                                value = alert.updatedAt
                            )
                            DetailField(
                                label = tr(lang, "سبب الحريق", "Cause"),
                                value = tr(
                                    lang,
                                    alert.causeTextAr.ifBlank { "سبب الحريق قيد التحقق" },
                                    alert.causeTextEn.ifBlank { "Cause under investigation" }
                                )
                            )

                            if (!alert.secondaryRiskNoteAr.isNullOrBlank()) {
                                DetailField(
                                    label = tr(lang, "مخاطر ثانوية مؤكدة", "Confirmed Secondary Hazards"),
                                    value = tr(
                                        lang,
                                        alert.secondaryRiskNoteAr,
                                        alert.secondaryRiskNoteEn ?: alert.secondaryRiskNoteAr
                                    )
                                )
                            }

                            if (!alert.probabilityAssessmentAr.isNullOrBlank()) {
                                DetailField(
                                    label = tr(lang, "تقييم احتمالي", "Probabilistic Assessment"),
                                    value = tr(
                                        lang,
                                        alert.probabilityAssessmentAr,
                                        alert.probabilityAssessmentEn ?: alert.probabilityAssessmentAr
                                    )
                                )
                            }

                            HorizontalDivider(color = BorderHairline)

                            Text(
                                text = tr(
                                    lang,
                                    "التعليمات العملية الصادرة عن الجهة المختصة:",
                                    "Practical Instructions from the Authority:"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = NavyPrimary
                            )

                            val instructions = if (lang == AppLanguage.AR) alert.instructionsAr else alert.instructionsEn
                            instructions.forEach { step ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircleOutline,
                                        contentDescription = null,
                                        tint = NavyPrimary,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(18.dp)
                                    )
                                    Text(
                                        text = step,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }

                            Surface(
                                color = SurfaceMuted,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (!alert.officialEvacRouteAr.isNullOrBlank()) {
                                        tr(
                                            lang,
                                            "مسار الإخلاء المعلن: ${alert.officialEvacRouteAr}",
                                            "Declared Evacuation Route: ${alert.officialEvacRouteEn ?: alert.officialEvacRouteAr}"
                                        )
                                    } else {
                                        tr(
                                            lang,
                                            "مسار الإخلاء: اتبع تعليمات الجهات المختصة.",
                                            "Evacuation Route: Follow instructions from official authorities."
                                        )
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NavyPrimary,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }

                            Button(
                                onClick = onOpenRiskMap,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NavyPrimary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("alert_detail_open_map_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Map,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(tr(lang, "فتح الموقع على الخريطة", "Open Location on Map"))
                            }

                            if (!alert.sourceUrl.isNullOrBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse(alert.sourceUrl))
                                            )
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = null,
                                        tint = NavyPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(tr(lang, "فتح مصدر التنبيه", "Open Alert Source"), color = NavyPrimary)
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
private fun DetailField(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, color = NavyPrimary)
    }
}
