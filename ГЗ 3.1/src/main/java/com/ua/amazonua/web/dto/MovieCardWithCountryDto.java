package com.ua.amazonua.web.dto;

public record MovieCardWithCountryDto(
        Long id,
        String title,
        String director,
        Integer year,
        String country
) {
}
