package com.ua.amazonua.repository;

import com.ua.amazonua.domain.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface MovieRepository {

    List<Movie> findAll();

    List<Movie> findByGenre(String genre);

    Optional<Movie> findById(Long id);

    List<Movie> findByIds(List<Long> ids);

    Movie save(Movie movie);

    boolean deleteById(Long id);

    void deleteAll();

    Page<Movie> findPage(String genre, Pageable pageable);

    Page<Movie> findPageWithCountry(String genre, Pageable pageable);

    List<Movie> searchFullText(String q);

    List<Movie> findTopRated();

    long countByGenreFunction(String genre);
}
