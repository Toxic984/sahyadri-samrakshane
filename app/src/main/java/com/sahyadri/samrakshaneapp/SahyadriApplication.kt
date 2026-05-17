package com.sahyadri.samrakshaneapp

import android.app.Application
import com.sahyadri.samrakshaneapp.core.di.AppContainer

class SahyadriApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
