# Практичне заняття 2.4 — запити

## Запуск

```bash
docker compose up -d
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

## Пагінація

```bash
curl "http://localhost:8080/api/movies/page?page=0&size=5&sort=title,asc"
curl "http://localhost:8080/api/movies/page?page=1&size=5&sort=rating,desc"
```

## Фільтр за жанром

```bash
curl "http://localhost:8080/api/movies/page?genre=%D0%A4%D0%B0%D0%BD%D1%82%D0%B0%D1%81%D1%82%D0%B8%D0%BA%D0%B0&size=10"
```

## FTS-пошук

```bash
curl "http://localhost:8080/api/movies/search?q=%D0%9D%D0%BE%D0%BB%D0%B0%D0%BD"
curl "http://localhost:8080/api/movies/search?q=%D0%9D%D0%BE%D0%BB%D0%B0%D0%BD%20%D0%A4%D0%B0%D0%BD%D1%82%D0%B0%D1%81%D1%82%D0%B8%D0%BA%D0%B0"
```

## VIEW і функція

```bash
curl "http://localhost:8080/api/movies/top-rated"
curl "http://localhost:8080/api/movies/count?genre=%D0%A4%D0%B0%D0%BD%D1%82%D0%B0%D1%81%D1%82%D0%B8%D0%BA%D0%B0"
```

## CRUD

```bash
curl -i -X POST "http://localhost:8080/api/movies" \
  -H "Content-Type: application/json" \
  -d '{"title":"Новий фільм","director":"Режисер","year":2025,"genre":"Драма","rating":8.1,"posterUrl":"/posters/new.jpg"}'

curl -i -X PUT "http://localhost:8080/api/movies/1" \
  -H "Content-Type: application/json" \
  -d '{"title":"Оновлений фільм","director":"Режисер","year":2025,"genre":"Драма","rating":8.5,"posterUrl":"/posters/new.jpg"}'

curl -i -X DELETE "http://localhost:8080/api/movies/24"
```

## Коментарі в MongoDB

```bash
curl -i -X POST "http://localhost:8080/api/movies/1/comments" \
  -H "Content-Type: application/json" \
  -d '{"author":"Олена","rating":5,"text":"Дуже атмосферний фільм"}'

curl "http://localhost:8080/api/movies/1/comments"
```
