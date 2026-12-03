package com.example.dotnetpackages.ui.localization

internal actual fun applyResourceLanguage(languageTag: String) {
    js("""
        Object.defineProperty(window.navigator, "languages", {
            configurable: true,
            get: function () { return [languageTag]; }
        })
    """)
}
