package com.flexina.rustlearn.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flexina.rustlearn.data.Block
import com.flexina.rustlearn.data.FileAction
import com.flexina.rustlearn.data.ShellKind
import com.flexina.rustlearn.ui.theme.Mono
import com.flexina.rustlearn.ui.theme.Outline
import com.flexina.rustlearn.ui.theme.RustOrange
import com.flexina.rustlearn.ui.theme.Surface
import com.flexina.rustlearn.ui.theme.SurfaceAlt
import com.flexina.rustlearn.ui.theme.Success
import com.flexina.rustlearn.ui.theme.TextDim
import com.flexina.rustlearn.ui.theme.Warning

@Composable
fun Callout(
    title: String,
    text: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .background(accent.copy(alpha = 0.10f), RoundedCornerShape(12.dp))
            .padding(14.dp)
            .height(IntrinsicSize.Min)
    ) {
        Box(
            Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(accent, RoundedCornerShape(2.dp))
        )
        Column(Modifier.padding(start = 12.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.labelLarge,
                color = accent,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            RichText(text)
        }
    }
}

@Composable
fun BlockView(block: Block, modifier: Modifier = Modifier, onTryCode: ((String) -> Unit)? = null) {
    when (block) {
        is Block.H2 -> Text(
            text = block.text,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = modifier.padding(top = 18.dp, bottom = 6.dp),
        )

        is Block.P -> RichText(block.text, modifier.padding(vertical = 6.dp))

        is Block.Code -> CodeBlock(
            code = block.rust,
            caption = block.caption,
            modifier = modifier,
            // Seuls les programmes complets sont exécutables tels quels.
            onTry = onTryCode?.takeIf { "fn main()" in block.rust },
        )

        is Block.Console -> Column(modifier) {
            if (block.caption != null) {
                Text(
                    block.caption,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextDim,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(SurfaceAlt, RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                Text(
                    block.text,
                    fontFamily = Mono,
                    color = Success,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        is Block.Bullets -> Column(
            modifier.padding(vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            block.items.forEach { item ->
                Row {
                    Text("•  ", color = RustOrange, style = MaterialTheme.typography.bodyLarge)
                    RichText(item, Modifier.weight(1f))
                }
            }
        }

        is Block.Numbered -> Column(
            modifier.padding(vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            block.items.forEachIndexed { index, item ->
                Row {
                    Text(
                        "${index + 1}.  ",
                        color = RustOrange,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    RichText(item, Modifier.weight(1f))
                }
            }
        }

        is Block.Tip -> Callout(block.title, block.text, Success, modifier)
        is Block.Warn -> Callout(block.title, block.text, Warning, modifier)

        is Block.FileEdit -> FileEditView(block, modifier)
        is Block.Shell -> ShellView(block, modifier)

        is Block.Terms -> Column(
            modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .background(Surface, RoundedCornerShape(12.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            block.rows.forEachIndexed { index, (term, definition) ->
                if (index > 0) HorizontalDivider(color = Outline)
                Column {
                    Text(
                        term,
                        fontFamily = Mono,
                        color = RustOrange,
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Spacer(Modifier.height(2.dp))
                    RichText(definition)
                }
            }
        }
    }
}

@Composable
private fun FileEditView(edit: Block.FileEdit, modifier: Modifier) {
    val context = LocalContext.current
    val isRust = edit.path.endsWith(".rs")
    Column(modifier) {
        val action = edit.action
        if (action is FileAction.Replace) {
            CodeBlock(action.old, caption = "${edit.path} · à remplacer", highlight = isRust)
        }
        CodeBlock(
            code = edit.text,
            caption = edit.path + when (action) {
                FileAction.Write -> ""
                FileAction.Append -> " · à ajouter à la fin"
                is FileAction.Replace -> " · par ceci"
            },
            highlight = isRust,
            onShare = {
                val send = Intent(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_SUBJECT, edit.path)
                    .putExtra(Intent.EXTRA_TEXT, edit.text)
                context.startActivity(Intent.createChooser(send, edit.path))
            },
        )
    }
}

@Composable
private fun ShellView(shell: Block.Shell, modifier: Modifier) {
    Column(modifier) {
        CodeBlock(
            code = shell.command,
            caption = when (shell.kind) {
                ShellKind.Server -> "Terminal · reste actif, Ctrl+C pour arrêter"
                ShellKind.Window -> "Terminal · ouvre une fenêtre"
                ShellKind.Run, ShellKind.Install -> "Terminal"
            },
            highlight = false,
        )
        if (shell.output != null) {
            Column(Modifier.padding(start = 14.dp, top = 2.dp, bottom = 8.dp)) {
                Text("Tu dois voir", style = MaterialTheme.typography.labelMedium, color = TextDim)
                Text(shell.output, style = CodeStyle.copy(color = Success), modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}
