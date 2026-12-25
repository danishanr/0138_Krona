package com.example.a0138_krona.data.remote.interceptor

import com.example.a0138_krona.data.local.TokenStorage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response

internal const val AUTHORIZATION_HEADER = "Authorization"

private val PUBLIC_AUTH_PATHS = listOf(
    "/auth/login",
    "/auth/register",
    "/auth/refresh",
)

internal fun Request.isPublicAuthRequest(): Boolean =
    PUBLIC_AUTH_PATHS.any { path -> url.encodedPath.endsWith(path) }

internal fun Request.withBearerToken(accessToken: String): Request =
    newBuilder()
        .header(AUTHORIZATION_HEADER, "Bearer $accessToken")
        .build()

class AuthInterceptor(private val tokenStorage: TokenStorage) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.isPublicAuthRequest()) return chain.proceed(request)

        val accessToken = runBlocking { tokenStorage.tokens.first() }?.accessToken
            ?: return chain.proceed(request)

        return chain.proceed(request.withBearerToken(accessToken))
    }
}