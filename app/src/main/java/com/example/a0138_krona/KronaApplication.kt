package com.example.a0138_krona

import android.app.Application
import com.example.a0138_krona.di.AppContainer
import com.example.a0138_krona.di.DefaultAppContainer

class KronaApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}