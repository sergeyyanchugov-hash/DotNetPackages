package com.example.dotnetpackages.ui.localization

enum class AppLanguage(val code: String, val label: String) {
    RU("ru", "RU"),
    EN("en", "EN")
}

internal expect fun applyResourceLanguage(languageTag: String)
