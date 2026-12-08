package com.ua.amazonua.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ua.amazonua.AbstractIntegrationTest;
import com.ua.amazonua.domain.Movie;
import com.ua.amazonua.repository.MovieRepository;
import com.ua.amazonua.repository.mongo.CommentRepository;
import com.ua.amazonua.web.dto.CommentRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CommentApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MovieRepository movies;

    @Autowired
    private CommentRepository comments;

    @BeforeEach
    void clear() {
        comments.deleteAll();
        movies.deleteAll();
    }

    private Movie createMovie() {
        return movies.save(new Movie(
                null,
                "Інтерстеллар",
                "Крістофер Нолан",
                2014,
                "Фантастика",
                new BigDecimal("8.60"),
                "/posters/interstellar.jpg"
        ));
    }

    @Test
    void addAndReadCommentsForMovie() throws Exception {
        Movie movie = createMovie();
        CommentRequest request = new CommentRequest("Олена", 5, "Дуже атмосферний фільм");

        mockMvc.perform(post("/api/movies/{id}/comments", movie.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.movieId").value(movie.getId()))
                .andExpect(jsonPath("$.author").value("Олена"))
                .andExpect(jsonPath("$.rating").value(5));

        mockMvc.perform(get("/api/movies/{id}/comments", movie.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].text").value("Дуже атмосферний фільм"));
    }

    @Test
    void addCommentToMissingMovieReturns404() throws Exception {
        CommentRequest request = new CommentRequest("Олена", 5, "Текст");

        mockMvc.perform(post("/api/movies/{id}/comments", 999999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void invalidRatingReturns400() throws Exception {
        Movie movie = createMovie();
        CommentRequest request = new CommentRequest("Олена", 0, "Текст");

        mockMvc.perform(post("/api/movies/{id}/comments", movie.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void deleteComment_removesDocument() throws Exception {
        Movie movie = createMovie();
        CommentRequest request = new CommentRequest("Олена", 5, "Текст для видалення");

        String body = mockMvc.perform(post("/api/movies/{id}/comments", movie.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String commentId = objectMapper.readTree(body).get("id").asText();

        mockMvc.perform(delete("/api/comments/{id}", commentId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/movies/{id}/comments", movie.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void deleteMissingCommentReturns404() throws Exception {
        mockMvc.perform(delete("/api/comments/{id}", "missing-id"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists());
    }
}
