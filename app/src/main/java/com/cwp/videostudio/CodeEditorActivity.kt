package com.cwp.videostudio

import android.content.Intent
import android.database.Cursor
import android.provider.DocumentsContract
import android.net.Uri
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class CodeEditorActivity : ComponentActivity() {
    private lateinit var editor: WebView
    private lateinit var folderPickerLauncher: ActivityResultLauncher<Uri?>
    private var pendingFolderSave: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        folderPickerLauncher = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { treeUri ->
            val payload = pendingFolderSave
            pendingFolderSave = null
            if (treeUri == null || payload == null) return@registerForActivityResult
            try {
                contentResolver.takePersistableUriPermission(
                    treeUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
                saveProjectToTree(treeUri, payload)
                Toast.makeText(this, "Project files saved to selected folder", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Folder save failed: ${e.message ?: "unknown error"}", Toast.LENGTH_LONG).show()
            }
        }

        editor = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            settings.allowContentAccess = false
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            addJavascriptInterface(EditorBridge(), "AndroidBridge")
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val uri = request.url
                    // Keep the editor inside its bundled asset. Preview navigation happens
                    // inside its sandboxed iframe and does not need top-level navigation.
                    return !(uri.scheme == "file" && uri.path?.startsWith("/android_asset/") == true)
                }
            }
            setBackgroundColor(android.graphics.Color.rgb(13, 13, 13))
            loadUrl("file:///android_asset/code-editor.html")
        }
        setContentView(editor)
    }

    override fun onDestroy() {
        if (::editor.isInitialized) {
            editor.removeJavascriptInterface("AndroidBridge")
            editor.stopLoading()
            editor.loadUrl("about:blank")
            editor.destroy()
        }
        super.onDestroy()
    }

    inner class EditorBridge {
        @JavascriptInterface
        fun saveProjectToFolder(payload: String) {
            runOnUiThread {
                pendingFolderSave = payload
                folderPickerLauncher.launch(null)
            }
        }

        @JavascriptInterface
        fun exportProject(payload: String) {
            try {
                val data = JSONObject(payload)
                val rawName = data.optString("name", "cwp-project")
                val name = rawName.replace(Regex("[^A-Za-z0-9._-]"), "_")
                    .trim('.', '_', '-').ifBlank { "cwp-project" }
                val files = data.getJSONObject("files")
                if (files.length() == 0) throw IllegalArgumentException("Project has no files")

                val exportDir = File(cacheDir, "editor_exports").apply { mkdirs() }
                val zip = File(exportDir, "$name.zip")
                ZipOutputStream(FileOutputStream(zip)).use { out ->
                    val keys = files.keys()
                    while (keys.hasNext()) {
                        val rawPath = keys.next()
                        val path = rawPath.replace("\\", "/").trim()
                        val parts = path.split("/")
                        if (path.isBlank() || path.startsWith("/") ||
                            parts.any { it.isBlank() || it == "." || it == ".." }) continue

                        out.putNextEntry(ZipEntry(parts.joinToString("/")))
                        out.write(files.getString(rawPath).toByteArray(Charsets.UTF_8))
                        out.closeEntry()
                    }
                }
                if (zip.length() == 0L) throw IllegalArgumentException("No valid project files to export")

                val uri: Uri = FileProvider.getUriForFile(
                    this@CodeEditorActivity,
                    "$packageName.fileprovider",
                    zip
                )
                runOnUiThread {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/zip"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    startActivity(Intent.createChooser(intent, "Export project ZIP"))
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(
                        this@CodeEditorActivity,
                        "Export failed: ${e.message ?: "unknown error"}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

    private fun saveProjectToTree(treeUri: Uri, payload: String) {
        val data = JSONObject(payload)
        val files = data.getJSONObject("files")
        if (files.length() == 0) throw IllegalArgumentException("Project has no files")

        val rootId = DocumentsContract.getTreeDocumentId(treeUri)
        val keys = files.keys()
        while (keys.hasNext()) {
            val rawPath = keys.next()
            val path = rawPath.replace("\\", "/").trim()
            val parts = path.split("/")
            if (path.isBlank() || path.startsWith("/") ||
                parts.any { it.isBlank() || it == "." || it == ".." }) continue

            var parentId = rootId
            for (folder in parts.dropLast(1)) {
                parentId = findOrCreateDirectory(treeUri, parentId, folder)
            }

            val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentId)
            val childUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentId)
            contentResolver.query(
                childUri,
                arrayOf(
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    DocumentsContract.Document.COLUMN_MIME_TYPE
                ),
                null, null, null
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    val displayName = cursor.getString(1)
                    val mime = cursor.getString(2)
                    if (displayName == parts.last() && mime != DocumentsContract.Document.MIME_TYPE_DIR) {
                        val oldId = cursor.getString(0)
                        DocumentsContract.deleteDocument(
                            contentResolver,
                            DocumentsContract.buildDocumentUriUsingTree(treeUri, oldId)
                        )
                        break
                    }
                }
            }

            val mimeType = when (parts.last().substringAfterLast('.', "").lowercase()) {
                "html", "htm" -> "text/html"
                "css" -> "text/css"
                "js" -> "text/javascript"
                "json" -> "application/json"
                "svg" -> "image/svg+xml"
                "png" -> "image/png"
                "jpg", "jpeg" -> "image/jpeg"
                else -> "text/plain"
            }
            val fileUri = DocumentsContract.createDocument(
                contentResolver, parentUri, mimeType, parts.last()
            ) ?: throw IllegalStateException("Could not create ${parts.last()}")
            contentResolver.openOutputStream(fileUri, "wt")?.use { output ->
                output.write(files.getString(rawPath).toByteArray(Charsets.UTF_8))
            } ?: throw IllegalStateException("Could not write ${parts.last()}")
        }
    }

    private fun findOrCreateDirectory(treeUri: Uri, parentId: String, name: String): String {
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentId)
        contentResolver.query(
            childrenUri,
            arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE
            ),
            null, null, null
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                if (cursor.getString(1) == name &&
                    cursor.getString(2) == DocumentsContract.Document.MIME_TYPE_DIR) {
                    return cursor.getString(0)
                }
            }
        }

        val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentId)
        val directoryUri = DocumentsContract.createDocument(
            contentResolver,
            parentUri,
            DocumentsContract.Document.MIME_TYPE_DIR,
            name
        ) ?: throw IllegalStateException("Could not create folder $name")
        return DocumentsContract.getDocumentId(directoryUri)
    }
    }
}
