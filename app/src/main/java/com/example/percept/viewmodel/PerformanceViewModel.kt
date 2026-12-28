package com.example.percept.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.percept.model.AnalyticsTimeRange
import com.example.percept.model.ExperimentCatalog
import com.example.percept.model.ExperimentResult
import com.example.percept.model.ModuleType
import com.example.percept.repository.AppContainer
import com.example.percept.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class ChartPoint(
    val label: String,
    val score: Int
)

data class SkillScoreRow(
    val moduleType: ModuleType,
    val title: String,
    val bestScore: Int
)

data class PerformanceUiState(
    val selectedRange: AnalyticsTimeRange = AnalyticsTimeRange.LAST_7_DAYS,
    val totalExperiments: Int = 0,
    val averageAccuracy: Double = 0.0,
    val bestReactionMs: Int? = null,
    val averageScore: Int = 0,
    val chartPoints: List<ChartPoint> = emptyList(),
    val skillScores: List<SkillScoreRow> = emptyList(),
    val strongestModule: ModuleType? = null,
    val recommendedModule: ModuleType = ModuleType.MEMORY
)

class PerformanceViewModel(
    userRepository: UserRepository = AppContainer.userRepository
) : ViewModel() {

    private val timeRange = MutableStateFlow(AnalyticsTimeRange.LAST_7_DAYS)

    val uiState: StateFlow<PerformanceUiState> = combine(
        timeRange,
        userRepository.experimentResults
    ) { range, results ->
        buildState(range, results)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildState(AnalyticsTimeRange.LAST_7_DAYS, userRepository.experimentResults.value)
    )

    fun selectTimeRange(range: AnalyticsTimeRange) {
        timeRange.value = range
    }

    private fun buildState(
        range: AnalyticsTimeRange,
        allResults: List<ExperimentResult>
    ): PerformanceUiState {
        val now = System.currentTimeMillis()
        val cutoff = when (range) {
            AnalyticsTimeRange.LAST_7_DAYS -> now - 7L * 24 * 60 * 60 * 1000
            AnalyticsTimeRange.DAYS_30 -> now - 30L * 24 * 60 * 60 * 1000
            AnalyticsTimeRange.ALL_TIME -> 0L
        }
        val filtered = allResults.filter { it.timestampMillis >= cutoff }
        if (filtered.isEmpty()) {
            return PerformanceUiState(
                selectedRange = range,
                skillScores = ModuleType.entries.map { type ->
                    SkillScoreRow(type, ExperimentCatalog.byType(type).title, 0)
                }
            )
        }

        val avgAcc = ((filtered.map { it.accuracyPercent }.average()) * 10.0).roundToInt() / 10.0
        val avgScore = filtered.map { it.score }.average().roundToInt()
        val bestReaction = filtered.mapNotNull { it.fastestLatencyMs ?: it.avgLatencyMs }.minOrNull()

        val formatter = SimpleDateFormat("MM/dd", Locale.getDefault())
        val points = filtered
            .sortedBy { it.timestampMillis }
            .groupBy { formatter.format(Date(it.timestampMillis)) }
            .entries
            .toList()
            .takeLast(7)
            .map { (dayLabel, dayResults) ->
                ChartPoint(
                    label = dayLabel,
                    score = dayResults.map { it.score }.average().roundToInt()
                )
            }

        val skillRows = ModuleType.entries.map { type ->
            val best = filtered.filter { it.moduleType == type }.maxOfOrNull { it.score } ?: 0
            SkillScoreRow(type, ExperimentCatalog.byType(type).title, best)
        }

        val strongest = skillRows.filter { it.bestScore > 0 }.maxByOrNull { it.bestScore }?.moduleType
        val recommended = skillRows.minByOrNull { it.bestScore }?.moduleType ?: ModuleType.MEMORY

        return PerformanceUiState(
            selectedRange = range,
            totalExperiments = filtered.size,
            averageAccuracy = avgAcc,
            bestReactionMs = bestReaction,
            averageScore = avgScore,
            chartPoints = points,
            skillScores = skillRows,
            strongestModule = strongest,
            recommendedModule = recommended
        )
    }
}
