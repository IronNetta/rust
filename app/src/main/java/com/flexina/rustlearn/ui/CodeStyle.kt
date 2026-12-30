package com.flexina.rustlearn.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.sp
import com.flexina.rustlearn.exercise.RustHighlighter
import com.flexina.rustlearn.exercise.TokenKind
import com.flexina.rustlearn.ui.theme.LocalPalette
import com.flexina.rustlearn.ui.theme.Mono
import com.flexina.rustlearn.ui.theme.SyntaxColors

val CodeStyle: TextStyle
    @Composable @ReadOnlyComposable
    get() = TextStyle(
        fontFamily = Mono,
        fontSize = 13.5.sp,
        lineHeight = 21.sp,
        color = LocalPalette.current.syntax.plain,
    )

private fun SyntaxColors.of(kind: TokenKind): Color = when (kind) {
    TokenKind.Keyword -> keyword
    TokenKind.Type -> type
    TokenKind.Text -> text
    TokenKind.Number -> number
    TokenKind.Comment, TokenKind.Attribute -> comment
    TokenKind.Macro, TokenKind.Function -> function
    TokenKind.Lifetime -> lifetime
}

fun highlightRust(code: String, colors: SyntaxColors): AnnotatedString = AnnotatedString(
    text = code,
    spanStyles = RustHighlighter.tokenize(code).map {
        AnnotatedString.Range(SpanStyle(color = colors.of(it.kind)), it.start, it.end)
    },
)

data class RustVisualTransformation(private val colors: SyntaxColors) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText =
        TransformedText(highlightRust(text.text, colors), OffsetMapping.Identity)
}
