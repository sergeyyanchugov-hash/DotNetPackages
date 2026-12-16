package com.example.dotnetpackages.ui.export

import androidx.compose.runtime.Composable
import kotlinx.browser.document
import org.w3c.dom.HTMLAnchorElement
import kotlin.io.encoding.Base64

@Composable
internal actual fun rememberFavoritesExport(
    content: () -> String,
    onSuccess: (String) -> Unit,
    onError: () -> Unit
): () -> Unit = {
    runCatching {
        val link = document.createElement("a") as HTMLAnchorElement
        link.download = EXPORT_NAME
        link.href = "data:$EXPORT_TYPE;base64," + Base64.encode(content().encodeToByteArray())
        link.click()
    }.onSuccess { onSuccess(EXPORT_NAME) }.onFailure { onError() }
}
