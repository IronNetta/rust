package com.flexina.rustlearn.progress

import com.flexina.rustlearn.data.Course
import com.flexina.rustlearn.data.ProgressCalc
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProgressStateTest {

    @Test
    fun streakGrowsOncePerDayAndBreaksAfterAGap() {
        val day1 = ProgressState().activeOn(100)
        assertEquals(1, day1.streakOn(100))
        assertEquals(1, day1.activeOn(100).streakOn(100))
        val day2 = day1.activeOn(101)
        assertEquals(2, day2.streakOn(101))
        assertEquals(2, day2.streakOn(102))
        assertEquals(0, day2.streakOn(103))
        assertEquals(1, day2.activeOn(103).streakOn(103))
        assertEquals(0, ProgressState().streakOn(100))
    }

    @Test
    fun failedExerciseStaysInReviewUntilSolvedFirstTry() {
        val failed = ProgressState().withAnswer("e", correct = false, firstTry = true)
        assertEquals(setOf("e"), failed.toReview)

        val retried = failed.withAnswer("e", correct = true, firstTry = false)
        assertEquals(setOf("e"), retried.solvedExercises)
        assertEquals(setOf("e"), retried.toReview)

        assertEquals(emptySet<String>(), retried.withAnswer("e", correct = true, firstTry = true).toReview)
    }

    @Test
    fun projectStepsDoNotCountTowardsTheCourse() {
        val project = Course.projects.first()
        val state = project.lessons.fold(ProgressState()) { s, step -> s.withLessonRead(step.id) }
        assertEquals(0, ProgressCalc.courseLessonsRead(state))
        assertEquals(Course.totalLessons + Course.totalExercises, ProgressCalc.stepsBeforeProjects(state))
    }

    @Test
    fun successPercentCountsEveryAttempt() {
        assertNull(ProgressState().successPercent)
        val state = ProgressState()
            .withAnswer("a", correct = true, firstTry = true)
            .withAnswer("b", correct = false, firstTry = true)
        assertEquals(50, state.successPercent)
    }
}
