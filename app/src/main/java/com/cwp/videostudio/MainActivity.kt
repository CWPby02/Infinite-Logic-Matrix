package com.cwp.videostudio

import android.os.Bundle
import android.util.Base64
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val Ink = Color(0xFF20242B)
private val Muted = Color(0xFF777D87)
private val Paper = Color(0xFFF5F6F8)
private val Yellow = Color(0xFFF2C94C)
private val Red = Color(0xFFD64545)
private val Border = Color(0xFFE6E8EC)

private const val STARTER_HTML = """<!doctype html>
<html>
<head>
<meta name="viewport" content="width=device-width, initial-scale=1">
<style>
*{box-sizing:border-box}body{margin:0;background:#10131b;color:#f4f4f5;
font-family:Arial,sans-serif;display:grid;place-items:center;min-height:100vh}
.card{padding:28px;border:1px solid #3b4252;border-radius:18px;background:#1b2230;
text-align:center;box-shadow:0 18px 50px #0008}
h1{color:#facc15;margin:0 0 10px}p{color:#cbd5e1;margin:0}
</style></head>
<body><div class="card"><h1>Hello, CWP!</h1><p>Your live preview appears here.</p></div></body>
</html>"""

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(
                primary = Ink, onPrimary = Color.White, secondary = Yellow,
                background = Paper, surface = Color.White, onSurface = Ink
            )) {
                Surface(Modifier.fillMaxSize(), color = Paper) { CodingStudioScreen() }
            }
        }
    }
}

@Composable
private fun CodingStudioScreen() {
    var source by remember { mutableStateOf(STARTER_HTML) }
    var previewHtml by remember { mutableStateOf(STARTER_HTML) }
    var wpm by remember { mutableFloatStateOf(180f) }
    var isTyping by remember { mutableStateOf(false) }
    var typingJob by remember { mutableStateOf<Job?>(null) }
    var isShorts by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    fun stopTyping() {
        typingJob?.cancel()
        typingJob = null
        isTyping = false
    }

    fun startTyping() {
        stopTyping()
        isTyping = true
        val snapshot = source
        previewHtml = ""
        typingJob = scope.launch {
            val intervalMs = (60_000f / (wpm * 5f)).toLong().coerceAtLeast(8L)
            for (index in snapshot.indices) {
                if (index % 8 == 0 || index == snapshot.lastIndex) {
                    previewHtml = snapshot.substring(0, index + 1)
                }
                delay(intervalMs)
            }
            previewHtml = snapshot
            isTyping = false
            typingJob = null
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("CWP", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("VIDEO STUDIO", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text("CODING WORKSPACE", color = Muted, fontSize = 10.sp, letterSpacing = 1.8.sp)
            }
            Box(modifier = Modifier.border(1.dp, Border, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(if (isTyping) "●  PLAYING" else "●  READY", color = if (isTyping) Color(0xFF26845B) else Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionHeading("PROJECT FORMAT", "Choose your video canvas")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FormatOption("SHORTS", "9:16", isShorts, Modifier.weight(1f)) { isShorts = true }
                FormatOption("LONG VIDEO", "16:9", !isShorts, Modifier.weight(1f)) { isShorts = false }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                SectionHeading("PREVIEW CANVAS", if (isShorts) "Vertical · 1080 × 1920" else "Landscape · 1920 × 1080")
                Text(if (isTyping) "RENDERING" else "LIVE", color = if (isTyping) Red else Color(0xFF26845B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                    val canvasModifier = if (isShorts) {
                        Modifier.width(220.dp).aspectRatio(9f / 16f)
                    } else {
                        Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                    }
                    Box(modifier = canvasModifier.border(1.dp, Border, RoundedCornerShape(10.dp)).background(Color.White, RoundedCornerShape(10.dp))) {
                        PreviewPane(
                            html = previewHtml.ifBlank { "<html><body style='font-family:Arial;padding:24px;color:#777'>Preview will appear here while typing…</body></html>" },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                SectionHeading("CODE EDITOR", "HTML · CSS · JavaScript")
                Text("EDIT", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                BasicTextField(
                    value = source,
                    onValueChange = { source = it },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 230.dp).padding(14.dp),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = Color(0xFF252A32), fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp, lineHeight = 18.sp
                    ),
                    decorationBox = { inner ->
                        Box {
                            if (source.isEmpty()) Text("Write or paste your HTML, CSS and JS here…", color = Muted, fontSize = 12.sp)
                            inner()
                        }
                    }
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { stopTyping(); previewHtml = source },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Run Preview", fontWeight = FontWeight.SemiBold) }
                OutlinedButton(
                    onClick = { stopTyping(); source = STARTER_HTML; previewHtml = STARTER_HTML },
                    modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)
                ) { Text("Reset Sample", color = Ink) }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SectionHeading("TYPING ANIMATION", "Simulate code being typed")
                Text("${wpm.toInt()} WPM", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Slider(value = wpm, onValueChange = { wpm = it }, valueRange = 30f..600f)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { startTyping() }, enabled = !isTyping && source.isNotBlank(),
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Yellow, contentColor = Ink, disabledContainerColor = Color(0xFFE8E8E8)),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Start Typing", fontWeight = FontWeight.Bold) }
                OutlinedButton(
                    onClick = { stopTyping(); previewHtml = source },
                    modifier = Modifier.weight(1f), enabled = isTyping, shape = RoundedCornerShape(12.dp)
                ) { Text("Stop", color = if (isTyping) Red else Muted) }
            }
        }

        Text(
            "CURRENT BUILD · Coding workspace preview only. MP4 recording, sound effects and timeline are not implemented yet.",
            color = Muted, fontSize = 10.sp, lineHeight = 15.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
        Text(subtitle, color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun FormatOption(title: String, ratio: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val bg = if (selected) Color(0xFFFFF8DF) else Color.White
    val stroke = if (selected) Yellow else Border
    Surface(
        onClick = onClick,
        modifier = modifier.border(if (selected) 1.5.dp else 1.dp, stroke, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        color = bg
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(ratio, color = Muted, fontSize = 12.sp)
                if (selected) Text("SELECTED", color = Color(0xFF927000), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PreviewPane(html: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    AndroidView(
        modifier = modifier,
        factory = {
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                webChromeClient = WebChromeClient()
                webViewClient = WebViewClient()
                setBackgroundColor(android.graphics.Color.WHITE)
            }
        },
        update = { webView ->
            val encoded = Base64.encodeToString(html.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
            webView.loadData(encoded, "text/html; charset=utf-8", "base64")
        },
        onRelease = { it.destroy() }
    )
}
