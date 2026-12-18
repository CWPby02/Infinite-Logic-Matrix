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
        val max = (9 + level.coerceAtLeast(1) * 7).coerceAtMost(500)
        val a = Random.nextInt(1, max + 1)
        val step = Random.nextInt(1, (3 + level.coerceAtLeast(1) * 2).coerceAtMost(80))
        val c = Random.nextInt(1, max + 1)
        val answer = c + step
        return Puzzle(
            GameMode.MISSING_LINK,
            listOf(a.toString(), (a + step).toString(), c.toString(), "?"),
            "Which number completes the matrix?",
            "Compare the change from the first cell to the second cell.",
            answer.toString(),
            options(answer),
            "Step 1: First row में $a से ${a + step} जाने के लिए $step जोड़ा गया।\nStep 2: वही rule दूसरी row पर लगाएँ: $c + $step = $answer।\nइसलिए सही उत्तर $answer है।"
        )
    }

    private fun crossSum(level: Int): Puzzle {
        val max = (9 + level.coerceAtLeast(1) * 4).coerceAtMost(100)
        val a = Random.nextInt(1, max + 1)
        val b = Random.nextInt(1, max + 1)
        val c = Random.nextInt(1, max + 1)
        val d = Random.nextInt(1, max + 1)
        val rowTotal = c + d
        val columnTotal = b + d
        return Puzzle(
            GameMode.CROSS_SUM,
            listOf(a.toString(), b.toString(), c.toString(), "?"),
            "Find the missing bottom-right value.",
            "Bottom row total = $rowTotal\nRight column total = $columnTotal",
            d.toString(),
            options(d),
            "Step 1: Bottom row में $c + ? = $rowTotal।\nStep 2: इसलिए ? = $rowTotal − $c = $d।\nStep 3: जाँचें: Right column में $b + $d = $columnTotal। दोनों शर्तें पूरी होती हैं।"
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
            "Bottom row में 1 की संख्या = $rowTotal\nRight column में 1 की संख्या = $colTotal",
            answer.toString(),
            listOf("0", "1"),
            "Bottom row: ${values[2]} + $answer = $rowTotal।\nRight column: ${values[1]} + $answer = $colTotal।\nइसलिए missing cell में $answer होना चाहिए।"
        )
    }

    private fun findSign(level: Int): Puzzle {
        val max = (9 + level.coerceAtLeast(1) * 3).coerceAtMost(100)
        val op = listOf("+", "−", "×", "÷").random()
        val left: Int
        val right: Int
        val result: Int
        when (op) {
            "+" -> {
                left = Random.nextInt(2, max + 1)
                right = Random.nextInt(2, max + 1)
                result = left + right
            }
            "−" -> {
                right = Random.nextInt(2, max + 1)
                left = right + Random.nextInt(1, max + 1)
                result = left - right
            }
            "×" -> {
                left = Random.nextInt(2, max + 1)
                right = Random.nextInt(2, max + 1)
                result = left * right
            }
            else -> {
                right = Random.nextInt(2, max + 1)
                val quotient = Random.nextInt(2, max + 1)
                left = right * quotient
                result = quotient
            }
        }
        val explanation = when (op) {
            "+" -> "जोड़ की जाँच: $left + $right = $result।"
            "−" -> "घटाव की जाँच: $left − $right = $result।"
            "×" -> "गुणा की जाँच: $left × $right = $result।"
            else -> "भाग की जाँच: $left ÷ $right = $result। भाग पूरा है, remainder 0 है।"
        }
        return Puzzle(
            GameMode.FIND_SIGN,
            emptyList(),
            "$left   ?   $right   =   $result",
            "हर operator लगाकर equation जाँचें।",
            op,
            listOf("+", "−", "×", "÷").shuffled(),
            "सही चिन्ह $op है। $explanation"
        )
    }

    private fun options(answer: Int): List<String> {
        val candidates = linkedSetOf<String>()
        candidates.add(answer.toString())
        while (candidates.size < 4) {
            val offset = Random.nextInt(-12, 13)
            val candidate = (answer + offset).coerceAtLeast(0).toString()
            candidates.add(candidate)
        }
        return candidates.shuffled()
    }
}
