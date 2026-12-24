package com.example.dotnetpackages.ui.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.example.dotnetpackages.data.storage.StringStore
import com.example.dotnetpackages.data.storage.read

enum class AppLanguage(val code: String, val label: String) {
    RU("ru", "RU"),
    EN("en", "EN")
}

internal expect fun applyResourceLanguage(languageTag: String)

@Composable
internal fun rememberAppLanguage(store: StringStore): MutableState<AppLanguage> {
    val language = remember(store) { mutableStateOf(store.read<AppLanguage>("language") ?: AppLanguage.RU) }
    remember(language.value) { applyResourceLanguage(language.value.code) }
    return language
}
