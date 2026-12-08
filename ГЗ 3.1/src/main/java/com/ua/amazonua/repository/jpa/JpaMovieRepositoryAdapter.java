package com.ua.amazonua.repository.jpa;

import com.ua.amazonua.domain.Movie;
import com.ua.amazonua.repository.MovieRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class JpaMovieRepositoryAdapter implements MovieRepository {

    private final MovieJpaRepository jpa;

    public JpaMovieRepositoryAdapter(MovieJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Movie> findAll() {
        return jpa.findAll();
    }

    @Override
    public List<Movie> findByGenre(String genre) {
        return jpa.findByGenreIgnoreCase(genre);
    }

    @Override
    public Optional<Movie> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public List<Movie> findByIds(List<Long> ids) {
        return jpa.findAllById(ids);
    }

    @Override
    public Movie save(Movie movie) {
        return jpa.save(movie);
    }

    @Override
    public boolean deleteById(Long id) {
        if (jpa.existsById(id)) {
            jpa.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public void deleteAll() {
        jpa.deleteAll();
    }

    @Override
    public Page<Movie> findPage(String genre, Pageable pageable) {
        if (genre == null || genre.isBlank()) {
            return jpa.findAll(pageable);
        }
        return jpa.findByGenreIgnoreCase(genre, pageable);
    }

    @Override
    public Page<Movie> findPageWithCountry(String genre, Pageable pageable) {
        if (genre == null || genre.isBlank()) {
            return jpa.findAllWithCountry(pageable);
        }
        return jpa.findByGenreIgnoreCaseWithCountry(genre, pageable);
    }

    @Override
    public List<Movie> searchFullText(String q) {
        return jpa.searchFullText(q);
    }

    @Override
    public List<Movie> findTopRated() {
        return jpa.findTopRated();
    }

    @Override
    public long countByGenreFunction(String genre) {
        return jpa.countByGenreFunction(genre);
    }
}
