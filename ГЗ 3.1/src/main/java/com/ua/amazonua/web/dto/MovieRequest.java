package com.ua.amazonua.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record MovieRequest(
        @NotBlank String title,
        String director,
        @NotNull @Min(1888) Integer year,
        String genre,
        @Positive BigDecimal rating,
        String posterUrl
) {
}
