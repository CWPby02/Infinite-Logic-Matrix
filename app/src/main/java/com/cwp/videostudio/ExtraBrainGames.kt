package com.cwp.videostudio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

private val ExtraBlue = Color(0xFF2457C5)
private val ExtraInk = Color(0xFF172033)
private val ExtraMuted = Color(0xFF667085)
private val ExtraLine = Color(0xFFE3E8F1)
private val ExtraGreen = Color(0xFF16834A)
private val ExtraRed = Color(0xFFB42318)

private val extraGameList = listOf(
    "Pattern Sequence", "Number Sort", "Odd One Out", "Shape Rotation",
    "Path Finder", "Missing Number", "Quick Match"
)

private data class ExtraQuestion(
    val prompt: String,
    val options: List<String>,
    val answer: String,
    val explanation: String,
    val preview: String = ""
)

private fun makeExtraQuestion(game: String, level: Int): ExtraQuestion {
    val random = Random.Default
    fun options(answer: String, wrong: List<String>): List<String> =
        (wrong.filter { it != answer }.distinct().take(3) + answer).shuffled()
    return when (game) {
        "Pattern Sequence" -> {
            val symbols = listOf("●", "▲", "■", "◆", "★", "✚", "⬟")
            val sequence = List((3 + level / 3).coerceAtMost(7)) { symbols.random() }
            val answer = sequence.joinToString(" ")
            val wrong = (1..8).map {
                val changed = sequence.toMutableList()
                val index = random.nextInt(changed.size)
                changed[index] = symbols.filter { it != changed[index] }.random()
                changed.joinToString(" ")
            }
            ExtraQuestion("याद किया हुआ सही क्रम चुनें।", options(answer, wrong), answer,
                "सही क्रम: " + answer, answer)
        }
        "Number Sort" -> {
            val nums = (1..4).map { random.nextInt(2, 100) }.distinct().let {
                if (it.size == 4) it else (10..99).shuffled().take(4)
            }
            val answer = nums.sorted().joinToString(" – ")
            val wrong = listOf(nums.reversed(), nums.shuffled(), nums.sortedDescending()).map { it.joinToString(" – ") }
            ExtraQuestion("इन संख्याओं को छोटे से बड़े क्रम में लगाएँ:\n" + nums.joinToString("   •   "),
                options(answer, wrong), answer, "सही बढ़ता क्रम: " + answer)
        }
        "Odd One Out" -> {
            val groups = listOf(
                listOf("●", "●", "●", "▲"), listOf("★", "★", "◆", "★"),
                listOf("■", "⬟", "■", "■"), listOf("▲", "▲", "●", "▲")
            )
            val group = groups.random().shuffled()
            val answer = group.groupingBy { it }.eachCount().minBy { it.value }.key
            ExtraQuestion("अलग आकृति पहचानें।", group.distinct().shuffled(), answer,
                "तीन आकृतियाँ एक जैसी हैं। अलग आकृति " + answer + " है।")
        }
        "Shape Rotation" -> {
            val arrows = listOf("↑", "→", "↓", "←")
            val start = arrows.random()
            val turns = random.nextInt(1, 4)
            val answer = arrows[(arrows.indexOf(start) + turns) % 4]
            ExtraQuestion(start + " को clockwise " + turns + " बार 90° घुमाने पर कौन-सी दिशा होगी?",
                arrows.shuffled(), answer, "हर clockwise 90° पर अगली दिशा आती है। सही उत्तर " + answer + " है।")
        }
        "Path Finder" -> {
            val routes = listOf("→ → ↓ ↓", "↓ → → ↓", "→ ↓ → ↓", "↓ ↓ → →", "→ ↓ ↓ →", "↓ → ↓ →")
            val answer = routes.random()
            ExtraQuestion("START से GOAL तक 2 कदम दाएँ और 2 कदम नीचे जाना है। सही रास्ता चुनें।",
                routes.shuffled(), answer, "सही रास्ते में 2 दाएँ और 2 नीचे के कदम हैं: " + answer)
        }
        "Missing Number" -> {
            val start = random.nextInt(2, 100)
            val step = random.nextInt(2, 20)
            val missing = random.nextInt(1, 4)
            val values = (0..4).map { start + it * step }
            val answer = values[missing].toString()
            val shown = values.mapIndexed { index, value -> if (index == missing) "?" else value.toString() }.joinToString(", ")
            val wrong = listOf(answer.toInt() + step, answer.toInt() - step, answer.toInt() + 1).map { it.toString() }
            ExtraQuestion("सीरीज में गायब संख्या खोजें:\n" + shown, options(answer, wrong), answer,
                "हर बार " + step + " जुड़ता है। गायब संख्या " + answer + " है।")
        }
        else -> {
            val symbols = listOf("●", "▲", "■", "★", "◆")
            val target = symbols.random()
            val items = List(12) { symbols.random() }
            val answer = items.count { it == target }.toString()
            val wrong = (0..12).filter { it.toString() != answer }.shuffled().take(5).map { it.toString() }
            ExtraQuestion("लक्ष्य " + target + " है। नीचे दिए चिन्हों में यह कितनी बार आया है?\n" + items.joinToString("  "),
                options(answer, wrong), answer, "लक्ष्य चिन्ह " + target + " कुल " + answer + " बार आया है।")
        }
    }
}

@Composable
fun ExtraBrainGames() {
    var selectedGame by rememberSaveable { mutableStateOf(extraGameList.first()) }
    var level by rememberSaveable(selectedGame) { mutableIntStateOf(1) }
    var score by rememberSaveable(selectedGame) { mutableIntStateOf(0) }
    var question by remember(selectedGame) { mutableStateOf(makeExtraQuestion(selectedGame, level)) }
    var selected by remember { mutableStateOf<String?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var wasCorrect by remember { mutableStateOf(false) }
    var showingPattern by remember { mutableStateOf(selectedGame == "Pattern Sequence") }

    LaunchedEffect(question, selectedGame) {
        showingPattern = selectedGame == "Pattern Sequence"
        if (showingPattern) {
            delay(1800)
            showingPattern = false
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("7 MINI GAMES", color = ExtraBlue, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
        extraGameList.chunked(4).forEach { rowGames ->
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                rowGames.forEach { game ->
                    val shortName = when (game) {
                        "Pattern Sequence" -> "Pattern"
                        "Number Sort" -> "Sort"
                        "Odd One Out" -> "Odd One"
                        "Shape Rotation" -> "Rotate"
                        "Path Finder" -> "Path"
                        "Missing Number" -> "Missing"
                        else -> "Quick Match"
                    }
                    FilterChip(
                        selected = selectedGame == game,
                        onClick = { selectedGame = game },
                        label = { Text(shortName, fontSize = 9.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat((4 - rowGames.size).coerceAtLeast(0)) { Spacer(Modifier.weight(1f)) }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, ExtraLine)) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(selectedGame.uppercase(), color = ExtraBlue, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Level " + level, color = ExtraMuted, fontSize = 11.sp)
                    }
                    Text("Score " + score, color = ExtraBlue, fontWeight = FontWeight.Bold)
                }
                if (selectedGame == "Pattern Sequence") {
                    Text(if (showingPattern) "याद रखें: " + question.preview else "अब सही क्रम चुनें।",
                        color = ExtraInk, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
                Text(if (selectedGame == "Pattern Sequence" && showingPattern) "क्रम ध्यान से देखें…" else question.prompt,
                    color = ExtraInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp)
                question.options.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { option ->
                            val chosen = selected == option
                            Surface(
                                onClick = {
                                    if (feedback == null && !(selectedGame == "Pattern Sequence" && showingPattern)) {
                                        selected = option
                                        wasCorrect = option == question.answer
                                        feedback = if (wasCorrect) "सही जवाब! +10 points" else
                                            "आपने " + option + " चुना। सही उत्तर " + question.answer + " है।"
                                        if (wasCorrect) { score += 10; level = (level + 1).coerceAtMost(50) }
                                    }
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                enabled = feedback == null && !(selectedGame == "Pattern Sequence" && showingPattern),
                                color = when {
                                    chosen && wasCorrect -> Color(0xFFE9F7EF)
                                    chosen -> Color(0xFFFFF0EF)
                                    else -> Color(0xFFF5F7FB)
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (chosen && wasCorrect) ExtraGreen else if (chosen) ExtraRed else ExtraLine)
                            ) {
                                Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
                                    Text(option, color = ExtraInk, fontSize = if (option.length > 14) 10.sp else 16.sp,
                                        fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                if (feedback != null) {
                    Text(feedback!!, color = if (wasCorrect) ExtraGreen else ExtraRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(question.explanation, color = ExtraMuted, fontSize = 12.sp, lineHeight = 18.sp)
                    Button(onClick = {
                        question = makeExtraQuestion(selectedGame, level)
                        selected = null
                        feedback = null
                        wasCorrect = false
                    }, modifier = Modifier.fillMaxWidth()) { Text("अगला सवाल") }
                }
            }
        }
        Text("हर बार नए नंबर, क्रम और विकल्प • ऑफलाइन", color = ExtraMuted, fontSize = 10.sp)
    }
}

@Composable
fun MiniMathGame() {
    val operations = listOf("Addition", "Subtraction", "Multiplication")
    var operation by rememberSaveable { mutableStateOf("Addition") }
    var level by rememberSaveable(operation) { mutableIntStateOf(1) }
    var score by rememberSaveable(operation) { mutableIntStateOf(0) }
    var first by remember(operation) { mutableLongStateOf(0L) }
    var second by remember(operation) { mutableLongStateOf(0L) }
    var answer by rememberSaveable(operation) { mutableStateOf("") }
    var feedback by remember { mutableStateOf<String?>(null) }
    var correct by remember { mutableStateOf(false) }

    fun newQuestion() {
        val range = (10L + level.toLong() * 25L).coerceAtMost(100000L)
        val a = Random.nextLong(1L, range + 1L)
        val b = Random.nextLong(1L, range + 1L)
        if (operation == "Subtraction" && b > a) {
            first = b
            second = a
        } else {
            first = a
            second = b
        }
        answer = ""
        feedback = null
    }
    LaunchedEffect(operation, level) { newQuestion() }
    val symbol = when (operation) { "Addition" -> "+"; "Subtraction" -> "−"; else -> "×" }
    val expected = when (operation) {
        "Addition" -> first + second
        "Subtraction" -> first - second
        else -> first * second
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("MINI MATH", color = ExtraBlue, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            operations.forEach { item ->
                FilterChip(selected = operation == item, onClick = { operation = item },
                    label = { Text(item, fontSize = 10.sp) }, modifier = Modifier.weight(1f))
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, ExtraLine)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(operation.uppercase(), color = ExtraBlue, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                        Text("Level " + level, color = ExtraMuted, fontSize = 11.sp)
                    }
                    Text("Score " + score, color = ExtraBlue, fontWeight = FontWeight.Bold)
                }
                Text(first.toString() + "  " + symbol + "  " + second.toString() + "  =  ?",
                    color = ExtraInk, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp))
                OutlinedTextField(value = answer, onValueChange = { if (feedback == null) answer = it.filter { ch -> ch.isDigit() } },
                    modifier = Modifier.fillMaxWidth(), label = { Text("उत्तर लिखें") }, singleLine = true)
                if (feedback == null) {
                    Button(onClick = {
                        if (answer.isNotBlank()) {
                            correct = answer.toLongOrNull() == expected
                            feedback = if (correct) "बिल्कुल सही! +10 points" else
                                "आपका उत्तर " + answer + " है। सही उत्तर " + expected + " है।"
                            if (correct) { score += 10; level = (level + 1).coerceAtMost(1000) }
                        }
                    }, modifier = Modifier.fillMaxWidth(), enabled = answer.isNotBlank()) { Text("जाँचें") }
                } else {
                    Text(feedback!!, color = if (correct) ExtraGreen else ExtraRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("गणना: " + first + " " + symbol + " " + second + " = " + expected,
                        color = ExtraMuted, fontSize = 12.sp)
                    Button(onClick = { newQuestion() }, modifier = Modifier.fillMaxWidth()) { Text("अगला सवाल") }
                }
            }
        }
        Text("नंबर हर सवाल पर नए बनते हैं। Addition, Subtraction और Multiplication में सवालों की तय सूची नहीं है।",
            color = ExtraMuted, fontSize = 10.sp, lineHeight = 16.sp)
    }
}
