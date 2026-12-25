package com.example.a0138_krona.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.a0138_krona.KronaApplication
import com.example.a0138_krona.di.AppContainer
import com.example.a0138_krona.ui.session.SessionViewModel
import com.example.a0138_krona.ui.auth.LoginViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { SessionViewModel(appContainer().authRepository) }
        initializer { LoginViewModel(appContainer().authRepository) }
    }
}

private fun CreationExtras.appContainer(): AppContainer =
    (this[APPLICATION_KEY] as KronaApplication).container