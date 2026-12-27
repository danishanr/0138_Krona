package com.example.a0138_krona.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.a0138_krona.KronaApplication
import com.example.a0138_krona.di.AppContainer
import com.example.a0138_krona.ui.session.SessionViewModel
import com.example.a0138_krona.ui.auth.LoginViewModel
import com.example.a0138_krona.ui.auth.RegisterViewModel
import com.example.a0138_krona.ui.home.HomeViewModel
import com.example.a0138_krona.ui.bloodpressure.BloodPressureListViewModel
import com.example.a0138_krona.ui.bloodpressure.BloodPressureFormViewModel
import com.example.a0138_krona.ui.bloodpressure.BloodPressureDetailViewModel
import com.example.a0138_krona.ui.bloodpressure.BloodPressureStatsViewModel
import com.example.a0138_krona.ui.report.PdfReportViewModel
import com.example.a0138_krona.ui.symptom.SymptomDetailViewModel
import com.example.a0138_krona.ui.symptom.SymptomFormViewModel
import com.example.a0138_krona.ui.symptom.SymptomListViewModel
import com.example.a0138_krona.ui.doctorvisit.DoctorVisitDetailViewModel
import com.example.a0138_krona.ui.doctorvisit.DoctorVisitFormViewModel
import com.example.a0138_krona.ui.doctorvisit.DoctorVisitListViewModel
import com.example.a0138_krona.ui.medicine.MedicineFormViewModel
import com.example.a0138_krona.ui.medicine.MedicineListViewModel
import com.example.a0138_krona.ui.lifestyle.LifestyleDetailViewModel
import com.example.a0138_krona.ui.lifestyle.LifestyleFormViewModel
import com.example.a0138_krona.ui.lifestyle.LifestyleListViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { SessionViewModel(appContainer().authRepository) }
        initializer { LoginViewModel(appContainer().authRepository) }
        initializer { RegisterViewModel(appContainer().authRepository) }
        initializer { HomeViewModel(appContainer().authRepository) }
        initializer { BloodPressureListViewModel(appContainer().bloodPressureRepository) }
        initializer { BloodPressureFormViewModel(appContainer().bloodPressureRepository) }
        initializer { BloodPressureDetailViewModel(appContainer().bloodPressureRepository) }
        initializer { BloodPressureStatsViewModel(appContainer().bloodPressureRepository) }
        initializer { SymptomListViewModel(appContainer().symptomRepository) }
        initializer { SymptomFormViewModel(appContainer().symptomRepository) }
        initializer { SymptomDetailViewModel(appContainer().symptomRepository) }
        initializer { DoctorVisitListViewModel(appContainer().doctorVisitRepository) }
        initializer { DoctorVisitFormViewModel(appContainer().doctorVisitRepository) }
        initializer { DoctorVisitDetailViewModel(appContainer().doctorVisitRepository) }
        initializer { LifestyleListViewModel(appContainer().lifestyleRepository) }
        initializer { LifestyleFormViewModel(appContainer().lifestyleRepository) }
        initializer { LifestyleDetailViewModel(appContainer().lifestyleRepository) }
        initializer {
            PdfReportViewModel(
                authRepository = appContainer().authRepository,
                bloodPressureRepository = appContainer().bloodPressureRepository,
                pdfStorage = appContainer().pdfStorage,
            )
        }
        initializer { MedicineListViewModel(appContainer().medicineRepository) }
        initializer { MedicineFormViewModel(appContainer().medicineRepository) }
    }
}

private fun CreationExtras.appContainer(): AppContainer =
    (this[APPLICATION_KEY] as KronaApplication).container