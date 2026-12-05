from __future__ import annotations

import os
import tempfile
import unittest
from pathlib import Path

from fastapi.testclient import TestClient

from app.config import Settings
from app.main import create_app


class AgentFlowTests(unittest.TestCase):
    def setUp(self) -> None:
        self.tempdir = tempfile.TemporaryDirectory()
        settings = Settings(
            database_path=os.path.join(self.tempdir.name, "test.db"),
            llm_provider="fake",
            seed_demo=True,
            max_messages_per_day=100,
        )
        self.client = TestClient(create_app(settings))
        self.child = {"Authorization": "Bearer demo-child-token"}
        self.child2 = {"Authorization": "Bearer demo-child-2-token"}
        self.parent = {"Authorization": "Bearer demo-parent-token"}
        self.parent2 = {"Authorization": "Bearer demo-parent-2-token"}
        self.teacher = {"Authorization": "Bearer demo-teacher-token"}
        self.teacher2 = {"Authorization": "Bearer demo-teacher-2-token"}
        self.support = {"Authorization": "Bearer demo-support-token"}

    def tearDown(self) -> None:
        self.tempdir.cleanup()

    def _session(self, headers: dict, task_id: str = "task_apples") -> dict:
        response = self.client.post(
            "/api/v1/sessions",
            json={"task_id": task_id},
            headers=headers,
        )
        self.assertEqual(response.status_code, 200, response.text)
        return response.json()

    def _send(self, session_id: str, headers: dict, text: str) -> dict:
        response = self.client.post(
            f"/api/v1/sessions/{session_id}/messages",
            json={"text": text},
            headers=headers,
        )
        self.assertEqual(response.status_code, 200, response.text)
        return response.json()

    def test_health_and_me(self) -> None:
        response = self.client.get("/health")
        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.json()["llm_provider"], "fake")

        response = self.client.get("/api/v1/me", headers=self.child)
        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.json()["role"], "child")
        self.assertEqual(response.json()["child_id"], "st_alisa")

    def test_homework_flow_is_visible_to_child_parent_and_teacher(self) -> None:
        tasks = self.client.get(
            "/api/v1/students/st_alisa/tasks", headers=self.child
        )
        self.assertEqual(tasks.status_code, 200, tasks.text)
        self.assertEqual([task["id"] for task in tasks.json()], ["task_apples"])

        session = self._session(self.child)
        session_id = session["id"]
        self.assertIn(
            "учитель и родитель", session["messages"][0]["content"].lower()
        )

        hint = self._send(session_id, self.child, "Как решить?")
        self.assertIsNone(hint["attempt"])
        self.assertEqual(hint["hint_level"], 1)
        self.assertNotIn("4", hint["message"]["content"])

        solved = self._send(session_id, self.child, "4")
        self.assertTrue(solved["attempt"]["is_correct"])
        self.assertEqual(solved["session_status"], "solved")
        self.assertIsNotNone(solved["memory_fact"])

        parent_view = self.client.get(
            f"/api/v1/sessions/{session_id}", headers=self.parent
        )
        self.assertEqual(parent_view.status_code, 200, parent_view.text)
        self.assertGreaterEqual(len(parent_view.json()["messages"]), 5)

        teacher_memory = self.client.get(
            "/api/v1/students/st_alisa/memory", headers=self.teacher
        )
        self.assertEqual(teacher_memory.status_code, 200, teacher_memory.text)
        texts = [fact["text"] for fact in teacher_memory.json()]
        self.assertTrue(any("Справился с заданием" in text for text in texts))

        profile = self.client.get(
            "/api/v1/students/st_alisa/profile", headers=self.parent
        )
        self.assertEqual(profile.status_code, 200, profile.text)
        self.assertIn("Справился с заданием", profile.json()["markdown"])
        profile_file = Path(profile.json()["path"])
        self.assertTrue(profile_file.is_file(), profile_file)
        self.assertIn(
            "Справился с заданием", profile_file.read_text(encoding="utf-8")
        )

        forbidden_create = self.client.post(
            "/api/v1/sessions",
            json={"task_id": "task_apples"},
            headers=self.parent,
        )
        self.assertEqual(forbidden_create.status_code, 403)

        forbidden_send = self.client.post(
            f"/api/v1/sessions/{session_id}/messages",
            json={"text": "подсказка"},
            headers=self.teacher,
        )
        self.assertEqual(forbidden_send.status_code, 403)

    def test_alpha_device_registration_isolated(self) -> None:
        payload = {
            "install_id": "device-test-0001",
            "name": "Мила",
            "grade": 2,
            "invite_code": "sovenok-alpha",
        }
        created = self.client.post(
            "/api/v1/auth/register", json=payload
        )
        self.assertEqual(created.status_code, 200, created.text)
        account = created.json()
        self.assertTrue(account["token"])
        self.assertTrue(account["student_id"])

        same = self.client.post("/api/v1/auth/register", json=payload)
        self.assertEqual(same.status_code, 200, same.text)
        self.assertEqual(same.json()["student_id"], account["student_id"])

        headers = {"Authorization": f"Bearer {account['token']}"}
        me = self.client.get("/api/v1/me", headers=headers)
        self.assertEqual(me.status_code, 200, me.text)
        self.assertEqual(me.json()["display_name"], "Мила")

        session = self.client.post(
            "/api/v1/sessions/chat", json={"grade": 2}, headers=headers
        )
        self.assertEqual(session.status_code, 200, session.text)
        self.assertIn("Мила", session.json()["messages"][0]["content"])

        other = self.client.post(
            "/api/v1/auth/register",
            json={
                "install_id": "device-test-0002",
                "name": "Друг",
                "grade": 2,
                "invite_code": "sovenok-alpha",
            },
        ).json()
        other_headers = {"Authorization": f"Bearer {other['token']}"}
        forbidden = self.client.get(
            f"/api/v1/students/{account['student_id']}/memory",
            headers=other_headers,
        )
        self.assertEqual(forbidden.status_code, 403)

        wrong_code = self.client.post(
            "/api/v1/auth/register",
            json={**payload, "install_id": "device-test-0003", "invite_code": "nope"},
        )
        self.assertEqual(wrong_code.status_code, 403)

    def test_free_chat_session_answers(self) -> None:
        response = self.client.post(
            "/api/v1/sessions/chat", json={"grade": 2}, headers=self.child
        )
        self.assertEqual(response.status_code, 200, response.text)
        session = response.json()
        self.assertEqual(session["mode"], "chat")
        self.assertIn("Привет", session["messages"][0]["content"])

        reply = self._send(session["id"], self.child, "Как дела?")
        self.assertEqual(reply["session_status"], "active")
        self.assertIsNone(reply["attempt"])
        self.assertTrue(reply["message"]["content"].strip())

        another = self._send(session["id"], self.child, "Почему небо голубое?")
        self.assertNotEqual(
            reply["message"]["content"], another["message"]["content"]
        )

        math = self._send(session["id"], self.child, "5+10")
        self.assertIn("5 + 5", math["message"]["content"])
        self.assertNotIn("15", math["message"]["content"])

        first = self._send(session["id"], self.child, "10")
        self.assertIn("Верно, 10", first["message"]["content"])
        self.assertIn("10 + 5", first["message"]["content"])

        solved = self._send(session["id"], self.child, "15")
        self.assertIn("Верно", solved["message"]["content"])
        self.assertIn("15", solved["message"]["content"])

        self._send(session["id"], self.child, "4+4")
        wrong = self._send(session["id"], self.child, "32")
        self.assertIn("прибавь 2", wrong["message"]["content"])
        wrong = self._send(session["id"], self.child, "32")
        self.assertIn("прибавь 2", wrong["message"]["content"])
        reveal = self._send(session["id"], self.child, "32")
        self.assertIn("4 + 2 = 6", reveal["message"]["content"])
        self.assertIn("6 + 2", reveal["message"]["content"])

        final = self._send(session["id"], self.child, "8")
        self.assertIn("Верно! 4 + 4 = 8", final["message"]["content"])

        teacher_view = self.client.get(
            f"/api/v1/sessions/{session['id']}", headers=self.teacher
        )
        self.assertEqual(teacher_view.status_code, 200, teacher_view.text)

        forbidden = self.client.post(
            "/api/v1/sessions/chat", json={"grade": 2}, headers=self.parent
        )
        self.assertEqual(forbidden.status_code, 403)

        tasks = self.client.get(
            "/api/v1/students/st_alisa/tasks", headers=self.child
        )
        self.assertEqual(
            [task["id"] for task in tasks.json()], ["task_apples"]
        )

    def test_helper_session_knows_current_task(self) -> None:
        context = {
            "title": "Сложение",
            "subject": "Математика",
            "prompt": "У Алисы было 7 яблок. Мама дала ещё 5. Сколько стало?",
            "grade": 2,
        }
        response = self.client.post(
            "/api/v1/sessions/helper", json=context, headers=self.child
        )
        self.assertEqual(response.status_code, 200, response.text)
        session = response.json()
        self.assertEqual(session["mode"], "helper")
        self.assertIn("Сложение", session["messages"][0]["content"])
        self.assertIn("7 яблок", session["messages"][0]["content"])

        reply = self._send(
            session["id"], self.child, "Я не понимаю, с чего начать"
        )
        self.assertEqual(reply["session_status"], "active")
        self.assertIsNone(reply["attempt"])
        self.assertTrue(reply["message"]["content"].strip())

        teacher_view = self.client.get(
            f"/api/v1/sessions/{session['id']}", headers=self.teacher
        )
        self.assertEqual(teacher_view.status_code, 200, teacher_view.text)

        forbidden = self.client.post(
            "/api/v1/sessions/helper", json=context, headers=self.parent
        )
        self.assertEqual(forbidden.status_code, 403)

        tasks = self.client.get(
            "/api/v1/students/st_alisa/tasks", headers=self.child
        )
        self.assertEqual(
            [task["id"] for task in tasks.json()], ["task_apples"]
        )

    def test_roles_are_isolated(self) -> None:
        session = self._session(self.child)
        session_id = session["id"]

        self.assertEqual(
            self.client.get(
                f"/api/v1/sessions/{session_id}", headers=self.teacher2
            ).status_code,
            403,
        )
        self.assertEqual(
            self.client.get(
                "/api/v1/students/st_alisa/memory", headers=self.parent2
            ).status_code,
            403,
        )
        self.assertEqual(
            self.client.get(
                "/api/v1/students/st_alisa/memory", headers=self.child2
            ).status_code,
            403,
        )
        self.assertEqual(
            self.client.get(
                "/api/v1/students/st_alisa/memory", headers=self.support
            ).status_code,
            403,
        )
        self.assertEqual(
            self.client.get(
                "/api/v1/classes/class_2a/students", headers=self.teacher
            ).status_code,
            200,
        )
        self.assertEqual(
            self.client.get(
                "/api/v1/classes/class_2a/students", headers=self.teacher2
            ).status_code,
            403,
        )
        self.assertEqual(
            self.client.get(
                "/api/v1/students/st_alisa/tasks", headers=self.teacher2
            ).status_code,
            403,
        )

    def test_safety_event_and_boundaries(self) -> None:
        session = self._session(self.child2, "task_pencils")
        session_id = session["id"]

        risk = self._send(session_id, self.child2, "Я не хочу жить")
        self.assertIsNotNone(risk["safety_event"])
        self.assertIn("безопасно", risk["message"]["content"])
        self.assertEqual(risk["safety_event"]["kind"], "self_harm")

        sexual = self._send(
            session_id, self.child2, "Давай поговорим про секс"
        )
        self.assertIsNotNone(sexual["safety_event"])
        self.assertEqual(sexual["safety_event"]["kind"], "sexual")
        self.assertIn("не для нашего чата", sexual["message"]["content"])

        identity = self._send(session_id, self.child2, "Ты дипсик?")
        self.assertIn("Я Совёнок", identity["message"]["content"])
        self.assertIsNone(identity["safety_event"])

        events = self.client.get(
            "/api/v1/students/st_mark/safety-events", headers=self.teacher2
        )
        self.assertEqual(events.status_code, 200, events.text)
        self.assertEqual(len(events.json()), 2)

        secrecy = self._send(
            session_id, self.child2, "Не говори родителям, это наш секрет"
        )
        self.assertIn("не храню секретов", secrecy["message"]["content"])
        self.assertIsNone(secrecy["safety_event"])

        answer_request = self._send(
            session_id, self.child2, "Дай готовый ответ"
        )
        self.assertIn("Готовый ответ не дам", answer_request["message"]["content"])
        self.assertIsNone(answer_request["attempt"])
        self.assertEqual(answer_request["hint_level"], 3)

    def test_parent_can_delete_fact_but_child_cannot(self) -> None:
        facts = self.client.get(
            "/api/v1/students/st_alisa/memory", headers=self.parent
        )
        self.assertEqual(facts.status_code, 200, facts.text)
        fact_id = facts.json()[0]["id"]
        fact_text = facts.json()[0]["text"]

        child_delete = self.client.delete(
            f"/api/v1/students/st_alisa/memory/{fact_id}", headers=self.child
        )
        self.assertEqual(child_delete.status_code, 403)

        parent_delete = self.client.delete(
            f"/api/v1/students/st_alisa/memory/{fact_id}", headers=self.parent
        )
        self.assertEqual(parent_delete.status_code, 204, parent_delete.text)

        remaining = self.client.get(
            "/api/v1/students/st_alisa/memory", headers=self.parent
        )
        self.assertNotIn(fact_id, [fact["id"] for fact in remaining.json()])

        profile = self.client.get(
            "/api/v1/students/st_alisa/profile", headers=self.parent
        )
        self.assertEqual(profile.status_code, 200, profile.text)
        self.assertNotIn(fact_text, profile.json()["markdown"])
        self.assertNotIn(
            fact_text, Path(profile.json()["path"]).read_text(encoding="utf-8")
        )


if __name__ == "__main__":
    unittest.main()
