package com.ua.amazonua.repository;

import com.ua.amazonua.domain.Movie;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory реалізація {@link MovieRepository} (ще без БД).
 *
 * ШАР: repository (реалізація). Відповідає ЛИШЕ за зберігання/пошук
 * (SRP) — наповнення стартовими даними винесено в окремий MovieSeeder.
 *
 * Сховище — {@link ConcurrentHashMap}; id видає {@link AtomicLong}.
 */
@Repository
public class InMemoryMovieRepository implements MovieRepository {

    private final Map<Long, Movie> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<Movie> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Optional<Movie> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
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
    public List<Movie> findByGenre(String genre) {
        return storage.values().stream()
                .filter(m -> genre.equalsIgnoreCase(m.getGenre()))
                .toList();
    }
}
