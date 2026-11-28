package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.model.NewsItem
import com.example.ui.components.LabelTagChip
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CalmOrange
import com.example.ui.theme.CalmOrangeBorder
import com.example.ui.theme.CalmOrangeContainer
import com.example.ui.theme.LightBackground
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@Composable
fun NewsDetailScreen(
    lang: AppLanguage,
    newsItem: NewsItem?,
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
            if (newsItem == null) {
                item {
                    Surface(
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = tr(lang, "تعذر العثور على تفاصيل الخبر.", "News item details not available."),
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                item {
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
                            LabelTagChip(
                                text = tr(
                                    lang,
                                    "خبر صحفي من مصر — ليس إنذارًا رسميًا",
                                    "Egypt Press Report — Not an Official Alert"
                                ),
                                containerColor = NavyContainer,
                                contentColor = NavyPrimary
                            )

                            Text(
                                text = newsItem.headline,
                                style = MaterialTheme.typography.headlineSmall,
                                color = NavyPrimary
                            )

                            HorizontalDivider(color = BorderHairline)

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = tr(lang, "المصدر: ${newsItem.sourceName}", "Source: ${newsItem.sourceName}"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = tr(
                                        lang,
                                        "المنطقة: ${newsItem.governorateAr}، مصر",
                                        "Area: ${newsItem.governorateEn}, Egypt"
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                Text(
                                    text = tr(
                                        lang,
                                        "تاريخ ووقت النشر: ${newsItem.publishedAt}",
                                        "Published at: ${newsItem.publishedAt}"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }

                            if (newsItem.summary.isNotBlank()) {
                                Surface(
                                    color = LightBackground,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, BorderHairline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = newsItem.summary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }

                            Surface(
                                color = CalmOrangeContainer,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CalmOrangeBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Info,
                                        contentDescription = null,
                                        tint = CalmOrange,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = tr(
                                            lang,
                                            "الأخبار الصحفية لا تُطلق إنذار الهاتف ولا تُستنتج منها تعليمات الإخلاء. تابع التنبيهات الرسمية الصادرة عن الجهات المختصة.",
                                            "News articles never trigger alarms or evacuation orders. Follow verified official alerts from competent authorities."
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NavyPrimary
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    runCatching {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(newsItem.originalUrl))
                                        context.startActivity(intent)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NavyPrimary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("open_original_news_source_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = tr(lang, "فتح رابط الخبر الأصلي", "Open Original Article"),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
