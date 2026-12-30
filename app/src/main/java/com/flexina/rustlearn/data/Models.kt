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

    /** Modification d'un fichier du projet, à faire sur l'ordinateur. */
    data class FileEdit(val path: String, val text: String, val action: FileAction) : Block

    /** Commande à lancer dans le dossier du projet, avec les lignes de sortie qui comptent. */
    data class Shell(
        val command: String,
        val output: String? = null,
        val kind: ShellKind = ShellKind.Run,
    ) : Block
}

sealed interface FileAction {
    /** Crée le fichier ou remplace tout son contenu. */
    data object Write : FileAction
    data object Append : FileAction
    data class Replace(val old: String) : FileAction
}

/** Server : reste actif jusqu'à Ctrl+C. Window : ouvre une fenêtre.
 * Install : modifie la machine, jamais lancée par les tests. */
enum class ShellKind { Run, Server, Window, Install }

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
) {
    /** Le titre est de la forme « 04 · Propriété ». */
    val number: String get() = title.substringBefore(" · ")
    val name: String get() = title.substringAfter(" · ")
}

/** Regroupement de chapitres affiché sur l'accueil. */
data class Part(val title: String, val chapters: List<Chapter>)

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
    val parts: List<Part> = listOf(
        Part("Les bases", listOf(Ch01Basics, Ch02Types, Ch03Flow)),
        Part("Propriété et mémoire", listOf(Ch04Ownership, Ch05Borrowing, Ch06SlicesStrings)),
        Part("Modéliser ses données", listOf(Ch07Structs, Ch08Enums, Ch09PatternMatching)),
        Part("Abstraire", listOf(Ch10GenericsTraits, Ch11Lifetimes, Ch12Collections)),
        Part("Écrire du code solide", listOf(Ch13Errors, Ch14Tests, Ch15Modules)),
        Part("Rust avancé", listOf(Ch16SmartPointers, Ch17Concurrency, Ch18Async, Ch19Unsafe, Ch20Ecosystem)),
    )

    val chapters: List<Chapter> = parts.flatMap { it.chapters }

    /** Projets guidés, présentés comme des chapitres mais débloqués après le cours. */
    val projects: List<Chapter> = listOf(Project01Cli, Project02Api, Project03Web, Project04Desktop)

    private val everything: List<Chapter> = chapters + projects

    val allExercises: List<Exercise> = everything.flatMap { it.exercises }

    fun isProject(chapter: Chapter): Boolean = chapter in projects

    val totalLessons: Int get() = chapters.sumOf { it.lessons.size }
    val totalExercises: Int get() = chapters.sumOf { it.exercises.size }

    fun chapterById(id: String): Chapter? = everything.firstOrNull { it.id == id }

    fun lesson(chapterId: String, lessonId: String): Pair<Chapter, Lesson>? =
        chapterById(chapterId)?.let { ch -> ch.lessons.firstOrNull { it.id == lessonId }?.let { ch to it } }

    fun exerciseById(id: String): Exercise? =
        allExercises.firstOrNull { it.id == id }

    fun chapterAfter(id: String): Chapter? =
        (if (projects.any { it.id == id }) projects else chapters)
            .let { list -> list.getOrNull(list.indexOfFirst { it.id == id } + 1) }

    fun exercise(chapterId: String, exerciseId: String): Pair<Chapter, Exercise>? =
        chapterById(chapterId)?.let { ch -> ch.exercises.firstOrNull { it.id == exerciseId }?.let { ch to it } }
}