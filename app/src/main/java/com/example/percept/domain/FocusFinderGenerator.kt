package com.example.percept.domain

import com.example.percept.model.ExperimentCatalog
import com.example.percept.model.ExperimentDifficulty
import com.example.percept.model.ExperimentResult
import com.example.percept.model.ModuleType
import com.example.percept.model.TrialBreakdownItem
import java.util.UUID
import kotlin.math.roundToInt
import kotlin.random.Random

enum class FocusShape(val symbol: String, val displayName: String) {
    DIAMOND("◆", "Diamond"),
    TRIANGLE("▲", "Triangle"),
    CIRCLE("●", "Circle"),
    STAR("★", "Star"),
    HEXAGON("⬡", "Hexagon")
}

enum class FocusColorTag(val label: String) {
    CYAN("Cyan"),
    PURPLE("Purple"),
    TEAL("Teal"),
    AMBER("Amber")
}

data class FocusCellItem(
    val id: Int,
    val shape: FocusShape,
    val colorTag: FocusColorTag,
    val isTarget: Boolean,
    val isFound: Boolean = false
)

data class FocusRoundBoard(
    val roundNumber: Int,
    val targetShape: FocusShape,
    val targetColor: FocusColorTag,
    val columns: Int,
    val timeLimitSeconds: Int,
    val cells: List<FocusCellItem>
) {
    val targetCount: Int get() = cells.count { it.isTarget }
    val ruleText: String
        get() = "Tap every ${targetColor.label} (${targetColor.label.first()}) ${targetShape.displayName} (${targetShape.symbol})"
}

data class FocusRoundOutcome(
    val roundNumber: Int,
    val targetsFound: Int,
    val totalTargets: Int,
    val falseTaps: Int,
    val elapsedSeconds: Double
)

object FocusFinderGenerator {
    const val TOTAL_ROUNDS = 3

    fun generateRound(
        roundNumber: Int,
        difficulty: ExperimentDifficulty,
        random: Random = Random.Default
    ): FocusRoundBoard {
        val targetShape = FocusShape.entries.random(random)
        val targetColor = FocusColorTag.entries.random(random)

        val (columns, totalCells, targetCount, timeLimit) = when (difficulty) {
            ExperimentDifficulty.EASY -> listOf(3, 12, 3, 25)
            ExperimentDifficulty.STANDARD -> listOf(4, 16, 4 + (roundNumber - 1).coerceAtMost(1), 22)
            ExperimentDifficulty.HARD -> listOf(5, 25, 5 + (roundNumber - 1).coerceAtMost(2), 20)
        }

        val distractorCombos = buildList {
            for (s in FocusShape.entries) {
                for (c in FocusColorTag.entries) {
                    if (!(s == targetShape && c == targetColor)) {
                        add(s to c)
                    }
                }
            }
        }

        val rawItems = buildList {
            repeat(targetCount) { idx ->
                add(
                    FocusCellItem(
                        id = idx,
                        shape = targetShape,
                        colorTag = targetColor,
                        isTarget = true
                    )
                )
            }
            repeat(totalCells - targetCount) { idx ->
                val (shape, color) = distractorCombos.random(random)
                add(
                    FocusCellItem(
                        id = targetCount + idx,
                        shape = shape,
                        colorTag = color,
                        isTarget = false
                    )
                )
            }
        }.shuffled(random).mapIndexed { index, item -> item.copy(id = index) }

        return FocusRoundBoard(
            roundNumber = roundNumber,
            targetShape = targetShape,
            targetColor = targetColor,
            columns = columns,
            timeLimitSeconds = timeLimit,
            cells = rawItems
        )
    }

    fun buildResult(
        outcomes: List<FocusRoundOutcome>,
        difficulty: ExperimentDifficulty,
        totalDurationSeconds: Double,
        timestampMillis: Long = System.currentTimeMillis()
    ): ExperimentResult {
        val hits = outcomes.sumOf { it.targetsFound }
        val totalTargets = outcomes.sumOf { it.totalTargets }.coerceAtLeast(1)
        val falseTaps = outcomes.sumOf { it.falseTaps }
        val totalTaps = (hits + falseTaps).coerceAtLeast(totalTargets)

        val precisionDenominator = totalTargets + falseTaps
        val accuracyPercent = ((hits.toDouble() / precisionDenominator.coerceAtLeast(1)) * 1000.0)
            .roundToInt() / 10.0

        val hitRatio = hits.toDouble() / totalTargets
        val penalty = (falseTaps * 30).coerceAtMost(250)
        val difficultyBonus = when (difficulty) {
            ExperimentDifficulty.EASY -> 0
            ExperimentDifficulty.STANDARD -> 50
            ExperimentDifficulty.HARD -> 100
        }
        val score = ((hitRatio * 900.0) + difficultyBonus - penalty).roundToInt().coerceIn(0, 1000)

        val breakdown = outcomes.map { o ->
            val frac = (o.targetsFound.toFloat() / o.totalTargets.coerceAtLeast(1)).coerceIn(0.15f, 1f)
            TrialBreakdownItem(
                label = "Round ${o.roundNumber}",
                valueLabel = "${o.targetsFound}/${o.totalTargets} (${o.falseTaps} err)",
                fraction = frac,
                isBest = o.targetsFound == o.totalTargets && o.falseTaps == 0,
                isValid = o.targetsFound > 0
            )
        }

        val efficacy = when {
            score >= 900 -> "High Vigilance"
            score >= 760 -> "Sharp Selective Focus"
            score >= 580 -> "Steady Attention"
            else -> "Distractor Sensitive"
        }

        val feedback = "Found $hits of $totalTargets target symbols with $falseTaps false taps across $totalTaps selections."

        return ExperimentResult(
            id = "res-${UUID.randomUUID().toString().take(8)}",
            moduleType = ModuleType.FOCUS,
            difficulty = difficulty,
            timestampMillis = timestampMillis,
            score = score,
            accuracyPercent = accuracyPercent,
            durationSeconds = (totalDurationSeconds * 10.0).roundToInt() / 10.0,
            correctItems = hits,
            totalItems = totalTargets,
            summaryMetricLabel = "$hits/$totalTargets Targets",
            efficacyBadge = efficacy,
            feedbackMessage = feedback,
            scoreExplanation = ExperimentCatalog.byType(ModuleType.FOCUS).scoreExplanation,
            trialBreakdown = breakdown
        )
    }
}
