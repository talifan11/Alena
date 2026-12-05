from __future__ import annotations

import sqlite3

from .utils import json_dumps, new_id, utcnow


def _one(row: sqlite3.Row | None) -> dict | None:
    return dict(row) if row is not None else None


def get_user_by_token(db: sqlite3.Connection, token: str) -> dict | None:
    row = db.execute("SELECT * FROM users WHERE token = ?", (token,)).fetchone()
    return _one(row)


def get_user(db: sqlite3.Connection, user_id: str) -> dict | None:
    row = db.execute("SELECT * FROM users WHERE id = ?", (user_id,)).fetchone()
    return _one(row)


def get_user_by_device_id(
    db: sqlite3.Connection, device_id: str
) -> dict | None:
    row = db.execute(
        "SELECT * FROM users WHERE device_id = ?", (device_id,)
    ).fetchone()
    return _one(row)


def get_class(db: sqlite3.Connection, class_id: str) -> dict | None:
    row = db.execute("SELECT * FROM classes WHERE id = ?", (class_id,)).fetchone()
    return _one(row)


def get_student(db: sqlite3.Connection, student_id: str) -> dict | None:
    row = db.execute("SELECT * FROM students WHERE id = ?", (student_id,)).fetchone()
    return _one(row)


def get_task(db: sqlite3.Connection, task_id: str) -> dict | None:
    row = db.execute("SELECT * FROM tasks WHERE id = ?", (task_id,)).fetchone()
    return _one(row)


def get_assignment(
    db: sqlite3.Connection, task_id: str, student_id: str
) -> dict | None:
    row = db.execute(
        "SELECT * FROM assignments WHERE task_id = ? AND student_id = ?",
        (task_id, student_id),
    ).fetchone()
    return _one(row)


def list_students_for_class(db: sqlite3.Connection, class_id: str) -> list[dict]:
    rows = db.execute(
        "SELECT * FROM students WHERE class_id = ? ORDER BY display_name",
        (class_id,),
    ).fetchall()
    return [dict(row) for row in rows]


def create_context_task(
    db: sqlite3.Connection,
    class_id: str,
    title: str,
    subject: str,
    prompt: str,
    grade: int,
) -> dict:
    task_id = new_id("task_ctx")
    now = utcnow()
    db.execute(
        """
        INSERT INTO tasks
            (id, class_id, subject, grade, title, prompt, answer, answer_type,
             hints_json, created_at)
        VALUES (?, ?, ?, ?, ?, ?, '', 'open', '[]', ?)
        """,
        (task_id, class_id, subject, grade, title, prompt, now),
    )
    db.commit()
    return get_task(db, task_id)  # type: ignore[return-value]


def create_assignment(
    db: sqlite3.Connection,
    task_id: str,
    student_id: str,
    status: str = "assigned",
) -> dict:
    assignment_id = new_id("assign")
    db.execute(
        """
        INSERT INTO assignments (id, task_id, student_id, status, created_at)
        VALUES (?, ?, ?, ?, ?)
        """,
        (assignment_id, task_id, student_id, status, utcnow()),
    )
    db.commit()
    return get_assignment(db, task_id, student_id)  # type: ignore[return-value]


def create_session(
    db: sqlite3.Connection, student_id: str, task_id: str, mode: str
) -> dict:
    session_id = new_id("sess")
    now = utcnow()
    db.execute(
        """
        INSERT INTO sessions (id, student_id, task_id, mode, status, hint_level, created_at, updated_at)
        VALUES (?, ?, ?, ?, 'active', 0, ?, ?)
        """,
        (session_id, student_id, task_id, mode, now, now),
    )
    db.commit()
    return get_session(db, session_id)  # type: ignore[return-value]


def get_session(db: sqlite3.Connection, session_id: str) -> dict | None:
    row = db.execute("SELECT * FROM sessions WHERE id = ?", (session_id,)).fetchone()
    return _one(row)


def find_active_session(
    db: sqlite3.Connection, student_id: str, task_id: str
) -> dict | None:
    row = db.execute(
        """
        SELECT * FROM sessions
        WHERE student_id = ? AND task_id = ? AND status = 'active'
        ORDER BY created_at DESC LIMIT 1
        """,
        (student_id, task_id),
    ).fetchone()
    return _one(row)


def update_session_hint(
    db: sqlite3.Connection, session_id: str, hint_level: int
) -> None:
    db.execute(
        "UPDATE sessions SET hint_level = ?, updated_at = ? WHERE id = ?",
        (hint_level, utcnow(), session_id),
    )
    db.commit()


def mark_session_solved(db: sqlite3.Connection, session_id: str) -> None:
    db.execute(
        "UPDATE sessions SET status = 'solved', updated_at = ? WHERE id = ?",
        (utcnow(), session_id),
    )
    db.commit()


def update_assignment_status(
    db: sqlite3.Connection, task_id: str, student_id: str, status: str
) -> None:
    db.execute(
        "UPDATE assignments SET status = ? WHERE task_id = ? AND student_id = ?",
        (status, task_id, student_id),
    )
    db.commit()


def add_message(
    db: sqlite3.Connection,
    session_id: str,
    role: str,
    content: str,
    safety_flag: str | None = None,
    meta: dict | None = None,
) -> dict:
    message_id = new_id("msg")
    now = utcnow()
    db.execute(
        """
        INSERT INTO messages (id, session_id, role, content, safety_flag, meta_json, created_at)
        VALUES (?, ?, ?, ?, ?, ?, ?)
        """,
        (
            message_id,
            session_id,
            role,
            content,
            safety_flag,
            json_dumps(meta or {}),
            now,
        ),
    )
    db.execute(
        "UPDATE sessions SET updated_at = ? WHERE id = ?", (now, session_id)
    )
    db.commit()
    return get_message(db, message_id)  # type: ignore[return-value]


def get_message(db: sqlite3.Connection, message_id: str) -> dict | None:
    row = db.execute("SELECT * FROM messages WHERE id = ?", (message_id,)).fetchone()
    return _one(row)


def set_message_safety(
    db: sqlite3.Connection, message_id: str, safety_flag: str
) -> None:
    db.execute(
        "UPDATE messages SET safety_flag = ? WHERE id = ?", (safety_flag, message_id)
    )
    db.commit()


def list_messages(db: sqlite3.Connection, session_id: str) -> list[dict]:
    rows = db.execute(
        "SELECT * FROM messages WHERE session_id = ? ORDER BY created_at, rowid",
        (session_id,),
    ).fetchall()
    return [dict(row) for row in rows]


def count_child_messages_today(db: sqlite3.Connection, student_id: str) -> int:
    today = utcnow()[:10]
    row = db.execute(
        """
        SELECT COUNT(*) AS n FROM messages m
        JOIN sessions s ON s.id = m.session_id
        WHERE s.student_id = ? AND m.role = 'child' AND substr(m.created_at, 1, 10) = ?
        """,
        (student_id, today),
    ).fetchone()
    return int(row["n"]) if row else 0


def add_attempt(
    db: sqlite3.Connection,
    session_id: str,
    student_id: str,
    task_id: str,
    answer: str,
    is_correct: bool,
) -> dict:
    attempt_id = new_id("att")
    now = utcnow()
    db.execute(
        """
        INSERT INTO attempts (id, session_id, student_id, task_id, answer, is_correct, created_at)
        VALUES (?, ?, ?, ?, ?, ?, ?)
        """,
        (attempt_id, session_id, student_id, task_id, answer, int(is_correct), now),
    )
    db.commit()
    row = db.execute("SELECT * FROM attempts WHERE id = ?", (attempt_id,)).fetchone()
    return dict(row)  # type: ignore[arg-type]


def list_tasks_for_student(db: sqlite3.Connection, student_id: str) -> list[dict]:
    rows = db.execute(
        """
        SELECT t.* FROM tasks t
        JOIN assignments a ON a.task_id = t.id
        WHERE a.student_id = ? AND a.status = 'assigned'
        ORDER BY t.created_at, t.title
        """,
        (student_id,),
    ).fetchall()
    return [dict(row) for row in rows]


def list_sessions_for_student(db: sqlite3.Connection, student_id: str) -> list[dict]:
    rows = db.execute(
        """
        SELECT s.id, s.task_id, t.title AS task_title, s.status, s.hint_level,
               s.created_at, s.updated_at
        FROM sessions s
        JOIN tasks t ON t.id = s.task_id
        WHERE s.student_id = ?
        ORDER BY s.updated_at DESC
        """,
        (student_id,),
    ).fetchall()
    return [dict(row) for row in rows]


def add_fact(
    db: sqlite3.Connection,
    student_id: str,
    category: str,
    text: str,
    source: str,
    confidence: float,
    visibility: str = "teacher_parent",
) -> dict:
    existing = db.execute(
        """
        SELECT * FROM facts
        WHERE student_id = ? AND lower(text) = lower(?) AND deleted_at IS NULL
        LIMIT 1
        """,
        (student_id, text),
    ).fetchone()
    if existing is not None:
        db.execute(
            "UPDATE facts SET last_seen_at = ? WHERE id = ?",
            (utcnow(), existing["id"]),
        )
        db.commit()
        return dict(existing)

    fact_id = new_id("fact")
    now = utcnow()
    db.execute(
        """
        INSERT INTO facts
            (id, student_id, category, text, source, confidence, visibility,
             created_at, last_seen_at, expires_at, deleted_at)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, NULL, NULL)
        """,
        (
            fact_id,
            student_id,
            category,
            text,
            source,
            confidence,
            visibility,
            now,
            now,
        ),
    )
    db.commit()
    return get_fact(db, fact_id)  # type: ignore[return-value]


def get_fact(db: sqlite3.Connection, fact_id: str) -> dict | None:
    row = db.execute("SELECT * FROM facts WHERE id = ?", (fact_id,)).fetchone()
    return _one(row)


def list_facts(db: sqlite3.Connection, student_id: str) -> list[dict]:
    rows = db.execute(
        """
        SELECT * FROM facts
        WHERE student_id = ? AND deleted_at IS NULL
        ORDER BY created_at DESC
        """,
        (student_id,),
    ).fetchall()
    return [dict(row) for row in rows]


def soft_delete_fact(
    db: sqlite3.Connection, fact_id: str, actor_user_id: str, reason: str | None
) -> bool:
    fact = get_fact(db, fact_id)
    if fact is None or fact["deleted_at"] is not None:
        return False
    now = utcnow()
    db.execute("UPDATE facts SET deleted_at = ? WHERE id = ?", (now, fact_id))
    add_audit(
        db,
        actor_user_id=actor_user_id,
        action="fact.delete",
        entity="fact",
        entity_id=fact_id,
        meta={"student_id": fact["student_id"], "reason": reason},
    )
    db.commit()
    return True


def add_safety_event(
    db: sqlite3.Connection,
    session_id: str | None,
    student_id: str,
    kind: str,
    severity: str,
    meta: dict | None = None,
) -> dict:
    event_id = new_id("safety")
    now = utcnow()
    db.execute(
        """
        INSERT INTO safety_events
            (id, session_id, student_id, kind, severity, status, created_at, meta_json)
        VALUES (?, ?, ?, ?, ?, 'open', ?, ?)
        """,
        (event_id, session_id, student_id, kind, severity, now, json_dumps(meta or {})),
    )
    db.commit()
    row = db.execute(
        "SELECT * FROM safety_events WHERE id = ?", (event_id,)
    ).fetchone()
    return dict(row)  # type: ignore[arg-type]


def list_safety_events(db: sqlite3.Connection, student_id: str) -> list[dict]:
    rows = db.execute(
        """
        SELECT * FROM safety_events
        WHERE student_id = ?
        ORDER BY created_at DESC
        """,
        (student_id,),
    ).fetchall()
    return [dict(row) for row in rows]


def add_audit(
    db: sqlite3.Connection,
    actor_user_id: str | None,
    action: str,
    entity: str,
    entity_id: str | None,
    meta: dict | None = None,
) -> None:
    db.execute(
        """
        INSERT INTO audit_log
            (id, actor_user_id, action, entity, entity_id, created_at, meta_json)
        VALUES (?, ?, ?, ?, ?, ?, ?)
        """,
        (
            new_id("audit"),
            actor_user_id,
            action,
            entity,
            entity_id,
            utcnow(),
            json_dumps(meta or {}),
        ),
    )
    db.commit()
