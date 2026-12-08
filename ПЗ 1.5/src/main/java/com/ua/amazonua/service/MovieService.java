package com.ua.amazonua.service;

import com.ua.amazonua.web.dto.MovieCardDto;
import com.ua.amazonua.web.dto.MovieDetailDto;
import com.ua.amazonua.web.dto.MovieRequest;

import java.util.List;

public interface MovieService {

    
    List<MovieCardDto> findAll(String genre);

    
    MovieDetailDto findById(Long id);

    
    MovieDetailDto create(MovieRequest request);

    
    MovieDetailDto update(Long id, MovieRequest request);

    
    void delete(Long id);
}
