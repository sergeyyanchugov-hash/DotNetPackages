package com.example.dotnetpackages.ui.export

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import dotnetpackages.shared.generated.resources.Res
import dotnetpackages.shared.generated.resources.export_json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource
import java.awt.FileDialog
import java.awt.Frame

@Composable
internal actual fun rememberFavoritesExport(
    content: () -> String,
    onSuccess: (String) -> Unit,
    onError: () -> Unit
): () -> Unit {
    val scope = rememberCoroutineScope()
    val title = stringResource(Res.string.export_json)
    return {
        scope.launch {
            val result = runCatching {
                val dialog = FileDialog(null as Frame?, title, FileDialog.SAVE)
                try {
                    dialog.file = EXPORT_NAME
                    dialog.isVisible = true
                    dialog.files.firstOrNull()
                } finally {
                    dialog.dispose()
                }
            }
            if (result.isFailure) onError()
            val file = result.getOrNull() ?: return@launch
            val saved = withContext(Dispatchers.IO) {
                runCatching { file.writeText(content()) }
            }
            if (saved.isFailure) onError() else onSuccess(file.absolutePath)
        }
    }
}
