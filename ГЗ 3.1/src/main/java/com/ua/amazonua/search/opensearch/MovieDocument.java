package com.ua.amazonua.search.opensearch;

import com.ua.amazonua.domain.Movie;

import java.math.BigDecimal;

public record MovieDocument(
        String id,
        String title,
        String director,
        String genre,
        Integer year,
        BigDecimal rating,
        String posterUrl) {

    public static MovieDocument from(Movie movie) {
        return new MovieDocument(
                String.valueOf(movie.getId()),
                movie.getTitle(),
                movie.getDirector(),
                movie.getGenre(),
                movie.getYear(),
                movie.getRating(),
                movie.getPosterUrl());
    }
}
