package com.ua.amazonua.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ua.amazonua.AbstractIntegrationTest;
import com.ua.amazonua.repository.MovieRepository;
import com.ua.amazonua.web.dto.MovieRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MoviePageIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MovieRepository repository;

    @BeforeEach
    void clearState() {
        repository.deleteAll();
    }

    private void createMovie(String title, String genre, String rating) throws Exception {
        MovieRequest request = new MovieRequest(
                title,
                "Режисер",
                2020,
                genre,
                new BigDecimal(rating),
                "/posters/test.jpg"
        );
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    void page_returnsRequestedPageAndTotals() throws Exception {
        for (int i = 1; i <= 5; i++) {
            createMovie("Фільм " + i, "Драма", String.valueOf(i));
        }

        mockMvc.perform(get("/api/movies/page")
                        .param("page", "1")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    void page_sortsByRatingDescending() throws Exception {
        createMovie("Низький", "Драма", "5.00");
        createMovie("Високий", "Драма", "9.00");
        createMovie("Середній", "Драма", "7.00");

        mockMvc.perform(get("/api/movies/page")
                        .param("sort", "rating,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Високий"))
                .andExpect(jsonPath("$.content[2].title").value("Низький"));
    }

    @Test
    void page_filtersByGenre() throws Exception {
        createMovie("Фантастика 1", "Фантастика", "8.00");
        createMovie("Фантастика 2", "Фантастика", "7.00");
        createMovie("Драма", "Драма", "9.00");

        mockMvc.perform(get("/api/movies/page")
                        .param("genre", "Фантастика")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(2));
    }
}
