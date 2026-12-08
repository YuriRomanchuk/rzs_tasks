package com.ua.amazonua.service;

import com.ua.amazonua.domain.Movie;
import com.ua.amazonua.exception.MovieNotFoundException;
import com.ua.amazonua.repository.MovieRepository;
import com.ua.amazonua.service.mapper.MovieMapper;
import com.ua.amazonua.web.dto.MovieCardDto;
import com.ua.amazonua.web.dto.MovieDetailDto;
import com.ua.amazonua.web.dto.MovieRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Реалізація {@link MovieService}.
 *
 * ШАР: service (реалізація). Залежить від АБСТРАКЦІЙ:
 *  - {@link MovieRepository} (інтерфейс сховища) — DIP,
 *  - {@link MovieMapper} (мапінг у DTO) — SRP.
 * Залежності приходять через конструктор (IoC/DI).
 */
@Service
public class MovieServiceImpl implements MovieService {

    private final MovieRepository repository;
    private final MovieMapper mapper;

    public MovieServiceImpl(MovieRepository repository, MovieMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<MovieCardDto> findAll(String genre) {
        List<Movie> movies = (genre == null || genre.isBlank())
                ? repository.findAll()
                : repository.findByGenre(genre);
        return movies.stream().map(mapper::toCard).toList();
    }

    @Override
    public MovieDetailDto findById(Long id) {
        Movie movie = repository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        return mapper.toDetail(movie);
    }

    @Override
    public MovieDetailDto create(MovieRequest request) {
        Movie movie = mapper.toDomain(request);
        movie.setId(null);                 // id призначить репозиторій
        Movie saved = repository.save(movie);
        return mapper.toDetail(saved);
    }

    @Override
    public MovieDetailDto update(Long id, MovieRequest request) {
        // переконуємось, що фільм існує (інакше 404)
        repository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        Movie movie = mapper.toDomain(request);
        movie.setId(id);                   // зберігаємо той самий id
        Movie saved = repository.save(movie);
        return mapper.toDetail(saved);
    }

    @Override
    public void delete(Long id) {
        boolean removed = repository.deleteById(id);
        if (!removed) {
            throw new MovieNotFoundException(id);
        }
    }
}
