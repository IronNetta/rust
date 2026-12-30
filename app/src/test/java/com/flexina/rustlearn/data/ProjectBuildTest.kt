package com.flexina.rustlearn.data

import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File
import java.net.Socket
import java.util.concurrent.TimeUnit

/**
 * Suit chaque projet comme un élève : mêmes fichiers, mêmes commandes, sorties comparées.
 * Télécharge et compile des dépendances, donc lancé seulement avec RUSTLEARN_PROJECTS=1
 * (il faut cargo, curl et le port 3000 libre).
 */
class ProjectBuildTest {

    private var server: Process? = null

    @Test
    fun everyStepWorks() {
        assumeTrue(System.getenv("RUSTLEARN_PROJECTS") == "1")
        assertTrue("le port 3000 doit être libre", !portOpen())
        Course.projects.forEach { project ->
            val root = File.createTempFile("projet", "").apply { delete(); mkdirs() }
            try {
                follow(project, root)
            } finally {
                stopServer()
                root.deleteRecursively()
            }
        }
    }

    private fun follow(project: Chapter, root: File) {
        var dir = root
        project.lessons.forEach { step ->
            step.blocks.forEach { block ->
                val where = "${step.id} (${step.title})"
                when (block) {
                    is Block.FileEdit -> edit(where, File(dir, block.path), block)
                    is Block.Shell -> when (block.kind) {
                        ShellKind.Run -> dir = run(where, dir, block)
                        ShellKind.Server -> startServer(where, dir, block.command)
                        ShellKind.Install -> Unit
                    }
                    else -> Unit
                }
            }
            stopServer()
            println("ok ${step.id} ${step.title}")
        }
    }

    private fun edit(where: String, file: File, edit: Block.FileEdit) {
        file.parentFile?.mkdirs()
        when (val action = edit.action) {
            FileAction.Write -> file.writeText(edit.text + "\n")
            FileAction.Append -> file.appendText("\n" + edit.text + "\n")
            is FileAction.Replace -> {
                val before = file.readText()
                assertTrue("$where : passage introuvable ou ambigu dans ${edit.path}", before.split(action.old).size == 2)
                file.writeText(before.replace(action.old, edit.text))
            }
        }
    }

    private fun run(where: String, dir: File, shell: Block.Shell): File {
        // La version optimisée ne réutilise rien de la précédente : on libère la place.
        if ("--release" in shell.command) File(dir, "target/debug").deleteRecursively()
        val cwd = File.createTempFile("cwd", "")
        val process = ProcessBuilder("sh", "-c", (if (shell.output == null) "set -e\n" else "") + shell.command + "\npwd > '${cwd.path}'")
            .directory(dir).lean().redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader().readText()
        val exit = process.waitFor()
        assertTrue("$where : avertissement du compilateur\n$output", "warning:" !in output)
        val expected = shell.output
        if (expected != null) {
            val lines = output.lines().map { it.trimEnd() }
            expected.lines().forEach { line ->
                assertTrue("$where : « $line » absent de\n$output", lines.any { line in it })
            }
        } else {
            assertTrue("$where : échec\n$output", exit == 0)
        }
        return File(cwd.readText().trim()).also { cwd.delete() }
    }

    private fun startServer(where: String, dir: File, command: String) {
        stopServer()
        val log = File(dir, "serveur.log")
        // exec, puis cargo qui se remplace par le programme : tuer ce processus arrête bien le serveur.
        val process = ProcessBuilder("sh", "-c", "exec env $command")
            .directory(dir).lean().redirectErrorStream(true).redirectOutput(log).start()
        server = process
        val deadline = System.nanoTime() + TimeUnit.MINUTES.toNanos(5)
        while (!portOpen()) {
            assertTrue("$where : le serveur ne démarre pas\n${log.readText()}", process.isAlive && System.nanoTime() < deadline)
            Thread.sleep(100)
        }
        assertTrue("$where : avertissement\n${log.readText()}", "warning:" !in log.readText())
    }

    /** Compilations bien plus légères sur le disque, sans effet sur le comportement vérifié. */
    private fun ProcessBuilder.lean() = apply {
        environment()["CARGO_PROFILE_DEV_DEBUG"] = "0"
        environment()["CARGO_INCREMENTAL"] = "0"
    }

    private fun stopServer() {
        val process = server ?: return
        process.destroyForcibly().waitFor()
        while (portOpen()) Thread.sleep(50)
        server = null
    }

    private fun portOpen(): Boolean = runCatching { Socket("127.0.0.1", 3000).close() }.isSuccess
}
