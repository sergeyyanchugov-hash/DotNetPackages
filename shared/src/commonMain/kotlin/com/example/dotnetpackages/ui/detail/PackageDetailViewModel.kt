package com.example.dotnetpackages.ui.detail

import com.example.dotnetpackages.data.model.PackageDetail
import com.example.dotnetpackages.data.repository.PackageRepository
import com.example.dotnetpackages.ui.common.UiState
import dotnetpackages.shared.generated.resources.Res
import dotnetpackages.shared.generated.resources.network_error
import dotnetpackages.shared.generated.resources.package_not_found
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PackageDetailViewModel(
    private val packageId: String,
    private val repository: PackageRepository,
    private val scope: CoroutineScope
) {
    private val _state = MutableStateFlow<UiState<PackageDetail>>(UiState.Loading)
    val state: StateFlow<UiState<PackageDetail>> = _state.asStateFlow()
    private var request: Job? = null

    fun loadDetail() {
        if (request?.isActive == true) return
        _state.value = UiState.Loading
        request = scope.launch {
            val result = try {
                val pkg = repository.getPackageDetail(packageId)
                if (pkg == null) {
                    UiState.Error(message = Res.string.package_not_found)
                } else {
                    UiState.Success(pkg)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                UiState.Error(message = Res.string.network_error)
            }
            ensureActive()
            _state.value = result
        }
    }
}
