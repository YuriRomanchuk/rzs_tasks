package com.ua.amazonua.service.mapper;

import com.ua.amazonua.domain.Movie;
import com.ua.amazonua.web.dto.MovieCardDto;
import com.ua.amazonua.web.dto.MovieDetailDto;
import com.ua.amazonua.web.dto.MovieRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/** UNIT-тест мапера domain → DTO та DTO → domain. */
class MovieMapperTest {

    private final MovieMapper mapper = new MovieMapper();

    private Movie sample() {
        return new Movie(
                1L, "Інцепція", "Крістофер Нолан", 2010,
                "Фантастика", new BigDecimal("8.8"),
                "/posters/inception.jpg"
        );
    }

    @Test
    void toCard_takesOnlyCardFields() {
        MovieCardDto card = mapper.toCard(sample());

        assertThat(card.id()).isEqualTo(1L);
        assertThat(card.title()).isEqualTo("Інцепція");
        assertThat(card.director()).isEqualTo("Крістофер Нолан");
        assertThat(card.year()).isEqualTo(2010);
    }

    @Test
    void toDetail_copiesAllFields() {
        MovieDetailDto detail = mapper.toDetail(sample());

        assertThat(detail.id()).isEqualTo(1L);
        assertThat(detail.title()).isEqualTo("Інцепція");
        assertThat(detail.director()).isEqualTo("Крістофер Нолан");
        assertThat(detail.year()).isEqualTo(2010);
        assertThat(detail.genre()).isEqualTo("Фантастика");
        assertThat(detail.rating()).isEqualByComparingTo("8.8");
        assertThat(detail.posterUrl()).isEqualTo("/posters/inception.jpg");
    }

    @Test
    void toDomain_mapsRequestFields() {
        MovieRequest request = new MovieRequest(
                "Крестний батько", "Френсіс Форд Коппола", 1972,
                "Драма", new BigDecimal("9.2"), "/posters/godfather.jpg"
        );

        Movie movie = mapper.toDomain(request);

        assertThat(movie.getId()).isNull();
        assertThat(movie.getTitle()).isEqualTo("Крестний батько");
        assertThat(movie.getDirector()).isEqualTo("Френсіс Форд Коппола");
        assertThat(movie.getYear()).isEqualTo(1972);
        assertThat(movie.getGenre()).isEqualTo("Драма");
        assertThat(movie.getRating()).isEqualByComparingTo("9.2");
        assertThat(movie.getPosterUrl()).isEqualTo("/posters/godfather.jpg");
    }
}