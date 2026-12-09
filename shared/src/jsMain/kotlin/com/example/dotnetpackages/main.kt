package com.example.dotnetpackages

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.example.dotnetpackages.ui.navigation.NuGetAppNavigation
import kotlinx.browser.document

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    document.body?.let {
        ComposeViewport(it) {
            NuGetAppNavigation()
        }
    }
}
