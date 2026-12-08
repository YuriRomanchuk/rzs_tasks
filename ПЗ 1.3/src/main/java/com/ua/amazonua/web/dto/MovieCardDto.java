package com.ua.amazonua.web.dto;

import java.math.BigDecimal;

/**
 * DTO для переліку фільмів: лише поля, потрібні для однієї картки списку.
 *
 * ШАР: web/dto. Окремий контракт API — назовні не віддаємо доменний Movie.
 * record (Java 21) — незмінний носій даних.
 */
public record MovieCardDto(
        Long id,
        String title,
        String director,
        Integer year
) {
}
