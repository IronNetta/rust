package com.flexina.rustlearn.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flexina.rustlearn.net.Playground
import com.flexina.rustlearn.net.RunResult
import com.flexina.rustlearn.progress.ProgressStore
import com.flexina.rustlearn.ui.theme.RustOrange
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val STARTER = """fn main() {
    let noms = ["Ada", "Grace", "Alan"];
    for nom in noms {
        println!("Bonjour, {nom} !");
    }
}
"""

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaygroundScreen(progress: ProgressStore, initialCode: String?, onBack: () -> Unit) {
    // Vide tant que le brouillon n'est pas chargé, pour ne pas l'écraser.
    var code by rememberSaveable { mutableStateOf(initialCode) }
    LaunchedEffect(Unit) {
        if (code == null) code = progress.playgroundDraft() ?: STARTER
    }
    // Un exemple ouvert depuis une leçon ne remplace pas le brouillon tant qu'il n'est pas modifié.
    LaunchedEffect(code) {
        val current = code
        if (current != null && current != initialCode) {
            delay(500)
            progress.savePlaygroundDraft(current)
        }
    }
    var result by remember { mutableStateOf<RunResult?>(null) }
    var running by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text("Playground", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
        bottomBar = {
            Button(
                onClick = {
                    running = true
                    scope.launch {
                        result = Playground.run(code.orEmpty())
                        running = false
                    }
                },
                enabled = !running && code != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                Text(if (running) "Compilation en cours…" else "Compiler et exécuter")
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                "Vrai code Rust, compilé par le Rust Playground officiel. Nécessite internet.",
                style = MaterialTheme.typography.bodyMedium,
                color = RustOrange,
            )
            Spacer(Modifier.height(10.dp))
            code?.let { current -> CodeInput(value = current, onChange = { code = it }) }
            result?.let { RunResultView(it, expected = null, passed = null) }
        }
    }
}