package com.example.dotnetpackages.ui.export

import androidx.compose.runtime.Composable
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal actual fun rememberFavoritesExport(
    content: () -> String,
    onSuccess: (String) -> Unit,
    onError: () -> Unit
): () -> Unit {
    val resolver = LocalContext.current.contentResolver
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(CreateDocument(EXPORT_TYPE)) { uri ->
        if (uri != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        checkNotNull(resolver.openOutputStream(uri, "wt")).bufferedWriter().use {
                            it.write(content())
                        }
                    }
                }
                if (result.isFailure) onError() else onSuccess(EXPORT_NAME)
            }
        }
    }
    return { runCatching { launcher.launch(EXPORT_NAME) }.onFailure { onError() } }
}
