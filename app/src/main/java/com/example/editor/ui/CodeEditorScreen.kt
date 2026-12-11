package com.example.editor.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.SaveAs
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
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.editor.EditorViewModel
import com.example.editor.model.ProgrammingLanguage
import kotlinx.coroutines.launch

@Composable
fun LanguageLogoBadge(
    language: ProgrammingLanguage,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = language.badgeColor,
        modifier = modifier
    ) {
        Text(
            text = language.logoText,
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = language.badgeTextColor
            ),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CodeEditorScreen(viewModel: EditorViewModel) {
    val context = LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var newFileNameInput by remember { mutableStateOf("") }
    var saveAsFileNameInput by remember { mutableStateOf("") }
    var selectedLanguageForNewFile by remember { mutableStateOf(ProgrammingLanguage.TXT) }
    var selectedLanguageForSaveAs by remember { mutableStateOf(ProgrammingLanguage.TXT) }
    val isDark = isSystemInDarkTheme()

    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    // Activity Result Launchers for Opening Local Files, Folders, and Save As / Export
    val openFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.openFileUri(context, it) }
    }

    val openFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let { viewModel.openFolderUri(context, it) }
    }

    val saveAsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        uri?.let { viewModel.exportToUri(context, it) }
    }

    // Request focus for keyboard on screen startup
    LaunchedEffect(Unit) {
        viewModel.loadFileList(context)
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    // Show toast status messages
    viewModel.statusMessage?.let { msg ->
        LaunchedEffect(msg) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearStatusMessage()
        }
    }

    val verticalScrollState = rememberScrollState()
    val horizontalScrollState = rememberScrollState()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(320.dp)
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

                    // File & Folder Action Buttons
                    Button(
                        onClick = {
                            newFileNameInput = "document"
                            selectedLanguageForNewFile = ProgrammingLanguage.TXT
                            viewModel.showCreateDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("File Baru")
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedButton(
                        onClick = {
                            openFileLauncher.launch(arrayOf("*/*"))
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.FileOpen, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Buka File Lokal")
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedButton(
                        onClick = {
                            openFolderLauncher.launch(null)
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Folder, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Buka Folder Lokal")
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // External Folder Files Section
                        if (viewModel.externalFolderName != null) {
                            Text(
                                text = "Folder: ${viewModel.externalFolderName}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                            viewModel.externalFolderFiles.forEach { docFile ->
                                val fileLang = docFile.name?.let { ProgrammingLanguage.fromFileName(it) } ?: ProgrammingLanguage.TXT
                                NavigationDrawerItem(
                                    icon = { LanguageLogoBadge(language = fileLang) },
                                    label = { Text(docFile.name ?: "File") },
                                    selected = viewModel.fileName == docFile.name,
                                    onClick = {
                                        viewModel.openDocumentFile(context, docFile)
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        // App Local Files Section
                        Text(
                            text = "Penyimpanan Aplikasi:",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )

                        if (viewModel.fileList.isEmpty()) {
                            Text(
                                text = "Belum ada file tersimpan",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        } else {
                            viewModel.fileList.forEach { file ->
                                val isSelected = viewModel.currentFile?.absolutePath == file.absolutePath
                                val fileLang = ProgrammingLanguage.fromFileName(file.name)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    NavigationDrawerItem(
                                        icon = { LanguageLogoBadge(language = fileLang) },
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
                Column {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LanguageLogoBadge(language = viewModel.currentLanguage)
                                Spacer(modifier = Modifier.width(8.dp))
                                val titleText = viewModel.fileName + if (viewModel.isUnsaved) " *" else ""
                                Text(
                                    text = titleText,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Daftar File")
                            }
                        },
                        actions = {
                            IconButton(onClick = {
                                newFileNameInput = "document"
                                selectedLanguageForNewFile = ProgrammingLanguage.TXT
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
                            IconButton(onClick = {
                                saveAsFileNameInput = viewModel.fileName
                                selectedLanguageForSaveAs = viewModel.currentLanguage
                                viewModel.showSaveAsDialog = true
                            }) {
                                Icon(Icons.Default.SaveAs, contentDescription = "Save As (Simpan Sebagai)")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = if (isDark) Color(0xFF1E1E1E) else Color(0xFFF3F3F3)
                        )
                    )

                    // Language Quick Logos Toolbar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isDark) Color(0xFF252526) else Color(0xFFE0E0E0))
                            .padding(vertical = 4.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Bahasa:",
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(ProgrammingLanguage.entries) { lang ->
                                val isCurrent = viewModel.currentLanguage == lang
                                Surface(
                                    onClick = {
                                        newFileNameInput = "main" + lang.defaultExtension
                                        selectedLanguageForNewFile = lang
                                        viewModel.createNewFile(context, newFileNameInput, lang)
                                    },
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isCurrent) lang.badgeColor else if (isDark) Color(0xFF3C3C3C) else Color(0xFFCCCCCC),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    ) {
                                        Text(
                                            text = lang.logoText,
                                            style = TextStyle(
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isCurrent) lang.badgeTextColor else if (isDark) Color.White else Color.Black
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = lang.displayName,
                                            style = TextStyle(
                                                fontSize = 11.sp,
                                                color = if (isCurrent) lang.badgeTextColor else if (isDark) Color.LightGray else Color.DarkGray
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isDark) Color(0xFF252526) else Color(0xFFE8E8E8))
                ) {
                    // Expanded Quick Symbol Toolbar with Scroll Action Chips
                    val symbols = listOf(
                        "↑ Top", "↓ Btm", "Tab", "Unindent", "←", "→", "{", "}", "(", ")", "[", "]",
                        ";", ":", "=", "==", "!=", "!", "->", "=>", "&&", "||",
                        "?", "??", "+", "-", "*", "/", "%", "<", ">", "<=", ">=",
                        "\"", "'", "`", ",", ".", "@", "#", "$", "&", "|", "\\", "/",
                        "fun", "val", "var", "def", "class", "if", "else", "return", "import"
                    )
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(symbols) { symbol ->
                            Surface(
                                onClick = {
                                    when (symbol) {
                                        "↑ Top" -> scope.launch { verticalScrollState.animateScrollTo(0) }
                                        "↓ Btm" -> scope.launch { verticalScrollState.animateScrollTo(verticalScrollState.maxValue) }
                                        else -> {
                                            viewModel.insertSymbol(symbol)
                                            focusRequester.requestFocus()
                                            keyboardController?.show()
                                        }
                                    }
                                },
                                shape = MaterialTheme.shapes.small,
                                color = when (symbol) {
                                    "↑ Top", "↓ Btm" -> MaterialTheme.colorScheme.primary
                                    else -> if (isDark) Color(0xFF333333) else Color(0xFFDCDCDC)
                                },
                                modifier = Modifier.height(36.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp)
                                ) {
                                    Text(
                                        text = symbol,
                                        style = TextStyle(
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (symbol) {
                                                "↑ Top", "↓ Btm" -> MaterialTheme.colorScheme.onPrimary
                                                else -> if (isDark) Color.White else Color.Black
                                            }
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
                            text = "${viewModel.currentLanguage.displayName} | Total $totalLines baris",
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

            val interactionSource = remember { MutableInteractionSource() }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(editorBgColor)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) {
                            focusRequester.requestFocus()
                            keyboardController?.show()
                        }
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
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null
                            ) {
                                focusRequester.requestFocus()
                                keyboardController?.show()
                            }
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
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 500.dp, minWidth = 300.dp)
                                .focusRequester(focusRequester)
                        )
                    }
                }

                // Floating Scroll Buttons (Scroll to Top & Scroll to Bottom)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 16.dp, end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = {
                            scope.launch {
                                verticalScrollState.animateScrollTo(0)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isDark) Color(0xFF333333).copy(alpha = 0.85f) else Color(0xFFE0E0E0).copy(alpha = 0.85f),
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowUp,
                                contentDescription = "Scroll ke Atas (Top)",
                                tint = if (isDark) Color.White else Color.Black
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            scope.launch {
                                verticalScrollState.animateScrollTo(verticalScrollState.maxValue)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isDark) Color(0xFF333333).copy(alpha = 0.85f) else Color(0xFFE0E0E0).copy(alpha = 0.85f),
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Scroll ke Bawah (Bottom)",
                                tint = if (isDark) Color.White else Color.Black
                            )
                        }
                    }
                }
            }
        }
    }

    // Create File Dialog with Language Logo Selector
    if (viewModel.showCreateDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.showCreateDialog = false },
            title = { Text("Buat File Baru") },
            text = {
                Column {
                    Text("Pilih Bahasa / Format:")
                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ProgrammingLanguage.entries.forEach { lang ->
                            val isSelected = selectedLanguageForNewFile == lang
                            Surface(
                                onClick = {
                                    selectedLanguageForNewFile = lang
                                    if (newFileNameInput.isBlank() || newFileNameInput == "document" || newFileNameInput == "main" || newFileNameInput.startsWith("script")) {
                                        newFileNameInput = "main" + lang.defaultExtension
                                    }
                                },
                                shape = RoundedCornerShape(6.dp),
                                color = if (isSelected) lang.badgeColor else if (isDark) Color(0xFF333333) else Color(0xFFE0E0E0),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                ) {
                                    Text(
                                        text = lang.logoText,
                                        style = TextStyle(
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) lang.badgeTextColor else if (isDark) Color.White else Color.Black
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = lang.displayName,
                                        style = TextStyle(
                                            fontSize = 12.sp,
                                            color = if (isSelected) lang.badgeTextColor else if (isDark) Color.LightGray else Color.DarkGray
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Nama File:")
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = newFileNameInput,
                        onValueChange = { newFileNameInput = it },
                        singleLine = true,
                        placeholder = { Text("document.txt") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val name = newFileNameInput.ifBlank { "document" + selectedLanguageForNewFile.defaultExtension }
                        viewModel.createNewFile(context, name, selectedLanguageForNewFile)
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

    // Save As (Simpan Sebagai) Dialog
    if (viewModel.showSaveAsDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.showSaveAsDialog = false },
            title = { Text("Save As (Simpan Sebagai)") },
            text = {
                Column {
                    Text("Pilih Bahasa / Format:")
                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ProgrammingLanguage.entries.forEach { lang ->
                            val isSelected = selectedLanguageForSaveAs == lang
                            Surface(
                                onClick = {
                                    selectedLanguageForSaveAs = lang
                                    val baseName = saveAsFileNameInput.substringBeforeLast('.')
                                    saveAsFileNameInput = (if (baseName.isBlank()) "document" else baseName) + lang.defaultExtension
                                },
                                shape = RoundedCornerShape(6.dp),
                                color = if (isSelected) lang.badgeColor else if (isDark) Color(0xFF333333) else Color(0xFFE0E0E0),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                ) {
                                    Text(
                                        text = lang.logoText,
                                        style = TextStyle(
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) lang.badgeTextColor else if (isDark) Color.White else Color.Black
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = lang.displayName,
                                        style = TextStyle(
                                            fontSize = 12.sp,
                                            color = if (isSelected) lang.badgeTextColor else if (isDark) Color.LightGray else Color.DarkGray
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Nama File Baru:")
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = saveAsFileNameInput,
                        onValueChange = { saveAsFileNameInput = it },
                        singleLine = true,
                        placeholder = { Text(viewModel.fileName) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Row {
                    TextButton(
                        onClick = {
                            val name = saveAsFileNameInput.ifBlank { viewModel.fileName }
                            saveAsLauncher.launch(name)
                            viewModel.showSaveAsDialog = false
                        }
                    ) {
                        Text("Pilih Folder HP (SAF)")
                    }
                    TextButton(
                        onClick = {
                            val name = saveAsFileNameInput.ifBlank { viewModel.fileName }
                            viewModel.saveAs(context, name)
                        }
                    ) {
                        Text("Simpan Lokal")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showSaveAsDialog = false }) {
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
