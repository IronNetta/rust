package com.flexina.rustlearn.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.flexina.rustlearn.data.Course
import com.flexina.rustlearn.progress.ProgressStore
import com.flexina.rustlearn.ui.screens.ChapterScreen
import com.flexina.rustlearn.ui.screens.ExerciseScreen
import com.flexina.rustlearn.ui.screens.HomeScreen
import com.flexina.rustlearn.ui.screens.LessonScreen
import com.flexina.rustlearn.ui.screens.PlaygroundScreen
import com.flexina.rustlearn.ui.screens.ProgressScreen

object Routes {
    const val HOME = "home"
    const val PLAYGROUND = "playground"
    const val PROGRESS = "progress"
    const val CHAPTER = "chapter/{chapterId}"
    const val LESSON = "lesson/{chapterId}/{lessonId}"
    const val EXERCISE = "exercise/{chapterId}/{exerciseId}"

    fun chapter(id: String) = "chapter/$id"
    fun lesson(chapterId: String, lessonId: String) = "lesson/$chapterId/$lessonId"
    fun exercise(chapterId: String, exerciseId: String) = "exercise/$chapterId/$exerciseId"
}

@Composable
fun App(progress: ProgressStore) {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                progress = progress,
                onOpenChapter = { nav.navigate(Routes.chapter(it)) },
                onOpenPlayground = { nav.navigate(Routes.PLAYGROUND) },
                onOpenProgress = { nav.navigate(Routes.PROGRESS) },
            )
        }

        composable(Routes.PROGRESS) {
            ProgressScreen(progress = progress, onBack = { nav.popBackStack() })
        }

        composable(Routes.PLAYGROUND) {
            PlaygroundScreen(onBack = { nav.popBackStack() })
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
            LessonScreen(
                chapter = chapter,
                lesson = lesson,
                progress = progress,
                onBack = { nav.popBackStack() },
                onFinished = {
                    progress.readLesson(lesson.id)
                    nav.popBackStack()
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
            val (chapter, exercise) = found
            val startIndex = chapter.exercises.indexOfFirst { it.id == exerciseId }.coerceAtLeast(0)
            ExerciseScreen(
                chapter = chapter,
                startIndex = startIndex,
                progress = progress,
                onBack = { nav.popBackStack() },
            )
        }
    }
}