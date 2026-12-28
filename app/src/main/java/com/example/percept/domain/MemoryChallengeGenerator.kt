package com.example.percept.domain

import com.example.percept.model.ExperimentCatalog
import com.example.percept.model.ExperimentDifficulty
import com.example.percept.model.ExperimentResult
import com.example.percept.model.ModuleType
import com.example.percept.model.TrialBreakdownItem
import java.util.UUID
import kotlin.math.roundToInt
import kotlin.random.Random

data class MemoryRoundConfig(
    val roundNumber: Int,
    val gridSize: Int,
    val sequence: List<Int>,
    val stepDurationMs: Long
)

data class MemoryRoundOutcome(
    val roundNumber: Int,
    val correctCount: Int,
    val totalCount: Int,
    val exactMatch: Boolean
)

object MemoryChallengeGenerator {
    const val TOTAL_ROUNDS = 3

    fun generateRound(
        roundNumber: Int,
        difficulty: ExperimentDifficulty,
        random: Random = Random.Default
    ): MemoryRoundConfig {
        val gridSize = when (difficulty) {
            ExperimentDifficulty.EASY -> 3
            ExperimentDifficulty.STANDARD -> if (roundNumber >= 3) 4 else 3
            ExperimentDifficulty.HARD -> 4
        }
        val baseLength = when (difficulty) {
            ExperimentDifficulty.EASY -> 3
            ExperimentDifficulty.STANDARD -> 4
            ExperimentDifficulty.HARD -> 5
        }
        val sequenceLength = (baseLength + (roundNumber - 1)).coerceAtMost(gridSize * gridSize - 1)
        val cellCount = gridSize * gridSize

        val sequence = (0 until cellCount).shuffled(random).take(sequenceLength)
        val stepMs = when (difficulty) {
            ExperimentDifficulty.EASY -> 780L
            ExperimentDifficulty.STANDARD -> 650L
            ExperimentDifficulty.HARD -> 520L
        }
        return MemoryRoundConfig(
            roundNumber = roundNumber,
            gridSize = gridSize,
            sequence = sequence,
            stepDurationMs = stepMs
        )
    }

    fun evaluateRound(
        roundNumber: Int,
        expected: List<Int>,
        actual: List<Int>
    ): MemoryRoundOutcome {
        val pairs = expected.zip(actual)
        val correctCount = pairs.count { (e, a) -> e == a }
        return MemoryRoundOutcome(
            roundNumber = roundNumber,
            correctCount = correctCount,
            totalCount = expected.size,
            exactMatch = expected == actual
        )
    }

    fun buildResult(
        outcomes: List<MemoryRoundOutcome>,
        difficulty: ExperimentDifficulty,
        durationSeconds: Double,
        timestampMillis: Long = System.currentTimeMillis()
    ): ExperimentResult {
        val totalCorrect = outcomes.sumOf { it.correctCount }
        val totalItems = outcomes.sumOf { it.totalCount }.coerceAtLeast(1)
        val accuracyPercent = ((totalCorrect.toDouble() / totalItems) * 1000.0).roundToInt() / 10.0
        val exactRounds = outcomes.count { it.exactMatch }
        val difficultyBonus = when (difficulty) {
            ExperimentDifficulty.EASY -> 0
            ExperimentDifficulty.STANDARD -> 60
            ExperimentDifficulty.HARD -> 120
        }
        val score = ((accuracyPercent * 8.8) + difficultyBonus).roundToInt().coerceIn(0, 1000)

        val breakdown = outcomes.map { o ->
            val frac = (o.correctCount.toFloat() / o.totalCount.coerceAtLeast(1)).coerceIn(0.1f, 1f)
            TrialBreakdownItem(
                label = "Round ${o.roundNumber}",
                valueLabel = "${o.correctCount}/${o.totalCount} items",
                fraction = frac,
                isBest = o.exactMatch,
                isValid = o.correctCount > 0
            )
        }

        val efficacy = when {
            score >= 900 -> "Elite Recall"
            score >= 760 -> "Sharp Working Memory"
            score >= 580 -> "Steady Span"
            else -> "Building Span"
        }

        val feedback = if (exactRounds == outcomes.size) {
            "Perfect recall across all ${outcomes.size} rounds ($totalCorrect/$totalItems items)!"
        } else {
            "You recalled $totalCorrect of $totalItems sequence tiles accurately across ${outcomes.size} rounds."
        }

        return ExperimentResult(
            id = "res-${UUID.randomUUID().toString().take(8)}",
            moduleType = ModuleType.MEMORY,
            difficulty = difficulty,
            timestampMillis = timestampMillis,
            score = score,
            accuracyPercent = accuracyPercent,
            durationSeconds = (durationSeconds * 10.0).roundToInt() / 10.0,
            correctItems = totalCorrect,
            totalItems = totalItems,
            summaryMetricLabel = "$totalCorrect/$totalItems Recalled",
            efficacyBadge = efficacy,
            feedbackMessage = feedback,
            scoreExplanation = ExperimentCatalog.byType(ModuleType.MEMORY).scoreExplanation,
            trialBreakdown = breakdown
        )
    }
}
