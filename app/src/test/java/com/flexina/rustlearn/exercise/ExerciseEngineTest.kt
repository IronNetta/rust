package com.flexina.rustlearn.exercise

import com.flexina.rustlearn.data.Exercise
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseEngineTest {

    private val choice = Exercise.Choice(
        id = "e1", title = "t", prompt = "p", explanation = "x",
        code = null, options = listOf("a", "b", "c"), correct = 1,
    )

    @Test
    fun choicePicksTheRightOption() {
        assertTrue(ExerciseEngine.checkChoice(choice, 1))
        assertFalse(ExerciseEngine.checkChoice(choice, 0))
        assertFalse(ExerciseEngine.checkChoice(choice, 2))
    }

    @Test
    fun blanksAcceptEquivalentSpacingAndTrailingSemicolon() {
        val ex = Exercise.FillBlanks(
            id = "e2", title = "t", prompt = "p", explanation = "x",
            template = "let x ___ = 1;",
            answers = listOf(listOf("mut", "ref mut")),
        )
        assertTrue(ExerciseEngine.checkFillBlanks(ex, listOf("mut")).all { it })
        assertTrue(ExerciseEngine.checkFillBlanks(ex, listOf("  mut ; ")).all { it })
        assertTrue(ExerciseEngine.checkFillBlanks(ex, listOf("ref   mut")).all { it })
    }

    @Test
    fun blanksAreCaseSensitive() {
        val ex = Exercise.FillBlanks(
            id = "e3", title = "t", prompt = "p", explanation = "x",
            template = "let x ___ = 1;",
            answers = listOf(listOf("mut")),
        )
        assertFalse(ExerciseEngine.checkFillBlanks(ex, listOf("Mut")).all { it })
        assertFalse(ExerciseEngine.checkFillBlanks(ex, listOf("")).all { it })
    }

    @Test
    fun blanksReportPerSlot() {
        val ex = Exercise.FillBlanks(
            id = "e4", title = "t", prompt = "p", explanation = "x",
            template = "let ___ x = ___;",
            answers = listOf(listOf("mut"), listOf("1")),
        )
        assertEquals(listOf(true, false), ExerciseEngine.checkFillBlanks(ex, listOf("mut", "2")))
        assertEquals(listOf(true, true), ExerciseEngine.checkFillBlanks(ex, listOf("mut", "1")))
    }

    @Test
    fun orderMatchesOnlyTheExactSequence() {
        val lines = listOf("fn main() {", "    println!(1);", "}")
        val ex = Exercise.OrderLines(
            id = "e5", title = "t", prompt = "p", explanation = "x", lines = lines,
        )
        assertTrue(ExerciseEngine.checkOrderLines(ex, lines))
        assertFalse(ExerciseEngine.checkOrderLines(ex, lines.reversed()))
        assertFalse(ExerciseEngine.checkOrderLines(ex, lines.take(2)))
    }

    @Test
    fun orderAcceptsInterchangeableLinesOnlyWithinTheirGroup() {
        val ex = Exercise.OrderLines(
            id = "e7", title = "t", prompt = "p", explanation = "x",
            lines = listOf("enum R {", "Oui,", "Non,", "}"), interchangeable = listOf(setOf(1, 2)),
        )
        assertTrue(ExerciseEngine.checkOrderLines(ex, listOf("enum R {", "Non,", "Oui,", "}")))
        assertFalse(ExerciseEngine.checkOrderLines(ex, listOf("Oui,", "enum R {", "Non,", "}")))
        assertFalse(ExerciseEngine.checkOrderLines(ex, listOf("enum R {", "Oui,", "Oui,", "}")))
    }

    @Test
    fun predictedOutputIgnoresTrailingBlankLines() {
        val ex = Exercise.Predict(
            id = "e6", title = "t", prompt = "p", explanation = "x",
            code = "fn main() { println!(\"hi\"); }", expected = "hi\n",
        )
        assertTrue(ExerciseEngine.checkPredict(ex, "hi"))
        assertTrue(ExerciseEngine.checkPredict(ex, "hi\n\n"))
        assertTrue(ExerciseEngine.checkPredict(ex, "hi   \n"))
        assertFalse(ExerciseEngine.checkPredict(ex, "Hi"))
        assertFalse(ExerciseEngine.checkPredict(ex, "hi there"))
    }

    @Test
    fun stdoutMatchingIsOptionalAndExact() {
        assertTrue(ExerciseEngine.stdoutMatches(null, "anything"))
        assertTrue(ExerciseEngine.stdoutMatches("ok\n", "ok"))
        assertFalse(ExerciseEngine.stdoutMatches("ok", "nope"))
    }

    @Test
    fun typeLabelsCoverEveryExerciseKind() {
        assertEquals("QCM", choice.typeLabel())
        val blanks = Exercise.FillBlanks("x", "t", "p", "x", "", emptyList())
        val order = Exercise.OrderLines("x", "t", "p", "x", emptyList())
        val predict = Exercise.Predict("x", "t", "p", "x", "", "")
        val write = Exercise.WriteCode("x", "t", "p", "x", "", null, null, "")
        assertEquals("Trous à remplir", blanks.typeLabel())
        assertEquals("Remettre en ordre", order.typeLabel())
        assertEquals("Prédire la sortie", predict.typeLabel())
        assertEquals("Code · playground", write.typeLabel())
    }
}