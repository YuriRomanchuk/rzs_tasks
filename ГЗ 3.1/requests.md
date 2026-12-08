# Заняття 3.1 — запити (OpenSearch)

## Запуск

```bash
docker compose up -d
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

## Перевірка рушія та індексу

```bash
curl http://localhost:9200/_cluster/health
curl "http://localhost:9200/movies/_count"
```

## Пошук через OpenSearch (за словом, порядок релевантності)

```bash
curl "http://localhost:8080/api/movies/search/external?q=Нолан"
curl "http://localhost:8080/api/movies/search/external?q=Фантастика"
curl "http://localhost:8080/api/movies/search/external?q=Крістофер"
```

## Порівняння з Postgres FTS

```bash
# той самий запит через Postgres FTS
curl "http://localhost:8080/api/movies/search?q=Нолан"
```

## Створити фільм → він одразу індексується

```bash
curl -i -X POST "http://localhost:8080/api/movies" \
  -H "Content-Type: application/json" \
  -d '{"title":"Дюна","director":"Дені Вільньов","year":2021,"genre":"Фантастика","rating":8.0,"posterUrl":"/posters/dune.jpg"}'

curl "http://localhost:8080/api/movies/search/external?q=Дюна"
curl "http://localhost:9200/movies/_count"
```

## Оновити фільм → індекс оновлюється

```bash
curl -i -X PUT "http://localhost:8080/api/movies/1" \
  -H "Content-Type: application/json" \
  -d '{"title":"Дюна: Частина друга","director":"Дені Вільньов","year":2024,"genre":"Фантастика","rating":8.5,"posterUrl":"/posters/dune2.jpg"}'
```

## Видалити фільм → документ зникає з індексу

```bash
curl -i -X DELETE "http://localhost:8080/api/movies/<id>"
curl "http://localhost:9200/movies/_count"
```
