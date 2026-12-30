package com.flexina.rustlearn.ui

import android.net.Uri
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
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
import com.flexina.rustlearn.ui.screens.ProjectsScreen

object Routes {
    const val HOME = "home"
    const val PLAYGROUND = "playground?code={code}"
    const val REVIEW = "review"
    const val PROGRESS = "progress"
    const val PROJECTS = "projects"
    const val CHAPTER = "chapter/{chapterId}"
    const val LESSON = "lesson/{chapterId}/{lessonId}"
    const val EXERCISE = "exercise/{chapterId}/{exerciseId}"

    fun playground(code: String? = null) =
        if (code == null) "playground" else "playground?code=${Uri.encode(code)}"
    fun chapter(id: String) = "chapter/$id"
    fun lesson(chapterId: String, lessonId: String) = "lesson/$chapterId/$lessonId"
    fun exercise(chapterId: String, exerciseId: String) = "exercise/$chapterId/$exerciseId"
}

private enum class Tab(val pattern: String, val route: String, val label: String, val icon: ImageVector) {
    Course(Routes.HOME, Routes.HOME, "Cours", Icons.AutoMirrored.Filled.MenuBook),
    Projects(Routes.PROJECTS, Routes.PROJECTS, "Projets", Icons.Default.Build),
    Playground(Routes.PLAYGROUND, Routes.playground(), "Playground", Icons.Default.Code),
    Progress(Routes.PROGRESS, Routes.PROGRESS, "Progression", Icons.Default.Insights),
}

@OptIn(ExperimentalLayoutApi::class)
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

    val entry by nav.currentBackStackEntryAsState()
    // Un exemple ouvert depuis une leçon est une étape de la leçon, pas l'onglet Playground.
    val tab = Tab.entries.firstOrNull {
        it.pattern == entry?.destination?.route && entry?.arguments?.getString("code") == null
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        AppNavHost(nav, progress, ::openLesson, ::openExercise, Modifier.weight(1f))
        if (tab != null && !WindowInsets.isImeVisible) {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                Tab.entries.forEach { item ->
                    NavigationBarItem(
                        selected = item == tab,
                        onClick = {
                            nav.navigate(item.route) {
                                popUpTo(Routes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = null) },
                        label = { Text(item.label) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AppNavHost(
    nav: NavHostController,
    progress: ProgressStore,
    openLesson: (String, String) -> Unit,
    openExercise: (String, String) -> Unit,
    modifier: Modifier,
) {
    NavHost(
        navController = nav,
        startDestination = Routes.HOME,
        modifier = modifier,
        enterTransition = { fadeIn(tween(200)) + slideInHorizontally(tween(200)) { it / 12 } },
        exitTransition = { fadeOut(tween(120)) },
        popEnterTransition = { fadeIn(tween(200)) },
        popExitTransition = { fadeOut(tween(120)) + slideOutHorizontally(tween(200)) { it / 12 } },
    ) {

        composable(Routes.HOME) {
            HomeScreen(
                progress = progress,
                onOpenChapter = { nav.navigate(Routes.chapter(it)) },
                onOpenLesson = openLesson,
                onOpenExercise = openExercise,
                onOpenReview = { nav.navigate(Routes.REVIEW) },
                onOpenProgress = { nav.navigate(Routes.PROGRESS) },
            )
        }

        composable(Routes.PROJECTS) {
            ProjectsScreen(
                progress = progress,
                onOpenProject = { nav.navigate(Routes.chapter(it)) },
                onOpenCourse = { nav.popBackStack(Routes.HOME, inclusive = false) },
            )
        }

        composable(Routes.PROGRESS) {
            ProgressScreen(progress = progress, onOpenChapter = { nav.navigate(Routes.chapter(it)) })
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
            val example = entry.arguments?.getString("code")
            PlaygroundScreen(
                progress = progress,
                initialCode = example,
                onBack = if (example == null) null else { { nav.popBackStack() } },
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
            val nextLabel = if (Course.isProject(chapter)) "C'est fait, étape suivante" else "Leçon suivante"
            LessonScreen(
                chapter = chapter,
                lesson = lesson,
                finishLabel = if (nextLesson != null) nextLabel else "Passer aux exercices",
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
                nextLabel = nextChapter?.let { if (Course.isProject(it)) it.title else "Chapitre suivant : ${it.title}" },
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