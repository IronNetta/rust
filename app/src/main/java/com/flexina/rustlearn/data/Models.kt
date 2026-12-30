package com.flexina.rustlearn.data

sealed interface Block {
    data class H2(val text: String) : Block
    data class P(val text: String) : Block
    data class Code(val rust: String, val caption: String? = null) : Block
    data class Console(val text: String, val caption: String? = null) : Block
    data class Bullets(val items: List<String>) : Block
    data class Numbered(val items: List<String>) : Block
    data class Tip(val title: String, val text: String) : Block
    data class Warn(val title: String, val text: String) : Block
    data class Terms(val rows: List<Pair<String, String>>) : Block
}

data class Lesson(
    val id: String,
    val title: String,
    val goal: String,
    val blocks: List<Block>,
    val pdfSection: String?,
)

data class Chapter(
    val id: String,
    val title: String,
    val subtitle: String,
    val pdfSection: String?,
    val lessons: List<Lesson>,
    val exercises: List<Exercise>,
)

sealed interface Exercise {
    val id: String
    val title: String
    val prompt: String
    val explanation: String

    data class Choice(
        override val id: String,
        override val title: String,
        override val prompt: String,
        override val explanation: String,
        val code: String? = null,
        val options: List<String>,
        val correct: Int,
    ) : Exercise

    data class FillBlanks(
        override val id: String,
        override val title: String,
        override val prompt: String,
        override val explanation: String,
        val template: String,
        val answers: List<List<String>>,
    ) : Exercise

    data class OrderLines(
        override val id: String,
        override val title: String,
        override val prompt: String,
        override val explanation: String,
        val lines: List<String>,
        /** Groupes d'indices de lignes dont l'ordre relatif est sans importance. */
        val interchangeable: List<Set<Int>> = emptyList(),
    ) : Exercise

    data class Predict(
        override val id: String,
        override val title: String,
        override val prompt: String,
        override val explanation: String,
        val code: String,
        val expected: String,
    ) : Exercise

    data class WriteCode(
        override val id: String,
        override val title: String,
        override val prompt: String,
        override val explanation: String,
        val starter: String,
        val expectedStdout: String? = null,
        val hint: String? = null,
        val solution: String,
    ) : Exercise
}

object Course {
    val chapters: List<Chapter> = buildList {
        add(Ch01Basics)
        add(Ch02Types)
        add(Ch03Flow)
        add(Ch04Ownership)
        add(Ch05Borrowing)
        add(Ch06SlicesStrings)
        add(Ch07Structs)
        add(Ch08Enums)
        add(Ch09PatternMatching)
        add(Ch10GenericsTraits)
        add(Ch11Lifetimes)
        add(Ch12Collections)
        add(Ch13Errors)
        add(Ch14Tests)
        add(Ch15Modules)
        add(Ch16SmartPointers)
        add(Ch17Concurrency)
        add(Ch18Async)
        add(Ch19Unsafe)
        add(Ch20Ecosystem)
    }

    val totalLessons: Int get() = chapters.sumOf { it.lessons.size }
    val totalExercises: Int get() = chapters.sumOf { it.exercises.size }

    fun chapterById(id: String): Chapter? = chapters.firstOrNull { it.id == id }

    fun lesson(chapterId: String, lessonId: String): Pair<Chapter, Lesson>? =
        chapterById(chapterId)?.let { ch -> ch.lessons.firstOrNull { it.id == lessonId }?.let { ch to it } }

    fun exerciseById(id: String): Exercise? =
        chapters.firstNotNullOfOrNull { ch -> ch.exercises.firstOrNull { it.id == id } }

    fun chapterAfter(id: String): Chapter? =
        chapters.getOrNull(chapters.indexOfFirst { it.id == id } + 1)

    fun exercise(chapterId: String, exerciseId: String): Pair<Chapter, Exercise>? =
        chapterById(chapterId)?.let { ch -> ch.exercises.firstOrNull { it.id == exerciseId }?.let { ch to it } }
}