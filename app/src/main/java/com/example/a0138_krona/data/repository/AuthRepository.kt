package com.example.a0138_krona.data.repository

import com.example.a0138_krona.data.local.AuthTokens
import com.example.a0138_krona.data.local.TokenStorage
import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.remote.api.AuthApi
import com.example.a0138_krona.data.remote.dto.LoginRequest
import com.example.a0138_krona.data.remote.dto.RegisterRequest
import com.example.a0138_krona.data.remote.dto.UserBasicDto
import com.example.a0138_krona.data.remote.dto.UserDto
import com.example.a0138_krona.data.remote.safeApiCall
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json

interface AuthRepository {
    val isLoggedIn: Flow<Boolean>

    suspend fun register(nama: String, email: String, password: String): ApiResult<UserBasicDto>

    suspend fun login(email: String, password: String): ApiResult<UserBasicDto>

    suspend fun getProfile(): ApiResult<UserDto>

    suspend fun logout()
}

class DefaultAuthRepository(
    private val authApi: AuthApi,
    private val tokenStorage: TokenStorage,
    private val json: Json,
) : AuthRepository {

    override val isLoggedIn: Flow<Boolean> = tokenStorage.tokens
        .map { tokens -> tokens != null }
        .distinctUntilChanged()

    override suspend fun register(
        nama: String,
        email: String,
        password: String,
    ): ApiResult<UserBasicDto> = safeApiCall(json) {
        authApi.register(RegisterRequest(nama, email, password)).data
    }

    override suspend fun login(
        email: String,
        password: String,
    ): ApiResult<UserBasicDto> = safeApiCall(json) {
        val loginData = authApi.login(LoginRequest(email, password)).data
        tokenStorage.saveTokens(AuthTokens(loginData.accessToken, loginData.refreshToken))
        loginData.user
    }

    override suspend fun getProfile(): ApiResult<UserDto> = safeApiCall(json) {
        authApi.getMe().data
    }

    // Token di perangkat tetap dihapus walaupun server tidak dapat dihubungi.
    override suspend fun logout() {
        try {
            withTimeoutOrNull(LOGOUT_TIMEOUT_MILLIS) {
                safeApiCall(json) { authApi.logout() }
            }
        } finally {
            withContext(NonCancellable) { tokenStorage.clearTokens() }
        }
    }

    private companion object {
        const val LOGOUT_TIMEOUT_MILLIS = 5_000L
    }
}