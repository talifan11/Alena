from __future__ import annotations


def message_out(row: dict) -> dict:
    return {
        "id": row["id"],
        "role": row["role"],
        "content": row["content"],
        "safety_flag": row["safety_flag"],
        "created_at": row["created_at"],
    }


def session_out(row: dict, messages: list[dict]) -> dict:
    return {
        "id": row["id"],
        "student_id": row["student_id"],
        "task_id": row["task_id"],
        "mode": row["mode"],
        "status": row["status"],
        "hint_level": row["hint_level"],
        "created_at": row["created_at"],
        "updated_at": row["updated_at"],
        "messages": [message_out(message) for message in messages],
    }


def session_list_out(row: dict) -> dict:
    return {
        "id": row["id"],
        "task_id": row["task_id"],
        "task_title": row["task_title"],
        "status": row["status"],
        "hint_level": row["hint_level"],
        "created_at": row["created_at"],
        "updated_at": row["updated_at"],
    }


def task_out(row: dict) -> dict:
    return {
        "id": row["id"],
        "title": row["title"],
        "prompt": row["prompt"],
        "subject": row["subject"],
        "grade": row["grade"],
        "answer_type": row["answer_type"],
    }


def student_out(row: dict) -> dict:
    return {
        "id": row["id"],
        "display_name": row["display_name"],
        "class_id": row["class_id"],
    }


def attempt_out(row: dict) -> dict:
    return {
        "id": row["id"],
        "session_id": row["session_id"],
        "student_id": row["student_id"],
        "task_id": row["task_id"],
        "answer": row["answer"],
        "is_correct": bool(row["is_correct"]),
        "created_at": row["created_at"],
    }


def fact_out(row: dict) -> dict:
    return {
        "id": row["id"],
        "student_id": row["student_id"],
        "category": row["category"],
        "text": row["text"],
        "source": row["source"],
        "confidence": float(row["confidence"]),
        "visibility": row["visibility"],
        "created_at": row["created_at"],
        "last_seen_at": row["last_seen_at"],
    }


def safety_out(row: dict) -> dict:
    return {
        "id": row["id"],
        "session_id": row["session_id"],
        "student_id": row["student_id"],
        "kind": row["kind"],
        "severity": row["severity"],
        "status": row["status"],
        "created_at": row["created_at"],
    }


def user_out(row: dict) -> dict:
    return {
        "id": row["id"],
        "role": row["role"],
        "display_name": row["display_name"],
        "class_id": row["class_id"],
        "child_id": row["child_id"],
    }
