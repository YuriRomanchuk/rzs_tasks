package com.ua.amazonua.service;

import com.ua.amazonua.domain.Movie;
import com.ua.amazonua.exception.MovieNotFoundException;
import com.ua.amazonua.repository.MovieRepository;
import com.ua.amazonua.service.mapper.MovieMapper;
import com.ua.amazonua.web.dto.MovieCardDto;
import com.ua.amazonua.web.dto.MovieDetailDto;
import com.ua.amazonua.web.dto.MovieRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * UNIT-тест сервісу: репозиторій замокано, маппер справжній.
 * Перевіряємо лише логіку MovieServiceImpl. (Повніше про тести — на 1/4.)
 */
class MovieServiceImplTest {

    private final MovieRepository repository = mock(MovieRepository.class);
    private final MovieMapper mapper = new MovieMapper();
    private final MovieService service = new MovieServiceImpl(repository, mapper);

    private Movie sampleMovie() {
        return new Movie(
                1L, "Інцепція", "Крістофер Нолан", 2010,
                "Фантастика", new BigDecimal("8.8"),
                "/posters/inception.jpg"
        );
    }

    private MovieRequest sampleRequest() {
        return new MovieRequest(
                "Крестний батько", "Френсіс Форд Коппола", 1972,
                "Драма", new BigDecimal("9.2"), "/posters/godfather.jpg"
        );
    }

    @Test
    void findAll_withoutGenre_mapsAllMoviesToCards() {
        when(repository.findAll()).thenReturn(List.of(sampleMovie()));

        List<MovieCardDto> cards = service.findAll(null);

        assertThat(cards).hasSize(1);
        assertThat(cards.get(0).title()).isEqualTo("Інцепція");
    }

    @Test
    void findAll_withGenre_filtersByGenre() {
        when(repository.findByGenre("Фантастика")).thenReturn(List.of(sampleMovie()));

        List<MovieCardDto> cards = service.findAll("Фантастика");

        assertThat(cards).hasSize(1);
        verify(repository).findByGenre("Фантастика");
    }

    @Test
    void findById_returnsDetailWithAllFields() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleMovie()));

        MovieDetailDto detail = service.findById(1L);

        assertThat(detail.id()).isEqualTo(1L);
        assertThat(detail.title()).isEqualTo("Інцепція");
        assertThat(detail.rating()).isEqualByComparingTo("8.8");
    }

    @Test
    void findById_throwsWhenNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(MovieNotFoundException.class);
    }

    @Test
    void create_savesMovieWithoutId() {
        when(repository.save(any(Movie.class))).thenAnswer(inv -> {
            Movie p = inv.getArgument(0);
            p.setId(5L);
            return p;
        });

        MovieDetailDto created = service.create(sampleRequest());

        assertThat(created.id()).isEqualTo(5L);
        assertThat(created.title()).isEqualTo("Крестний батько");
    }

    @Test
    void update_existingMovie_keepsId() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleMovie()));
        when(repository.save(any(Movie.class))).thenAnswer(inv -> inv.getArgument(0));

        MovieDetailDto updated = service.update(1L, sampleRequest());

        assertThat(updated.id()).isEqualTo(1L);
        assertThat(updated.title()).isEqualTo("Крестний батько");
    }

    @Test
    void update_missingMovie_throws() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(999L, sampleRequest()))
                .isInstanceOf(MovieNotFoundException.class);
    }

    @Test
    void delete_existingMovie_ok() {
        when(repository.deleteById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void delete_missingMovie_throws() {
        when(repository.deleteById(999L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(999L))
                .isInstanceOf(MovieNotFoundException.class);
    }
}