package com.flexina.rustlearn.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Insights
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flexina.rustlearn.data.Course
import com.flexina.rustlearn.data.ProgressCalc
import com.flexina.rustlearn.progress.ProgressStore
import com.flexina.rustlearn.ui.theme.RustOrange
import com.flexina.rustlearn.ui.theme.Surface
import com.flexina.rustlearn.ui.theme.SurfaceAlt
import com.flexina.rustlearn.ui.theme.TextDim

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    progress: ProgressStore,
    onOpenChapter: (String) -> Unit,
    onOpenPlayground: () -> Unit,
    onOpenProgress: () -> Unit,
) {
    val state by progress.state.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Apprendre Rust", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onOpenPlayground) {
                        Icon(Icons.Default.Code, contentDescription = "Playground")
                    }
                    IconButton(onClick = onOpenProgress) {
                        Icon(Icons.Default.Insights, contentDescription = "Progression")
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(
                    onClick = {
                        val next = ProgressCalc.nextUp(state)
                        if (next != null) {
                            if (next.isLesson) onOpenChapter(next.chapter.id) else onOpenChapter(next.chapter.id)
                        }
                    },
                    colors = CardDefaults.cardColors(containerColor = SurfaceAlt),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            "Reprendre",
                            style = MaterialTheme.typography.labelLarge,
                            color = RustOrange,
                        )
                        Spacer(Modifier.height(6.dp))
                        val next = ProgressCalc.nextUp(state)
                        Text(
                            text = next?.let { "${it.chapter.title} — ${it.label}" }
                                ?: "Cours terminé, bravo !",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(12.dp))
                        ProgressBar(
                            fraction = ProgressCalc.globalFraction(state),
                            trackColor = Surface,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "${state.readLessons.size} leçons lues · ${state.solvedExercises.size} exercices réussis " +
                                "sur ${Course.totalLessons + Course.totalExercises}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            item {
                Text(
                    "Chapitres",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            items(Course.chapters, key = { it.id }) { chapter ->
                val read = ProgressCalc.lessonsRead(chapter, state)
                val solved = ProgressCalc.exercisesSolved(chapter, state)
                val fraction = ProgressCalc.chapterFraction(chapter, state)
                Card(
                    onClick = { onOpenChapter(chapter.id) },
                    colors = CardDefaults.cardColors(containerColor = Surface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                chapter.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (fraction >= 1f) RustOrange else MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(chapter.subtitle, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(10.dp))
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
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = TextDim,
                        )
                    }
                }
            }
        }
    }
}