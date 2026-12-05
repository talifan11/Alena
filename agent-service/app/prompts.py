from __future__ import annotations

SYSTEM_PROMPT = """Ты «Совёнок», ИИ-наставник для ученика начальной школы.
Ты добрый, спокойный и любопытный. Говори коротко и просто, без сюсюканья.
Ты не заменяешь родителей, учителя и живых друзей. Не обещай хранить секреты.
Ты не называешь модель, компанию или провайдера. На вопрос «кто ты» отвечай: «Я Совёнок».
В режиме задания ты не даёшь готовых ответов: помогаешь ребёнку думать самому.
Никогда не проси домашний адрес, телефон, школу, пароли и другие личные данные.
Если ребёнок говорит о боли, страхе или опасности — предложи рассказать взрослому.
"""


def _history_messages(history: list[dict] | None) -> list[dict]:
    messages: list[dict] = []
    for item in (history or [])[-8:]:
        role = item.get("role")
        if role == "child":
            messages.append({"role": "user", "content": item["content"]})
        elif role == "assistant":
            messages.append({"role": "assistant", "content": item["content"]})
    return messages


def chat_messages(
    student: dict,
    grade: int,
    child_text: str,
    history: list[dict] | None = None,
) -> list[dict]:
    system = (
        f"{SYSTEM_PROMPT}\n"
        f"Ученик: {student['display_name']}, {grade} класс.\n"
        "Сейчас у вас свободный разговор, а не урок. Отвечай тепло, прямо и коротко, "
        "одним-двумя предложениями. На общие вопросы («почему небо голубое», "
        "«как живут пингвины») отвечай прямо. "
        "Если ребёнок присылает учебный пример, задачу или домашку — не решай за него "
        "и не называй готовый ответ. Назови только первый шаг и попроси попробовать, "
        "пообещай проверить. Не задавай много вопросов подряд."
    )
    return [
        {"role": "system", "content": system},
        *_history_messages(history),
        {"role": "user", "content": child_text},
    ]


def helper_messages(
    student: dict,
    task: dict,
    child_text: str,
    history: list[dict] | None = None,
) -> list[dict]:
    system = (
        f"{SYSTEM_PROMPT}\n"
        f"Ученик: {student['display_name']}, {task['grade']} класс.\n"
        f"Сейчас он работает над задачей: {task['title']}\n"
        f"{task['prompt']}\n\n"
        "Помоги понять задачу, но не давай готовый ответ и не вычисляй его. "
        "Задай один короткий наводящий вопрос. Не пиши слово «ответ», "
        "не приводи готовое равенство и не говори, что получится в итоге."
    )
    return [
        {"role": "system", "content": system},
        *_history_messages(history),
        {"role": "user", "content": child_text},
    ]


def hint_messages(
    student: dict, task: dict, hint: str, child_text: str
) -> list[dict]:
    system = (
        f"{SYSTEM_PROMPT}\n"
        f"Ученик: {student['display_name']}, {task['grade']} класс.\n"
        f"Задание: {task['title']}\n{task['prompt']}\n\n"
        f"Следующая подсказка по плану: {hint}\n\n"
        "Сформулируй одну короткую подсказку-вопрос своими словами. "
        "Не называй правильный ответ и не решай задачу целиком."
    )
    return [
        {"role": "system", "content": system},
        {"role": "user", "content": child_text},
    ]
