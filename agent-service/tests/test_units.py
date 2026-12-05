from __future__ import annotations

import unittest

from app import safety, socratic
from app.prompts import chat_messages


TASK = {
    "answer": "4",
    "answer_type": "number",
    "hints_json": "[]",
}


class SocraticTests(unittest.TestCase):
    def test_answer_variants(self) -> None:
        for text in ("4", "4 яблока", "7 - 3 = 4", "четыре"):
            self.assertTrue(socratic.is_correct(text, TASK), text)
        for text in ("14", "7 - 3", "не знаю"):
            self.assertFalse(socratic.is_correct(text, TASK), text)

    def test_short_answer_question_is_not_an_attempt(self) -> None:
        self.assertFalse(socratic.looks_like_answer("Как решить?", TASK))
        self.assertTrue(socratic.looks_like_answer("7 - 3", TASK))

    def test_helper_guard_blocks_final_answer(self) -> None:
        self.assertEqual(
            safety.guard_helper("Ответ: 12", "Что уже известно?"),
            "Что уже известно?",
        )
        self.assertEqual(
            safety.guard_helper("7 + 5 = 12", "Что уже известно?"),
            "Что уже известно?",
        )
        self.assertEqual(
            safety.guard_helper("Что уже известно?", "fallback"),
            "Что уже известно?",
        )
        self.assertEqual(
            safety.guard_chat("Я DeepSeek", "fallback"),
            "fallback",
        )

    def test_simple_math_answer(self) -> None:
        self.assertEqual(socratic.simple_math_answer("5+10"), "5 + 10 = 15")
        self.assertEqual(
            socratic.simple_math_answer("сколько будет 5 + 10?"),
            "5 + 10 = 15",
        )
        self.assertIsNone(
            socratic.simple_math_answer("у меня 5 яблок и 10 груш")
        )

    def test_chat_messages_include_history(self) -> None:
        messages = chat_messages(
            {"display_name": "Алиса"},
            2,
            "Третье",
            history=[
                {"role": "child", "content": "Первое"},
                {"role": "assistant", "content": "Второе"},
            ],
        )
        self.assertEqual(
            [message["role"] for message in messages],
            ["system", "user", "assistant", "user"],
        )
        self.assertEqual(messages[-1]["content"], "Третье")

    def test_pii_is_redacted_before_model(self) -> None:
        cleaned = safety.redact_pii(
            "Пиши на alisa@example.com или +7 999 123-45-67, сайт https://example.com"
        )
        self.assertNotIn("alisa@example.com", cleaned)
        self.assertNotIn("999", cleaned)
        self.assertNotIn("example.com", cleaned)
        self.assertIn("[скрыто]", cleaned)

    def test_guard_blocks_final_answer(self) -> None:
        self.assertEqual(
            safety.guard_hint("Правильный ответ: 4", TASK, "Подумай о вычитании"),
            "Подумай о вычитании",
        )
        self.assertEqual(
            safety.guard_hint(
                "Правильный ответ: четыре", TASK, "Подумай о вычитании"
            ),
            "Подумай о вычитании",
        )
        self.assertEqual(
            safety.guard_hint("Давай уберём 3 яблока", TASK, "fallback"),
            "Давай уберём 3 яблока",
        )


if __name__ == "__main__":
    unittest.main()
