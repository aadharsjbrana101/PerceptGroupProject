package com.example.percept.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.percept.model.ExperimentResult
import com.example.percept.repository.AppContainer
import com.example.percept.repository.UserRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ResultsUiState(
    val result: ExperimentResult? = null,
    val previousResult: ExperimentResult? = null
)

class ResultsViewModel(
    private val userRepository: UserRepository = AppContainer.userRepository
) : ViewModel() {

    val uiState: StateFlow<ResultsUiState> = userRepository.latestResult
        .map { latest ->
            ResultsUiState(
                result = latest,
                previousResult = latest?.let { userRepository.getPreviousResultForModule(it) }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = userRepository.latestResult.value?.let {
                ResultsUiState(it, userRepository.getPreviousResultForModule(it))
            } ?: ResultsUiState()
        )
}
