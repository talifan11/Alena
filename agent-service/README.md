# AI-агент «Совёнок» — прототип

Статус: **прототип, не production**. Только синтетические демо-данные.

Сервис проверяет сквозной сценарий: ребёнок открывает задание, получает сократовскую подсказку, вводит ответ, а учитель и родитель видят переписку и память.

## Что уже работает

- FastAPI + SQLite, без внешней инфраструктуры.
- Роли: ребёнок, родитель, учитель, поддержка.
- Доступ: учитель видит свой класс, родитель — своего ребёнка, поддержка — ничего.
- Задание и ключ ответа хранятся на сервере, в Android и в тексте подсказки ответа нет.
- Подсказки по ступеням, проверка ответа, запрет готового ответа.
- Helper-режим для Android: ребёнок нажимает «Совёнок» в задании, сервер получает контекст и помогает без ключа ответа.
- Общий чат: отдельная сессия, живые ответы AI без фиксированных заглушек.
- Alpha-регистрация: каждое устройство получает отдельный профиль и токен по `install_id`.
- Память: факты, профиль `profile.md` на диске, удаление родителем/учителем, аудит.
- `profile.md` лежит в `data/students/{student_id}/profile.md`; создаётся при старте и обновляется после изменения фактов. Если файла нет, перезапусти сервис или запроси `GET /api/v1/students/{id}/profile`.
- Safety: красные флаги, событие, ответ «скажи взрослому», без выдуманных телефонов.
- Адаптер Polza.ai / DeepSeek с фолбэком на детерминированную подсказку.
- 15 тестов, включая регистрацию устройства, роли, общий чат с историей, простую математику, helper-режим, safety, PII и утечку ответа.

## Быстрый старт

Нужен Python 3.11+.

```powershell
cd agent-service
python -m pip install -r requirements.txt
Copy-Item .env.example .env
.\run.ps1
```

`run.ps1` читает `.env` и запускает uvicorn. Без `.env` можно так:

```powershell
python -m uvicorn app.asgi:app --host 127.0.0.1 --port 8080
```

- API: `http://127.0.0.1:8080/api/v1`
- Swagger: `http://127.0.0.1:8080/docs`
- Health: `http://127.0.0.1:8080/health`

База создаётся в `agent-service/data/sovenok.db` и заполняется демо-данными. Чтобы начать заново, останови сервис и удали файл базы.

## Демо-аккаунты

Токены только для локального прототипа. В production их быть не должно.

| Роль | Токен | Кто |
|---|---|---|
| Учитель 2А | `demo-teacher-token` | Анна Петровна |
| Родитель Алисы | `demo-parent-token` | Ольга |
| Ребёнок Алисы | `demo-child-token` | Алиса |
| Учитель 2Б | `demo-teacher-2-token` | Мария Сергеевна |
| Родитель Марка | `demo-parent-2-token` | Иван |
| Ребёнок Марка | `demo-child-2-token` | Марк |
| Поддержка | `demo-support-token` | без доступа к детям |

Заголовок: `Authorization: Bearer <токен>`.

## Демо без HTTP

```powershell
python demo.py
```

Скрипт поднимает приложение на временной базе, проходит путь «подсказка → ответ → память» и показывает, что видит учитель.

## Сценарий вручную

```powershell
$h = @{ Authorization = "Bearer demo-child-token" }
$s = Invoke-RestMethod -Method Post -Uri http://127.0.0.1:8080/api/v1/sessions `
  -Headers $h -ContentType "application/json" `
  -Body '{"task_id":"task_apples"}'

Invoke-RestMethod -Method Post `
  -Uri "http://127.0.0.1:8080/api/v1/sessions/$($s.id)/messages" `
  -Headers $h -ContentType "application/json" `
  -Body '{"text":"Как решить?"}'

Invoke-RestMethod -Method Post `
  -Uri "http://127.0.0.1:8080/api/v1/sessions/$($s.id)/messages" `
  -Headers $h -ContentType "application/json" `
  -Body '{"text":"4"}'
```

Потом открой сессию токеном родителя или учителя:

```powershell
Invoke-RestMethod -Uri "http://127.0.0.1:8080/api/v1/sessions/$($s.id)" `
  -Headers @{ Authorization = "Bearer demo-parent-token" }
```

## Модель (Polza.ai)

По умолчанию `SOVENOK_LLM_PROVIDER=fake`: подсказки берутся из сценария, сеть не нужна.

Live-режим через Polza.ai:

```powershell
$env:SOVENOK_LLM_PROVIDER = "polza"
$env:SOVENOK_LLM_API_KEY_FILE = "C:\secure\polza.key"
$env:SOVENOK_LLM_BASE_URL = "https://polza.ai/api/v1"
$env:SOVENOK_LLM_MODEL = "deepseek/deepseek-v4-flash"
python -m uvicorn app.asgi:app --host 127.0.0.1 --port 8080
```

Ключ можно передать и через `SOVENOK_LLM_API_KEY`, но файл удобнее: он не попадает в историю команд. Старые переменные `DEEPSEEK_*` тоже поддерживаются. Ключ читается только на сервере и не возвращается в API.

Модель формулирует подсказку, но шаг и запрет ответа задаёт сервер. Если Polza недоступна, используется запасная подсказка. Ключ ответа в промпт не передаётся. Проверено живым вызовом `deepseek/deepseek-v4-flash`.

## Публичный alpha-API

Развёрнут на VPS:

```
https://83-222-24-64.sslip.io/agent-api/api/v1
```

Каждое устройство регистрируется через `/auth/register`, получает свой профиль и токен. Alpha-код задаётся `SOVENOK_ALPHA_INVITE_CODE`.

## Android

Эмулятор по умолчанию ходит на `http://10.0.2.2:8080/api/v1` — это локальный `run.ps1`.

Для телефона в той же Wi-Fi сети собери APK с адресом компьютера:

```powershell
$env:SOVENOK_AGENT_BASE_URL = "http://192.168.1.50:8080/api/v1"
gradle :app:assembleDebug
```

Сервис при этом должен слушать `0.0.0.0`, а не только `127.0.0.1`. Токен по умолчанию — демо-ребёнок `demo-child-token`; в build его можно переопределить через `SOVENOK_AGENT_TOKEN`.

## Тесты

```powershell
cd agent-service
python -m unittest discover -s tests -v
```

## Ограничения прототипа

- Демо-токены в открытом виде; нет регистрации, паролей и TLS.
- SQLite и один процесс; для класса этого достаточно, для школы — нет.
- Нет свободного чата, голоса и картинок от ребёнка.
- Нет полноценного кабинета родителя: только API.
- Нет юридически значимых согласий и production-политики хранения.
- Реальные персональные данные детей использовать нельзя.
- Polza.ai / DeepSeek: перед пилотом с детьми нужна проверка обработки данных и DPA.

## Структура

```
app/
  main.py        создание приложения
  asgi.py        точка входа uvicorn
  routes.py      HTTP API
  agent.py       сценарий задания, память, safety
  socratic.py    подсказки и проверка ответа
  safety.py      red flags, границы, output guard
  memory.py      валидатор фактов и profile.md
  llm.py         fake + Polza/DeepSeek
  repository.py  SQLite-запросы
  seed.py        демо-класс, задания, факты
tests/
  test_flow.py   сквозные сценарии
  test_units.py  проверка ответов и guard
```
