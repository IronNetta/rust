package com.flexina.rustlearn.ui

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.flexina.rustlearn.data.Course
import com.flexina.rustlearn.data.ProgressCalc
import com.flexina.rustlearn.progress.ProgressStore
import com.flexina.rustlearn.ui.screens.ChapterScreen
import com.flexina.rustlearn.ui.screens.ExerciseScreen
import com.flexina.rustlearn.ui.screens.HomeScreen
import com.flexina.rustlearn.ui.screens.LessonScreen
import com.flexina.rustlearn.ui.screens.PlaygroundScreen
import com.flexina.rustlearn.ui.screens.ProgressScreen

object Routes {
    const val HOME = "home"
    const val PLAYGROUND = "playground?code={code}"
    const val REVIEW = "review"
    const val PROGRESS = "progress"
    const val CHAPTER = "chapter/{chapterId}"
    const val LESSON = "lesson/{chapterId}/{lessonId}"
    const val EXERCISE = "exercise/{chapterId}/{exerciseId}"

    fun playground(code: String? = null) =
        if (code == null) "playground" else "playground?code=${Uri.encode(code)}"
    fun chapter(id: String) = "chapter/$id"
    fun lesson(chapterId: String, lessonId: String) = "lesson/$chapterId/$lessonId"
    fun exercise(chapterId: String, exerciseId: String) = "exercise/$chapterId/$exerciseId"
}

@Composable
fun App(progress: ProgressStore) {
    val nav = rememberNavController()

    // Passe par le chapitre pour que « Retour » y ramène.
    fun openLesson(chapterId: String, lessonId: String) {
        nav.navigate(Routes.chapter(chapterId))
        nav.navigate(Routes.lesson(chapterId, lessonId))
    }

    fun openExercise(chapterId: String, exerciseId: String) {
        nav.navigate(Routes.chapter(chapterId))
        nav.navigate(Routes.exercise(chapterId, exerciseId))
    }

    NavHost(navController = nav, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                progress = progress,
                onOpenChapter = { nav.navigate(Routes.chapter(it)) },
                onOpenLesson = ::openLesson,
                onOpenExercise = ::openExercise,
                onOpenReview = { nav.navigate(Routes.REVIEW) },
                onOpenPlayground = { nav.navigate(Routes.playground()) },
                onOpenProgress = { nav.navigate(Routes.PROGRESS) },
            )
        }

        composable(Routes.PROGRESS) {
            ProgressScreen(progress = progress, onBack = { nav.popBackStack() })
        }

        composable(
            route = Routes.PLAYGROUND,
            arguments = listOf(
                navArgument("code") {
                    type = NavType.StringType
                    nullable = true
                },
            ),
        ) { entry ->
            PlaygroundScreen(
                progress = progress,
                initialCode = entry.arguments?.getString("code"),
                onBack = { nav.popBackStack() },
            )
        }

        composable(Routes.REVIEW) {
            // Liste figée à l'ouverture : réussir un exercice ne doit pas décaler les suivants.
            val ids = rememberSaveable { ProgressCalc.reviewList(progress.state.value).map { it.id } }
            ExerciseScreen(
                title = "Révision",
                exercises = remember(ids) { ids.mapNotNull(Course::exerciseById) },
                startIndex = 0,
                progress = progress,
                nextLabel = null,
                onNextSeries = {},
                onBack = { nav.popBackStack() },
            )
        }

        composable(
            route = Routes.CHAPTER,
            arguments = listOf(navArgument("chapterId") { type = NavType.StringType }),
        ) { entry ->
            val id = entry.arguments?.getString("chapterId").orEmpty()
            val chapter = Course.chapterById(id) ?: return@composable
            ChapterScreen(
                chapter = chapter,
                progress = progress,
                onBack = { nav.popBackStack() },
                onOpenLesson = { lessonId -> nav.navigate(Routes.lesson(id, lessonId)) },
                onOpenExercise = { exId -> nav.navigate(Routes.exercise(id, exId)) },
            )
        }

        composable(
            route = Routes.LESSON,
            arguments = listOf(
                navArgument("chapterId") { type = NavType.StringType },
                navArgument("lessonId") { type = NavType.StringType },
            ),
        ) { entry ->
            val chapterId = entry.arguments?.getString("chapterId").orEmpty()
            val lessonId = entry.arguments?.getString("lessonId").orEmpty()
            val found = Course.lesson(chapterId, lessonId) ?: return@composable
            val (chapter, lesson) = found
            val nextLesson = chapter.lessons.getOrNull(chapter.lessons.indexOf(lesson) + 1)
            LessonScreen(
                chapter = chapter,
                lesson = lesson,
                finishLabel = if (nextLesson != null) "Leçon suivante" else "Passer aux exercices",
                onTryCode = { nav.navigate(Routes.playground(it)) },
                onBack = { nav.popBackStack() },
                onFinished = {
                    progress.readLesson(lesson.id)
                    val exercise = ProgressCalc.firstUnsolved(chapter, progress.state.value)
                    val target = when {
                        nextLesson != null -> Routes.lesson(chapter.id, nextLesson.id)
                        exercise != null -> Routes.exercise(chapter.id, exercise.id)
                        else -> null
                    }
                    if (target == null) nav.popBackStack()
                    else nav.navigate(target) { popUpTo(Routes.CHAPTER) }
                },
            )
        }

        composable(
            route = Routes.EXERCISE,
            arguments = listOf(
                navArgument("chapterId") { type = NavType.StringType },
                navArgument("exerciseId") { type = NavType.StringType },
            ),
        ) { entry ->
            val chapterId = entry.arguments?.getString("chapterId").orEmpty()
            val exerciseId = entry.arguments?.getString("exerciseId").orEmpty()
            val found = Course.exercise(chapterId, exerciseId) ?: return@composable
            val chapter = found.first
            val nextChapter = Course.chapterAfter(chapterId)
            val startIndex = chapter.exercises.indexOfFirst { it.id == exerciseId }.coerceAtLeast(0)
            ExerciseScreen(
                title = chapter.title,
                exercises = chapter.exercises,
                startIndex = startIndex,
                progress = progress,
                nextLabel = nextChapter?.let { "Chapitre suivant : ${it.title}" },
                onNextSeries = {
                    if (nextChapter != null) {
                        nav.navigate(Routes.chapter(nextChapter.id)) { popUpTo(Routes.HOME) }
                    }
                },
                onBack = { nav.popBackStack() },
            )
        }
    }
}