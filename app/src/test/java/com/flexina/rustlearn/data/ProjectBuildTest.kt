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
 * (il faut cargo, curl et le port 3000 libre). RUSTLEARN_PROJECTS=p3 ne vérifie que le projet p3 ;
 * les précédents, dont il peut reprendre le code, sont alors seulement écrits sur le disque.
 */
class ProjectBuildTest {

    private var server: Process? = null

    @Test
    fun everyStepWorks() {
        val wanted = System.getenv("RUSTLEARN_PROJECTS")
        assumeTrue(wanted != null)
        assertTrue("le port 3000 doit être libre", !portOpen())
        // Un seul dossier : certains projets prolongent ou utilisent les précédents.
        val root = File.createTempFile("projets", "").apply { delete(); mkdirs() }
        try {
            for (project in Course.projects) {
                val verified = wanted == "1" || wanted == project.id
                follow(project, root, verified)
                keepOnlyExecutables(root)
                if (wanted == project.id) break
            }
        } finally {
            stopServer()
            root.deleteRecursively()
        }
    }

    private fun follow(project: Chapter, root: File, verified: Boolean) {
        var dir = root
        project.lessons.forEach { step ->
            step.blocks.forEach { block ->
                val where = "${step.id} (${step.title})"
                when {
                    block is Block.FileEdit -> edit(where, File(dir, block.path), block)
                    block !is Block.Shell || block.kind == ShellKind.Install -> Unit
                    // Le programme est compilé, mais aucune fenêtre ne s'ouvre pendant les tests.
                    block.kind == ShellKind.Window -> if (verified) run(where, dir, Block.Shell("cargo build"))
                    block.kind == ShellKind.Server -> if (verified) startServer(where, dir, block.command)
                    verified || setsUp(block.command) -> dir = run(where, dir, block)
                }
            }
            stopServer()
            if (verified) println("ok ${step.id} ${step.title}")
        }
    }

    /** Commandes sans lesquelles le code écrit ne correspondrait pas à celui de l'élève. */
    private fun setsUp(command: String) =
        command.lines().all { line -> listOf("cargo new", "cargo add", "cargo build --release", "cd ").any(line::startsWith) }

    /** Les compilations d'un projet terminé pèsent des centaines de Mo ; son programme peut resservir. */
    private fun keepOnlyExecutables(root: File) {
        root.listFiles().orEmpty().map { File(it, "target") }.forEach { target ->
            File(target, "debug").deleteRecursively()
            File(target, "release").listFiles().orEmpty().filter { it.isDirectory }.forEach { it.deleteRecursively() }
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
        val setup = command.lines().dropLast(1).joinToString("") { "$it\n" }
        val process = ProcessBuilder("sh", "-c", setup + "exec env " + command.lines().last())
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
