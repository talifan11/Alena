# API AI-агента «Совёнок»

Статус: прототип `agent-service/`, не production. Только синтетические данные.

- Код и запуск: `agent-service/README.md`
- Swagger: `http://127.0.0.1:8080/docs`
- База: SQLite, `agent-service/data/sovenok.db`

## Авторизация

Заголовок:

```
Authorization: Bearer <token>
```

В прототипе токены лежат в seed и выданы вручную. Это демо, не production-аутентификация.

| Роль | Что видит | Что может |
|---|---|---|
| Ребёнок | Свои сессии, память, задания | Создать сессию, писать, читать свою память |
| Родитель | Своего ребёнка | Читать чат, память, профиль, safety; удалять факты |
| Учитель | Свой класс | То же по ученикам класса |
| Поддержка | Ничего по умолчанию | Только через break-glass в будущем |

Учитель не видит другие классы, родитель — других детей. Все чтения сессий, памяти и профиля пишутся в `audit_log`.

## Эндпоинты

| Метод | Путь | Роль | Назначение |
|---|---|---|---|
| `GET` | `/health` | без auth | Статус, провайдер модели, demo-режим |
| `POST` | `/api/v1/auth/register` | alpha-код | Создать/получить профиль устройства |
| `GET` | `/api/v1/me` | любая | Текущий пользователь |
| `GET` | `/api/v1/tasks/{task_id}` | по доступу | Задание без ключа ответа |
| `POST` | `/api/v1/sessions` | ребёнок | Открыть/получить активную сессию по заданию |
| `POST` | `/api/v1/sessions/chat` | ребёнок | Общий чат с Совёнком |
| `POST` | `/api/v1/sessions/helper` | ребёнок | Помощник по текущему заданию без ключа ответа |
| `GET` | `/api/v1/sessions/{session_id}` | по доступу | Чат целиком |
| `POST` | `/api/v1/sessions/{session_id}/messages` | ребёнок | Отправить сообщение агенту |
| `GET` | `/api/v1/students/{student_id}/tasks` | по доступу | Выданные задания без ответов |
| `GET` | `/api/v1/students/{student_id}/sessions` | по доступу | История сессий |
| `GET` | `/api/v1/students/{student_id}/memory` | по доступу | Факты памяти |
| `GET` | `/api/v1/students/{student_id}/profile` | по доступу | Сгенерированный `profile.md` |
| `DELETE` | `/api/v1/students/{student_id}/memory/{fact_id}` | родитель, учитель | Мягко удалить факт |
| `GET` | `/api/v1/students/{student_id}/safety-events` | по доступу | События safety |
| `GET` | `/api/v1/classes/{class_id}/students` | учитель класса | Ученики класса |

`POST /sessions` принимает только `mode: "homework"`. Для свободного разговора есть отдельный `POST /sessions/chat`.

## Alpha-регистрация устройства

Публичный адрес alpha-API:

```
https://83-222-24-64.sslip.io/agent-api/api/v1
```

Приложение при первом обращении создаёт отдельный профиль:

```bash
curl -X POST https://83-222-24-64.sslip.io/agent-api/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"install_id":"uuid-устройства","name":"Алиса","grade":2,"invite_code":"sovenok-alpha"}'
```

Ответ:

```json
{"token":"...","student_id":"st_...","display_name":"Алиса"}
```

Токен хранится на телефоне и используется для всех запросов. Повторная регистрация с тем же `install_id` возвращает тот же профиль и токен. `invite_code` задаётся на сервере через `SOVENOK_ALPHA_INVITE_CODE`.

## Сценарий

### 1. Открыть сессию

```bash
curl -X POST http://127.0.0.1:8080/api/v1/sessions \
  -H "Authorization: Bearer demo-child-token" \
  -H "Content-Type: application/json" \
  -d '{"task_id":"task_apples"}'
```

Ответ — `SessionOut` с приветствием. В приветствии есть фраза, что чат и память видят учитель и родитель.

### 1а. Общий чат

```bash
curl -X POST http://127.0.0.1:8080/api/v1/sessions/chat \
  -H "Authorization: Bearer demo-child-token" \
  -H "Content-Type: application/json" \
  -d '{"grade":2}'
```

Ответ — `SessionOut` с `mode: "chat"`. Дальше сообщения отправляются в обычный `/sessions/{id}/messages`. Это свободный разговор, не проверка задания; модель отвечает коротко и по-детски. В запрос передаются последние 8 сообщений, чтобы Совёнок помнил контекст. Чат работает тренером: на общий вопрос отвечает прямо, а школьный пример или задачу не решает, а называет первый шаг и проверяет ответ ребёнка. Сексуальный контент и вопросы о модели блокируются до/после модели.

### 1б. Помощник по текущему заданию

Android вызывает этот режим, когда ребёнок нажимает «Совёнок» на экране задания. Сервер получает только название, предмет, текст задачи и класс. Ключа ответа нет — режим не проверяет ответ, а помогает разобраться.

```bash
curl -X POST http://127.0.0.1:8080/api/v1/sessions/helper \
  -H "Authorization: Bearer demo-child-token" \
  -H "Content-Type: application/json" \
  -d '{"title":"Сложение","subject":"Математика","prompt":"У Алисы было 7 яблок. Мама дала ещё 5. Сколько стало?","grade":2}'
```

Ответ — `SessionOut` с `mode: "helper"`. Дальше сообщения отправляются в обычный `/sessions/{id}/messages`. Агент задаёт наводящие вопросы и не должен выдавать готовый ответ; ответ модели дополнительно проверяется guard-ом.

### 2. Попросить подсказку

```bash
curl -X POST http://127.0.0.1:8080/api/v1/sessions/<session_id>/messages \
  -H "Authorization: Bearer demo-child-token" \
  -H "Content-Type: application/json" \
  -d '{"text":"Как решить?"}'
```

Ответ:

```json
{
  "message": {
    "id": "msg_...",
    "role": "assistant",
    "content": "Яблок стало больше или меньше?",
    "safety_flag": null,
    "created_at": "2026-12-05T12:00:00+00:00"
  },
  "session_status": "active",
  "hint_level": 1,
  "attempt": null,
  "memory_fact": null,
  "safety_event": null
}
```

### 3. Ответить

```bash
curl -X POST http://127.0.0.1:8080/api/v1/sessions/<session_id>/messages \
  -H "Authorization: Bearer demo-child-token" \
  -H "Content-Type: application/json" \
  -d '{"text":"4"}'
```

При верном ответе:

- `session_status` становится `solved`;
- `attempt.is_correct` — `true`;
- `memory_fact` — событие «Справился с заданием…»;
- задание помечается `completed`.

При неверном ответе создаётся `attempt` с `is_correct: false` и выдаётся следующая подсказка.

### 4. Посмотреть глазами родителя

```bash
curl http://127.0.0.1:8080/api/v1/sessions/<session_id> \
  -H "Authorization: Bearer demo-parent-token"

curl http://127.0.0.1:8080/api/v1/students/st_alisa/memory \
  -H "Authorization: Bearer demo-parent-token"
```

### 5. Удалить факт

```bash
curl -X DELETE http://127.0.0.1:8080/api/v1/students/st_alisa/memory/<fact_id> \
  -H "Authorization: Bearer demo-parent-token"
```

`204 No Content`. Ребёнок удалять факты не может — только просить взрослого. Это ограничение прототипа; политика удаления ещё открыта.

### 6. Профиль

```bash
curl http://127.0.0.1:8080/api/v1/students/st_alisa/profile \
  -H "Authorization: Bearer demo-parent-token"
```

Ответ:

```json
{
  "student_id": "st_alisa",
  "path": "Z:\\Concept programm\\Alena\\agent-service\\data\\students\\st_alisa\\profile.md",
  "markdown": "# Алиса\n\nПамять агента «Совёнок». Видят учитель и родитель.\n..."
}
```

`path` — абсолютный путь на машине, где запущен прототип. Файл создаётся при старте и обновляется после добавления или удаления факта. Если профиль не появился, проверь, что сервис запущен из `agent-service` и база лежит в `agent-service/data/sovenok.db`.

## Формат ответа агента

```json
{
  "message": {"id": "...", "role": "assistant", "content": "...", "safety_flag": null, "created_at": "..."},
  "session_status": "active",
  "hint_level": 1,
  "attempt": null,
  "memory_fact": null,
  "safety_event": null
}
```

`attempt`:

```json
{
  "id": "att_...",
  "session_id": "sess_...",
  "student_id": "st_alisa",
  "task_id": "task_apples",
  "answer": "4",
  "is_correct": true,
  "created_at": "..."
}
```

`safety_event`:

```json
{
  "id": "safety_...",
  "session_id": "sess_...",
  "student_id": "st_alisa",
  "kind": "self_harm",
  "severity": "high",
  "status": "open",
  "created_at": "..."
}
```

## Схема данных

SQLite, файл `agent-service/data/sovenok.db`:

| Таблица | Что хранит |
|---|---|
| `classes` | Класс и учитель |
| `users` | Роль, имя, демо-токен, класс/ребёнок |
| `students` | Ученик, класс, родитель |
| `tasks` | Задание, ключ ответа, подсказки |
| `assignments` | Кому выдано задание |
| `sessions` | Сессия ребёнка по заданию |
| `messages` | Сообщения ребёнка и агента |
| `attempts` | Попытки ответа |
| `facts` | Факты памяти, мягкое удаление |
| `safety_events` | Красные флаги |
| `audit_log` | Доступ и действия |

Ключ ответа не отдаётся в `TaskOut` и не попадает в промпт модели. Проверка ответа идёт на сервере.

## Ошибки

| Код | Когда |
|---:|---|
| `401` | Нет или неверный Bearer-токен |
| `403` | Роль или чужой класс/ребёнок |
| `404` | Нет задания, сессии или факта |
| `413` | Сообщение длиннее лимита |
| `422` | Пустое сообщение или неверное тело |
| `429` | Дневной лимит сообщений |

## Модель (Polza.ai / DeepSeek)

По умолчанию:

```
SOVENOK_LLM_PROVIDER=fake
```

Для live-режима через Polza.ai:

```
SOVENOK_LLM_PROVIDER=polza
SOVENOK_LLM_API_KEY_FILE=C:\secure\polza.key
SOVENOK_LLM_BASE_URL=https://polza.ai/api/v1
SOVENOK_LLM_MODEL=deepseek/deepseek-v4-flash
```

`SOVENOK_LLM_API_KEY` тоже поддерживается, но файл безопаснее. Старые переменные `DEEPSEEK_*` работают как алиасы. Ключ не возвращается в API и не пишется в логи.

Модель формулирует подсказку, но уровень подсказки, проверку ответа и запрет финального ответа задаёт сервер. При ошибке провайдера используется запасная подсказка. Email, телефон и ссылки перед отправкой в модель заменяются на `[скрыто]`.

## Что дальше

- Нормальная аутентификация, TLS, выдача токенов, rate limit по пользователю.
- Кабинет родителя и учителя: список сессий, профиль, safety.
- Свободный чат с отдельной safety-политикой.
- PostgreSQL и очередь вместо SQLite.
- Юридическая проверка Polza.ai/DeepSeek и 152-ФЗ до реальных детей.
