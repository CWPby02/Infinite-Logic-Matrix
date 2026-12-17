package com.cwp.videostudio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleEngineTest {
    @Test
    fun everyGeneratedPuzzleOffersItsKnownAnswer() {
        GameMode.values().forEach { mode ->
            repeat(250) {
                val puzzle = PuzzleEngine.generate(mode, 1)
                assertTrue("${mode.title} omitted its answer", puzzle.choices.contains(puzzle.answer))
            }
        }
    }

    @Test
    fun missingLinkUsesTheSameRowStep() {
        repeat(100) {
            val p = PuzzleEngine.generate(GameMode.MISSING_LINK)
            val a = p.cells[0].toInt()
            val b = p.cells[1].toInt()
            val c = p.cells[2].toInt()
            val d = p.answer.toInt()
            assertEquals(b - a, d - c)
        }
    }

    @Test
    fun crossSumAnswerMatchesBothDisplayedTotals() {
        repeat(100) {
            val p = PuzzleEngine.generate(GameMode.CROSS_SUM)
            val b = p.cells[1].toInt()
            val c = p.cells[2].toInt()
            val d = p.answer.toInt()
            assertTrue(p.hint.contains("Row 2 total = ${c + d}"))
            assertTrue(p.hint.contains("Column 2 total = ${b + d}"))
        }
    }

    @Test
    fun binaryAnswerSatisfiesBothDisplayedConditions() {
        repeat(100) {
            val p = PuzzleEngine.generate(GameMode.BINARY_LOGIC)
            val b = p.cells[1].toInt()
            val c = p.cells[2].toInt()
            val d = p.answer.toInt()
            assertTrue(p.hint.contains("Bottom row has ${c + d} ones"))
            assertTrue(p.hint.contains("Right column has ${b + d} ones"))
        }
    }

    @Test
    fun findSignEquationEvaluatesToItsDisplayedResult() {
        repeat(250) {
            val p = PuzzleEngine.generate(GameMode.FIND_SIGN)
            val parts = p.question.split(Regex("\\s+"))
            val left = parts[0].toInt()
            val right = parts[2].toInt()
            val result = parts[4].toInt()
            val actual = when (p.answer) {
                "+" -> left + right
                "−" -> left - right
                "×" -> left * right
                "÷" -> {
                    assertEquals(0, left % right)
                    left / right
                }
                else -> error("Unknown operator")
            }
            assertEquals(result, actual)
        }
    }
}
