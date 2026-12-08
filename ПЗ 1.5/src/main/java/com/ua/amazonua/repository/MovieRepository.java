package com.ua.amazonua.repository;

import com.ua.amazonua.domain.Movie;

import java.util.List;
import java.util.Optional;

public interface MovieRepository {

    List<Movie> findAll();

    Optional<Movie> findById(Long id);

    Movie save(Movie movie);

    boolean deleteById(Long id);

    
    List<Movie> findByGenre(String genre);
}
