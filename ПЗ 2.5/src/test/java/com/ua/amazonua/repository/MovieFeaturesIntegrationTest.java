package com.ua.amazonua.repository;

import com.ua.amazonua.AbstractIntegrationTest;
import com.ua.amazonua.domain.Movie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class MovieFeaturesIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MovieRepository repository;

    @BeforeEach
    void clear() {
        repository.deleteAll();
    }

    private void addMovie(String title, String genre, String rating) {
        repository.save(new Movie(
                null,
                title,
                "Режисер",
                2020,
                genre,
                new BigDecimal(rating),
                "/posters/test.jpg"
        ));
    }

    @Test
    void findTopRated_readsViewAndSortsByRating() {
        addMovie("Високий", "Драма", "9.20");
        addMovie("Середній", "Драма", "8.50");
        addMovie("Низький", "Драма", "7.00");

        assertThat(repository.findTopRated())
                .extracting(Movie::getTitle)
                .containsExactly("Високий", "Середній");
    }

    @Test
    void countByGenreFunction_countsRowsInDatabase() {
        addMovie("Перший", "Фантастика", "8.00");
        addMovie("Другий", "Фантастика", "7.00");
        addMovie("Третій", "Драма", "9.00");

        assertThat(repository.countByGenreFunction("Фантастика")).isEqualTo(2);
        assertThat(repository.countByGenreFunction("Драма")).isEqualTo(1);
    }
}
