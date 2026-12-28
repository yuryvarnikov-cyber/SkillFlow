package com.example.skillflow.model

enum class ExerciseUnit { SECONDS, REPS }

enum class SideMode { NONE, BOTH_ALTERNATING, RIGHT_ONLY, LEFT_ONLY, BOTH_DIRECTIONS }

data class WarmupExercise(
    val id: String,
    val name: String,
    val seconds: Int,
    val hint: String,
    val videoAsset: String? = null,
    val sideMode: SideMode = SideMode.NONE,
    val raisesPulse: Boolean = false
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
    val block: String = "Основная часть",
    /** What to change when the range is mastered or out of reach. Both empty: no advice. */
    val harder: String? = null,
    val easier: String? = null,
    /** Short attempts, only the best one counts. */
    val bestCounts: Boolean = false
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


    // Every warm-up has the same order: raise the pulse, prepare the joints of the day,
    // then switch on the muscles that will hold the first exercise.

    private fun pulse(id: String, name: String, seconds: Int, hint: String) =
        WarmupExercise(id, name, seconds, hint, raisesPulse = true)

    private val stepJacks = pulse(
        "step_jacks", "Шаги в стороны с руками", 40,
        "Шагай вправо и влево, на каждом шаге поднимай руки над головой. Без прыжков, в бодром темпе."
    )
    private val march = pulse(
        "high_knee_march", "Марш с высокими коленями", 40,
        "Поднимай колени до уровня таза и активно работай руками. Наступай мягко, спина ровная."
    )
    private val squats = pulse(
        "air_squats", "Приседания в темпе", 40,
        "Приседай до комфортной глубины и сразу вставай. Стопы целиком на полу, колени смотрят в сторону носков."
    )
    private val boxing = pulse(
        "shadow_boxing", "Бой с тенью", 40,
        "Бей по воздуху по очереди правой и левой, слегка поворачивая корпус. Локти до конца не вставляй. Плечи должны согреться."
    )
    private val heelKicks = pulse(
        "heel_kicks", "Шаги с захлёстом", 40,
        "Шагай на месте и мягко подтягивай пятку к ягодице. Темп бодрый, без рывков."
    )

    private val wristCircles = WarmupExercise(
        "wrist_circles", "Круги кистями", 30, "Сцепи пальцы и рисуй круги. На середине смени направление."
    )
    private val wristRocks = WarmupExercise(
        "wrist_rocks", "Переносы веса на кисти", 40,
        "На четвереньках, ладони под плечами, локти прямые. Плавно уводи плечи вперёд за ладони и возвращай. С каждым разом чуть дальше."
    )
    private val scapPushups = WarmupExercise(
        "scap_pushups", "Отжимания лопатками", 30, "Упор лёжа, руки прямые. Сводишь лопатки и сильно выталкиваешь пол."
    )
    private val inchworms = WarmupExercise(
        "inchworms", "Червячок", 40, "Пройди руками до планки и вернись. Колени можно немного согнуть."
    )
    private val hipCircles = WarmupExercise(
        "hip_circles", "Круги тазом", 40, "Ладони на поясе, рисуй тазом плавный круг. После сигнала смени направление.",
        sideMode = SideMode.BOTH_DIRECTIONS
    )

    private val warmupOAHS = listOf(
        stepJacks, march, squats, boxing,
        wristCircles, wristRocks,
        WarmupExercise("shoulder_circles", "Круги плечами", 30, "Пальцы на плечах, рисуй локтями большие круги. На середине смени направление."),
        scapPushups, inchworms,
        WarmupExercise(
            "planche_lean", "Наклон вперёд в упоре", 20,
            "Упор лёжа, руки прямые. Плавно подай плечи вперёд за ладони и вернись. Это половина усилия, не подход на результат."
        )
    )

    private val warmupPRESS = listOf(
        stepJacks, march, squats, boxing,
        wristCircles, wristRocks, scapPushups, inchworms, hipCircles,
        WarmupExercise(
            "leg_raise", "Подъёмы прямых ног", 30,
            "Сидя, ноги врозь, ладони на полу перед собой. По очереди поднимай прямые ноги невысоко, без рывка."
        )
    )

    private val warmupHSPU = listOf(
        stepJacks, march, squats, boxing,
        wristCircles, wristRocks,
        WarmupExercise("shoulder_front", "Круги руками вперёд", 30, "Прямыми руками, постепенно увеличивая круг."),
        WarmupExercise("shoulder_back", "Круги руками назад", 30, "Прямыми руками, грудь раскрыта, поясницу не прогибай."),
        scapPushups,
        WarmupExercise(
            "easy_pushups", "Лёгкие отжимания", 30,
            "Спокойный темп, далеко не до отказа. Если тяжело, опусти колени на пол."
        )
    )

    private val warmupStretch = listOf(
        stepJacks, march, squats, heelKicks,
        hipCircles,
        WarmupExercise(
            "front_swings", "Махи ногами вперёд", 30, "Держись за опору. Начни невысоко и поднимай ногу выше только без боли.",
            sideMode = SideMode.BOTH_ALTERNATING
        ),
        WarmupExercise(
            "side_swings", "Махи ногами в сторону", 30, "Держись за опору, таз не разворачивай.",
            sideMode = SideMode.BOTH_ALTERNATING
        ),
        WarmupExercise(
            "deep_squat", "Глубокий присед", 45,
            "Стопы чуть шире плеч. Опустись в удобный присед и мягко покачивайся. Можно держаться за опору."
        )
    )

    private val warmupLight = listOf(
        march, stepJacks,
        WarmupExercise("shoulder_circles", "Круги плечами", 30, "Пальцы на плечах, большие спокойные круги."),
        WarmupExercise("cat_cow", "Кошка-корова", 40, "Мягко округляй и прогибай спину, голова остаётся на линии корпуса."),
        WarmupExercise(
            "standing_hip_circles_light", "Круги тазом стоя", 30, "Небольшой плавный круг. После сигнала смени направление.",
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
                block = "Горизонт",
                harder = "Отведи колени ещё немного назад от груди.",
                easier = "Подтяни колени ближе к груди."
            ),

            MainExercise(
                "tuck_open_toes", "Раскрытие группировки с опорой носками",
                ExerciseUnit.REPS, 1, 3.0, 5.0, 90,
                note = "Из упора на прямых руках подтяни колени под корпус, носки оставь на полу. Подай плечи вперёд, отведи колени немного назад и верни. Таз держи на одной высоте. Один цикл — повтор.",
                block = "Горизонт",
                harder = "Перенеси меньше веса на носки.",
                easier = "Отводи колени на меньшее расстояние."
            ),

            MainExercise(
                "free_oahs_right",
                "Свободная стойка на правой",
                ExerciseUnit.SECONDS,
                5,
                0.0,
                10.0,
                45,
                SideMode.RIGHT_ONLY,
                "Перенеси вес на прямую правую руку. Засекай только время без касания левой рукой. Если отрыва не было, отметь 0. Это пять коротких попыток, в зачёт идёт лучшая. Плечо устало – остальные пропусти.",
                "free_oahs_loop.mp4",
                block = "Стойка на одной руке",
                harder = "Начинай засекать только после двух спокойных секунд баланса.",
                easier = "Оставь касание одним пальцем левой руки.",
                bestCounts = true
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
                block = "Стойка на одной руке",
                harder = "Перенеси на левую руку больше веса.",
                easier = "Переноси меньше веса, правая ладонь помогает."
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
                block = "Стойка на одной руке",
                harder = "Убери один палец опоры.",
                easier = "Помогай всей правой ладонью."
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
                block = "Подготовка к спичагу",
                harder = "Поставь ладони немного дальше вперёд.",
                easier = "Поставь ладони ближе к тазу."
            )
        )
    )



    // ==========================
    // B — PRESS
    // ==========================

    val B = WorkoutTemplate(
        code = "B",
        title = "Угол и отрыв",
        subtitle = "V-угол, спичаг сидя и тяга",
        warmup = warmupPRESS,
        focusCue = "В V-угле важнее прямые колени, чем высота. В спичаге ориентир — одновременно оторвать таз и обе пятки без рывка. Тягу делай без отказа: пусть останется запас в два-три повтора.",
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
                block = "Высокий V-угол",
                harder = "Подними прямые ноги чуть выше.",
                easier = "Держи L-угол с прямыми коленями."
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
                block = "Высокий V-угол",
                harder = "Задерживайся наверху на две секунды.",
                easier = "Поднимай ноги совсем немного."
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
                block = "Спичаг сидя",
                harder = "Поднимай таз немного выше.",
                easier = "Опирайся ладонями на две устойчивые книги или блоки."
            ),

            MainExercise(
                "press_pause_seated", "Удержание таза и ног над полом",
                ExerciseUnit.SECONDS, 1, 2.0, 4.0, 60,
                note = "Сидя ноги врозь, поставь ладони между бёдрами. На прямых руках оторви таз и пятки, удерживай их без раскачки. Высота любая. Останови таймер при первом касании пола.",
                block = "Спичаг сидя",
                harder = "Держи таз немного выше.",
                easier = "Оставь пятки на полу и подними только таз."
            ),

            MainExercise(
                "planche_lean_hold", "Наклон в упоре, удержание", ExerciseUnit.SECONDS, 2, 8.0, 12.0, 75,
                note = "Упор лёжа на прямых руках. Подай плечи вперёд за ладони, лопатки разведи, таз слегка подкрути. Стопы остаются на полу. Останови таймер, когда сгибаются локти или прогибается поясница.",
                block = "Горизонт",
                harder = "Подай плечи ещё на пару сантиметров вперёд.",
                easier = "Наклонись вперёд меньше."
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
                block = "Компрессия",
                harder = "Поставь ладони ближе к стопам.",
                easier = "Поднимай ноги по очереди."
            ),

            MainExercise(
                "band_row", "Тяга резинки к поясу сидя", ExerciseUnit.REPS, 3, 10.0, 15.0, 60,
                note = "Сядь, ноги вперёд, колени чуть согни. Оберни резинку вокруг середины стоп одним витком, чтобы она не соскочила в лицо. Спина прямая. Тяни концы к поясу, локти веди назад вдоль тела, сведи лопатки на секунду и медленно вернись. Перед подходом проверь, нет ли на резинке трещин.",
                block = "Тяга с резинкой",
                harder = "Возьми резинку туже или короче.",
                easier = "Возьми резинку легче или длиннее."
            )
        )
    )
        // ==========================
    // C — HSPU
    // ==========================

    val C = WorkoutTemplate(
        code = "C",
        title = "Свободный жим",
        subtitle = "Отжимания без стены, баланс и тяга",
        warmup = warmupHSPU,
        focusCue = "Сравнивай повторы на одинаковой глубине. Сначала свободный жим, затем короткая работа с опорой пальцами. В тяге оставляй запас в два-три повтора.",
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
                block = "Линия стойки",
                harder = "Отрывай от стены по одной стопе.",
                easier = "Сократи время и держи ровную линию."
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
                block = "Жим без стены",
                harder = "Опускайся чуть глубже.",
                easier = "Опускайся на меньшую глубину или делай повторы у стены."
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
                block = "Баланс с поддержкой",
                harder = "Оставь один палец опоры.",
                easier = "Помогай всеми пальцами левой руки."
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
                block = "Баланс с поддержкой",
                harder = "Перенеси на левую руку больше веса.",
                easier = "Переноси меньше веса, правая ладонь помогает."
            ),

            MainExercise(
                "band_pulldown", "Тяга резинки сверху", ExerciseUnit.REPS, 3, 10.0, 15.0, 60,
                note = "Стоя, подними резинку над головой на почти прямых руках, хват чуть шире плеч. Растягивая резинку в стороны, опусти её перед лицом к верху груди и сведи лопатки вниз. Медленно вернись. Рёбра не выпячивай, шею не напрягай. Перед подходом проверь, нет ли на резинке трещин.",
                block = "Тяга с резинкой",
                harder = "Возьмись уже или возьми резинку туже.",
                easier = "Возьмись шире или возьми резинку легче."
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
                block = "Продольный шпагат",
                harder = "Подними ногу чуть выше.",
                easier = "Подними ногу ниже."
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
                block = "Продольный шпагат",
                harder = "Отведи ногу чуть дальше, не прогибая поясницу.",
                easier = "Отведи ногу меньше."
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
                block = "Продольный шпагат",
                harder = "Опустись чуть ниже, если нет боли.",
                easier = "Сделай выпад короче."
            ),

            MainExercise(
                "front_split_supported", "Продольный шпагат с опорой",
                ExerciseUnit.SECONDS, 1, 15.0, 25.0, 45, SideMode.BOTH_ALTERNATING,
                note = "Указанная нога впереди. Из короткого выпада с руками на устойчивых опорах плавно выдвини переднюю пятку, таз направь вперёд. Остановись при лёгком натяжении, сохрани запас глубины. При боли выйди из положения.",
                block = "Продольный шпагат",
                harder = "Возьми опору чуть ниже, если нет боли.",
                easier = "Возьми опору выше."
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
                block = "Поперечный шпагат",
                harder = "Подними ногу чуть выше.",
                easier = "Подними ногу ниже."
            ),

            MainExercise(
                "standing_side_shift", "Переносы веса в широкой стойке", ExerciseUnit.REPS, 1, 6.0, 8.0, 30,
                note = "Расставь стопы чуть шире плеч, придерживайся за опору. Мягко перенеси вес вправо, вернись в центр и повтори влево. Один перенос — один повтор. Не углубляй движение через боль.",
                block = "Поперечный шпагат",
                harder = "Поставь стопы чуть шире.",
                easier = "Поставь стопы уже."
            ),

            MainExercise(
                "middle_split_supported", "Поперечный шпагат с опорой",
                ExerciseUnit.SECONDS, 1, 15.0, 25.0, 45,
                note = "Поставь руки на устойчивую опору перед собой. Постепенно расширь стойку до лёгкого натяжения, колени и носки направь одинаково. Удерживай без пружинящих движений. Не стремись к полу, при боли остановись.",
                block = "Поперечный шпагат",
                harder = "Возьми опору чуть ниже, если нет боли.",
                easier = "Возьми опору выше."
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
                block = "Активная гибкость",
                harder = "Подними пятку чуть выше.",
                easier = "Отклони корпус немного назад."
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
