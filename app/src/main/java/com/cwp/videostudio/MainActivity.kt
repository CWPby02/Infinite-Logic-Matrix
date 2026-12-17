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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private val Ink = Color(0xFF20242B)
private val Muted = Color(0xFF858B95)
private val Paper = Color(0xFFF5F6F8)
private val Yellow = Color(0xFFF2C94C)
private val SoftYellow = Color(0xFFFFF8DF)
private val Border = Color(0xFFE7E9ED)
private val DarkEditor = Color(0xFF17191F)
private val Green = Color(0xFF29965A)

private const val STARTER_HTML = """<!doctype html><html><head><meta name="viewport" content="width=device-width,initial-scale=1"><style>*{box-sizing:border-box}body{margin:0;min-height:100vh;display:grid;place-items:center;background:#F2C94C;color:#17191F;font-family:Arial}main{text-align:center;padding:24px}h1{font-size:clamp(34px,9vw,64px);letter-spacing:-2px;margin:0;font-weight:900}p{font-size:15px}</style></head><body><main><h1>HELLO CWP</h1><p>Your creative code starts here.</p></main></body></html>"""

private enum class Tab(val label: String, val icon: String) {
    HOME("Home", "⌂"), CODING("Coding", "</>"), EDITOR("Editor", "▣"), ASSETS("Assets", "◇"), PROJECTS("Projects", "▤")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Ink, onPrimary = Color.White, secondary = Yellow, background = Paper, surface = Color.White, onSurface = Ink)) {
                Surface(Modifier.fillMaxSize(), color = Paper) { CwpApp() }
            }
        }
    }
}

@Composable
private fun CwpApp() {
    var tab by remember { mutableStateOf(Tab.HOME) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 18.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).background(Yellow, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Text("C", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Black) }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("CODE WITH PIYUSH", color = Muted, fontSize = 9.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
                Text("VIDEO STUDIO", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            }
            Text("OFFLINE READY", color = Green, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
        Box(Modifier.weight(1f)) {
            when (tab) {
                Tab.HOME -> HomeScreen { tab = it }
                Tab.CODING -> CodingScreen()
                Tab.EDITOR -> FeatureScreen("Video Editor", "Build and arrange your video scenes.", listOf("Multi-track timeline", "Trim and split", "Transitions and effects", "Audio controls"))
                Tab.ASSETS -> FeatureScreen("Asset Library", "Your reusable creative resources.", listOf("Fonts", "Sound effects", "Backgrounds", "Saved templates"))
                Tab.PROJECTS -> FeatureScreen("Projects", "Continue your recent work.", listOf("Recent projects", "Drafts", "Saved scenes", "Export history"))
            }
        }
        NavigationBar(containerColor = Color.White, tonalElevation = 3.dp) {
            Tab.values().forEach { item ->
                NavigationBarItem(selected = tab == item, onClick = { tab = item }, icon = { Text(item.icon, fontSize = 17.sp, fontWeight = FontWeight.Bold) }, label = { Text(item.label, fontSize = 9.sp) }, colors = NavigationBarItemDefaults.colors(selectedIndicatorColor = SoftYellow, selectedIconColor = Ink, selectedTextColor = Ink, unselectedIconColor = Muted, unselectedTextColor = Muted))
            }
        }
    }
}

@Composable
private fun HomeScreen(open: (Tab) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("CREATIVE WORKSPACE", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
        Text("Make something\nremarkable.", color = Ink, fontSize = 31.sp, lineHeight = 36.sp, fontWeight = FontWeight.ExtraBold)
        Text("Your tools for coding videos and creative editing.", color = Muted, fontSize = 13.sp)
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Yellow)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("START CREATING", color = Ink.copy(alpha = .65f), fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
                Text("Coding Studio", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Text("Write code, preview it live and create a coding scene.", color = Ink, fontSize = 12.sp)
                Button(onClick = { open(Tab.CODING) }, colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Color.White), shape = RoundedCornerShape(11.dp)) { Text("Open Coding Studio") }
            }
        }
        Text("WORKSPACE", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        listOf(Triple("Video Editor", "Arrange clips and build videos", Tab.EDITOR), Triple("Asset Library", "Fonts, sounds and backgrounds", Tab.ASSETS), Triple("Projects", "Drafts and recent work", Tab.PROJECTS)).forEach { entry ->
            Surface(onClick = { open(entry.third) }, color = Color.White, shape = RoundedCornerShape(15.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Border)) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).background(SoftYellow, RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) { Text(entry.third.icon, color = Ink, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) { Text(entry.first, color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp); Text(entry.second, color = Muted, fontSize = 11.sp) }
                    Text("›", color = Muted, fontSize = 23.sp)
                }
            }
        }
        Text("UI FOUNDATION BUILD · Some editing and export tools are still under development.", color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun CodingScreen() {
    var code by remember { mutableStateOf(STARTER_HTML) }
    var preview by remember { mutableStateOf(STARTER_HTML) }
    var shorts by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("CODING STUDIO", color = Muted, fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
            Text("Code. Preview. Create.", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(true, false).forEach { value ->
                Surface(onClick = { shorts = value }, color = if (shorts == value) SoftYellow else Color.White, shape = RoundedCornerShape(10.dp), border = androidx.compose.foundation.BorderStroke(1.dp, if (shorts == value) Yellow else Border)) {
                    Text(if (value) "SHORTS · 9:16" else "LONG · 16:9", Modifier.padding(horizontal = 13.dp, vertical = 10.dp), color = Ink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("LIVE PREVIEW", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
            Text(if (shorts) "9:16 CANVAS" else "16:9 CANVAS", color = Muted, fontSize = 9.sp)
        }
        Card(shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(1.dp)) {
            Box(Modifier.fillMaxWidth().padding(10.dp), contentAlignment = Alignment.Center) {
                val canvas = if (shorts) Modifier.fillMaxWidth(.65f).aspectRatio(9f / 16f) else Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                Box(canvas.background(Yellow, RoundedCornerShape(10.dp))) { HtmlPreview(preview, Modifier.fillMaxSize()) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { preview = code }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Yellow, contentColor = Ink), shape = RoundedCornerShape(10.dp)) { Text("Run Preview") }
            OutlinedButton(onClick = { code = STARTER_HTML; preview = STARTER_HTML }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) { Text("Reset Sample", color = Ink) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("CODE EDITOR", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
            Text("HTML · CSS · JS", color = Muted, fontSize = 9.sp)
        }
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = DarkEditor)) {
            Column(Modifier.fillMaxWidth().padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    listOf(Color(0xFFE66B63), Yellow, Green).forEach { Box(Modifier.padding(end = 5.dp).size(7.dp).background(it, CircleShape)) }
                    Text("index.html", color = Color(0xFFB6BBC5), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                }
                Spacer(Modifier.height(10.dp))
                BasicTextField(value = code, onValueChange = { code = it }, modifier = Modifier.fillMaxWidth().heightIn(min = 240.dp, max = 420.dp).verticalScroll(rememberScrollState()), textStyle = androidx.compose.ui.text.TextStyle(color = Color(0xFFE5E7EB), fontFamily = FontFamily.Monospace, fontSize = 11.sp, lineHeight = 17.sp), decorationBox = { inner -> Box { if (code.isEmpty()) Text("Start writing your code…", color = Muted); inner() } })
            }
        }
        Text("DESIGN PREVIEW · Syntax highlighting, line numbers, MP4 recording and audio sync are not implemented yet.", color = Muted, fontSize = 10.sp, lineHeight = 14.sp)
    }
}

@Composable
private fun FeatureScreen(title: String, subtitle: String, items: List<String>) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("CWP WORKSPACE", color = Muted, fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
        Text(title, color = Ink, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, color = Muted, fontSize = 13.sp)
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Yellow)) {
            Box(Modifier.fillMaxWidth().height(125.dp), contentAlignment = Alignment.Center) { Text(title.uppercase(), color = Ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp) }
        }
        Text("WORKSPACE SECTIONS", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        items.forEachIndexed { index, item ->
            Surface(color = Color.White, shape = RoundedCornerShape(14.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Border)) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(30.dp).background(SoftYellow, RoundedCornerShape(9.dp)), contentAlignment = Alignment.Center) { Text((index + 1).toString().padStart(2, '0'), color = Ink, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.width(12.dp)); Text(item, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Text("DESIGN PREVIEW · Functional tools for this workspace will be added in later builds.", color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun HtmlPreview(html: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    AndroidView(modifier = modifier, factory = {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()
            setBackgroundColor(android.graphics.Color.rgb(242, 201, 76))
        }
    }, update = { view ->
        val encoded = Base64.encodeToString(html.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        view.loadData(encoded, "text/html; charset=utf-8", "base64")
    }, onRelease = { it.destroy() })
}
