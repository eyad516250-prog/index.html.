package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.Factory
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.tr
import com.example.model.PortalSection
import com.example.ui.components.DispacitoWordmark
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

@Composable
fun HomeScreen(
    lang: AppLanguage,
    onSelectSection: (PortalSection) -> Unit,
    modifier: Modifier = Modifier
) {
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
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    border = BorderStroke(1.dp, BorderHairline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(155.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_calm_horizon_1795798051338),
                                contentDescription = tr(
                                    lang,
                                    "منظر أفقي هادئ",
                                    "Calm horizon banner"
                                ),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                SurfaceWhite.copy(alpha = 0.88f)
                                            )
                                        )
                                    )
                            )
                        }

                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DispacitoWordmark(compact = false)
                            Text(
                                text = tr(
                                    lang,
                                    "منصة متابعة التنبيهات الرسمية، أخبار الحرائق في مصر، توقعات الطقس والسلامة، وخريطة المخاطر التفاعلية.",
                                    "Track verified official alerts, Egypt fire news, weather safety guidance, and the live interactive risk map."
                                ),
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = tr(lang, "الأقسام الرئيسية", "Main Sections"),
                    style = MaterialTheme.typography.headlineSmall,
                    color = NavyPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            item {
                PortalSectionCard(
                    title = tr(lang, "المواطن", "Citizen"),
                    subtitle = tr(
                        lang,
                        "التنبيهات الرسمية، أخبار الحرائق في مصر، نصائح الطقس والسلامة، الخريطة التفاعلية، والراديو.",
                        "Official alerts, Egypt fire news, weather & safety tips, interactive map, and public radio coverage."
                    ),
                    badgeText = tr(lang, "متاح", "Available"),
                    badgeBg = ConfirmedGreenBg,
                    badgeFg = ConfirmedGreen,
                    icon = Icons.Outlined.PeopleOutline,
                    isLocked = false,
                    accentBorder = CalmOrange.copy(alpha = 0.35f),
                    testTag = "section_citizen_card",
                    lang = lang,
                    onClick = { onSelectSection(PortalSection.CITIZEN) }
                )
            }

            item {
                PortalSectionCard(
                    title = tr(lang, "الشركات والمصانع", "Companies & Factories"),
                    subtitle = tr(
                        lang,
                        "متاح فقط للمستخدمين المصرح لهم عبر البريد الإلكتروني.",
                        "Accessible only to authorized users via email verification."
                    ),
                    badgeText = tr(lang, "مقفل — تسجيل دخول", "Locked — Sign In"),
                    badgeBg = SurfaceMuted,
                    badgeFg = TextMuted,
                    icon = Icons.Outlined.Factory,
                    isLocked = true,
                    accentBorder = BorderHairline,
                    testTag = "section_companies_card",
                    lang = lang,
                    onClick = { onSelectSection(PortalSection.COMPANIES) }
                )
            }

            item {
                PortalSectionCard(
                    title = tr(lang, "رجال الإطفاء", "Firefighters"),
                    subtitle = tr(
                        lang,
                        "متاح فقط للمستخدمين المصرح لهم عبر البريد الإلكتروني.",
                        "Accessible only to authorized users via email verification."
                    ),
                    badgeText = tr(lang, "مقفل — تسجيل دخول", "Locked — Sign In"),
                    badgeBg = SurfaceMuted,
                    badgeFg = TextMuted,
                    icon = Icons.Outlined.LocalFireDepartment,
                    isLocked = true,
                    accentBorder = BorderHairline,
                    testTag = "section_firefighters_card",
                    lang = lang,
                    onClick = { onSelectSection(PortalSection.FIREFIGHTERS) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun PortalSectionCard(
    title: String,
    subtitle: String,
    badgeText: String,
    badgeBg: Color,
    badgeFg: Color,
    icon: ImageVector,
    isLocked: Boolean,
    accentBorder: Color,
    testTag: String,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, accentBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isLocked) 0.dp else 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(if (isLocked) SurfaceMuted else CalmOrangeContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isLocked) TextMuted else CalmOrange,
                    modifier = Modifier.size(26.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyPrimary
                    )
                    if (isLocked) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = tr(lang, "مقفل", "Locked"),
                            tint = TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                LabelTagChip(
                    text = badgeText,
                    containerColor = badgeBg,
                    contentColor = badgeFg
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = tr(lang, "فتح", "Open"),
                tint = if (isLocked) TextMuted else NavyPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
