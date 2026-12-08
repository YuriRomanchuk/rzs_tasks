package com.ua.amazonua.web.dto;

import java.math.BigDecimal;

/**
 * Вхідні дані для СТВОРЕННЯ або ОНОВЛЕННЯ фільму (тіло запиту POST/PUT).
 *
 * ШАР: web/dto. Окремий від вихідних DTO контракт: клієнт надсилає поля фільму,
 * але БЕЗ id — ідентифікатор призначає сервер (при створенні) або передається
 * у шляху (при оновленні). Так вхідний і вихідний контракти не змішуються.
 */
public record MovieRequest(
        String title,
        String director,
        Integer year,
        String genre,
        BigDecimal rating,
        String posterUrl
) {
}
