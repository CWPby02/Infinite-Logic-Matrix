package com.cwp.videostudio

import android.os.Bundle
import android.util.Base64
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(Modifier.fillMaxSize(), color = Color(0xFF0B0E14)) {
                    CodingStudioScreen()
                }
            }
        }
    }
}

@Composable
private fun CodingStudioScreen() {
    var source by remember { mutableStateOf(STARTER_HTML) }
    var displayedCode by remember { mutableStateOf("") }
    var wpm by remember { mutableFloatStateOf(180f) }
    var isTyping by remember { mutableStateOf(false) }
    var typingJob by remember { mutableStateOf<Job?>(null) }
    var layoutMode by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    fun stopTyping() {
        typingJob?.cancel()
        typingJob = null
        isTyping = false
    }

    fun startTyping() {
        stopTyping()
        displayedCode = ""
        isTyping = true
        val snapshot = source
        typingJob = scope.launch {
            val intervalMs = (60_000f / (wpm * 5f)).toLong().coerceAtLeast(8L)
            for (index in snapshot.indices) {
                displayedCode = snapshot.substring(0, index + 1)
                delay(intervalMs)
            }
            isTyping = false
        }
    }

    Column(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("CWP VIDEO STUDIO", color = Color(0xFFFACC15), style = MaterialTheme.typography.titleMedium)
                Text("Coding Studio • Module A foundation", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
            }
            Text(if (isTyping) "● PLAYING TYPING" else "● READY",
                color = if (isTyping) Color(0xFF4ADE80) else Color.LightGray)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { layoutMode = 0 }) { Text("9:16 Shorts") }
            OutlinedButton(onClick = { layoutMode = 1 }) { Text("16:9 Long") }
        }

        Text("LIVE PREVIEW", color = Color(0xFFFACC15), style = MaterialTheme.typography.labelLarge)
        PreviewPane(
            html = if (displayedCode.isNotEmpty()) displayedCode else source,
            modifier = Modifier.fillMaxWidth().weight(if (layoutMode == 0) 1.1f else 1f)
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("CODE EDITOR", color = Color(0xFFFACC15), style = MaterialTheme.typography.labelLarge)
            Text("${wpm.toInt()} WPM", color = Color.LightGray)
        }

        androidx.compose.foundation.text.BasicTextField(
            value = source,
            onValueChange = {
                source = it
                displayedCode = ""
            },
            modifier = Modifier.fillMaxWidth()
                .weight(if (layoutMode == 0) 1f else 1.2f)
                .background(Color(0xFF151A24), MaterialTheme.shapes.medium)
                .padding(12.dp),
            textStyle = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFE2E8F0)),
            decorationBox = { inner ->
                Box {
                    if (source.isEmpty()) Text("Paste HTML/CSS/JS here…", color = Color.Gray)
                    inner()
                }
            }
        )

        Text("Typing speed", color = Color.LightGray)
        Slider(value = wpm, onValueChange = { wpm = it }, valueRange = 30f..600f)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { startTyping() }, enabled = !isTyping && source.isNotBlank(),
                modifier = Modifier.weight(1f)) { Text("Start Auto Typing") }
            OutlinedButton(onClick = { stopTyping(); displayedCode = source },
                modifier = Modifier.weight(1f)) { Text("Stop / Show All") }
        }
        Text("Foundation only: live HTML preview + WPM typing simulation. MP4 capture and audio sync are next.",
            color = Color.Gray, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun PreviewPane(html: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    AndroidView(
        modifier = modifier.background(Color.White, MaterialTheme.shapes.medium),
        factory = {
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = false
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
