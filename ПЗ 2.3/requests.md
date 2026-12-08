## Запуск

```bash
docker compose up -d
./mvnw spring-boot:run
```

## Перша сторінка

```bash
curl "http://localhost:8080/api/movies/page?page=0&size=5&sort=title,asc"
```

## Друга сторінка

```bash
curl "http://localhost:8080/api/movies/page?page=1&size=5&sort=title,asc"
```

## Сортування за рейтингом

```bash
curl "http://localhost:8080/api/movies/page?page=0&size=5&sort=rating,desc"
```

## Фільтр за жанром

```bash
curl "http://localhost:8080/api/movies/page?genre=%D0%A4%D0%B0%D0%BD%D1%82%D0%B0%D1%81%D1%82%D0%B8%D0%BA%D0%B0&size=10"
```

## Старий перелік без пагінації

```bash
curl "http://localhost:8080/api/movies"
```

## Один фільм

```bash
curl "http://localhost:8080/api/movies/1"
```

## Створення

```bash
curl -i -X POST "http://localhost:8080/api/movies" \
  -H "Content-Type: application/json" \
  -d '{"title":"Новий фільм","director":"Режисер","year":2025,"genre":"Драма","rating":8.1,"posterUrl":"/posters/new.jpg"}'
```

## Оновлення

```bash
curl -i -X PUT "http://localhost:8080/api/movies/1" \
  -H "Content-Type: application/json" \
  -d '{"title":"Оновлений фільм","director":"Режисер","year":2025,"genre":"Драма","rating":8.5,"posterUrl":"/posters/new.jpg"}'
```

## Видалення

```bash
curl -i -X DELETE "http://localhost:8080/api/movies/24"
```

## VIEW: фільми з високим рейтингом

```bash
curl "http://localhost:8080/api/movies/top-rated"
```

## Збережена функція: кількість фільмів за жанром

```bash
curl "http://localhost:8080/api/movies/count?genre=%D0%A4%D0%B0%D0%BD%D1%82%D0%B0%D1%81%D1%82%D0%B8%D0%BA%D0%B0"
```
