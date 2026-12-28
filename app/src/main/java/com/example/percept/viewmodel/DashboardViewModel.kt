package com.example.percept.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.percept.model.CognitiveModuleSummary
import com.example.percept.model.FeaturedProtocol
import com.example.percept.model.SessionRecord
import com.example.percept.model.UserProfile
import com.example.percept.repository.AppContainer
import com.example.percept.repository.UserRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardUiState(
    val profile: UserProfile = UserProfile(),
    val featuredProtocol: FeaturedProtocol = FeaturedProtocol(),
    val modules: List<CognitiveModuleSummary> = emptyList(),
    val recentSessions: List<SessionRecord> = emptyList()
)

class DashboardViewModel(
    userRepository: UserRepository = AppContainer.userRepository
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        userRepository.userProfile,
        userRepository.featuredProtocol,
        userRepository.cognitiveModules,
        userRepository.recentSessions
    ) { profile, protocol, modules, sessions ->
        DashboardUiState(
            profile = profile,
            featuredProtocol = protocol,
            modules = modules,
            recentSessions = sessions
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(
            profile = userRepository.userProfile.value,
            featuredProtocol = userRepository.featuredProtocol.value,
            modules = userRepository.cognitiveModules.value,
            recentSessions = userRepository.recentSessions.value
        )
    )
}
