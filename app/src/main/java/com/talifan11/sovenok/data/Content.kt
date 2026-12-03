package com.talifan11.sovenok.data

import androidx.annotation.DrawableRes
import com.talifan11.sovenok.R

enum class TaskStatus { NEW, PROGRESS, WAIT }

data class TaskItem(
    val id: Int,
    val subject: String,
    val topic: String,
    val status: TaskStatus,
    @DrawableRes val icon: Int
)

data class MaterialItem(
    val id: Int,
    val title: String,
    val meta: String,
    val kind: String,
    @DrawableRes val image: Int
)

data class MistakeTopic(
    val id: Int,
    val subject: String,
    val topic: String,
    val mistakes: Int,
    val total: Int
)

data class MarathonItem(
    val id: Int,
    val title: String,
    val period: String,
    val tasks: Int,
    val done: Int,
    val active: Boolean
)

data class RuleItem(
    val id: Int,
    val subject: String,
    val grade: Int,
    val title: String,
    val rule: String,
    val example: String
)

data class WhyItem(
    val id: Int,
    val category: String,
    val question: String,
    val answer: String
)

data class TutorialStep(
    val title: String,
    val why: String,
    @DrawableRes val image: Int,
    val question: String,
    val options: List<String>,
    val correct: Int,
    val success: String,
    val retry: String
)

data class AwardItem(
    val name: String,
    @DrawableRes val image: Int
)

data class QuizQuestion(
    val text: String,
    val options: List<String>,
    val correct: Int
)

object Content {

    val tasks = listOf(
        TaskItem(1, "Математика", "Сложение и вычитание", TaskStatus.NEW, R.drawable.task_math),
        TaskItem(2, "Чтение", "Сказка про лес", TaskStatus.PROGRESS, R.drawable.task_reading),
        TaskItem(3, "Окружающий мир", "Времена года", TaskStatus.WAIT, R.drawable.task_world)
    )

    val mistakeTopics = listOf(
        MistakeTopic(1, "Математика", "Сложение с переходом через десяток", 3, 5),
        MistakeTopic(2, "Русский язык", "Слоги и ударение", 2, 4),
        MistakeTopic(3, "Окружающий мир", "Времена года", 1, 3)
    )

    val marathons = listOf(
        MarathonItem(1, "Новогодний марафон", "1–31 декабря", 7, 2, true),
        MarathonItem(2, "День космонавтики", "12 апреля", 7, 0, false),
        MarathonItem(3, "Весенний марафон", "март–май", 9, 0, false)
    )

    val rules = listOf(
        RuleItem(
            1, "Математика", 1, "Состав числа 10",
            "10 — это 7 и 3, 6 и 4, 5 и 5. Добирай до десятка, и считать станет проще.",
            "7 + 3 = 10"
        ),
        RuleItem(
            2, "Русский язык", 1, "Заглавная буква",
            "Имена, клички, города и начало предложения пишем с заглавной буквы.",
            "Алиса, Москва."
        ),
        RuleItem(
            3, "Математика", 2, "Сложение с переходом через десяток",
            "Сначала добираем до 10, потом прибавляем остаток.",
            "7 + 5: 7 + 3 = 10, 10 + 2 = 12"
        ),
        RuleItem(
            4, "Русский язык", 2, "Слоги и ударение",
            "В слове столько слогов, сколько гласных. Ударный слог тянется дольше.",
            "со-вё-нок — 3 слога"
        ),
        RuleItem(
            5, "Окружающий мир", 2, "Времена года",
            "Зима, весна, лето и осень идут по кругу. После весны наступает лето.",
            "Весна → лето → осень → зима"
        ),
        RuleItem(
            6, "Математика", 2, "Периметр",
            "Периметр — это сумма длин всех сторон фигуры.",
            "P = 3 + 4 + 3 + 4 = 14 см"
        ),
        RuleItem(
            7, "Математика", 3, "Таблица умножения",
            "Умножение — это сложение одинаковых чисел несколько раз.",
            "3 × 4 = 3 + 3 + 3 + 3 = 12"
        ),
        RuleItem(
            8, "Русский язык", 3, "Части речи",
            "Имя существительное отвечает на «кто? что?», глагол — на «что делать?».",
            "кот — существительное, бежит — глагол"
        ),
        RuleItem(
            9, "Математика", 4, "Порядок действий",
            "Сначала умножение и деление, потом сложение и вычитание.",
            "2 + 3 × 4 = 14"
        ),
        RuleItem(
            10, "Русский язык", 4, "Падежи",
            "В русском языке шесть падежей, у каждого свой вопрос.",
            "нет кого? — кота (родительный падеж)"
        )
    )

    val why = listOf(
        WhyItem(
            1, "Окружающий мир", "Почему небо голубое?",
            "Солнечный свет рассеивается в воздухе. Синие лучи рассеиваются сильнее остальных, поэтому небо кажется голубым."
        ),
        WhyItem(
            2, "Природа", "Почему листья желтеют осенью?",
            "Летом листья кормят дерево. Осенью света становится меньше, хлорофилл разрушается, и проявляются жёлтые пигменты."
        ),
        WhyItem(
            3, "Животные", "Почему у кошки шершавый язык?",
            "На языке есть маленькие крючочки. Ими удобно вылизывать шерсть и снимать мясо с костей."
        ),
        WhyItem(
            4, "Интересное", "Сколько весит облако?",
            "Среднее облако весит как несколько слонов. Но капли такие маленькие, что держатся в воздухе."
        )
    )

    val tutorial = listOf(
        TutorialStep(
            "Мои задания",
            "Здесь задания от учителя и репетитора. Взрослый добавляет их, а ты выполняешь и отмечаешь готовое.",
            R.drawable.card_tasks,
            "Сколько будет 2 + 3?",
            listOf("4", "5", "6"),
            1,
            "Верно! В настоящем разделе за это дадут звёзды.",
            "Почти! 2 + 3 = 5. В настоящем разделе я подскажу шагами."
        ),
        TutorialStep(
            "Работа над ошибками",
            "Если ошибёшься, я запомню ошибку и дам похожее задание. Так тема закрепится.",
            R.drawable.card_mistakes,
            "Сколько будет 7 + 5?",
            listOf("11", "12", "13"),
            1,
            "Точно! Если бы ошибся, я бы разобрал это шагами.",
            "Не страшно! 7 + 5 = 12. Именно для этого нужен разбор ошибок."
        ),
        TutorialStep(
            "Марафон",
            "Каждый месяц — новый марафон. Выполняй задания, собирай звёзды и значки.",
            R.drawable.card_marathon,
            "Какое слово зимнее?",
            listOf("Снег", "Лист", "Ромашка"),
            0,
            "Да! Зимой — снег. В марафоне будут такие задания.",
            "Почти! Зимнее слово — «снег»."
        ),
        TutorialStep(
            "Справочник",
            "Правила под рукой. Забыл правило — открыл и вспомнил, без интернета.",
            R.drawable.card_reference,
            "Сколько слогов в слове «совёнок»?",
            listOf("2", "3", "4"),
            1,
            "Верно: со-вё-нок — 3 слога. Это правило есть в справочнике.",
            "Почти: со-вё-нок — 3 слога."
        ),
        TutorialStep(
            "Вопрос-ответ",
            "Спроси Сову про домашку — она объяснит по шагам. Чем точнее вопрос, тем лучше ответ.",
            R.drawable.card_qa,
            "Какой вопрос лучше задать Сове?",
            listOf("Как решить 7 + 5?", "Что на обед?", "Какая погода?"),
            0,
            "Да! Такой вопрос про учёбу — Сова поможет.",
            "Лучше спросить про учёбу: «Как решить 7 + 5?»."
        ),
        TutorialStep(
            "Почемучка",
            "Вопросы на логику и про мир вокруг — не только по школьной программе. Каждый день новый вопрос.",
            R.drawable.card_why,
            "Почему небо голубое?",
            listOf("Из-за рассеивания света", "Из-за воды", "Из-за облаков"),
            0,
            "Верно! Свет рассеивается в воздухе — поэтому небо голубое.",
            "Почти! Дело в рассеивании солнечного света в воздухе."
        )
    )

    val materials = listOf(
        MaterialItem(
            1, "Математика и логика", "12 уроков · 2 класс", "lesson",
            R.drawable.material_lesson1
        ),
        MaterialItem(
            2, "Сказки народов мира", "Сборник · 24 истории", "book",
            R.drawable.material_book
        ),
        MaterialItem(
            3, "Чтение по слогам", "8 уроков · тренажёр", "lesson",
            R.drawable.material_lesson2
        ),
        MaterialItem(
            4, "Развивающие игры", "Логика, память, внимание", "fun",
            R.drawable.material_fun
        )
    )

    val awards = listOf(
        AwardItem("Звезда", R.drawable.award_star),
        AwardItem("Медаль", R.drawable.award_medal),
        AwardItem("Ракета", R.drawable.award_rocket),
        AwardItem("Кубок", R.drawable.award_trophy),
        AwardItem("Читатель", R.drawable.award_reader)
    )

    val quiz = listOf(
        QuizQuestion(
            "Кто из зверей делает запасы на зиму?",
            listOf("Белка", "Лиса", "Волк", "Медведь"),
            0
        ),
        QuizQuestion(
            "Сколько будет 8 + 6?",
            listOf("13", "14", "15", "12"),
            1
        ),
        QuizQuestion(
            "Кто первым поселился в теремке?",
            listOf("Мышка-норушка", "Лягушка-квакушка", "Лисичка-сестричка", "Волчок"),
            0
        ),
        QuizQuestion(
            "Какое время года идёт после весны?",
            listOf("Зима", "Лето", "Осень", "Весна"),
            1
        ),
        QuizQuestion(
            "Сколько слогов в слове «совёнок»?",
            listOf("2", "3", "4", "5"),
            1
        )
    )

    val steps = listOf(
        "7 + 3 = 10" to "добираем до круглого числа",
        "5 − 3 = 2" to "столько осталось прибавить",
        "10 + 2 = 12" to "готово, ответ 12"
    )

    val chatStart = listOf(
        "Привет! Я Сова. Спрашивай про домашку — разберём по шагам.",
        "Например: «Как решить 7 + 5?»"
    )
}
