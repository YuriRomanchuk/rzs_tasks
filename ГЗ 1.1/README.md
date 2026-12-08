# ГЗ 1.1 — перші ендпоінти (GameStore)

## Швидкий старт

**Що зробити:** перший застосунок на Spring Boot — ендпоінти `GET /api/games` (перелік) і
`GET /api/games/{id}` (один), шари web / service / repository / domain, DTO.

**Запуск (БД немає — дані в пам'яті):**
```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

- застосунок: <http://localhost:8080/api/games>
- одна гра: <http://localhost:8080/api/games/1>

Приклади запитів — у `requests.md`. Тести:
`JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test`.
