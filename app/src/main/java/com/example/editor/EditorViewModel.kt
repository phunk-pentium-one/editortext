package com.example.editor

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class EditorViewModel : ViewModel() {

    var textFieldValue by mutableStateOf(TextFieldValue(""))
        private set

    var currentFile by mutableStateOf<File?>(null)
        private set

    var fileName by mutableStateOf("Untitled.kt")
        private set

    var isUnsaved by mutableStateOf(false)
        private set

    var fileList by mutableStateOf<List<File>>(emptyList())
        private set

    var showFileDrawer by mutableStateOf(false)

    var showCreateDialog by mutableStateOf(false)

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

        val actualInsert = if (symbol == "Tab") "    " else symbol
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

    fun createNewFile(context: Context, newFileName: String) {
        if (newFileName.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            val dir = getStorageDir(context)
            val file = File(dir, newFileName.trim())
            if (!file.exists()) {
                file.createNewFile()
            }
            withContext(Dispatchers.Main) {
                currentFile = file
                fileName = file.name
                textFieldValue = TextFieldValue("")
                isUnsaved = false
                showCreateDialog = false
                loadFileList(context)
                statusMessage = "File '${file.name}' dibuat"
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
                fileName = file.name
                textFieldValue = TextFieldValue(text = content, selection = TextRange(0))
                isUnsaved = false
                showFileDrawer = false
                statusMessage = "Membuka '${file.name}'"
            }
        }
    }

    fun saveCurrentFile(context: Context) {
        val targetFile = currentFile
        if (targetFile == null) {
            showCreateDialog = true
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

    fun deleteFile(context: Context, file: File) {
        viewModelScope.launch(Dispatchers.IO) {
            if (file.exists()) {
                file.delete()
            }
            withContext(Dispatchers.Main) {
                if (currentFile?.absolutePath == file.absolutePath) {
                    currentFile = null
                    fileName = "Untitled.kt"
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

    private fun getStorageDir(context: Context): File {
        val dir = File(context.filesDir, "code_files")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }
}
