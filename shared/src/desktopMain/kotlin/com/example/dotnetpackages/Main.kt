package com.example.dotnetpackages

import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.dotnetpackages.data.storage.PlatformStorage
import com.example.dotnetpackages.ui.localization.rememberAppLanguage
import com.example.dotnetpackages.ui.navigation.NuGetAppNavigation
import dotnetpackages.shared.generated.resources.Res
import dotnetpackages.shared.generated.resources.app_title
import org.jetbrains.compose.resources.stringResource

fun main() = application {
    val store = remember { PlatformStorage() }
    val language = rememberAppLanguage(store)
    Window(
        onCloseRequest = ::exitApplication,
        title = key(language.value) { stringResource(Res.string.app_title) }
    ) {
        NuGetAppNavigation(store, language = language)
    }
}
