package com.tokobangunan.buildcraft.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokobangunan.buildcraft.data.settings.ThemeMode
import com.tokobangunan.buildcraft.data.settings.UserPreferences
import com.tokobangunan.buildcraft.data.settings.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Preferensi tampilan & panduan AR (Fase 7). [preferences] bernilai null sampai DataStore selesai
 * dibaca, agar panduan AR tidak berkedip muncul untuk pengguna yang sudah melihatnya.
 */
class SettingsViewModel(private val repository: UserPreferencesRepository) : ViewModel() {

    val preferences: StateFlow<UserPreferences?> = repository.preferences
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { repository.setDynamicColor(enabled) }
    }

    fun setArOnboardingDone(done: Boolean) {
        viewModelScope.launch { repository.setArOnboardingDone(done) }
    }
}
