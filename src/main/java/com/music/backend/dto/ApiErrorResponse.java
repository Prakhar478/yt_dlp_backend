package com.music.backend.dto;

import java.time.Instant;

public record ApiErrorResponse(
        boolean success,
        String error,
        String path,
        String timestamp
) {

    public static ApiErrorResponse error(String message, String path) {
        return new ApiErrorResponse(false, message, path, Instant.now().toString());
    }
}
