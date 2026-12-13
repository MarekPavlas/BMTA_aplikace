package com.example.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app.data.settings.SettingsRepository
import com.example.app.data.settings.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** ViewModel aktivity – poskytuje zvolený režim vzhledu (světlý/tmavý). */
class MainViewModel(settingsRepository: SettingsRepository) : ViewModel() {

    /** null = nastavení se ještě načítá. */
    val themeMode: StateFlow<ThemeMode?> = settingsRepository.settings
        .map { it.themeMode }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
