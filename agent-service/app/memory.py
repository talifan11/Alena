from __future__ import annotations

import re
import sqlite3

from . import repository as repo

ALLOWED_CATEGORIES = {
    "interest",
    "learning",
    "emotional",
    "preference",
    "event",
    "teacher_note",
}
ALLOWED_SOURCES = {"child", "teacher", "agent", "system"}
ALLOWED_VISIBILITY = {"teacher_parent"}

_CATEGORY_LABELS = {
    "interest": "Интересы",
    "learning": "Учёба",
    "emotional": "Эмоции",
    "preference": "Предпочтения",
    "event": "События",
    "teacher_note": "Заметки учителя",
}

_EMAIL = re.compile(r"[\w.+-]+@[\w.-]+\.[A-Za-zА-Яа-я]{2,}")
_PHONE = re.compile(r"\+?\d[\d\s\-()]{8,}\d")
_URL = re.compile(r"https?://\S+|www\.\S+", re.IGNORECASE)


def validate_candidate(
    text: str,
    category: str,
    source: str,
    confidence: float,
    visibility: str = "teacher_parent",
) -> tuple[str, float]:
    cleaned = " ".join(text.split())
    if len(cleaned) < 3:
        raise ValueError("Факт слишком короткий")
    if len(cleaned) > 240:
        raise ValueError("Факт слишком длинный")
    if category not in ALLOWED_CATEGORIES:
        raise ValueError("Неизвестная категория факта")
    if source not in ALLOWED_SOURCES:
        raise ValueError("Неизвестный источник факта")
    if visibility not in ALLOWED_VISIBILITY:
        raise ValueError("Неизвестная видимость факта")
    if _EMAIL.search(cleaned) or _PHONE.search(cleaned) or _URL.search(cleaned):
        raise ValueError("В факте есть персональные данные или ссылка")
    return cleaned, max(0.0, min(1.0, float(confidence)))


def create_fact(
    db: sqlite3.Connection,
    student_id: str,
    category: str,
    text: str,
    source: str,
    confidence: float,
) -> dict:
    cleaned, clamped = validate_candidate(text, category, source, confidence)
    return repo.add_fact(
        db,
        student_id=student_id,
        category=category,
        text=cleaned,
        source=source,
        confidence=clamped,
    )


def profile_markdown(db: sqlite3.Connection, student: dict) -> str:
    facts = repo.list_facts(db, student["id"])
    lines = [
        f"# {student['display_name']}",
        "",
        "Память агента «Совёнок». Видят учитель и родитель.",
        "",
    ]
    if not facts:
        lines.append("Пока пусто.")
        return "\n".join(lines) + "\n"

    grouped: dict[str, list[str]] = {}
    for fact in facts:
        grouped.setdefault(fact["category"], []).append(fact["text"])

    for category in _CATEGORY_LABELS:
        items = grouped.get(category)
        if not items:
            continue
        lines.append(f"## {_CATEGORY_LABELS[category]}")
        for item in items:
            lines.append(f"- {item}")
        lines.append("")

    return "\n".join(lines).rstrip() + "\n"
