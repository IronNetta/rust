package com.flexina.rustlearn.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.flexina.rustlearn.data.Chapter
import com.flexina.rustlearn.data.Course
import com.flexina.rustlearn.data.ProgressCalc
import com.flexina.rustlearn.progress.ProgressState
import com.flexina.rustlearn.progress.ProgressStore
import com.flexina.rustlearn.ui.AppTopBar
import com.flexina.rustlearn.ui.CardShape
import com.flexina.rustlearn.ui.ProgressBar
import com.flexina.rustlearn.ui.theme.RustOrange
import com.flexina.rustlearn.ui.theme.Surface
import com.flexina.rustlearn.ui.theme.TextDim

@Composable
fun ProjectsScreen(progress: ProgressStore, onOpenProject: (String) -> Unit, onOpenCourse: () -> Unit) {
    val state by progress.state.collectAsState()
    val remaining = ProgressCalc.stepsBeforeProjects(state)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar("Projets") },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    "De vrais programmes, construits étape par étape sur ton ordinateur avec l'app comme guide.",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            if (remaining > 0) {
                item { LockedCard(state, remaining, onOpenCourse) }
            }
            items(Course.projects, key = { it.id }) { project ->
                ProjectCard(project, state, locked = remaining > 0) { onOpenProject(project.id) }
            }
        }
    }
}

@Composable
private fun LockedCard(state: ProgressState, remaining: Int, onOpenCourse: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(RustOrange.copy(alpha = 0.12f), CardShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Termine d'abord les bases", style = MaterialTheme.typography.titleMedium)
        ProgressBar(ProgressCalc.globalFraction(state))
        Text(
            (if (remaining == 1) "Encore 1 leçon ou exercice" else "Encore $remaining leçons et exercices") +
                " du cours pour débloquer les projets.",
            style = MaterialTheme.typography.bodyMedium,
        )
        OutlinedButton(onClick = onOpenCourse, modifier = Modifier.fillMaxWidth()) { Text("Continuer le cours") }
    }
}

@Composable
private fun ProjectCard(project: Chapter, state: ProgressState, locked: Boolean, onOpen: () -> Unit) {
    val stepsDone = ProgressCalc.lessonsRead(project, state)
    Column(
        Modifier
            .fillMaxWidth()
            .background(Surface, CardShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                project.number,
                style = MaterialTheme.typography.labelLarge,
                color = if (locked) TextDim else RustOrange,
                modifier = Modifier.weight(1f),
            )
            if (locked) Icon(Icons.Default.Lock, contentDescription = "Verrouillé", tint = TextDim)
        }
        Text(project.name, style = MaterialTheme.typography.titleLarge)
        Text(project.subtitle, style = MaterialTheme.typography.bodyMedium)
        if (locked) {
            Text(
                "${project.lessons.size} étapes · ${project.exercises.size} exercices",
                style = MaterialTheme.typography.labelLarge,
                color = TextDim,
            )
        } else {
            ProgressBar(ProgressCalc.chapterFraction(project, state))
            Text("$stepsDone/${project.lessons.size} étapes", style = MaterialTheme.typography.bodyMedium)
            Button(onClick = onOpen, modifier = Modifier.fillMaxWidth()) {
                Text(if (stepsDone == 0) "Commencer le projet" else "Ouvrir le projet")
            }
        }
    }
}
