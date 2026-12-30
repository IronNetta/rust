package com.flexina.rustlearn.exercise

import com.flexina.rustlearn.data.Block
import com.flexina.rustlearn.data.Course
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RustHighlighterTest {

    private fun tokens(code: String) =
        RustHighlighter.tokenize(code).map { code.substring(it.start, it.end) to it.kind }

    @Test
    fun recognisesTheMainKinds() {
        assertEquals(
            listOf(
                "let" to TokenKind.Keyword,
                "String" to TokenKind.Type,
                "from" to TokenKind.Function,
                "\"a \\\" b\"" to TokenKind.Text,
                "// fin" to TokenKind.Comment,
            ),
            tokens("let s = String::from(\"a \\\" b\"); // fin"),
        )
        assertEquals(listOf("println" to TokenKind.Macro, "\"x\"" to TokenKind.Text), tokens("println!(\"x\")"))
        assertEquals(listOf("#[test]" to TokenKind.Attribute), tokens("#[test]"))
        assertEquals(listOf("r#\"a\"b\"#" to TokenKind.Text), tokens("r#\"a\"b\"#"))
        assertEquals(listOf("/* a /* b */ c */" to TokenKind.Comment), tokens("/* a /* b */ c */ x"))
    }

    @Test
    fun separatesLifetimesFromChars() {
        assertEquals(listOf("'a" to TokenKind.Lifetime, "str" to TokenKind.Type), tokens("&'a str"))
        assertEquals(listOf("'a'" to TokenKind.Text, "'\\n'" to TokenKind.Text), tokens("'a' '\\n'"))
    }

    @Test
    fun rangesAreNotDecimals() {
        assertEquals(listOf("1" to TokenKind.Number, "4" to TokenKind.Number), tokens("1..=4"))
        assertEquals(listOf("3.14" to TokenKind.Number), tokens("3.14"))
        assertEquals(emptyList<Pair<String, TokenKind>>(), tokens("a != b"))
    }

    @Test
    fun survivesEveryPrefixOfTheCourseCode() {
        Course.chapters.flatMap { it.lessons }.flatMap { it.blocks }.filterIsInstance<Block.Code>().forEach { block ->
            for (n in 0..block.rust.length) {
                var last = 0
                RustHighlighter.tokenize(block.rust.take(n)).forEach {
                    assertTrue(it.start >= last && it.end > it.start && it.end <= n)
                    last = it.end
                }
            }
        }
    }
}
