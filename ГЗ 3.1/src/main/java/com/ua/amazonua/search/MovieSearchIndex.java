package com.ua.amazonua.search;

import com.ua.amazonua.domain.Movie;

import java.util.List;

public interface MovieSearchIndex {

    void index(Movie movie);

    void delete(Long id);

    void reindexAll(List<Movie> movies);

    List<Long> search(String query);
}
