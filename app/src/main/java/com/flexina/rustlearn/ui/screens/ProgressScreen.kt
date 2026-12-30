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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flexina.rustlearn.data.Course
import com.flexina.rustlearn.data.ProgressCalc
import com.flexina.rustlearn.progress.ProgressStore
import com.flexina.rustlearn.ui.theme.Danger
import com.flexina.rustlearn.ui.AppTopBar
import com.flexina.rustlearn.ui.ChapterRow
import com.flexina.rustlearn.ui.ProgressRing
import com.flexina.rustlearn.ui.RowGroup
import com.flexina.rustlearn.ui.SectionTitle
import com.flexina.rustlearn.ui.StatTile
import java.time.LocalDate
import com.flexina.rustlearn.ui.theme.RustOrange
import com.flexina.rustlearn.ui.theme.Surface
import com.flexina.rustlearn.ui.theme.SurfaceAlt
import com.flexina.rustlearn.ui.theme.Success

@Composable
fun ProgressScreen(progress: ProgressStore, onOpenChapter: (String) -> Unit) {
    val state by progress.state.collectAsState()
    var confirmReset by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppTopBar("Progression")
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
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    val fraction = ProgressCalc.globalFraction(state)
                    ProgressRing(fraction, size = 150.dp, stroke = 12.dp, modifier = Modifier.padding(vertical = 8.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${(fraction * 100).toInt()} %", style = MaterialTheme.typography.headlineMedium)
                            Text("du cours", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatTile("${ProgressCalc.courseLessonsRead(state)}/${Course.totalLessons}", "leçons lues", Modifier.weight(1f))
                        StatTile("${ProgressCalc.courseExercisesSolved(state)}/${Course.totalExercises}", "exercices réussis", Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatTile(state.successPercent?.let { "$it %" } ?: "–", "de bonnes réponses", Modifier.weight(1f))
                        StatTile("${state.streakOn(LocalDate.now().toEpochDay())} j", "d'affilée", Modifier.weight(1f))
                    }
                }
            }

            item { SectionTitle("Par chapitre") }

            item {
                RowGroup(Course.chapters) { chapter ->
                    ChapterRow(chapter, state) { onOpenChapter(chapter.id) }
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
