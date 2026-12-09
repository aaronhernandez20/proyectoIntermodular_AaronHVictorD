package com.vulnfollowup.android.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vulnfollowup.android.data.ApiResult
import com.vulnfollowup.android.data.Repository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: String? = null,
)

class LoginViewModel(private val repository: Repository = Repository()) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onUsername(value: String) = _state.update { it.copy(username = value, error = null) }
    fun onPassword(value: String) = _state.update { it.copy(password = value, error = null) }

    // Si el login va bien, SessionManager guarda la sesión y MainActivity cambia de pantalla solo.
    fun login() {
        val s = _state.value
        if (s.username.isBlank() || s.password.isBlank() || s.loading) {
            _state.update { it.copy(error = if (s.loading) null else "MISSING_FIELDS") }
            return
        }
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val result = repository.login(s.username, s.password)) {
                is ApiResult.Ok -> _state.update { LoginUiState() }   // limpia la contraseña de memoria
                is ApiResult.Error -> _state.update { it.copy(loading = false, password = "", error = result.message) }
            }
        }
    }
}
