package com.example.dotnetpackages.data.repository

import com.example.dotnetpackages.data.model.PackageDetail
import com.example.dotnetpackages.data.model.PackagePage
import com.example.dotnetpackages.data.model.PackageSummary
import com.example.dotnetpackages.data.remote.NuGetSearchClient
import io.ktor.client.HttpClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class NetworkPackageRepository(client: HttpClient) : PackageRepository {
    private val search = NuGetSearchClient(client)

    override suspend fun getPackages(query: String, offset: Int): PackagePage =
        withContext(Dispatchers.Default) {
            val response = search.search(query.trim(), offset, PAGE_SIZE)
            val nextOffset = offset + response.data.size
            PackagePage(
                packages = response.data.map { PackageSummary(it.id, it.description, it.iconUrl) }
                    .distinctBy { it.id.lowercase() },
                nextOffset = nextOffset.takeIf {
                    response.data.isNotEmpty() && it < response.totalHits && it <= MAX_OFFSET
                }
            )
        }

    override suspend fun getPackageDetail(id: String): PackageDetail? =
        withContext(Dispatchers.Default) {
            search.detail(id)?.let { pkg ->
                PackageDetail(
                    id = pkg.id,
                    version = pkg.version,
                    description = pkg.description,
                    versions = pkg.versions.asReversed().map { it.version },
                    iconUrl = pkg.iconUrl
                )
            }
        }

    private companion object {
        const val PAGE_SIZE = 20
        const val MAX_OFFSET = 3_000
    }
}
