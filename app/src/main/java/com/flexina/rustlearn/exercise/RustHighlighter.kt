package com.flexina.rustlearn.exercise

enum class TokenKind { Keyword, Type, Text, Number, Comment, Macro, Function, Lifetime, Attribute }

data class Token(val start: Int, val end: Int, val kind: TokenKind)

/** Découpage lexical léger de Rust, tolérant au code incomplet en cours de frappe. */
object RustHighlighter {

    private val keywords = setOf(
        "as", "async", "await", "break", "const", "continue", "crate", "dyn", "else", "enum",
        "extern", "false", "fn", "for", "if", "impl", "in", "let", "loop", "match", "mod", "move",
        "mut", "pub", "ref", "return", "self", "Self", "static", "struct", "super", "trait",
        "true", "type", "unsafe", "use", "where", "while",
    )

    private val primitives = setOf(
        "i8", "i16", "i32", "i64", "i128", "isize", "u8", "u16", "u32", "u64", "u128", "usize",
        "f32", "f64", "bool", "char", "str",
    )

    private val rawString = Regex("""b?r(#*)"""")

    fun tokenize(code: String): List<Token> {
        val out = mutableListOf<Token>()
        var i = 0
        while (i < code.length) {
            val c = code[i]
            val start = i
            val raw = if (c == 'r' || c == 'b') rawString.matchAt(code, i) else null
            when {
                code.startsWith("//", i) -> {
                    i = lineEnd(code, i)
                    out += Token(start, i, TokenKind.Comment)
                }

                code.startsWith("/*", i) -> {
                    i = blockCommentEnd(code, i)
                    out += Token(start, i, TokenKind.Comment)
                }

                c == '#' && (code.startsWith("#[", i) || code.startsWith("#![", i)) -> {
                    val close = code.indexOf(']', i)
                    i = if (close < 0) code.length else close + 1
                    out += Token(start, i, TokenKind.Attribute)
                }

                // Commentaire des extraits shell et TOML du cours.
                c == '#' && (i + 1 == code.length || code[i + 1] == ' ') -> {
                    i = lineEnd(code, i)
                    out += Token(start, i, TokenKind.Comment)
                }

                raw != null -> {
                    val closing = "\"" + raw.groupValues[1]
                    val close = code.indexOf(closing, raw.range.last + 1)
                    i = if (close < 0) code.length else close + closing.length
                    out += Token(start, i, TokenKind.Text)
                }

                c == '"' || code.startsWith("b\"", i) -> {
                    i = stringEnd(code, if (c == 'b') i + 1 else i)
                    out += Token(start, i, TokenKind.Text)
                }

                c == '\'' -> {
                    val end = charLiteralEnd(code, i)
                    if (end != null) {
                        i = end
                        out += Token(start, i, TokenKind.Text)
                    } else {
                        i = wordEnd(code, i + 1)
                        if (i > start + 1) out += Token(start, i, TokenKind.Lifetime)
                    }
                }

                c.isDigit() -> {
                    i = numberEnd(code, i)
                    out += Token(start, i, TokenKind.Number)
                }

                c.isLetter() || c == '_' -> {
                    i = wordEnd(code, i)
                    kindOfWord(code, start, i)?.let { out += Token(start, i, it) }
                }

                else -> i++
            }
        }
        return out
    }

    private fun kindOfWord(code: String, start: Int, end: Int): TokenKind? {
        val word = code.substring(start, end)
        val next = code.getOrNull(end)
        return when {
            word in keywords -> TokenKind.Keyword
            word in primitives -> TokenKind.Type
            next == '!' && code.getOrNull(end + 1) != '=' -> TokenKind.Macro
            word[0].isUpperCase() -> TokenKind.Type
            next == '(' -> TokenKind.Function
            else -> null
        }
    }

    private fun lineEnd(code: String, from: Int): Int =
        code.indexOf('\n', from).let { if (it < 0) code.length else it }

    private fun wordEnd(code: String, from: Int): Int {
        var i = from
        while (i < code.length && (code[i].isLetterOrDigit() || code[i] == '_')) i++
        return i
    }

    /** `1..=4` doit s'arrêter avant les points, `3.14` les traverser. */
    private fun numberEnd(code: String, from: Int): Int {
        val i = wordEnd(code, from)
        val isDecimal = code.getOrNull(i) == '.' && code.getOrNull(i + 1)?.isDigit() == true
        return if (isDecimal) wordEnd(code, i + 1) else i
    }

    private fun stringEnd(code: String, quote: Int): Int {
        var i = quote + 1
        while (i < code.length) {
            when (code[i]) {
                '\\' -> i += 2
                '"' -> return i + 1
                else -> i++
            }
        }
        return code.length
    }

    /** Fin d'un littéral `'x'` ou `'\n'`, ou null s'il s'agit d'une durée de vie. */
    private fun charLiteralEnd(code: String, quote: Int): Int? {
        if (code.getOrNull(quote + 1) == '\\') {
            val close = code.indexOf('\'', quote + 3)
            return if (close in 0 until lineEnd(code, quote)) close + 1 else null
        }
        val width = if (code.getOrNull(quote + 1)?.isHighSurrogate() == true) 2 else 1
        return if (code.getOrNull(quote + 1 + width) == '\'') quote + width + 2 else null
    }

    private fun blockCommentEnd(code: String, from: Int): Int {
        var depth = 0
        var i = from
        while (i < code.length) {
            when {
                code.startsWith("/*", i) -> { depth++; i += 2 }
                code.startsWith("*/", i) -> { depth--; i += 2; if (depth == 0) return i }
                else -> i++
            }
        }
        return code.length
    }
}
