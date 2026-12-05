from __future__ import annotations

import sqlite3

from .utils import json_dumps, utcnow


def seed_demo(db: sqlite3.Connection) -> None:
    existing = db.execute("SELECT COUNT(*) AS n FROM users").fetchone()
    if existing is not None and int(existing["n"]) > 0:
        return

    now = utcnow()

    classes = [
        ("class_2a", "2А", "u_teacher_anna"),
        ("class_2b", "2Б", "u_teacher_maria"),
    ]
    db.executemany(
        "INSERT INTO classes (id, name, teacher_id) VALUES (?, ?, ?)", classes
    )

    users = [
        (
            "u_teacher_anna",
            "teacher",
            "Анна Петровна",
            "demo-teacher-token",
            "class_2a",
            None,
        ),
        (
            "u_parent_olga",
            "parent",
            "Ольга",
            "demo-parent-token",
            None,
            "st_alisa",
        ),
        (
            "u_child_alisa",
            "child",
            "Алиса",
            "demo-child-token",
            "class_2a",
            "st_alisa",
        ),
        (
            "u_teacher_maria",
            "teacher",
            "Мария Сергеевна",
            "demo-teacher-2-token",
            "class_2b",
            None,
        ),
        (
            "u_parent_ivan",
            "parent",
            "Иван",
            "demo-parent-2-token",
            None,
            "st_mark",
        ),
        (
            "u_child_mark",
            "child",
            "Марк",
            "demo-child-2-token",
            "class_2b",
            "st_mark",
        ),
        (
            "u_support",
            "support",
            "Поддержка",
            "demo-support-token",
            None,
            None,
        ),
    ]
    db.executemany(
        """
        INSERT INTO users (id, role, display_name, token, class_id, child_id)
        VALUES (?, ?, ?, ?, ?, ?)
        """,
        users,
    )

    students = [
        ("st_alisa", "class_2a", "Алиса", "u_parent_olga"),
        ("st_mark", "class_2b", "Марк", "u_parent_ivan"),
    ]
    db.executemany(
        """
        INSERT INTO students (id, class_id, display_name, parent_user_id)
        VALUES (?, ?, ?, ?)
        """,
        students,
    )

    tasks = [
        (
            "task_apples",
            "class_2a",
            "Математика",
            2,
            "Яблоки",
            "У Алисы было 7 яблок. 3 яблока она отдала другу. Сколько яблок осталось?",
            "4",
            "number",
            json_dumps(
                [
                    "Яблок стало больше или меньше?",
                    "Представь 7 яблок и убери 3. Сколько осталось?",
                    "Можно посчитать назад: 7, 6, 5, ...",
                    "Запиши пример: 7 − 3 = ?",
                ]
            ),
            now,
        ),
        (
            "task_pencils",
            "class_2b",
            "Математика",
            2,
            "Карандаши",
            "У Миши было 5 карандашей. 3 карандаша он потерял. Сколько карандашей осталось?",
            "2",
            "number",
            json_dumps(
                [
                    "Карандашей стало больше или меньше?",
                    "Представь 5 карандашей и убери 3. Сколько осталось?",
                    "Посчитай назад: 5, 4, 3, ...",
                    "Запиши пример: 5 − 3 = ?",
                ]
            ),
            now,
        ),
    ]
    db.executemany(
        """
        INSERT INTO tasks
            (id, class_id, subject, grade, title, prompt, answer, answer_type, hints_json, created_at)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """,
        tasks,
    )

    assignments = [
        ("assign_apples", "task_apples", "st_alisa", "assigned", now),
        ("assign_pencils", "task_pencils", "st_mark", "assigned", now),
    ]
    db.executemany(
        """
        INSERT INTO assignments (id, task_id, student_id, status, created_at)
        VALUES (?, ?, ?, ?, ?)
        """,
        assignments,
    )

    facts = [
        (
            "fact_alisa_dinosaurs",
            "st_alisa",
            "interest",
            "Любит динозавров",
            "teacher",
            0.9,
            "teacher_parent",
            now,
            now,
        ),
        (
            "fact_alisa_schemes",
            "st_alisa",
            "learning",
            "Лучше понимает схемы, чем длинный текст",
            "teacher",
            0.7,
            "teacher_parent",
            now,
            now,
        ),
        (
            "fact_mark_football",
            "st_mark",
            "interest",
            "Любит футбол",
            "teacher",
            0.8,
            "teacher_parent",
            now,
            now,
        ),
    ]
    db.executemany(
        """
        INSERT INTO facts
            (id, student_id, category, text, source, confidence, visibility,
             created_at, last_seen_at)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """,
        facts,
    )

    db.commit()
