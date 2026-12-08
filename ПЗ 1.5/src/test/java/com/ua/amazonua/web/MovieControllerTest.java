package com.ua.amazonua.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ua.amazonua.exception.MovieNotFoundException;
import com.ua.amazonua.service.MovieService;
import com.ua.amazonua.web.dto.MovieCardDto;
import com.ua.amazonua.web.dto.MovieDetailDto;
import com.ua.amazonua.web.dto.MovieRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MovieController.class)
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MovieService movieService;

    private MovieDetailDto sampleDetail() {
        return new MovieDetailDto(
                1L, "Інцепція", "Крістофор Нолан", 2010,
                "Фантастика", new BigDecimal("8.8"),
                "/posters/inception.jpg"
        );
    }

    private MovieRequest sampleRequest() {
        return new MovieRequest(
                "Набухаю", "Рівер", 2023,
                "Фантастика", new BigDecimal("7.5"), "/posters/test.jpg"
        );
    }

    @Test
    void list_returnsMovieCards() throws Exception {
        when(movieService.findAll(null)).thenReturn(List.of(
                new MovieCardDto(1L, "Інцепція", "Крістофер Нолан", 2010)
        ));

        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Інцепція"));
    }

    @Test
    void list_withGenre_passesFilter() throws Exception {
        when(movieService.findAll("Фантастика")).thenReturn(List.of(
                new MovieCardDto(1L, "Інцепція", "Крістофер Нолан", 2010)
        ));

        mockMvc.perform(get("/api/movies").param("genre", "Фантастика"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Інцепція"));
        verify(movieService).findAll("Фантастика");
    }

    @Test
    void getOne_returnsMovieDetail() throws Exception {
        when(movieService.findById(1L)).thenReturn(sampleDetail());

        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Інцепція"))
                .andExpect(jsonPath("$.director").value("Крістофор Нолан"))
                .andExpect(jsonPath("$.rating").value(8.8));
    }

    @Test
    void getOne_returns404WhenMissing() throws Exception {
        when(movieService.findById(999L)).thenThrow(new MovieNotFoundException(999L));

        mockMvc.perform(get("/api/movies/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Фільм з id=999 не знайдено"));
    }

    @Test
    void create_invalidRequest_returns400() throws Exception {
        String body = """
                {
                  "title": "",
                  "director": "Режисер",
                  "year": 1800,
                  "genre": "",
                  "rating": -5,
                  "posterUrl": "/posters/test.jpg"
                }
                """;

        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void create_returns201() throws Exception {
        when(movieService.create(any(MovieRequest.class))).thenReturn(sampleDetail());

        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void update_returns200() throws Exception {
        when(movieService.update(eq(1L), any(MovieRequest.class))).thenReturn(sampleDetail());

        mockMvc.perform(put("/api/movies/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void update_returns404WhenMissing() throws Exception {
        when(movieService.update(eq(999L), any(MovieRequest.class)))
                .thenThrow(new MovieNotFoundException(999L));

        mockMvc.perform(put("/api/movies/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest())))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_returns204() throws Exception {
        mockMvc.perform(delete("/api/movies/1"))
                .andExpect(status().isNoContent());
        verify(movieService).delete(1L);
    }

    @Test
    void delete_returns404WhenMissing() throws Exception {
        doThrow(new MovieNotFoundException(999L)).when(movieService).delete(999L);

        mockMvc.perform(delete("/api/movies/999"))
                .andExpect(status().isNotFound());
    }
}