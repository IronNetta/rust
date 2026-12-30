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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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

/**
 * Enchaîne une série d'exercices (un chapitre ou une session de révision), puis affiche un bilan.
 *
 * @param nextLabel libellé de l'étape proposée après la série, ou null s'il n'y en a pas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseScreen(
    title: String,
    exercises: List<Exercise>,
    startIndex: Int,
    progress: ProgressStore,
    nextLabel: String?,
    onNextSeries: () -> Unit,
    onBack: () -> Unit,
) {
    var index by rememberSaveable { mutableIntStateOf(startIndex) }
    var solvedFirstTry by rememberSaveable { mutableIntStateOf(0) }
    val current = exercises.getOrNull(index)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (current != null) "Exercice ${index + 1}/${exercises.size} · $title" else title,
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
            if (current == null) {
                SeriesSummary(
                    solvedFirstTry = solvedFirstTry,
                    total = exercises.size - startIndex,
                    nextLabel = nextLabel,
                    onNextSeries = onNextSeries,
                    onBack = onBack,
                )
                return@Column
            }
            ProgressBar(
                fraction = (index + 1).toFloat() / exercises.size,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(14.dp))
            key(current.id) {
                ExerciseRunner(
                    exercise = current,
                    onAnswer = { correct, firstTry ->
                        if (correct && firstTry) solvedFirstTry++
                        progress.answer(current.id, correct, firstTry)
                    },
                    onSolutionShown = { progress.markForReview(current.id) },
                    onNext = { index++ },
                )
            }
        }
    }
}

@Composable
private fun SeriesSummary(
    solvedFirstTry: Int,
    total: Int,
    nextLabel: String?,
    onNextSeries: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Série terminée", style = MaterialTheme.typography.headlineMedium)
        Text(
            "$solvedFirstTry/$total du premier coup",
            style = MaterialTheme.typography.titleLarge,
            color = if (solvedFirstTry == total) Success else RustOrange,
        )
        if (solvedFirstTry < total) {
            Text(
                "Les exercices ratés t'attendent dans « Réviser mes erreurs », sur l'accueil.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(8.dp))
        if (nextLabel != null) {
            Button(onClick = onNextSeries, modifier = Modifier.fillMaxWidth()) { Text(nextLabel) }
        }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Terminer") }
    }
}

@Composable
private fun ExerciseRunner(
    exercise: Exercise,
    onAnswer: (correct: Boolean, firstTry: Boolean) -> Unit,
    onSolutionShown: () -> Unit,
    onNext: () -> Unit,
) {
    var checked by rememberSaveable { mutableStateOf<Boolean?>(null) }
    // Vrai dès que la correction a été vue : réussir ensuite ne retire pas l'exercice des révisions.
    var correctionSeen by rememberSaveable { mutableStateOf(false) }

    var optionOrder by rememberSaveable {
        mutableStateOf((exercise as? Exercise.Choice)?.options?.indices?.shuffled().orEmpty())
    }
    var selected by rememberSaveable { mutableStateOf<Int?>(null) }
    var predictText by rememberSaveable { mutableStateOf("") }
    val blankCount = (exercise as? Exercise.FillBlanks)?.answers?.size ?: 0
    var fillInputs by rememberSaveable { mutableStateOf(List(blankCount) { "" }) }
    val lineOrder by rememberSaveable {
        mutableStateOf((exercise as? Exercise.OrderLines)?.let(ExerciseEngine::shuffledLines).orEmpty())
    }
    var chosen by rememberSaveable { mutableStateOf(emptyList<Int>()) }

    val starter = (exercise as? Exercise.WriteCode)?.starter.orEmpty()
    var code by rememberSaveable { mutableStateOf(starter) }
    var hintShown by rememberSaveable { mutableStateOf(false) }
    var solutionShown by rememberSaveable { mutableStateOf(false) }
    var runResult by remember { mutableStateOf<RunResult?>(null) }
    var running by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun submit(correct: Boolean) {
        onAnswer(correct, !correctionSeen)
        checked = correct
        correctionSeen = true
    }

    fun retry() {
        checked = null
        selected = null
        predictText = ""
        fillInputs = List(blankCount) { "" }
        chosen = emptyList()
        optionOrder = optionOrder.shuffled()
    }

    fun run(ex: Exercise.WriteCode) {
        running = true
        scope.launch {
            val result = Playground.run(code)
            runResult = result
            running = false
            // Une panne réseau ou une compilation ratée n'est pas une mauvaise réponse.
            val ok = result.success && ExerciseEngine.stdoutMatches(ex.expectedStdout, result.stdout)
            if (ok && checked != true) submit(true)
        }
    }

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
                is Exercise.Choice -> ChoiceInput(ex, optionOrder, selected, checked) { selected = it }

                is Exercise.FillBlanks -> FillBlanksInput(
                    ex = ex,
                    inputs = fillInputs,
                    results = if (checked == null) null else ExerciseEngine.checkFillBlanks(ex, fillInputs),
                ) { i, v ->
                    fillInputs = fillInputs.toMutableList().also { it[i] = v }
                }

                is Exercise.OrderLines -> OrderInput(
                    ex = ex,
                    available = lineOrder - chosen.toSet(),
                    chosen = chosen,
                    enabled = checked == null,
                    onPick = { chosen = chosen + it },
                    onRemove = { chosen = chosen - it },
                )

                is Exercise.Predict -> {
                    CodeBlock(ex.code)
                    PredictInput(predictText, readOnly = checked != null) { predictText = it }
                }

                is Exercise.WriteCode -> {
                    CodeInput(value = code, onChange = { code = it })
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (ex.hint != null && !hintShown) {
                            TextButton(onClick = { hintShown = true }) { Text("Indice") }
                        }
                        if (!solutionShown) {
                            TextButton(onClick = {
                                solutionShown = true
                                if (checked != true) {
                                    correctionSeen = true
                                    onSolutionShown()
                                }
                            }) { Text("Solution") }
                        }
                        TextButton(onClick = { code = starter }, enabled = code != starter) { Text("Recommencer") }
                    }
                    if (hintShown && ex.hint != null) HintCard(ex.hint)
                    if (solutionShown) CodeBlock(ex.solution, caption = "Une solution possible")
                    runResult?.let { result ->
                        val passed = result.success && ExerciseEngine.stdoutMatches(ex.expectedStdout, result.stdout)
                        RunResultView(result, ex.expectedStdout, passed)
                    }
                }
            }

            checked?.let { ok ->
                if (!ok) ExpectedAnswer(exercise)
                Callout(
                    title = if (ok) "Bravo !" else "Pas tout à fait",
                    text = exercise.explanation,
                    accent = if (ok) Success else Danger,
                )
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val half = Modifier.weight(1f)
            when {
                exercise is Exercise.WriteCode -> {
                    OutlinedButton(onClick = onNext, modifier = half) {
                        Text(if (checked == true) "Suivant" else "Passer")
                    }
                    Button(onClick = { run(exercise) }, enabled = !running, modifier = half) {
                        Text(if (running) "Compilation…" else "Exécuter")
                    }
                }

                checked == null -> {
                    val answered = when (exercise) {
                        is Exercise.Choice -> selected != null
                        is Exercise.FillBlanks -> fillInputs.all { it.isNotBlank() }
                        is Exercise.OrderLines -> chosen.size == exercise.lines.size
                        is Exercise.Predict -> predictText.isNotBlank()
                        is Exercise.WriteCode -> false
                    }
                    OutlinedButton(onClick = onNext, modifier = half) { Text("Passer") }
                    Button(
                        onClick = {
                            submit(
                                when (exercise) {
                                    is Exercise.Choice -> selected == exercise.correct
                                    is Exercise.FillBlanks -> ExerciseEngine.checkFillBlanks(exercise, fillInputs).all { it }
                                    is Exercise.OrderLines ->
                                        ExerciseEngine.checkOrderLines(exercise, chosen.map { exercise.lines[it] })
                                    is Exercise.Predict -> ExerciseEngine.checkPredict(exercise, predictText)
                                    is Exercise.WriteCode -> false
                                }
                            )
                        },
                        enabled = answered,
                        modifier = half,
                    ) { Text("Valider") }
                }

                else -> {
                    if (checked == false) {
                        OutlinedButton(onClick = ::retry, modifier = half) { Text("Réessayer") }
                    }
                    Button(onClick = onNext, modifier = half) { Text("Suivant") }
                }
            }
        }
    }
}

/** Bonne réponse, pour les exercices où la saisie ne la montre pas déjà. */
@Composable
private fun ExpectedAnswer(exercise: Exercise) {
    val answer = when (exercise) {
        is Exercise.FillBlanks -> exercise.answers.joinToString("\n") { it.first() }
        is Exercise.OrderLines -> exercise.lines.joinToString("\n")
        is Exercise.Predict -> exercise.expected
        is Exercise.Choice, is Exercise.WriteCode -> return
    }
    CodeBlock(answer, caption = "Réponse attendue")
}
