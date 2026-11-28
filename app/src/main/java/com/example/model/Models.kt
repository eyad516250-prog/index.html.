package com.example.model

enum class PortalSection {
    CITIZEN,
    COMPANIES,
    FIREFIGHTERS
}

enum class AlertStatus {
    CONFIRMED,
    PRELIMINARY,
    INVESTIGATING,
    ENDED
}

enum class AlertSeverity {
    URGENT,
    ADVISORY
}

enum class EgyptGovernorate(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val lat: Double,
    val lon: Double
) {
    CAIRO("cairo", "القاهرة", "Cairo", 30.0444, 31.2357),
    GIZA("giza", "الجيزة", "Giza", 30.0131, 31.2089),
    ALEXANDRIA("alexandria", "الإسكندرية", "Alexandria", 31.2001, 29.9187),
    QALYUBIA("qalyubia", "القليوبية", "Qalyubia", 30.4660, 31.1848),
    SHARQIA("sharqia", "الشرقية", "Sharqia", 30.5877, 31.5020),
    DAKAHLIA("dakahlia", "الدقهلية", "Dakahlia", 31.0409, 31.3785),
    GHARBIA("gharbia", "الغربية", "Gharbia", 30.7865, 31.0004),
    MONUFIA("monufia", "المنوفية", "Monufia", 30.5503, 31.0106),
    BEHEIRA("beheira", "البحيرة", "Beheira", 31.0379, 30.4726),
    KAFR_EL_SHEIKH("kafr_el_sheikh", "كفر الشيخ", "Kafr El Sheikh", 31.1107, 30.9388),
    DAMIETTA("damietta", "دمياط", "Damietta", 31.4175, 31.8144),
    PORT_SAID("port_said", "بورسعيد", "Port Said", 31.2653, 32.3019),
    ISMAILIA("ismailia", "الإسماعيلية", "Ismailia", 30.5965, 32.2715),
    SUEZ("suez", "السويس", "Suez", 29.9668, 32.5498),
    FAIYUM("faiyum", "الفيوم", "Faiyum", 29.3084, 30.8428),
    BENI_SUEF("beni_suef", "بني سويف", "Beni Suef", 29.0661, 31.0994),
    MINYA("minya", "المنيا", "Minya", 28.1099, 30.7503),
    ASYUT("asyut", "أسيوط", "Asyut", 27.1783, 31.1859),
    SOHAG("sohag", "سوهاج", "Sohag", 26.5569, 31.6948),
    QENA("qena", "قنا", "Qena", 26.1551, 32.7160),
    LUXOR("luxor", "الأقصر", "Luxor", 25.6872, 32.6396),
    ASWAN("aswan", "أسوان", "Aswan", 24.0889, 32.8998),
    RED_SEA("red_sea", "البحر الأحمر", "Red Sea", 27.2579, 33.8116),
    MATROUH("matrouh", "مطروح", "Matrouh", 31.3543, 27.2373),
    NORTH_SINAI("north_sinai", "شمال سيناء", "North Sinai", 31.1321, 33.8033),
    SOUTH_SINAI("south_sinai", "جنوب سيناء", "South Sinai", 28.2416, 33.6199),
    NEW_VALLEY("new_valley", "الوادي الجديد", "New Valley", 25.4514, 30.5463)
}

data class OfficialAlert(
    val id: String,
    val hazardTypeAr: String,
    val hazardTypeEn: String,
    val locationAr: String,
    val locationEn: String,
    val lat: Double,
    val lon: Double,
    val issuedAt: String,
    val updatedAt: String,
    val issuingAuthorityAr: String,
    val issuingAuthorityEn: String,
    val sourceName: String,
    val sourceUrl: String?,
    val status: AlertStatus,
    val severity: AlertSeverity,
    val causeTextAr: String,
    val causeTextEn: String,
    val secondaryRiskNoteAr: String?,
    val secondaryRiskNoteEn: String?,
    val probabilityAssessmentAr: String?,
    val probabilityAssessmentEn: String?,
    val instructionsAr: List<String>,
    val instructionsEn: List<String>,
    val officialEvacRouteAr: String? = null,
    val officialEvacRouteEn: String? = null
)

sealed class AlertsLoadState {
    data object Loading : AlertsLoadState()
    data class Success(
        val alerts: List<OfficialAlert>,
        val lastSuccessAt: String
    ) : AlertsLoadState()
    data class Unavailable(val lastSuccessAt: String?) : AlertsLoadState()
}

data class NewsItem(
    val id: String,
    val headline: String,
    val sourceName: String,
    val publishedAt: String,
    val governorateAr: String,
    val governorateEn: String,
    val originalUrl: String,
    val summary: String
)

sealed class NewsLoadState {
    data object Loading : NewsLoadState()
    data class Success(
        val items: List<NewsItem>,
        val lastSuccessAt: String,
        val feedSourceName: String
    ) : NewsLoadState()
    data class Unavailable(val lastSuccessAt: String?) : NewsLoadState()
}

data class WeatherForecast(
    val sourceName: String,
    val lastUpdated: String,
    val areaLabelAr: String,
    val areaLabelEn: String,
    val todayMaxTempC: Double,
    val todayMinTempC: Double,
    val todayMaxWindKmh: Double,
    val todayMinHumidityPct: Int?,
    val next48hMaxTempC: Double?,
    val next48hMinTempC: Double?,
    val next48hMaxWindKmh: Double?,
    val next48hPrecipProbPct: Int?
)

sealed class WeatherLoadState {
    data object Loading : WeatherLoadState()
    data class Success(val forecast: WeatherForecast) : WeatherLoadState()
    data class Unavailable(val lastSuccessAt: String?) : WeatherLoadState()
}

data class RadioCoverageSource(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val providerAr: String,
    val providerEn: String,
    val url: String,
    val noteAr: String,
    val noteEn: String
)

data class UserLocationState(
    val permissionGranted: Boolean = false,
    val sharingEnabled: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val updatedAt: String? = null
)

data class LockedSectionAuthState(
    val allowlist: Set<String> = emptySet(),
    val signedInEmail: String? = null,
    val accessDeniedMessage: Boolean = false,
    val invalidEmailFormat: Boolean = false
)
