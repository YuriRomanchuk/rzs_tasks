# ГЗ 2.1 — PostgreSQL + JPA (Product)

## Швидкий старт

**Що зробити:** перенести `Product` у **PostgreSQL** як `@Entity`, реалізувати репозиторій на
`JpaRepository` через адаптер (DIP), додати Testcontainers для тестів.

**Запуск (потрібен Docker):**
```bash
docker compose up -d
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

- PostgreSQL: `localhost:5432`, БД `amazonua`;
- застосунок: <http://localhost:8080/api/products>.

Тести (Docker має працювати): `JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test`.
Зупинити: `docker compose down`.
