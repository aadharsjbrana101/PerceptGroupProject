package com.example.percept.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.percept.domain.ReactionScorer
import com.example.percept.domain.ReactionTrialRecord
import com.example.percept.model.ExperimentDifficulty
import com.example.percept.repository.AppContainer
import com.example.percept.repository.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class ReactionPhase {
    WAITING_FOR_STIMULUS,
    STIMULUS_ACTIVE,
    FALSE_START,
    TRIAL_FEEDBACK,
    PAUSED
}

data class ReactionTestUiState(
    val difficulty: ExperimentDifficulty = ExperimentDifficulty.STANDARD,
    val phase: ReactionPhase = ReactionPhase.WAITING_FOR_STIMULUS,
    val currentTrial: Int = 1,
    val totalTrials: Int = ReactionScorer.TOTAL_TRIALS,
    val lastReactionMs: Int? = null,
    val completedTrials: List<ReactionTrialRecord> = emptyList(),
    val falseStarts: Int = 0,
    val saveError: String? = null
)

class ReactionTestViewModel(
    private val userRepository: UserRepository = AppContainer.userRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReactionTestUiState())
    val uiState: StateFlow<ReactionTestUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var stimulusStartNano: Long = 0L
    private var sessionStartNano: Long = 0L
    private var tapLocked = false
    private var startedDifficulty: ExperimentDifficulty? = null

    fun startSession(difficulty: ExperimentDifficulty) {
        if (startedDifficulty == difficulty) return
        startedDifficulty = difficulty
        timerJob?.cancel()
        sessionStartNano = System.nanoTime()
        tapLocked = false
        _uiState.value = ReactionTestUiState(
            difficulty = difficulty,
            phase = ReactionPhase.WAITING_FOR_STIMULUS,
            currentTrial = 1
        )
        scheduleStimulus(difficulty)
    }

    private fun scheduleStimulus(difficulty: ExperimentDifficulty) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(phase = ReactionPhase.WAITING_FOR_STIMULUS)
            delay(ReactionScorer.randomDelayMs(difficulty))
            stimulusStartNano = System.nanoTime()
            tapLocked = false
            _uiState.value = _uiState.value.copy(phase = ReactionPhase.STIMULUS_ACTIVE)
        }
    }

    fun onStimulusTap(onSessionCompleted: () -> Unit) {
        if (tapLocked) return
        val state = _uiState.value
        when (state.phase) {
            ReactionPhase.WAITING_FOR_STIMULUS -> {
                tapLocked = true
                timerJob?.cancel()
                val newFalseStarts = state.falseStarts + 1
                _uiState.value = state.copy(
                    phase = ReactionPhase.FALSE_START,
                    falseStarts = newFalseStarts
                )
                timerJob = viewModelScope.launch {
                    delay(1000L)
                    tapLocked = false
                    scheduleStimulus(state.difficulty)
                }
            }

            ReactionPhase.STIMULUS_ACTIVE -> {
                tapLocked = true
                val elapsedMs = ((System.nanoTime() - stimulusStartNano) / 1_000_000L)
                    .toInt()
                    .coerceAtLeast(1)

                val record = ReactionTrialRecord(
                    trialNumber = state.currentTrial,
                    reactionMs = elapsedMs,
                    isFalseStart = false
                )
                val updatedTrials = state.completedTrials + record

                if (state.currentTrial >= state.totalTrials) {
                    val totalDurationSec = ((System.nanoTime() - sessionStartNano) / 1_000_000_000.0)
                        .coerceAtLeast(1.0)
                    val result = ReactionScorer.buildResult(
                        trials = updatedTrials,
                        falseStartCount = state.falseStarts,
                        difficulty = state.difficulty,
                        durationSeconds = totalDurationSec
                    )
                    userRepository.saveExperimentResult(result)
                        .onSuccess {
                            _uiState.value = state.copy(
                                lastReactionMs = elapsedMs,
                                completedTrials = updatedTrials,
                                phase = ReactionPhase.TRIAL_FEEDBACK
                            )
                            onSessionCompleted()
                        }
                        .onFailure { err ->
                            _uiState.value = state.copy(saveError = err.message)
                        }
                } else {
                    _uiState.value = state.copy(
                        phase = ReactionPhase.TRIAL_FEEDBACK,
                        lastReactionMs = elapsedMs,
                        completedTrials = updatedTrials
                    )
                    timerJob = viewModelScope.launch {
                        delay(850L)
                        tapLocked = false
                        _uiState.value = _uiState.value.copy(currentTrial = state.currentTrial + 1)
                        scheduleStimulus(state.difficulty)
                    }
                }
            }

            else -> Unit
        }
    }

    fun togglePause() {
        val state = _uiState.value
        if (state.phase == ReactionPhase.PAUSED) {
            tapLocked = false
            scheduleStimulus(state.difficulty)
        } else if (state.phase == ReactionPhase.WAITING_FOR_STIMULUS || state.phase == ReactionPhase.STIMULUS_ACTIVE) {
            timerJob?.cancel()
            _uiState.value = state.copy(phase = ReactionPhase.PAUSED)
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
