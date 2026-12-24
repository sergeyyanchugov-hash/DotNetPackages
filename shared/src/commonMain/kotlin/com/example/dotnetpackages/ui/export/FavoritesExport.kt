package com.example.dotnetpackages.ui.export

import androidx.compose.runtime.Composable
import com.example.dotnetpackages.data.model.PackageDetail
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

internal const val EXPORT_NAME = "nuget-favorites.json"
internal const val EXPORT_TYPE = "application/json"

private val exportFormat = Json { prettyPrint = true }

internal fun favoritesJson(favorites: List<PackageDetail>): String =
    exportFormat.encodeToString(favorites)

@Composable
internal expect fun rememberFavoritesExport(
    content: () -> String,
    onSuccess: (String) -> Unit,
    onError: () -> Unit
): () -> Unit
