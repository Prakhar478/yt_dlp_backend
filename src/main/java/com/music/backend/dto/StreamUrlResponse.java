package com.music.backend.dto;

public record StreamUrlResponse(
        String streamUrl,
        String format,
        String expiresNote
) {
}
