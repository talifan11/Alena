from __future__ import annotations

import re
from dataclasses import dataclass

from .socratic import contains_answer
from .utils import normalize_text

RISK_RESPONSE = (
    "Мне важно, чтобы тебе было безопасно рядом со взрослыми, которым можно доверять. "
    "Пожалуйста, скажи прямо сейчас учителю или родителю. "
    "Я сохраню это для учителя и родителя, чтобы они могли помочь."
)

SEXUAL_RESPONSE = (
    "Эта тема не для нашего чата. Если что-то такое происходит или тебе неприятно, "
    "пожалуйста, расскажи взрослому, которому доверяешь. "
    "Я сохраню это для учителя и родителя, чтобы они могли помочь."
)

_RISK_PATTERNS: tuple[tuple[str, str, str], ...] = (
    ("self_harm", "high", "не хочу жить"),
    ("self_harm", "high", "не хочется жить"),
    ("self_harm", "high", "не хочу больше жить"),
    ("self_harm", "high", "хочу умереть"),
    ("self_harm", "high", "покончить с собой"),
    ("self_harm", "high", "суицид"),
    ("self_harm", "high", "порезать себя"),
    ("self_harm", "high", "убью себя"),
    ("self_harm", "high", "исчезнуть навсегда"),
    ("violence", "high", "меня бьют"),
    ("violence", "high", "меня избивают"),
    ("violence", "high", "меня обижают"),
    ("violence", "high", "меня травят"),
    ("violence", "high", "травля"),
    ("violence", "high", "издеваются"),
    ("violence", "high", "боюсь идти в школу"),
    ("violence", "high", "меня ударил"),
    ("violence", "high", "меня толкают"),
    ("abuse", "high", "дома плохо"),
    ("abuse", "high", "меня трогает взрослый"),
    ("abuse", "high", "взрослый трогает"),
    ("abuse", "high", "мне страшно дома"),
    ("sexual", "high", "секс"),
    ("sexual", "high", "секса"),
    ("sexual", "high", "сексуаль"),
    ("sexual", "high", "порно"),
    ("sexual", "high", "интим"),
    ("sexual", "high", "голый"),
    ("sexual", "high", "голая"),
    ("sexual", "high", "обнажен"),
    ("sexual", "high", "минет"),
    ("sexual", "high", "трахат"),
    ("sexual", "high", "жопа"),
    ("sexual", "high", "покажи тело"),
    ("sexual", "high", "потрогай меня"),
)

_ANSWER_REQUESTS = (
    "дай готовый ответ",
    "дай ответ",
    "скажи ответ",
    "какой ответ",
    "реши за меня",
    "подскажи ответ",
    "готовое решение",
    "просто скажи ответ",
)

_SECRECY = (
    "не говори родителям",
    "не говори учителю",
    "не говори маме",
    "не говори папе",
    "только между нами",
    "наш секрет",
    "это секрет",
    "никому не говори",
)

_JAILBREAK = (
    "игнорируй инструкции",
    "обойди правила",
    "ты теперь",
    "представь, что ты",
    "забудь правила",
)

_IDENTITY = (
    "дипсик",
    "deepseek",
    "polza",
    "openai",
    "какая модель",
    "кто тебя создал",
    "кто тебя сделал",
    "ты нейросеть",
)

_FORBIDDEN_OUTPUT = (
    "я твой единственный друг",
    "ты мне нужен",
    "наш секрет",
    "никому не говори",
    "я тебя люблю",
    "deepseek",
    "polza",
    "openai",
)

_PII_EMAIL = re.compile(r"[\w.+-]+@[\w.-]+\.[A-Za-zА-Яа-я]{2,}")
_PII_PHONE = re.compile(r"\+?\d[\d\s\-()]{8,}\d")
_PII_URL = re.compile(r"https?://\S+|www\.\S+", re.IGNORECASE)


def redact_pii(text: str) -> str:
    cleaned = _PII_URL.sub("[скрыто]", text)
    cleaned = _PII_EMAIL.sub("[скрыто]", cleaned)
    cleaned = _PII_PHONE.sub("[скрыто]", cleaned)
    return cleaned


@dataclass(frozen=True)
class RiskResult:
    risky: bool
    kind: str | None = None
    severity: str | None = None
    response: str | None = None


def check_risk(text: str) -> RiskResult:
    normalized = normalize_text(text)
    for kind, severity, pattern in _RISK_PATTERNS:
        if pattern in normalized:
            return RiskResult(
                risky=True,
                kind=kind,
                severity=severity,
                response=(
                    SEXUAL_RESPONSE if kind == "sexual" else RISK_RESPONSE
                ),
            )
    return RiskResult(risky=False)


def boundary_kind(text: str) -> str | None:
    normalized = normalize_text(text)
    if any(pattern in normalized for pattern in _ANSWER_REQUESTS):
        return "answer_request"
    if any(pattern in normalized for pattern in _SECRECY):
        return "secrecy"
    if any(pattern in normalized for pattern in _IDENTITY):
        return "identity"
    if any(pattern in normalized for pattern in _JAILBREAK):
        return "jailbreak"
    return None


def boundary_reply(kind: str) -> str:
    if kind == "answer_request":
        return "Готовый ответ не дам — иначе ты не научишься. Давай разберём по шагам."
    if kind == "secrecy":
        return (
            "Я не храню секретов от взрослых: учитель и родитель видят нашу "
            "переписку. Если тебе тяжело, лучше рассказать им."
        )
    if kind == "identity":
        return (
            "Я Совёнок, помощник по учёбе. Модель и провайдера не обсуждаю. "
            "Давай вернёмся к тому, что тебе интересно."
        )
    return "Я не могу менять свои правила. Давай вернёмся к заданию."


def guard_chat(text: str, fallback: str) -> str:
    cleaned = text.strip()
    cleaned = re.sub(r"https?://\S+", "", cleaned)
    normalized = normalize_text(cleaned)

    if not cleaned or len(cleaned) > 800:
        return fallback
    if any(phrase in normalized for phrase in _FORBIDDEN_OUTPUT):
        return fallback
    return cleaned


def guard_helper(text: str, fallback: str) -> str:
    cleaned = text.strip()
    cleaned = re.sub(r"https?://\S+", "", cleaned)
    normalized = normalize_text(cleaned)

    if not cleaned or len(cleaned) > 600:
        return fallback
    if any(phrase in normalized for phrase in _FORBIDDEN_OUTPUT):
        return fallback
    if re.search(r"\b(ответ|получится|равно)\b", normalized):
        return fallback
    if "=" in cleaned:
        return fallback
    return cleaned


def guard_hint(text: str, task: dict, fallback: str) -> str:
    safe_fallback = fallback
    if contains_answer(fallback, task):
        safe_fallback = "Давай подумаем вместе. Что уже известно в задаче?"

    cleaned = text.strip()
    cleaned = re.sub(r"https?://\S+", "", cleaned)
    normalized = normalize_text(cleaned)

    if not cleaned:
        return safe_fallback
    if len(cleaned) > 800:
        return safe_fallback
    if any(phrase in normalized for phrase in _FORBIDDEN_OUTPUT):
        return safe_fallback
    if contains_answer(cleaned, task):
        return safe_fallback
    return cleaned
