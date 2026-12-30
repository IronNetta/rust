package com.flexina.rustlearn.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.flexina.rustlearn.MainActivity
import com.flexina.rustlearn.data.Course
import com.flexina.rustlearn.data.Exercise
import com.flexina.rustlearn.data.ProgressCalc
import com.flexina.rustlearn.progress.ProgressStore
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Parcourt la vraie application, du premier lancement à la révision des erreurs. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h770dp-night-xhdpi")
class AppFlowTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    /** Le DataStore est partagé par tous les tests du processus. */
    @Before
    fun resetProgress() {
        val store = ProgressStore(rule.activity)
        store.answer("sentinelle", correct = true, firstTry = true)
        rule.waitUntil(5_000) { "sentinelle" in store.state.value.solvedExercises }
        store.reset()
        rule.waitUntil(5_000) { store.state.value.solvedExercises.isEmpty() }
    }

    private val chapter = Course.chapters.first()

    private fun click(text: String) = rule.onNodeWithText(text).performClick()

    private fun waitFor(text: String) =
        rule.waitUntil(5_000) { rule.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    /** Captures écrites seulement si RUSTLEARN_SHOTS désigne un dossier. */
    private fun shot(name: String) {
        val dir = System.getenv("RUSTLEARN_SHOTS") ?: return
        rule.waitForIdle()
        rule.runOnUiThread {
            val view = rule.activity.window.decorView
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test
    fun lessonsThenFailedExerciseThenReview() {
        shot("1-accueil")
        click("Commencer")
        chapter.lessons.dropLast(1).forEach { lesson ->
            waitFor(lesson.goal)
            click("Leçon suivante")
        }
        waitFor(chapter.lessons.last().goal)
        shot("2-lecon")
        click("Passer aux exercices")

        val quiz = chapter.exercises.first() as Exercise.Choice
        waitFor(quiz.prompt)
        rule.onNodeWithText("Valider").assertIsNotEnabled()
        click(quiz.options.first { it != quiz.options[quiz.correct] })
        click("Valider")
        waitFor("Pas tout à fait")
        shot("3-qcm-rate")
        click("Réessayer")
        click(quiz.options[quiz.correct])
        click("Valider")
        waitFor("Bravo !")

        click("Suivant")
        repeat(chapter.exercises.size - 1) { i ->
            waitFor(chapter.exercises[i + 1].prompt.take(20))
            shot("4-exercice-${i + 2}")
            click("Passer")
        }
        waitFor("Série terminée")
        shot("5-bilan")
        click("Terminer")

        waitFor("Exercices")
        shot("9-chapitre")
        rule.onNodeWithContentDescription("Retour").performClick()
        waitFor("Réviser mes erreurs")
        shot("6-accueil-revision")
        rule.onNodeWithText("1 exercice à refaire").assertIsDisplayed()
        click("Réviser mes erreurs")
        click(quiz.options[quiz.correct])
        click("Valider")
        waitFor("Bravo !")
        click("Suivant")
        waitFor("Sans faute")
        click("Terminer")
        waitFor("Les bases")
        rule.waitUntil(5_000) {
            rule.onAllNodes(hasText("Réviser mes erreurs")).fetchSemanticsNodes().isEmpty()
        }
    }

    @Test
    fun projectsAreLockedUntilTheCourseIsDone() {
        click("Projets")
        waitFor("Termine d'abord les bases")
        shot("10-projets-verrouilles")
        rule.onNodeWithText("Outil en ligne de commande").assertIsDisplayed()
        rule.onAllNodes(hasText("Commencer le projet")).assertCountEquals(0)
        click("Continuer le cours")
        waitFor("Les bases")
        rule.onNodeWithText("Commencer").assertIsDisplayed()
    }

    @Test
    fun finishedCourseUnlocksProjects() {
        val store = ProgressStore(rule.activity)
        Course.chapters.forEach { c ->
            c.lessons.forEach { store.readLesson(it.id) }
            c.exercises.forEach { store.answer(it.id, correct = true, firstTry = true) }
        }
        rule.waitUntil(20_000) { ProgressCalc.stepsBeforeProjects(store.state.value) == 0 }
        click("Projets")
        waitFor("Commencer le projet")
        shot("11-projets")
        rule.onAllNodes(hasText("Commencer le projet"))[0].performClick()
        waitFor("Étapes, sur ton ordinateur")
        shot("12-projet")
        click("Sauvegarder en JSON")
        waitFor("Étape 4 sur 8")
        shot("13-etape")
        click("C'est fait, étape suivante")
        waitFor("Étape 5 sur 8")
    }

    @Test
    fun searchAndCodeSurviveRecreation() {
        rule.onNode(hasSetTextAction()).performTextInput("mutex")
        waitFor("17 · ")
        shot("7-recherche")
        rule.onNodeWithContentDescription("Effacer la recherche").performClick()

        click("Playground")
        waitFor("Bonjour, {nom} !")
        shot("8-playground")
        rule.onNode(hasSetTextAction()).performTextReplacement("fn main() { }")
        rule.activityRule.scenario.recreate()
        waitFor("fn main() { }")
        rule.onNodeWithText("tab").performScrollTo().performClick()
        rule.onNodeWithText("Compiler et exécuter").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w360dp-h770dp-notnight-xhdpi")
    fun tabsAndLessonExampleInLightTheme() {
        shot("clair-1-accueil")
        click("Progression")
        waitFor("Par chapitre")
        shot("clair-2-progression")
        click("Cours")
        rule.onNode(hasSetTextAction()).performTextInput("borrow checker")
        waitFor("11 · ")
        rule.onNodeWithText("Pourquoi annoter des durées de vie").performClick()
        waitFor("Leçon 1 sur")
        shot("clair-3-lecon")
        rule.onNodeWithContentDescription("Essayer ce code").performClick()
        waitFor("Essayer le code")
        shot("clair-4-essai")
        rule.onNodeWithContentDescription("Retour").performClick()
        waitFor("Leçon 1 sur")
    }
}
