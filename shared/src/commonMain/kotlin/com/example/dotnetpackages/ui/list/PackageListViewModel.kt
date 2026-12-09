package com.example.dotnetpackages.ui.list

import androidx.compose.runtime.Immutable
import com.example.dotnetpackages.data.model.PackagePage
import com.example.dotnetpackages.data.repository.PackageRepository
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

class PackageListViewModel(
    private val repository: PackageRepository,
    private val scope: CoroutineScope
) {
    private val _state = MutableStateFlow(PackageListState())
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
            val result = try {
                UiState.Success(repository.getPackages(query))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                UiState.Error(message = Res.string.network_error)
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
                current.copy(
                    nextPageStatus = NextPageStatus.Idle,
                    result = UiState.Success(nextPage.copy(packages = merged))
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
