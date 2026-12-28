package com.example.percept.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.percept.model.ExperimentCatalog
import com.example.percept.model.ExperimentCategory
import com.example.percept.model.ExperimentDescriptor
import com.example.percept.model.ExperimentDifficulty
import com.example.percept.model.ModuleType
import com.example.percept.repository.AppContainer
import com.example.percept.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class ExperimentHubUiState(
    val selectedCategory: ExperimentCategory? = null,
    val selectedDifficulty: Map<ModuleType, ExperimentDifficulty> = ModuleType.entries.associateWith {
        ExperimentDifficulty.STANDARD
    },
    val completedModules: Set<ModuleType> = emptySet(),
    val bestScores: Map<ModuleType, Int> = emptyMap(),
    val descriptors: List<ExperimentDescriptor> = ExperimentCatalog.all
) {
    val filteredDescriptors: List<ExperimentDescriptor>
        get() = if (selectedCategory == null) {
            descriptors
        } else {
            descriptors.filter { it.category == selectedCategory }
        }
}

class ExperimentHubViewModel(
    userRepository: UserRepository = AppContainer.userRepository
) : ViewModel() {

    private val selectedCategory = MutableStateFlow<ExperimentCategory?>(null)
    private val selectedDifficulties = MutableStateFlow(
        ModuleType.entries.associateWith { ExperimentDifficulty.STANDARD }
    )

    val uiState: StateFlow<ExperimentHubUiState> = combine(
        selectedCategory,
        selectedDifficulties,
        userRepository.experimentResults
    ) { category, difficulties, results ->
        val completed = results.map { it.moduleType }.toSet()
        val bestMap = ModuleType.entries.mapNotNull { type ->
            val max = results.filter { it.moduleType == type }.maxOfOrNull { it.score }
            max?.let { type to it }
        }.toMap()
        ExperimentHubUiState(
            selectedCategory = category,
            selectedDifficulty = difficulties,
            completedModules = completed,
            bestScores = bestMap
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExperimentHubUiState()
    )

    fun selectCategory(category: ExperimentCategory?) {
        selectedCategory.value = category
    }

    fun selectDifficulty(moduleType: ModuleType, difficulty: ExperimentDifficulty) {
        selectedDifficulties.update { current ->
            current + (moduleType to difficulty)
        }
    }
}
