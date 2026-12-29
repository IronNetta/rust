package com.flexina.rustlearn.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.flexina.rustlearn.ui.ProgressBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flexina.rustlearn.data.Chapter
import com.flexina.rustlearn.data.ProgressCalc
import com.flexina.rustlearn.exercise.typeLabel
import com.flexina.rustlearn.progress.ProgressStore
import com.flexina.rustlearn.ui.theme.RustOrange
import com.flexina.rustlearn.ui.theme.Surface
import com.flexina.rustlearn.ui.theme.SurfaceAlt
import com.flexina.rustlearn.ui.theme.Success
import com.flexina.rustlearn.ui.theme.TextDim

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterScreen(
    chapter: Chapter,
    progress: ProgressStore,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenExercise: (String) -> Unit,
) {
    val state by progress.state.collectAsState()
    val read = ProgressCalc.lessonsRead(chapter, state)
    val solved = ProgressCalc.exercisesSolved(chapter, state)
    val fraction = ProgressCalc.chapterFraction(chapter, state)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(chapter.title, fontWeight = FontWeight.Bold, maxLines = 1) },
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
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 16.dp, end = 16.dp, bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                ) {
                    Text(chapter.subtitle, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(12.dp))
                    ProgressBar(
                        fraction = fraction,
                        trackColor = SurfaceAlt,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "$read/${chapter.lessons.size} leçons · $solved/${chapter.exercises.size} exercices" +
                            (chapter.pdfSection?.let { " · PDF : $it" } ?: ""),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            item {
                Text("Leçons", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
            }

            items(chapter.lessons, key = { "l-" + it.id }) { lesson ->
                val done = state.readLessons.contains(lesson.id)
                Card(
                    onClick = { onOpenLesson(lesson.id) },
                    colors = CardDefaults.cardColors(containerColor = Surface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (done) Icons.Default.CheckCircle else Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = if (done) Success else TextDim,
                        )
                        Column(Modifier.padding(start = 12.dp).weight(1f)) {
                            Text(lesson.title, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(2.dp))
                            Text(lesson.goal, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            item {
                Text(
                    "Exercices",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 14.dp),
                )
            }

            items(chapter.exercises, key = { "e-" + it.id }) { exercise ->
                val done = state.solvedExercises.contains(exercise.id)
                Card(
                    onClick = { onOpenExercise(exercise.id) },
                    colors = CardDefaults.cardColors(containerColor = SurfaceAlt),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.PlayCircleOutline,
                            contentDescription = null,
                            tint = if (done) Success else RustOrange,
                        )
                        Column(Modifier.padding(start = 12.dp).weight(1f)) {
                            Text(exercise.title, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                exercise.typeLabel(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (done) Success else TextDim,
                            )
                        }
                    }
                }
            }
        }
    }
}