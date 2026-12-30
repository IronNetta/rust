package com.flexina.rustlearn.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.flexina.rustlearn.ui.theme.LocalPalette
import com.flexina.rustlearn.ui.theme.Mono
import com.flexina.rustlearn.ui.theme.Outline
import com.flexina.rustlearn.ui.theme.RustOrange
import com.flexina.rustlearn.ui.theme.Surface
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
                    background = LocalPalette.current.text.copy(alpha = 0.08f),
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
    onTry: ((String) -> Unit)? = null,
    onShare: (() -> Unit)? = null,
    highlight: Boolean = true,
) {
    val clipboard = LocalClipboardManager.current
    val syntax = LocalPalette.current.syntax
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Surface)
            .border(1.dp, Outline, RoundedCornerShape(12.dp))
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(SurfaceAlt)
                .padding(start = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                caption ?: "Code",
                style = MaterialTheme.typography.labelMedium,
                color = TextDim,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp),
            )
            if (onTry != null) {
                IconButton(onClick = { onTry(code) }) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Essayer ce code", tint = RustOrange)
                }
            }
            if (onShare != null) {
                IconButton(onClick = onShare) {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = "Partager $caption",
                        tint = TextDim,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            IconButton(onClick = { clipboard.setText(AnnotatedString(code)) }) {
                Icon(
                    Icons.Default.ContentCopy,
                    contentDescription = "Copier le code",
                    tint = TextDim,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Text(
            text = remember(code, syntax, highlight) {
                if (highlight) highlightRust(code, syntax) else AnnotatedString(code)
            },
            style = CodeStyle,
            softWrap = false,
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(14.dp),
        )
    }
}
