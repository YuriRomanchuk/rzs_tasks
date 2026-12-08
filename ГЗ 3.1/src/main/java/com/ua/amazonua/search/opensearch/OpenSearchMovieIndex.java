package com.ua.amazonua.search.opensearch;

import com.ua.amazonua.domain.Movie;
import com.ua.amazonua.search.MovieSearchIndex;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.opensearch._types.Refresh;
import org.opensearch.client.opensearch.core.SearchResponse;
import org.opensearch.client.opensearch.core.search.Hit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Objects;

@Component
@ConditionalOnBean(OpenSearchClient.class)
public class OpenSearchMovieIndex implements MovieSearchIndex {

    private static final Logger log = LoggerFactory.getLogger(OpenSearchMovieIndex.class);

    static final String INDEX = "movies";

    private final OpenSearchClient client;

    public OpenSearchMovieIndex(OpenSearchClient client) {
        this.client = client;
        ensureIndexExists();
    }

    private void ensureIndexExists() {
        try {
            boolean exists = client.indices().exists(e -> e.index(INDEX)).value();
            if (!exists) {
                client.indices().create(c -> c.index(INDEX));
                log.info("Створено індекс OpenSearch '{}'", INDEX);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Не вдалося підготувати індекс OpenSearch", e);
        }
    }

    @Override
    public void index(Movie movie) {
        MovieDocument doc = MovieDocument.from(movie);
        try {
            client.index(i -> i.index(INDEX).id(doc.id()).document(doc).refresh(Refresh.True));
        } catch (IOException e) {
            throw new UncheckedIOException("Не вдалося заіндексувати фільм id=" + movie.getId(), e);
        }
    }

    @Override
    public void delete(Long id) {
        try {
            client.delete(d -> d.index(INDEX).id(String.valueOf(id)).refresh(Refresh.True));
        } catch (IOException e) {
            throw new UncheckedIOException("Не вдалося видалити фільм з індексу id=" + id, e);
        }
    }

    @Override
    public void reindexAll(List<Movie> movies) {
        movies.forEach(this::index);
        log.info("Заіндексовано фільмів у OpenSearch: {}", movies.size());
    }

    @Override
    public List<Long> search(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        try {
            SearchResponse<MovieDocument> response = client.search(s -> s
                            .index(INDEX)
                            .query(q -> q.multiMatch(m -> m
                                    .query(query)
                                    .fields("title", "director", "genre"))),
                    MovieDocument.class);

            return response.hits().hits().stream()
                    .map(Hit::source)
                    .filter(Objects::nonNull)
                    .map(doc -> Long.valueOf(doc.id()))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Помилка пошуку в OpenSearch за запитом: " + query, e);
        }
    }
}
