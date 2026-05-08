package com.music.backend.controller;

import com.music.backend.dto.YtDlpCheckResponse;
import com.music.backend.service.YtDlpService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api")
public class HealthController {

    private final YtDlpService ytDlpService;

    public HealthController(YtDlpService ytDlpService) {
        this.ytDlpService = ytDlpService;
    }

    @GetMapping("/health")
    public HealthResponse health() {
        return new HealthResponse("ok", "music-backend", ytDlpService.isYtDlpAvailable(), Instant.now().toString());
    }

    @GetMapping("/yt/check")
    public YtDlpCheckResponse checkYtDlp() {
        return ytDlpService.checkInstallation();
    }

    private record HealthResponse(String status, String app, boolean ytDlpAvailable, String timestamp) {
    }
}
