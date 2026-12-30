package com.flexina.rustlearn.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.flexina.rustlearn.data.Chapter
import com.flexina.rustlearn.data.ProgressCalc
import com.flexina.rustlearn.progress.ProgressState
import com.flexina.rustlearn.ui.theme.Outline
import com.flexina.rustlearn.ui.theme.RustOrange
import com.flexina.rustlearn.ui.theme.Success
import com.flexina.rustlearn.ui.theme.Surface
import com.flexina.rustlearn.ui.theme.TextDim

val CardShape = RoundedCornerShape(16.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(title: String, onBack: (() -> Unit)? = null) {
    TopAppBar(
        title = {
            Text(
                title,
                style = if (onBack == null) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

@Composable
fun SectionTitle(text: String, trailing: String? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, top = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
        if (trailing != null) Text(trailing, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Lignes réunies dans une seule carte, séparées par des filets. */
@Composable
fun <T> RowGroup(rows: List<T>, row: @Composable (T) -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(Surface)
    ) {
        rows.forEachIndexed { index, item ->
            if (index > 0) HorizontalDivider(color = Outline, modifier = Modifier.padding(start = 72.dp))
            row(item)
        }
    }
}

@Composable
fun ListRow(
    onClick: () -> Unit,
    leading: @Composable () -> Unit,
    title: String,
    subtitle: String,
    trailing: String? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium)
        }
        if (trailing != null) Text(trailing, style = MaterialTheme.typography.labelLarge, color = TextDim)
    }
}

@Composable
fun ChapterRow(chapter: Chapter, state: ProgressState, onClick: () -> Unit) {
    val fraction = ProgressCalc.chapterFraction(chapter, state)
    val done = ProgressCalc.lessonsRead(chapter, state) + ProgressCalc.exercisesSolved(chapter, state)
    ListRow(
        onClick = onClick,
        leading = {
            ProgressRing(fraction, size = 44.dp, stroke = 3.dp, color = if (fraction >= 1f) Success else RustOrange) {
                if (fraction >= 1f) {
                    Icon(Icons.Default.Check, contentDescription = "Terminé", tint = Success)
                } else {
                    Text(chapter.number, style = MaterialTheme.typography.labelLarge)
                }
            }
        },
        title = chapter.name,
        subtitle = chapter.subtitle,
        trailing = "$done/${chapter.lessons.size + chapter.exercises.size}",
    )
}

/** Pastille ronde : icône, ou coche verte une fois l'étape faite. */
@Composable
fun StepBadge(icon: ImageVector, done: Boolean) {
    val tint = if (done) Success else RustOrange
    Box(
        Modifier
            .size(44.dp)
            .background(tint.copy(alpha = 0.14f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(if (done) Icons.Default.Check else icon, contentDescription = if (done) "Fait" else null, tint = tint)
    }
}

@Composable
fun Pill(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        modifier = modifier
            .background(color.copy(alpha = 0.14f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    )
}

@Composable
fun StatTile(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .background(Surface, CardShape)
            .padding(14.dp)
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}
