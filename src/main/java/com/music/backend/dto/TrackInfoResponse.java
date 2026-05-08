package com.music.backend.dto;

public record TrackInfoResponse(
        String title,
        String artist,
        String album,
        long duration,
        String thumbnail,
        String webpageUrl
) {
}
