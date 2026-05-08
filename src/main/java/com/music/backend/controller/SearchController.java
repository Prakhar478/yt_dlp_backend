package com.music.backend.controller;

import com.music.backend.dto.ResolveResponse;
import com.music.backend.dto.SearchResultResponse;
import com.music.backend.service.YtDlpService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SearchController {

    private final YtDlpService ytDlpService;

    public SearchController(YtDlpService ytDlpService) {
        this.ytDlpService = ytDlpService;
    }

    @GetMapping("/search")
    public List<SearchResultResponse> search(@RequestParam String q) {
        return ytDlpService.search(q);
    }

    @GetMapping("/resolve")
    public ResolveResponse resolve(@RequestParam String q) {
        return ytDlpService.resolve(q);
    }
}
