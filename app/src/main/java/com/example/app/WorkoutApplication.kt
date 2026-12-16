package com.example.app

import android.app.Application
import com.example.app.data.AppContainer

class WorkoutApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
