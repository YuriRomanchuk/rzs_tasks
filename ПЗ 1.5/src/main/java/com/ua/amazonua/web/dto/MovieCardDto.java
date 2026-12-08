package com.ua.amazonua.web.dto;

import java.math.BigDecimal;

public record MovieCardDto(
        Long id,
        String title,
        String director,
        Integer year
) {
}
