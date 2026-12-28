package com.example.percept.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.percept.domain.PatternAnswerOutcome
import com.example.percept.domain.PatternGenerator
import com.example.percept.domain.PatternPuzzle
import com.example.percept.model.ExperimentDifficulty
import com.example.percept.repository.AppContainer
import com.example.percept.repository.UserRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PatternRecognitionUiState(
    val difficulty: ExperimentDifficulty = ExperimentDifficulty.STANDARD,
    val puzzles: List<PatternPuzzle> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: String? = null,
    val submittedOutcome: PatternAnswerOutcome? = null,
    val outcomes: List<PatternAnswerOutcome> = emptyList(),
    val validationMessage: String? = null,
    val saveError: String? = null
) {
    val currentPuzzle: PatternPuzzle? get() = puzzles.getOrNull(currentIndex)
    val totalPuzzles: Int get() = puzzles.size
}

class PatternRecognitionViewModel(
    private val userRepository: UserRepository = AppContainer.userRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PatternRecognitionUiState())
    val uiState: StateFlow<PatternRecognitionUiState> = _uiState.asStateFlow()

    private var sessionStartNano: Long = 0L
    private var submitting = false
    private var startedDifficulty: ExperimentDifficulty? = null

    fun startSession(difficulty: ExperimentDifficulty) {
        if (startedDifficulty == difficulty) return
        startedDifficulty = difficulty
        sessionStartNano = System.nanoTime()
        submitting = false
        val puzzles = PatternGenerator.generateSessionPuzzles(difficulty)
        _uiState.value = PatternRecognitionUiState(
            difficulty = difficulty,
            puzzles = puzzles,
            currentIndex = 0
        )
    }

    fun selectOption(option: String) {
        val state = _uiState.value
        if (state.submittedOutcome != null || submitting) return
        _uiState.value = state.copy(
            selectedOption = option,
            validationMessage = null
        )
    }

    fun submitAnswer(onSessionCompleted: () -> Unit) {
        val state = _uiState.value
        val puzzle = state.currentPuzzle ?: return
        if (submitting || state.submittedOutcome != null) return

        val chosen = state.selectedOption
        if (chosen == null) {
            _uiState.value = state.copy(
                validationMessage = "Select an answer option before submitting."
            )
            return
        }

        submitting = true
        val outcome = PatternAnswerOutcome(
            puzzleNumber = puzzle.puzzleNumber,
            selectedOption = chosen,
            correctOption = puzzle.correctOption,
            isCorrect = chosen == puzzle.correctOption
        )
        val updatedOutcomes = state.outcomes + outcome

        _uiState.value = state.copy(
            submittedOutcome = outcome,
            outcomes = updatedOutcomes,
            validationMessage = null
        )

        viewModelScope.launch {
            delay(1150L)
            if (state.currentIndex + 1 >= state.totalPuzzles) {
                val durationSec = ((System.nanoTime() - sessionStartNano) / 1_000_000_000.0)
                    .coerceAtLeast(1.0)
                val result = PatternGenerator.buildResult(
                    outcomes = updatedOutcomes,
                    difficulty = state.difficulty,
                    durationSeconds = durationSec
                )
                userRepository.saveExperimentResult(result)
                    .onSuccess { onSessionCompleted() }
                    .onFailure { err ->
                        submitting = false
                        _uiState.value = _uiState.value.copy(saveError = err.message)
                    }
            } else {
                submitting = false
                _uiState.value = _uiState.value.copy(
                    currentIndex = state.currentIndex + 1,
                    selectedOption = null,
                    submittedOutcome = null
                )
            }
        }
    }
}
