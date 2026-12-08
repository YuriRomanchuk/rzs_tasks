# Заняття 3.2 (самостійна робота) — два сервіси + outbox для `Movie`

## Швидкий старт

**Що зробити:** спроєктувати поділ застосунку `Movie` на два сервіси (`movie-catalog-service` +
`movie-search-service`) і механізм синхронізації **transactional outbox + cron**.

**Запускати нічого не треба** — це проєктне завдання (документ). Код за цим планом пишеться на
практичному 3.3. Усі деталі (схема сервісів, DDL таблиці `outbox`, цикл доставки, компроміси) —
нижче в цьому файлі.

---

Проєктне завдання (підготовка до практичного 3.3). Готового коду тут не потрібно — це
**дизайн** поділу власного застосунку (фільмотека, сутність `Movie`) на два мікросервіси та
механізм синхронізації через **transactional outbox + cron** без брокера повідомлень.

---

## 1. Поділ на два сервіси

| Сервіс | Роль | Власні сховища | Ендпоінти |
|---|---|---|---|
| `movie-catalog-service` (`:8080`) | **джерело правди** про фільми | PostgreSQL (`movies`) + MongoDB (`comments`) + таблиця `outbox` | `GET /api/movies`, `GET /api/movies/{id}`, `POST/PUT/DELETE /api/movies`, `GET/POST /api/movies/{id}/comments`, `DELETE /api/comments/{id}` |
| `movie-search-service` (`:8081`) | лише пошук карток | OpenSearch (індекс `movies`) | `GET /api/search?q=...` (назовні), `PUT /internal/index/{id}` і `DELETE /internal/index/{id}` (внутрішні, від каталогу) |

Межа: **кожен сервіс володіє своїми даними**, чужих БД напряму не читає — лише через API.
`catalog` не звертається до OpenSearch напряму, `search` не звертається до Postgres.

```
Клієнт ──► movie-catalog-service ──(Postgres/Mongo + outbox)
                     │
                     │ cron-доставка (PUT/DELETE /internal/index)
                     ▼
            movie-search-service ──► OpenSearch
```

## 2. Структура таблиці `outbox`

```sql
CREATE TABLE outbox (
    id           BIGSERIAL PRIMARY KEY,
    aggregate_id BIGINT      NOT NULL,         -- id фільму (Movie.id)
    type         VARCHAR(16) NOT NULL,         -- 'INDEX' | 'DELETE'
    payload      JSONB       NOT NULL,         -- знімок картки для пошуку
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    processed    BOOLEAN     NOT NULL DEFAULT false
);
CREATE INDEX ix_outbox_unprocessed ON outbox (processed, id);
```

Що кладемо в `payload` для `Movie` (лише те, що потрібно пошуку/картці):

```json
{
  "id": 42,
  "title": "Інтерстеллар",
  "director": "Крістофер Нолан",
  "genre": "Фантастика",
  "year": 2014,
  "rating": 8.60,
  "posterUrl": "/posters/interstellar.jpg"
}
```

Для `type = 'DELETE'` достатньо `aggregate_id` (payload може бути `{}`).

Типи подій:
- `INDEX` — створити/оновити документ в індексі search-сервісу;
- `DELETE` — видалити документ з індексу.

## 3. Цикл синхронізації

**Запис (атомарно, в одній транзакції):**

```java
@Transactional
public MovieDetailDto update(Long id, MovieRequest req) {
    Movie saved = repository.save(movie);            // 1) зміна сутності
    outbox.save(OutboxEvent.index(saved));           // 2) подія в тій самій транзакції
    return mapper.toDetail(saved);
}
```

Обидва `INSERT`/`UPDATE` підтверджуються разом (commit/rollback). Якби писати подію окремо
(поза транзакцією), можливий стан, коли сутність змінена, а події немає (або навпаки) — індекс
назавжди розійдеться з БД. Outbox це унеможливлює: «зміна + намір її опублікувати» — атомарні.

**Доставка (`@Scheduled(fixedDelay = ...)` + `@EnableScheduling`):**

1. Прочитати `SELECT * FROM outbox WHERE processed = false ORDER BY id LIMIT :batch`.
2. Для кожного запису викликати внутрішній API `search`-сервісу:
   - `INDEX` → `PUT /internal/index/{aggregate_id}` з `payload`;
   - `DELETE` → `DELETE /internal/index/{aggregate_id}`.
3. При успіху (2xx) — `UPDATE outbox SET processed = true WHERE id = ?`.
4. При збої — **не** позначати обробленим (лишити для повтору наступним циклом).

`fixedDelay` (пауза між завершенням і наступним запуском) краще за `fixedRate` тут: він не
накладає запуски, якщо доставка затягнулась.

## 4. Компроміси

- **Eventual consistency.** Між commit у каталозі й оновленням індексу є коротка затримка
  (один цикл cron + час доставки). Для пошуку по каталогу це прийнятно: клієнт бачить новинку
  за секунди. Для критичних даних (баланс, оплата) така затримка неприпустима — там потрібна
  строга узгодженість в одній БД.
- **Ідемпотентність.** Повторна доставка `INDEX` — це `upsert` документа за тим самим `id`
  (безпечно), повторний `DELETE` — видалення неіснуючого документа (safe / 404 ігноруємо).
  Тому повтор при збої не створює дублів.
- **Повтор при збої.** Невдалі записи лишаються `processed = false` і повторюються. За потреби
  додають `attempts`/`last_error` і «отруйні» записи відправляють у DLQ.
- **Чи вистачає outbox + cron?** Для навчального каталогу фільмів — **так**: один вузол,
  невисоке навантаження, затримка в секунди допустима, зайвих компонентів не треба.
  **Брокер** (Kafka/RabbitMQ) доречний, коли потрібні: велика пропускна здатність, безліч
  підписників (fan-out), доставка в реальному часі, гарантії порядку й повторів на рівні
  інфраструктури, кілька незалежних споживачів подій.

## 5. Чому саме так для `Movie`

- `Movie` — стабільна структура, джерело правди в PostgreSQL; пошук — окрема задача з іншими
  вимогами до релевантності/масштабу, тому виносимо в `movie-search-service` + OpenSearch.
- Коментарі (гнучкі) лишаються в MongoDB каталогу; у пошуковий індекс їх не кладемо — шукаємо
  лише за полями картки (`title`, `director`, `genre`).
- Подія пишеться в тій самій транзакції, що й зміна фільму; cron доправляє її до search-сервісу
  й позначає обробленою. Черга-брокер для навчального проєкту — надлишкова.

## Джерела

1. Chris Richardson. *Pattern: Transactional outbox (microservices.io).* https://microservices.io/patterns/data/transactional-outbox.html
2. Spring Framework Documentation. *Task Execution and Scheduling (@Scheduled, @EnableScheduling).* https://docs.spring.io/spring-framework/reference/integration/scheduling.html
