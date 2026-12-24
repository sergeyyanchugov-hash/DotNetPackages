package com.example.dotnetpackages.ui.localization

import java.util.Locale

internal actual fun applyResourceLanguage(languageTag: String) {
    Locale.setDefault(Locale.forLanguageTag(languageTag))
}
