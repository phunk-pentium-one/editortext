package com.example.editor.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import java.util.regex.Pattern

class CodeSyntaxTransformation(
    private val isDarkTheme: Boolean = true
) : VisualTransformation {

    private val keywordColor = if (isDarkTheme) Color(0xFFC792EA) else Color(0xFF8E24AA) // Purple
    private val stringColor = if (isDarkTheme) Color(0xFF98C379) else Color(0xFF2E7D32)  // Green
    private val commentColor = if (isDarkTheme) Color(0xFF7F848E) else Color(0xFF757575) // Gray
    private val numberColor = if (isDarkTheme) Color(0xFFD19A66) else Color(0xFFE65100)  // Orange
    private val typeColor = if (isDarkTheme) Color(0xFF61AFEF) else Color(0xFF1565C0)    // Blue

    private val keywordsPattern = Pattern.compile(
        "\\b(fun|val|var|class|object|interface|import|package|if|else|for|while|return|" +
                "break|continue|try|catch|finally|throw|when|is|as|in|out|public|private|protected|" +
                "internal|override|abstract|open|sealed|data|enum|typealias|def|lambda|function|" +
                "const|let|async|await|struct|impl|pub|fn|use|mod|trait|true|false|null|nil)\\b"
    )
    private val typesPattern = Pattern.compile("\\b(String|Int|Boolean|Float|Double|Long|List|Map|Set|Unit|Any|Byte|Char|Short)\\b")
    private val numberPattern = Pattern.compile("\\b\\d+(\\.\\d+)?\\b")
    private val stringPattern = Pattern.compile("\"(\\\\.|[^\"])*\"|'(\\\\.|[^'])*'")
    private val commentPattern = Pattern.compile("//.*|#.*")

    override fun filter(text: AnnotatedString): TransformedText {
        val originalText = text.text
        val annotatedString = buildAnnotatedString {
            append(originalText)

            // Highlight Keywords
            val keywordMatcher = keywordsPattern.matcher(originalText)
            while (keywordMatcher.find()) {
                addStyle(
                    SpanStyle(color = keywordColor, fontWeight = FontWeight.Bold),
                    keywordMatcher.start(),
                    keywordMatcher.end()
                )
            }

            // Highlight Types
            val typeMatcher = typesPattern.matcher(originalText)
            while (typeMatcher.find()) {
                addStyle(
                    SpanStyle(color = typeColor),
                    typeMatcher.start(),
                    typeMatcher.end()
                )
            }

            // Highlight Numbers
            val numberMatcher = numberPattern.matcher(originalText)
            while (numberMatcher.find()) {
                addStyle(
                    SpanStyle(color = numberColor),
                    numberMatcher.start(),
                    numberMatcher.end()
                )
            }

            // Highlight Strings
            val stringMatcher = stringPattern.matcher(originalText)
            while (stringMatcher.find()) {
                addStyle(
                    SpanStyle(color = stringColor),
                    stringMatcher.start(),
                    stringMatcher.end()
                )
            }

            // Highlight Comments (Overwrites conflicting styles)
            val commentMatcher = commentPattern.matcher(originalText)
            while (commentMatcher.find()) {
                addStyle(
                    SpanStyle(color = commentColor, fontWeight = FontWeight.Normal),
                    commentMatcher.start(),
                    commentMatcher.end()
                )
            }
        }

        return TransformedText(annotatedString, OffsetMapping.Identity)
    }
}
