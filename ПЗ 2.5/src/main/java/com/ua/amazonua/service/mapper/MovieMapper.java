package com.ua.amazonua.service.mapper;

import com.ua.amazonua.domain.Movie;
import com.ua.amazonua.web.dto.MovieCardDto;
import com.ua.amazonua.web.dto.MovieCardWithCountryDto;
import com.ua.amazonua.web.dto.MovieDetailDto;
import com.ua.amazonua.web.dto.MovieRequest;
import org.springframework.stereotype.Component;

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

    public MovieCardWithCountryDto toCardWithCountry(Movie movie) {
        String country = movie.getCountry() == null ? null : movie.getCountry().getName();
        return new MovieCardWithCountryDto(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getYear(),
                country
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
