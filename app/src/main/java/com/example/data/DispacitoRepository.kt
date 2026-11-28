package com.example.data

import android.util.Xml
import com.example.localization.AppLanguage
import com.example.model.AlertSeverity
import com.example.model.AlertStatus
import com.example.model.AlertsLoadState
import com.example.model.EgyptGovernorate
import com.example.model.NewsItem
import com.example.model.NewsLoadState
import com.example.model.OfficialAlert
import com.example.model.WeatherForecast
import com.example.model.WeatherLoadState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class DispacitoRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    private val trustedEgyptianSitesQuery =
        "(site:youm7.com OR site:almasryalyoum.com OR site:ahram.org.eg OR site:shorouknews.com OR site:masrawy.com OR site:elwatannews.com OR site:elbalad.news OR site:akhbarelyom.com OR site:cairo24.com OR site:dostor.org OR site:egyptindependent.com OR site:dailynewsegypt.com)"

    private fun currentTimeStamp(lang: AppLanguage): String {
        val locale = if (lang == AppLanguage.AR) Locale("ar", "EG") else Locale.ENGLISH
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", locale)
        return fmt.format(Date())
    }

    /**
     * Queries connected public official disaster RSS (GDACS) and filters strictly to Egypt.
     * Never fabricates alerts; returns empty list when no active alerts in Egypt exist.
     */
    suspend fun fetchEgyptOfficialAlerts(
        lang: AppLanguage,
        lastSuccessAt: String?
    ): AlertsLoadState = withContext(Dispatchers.IO) {
        runCatching {
            val xml = executeGet("https://www.gdacs.org/xml/rss.xml")
            val parsed = parseGdacsEgyptAlerts(xml)
            AlertsLoadState.Success(
                alerts = parsed,
                lastSuccessAt = currentTimeStamp(lang)
            )
        }.getOrElse {
            AlertsLoadState.Unavailable(lastSuccessAt = lastSuccessAt)
        }
    }

    /**
     * Queries real fire news strictly from trusted Egyptian news sources inside Egypt,
     * focused on the selected governorate and optional local area/district.
     */
    suspend fun fetchEgyptFireNews(
        lang: AppLanguage,
        governorate: EgyptGovernorate,
        areaFilter: String,
        lastSuccessAt: String?
    ): NewsLoadState = withContext(Dispatchers.IO) {
        val cleanArea = areaFilter.trim()
        val areaPart = if (cleanArea.isNotEmpty()) " $cleanArea" else ""
        val query = if (lang == AppLanguage.AR) {
            "(حريق OR حرائق) (${governorate.nameAr}$areaPart OR مصر) $trustedEgyptianSitesQuery"
        } else {
            "(fire OR wildfire) (${governorate.nameEn}$areaPart OR Egypt) $trustedEgyptianSitesQuery"
        }
        val encodedQuery = URLEncoder.encode(query, "UTF-8")
        val rssUrl = if (lang == AppLanguage.AR) {
            "https://news.google.com/rss/search?q=$encodedQuery&hl=ar&gl=EG&ceid=EG:ar"
        } else {
            "https://news.google.com/rss/search?q=$encodedQuery&hl=en-US&gl=EG&ceid=EG:en"
        }

        val primaryResult = runCatching {
            val xml = executeGet(rssUrl)
            parseEgyptNewsRss(xml, governorate, cleanArea, maxItems = 10, requireFireKeyword = false)
        }

        if (primaryResult.isSuccess) {
            return@withContext NewsLoadState.Success(
                items = primaryResult.getOrDefault(emptyList()),
                lastSuccessAt = currentTimeStamp(lang),
                feedSourceName = if (lang == AppLanguage.AR) "خلاصات الصحف المصرية" else "Egyptian News RSS"
            )
        }

        // Direct trusted Egyptian RSS fallback (Al-Masry Al-Youm)
        val fallbackResult = runCatching {
            val xml = executeGet("https://www.almasryalyoum.com/rss/rssfeeds")
            parseEgyptNewsRss(xml, governorate, cleanArea, maxItems = 10, requireFireKeyword = true)
        }

        if (fallbackResult.isSuccess) {
            return@withContext NewsLoadState.Success(
                items = fallbackResult.getOrDefault(emptyList()),
                lastSuccessAt = currentTimeStamp(lang),
                feedSourceName = "المصري اليوم RSS"
            )
        }

        NewsLoadState.Unavailable(lastSuccessAt = lastSuccessAt)
    }

    /**
     * Fetches real weather forecast for Today and the Next 48 Hours via Open-Meteo.
     */
    suspend fun fetchWeather48h(
        lang: AppLanguage,
        lat: Double,
        lon: Double,
        areaLabelAr: String,
        areaLabelEn: String,
        lastSuccessAt: String?
    ): WeatherLoadState = withContext(Dispatchers.IO) {
        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$lat&longitude=$lon" +
            "&daily=temperature_2m_max,temperature_2m_min,wind_speed_10m_max,precipitation_probability_max" +
            "&hourly=relative_humidity_2m" +
            "&forecast_days=3&timezone=Africa%2FCairo"

        runCatching {
            val body = executeGet(url)
            val json = JSONObject(body)
            val daily = json.getJSONObject("daily")
            val maxTemps = daily.getJSONArray("temperature_2m_max")
            val minTemps = daily.getJSONArray("temperature_2m_min")
            val maxWinds = daily.getJSONArray("wind_speed_10m_max")
            val precipArr = daily.optJSONArray("precipitation_probability_max")

            val hourly = json.optJSONObject("hourly")
            val humidityArr = hourly?.optJSONArray("relative_humidity_2m")
            var todayMinHumidity: Int? = null
            if (humidityArr != null && humidityArr.length() > 0) {
                var minVal = Int.MAX_VALUE
                for (i in 0 until minOf(24, humidityArr.length())) {
                    if (!humidityArr.isNull(i)) {
                        val h = humidityArr.getInt(i)
                        if (h < minVal) minVal = h
                    }
                }
                if (minVal != Int.MAX_VALUE) todayMinHumidity = minVal
            }

            val next48hMaxTemp = listOfNotNull(
                if (maxTemps.length() > 1 && !maxTemps.isNull(1)) maxTemps.getDouble(1) else null,
                if (maxTemps.length() > 2 && !maxTemps.isNull(2)) maxTemps.getDouble(2) else null
            ).maxOrNull()

            val next48hMinTemp = listOfNotNull(
                if (minTemps.length() > 1 && !minTemps.isNull(1)) minTemps.getDouble(1) else null,
                if (minTemps.length() > 2 && !minTemps.isNull(2)) minTemps.getDouble(2) else null
            ).minOrNull()

            val next48hMaxWind = listOfNotNull(
                if (maxWinds.length() > 1 && !maxWinds.isNull(1)) maxWinds.getDouble(1) else null,
                if (maxWinds.length() > 2 && !maxWinds.isNull(2)) maxWinds.getDouble(2) else null
            ).maxOrNull()

            val next48hPrecip = listOfNotNull(
                if (precipArr != null && precipArr.length() > 1 && !precipArr.isNull(1)) precipArr.getInt(1) else null,
                if (precipArr != null && precipArr.length() > 2 && !precipArr.isNull(2)) precipArr.getInt(2) else null
            ).maxOrNull()

            val forecast = WeatherForecast(
                sourceName = "Open-Meteo",
                lastUpdated = currentTimeStamp(lang),
                areaLabelAr = areaLabelAr,
                areaLabelEn = areaLabelEn,
                todayMaxTempC = maxTemps.getDouble(0),
                todayMinTempC = minTemps.getDouble(0),
                todayMaxWindKmh = maxWinds.getDouble(0),
                todayMinHumidityPct = todayMinHumidity,
                next48hMaxTempC = next48hMaxTemp,
                next48hMinTempC = next48hMinTemp,
                next48hMaxWindKmh = next48hMaxWind,
                next48hPrecipProbPct = next48hPrecip
            )
            WeatherLoadState.Success(forecast)
        }.getOrElse {
            WeatherLoadState.Unavailable(lastSuccessAt = lastSuccessAt)
        }
    }

    private fun executeGet(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "DispacitoRiskResistance/1.0")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("HTTP ${response.code}")
            }
            return response.body?.string().orEmpty()
        }
    }

    private fun parseGdacsEgyptAlerts(xmlContent: String): List<OfficialAlert> {
        if (xmlContent.isBlank()) return emptyList()
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xmlContent))

        val alerts = mutableListOf<OfficialAlert>()
        var insideItem = false
        var title = ""
        var link = ""
        var pubDate = ""
        var description = ""
        var country = ""
        var lat: Double? = null
        var lon: Double? = null
        var alertLevel = ""

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name.lowercase(Locale.ROOT)
                    if (tag == "item") {
                        insideItem = true
                        title = ""
                        link = ""
                        pubDate = ""
                        description = ""
                        country = ""
                        lat = null
                        lon = null
                        alertLevel = ""
                    } else if (insideItem) {
                        when (tag) {
                            "title" -> title = safeNextText(parser)
                            "link" -> link = safeNextText(parser)
                            "pubdate" -> pubDate = safeNextText(parser)
                            "description" -> description = stripHtmlTags(safeNextText(parser))
                            "gdacs:country" -> country = safeNextText(parser)
                            "gdacs:alertlevel" -> alertLevel = safeNextText(parser)
                            "geo:lat" -> lat = safeNextText(parser).toDoubleOrNull()
                            "geo:long" -> lon = safeNextText(parser).toDoubleOrNull()
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name.equals("item", ignoreCase = true) && insideItem) {
                        insideItem = false
                        val inEgyptByCountry = country.contains("Egypt", ignoreCase = true) ||
                            title.contains("Egypt", ignoreCase = true)
                        val inEgyptByCoords = lat != null && lon != null &&
                            EgyptData.isInsideEgyptBounds(lat, lon)

                        if ((inEgyptByCountry || inEgyptByCoords) && title.isNotBlank()) {
                            val resolvedLat = lat ?: EgyptGovernorate.CAIRO.lat
                            val resolvedLon = lon ?: EgyptGovernorate.CAIRO.lon
                            val nearestGov = EgyptData.nearestGovernorate(resolvedLat, resolvedLon)
                            val severity = if (alertLevel.equals("Red", ignoreCase = true)) {
                                AlertSeverity.URGENT
                            } else {
                                AlertSeverity.ADVISORY
                            }
                            alerts.add(
                                OfficialAlert(
                                    id = "gdacs_${title.hashCode()}",
                                    hazardTypeAr = title,
                                    hazardTypeEn = title,
                                    locationAr = nearestGov.nameAr,
                                    locationEn = nearestGov.nameEn,
                                    lat = resolvedLat,
                                    lon = resolvedLon,
                                    issuedAt = pubDate.ifBlank { "—" },
                                    updatedAt = pubDate.ifBlank { "—" },
                                    issuingAuthorityAr = "نظام الرصد العالمي GDACS",
                                    issuingAuthorityEn = "GDACS Global Disaster Alert System",
                                    sourceName = "GDACS",
                                    sourceUrl = link.takeIf { it.startsWith("http") },
                                    status = AlertStatus.CONFIRMED,
                                    severity = severity,
                                    causeTextAr = "سبب الحريق قيد التحقق",
                                    causeTextEn = "Cause under investigation",
                                    secondaryRiskNoteAr = null,
                                    secondaryRiskNoteEn = null,
                                    probabilityAssessmentAr = null,
                                    probabilityAssessmentEn = null,
                                    instructionsAr = listOf(
                                        description.ifBlank { "اتبع التعليمات الصادرة عن الجهات المختصة." }
                                    ),
                                    instructionsEn = listOf(
                                        description.ifBlank { "Follow guidance issued by local authorities." }
                                    )
                                )
                            )
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        return alerts
    }

    private fun parseEgyptNewsRss(
        xmlContent: String,
        governorate: EgyptGovernorate,
        areaFilter: String,
        maxItems: Int,
        requireFireKeyword: Boolean
    ): List<NewsItem> {
        if (xmlContent.isBlank()) return emptyList()
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xmlContent))

        val rawItems = mutableListOf<Pair<Long, NewsItem>>()
        var insideItem = false
        var title = ""
        var link = ""
        var pubDate = ""
        var source = ""
        var description = ""

        val nowMs = System.currentTimeMillis()
        val thirtyDaysMs = 30L * 24 * 60 * 60 * 1000

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name.lowercase(Locale.ROOT)
                    if (tag == "item") {
                        insideItem = true
                        title = ""
                        link = ""
                        pubDate = ""
                        source = ""
                        description = ""
                    } else if (insideItem) {
                        when (tag) {
                            "title" -> title = safeNextText(parser)
                            "link" -> link = safeNextText(parser)
                            "pubdate" -> pubDate = safeNextText(parser)
                            "source" -> source = safeNextText(parser)
                            "description" -> description = stripHtmlTags(safeNextText(parser))
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name.equals("item", ignoreCase = true) && insideItem) {
                        insideItem = false
                        val cleanTitle = stripTrailingPublisher(title)
                        val resolvedSource = source.ifBlank {
                            extractTrailingPublisher(title) ?: "مصدر إخباري مصري"
                        }
                        val combinedText = "$cleanTitle $description"
                        val hasFireKeyword = !requireFireKeyword ||
                            combinedText.contains("حريق") ||
                            combinedText.contains("حرائق") ||
                            combinedText.contains("fire", ignoreCase = true)

                        val pubTimestampMs = parseRssDateMillis(pubDate)
                        val isRecent = pubTimestampMs == null || (nowMs - pubTimestampMs) <= thirtyDaysMs

                        val regionLabelAr = if (areaFilter.isNotEmpty()) {
                            "${governorate.nameAr} — $areaFilter"
                        } else {
                            governorate.nameAr
                        }
                        val regionLabelEn = if (areaFilter.isNotEmpty()) {
                            "${governorate.nameEn} — $areaFilter"
                        } else {
                            governorate.nameEn
                        }

                        if (cleanTitle.isNotBlank() && link.startsWith("http") && hasFireKeyword && isRecent) {
                            rawItems.add(
                                (pubTimestampMs ?: 0L) to NewsItem(
                                    id = "${rawItems.size}_${cleanTitle.hashCode()}",
                                    headline = cleanTitle,
                                    sourceName = resolvedSource,
                                    publishedAt = pubDate.ifBlank { "—" },
                                    governorateAr = regionLabelAr,
                                    governorateEn = regionLabelEn,
                                    originalUrl = link,
                                    summary = description.take(260)
                                )
                            )
                        }
                    }
                }
            }
            eventType = parser.next()
        }

        return rawItems
            .sortedByDescending { it.first }
            .take(maxItems)
            .map { it.second }
    }

    private fun parseRssDateMillis(pubDate: String): Long? {
        if (pubDate.isBlank()) return null
        val formats = listOf(
            "EEE, dd MMM yyyy HH:mm:ss Z",
            "EEE, dd MMM yyyy HH:mm:ss z",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        )
        for (pattern in formats) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.ENGLISH).parse(pubDate)?.time
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }

    private fun safeNextText(parser: XmlPullParser): String =
        runCatching { parser.nextText().trim() }.getOrDefault("")

    private fun stripHtmlTags(html: String): String {
        return html.replace(Regex("<[^>]*>"), " ")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun stripTrailingPublisher(rawTitle: String): String {
        val idx = rawTitle.lastIndexOf(" - ")
        return if (idx > 12) rawTitle.substring(0, idx).trim() else rawTitle.trim()
    }

    private fun extractTrailingPublisher(rawTitle: String): String? {
        val idx = rawTitle.lastIndexOf(" - ")
        return if (idx > 12 && idx + 3 < rawTitle.length) {
            rawTitle.substring(idx + 3).trim()
        } else {
            null
        }
    }
}
