package com.flexina.rustlearn.data

import com.flexina.rustlearn.progress.ProgressState

object ProgressCalc {

    fun lessonsRead(chapter: Chapter, state: ProgressState): Int =
        chapter.lessons.count { state.readLessons.contains(it.id) }

    fun exercisesSolved(chapter: Chapter, state: ProgressState): Int =
        chapter.exercises.count { state.solvedExercises.contains(it.id) }

    fun chapterFraction(chapter: Chapter, state: ProgressState): Float {
        val total = chapter.lessons.size + chapter.exercises.size
        if (total == 0) return 0f
        return (lessonsRead(chapter, state) + exercisesSolved(chapter, state)).toFloat() / total
    }

    fun globalFraction(state: ProgressState): Float {
        val total = Course.totalLessons + Course.totalExercises
        if (total == 0) return 0f
        return ((state.readLessons.size + state.solvedExercises.size).toFloat() / total).coerceAtMost(1f)
    }

    data class NextUp(val chapter: Chapter, val label: String, val targetId: String, val isLesson: Boolean)

    fun nextUp(state: ProgressState): NextUp? {
        for (chapter in Course.chapters) {
            for (lesson in chapter.lessons) {
                if (!state.readLessons.contains(lesson.id)) {
                    return NextUp(chapter, lesson.title, lesson.id, true)
                }
            }
            for (exercise in chapter.exercises) {
                if (!state.solvedExercises.contains(exercise.id)) {
                    return NextUp(chapter, exercise.title, exercise.id, false)
                }
            }
        }
        return null
    }

    /** Premier exercice non réussi du chapitre, ou le premier tout court s'ils le sont tous. */
    fun firstUnsolved(chapter: Chapter, state: ProgressState): Exercise? =
        chapter.exercises.firstOrNull { it.id !in state.solvedExercises } ?: chapter.exercises.firstOrNull()

    fun reviewList(state: ProgressState): List<Exercise> =
        Course.chapters.flatMap { it.exercises }.filter { it.id in state.toReview }
}
