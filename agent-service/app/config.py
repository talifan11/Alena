from __future__ import annotations

import os
from dataclasses import dataclass
from pathlib import Path

BASE_DIR = Path(__file__).resolve().parent.parent


def _read_secret_file(path: str) -> str:
    if not path:
        return ""
    candidate = Path(path).expanduser()
    if not candidate.is_file():
        return ""
    return candidate.read_text(encoding="utf-8-sig").strip()


@dataclass(frozen=True)
class Settings:
    database_path: str
    llm_provider: str = "fake"
    deepseek_api_key: str = ""
    deepseek_base_url: str = "https://api.deepseek.com"
    deepseek_model: str = "deepseek-chat"
    deepseek_timeout: float = 30.0
    seed_demo: bool = True
    alpha_invite_code: str = "sovenok-alpha"
    max_messages_per_day: int = 40
    max_message_chars: int = 2000

    @classmethod
    def from_env(cls) -> "Settings":
        key = os.getenv("SOVENOK_LLM_API_KEY", "").strip()
        if not key:
            key = os.getenv("DEEPSEEK_API_KEY", "").strip()
        key_file = os.getenv("SOVENOK_LLM_API_KEY_FILE", "").strip()
        if not key_file:
            key_file = os.getenv("DEEPSEEK_API_KEY_FILE", "").strip()
        if not key and key_file:
            key = _read_secret_file(key_file)

        base_url = os.getenv("SOVENOK_LLM_BASE_URL", "").strip()
        if not base_url:
            base_url = os.getenv("DEEPSEEK_BASE_URL", "https://api.deepseek.com")
        model = os.getenv("SOVENOK_LLM_MODEL", "").strip()
        if not model:
            model = os.getenv("DEEPSEEK_MODEL", "deepseek-chat")
        timeout = os.getenv("SOVENOK_LLM_TIMEOUT", "").strip()
        if not timeout:
            timeout = os.getenv("DEEPSEEK_TIMEOUT", "30")

        return cls(
            database_path=os.getenv(
                "SOVENOK_DB", str(BASE_DIR / "data" / "sovenok.db")
            ),
            llm_provider=os.getenv("SOVENOK_LLM_PROVIDER", "fake").strip().lower(),
            deepseek_api_key=key,
            deepseek_base_url=base_url.rstrip("/"),
            deepseek_model=model.strip(),
            deepseek_timeout=float(timeout),
            seed_demo=os.getenv("SOVENOK_SEED_DEMO", "1").strip() == "1",
            alpha_invite_code=os.getenv(
                "SOVENOK_ALPHA_INVITE_CODE", "sovenok-alpha"
            ).strip(),
            max_messages_per_day=int(
                os.getenv("SOVENOK_MAX_MESSAGES_PER_DAY", "40")
            ),
            max_message_chars=int(os.getenv("SOVENOK_MAX_MESSAGE_CHARS", "2000")),
        )
