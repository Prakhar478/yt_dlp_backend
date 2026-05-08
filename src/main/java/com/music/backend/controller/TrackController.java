package com.music.backend.controller;

import com.music.backend.dto.StreamUrlResponse;
import com.music.backend.dto.TrackInfoResponse;
import com.music.backend.service.YtDlpService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/track")
public class TrackController {

    private final YtDlpService ytDlpService;

    public TrackController(YtDlpService ytDlpService) {
        this.ytDlpService = ytDlpService;
    }

    @GetMapping("/info")
    public TrackInfoResponse getTrackInfo(@RequestParam String url) {
        return ytDlpService.getTrackInfo(url);
    }

    @GetMapping("/stream-url")
    public StreamUrlResponse getStreamUrl(@RequestParam String url) {
        return ytDlpService.getStreamUrl(url);
    }
}
