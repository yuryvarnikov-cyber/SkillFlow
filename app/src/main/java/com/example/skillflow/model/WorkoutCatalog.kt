package com.example.skillflow.model

enum class ExerciseUnit { SECONDS, REPS }
enum class SideMode { NONE, BOTH_ALTERNATING }

data class WarmupExercise(
    val id: String,
    val name: String,
    val seconds: Int,
    val hint: String,
    val videoAsset: String? = null
)

data class MainExercise(
    val id: String,
    val name: String,
    val unit: ExerciseUnit,
    val setsPerSide: Int,
    val targetMin: Double,
    val targetMax: Double,
    val restSeconds: Int,
    val sideMode: SideMode = SideMode.NONE,
    val note: String = ""
)

data class WorkoutTemplate(
    val code: String,
    val title: String,
    val subtitle: String,
    val warmup: List<WarmupExercise>,
    val exercises: List<MainExercise>
)

object WorkoutCatalog {
    // Rolling cycle: skipped calendar days do not advance this queue.
    val cycle = listOf("A", "B", "C", "LIGHT", "A", "B", "REST")

    private val warmupA = listOf(
        WarmupExercise("step_touch", "Step Touch", 30, "Лёгкие шаги в стороны, постепенно подними пульс."),
        WarmupExercise("shoulder_circles", "Круги плечами", 30, "15 секунд вперёд, 15 назад."),
        WarmupExercise("wrist_circles", "Круги кистями", 30, "Плавно в обе стороны, без боли."),
        WarmupExercise("wrist_rocks", "Переносы на кисти", 30, "На четвереньках мягко переноси плечи вперёд-назад."),
        WarmupExercise("inchworms", "Inchworms", 30, "Ладонями вперёд до планки и обратно."),
        WarmupExercise("scap_pushups", "Scapular Push-ups", 30, "Локти прямые, работают лопатки."),
        WarmupExercise("hip_circles", "Hip Circles", 40, "Большие плавные круги тазом в обе стороны."),
        WarmupExercise("side_reach", "Side to Side Reach", 30, "Активные наклоны в стороны без долгой растяжки.")
    )

    private val warmupB = listOf(
        WarmupExercise("step_touch", "Step Touch", 30, "Лёгкие шаги в стороны."),
        WarmupExercise("hip_circles", "Hip Circles", 40, "Плавные круги тазом."),
        WarmupExercise("knee_raises", "Alternating Knee Raises", 30, "Поочерёдно поднимай колени, корпус высокий."),
        WarmupExercise("toy_soldiers", "Toy Soldiers", 30, "Махи прямой ногой вперёд без рывков."),
        WarmupExercise("side_swings", "Side Leg Swings", 30, "Контролируемые махи ногой в сторону."),
        WarmupExercise("sumo_squat", "Sumo Squats", 30, "Широкая стойка, колени следуют за носками."),
        WarmupExercise("inchworms", "Inchworms", 30, "До планки и обратно, спокойно."),
        WarmupExercise("wrist_rocks", "Переносы на кисти", 30, "Мягко прогрузи запястья перед спичагом.")
    )

    private val warmupC = listOf(
        WarmupExercise("slow_box", "Slow Box", 30, "Лёгкая работа руками и корпусом."),
        WarmupExercise("shoulder_front", "Круги плечами вперёд", 25, "Постепенно увеличивай амплитуду."),
        WarmupExercise("shoulder_back", "Круги плечами назад", 25, "Контролируй движение лопаток."),
        WarmupExercise("wrist_circles", "Круги кистями", 30, "Плавно в обе стороны."),
        WarmupExercise("wrist_rocks", "Переносы на кисти", 30, "Мягкая загрузка ладоней."),
        WarmupExercise("scap_pushups", "Scapular Push-ups", 30, "Активное выталкивание плеч."),
        WarmupExercise("inchworms", "Inchworms", 30, "Плечи, корпус, задняя линия ног."),
        WarmupExercise("hip_circles", "Hip Circles", 40, "Плавные круги в обе стороны.")
    )

    val A = WorkoutTemplate(
        code = "A",
        title = "One-arm + Planche",
        subtitle = "Техника, баланс и горизонт",
        warmup = warmupA,
        exercises = listOf(
            MainExercise("free_oahs", "Свободная стойка на одной", ExerciseUnit.SECONDS, 3, 0.0, 10.0, 45, SideMode.BOTH_ALTERNATING, "3 максимальные попытки на каждую руку."),
            MainExercise("finger_oahs", "Finger Assisted OAHS", ExerciseUnit.SECONDS, 2, 8.0, 15.0, 45, SideMode.BOTH_ALTERNATING),
            MainExercise("straddle_planche", "Straddle Planche", ExerciseUnit.SECONDS, 4, 6.0, 10.0, 90),
            MainExercise("planche_lean", "Planche Lean", ExerciseUnit.SECONDS, 2, 15.0, 20.0, 60),
            MainExercise("hs_hip_rotation", "Ротация таза", ExerciseUnit.REPS, 2, 4.0, 5.0, 45, SideMode.BOTH_ALTERNATING),
            MainExercise("straddle_leg_raise", "Straddle Leg Raise", ExerciseUnit.REPS, 2, 8.0, 12.0, 45)
        )
    )

    val B = WorkoutTemplate(
        code = "B",
        title = "Press + Compression",
        subtitle = "Спичаг, L/V-sit и активная гибкость",
        warmup = warmupB,
        exercises = listOf(
            MainExercise("press_low_static", "Нижняя фаза спичага", ExerciseUnit.SECONDS, 3, 10.0, 20.0, 60),
            MainExercise("press_jump", "Выход в стойку с прямыми ногами", ExerciseUnit.REPS, 3, 3.0, 5.0, 60),
            MainExercise("negative_press", "Негативный спичаг", ExerciseUnit.REPS, 3, 1.0, 2.0, 75),
            MainExercise("lv_sit", "L-Sit / V-Sit", ExerciseUnit.SECONDS, 3, 10.0, 20.0, 60),
            MainExercise("straddle_compression", "Straddle Compression", ExerciseUnit.REPS, 2, 10.0, 15.0, 45)
        )
    )

    val C = WorkoutTemplate(
        code = "C",
        title = "OAHS Control + Strength",
        subtitle = "Контроль одной руки, HSPU и пружинные блоки",
        warmup = warmupC,
        exercises = listOf(
            MainExercise("finger_oahs", "Finger OAHS", ExerciseUnit.SECONDS, 2, 8.0, 15.0, 45, SideMode.BOTH_ALTERNATING),
            MainExercise("controlled_release", "Controlled Release", ExerciseUnit.REPS, 3, 1.0, 1.0, 45, SideMode.BOTH_ALTERNATING, "Смещение → отпускание 1–3 сек → контролируемый возврат."),
            MainExercise("hs_hip_rotation", "Ротация таза", ExerciseUnit.REPS, 2, 5.0, 5.0, 45, SideMode.BOTH_ALTERNATING),
            MainExercise("hspu", "HSPU", ExerciseUnit.REPS, 3, 3.0, 5.0, 90),
            MainExercise("spring_blocks", "Стойка на пружинных блоках", ExerciseUnit.SECONDS, 5, 5.0, 10.0, 60, note = "Пока только две руки. Без переносов веса."),
            MainExercise("active_straddle", "Active Straddle", ExerciseUnit.REPS, 2, 8.0, 8.0, 45, SideMode.BOTH_ALTERNATING)
        )
    )

    val LIGHT = WorkoutTemplate(
        code = "LIGHT",
        title = "Лёгкий день",
        subtitle = "Восстановление и подвижность",
        warmup = warmupB.take(5),
        exercises = listOf(
            MainExercise("easy_compression", "Лёгкая Compression", ExerciseUnit.REPS, 2, 8.0, 10.0, 30),
            MainExercise("mobility", "Мобильность", ExerciseUnit.SECONDS, 3, 30.0, 30.0, 15)
        )
    )

    fun byCode(code: String): WorkoutTemplate? = when (code) {
        "A" -> A
        "B" -> B
        "C" -> C
        "LIGHT" -> LIGHT
        else -> null
    }
}
