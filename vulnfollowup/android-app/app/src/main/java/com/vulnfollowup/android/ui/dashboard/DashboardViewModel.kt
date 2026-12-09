package com.vulnfollowup.android.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vulnfollowup.android.data.ApiResult
import com.vulnfollowup.android.data.DashboardSummary
import com.vulnfollowup.android.data.Repository
import com.vulnfollowup.android.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(private val repository: Repository = Repository()) : ViewModel() {

    private val _state = MutableStateFlow<UiState<DashboardSummary>>(UiState.Loading)
    val state: StateFlow<UiState<DashboardSummary>> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = when (val r = repository.dashboard()) {
                is ApiResult.Ok -> UiState.Success(r.data)
                is ApiResult.Error -> UiState.Error(r.message)
            }
        }
    }
}
