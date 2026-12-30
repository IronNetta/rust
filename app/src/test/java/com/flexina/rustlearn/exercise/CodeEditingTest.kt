package com.flexina.rustlearn.exercise

import org.junit.Assert.assertEquals
import org.junit.Test

class CodeEditingTest {

    @Test
    fun newlineAfterBraceIndentsOneMoreLevel() {
        val edit = CodeEditing.autoIndent("fn main() {", "fn main() {\n", 12)
        assertEquals("fn main() {\n    ", edit.text)
        assertEquals(16, edit.cursor)
    }

    @Test
    fun newlineKeepsTheCurrentIndent() {
        assertEquals("    a;\n    \n}", CodeEditing.autoIndent("    a;\n}", "    a;\n\n}", 7).text)
    }

    @Test
    fun otherEditsAreUntouched() {
        assertEquals("ab", CodeEditing.autoIndent("a", "ab", 2).text)
        assertEquals("a", CodeEditing.autoIndent("a\n", "a", 1).text)
        assertEquals("{\nb\n", CodeEditing.autoIndent("", "{\nb\n", 4).text)
    }

    @Test
    fun insertReplacesTheSelection() {
        assertEquals(CodeEditing.Edit("a&d", 2), CodeEditing.insert("abcd", 1, 3, "&"))
    }
}
