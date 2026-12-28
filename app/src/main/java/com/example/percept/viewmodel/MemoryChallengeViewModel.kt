package com.example.percept.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.percept.domain.MemoryChallengeGenerator
import com.example.percept.domain.MemoryRoundConfig
import com.example.percept.domain.MemoryRoundOutcome
import com.example.percept.model.ExperimentDifficulty
import com.example.percept.repository.AppContainer
import com.example.percept.repository.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class MemoryPhase {
    OBSERVING,
    RECALLING,
    ROUND_FEEDBACK
}

data class MemoryChallengeUiState(
    val difficulty: ExperimentDifficulty = ExperimentDifficulty.STANDARD,
    val roundNumber: Int = 1,
    val totalRounds: Int = MemoryChallengeGenerator.TOTAL_ROUNDS,
    val phase: MemoryPhase = MemoryPhase.OBSERVING,
    val gridSize: Int = 3,
    val expectedSequence: List<Int> = emptyList(),
    val activeHighlightedCell: Int? = null,
    val userSelections: List<Int> = emptyList(),
    val lastOutcome: MemoryRoundOutcome? = null,
    val completedOutcomes: List<MemoryRoundOutcome> = emptyList(),
    val validationMessage: String? = null,
    val saveError: String? = null
)

class MemoryChallengeViewModel(
    private val userRepository: UserRepository = AppContainer.userRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MemoryChallengeUiState())
    val uiState: StateFlow<MemoryChallengeUiState> = _uiState.asStateFlow()

    private var sequenceJob: Job? = null
    private var sessionStartNano: Long = 0L
    private var currentConfig: MemoryRoundConfig? = null
    private var submitting = false
    private var startedDifficulty: ExperimentDifficulty? = null

    fun startSession(difficulty: ExperimentDifficulty) {
        if (startedDifficulty == difficulty) return
        startedDifficulty = difficulty
        sequenceJob?.cancel()
        sessionStartNano = System.nanoTime()
        submitting = false
        _uiState.value = MemoryChallengeUiState(difficulty = difficulty)
        startRound(1, difficulty, emptyList())
    }

    private fun startRound(
        roundNumber: Int,
        difficulty: ExperimentDifficulty,
        priorOutcomes: List<MemoryRoundOutcome>
    ) {
        sequenceJob?.cancel()
        val config = MemoryChallengeGenerator.generateRound(roundNumber, difficulty)
        currentConfig = config
        submitting = false

        _uiState.value = MemoryChallengeUiState(
            difficulty = difficulty,
            roundNumber = roundNumber,
            totalRounds = MemoryChallengeGenerator.TOTAL_ROUNDS,
            phase = MemoryPhase.OBSERVING,
            gridSize = config.gridSize,
            expectedSequence = config.sequence,
            activeHighlightedCell = null,
            userSelections = emptyList(),
            completedOutcomes = priorOutcomes
        )

        sequenceJob = viewModelScope.launch {
            delay(450L)
            for (cell in config.sequence) {
                _uiState.value = _uiState.value.copy(activeHighlightedCell = cell)
                delay(config.stepDurationMs)
                _uiState.value = _uiState.value.copy(activeHighlightedCell = null)
                delay(220L)
            }
            _uiState.value = _uiState.value.copy(
                phase = MemoryPhase.RECALLING,
                activeHighlightedCell = null
            )
        }
    }

    fun onTileTap(cellIndex: Int) {
        val state = _uiState.value
        if (state.phase != MemoryPhase.RECALLING || submitting) return
        if (state.userSelections.size >= state.expectedSequence.size) return

        val nextSelections = state.userSelections + cellIndex
        _uiState.value = state.copy(
            userSelections = nextSelections,
            validationMessage = null
        )
    }

    fun clearSelections() {
        val state = _uiState.value
        if (state.phase != MemoryPhase.RECALLING || submitting) return
        _uiState.value = state.copy(userSelections = emptyList(), validationMessage = null)
    }

    fun undoLastSelection() {
        val state = _uiState.value
        if (state.phase != MemoryPhase.RECALLING || submitting) return
        if (state.userSelections.isNotEmpty()) {
            _uiState.value = state.copy(
                userSelections = state.userSelections.dropLast(1),
                validationMessage = null
            )
        }
    }

    fun submitRecall(onSessionCompleted: () -> Unit) {
        val state = _uiState.value
        if (state.phase != MemoryPhase.RECALLING || submitting) return
        if (state.userSelections.isEmpty()) {
            _uiState.value = state.copy(
                validationMessage = "Tap at least one tile from the sequence before submitting."
            )
            return
        }

        submitting = true
        val outcome = MemoryChallengeGenerator.evaluateRound(
            roundNumber = state.roundNumber,
            expected = state.expectedSequence,
            actual = state.userSelections
        )
        val updatedOutcomes = state.completedOutcomes + outcome

        _uiState.value = state.copy(
            phase = MemoryPhase.ROUND_FEEDBACK,
            lastOutcome = outcome,
            completedOutcomes = updatedOutcomes,
            validationMessage = null
        )

        sequenceJob = viewModelScope.launch {
            delay(1100L)
            if (state.roundNumber >= state.totalRounds) {
                val durationSec = ((System.nanoTime() - sessionStartNano) / 1_000_000_000.0)
                    .coerceAtLeast(1.0)
                val result = MemoryChallengeGenerator.buildResult(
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
                startRound(state.roundNumber + 1, state.difficulty, updatedOutcomes)
            }
        }
    }

    override fun onCleared() {
        sequenceJob?.cancel()
        super.onCleared()
    }
}
