package com.vulnfollowup.android.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Sesión del usuario: token JWT y datos básicos.
// Se guarda solo en memoria (no en disco): al cerrar la app hay que volver a entrar,
// así el token nunca queda guardado en el móvil. El token caduca a los 120 minutos.
data class Session(val token: String, val username: String, val fullName: String, val roles: List<String>) {
    val mainRole: String get() = listOf("ADMIN", "ANALYST", "VIEWER").firstOrNull { it in roles } ?: roles.firstOrNull().orEmpty()
}

object SessionManager {
    private val _session = MutableStateFlow<Session?>(null)
    val session: StateFlow<Session?> = _session.asStateFlow()

    val token: String? get() = _session.value?.token

    fun start(response: LoginResponse) {
        _session.value = Session(
            token = response.accessToken,
            username = response.username,
            fullName = response.fullName ?: response.username,
            roles = response.roles,
        )
    }

    fun clear() {
        _session.value = null
    }
}
