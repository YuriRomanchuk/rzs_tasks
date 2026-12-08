package com.ua.amazonua.search;

import com.ua.amazonua.domain.Movie;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConditionalOnProperty(name = "amazonua.opensearch.enabled", havingValue = "false")
public class NoOpMovieSearchIndex implements MovieSearchIndex {

    @Override
    public void index(Movie movie) {
    }

    @Override
    public void delete(Long id) {
    }

    @Override
    public void reindexAll(List<Movie> movies) {
    }

    @Override
    public List<Long> search(String query) {
        return List.of();
    }
}
