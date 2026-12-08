# ГЗ 1.2 — CRUD товарів (AmazonUA: backend + UI)

## Швидкий старт

**Що зробити:** повний CRUD товарів (`GET` список, `GET /{id}`, `POST`, `PUT /{id}`,
`DELETE /{id}`) + фільтр за категорією; бекенд на Spring Boot, простий UI на React/Vite.

**Запуск бекенду (БД немає — дані в пам'яті):**
```bash
cd backend
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

- API: <http://localhost:8080/api/products>

**Запуск UI (за бажанням):**
```bash
cd frontend
npm install
npm run dev
```

- UI: <http://localhost:5173> (проксі на бекенд `8080`).

Приклади запитів — у `requests.md`. Тести бекенду:
`cd backend && JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test`.

> У корені також є `./mvnw` — це той самий бекенд; можна запускати і звідси.
