package com.flexina.rustlearn.exercise

import com.flexina.rustlearn.data.Exercise

fun Exercise.typeLabel(): String = when (this) {
    is Exercise.Choice -> "QCM"
    is Exercise.FillBlanks -> "Trous à remplir"
    is Exercise.OrderLines -> "Remettre en ordre"
    is Exercise.Predict -> "Prédire la sortie"
    is Exercise.WriteCode -> "Code · playground"
}

object ExerciseEngine {

    fun normalizeCode(s: String): String =
        s.trim()
            .replace(Regex("[ \t]+"), " ")
            .trimEnd(';')
            .trim()

    fun normalizeOutput(s: String): String =
        s.replace("\r\n", "\n")
            .split("\n")
            .joinToString("\n") { it.trimEnd() }
            .trim()
            .trimEnd('\n')

    fun checkChoice(ex: Exercise.Choice, selected: Int): Boolean = selected == ex.correct

    fun checkFillBlanks(ex: Exercise.FillBlanks, inputs: List<String>): List<Boolean> =
        ex.answers.indices.map { i ->
            val given = inputs.getOrNull(i).orEmpty()
            ex.answers[i].any { normalizeCode(it) == normalizeCode(given) }
        }

    fun checkOrderLines(ex: Exercise.OrderLines, given: List<String>): Boolean =
        given.size == ex.lines.size &&
            given.indices.all { normalizeCode(given[it]) == normalizeCode(ex.lines[it]) }

    fun checkPredict(ex: Exercise.Predict, given: String): Boolean =
        normalizeOutput(given) == normalizeOutput(ex.expected)

    fun stdoutMatches(expected: String?, actual: String): Boolean {
        if (expected == null) return true
        return normalizeOutput(actual) == normalizeOutput(expected)
    }
}