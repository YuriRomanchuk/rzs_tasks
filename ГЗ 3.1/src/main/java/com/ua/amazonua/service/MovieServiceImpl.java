package com.ua.amazonua.service;

import com.ua.amazonua.domain.Movie;
import com.ua.amazonua.exception.MovieNotFoundException;
import com.ua.amazonua.repository.MovieRepository;
import com.ua.amazonua.search.MovieSearchIndex;
import com.ua.amazonua.service.mapper.MovieMapper;
import com.ua.amazonua.web.dto.MovieCardDto;
import com.ua.amazonua.web.dto.MovieCardWithCountryDto;
import com.ua.amazonua.web.dto.MovieDetailDto;
import com.ua.amazonua.web.dto.MovieRequest;
import com.ua.amazonua.web.dto.PageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MovieServiceImpl implements MovieService {

    private final MovieRepository repository;
    private final MovieMapper mapper;
    private final MovieSearchIndex searchIndex;

    public MovieServiceImpl(MovieRepository repository, MovieMapper mapper, MovieSearchIndex searchIndex) {
        this.repository = repository;
        this.mapper = mapper;
        this.searchIndex = searchIndex;
    }

    @Override
    public List<MovieCardDto> findAll(String genre) {
        List<Movie> movies = (genre == null || genre.isBlank())
                ? repository.findAll()
                : repository.findByGenre(genre);
        return movies.stream()
                .map(mapper::toCard)
                .toList();
    }

    @Override
    public PageDto<MovieCardDto> findPage(String genre, Pageable pageable) {
        Page<Movie> page = repository.findPage(genre, pageable);
        List<MovieCardDto> content = page.getContent().stream()
                .map(mapper::toCard)
                .toList();
        return new PageDto<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Override
    public PageDto<MovieCardWithCountryDto> findPageWithCountry(String genre, Pageable pageable) {
        Page<Movie> page = repository.findPageWithCountry(genre, pageable);
        List<MovieCardWithCountryDto> content = page.getContent().stream()
                .map(mapper::toCardWithCountry)
                .toList();
        return new PageDto<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Override
    public List<MovieCardDto> searchFullText(String q) {
        if (q == null || q.isBlank()) {
            return List.of();
        }
        return repository.searchFullText(q).stream()
                .map(mapper::toCard)
                .toList();
    }

    @Override
    public List<MovieCardDto> searchExternal(String q) {
        if (q == null || q.isBlank()) {
            return List.of();
        }
        List<Long> ids = searchIndex.search(q);
        if (ids.isEmpty()) {
            return List.of();
        }
        Map<Long, Movie> byId = repository.findByIds(ids).stream()
                .collect(Collectors.toMap(Movie::getId, Function.identity()));
        return ids.stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .map(mapper::toCard)
                .toList();
    }

    @Override
    public List<MovieCardDto> findTopRated() {
        return repository.findTopRated().stream()
                .map(mapper::toCard)
                .toList();
    }

    @Override
    public long countByGenre(String genre) {
        return repository.countByGenreFunction(genre);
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
        movie.setId(null);
        Movie saved = repository.save(movie);
        searchIndex.index(saved);
        return mapper.toDetail(saved);
    }

    @Override
    public MovieDetailDto update(Long id, MovieRequest request) {
        repository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        Movie movie = mapper.toDomain(request);
        movie.setId(id);
        Movie saved = repository.save(movie);
        searchIndex.index(saved);
        return mapper.toDetail(saved);
    }

    @Override
    public void delete(Long id) {
        boolean removed = repository.deleteById(id);
        if (!removed) {
            throw new MovieNotFoundException(id);
        }
        searchIndex.delete(id);
    }
}
