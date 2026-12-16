package com.example.dotnetpackages.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Serializable
data class PackageSummary(val id: String, val description: String?, val iconUrl: String?)

@Immutable
@Serializable
data class PackageDetail(
    val id: String,
    val version: String,
    val description: String?,
    val versions: List<String>,
    val iconUrl: String?
)

@Immutable
@Serializable
data class PackagePage(val packages: List<PackageSummary>, val nextOffset: Int?)
