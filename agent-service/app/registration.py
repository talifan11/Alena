from __future__ import annotations

import secrets
import sqlite3

from . import repository as repo
from .utils import new_id, utcnow

ALPHA_CLASS_ID = "class_alpha"


def _ensure_alpha_class(db: sqlite3.Connection) -> None:
    db.execute(
        """
        INSERT OR IGNORE INTO classes (id, name, teacher_id)
        VALUES (?, 'Alpha', 'system')
        """,
        (ALPHA_CLASS_ID,),
    )


def register_device(
    db: sqlite3.Connection, install_id: str, name: str, grade: int
) -> dict:
    existing = repo.get_user_by_device_id(db, install_id)
    if existing is not None:
        student = repo.get_student(db, existing["child_id"])
        if student is not None:
            return {
                "token": existing["token"],
                "student_id": student["id"],
                "display_name": student["display_name"],
            }

    _ensure_alpha_class(db)
    student_id = new_id("st")
    user_id = new_id("u")
    token = secrets.token_urlsafe(32)
    now = utcnow()

    db.execute(
        """
        INSERT INTO students (id, class_id, display_name, parent_user_id)
        VALUES (?, ?, ?, NULL)
        """,
        (student_id, ALPHA_CLASS_ID, name),
    )
    db.execute(
        """
        INSERT INTO users
            (id, role, display_name, token, class_id, child_id, device_id)
        VALUES (?, 'child', ?, ?, ?, ?, ?)
        """,
        (user_id, name, token, ALPHA_CLASS_ID, student_id, install_id),
    )
    repo.add_audit(
        db,
        actor_user_id=user_id,
        action="auth.register",
        entity="student",
        entity_id=student_id,
        meta={"install_id": install_id, "grade": grade},
    )
    db.commit()
    return {
        "token": token,
        "student_id": student_id,
        "display_name": name,
    }
