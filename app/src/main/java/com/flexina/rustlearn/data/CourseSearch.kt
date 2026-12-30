package com.flexina.rustlearn.data

import java.text.Normalizer

object CourseSearch {

    data class Hit(val chapter: Chapter, val lesson: Lesson)

    private val accents = Regex("\\p{Mn}+")

    private val index: List<Pair<Hit, IndexedText>> by lazy {
        Course.chapters.flatMap { chapter ->
            chapter.lessons.map { lesson ->
                Hit(chapter, lesson) to IndexedText(
                    title = fold(lesson.title),
                    body = fold((listOf(lesson.goal, chapter.title) + lesson.blocks.map(::textOf)).joinToString("\n")),
                )
            }
        }
    }

    private data class IndexedText(val title: String, val body: String)

    /** Leçons contenant tous les mots cherchés, sans tenir compte des accents ; titres d'abord. */
    fun search(query: String): List<Hit> {
        val words = fold(query).split(' ').filter { it.isNotBlank() }
        if (words.isEmpty()) return emptyList()
        return index
            .filter { (_, text) -> words.all { it in text.title || it in text.body } }
            .sortedByDescending { (_, text) -> words.count { it in text.title } }
            .map { (hit, _) -> hit }
    }

    private fun fold(s: String): String =
        Normalizer.normalize(s, Normalizer.Form.NFD).replace(accents, "").lowercase().trim()

    private fun textOf(block: Block): String = when (block) {
        is Block.H2 -> block.text
        is Block.P -> block.text
        is Block.Code -> block.rust
        is Block.Console -> block.text
        is Block.Bullets -> block.items.joinToString("\n")
        is Block.Numbered -> block.items.joinToString("\n")
        is Block.Tip -> block.title + "\n" + block.text
        is Block.Warn -> block.title + "\n" + block.text
        is Block.FileEdit -> block.path + "\n" + block.text
        is Block.Shell -> block.command
        is Block.Terms -> block.rows.joinToString("\n") { (term, definition) -> "$term $definition" }
    }
}
