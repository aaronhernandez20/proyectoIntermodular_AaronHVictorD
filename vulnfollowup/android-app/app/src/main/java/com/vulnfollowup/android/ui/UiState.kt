package com.vulnfollowup.android.ui

// Estados de una pantalla que carga datos de la API: cargando, con datos o con error.
// (El estado "vacío" es Success con una lista vacía.)
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
