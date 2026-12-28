package com.example.percept.repository

import com.example.percept.model.AuthUser
import com.example.percept.model.CognitiveModuleSummary
import com.example.percept.model.DisplayThemeMode
import com.example.percept.model.ExperimentCatalog
import com.example.percept.model.ExperimentResult
import com.example.percept.model.FeaturedProtocol
import com.example.percept.model.ModuleType
import com.example.percept.model.SessionRecord
import com.example.percept.model.UserProfile
import com.example.percept.model.UserSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

interface UserRepository {
    val userProfile: StateFlow<UserProfile>
    val userSettings: StateFlow<UserSettings>
    val experimentResults: StateFlow<List<ExperimentResult>>
    val latestResult: StateFlow<ExperimentResult?>
    val recentSessions: StateFlow<List<SessionRecord>>
    val cognitiveModules: StateFlow<List<CognitiveModuleSummary>>
    val featuredProtocol: StateFlow<FeaturedProtocol>

    fun syncWithAuthUser(authUser: AuthUser, isNewRegistration: Boolean = false)
    fun updateProfile(fullName: String, cohort: String, researchTag: String)
    fun setSoundAndHaptics(enabled: Boolean)
    fun setSessionReminders(enabled: Boolean)
    fun setDisplayMode(mode: DisplayThemeMode)
    fun setAutoSyncTelemetry(enabled: Boolean)

    fun saveExperimentResult(result: ExperimentResult): Result<Unit>
    fun deleteExperimentResult(resultId: String)
    fun setActiveResult(result: ExperimentResult)
    fun getPreviousResultForModule(current: ExperimentResult): ExperimentResult?
    fun getBestResultForModule(type: ModuleType): ExperimentResult?
    fun resetSessionData()
}

class LocalUserRepository(
    private val storageStore: LocalStorageStore = LocalStorageStore()
) : UserRepository {

    private val initialProfile = storageStore.loadProfile() ?: UserProfile()
    private val initialSettings = storageStore.loadSettings() ?: UserSettings()
    private val initialResults = storageStore.loadResults().sortedByDescending { it.timestampMillis }

    private val _userProfile = MutableStateFlow(recalculateProfileStats(initialProfile, initialResults))
    override val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _userSettings = MutableStateFlow(initialSettings)
    override val userSettings: StateFlow<UserSettings> = _userSettings.asStateFlow()

    private val _experimentResults = MutableStateFlow(initialResults)
    override val experimentResults: StateFlow<List<ExperimentResult>> = _experimentResults.asStateFlow()

    private val _latestResult = MutableStateFlow(initialResults.firstOrNull())
    override val latestResult: StateFlow<ExperimentResult?> = _latestResult.asStateFlow()

    private val _recentSessions = MutableStateFlow(buildSessionRecords(initialResults))
    override val recentSessions: StateFlow<List<SessionRecord>> = _recentSessions.asStateFlow()

    private val _cognitiveModules = MutableStateFlow(buildModuleSummaries(initialResults))
    override val cognitiveModules: StateFlow<List<CognitiveModuleSummary>> = _cognitiveModules.asStateFlow()

    private val _featuredProtocol = MutableStateFlow(buildFeaturedProtocol(initialResults))
    override val featuredProtocol: StateFlow<FeaturedProtocol> = _featuredProtocol.asStateFlow()

    override fun syncWithAuthUser(authUser: AuthUser, isNewRegistration: Boolean) {
        val updated = _userProfile.value.copy(
            uid = authUser.uid,
            fullName = authUser.fullName,
            email = authUser.email,
            cohort = authUser.cohort,
            isVerified = true
        )
        val synced = recalculateProfileStats(updated, _experimentResults.value)
        _userProfile.value = synced
        storageStore.saveProfile(synced)
    }

    override fun updateProfile(fullName: String, cohort: String, researchTag: String) {
        _userProfile.update { current ->
            val next = current.copy(
                fullName = fullName.trim().ifBlank { current.fullName },
                cohort = cohort.trim().ifBlank { current.cohort },
                researchTag = researchTag.trim().ifBlank { current.researchTag }
            )
            storageStore.saveProfile(next)
            next
        }
    }

    override fun setSoundAndHaptics(enabled: Boolean) {
        _userSettings.update { current ->
            current.copy(soundAndHapticFeedback = enabled).also(storageStore::saveSettings)
        }
    }

    override fun setSessionReminders(enabled: Boolean) {
        _userSettings.update { current ->
            current.copy(sessionReminders = enabled).also(storageStore::saveSettings)
        }
    }

    override fun setDisplayMode(mode: DisplayThemeMode) {
        _userSettings.update { current ->
            current.copy(displayMode = mode).also(storageStore::saveSettings)
        }
    }

    override fun setAutoSyncTelemetry(enabled: Boolean) {
        _userSettings.update { current ->
            current.copy(autoSyncTelemetry = enabled).also(storageStore::saveSettings)
        }
    }

    override fun saveExperimentResult(result: ExperimentResult): Result<Unit> {
        val updatedList = (listOf(result) + _experimentResults.value)
            .sortedByDescending { it.timestampMillis }
        val saved = storageStore.saveResults(updatedList)
        if (!saved) {
            return Result.failure(IllegalStateException("Unable to persist experiment result locally."))
        }
        _experimentResults.value = updatedList
        _latestResult.value = result
        refreshDerivedFlows(updatedList)
        return Result.success(Unit)
    }

    override fun deleteExperimentResult(resultId: String) {
        val updatedList = _experimentResults.value.filterNot { it.id == resultId }
        storageStore.saveResults(updatedList)
        _experimentResults.value = updatedList
        if (_latestResult.value?.id == resultId) {
            _latestResult.value = updatedList.firstOrNull()
        }
        refreshDerivedFlows(updatedList)
    }

    override fun setActiveResult(result: ExperimentResult) {
        _latestResult.value = result
    }

    override fun getPreviousResultForModule(current: ExperimentResult): ExperimentResult? {
        return _experimentResults.value
            .filter { it.moduleType == current.moduleType && it.id != current.id }
            .maxByOrNull { it.timestampMillis }
    }

    override fun getBestResultForModule(type: ModuleType): ExperimentResult? {
        val matches = _experimentResults.value.filter { it.moduleType == type }
        return if (type == ModuleType.REACTION) {
            matches.filter { (it.fastestLatencyMs ?: it.avgLatencyMs ?: 0) > 0 }
                .minByOrNull { it.fastestLatencyMs ?: it.avgLatencyMs ?: Int.MAX_VALUE }
                ?: matches.maxByOrNull { it.score }
        } else {
            matches.maxByOrNull { it.score }
        }
    }

    override fun resetSessionData() {
        storageStore.saveResults(emptyList())
        _experimentResults.value = emptyList()
        _latestResult.value = null
        refreshDerivedFlows(emptyList())
    }

    private fun refreshDerivedFlows(results: List<ExperimentResult>) {
        val updatedProfile = recalculateProfileStats(_userProfile.value, results)
        _userProfile.value = updatedProfile
        storageStore.saveProfile(updatedProfile)
        _recentSessions.value = buildSessionRecords(results)
        _cognitiveModules.value = buildModuleSummaries(results)
        _featuredProtocol.value = buildFeaturedProtocol(results)
    }

    private fun recalculateProfileStats(
        base: UserProfile,
        results: List<ExperimentResult>
    ): UserProfile {
        if (results.isEmpty()) {
            return base.copy(
                experimentsCompleted = 0,
                totalProfileExperiments = 0,
                dayStreak = 0,
                synapseMtr = 0,
                averageScore = 0,
                overallAccuracy = 0.0,
                bestLatencyMs = 0
            )
        }
        val avgScore = results.map { it.score }.average().roundToInt()
        val avgAcc = ((results.map { it.accuracyPercent }.average()) * 10.0).roundToInt() / 10.0
        val bestLatency = results.mapNotNull { it.fastestLatencyMs ?: it.avgLatencyMs }
            .filter { it > 0 }
            .minOrNull() ?: 0
        val streak = calculateConsecutiveDayStreak(results.map { it.timestampMillis })
        val synapseIndex = (avgScore * 0.85 + results.size * 12).roundToInt().coerceAtMost(1000)

        return base.copy(
            experimentsCompleted = results.size,
            totalProfileExperiments = results.size,
            dayStreak = streak,
            synapseMtr = synapseIndex,
            averageScore = avgScore,
            overallAccuracy = avgAcc,
            bestLatencyMs = bestLatency
        )
    }

    private fun buildSessionRecords(results: List<ExperimentResult>): List<SessionRecord> {
        val formatter = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
        return results.take(5).map { r ->
            val title = ExperimentCatalog.byType(r.moduleType).title
            SessionRecord(
                id = r.id,
                moduleType = r.moduleType,
                title = title,
                timestampLabel = formatter.format(Date(r.timestampMillis)),
                primaryResult = "${r.score} pts",
                secondaryResult = r.summaryMetricLabel,
                tag = if (r.score >= 850) "Peak" else null
            )
        }
    }

    private fun buildModuleSummaries(results: List<ExperimentResult>): List<CognitiveModuleSummary> {
        val reactionBest = results.filter { it.moduleType == ModuleType.REACTION }
            .mapNotNull { it.fastestLatencyMs ?: it.avgLatencyMs }
            .minOrNull()
        val memoryBest = results.filter { it.moduleType == ModuleType.MEMORY }.maxOfOrNull { it.score }
        val focusBest = results.filter { it.moduleType == ModuleType.FOCUS }.maxOfOrNull { it.accuracyPercent }
        val patternBest = results.filter { it.moduleType == ModuleType.PATTERN }.maxOfOrNull { it.score }

        return listOf(
            CognitiveModuleSummary(
                type = ModuleType.REACTION,
                title = "Reaction Test",
                subtitle = "Speed • Visual stimuli",
                badgeValue = reactionBest?.let { "$it ms" } ?: "Ready"
            ),
            CognitiveModuleSummary(
                type = ModuleType.MEMORY,
                title = "Memory Challenge",
                subtitle = "Memory • Sequence recall",
                badgeValue = memoryBest?.let { "$it pts" } ?: "Ready"
            ),
            CognitiveModuleSummary(
                type = ModuleType.FOCUS,
                title = "Focus Finder",
                subtitle = "Attention • Selective",
                badgeValue = focusBest?.let { "${it.roundToInt()}%" } ?: "Ready"
            ),
            CognitiveModuleSummary(
                type = ModuleType.PATTERN,
                title = "Pattern Recognition",
                subtitle = "Logic • Inductive",
                badgeValue = patternBest?.let { "$it pts" } ?: "Ready"
            )
        )
    }

    private fun buildFeaturedProtocol(results: List<ExperimentResult>): FeaturedProtocol {
        val completedTypes = results.map { it.moduleType }.toSet()
        val nextModule = ModuleType.entries.firstOrNull { it !in completedTypes } ?: ModuleType.MEMORY
        val descriptor = ExperimentCatalog.byType(nextModule)
        return FeaturedProtocol(
            title = descriptor.title,
            stageLabel = "${completedTypes.size} of 4 Modules",
            description = descriptor.shortDescription,
            targetLabel = descriptor.categoryTag,
            tierLabel = descriptor.estimatedDuration
        )
    }

    companion object {
        internal fun calculateConsecutiveDayStreak(
            timestampsMillis: List<Long>,
            zoneId: ZoneId = ZoneId.systemDefault(),
            today: LocalDate = LocalDate.now(zoneId)
        ): Int {
            if (timestampsMillis.isEmpty()) return 0
            val activeDays = timestampsMillis
                .map { Instant.ofEpochMilli(it).atZone(zoneId).toLocalDate() }
                .toSet()

            val startDay = when {
                today in activeDays -> today
                today.minusDays(1) in activeDays -> today.minusDays(1)
                else -> return 0
            }

            var streak = 0
            var cursor = startDay
            while (cursor in activeDays) {
                streak += 1
                cursor = cursor.minusDays(1)
            }
            return streak
        }
    }
}
