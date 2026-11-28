package com.example.data

import com.example.model.EgyptGovernorate
import com.example.model.RadioCoverageSource
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object EgyptData {

    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }

    fun nearestGovernorate(lat: Double, lon: Double): EgyptGovernorate {
        return EgyptGovernorate.entries.minByOrNull { gov ->
            distanceKm(lat, lon, gov.lat, gov.lon)
        } ?: EgyptGovernorate.CAIRO
    }

    fun isInsideEgyptBounds(lat: Double, lon: Double): Boolean {
        return lat in 21.8..31.8 && lon in 24.5..37.1
    }

    /**
     * Publicly accessible Egyptian & Arabic news channels and public radio broadcasters.
     * Follow-up coverage only — never an automatic source for emergency alarms.
     */
    val publicCoverageSources = listOf(
        RadioCoverageSource(
            id = "maspero_radio",
            nameAr = "الإذاعة المصرية — الهيئة الوطنية للإعلام",
            nameEn = "Egyptian Radio — National Media Authority",
            providerAr = "البث العام الرسمي المصري (ماسبيرو)",
            providerEn = "Egyptian Public Broadcaster (Maspero)",
            url = "https://www.maspero.eg/",
            noteAr = "محطات الإذاعة العامة المصرية للمتابعة الإخبارية فقط.",
            noteEn = "Egyptian public radio stations for news follow-up only."
        ),
        RadioCoverageSource(
            id = "alqahera_news",
            nameAr = "قناة القاهرة الإخبارية",
            nameEn = "Al Qahera News",
            providerAr = "قناة إخبارية مصرية عامة",
            providerEn = "Egyptian Public News Channel",
            url = "https://www.alqaheranews.net/",
            noteAr = "تغطية إخبارية مباشرة على مدار الساعة للمتابعة فقط.",
            noteEn = "24/7 news channel for informational follow-up only."
        ),
        RadioCoverageSource(
            id = "nile_news",
            nameAr = "قناة النيل للأخبار",
            nameEn = "Nile News TV",
            providerAr = "التليفزيون المصري — قطاع الأخبار",
            providerEn = "Egyptian Television — News Sector",
            url = "https://www.egynews.net/",
            noteAr = "متابعة إخبارية عامة، وليست مصدرًا تلقائيًا للتنبيهات.",
            noteEn = "Public news channel; not an automatic alert trigger."
        ),
        RadioCoverageSource(
            id = "bbc_arabic",
            nameAr = "راديو بي بي سي عربي (البث العام)",
            nameEn = "BBC Arabic Radio (Public Broadcast)",
            providerAr = "خدمة البث العام الدولية",
            providerEn = "Public International Broadcaster",
            url = "https://www.bbc.com/arabic",
            noteAr = "بث إذاعي وتغطية إخبارية عامة إضافية.",
            noteEn = "Supplementary public radio and news coverage."
        )
    )
}
