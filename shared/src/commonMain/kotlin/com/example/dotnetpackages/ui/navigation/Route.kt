package com.example.dotnetpackages.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed class Route : NavKey {
    @Serializable
    data object List : Route()
    @Serializable
    data class Detail(val packageId: String) : Route()
}

internal interface PackageAddress {
    fun show(packageId: String?)
    fun observe(onChange: (String?) -> Unit): () -> Unit
}
