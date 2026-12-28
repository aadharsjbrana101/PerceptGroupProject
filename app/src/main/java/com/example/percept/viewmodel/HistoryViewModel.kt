package com.example.percept.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.percept.model.ExperimentResult
import com.example.percept.model.ModuleType
import com.example.percept.repository.AppContainer
import com.example.percept.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class HistorySortOrder(val label: String) {
    MOST_RECENT("Most Recent"),
    HIGHEST_SCORE("Highest Score")
}

data class HistoryUiState(
    val selectedFilter: ModuleType? = null,
    val sortOrder: HistorySortOrder = HistorySortOrder.MOST_RECENT,
    val totalSavedCount: Int = 0,
    val items: List<ExperimentResult> = emptyList(),
    val latestComparisonPair: Pair<ExperimentResult, ExperimentResult>? = null
)

class HistoryViewModel(
    private val userRepository: UserRepository = AppContainer.userRepository
) : ViewModel() {

    private val selectedFilter = MutableStateFlow<ModuleType?>(null)
    private val sortOrder = MutableStateFlow(HistorySortOrder.MOST_RECENT)

    val uiState: StateFlow<HistoryUiState> = combine(
        selectedFilter,
        sortOrder,
        userRepository.experimentResults
    ) { filter, sort, allResults ->
        val filtered = if (filter == null) allResults else allResults.filter { it.moduleType == filter }
        val sorted = when (sort) {
            HistorySortOrder.MOST_RECENT -> filtered.sortedByDescending { it.timestampMillis }
            HistorySortOrder.HIGHEST_SCORE -> filtered.sortedByDescending { it.score }
        }
        val comparison = if (filter != null) {
            val byTime = filtered.sortedByDescending { it.timestampMillis }
            if (byTime.size >= 2) byTime[0] to byTime[1] else null
        } else {
            null
        }
        HistoryUiState(
            selectedFilter = filter,
            sortOrder = sort,
            totalSavedCount = allResults.size,
            items = sorted,
            latestComparisonPair = comparison
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HistoryUiState(
            totalSavedCount = userRepository.experimentResults.value.size,
            items = userRepository.experimentResults.value
        )
    )

    fun selectFilter(moduleType: ModuleType?) {
        selectedFilter.value = moduleType
    }

    fun toggleSortOrder() {
        sortOrder.value = if (sortOrder.value == HistorySortOrder.MOST_RECENT) {
            HistorySortOrder.HIGHEST_SCORE
        } else {
            HistorySortOrder.MOST_RECENT
        }
    }

    fun openResult(result: ExperimentResult) {
        userRepository.setActiveResult(result)
    }

    fun deleteResult(resultId: String) {
        userRepository.deleteExperimentResult(resultId)
    }
}
