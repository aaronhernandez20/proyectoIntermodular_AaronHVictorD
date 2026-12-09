package com.vulnfollowup.android.ui.assets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vulnfollowup.android.data.ApiResult
import com.vulnfollowup.android.data.AssetResponse
import com.vulnfollowup.android.data.Repository
import com.vulnfollowup.android.ui.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AssetFilters(val status: String? = null, val type: String? = null, val environment: String? = null)

class AssetsViewModel(private val repository: Repository = Repository()) : ViewModel() {

    private val _filters = MutableStateFlow(AssetFilters())
    val filters: StateFlow<AssetFilters> = _filters.asStateFlow()

    private val _state = MutableStateFlow<UiState<List<AssetResponse>>>(UiState.Loading)
    val state: StateFlow<UiState<List<AssetResponse>>> = _state.asStateFlow()

    private var job: Job? = null

    init { load() }

    fun onStatus(value: String?) { _filters.update { it.copy(status = value) }; load() }
    fun onType(value: String?) { _filters.update { it.copy(type = value) }; load() }
    fun onEnvironment(value: String?) { _filters.update { it.copy(environment = value) }; load() }

    // GET /api/assets?type=&environment=&status= (los mismos filtros que la web)
    fun load() {
        job?.cancel()
        val f = _filters.value
        _state.value = UiState.Loading
        job = viewModelScope.launch {
            _state.value = when (val r = repository.assets(f.type, f.environment, f.status)) {
                is ApiResult.Ok -> UiState.Success(r.data.sortedBy { it.name.lowercase() })
                is ApiResult.Error -> UiState.Error(r.message)
            }
        }
    }
}
