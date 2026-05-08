package com.music.backend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.music.backend.dto.ResolveResponse;
import com.music.backend.dto.SearchResultResponse;
import com.music.backend.dto.StreamUrlResponse;
import com.music.backend.dto.TrackInfoResponse;
import com.music.backend.dto.YtDlpCheckResponse;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

@Service
public class YtDlpService {

    private static final String YT_DLP_COMMAND = "yt-dlp";
    private static final String AUDIO_FORMAT = "bestaudio[ext=m4a]/bestaudio/best";
    private static final String STREAM_EXPIRES_NOTE = "This stream URL is temporary. Request a fresh one before playback.";
    private static final Duration YT_DLP_CHECK_TIMEOUT = Duration.ofSeconds(15);
    private static final Duration SEARCH_TIMEOUT = Duration.ofSeconds(45);
    private static final Duration METADATA_TIMEOUT = Duration.ofSeconds(45);
    private static final Duration STREAM_URL_TIMEOUT = Duration.ofSeconds(45);
    private static final Duration SEARCH_CACHE_TTL = Duration.ofMinutes(10);
    private static final Duration TRACK_INFO_CACHE_TTL = Duration.ofMinutes(30);

    private final ObjectMapper objectMapper;
    private final ConcurrentHashMap<String, CacheEntry<List<SearchResultResponse>>> searchCache = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, CacheEntry<TrackInfoResponse>> trackInfoCache = new ConcurrentHashMap<>();

    public YtDlpService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public YtDlpCheckResponse checkInstallation() {
        try {
            CommandResult result = runCommand(List.of(YT_DLP_COMMAND, "--version"), YT_DLP_CHECK_TIMEOUT);

            if (result.exitCode() == 0) {
                String version = firstLine(result.stdout());
                return YtDlpCheckResponse.installed(version);
            }

            return YtDlpCheckResponse.missing(readableError(result, "yt-dlp is not installed or not available in PATH"));
        } catch (IOException exception) {
            return YtDlpCheckResponse.missing("yt-dlp is not installed or not available in PATH");
        } catch (YtDlpTimeoutException exception) {
            return YtDlpCheckResponse.missing("yt-dlp version check timed out");
        } catch (YtDlpCommandException exception) {
            return YtDlpCheckResponse.missing(exception.getMessage());
        }
    }

    public boolean isYtDlpAvailable() {
        return checkInstallation().installed();
    }

    public TrackInfoResponse getTrackInfo(String url) {
        String cleanUrl = validateUrl(url);
        CacheEntry<TrackInfoResponse> cached = trackInfoCache.get(cleanUrl);
        if (cached != null && !cached.isExpired()) {
            return cached.value();
        }

        TrackInfoResponse response = fetchTrackInfo(cleanUrl);
        trackInfoCache.put(cleanUrl, CacheEntry.of(response, TRACK_INFO_CACHE_TTL));
        return response;
    }

    private TrackInfoResponse fetchTrackInfo(String cleanUrl) {
        CommandResult result = runYtDlpCommand(
                List.of(YT_DLP_COMMAND, "--no-playlist", "--dump-json", cleanUrl),
                METADATA_TIMEOUT
        );
        ensureSuccess(result, "Could not read track metadata from yt-dlp");

        JsonNode root = parseYtDlpJson(result.stdout());
        String title = textValue(root, "title", "");
        String artist = firstText(root, "artist", "uploader", "channel", "creator");
        String album = firstText(root, "album", "playlist", "channel");
        long duration = longValue(root, "duration", 0);
        String thumbnail = textValue(root, "thumbnail", "");
        String webpageUrl = textValue(root, "webpage_url", cleanUrl);

        return new TrackInfoResponse(title, artist, album, duration, thumbnail, webpageUrl);
    }

    public StreamUrlResponse getStreamUrl(String url) {
        String cleanUrl = validateUrl(url);
        CommandResult result = runYtDlpCommand(
                List.of(YT_DLP_COMMAND, "--no-playlist", "-f", AUDIO_FORMAT, "-g", cleanUrl),
                STREAM_URL_TIMEOUT
        );
        ensureSuccess(result, "Could not get a playable stream URL from yt-dlp");

        String streamUrl = result.stdout().lines()
                .map(String::trim)
                .filter(line -> line.startsWith("http://") || line.startsWith("https://"))
                .findFirst()
                .orElse("");

        if (streamUrl.isBlank()) {
            throw new YtDlpCommandException("yt-dlp did not return a playable stream URL");
        }

        return new StreamUrlResponse(streamUrl, AUDIO_FORMAT, STREAM_EXPIRES_NOTE);
    }

    public List<SearchResultResponse> search(String query) {
        String cleanQuery = validateSearchQuery(query);
        String cacheKey = cleanQuery.toLowerCase(Locale.ROOT);
        CacheEntry<List<SearchResultResponse>> cached = searchCache.get(cacheKey);
        if (cached != null && !cached.isExpired()) {
            return cached.value();
        }

        CommandResult result = runYtDlpCommand(
                List.of(YT_DLP_COMMAND, "--dump-json", "--flat-playlist", "ytsearch10:" + cleanQuery),
                SEARCH_TIMEOUT
        );
        ensureSuccess(result, "Could not search YouTube with yt-dlp");

        List<SearchResultResponse> results = List.copyOf(parseSearchResults(result.stdout()));
        searchCache.put(cacheKey, CacheEntry.of(results, SEARCH_CACHE_TTL));
        return results;
    }

    public ResolveResponse resolve(String query) {
        String cleanQuery = validateSearchQuery(query);
        List<SearchResultResponse> results = search(cleanQuery);
        if (results.isEmpty()) {
            throw new NoSearchResultsException("No search results found for: " + cleanQuery);
        }

        SearchResultResponse bestMatch = results.get(0);
        return new ResolveResponse(
                cleanQuery,
                new ResolveResponse.BestMatch(
                        bestMatch.title(),
                        bestMatch.url(),
                        bestMatch.channel(),
                        bestMatch.duration(),
                        bestMatch.thumbnail()
                )
        );
    }

    private String validateUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("url parameter is required");
        }

        String cleanUrl = url.trim();
        if (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://")) {
            throw new IllegalArgumentException("url must start with http:// or https://");
        }

        return cleanUrl;
    }

    private String validateSearchQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("q parameter is required");
        }

        String cleanQuery = query.trim();
        if (cleanQuery.length() > 100) {
            throw new IllegalArgumentException("q parameter must be 100 characters or less");
        }

        return cleanQuery;
    }

    private CommandResult runYtDlpCommand(List<String> command, Duration timeout) {
        try {
            return runCommand(command, timeout);
        } catch (IOException exception) {
            throw new YtDlpCommandException("yt-dlp is not installed or not available in PATH");
        }
    }

    private CommandResult runCommand(List<String> command, Duration timeout) throws IOException {
        Process process = new ProcessBuilder(command).start();

        CompletableFuture<String> stdoutFuture = CompletableFuture.supplyAsync(() -> readStream(process.getInputStream()));
        CompletableFuture<String> stderrFuture = CompletableFuture.supplyAsync(() -> readStream(process.getErrorStream()));

        try {
            boolean finished = process.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS);
            if (!finished) {
                process.destroyForcibly();
                throw new YtDlpTimeoutException("yt-dlp command timed out after " + timeout.toSeconds() + " seconds");
            }

            String stdout = readFuture(stdoutFuture);
            String stderr = readFuture(stderrFuture);
            return new CommandResult(process.exitValue(), stdout, stderr);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            process.destroyForcibly();
            throw new YtDlpCommandException("yt-dlp command was interrupted");
        }
    }

    private String readStream(InputStream inputStream) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            return reader.lines().collect(Collectors.joining(System.lineSeparator()));
        } catch (IOException exception) {
            return "";
        }
    }

    private String readFuture(CompletableFuture<String> future) {
        try {
            return future.get(2, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return "";
        } catch (ExecutionException | TimeoutException exception) {
            return "";
        }
    }

    private void ensureSuccess(CommandResult result, String fallbackMessage) {
        if (result.exitCode() != 0) {
            throw new YtDlpCommandException(readableError(result, fallbackMessage));
        }
    }

    private JsonNode parseYtDlpJson(String output) {
        if (output == null || output.isBlank()) {
            throw new YtDlpCommandException("yt-dlp did not return metadata");
        }

        try {
            return objectMapper.readTree(output);
        } catch (JsonProcessingException exception) {
            throw new YtDlpCommandException("yt-dlp returned metadata in an unexpected format");
        }
    }

    private List<SearchResultResponse> parseSearchResults(String output) {
        if (output == null || output.isBlank()) {
            return List.of();
        }

        List<SearchResultResponse> results = new ArrayList<>();
        for (String line : output.lines().map(String::trim).filter(line -> !line.isBlank()).toList()) {
            try {
                JsonNode node = objectMapper.readTree(line);
                if (node.has("entries") && node.path("entries").isArray()) {
                    for (JsonNode entry : node.path("entries")) {
                        addSearchResult(results, entry);
                    }
                } else {
                    addSearchResult(results, node);
                }
            } catch (JsonProcessingException exception) {
                throw new YtDlpCommandException("yt-dlp returned search results in an unexpected format");
            }
        }

        return results;
    }

    private void addSearchResult(List<SearchResultResponse> results, JsonNode node) {
        String id = textValue(node, "id", "");
        String title = textValue(node, "title", "");
        String url = searchResultUrl(node, id);

        if (id.isBlank() && url.isBlank() && title.isBlank()) {
            return;
        }

        results.add(new SearchResultResponse(
                id,
                title,
                url,
                firstText(node, "channel", "uploader", "creator"),
                longValue(node, "duration", 0),
                thumbnailValue(node)
        ));
    }

    private String searchResultUrl(JsonNode node, String id) {
        String webpageUrl = firstText(node, "webpage_url", "webpage_url_basename");
        if (webpageUrl.startsWith("http://") || webpageUrl.startsWith("https://")) {
            return webpageUrl;
        }

        String rawUrl = textValue(node, "url", "");
        if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) {
            return rawUrl;
        }

        String videoId = !id.isBlank() ? id : rawUrl;
        if (!videoId.isBlank()) {
            return "https://www.youtube.com/watch?v=" + videoId;
        }

        return "";
    }

    private String thumbnailValue(JsonNode node) {
        String thumbnail = textValue(node, "thumbnail", "");
        if (!thumbnail.isBlank()) {
            return thumbnail;
        }

        JsonNode thumbnails = node.path("thumbnails");
        if (thumbnails.isArray() && !thumbnails.isEmpty()) {
            for (int index = thumbnails.size() - 1; index >= 0; index--) {
                String url = textValue(thumbnails.get(index), "url", "");
                if (!url.isBlank()) {
                    return url;
                }
            }
        }

        return "";
    }

    private String textValue(JsonNode root, String fieldName, String fallback) {
        JsonNode value = root.path(fieldName);
        if (value.isMissingNode() || value.isNull()) {
            return fallback;
        }

        String text = value.asText("").trim();
        return text.isEmpty() ? fallback : text;
    }

    private String firstText(JsonNode root, String... fieldNames) {
        for (String fieldName : fieldNames) {
            String value = textValue(root, fieldName, "");
            if (!value.isBlank()) {
                return value;
            }
        }

        return "";
    }

    private long longValue(JsonNode root, String fieldName, long fallback) {
        JsonNode value = root.path(fieldName);
        if (value.isNumber()) {
            return value.asLong();
        }
        if (value.isTextual()) {
            try {
                return Long.parseLong(value.asText());
            } catch (NumberFormatException exception) {
                return fallback;
            }
        }

        return fallback;
    }

    private String readableError(CommandResult result, String fallbackMessage) {
        return compact(firstNonBlank(result.stderr(), result.stdout(), fallbackMessage));
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }

        return "";
    }

    private String firstLine(String value) {
        return value == null ? "" : value.lines().findFirst().orElse("").trim();
    }

    private String compact(String value) {
        String trimmed = value == null ? "" : value.replace("\r", "").trim();
        if (trimmed.length() <= 1200) {
            return trimmed;
        }

        return trimmed.substring(0, 1200) + "...";
    }

    private record CommandResult(int exitCode, String stdout, String stderr) {
    }

    private record CacheEntry<T>(T value, Instant expiresAt) {

        static <T> CacheEntry<T> of(T value, Duration ttl) {
            return new CacheEntry<>(value, Instant.now().plus(ttl));
        }

        boolean isExpired() {
            return Instant.now().isAfter(expiresAt);
        }
    }

    public static class NoSearchResultsException extends RuntimeException {
        public NoSearchResultsException(String message) {
            super(message);
        }
    }

    public static class YtDlpCommandException extends RuntimeException {
        public YtDlpCommandException(String message) {
            super(message);
        }
    }

    public static class YtDlpTimeoutException extends RuntimeException {
        public YtDlpTimeoutException(String message) {
            super(message);
        }
    }
}
