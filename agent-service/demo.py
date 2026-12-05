from __future__ import annotations

import os
import tempfile

from fastapi.testclient import TestClient

from app.config import Settings
from app.main import create_app


def main() -> None:
    with tempfile.TemporaryDirectory() as tmp:
        app = create_app(
            Settings(
                database_path=os.path.join(tmp, "demo.db"),
                llm_provider="fake",
                seed_demo=True,
            )
        )
        client = TestClient(app)
        child = {"Authorization": "Bearer demo-child-token"}
        teacher = {"Authorization": "Bearer demo-teacher-token"}

        session = client.post(
            "/api/v1/sessions",
            json={"task_id": "task_apples"},
            headers=child,
        ).json()

        print("=== Приветствие ===")
        print(session["messages"][0]["content"])
        print()

        for text in ("Как решить?", "4"):
            reply = client.post(
                f"/api/v1/sessions/{session['id']}/messages",
                json={"text": text},
                headers=child,
            ).json()
            print(f"Ребёнок: {text}")
            print(f"Совёнок: {reply['message']['content']}")
            print(
                f"hint_level={reply['hint_level']}, "
                f"status={reply['session_status']}, "
                f"attempt={reply['attempt']['is_correct'] if reply['attempt'] else None}"
            )
            print()

        view = client.get(
            f"/api/v1/sessions/{session['id']}", headers=teacher
        ).json()
        memory = client.get(
            "/api/v1/students/st_alisa/memory", headers=teacher
        ).json()

        print("=== Видит учитель ===")
        print(f"Сообщений в чате: {len(view['messages'])}")
        for fact in memory:
            print(f"- {fact['text']}")


if __name__ == "__main__":
    main()
