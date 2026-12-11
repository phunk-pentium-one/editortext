package com.example.editor.model

import androidx.compose.ui.graphics.Color

enum class ProgrammingLanguage(
    val id: String,
    val displayName: String,
    val logoText: String,
    val defaultExtension: String,
    val badgeColor: Color,
    val badgeTextColor: Color = Color.White
) {
    TXT("txt", "Text", "TXT", ".txt", Color(0xFF607D8B), Color.White),
    PYTHON("python", "Python", "Py", ".py", Color(0xFF3776AB), Color.White),
    PHP("php", "PHP", "PHP", ".php", Color(0xFF777BB4), Color.White),
    JAVASCRIPT("javascript", "JavaScript", "JS", ".js", Color(0xFFF7DF1E), Color.Black),
    RUBY("ruby", "Ruby", "Rb", ".rb", Color(0xFFCC342D), Color.White),
    KOTLIN("kotlin", "Kotlin", "Kt", ".kt", Color(0xFF7F52FF), Color.White),
    JAVA("java", "Java", "Java", ".java", Color(0xFFED8B00), Color.White),
    HTML("html", "HTML", "HTML", ".html", Color(0xFFE34F26), Color.White),
    CSS("css", "CSS", "CSS", ".css", Color(0xFF1572B6), Color.White),
    TYPESCRIPT("typescript", "TypeScript", "TS", ".ts", Color(0xFF3178C6), Color.White),
    CPP("cpp", "C++", "C++", ".cpp", Color(0xFF00599C), Color.White),
    GO("go", "Go", "Go", ".go", Color(0xFF00ADD8), Color.White),
    RUST("rust", "Rust", "Rs", ".rs", Color(0xFFDEA584), Color.Black),
    SWIFT("swift", "Swift", "Swift", ".swift", Color(0xFFF05138), Color.White),
    SQL("sql", "SQL", "SQL", ".sql", Color(0xFF336791), Color.White),
    SHELL("shell", "Shell", "SH", ".sh", Color(0xFF4EAA25), Color.White),
    JSON("json", "JSON", "JSON", ".json", Color(0xFF424242), Color.White);

    companion object {
        fun fromFileName(fileName: String): ProgrammingLanguage {
            return when (fileName.substringAfterLast('.', "").lowercase()) {
                "txt", "text" -> TXT
                "py" -> PYTHON
                "php" -> PHP
                "js", "jsx" -> JAVASCRIPT
                "rb" -> RUBY
                "kt", "kts" -> KOTLIN
                "java" -> JAVA
                "html", "htm" -> HTML
                "css" -> CSS
                "ts", "tsx" -> TYPESCRIPT
                "cpp", "cxx", "cc", "c", "h", "hpp" -> CPP
                "go" -> GO
                "rs" -> RUST
                "swift" -> SWIFT
                "sql" -> SQL
                "sh", "bash" -> SHELL
                "json" -> JSON
                else -> TXT
            }
        }
    }
}
