package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.local.ShvRepository
import com.example.system.DeviceTelemetry
import com.example.system.FrameRateMonitor
import com.example.system.NetworkMonitor

class AppContainer(application: Application) {
    private val database: AppDatabase = AppDatabase.getInstance(application)
    val repository: ShvRepository = ShvRepository(
        sensitivityDao = database.sensitivityDao(),
        networkHistoryDao = database.networkHistoryDao()
    )
    val preferences: PreferencesRepository = PreferencesRepository(application)
    val telemetry: DeviceTelemetry = DeviceTelemetry(application)
    val networkMonitor: NetworkMonitor = NetworkMonitor(application)
    val frameRateMonitor: FrameRateMonitor = FrameRateMonitor()
}

class ShvApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
