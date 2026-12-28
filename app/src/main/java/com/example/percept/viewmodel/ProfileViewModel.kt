package com.example.percept.viewmodel

import androidx.lifecycle.ViewModel
import com.example.percept.model.UserProfile
import com.example.percept.model.UserSettings
import com.example.percept.repository.AppContainer
import com.example.percept.repository.AuthRepository
import com.example.percept.repository.UserRepository
import kotlinx.coroutines.flow.StateFlow

class ProfileViewModel(
    private val userRepository: UserRepository = AppContainer.userRepository,
    private val authRepository: AuthRepository = AppContainer.authRepository
) : ViewModel() {

    val userProfile: StateFlow<UserProfile> = userRepository.userProfile
    val userSettings: StateFlow<UserSettings> = userRepository.userSettings

    fun updateProfile(fullName: String, cohort: String, researchTag: String) {
        userRepository.updateProfile(fullName, cohort, researchTag)
    }

    fun toggleSoundAndHaptics(enabled: Boolean) {
        userRepository.setSoundAndHaptics(enabled)
    }

    fun toggleSessionReminders(enabled: Boolean) {
        userRepository.setSessionReminders(enabled)
    }

    fun resetSessionData() {
        userRepository.resetSessionData()
    }

    fun logout(onLoggedOut: () -> Unit) {
        authRepository.logout()
        onLoggedOut()
    }
}
