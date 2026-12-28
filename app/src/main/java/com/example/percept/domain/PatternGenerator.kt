package com.example.percept.domain

import com.example.percept.model.ExperimentCatalog
import com.example.percept.model.ExperimentDifficulty
import com.example.percept.model.ExperimentResult
import com.example.percept.model.ModuleType
import com.example.percept.model.TrialBreakdownItem
import java.util.UUID
import kotlin.math.roundToInt
import kotlin.random.Random

data class PatternPuzzle(
    val puzzleNumber: Int,
    val promptLabel: String,
    val sequenceTokens: List<String>,
    val missingIndex: Int,
    val options: List<String>,
    val correctOption: String,
    val ruleExplanation: String
)

data class PatternAnswerOutcome(
    val puzzleNumber: Int,
    val selectedOption: String,
    val correctOption: String,
    val isCorrect: Boolean
)

object PatternGenerator {
    const val TOTAL_PUZZLES = 5

    fun generateSessionPuzzles(
        difficulty: ExperimentDifficulty,
        random: Random = Random.Default
    ): List<PatternPuzzle> {
        return (1..TOTAL_PUZZLES).map { idx ->
            generateSinglePuzzle(idx, difficulty, random)
        }
    }

    fun generateSinglePuzzle(
        puzzleNumber: Int,
        difficulty: ExperimentDifficulty,
        random: Random = Random.Default
    ): PatternPuzzle {
        val kind = (puzzleNumber + random.nextInt(3)) % 3
        return when (difficulty) {
            ExperimentDifficulty.EASY -> when (kind) {
                0 -> numericStepPuzzle(puzzleNumber, step = random.nextInt(2, 6), random = random)
                1 -> shapeCyclePuzzle(puzzleNumber, cycleSize = 3, random = random)
                else -> doublingOrAltShapePuzzle(puzzleNumber, alternating = true, random = random)
            }
            ExperimentDifficulty.STANDARD -> when (kind) {
                0 -> increasingStepPuzzle(puzzleNumber, random = random)
                1 -> shapeCyclePuzzle(puzzleNumber, cycleSize = 4, random = random)
                else -> symbolCountPuzzle(puzzleNumber, random = random)
            }
            ExperimentDifficulty.HARD -> when (kind) {
                0 -> dualRuleNumberPuzzle(puzzleNumber, random = random)
                1 -> symbolPairMatrixPuzzle(puzzleNumber, random = random)
                else -> fibonacciStylePuzzle(puzzleNumber, random = random)
            }
        }
    }

    private fun numericStepPuzzle(
        puzzleNumber: Int,
        step: Int,
        random: Random
    ): PatternPuzzle {
        val start = random.nextInt(2, 15)
        val nums = List(5) { i -> start + i * step }
        val missingIdx = random.nextInt(2, 5)
        val answer = nums[missingIdx].toString()
        val tokens = nums.mapIndexed { i, n -> if (i == missingIdx) "?" else n.toString() }
        val distractors = listOf(
            nums[missingIdx] + step,
            (nums[missingIdx] - step).coerceAtLeast(1),
            nums[missingIdx] + 2
        ).distinct().filter { it.toString() != answer }.take(3).map { it.toString() }
        val options = (listOf(answer) + distractors).distinct().let { base ->
            fillDistinctNumbers(base, nums[missingIdx], 4)
        }.shuffled(random)

        return PatternPuzzle(
            puzzleNumber = puzzleNumber,
            promptLabel = "Find the missing number in the sequence",
            sequenceTokens = tokens,
            missingIndex = missingIdx,
            options = options,
            correctOption = answer,
            ruleExplanation = "Each step adds +$step."
        )
    }

    private fun increasingStepPuzzle(puzzleNumber: Int, random: Random): PatternPuzzle {
        val start = random.nextInt(1, 8)
        val baseStep = random.nextInt(1, 4)
        val nums = mutableListOf(start)
        for (i in 1..4) {
            nums.add(nums.last() + baseStep + i)
        }
        val missingIdx = 4
        val answer = nums[missingIdx].toString()
        val tokens = nums.mapIndexed { i, n -> if (i == missingIdx) "?" else n.toString() }
        val options = fillDistinctNumbers(listOf(answer), nums[missingIdx], 4).shuffled(random)

        return PatternPuzzle(
            puzzleNumber = puzzleNumber,
            promptLabel = "Deduce the missing progressive value",
            sequenceTokens = tokens,
            missingIndex = missingIdx,
            options = options,
            correctOption = answer,
            ruleExplanation = "The increment grows by +1 each step."
        )
    }

    private fun dualRuleNumberPuzzle(puzzleNumber: Int, random: Random): PatternPuzzle {
        val start = random.nextInt(2, 6)
        val add = random.nextInt(2, 5)
        val nums = mutableListOf(start)
        for (i in 1..4) {
            val next = if (i % 2 == 1) nums.last() * 2 else nums.last() + add
            nums.add(next)
        }
        val missingIdx = 4
        val answer = nums[missingIdx].toString()
        val tokens = nums.mapIndexed { i, n -> if (i == missingIdx) "?" else n.toString() }
        val options = fillDistinctNumbers(listOf(answer), nums[missingIdx], 4).shuffled(random)

        return PatternPuzzle(
            puzzleNumber = puzzleNumber,
            promptLabel = "Identify the alternating rule",
            sequenceTokens = tokens,
            missingIndex = missingIdx,
            options = options,
            correctOption = answer,
            ruleExplanation = "Alternates between ×2 and +$add."
        )
    }

    private fun fibonacciStylePuzzle(puzzleNumber: Int, random: Random): PatternPuzzle {
        val a = random.nextInt(1, 5)
        val b = random.nextInt(2, 7)
        val nums = mutableListOf(a, b)
        repeat(3) { nums.add(nums[nums.size - 1] + nums[nums.size - 2]) }
        val missingIdx = 4
        val answer = nums[missingIdx].toString()
        val tokens = nums.mapIndexed { i, n -> if (i == missingIdx) "?" else n.toString() }
        val options = fillDistinctNumbers(listOf(answer), nums[missingIdx], 4).shuffled(random)

        return PatternPuzzle(
            puzzleNumber = puzzleNumber,
            promptLabel = "Predict the next cumulative value",
            sequenceTokens = tokens,
            missingIndex = missingIdx,
            options = options,
            correctOption = answer,
            ruleExplanation = "Each number equals the sum of the previous two."
        )
    }

    private fun shapeCyclePuzzle(
        puzzleNumber: Int,
        cycleSize: Int,
        random: Random
    ): PatternPuzzle {
        val pool = listOf("◆", "▲", "●", "★", "■", "⬡").shuffled(random)
        val cycle = pool.take(cycleSize)
        val full = List(6) { i -> cycle[i % cycleSize] }
        val missingIdx = random.nextInt(3, 6)
        val answer = full[missingIdx]
        val tokens = full.mapIndexed { i, s -> if (i == missingIdx) "?" else s }
        val options = (listOf(answer) + pool.filter { it != answer }.take(3)).shuffled(random)

        return PatternPuzzle(
            puzzleNumber = puzzleNumber,
            promptLabel = "Complete the repeating geometric cycle",
            sequenceTokens = tokens,
            missingIndex = missingIdx,
            options = options,
            correctOption = answer,
            ruleExplanation = "Repeats the $cycleSize-symbol pattern: ${cycle.joinToString(" ")}."
        )
    }

    private fun doublingOrAltShapePuzzle(
        puzzleNumber: Int,
        alternating: Boolean,
        random: Random
    ): PatternPuzzle {
        val shapes = listOf("●", "▲", "◆", "★", "■").shuffled(random)
        val a = shapes[0]
        val b = shapes[1]
        val full = if (alternating) listOf(a, b, a, b, a, b) else listOf(a, a, b, a, a, b)
        val missingIdx = 5
        val answer = full[missingIdx]
        val tokens = full.mapIndexed { i, s -> if (i == missingIdx) "?" else s }
        val options = (listOf(answer) + shapes.drop(1).filter { it != answer }.take(3)).shuffled(random)

        return PatternPuzzle(
            puzzleNumber = puzzleNumber,
            promptLabel = "Identify the alternating symbol",
            sequenceTokens = tokens,
            missingIndex = missingIdx,
            options = options,
            correctOption = answer,
            ruleExplanation = "Alternates cleanly between $a and $b."
        )
    }

    private fun symbolCountPuzzle(puzzleNumber: Int, random: Random): PatternPuzzle {
        val symbol = listOf("●", "◆", "★", "▲").random(random)
        val full = listOf(
            symbol,
            symbol.repeat(2),
            symbol.repeat(3),
            symbol.repeat(4),
            symbol.repeat(5)
        )
        val missingIdx = random.nextInt(2, 5)
        val answer = full[missingIdx]
        val tokens = full.mapIndexed { i, s -> if (i == missingIdx) "?" else s }
        val distractors = listOf(
            symbol.repeat((missingIdx).coerceAtLeast(1)),
            symbol.repeat(missingIdx + 2),
            symbol.repeat(missingIdx + 3)
        ).distinct().filter { it != answer }.take(3)
        val options = (listOf(answer) + distractors).shuffled(random)

        return PatternPuzzle(
            puzzleNumber = puzzleNumber,
            promptLabel = "Match the growing symbol count",
            sequenceTokens = tokens,
            missingIndex = missingIdx,
            options = options,
            correctOption = answer,
            ruleExplanation = "Each position increases by one $symbol symbol."
        )
    }

    private fun symbolPairMatrixPuzzle(puzzleNumber: Int, random: Random): PatternPuzzle {
        val shapes = listOf("◆", "▲", "●", "★").shuffled(random)
        val nums = listOf(2, 4, 6, 8, 10)
        val full = List(5) { i -> "${shapes[i % 3]}${nums[i]}" }
        val missingIdx = 4
        val answer = full[missingIdx]
        val tokens = full.mapIndexed { i, s -> if (i == missingIdx) "?" else s }
        val options = listOf(
            answer,
            "${shapes[0]}${nums[4]}",
            "${shapes[1]}12",
            "${shapes[2]}9"
        ).distinct().let { list ->
            if (list.size < 4) list + "${shapes[3]}10" else list
        }.take(4).shuffled(random)

        return PatternPuzzle(
            puzzleNumber = puzzleNumber,
            promptLabel = "Track both symbol cycle and numeric step",
            sequenceTokens = tokens,
            missingIndex = missingIdx,
            options = options,
            correctOption = answer,
            ruleExplanation = "Cycles every 3 symbols while numbers increment by +2."
        )
    }

    private fun fillDistinctNumbers(
        initial: List<String>,
        target: Int,
        count: Int
    ): List<String> {
        val set = initial.toMutableSet()
        var offset = 1
        while (set.size < count) {
            val candidate = (target + offset).coerceAtLeast(1).toString()
            set.add(candidate)
            if (set.size < count && target - offset > 0) {
                set.add((target - offset).toString())
            }
            offset += 2
        }
        return set.take(count)
    }

    fun buildResult(
        outcomes: List<PatternAnswerOutcome>,
        difficulty: ExperimentDifficulty,
        durationSeconds: Double,
        timestampMillis: Long = System.currentTimeMillis()
    ): ExperimentResult {
        val correctCount = outcomes.count { it.isCorrect }
        val total = outcomes.size.coerceAtLeast(1)
        val accuracyPercent = ((correctCount.toDouble() / total) * 1000.0).roundToInt() / 10.0
        val difficultyBonus = when (difficulty) {
            ExperimentDifficulty.EASY -> 0
            ExperimentDifficulty.STANDARD -> 50
            ExperimentDifficulty.HARD -> 100
        }
        val score = ((accuracyPercent * 8.9) + difficultyBonus).roundToInt().coerceIn(0, 1000)

        val breakdown = outcomes.map { o ->
            TrialBreakdownItem(
                label = "Puzzle ${o.puzzleNumber}",
                valueLabel = if (o.isCorrect) "Correct (${o.correctOption})" else "Selected ${o.selectedOption}",
                fraction = if (o.isCorrect) 1f else 0.25f,
                isBest = o.isCorrect,
                isValid = o.isCorrect
            )
        }

        val efficacy = when {
            score >= 900 -> "Inductive Mastery"
            score >= 760 -> "Strong Logic"
            score >= 580 -> "Pattern Seeker"
            else -> "Developing Rule Fit"
        }

        val feedback = "Solved $correctCount out of $total pattern puzzles accurately."

        return ExperimentResult(
            id = "res-${UUID.randomUUID().toString().take(8)}",
            moduleType = ModuleType.PATTERN,
            difficulty = difficulty,
            timestampMillis = timestampMillis,
            score = score,
            accuracyPercent = accuracyPercent,
            durationSeconds = (durationSeconds * 10.0).roundToInt() / 10.0,
            correctItems = correctCount,
            totalItems = total,
            summaryMetricLabel = "$correctCount/$total Patterns",
            efficacyBadge = efficacy,
            feedbackMessage = feedback,
            scoreExplanation = ExperimentCatalog.byType(ModuleType.PATTERN).scoreExplanation,
            trialBreakdown = breakdown
        )
    }
}
