from __future__ import annotations

import json
import re

from .utils import normalize_answer, normalize_text

_NUMBER_WORDS = {
    "ноль": 0,
    "один": 1,
    "одна": 1,
    "два": 2,
    "две": 2,
    "три": 3,
    "четыре": 4,
    "пять": 5,
    "шесть": 6,
    "семь": 7,
    "восемь": 8,
    "девять": 9,
    "десять": 10,
}


def load_hints(task: dict) -> list[str]:
    try:
        value = json.loads(task.get("hints_json") or "[]")
    except (TypeError, ValueError):
        return []
    if not isinstance(value, list):
        return []
    return [str(item) for item in value if str(item).strip()]


def next_hint(task: dict, level: int) -> tuple[str, int]:
    hints = load_hints(task)
    if level < len(hints):
        return hints[level], level + 1
    return (
        "Подсказки закончились. Напиши решение по шагам и назови ответ — я проверю.",
        level,
    )


def welcome(student: dict, task: dict) -> str:
    return (
        f"Привет, {student['display_name']}! Я Совёнок, ИИ-помощник. "
        "Учитель и родитель видят нашу переписку и то, что я запоминаю. "
        "Я не храню секретов.\n\n"
        f"Давай разберём задание «{task['title']}».\n{task['prompt']}\n\n"
        "С чего начнём? Можешь написать свой вариант или попросить подсказку."
    )


def simple_math_answer(text: str) -> str | None:
    normalized = normalize_text(text).replace(",", ".")
    match = re.fullmatch(
        r"\s*(?:сколько\s+будет\s+)?(-?\d+)\s*([+\-*/])\s*(-?\d+)\s*\??\s*",
        normalized,
    )
    if match is None:
        return None
    left, operator, right = match.groups()
    a, b = int(left), int(right)
    if operator == "+":
        result = a + b
    elif operator == "-":
        result = a - b
    elif operator == "*":
        result = a * b
    elif b == 0:
        return "На ноль делить нельзя. Давай попробуем другой пример."
    else:
        result = a / b
    if isinstance(result, float) and result.is_integer():
        result = int(result)
    return f"{a} {operator} {b} = {result}"


def chat_fallback(text: str, avoid: str | None = None) -> str:
    replies = [
        "Интересно. Расскажи чуть подробнее?",
        "Давай разберёмся. С чего начнём?",
        "Я слушаю. Что тебе хочется узнать?",
        "Хорошая мысль. А что ты сам об этом думаешь?",
        "Расскажи чуть подробнее — что тебе интересно?",
    ]
    weight = sum(ord(char) for char in text) if text else 0
    for offset in range(len(replies)):
        candidate = replies[(weight + offset) % len(replies)]
        if candidate != avoid:
            return candidate
    return replies[0]


def chat_welcome(student: dict) -> str:
    return (
        f"Привет, {student['display_name']}! Я Совёнок. "
        "Можно спросить меня о чём угодно: про учёбу, книги, динозавров "
        "или просто как дела. Учитель и родитель видят нашу переписку, "
        "я не храню секретов."
    )


def helper_welcome(student: dict, task: dict) -> str:
    return (
        f"Привет, {student['display_name']}! Вижу, ты работаешь над "
        f"«{task['title']}». Давай разберёмся вместе.\n\n"
        f"{task['prompt']}\n\n"
        "Что уже понятно, а где застрял? Можешь написать своими словами."
    )


def correct_response(task: dict) -> str:
    return (
        f"Отлично! Ответ: {task['answer']}. Задание решено — ты молодец! "
        "Хочешь, разберём похожую задачу?"
    )


def wrong_prefix() -> str:
    return "Пока не то, но это нормально. Давай попробуем ещё раз."


def _numbers(text: str) -> list[float]:
    values: list[float] = []
    for raw in re.findall(r"-?\d+(?:[.,]\d+)?", text):
        try:
            values.append(float(raw.replace(",", ".")))
        except ValueError:
            continue
    for word in re.findall(r"[а-я]+", normalize_text(text)):
        if word in _NUMBER_WORDS:
            values.append(float(_NUMBER_WORDS[word]))
    return values


def contains_answer(text: str, task: dict) -> bool:
    if task.get("answer_type") != "number":
        answer = normalize_answer(str(task.get("answer", "")))
        return bool(answer) and answer in normalize_answer(text)

    answer = normalize_answer(str(task.get("answer", "")))
    if not answer:
        return False
    try:
        expected = float(answer)
    except ValueError:
        return False
    return any(abs(value - expected) < 1e-9 for value in _numbers(text))


def is_correct(text: str, task: dict) -> bool | None:
    answer_type = task.get("answer_type")
    if answer_type == "open":
        return None

    answer = normalize_answer(str(task.get("answer", "")))
    if not answer:
        return None

    if answer_type == "number":
        try:
            expected = float(answer)
        except ValueError:
            return None
        return any(abs(value - expected) < 1e-9 for value in _numbers(text))

    return normalize_answer(text) == answer


def looks_like_answer(text: str, task: dict) -> bool:
    normalized = normalize_text(text)
    if not normalized:
        return False
    if task.get("answer_type") == "open":
        return False
    if task.get("answer_type") == "number":
        return re.search(r"\d", normalized) is not None or bool(_numbers(normalized))
    return len(normalized) <= 80
