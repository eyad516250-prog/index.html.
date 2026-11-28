package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppLanguage
import com.example.localization.tr
import com.example.model.AlertStatus
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CalmOrange
import com.example.ui.theme.ConfirmedGreen
import com.example.ui.theme.ConfirmedGreenBg
import com.example.ui.theme.EndedSlate
import com.example.ui.theme.EndedSlateBg
import com.example.ui.theme.InvestigatingAmber
import com.example.ui.theme.InvestigatingAmberBg
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PreliminaryBlue
import com.example.ui.theme.PreliminaryBlueBg
import com.example.ui.theme.SurfaceWhite

@Composable
fun DispacitoWordmark(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val fontSize = if (compact) 15.sp else 20.sp
    Text(
        text = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = NavyPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                )
            ) {
                append("DISPACITO ")
            }
            withStyle(
                SpanStyle(
                    color = CalmOrange,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            ) {
                append("RISK RESISTANCE")
            }
        },
        fontSize = fontSize,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun DispacitoTopBar(
    lang: AppLanguage,
    showBack: Boolean,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SurfaceWhite,
        shadowElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (showBack) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = tr(lang, "رجوع", "Back"),
                                tint = NavyPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    DispacitoWordmark(compact = true)
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    onClick = onToggleLanguage,
                    shape = RoundedCornerShape(50),
                    color = NavyContainer,
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("language_toggle_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Translate,
                            contentDescription = tr(lang, "تبديل اللغة", "Switch language"),
                            tint = NavyPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (lang == AppLanguage.AR) "English" else "العربية",
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyPrimary
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BorderHairline)
                    .padding(top = 1.dp)
            )
        }
    }
}

@Composable
fun AlertStatusChip(
    status: AlertStatus,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val (label, bg, fg) = when (status) {
        AlertStatus.CONFIRMED -> Triple(
            tr(lang, "مؤكد", "Confirmed"),
            ConfirmedGreenBg,
            ConfirmedGreen
        )
        AlertStatus.PRELIMINARY -> Triple(
            tr(lang, "أولي", "Preliminary"),
            PreliminaryBlueBg,
            PreliminaryBlue
        )
        AlertStatus.INVESTIGATING -> Triple(
            tr(lang, "قيد التحقق", "Under Investigation"),
            InvestigatingAmberBg,
            InvestigatingAmber
        )
        AlertStatus.ENDED -> Triple(
            tr(lang, "انتهى", "Ended"),
            EndedSlateBg,
            EndedSlate
        )
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(fg)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun LabelTagChip(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}
