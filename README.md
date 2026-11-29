# gradeup-learning

Сервис знаний GradeUp: темы (топики), дерево тем и карточки для повторения.
HTTP API — `/api/v1/topics`, `/api/v1/me/topics` и `/api/v1/me/repetition/cards`, порт
`30001`. Наружу не проксируется: браузерные запросы идут через nginx → `web-bff` → этот сервис.

## Стек

- Java 25, Spring Boot 4.1.1, Gradle 9.8.1
- PostgreSQL, Spring `JdbcClient`, Liquibase
- OAuth2 resource server (JWT от Keycloak)
- Error Prone + NullAway, Spotless

## API

Все запросы требуют `Authorization: Bearer <access token>`. Пользователь определяется по
claim `sub`; все операции с топиками ограничены владельцем (`owner_id`).

| Метод | Путь | Тело | Ответ |
|---|---|---|---|
| `POST` | `/api/v1/topics` | `{"parentId": "...", "title": "..."}` | `201 {"topic":{"id":"..."}}` |
| `GET` | `/api/v1/me/topics` | — | `{"topics":[{"id":"...","parentId":null,"title":"..."}]}` |
| `GET` | `/api/v1/topics/{topicId}` | — | `{"topic":{"id":"...","parentId":null,"title":"...","content":"...","version":1}}` |
| `PATCH` | `/api/v1/topics/{topicId}` | `{"title":"...", "content":"...", "version":1}` | `{"topic":{"version":2}}` |
| `DELETE` | `/api/v1/topics/{topicId}` | `{"version":1}` | `204` |
| `GET` | `/api/v1/me/repetition/cards?topicIds=...` | — | `{"cards":[{"id":"...","topicId":"...","topicTitle":"...","question":"...","answer":"..."}]}` |

`title` и `content` в `PATCH` необязательны, `version` обязательна. Устаревшая версия даёт
`409`; удаление топика с дочерними топиками тоже даёт `409`.

Ограничения полей — `TopicLimits`: `title` до 255 символов, `content` до 100 000. Превышение
даёт `400`.

`topicIds` в запросе карточек можно передать несколько раз; если параметр не указан, сервис
берёт карточки всех топиков пользователя. Карточки возвращаются в случайном порядке.

## Карточки

Карточки задаются прямо в Markdown-содержимом топика:

- однострочная: `Вопрос :: Ответ`;
- многострочная: вопрос, отдельная строка `?`, затем ответ.

Блоки разделяются пустой строкой. Заголовки, таблицы и код-блоки карточками не считаются.

У каждой карточки должен быть маркер блока в конце:

```html
<!--b:ab12cd34-->
```

Маркер — 8 символов `[0-9a-z]`. Его генерирует только UI; сервер проверяет наличие, формат и
уникальность и возвращает `400` при ошибке. Наружу карточки отдаются только в разделе
повторения: `GET /api/v1/me/repetition/cards`.

## Данные

- `topic` — дерево тем, владелец, содержимое, версия.
- `topic_card` — карточки, привязанные к топику; `block_id` уникален в пределах топика.
- `"user"` — локальный пользователь, связанный с `oauth_user_id`.
- `created_date`, `modified_date`, `version` выставляются триггерами
  `initialize_new_row` / `refresh_updated_row`.
- Оптимистичная блокировка — `@OptimisticLock`: обновление или удаление с устаревшей версией
  даёт `409`.
- Миграции — Liquibase, `migrations/postgres/changelog.yaml` + файлы в
  `migrations/postgres/changesets/<year>/`.
- Синхронизация карточек идёт в одной транзакции с обновлением топика.

## Конфигурация

| Переменная | Назначение |
|---|---|
| `POSTGRES_HOST`, `POSTGRES_PORT` | PostgreSQL. |
| `POSTGRES_USERNAME`, `POSTGRES_PASSWORD` | Реквизиты БД. |
| `HIKARI_MAX_POOL_SIZE` | Размер пула Hikari. |
| `OAUTH_ISSUER_URI` | Issuer Keycloak, например `https://gradeup1.ru/realms/gradeup`. |
| `SERVER_PORT` | Порт сервиса; в dev/prod задаётся как `30001`. |

JWT проверяется по issuer и audience `gradeup`, алгоритм `RS256`.

## Локальный запуск

Сначала опубликуйте `shared`:

```bash
(cd ../shared && ./gradlew publishToMavenLocal)
```

Поднимите инфраструктуру:

```bash
(cd ../gradeup-devops/dev && ./deploy.sh)
```

Создайте локальный конфиг из sample:

```bash
cp app/src/main/resources/application-dev.yaml.sample app/src/main/resources/application-dev.yaml
```

В dev-sample уже локальные порты (`35432`, Keycloak `38080`). Для HTTPS-запросов к Keycloak
нужно доверие dev-сертификату:

```bash
source ../gradeup-devops/dev/tls/.env
SPRING_PROFILES_ACTIVE=dev ./gradlew --no-daemon :app:bootRun
```

Liquibase накатывается при старте. Для прямого вызова API нужен Bearer JWT с issuer из
dev-конфига и audience `gradeup`; браузерные запросы идут через `web-bff`.

## Сборка и проверка

```bash
./gradlew build
./gradlew :app:compileJava
./gradlew spotlessApply
```

Тестовых исходников и CI в репозитории нет; проверка — сборка, форматирование и ручной сценарий.

## Ошибки

- `003.*` — ошибки этого сервиса, `001.*` — общие ошибки `shared`.
- Тексты — в `messages/messages_{ru,en}.properties`, оба языка обязательны.
- Формат ответа — `errorCode`, `errorMessage`, при необходимости `errorData`.

## Связанные репозитории

- [`shared`](../shared/README.md)
- [`web-bff`](../web-bff/README.md)
- [`auth`](../auth/README.md)
- [`gradeup-ui`](../gradeup-ui/README.md)
- [`gradeup-devops`](../gradeup-devops/README.md)
