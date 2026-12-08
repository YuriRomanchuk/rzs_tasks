package com.ua.amazonua.web.dto;

import java.time.Instant;

public record CommentDto(
        String id,
        Long movieId,
        String author,
        int rating,
        String text,
        Instant createdAt
) {
}
