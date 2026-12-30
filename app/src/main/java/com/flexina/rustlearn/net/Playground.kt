package com.flexina.rustlearn.net

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class RunResult(
    val success: Boolean,
    val stdout: String,
    val stderr: String,
    val transportError: String?,
) {
    /** Sortie d'erreur sans le bavardage de cargo ("Compiling…", "Finished…", "Running…"). */
    val diagnostics: String
        get() = stderr.lines()
            .filterNot { line -> cargoNoise.any { line.trimStart().startsWith(it) } }
            .joinToString("\n")
            .trim('\n')

    val panicked: Boolean get() = !success && "panicked at" in stderr

    private companion object {
        val cargoNoise = listOf("Compiling ", "Finished ", "Running ")
    }
}

object Playground {

    private const val ENDPOINT = "https://play.rust-lang.org/execute"
    private const val EDITION = "2021"

    suspend fun run(code: String): RunResult = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 15_000
                readTimeout = 90_000
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("User-Agent", "RustLearn/1.0")
            }
            val payload = JSONObject()
                .put("channel", "stable")
                .put("mode", "debug")
                .put("tests", false)
                .put("crateType", "bin")
                .put("backtrace", false)
                .put("edition", EDITION)
                .put("code", code)
                .toString()

            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }

            val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()

            if (conn.responseCode !in 200..299) {
                return@withContext RunResult(false, "", "", "HTTP ${conn.responseCode}")
            }

            val json = JSONObject(body)
            RunResult(
                success = json.optBoolean("success", false),
                stdout = json.optString("stdout", ""),
                stderr = json.optString("stderr", ""),
                transportError = null,
            )
        } catch (e: IOException) {
            RunResult(false, "", "", e.message ?: "connexion impossible")
        } catch (e: JSONException) {
            RunResult(false, "", "", "réponse illisible du Playground")
        } finally {
            conn?.disconnect()
        }
    }
}