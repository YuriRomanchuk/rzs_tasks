# Практичне заняття 1.3 — запити (curl)

**Сутність:** `Movie` (фільмотека) — `POST`, `PUT`, `DELETE` на `/api/movies`.

## Перелік фільмів

```bash
# повний перелік (200)
curl http://localhost:8080/api/movies

# фільтр за жанром (200) — не-ASCII у query кодувати (URL-encoding)
curl "http://localhost:8080/api/movies?genre=%D0%A4%D0%B0%D0%BD%D1%82%D0%B0%D1%81%D1%82%D0%B8%D0%BA%D0%B0"
```

## Отримати один фільм

```bash
# один за id (200)
curl http://localhost:8080/api/movies/1

# неіснуючий → 404
curl -i http://localhost:8080/api/movies/999
```

## Створити фільм (201)

```bash
curl -i -X POST http://localhost:8080/api/movies \
  -H "Content-Type: application/json" \
  -d '{ "title": "Поблизу неба", "director": "Джон Ву", "year": 2019, "genre": "Фантастика", "rating": 8.7, "posterUrl": "/posters/planet-nine.jpg" }'
```

## Оновити фільм (200 / 404)

```bash
curl -i -X PUT http://localhost:8080/api/movies/1 \
  -H "Content-Type: application/json" \
  -d '{ "title": "Поблизу неба (ремейк)", "director": "Джон Ву", "year": 2024, "genre": "Фантастика", "rating": 7.9, "posterUrl": "/posters/planet-nine.jpg" }'
```

## Видалити фільм (204 / 404)

```bash
curl -i -X DELETE http://localhost:8080/api/movies/2
```

## Приклади відповідей

| Метод | Шлях | Статус | Тіло відповіді |
|---|---|---|---|
| `GET` | `/api/movies` | `200` | список карток (id, title, director, year) |
| `GET` | `/api/movies/{id}` | `200` / `404` | деталі фільму (id, title, director, year, genre, rating, posterUrl) |
| `POST` | `/api/movies` | `201` | створений фільм (з призначеним сервером id) |
| `PUT` | `/api/movies/{id}` | `200` / `404` | оновлений фільм |
| `DELETE` | `/api/movies/{id}` | `204` / `404` | без тіла |

## Приклади тіл запитів

```json
{
  "title": "Поблизу неба",
  "director": "Джон Ву",
  "year": 2019,
  "genre": "Фантастика",
  "rating": 8.7,
  "posterUrl": "/posters/planet-nine.jpg"
}
```
