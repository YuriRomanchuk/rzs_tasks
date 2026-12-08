package com.ua.amazonua.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Кидаємо, коли фільм за id не знайдено.
 *
 * ШАР: exception. {@code @ResponseStatus(NOT_FOUND)} — найпростіший спосіб
 * віддати 404 на 1/3.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class MovieNotFoundException extends RuntimeException {

    public MovieNotFoundException(Long id) {
        super("Фільм з id=" + id + " не знайдено");
    }
}
