package com.example.cinema_app

import android.app.Application
import com.example.cinema_app.di.AppContainer
import com.example.cinema_app.di.DefaultAppContainer

class CinemaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
