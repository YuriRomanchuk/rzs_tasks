package com.ua.amazonua.repository;

import com.ua.amazonua.AbstractIntegrationTest;
import com.ua.amazonua.domain.Movie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class MovieRepositoryIntegrationTest extends AbstractIntegrationTest {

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
    void findPage_returnsSecondPageWithMetadata() {
        for (int i = 1; i <= 5; i++) {
            addMovie("Фільм " + i, "Драма", String.valueOf(i * 1.0));
        }

        Page<Movie> page = repository.findPage(null, PageRequest.of(1, 2));

        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getTotalElements()).isEqualTo(5);
        assertThat(page.getTotalPages()).isEqualTo(3);
        assertThat(page.getNumber()).isEqualTo(1);
    }

    @Test
    void findPage_filtersByGenre() {
        addMovie("Перший", "Фантастика", "8.10");
        addMovie("Другий", "Фантастика", "7.50");
        addMovie("Третій", "Драма", "9.00");

        Page<Movie> page = repository.findPage("Фантастика", PageRequest.of(0, 10));

        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getTotalElements()).isEqualTo(2);
    }
}
