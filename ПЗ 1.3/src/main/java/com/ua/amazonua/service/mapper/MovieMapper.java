package com.ua.amazonua.service.mapper;

import com.ua.amazonua.domain.Movie;
import com.ua.amazonua.web.dto.MovieCardDto;
import com.ua.amazonua.web.dto.MovieDetailDto;
import com.ua.amazonua.web.dto.MovieRequest;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Перетворення доменного {@link Movie} у DTO та назад.
 *
 * ШАР: service/mapper. Винесено ОКРЕМО від сервісу (SRP): сервіс відповідає
 * за бізнес-логіку, маппер — лише за перетворення форматів.
 */
@Component
public class MovieMapper {

    public MovieCardDto toCard(Movie movie) {
        return new MovieCardDto(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getYear()
        );
    }

    public MovieDetailDto toDetail(Movie movie) {
        return new MovieDetailDto(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getYear(),
                movie.getGenre(),
                movie.getRating(),
                movie.getPosterUrl()
        );
    }

    /**
     * Вхідний DTO → доменний об'єкт (для створення/оновлення).
     * id не встановлюємо тут: при створенні його призначить репозиторій,
     * при оновленні — встановить сервіс зі шляху запиту.
     */
    public Movie toDomain(MovieRequest request) {
        Movie movie = new Movie();
        movie.setTitle(request.title());
        movie.setDirector(request.director());
        movie.setYear(request.year());
        movie.setGenre(request.genre());
        movie.setRating(request.rating());
        movie.setPosterUrl(request.posterUrl());
        return movie;
    }
}
