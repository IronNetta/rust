package com.flexina.rustlearn.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flexina.rustlearn.data.Exercise
import com.flexina.rustlearn.net.RunResult
import com.flexina.rustlearn.ui.CodeBlock
import com.flexina.rustlearn.ui.RichText
import com.flexina.rustlearn.ui.theme.Danger
import com.flexina.rustlearn.ui.theme.Mono
import com.flexina.rustlearn.ui.theme.RustOrange
import com.flexina.rustlearn.ui.theme.Surface
import com.flexina.rustlearn.ui.theme.SurfaceAlt
import com.flexina.rustlearn.ui.theme.Success
import com.flexina.rustlearn.ui.theme.TextDim

private val CodeStyle = TextStyle(fontFamily = Mono, fontSize = 14.sp, lineHeight = 21.sp)

@Composable
fun ChoiceInput(ex: Exercise.Choice, selected: Int?, checked: Boolean?, onSelect: (Int) -> Unit) {
    if (ex.code != null) CodeBlock(ex.code)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ex.options.forEachIndexed { index, option ->
            val active = selected == index
            val isAnswer = index == ex.correct
            val container = when {
                checked == null -> if (active) RustOrange.copy(alpha = 0.18f) else Surface
                isAnswer -> Success.copy(alpha = 0.18f)
                active -> Danger.copy(alpha = 0.18f)
                else -> Surface
            }
            val letterColor = when {
                checked == null -> if (active) RustOrange else TextDim
                isAnswer -> Success
                active -> Danger
                else -> TextDim
            }
            Card(
                onClick = { if (checked == null) onSelect(index) },
                colors = CardDefaults.cardColors(containerColor = container),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        ('A' + index).toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = letterColor,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        option,
                        style = CodeStyle,
                        modifier = Modifier.padding(start = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun FillBlanksInput(ex: Exercise.FillBlanks, inputs: List<String>, onChange: (Int, String) -> Unit) {
    CodeBlock(ex.template)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ex.answers.indices.forEach { i ->
            OutlinedTextField(
                value = inputs.getOrNull(i).orEmpty(),
                onValueChange = { onChange(i, it) },
                label = { Text("Trou ${i + 1}") },
                textStyle = CodeStyle,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun OrderInput(
    ex: Exercise.OrderLines,
    available: List<String>,
    chosen: List<String>,
    onPick: (String) -> Unit,
    onRemove: (String) -> Unit,
) {
    Text("Touche une ligne pour la placer dans l'ordre :", style = MaterialTheme.typography.bodyMedium)
    Spacer(Modifier.height(6.dp))
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        available.forEach { line ->
            FilledTonalButton(
                onClick = { onPick(line) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(line, style = CodeStyle, modifier = Modifier.weight(1f, fill = false))
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    Text("Ton ordre :", style = MaterialTheme.typography.bodyMedium, color = RustOrange)
    Spacer(Modifier.height(6.dp))
    if (chosen.isEmpty()) {
        Text("Aucune ligne placée.", style = MaterialTheme.typography.bodyMedium, color = TextDim)
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        chosen.forEachIndexed { i, line ->
            Card(
                onClick = { onRemove(line) },
                colors = CardDefaults.cardColors(containerColor = SurfaceAlt),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Text("${i + 1}.", color = RustOrange, style = CodeStyle)
                    Text(line, style = CodeStyle, modifier = Modifier.padding(start = 10.dp))
                }
            }
        }
    }
}

@Composable
fun PredictInput(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text("Sortie exacte du programme") },
        textStyle = CodeStyle,
        minLines = 3,
        maxLines = 8,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
fun CodeInput(
    value: String,
    onChange: (String) -> Unit,
    onRun: () -> Unit,
    running: Boolean,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text("Ton code Rust") },
        textStyle = CodeStyle,
        minLines = 10,
        maxLines = 20,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 240.dp),
    )
    Spacer(Modifier.height(10.dp))
    FilledTonalButton(onClick = onRun, enabled = !running) {
        Text(if (running) "Compilation…" else "Compiler et exécuter")
    }
}

@Composable
fun RunResultView(result: RunResult, expected: String?, passed: Boolean?) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    ) {
        val header = when {
            result.transportError != null -> "Connexion impossible"
            passed == true -> "Réussi"
            passed == false -> "Pas encore"
            else -> if (result.success) "Compilé et exécuté" else "Échec de compilation"
        }
        val color = when {
            result.transportError != null -> Danger
            passed == true -> Success
            passed == false -> Danger
            else -> if (result.success) Success else Danger
        }
        Text(header, style = MaterialTheme.typography.labelLarge, color = color, fontWeight = FontWeight.Bold)

        if (result.transportError != null) {
            Spacer(Modifier.height(6.dp))
            RichText("Vérifie ta connexion internet : cet exercice utilise le Rust Playground officiel.")
            return@Column
        }

        if (result.stdout.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text("sortie", style = MaterialTheme.typography.labelLarge, color = TextDim)
            Text(
                result.stdout,
                style = CodeStyle.copy(color = Success),
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        if (result.stderr.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text("compilateur", style = MaterialTheme.typography.labelLarge, color = TextDim)
            Text(
                result.stderr,
                style = CodeStyle.copy(color = Danger),
                modifier = Modifier
                    .padding(top = 4.dp)
                    .verticalScroll(rememberScrollState())
                    .heightIn(max = 260.dp),
            )
        }
        if (expected != null && passed != null) {
            Spacer(Modifier.height(10.dp))
            Text("sortie attendue :", style = MaterialTheme.typography.labelLarge, color = TextDim)
            Text(expected, style = CodeStyle.copy(color = TextDim), modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
fun HintCard(hint: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Surface),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
    ) {
        Row(Modifier.padding(12.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = RustOrange)
            Text(hint, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = 8.dp))
        }
    }
}