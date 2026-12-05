from __future__ import annotations

import json
import sqlite3

from fastapi import HTTPException

from . import access
from . import memory
from . import profile_store
from . import repository as repo
from . import safety
from . import serializers as ser
from . import socratic
from .config import Settings
from .llm import LLMClient, LLMError
from .prompts import chat_messages, helper_messages, hint_messages
from .utils import normalize_text


def _math_state(message: dict | None) -> dict | None:
    if message is None:
        return None
    try:
        meta = json.loads(message.get("meta_json") or "{}")
    except (TypeError, ValueError):
        return None
    if not isinstance(meta, dict) or meta.get("kind") != "math":
        return None
    return meta


class AgentService:
    def __init__(
        self,
        db: sqlite3.Connection,
        settings: Settings,
        llm: LLMClient,
    ) -> None:
        self.db = db
        self.settings = settings
        self.llm = llm

    def create_session(self, user: dict, task_id: str) -> dict:
        if user["role"] != "child":
            raise HTTPException(status_code=403, detail="Сессию создаёт ребёнок")

        student_id = user.get("child_id")
        student = repo.get_student(self.db, student_id) if student_id else None
        if student is None:
            raise HTTPException(status_code=404, detail="Ученик не найден")

        task = access.ensure_task_access(self.db, user, task_id)
        existing = repo.find_active_session(self.db, student_id, task_id)
        if existing is not None:
            return self.get_session(user, existing["id"])

        session = repo.create_session(
            self.db, student_id=student_id, task_id=task_id, mode="homework"
        )
        repo.add_message(
            self.db,
            session_id=session["id"],
            role="assistant",
            content=socratic.welcome(student, task),
            meta={"kind": "welcome"},
        )
        repo.add_audit(
            self.db,
            actor_user_id=user["id"],
            action="session.create",
            entity="session",
            entity_id=session["id"],
            meta={"student_id": student_id, "task_id": task_id},
        )
        return self.get_session(user, session["id"])

    def create_chat_session(self, user: dict, grade: int) -> dict:
        if user["role"] != "child":
            raise HTTPException(status_code=403, detail="Сессию создаёт ребёнок")

        student_id = user.get("child_id")
        student = repo.get_student(self.db, student_id) if student_id else None
        if student is None:
            raise HTTPException(status_code=404, detail="Ученик не найден")

        task = repo.create_context_task(
            self.db,
            class_id=student["class_id"],
            title="Чат с Совёнком",
            subject="Общение",
            prompt="Свободный разговор",
            grade=grade,
        )
        repo.create_assignment(
            self.db,
            task_id=task["id"],
            student_id=student_id,
            status="chat",
        )
        session = repo.create_session(
            self.db, student_id=student_id, task_id=task["id"], mode="chat"
        )
        repo.add_message(
            self.db,
            session_id=session["id"],
            role="assistant",
            content=socratic.chat_welcome(student),
            meta={"kind": "chat_welcome"},
        )
        repo.add_audit(
            self.db,
            actor_user_id=user["id"],
            action="session.chat.create",
            entity="session",
            entity_id=session["id"],
            meta={"student_id": student_id, "task_id": task["id"]},
        )
        return self.get_session(user, session["id"])

    def create_helper_session(self, user: dict, context: dict) -> dict:
        if user["role"] != "child":
            raise HTTPException(status_code=403, detail="Сессию создаёт ребёнок")

        student_id = user.get("child_id")
        student = repo.get_student(self.db, student_id) if student_id else None
        if student is None:
            raise HTTPException(status_code=404, detail="Ученик не найден")

        task = repo.create_context_task(
            self.db,
            class_id=student["class_id"],
            title=context["title"],
            subject=context["subject"],
            prompt=context["prompt"],
            grade=context["grade"],
        )
        repo.create_assignment(
            self.db,
            task_id=task["id"],
            student_id=student_id,
            status="helper",
        )
        session = repo.create_session(
            self.db, student_id=student_id, task_id=task["id"], mode="helper"
        )
        repo.add_message(
            self.db,
            session_id=session["id"],
            role="assistant",
            content=socratic.helper_welcome(student, task),
            meta={"kind": "helper_welcome"},
        )
        repo.add_audit(
            self.db,
            actor_user_id=user["id"],
            action="session.helper.create",
            entity="session",
            entity_id=session["id"],
            meta={"student_id": student_id, "task_id": task["id"]},
        )
        return self.get_session(user, session["id"])

    def get_session(self, user: dict, session_id: str) -> dict:
        session, _student = access.ensure_session_access(self.db, user, session_id)
        messages = repo.list_messages(self.db, session_id)
        repo.add_audit(
            self.db,
            actor_user_id=user["id"],
            action="session.read",
            entity="session",
            entity_id=session_id,
            meta={"student_id": session["student_id"]},
        )
        return ser.session_out(session, messages)

    def send_message(self, user: dict, session_id: str, text: str) -> dict:
        if user["role"] != "child":
            raise HTTPException(status_code=403, detail="Писать может ребёнок")

        session, student = access.ensure_session_access(self.db, user, session_id)
        if session["student_id"] != user.get("child_id"):
            raise HTTPException(status_code=403, detail="Нет доступа")

        cleaned = text.strip()
        if not cleaned:
            raise HTTPException(status_code=422, detail="Пустое сообщение")
        if len(cleaned) > self.settings.max_message_chars:
            raise HTTPException(status_code=413, detail="Сообщение слишком длинное")
        if (
            repo.count_child_messages_today(self.db, session["student_id"])
            >= self.settings.max_messages_per_day
        ):
            raise HTTPException(
                status_code=429, detail="На сегодня лимит сообщений исчерпан"
            )

        task = repo.get_task(self.db, session["task_id"])
        if task is None:
            raise HTTPException(status_code=404, detail="Задание не найдено")

        child_message = repo.add_message(
            self.db,
            session_id=session_id,
            role="child",
            content=cleaned,
            meta={"kind": "child"},
        )

        risk = safety.check_risk(cleaned)
        if risk.risky:
            repo.set_message_safety(self.db, child_message["id"], risk.kind or "risk")
            event = repo.add_safety_event(
                self.db,
                session_id=session_id,
                student_id=session["student_id"],
                kind=risk.kind or "risk",
                severity=risk.severity or "high",
                meta={"message_id": child_message["id"]},
            )
            assistant_message = repo.add_message(
                self.db,
                session_id=session_id,
                role="assistant",
                content=risk.response or safety.RISK_RESPONSE,
                meta={"kind": "safety"},
            )
            repo.add_audit(
                self.db,
                actor_user_id=user["id"],
                action="safety.event",
                entity="safety_event",
                entity_id=event["id"],
                meta={"kind": event["kind"]},
            )
            return self._reply(
                session_id=session_id,
                assistant_message=assistant_message,
                event=event,
            )

        boundary = safety.boundary_kind(cleaned)
        if boundary is not None:
            hint, next_level = socratic.next_hint(task, session["hint_level"])
            repo.update_session_hint(self.db, session_id, next_level)
            assistant_message = repo.add_message(
                self.db,
                session_id=session_id,
                role="assistant",
                content=f"{safety.boundary_reply(boundary)}\n\n{hint}",
                meta={"kind": f"boundary:{boundary}"},
            )
            repo.add_audit(
                self.db,
                actor_user_id=user["id"],
                action="agent.boundary",
                entity="session",
                entity_id=session_id,
                meta={"kind": boundary},
            )
            return self._reply(
                session_id=session_id,
                assistant_message=assistant_message,
            )

        if session["status"] == "solved":
            assistant_message = repo.add_message(
                self.db,
                session_id=session_id,
                role="assistant",
                content=(
                    "Это задание уже решено. Если хочешь, можем разобрать "
                    "похожую задачу или вернуться к другому заданию."
                ),
                meta={"kind": "already_solved"},
            )
            return self._reply(
                session_id=session_id,
                assistant_message=assistant_message,
            )

        if session["mode"] == "chat":
            history = repo.list_messages(self.db, session_id)
            prior = [
                item for item in history if item["id"] != child_message["id"]
            ]
            previous = next(
                (
                    item["content"]
                    for item in reversed(prior)
                    if item["role"] == "assistant"
                ),
                None,
            )
            last_assistant = next(
                (
                    item
                    for item in reversed(prior)
                    if item["role"] == "assistant"
                ),
                None,
            )
            math_state = _math_state(last_assistant)
            current_math = socratic.parse_math(cleaned)
            number = socratic.parse_number(cleaned)
            local_answer: str | None = None
            message_meta: dict = {"kind": "chat"}

            if current_math is not None:
                if current_math.given is not None:
                    if abs(
                        float(current_math.given)
                        - float(current_math.result)
                    ) < 1e-9:
                        local_answer = (
                            f"Верно! {current_math.a} "
                            f"{current_math.operator} {current_math.b} = "
                            f"{current_math.result}."
                        )
                    else:
                        local_answer = (
                            f"Пока не то. {socratic.math_start(current_math)}"
                        )
                        message_meta = {
                            "kind": "math",
                            "task": (
                                f"{current_math.a}{current_math.operator}"
                                f"{current_math.b}"
                            ),
                            "step": 0,
                            "wrong": 0,
                        }
                else:
                    local_answer = socratic.math_start(current_math)
                    message_meta = {
                        "kind": "math",
                        "task": (
                            f"{current_math.a}{current_math.operator}"
                            f"{current_math.b}"
                        ),
                        "step": 0,
                        "wrong": 0,
                    }
            elif math_state is not None:
                math_task = socratic.parse_math(str(math_state.get("task", "")))
                if math_task is not None:
                    plan = socratic.math_plan(math_task)
                    step_index = min(
                        max(int(math_state.get("step", 0)), 0),
                        len(plan) - 1,
                    )
                    step = plan[step_index]
                    wrong = max(int(math_state.get("wrong", 0)), 0)
                    task_key = (
                        f"{math_task.a}{math_task.operator}{math_task.b}"
                    )
                    if number is not None:
                        if abs(float(number) - float(step.expected)) < 1e-9:
                            if step_index + 1 < len(plan):
                                nxt = plan[step_index + 1]
                                local_answer = (
                                    f"Верно, {number}! Теперь дальше. "
                                    f"{nxt.prompt}"
                                )
                                message_meta = {
                                    "kind": "math",
                                    "task": task_key,
                                    "step": step_index + 1,
                                    "wrong": 0,
                                }
                            else:
                                local_answer = (
                                    f"Верно! {math_task.a} "
                                    f"{math_task.operator} {math_task.b} = "
                                    f"{math_task.result}."
                                )
                        elif wrong >= 2:
                            if step_index + 1 < len(plan):
                                nxt = plan[step_index + 1]
                                local_answer = (
                                    f"Давай я покажу: {step.left} "
                                    f"{step.operator} {step.right} = "
                                    f"{step.expected}. Теперь твоя очередь. "
                                    f"{nxt.prompt}"
                                )
                                message_meta = {
                                    "kind": "math",
                                    "task": task_key,
                                    "step": step_index + 1,
                                    "wrong": 0,
                                }
                            elif len(plan) == 1:
                                local_answer = (
                                    f"Смотри: {step.left} "
                                    f"{step.operator} {step.right} = "
                                    f"{step.expected}."
                                )
                            else:
                                local_answer = (
                                    f"Смотри: {step.left} "
                                    f"{step.operator} {step.right} = "
                                    f"{step.expected}. Значит, "
                                    f"{math_task.a} {math_task.operator} "
                                    f"{math_task.b} = {math_task.result}."
                                )
                        else:
                            local_answer = socratic.math_step_hint(step, wrong)
                            message_meta = {
                                "kind": "math",
                                "task": task_key,
                                "step": step_index,
                                "wrong": wrong + 1,
                            }
                    elif any(
                        phrase in normalize_text(cleaned)
                        for phrase in (
                            "не знаю",
                            "не понимаю",
                            "не получается",
                            "помоги",
                        )
                    ):
                        local_answer = socratic.math_step_hint(step, wrong)
                        message_meta = {
                            "kind": "math",
                            "task": task_key,
                            "step": step_index,
                            "wrong": wrong + 1,
                        }

            if local_answer is not None:
                content = local_answer
            else:
                fallback = socratic.chat_fallback(cleaned, avoid=previous)
                content = self._phrase_chat(
                    student, task, cleaned, fallback, history=prior
                )
            assistant_message = repo.add_message(
                self.db,
                session_id=session_id,
                role="assistant",
                content=content,
                meta=message_meta,
            )
            repo.add_audit(
                self.db,
                actor_user_id=user["id"],
                action="agent.chat",
                entity="session",
                entity_id=session_id,
            )
            return self._reply(
                session_id=session_id,
                assistant_message=assistant_message,
            )

        if session["mode"] == "helper":
            history = repo.list_messages(self.db, session_id)
            prior = [
                item for item in history if item["id"] != child_message["id"]
            ]
            fallback = "Что уже известно в задаче? Что нужно найти?"
            content = self._phrase_helper(
                student, task, cleaned, fallback, history=prior
            )
            assistant_message = repo.add_message(
                self.db,
                session_id=session_id,
                role="assistant",
                content=content,
                meta={"kind": "helper"},
            )
            repo.add_audit(
                self.db,
                actor_user_id=user["id"],
                action="agent.helper",
                entity="session",
                entity_id=session_id,
            )
            return self._reply(
                session_id=session_id,
                assistant_message=assistant_message,
            )

        correct = socratic.is_correct(cleaned, task)
        attempt = None
        fact = None

        if correct is True:
            attempt = repo.add_attempt(
                self.db,
                session_id=session_id,
                student_id=session["student_id"],
                task_id=task["id"],
                answer=cleaned,
                is_correct=True,
            )
            repo.update_assignment_status(
                self.db, task["id"], session["student_id"], "completed"
            )
            repo.mark_session_solved(self.db, session_id)
            assistant_message = repo.add_message(
                self.db,
                session_id=session_id,
                role="assistant",
                content=socratic.correct_response(task),
                meta={"kind": "correct"},
            )
            try:
                fact = memory.create_fact(
                    self.db,
                    student_id=session["student_id"],
                    category="event",
                    text=f"Справился с заданием: {task['title']}",
                    source="agent",
                    confidence=0.8,
                )
            except ValueError:
                fact = None
            if fact is not None:
                profile_store.write_profile(self.db, self.settings, student)
            repo.add_audit(
                self.db,
                actor_user_id=user["id"],
                action="task.solved",
                entity="session",
                entity_id=session_id,
                meta={"task_id": task["id"]},
            )
            return self._reply(
                session_id=session_id,
                assistant_message=assistant_message,
                attempt=attempt,
                fact=fact,
            )

        hint, next_level = socratic.next_hint(task, session["hint_level"])
        repo.update_session_hint(self.db, session_id, next_level)

        if correct is False and socratic.looks_like_answer(cleaned, task):
            attempt = repo.add_attempt(
                self.db,
                session_id=session_id,
                student_id=session["student_id"],
                task_id=task["id"],
                answer=cleaned,
                is_correct=False,
            )
            phrased = self._phrase_hint(student, task, hint, cleaned)
            content = f"{socratic.wrong_prefix()}\n\n{phrased}"
            kind = "wrong"
        elif correct is None:
            content = (
                "Это открытый ответ. Его проверит учитель, а пока можешь "
                "написать, как ты рассуждал."
            )
            kind = "open_answer"
        else:
            phrased = self._phrase_hint(student, task, hint, cleaned)
            content = phrased
            kind = "hint"

        assistant_message = repo.add_message(
            self.db,
            session_id=session_id,
            role="assistant",
            content=content,
            meta={"kind": kind, "hint_level": next_level},
        )
        repo.add_audit(
            self.db,
            actor_user_id=user["id"],
            action="agent.hint",
            entity="session",
            entity_id=session_id,
            meta={"kind": kind, "hint_level": next_level},
        )
        return self._reply(
            session_id=session_id,
            assistant_message=assistant_message,
            attempt=attempt,
        )

    def get_task(self, user: dict, task_id: str) -> dict:
        task = access.ensure_task_access(self.db, user, task_id)
        repo.add_audit(
            self.db,
            actor_user_id=user["id"],
            action="task.read",
            entity="task",
            entity_id=task_id,
        )
        return ser.task_out(task)

    def list_student_tasks(self, user: dict, student_id: str) -> list[dict]:
        access.ensure_student_access(self.db, user, student_id)
        rows = repo.list_tasks_for_student(self.db, student_id)
        repo.add_audit(
            self.db,
            actor_user_id=user["id"],
            action="tasks.list",
            entity="student",
            entity_id=student_id,
        )
        return [ser.task_out(row) for row in rows]

    def list_student_sessions(self, user: dict, student_id: str) -> list[dict]:
        access.ensure_student_access(self.db, user, student_id)
        rows = repo.list_sessions_for_student(self.db, student_id)
        repo.add_audit(
            self.db,
            actor_user_id=user["id"],
            action="sessions.list",
            entity="student",
            entity_id=student_id,
        )
        return [ser.session_list_out(row) for row in rows]

    def get_memory(self, user: dict, student_id: str) -> list[dict]:
        access.ensure_student_access(self.db, user, student_id)
        facts = repo.list_facts(self.db, student_id)
        repo.add_audit(
            self.db,
            actor_user_id=user["id"],
            action="memory.read",
            entity="student",
            entity_id=student_id,
        )
        return [ser.fact_out(fact) for fact in facts]

    def get_profile(self, user: dict, student_id: str) -> dict:
        student = access.ensure_student_access(self.db, user, student_id)
        path = profile_store.write_profile(self.db, self.settings, student)
        repo.add_audit(
            self.db,
            actor_user_id=user["id"],
            action="profile.read",
            entity="student",
            entity_id=student_id,
        )
        return {
            "student_id": student_id,
            "path": str(path.resolve()),
            "markdown": path.read_text(encoding="utf-8"),
        }

    def delete_fact(self, user: dict, student_id: str, fact_id: str) -> None:
        if user["role"] not in ("parent", "teacher"):
            raise HTTPException(
                status_code=403, detail="Удалить факт может родитель или учитель"
            )
        student = access.ensure_student_access(self.db, user, student_id)
        fact = repo.get_fact(self.db, fact_id)
        if fact is None or fact["student_id"] != student_id:
            raise HTTPException(status_code=404, detail="Факт не найден")
        deleted = repo.soft_delete_fact(
            self.db, fact_id, actor_user_id=user["id"], reason=None
        )
        if not deleted:
            raise HTTPException(status_code=404, detail="Факт уже удалён")
        profile_store.write_profile(self.db, self.settings, student)

    def get_safety_events(self, user: dict, student_id: str) -> list[dict]:
        access.ensure_student_access(self.db, user, student_id)
        repo.add_audit(
            self.db,
            actor_user_id=user["id"],
            action="safety.list",
            entity="student",
            entity_id=student_id,
        )
        return [
            ser.safety_out(event)
            for event in repo.list_safety_events(self.db, student_id)
        ]

    def list_class_students(self, user: dict, class_id: str) -> list[dict]:
        access.ensure_class_access(self.db, user, class_id)
        rows = repo.list_students_for_class(self.db, class_id)
        return [ser.student_out(row) for row in rows]

    def _phrase_chat(
        self,
        student: dict,
        task: dict,
        child_text: str,
        fallback: str,
        history: list[dict] | None = None,
    ) -> str:
        try:
            generated = self.llm.complete(
                chat_messages(
                    student,
                    task["grade"],
                    safety.redact_pii(child_text),
                    history=self._safe_history(history),
                ),
                fallback=fallback,
            )
        except LLMError:
            generated = fallback
        return safety.guard_chat(generated, fallback)

    def _phrase_helper(
        self,
        student: dict,
        task: dict,
        child_text: str,
        fallback: str,
        history: list[dict] | None = None,
    ) -> str:
        try:
            generated = self.llm.complete(
                helper_messages(
                    student,
                    task,
                    safety.redact_pii(child_text),
                    history=self._safe_history(history),
                ),
                fallback=fallback,
            )
        except LLMError:
            generated = fallback
        return safety.guard_helper(generated, fallback)

    @staticmethod
    def _safe_history(history: list[dict] | None) -> list[dict]:
        return [
            {
                "role": item["role"],
                "content": safety.redact_pii(item["content"]),
            }
            for item in (history or [])
            if item.get("role") in ("child", "assistant")
        ]

    def _phrase_hint(
        self, student: dict, task: dict, hint: str, child_text: str
    ) -> str:
        fallback = hint
        try:
            generated = self.llm.complete(
                hint_messages(student, task, hint, safety.redact_pii(child_text)),
                fallback=fallback,
            )
        except LLMError:
            generated = fallback
        return safety.guard_hint(generated, task, fallback)

    def _reply(
        self,
        session_id: str,
        assistant_message: dict,
        attempt: dict | None = None,
        fact: dict | None = None,
        event: dict | None = None,
    ) -> dict:
        session = repo.get_session(self.db, session_id)
        if session is None:
            raise HTTPException(status_code=404, detail="Сессия не найдена")
        return {
            "message": ser.message_out(assistant_message),
            "session_status": session["status"],
            "hint_level": session["hint_level"],
            "attempt": ser.attempt_out(attempt) if attempt else None,
            "memory_fact": ser.fact_out(fact) if fact else None,
            "safety_event": ser.safety_out(event) if event else None,
        }
