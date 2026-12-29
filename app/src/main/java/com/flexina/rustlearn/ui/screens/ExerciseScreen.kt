package com.flexina.rustlearn.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.flexina.rustlearn.ui.ProgressBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flexina.rustlearn.data.Chapter
import com.flexina.rustlearn.data.Exercise
import com.flexina.rustlearn.exercise.ExerciseEngine
import com.flexina.rustlearn.exercise.typeLabel
import com.flexina.rustlearn.net.Playground
import com.flexina.rustlearn.net.RunResult
import com.flexina.rustlearn.progress.ProgressStore
import com.flexina.rustlearn.ui.Callout
import com.flexina.rustlearn.ui.CodeBlock
import com.flexina.rustlearn.ui.RichText
import com.flexina.rustlearn.ui.theme.Danger
import com.flexina.rustlearn.ui.theme.RustOrange
import com.flexina.rustlearn.ui.theme.Success
import com.flexina.rustlearn.ui.theme.TextDim
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseScreen(
    chapter: Chapter,
    startIndex: Int,
    progress: ProgressStore,
    onBack: () -> Unit,
) {
    val exercises = chapter.exercises
    var index by remember { mutableStateOf(startIndex.coerceIn(0, (exercises.size - 1).coerceAtLeast(0))) }
    val state by progress.state.collectAsState()
    val current = exercises.getOrNull(index) ?: return

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Exercice ${index + 1}/${exercises.size} · ${chapter.title}",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            ProgressBar(
                fraction = (index + 1).toFloat() / exercises.size,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(14.dp))
            key(current.id) {
                ExerciseRunner(
                    exercise = current,
                    alreadySolved = state.solvedExercises.contains(current.id),
                    onSolved = { progress.solveExercise(current.id) },
                    onNext = {
                        if (index < exercises.lastIndex) index++ else onBack()
                    },
                )
            }
        }
    }
}

@Composable
private fun ExerciseRunner(
    exercise: Exercise,
    alreadySolved: Boolean,
    onSolved: () -> Unit,
    onNext: () -> Unit,
) {
    var checked by remember { mutableStateOf<Boolean?>(null) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var predictText by remember { mutableStateOf("") }
    var chosen by remember { mutableStateOf<List<String>>(emptyList()) }
    var runResult by remember { mutableStateOf<RunResult?>(null) }
    var running by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val blankCount = (exercise as? Exercise.FillBlanks)?.answers?.size ?: 0
    var fillInputs by remember { mutableStateOf(List(blankCount) { "" }) }

    val orderedLines = (exercise as? Exercise.OrderLines)?.lines.orEmpty()
    var available by remember(exercise.id) {
        mutableStateOf(
            if (orderedLines.size > 1) {
                var s = orderedLines.shuffled()
                if (s == orderedLines) s = orderedLines.reversed()
                s
            } else orderedLines.toList()
        )
    }

    var code by remember { mutableStateOf((exercise as? Exercise.WriteCode)?.starter.orEmpty()) }

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
        Text(exercise.title, style = MaterialTheme.typography.titleLarge, color = RustOrange)
        Text(exercise.typeLabel(), style = MaterialTheme.typography.bodyMedium, color = TextDim)
        RichText(exercise.prompt)

        when (val ex = exercise) {
            is Exercise.Choice -> ChoiceInput(ex, selected, checked) { selected = it }

            is Exercise.FillBlanks -> FillBlanksInput(ex, fillInputs) { i, v ->
                fillInputs = fillInputs.toMutableList().also { it[i] = v }
            }

            is Exercise.OrderLines -> OrderInput(
                ex = ex,
                available = available,
                chosen = chosen,
                onPick = { line ->
                    available = available.filterNot { it == line }
                    chosen = chosen + line
                },
                onRemove = { line ->
                    chosen = chosen.filterNot { it == line }
                    available = available + line
                },
            )

            is Exercise.Predict -> {
                CodeBlock(ex.code)
                PredictInput(predictText) { predictText = it }
            }

            is Exercise.WriteCode -> {
                if (ex.hint != null) HintCard(ex.hint)
                CodeInput(
                    value = code,
                    onChange = { code = it },
                    onRun = {
                        running = true
                        scope.launch {
                            val result = Playground.run(code)
                            runResult = result
                            running = false
                            val ok = result.transportError == null &&
                                result.success &&
                                ExerciseEngine.stdoutMatches(ex.expectedStdout, result.stdout)
                            checked = ok
                            if (ok && !alreadySolved) onSolved()
                        }
                    },
                    running = running,
                )
                runResult?.let { RunResultView(it, ex.expectedStdout, checked) }
            }
        }

        checked?.let { ok ->
            Spacer(Modifier.height(6.dp))
            Callout(
                title = if (ok) "Bravo !" else "Pas tout à fait",
                text = exercise.explanation,
                accent = if (ok) Success else Danger,
            )
        }
    }

        Spacer(Modifier.height(12.dp))

        Row(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (exercise is Exercise.WriteCode) {
                OutlinedButton(
                    onClick = onNext,
                    modifier = Modifier.weight(1f),
                ) { Text("Passer") }
                Button(
                    onClick = onNext,
                    enabled = checked == true,
                    modifier = Modifier.weight(1f),
                ) { Text(if (checked == true) "Suivant" else "À réussir") }
            } else {
                Button(
                    onClick = {
                        val ok = when (val ex = exercise) {
                            is Exercise.Choice -> selected != null && ExerciseEngine.checkChoice(ex, selected!!)
                            is Exercise.FillBlanks ->
                                ExerciseEngine.checkFillBlanks(ex, fillInputs).all { it }
                            is Exercise.OrderLines -> ExerciseEngine.checkOrderLines(ex, chosen)
                            is Exercise.Predict -> ExerciseEngine.checkPredict(ex, predictText)
                            else -> false
                        }
                        checked = ok
                        if (ok && !alreadySolved) onSolved()
                    },
                    enabled = checked == null,
                    modifier = Modifier.weight(1f),
                ) { Text("Valider") }

                OutlinedButton(
                    onClick = onNext,
                    enabled = checked != null,
                    modifier = Modifier.weight(1f),
                ) { Text("Suivant") }
            }
        }
    }
}