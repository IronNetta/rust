package com.flexina.rustlearn.ui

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
import com.flexina.rustlearn.ui.theme.Mono

val CodeTextColor = Color(0xFFD7E0EA)

val CodeStyle = TextStyle(fontFamily = Mono, fontSize = 14.sp, lineHeight = 21.sp, color = CodeTextColor)

private fun colorOf(kind: TokenKind): Color = when (kind) {
    TokenKind.Keyword -> Color(0xFFFF7B72)
    TokenKind.Type -> Color(0xFFFFA657)
    TokenKind.Text -> Color(0xFFA5D6FF)
    TokenKind.Number -> Color(0xFF79C0FF)
    TokenKind.Comment -> Color(0xFF8B98A5)
    TokenKind.Macro, TokenKind.Function -> Color(0xFFD2A8FF)
    TokenKind.Lifetime -> Color(0xFF7EE787)
    TokenKind.Attribute -> Color(0xFF9BA7B4)
}

fun highlightRust(code: String): AnnotatedString = AnnotatedString(
    text = code,
    spanStyles = RustHighlighter.tokenize(code).map {
        AnnotatedString.Range(SpanStyle(color = colorOf(it.kind)), it.start, it.end)
    },
)

object RustVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText =
        TransformedText(highlightRust(text.text), OffsetMapping.Identity)
}
