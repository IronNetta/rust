package com.flexina.rustlearn.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.flexina.rustlearn.data.Course
import com.flexina.rustlearn.data.CourseSearch
import com.flexina.rustlearn.data.ProgressCalc
import com.flexina.rustlearn.progress.ProgressState
import com.flexina.rustlearn.progress.ProgressStore
import com.flexina.rustlearn.ui.AppTopBar
import com.flexina.rustlearn.ui.CardShape
import com.flexina.rustlearn.ui.ChapterRow
import com.flexina.rustlearn.ui.ListRow
import com.flexina.rustlearn.ui.Pill
import com.flexina.rustlearn.ui.ProgressRing
import com.flexina.rustlearn.ui.RowGroup
import com.flexina.rustlearn.ui.SectionTitle
import com.flexina.rustlearn.ui.StepBadge
import com.flexina.rustlearn.ui.theme.RustOrange
import com.flexina.rustlearn.ui.theme.Surface
import com.flexina.rustlearn.ui.theme.TextDim
import com.flexina.rustlearn.ui.theme.Warning
import java.time.LocalDate

@Composable
fun HomeScreen(
    progress: ProgressStore,
    onOpenChapter: (String) -> Unit,
    onOpenLesson: (chapterId: String, lessonId: String) -> Unit,
    onOpenExercise: (chapterId: String, exerciseId: String) -> Unit,
    onOpenReview: () -> Unit,
    onOpenProgress: () -> Unit,
) {
    val state by progress.state.collectAsState()
    val next = ProgressCalc.nextUp(state)
    val reviewCount = ProgressCalc.reviewList(state).size
    var query by rememberSaveable { mutableStateOf("") }
    val hits = remember(query) { CourseSearch.search(query) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar("Apprendre Rust") },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "search") { SearchField(query) { query = it } }

            if (query.isNotBlank()) {
                item {
                    if (hits.isEmpty()) {
                        Text("Aucune leçon trouvée.", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        RowGroup(hits) { hit ->
                            ListRow(
                                onClick = { onOpenLesson(hit.chapter.id, hit.lesson.id) },
                                leading = {
                                    StepBadge(Icons.AutoMirrored.Filled.MenuBook, hit.lesson.id in state.readLessons)
                                },
                                title = hit.lesson.title,
                                subtitle = hit.chapter.title,
                            )
                        }
                    }
                }
                return@LazyColumn
            }

            item {
                ResumeCard(state, next) {
                    when {
                        next == null -> onOpenProgress()
                        next.isLesson -> onOpenLesson(next.chapter.id, next.targetId)
                        else -> onOpenExercise(next.chapter.id, next.targetId)
                    }
                }
            }

            if (reviewCount > 0) {
                item {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(CardShape)
                            .background(Warning.copy(alpha = 0.12f))
                            .clickable(onClick = onOpenReview)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Replay, contentDescription = null, tint = Warning)
                        Column {
                            Text("Réviser mes erreurs", style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (reviewCount == 1) "1 exercice à refaire" else "$reviewCount exercices à refaire",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }

            items(Course.parts, key = { it.title }) { part ->
                val done = part.chapters.count { ProgressCalc.chapterFraction(it, state) >= 1f }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle(part.title, trailing = "$done/${part.chapters.size}")
                    RowGroup(part.chapters) { chapter ->
                        ChapterRow(chapter, state) { onOpenChapter(chapter.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onChange,
        placeholder = { Text("Rechercher une leçon", color = TextDim) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextDim) },
        trailingIcon = if (query.isEmpty()) null else {
            {
                IconButton(onClick = { onChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Effacer la recherche")
                }
            }
        },
        singleLine = true,
        shape = CircleShape,
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = Surface,
            focusedContainerColor = Surface,
            unfocusedBorderColor = Color.Transparent,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ResumeCard(state: ProgressState, next: ProgressCalc.NextUp?, onClick: () -> Unit) {
    val streak = state.streakOn(LocalDate.now().toEpochDay())
    val fraction = ProgressCalc.globalFraction(state)
    val started = state.readLessons.isNotEmpty() || state.solvedExercises.isNotEmpty()
    Column(
        Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(Surface)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProgressRing(fraction, size = 76.dp, stroke = 7.dp) {
                Text("${(fraction * 100).toInt()} %", style = MaterialTheme.typography.titleMedium)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (next == null) {
                    Text("Cours terminé, bravo !", style = MaterialTheme.typography.titleLarge)
                } else {
                    Text(
                        "${if (next.isLesson) "Leçon" else "Exercice"} · ${next.chapter.name}",
                        style = MaterialTheme.typography.labelLarge,
                        color = RustOrange,
                    )
                    Text(next.label, style = MaterialTheme.typography.titleLarge)
                }
                if (streak > 0) {
                    Pill(
                        if (streak == 1) "1 jour d'affilée" else "$streak jours d'affilée",
                        Warning,
                        Modifier.padding(top = 6.dp),
                    )
                }
            }
        }
        Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
            Text(
                when {
                    next == null -> "Voir ma progression"
                    started -> "Reprendre"
                    else -> "Commencer"
                }
            )
        }
    }
}
