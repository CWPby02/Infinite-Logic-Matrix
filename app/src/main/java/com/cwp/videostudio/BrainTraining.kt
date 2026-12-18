package com.cwp.videostudio

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

private val BTBlue = Color(0xFF2457C5)
private val BTInk = Color(0xFF172033)
private val BTMuted = Color(0xFF667085)
private val BTLine = Color(0xFFE3E8F1)
private val BTCanvas = Color(0xFFF5F7FB)
private val BTGreen = Color(0xFF16834A)
private val BTRed = Color(0xFFB42318)

class BrainTrainingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = BTBlue, background = BTCanvas, surface = Color.White, onSurface = BTInk)) {
                BrainTrainingScreen(onBack = { finish() })
            }
        }
    }
}

private data class TrainingQuestion(
    val id: String,
    val prompt: String,
    val answer: String,
    val explanation: String,
    val category: String = "Logic / Output"
)

private object BrainQuestionEngine {
    private val random get() = Random.Default

    fun math(used: Set<String>): TrainingQuestion {
        repeat(3000) {
            val q = when (random.nextInt(5)) {
                0 -> {
                    val a = random.nextInt(18, 1000)
                    val b = random.nextInt(12, 500)
                    TrainingQuestion("mul:$a:$b", "$a × $b = ?", (a * b).toString(), "$a को $b से गुणा करने पर ${a * b} मिलता है।")
                }
                1 -> {
                    val a = random.nextInt(20, 500)
                    val b = random.nextInt(3, 30)
                    val c = random.nextInt(10, 300)
                    val answer = (a + c) * b - a
                    TrainingQuestion("multi:$a:$b:$c", "($a + $c) × $b − $a = ?", answer.toString(), "पहले कोष्ठक हल करें: ${a + c} × $b − $a = $answer।")
                }
                2 -> {
                    val start = random.nextInt(2, 500)
                    val step = random.nextInt(2, 40)
                    val answer = start + step * 4
                    val shown = (0..3).joinToString(", ") { (start + step * it).toString() }
                    TrainingQuestion("series:$start:$step", "अगली संख्या खोजें:\n$shown, ?", answer.toString(), "हर बार $step जुड़ रहा है। अगली संख्या $answer है।")
                }
                3 -> {
                    val pct = listOf(12, 15, 18, 20, 25, 35, 40, 45, 60, 65, 75, 80).random()
                    val n = random.nextInt(10, 300) * 20
                    val ans = n * pct / 100
                    TrainingQuestion("pct:$n:$pct", "$n का $pct% कितना होगा?", ans.toString(), "$n × $pct ÷ 100 = $ans।")
                }
                else -> {
                    val a = random.nextInt(10, 300)
                    val b = random.nextInt(2, 30)
                    val c = random.nextInt(2, 20)
                    val ans = a + b * c
                    TrainingQuestion("order:$a:$b:$c", "$a + ($b × $c) = ?", ans.toString(), "पहले गुणा: $b × $c = ${b * c}; फिर जोड़ने पर $ans।")
                }
            }
            if (q.id !in used) return q
        }
        error("Question space temporarily unavailable. Please try again.")
    }

    val topics = listOf("HTML", "CSS", "JavaScript", "Variables", "Data Types", "Operators", "If-Else", "Loops", "Arrays", "Functions", "DOM")

    fun coding(topic: String, used: Set<String>): TrainingQuestion {
        repeat(3000) {
            val n = random.nextInt(2, 1_000_000_000)
            val a = random.nextInt(2, 40)
            val b = random.nextInt(2, 25)
            val q = when (topic) {
                "HTML" -> when (random.nextInt(10)) {
                    0 -> TrainingQuestion("html-semantic:$n", "PROJECT TASK: एक dashboard page में मुख्य content के लिए कौन-सा semantic element सही है?", "main", "मुख्य और unique page content को <main> में रखें। Header, nav और footer अलग landmarks हैं।", "Project-based")
                    1 -> TrainingQuestion("html-alt:$n", "DEBUG THIS: product image screen reader के लिए meaningful नहीं है। कौन-सा attribute जोड़ना चाहिए?\n<img src=\"product-$n.webp\">", "alt", "Meaningful image के लिए alt attribute में उपयोगी text दें। Decorative image के लिए alt=\"\" रखें।", "Debugging")
                    2 -> TrainingQuestion("html-form:$n", "REAL-WORLD: checkout form में label पर tap करने से email input focus होना चाहिए। label को input से जोड़ने वाला attribute कौन-सा है?", "for", "label का for value input के id से match होना चाहिए। इससे accessibility और tap target बेहतर होते हैं।", "Real-world")
                    3 -> TrainingQuestion("html-link:$n", "DEBUG THIS: external link नई tab में खुलता है। reverse tabnabbing से बचाने के लिए कौन-सा rel value लगाएँ?", "noopener", "target=\"_blank\" के साथ rel=\"noopener\" लगाएँ; noreferrer भी privacy के लिए जोड़ा जा सकता है।", "Debugging")
                    4 -> TrainingQuestion("html-article:$n", "PROJECT TASK: blog listing में हर स्वतंत्र post preview को किस element में wrap करना सबसे अर्थपूर्ण है?", "article", "स्वतंत्र, दोबारा उपयोग या distribute की जा सकने वाली सामग्री के लिए <article> सही है।", "Project-based")
                    5 -> TrainingQuestion("html-button:$n", "REAL-WORLD: cart में quantity घटाने के लिए clickable control बनाना है। केवल click handler वाले div की जगह कौन-सा native element चुनेंगे?", "button", "Action trigger के लिए <button> इस्तेमाल करें। यह keyboard, focus और screen reader व्यवहार देता है।", "Real-world")
                    6 -> TrainingQuestion("html-table:$n", "LOGIC: marks table में column heading को data cell से अलग बताने के लिए कौन-सा cell tag सही है?", "th", "Table headings के लिए <th> और सामान्य data के लिए <td> इस्तेमाल होता है।", "Structure & Logic")
                    7 -> TrainingQuestion("html-seo:$n", "SEO TASK: browser tab और search result title तय करने वाला element कौन-सा है?", "title", "<title> को <head> के अंदर रखें। <h1> page के visible content का heading है।", "SEO / Real-world")
                    8 -> TrainingQuestion("html-list:$n", "PROJECT TASK: installation guide के numbered steps दिखाने हैं। कौन-सा list element चुनेंगे?", "ol", "क्रम महत्वपूर्ण हो और numbering चाहिए तो <ol> सही है; सामान्य unordered items के लिए <ul>।", "Project-based")
                    else -> TrainingQuestion("html-lazy:$n", "REAL-WORLD: gallery की off-screen images को जरूरत के करीब load कराने के लिए कौन-सा attribute उपयोग करेंगे?", "loading", "loading=\"lazy\" browser को off-screen images को जरूरत के करीब load करने देता है।", "Performance")
                }
                "CSS" -> when (random.nextInt(10)) {
                    0 -> TrainingQuestion("css-box:$n", "DEBUG THIS: card की declared width padding के कारण बाहर निकल रही है। predictable sizing के लिए box-sizing की कौन-सी value चुनेंगे?", "border-box", "border-box में declared width के अंदर content और padding शामिल होते हैं।", "Debugging")
                    1 -> TrainingQuestion("css-specificity:$n", "LOGIC: दोनों rules लागू हैं। किस रंग का text होगा?\n.card p { color: blue; }\n#panel p { color: red; }\nHTML: <div id=\"panel\" class=\"card\"><p>Text</p></div>", "red", "ID selector की specificity class selector से अधिक है, इसलिए #panel p जीतता है।", "CSS Logic")
                    2 -> TrainingQuestion("css-flex:$n", "PROJECT TASK: login panel को flex container के अंदर horizontal और vertical दोनों दिशाओं में center करना है। justify-content और align-items की values क्या होंगी?", "center, center", "justify-content main axis पर और align-items cross axis पर align करता है। दोनों center करने पर panel बीच में आएगा।", "Project-based")
                    3 -> TrainingQuestion("css-grid:$n", "PROJECT TASK: product cards की responsive grid में equal columns बनाने के लिए grid-template-columns में कौन-सा function उपयोग करेंगे?", "repeat", "repeat() से समान columns बनाए जा सकते हैं; जैसे repeat(3, 1fr)।", "Project-based")
                    4 -> TrainingQuestion("css-responsive:$n", "REAL-WORLD: mobile screen 600px या उससे कम होने पर navigation links को vertical stack करना है। किस CSS feature का उपयोग करेंगे?", "media query", "@media (max-width: 600px) के अंदर mobile-specific styles लिखें।", "Responsive Design")
                    5 -> TrainingQuestion("css-overflow:$n", "DEBUG THIS: long username card से बाहर निकल रहा है। एक line में text काटकर ... दिखाने वाली property कौन-सी है?", "text-overflow", "text-overflow: ellipsis के साथ overflow: hidden और white-space: nowrap भी चाहिए।", "Debugging")
                    6 -> TrainingQuestion("css-sticky:$n", "REAL-WORLD: article scroll करते समय section navigation viewport के top पर चिपकी रहे, लेकिन normal flow में भी रहे। position की कौन-सी value सही है?", "sticky", "position: sticky element को scroll threshold तक normal flow में रखता है और फिर चिपका देता है।", "Real-world")
                    7 -> TrainingQuestion("css-zindex:$n", "DEBUG THIS: modal को बाकी content के ऊपर लाना है, लेकिन z-index असर नहीं कर रहा। सामान्य positioned element के लिए कौन-सी property set करनी चाहिए?", "position", "सामान्य positioned elements पर z-index लागू होता है; जैसे position: relative या fixed।", "Debugging")
                    8 -> TrainingQuestion("css-variable:$n", "PROJECT TASK: पूरे website में brand color एक जगह से बदलना है। CSS custom property का नाम किस prefix से शुरू होता है?", "--", "CSS custom property -- से शुरू होती है, जैसे :root { --brand: #2457c5; }।", "Project-based")
                    else -> TrainingQuestion("css-layout:$n", "REAL-WORLD: sidebar और main content को बिना float के two-dimensional layout में रखना है। कौन-सा display mode चुनेंगे?", "grid", "दो-dimensional rows और columns वाले page layout के लिए CSS Grid उपयुक्त है।", "Real-world")
                }
                "JavaScript", "Variables" -> {
                    val x = random.nextInt(1, 1_000_000)
                    val y = random.nextInt(1, 1_000_000)
                    TrainingQuestion("var:$x:$y", "इस JavaScript का output क्या होगा?\n\nlet score = $x;\nscore += $y;\nconsole.log(score);", (x + y).toString(), "score में $y जोड़ने के बाद मान ${x + y} होगा।")
                }
                "Data Types" -> {
                    val value = random.nextInt(10, 1_000_000_000)
                    TrainingQuestion("type:$value", "JavaScript में इस expression का output क्या होगा?\n\nconsole.log(typeof ($value));", "number", "यह numeric literal है, इसलिए typeof का परिणाम number होगा।")
                }
                "Operators" -> {
                    val x = random.nextInt(20, 100_000)
                    val y = random.nextInt(2, 10_000)
                    val op = listOf("+", "-", "*", "%").random()
                    val ans = when (op) { "+" -> x + y; "-" -> x - y; "*" -> x * y; else -> x % y }
                    TrainingQuestion("op:$x:$y:$op", "JavaScript output बताओ:\n\nconsole.log($x $op $y);", ans.toString(), "$x $op $y का परिणाम $ans है।")
                }
                "If-Else" -> {
                    val threshold = random.nextInt(10, 1_000_000)
                    val value = random.nextInt(1, 1_000_000)
                    val answer = if (value >= threshold) "PASS" else "TRY AGAIN"
                    TrainingQuestion("if:$threshold:$value", "इस कोड का output क्या होगा?\n\nlet marks = $value;\nif (marks >= $threshold) {\n  console.log('PASS');\n} else {\n  console.log('TRY AGAIN');\n}", answer, "क्योंकि $value ${if (value >= threshold) ">=" else "<"} $threshold, इसलिए output $answer होगा।")
                }
                "Loops" -> {
                    val start = random.nextInt(1, 1_000_000)
                    val end = start + random.nextInt(3, 1000)
                    val sum = (start..end).sum()
                    TrainingQuestion("loop:$start:$end", "Loop पूरा होने पर sum क्या होगा?\n\nlet sum = 0;\nfor (let i = $start; i <= $end; i++) {\n  sum += i;\n}\nconsole.log(sum);", sum.toString(), "$start से $end तक सभी पूर्णांक जोड़ने पर $sum मिलता है।")
                }
                "Arrays" -> {
                    val values = List(5) { random.nextInt(1, 100) }
                    val index = random.nextInt(0, values.size)
                    val arr = values.joinToString(", ")
                    TrainingQuestion("array:$arr:$index", "इस JavaScript का output क्या होगा?\n\nconst nums = [$arr];\nconsole.log(nums[$index]);", values[index].toString(), "Array index 0 से शुरू होता है। Index $index पर ${values[index]} है।")
                }
                "Functions" -> {
                    val x = random.nextInt(2, 100)
                    val y = random.nextInt(2, 100)
                    TrainingQuestion("fn:$x:$y", "इस function का output क्या होगा?\n\nfunction calculate(a, b) {\n  return a * 2 + b;\n}\nconsole.log(calculate($x, $y));", (x * 2 + y).toString(), "Function $x × 2 + $y लौटाता है, यानी ${x * 2 + y}।")
                }
                else -> {
                    val value = random.nextInt(10, 1_000_000_000)
                    TrainingQuestion("dom:$value", "इस DOM code में textContent क्या सेट होगा?\n\nconst title = document.querySelector('h1');\ntitle.textContent = 'Level-$value';", "Level-$value", "textContent को 'Level-$value' दिया गया है।")
                }
            }
            if (q.id !in used) return q
        }
        error("इस विषय के लिए अभी नया सवाल नहीं मिला। दूसरा विषय चुनकर फिर कोशिश करें।")
    }
}

private fun history(context: Context, key: String): Set<String> =
    context.getSharedPreferences("brain_training_history", Context.MODE_PRIVATE).getStringSet(key, emptySet())?.toSet() ?: emptySet()

private fun rememberQuestion(context: Context, key: String, id: String) {
    val prefs = context.getSharedPreferences("brain_training_history", Context.MODE_PRIVATE)
    val updated = prefs.getStringSet(key, emptySet())?.toMutableSet() ?: mutableSetOf()
    updated.add(id)
    prefs.edit().putStringSet(key, updated).apply()
}

private fun markDailyGoal(context: Context) {
    val prefs = context.getSharedPreferences("brain_training_progress", Context.MODE_PRIVATE)
    val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
    val last = prefs.getString("last_day", "") ?: ""
    if (last != today) {
        val old = prefs.getInt("streak", 0)
        val cal = java.util.Calendar.getInstance()
        cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
        val yesterday = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(cal.time)
        val next = if (last == yesterday) old + 1 else 1
        prefs.edit().putInt("streak", next).putString("last_day", today).apply()
    }
}

@Composable
fun BrainTrainingScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("brain_training_progress", Context.MODE_PRIVATE) }
    var selectedTab by rememberSaveable { mutableStateOf("Math Challenge") }
    var topic by rememberSaveable { mutableStateOf("JavaScript") }
    var dropdownOpen by remember { mutableStateOf(false) }
    var mathQuestion by remember { mutableStateOf<TrainingQuestion?>(null) }
    var codeQuestion by remember { mutableStateOf<TrainingQuestion?>(null) }
    var answer by rememberSaveable { mutableStateOf("") }
    var feedback by remember { mutableStateOf<String?>(null) }
    var correct by remember { mutableStateOf(false) }
    var mathScore by rememberSaveable { mutableIntStateOf(0) }
    var codeScore by rememberSaveable { mutableIntStateOf(0) }
    var memoryLevel by rememberSaveable { mutableIntStateOf(4) }
    var targets by remember { mutableStateOf<List<Int>>(emptyList()) }
    var picks by remember { mutableStateOf(setOf<Int>()) }
    var showingPattern by remember { mutableStateOf(false) }
    var memoryLocked by remember { mutableStateOf(false) }
    var memoryMessage by remember { mutableStateOf("पैटर्न दिखाएँ पर टैप करें।") }
    var timerSeconds by rememberSaveable { mutableIntStateOf(25 * 60) }
    var timerRunning by rememberSaveable { mutableStateOf(false) }
    var timerDone by rememberSaveable { mutableStateOf(false) }
    var streak by remember { mutableIntStateOf(prefs.getInt("streak", 0)) }
    var questionError by remember { mutableStateOf<String?>(null) }

    fun loadMath() {
        try {
            val q = BrainQuestionEngine.math(history(context, "math"))
            rememberQuestion(context, "math", q.id)
            mathQuestion = q
            answer = ""
            feedback = null
            questionError = null
        } catch (e: Exception) { questionError = e.message }
    }
    fun loadCode(forTopic: String = topic) {
        try {
            val q = BrainQuestionEngine.coding(forTopic, history(context, "code_$forTopic"))
            rememberQuestion(context, "code_$forTopic", q.id)
            codeQuestion = q
            answer = ""
            feedback = null
            questionError = null
        } catch (e: Exception) { questionError = e.message }
    }

    LaunchedEffect(timerRunning) {
        while (timerRunning && timerSeconds > 0) {
            delay(1000)
            timerSeconds = (timerSeconds - 1).coerceAtLeast(0)
        }
        if (timerSeconds == 0 && timerRunning) {
            timerRunning = false
            timerDone = true
            markDailyGoal(context)
            streak = prefs.getInt("streak", 0)
        }
    }
    LaunchedEffect(Unit) { loadMath(); loadCode() }

    Column(Modifier.fillMaxSize().background(BTCanvas).verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("‹", Modifier.clickable(onClick = onBack).padding(end = 12.dp), color = BTBlue, fontSize = 32.sp)
            Column(Modifier.weight(1f)) {
                Text("INFINITE LOGIC MATRIX", color = BTMuted, fontSize = 9.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold)
                Text("Brain Training", color = BTInk, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            }
            Surface(color = Color(0xFFEAF0FF), shape = RoundedCornerShape(20.dp)) {
                Text("STREAK $streak", Modifier.padding(horizontal = 10.dp, vertical = 7.dp), color = BTBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = BTBlue), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("FOCUS SESSION", color = Color.White.copy(.75f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("%02d:%02d".format(timerSeconds / 60, timerSeconds % 60), color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                    Button(onClick = {
                        if (timerDone) { timerSeconds = 25 * 60; timerDone = false; timerRunning = false }
                        else if (timerSeconds == 25 * 60 && !timerRunning) timerRunning = true
                        else timerRunning = !timerRunning
                    }, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = BTBlue)) {
                        Text(if (timerDone) "Restart" else if (timerRunning) "Pause" else if (timerSeconds == 25 * 60) "Start" else "Resume")
                    }
                }
                Text(if (timerDone) "Session complete. Daily streak updated." else "25-minute focus timer • Pause and resume anytime", color = Color.White.copy(.8f), fontSize = 11.sp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("Math Challenge", "Coding Logic", "Memory Grid", "More Games", "Mini Math").forEach { tab ->
                val active = selectedTab == tab
                Surface(onClick = { selectedTab = tab; answer = ""; feedback = null }, modifier = Modifier.weight(1f), color = if (active) BTBlue else Color.White, shape = RoundedCornerShape(10.dp), border = androidx.compose.foundation.BorderStroke(1.dp, if (active) BTBlue else BTLine)) {
                    Text(tab, Modifier.padding(vertical = 11.dp, horizontal = 3.dp), color = if (active) Color.White else BTMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }
            }
        }
        when (selectedTab) {
            "Math Challenge" -> {
                TrainingCard(title = "MENTAL MATH", subtitle = "बिना कैलकुलेटर हल करें", score = mathScore.toString()) {
                    Text(mathQuestion?.prompt ?: "सवाल तैयार हो रहा है…", color = BTInk, fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp)
                    AnswerArea(answer, { answer = it }, feedback, correct, questionError)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            val q = mathQuestion ?: return@Button
                            if (feedback != null || answer.isBlank()) return@Button
                            correct = answer.trim() == q.answer
                            if (correct) {
                                mathScore++
                                feedback = "सही जवाब!"
                                if (mathScore >= 5) { markDailyGoal(context); streak = prefs.getInt("streak", 0) }
                            }
                            else feedback = "आपने ${answer.trim()} लिखा, लेकिन सही उत्तर ${q.answer} है। नीचे कारण और नियम देखें।"
                        }, modifier = Modifier.weight(1f), enabled = feedback == null) { Text("जाँचें") }
                        OutlinedButton(onClick = { loadMath() }, modifier = Modifier.weight(1f)) { Text("अगला सवाल") }
                    }
                    if (feedback != null) Text(mathQuestion?.explanation.orEmpty(), color = BTMuted, fontSize = 12.sp)
                }
            }
            "Coding Logic" -> {
                TrainingCard(title = "CODING DRY RUN", subtitle = "अपना programming topic चुनें", score = codeScore.toString()) {
                    Box {
                        OutlinedButton(onClick = { dropdownOpen = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("विषय: $topic     ▾")
                        }
                        DropdownMenu(expanded = dropdownOpen, onDismissRequest = { dropdownOpen = false }, modifier = Modifier.heightIn(max = 360.dp).background(Color.White)) {
                            BrainQuestionEngine.topics.forEach { item ->
                                DropdownMenuItem(text = { Text(item) }, onClick = {
                                    topic = item; dropdownOpen = false; loadCode(item)
                                })
                            }
                        }
                    }
                    Text(codeQuestion?.category?.uppercase() ?: "CODING LOGIC", color = BTBlue, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    Text(codeQuestion?.prompt ?: "पज़ल तैयार हो रहा है…", color = BTInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp, modifier = Modifier.fillMaxWidth().background(Color(0xFFF0F4FA), RoundedCornerShape(12.dp)).padding(13.dp))
                    AnswerArea(answer, { answer = it }, feedback, correct, questionError)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            val q = codeQuestion ?: return@Button
                            if (feedback != null || answer.isBlank()) return@Button
                            correct = answer.trim() == q.answer
                            if (correct) {
                                codeScore++
                                feedback = "बिल्कुल सही!"
                                if (codeScore >= 3) { markDailyGoal(context); streak = prefs.getInt("streak", 0) }
                            }
                            else feedback = "आपने ${answer.trim()} लिखा, लेकिन सही उत्तर ${q.answer} है। नीचे कारण और नियम देखें।"
                        }, modifier = Modifier.weight(1f), enabled = feedback == null) { Text("जाँचें") }
                        OutlinedButton(onClick = { loadCode() }, modifier = Modifier.weight(1f)) { Text("अगला पज़ल") }
                    }
                    if (feedback != null) Text(codeQuestion?.explanation.orEmpty(), color = BTMuted, fontSize = 12.sp)
                }
            }
            "More Games" -> ExtraBrainGames()
            "Mini Math" -> MiniMathGame()
            else -> {
                TrainingCard(title = "MEMORY GRID", subtitle = "चमकते हुए बॉक्स याद रखें", score = "Level $memoryLevel") {
                    Text(memoryMessage, color = BTMuted, fontSize = 13.sp)
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        (0..3).forEach { r ->
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                (0..3).forEach { c ->
                                    val idx = r * 4 + c
                                    val isTarget = idx in targets
                                    val isPicked = idx in picks
                                    val color = when {
                                        isPicked && isTarget -> Color(0xFF16834A)
                                        isPicked && !isTarget -> Color(0xFFB42318)
                                        showingPattern && isTarget -> BTBlue
                                        else -> Color.White
                                    }
                                    Box(Modifier.weight(1f).aspectRatio(1f).background(color, RoundedCornerShape(9.dp)).border(1.dp, BTLine, RoundedCornerShape(9.dp)).clickable(enabled = !showingPattern && !memoryLocked && targets.isNotEmpty() && !timerDone) {
                                        if (idx in picks) return@clickable
                                        picks = picks + idx
                                        if (idx !in targets) {
                                            memoryLevel = (memoryLevel - 1).coerceAtLeast(4)
                                            memoryMessage = "गलत चयन: लाल बॉक्स लक्ष्य में नहीं था। नीले बॉक्स असली pattern दिखाते हैं। याद करने के बाद अगला pattern शुरू करें।"
                                            memoryLocked = true
                                            showingPattern = true
                                        } else if (picks.size == targets.size) {
                                            memoryMessage = "शानदार! पूरा पैटर्न सही याद रखा।"
                                            memoryLocked = true
                                            memoryLevel = (memoryLevel + 1).coerceAtMost(10)
                                            showingPattern = false
                                            markDailyGoal(context); streak = prefs.getInt("streak", 0)
                                        }
                                    }, contentAlignment = Alignment.Center) {
                                        Text(if (isPicked && isTarget) "✓" else if (isPicked) "×" else "", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                    Button(onClick = {
                        if (memoryLocked) { picks = emptySet(); targets = emptyList(); memoryLocked = false; showingPattern = false }
                        val seen = history(context, "memory")
                        var next: List<Int>
                        var attempts = 0
                        do {
                            next = (0..15).shuffled().take(memoryLevel).sorted()
                            attempts++
                        } while (next.joinToString(",") in seen && attempts < 10000)
                        val key = next.joinToString(",")
                        if (key in seen) {
                            memoryMessage = "इस स्तर के बहुत से पैटर्न खेले जा चुके हैं। अगला स्तर आज़माएँ।"
                        } else {
                            rememberQuestion(context, "memory", key)
                            targets = next
                            picks = emptySet()
                            memoryLocked = false
                            showingPattern = true
                            memoryMessage = "पैटर्न ध्यान से देखें…"
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text(if (memoryLocked) "अगला पैटर्न" else "पैटर्न दिखाएँ • $memoryLevel बॉक्स") }
                    LaunchedEffect(showingPattern, targets, memoryLocked) {
                        if (showingPattern && !memoryLocked) {
                            delay(1500)
                            showingPattern = false
                            memoryMessage = "अब वही $memoryLevel बॉक्स चुनें।"
                        }
                    }
                }
            }
        }
        Text("सवाल आपके डिवाइस पर बनते हैं • इंटरनेट की ज़रूरत नहीं", Modifier.fillMaxWidth(), color = BTMuted, fontSize = 10.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun TrainingCard(title: String, subtitle: String, score: String, content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, BTLine)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title, color = BTBlue, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
                    Text(subtitle, color = BTMuted, fontSize = 11.sp)
                }
                Text(score, color = BTBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            HorizontalDivider(color = BTLine)
            content()
        }
    }
}

@Composable
private fun AnswerArea(value: String, onValue: (String) -> Unit, feedback: String?, correct: Boolean, error: String?) {
    OutlinedTextField(value = value, onValueChange = onValue, modifier = Modifier.fillMaxWidth(), label = { Text("अपना उत्तर लिखें") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text))
    if (feedback != null) Text(feedback, color = if (correct) BTGreen else BTRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    if (error != null) Text(error, color = BTRed, fontSize = 11.sp)
}
