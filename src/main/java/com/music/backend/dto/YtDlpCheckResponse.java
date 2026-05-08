package com.music.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record YtDlpCheckResponse(
        boolean installed,
        String version,
        String error
) {

    public static YtDlpCheckResponse installed(String version) {
        return new YtDlpCheckResponse(true, version, null);
    }

    public static YtDlpCheckResponse missing(String error) {
        return new YtDlpCheckResponse(false, null, error);
    }
}
