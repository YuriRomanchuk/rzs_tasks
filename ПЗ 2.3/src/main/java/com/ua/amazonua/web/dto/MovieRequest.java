package com.ua.amazonua.web.dto;

import java.math.BigDecimal;

public record MovieRequest(
        String title,
        String director,
        Integer year,
        String genre,
        BigDecimal rating,
        String posterUrl
) {
}
