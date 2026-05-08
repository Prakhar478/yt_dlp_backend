package com.music.backend.dto;

public record SearchResultResponse(
        String id,
        String title,
        String url,
        String channel,
        long duration,
        String thumbnail
) {
}
