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
    val videoAsset: String? = null,
    val block: String = "Основная часть"
) {
    val totalSets get() = setsPerSide * (if (sideMode == SideMode.BOTH_ALTERNATING) 2 else 1)
    val targetLabel: String get() {
        val range = if (targetMin == targetMax) targetMin.toInt().toString() else "${targetMin.toInt()}–${targetMax.toInt()}"
        return "$range " + if (unit == ExerciseUnit.SECONDS) "сек" else "повт"
    }
    val dose get() = "$setsPerSide × $targetLabel" + when (sideMode) {
        SideMode.BOTH_ALTERNATING -> " на сторону"
        SideMode.RIGHT_ONLY -> " · справа"
        SideMode.LEFT_ONLY -> " · слева"
        else -> ""
    }
}

data class WorkoutTemplate(
    val code: String,
    val title: String,
    val subtitle: String,
    val warmup: List<WarmupExercise>,
    val focusCue: String,
    val exercises: List<MainExercise>
)


object WorkoutCatalog {

    // Цикл:
    // A → D → B → LIGHT → C → REST
    // Пропущенный день не двигает очередь
    val cycle = listOf(
        "A",
        "D",
        "B",
        "LIGHT",
        "C",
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
            30,
            "Плавно вращай таз по небольшому кругу. После сигнала смени направление.",
            sideMode = SideMode.BOTH_DIRECTIONS
        )
    )
     // ==========================
    // A — OAHS
    // ==========================

    val A = WorkoutTemplate(
        code = "A",
        title = "Горизонт и баланс",
        subtitle = "Full Planche и стойка на одной руке",
        warmup = warmupOAHS,
        focusCue = "В Advanced Tuck сравни два удержания с прямыми локтями. Затем попробуй раскрыть группировку с опорой носками. На левой сохраняй стену.",
        exercises = listOf(
            MainExercise(
                "advanced_tuck_planche",
                "Advanced Tuck Planche",
                ExerciseUnit.SECONDS,
                2,
                3.0,
                6.0,
                120,
                SideMode.NONE,
                "Упор на прямых руках: плечи подай вперёд за кисти, колени согни и отведи немного от груди, спину держи почти параллельно полу. Держи положение без касания стопами пола; заканчивай подход, когда теряешь контроль или сгибаешь локти.",
                block = "Горизонт"
            ),

            MainExercise(
                "tuck_open_toes", "Раскрытие группировки с опорой носками",
                ExerciseUnit.REPS, 1, 3.0, 5.0, 90,
                note = "Из упора на прямых руках подтяни колени под корпус, носки оставь на полу. Подай плечи вперёд, отведи колени немного назад и верни. Таз держи на одной высоте. Один цикл — повтор.",
                block = "Горизонт"
            ),

            MainExercise(
                "free_oahs_right",
                "Свободная стойка на правой",
                ExerciseUnit.SECONDS,
                2,
                0.0,
                10.0,
                75,
                SideMode.RIGHT_ONLY,
                "Перенеси вес на прямую правую руку. Засекай только время без касания левой рукой. Если отрыва не было, отметь 0.",
                "free_oahs_loop.mp4",
                block = "Стойка на одной руке"
            ),

            MainExercise(
                "wall_weight_shift_left",
                "Перенос веса на левую у стены",
                ExerciseUnit.SECONDS,
                1,
                10.0,
                20.0,
                60,
                SideMode.LEFT_ONLY,
                "В стойке лицом к стене обе стопы опираются о стену. Держи левую руку прямой, плавно переноси на неё часть веса, разгружая правую ладонь, затем возвращайся на две руки. Работай в контролируемой амплитуде; не отпускай правую руку полностью, если теряешь устойчивость.",
                block = "Стойка на одной руке"
            ),

            MainExercise(
                "wall_finger_oahs_left",
                "Левая у стены с опорой пальцами",
                ExerciseUnit.SECONDS,
                1,
                5.0,
                10.0,
                60,
                SideMode.LEFT_ONLY,
                "Встань лицом к стене, стопы слегка касаются стены. Перенеси вес на прямую левую руку, правой помогай пальцами на полу. Держи корпус собранным; стену и пальцы используй для баланса. Считай только время устойчивого положения, прекращай при потере контроля.",
                block = "Стойка на одной руке"
            ),

            MainExercise(
                "straddle_leg_raise",
                "Подъёмы ног в стреддле",
                ExerciseUnit.REPS,
                1,
                8.0,
                12.0,
                45,
                SideMode.NONE,
                "Сидя на полу с прямыми ногами врозь, поставь ладони перед собой. Поочерёдно поднимай ноги на небольшую высоту и опускай; считай подъёмы.",
                block = "Подготовка к спичагу"
            )
        )
    )



    // ==========================
    // B — PRESS
    // ==========================

    val B = WorkoutTemplate(
        code = "B",
        title = "Угол и отрыв",
        subtitle = "Высокий V-угол и спичаг сидя",
        warmup = warmupPRESS,
        focusCue = "В V-угле важнее прямые колени, чем высота. В спичаге ориентир — одновременно оторвать таз и обе пятки без рывка.",
        exercises = listOf(
            MainExercise(
                "v_sit",
                "Высокий V-угол с прямыми ногами",
                ExerciseUnit.SECONDS,
                2,
                5.0,
                10.0,
                60,
                note = "Из L-угла подними прямые ноги до той высоты, где колени остаются прямыми. Останови таймер, когда ноги начинают сгибаться или опускаться.",
                block = "Высокий V-угол"
            ),

            MainExercise(
                "l_sit_leg_lifts",
                "Подъёмы прямых ног из L-угла",
                ExerciseUnit.REPS,
                1,
                3.0,
                5.0,
                60,
                note = "Из устойчивого L-угла подними обе прямые ноги чуть выше горизонтали. На секунду задержись и плавно вернись в L-угол. Это один повтор. Даже небольшого подъёма достаточно. Считай только повторы без раскачки и сгибания коленей.",
                block = "Высокий V-угол"
            ),

            MainExercise(
                "press_lean",
                "Подъём таза и ног в упоре сидя",
                ExerciseUnit.REPS,
                2,
                3.0,
                5.0,
                60,
                note = "Сядь, разведи ноги на комфортную ширину и поставь ладони на пол. На прямых руках приподними таз и ноги перед собой настолько, насколько можешь, затем плавно опустись. Один подъём с возвращением на пол — одно повторение. Доступной небольшой высоты достаточно; не добирай повторения рывком. Если появляется боль сзади бедра, прекрати упражнение.",
                block = "Спичаг сидя"
            ),

            MainExercise(
                "press_pause_seated", "Удержание таза и ног над полом",
                ExerciseUnit.SECONDS, 1, 2.0, 4.0, 60,
                note = "Сидя ноги врозь, поставь ладони между бёдрами. На прямых руках оторви таз и пятки, удерживай их без раскачки. Высота любая. Останови таймер при первом касании пола.",
                block = "Спичаг сидя"
            ),

            MainExercise(
                "compression",
                "Компрессия",
                ExerciseUnit.REPS,
                1,
                10.0,
                15.0,
                45,
                note = "Сядь с прямыми ногами вместе, ладони рядом с коленями. Одновременно приподними обе пятки и плавно опусти. Не отклоняй корпус назад.",
                block = "Компрессия"
            )
        )
    )
        // ==========================
    // C — HSPU
    // ==========================

    val C = WorkoutTemplate(
        code = "C",
        title = "Свободный жим",
        subtitle = "Отжимания без стены и баланс",
        warmup = warmupHSPU,
        focusCue = "Сравнивай повторы на одинаковой глубине. Сначала свободный жим, затем короткая работа с опорой пальцами.",
        exercises = listOf(
            MainExercise(
                "wall_handstand",
                "Стойка у стены",
                ExerciseUnit.SECONDS,
                1,
                10.0,
                15.0,
                60,
                note = "Один подготовительный подход: ровная линия и активные плечи. Остановись до усталости, чтобы сохранить силы для HSPU.",
                block = "Линия стойки"
            ),

            MainExercise(
                "free_hspu",
                "Отжимания в стойке без стены",
                ExerciseUnit.REPS,
                2,
                1.0,
                3.0,
                120,
                note = "Зафиксируй свободную стойку на двух руках. Под контролем опустись до привычной глубины и выжми себя обратно на прямые руки. Считай только повторы без касания стены, толчка ногами и опоры на голову. Если баланс уходит, заверши попытку.",
                block = "Жим без стены"
            ),

            MainExercise(
                "finger_oahs_right",
                "Стойка на правой с опорой пальцами",
                ExerciseUnit.SECONDS,
                1,
                8.0,
                15.0,
                45,
                SideMode.RIGHT_ONLY,
                "Минимальная помощь пальцами левой руки.",
                "finger_oahs_loop.mp4",
                block = "Баланс с поддержкой"
            ),

            MainExercise(
                "wall_weight_shift_left",
                "Перенос веса на левую у стены",
                ExerciseUnit.SECONDS,
                1,
                10.0,
                20.0,
                60,
                SideMode.LEFT_ONLY,
                "В стойке лицом к стене обе стопы опираются о стену. Держи левую руку прямой, плавно переноси на неё часть веса, разгружая правую ладонь, затем возвращайся на две руки. Работай в контролируемой амплитуде; не отпускай правую руку полностью, если теряешь устойчивость.",
                block = "Баланс с поддержкой"
            ),

            MainExercise(
                "pike_pushup_floor", "Отжимания уголком", ExerciseUnit.REPS, 1, 3.0, 5.0, 90,
                note = "Из упора на ладонях и стопах подними таз, колени можно согнуть. Сгибая локти, направь голову чуть вперёд между ладонями и плавно выжми себя вверх. Не опирайся на голову.",
                block = "Сила жима"
            )
        )
    )



    // ==========================
    // D — STRETCH
    // ==========================

    val D = WorkoutTemplate(
        code = "D",
        title = "Два шпагата",
        subtitle = "Продольный и поперечный шпагаты",
        warmup = warmupStretch,
        focusCue = "Сравнивай глубину при одинаковой высоте опоры, а не длительность через силу. При возвращении боли прекрати растяжку.",
        exercises = listOf(
            MainExercise(
                "leg_hold_front",
                "Удержание ноги вперёд",
                ExerciseUnit.SECONDS,
                1,
                15.0,
                25.0,
                30,
                SideMode.BOTH_ALTERNATING,
                "Стоя у опоры, подними ногу перед собой до комфортной высоты. Не отклоняйся назад.",
                block = "Продольный шпагат"
            ),

            MainExercise(
                "leg_hold_back",
                "Удержание ноги назад",
                ExerciseUnit.SECONDS,
                1,
                15.0,
                25.0,
                30,
                SideMode.BOTH_ALTERNATING,
                "Стоя у опоры, слегка отведи прямую ногу назад. Не прогибай поясницу.",
                block = "Продольный шпагат"
            ),

            MainExercise(
                "front_lunge",
                "Выпад с раскрытием таза",
                ExerciseUnit.SECONDS,
                1,
                15.0,
                25.0,
                45,
                SideMode.BOTH_ALTERNATING,
                note = "Отставь одну ногу назад, слегка согни переднюю. Держи таз прямо, не углубляй выпад до боли.",
                block = "Продольный шпагат"
            ),

            MainExercise(
                "front_split_supported", "Продольный шпагат с опорой",
                ExerciseUnit.SECONDS, 1, 15.0, 25.0, 45, SideMode.BOTH_ALTERNATING,
                note = "Указанная нога впереди. Из короткого выпада с руками на устойчивых опорах плавно выдвини переднюю пятку, таз направь вперёд. Остановись при лёгком натяжении, сохрани запас глубины. При боли выйди из положения.",
                block = "Продольный шпагат"
            ),

            MainExercise(
                "leg_hold_side",
                "Удержание ноги в сторону",
                ExerciseUnit.SECONDS,
                1,
                15.0,
                25.0,
                30,
                SideMode.BOTH_ALTERNATING,
                "Держась за опору, отведи ногу в сторону. Держи таз ровно, не наклоняй корпус.",
                block = "Поперечный шпагат"
            ),

            MainExercise(
                "standing_side_shift", "Переносы веса в широкой стойке", ExerciseUnit.REPS, 1, 6.0, 8.0, 30,
                note = "Расставь стопы чуть шире плеч, придерживайся за опору. Мягко перенеси вес вправо, вернись в центр и повтори влево. Один перенос — один повтор. Не углубляй движение через боль.",
                block = "Поперечный шпагат"
            ),

            MainExercise(
                "middle_split_supported", "Поперечный шпагат с опорой",
                ExerciseUnit.SECONDS, 1, 15.0, 25.0, 45,
                note = "Поставь руки на устойчивую опору перед собой. Постепенно расширь стойку до лёгкого натяжения, колени и носки направь одинаково. Удерживай без пружинящих движений. Не стремись к полу, при боли остановись.",
                block = "Поперечный шпагат"
            ),

            MainExercise(
                "active_split",
                "Подъём ноги в стреддле — удержание",
                ExerciseUnit.SECONDS,
                1,
                10.0,
                15.0,
                45,
                SideMode.BOTH_ALTERNATING,
                note = "Сядь на пол, разведи прямые ноги на комфортную ширину, ладони перед собой для опоры. Приподними пятку указанной ноги на пару сантиметров и удерживай; следующую ногу покажет приложение. Полный поперечный шпагат не нужен. В отличие от подъёмов в стреддле здесь считаются секунды удержания, а не повторения.",
                block = "Активная гибкость"
            )
        )
    )



    // ==========================
    // LIGHT — восстановление
    // ==========================

    val LIGHT = WorkoutTemplate(
        code = "LIGHT",
        title = "Восстановление",
        subtitle = "Мобильность плеч, кистей и таза",
        warmup = warmupLight,
        focusCue = "Двигайся в комфортной амплитуде. Перед следующим днём жима оставь плечи свежими.",
        exercises = listOf(
            MainExercise(
                "wrist_mobility",
                "Мягкие переносы веса на кисти",
                ExerciseUnit.SECONDS,
                1,
                30.0,
                40.0,
                20,
                note = "Встань на четвереньки, ладони под плечами, пальцы вперёд. С прямыми локтями плавно перенеси плечи немного вперёд за ладони и вернись. Держи ладони на полу; двигайся в комфортной амплитуде.",
                block = "Кисти и плечи"
            ),

            MainExercise(
                "shoulder_mobility",
                "Подъёмы рук над головой",
                ExerciseUnit.SECONDS,
                1,
                40.0,
                60.0,
                30,
                note = "Встань ровно, руки перед собой. Медленно подними прямые руки над головой, затем опусти. Рёбра не выпячивай, поясницу не прогибай; работай в доступной амплитуде.",
                block = "Кисти и плечи"
            ),

            MainExercise(
                "side_lying_leg_raise",
                "Подъём прямой ноги лёжа на боку",
                ExerciseUnit.SECONDS,
                1,
                30.0,
                40.0,
                30,
                SideMode.BOTH_ALTERNATING,
                "Ляг на бок, нижнюю ногу удобно расположи, верхнюю держи прямой. Плавно поднимай верхнюю ногу на небольшую высоту и опускай, не заваливая таз назад. Работа идёт на указанной стороне; считай время движения. Если возникает боль, остановись.",
                block = "Таз и ноги"
            ),

            MainExercise(
                "supine_knee_hug",
                "Подтягивание бедра лёжа",
                ExerciseUnit.SECONDS,
                1,
                30.0,
                45.0,
                30,
                SideMode.BOTH_ALTERNATING,
                "Ляг на спину, другую ногу оставь согнутой со стопой на полу. Обхвати бедро рабочей ноги сзади и мягко подтяни его к животу до комфортного натяжения в ягодице. Не тяни за колено и не прижимай его силой; если колену неприятно, уменьши амплитуду.",
                block = "Таз и ноги"
            ),

            MainExercise(
                "deep_squat_hold",
                "Глубокий присед",
                ExerciseUnit.SECONDS,
                1,
                60.0,
                60.0,
                30,
                note = "Держись за опору, опустись на удобную глубину. Пятки на полу, колени по направлению носков.",
                block = "Таз и ноги"
            ),

            MainExercise(
                "breathing",
                "Спокойное дыхание лёжа",
                ExerciseUnit.SECONDS,
                1,
                180.0,
                180.0,
                0,
                note = "Ляг на спину, согни колени и поставь стопы на пол. Расслабь плечи и челюсть. Три минуты дыши спокойно через нос: на вдохе мягко расширяй живот и нижние рёбра, на выдохе не задерживай дыхание и не напрягайся.",
                block = "Дыхание"
            )
        )
    )
        // ==========================
    // ПОДПИСИ ДНЕЙ
    // ==========================

    fun mainFocus(code: String): String = byCode(code)?.title ?: if (code == "REST") "Отдых" else "Тренировка"

    fun description(code: String): String = byCode(code)?.subtitle ?: if (code == "REST") "Полный отдых" else ""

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
