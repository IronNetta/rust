package com.flexina.rustlearn.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flexina.rustlearn.data.Chapter
import com.flexina.rustlearn.data.Course
import com.flexina.rustlearn.data.Lesson
import com.flexina.rustlearn.ui.BlockView
import com.flexina.rustlearn.ui.AppTopBar
import com.flexina.rustlearn.ui.theme.RustOrange
import com.flexina.rustlearn.ui.theme.TextDim

@Composable
fun LessonScreen(
    chapter: Chapter,
    lesson: Lesson,
    finishLabel: String,
    onTryCode: (String) -> Unit,
    onBack: () -> Unit,
    onFinished: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppTopBar(chapter.title, onBack)
        },
        bottomBar = {
            Button(
                onClick = onFinished,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                Text(finishLabel)
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            item {
                Column(Modifier.padding(bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val position = chapter.lessons.indexOf(lesson) + 1
                    Text(
                        "${if (Course.isProject(chapter)) "Étape" else "Leçon"} $position sur ${chapter.lessons.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = RustOrange,
                    )
                    Text(lesson.title, style = MaterialTheme.typography.headlineMedium)
                    Text(lesson.goal, style = MaterialTheme.typography.bodyLarge, color = TextDim)
                    if (lesson.pdfSection != null) {
                        Text("Comprehensive Rust · ${lesson.pdfSection}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            items(lesson.blocks.size) { index ->
                BlockView(lesson.blocks[index], onTryCode = onTryCode)
            }
        }
    }
}