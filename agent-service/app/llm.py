from __future__ import annotations

from typing import Protocol

import httpx

from .config import Settings


class LLMError(RuntimeError):
    pass


class LLMClient(Protocol):
    name: str

    def complete(
        self,
        messages: list[dict],
        tools: list[dict] | None = None,
        fallback: str = "",
    ) -> str: ...


class FakeLLM:
    name = "fake"

    def complete(
        self,
        messages: list[dict],
        tools: list[dict] | None = None,
        fallback: str = "",
    ) -> str:
        return fallback or "Давай подумаем вместе. Что уже известно в задаче?"


class DeepSeekLLM:
    def __init__(
        self,
        api_key: str,
        base_url: str,
        model: str,
        timeout: float = 30.0,
        name: str = "deepseek",
    ) -> None:
        self.name = name
        self._api_key = api_key
        self._base_url = base_url.rstrip("/")
        self._model = model
        self._timeout = timeout

    @property
    def configured(self) -> bool:
        return bool(self._api_key and self._model)

    def complete(
        self,
        messages: list[dict],
        tools: list[dict] | None = None,
        fallback: str = "",
    ) -> str:
        payload: dict = {
            "model": self._model,
            "messages": messages,
            "temperature": 0.4,
            "max_tokens": 350,
            "stream": False,
        }
        if tools:
            payload["tools"] = tools

        try:
            response = httpx.post(
                f"{self._base_url}/chat/completions",
                headers={
                    "Authorization": f"Bearer {self._api_key}",
                    "Content-Type": "application/json",
                },
                json=payload,
                timeout=self._timeout,
            )
        except httpx.HTTPError as exc:
            raise LLMError("Не удалось подключиться к DeepSeek") from exc

        if response.status_code >= 400:
            raise LLMError(f"DeepSeek вернул HTTP {response.status_code}")

        try:
            data = response.json()
            content = data["choices"][0]["message"]["content"]
        except (KeyError, IndexError, TypeError, ValueError) as exc:
            raise LLMError("DeepSeek вернул неожиданный ответ") from exc

        if not isinstance(content, str) or not content.strip():
            return fallback
        return content.strip()


def build_llm(settings: Settings) -> LLMClient:
    provider = settings.llm_provider
    if provider == "fake":
        return FakeLLM()

    if provider in ("deepseek", "polza"):
        if not settings.deepseek_api_key:
            raise LLMError(
                "API-ключ модели не задан. Укажи SOVENOK_LLM_API_KEY "
                "или SOVENOK_LLM_API_KEY_FILE с путём к файлу ключа."
            )
        if not settings.deepseek_model:
            raise LLMError("SOVENOK_LLM_MODEL не задан")
        return DeepSeekLLM(
            api_key=settings.deepseek_api_key,
            base_url=settings.deepseek_base_url,
            model=settings.deepseek_model,
            timeout=settings.deepseek_timeout,
            name=provider,
        )

    raise LLMError(f"Неизвестный провайдер модели: {provider}")
