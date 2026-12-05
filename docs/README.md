# Документация «Совёнка»

Статус: alpha. Актуально на 5 декабря 2026 года. Версия приложения: `0.0.11-alpha`, `versionCode 12`.

## Карта документов

- [product.md](product.md) — продукт, аудитория, сценарии и границы alpha.
- [architecture.md](architecture.md) — Android-приложение, кабинет учителя, обновления и хранение данных.
- [ai-agent.md](ai-agent.md) — персональный AI-агент: память, доступ, безопасность и MVP.
- [ai-agent-api.md](ai-agent-api.md) — API, роли, схема данных и запуск прототипа.
- [content.md](content.md) — разделы, задания, обучалка, марафоны и правила контента.
- [design.md](design.md) — палитра, шрифты, иллюстрации и компоненты.
- [teacher-panel.md](teacher-panel.md) — кабинет учителя: экраны, данные, localStorage, ограничения.
- [deploy.md](deploy.md) — сборка APK, релизы, VPS и выгрузка панели.
- [decisions.md](decisions.md) — журнал продуктовых и технических решений.
- [changelog.md](changelog.md) — выпуски `0.0.1`–`0.0.11` и alpha-панели.

## Правила

- Репозиторий публичный. Токены, SSH-ключи, keystore и пароли не коммитятся.
- Фактические адреса, порты и доступы к серверу хранятся вне git.
- Демо-данные не должны содержать реальные персональные данные детей.
- Перед релизом обновляются `changelog.md` и версия в `app/build.gradle.kts`.
- Если решение меняет продукт или архитектуру, оно добавляется в `decisions.md`.

## Быстрые ссылки

- APK: https://github.com/talifan11/Alena/releases/tag/v0.0.11-alpha
- Кабинет учителя: https://83-222-24-64.sslip.io/teacher/
- Корневой README: [../README.md](../README.md)
