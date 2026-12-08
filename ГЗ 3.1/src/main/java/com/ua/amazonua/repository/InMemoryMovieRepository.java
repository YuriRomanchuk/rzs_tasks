package com.ua.amazonua.repository;

import com.ua.amazonua.domain.Movie;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("inmemory")
public class InMemoryMovieRepository implements MovieRepository {

    private final Map<Long, Movie> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<Movie> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<Movie> findByGenre(String genre) {
        return storage.values().stream()
                .filter(movie -> genre.equalsIgnoreCase(movie.getGenre()))
                .toList();
    }

    @Override
    public Optional<Movie> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Movie> findByIds(List<Long> ids) {
        return ids.stream()
                .map(storage::get)
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    @Override
    public Movie save(Movie movie) {
        if (movie.getId() == null) {
            movie.setId(sequence.incrementAndGet());
        }
        storage.put(movie.getId(), movie);
        return movie;
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }

    @Override
    public void deleteAll() {
        storage.clear();
        sequence.set(0);
    }

    @Override
    public Page<Movie> findPage(String genre, Pageable pageable) {
        List<Movie> movies = (genre == null || genre.isBlank())
                ? findAll()
                : findByGenre(genre);
        int start = pageable.getPageNumber() * pageable.getPageSize();
        if (start >= movies.size()) {
            return new PageImpl<>(List.of(), pageable, movies.size());
        }
        int end = Math.min(start + pageable.getPageSize(), movies.size());
        return new PageImpl<>(movies.subList(start, end), pageable, movies.size());
    }

    @Override
    public Page<Movie> findPageWithCountry(String genre, Pageable pageable) {
        return findPage(genre, pageable);
    }

    @Override
    public List<Movie> searchFullText(String q) {
        if (q == null || q.isBlank()) {
            return List.of();
        }
        String needle = q.toLowerCase();
        return storage.values().stream()
                .filter(movie -> contains(movie.getTitle(), needle)
                        || contains(movie.getDirector(), needle)
                        || contains(movie.getGenre(), needle))
                .toList();
    }

    private static boolean contains(String value, String needle) {
        return value != null && value.toLowerCase().contains(needle);
    }

    @Override
    public List<Movie> findTopRated() {
        return storage.values().stream()
                .filter(movie -> movie.getRating() != null
                        && movie.getRating().compareTo(new java.math.BigDecimal("8.5")) >= 0)
                .sorted((a, b) -> b.getRating().compareTo(a.getRating()))
                .toList();
    }

    @Override
    public long countByGenreFunction(String genre) {
        return findByGenre(genre).size();
    }
}
