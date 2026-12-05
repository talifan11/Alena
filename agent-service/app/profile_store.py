from __future__ import annotations

import sqlite3
from pathlib import Path

from . import memory
from .config import Settings

_BASE_DATA_DIR = Path(__file__).resolve().parent.parent / "data"


def profile_path(settings: Settings, student_id: str) -> Path:
    database = Path(settings.database_path)
    base = _BASE_DATA_DIR if str(database) == ":memory:" else database.parent
    return base / "students" / student_id / "profile.md"


def write_profile(
    db: sqlite3.Connection, settings: Settings, student: dict
) -> Path:
    path = profile_path(settings, student["id"])
    path.parent.mkdir(parents=True, exist_ok=True)
    markdown = memory.profile_markdown(db, student)
    temporary = path.with_name(f"{path.name}.tmp")
    temporary.write_text(markdown, encoding="utf-8")
    temporary.replace(path)
    return path


def write_all_profiles(
    db: sqlite3.Connection, settings: Settings
) -> list[Path]:
    rows = db.execute("SELECT * FROM students ORDER BY id").fetchall()
    return [write_profile(db, settings, dict(row)) for row in rows]
