package com.example.editor.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.editor.EditorViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodeEditorScreen(viewModel: EditorViewModel) {
    val context = LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var newFileNameInput by remember { mutableStateOf("") }
    val isDark = isSystemInDarkTheme()

    // Refresh file list on startup
    LaunchedEffect(Unit) {
        viewModel.loadFileList(context)
    }

    // Show toast status messages
    viewModel.statusMessage?.let { msg ->
        LaunchedEffect(msg) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearStatusMessage()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(300.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "File Explorer",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Button(
                        onClick = {
                            newFileNameInput = ""
                            viewModel.showCreateDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("File Baru")
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(8.dp))

                    if (viewModel.fileList.isEmpty()) {
                        Text(
                            text = "Belum ada file tersimpan",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    } else {
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState())
                        ) {
                            viewModel.fileList.forEach { file ->
                                val isSelected = viewModel.currentFile?.absolutePath == file.absolutePath
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    NavigationDrawerItem(
                                        icon = { Icon(Icons.AutoMirrored.Filled.InsertDriveFile, contentDescription = null) },
                                        label = { Text(file.name) },
                                        selected = isSelected,
                                        onClick = {
                                            viewModel.openFile(file)
                                            scope.launch { drawerState.close() }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { viewModel.deleteFile(context, file) }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Hapus file",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        val titleText = viewModel.fileName + if (viewModel.isUnsaved) " *" else ""
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Monospace
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Daftar File")
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            newFileNameInput = ""
                            viewModel.showCreateDialog = true
                        }) {
                            Icon(Icons.Default.Add, contentDescription = "File Baru")
                        }
                        IconButton(onClick = { viewModel.saveCurrentFile(context) }) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = "Simpan File",
                                tint = if (viewModel.isUnsaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = if (isDark) Color(0xFF1E1E1E) else Color(0xFFF3F3F3)
                    )
                )
            },
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isDark) Color(0xFF252526) else Color(0xFFE8E8E8))
                ) {
                    // Quick Symbol Toolbar
                    val symbols = listOf("Tab", "{", "}", "(", ")", "[", "]", ";", ":", "=", "\"", "'", "<", ">", "+", "-", "*", "/", "_", "$")
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(symbols) { symbol ->
                            Surface(
                                onClick = { viewModel.insertSymbol(symbol) },
                                shape = MaterialTheme.shapes.small,
                                color = if (isDark) Color(0xFF333333) else Color(0xFFDCDCDC),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                ) {
                                    Text(
                                        text = symbol,
                                        style = TextStyle(
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Color.White else Color.Black
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Line & Column Status Bar
                    val (line, col) = getCursorLineAndColumn(
                        viewModel.textFieldValue.text,
                        viewModel.textFieldValue.selection.min
                    )
                    val totalLines = viewModel.textFieldValue.text.count { it == '\n' } + 1
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Baris $line, Kolom $col",
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Text(
                            text = "Total $totalLines baris",
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            val editorBgColor = if (isDark) Color(0xFF1E1E1E) else Color.White
            val editorTextColor = if (isDark) Color(0xFFD4D4D4) else Color(0xFF1E1E1E)
            val lineNumberBgColor = if (isDark) Color(0xFF252526) else Color(0xFFF0F0F0)
            val lineNumberTextColor = if (isDark) Color(0xFF858585) else Color(0xFFA0A0A0)

            val verticalScrollState = rememberScrollState()
            val horizontalScrollState = rememberScrollState()

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(editorBgColor)
            ) {
                // Line Numbers Column
                val lineCount = viewModel.textFieldValue.text.count { it == '\n' } + 1
                val lineNumbersText = (1..lineCount).joinToString("\n")

                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .background(lineNumberBgColor)
                        .verticalScroll(verticalScrollState)
                        .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)
                ) {
                    Text(
                        text = lineNumbersText,
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                            color = lineNumberTextColor,
                            lineHeight = 20.sp
                        )
                    )
                }

                // Code Input Area
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(verticalScrollState)
                        .horizontalScroll(horizontalScrollState)
                        .padding(top = 8.dp, start = 8.dp, end = 16.dp, bottom = 8.dp)
                ) {
                    BasicTextField(
                        value = viewModel.textFieldValue,
                        onValueChange = { viewModel.onTextFieldValueChange(it) },
                        textStyle = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                            color = editorTextColor,
                            lineHeight = 20.sp
                        ),
                        visualTransformation = CodeSyntaxTransformation(isDarkTheme = isDark),
                        cursorBrush = SolidColor(if (isDark) Color(0xFFAEAFAD) else Color.Black),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    // Create File Dialog
    if (viewModel.showCreateDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.showCreateDialog = false },
            title = { Text("Buat File Baru") },
            text = {
                Column {
                    Text("Masukkan nama file (contoh: main.kt, script.py, index.html):")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newFileNameInput,
                        onValueChange = { newFileNameInput = it },
                        singleLine = true,
                        placeholder = { Text("Untitled.kt") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val name = newFileNameInput.ifBlank { "Untitled.kt" }
                        viewModel.createNewFile(context, name)
                    }
                ) {
                    Text("Buat")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showCreateDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

private fun getCursorLineAndColumn(text: String, selectionMin: Int): Pair<Int, Int> {
    val safePos = selectionMin.coerceIn(0, text.length)
    val textUpToCursor = text.substring(0, safePos)
    val line = textUpToCursor.count { it == '\n' } + 1
    val lastNewLineIndex = textUpToCursor.lastIndexOf('\n')
    val col = if (lastNewLineIndex == -1) safePos + 1 else safePos - lastNewLineIndex
    return Pair(line, col)
}
