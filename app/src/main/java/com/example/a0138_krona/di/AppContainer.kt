package com.example.a0138_krona.di

import android.content.Context
import com.example.a0138_krona.data.local.PdfStorage
import com.example.a0138_krona.data.local.TokenStorage
import com.example.a0138_krona.data.local.tokenDataStore
import com.example.a0138_krona.data.remote.ApiClient
import com.example.a0138_krona.data.repository.AuthRepository
import com.example.a0138_krona.data.repository.DefaultAuthRepository
import com.example.a0138_krona.data.repository.BloodPressureRepository
import com.example.a0138_krona.data.repository.DefaultBloodPressureRepository
import java.io.File
import com.example.a0138_krona.data.repository.DefaultSymptomRepository
import com.example.a0138_krona.data.repository.SymptomRepository
import com.example.a0138_krona.data.repository.DefaultDoctorVisitRepository
import com.example.a0138_krona.data.repository.DoctorVisitRepository
import com.example.a0138_krona.data.repository.DefaultMedicineRepository
import com.example.a0138_krona.data.repository.MedicineRepository
import com.example.a0138_krona.data.repository.DefaultLifestyleRepository
import com.example.a0138_krona.data.repository.LifestyleRepository

interface AppContainer {
    val authRepository: AuthRepository
    val bloodPressureRepository: BloodPressureRepository
    val symptomRepository: SymptomRepository
    val doctorVisitRepository: DoctorVisitRepository
    val medicineRepository: MedicineRepository
    val lifestyleRepository: LifestyleRepository
    val pdfStorage: PdfStorage
}

class DefaultAppContainer(context: Context) : AppContainer {

    private val tokenStorage = TokenStorage(context.applicationContext.tokenDataStore)

    private val apiClient = ApiClient(tokenStorage)

    override val symptomRepository: SymptomRepository by lazy {
        DefaultSymptomRepository(symptomApi = apiClient.symptomApi, json = apiClient.json)
    }

    override val authRepository: AuthRepository by lazy {
        DefaultAuthRepository(
            authApi = apiClient.authApi,
            tokenStorage = tokenStorage,
            json = apiClient.json,
        )
    }

    override val bloodPressureRepository: BloodPressureRepository by lazy {
        DefaultBloodPressureRepository(
            bloodPressureApi = apiClient.bloodPressureApi,
            json = apiClient.json,
        )
    }

    override val doctorVisitRepository: DoctorVisitRepository by lazy {
        DefaultDoctorVisitRepository(
            doctorVisitApi = apiClient.doctorVisitApi,
            json = apiClient.json,
        )
    }

    override val medicineRepository: MedicineRepository by lazy {
        DefaultMedicineRepository(medicineApi = apiClient.medicineApi, json = apiClient.json)
    }

    override val lifestyleRepository: LifestyleRepository by lazy {
        DefaultLifestyleRepository(lifestyleApi = apiClient.lifestyleApi, json = apiClient.json)
    }

    override val pdfStorage = PdfStorage(File(context.filesDir, "pdf"))
}