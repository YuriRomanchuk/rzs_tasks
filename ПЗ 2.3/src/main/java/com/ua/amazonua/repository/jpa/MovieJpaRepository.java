package com.ua.amazonua.repository.jpa;

import com.ua.amazonua.domain.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MovieJpaRepository extends JpaRepository<Movie, Long> {

    List<Movie> findByGenreIgnoreCase(String genre);

    Page<Movie> findByGenreIgnoreCase(String genre, Pageable pageable);

    @Query(value = "SELECT * FROM movies_top_rated ORDER BY rating DESC, id", nativeQuery = true)
    List<Movie> findTopRated();

    @Query(value = "SELECT count_movies_by_genre(:genre)", nativeQuery = true)
    long countByGenreFunction(@Param("genre") String genre);
}
