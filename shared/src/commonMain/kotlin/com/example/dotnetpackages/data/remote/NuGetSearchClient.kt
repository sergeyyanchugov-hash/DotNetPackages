package com.example.dotnetpackages.data.remote

import dotnetpackages.shared.generated.resources.Res
import io.ktor.client.HttpClient
import io.ktor.client.plugins.timeout
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

internal class NuGetSearchClient(private val client: HttpClient) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun search(query: String, offset: Int, limit: Int): SearchResponse<SearchHit> =
        request(query, offset, limit)

    suspend fun detail(id: String): DetailHit? =
        withContext(Dispatchers.Default) {
            request<DetailHit>("packageid:$id", offset = 0, limit = 1)
                .data.firstOrNull { it.id.equals(id, ignoreCase = true) }
        }

    private suspend inline fun <reified T> request(
        query: String,
        offset: Int,
        limit: Int
    ): SearchResponse<T> = withContext(Dispatchers.Default) {
        val endpoint = Res.readBytes("files/nuget-search-url.txt").decodeToString().trim()
        val response = client.get(endpoint) {
            parameter("q", query)
            parameter("skip", offset)
            parameter("take", limit)
            parameter("prerelease", false)
            parameter("semVerLevel", "2.0.0")
            timeout { requestTimeoutMillis = 15_000 }
        }
        check(response.status.isSuccess()) { "HTTP ${response.status.value}" }
        json.decodeFromString<SearchResponse<T>>(response.bodyAsText())
    }
}

@Serializable
internal data class SearchResponse<T>(val totalHits: Int, val data: List<T>)

@Serializable
internal data class SearchHit(
    val id: String,
    val description: String? = null,
    val iconUrl: String? = null
)

@Serializable
internal data class DetailHit(
    val id: String,
    val version: String,
    val description: String? = null,
    val versions: List<VersionHit>,
    val iconUrl: String? = null
)

@Serializable
internal data class VersionHit(val version: String)
