package com.example.a0138_krona.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.a0138_krona.ui.AppViewModelProvider
import com.example.a0138_krona.ui.auth.LoginScreen
import com.example.a0138_krona.ui.auth.RegisterScreen
import com.example.a0138_krona.ui.bloodpressure.BloodPressureDetailScreen
import com.example.a0138_krona.ui.bloodpressure.BloodPressureFormScreen
import com.example.a0138_krona.ui.bloodpressure.BloodPressureListScreen
import com.example.a0138_krona.ui.home.HomeScreen
import com.example.a0138_krona.ui.session.SessionViewModel
import kotlinx.serialization.Serializable
import com.example.a0138_krona.ui.bloodpressure.BloodPressureStatsScreen
import com.example.a0138_krona.ui.report.PdfReportScreen
import com.example.a0138_krona.ui.symptom.SymptomDetailScreen
import com.example.a0138_krona.ui.symptom.SymptomFormScreen
import com.example.a0138_krona.ui.symptom.SymptomListScreen
import com.example.a0138_krona.ui.doctorvisit.DoctorVisitDetailScreen
import com.example.a0138_krona.ui.doctorvisit.DoctorVisitFormScreen
import com.example.a0138_krona.ui.doctorvisit.DoctorVisitListScreen
import com.example.a0138_krona.ui.medicine.DoctorVisitPickerScreen
import com.example.a0138_krona.ui.medicine.MedicineDetailScreen
import com.example.a0138_krona.ui.medicine.MedicineFormScreen
import com.example.a0138_krona.ui.medicine.MedicineListScreen
import com.example.a0138_krona.util.formatDate
import com.example.a0138_krona.util.parseDate
import com.example.a0138_krona.ui.lifestyle.LifestyleDetailScreen
import com.example.a0138_krona.ui.lifestyle.LifestyleFormScreen
import com.example.a0138_krona.ui.lifestyle.LifestyleListScreen
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.a0138_krona.ui.splash.SplashScreen
import kotlinx.coroutines.delay

@Serializable
data object LoginRoute

@Serializable
data object RegisterRoute

@Serializable
data object HomeRoute

@Serializable
data object BloodPressureListRoute

// Tanpa id untuk menambah data, dengan id untuk mengubah data.
@Serializable
data class BloodPressureFormRoute(val id: Int? = null)

@Serializable
data class BloodPressureDetailRoute(val id: Int)

@Serializable
data object BloodPressureStatsRoute
private const val MESSAGE_KEY = "message"
private const val SPLASH_DURATION_MS = 1500L

@Serializable
data object PdfReportRoute

@Serializable
data object SymptomListRoute

@Serializable
data class SymptomFormRoute(val id: Int? = null)

@Serializable
data class SymptomDetailRoute(val id: Int)

@Serializable
data object DoctorVisitListRoute

@Serializable
data class DoctorVisitFormRoute(val id: Int? = null)

@Serializable
data class DoctorVisitDetailRoute(val id: Int)

@Serializable
data object MedicineListRoute

@Serializable
data object DoctorVisitPickerRoute

// kontrolDokter hanya teks untuk ditampilkan, misalnya "dr. Andi, 23 Des 2026".
@Serializable
data class MedicineFormRoute(val idKontrol: Int, val kontrolDokter: String)

@Serializable
data class MedicineDetailRoute(val id: Int)

@Serializable
data object LifestyleListRoute

@Serializable
data class LifestyleFormRoute(val id: Int? = null)

@Serializable
data class LifestyleDetailRoute(val id: Int)

@Composable
fun KronaNavHost(
    sessionViewModel: SessionViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val isLoggedIn by sessionViewModel.isLoggedIn.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    // Layar pembuka tampil 1,5 detik, atau sampai status login selesai dibaca.
    var isSplashDone by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(SPLASH_DURATION_MS)
        isSplashDone = true
    }
    if (isLoggedIn == null || !isSplashDone) {
        SplashScreen()
        return
    }

    // Saat status login berubah, startDestination berganti dan riwayat layar lama dihapus.
    NavHost(
        navController = navController,
        startDestination = if (isLoggedIn == true) HomeRoute else LoginRoute,
    ) {
        composable<LoginRoute> { entry ->
            val successMessage by entry.savedStateHandle
                .getStateFlow<String?>(MESSAGE_KEY, null)
                .collectAsStateWithLifecycle()

            LoginScreen(
                onRegisterClick = { navController.navigate(RegisterRoute) },
                successMessage = successMessage,
                onSuccessMessageShown = { entry.savedStateHandle[MESSAGE_KEY] = null },
            )
        }
        composable<RegisterRoute> {
            RegisterScreen(
                onRegistered = {
                    navController.goBackWithMessage("Pendaftaran berhasil. Silakan masuk.")
                },
                onLoginClick = { navController.popBackStack() },
            )
        }
        composable<HomeRoute> {
            HomeScreen(
                onBloodPressureClick = {
                    navController.navigate(BloodPressureListRoute) { launchSingleTop = true }
                },
                onSymptomClick = {
                    navController.navigate(SymptomListRoute) { launchSingleTop = true }
                },

                onDoctorVisitClick = {
                    navController.navigate(DoctorVisitListRoute) { launchSingleTop = true }
                },
                onMedicineClick = {
                    navController.navigate(MedicineListRoute) { launchSingleTop = true }
                },

                onLifestyleClick = {
                    navController.navigate(LifestyleListRoute) { launchSingleTop = true }
                },

                onPdfReportClick = {
                    navController.navigate(PdfReportRoute) { launchSingleTop = true }
                },
            )
        }
        composable<BloodPressureListRoute> { entry ->
            val successMessage by entry.savedStateHandle
                .getStateFlow<String?>(MESSAGE_KEY, null)
                .collectAsStateWithLifecycle()

            BloodPressureListScreen(
                onBackClick = { navController.popBackStack(HomeRoute, inclusive = false) },
                onAddClick = {
                    navController.navigate(BloodPressureFormRoute()) { launchSingleTop = true }
                },
                onItemClick = { id ->
                    navController.navigate(BloodPressureDetailRoute(id)) { launchSingleTop = true }
                },
                onStatsClick = {
                    navController.navigate(BloodPressureStatsRoute) { launchSingleTop = true }
                },
                successMessage = successMessage,
                onSuccessMessageShown = { entry.savedStateHandle[MESSAGE_KEY] = null },
            )
        }
        composable<BloodPressureFormRoute> { entry ->
            val id = entry.toRoute<BloodPressureFormRoute>().id

            BloodPressureFormScreen(
                id = id,
                onBackClick = {
                    navController.popBackStack<BloodPressureFormRoute>(inclusive = true)
                },
                onSaved = {
                    navController.goBackWithMessage(
                        if (id == null) "Data berhasil ditambahkan" else "Data berhasil diperbarui",
                    )
                },
            )
        }
        composable<BloodPressureDetailRoute> { entry ->
            val id = entry.toRoute<BloodPressureDetailRoute>().id
            val successMessage by entry.savedStateHandle
                .getStateFlow<String?>(MESSAGE_KEY, null)
                .collectAsStateWithLifecycle()

            BloodPressureDetailScreen(
                id = id,
                onBackClick = {
                    navController.popBackStack(BloodPressureListRoute, inclusive = false)
                },
                onEditClick = {
                    navController.navigate(BloodPressureFormRoute(id)) { launchSingleTop = true }
                },
                onDeleted = { navController.goBackWithMessage("Data berhasil dihapus") },
                successMessage = successMessage,
                onSuccessMessageShown = { entry.savedStateHandle[MESSAGE_KEY] = null },
            )


        }
        composable<BloodPressureStatsRoute> {
            BloodPressureStatsScreen(
                onBackClick = {
                    navController.popBackStack(BloodPressureListRoute, inclusive = false)
                },
            )
        }
        composable<PdfReportRoute> {
            PdfReportScreen(
                onBackClick = { navController.popBackStack(HomeRoute, inclusive = false) },
            )
        }
        composable<SymptomListRoute> { entry ->
            val successMessage by entry.savedStateHandle
                .getStateFlow<String?>(MESSAGE_KEY, null)
                .collectAsStateWithLifecycle()

            SymptomListScreen(
                onBackClick = { navController.popBackStack(HomeRoute, inclusive = false) },
                onAddClick = {
                    navController.navigate(SymptomFormRoute()) { launchSingleTop = true }
                },
                onItemClick = { id ->
                    navController.navigate(SymptomDetailRoute(id)) { launchSingleTop = true }
                },
                successMessage = successMessage,
                onSuccessMessageShown = { entry.savedStateHandle[MESSAGE_KEY] = null },
            )
        }
        composable<SymptomFormRoute> { entry ->
            val id = entry.toRoute<SymptomFormRoute>().id

            SymptomFormScreen(
                id = id,
                onBackClick = {
                    navController.popBackStack<SymptomFormRoute>(inclusive = true)
                },
                onSaved = {
                    navController.goBackWithMessage(
                        if (id == null) "Data berhasil ditambahkan" else "Data berhasil diperbarui",
                    )
                },
            )
        }
        composable<SymptomDetailRoute> { entry ->
            val id = entry.toRoute<SymptomDetailRoute>().id
            val successMessage by entry.savedStateHandle
                .getStateFlow<String?>(MESSAGE_KEY, null)
                .collectAsStateWithLifecycle()

            SymptomDetailScreen(
                id = id,
                onBackClick = {
                    navController.popBackStack(SymptomListRoute, inclusive = false)
                },
                onEditClick = {
                    navController.navigate(SymptomFormRoute(id)) { launchSingleTop = true }
                },
                onDeleted = { navController.goBackWithMessage("Data berhasil dihapus") },
                successMessage = successMessage,
                onSuccessMessageShown = { entry.savedStateHandle[MESSAGE_KEY] = null },
            )
        }
        composable<DoctorVisitListRoute> { entry ->
            val successMessage by entry.savedStateHandle
                .getStateFlow<String?>(MESSAGE_KEY, null)
                .collectAsStateWithLifecycle()

            DoctorVisitListScreen(
                onBackClick = { navController.popBackStack(HomeRoute, inclusive = false) },
                onAddClick = {
                    navController.navigate(DoctorVisitFormRoute()) { launchSingleTop = true }
                },
                onItemClick = { id ->
                    navController.navigate(DoctorVisitDetailRoute(id)) { launchSingleTop = true }
                },
                successMessage = successMessage,
                onSuccessMessageShown = { entry.savedStateHandle[MESSAGE_KEY] = null },
            )
        }
        composable<DoctorVisitFormRoute> { entry ->
            val id = entry.toRoute<DoctorVisitFormRoute>().id

            DoctorVisitFormScreen(
                id = id,
                onBackClick = {
                    navController.popBackStack<DoctorVisitFormRoute>(inclusive = true)
                },
                onSaved = {
                    navController.goBackWithMessage(
                        if (id == null) "Data berhasil ditambahkan" else "Data berhasil diperbarui",
                    )
                },
            )
        }
        composable<DoctorVisitDetailRoute> { entry ->
            val id = entry.toRoute<DoctorVisitDetailRoute>().id
            val successMessage by entry.savedStateHandle
                .getStateFlow<String?>(MESSAGE_KEY, null)
                .collectAsStateWithLifecycle()

            DoctorVisitDetailScreen(
                id = id,
                onBackClick = {
                    navController.popBackStack(DoctorVisitListRoute, inclusive = false)
                },
                onEditClick = {
                    navController.navigate(DoctorVisitFormRoute(id)) { launchSingleTop = true }
                },
                onDeleted = { navController.goBackWithMessage("Data berhasil dihapus") },
                successMessage = successMessage,
                onSuccessMessageShown = { entry.savedStateHandle[MESSAGE_KEY] = null },
            )
        }
        composable<MedicineListRoute> { entry ->
            val successMessage by entry.savedStateHandle
                .getStateFlow<String?>(MESSAGE_KEY, null)
                .collectAsStateWithLifecycle()

            MedicineListScreen(
                onBackClick = { navController.popBackStack(HomeRoute, inclusive = false) },
                onAddClick = {
                    navController.navigate(DoctorVisitPickerRoute) { launchSingleTop = true }
                },
                onItemClick = { id ->
                    navController.navigate(MedicineDetailRoute(id)) { launchSingleTop = true }
                },
                successMessage = successMessage,
                onSuccessMessageShown = { entry.savedStateHandle[MESSAGE_KEY] = null },
            )
        }
        composable<DoctorVisitPickerRoute> { entry ->
            val successMessage by entry.savedStateHandle
                .getStateFlow<String?>(MESSAGE_KEY, null)
                .collectAsStateWithLifecycle()

            DoctorVisitPickerScreen(
                onBackClick = {
                    navController.popBackStack(MedicineListRoute, inclusive = false)
                },
                onAddMedicineClick = { visit ->
                    val tanggal = formatDate(parseDate(visit.tanggal))
                    navController.navigate(
                        MedicineFormRoute(visit.idKontrol, "${visit.namaDokter}, $tanggal"),
                    ) { launchSingleTop = true }
                },
                onAddVisitClick = {
                    navController.navigate(DoctorVisitFormRoute()) { launchSingleTop = true }
                },
                successMessage = successMessage,
                onSuccessMessageShown = { entry.savedStateHandle[MESSAGE_KEY] = null },
            )
        }
        composable<MedicineFormRoute> { entry ->
            val route = entry.toRoute<MedicineFormRoute>()

            MedicineFormScreen(
                idKontrol = route.idKontrol,
                kontrolDokter = route.kontrolDokter,
                onBackClick = {
                    navController.popBackStack<MedicineFormRoute>(inclusive = true)
                },
                // Lewati halaman pilih kontrol dokter dan kembali ke riwayat obat.
                onCreated = {
                    navController.popBackStack<DoctorVisitPickerRoute>(inclusive = true)
                    navController.currentBackStackEntry?.savedStateHandle
                        ?.set(MESSAGE_KEY, "Data berhasil ditambahkan")
                },
            )
        }
        composable<MedicineDetailRoute> { entry ->
            MedicineDetailScreen(
                id = entry.toRoute<MedicineDetailRoute>().id,
                onBackClick = {
                    navController.popBackStack(MedicineListRoute, inclusive = false)
                },
            )
        }
        composable<LifestyleListRoute> { entry ->
            val successMessage by entry.savedStateHandle
                .getStateFlow<String?>(MESSAGE_KEY, null)
                .collectAsStateWithLifecycle()

            LifestyleListScreen(
                onBackClick = { navController.popBackStack(HomeRoute, inclusive = false) },
                onAddClick = {
                    navController.navigate(LifestyleFormRoute()) { launchSingleTop = true }
                },
                onItemClick = { id ->
                    navController.navigate(LifestyleDetailRoute(id)) { launchSingleTop = true }
                },
                successMessage = successMessage,
                onSuccessMessageShown = { entry.savedStateHandle[MESSAGE_KEY] = null },
            )
        }
        composable<LifestyleFormRoute> { entry ->
            val id = entry.toRoute<LifestyleFormRoute>().id

            LifestyleFormScreen(
                id = id,
                onBackClick = {
                    navController.popBackStack<LifestyleFormRoute>(inclusive = true)
                },
                onSaved = {
                    navController.goBackWithMessage(
                        if (id == null) "Data berhasil ditambahkan" else "Data berhasil diperbarui",
                    )
                },
            )
        }
        composable<LifestyleDetailRoute> { entry ->
            val id = entry.toRoute<LifestyleDetailRoute>().id
            val successMessage by entry.savedStateHandle
                .getStateFlow<String?>(MESSAGE_KEY, null)
                .collectAsStateWithLifecycle()

            LifestyleDetailScreen(
                id = id,
                onBackClick = {
                    navController.popBackStack(LifestyleListRoute, inclusive = false)
                },
                onEditClick = {
                    navController.navigate(LifestyleFormRoute(id)) { launchSingleTop = true }
                },
                onDeleted = { navController.goBackWithMessage("Data berhasil dihapus") },
                successMessage = successMessage,
                onSuccessMessageShown = { entry.savedStateHandle[MESSAGE_KEY] = null },
            )
        }
    }
}

// Kembali ke layar sebelumnya sambil menitipkan pesan untuk ditampilkan di sana.
private fun NavController.goBackWithMessage(message: String) {
    previousBackStackEntry?.savedStateHandle?.set(MESSAGE_KEY, message)
    popBackStack()
}