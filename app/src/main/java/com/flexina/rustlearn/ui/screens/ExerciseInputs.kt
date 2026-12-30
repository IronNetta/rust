package com.flexina.rustlearn.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.flexina.rustlearn.data.Exercise
import com.flexina.rustlearn.exercise.CodeEditing
import com.flexina.rustlearn.net.RunResult
import com.flexina.rustlearn.ui.CodeBlock
import com.flexina.rustlearn.ui.CodeStyle
import com.flexina.rustlearn.ui.RustVisualTransformation
import com.flexina.rustlearn.ui.highlightRust
import com.flexina.rustlearn.ui.richAnnotated
import com.flexina.rustlearn.ui.RichText
import com.flexina.rustlearn.ui.theme.Danger
import androidx.compose.foundation.BorderStroke
import com.flexina.rustlearn.ui.CardShape
import com.flexina.rustlearn.ui.theme.LocalPalette
import com.flexina.rustlearn.ui.theme.Outline
import com.flexina.rustlearn.ui.theme.RustOrange
import com.flexina.rustlearn.ui.theme.Surface
import com.flexina.rustlearn.ui.theme.SurfaceAlt
import com.flexina.rustlearn.ui.theme.Success
import com.flexina.rustlearn.ui.theme.TextDim
import com.flexina.rustlearn.ui.theme.Warning

/** Sans majuscule automatique ni correction : elles abîment le code tapé. */
private val CodeKeyboard = KeyboardOptions(
    capitalization = KeyboardCapitalization.None,
    autoCorrectEnabled = false,
)

@Composable
fun ChoiceInput(ex: Exercise.Choice, order: List<Int>, selected: Int?, checked: Boolean?, onSelect: (Int) -> Unit) {
    if (ex.code != null) CodeBlock(ex.code)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        order.forEachIndexed { position, index ->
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
                shape = CardShape,
                colors = CardDefaults.cardColors(containerColor = container),
                border = BorderStroke(1.5.dp, if (letterColor == TextDim) Outline else letterColor),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        ('A' + position).toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = letterColor,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        richAnnotated(ex.options[index]),
                        style = CodeStyle,
                        modifier = Modifier.padding(start = 12.dp),
                    )
                }
            }
        }
    }
}

/** @param results résultat trou par trou, ou null tant que rien n'est validé. */
@Composable
fun FillBlanksInput(
    ex: Exercise.FillBlanks,
    inputs: List<String>,
    results: List<Boolean>?,
    onChange: (Int, String) -> Unit,
) {
    CodeBlock(ex.template)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ex.answers.indices.forEach { i ->
            OutlinedTextField(
                value = inputs.getOrNull(i).orEmpty(),
                onValueChange = { onChange(i, it) },
                label = { Text("Trou ${i + 1}") },
                textStyle = CodeStyle,
                singleLine = true,
                readOnly = results != null,
                isError = results?.getOrNull(i) == false,
                keyboardOptions = CodeKeyboard,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** Les lignes sont désignées par leur indice : deux lignes au texte identique restent distinctes. */
@Composable
fun OrderInput(
    ex: Exercise.OrderLines,
    available: List<Int>,
    chosen: List<Int>,
    enabled: Boolean,
    onPick: (Int) -> Unit,
    onRemove: (Int) -> Unit,
) {
    if (available.isNotEmpty()) {
        Text("Touche une ligne pour la placer dans l'ordre :", style = MaterialTheme.typography.bodyMedium)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            available.forEach { line ->
                CodeLineCard(ex.lines[line], number = null, enabled = enabled) { onPick(line) }
            }
        }
    }
    Text("Ton ordre (touche une ligne pour la retirer) :", style = MaterialTheme.typography.bodyMedium, color = RustOrange)
    if (chosen.isEmpty()) {
        Text("Aucune ligne placée.", style = MaterialTheme.typography.bodyMedium, color = TextDim)
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        chosen.forEachIndexed { i, line ->
            CodeLineCard(ex.lines[line], number = i + 1, enabled = enabled) { onRemove(line) }
        }
    }
}

@Composable
private fun CodeLineCard(line: String, number: Int?, enabled: Boolean, onClick: () -> Unit) {
    Card(
        onClick = { if (enabled) onClick() },
        colors = CardDefaults.cardColors(containerColor = if (number == null) Surface else SurfaceAlt),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
            if (number != null) {
                Text("$number.", color = RustOrange, style = CodeStyle, modifier = Modifier.padding(end = 10.dp))
            }
            Text(highlightRust(line, LocalPalette.current.syntax), style = CodeStyle)
        }
    }
}

@Composable
fun PredictInput(value: String, readOnly: Boolean, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text("Sortie exacte du programme", color = TextDim) },
        textStyle = CodeStyle,
        readOnly = readOnly,
        keyboardOptions = CodeKeyboard,
        minLines = 3,
        maxLines = 8,
        modifier = Modifier.fillMaxWidth(),
    )
}

private val QuickSymbols = listOf("{", "}", "(", ")", "&", ";", ":", "\"", "!", "<", ">", "|", "=", "_", "[", "]")

@Composable
fun CodeInput(value: String, onChange: (String) -> Unit) {
    var field by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(value)) }
    // Le texte peut aussi être remplacé de l'extérieur (réinitialisation, brouillon chargé).
    val shown = if (field.text == value) field else TextFieldValue(value)

    fun apply(edit: CodeEditing.Edit) {
        field = TextFieldValue(edit.text, TextRange(edit.cursor))
        onChange(edit.text)
    }

    OutlinedTextField(
        value = shown,
        onValueChange = { typed ->
            val edit = CodeEditing.autoIndent(shown.text, typed.text, typed.selection.end)
            if (edit.text != typed.text) {
                apply(edit)
            } else {
                field = typed
                if (typed.text != value) onChange(typed.text)
            }
        },
        label = { Text("Ton code Rust") },
        textStyle = CodeStyle,
        visualTransformation = RustVisualTransformation(LocalPalette.current.syntax),
        keyboardOptions = CodeKeyboard,
        minLines = 10,
        maxLines = 20,
        modifier = Modifier.fillMaxWidth(),
    )
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
        SymbolKey("tab") {
            apply(CodeEditing.insert(shown.text, shown.selection.min, shown.selection.max, CodeEditing.INDENT))
        }
        QuickSymbols.forEach { symbol ->
            SymbolKey(symbol) {
                apply(CodeEditing.insert(shown.text, shown.selection.min, shown.selection.max, symbol))
            }
        }
    }
}

@Composable
private fun SymbolKey(label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.widthIn(min = 48.dp)) {
        Text(label, style = CodeStyle.copy(color = RustOrange))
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
            result.panicked -> "Le programme a paniqué"
            passed == false && result.success -> "Compilé, mais la sortie est différente"
            result.success -> "Compilé et exécuté"
            else -> "Échec de compilation"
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
            RichText("Vérifie ta connexion internet : le code est compilé par le Rust Playground officiel. " +
                    "(${result.transportError})")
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
        if (result.diagnostics.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text("compilateur", style = MaterialTheme.typography.labelLarge, color = TextDim)
            Text(
                result.diagnostics,
                style = CodeStyle.copy(color = if (result.success) Warning else Danger),
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        if (expected != null && passed == false) {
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
            RichText(hint, modifier = Modifier.padding(start = 8.dp))
        }
    }
}