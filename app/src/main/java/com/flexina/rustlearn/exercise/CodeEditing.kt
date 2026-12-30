package com.flexina.rustlearn.exercise

object CodeEditing {

    const val INDENT = "    "

    data class Edit(val text: String, val cursor: Int)

    /**
     * À appeler après une frappe : si l'utilisateur vient de taper un retour à la ligne,
     * reprend l'indentation de la ligne précédente (un cran de plus après une accolade ouvrante).
     */
    fun autoIndent(before: String, after: String, cursor: Int): Edit {
        val typedNewline = after.length == before.length + 1 &&
            cursor in 1..after.length &&
            after[cursor - 1] == '\n' &&
            after.removeRange(cursor - 1, cursor) == before
        if (!typedNewline) return Edit(after, cursor)

        val previousLine = after.substring(0, cursor - 1).substringAfterLast('\n')
        val base = previousLine.takeWhile { it == ' ' }
        val indent = if (previousLine.trimEnd().endsWith('{')) base + INDENT else base
        return Edit(after.substring(0, cursor) + indent + after.substring(cursor), cursor + indent.length)
    }

    fun insert(text: String, selectionStart: Int, selectionEnd: Int, inserted: String): Edit =
        Edit(text.replaceRange(selectionStart, selectionEnd, inserted), selectionStart + inserted.length)
}
