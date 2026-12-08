package com.ua.amazonua.web;

import com.ua.amazonua.AbstractIntegrationTest;
import com.ua.amazonua.domain.Movie;
import com.ua.amazonua.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MovieFtsIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository repository;

    @BeforeEach
    void clear() {
        repository.deleteAll();
    }

    private void addMovie(String title, String director, String genre) {
        repository.save(new Movie(
                null,
                title,
                director,
                2020,
                genre,
                new BigDecimal("8.00"),
                "/posters/test.jpg"
        ));
    }

    @Test
    void searchFindsByWordAndNotBySubstring() throws Exception {
        addMovie("Інтерстеллар", "Крістофер Нолан", "Фантастика");
        addMovie("Темний лицар", "Крістофер Нолан", "Бойовик");
        addMovie("Матриця", "Лана Вачовскі", "Фантастика");

        mockMvc.perform(get("/api/movies/search").param("q", "Нолан"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(get("/api/movies/search").param("q", "атриц"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void searchMatchesSeveralWordsWithAnd() throws Exception {
        addMovie("Інтерстеллар", "Крістофер Нолан", "Фантастика");
        addMovie("Темний лицар", "Крістофер Нолан", "Бойовик");

        mockMvc.perform(get("/api/movies/search").param("q", "Нолан Фантастика"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Інтерстеллар"));
    }
}
