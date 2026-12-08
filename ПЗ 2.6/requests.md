# Практичне заняття 2.6 — запити (MongoDB-коментарі)

## Запуск

```bash
docker compose up -d
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

PostgreSQL — `localhost:5438`, MongoDB — `localhost:27020`.

## Перелік фільмів (для вибору id)

```bash
curl "http://localhost:8080/api/movies/page?page=0&size=5&sort=title,asc"
```

## Додати коментар (201)

```bash
curl -i -X POST "http://localhost:8080/api/movies/1/comments" \
  -H "Content-Type: application/json" \
  -d '{"author":"Олена","rating":5,"text":"Дуже атмосферний фільм"}'
```

## Перелік коментарів фільму (найновіші спершу)

```bash
curl "http://localhost:8080/api/movies/1/comments"
```

## Коментар до неіснуючого фільму → 404

```bash
curl -i -X POST "http://localhost:8080/api/movies/999999/comments" \
  -H "Content-Type: application/json" \
  -d '{"author":"Олена","rating":5,"text":"Текст"}'
```

## Невалідний рейтинг / порожній текст → 400

```bash
curl -i -X POST "http://localhost:8080/api/movies/1/comments" \
  -H "Content-Type: application/json" \
  -d '{"author":"Олена","rating":0,"text":""}'
```

## Видалити коментар (204) / 404

```bash
# id беремо з відповіді POST або з переліку
curl -i -X DELETE "http://localhost:8080/api/comments/<commentId>"

curl -i -X DELETE "http://localhost:8080/api/comments/missing-id"
```
