# Совёнок

Android-приложение для младших школьников и кабинет учителя. Тёплая бумага, лесной зелёный, мёд и терракота. Kotlin + Jetpack Compose, без сторонних UI-библиотек.

## Статус

`0.0.13-alpha`, `versionCode 14`.

APK: https://github.com/talifan11/Alena/releases/tag/v0.0.13-alpha

## Что внутри

- Онбординг и интерактивная обучалка на шесть шагов.
- Главная с шестью иллюстрированными разделами.
- Задания, урок с клавиатурой и подсказкой, викторина с разбором.
- Ошибки, марафон, справочник, почемучка.
- Материалы, чат с Совой, достижения, профиль, «мой день».
- Разбор ошибки, отчёт родителю, настройки, лавка образов.
- Comfortaa + Golos Text и плоские мультяшные иллюстрации.
- Автообновление через GitHub Releases.

## Кабинет учителя

Alpha-панель: вход, класс, банк заданий, свои задания с картинками, конструктор наборов, выдача, результаты и проверка открытых ответов.

- Публичный адрес: https://83-222-24-64.sslip.io/teacher/
- Данные пока в `localStorage`, backend и синхронизация с Android ещё не подключены.
- Подробности: [docs/teacher-panel.md](docs/teacher-panel.md).

## Документация

- [docs/README.md](docs/README.md) — карта документации.
- [docs/product.md](docs/product.md) — продукт и границы alpha.
- [docs/architecture.md](docs/architecture.md) — архитектура приложения и панели.
- [docs/ai-agent.md](docs/ai-agent.md) — AI-агент: память, доступ, безопасность и MVP.
- [docs/ai-agent-api.md](docs/ai-agent-api.md) — API и схема данных прототипа.
- [docs/content.md](docs/content.md) — разделы, задания, обучалка.
- [docs/design.md](docs/design.md) — палитра, шрифты, иллюстрации.
- [docs/deploy.md](docs/deploy.md) — сборка, релизы и выгрузка.
- [docs/decisions.md](docs/decisions.md) — журнал решений.
- [docs/changelog.md](docs/changelog.md) — история версий.

## Сборка

Локально нужен JDK 17 и Android SDK 35. В CI используется Gradle 8.9 и AGP 8.7.3.

```bash
gradle :app:assembleDebug
```

APK появится в `app/build/outputs/apk/debug/app-debug.apk`.

## AI-агент

Прототип: `agent-service/` на FastAPI + SQLite, публичный alpha-API на VPS. Каждое устройство регистрируется отдельно; модель — Polza.ai (`deepseek/deepseek-v4-flash`), ключ только на сервере.

```powershell
cd agent-service
Copy-Item .env.example .env
.\run.ps1
```

API и ограничения: [agent-service/README.md](agent-service/README.md), [docs/ai-agent-api.md](docs/ai-agent-api.md).

## Релизы и обновления

Каждый пуш в `main` собирает APK в артефакты Actions. Пуш тега `v*` создаёт GitHub Release с APK.

```bash
# поднять versionCode и versionName в app/build.gradle.kts
git tag v0.0.9-alpha
git push origin v0.0.9-alpha
```

Приложение читает `https://api.github.com/repos/talifan11/Alena/releases/latest` и сравнивает тег с `BuildConfig.VERSION_NAME`. Если тег новее, показывает модалку, скачивает APK и открывает установщик.

Репозиторий должен оставаться публичным: токен в приложение не зашивается. Подпись релизов постоянная, чтобы обновление ставилось поверх предыдущей версии.

## Структура

```
app/src/main/java/com/talifan11/sovenok/
  data/      контент
  state/     состояние и навигация
  update/    проверка релизов и установка APK
  ui/        тема, компоненты, экраны
teacher-panel/   кабинет учителя, статическая SPA
agent-service/   прототип AI-агента, FastAPI + SQLite
deploy/          безопасные скрипты выгрузки
docs/            документация
```

## Безопасность

- `tokenGIT.txt`, `srv1_fleet`, keystore и пароли не коммитятся.
- Кабинет учителя на публичном URL содержит только демо-данные.
- Прототип AI-агента работает только на синтетических данных. Ключ DeepSeek хранится вне git и только на сервере.
- Реальные данные детей нельзя заливать до появления авторизации, разграничения доступа, согласий и резервных копий.
