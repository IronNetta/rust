package com.flexina.rustlearn.progress

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(name = "rustlearn-progress")

data class ProgressState(
    val solvedExercises: Set<String> = emptySet(),
    val readLessons: Set<String> = emptySet(),
    val correctAnswers: Int = 0,
    val loaded: Boolean = false,
)

class ProgressStore(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.Default)

    private val _state = MutableStateFlow(ProgressState())
    val state: StateFlow<ProgressState> = _state.asStateFlow()

    private val solvedKey = stringSetPreferencesKey("solved_exercises")
    private val lessonsKey = stringSetPreferencesKey("read_lessons")
    private val correctKey = intPreferencesKey("correct_answers")

    fun load() {
        scope.launch {
            val prefs = readAll()
            _state.value = ProgressState(
                solvedExercises = prefs[solvedKey].orEmpty(),
                readLessons = prefs[lessonsKey].orEmpty(),
                correctAnswers = prefs[correctKey] ?: 0,
                loaded = true,
            )
        }
    }

    private suspend fun readAll() = context.dataStore.data.first()

    fun solveExercise(id: String) {
        scope.launch {
            context.dataStore.edit { prefs ->
                prefs[solvedKey] = prefs[solvedKey].orEmpty() + id
            }
            refresh()
        }
    }

    fun readLesson(id: String) {
        scope.launch {
            context.dataStore.edit { prefs ->
                prefs[lessonsKey] = prefs[lessonsKey].orEmpty() + id
            }
            refresh()
        }
    }

    fun recordCorrect() {
        scope.launch {
            context.dataStore.edit { prefs ->
                prefs[correctKey] = (prefs[correctKey] ?: 0) + 1
            }
            refresh()
        }
    }

    fun reset() {
        scope.launch {
            context.dataStore.edit { prefs ->
                prefs.clear()
            }
            refresh()
        }
    }

    private suspend fun refresh() {
        val prefs = readAll()
        _state.value = ProgressState(
            solvedExercises = prefs[solvedKey].orEmpty(),
            readLessons = prefs[lessonsKey].orEmpty(),
            correctAnswers = prefs[correctKey] ?: 0,
            loaded = true,
        )
    }
}