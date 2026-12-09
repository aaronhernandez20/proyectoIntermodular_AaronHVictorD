package com.vulnfollowup.android.data

import com.vulnfollowup.android.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

// Añade "Authorization: Bearer <token>" a todas las peticiones salvo el login.
// Si el servidor responde 401 (token caducado o no válido) se cierra la sesión
// y la app vuelve a la pantalla de login.
class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = SessionManager.token
        val request = if (token != null && !original.url.encodedPath.endsWith("/auth/login")) {
            original.newBuilder().header("Authorization", "Bearer $token").build()
        } else {
            original
        }
        val response = chain.proceed(request)
        if (response.code == 401 && token != null) {
            SessionManager.clear()
        }
        return response
    }
}

object ApiClient {

    val json = Json {
        ignoreUnknownKeys = true   // la API puede añadir campos sin romper la app
        coerceInputValues = true
    }

    private val okHttp: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            // Solo en debug y sin cabeceras: así el token nunca sale en el Logcat
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor())
            .addInterceptor(logging)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    val api: VulnFollowUpApi by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttp)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(VulnFollowUpApi::class.java)
    }
}
