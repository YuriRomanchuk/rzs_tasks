package com.ua.amazonua.service;

import com.ua.amazonua.web.dto.MovieCardDto;
import com.ua.amazonua.web.dto.MovieDetailDto;
import com.ua.amazonua.web.dto.MovieRequest;

import java.util.List;

/**
 * Контракт сервісу фільмів (бізнес-логіка).
 *
 * ШАР: service (абстракція). Контролер залежить від цього інтерфейсу, а не
 * від реалізації — DIP.
 */
public interface MovieService {

    /** Список фільмів для карток; якщо genre != null — лише цього жанру. */
    List<MovieCardDto> findAll(String genre);

    /** Один фільм з повними деталями; кидає MovieNotFoundException, якщо нема. */
    MovieDetailDto findById(Long id);

    /** Створити фільм; повертає створений із призначеним id. */
    MovieDetailDto create(MovieRequest request);

    /** Оновити фільм за id; кидає MovieNotFoundException, якщо нема. */
    MovieDetailDto update(Long id, MovieRequest request);

    /** Видалити фільм за id; кидає MovieNotFoundException, якщо нема. */
    void delete(Long id);
}
