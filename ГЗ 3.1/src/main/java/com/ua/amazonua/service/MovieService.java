package com.ua.amazonua.service;

import com.ua.amazonua.web.dto.MovieCardDto;
import com.ua.amazonua.web.dto.MovieCardWithCountryDto;
import com.ua.amazonua.web.dto.MovieDetailDto;
import com.ua.amazonua.web.dto.MovieRequest;
import com.ua.amazonua.web.dto.PageDto;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MovieService {

    List<MovieCardDto> findAll(String genre);

    PageDto<MovieCardDto> findPage(String genre, Pageable pageable);

    PageDto<MovieCardWithCountryDto> findPageWithCountry(String genre, Pageable pageable);

    List<MovieCardDto> searchFullText(String q);

    List<MovieCardDto> searchExternal(String q);

    List<MovieCardDto> findTopRated();

    long countByGenre(String genre);

    MovieDetailDto findById(Long id);

    MovieDetailDto create(MovieRequest request);

    MovieDetailDto update(Long id, MovieRequest request);

    void delete(Long id);
}
