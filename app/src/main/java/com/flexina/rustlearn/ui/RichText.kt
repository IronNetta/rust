package com.flexina.rustlearn.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.flexina.rustlearn.ui.theme.Mono
import com.flexina.rustlearn.ui.theme.RustOrange
import com.flexina.rustlearn.ui.theme.SurfaceAlt
import com.flexina.rustlearn.ui.theme.TextDim

sealed interface Seg {
    data class Plain(val value: String) : Seg
    data class Bold(val value: String) : Seg
    data class Code(val value: String) : Seg
}

fun parseInline(input: String): List<Seg> {
    val out = mutableListOf<Seg>()
    val buf = StringBuilder()
    var i = 0

    fun flush() {
        if (buf.isNotEmpty()) {
            out += Seg.Plain(buf.toString())
            buf.clear()
        }
    }

    while (i < input.length) {
        val c = input[i]
        if (c == '*' && input.startsWith("**", i)) {
            val end = input.indexOf("**", i + 2)
            if (end > i + 2) {
                flush()
                out += Seg.Bold(input.substring(i + 2, end))
                i = end + 2
                continue
            }
        }
        if (c == '`') {
            val end = input.indexOf('`', i + 1)
            if (end > i) {
                flush()
                out += Seg.Code(input.substring(i + 1, end))
                i = end + 1
                continue
            }
        }
        buf.append(c)
        i++
    }
    flush()
    return out
}

@Composable
fun richAnnotated(text: String): AnnotatedString = buildAnnotatedString {
    for (seg in parseInline(text)) {
        when (seg) {
            is Seg.Plain -> append(seg.value)
            is Seg.Bold -> withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = RustOrange)) {
                append(seg.value)
            }
            is Seg.Code -> withStyle(
                SpanStyle(
                    fontFamily = Mono,
                    color = RustOrange,
                    background = SurfaceAlt,
                    fontWeight = FontWeight.Medium,
                )
            ) { append(seg.value) }
        }
    }
}

@Composable
fun RichText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = richAnnotated(text),
        style = MaterialTheme.typography.bodyLarge,
        modifier = modifier,
    )
}

@Composable
fun CodeBlock(
    code: String,
    caption: String? = null,
    modifier: Modifier = Modifier,
    accent: Color = RustOrange,
    onTry: ((String) -> Unit)? = null,
) {
    val clipboard = LocalClipboardManager.current
    val scroll = rememberScrollState()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        if (caption != null) {
            Text(
                text = caption,
                style = MaterialTheme.typography.labelLarge,
                color = accent,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceAlt, RoundedCornerShape(10.dp))
                .horizontalScroll(scroll)
                .padding(12.dp)
        ) {
            Text(
                text = remember(code) { highlightRust(code) },
                style = CodeStyle,
                softWrap = false,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            if (onTry != null) {
                TextButton(onClick = { onTry(code) }) {
                    Text("essayer", style = MaterialTheme.typography.labelLarge, color = RustOrange)
                }
            }
            TextButton(onClick = { clipboard.setText(AnnotatedString(code)) }) {
                Text("copier", style = MaterialTheme.typography.labelLarge, color = TextDim)
            }
        }
    }
}

@Composable
fun DividerLine(modifier: Modifier = Modifier) {
    HorizontalDivider(color = Color(0xFF2B3440), modifier = modifier)
}