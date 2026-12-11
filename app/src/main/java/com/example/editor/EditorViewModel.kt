package com.example.editor

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.editor.model.ProgrammingLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class EditorViewModel : ViewModel() {

    var textFieldValue by mutableStateOf(TextFieldValue(""))
        private set

    var currentFile by mutableStateOf<File?>(null)
        private set

    var currentUri by mutableStateOf<Uri?>(null)
        private set

    var fileName by mutableStateOf("document.txt")
        private set

    var currentLanguage by mutableStateOf(ProgrammingLanguage.TXT)
        private set

    var isUnsaved by mutableStateOf(false)
        private set

    var fileList by mutableStateOf<List<File>>(emptyList())
        private set

    var externalFolderName by mutableStateOf<String?>(null)
        private set

    var externalFolderFiles by mutableStateOf<List<DocumentFile>>(emptyList())
        private set

    var showFileDrawer by mutableStateOf(false)

    var showCreateDialog by mutableStateOf(false)

    var showSaveAsDialog by mutableStateOf(false)

    var statusMessage by mutableStateOf<String?>(null)
        private set

    fun onTextFieldValueChange(newValue: TextFieldValue) {
        if (newValue.text != textFieldValue.text) {
            isUnsaved = true
        }
        textFieldValue = newValue
    }

    fun insertSymbol(symbol: String) {
        val text = textFieldValue.text
        val selection = textFieldValue.selection
        val start = selection.min.coerceIn(0, text.length)
        val end = selection.max.coerceIn(0, text.length)

        val actualInsert = when (symbol) {
            "Tab" -> "    "
            "Unindent" -> {
                val textBefore = text.substring(0, start)
                val spacesToRemove = when {
                    textBefore.endsWith("    ") -> 4
                    textBefore.endsWith("   ") -> 3
                    textBefore.endsWith("  ") -> 2
                    textBefore.endsWith(" ") -> 1
                    else -> 0
                }
                if (spacesToRemove > 0) {
                    val newText = text.substring(0, start - spacesToRemove) + text.substring(end)
                    val newCursor = start - spacesToRemove
                    textFieldValue = TextFieldValue(text = newText, selection = TextRange(newCursor))
                    isUnsaved = true
                }
                return
            }
            "←" -> {
                val newCursor = (start - 1).coerceAtLeast(0)
                textFieldValue = textFieldValue.copy(selection = TextRange(newCursor))
                return
            }
            "→" -> {
                val newCursor = (end + 1).coerceAtMost(text.length)
                textFieldValue = textFieldValue.copy(selection = TextRange(newCursor))
                return
            }
            "Space" -> " "
            "Enter" -> "\n"
            else -> symbol
        }

        val newText = text.substring(0, start) + actualInsert + text.substring(end)
        val newCursor = start + actualInsert.length

        textFieldValue = TextFieldValue(
            text = newText,
            selection = TextRange(newCursor)
        )
        isUnsaved = true
    }

    fun loadFileList(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val dir = getStorageDir(context)
            val files = dir.listFiles()?.filter { it.isFile }?.sortedByDescending { it.lastModified() } ?: emptyList()
            withContext(Dispatchers.Main) {
                fileList = files
            }
        }
    }

    fun createNewFile(context: Context, newFileName: String, selectedLanguage: ProgrammingLanguage = ProgrammingLanguage.TXT) {
        if (newFileName.isBlank()) return
        val finalFileName = if (!newFileName.contains('.')) {
            newFileName.trim() + selectedLanguage.defaultExtension
        } else {
            newFileName.trim()
        }

        viewModelScope.launch(Dispatchers.IO) {
            val dir = getStorageDir(context)
            val file = File(dir, finalFileName)
            if (!file.exists()) {
                file.createNewFile()
            }
            withContext(Dispatchers.Main) {
                currentFile = file
                currentUri = null
                fileName = file.name
                currentLanguage = ProgrammingLanguage.fromFileName(file.name)
                textFieldValue = TextFieldValue("")
                isUnsaved = false
                showCreateDialog = false
                loadFileList(context)
                statusMessage = "File '${file.name}' dibuat (${currentLanguage.displayName})"
            }
        }
    }

    fun openFile(file: File) {
        viewModelScope.launch(Dispatchers.IO) {
            val content = try {
                file.readText()
            } catch (e: Exception) {
                ""
            }
            withContext(Dispatchers.Main) {
                currentFile = file
                currentUri = null
                fileName = file.name
                currentLanguage = ProgrammingLanguage.fromFileName(file.name)
                textFieldValue = TextFieldValue(text = content, selection = TextRange(0))
                isUnsaved = false
                showFileDrawer = false
                statusMessage = "Membuka '${file.name}'"
            }
        }
    }

    fun openFileUri(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val content = try {
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    inputStream.bufferedReader().use { it.readText() }
                } ?: ""
            } catch (e: Exception) {
                ""
            }
            val resolvedFileName = getFileNameFromUri(context, uri) ?: "file.txt"
            withContext(Dispatchers.Main) {
                currentFile = null
                currentUri = uri
                fileName = resolvedFileName
                currentLanguage = ProgrammingLanguage.fromFileName(resolvedFileName)
                textFieldValue = TextFieldValue(text = content, selection = TextRange(0))
                isUnsaved = false
                showFileDrawer = false
                statusMessage = "Membuka '$resolvedFileName'"
            }
        }
    }

    fun openDocumentFile(context: Context, docFile: DocumentFile) {
        openFileUri(context, docFile.uri)
    }

    fun openFolderUri(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val tree = DocumentFile.fromTreeUri(context, uri)
            val files = tree?.listFiles()?.filter { it.isFile }?.sortedBy { it.name } ?: emptyList()
            val folderName = tree?.name ?: "Folder Lokal"
            withContext(Dispatchers.Main) {
                externalFolderName = folderName
                externalFolderFiles = files
                showFileDrawer = true
                statusMessage = "Folder '$folderName' dibuka (${files.size} file)"
            }
        }
    }

    fun saveCurrentFile(context: Context) {
        val targetUri = currentUri
        if (targetUri != null) {
            exportToUri(context, targetUri)
            return
        }

        val targetFile = currentFile
        if (targetFile == null) {
            showSaveAsDialog = true
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                targetFile.writeText(textFieldValue.text)
                withContext(Dispatchers.Main) {
                    isUnsaved = false
                    statusMessage = "File '${targetFile.name}' tersimpan"
                    loadFileList(context)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    statusMessage = "Gagal menyimpan file: ${e.message}"
                }
            }
        }
    }

    fun saveAs(context: Context, newFileName: String) {
        if (newFileName.isBlank()) return
        val finalName = if (!newFileName.contains('.')) {
            newFileName.trim() + currentLanguage.defaultExtension
        } else {
            newFileName.trim()
        }

        viewModelScope.launch(Dispatchers.IO) {
            val dir = getStorageDir(context)
            val file = File(dir, finalName)
            try {
                file.writeText(textFieldValue.text)
                withContext(Dispatchers.Main) {
                    currentFile = file
                    currentUri = null
                    fileName = file.name
                    currentLanguage = ProgrammingLanguage.fromFileName(file.name)
                    isUnsaved = false
                    showSaveAsDialog = false
                    loadFileList(context)
                    statusMessage = "Disimpan sebagai '${file.name}'"
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    statusMessage = "Gagal simpan sebagai: ${e.message}"
                }
            }
        }
    }

    fun exportToUri(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.bufferedWriter().use { it.write(textFieldValue.text) }
                }
                val resolvedName = getFileNameFromUri(context, uri) ?: fileName
                withContext(Dispatchers.Main) {
                    currentUri = uri
                    currentFile = null
                    fileName = resolvedName
                    currentLanguage = ProgrammingLanguage.fromFileName(resolvedName)
                    isUnsaved = false
                    statusMessage = "Berhasil mengekspor '$resolvedName'"
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    statusMessage = "Gagal ekspor file: ${e.message}"
                }
            }
        }
    }

    fun deleteFile(context: Context, file: File) {
        viewModelScope.launch(Dispatchers.IO) {
            if (file.exists()) {
                file.delete()
            }
            withContext(Dispatchers.Main) {
                if (currentFile?.absolutePath == file.absolutePath) {
                    currentFile = null
                    currentUri = null
                    fileName = "document.txt"
                    currentLanguage = ProgrammingLanguage.TXT
                    textFieldValue = TextFieldValue("")
                    isUnsaved = false
                }
                loadFileList(context)
                statusMessage = "File '${file.name}' dihapus"
            }
        }
    }

    fun clearStatusMessage() {
        statusMessage = null
    }

    private fun getFileNameFromUri(context: Context, uri: Uri): String? {
        var name: String? = null
        if (uri.scheme == "content") {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index != -1) {
                        name = cursor.getString(index)
                    }
                }
            }
        }
        if (name == null) {
            name = uri.path?.substringAfterLast('/')
        }
        return name
    }

    private fun getStorageDir(context: Context): File {
        val dir = File(context.filesDir, "code_files")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }
}
