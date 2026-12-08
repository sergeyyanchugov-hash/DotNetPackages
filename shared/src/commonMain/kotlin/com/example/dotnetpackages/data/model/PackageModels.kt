package com.example.dotnetpackages.data.model

import androidx.compose.runtime.Immutable

data class PackageSummary(val id: String, val description: String?, val iconUrl: String?)

@Immutable
data class PackageDetail(
    val id: String,
    val version: String,
    val description: String?,
    val versions: List<String>,
    val iconUrl: String?
)

@Immutable
data class PackagePage(val packages: List<PackageSummary>, val nextOffset: Int?)
