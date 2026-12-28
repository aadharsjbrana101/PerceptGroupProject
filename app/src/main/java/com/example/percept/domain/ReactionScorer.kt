package com.example.percept.domain

import com.example.percept.model.ExperimentCatalog
import com.example.percept.model.ExperimentDifficulty
import com.example.percept.model.ExperimentResult
import com.example.percept.model.ModuleType
import com.example.percept.model.TrialBreakdownItem
import java.util.UUID
import kotlin.math.roundToInt
import kotlin.random.Random

data class ReactionTrialRecord(
    val trialNumber: Int,
    val reactionMs: Int?,
    val isFalseStart: Boolean
)

object ReactionScorer {
    const val TOTAL_TRIALS = 5

    fun randomDelayMs(difficulty: ExperimentDifficulty, random: Random = Random.Default): Long {
        return when (difficulty) {
            ExperimentDifficulty.EASY -> random.nextLong(1400L, 2600L)
            ExperimentDifficulty.STANDARD -> random.nextLong(1400L, 3600L)
            ExperimentDifficulty.HARD -> random.nextLong(1000L, 4200L)
        }
    }

    fun buildResult(
        trials: List<ReactionTrialRecord>,
        falseStartCount: Int,
        difficulty: ExperimentDifficulty,
        durationSeconds: Double,
        timestampMillis: Long = System.currentTimeMillis()
    ): ExperimentResult {
        val validTimes = trials.mapNotNull { if (!it.isFalseStart) it.reactionMs else null }
        val avgMs = if (validTimes.isNotEmpty()) validTimes.average().roundToInt() else 0
        val fastestMs = validTimes.minOrNull() ?: 0
        val totalAttempts = trials.size + falseStartCount
        val accuracyPercent = if (totalAttempts > 0) {
            ((validTimes.size.toDouble() / totalAttempts) * 1000.0).roundToInt() / 10.0
        } else {
            0.0
        }

        val speedScore = if (avgMs > 0) {
            (1000 - ((avgMs - 160).coerceAtLeast(0) * 1.45)).roundToInt().coerceIn(200, 1000)
        } else {
            0
        }
        val penalty = (falseStartCount * 35).coerceAtMost(200)
        val finalScore = (speedScore - penalty).coerceIn(0, 1000)

        val maxBarMs = (validTimes.maxOrNull() ?: 400).coerceAtLeast(350)
        val breakdown = trials.map { trial ->
            val ms = trial.reactionMs ?: 0
            val frac = if (ms > 0) (1f - ((ms - 120f) / (maxBarMs.toFloat() * 1.1f))).coerceIn(0.2f, 1f) else 0.1f
            TrialBreakdownItem(
                label = "T-0${trial.trialNumber}",
                valueLabel = if (trial.isFalseStart) "False Start" else "$ms ms",
                fraction = frac,
                isBest = !trial.isFalseStart && ms == fastestMs && fastestMs > 0,
                isValid = !trial.isFalseStart
            )
        }

        val efficacy = when {
            finalScore >= 900 -> "Top 5% Reflex"
            finalScore >= 780 -> "Fast Response"
            finalScore >= 620 -> "Steady Baseline"
            else -> "Calibrating"
        }

        val feedback = when {
            avgMs == 0 -> "No valid trials completed."
            avgMs <= 220 -> "Sharp visual-motor reflex! Your average of $avgMs ms shows high alertness."
            avgMs <= 290 -> "Solid reaction speed at $avgMs ms. Try focusing on the center ring to shave off extra milliseconds."
            else -> "Your average latency was $avgMs ms. Keep practicing to improve stimulus anticipation without false starts."
        }

        return ExperimentResult(
            id = "res-${UUID.randomUUID().toString().take(8)}",
            moduleType = ModuleType.REACTION,
            difficulty = difficulty,
            timestampMillis = timestampMillis,
            score = finalScore,
            accuracyPercent = accuracyPercent,
            durationSeconds = (durationSeconds * 10.0).roundToInt() / 10.0,
            avgLatencyMs = avgMs,
            fastestLatencyMs = fastestMs,
            correctItems = validTimes.size,
            totalItems = totalAttempts,
            summaryMetricLabel = "$avgMs ms Avg",
            efficacyBadge = efficacy,
            feedbackMessage = feedback,
            scoreExplanation = ExperimentCatalog.byType(ModuleType.REACTION).scoreExplanation,
            trialBreakdown = breakdown
        )
    }
}
