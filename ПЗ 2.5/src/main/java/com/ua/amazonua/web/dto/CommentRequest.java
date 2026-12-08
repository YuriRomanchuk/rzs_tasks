package com.ua.amazonua.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CommentRequest(
        @NotBlank String author,
        @Min(1) @Max(5) int rating,
        @NotBlank String text
) {
}
