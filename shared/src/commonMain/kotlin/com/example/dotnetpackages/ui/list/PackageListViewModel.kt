package com.example.dotnetpackages.ui.list

import androidx.compose.runtime.Immutable
import com.example.dotnetpackages.data.model.PackagePage
import com.example.dotnetpackages.data.repository.PackageRepository
import com.example.dotnetpackages.data.storage.CatalogStorage
import com.example.dotnetpackages.ui.common.UiState
import dotnetpackages.shared.generated.resources.Res
import dotnetpackages.shared.generated.resources.network_error
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class NextPageStatus { Idle, Loading, Error }

@Immutable
data class PackageListState(
    val query: String = "",
    val nextPageStatus: NextPageStatus = NextPageStatus.Idle,
    val result: UiState<PackagePage> = UiState.Loading
)

internal class PackageListViewModel(
    private val cache: CatalogStorage,
    private val repository: PackageRepository,
    private val scope: CoroutineScope
) {
    private val _state = MutableStateFlow(PackageListState(query = cache.initialQuery))
    val state: StateFlow<PackageListState> = _state.asStateFlow()
    private var request: Job? = null

    fun onSearchQueryChanged(query: String) {
        if (query == _state.value.query) return
        loadFirstPage(query, debounce = query.isNotBlank())
    }

    fun retry() {
        loadFirstPage(_state.value.query, debounce = false)
    }

    private fun loadFirstPage(query: String, debounce: Boolean) {
        request?.cancel()
        _state.value = PackageListState(query = query)
        request = scope.launch {
            if (debounce) delay(300)
            cache.saveQuery(query)
            val cached = cache.cachedPage(query)?.let { UiState.Success(it, cached = true) }
            if (cached != null) _state.value = PackageListState(query = query, result = cached)
            val result = try {
                val page = repository.getPackages(query)
                ensureActive()
                cache.savePage(query, page)
                UiState.Success(page)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                cached ?: UiState.Error(message = Res.string.network_error)
            }
            ensureActive()
            _state.value = PackageListState(query = query, result = result)
        }
    }

    fun loadNextPage() {
        val current = _state.value
        val page = (current.result as? UiState.Success)?.data ?: return
        val offset = page.nextOffset ?: return
        if (current.nextPageStatus == NextPageStatus.Loading) return
        _state.value = current.copy(nextPageStatus = NextPageStatus.Loading)
        request = scope.launch {
            val updated = try {
                val nextPage = repository.getPackages(current.query, offset)
                val merged = withContext(Dispatchers.Default) {
                    (page.packages + nextPage.packages).distinctBy { it.id.lowercase() }
                }
                ensureActive()
                val combined = nextPage.copy(packages = merged)
                cache.savePage(current.query, combined)
                current.copy(
                    nextPageStatus = NextPageStatus.Idle,
                    result = UiState.Success(combined)
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                current.copy(nextPageStatus = NextPageStatus.Error)
            }
            ensureActive()
            _state.value = updated
        }
    }
}
