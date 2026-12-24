package com.example.dotnetpackages.data.storage

import com.example.dotnetpackages.data.model.PackageDetail
import com.example.dotnetpackages.data.model.PackagePage
import com.example.dotnetpackages.data.model.PackageSummary
import kotlinx.serialization.Serializable

@Serializable
private data class Snapshot(val query: String, val packages: List<PackageSummary>)

internal class CatalogStorage(private val store: StringStore) {
    val initialQuery = store.read<String>("query").orEmpty()

    fun saveQuery(query: String) = store.write("query", query)

    fun savePage(query: String, page: PackagePage) {
        val key = if (query.isBlank()) "catalog" else "search"
        store.write(key, Snapshot(query, page.packages.take(100)))
    }

    fun cachedPage(query: String): PackagePage? {
        val key = if (query.isBlank()) "catalog" else "search"
        val snapshot = store.read<Snapshot>(key) ?: return null
        if (!snapshot.query.trim().equals(query.trim(), ignoreCase = true)) return null
        return PackagePage(snapshot.packages.distinctBy { it.id.lowercase() }, nextOffset = null)
    }

    fun favorites(): List<PackageDetail> =
        store.read<List<PackageDetail>>("favorites").orEmpty().distinctBy { it.id.lowercase() }

    fun saveFavorites(items: List<PackageDetail>) = store.write("favorites", items)

    private fun recent() = store.read<List<PackageDetail>>("recent").orEmpty()

    fun cachedDetail(id: String): PackageDetail? =
        (recent() + favorites()).firstOrNull { it.id.equals(id, ignoreCase = true) }

    fun saveDetail(detail: PackageDetail) {
        val items = listOf(detail) + recent().filterNot { it.id.equals(detail.id, ignoreCase = true) }
        store.write("recent", items.take(20))
    }
}
