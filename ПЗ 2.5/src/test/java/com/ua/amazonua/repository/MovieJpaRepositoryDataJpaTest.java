package com.ua.amazonua.repository;

import com.ua.amazonua.domain.Country;
import com.ua.amazonua.domain.Movie;
import com.ua.amazonua.repository.jpa.MovieJpaRepository;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.liquibase.LiquibaseAutoConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import jakarta.persistence.EntityManagerFactory;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ImportAutoConfiguration(LiquibaseAutoConfiguration.class)
@TestPropertySource(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@Testcontainers
class MovieJpaRepositoryDataJpaTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private MovieJpaRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @BeforeEach
    void clearMovies() {
        repository.deleteAll();
        entityManager.flush();
    }

    private Movie movie(String title, String director, String genre, String rating) {
        return new Movie(null, title, director, 2020, genre,
                new BigDecimal(rating), "/posters/test.jpg");
    }

    @Test
    void page_returnsRequestedSizeAndTotal() {
        for (int i = 1; i <= 25; i++) {
            entityManager.persist(movie("Фільм " + i, "Режисер", "Драма", "8.00"));
        }
        entityManager.flush();

        Page<Movie> page = repository.findAll(PageRequest.of(0, 10));

        assertThat(page.getContent()).hasSize(10);
        assertThat(page.getTotalElements()).isEqualTo(25);
        assertThat(page.getTotalPages()).isEqualTo(3);
    }

    @Test
    void search_findsByWordAndNotBySubstring() {
        entityManager.persist(movie("Інтерстеллар", "Крістофер Нолан", "Фантастика", "8.60"));
        entityManager.persist(movie("Темний лицар", "Крістофер Нолан", "Бойовик", "9.00"));
        entityManager.persist(movie("Матриця", "Лана Вачовскі", "Фантастика", "8.70"));
        entityManager.flush();

        assertThat(repository.searchFullText("Нолан"))
                .extracting(Movie::getTitle)
                .containsExactlyInAnyOrder("Інтерстеллар", "Темний лицар");
        assertThat(repository.searchFullText("атриц")).isEmpty();
    }

    @Test
    void search_ordersByRelevance() {
        entityManager.persist(movie("Нолан Нолан Нолан", "Крістофер", "Драма", "8.00"));
        entityManager.persist(movie("Фільм", "Крістофер Нолан", "Драма", "8.00"));
        entityManager.flush();

        assertThat(repository.searchFullText("Нолан"))
                .extracting(Movie::getTitle)
                .startsWith("Нолан Нолан Нолан");
    }

    @Test
    void filter_byGenreReturnsOnlyMatchingRows() {
        entityManager.persist(movie("Перший", "Режисер", "Фантастика", "8.10"));
        entityManager.persist(movie("Другий", "Режисер", "Фантастика", "7.50"));
        entityManager.persist(movie("Третій", "Режисер", "Драма", "9.00"));
        entityManager.flush();

        Page<Movie> page = repository.findByGenreIgnoreCase("Фантастика", PageRequest.of(0, 10));

        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getTotalElements()).isEqualTo(2);
    }

    @Test
    void findPageWithCountry_fetchesCountryWithoutNPlusOne() {
        Country country = entityManager.persist(new Country(null, "Тестландія"));
        for (int i = 1; i <= 5; i++) {
            Movie movie = movie("Фільм " + i, "Режисер", "Драма", "8.00");
            movie.setCountry(country);
            entityManager.persist(movie);
        }
        entityManager.flush();
        entityManager.clear();

        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();

        Page<Movie> page = repository.findAllWithCountry(PageRequest.of(0, 5));
        page.getContent().forEach(movie -> assertThat(movie.getCountry().getName()).isEqualTo("Тестландія"));

        assertThat(statistics.getPrepareStatementCount()).isLessThanOrEqualTo(3);
    }
}
