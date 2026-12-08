package com.ua.amazonua.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record MovieRequest(
        @NotBlank(message = "Назва фільму не може бути порожньою")
        String title,

        String director,

        @NotNull(message = "Рік не може бути порожнім")
        @Min(value = 1888, message = "Рік має бути не менше 1888")
        Integer year,

        @NotBlank(message = "Жанр не може бути порожнім")
        String genre,

        @NotNull(message = "Рейтинг не може бути порожнім")
        @Positive(message = "Рейтинг має бути більше нуля")
        BigDecimal rating,

        String posterUrl
) {
}
