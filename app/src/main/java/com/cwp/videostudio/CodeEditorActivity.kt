package com.cwp.videostudio

import android.content.Intent
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class CodeEditorActivity : ComponentActivity() {
    private lateinit var editor: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        editor = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            settings.allowContentAccess = false
            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()
            addJavascriptInterface(EditorBridge(), "AndroidBridge")
            setBackgroundColor(android.graphics.Color.rgb(16, 19, 24))
            loadUrl("file:///android_asset/code-editor.html")
        }
        setContentView(editor)
    }

    inner class EditorBridge {
        @JavascriptInterface fun goBack() { runOnUiThread { finish() } }
        @JavascriptInterface fun exportProject(payload: String) {
            try {
                val data = JSONObject(payload)
                val name = data.optString("name", "cwp-project").replace(Regex("[^A-Za-z0-9._-]"), "_")
                val files = data.getJSONObject("files")
                val zip = File(cacheDir, "$name.zip")
                ZipOutputStream(FileOutputStream(zip)).use { out ->
                    val keys = files.keys()
                    while (keys.hasNext()) {
                        val path = keys.next().replace("\\", "/").trimStart('/')
                        if (path.split('/').any { it == ".." }) continue
                        out.putNextEntry(ZipEntry(path))
                        out.write(files.getString(path).toByteArray(Charsets.UTF_8))
                        out.closeEntry()
                    }
                }
                val uri = FileProvider.getUriForFile(this@CodeEditorActivity, "$packageName.fileprovider", zip)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/zip"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(Intent.createChooser(intent, "Export project ZIP"))
            } catch (e: Exception) {
                runOnUiThread { Toast.makeText(this@CodeEditorActivity, "Export failed: ${e.message}", Toast.LENGTH_LONG).show() }
            }
        }
    }
}