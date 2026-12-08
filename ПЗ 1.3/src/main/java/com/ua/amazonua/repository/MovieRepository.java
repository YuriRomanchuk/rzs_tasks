package com.ua.amazonua.repository;

import com.ua.amazonua.domain.Movie;

import java.util.List;
import java.util.Optional;

/**
 * Контракт сховища фільмів (ПОРТ).
 *
 * ШАР: repository (абстракція). Сервіс залежить САМЕ від цього інтерфейсу,
 * а не від конкретної реалізації — це DIP (Dependency Inversion).
 */
public interface MovieRepository {

    List<Movie> findAll();

    Optional<Movie> findById(Long id);

    Movie save(Movie movie);

    boolean deleteById(Long id);

    /** Пошук фільмів за жанром (регістронезалежний). */
    List<Movie> findByGenre(String genre);
}
