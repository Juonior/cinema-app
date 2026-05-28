package com.example.cinema_app.di

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.cinema_app.CinemaApplication

/** Resolves the app's DI container from a ViewModel factory's [CreationExtras]. */
fun CreationExtras.appContainer(): AppContainer =
    (this[APPLICATION_KEY] as CinemaApplication).container
