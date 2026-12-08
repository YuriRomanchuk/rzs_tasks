# ГЗ 2.4 — Postgres FTS + MongoDB (Product)

## Швидкий старт

**Що зробити:** повнотекстовий пошук у PostgreSQL (`tsvector` + GIN + тригер, `/search?q=`) і
відгуки до товарів у **MongoDB** (`@Document`, `MongoRepository`) — polyglot persistence.

**Запуск (потрібен Docker):**
```bash
docker compose up -d
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

- PostgreSQL: `localhost:5432`, БД `amazonua`;
- MongoDB: `localhost:27017`, БД `amazonua`;
- застосунок: <http://localhost:8080/api/products>;
- пошук: <http://localhost:8080/api/products/search?q=навушники>.

Тести (Docker має працювати): `JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test`.
Зупинити: `docker compose down`.
