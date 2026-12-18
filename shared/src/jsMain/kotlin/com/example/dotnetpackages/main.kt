package com.example.dotnetpackages

import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.example.dotnetpackages.data.storage.PlatformStorage
import com.example.dotnetpackages.ui.navigation.BrowserAddress
import com.example.dotnetpackages.ui.navigation.NuGetAppNavigation
import kotlinx.browser.document

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    document.body?.let {
        ComposeViewport(it) {
            NuGetAppNavigation(remember { PlatformStorage() }, BrowserAddress)
        }
    }
}
