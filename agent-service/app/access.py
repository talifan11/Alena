from __future__ import annotations

import sqlite3

from fastapi import HTTPException

from . import repository as repo


def _forbidden() -> HTTPException:
    return HTTPException(status_code=403, detail="Нет доступа")


def _not_found() -> HTTPException:
    return HTTPException(status_code=404, detail="Не найдено")


def can_access_student(
    db: sqlite3.Connection, user: dict, student: dict
) -> bool:
    role = user["role"]
    if role in ("child", "parent"):
        return user.get("child_id") == student["id"]
    if role == "teacher":
        school_class = repo.get_class(db, student["class_id"])
        return school_class is not None and school_class["teacher_id"] == user["id"]
    return False


def ensure_student_access(
    db: sqlite3.Connection, user: dict, student_id: str
) -> dict:
    student = repo.get_student(db, student_id)
    if student is None:
        raise _not_found()
    if not can_access_student(db, user, student):
        raise _forbidden()
    return student


def ensure_session_access(
    db: sqlite3.Connection, user: dict, session_id: str
) -> tuple[dict, dict]:
    session = repo.get_session(db, session_id)
    if session is None:
        raise _not_found()
    student = ensure_student_access(db, user, session["student_id"])
    return session, student


def ensure_task_access(
    db: sqlite3.Connection, user: dict, task_id: str
) -> dict:
    task = repo.get_task(db, task_id)
    if task is None:
        raise _not_found()

    role = user["role"]
    if role == "teacher":
        school_class = repo.get_class(db, task["class_id"])
        if school_class is not None and school_class["teacher_id"] == user["id"]:
            return task
        raise _forbidden()

    if role in ("child", "parent"):
        student_id = user.get("child_id")
        student = repo.get_student(db, student_id) if student_id else None
        if student is None or student["class_id"] != task["class_id"]:
            raise _forbidden()
        if repo.get_assignment(db, task_id, student_id) is None:
            raise _forbidden()
        return task

    raise _forbidden()


def ensure_class_access(
    db: sqlite3.Connection, user: dict, class_id: str
) -> dict:
    school_class = repo.get_class(db, class_id)
    if school_class is None:
        raise _not_found()
    if user["role"] != "teacher" or school_class["teacher_id"] != user["id"]:
        raise _forbidden()
    return school_class
