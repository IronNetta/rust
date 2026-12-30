package com.flexina.rustlearn.net

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RunResultTest {

    @Test
    fun cargoNoiseIsHiddenButDiagnosticsKept() {
        val noise = "   Compiling playground v0.0.1 (/playground)\n    Finished `dev` profile in 0.4s\n     Running `target/debug/playground`\n"
        assertEquals("", RunResult(true, "ok", noise, null).diagnostics)
        assertEquals("error[E0384]: x", RunResult(false, "", noise + "error[E0384]: x\n", null).diagnostics)
    }

    @Test
    fun panicIsDistinguishedFromCompileError() {
        assertTrue(RunResult(false, "", "thread 'main' panicked at src/main.rs:2:5", null).panicked)
        assertFalse(RunResult(false, "", "error: expected `;`", null).panicked)
    }
}
