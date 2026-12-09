package com.example.app

import android.app.Application
import com.example.app.data.AppContainer

/**
 * Vlastní Application – drží [AppContainer] (ruční dependency injection),
 * ze kterého si ViewModely berou repository.
 */
class WorkoutApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
