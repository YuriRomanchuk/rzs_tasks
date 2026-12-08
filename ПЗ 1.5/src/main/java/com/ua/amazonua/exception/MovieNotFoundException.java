package com.ua.amazonua.exception;

public class MovieNotFoundException extends RuntimeException {

    public MovieNotFoundException(Long id) {
        super("Фільм з id=" + id + " не знайдено");
    }
}
