package com.flexina.rustlearn.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flexina.rustlearn.data.Course
import com.flexina.rustlearn.data.ProgressCalc
import com.flexina.rustlearn.progress.ProgressStore
import com.flexina.rustlearn.ui.theme.Danger
import com.flexina.rustlearn.ui.theme.RustOrange
import com.flexina.rustlearn.ui.theme.Surface
import com.flexina.rustlearn.ui.theme.SurfaceAlt
import com.flexina.rustlearn.ui.theme.Success

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(progress: ProgressStore, onBack: () -> Unit) {
    val state by progress.state.collectAsState()
    var confirmReset by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Ma progression", fontWeight = FontWeight.Bold) },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceAlt),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            "Global",
                            style = MaterialTheme.typography.labelLarge,
                            color = RustOrange,
                        )
                        Spacer(Modifier.height(8.dp))
                        ProgressBar(
                            fraction = ProgressCalc.globalFraction(state),
                            trackColor = Surface,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatCard("Leçons", "${state.readLessons.size}/${Course.totalLessons}", Modifier.weight(1f))
                            StatCard("Exercices", "${state.solvedExercises.size}/${Course.totalExercises}", Modifier.weight(1f))
                            StatCard("Réussite", state.successPercent?.let { "$it %" } ?: "–", Modifier.weight(1f))
                        }
                    }
                }
            }

            item {
                Text("Par chapitre", style = MaterialTheme.typography.titleLarge)
            }

            items(Course.chapters.size) { index ->
                val chapter = Course.chapters[index]
                val read = ProgressCalc.lessonsRead(chapter, state)
                val solved = ProgressCalc.exercisesSolved(chapter, state)
                val fraction = ProgressCalc.chapterFraction(chapter, state)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Surface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(Modifier.fillMaxWidth()) {
                            Text(chapter.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Text(
                                "${(fraction * 100).toInt()} %",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (fraction >= 1f) Success else RustOrange,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        ProgressBar(
                            fraction = fraction,
                            trackColor = SurfaceAlt,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "$read/${chapter.lessons.size} leçons · $solved/${chapter.exercises.size} exercices",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = { confirmReset = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Danger),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                ) {
                    Text("Réinitialiser la progression")
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Tout effacer ?") },
            text = { Text("Les leçons lues, exercices réussis, révisions et statistiques seront remis à zéro.") },
            confirmButton = {
                TextButton(onClick = {
                    progress.reset()
                    confirmReset = false
                }) { Text("Effacer", color = Danger) }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Annuler") }
            },
        )
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = RustOrange)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}