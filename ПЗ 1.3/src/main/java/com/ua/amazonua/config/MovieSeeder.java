package com.ua.amazonua.config;

import com.ua.amazonua.domain.Movie;
import com.ua.amazonua.repository.MovieRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Наповнює сховище стартовими фільмами при запуску застосунку,
 * щоб перелік не був порожній.
 *
 * ШАР: config. Винесено ОКРЕМО від репозиторію (SRP): репозиторій зберігає,
 * а сидер — наповнює.
 */
@Component
public class MovieSeeder implements ApplicationRunner {

    private final MovieRepository repository;

    public MovieSeeder(MovieRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        repository.save(new Movie(null, "Інцепція", "Крістофер Нолан", 2010,
                "Фантастика", new BigDecimal("8.8"),
                "/posters/inception.jpg"));

        repository.save(new Movie(null, "Крестний батько", "Френсіс Форд Коппола", 1972,
                "Драма", new BigDecimal("9.2"),
                "/posters/godfather.jpg"));

        repository.save(new Movie(null, "Темний лицар", "Крістофер Нолан", 2008,
                "Боєвик", new BigDecimal("9.0"),
                "/posters/dark-knight.jpg"));

        repository.save(new Movie(null, "Пulp Fiction", "Квентіно Тарантіно", 1994,
                "Кримінал", new BigDecimal("8.9"),
                "/posters/pulp-fiction.jpg"));

        repository.save(new Movie(null, "Інтерстеллар", "Крістофер Нолан", 2014,
                "Фантастика", new BigDecimal("8.6"),
                "/posters/interstellar.jpg"));
    }
}
