package com.example.dotnetpackages

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.runtime.remember
import com.example.dotnetpackages.data.storage.PlatformStorage
import com.example.dotnetpackages.ui.navigation.NuGetAppNavigation

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "DotNet Packages"
    ) {
        NuGetAppNavigation(remember { PlatformStorage() })
    }
}
