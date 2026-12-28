package com.example.percept.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.percept.domain.FocusCellItem
import com.example.percept.domain.FocusFinderGenerator
import com.example.percept.domain.FocusRoundBoard
import com.example.percept.domain.FocusRoundOutcome
import com.example.percept.model.ExperimentDifficulty
import com.example.percept.repository.AppContainer
import com.example.percept.repository.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FocusFinderUiState(
    val difficulty: ExperimentDifficulty = ExperimentDifficulty.STANDARD,
    val roundNumber: Int = 1,
    val totalRounds: Int = FocusFinderGenerator.TOTAL_ROUNDS,
    val board: FocusRoundBoard? = null,
    val secondsRemaining: Int = 20,
    val falseTapsThisRound: Int = 0,
    val lastWrongCellId: Int? = null,
    val statusFeedback: String? = null,
    val completedOutcomes: List<FocusRoundOutcome> = emptyList(),
    val saveError: String? = null
)

class FocusFinderViewModel(
    private val userRepository: UserRepository = AppContainer.userRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FocusFinderUiState())
    val uiState: StateFlow<FocusFinderUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var sessionStartNano: Long = 0L
    private var roundStartNano: Long = 0L
    private var finishingRound = false
    private var startedDifficulty: ExperimentDifficulty? = null
    private var onCompletedCallback: (() -> Unit)? = null

    fun startSession(difficulty: ExperimentDifficulty, onSessionCompleted: () -> Unit) {
        onCompletedCallback = onSessionCompleted
        if (startedDifficulty == difficulty) return
        startedDifficulty = difficulty
        timerJob?.cancel()
        sessionStartNano = System.nanoTime()
        finishingRound = false
        _uiState.value = FocusFinderUiState(difficulty = difficulty)
        startRound(1, difficulty, emptyList())
    }

    private fun startRound(
        roundNumber: Int,
        difficulty: ExperimentDifficulty,
        priorOutcomes: List<FocusRoundOutcome>
    ) {
        timerJob?.cancel()
        finishingRound = false
        roundStartNano = System.nanoTime()
        val board = FocusFinderGenerator.generateRound(roundNumber, difficulty)

        _uiState.value = FocusFinderUiState(
            difficulty = difficulty,
            roundNumber = roundNumber,
            totalRounds = FocusFinderGenerator.TOTAL_ROUNDS,
            board = board,
            secondsRemaining = board.timeLimitSeconds,
            falseTapsThisRound = 0,
            lastWrongCellId = null,
            statusFeedback = null,
            completedOutcomes = priorOutcomes
        )

        timerJob = viewModelScope.launch {
            var remaining = board.timeLimitSeconds
            while (remaining > 0) {
                delay(1000L)
                remaining -= 1
                _uiState.value = _uiState.value.copy(secondsRemaining = remaining)
            }
            finishCurrentRound(timedOut = true)
        }
    }

    fun onCellTap(cell: FocusCellItem) {
        val state = _uiState.value
        val board = state.board ?: return
        if (finishingRound || cell.isFound) return

        if (cell.isTarget) {
            val updatedCells = board.cells.map {
                if (it.id == cell.id) it.copy(isFound = true) else it
            }
            val updatedBoard = board.copy(cells = updatedCells)
            val foundCount = updatedCells.count { it.isTarget && it.isFound }
            _uiState.value = state.copy(
                board = updatedBoard,
                lastWrongCellId = null,
                statusFeedback = "Target matched ($foundCount/${board.targetCount})"
            )

            if (foundCount >= board.targetCount) {
                finishCurrentRound(timedOut = false)
            }
        } else {
            _uiState.value = state.copy(
                falseTapsThisRound = state.falseTapsThisRound + 1,
                lastWrongCellId = cell.id,
                statusFeedback = "Distractor tapped — match ${board.targetColor.label} ${board.targetShape.displayName}"
            )
        }
    }

    private fun finishCurrentRound(
        timedOut: Boolean
    ) {
        if (finishingRound) return
        finishingRound = true
        timerJob?.cancel()

        val state = _uiState.value
        val board = state.board ?: return
        val foundCount = board.cells.count { it.isTarget && it.isFound }
        val elapsedSec = ((System.nanoTime() - roundStartNano) / 1_000_000_000.0).coerceAtLeast(0.5)

        val outcome = FocusRoundOutcome(
            roundNumber = state.roundNumber,
            targetsFound = foundCount,
            totalTargets = board.targetCount,
            falseTaps = state.falseTapsThisRound,
            elapsedSeconds = elapsedSec
        )
        val updatedOutcomes = state.completedOutcomes + outcome

        _uiState.value = state.copy(
            statusFeedback = if (timedOut) "Time expired! Advancing..." else "Round cleared!",
            completedOutcomes = updatedOutcomes
        )

        timerJob = viewModelScope.launch {
            delay(750L)
            if (state.roundNumber >= state.totalRounds) {
                val totalSec = ((System.nanoTime() - sessionStartNano) / 1_000_000_000.0)
                    .coerceAtLeast(1.0)
                val result = FocusFinderGenerator.buildResult(
                    outcomes = updatedOutcomes,
                    difficulty = state.difficulty,
                    totalDurationSeconds = totalSec
                )
                userRepository.saveExperimentResult(result)
                    .onSuccess { onCompletedCallback?.invoke() }
                    .onFailure { err ->
                        finishingRound = false
                        _uiState.value = _uiState.value.copy(saveError = err.message)
                    }
            } else {
                startRound(
                    roundNumber = state.roundNumber + 1,
                    difficulty = state.difficulty,
                    priorOutcomes = updatedOutcomes
                )
            }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
