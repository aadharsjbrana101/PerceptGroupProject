package com.example.percept

import com.example.percept.domain.MemoryChallengeGenerator
import com.example.percept.domain.MemoryRoundOutcome
import com.example.percept.model.ExperimentDifficulty
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class MemorySupplementaryTest {
    @Test
    fun exactRecall() {
        val r = MemoryChallengeGenerator.evaluateRound(1, listOf(0, 2), listOf(0, 2))
        assertTrue(r.exactMatch)
        assertEquals(2, r.correctCount)
    }

    @Test
    fun reorderedRecall() {
        val r = MemoryChallengeGenerator.evaluateRound(1, listOf(0, 2), listOf(2, 0))
        assertFalse(r.exactMatch)
        assertEquals(0, r.correctCount)
    }

    @Test
    fun shortResponse() {
        val r = MemoryChallengeGenerator.evaluateRound(2, listOf(0, 2, 4), listOf(0))
        assertEquals(1, r.correctCount)
        assertEquals(3, r.totalCount)
    }

    @Test
    fun extraResponse() {
        val r = MemoryChallengeGenerator.evaluateRound(1, listOf(1), listOf(1, 2))
        assertFalse(r.exactMatch)
        assertEquals(1, r.correctCount)
    }

    @Test
    fun emptyResponse() {
        val r = MemoryChallengeGenerator.evaluateRound(1, listOf(1, 2), emptyList())
        assertFalse(r.exactMatch)
        assertEquals(0, r.correctCount)
    }

    @Test
    fun emptySequences() {
        val r = MemoryChallengeGenerator.evaluateRound(1, emptyList(), emptyList())
        assertTrue(r.exactMatch)
        assertEquals(0, r.totalCount)
    }

    @Test
    fun roundNumberPreserved() {
        assertEquals(3, MemoryChallengeGenerator.evaluateRound(3, listOf(2), listOf(2)).roundNumber)
    }

    @Test
    fun easyGridBounds() {
        val r = MemoryChallengeGenerator.generateRound(1, ExperimentDifficulty.EASY, Random(21))
        assertEquals(3, r.gridSize)
        assertTrue(r.sequence.all { it in 0 until 9 })
    }

    @Test
    fun hardGridBounds() {
        val r = MemoryChallengeGenerator.generateRound(1, ExperimentDifficulty.HARD, Random(21))
        assertEquals(4, r.gridSize)
        assertTrue(r.sequence.all { it in 0 until 16 })
    }

    @Test
    fun uniqueTiles() {
        val r = MemoryChallengeGenerator.generateRound(3, ExperimentDifficulty.HARD, Random(22))
        assertEquals(r.sequence.size, r.sequence.distinct().size)
    }

    @Test
    fun standardGridProgression() {
        val a = MemoryChallengeGenerator.generateRound(1, ExperimentDifficulty.STANDARD, Random(1))
        val b = MemoryChallengeGenerator.generateRound(3, ExperimentDifficulty.STANDARD, Random(1))
        assertEquals(3, a.gridSize)
        assertEquals(4, b.gridSize)
    }

    @Test
    fun stepDurationByDifficulty() {
        val a = MemoryChallengeGenerator.generateRound(1, ExperimentDifficulty.EASY, Random(1))
        val b = MemoryChallengeGenerator.generateRound(1, ExperimentDifficulty.HARD, Random(1))
        assertTrue(a.stepDurationMs > b.stepDurationMs)
    }

    @Test
    fun partialScore() {
        val r = MemoryChallengeGenerator.buildResult(listOf(MemoryRoundOutcome(1, 2, 4, false)), ExperimentDifficulty.EASY, 4.0)
        assertEquals(50.0, r.accuracyPercent, 0.01)
    }

    @Test
    fun difficultyBonus() {
        val o = listOf(MemoryRoundOutcome(1, 2, 4, false))
        val a = MemoryChallengeGenerator.buildResult(o, ExperimentDifficulty.EASY, 4.0)
        val b = MemoryChallengeGenerator.buildResult(o, ExperimentDifficulty.HARD, 4.0)
        assertEquals(120, b.score - a.score)
    }

    @Test
    fun roundBreakdown() {
        val r = MemoryChallengeGenerator.buildResult(listOf(MemoryRoundOutcome(2, 3, 3, true)), ExperimentDifficulty.EASY, 2.0)
        assertEquals("Round 2", r.trialBreakdown.single().label)
        assertTrue(r.trialBreakdown.single().isBest)
    }

}