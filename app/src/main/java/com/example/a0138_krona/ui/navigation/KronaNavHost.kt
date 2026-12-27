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
import com.example.a0138_krona.ui.components.LoadingContent
import com.example.a0138_krona.ui.home.HomeScreen
import com.example.a0138_krona.ui.session.SessionViewModel
import kotlinx.serialization.Serializable
import com.example.a0138_krona.ui.bloodpressure.BloodPressureStatsScreen
import com.example.a0138_krona.ui.report.PdfReportScreen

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

@Serializable
data object PdfReportRoute


@Composable
fun KronaNavHost(
    sessionViewModel: SessionViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val isLoggedIn by sessionViewModel.isLoggedIn.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    if (isLoggedIn == null) {
        LoadingContent()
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
    }
}

// Kembali ke layar sebelumnya sambil menitipkan pesan untuk ditampilkan di sana.
private fun NavController.goBackWithMessage(message: String) {
    previousBackStackEntry?.savedStateHandle?.set(MESSAGE_KEY, message)
    popBackStack()
}