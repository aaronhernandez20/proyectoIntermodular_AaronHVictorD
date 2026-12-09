package com.vulnfollowup.android.data

import kotlinx.serialization.Serializable

// DTOs de la API REST. Son los mismos JSON que usa la web (docs/api/README.md).
// Los enums se reciben como String para que un valor nuevo en el backend no rompa la app.

@Serializable
data class LoginRequest(val username: String, val password: String)

@Serializable
data class LoginResponse(
    val accessToken: String,
    val tokenType: String = "Bearer",
    val expiresAt: String? = null,
    val username: String,
    val fullName: String? = null,
    val roles: List<String> = emptyList(),
)

@Serializable
data class MeResponse(val username: String, val fullName: String? = null, val roles: List<String> = emptyList())

@Serializable
data class DashboardSummary(
    val total: Long,
    val bySeverity: Map<String, Long> = emptyMap(),
    val byStatus: Map<String, Long> = emptyMap(),
    val pending: Long = 0,
    val overdue: Long = 0,
)

@Serializable
data class AssetRef(val id: Long, val name: String)

@Serializable
data class UserRef(val id: Long, val username: String, val fullName: String? = null)

@Serializable
data class VulnerabilitySummary(
    val id: Long,
    val code: String,
    val title: String,
    val status: String,
    val cvssVersion: String? = null,
    val cvssScore: Double,
    val severity: String,
    val assets: List<AssetRef> = emptyList(),
    val assignee: UserRef? = null,
    val targetDate: String? = null,
)

@Serializable
data class PageResponse<T>(
    val content: List<T> = emptyList(),
    val page: Int = 0,
    val size: Int = 0,
    val totalElements: Long = 0,
    val totalPages: Int = 0,
)

@Serializable
data class AssetResponse(
    val id: Long,
    val name: String,
    val type: String,
    val owner: String,
    val environment: String,
    val status: String,
    val exposure: String? = null,
    val providerId: Long? = null,
    val providerName: String? = null,
)

// Cuerpo de error común del backend: { timestamp, status, error, message, fields? }
@Serializable
data class ApiErrorBody(
    val status: Int? = null,
    val error: String? = null,
    val message: String? = null,
    val fields: Map<String, String>? = null,
)
