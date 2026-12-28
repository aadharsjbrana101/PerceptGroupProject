package com.example.percept.viewmodel

import androidx.lifecycle.ViewModel
import com.example.percept.model.DisplayThemeMode
import com.example.percept.model.UserSettings
import com.example.percept.repository.AppContainer
import com.example.percept.repository.UserRepository
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(
    private val userRepository: UserRepository = AppContainer.userRepository
) : ViewModel() {

    val userSettings: StateFlow<UserSettings> = userRepository.userSettings

    fun setSoundAndHaptics(enabled: Boolean) {
        userRepository.setSoundAndHaptics(enabled)
    }

    fun setSessionReminders(enabled: Boolean) {
        userRepository.setSessionReminders(enabled)
    }

    fun setDisplayMode(mode: DisplayThemeMode) {
        userRepository.setDisplayMode(mode)
    }

    fun setAutoSyncTelemetry(enabled: Boolean) {
        userRepository.setAutoSyncTelemetry(enabled)
    }

    fun resetSessionData() {
        userRepository.resetSessionData()
    }
}
