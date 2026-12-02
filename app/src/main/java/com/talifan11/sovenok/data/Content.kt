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
