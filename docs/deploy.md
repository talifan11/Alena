# Деплой

Репозиторий публичный. Токены, SSH-ключи, keystore и пароли в него не попадают. Фактические адреса, порты и доступы хранятся вне git.

## Android

Требования: JDK 17, Android SDK 35. В CI — Gradle 8.9, AGP 8.7.3.

```bash
gradle :app:assembleDebug
gradle :app:assembleRelease
```

Release-подпись берётся из переменных окружения:

- `SOVENOK_KEYSTORE`
- `SOVENOK_STORE_PASSWORD`
- `SOVENOK_KEY_ALIAS`
- `SOVENOK_KEY_PASSWORD`

Без `SOVENOK_KEYSTORE` release собирается без подписи. Для публикации нужен постоянный keystore: обновление должно ставиться поверх предыдущей версии.

## Релиз

1. Поднять `versionCode` и `versionName` в `app/build.gradle.kts`.
2. Обновить [changelog.md](changelog.md).
3. Собрать и проверить APK.
4. Поставить тег `vX.Y.Z-alpha` и запушить его.
5. GitHub Actions соберёт Release.
6. Проверить APK: `apksigner verify --print-certs`, версию через `pyaxmlparser`.
7. Проверить, что `latest` отдаёт новый тег.

```bash
git tag v0.0.9-alpha
git push origin v0.0.9-alpha
```

Приложение читает GitHub Releases и сравнивает тег с `BuildConfig.VERSION_NAME`. Если тег новее, показывает модалку и ведёт на APK.

## Зеркало APK на VPS

`deploy/vps/` — отдельный безопасный шаблон для зеркала обновлений. Скрипт пишет только в новый каталог вида `/var/www/alena`, не перезапускает сервисы и не меняет чужие конфиги. Перед запуском нужны `HOST`, `SSH_USER`, `DIR` и подтверждение пути.

## Кабинет учителя

Панель статическая, сборка не нужна.

Локально:

```bash
python -m http.server 4173 --directory teacher-panel
```

Выгрузка:

```bash
HOST=<SERVER_HOST> \
SSH_USER=<USER> \
SSH_PORT=22 \
DIR=/var/www/alena-teacher \
SSH_KEY=<SSH_KEY> \
./deploy/teacher-panel/publish.sh
```

Каталог должен заканчиваться на `/teacher`, `/alena-teacher` или `/teacher-panel`. Скрипт не удаляет файлы и не перезапускает сервисы.

Nginx: добавьте отдельный `location /teacher/` или отдельный `server` из `deploy/teacher-panel/nginx-location.conf.example`. Не меняйте чужие `server`/`location`, не перезапускайте чужие сервисы.

```bash
nginx -t
systemctl reload nginx
```

Проверьте:

- саму панель и её JS/CSS;
- что соседние сайты и прокси отвечают как раньше;
- редирект `/teacher` → `/teacher/`.

Текущий публичный адрес: https://83-222-24-64.sslip.io/teacher/

## Откат

- Перед правкой Nginx сделайте копию конфига вне `sites-enabled`.
- Перед обновлением панели сделайте копию каталога.
- При ошибке `nginx -t` верните конфиг и повторите проверку.
- Не используйте `rm -rf` для чужих каталогов.

## Чек-лист

- [ ] Версия и changelog совпадают.
- [ ] APK подписан тем же ключом.
- [ ] Секреты не попали в git.
- [ ] Панель открывается по HTTPS.
- [ ] JS/CSS/шрифты отдают 200.
- [ ] Соседние сайты не сломаны.
- [ ] Демо-данные не содержат реальных данных детей.
