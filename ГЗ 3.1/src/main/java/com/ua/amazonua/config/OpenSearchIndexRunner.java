package com.ua.amazonua.config;

import com.ua.amazonua.repository.MovieRepository;
import com.ua.amazonua.search.MovieSearchIndex;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OpenSearchIndexRunner implements ApplicationRunner {

    private final MovieRepository repository;
    private final MovieSearchIndex searchIndex;

    public OpenSearchIndexRunner(MovieRepository repository, MovieSearchIndex searchIndex) {
        this.repository = repository;
        this.searchIndex = searchIndex;
    }

    @Override
    @Transactional(readOnly = true)
    public void run(ApplicationArguments args) {
        searchIndex.reindexAll(repository.findAll());
    }
}
