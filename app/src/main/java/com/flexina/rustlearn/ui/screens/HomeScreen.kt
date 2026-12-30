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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.flexina.rustlearn.ui.ProgressBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flexina.rustlearn.data.Course
import com.flexina.rustlearn.data.CourseSearch
import com.flexina.rustlearn.data.ProgressCalc
import com.flexina.rustlearn.progress.ProgressStore
import com.flexina.rustlearn.ui.theme.RustOrange
import com.flexina.rustlearn.ui.theme.Surface
import com.flexina.rustlearn.ui.theme.SurfaceAlt
import com.flexina.rustlearn.ui.theme.TextDim
import com.flexina.rustlearn.ui.theme.Warning
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    progress: ProgressStore,
    onOpenChapter: (String) -> Unit,
    onOpenLesson: (chapterId: String, lessonId: String) -> Unit,
    onOpenExercise: (chapterId: String, exerciseId: String) -> Unit,
    onOpenReview: () -> Unit,
    onOpenPlayground: () -> Unit,
    onOpenProgress: () -> Unit,
) {
    val state by progress.state.collectAsState()
    val next = ProgressCalc.nextUp(state)
    val reviewCount = ProgressCalc.reviewList(state).size
    val streak = state.streakOn(LocalDate.now().toEpochDay())
    var query by rememberSaveable { mutableStateOf("") }
    val searching = query.isNotBlank()
    val hits = remember(query) { CourseSearch.search(query) }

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
            item(key = "search") {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Rechercher une leçon", color = TextDim) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = if (query.isEmpty()) null else {
                        {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Effacer la recherche")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (searching) {
                if (hits.isEmpty()) {
                    item { Text("Aucune leçon trouvée.", style = MaterialTheme.typography.bodyMedium) }
                }
                items(hits, key = { "hit-" + it.lesson.id }) { hit ->
                    Card(
                        onClick = { onOpenLesson(hit.chapter.id, hit.lesson.id) },
                        colors = CardDefaults.cardColors(containerColor = Surface),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(hit.lesson.title, style = MaterialTheme.typography.titleMedium)
                            Text(hit.chapter.title, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                return@LazyColumn
            }

            item {
                Card(
                    onClick = {
                        when {
                            next == null -> onOpenProgress()
                            next.isLesson -> onOpenLesson(next.chapter.id, next.targetId)
                            else -> onOpenExercise(next.chapter.id, next.targetId)
                        }
                    },
                    colors = CardDefaults.cardColors(containerColor = SurfaceAlt),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row {
                            Text(
                                if (state.readLessons.isEmpty()) "Commencer" else "Reprendre",
                                style = MaterialTheme.typography.labelLarge,
                                color = RustOrange,
                                modifier = Modifier.weight(1f),
                            )
                            if (streak > 0) {
                                Text(
                                    if (streak == 1) "1 jour d'affilée" else "$streak jours d'affilée",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Warning,
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = next?.let { "${it.chapter.title} — ${it.label}" }
                                ?: "Cours terminé, bravo !",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(12.dp))
                        ProgressBar(
                            fraction = ProgressCalc.globalFraction(state),
                            trackColor = Surface,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "${state.readLessons.size}/${Course.totalLessons} leçons · " +
                                "${state.solvedExercises.size}/${Course.totalExercises} exercices",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            if (reviewCount > 0) {
                item {
                    Card(
                        onClick = onOpenReview,
                        colors = CardDefaults.cardColors(containerColor = SurfaceAlt),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Replay, contentDescription = null, tint = Warning)
                            Column(Modifier.padding(start = 12.dp)) {
                                Text(
                                    "Réviser mes erreurs",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    if (reviewCount == 1) "1 exercice à refaire" else "$reviewCount exercices à refaire",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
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