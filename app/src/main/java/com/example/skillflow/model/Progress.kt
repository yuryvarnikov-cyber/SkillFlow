package com.example.skillflow.model

/** What earlier workouts say about one exercise (and one side of it). */
data class ProgressHint(val lastTime: String, val advice: String)

object Progress {
    /** Marks are stored next to the sets, but they are not results. */
    const val SKIPPED = "SKIPPED"
    const val PAIN = "PAIN"
    fun isMark(unit: String) = unit == SKIPPED || unit == PAIN

    /**
     * [sessions]: results of the completed workouts, the newest first.
     * The top of the range in every set twice in a row means a harder variant,
     * no set at the bottom of the range means an easier one, otherwise add one.
     */
    fun hint(exercise: MainExercise, sessions: List<List<Double>>): ProgressHint? {
        // Recovery exercises have nothing to beat.
        val harder = exercise.harder ?: return null
        val easier = exercise.easier ?: return null
        val history = sessions.filter { it.isNotEmpty() }
        val last = history.firstOrNull() ?: return null
        val unit = if (exercise.unit == ExerciseUnit.SECONDS) "сек" else "повт"
        val min = exercise.targetMin.toInt()
        val max = exercise.targetMax.toInt()

        // Short balance attempts are judged by the best one, other sets by the weakest one.
        fun score(sets: List<Double>) = (if (exercise.bestCounts) sets.max() else sets.min()).toInt()
        fun reachedTop(sets: List<Double>) =
            score(sets) >= max && (exercise.bestCounts || sets.size >= exercise.setsPerSide)

        val lastTime = if (exercise.bestCounts) "лучшая попытка ${last.max().toInt()} $unit"
        else last.joinToString(", ") { it.toInt().toString() } + " $unit"

        val everySet = if (exercise.setsPerSide > 1 && !exercise.bestCounts) " в каждом подходе" else ""
        val advice = when {
            history.size >= 2 && reachedTop(last) && reachedTop(history[1]) -> "Пора усложнить. $harder"
            reachedTop(last) -> "Повтори $max $unit$everySet. Получится снова, и пора усложнять."
            last.max() < min -> "Возьми проще. $easier"
            else -> "Сегодня попробуй ${(score(last) + 1).coerceIn(min, max)} $unit$everySet."
        }
        return ProgressHint(lastTime, advice)
    }
}
