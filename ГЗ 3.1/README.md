# Заняття 3.1 (самостійна робота) — пошук власної сутності `Movie` через OpenSearch

## Швидкий старт

**Що зробити:** заіндексувати `Movie` в **OpenSearch** і зробити пошук `/search/external?q=...`
з ранжуванням за релевантністю (OpenSearch — окреме сховище, його треба синхронізувати).

**Запуск (потрібен Docker):**
```bash
docker compose up -d
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

- PostgreSQL: `localhost:5439`, MongoDB: `localhost:27021`, OpenSearch: `http://localhost:9200`;
- застосунок: <http://localhost:8080>.
- Перевірка: `curl "http://localhost:8080/api/movies/search/external?q=Нолан"`.

Тести (Docker має працювати): `JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test`.
Зупинити: `docker compose down`.

---

Реалізація самостійної роботи до заняття 3.1 на **власній предметній області** (фільмотека).
Проєкт кумулятивний: PostgreSQL + JPA + Liquibase, пагінація/сортування/фільтр, Postgres FTS,
MongoDB-коментарі (Модуль 2) — і доданий **OpenSearch** для зовнішнього повнотекстового пошуку.

## Що реалізовано

- OpenSearch піднято в `docker-compose.yml` (`opensearchproject/opensearch:2.17.1`,
  `discovery.type=single-node`, security вимкнено для навчання).
- Підключено офіційний клієнт `org.opensearch.client:opensearch-java`, біна `OpenSearchClient`
  (`OpenSearchConfig`, адреса з `application.yaml`).
- Порт `MovieSearchIndex` (інтерфейс) — сервіс залежить від абстракції, а не від OpenSearch:
  - `index(Movie)`, `delete(Long)`, `reindexAll(List<Movie>)`, `search(String)`;
  - реалізація `OpenSearchMovieIndex` поверх клієнта (`search` — запит `multi_match` по полях
    `title`, `director`, `genre`, результати в порядку релевантності);
  - заглушка `NoOpMovieSearchIndex` активна при `amazonua.opensearch.enabled=false`
    (використовується в інтеграційних тестах, щоб не піднімати OpenSearch).
- Індексація:
  - при старті `OpenSearchIndexRunner` бере `repository.findAll()` і перебудує індекс;
  - у сервісі `create`/`update` фільм індексується одразу, `delete` — прибирає документ з індексу.
- Ендпоінт `GET /api/movies/search/external?q=...` — бере id з OpenSearch, дістає фільми з
  PostgreSQL і повертає їх **у порядку релевантності рушія**.
  (Наявний `GET /api/movies/search?q=...` лишається пошуком через Postgres FTS.)

## Postgres FTS vs OpenSearch: коли що

| Критерій | Postgres FTS (`tsvector`/`tsquery`) | OpenSearch |
|---|---|---|
| Де живе пошук | у тій самій БД, що й дані | окреме сховище (індекс) |
| Релевантність | базова (`ts_rank`) | гнучка (`match`/`multi_match`, бусти, аналізатори) |
| Підсвітка збігів / автодоповнення | вручну | вбудовано (highlight, suggester) |
| Агрегації/фасети | через SQL, обмежено | нативно |
| Масштаб на великих обсягах | обмежений | високий (шардинг, репліки) |
| Узгодженість даних | завжди актуальні | **eventual** — потрібна синхронізація/індексація |
| Інфраструктура | нічого додаткового | окремий кластер + клієнт |

Для навчального каталогу фільмів (десятки–сотні записів, простий пошук за словом) **достатньо
Postgres FTS** — він не потребує окремого сховища й завжди актуальний. OpenSearch доречний, коли
потрібні якісна релевантність, підсвітка, автодоповнення, фасети й масштабування на великих
обсягах — ціною окремої інфраструктури та синхронізації індексу.

## Запуск

```bash
docker compose up -d
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

- PostgreSQL: `localhost:5439`, БД `amazonua_gz31`;
- MongoDB: `localhost:27021`, БД `amazonua_gz31`;
- OpenSearch: `http://localhost:9200`;
- застосунок: `http://localhost:8080`.

Перевірка:

```bash
curl http://localhost:9200/_cluster/health
curl "http://localhost:9200/movies/_count"
curl "http://localhost:8080/api/movies/search/external?q=Нолан"
```

Вимкнути OpenSearch (застосунок працюватиме з заглушкою):

```bash
AMAZONUA_OPENSEARCH_ENABLED=false JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

## Тести

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test
```

Інтеграційні тести Postgres/Mongo йдуть через Testcontainers; OpenSearch у них вимкнено
(`amazonua.opensearch.enabled=false`), тому достатньо Docker. Наскрізну роботу OpenSearch
перевіряйте запитами з `requests.md` при `docker compose up -d`.
