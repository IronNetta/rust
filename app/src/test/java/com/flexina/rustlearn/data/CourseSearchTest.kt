package com.flexina.rustlearn.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CourseSearchTest {

    @Test
    fun ignoresAccentsAndCase() {
        val ids = CourseSearch.search("PROPRIETE").map { it.lesson.id }
        assertTrue("c04-l1" in ids)
        assertEquals(ids, CourseSearch.search("propriété").map { it.lesson.id })
    }

    @Test
    fun requiresEveryWord() {
        assertTrue(CourseSearch.search("mutex").isNotEmpty())
        assertTrue(CourseSearch.search("mutex zzzz").isEmpty())
        assertTrue(CourseSearch.search("   ").isEmpty())
    }
}
