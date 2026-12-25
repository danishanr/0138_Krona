package com.example.a0138_krona.data.remote.interceptor

import com.example.a0138_krona.data.local.TokenStorage
import com.example.a0138_krona.data.remote.api.AuthApi
import com.example.a0138_krona.data.remote.dto.RefreshTokenRequest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerializationException
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException
import java.net.HttpURLConnection.HTTP_BAD_REQUEST
import java.net.HttpURLConnection.HTTP_UNAUTHORIZED

// authApi harus memakai OkHttpClient tanpa authenticator ini.
class TokenAuthenticator(
    private val tokenStorage: TokenStorage,
    private val authApi: AuthApi,
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val request = response.request
        val failedHeader = request.header(AUTHORIZATION_HEADER)
        val alreadyRetried = response.priorResponse?.code == HTTP_UNAUTHORIZED
        if (request.isPublicAuthRequest() || failedHeader == null || alreadyRetried) return null

        // Hanya satu refresh yang berjalan. Request lain menunggu, lalu memakai token baru.
        return synchronized(this) {
            val tokens = runBlocking { tokenStorage.tokens.first() }
                ?: return@synchronized null

            if (failedHeader != "Bearer ${tokens.accessToken}") {
                return@synchronized request.withBearerToken(tokens.accessToken)
            }

            refreshAccessToken(tokens.refreshToken)?.let(request::withBearerToken)
        }
    }

    private fun refreshAccessToken(refreshToken: String): String? {
        val response = try {
            authApi.refresh(RefreshTokenRequest(refreshToken)).execute()
        } catch (error: SerializationException) {
            throw IOException("Respons refresh token tidak valid", error)
        }

        val accessToken = response.body()?.data?.accessToken
        return when {
            response.isSuccessful && accessToken != null -> {
                runBlocking { tokenStorage.updateAccessToken(refreshToken, accessToken) }
                accessToken
            }

            response.code() == HTTP_BAD_REQUEST || response.code() == HTTP_UNAUTHORIZED -> {
                runBlocking { tokenStorage.clearTokens() }
                null
            }

            else -> throw IOException("Gagal memperbarui sesi (HTTP ${response.code()})")
        }
    }
}