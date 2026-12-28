package com.example.percept

import com.example.percept.domain.FocusFinderGenerator
import com.example.percept.domain.FocusRoundOutcome
import com.example.percept.domain.MemoryChallengeGenerator
import com.example.percept.domain.MemoryRoundOutcome
import com.example.percept.domain.PatternAnswerOutcome
import com.example.percept.domain.PatternGenerator
import com.example.percept.domain.ReactionScorer
import com.example.percept.domain.ReactionTrialRecord
import com.example.percept.model.ExperimentDifficulty
import com.example.percept.model.ModuleType
import com.example.percept.repository.LocalUserRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ExperimentEnginesTest {

    @Test
    fun reactionScorerCalculatesValidAverageFastestAndPenalty() {
        val trials = listOf(
            ReactionTrialRecord(1, 210, false),
            ReactionTrialRecord(2, 230, false),
            ReactionTrialRecord(3, 195, false),
            ReactionTrialRecord(4, 225, false),
            ReactionTrialRecord(5, 240, false)
        )
        val result = ReactionScorer.buildResult(
            trials = trials,
            falseStartCount = 1,
            difficulty = ExperimentDifficulty.STANDARD,
            durationSeconds = 18.4
        )

        assertEquals(ModuleType.REACTION, result.moduleType)
        assertEquals(220, result.avgLatencyMs)
        assertEquals(195, result.fastestLatencyMs)
        assertTrue(result.score in 700..1000)
        assertEquals(5, result.trialBreakdown.size)
        assertTrue(result.accuracyPercent < 100.0)
    }

    @Test
    fun memoryChallengeScalesWithDifficultyAndScoresAccuracy() {
        val easy = MemoryChallengeGenerator.generateRound(1, ExperimentDifficulty.EASY, Random(1))
        val hard = MemoryChallengeGenerator.generateRound(1, ExperimentDifficulty.HARD, Random(1))

        assertEquals(3, easy.gridSize)
        assertEquals(4, hard.gridSize)
        assertTrue(hard.sequence.size > easy.sequence.size)

        val outcome = MemoryChallengeGenerator.evaluateRound(
            roundNumber = 1,
            expected = listOf(0, 4, 8),
            actual = listOf(0, 4, 2)
        )
        assertEquals(2, outcome.correctCount)
        assertEquals(3, outcome.totalCount)
        assertEquals(false, outcome.exactMatch)

        val result = MemoryChallengeGenerator.buildResult(
            outcomes = listOf(outcome, MemoryRoundOutcome(2, 4, 4, true)),
            difficulty = ExperimentDifficulty.STANDARD,
            durationSeconds = 25.0
        )
        assertNull(result.avgLatencyMs)
        assertEquals(6, result.correctItems)
        assertEquals(7, result.totalItems)
    }

    @Test
    fun focusFinderGeneratesTargetsAndPenalizesFalseTaps() {
        val boardEasy = FocusFinderGenerator.generateRound(1, ExperimentDifficulty.EASY, Random(42))
        val boardHard = FocusFinderGenerator.generateRound(1, ExperimentDifficulty.HARD, Random(42))

        assertEquals(12, boardEasy.cells.size)
        assertEquals(25, boardHard.cells.size)
        assertEquals(3, boardEasy.targetCount)

        val cleanResult = FocusFinderGenerator.buildResult(
            outcomes = listOf(FocusRoundOutcome(1, 3, 3, 0, 5.0)),
            difficulty = ExperimentDifficulty.EASY,
            totalDurationSeconds = 5.0
        )
        val errorResult = FocusFinderGenerator.buildResult(
            outcomes = listOf(FocusRoundOutcome(1, 3, 3, 3, 5.0)),
            difficulty = ExperimentDifficulty.EASY,
            totalDurationSeconds = 5.0
        )

        assertTrue(cleanResult.score > errorResult.score)
        assertTrue(cleanResult.accuracyPercent > errorResult.accuracyPercent)
    }

    @Test
    fun patternGeneratorBuildsValidPuzzlesAcrossAllDifficulties() {
        ExperimentDifficulty.entries.forEach { diff ->
            val puzzles = PatternGenerator.generateSessionPuzzles(diff, Random(7))
            assertEquals(PatternGenerator.TOTAL_PUZZLES, puzzles.size)
            puzzles.forEach { puzzle ->
                assertEquals(4, puzzle.options.size)
                assertTrue(puzzle.options.contains(puzzle.correctOption))
                assertEquals("?", puzzle.sequenceTokens[puzzle.missingIndex])
            }
        }

        val result = PatternGenerator.buildResult(
            outcomes = listOf(
                PatternAnswerOutcome(1, "8", "8", true),
                PatternAnswerOutcome(2, "10", "12", false)
            ),
            difficulty = ExperimentDifficulty.STANDARD,
            durationSeconds = 12.0
        )
        assertEquals(1, result.correctItems)
        assertEquals(2, result.totalItems)
        assertEquals(50.0, result.accuracyPercent, 0.01)
    }

    @Test
    fun repositoryTracksComparisonAndDeletion() {
        val repo = LocalUserRepository()
        val first = ReactionScorer.buildResult(
            trials = listOf(ReactionTrialRecord(1, 280, false)),
            falseStartCount = 0,
            difficulty = ExperimentDifficulty.EASY,
            durationSeconds = 5.0,
            timestampMillis = 1_000L
        )
        val second = ReactionScorer.buildResult(
            trials = listOf(ReactionTrialRecord(1, 200, false)),
            falseStartCount = 0,
            difficulty = ExperimentDifficulty.EASY,
            durationSeconds = 4.0,
            timestampMillis = 2_000L
        )

        repo.saveExperimentResult(first)
        repo.saveExperimentResult(second)

        assertEquals(2, repo.experimentResults.value.size)
        assertEquals(second.id, repo.latestResult.value?.id)
        val previous = repo.getPreviousResultForModule(second)
        assertNotNull(previous)
        assertEquals(first.id, previous?.id)

        repo.deleteExperimentResult(second.id)
        assertEquals(1, repo.experimentResults.value.size)
        assertEquals(first.id, repo.latestResult.value?.id)
    }
}
