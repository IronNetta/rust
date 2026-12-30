package com.flexina.rustlearn.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.flexina.rustlearn.data.Chapter
import com.flexina.rustlearn.data.Course
import com.flexina.rustlearn.data.Exercise
import com.flexina.rustlearn.data.ProgressCalc
import com.flexina.rustlearn.exercise.typeLabel
import com.flexina.rustlearn.progress.ProgressStore
import com.flexina.rustlearn.ui.AppTopBar
import com.flexina.rustlearn.ui.ListRow
import com.flexina.rustlearn.ui.ProgressBar
import com.flexina.rustlearn.ui.RowGroup
import com.flexina.rustlearn.ui.SectionTitle
import com.flexina.rustlearn.ui.StepBadge

private fun Exercise.icon(): ImageVector = when (this) {
    is Exercise.Choice -> Icons.Default.Quiz
    is Exercise.FillBlanks -> Icons.Default.EditNote
    is Exercise.OrderLines -> Icons.Default.SwapVert
    is Exercise.Predict -> Icons.Default.Visibility
    is Exercise.WriteCode -> Icons.Default.Terminal
}

@Composable
fun ChapterScreen(
    chapter: Chapter,
    progress: ProgressStore,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenExercise: (String) -> Unit,
) {
    val state by progress.state.collectAsState()
    val isProject = Course.isProject(chapter)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar(if (isProject) chapter.number else "Chapitre ${chapter.number}", onBack) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Column(Modifier.padding(horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(chapter.name, style = MaterialTheme.typography.headlineMedium)
                    Text(chapter.subtitle, style = MaterialTheme.typography.bodyLarge)
                    ProgressBar(ProgressCalc.chapterFraction(chapter, state), Modifier.padding(vertical = 4.dp))
                    if (chapter.pdfSection != null) {
                        Text("Dans le PDF : ${chapter.pdfSection}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            item {
                SectionTitle(if (isProject) "Étapes, sur ton ordinateur" else "Leçons", "${ProgressCalc.lessonsRead(chapter, state)}/${chapter.lessons.size}")
            }
            item {
                RowGroup(chapter.lessons) { lesson ->
                    ListRow(
                        onClick = { onOpenLesson(lesson.id) },
                        leading = { StepBadge(if (isProject) Icons.Default.Build else Icons.AutoMirrored.Filled.MenuBook, lesson.id in state.readLessons) },
                        title = lesson.title,
                        subtitle = lesson.goal,
                    )
                }
            }

            item {
                SectionTitle(if (isProject) "Exercices, sur le téléphone" else "Exercices", "${ProgressCalc.exercisesSolved(chapter, state)}/${chapter.exercises.size}")
            }
            item {
                RowGroup(chapter.exercises) { exercise ->
                    ListRow(
                        onClick = { onOpenExercise(exercise.id) },
                        leading = { StepBadge(exercise.icon(), exercise.id in state.solvedExercises) },
                        title = exercise.title,
                        subtitle = exercise.typeLabel(),
                    )
                }
            }
        }
    }
}
