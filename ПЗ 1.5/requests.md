# Практичне заняття 1.5 — запити

## Перелік

```bash
curl "http://localhost:8080/api/movies"
```

## Фільтр за жанром

```bash
curl "http://localhost:8080/api/movies?genre=%D0%A4%D0%B0%D0%BD%D1%82%D0%B0%D1%81%D1%82%D0%B8%D0%BA%D0%B0"
```

## Один фільм

```bash
curl "http://localhost:8080/api/movies/1"
```

## Неіснуючий фільм

```bash
curl -i "http://localhost:8080/api/movies/999"
```

Очікується `404`:

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Фільм з id=999 не знайдено",
  "details": []
}
```

## Створення

```bash
curl -i -X POST "http://localhost:8080/api/movies" \
  -H "Content-Type: application/json" \
  -d '{"title":"Новий фільм","director":"Режисер","year":2025,"genre":"Драма","rating":8.1,"posterUrl":"/posters/new.jpg"}'
```

## Невалідне створення

```bash
curl -i -X POST "http://localhost:8080/api/movies" \
  -H "Content-Type: application/json" \
  -d '{"title":"","director":"Режисер","year":1800,"genre":"","rating":-5,"posterUrl":"/posters/new.jpg"}'
```

Очікується `400` з масивом `details`.

## Оновлення

```bash
curl -i -X PUT "http://localhost:8080/api/movies/1" \
  -H "Content-Type: application/json" \
  -d '{"title":"Оновлений фільм","director":"Режисер","year":2025,"genre":"Драма","rating":8.5,"posterUrl":"/posters/new.jpg"}'
```

## Видалення

```bash
curl -i -X DELETE "http://localhost:8080/api/movies/2"
```
