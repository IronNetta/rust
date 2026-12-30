package com.flexina.rustlearn.data

import com.flexina.rustlearn.exercise.ExerciseEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

class CourseTest {

    private val exercises = Course.chapters.flatMap { it.exercises }

    @Test
    fun idsAreUnique() {
        val ids = Course.chapters.flatMap { c -> c.lessons.map { it.id } + c.exercises.map { it.id } }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun exercisesAreWellFormed() {
        exercises.forEach { ex ->
            when (ex) {
                is Exercise.Choice -> assertTrue(ex.id, ex.correct in ex.options.indices)
                is Exercise.FillBlanks ->
                    assertEquals(ex.id, ex.answers.size, ex.template.split("___").size - 1)
                is Exercise.OrderLines -> {
                    assertTrue(ex.id, ExerciseEngine.checkOrderLines(ex, ex.lines))
                    repeat(20) {
                        val shuffled = ExerciseEngine.shuffledLines(ex).map { ex.lines[it] }
                        assertTrue(ex.id, !ExerciseEngine.checkOrderLines(ex, shuffled))
                    }
                }
                is Exercise.Predict, is Exercise.WriteCode -> Unit
            }
        }
    }

    /** Compile et exécute pour de vrai les programmes du cours. Ignoré si rustc est absent. */
    @Test
    fun expectedOutputsMatchRustc() {
        assumeTrue("rustc absent", rustcAvailable())
        val failures = exercises.mapNotNull { ex ->
            val (code, expected) = when (ex) {
                is Exercise.Predict -> ex.code to ex.expected
                is Exercise.WriteCode -> ex.solution to ex.expectedStdout
                else -> return@mapNotNull null
            }
            if ("tokio" in code) return@mapNotNull null
            val output = runRust(code)
            if (ExerciseEngine.stdoutMatches(expected, output)) null else "${ex.id} : attendu <$expected>, obtenu <$output>"
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    /** Les programmes complets des leçons ont un bouton « essayer » : ils doivent compiler. */
    @Test
    fun completeLessonProgramsCompile() {
        assumeTrue("rustc absent", rustcAvailable())
        val failures = Course.chapters.flatMap { it.lessons }.flatMap { lesson ->
            lesson.blocks.filterIsInstance<Block.Code>()
                .filter { "fn main()" in it.rust && "tokio" !in it.rust }
                .mapNotNull { block -> compile(block.rust).second?.let { "${lesson.id} : $it" } }
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    private fun rustcAvailable(): Boolean = try {
        ProcessBuilder("rustc", "--version").start().waitFor() == 0
    } catch (e: IOException) {
        false
    }

    private fun compile(code: String): Pair<File, String?> {
        val dir = File.createTempFile("rustlearn", "").apply { delete(); mkdirs(); deleteOnExit() }
        val source = File(dir, "main.rs").apply { writeText(code) }
        val binary = File(dir, "main")
        val process = ProcessBuilder(
            "rustc", "--edition", "2021", "-A", "warnings", "-o", binary.path, source.path,
        ).redirectErrorStream(true).start()
        val log = process.inputStream.bufferedReader().readText()
        return binary to log.takeIf { process.waitFor() != 0 }
    }

    private fun runRust(code: String): String {
        val (binary, error) = compile(code)
        if (error != null) return "ne compile pas : $error"
        val process = ProcessBuilder(binary.path).start()
        val output = process.inputStream.bufferedReader().readText()
        process.waitFor(10, TimeUnit.SECONDS)
        binary.parentFile?.deleteRecursively()
        return output
    }
}
