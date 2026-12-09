package com.vulnfollowup.android.data

import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import javax.net.ssl.SSLException

// Resultado de una llamada a la API: o datos, o un mensaje de error para mostrar al usuario.
sealed interface ApiResult<out T> {
    data class Ok<T>(val data: T) : ApiResult<T>
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>
}

// Repositorio: única puerta de la interfaz a los datos. Traduce los errores
// técnicos (HTTP, TLS, red) a mensajes que entiende el usuario.
class Repository(private val api: VulnFollowUpApi = ApiClient.api) {

    suspend fun login(username: String, password: String): ApiResult<LoginResponse> =
        call { api.login(LoginRequest(username.trim(), password)) }.also {
            if (it is ApiResult.Ok) SessionManager.start(it.data)
        }

    suspend fun dashboard(): ApiResult<DashboardSummary> = call { api.dashboard() }

    suspend fun vulnerabilities(q: String?, severity: String?, status: String?): ApiResult<PageResponse<VulnerabilitySummary>> =
        call { api.vulnerabilities(q = q?.takeIf { it.isNotBlank() }, severity = severity, status = status) }

    suspend fun assets(type: String?, environment: String?, status: String?): ApiResult<List<AssetResponse>> =
        call { api.assets(type = type, environment = environment, status = status) }

    fun logout() = SessionManager.clear()

    private suspend fun <T> call(block: suspend () -> T): ApiResult<T> = try {
        ApiResult.Ok(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val body = e.response()?.errorBody()?.string()
        val parsed = runCatching { body?.let { ApiClient.json.decodeFromString(ApiErrorBody.serializer(), it) } }.getOrNull()
        val message = when (e.code()) {
            401 -> parsed?.message ?: "Sesión caducada o credenciales incorrectas"
            403 -> "No tiene permisos para realizar esta operación"
            else -> parsed?.message ?: "Error del servidor (${e.code()})"
        }
        ApiResult.Error(message, e.code())
    } catch (e: SSLException) {
        ApiResult.Error("No se puede verificar el certificado HTTPS del servidor. Ejecuta backend/scripts/generate-cert y vuelve a compilar la app.")
    } catch (e: IOException) {
        ApiResult.Error("No se puede conectar con la API. Comprueba que el backend está arrancado (docker compose up).")
    } catch (e: Exception) {
        ApiResult.Error("Error inesperado: ${e.message ?: e::class.simpleName}")
    }
}
