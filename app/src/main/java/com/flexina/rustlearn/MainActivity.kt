package com.flexina.rustlearn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.flexina.rustlearn.progress.ProgressStore
import com.flexina.rustlearn.ui.App
import com.flexina.rustlearn.ui.theme.RustLearnTheme

class MainActivity : ComponentActivity() {

    private val store by lazy { ProgressStore(applicationContext).also { it.load() } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RustLearnTheme {
                App(store)
            }
        }
    }
}