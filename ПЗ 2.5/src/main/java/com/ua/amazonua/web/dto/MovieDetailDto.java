package com.ua.amazonua.web.dto;

import java.math.BigDecimal;

public record MovieDetailDto(
        Long id,
        String title,
        String director,
        Integer year,
        String genre,
        BigDecimal rating,
        String posterUrl
) {
}
