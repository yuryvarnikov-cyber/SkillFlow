package com.example.skillflow.model

enum class ExerciseUnit { SECONDS, REPS }

enum class SideMode { NONE, BOTH_ALTERNATING, RIGHT_ONLY, LEFT_ONLY, BOTH_DIRECTIONS }

data class WarmupExercise(
    val id: String,
    val name: String,
    val seconds: Int,
    val hint: String,
    val videoAsset: String? = null,
    val sideMode: SideMode = SideMode.NONE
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
    val note: String = "",
    val videoAsset: String? = null
)

data class WorkoutTemplate(
    val code: String,
    val title: String,
    val subtitle: String,
    val warmup: List<WarmupExercise>,
    val exercises: List<MainExercise>
)


object WorkoutCatalog {

    // Цикл:
    // A → B → C → D → LIGHT → REST
    // Пропущенный день не двигает очередь
    val cycle = listOf(
        "A",
        "B",
        "C",
        "D",
        "LIGHT",
        "REST"
    )


    // ==========================
    // WARMUPS
    // ==========================


    private val warmupOAHS = listOf(

        WarmupExercise(
            "shoulder_circles",
            "Круги плечами",
            30,
            "15 секунд вперёд, 15 назад."
        ),

        WarmupExercise(
            "wrist_circles",
            "Круги кистями",
            30,
            "Подготовь запястья к стойкам."
        ),

        WarmupExercise(
            "wrist_rocks",
            "Переносы веса на кисти",
            30,
            "Встань на четвереньки, ладони под плечами. С прямыми локтями плавно перенеси плечи немного за ладони и вернись назад. Ладони остаются на полу."
        ),

        WarmupExercise(
            "scap_pushups",
            "Отжимания лопатками",
            30,
            "Руки прямые, работают только лопатки."
        ),

        WarmupExercise(
            "inchworms",
            "Червячок",
            30,
            "Пройди руками до планки и вернись."
        ),

        WarmupExercise(
            "hip_circles",
            "Круги тазом",
            40,
            "Стоя, ладони на поясе: рисуй тазом плавный круг, не скручивая колени. Сначала по часовой стрелке, затем в обратную сторону.",
            sideMode = SideMode.BOTH_DIRECTIONS
        )
    )


    private val warmupPRESS = listOf(

        WarmupExercise(
            "wrist_circles",
            "Круги кистями",
            30,
            "Разогрев запястий."
        ),

        WarmupExercise(
            "wrist_rocks",
            "Переносы веса на кисти",
            30,
            "На четвереньках поставь ладони под плечами. С прямыми локтями мягко переноси вес вперёд на кисти и возвращай назад."
        ),

        WarmupExercise(
            "shoulder_circles",
            "Круги плечами",
            30,
            "Мобильность плеч."
        ),

        WarmupExercise(
            "leg_raise",
            "Подъёмы прямых ног",
            30,
            "Сидя на полу с прямыми ногами врозь, поставь ладони перед собой. Поочерёдно поднимай ноги на небольшую высоту и опускай; считай подъёмы."
        ),

        WarmupExercise(
            "hip_circles",
            "Круги тазом",
            40,
            "Стоя, ладони на поясе: плавно вращай тазом. После сигнала смени направление.",
            sideMode = SideMode.BOTH_DIRECTIONS
        )
    )


    private val warmupHSPU = listOf(

        WarmupExercise(
            "shoulder_front",
            "Круги руками вперёд",
            30,
            "Увеличиваем амплитуду."
        ),

        WarmupExercise(
            "shoulder_back",
            "Круги руками назад",
            30,
            "Контроль лопаток."
        ),

        WarmupExercise(
            "wrist_rocks",
            "Переносы на кисти",
            30,
            "На четвереньках держи ладони на полу и прямые локти. Плавно перенеси плечи за ладони и вернись в исходное положение."
        ),

        WarmupExercise(
            "scap_pushups",
            "Отжимания лопатками",
            30,
            "Активные плечи."
        ),

        WarmupExercise(
            "wall_hold",
            "Стойка у стены",
            30,
            "Лёгкая активация."
        )
    )


    private val warmupStretch = listOf(

        WarmupExercise(
            "front_swings",
            "Махи ногами вперёд",
            30,
            "Контролируемая амплитуда.",
            sideMode = SideMode.BOTH_ALTERNATING
        ),

        WarmupExercise(
            "side_swings",
            "Махи ногами в сторону",
            30,
            "Не разворачивай таз.",
            sideMode = SideMode.BOTH_ALTERNATING
        ),

        WarmupExercise(
            "back_swings",
            "Махи ногами назад",
            30,
            "Работа ягодиц.",
            sideMode = SideMode.BOTH_ALTERNATING
        ),

        WarmupExercise(
            "hip_circles",
            "Круги тазом",
            40,
            "Стоя, рисуй тазом плавные круги. После сигнала смени направление; колени не скручивай.",
            sideMode = SideMode.BOTH_DIRECTIONS
        ),

        WarmupExercise(
            "deep_squat",
            "Глубокий присед",
            45,
            "Поставь стопы чуть шире плеч, опустись в комфортный глубокий присед и удерживай положение. Пятки по возможности на полу, колени направлены в сторону носков; можно держаться за опору."
        ),

        WarmupExercise(
            "frog",
            "Лягушка",
            45,
            "Подготовка приводящих."
        )
    )


    private val warmupLight = listOf(

        WarmupExercise(
            "breathing",
            "Дыхание",
            60,
            "Расслабь тело."
        ),

        WarmupExercise(
            "cat_cow",
            "Кошка-корова",
            40,
            "Мягкая работа позвоночника."
        ),

        WarmupExercise(
            "standing_hip_circles_light",
            "Круги тазом стоя",
            60,
            "Встань, при необходимости держись за опору. Медленно веди таз по небольшому кругу 30 секунд в одну сторону и 30 секунд в другую. Стопы остаются на полу; двигайся без боли в коленях."
        )
    )
     // ==========================
    // A — OAHS
    // ==========================

    val A = WorkoutTemplate(
        code = "A",
        title = "OAHS",
        subtitle = "Стойка на одной + горизонт",
        warmup = warmupOAHS,

        exercises = listOf(

            MainExercise(
                "free_oahs_right",
                "Свободная стойка на правой",
                ExerciseUnit.SECONDS,
                2,
                0.0,
                10.0,
                45,
                SideMode.RIGHT_ONLY,
                "Попытки на правой руке; сохраняй активное плечо.",
                "free_oahs_loop.mp4"
            ),

            MainExercise(
                "wall_weight_shift_left",
                "Перенос веса на левую у стены",
                ExerciseUnit.SECONDS,
                2,
                10.0,
                20.0,
                60,
                SideMode.LEFT_ONLY,
                "В стойке лицом к стене обе стопы опираются о стену. Держи левую руку прямой, плавно переноси на неё часть веса, разгружая правую ладонь, затем возвращайся на две руки. Работай в контролируемой амплитуде; не отпускай правую руку полностью, если теряешь устойчивость."
            ),

            MainExercise(
                "advanced_tuck_planche",
                "Advanced Tuck Planche",
                ExerciseUnit.SECONDS,
                3,
                3.0,
                6.0,
                90,
                SideMode.NONE,
                "Упор на прямых руках: плечи подай вперёд за кисти, колени согни и отведи немного от груди, спину держи почти параллельно полу. Держи положение без касания стопами пола; заканчивай подход, когда теряешь контроль или сгибаешь локти."
            ),

            MainExercise(
                "finger_oahs_right",
                "Стойка на правой с опорой пальцами",
                ExerciseUnit.SECONDS,
                2,
                8.0,
                15.0,
                45,
                SideMode.RIGHT_ONLY,
                "Минимальная помощь пальцами левой руки.",
                "finger_oahs_loop.mp4"
            ),

            MainExercise(
                "wall_finger_oahs_left",
                "Левая у стены с опорой пальцами",
                ExerciseUnit.SECONDS,
                2,
                5.0,
                10.0,
                60,
                SideMode.LEFT_ONLY,
                "Встань лицом к стене, стопы слегка касаются стены. Перенеси вес на прямую левую руку, правой помогай пальцами на полу. Держи корпус собранным; стену и пальцы используй для баланса. Считай только время устойчивого положения, прекращай при потере контроля."
            ),

            MainExercise(
                "planche_lean",
                "Planche Lean",
                ExerciseUnit.SECONDS,
                2,
                15.0,
                25.0,
                60,
                SideMode.NONE,
                "Подготовка к планше."
            ),

            MainExercise(
                "straddle_leg_raise",
                "Подъёмы ног в стреддле",
                ExerciseUnit.REPS,
                2,
                8.0,
                12.0,
                45,
                SideMode.NONE,
                "Сидя на полу с прямыми ногами врозь, поставь ладони перед собой. Поочерёдно поднимай ноги на небольшую высоту и опускай; считай подъёмы."
            )
        )
    )



    // ==========================
    // B — PRESS
    // ==========================

    val B = WorkoutTemplate(
        code = "B",
        title = "PRESS",
        subtitle = "Спичаг + компрессия",
        warmup = warmupPRESS,

        exercises = listOf(

            MainExercise(
                "press_low_static",
                "Нижняя позиция спичага",
                ExerciseUnit.SECONDS,
                3,
                10.0,
                20.0,
                60,
                note = "Контроль плеч и таза."
            ),

            MainExercise(
                "press_lean",
                "Подъём таза и ног в упоре сидя",
                ExerciseUnit.REPS,
                3,
                3.0,
                5.0,
                60,
                note = "Сядь, разведи ноги на комфортную ширину и поставь ладони на пол. На прямых руках приподними таз и ноги перед собой настолько, насколько можешь, затем плавно опустись. Один подъём с возвращением на пол — одно повторение. Доступной небольшой высоты достаточно; не добирай повторения рывком. Если появляется боль сзади бедра, прекрати упражнение."
            ),

            MainExercise(
                "negative_press",
                "Частичный негативный спичаг",
                ExerciseUnit.REPS,
                3,
                1.0,
                2.0,
                75,
                note = "Из стойки медленно опускай ноги в стреддле только до точки, где сохраняешь контроль. Не обязательно доходить до пола."
            ),

            MainExercise(
                "v_sit",
                "V-Sit",
                ExerciseUnit.SECONDS,
                3,
                5.0,
                10.0,
                60,
                note = "Сложный элемент — выполняй до L-Sit, пока свежий. Таз подкручен."
            ),

            MainExercise(
                "l_sit",
                "Удержание L-угла",
                ExerciseUnit.SECONDS,
                2,
                10.0,
                20.0,
                60,
                note = "Держи руки прямыми и ноги поднятыми. Не продолжай удержание, если теряешь положение."
            ),

            MainExercise(
                "l_sit_shrugs",
                "Шраги в L-угле",
                ExerciseUnit.REPS,
                1,
                5.0,
                8.0,
                60,
                note = "В L-угле на прямых руках плавно опускай и поднимай плечи, двигая лопатками. Локти не сгибай, ноги держи поднятыми, корпус не раскачивай. Считай только контролируемые повторения; если положение теряется, закончи подход."
            ),

            MainExercise(
                "compression",
                "Компрессия",
                ExerciseUnit.REPS,
                3,
                10.0,
                15.0,
                45,
                note = "Подъём ног за счёт таза."
            )
        )
    )
        // ==========================
    // C — HSPU
    // ==========================

    val C = WorkoutTemplate(
        code = "C",
        title = "HSPU",
        subtitle = "Сила стойки",
        warmup = warmupHSPU,

        exercises = listOf(

            MainExercise(
                "wall_handstand",
                "Стойка у стены",
                ExerciseUnit.SECONDS,
                1,
                20.0,
                30.0,
                60,
                note = "Один подготовительный подход: ровная линия и активные плечи. Остановись до усталости, чтобы сохранить силы для HSPU."
            ),

            MainExercise(
                "hspu",
                "HSPU — отжимания в стойке",
                ExerciseUnit.REPS,
                3,
                1.0,
                3.0,
                120,
                note = "Главная силовая работа дня. Выбери амплитуду, в которой контролируешь опускание и подъём; не гонись за повторениями ценой формы."
            ),

            MainExercise(
                "controlled_release",
                "Контролируемый отпуск",
                ExerciseUnit.REPS,
                2,
                1.0,
                3.0,
                75,
                SideMode.BOTH_ALTERNATING,
                "Перенеси вес на рабочую руку, на мгновение разгрузи вторую и верни её. Для левой стороны оставляй пальцы второй руки на полу, если полный отпуск не получается. Считай только контролируемые попытки; ноль допустим."
            ),

            MainExercise(
                "spring_blocks",
                "Стойка на пружинных блоках",
                ExerciseUnit.SECONDS,
                2,
                3.0,
                6.0,
                75,
                note = "Две руки, короткие попытки на баланс. Если плечи устали, заканчивай попытку при потере линии."
            ),

            MainExercise(
                "active_straddle",
                "Активный стреддл",
                ExerciseUnit.SECONDS,
                2,
                10.0,
                15.0,
                45,
                note = "В стойке на двух руках разведи ноги в стреддл и удерживай их положение собственными мышцами. Не переносись на одну руку; остановись, когда теряется линия плеч."
            )
        )
    )



    // ==========================
    // D — STRETCH
    // ==========================

    val D = WorkoutTemplate(
        code = "D",
        title = "STRETCH",
        subtitle = "Шпагаты + активная гибкость",
        warmup = warmupStretch,

        exercises = listOf(

            MainExercise(
                "leg_hold_front",
                "Удержание ноги вперёд",
                ExerciseUnit.SECONDS,
                1,
                40.0,
                40.0,
                30,
                SideMode.BOTH_ALTERNATING,
                "Правая и левая сторона."
            ),

            MainExercise(
                "leg_hold_side",
                "Удержание ноги в сторону",
                ExerciseUnit.SECONDS,
                1,
                40.0,
                40.0,
                30,
                SideMode.BOTH_ALTERNATING,
                "Контроль таза."
            ),

            MainExercise(
                "leg_hold_back",
                "Удержание ноги назад",
                ExerciseUnit.SECONDS,
                1,
                40.0,
                40.0,
                30,
                SideMode.BOTH_ALTERNATING,
                "Работа ягодичных."
            ),

            MainExercise(
                "front_lunge",
                "Выпад с раскрытием таза",
                ExerciseUnit.SECONDS,
                2,
                45.0,
                45.0,
                45,
                SideMode.BOTH_ALTERNATING
            ),

            MainExercise(
                "frog_stretch",
                "Лягушка",
                ExerciseUnit.SECONDS,
                3,
                40.0,
                60.0,
                60,
                note = "Поперечный шпагат."
            ),

            MainExercise(
                "half_split",
                "Полушпагат",
                ExerciseUnit.SECONDS,
                2,
                45.0,
                60.0,
                60,
                SideMode.BOTH_ALTERNATING
            ),

            MainExercise(
                "front_split",
                "Продольный шпагат",
                ExerciseUnit.SECONDS,
                1,
                60.0,
                90.0,
                90,
                SideMode.BOTH_ALTERNATING,
                "Правая и левая сторона."
            ),

            MainExercise(
                "middle_split",
                "Поперечный шпагат",
                ExerciseUnit.SECONDS,
                1,
                60.0,
                90.0,
                90,
                note = "Без боли, контролируемое углубление."
            ),

            MainExercise(
                "active_split",
                "Подъём ноги в стреддле — удержание",
                ExerciseUnit.SECONDS,
                2,
                10.0,
                15.0,
                45,
                SideMode.BOTH_ALTERNATING,
                note = "Сядь на пол, разведи прямые ноги на комфортную ширину, ладони перед собой для опоры. Приподними пятку указанной ноги на пару сантиметров и удерживай; следующую ногу покажет приложение. Полный поперечный шпагат не нужен. В отличие от подъёмов в стреддле здесь считаются секунды удержания, а не повторения."
            )
        )
    )



    // ==========================
    // LIGHT — восстановление
    // ==========================

    val LIGHT = WorkoutTemplate(
        code = "LIGHT",
        title = "LIGHT",
        subtitle = "Восстановление и мобильность",
        warmup = warmupLight,

        exercises = listOf(

            MainExercise(
                "wrist_mobility",
                "Мягкие переносы веса на кисти",
                ExerciseUnit.SECONDS,
                2,
                30.0,
                40.0,
                20,
                note = "Встань на четвереньки, ладони под плечами, пальцы вперёд. С прямыми локтями плавно перенеси плечи немного вперёд за ладони и вернись. Держи ладони на полу; двигайся в комфортной амплитуде."
            ),

            MainExercise(
                "shoulder_mobility",
                "Подъёмы рук над головой",
                ExerciseUnit.SECONDS,
                2,
                40.0,
                60.0,
                30,
                note = "Встань ровно, руки перед собой. Медленно подними прямые руки над головой, затем опусти. Рёбра не выпячивай, поясницу не прогибай; работай в доступной амплитуде."
            ),

            MainExercise(
                "side_lying_leg_raise",
                "Подъём прямой ноги лёжа на боку",
                ExerciseUnit.SECONDS,
                2,
                30.0,
                40.0,
                30,
                SideMode.BOTH_ALTERNATING,
                "Ляг на бок, нижнюю ногу удобно расположи, верхнюю держи прямой. Плавно поднимай верхнюю ногу на небольшую высоту и опускай, не заваливая таз назад. Работа идёт на указанной стороне; считай время движения. Если возникает боль, остановись."
            ),

            MainExercise(
                "supine_knee_hug",
                "Подтягивание бедра лёжа",
                ExerciseUnit.SECONDS,
                2,
                30.0,
                45.0,
                30,
                SideMode.BOTH_ALTERNATING,
                "Ляг на спину, другую ногу оставь согнутой со стопой на полу. Обхвати бедро рабочей ноги сзади и мягко подтяни его к животу до комфортного натяжения в ягодице. Не тяни за колено и не прижимай его силой; если колену неприятно, уменьши амплитуду."
            ),

            MainExercise(
                "deep_squat_hold",
                "Глубокий присед",
                ExerciseUnit.SECONDS,
                2,
                60.0,
                60.0,
                30
            ),

            MainExercise(
                "breathing",
                "Спокойное дыхание лёжа",
                ExerciseUnit.SECONDS,
                1,
                180.0,
                180.0,
                0,
                note = "Ляг на спину, согни колени и поставь стопы на пол. Расслабь плечи и челюсть. Три минуты дыши спокойно через нос: на вдохе мягко расширяй живот и нижние рёбра, на выдохе не задерживай дыхание и не напрягайся."
            )
        )
    )
        // ==========================
    // ПОДПИСИ ДНЕЙ
    // ==========================

    fun mainFocus(code: String): String = when (code) {
        "A" -> "OAHS"
        "B" -> "PRESS"
        "C" -> "HSPU"
        "D" -> "STRETCH"
        "LIGHT" -> "Восстановление"
        "REST" -> "Отдых"
        else -> "Тренировка"
    }


    fun description(code: String): String = when (code) {
        "A" -> "Стойка на одной + горизонт"
        "B" -> "Спичаг + компрессия"
        "C" -> "Сила стойки"
        "D" -> "Шпагаты + активная гибкость"
        "LIGHT" -> "Мобильность и восстановление"
        "REST" -> "Полный отдых"
        else -> ""
    }


    // ==========================
    // ПОИСК ТРЕНИРОВКИ
    // ==========================

    fun byCode(code: String): WorkoutTemplate? = when (code) {
        "A" -> A
        "B" -> B
        "C" -> C
        "D" -> D
        "LIGHT" -> LIGHT
        else -> null
    }
}
