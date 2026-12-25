package com.example.a0138_krona.di

import android.content.Context
import com.example.a0138_krona.data.local.TokenStorage
import com.example.a0138_krona.data.local.tokenDataStore
import com.example.a0138_krona.data.remote.ApiClient
import com.example.a0138_krona.data.repository.AuthRepository
import com.example.a0138_krona.data.repository.DefaultAuthRepository

interface AppContainer {
    val authRepository: AuthRepository
}

class DefaultAppContainer(context: Context) : AppContainer {

    private val tokenStorage = TokenStorage(context.applicationContext.tokenDataStore)

    private val apiClient = ApiClient(tokenStorage)

    override val authRepository: AuthRepository by lazy {
        DefaultAuthRepository(
            authApi = apiClient.authApi,
            tokenStorage = tokenStorage,
            json = apiClient.json,
        )
    }
}