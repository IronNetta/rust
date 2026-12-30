package com.flexina.rustlearn.ui

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.flexina.rustlearn.data.Course
import com.flexina.rustlearn.net.RunResult
import com.flexina.rustlearn.progress.ProgressStore
import com.flexina.rustlearn.ui.screens.ExerciseScreen
import com.flexina.rustlearn.ui.screens.LessonScreen
import com.flexina.rustlearn.ui.screens.RunResultView
import com.flexina.rustlearn.ui.theme.RustLearnTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Affiche tout le contenu du cours : une contrainte de mesure invalide ferait échouer le test. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h3000dp")
class ContentRenderTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun everyLessonRenders() {
        val lessons = Course.chapters.flatMap { c -> c.lessons.map { c to it } }
        var current by mutableStateOf(lessons.first())
        rule.setContent {
            RustLearnTheme {
                key(current) { LessonScreen(current.first, current.second, "Fin", {}, {}, {}) }
            }
        }
        lessons.forEach {
            current = it
            rule.onNodeWithText(it.second.goal).assertIsDisplayed()
        }
    }

    @Test
    fun everyExerciseRenders() {
        val store = ProgressStore(rule.activity)
        val exercises = Course.chapters.flatMap { it.exercises }
        var current by mutableStateOf(exercises.first())
        rule.setContent {
            RustLearnTheme {
                key(current) { ExerciseScreen("Test", listOf(current), 0, store, null, {}, {}) }
            }
        }
        exercises.forEach {
            current = it
            rule.onNodeWithText(it.title).assertIsDisplayed()
        }
    }

    @Test
    fun runResultShowsCompilerErrors() {
        rule.setContent {
            RustLearnTheme { RunResultView(RunResult(false, "", "error: oups", null), "42", false) }
        }
        rule.onNodeWithText("Échec de compilation").assertIsDisplayed()
        rule.onNodeWithText("error: oups").assertIsDisplayed()
    }
}
