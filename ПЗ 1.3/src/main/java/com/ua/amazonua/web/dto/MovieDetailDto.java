package com.ua.amazonua.web.dto;

import java.math.BigDecimal;

/**
 * Дані для сторінки фільму: повний набір полів.
 *
 * ШАР: web/dto. Повертається з {@code GET /api/movies/{id}} та після
 * створення/оновлення.
 */
public record MovieDetailDto(
        Long id,
        String title,
        String director,
        Integer year,
        String genre,
        BigDecimal rating,
        String posterUrl
) {
}
