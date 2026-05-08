package com.music.backend.dto;

public record ResolveResponse(
        String query,
        BestMatch bestMatch
) {

    public record BestMatch(
            String title,
            String url,
            String channel,
            long duration,
            String thumbnail
    ) {
    }
}
