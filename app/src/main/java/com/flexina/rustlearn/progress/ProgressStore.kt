package com.flexina.rustlearn.progress

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

private val Context.dataStore by preferencesDataStore(name = "rustlearn-progress")

class ProgressStore(context: Context) {

    private val dataStore = context.applicationContext.dataStore
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val solvedKey = stringSetPreferencesKey("solved_exercises")
    private val lessonsKey = stringSetPreferencesKey("read_lessons")
    private val reviewKey = stringSetPreferencesKey("to_review")
    private val attemptsKey = intPreferencesKey("attempts")
    private val correctKey = intPreferencesKey("correct_answers")
    private val streakKey = intPreferencesKey("streak")
    private val lastDayKey = longPreferencesKey("last_active_day")
    /** Aperçu des projets avant la fin du cours : lu ici, jamais écrit par l'app. */
    private val projectsUnlockedKey = booleanPreferencesKey("projects_unlocked")
    private val draftKey = stringPreferencesKey("playground_draft")

    val state: StateFlow<ProgressState> = dataStore.data
        .map { it.toState() }
        .stateIn(scope, SharingStarted.Eagerly, ProgressState())

    fun readLesson(id: String) = update { it.withLessonRead(id).activeOn(today()) }

    fun answer(id: String, correct: Boolean, firstTry: Boolean) =
        update { it.withAnswer(id, correct, firstTry).activeOn(today()) }

    fun markForReview(id: String) = update { it.withReview(id) }

    fun reset() = update { ProgressState() }

    suspend fun playgroundDraft(): String? = dataStore.data.first()[draftKey]

    fun savePlaygroundDraft(code: String) {
        scope.launch { dataStore.edit { it[draftKey] = code } }
    }

    private fun today(): Long = LocalDate.now().toEpochDay()

    private fun update(transform: (ProgressState) -> ProgressState) {
        scope.launch { dataStore.edit { prefs -> prefs.write(transform(prefs.toState())) } }
    }

    private fun Preferences.toState() = ProgressState(
        solvedExercises = this[solvedKey].orEmpty(),
        readLessons = this[lessonsKey].orEmpty(),
        toReview = this[reviewKey].orEmpty(),
        attempts = this[attemptsKey] ?: 0,
        correctAnswers = this[correctKey] ?: 0,
        streak = this[streakKey] ?: 0,
        lastActiveDay = this[lastDayKey] ?: ProgressState.NEVER,
        projectsUnlocked = this[projectsUnlockedKey] ?: false,
    )

    private fun MutablePreferences.write(state: ProgressState) {
        this[solvedKey] = state.solvedExercises
        this[lessonsKey] = state.readLessons
        this[reviewKey] = state.toReview
        this[attemptsKey] = state.attempts
        this[correctKey] = state.correctAnswers
        this[streakKey] = state.streak
        this[lastDayKey] = state.lastActiveDay
    }
}
