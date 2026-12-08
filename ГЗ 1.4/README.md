# ГЗ 1.4 — тести та глобальна обробка помилок (Product)

## Швидкий старт

**Що зробити:** покрити `Product` тестами (Mockito, `@WebMvcTest`/`MockMvc`) і додати
`@RestControllerAdvice` з обробкою `404` і `400` (єдиний формат `ErrorResponse`).

**Запуск тестів:**
```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test
```

Застосунок (БД немає): `JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run`
→ <http://localhost:8080/api/products>.
