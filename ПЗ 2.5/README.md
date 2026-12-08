# Практичне заняття 2.4 — FTS у PostgreSQL + MongoDB для коментарів

**Дисципліна:** Розробка застосунків на Spring Boot
**Модуль 2:** Робота з базами даних
**Тип заняття:** практичне

## Швидкий старт

**Що зробити:** пагінація + сортування, **Postgres FTS**-пошук `/search?q=`, фільтр, VIEW і
збережена функція; тести шару репозиторію через `@DataJpaTest` + Testcontainers.

**Запуск (потрібен Docker):**
```bash
docker compose up -d
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

- PostgreSQL: `localhost:5437`, БД `amazonua_pz25`;
- MongoDB: `localhost:27019`, БД `amazonua_pz25`;
- застосунок: <http://localhost:8080/api/movies>.

Тести (Docker має працювати):
```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test
```

Зупинити контейнери: `docker compose down`.

---


## Що це

Кумулятивний проєкт до занять 2.1–2.4 для власної сутності `Movie`:

- PostgreSQL + JPA + Liquibase;
- пагінація, сортування, фільтр за жанром;
- другий seed-changeSet, VIEW `movies_top_rated`, функція `count_movies_by_genre`;
- повнотекстовий пошук PostgreSQL (FTS) за назвою, режисером і жанром;
- MongoDB для коментарів до фільмів (polyglot persistence).

## Запуск

```bash
docker compose up -d
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

- PostgreSQL: `localhost:5435`, БД `amazonua_pz24`;
- MongoDB: `localhost:27018`, БД `amazonua_pz24`;
- застосунок: `http://localhost:8080`.

Якщо `8080` зайнятий:

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run \
  -Dspring-boot.run.arguments=--server.port=8081
```

## API

| Метод | Шлях | Призначення |
|---|---|---|
| `GET` | `/api/movies` | перелік, опційно `?genre=` |
| `GET` | `/api/movies/page?page=&size=&sort=&genre=` | сторінка з метаданими |
| `GET` | `/api/movies/search?q=` | FTS-пошук за словами й релевантністю |
| `GET` | `/api/movies/top-rated` | читання VIEW `movies_top_rated` |
| `GET` | `/api/movies/count?genre=` | виклик збереженої функції |
| `GET` | `/api/movies/{id}` | один фільм |
| `POST` | `/api/movies` | створити фільм |
| `PUT` | `/api/movies/{id}` | оновити фільм |
| `DELETE` | `/api/movies/{id}` | видалити фільм |
| `GET` | `/api/movies/{id}/comments` | коментарі фільму з MongoDB |
| `POST` | `/api/movies/{id}/comments` | додати коментар (`201`) |

## FTS

Міграція `005-fts-movies.yaml` додає `movies.search_vector tsvector`, GIN-індекс і тригер, який
перераховує вектор при `INSERT`/`UPDATE` полів `title`, `director`, `genre`.

Пошук іде нативним запитом:

```sql
SELECT * FROM movies
WHERE search_vector @@ plainto_tsquery('simple', :q)
ORDER BY ts_rank(search_vector, plainto_tsquery('simple', :q)) DESC, id
```

`'simple'` не робить мовного стемінгу, але нормалізує регістр і розбиває текст на слова. Це
найбезпечніший варіант для українських даних без вбудованої конфігурації. `LIKE '%...%'` не
використовується: він шукає підрядок, не ранжує і не працює з індексом.

## Чому MongoDB

Фільм має сталу структуру — його місце в PostgreSQL. Коментарі ж можуть мати різний набір
полів (текст, оцінка, автор, дата, у майбутньому — фото чи відповіді), тому їх зручно зберігати
гнучкими документами в MongoDB. Між сховищами немає зовнішнього ключа: `movieId` у документі —
звичайне поле, а сервіс перед додаванням коментаря перевіряє, що фільм існує в PostgreSQL
(`404`, якщо ні). Узгодженість забезпечує код застосунку — це і є polyglot persistence.

## Liquibase і контрольна сума

Схему й дані веде Liquibase, `ddl-auto: validate`. Застосовані changeSet'и не можна редагувати:
Liquibase зберігає їхні checksum у `databasechangelog`, і після зміни старого файлу застосунок
впаде з помилкою невідповідності. Нові дані додаються новим changeSet'ом — як
`003-seed-more-movies.yaml`.

## Тести

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test
```

Інтеграційні тести піднімають реальні PostgreSQL і MongoDB через Testcontainers. Перевіряються
пагінація, сортування, фільтр, VIEW, функція, FTS (слово, а не підрядок; кілька слів через AND),
додавання/читання коментарів, `404` для неіснуючого фільму та `400` для некоректного рейтингу.
