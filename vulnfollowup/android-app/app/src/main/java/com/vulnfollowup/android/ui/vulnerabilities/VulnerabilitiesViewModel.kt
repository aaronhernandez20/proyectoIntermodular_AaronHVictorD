package com.vulnfollowup.android.ui.vulnerabilities

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vulnfollowup.android.data.ApiResult
import com.vulnfollowup.android.data.PageResponse
import com.vulnfollowup.android.data.Repository
import com.vulnfollowup.android.data.VulnerabilitySummary
import com.vulnfollowup.android.ui.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VulnFilters(val query: String = "", val severity: String? = null, val status: String? = null)

class VulnerabilitiesViewModel(private val repository: Repository = Repository()) : ViewModel() {

    private val _filters = MutableStateFlow(VulnFilters())
    val filters: StateFlow<VulnFilters> = _filters.asStateFlow()

    private val _state = MutableStateFlow<UiState<PageResponse<VulnerabilitySummary>>>(UiState.Loading)
    val state: StateFlow<UiState<PageResponse<VulnerabilitySummary>>> = _state.asStateFlow()

    private var job: Job? = null

    init { load() }

    fun onQuery(value: String) = _filters.update { it.copy(query = value) }
    fun onSeverity(value: String?) { _filters.update { it.copy(severity = value) }; load() }
    fun onStatus(value: String?) { _filters.update { it.copy(status = value) }; load() }

    // Los filtros se aplican en el servidor (GET /api/vulnerabilities?severity=&status=&q=),
    // igual que en la web. La API devuelve la lista ordenada por CVSS de mayor a menor.
    fun load() {
        job?.cancel()
        val f = _filters.value
        _state.value = UiState.Loading
        job = viewModelScope.launch {
            _state.value = when (val r = repository.vulnerabilities(f.query, f.severity, f.status)) {
                is ApiResult.Ok -> UiState.Success(r.data)
                is ApiResult.Error -> UiState.Error(r.message)
            }
        }
    }
}
