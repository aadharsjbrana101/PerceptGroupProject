package com.example.percept

import com.example.percept.model.DisplayThemeMode
import com.example.percept.repository.LocalAuthRepository
import com.example.percept.repository.LocalUserRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PerceptRepositoryTest {

    @Test
    fun loginWithSeededStudentSucceedsAndUpdatesProfile() = runBlocking {
        val userRepo = LocalUserRepository()
        val authRepo = LocalAuthRepository(userRepo)

        val result = authRepo.login("alex.chen@student.university.edu", "Percept123!")

        assertTrue(result.isSuccess)
        assertNotNull(authRepo.currentUser.value)
        assertEquals("Alex Chen", userRepo.userProfile.value.fullName)
    }

    @Test
    fun registerNewStudentCreatesAccountAndResetsMetrics() = runBlocking {
        val userRepo = LocalUserRepository()
        val authRepo = LocalAuthRepository(userRepo)

        val result = authRepo.register(
            fullName = "Prashna Poudel",
            email = "prashna@university.edu",
            cohort = "BSc Computing • 2026",
            password = "Password123"
        )

        assertTrue(result.isSuccess)
        assertEquals("Prashna Poudel", userRepo.userProfile.value.fullName)
        assertEquals(0, userRepo.userProfile.value.experimentsCompleted)

        authRepo.logout()
        assertNull(authRepo.currentUser.value)
    }

    @Test
    fun settingsAndProfileUpdateReflectInStateFlow() {
        val userRepo = LocalUserRepository()

        userRepo.updateProfile("Aadhar Rana", "BSc CS • 2026", "Neuro Lab")
        userRepo.setDisplayMode(DisplayThemeMode.HIGH_CONTRAST)
        userRepo.setSoundAndHaptics(false)

        assertEquals("Aadhar Rana", userRepo.userProfile.value.fullName)
        assertEquals(DisplayThemeMode.HIGH_CONTRAST, userRepo.userSettings.value.displayMode)
        assertEquals(false, userRepo.userSettings.value.soundAndHapticFeedback)
    }

    @Test
    fun consecutiveDayStreakCountsOnlyContinuousDays() {
        val zone = java.time.ZoneOffset.UTC
        val today = java.time.LocalDate.of(2026, 12, 28)
        val tsToday = today.atStartOfDay(zone).toInstant().toEpochMilli()
        val tsYesterday = today.minusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val tsThreeDaysAgo = today.minusDays(3).atStartOfDay(zone).toInstant().toEpochMilli()

        assertEquals(
            0,
            LocalUserRepository.calculateConsecutiveDayStreak(emptyList(), zone, today)
        )
        assertEquals(
            2,
            LocalUserRepository.calculateConsecutiveDayStreak(
                listOf(tsToday, tsYesterday, tsThreeDaysAgo),
                zone,
                today
            )
        )
        assertEquals(
            0,
            LocalUserRepository.calculateConsecutiveDayStreak(
                listOf(tsThreeDaysAgo),
                zone,
                today
            )
        )
        assertEquals(
            1,
            LocalUserRepository.calculateConsecutiveDayStreak(
                listOf(tsYesterday),
                zone,
                today
            )
        )
    }

    @Test
    fun passwordHashIsDeterministicAndNonPlaintext() {
        val hash1 = LocalAuthRepository.hashPassword("Percept123!")
        val hash2 = LocalAuthRepository.hashPassword("Percept123!")
        assertEquals(hash1, hash2)
        assertTrue(hash1 != "Percept123!")
        assertEquals(64, hash1.length)
    }

    @Test
    fun reactionBestResultPrefersFastestLatency() {
        val userRepo = LocalUserRepository()
        val slower = com.example.percept.domain.ReactionScorer.buildResult(
            trials = listOf(com.example.percept.domain.ReactionTrialRecord(1, 260, false)),
            falseStartCount = 0,
            difficulty = com.example.percept.model.ExperimentDifficulty.STANDARD,
            durationSeconds = 4.0,
            timestampMillis = 1_000L
        )
        val faster = com.example.percept.domain.ReactionScorer.buildResult(
            trials = listOf(com.example.percept.domain.ReactionTrialRecord(1, 185, false)),
            falseStartCount = 0,
            difficulty = com.example.percept.model.ExperimentDifficulty.STANDARD,
            durationSeconds = 3.5,
            timestampMillis = 2_000L
        )
        userRepo.saveExperimentResult(slower)
        userRepo.saveExperimentResult(faster)

        val best = userRepo.getBestResultForModule(com.example.percept.model.ModuleType.REACTION)
        assertNotNull(best)
        assertEquals(185, best?.fastestLatencyMs)
    }
}
