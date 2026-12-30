package com.flexina.rustlearn.progress

data class ProgressState(
    val solvedExercises: Set<String> = emptySet(),
    val readLessons: Set<String> = emptySet(),
    /** Exercices ratés, à refaire dans une prochaine session de révision. */
    val toReview: Set<String> = emptySet(),
    val attempts: Int = 0,
    val correctAnswers: Int = 0,
    val streak: Int = 0,
    val lastActiveDay: Long = NEVER,
    val projectsUnlocked: Boolean = false,
) {
    val successPercent: Int? get() = if (attempts == 0) null else correctAnswers * 100 / attempts

    /** La série reste affichée jusqu'à la fin du lendemain de la dernière activité. */
    fun streakOn(today: Long): Int =
        if (lastActiveDay != NEVER && today - lastActiveDay <= 1) streak else 0

    fun activeOn(today: Long): ProgressState = when (lastActiveDay) {
        today -> this
        today - 1 -> copy(streak = streak + 1, lastActiveDay = today)
        else -> copy(streak = 1, lastActiveDay = today)
    }

    fun withLessonRead(id: String): ProgressState = copy(readLessons = readLessons + id)

    /**
     * @param firstTry faux si la correction a déjà été montrée : l'exercice est alors réussi,
     * mais reste à réviser.
     */
    fun withAnswer(id: String, correct: Boolean, firstTry: Boolean): ProgressState = copy(
        attempts = attempts + 1,
        correctAnswers = if (correct) correctAnswers + 1 else correctAnswers,
        solvedExercises = if (correct) solvedExercises + id else solvedExercises,
        toReview = when {
            !correct -> toReview + id
            firstTry -> toReview - id
            else -> toReview
        },
    )

    fun withReview(id: String): ProgressState = copy(toReview = toReview + id)

    companion object {
        const val NEVER = Long.MIN_VALUE
    }
}
