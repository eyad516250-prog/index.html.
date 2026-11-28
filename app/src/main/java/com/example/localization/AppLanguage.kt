package com.example.localization

enum class AppLanguage(val code: String, val displayLabel: String) {
    AR("ar", "العربية"),
    EN("en", "English")
}

fun tr(lang: AppLanguage, ar: String, en: String): String =
    if (lang == AppLanguage.AR) ar else en
