package com.example.dotnetpackages.ui.common

import androidx.compose.runtime.Immutable
import org.jetbrains.compose.resources.StringResource

// Success holds immutable snapshots published by the view models.
@Immutable
sealed interface UiState<out T> {
    object Loading : UiState<Nothing>
    data class Success<T>(val data: T, val cached: Boolean = false) : UiState<T>
    data class Error(val message: StringResource) : UiState<Nothing>
}
