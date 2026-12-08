# ГЗ 2.2 — Liquibase, пагінація і сортування (Product)

## Швидкий старт

**Що зробити:** схему й стартові дані веде **Liquibase** (`ddl-auto: validate`), додати
пагінацію/сортування `/page?page=&size=&sort=` (власний `PageDto`), VIEW і збережену функцію.

**Запуск (потрібен Docker):**
```bash
docker compose up -d
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

- PostgreSQL: `localhost:5432`, БД `amazonua`;
- застосунок: <http://localhost:8080/api/products/page?page=0&size=5&sort=name,asc>.

Тести (Docker має працювати): `JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test`.
Зупинити: `docker compose down`.
