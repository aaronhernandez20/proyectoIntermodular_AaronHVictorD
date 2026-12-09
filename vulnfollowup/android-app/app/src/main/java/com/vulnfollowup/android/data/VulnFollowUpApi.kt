package com.vulnfollowup.android.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

// Endpoints que usa la app móvil. Todos van por HTTPS al mismo backend que la web.
// El token JWT lo añade AuthInterceptor, así que aquí no aparece.
interface VulnFollowUpApi {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("auth/me")
    suspend fun me(): MeResponse

    @GET("dashboard/summary")
    suspend fun dashboard(): DashboardSummary

    @GET("vulnerabilities")
    suspend fun vulnerabilities(
        @Query("q") q: String? = null,
        @Query("severity") severity: String? = null,
        @Query("status") status: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 50,
        @Query("sort") sort: String = "cvssScore,desc",
    ): PageResponse<VulnerabilitySummary>

    @GET("assets")
    suspend fun assets(
        @Query("type") type: String? = null,
        @Query("environment") environment: String? = null,
        @Query("status") status: String? = null,
    ): List<AssetResponse>
}
