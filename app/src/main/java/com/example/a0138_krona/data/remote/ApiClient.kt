package com.example.a0138_krona.data.remote

import com.example.a0138_krona.BuildConfig
import com.example.a0138_krona.data.local.TokenStorage
import com.example.a0138_krona.data.remote.api.AuthApi
import com.example.a0138_krona.data.remote.interceptor.AuthInterceptor
import com.example.a0138_krona.data.remote.interceptor.TokenAuthenticator
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import java.util.concurrent.TimeUnit
import com.example.a0138_krona.data.remote.api.BloodPressureApi
import com.example.a0138_krona.data.remote.api.SymptomApi
import com.example.a0138_krona.data.remote.api.DoctorVisitApi
import com.example.a0138_krona.data.remote.api.MedicineApi
import com.example.a0138_krona.data.remote.api.LifestyleApi

class ApiClient(
    tokenStorage: TokenStorage,
    private val baseUrl: String = BuildConfig.BASE_URL,
) {

    val json: Json = Json { ignoreUnknownKeys = true }

    private val baseClient = OkHttpClient.Builder()
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    private val refreshApi: AuthApi = createRetrofit(baseClient).create()

    private val authenticatedClient = baseClient.newBuilder()
        .addInterceptor(AuthInterceptor(tokenStorage))
        .authenticator(TokenAuthenticator(tokenStorage, refreshApi))
        .build()

    private val retrofit = createRetrofit(authenticatedClient)

    val authApi: AuthApi = retrofit.create()

    val bloodPressureApi: BloodPressureApi = retrofit.create()
    val symptomApi: SymptomApi = retrofit.create()
    val doctorVisitApi: DoctorVisitApi = retrofit.create()
    val medicineApi: MedicineApi = retrofit.create()

    val lifestyleApi: LifestyleApi = retrofit.create()

    private fun createRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory(JSON_MEDIA_TYPE))
            .build()

    private companion object {
        const val TIMEOUT_SECONDS = 30L
        val JSON_MEDIA_TYPE = "application/json".toMediaType()
    }
}