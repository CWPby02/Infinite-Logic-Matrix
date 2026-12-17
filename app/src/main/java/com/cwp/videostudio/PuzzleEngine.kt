package com.cwp.videostudio

import kotlin.random.Random

enum class GameMode(val title: String, val subtitle: String, val symbol: String) {
    MISSING_LINK("The Missing Link", "Find the number that completes the pattern.", "↗"),
    CROSS_SUM("Cross-Sum Grid", "Complete the grid using row and column totals.", "＋"),
    BINARY_LOGIC("Binary Logic Matrix", "Use 0 and 1 to satisfy both conditions.", "01"),
    FIND_SIGN("Find the Sign", "Choose the missing mathematical operator.", "÷")
}

data class Puzzle(
    val mode: GameMode,
    val cells: List<String>,
    val question: String,
    val hint: String,
    val answer: String,
    val choices: List<String>,
    val explanation: String
)

object PuzzleEngine {
    fun generate(mode: GameMode, level: Int = 1): Puzzle = when (mode) {
        GameMode.MISSING_LINK -> missingLink(level)
        GameMode.CROSS_SUM -> crossSum(level)
        GameMode.BINARY_LOGIC -> binary(level)
        GameMode.FIND_SIGN -> findSign(level)
    }

    private fun missingLink(level: Int): Puzzle {
        val max = if (level < 3) 9 else 30
        val a = Random.nextInt(1, max + 1)
        val step = Random.nextInt(1, if (level < 3) 5 else 10)
        val c = Random.nextInt(1, max + 1)
        val answer = c + step
        return Puzzle(
            GameMode.MISSING_LINK,
            listOf(a.toString(), (a + step).toString(), c.toString(), "?"),
            "Which number completes the matrix?",
            "Each row increases by the same amount.",
            answer.toString(),
            options(answer),
            "Both rows increase by $step. So $c + $step = $answer."
        )
    }

    private fun crossSum(level: Int): Puzzle {
        val max = if (level < 3) 9 else 20
        val a = Random.nextInt(1, max + 1)
        val b = Random.nextInt(1, max + 1)
        val c = Random.nextInt(1, max + 1)
        val d = Random.nextInt(1, max + 1)
        val answer = d
        return Puzzle(
            GameMode.CROSS_SUM,
            listOf(a.toString(), b.toString(), c.toString(), "?"),
            "Find the missing bottom-right value.",
            "Row 2 total = ${c + d}   •   Column 2 total = ${b + d}",
            answer.toString(),
            options(answer),
            "Row 2: $c + $answer = ${c + answer}. Column 2: $b + $answer = ${b + answer}."
        )
    }

    private fun binary(level: Int): Puzzle {
        val values = List(4) { Random.nextInt(0, 2) }
        val answer = values[3]
        val rowTotal = values[2] + answer
        val colTotal = values[1] + answer
        return Puzzle(
            GameMode.BINARY_LOGIC,
            listOf(values[0].toString(), values[1].toString(), values[2].toString(), "?"),
            "Complete the final cell.",
            "Bottom row has $rowTotal ones • Right column has $colTotal ones.",
            answer.toString(),
            listOf("0", "1"),
            "The bottom row and right column both require $answer in the final cell."
        )
    }

    private fun findSign(level: Int): Puzzle {
        val a = Random.nextInt(2, if (level < 3) 10 else 20)
        val b = Random.nextInt(2, if (level < 3) 9 else 15)
        val operators = listOf("+", "−", "×", "÷")
        val op = operators.random()
        val left = when (op) {
            "+" -> a + b
            "−" -> a + b
            "×" -> a * b
            else -> a * b
        }
        val right = when (op) {
            "+" -> b
            "−" -> b
            "×" -> b
            else -> b
        }
        val result = when (op) {
            "+" -> left + right
            "−" -> left - right
            "×" -> left * right
            else -> left / right
        }
        return Puzzle(
            GameMode.FIND_SIGN,
            emptyList(),
            "$left   ?   $right   =   $result",
            "Choose the operator that makes the equation correct.",
            op,
            operators.shuffled(),
            "The missing operator is $op."
        )
    }

    private fun options(answer: Int): List<String> {
        val pool = (-3..3).map { answer + it }.filter { it >= 0 && it != answer }.distinct().shuffled().take(3)
        return (pool + answer).shuffled().map(Int::toString)
    }
}
