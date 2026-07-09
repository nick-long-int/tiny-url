# Tiny URL

Сервис сокращения ссылок на Spring Boot 3, PostgreSQL, JPA и Liquibase.

## Требования

- Java 17+
- Docker и Docker Compose (для запуска через контейнеры и integration-тестов)

## Быстрый старт

Поднимает PostgreSQL и приложение:

```bash
docker compose up -d --build
```

Приложение будет доступно на `http://localhost:8080`.

## Локальная разработка

1. Запустить только базу данных:

```bash
docker compose up -d db
```

2. Запустить приложение:

```bash
./gradlew bootRun
```

По умолчанию приложение подключается к PostgreSQL на `localhost:5555` (см. `application.yaml`).

### Создание короткой ссылки

```bash
curl -X POST http://localhost:8080/api/v1/url \
  -H "Content-Type: application/json" \
  -d '{
    "url": "https://example.com/very-long-page",
    "alias": "my-link",
    "ttl": "2026-12-31T23:59:59Z"
  }'
```

Поля `alias` и `ttl` необязательны. TTL должен быть в будущем.

Пример ответа:

```json
{
  "shortUrl": "http://localhost:8080/r/my-link",
  "alias": "my-link"
}
```

### Редирект

Откройте в браузере или выполните:

```bash
curl -L http://localhost:8080/r/my-link
```

Просроченные ссылки (TTL истёк) возвращают `404 Not Found`.

## Тесты

```bash
./gradlew test
```

Integration-тесты используют Testcontainers и требуют запущенный Docker.

## Конфигурация

| Свойство | Описание | По умолчанию |
|----------|----------|--------------|
| `prefix` | Базовый URL для коротких ссылок в ответе API | `http://localhost:8080/r/` |
| `code-length` | Длина автогенерируемого кода | `7` |
| `spring.datasource.url` | JDBC URL PostgreSQL | `jdbc:postgresql://localhost:5555/urldb` |
