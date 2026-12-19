package com.cwp.videostudio

import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Blue = Color(0xFF2457C5)
private val BlueDark = Color(0xFF173B88)
private val BlueSoft = Color(0xFFEAF0FF)
private val Ink = Color(0xFF172033)
private val Muted = Color(0xFF667085)
private val Canvas = Color(0xFFF5F7FB)
private val Line = Color(0xFFE3E8F1)
private val Green = Color(0xFF16834A)
private val Red = Color(0xFFB42318)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Blue, onPrimary = Color.White, background = Canvas, surface = Color.White, onSurface = Ink)) {
                Surface(Modifier.fillMaxSize(), color = Canvas) { InfiniteMatrixApp() }
            }
        }
    }
}

@Composable
private fun InfiniteMatrixApp() {
    val context = LocalContext.current
    var activeMode by rememberSaveable { mutableStateOf<GameMode?>(null) }
    var timed by rememberSaveable { mutableStateOf(false) }
    var puzzle by remember { mutableStateOf<Puzzle?>(null) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var bestScore by rememberSaveable { mutableIntStateOf(0) }
    var streak by rememberSaveable { mutableIntStateOf(0) }
    var level by rememberSaveable { mutableIntStateOf(1) }
    var seconds by rememberSaveable { mutableIntStateOf(60) }
    var selected by remember { mutableStateOf<String?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var wasCorrect by remember { mutableStateOf(false) }
    var paused by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(activeMode, timed, paused, feedback) {
        while (activeMode != null && timed && !paused && feedback == null && seconds > 0) {
            delay(1000)
            seconds -= 1
        }
        if (seconds <= 0 && activeMode != null) {
            feedback = "Time is up! Your score: $score"
            wasCorrect = false
        }
    }

    fun newPuzzle() {
        val mode = activeMode ?: return
        puzzle = PuzzleEngine.generate(mode, level)
        selected = null
        feedback = null
    }

    fun start(mode: GameMode) {
        activeMode = mode
        score = 0
        streak = 0
        level = 1
        seconds = 60
        paused = false
        puzzle = PuzzleEngine.generate(mode, 1)
        selected = null
        feedback = null
    }

    fun submit(choice: String) {
        if (feedback != null) return
        selected = choice
        val correct = choice == puzzle?.answer
        wasCorrect = correct
        if (correct) {
            score += 10
            bestScore = maxOf(bestScore, score)
            streak += 1
            if (streak % 5 == 0) level += 1
            if (timed) seconds += 5
            feedback = "Correct! +10 points"
        } else {
            streak = 0
            if (timed) seconds = (seconds - 3).coerceAtLeast(0)
            feedback = "आपने $choice चुना, लेकिन सही उत्तर ${puzzle?.answer} है। नीचे तरीका देखें।"
        }
    }

    if (activeMode == null) {
        HomeScreen(bestScore = bestScore, level = level, timed = timed, onTimedChange = { timed = it }, onStart = ::start, onBrainTraining = { context.startActivity(Intent(context, BrainTrainingActivity::class.java)) }, onCodeEditor = { context.startActivity(Intent(context, CodeEditorActivity::class.java)) })
    } else {
        GameScreen(
            mode = activeMode!!,
            puzzle = puzzle,
            score = score,
            streak = streak,
            level = level,
            timed = timed,
            seconds = seconds,
            selected = selected,
            feedback = feedback,
            wasCorrect = wasCorrect,
            paused = paused,
            onPause = { paused = !paused },
            onBack = { activeMode = null; puzzle = null; feedback = null },
            onAnswer = ::submit,
            onNext = ::newPuzzle
        )
    }
}

@Composable
private fun HomeScreen(bestScore: Int, level: Int, timed: Boolean, onTimedChange: (Boolean) -> Unit, onStart: (GameMode) -> Unit, onBrainTraining: () -> Unit, onCodeEditor: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).background(Blue, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Text("IM", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("INFINITE LOGIC", color = Muted, fontSize = 10.sp, letterSpacing = 1.7.sp, fontWeight = FontWeight.Bold)
                Text("MATRIX", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = .5.sp)
            }
            Surface(color = BlueSoft, shape = RoundedCornerShape(20.dp)) {
                Text("v0.1", Modifier.padding(horizontal = 12.dp, vertical = 7.dp), color = Blue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("Train your logic.", color = Ink, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 34.sp)
            Text("One matrix at a time. Keep your mind moving.", color = Muted, fontSize = 13.sp)
        }
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Blue)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Text("YOUR PROGRESS", color = Color.White.copy(alpha = .75f), fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatItem("BEST SCORE", bestScore.toString(), Modifier.weight(1f))
                    StatItem("CURRENT LEVEL", level.toString(), Modifier.weight(1f))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Time Attack", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("60 seconds • +5 correct • −3 incorrect", color = Color.White.copy(alpha = .78f), fontSize = 10.sp)
                    }
                    Switch(checked = timed, onCheckedChange = onTimedChange, colors = SwitchDefaults.colors(checkedThumbColor = Blue, checkedTrackColor = Color.White, uncheckedThumbColor = Color.White, uncheckedTrackColor = BlueDark))
                }
            }
        }
        Card(onClick = onBrainTraining, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(46.dp).background(BlueSoft, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                    Text("BT", color = Blue, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Brain Training", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Math • Coding Logic • Memory Grid • Focus Timer", color = Muted, fontSize = 10.sp)
                }
                Text("›", color = Blue, fontSize = 27.sp)
            }
        }
        Card(onClick = onCodeEditor, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(46.dp).background(Color(0xFFFFF7D6), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                    Text("</>", color = Color(0xFF8A6800), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Code Editor", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("HTML • CSS • JavaScript • Live Preview", color = Muted, fontSize = 10.sp)
                }
                Text("›", color = Blue, fontSize = 27.sp)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("CHOOSE A CHALLENGE", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
            Spacer(Modifier.weight(1f))
            Text("4 MODES", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        GameMode.values().forEachIndexed { index, mode ->
            ModeCard(mode = mode, index = index + 1, onClick = { onStart(mode) })
        }
        Text("OFFLINE READY  •  NO ACCOUNT REQUIRED", Modifier.fillMaxWidth(), color = Muted, fontSize = 9.sp, letterSpacing = .8.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun StatItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.background(Color.White.copy(alpha = .12f), RoundedCornerShape(12.dp)).padding(11.dp)) {
        Text(label, color = Color.White.copy(alpha = .7f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun ModeCard(mode: GameMode, index: Int, onClick: () -> Unit) {
    Surface(onClick = onClick, color = Color.White, shape = RoundedCornerShape(17.dp), border = BorderStroke(1.dp, Line), shadowElevation = 1.dp) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).background(BlueSoft, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                Text(mode.symbol, color = Blue, fontSize = if (mode.symbol.length > 1) 16.sp else 24.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(mode.title, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(mode.subtitle, color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
            }
            Text("›", color = Blue, fontSize = 27.sp, fontWeight = FontWeight.Light)
        }
    }
}

@Composable
private fun GameScreen(
    mode: GameMode, puzzle: Puzzle?, score: Int, streak: Int, level: Int, timed: Boolean, seconds: Int,
    selected: String?, feedback: String?, wasCorrect: Boolean, paused: Boolean,
    onPause: () -> Unit, onBack: () -> Unit, onAnswer: (String) -> Unit, onNext: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("‹", Modifier.clickable(onClick = onBack).padding(end = 12.dp), color = Blue, fontSize = 32.sp)
            Column(Modifier.weight(1f)) {
                Text(mode.title.uppercase(), color = Muted, fontSize = 9.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold)
                Text("Level $level", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            }
            if (timed) {
                Surface(color = if (seconds <= 15) Color(0xFFFFE8E6) else BlueSoft, shape = RoundedCornerShape(12.dp)) {
                    Text("$seconds s", Modifier.padding(horizontal = 13.dp, vertical = 9.dp), color = if (seconds <= 15) Red else Blue, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            SmallStat("SCORE", score.toString(), Modifier.weight(1f))
            SmallStat("STREAK", streak.toString(), Modifier.weight(1f))
            SmallStat("LEVEL", level.toString(), Modifier.weight(1f))
        }
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("SOLVE THE CHALLENGE", color = Blue, fontSize = 10.sp, letterSpacing = 1.3.sp, fontWeight = FontWeight.ExtraBold)
                Text(puzzle?.question.orEmpty(), color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp)
                if (puzzle?.cells?.isNotEmpty() == true) {
                    MatrixGrid(puzzle.cells)
                } else {
                    Box(Modifier.fillMaxWidth().background(BlueSoft, RoundedCornerShape(14.dp)).padding(vertical = 26.dp), contentAlignment = Alignment.Center) {
                        Text(puzzle?.question.orEmpty(), color = BlueDark, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                    }
                }
                Text(puzzle?.hint.orEmpty(), color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
            }
        }
        Text("SELECT YOUR ANSWER", color = Ink, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
        val choices = puzzle?.choices.orEmpty()
        choices.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { choice ->
                    val isSelected = selected == choice
                    Surface(
                        onClick = { onAnswer(choice) },
                        modifier = Modifier.weight(1f).height(56.dp),
                        enabled = feedback == null && !paused,
                        color = if (isSelected && feedback != null && !wasCorrect) Color(0xFFFFE8E6) else if (isSelected) BlueSoft else Color.White,
                        shape = RoundedCornerShape(13.dp),
                        border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected && feedback != null && !wasCorrect) Red else if (isSelected) Blue else Line)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(choice, color = if (isSelected && feedback != null && !wasCorrect) Red else if (isSelected) Blue else Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        if (feedback != null) {
            Card(shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = if (wasCorrect) Color(0xFFE9F7EF) else Color(0xFFFFF0EF))) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(feedback, color = if (wasCorrect) Green else Red, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(puzzle?.explanation.orEmpty(), color = Ink, fontSize = 12.sp, lineHeight = 17.sp)
                    if (timed && seconds <= 0) {
                        Text("Run finished. Go back to choose another challenge.", color = Muted, fontSize = 11.sp)
                    } else {
                        Button(onClick = onNext, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Blue), shape = RoundedCornerShape(11.dp)) {
                            Text("अगला सवाल")
                        }
                    }
                }
            }
        }
        if (timed && feedback == null) {
            OutlinedButton(onClick = onPause, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(11.dp)) {
                Text(if (paused) "Resume timer" else "Pause timer", color = Blue)
            }
        }
        Text("PUZZLES ARE GENERATED ON YOUR DEVICE", Modifier.fillMaxWidth(), color = Muted, fontSize = 9.sp, textAlign = TextAlign.Center, letterSpacing = .6.sp)
    }
}

@Composable
private fun SmallStat(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier, color = Color.White, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(11.dp)) {
            Text(label, color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun MatrixGrid(cells: List<String>) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        cells.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { value ->
                    Box(Modifier.weight(1f).aspectRatio(1.45f).background(if (value == "?") BlueSoft else Canvas, RoundedCornerShape(12.dp)).border(1.dp, if (value == "?") Blue.copy(alpha = .35f) else Line, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                        Text(value, color = if (value == "?") Blue else Ink, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
