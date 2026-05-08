package com.music.backend.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestPlayerController {

    @GetMapping(value = "/api/test/player", produces = MediaType.TEXT_HTML_VALUE)
    public String testPlayer() {
        return """
                <!doctype html>
                <html lang="en">
                <head>
                    <meta charset="utf-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1">
                    <title>Music Backend Test Player</title>
                    <style>
                        :root {
                            color-scheme: light;
                            font-family: Arial, Helvetica, sans-serif;
                            background: #f4f6f8;
                            color: #18202a;
                        }

                        * {
                            box-sizing: border-box;
                        }

                        body {
                            margin: 0;
                            min-height: 100vh;
                            padding: 32px 16px;
                            background: #f4f6f8;
                        }

                        main {
                            width: min(920px, 100%);
                            margin: 0 auto;
                        }

                        h1 {
                            margin: 0 0 20px;
                            font-size: 30px;
                            line-height: 1.2;
                        }

                        .panel,
                        .metadata {
                            background: #ffffff;
                            border: 1px solid #d9e0e7;
                            border-radius: 8px;
                            box-shadow: 0 10px 30px rgba(18, 31, 46, 0.08);
                        }

                        .panel {
                            padding: 20px;
                            margin-bottom: 16px;
                        }

                        .search-results {
                            display: grid;
                            grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
                            gap: 12px;
                            margin-top: 16px;
                        }

                        .search-card {
                            display: grid;
                            grid-template-columns: 86px 1fr;
                            gap: 10px;
                            width: 100%;
                            min-height: 72px;
                            height: auto;
                            padding: 8px;
                            border: 1px solid #d9e0e7;
                            border-radius: 8px;
                            background: #ffffff;
                            color: #18202a;
                            text-align: left;
                            box-shadow: none;
                        }

                        .search-card:hover {
                            border-color: #2457d6;
                        }

                        .search-card img {
                            width: 86px;
                            aspect-ratio: 16 / 9;
                            object-fit: cover;
                            border-radius: 5px;
                            background: #e5eaf0;
                        }

                        .search-card-title,
                        .search-card-channel {
                            display: block;
                            overflow-wrap: anywhere;
                            line-height: 1.3;
                        }

                        .search-card-title {
                            font-size: 13px;
                            font-weight: 700;
                        }

                        .search-card-channel {
                            margin-top: 4px;
                            font-size: 12px;
                            color: #617083;
                        }

                        label {
                            display: block;
                            margin-bottom: 8px;
                            font-size: 14px;
                            font-weight: 700;
                            color: #3b4654;
                        }

                        .input-row {
                            display: flex;
                            gap: 10px;
                            align-items: stretch;
                        }

                        input {
                            flex: 1;
                            min-width: 0;
                            height: 44px;
                            padding: 0 12px;
                            border: 1px solid #bac6d3;
                            border-radius: 6px;
                            font-size: 15px;
                        }

                        button {
                            height: 44px;
                            padding: 0 16px;
                            border: 0;
                            border-radius: 6px;
                            background: #2457d6;
                            color: #ffffff;
                            font-size: 14px;
                            font-weight: 700;
                            cursor: pointer;
                            white-space: nowrap;
                        }

                        button.secondary {
                            background: #0f766e;
                        }

                        button:disabled {
                            opacity: 0.6;
                            cursor: wait;
                        }

                        audio {
                            width: 100%;
                            margin-top: 16px;
                        }

                        .message {
                            min-height: 22px;
                            margin-top: 14px;
                            font-size: 14px;
                            color: #526171;
                        }

                        .message.error {
                            color: #b42318;
                        }

                        .empty-results {
                            margin: 0;
                            font-size: 14px;
                            color: #617083;
                        }

                        .metadata {
                            display: grid;
                            grid-template-columns: 180px 1fr;
                            gap: 18px;
                            padding: 18px;
                        }

                        .metadata.hidden {
                            display: none;
                        }

                        .thumbnail {
                            width: 100%;
                            aspect-ratio: 16 / 9;
                            object-fit: cover;
                            border-radius: 6px;
                            background: #e5eaf0;
                        }

                        .field {
                            margin-bottom: 10px;
                        }

                        .field span {
                            display: block;
                            margin-bottom: 3px;
                            font-size: 12px;
                            font-weight: 700;
                            letter-spacing: 0;
                            color: #617083;
                            text-transform: uppercase;
                        }

                        .field strong {
                            display: block;
                            overflow-wrap: anywhere;
                            font-size: 16px;
                            line-height: 1.35;
                        }

                        @media (max-width: 720px) {
                            body {
                                padding: 20px 12px;
                            }

                            h1 {
                                font-size: 24px;
                            }

                            .input-row {
                                flex-direction: column;
                            }

                            button {
                                width: 100%;
                            }

                            .metadata {
                                grid-template-columns: 1fr;
                            }
                        }
                    </style>
                </head>
                <body>
                    <main>
                        <h1>Music Backend Test Player</h1>

                        <section class="panel">
                            <label for="searchQuery">Search by song name</label>
                            <div class="input-row">
                                <input
                                    id="searchQuery"
                                    type="text"
                                    maxlength="100"
                                    placeholder="Search YouTube"
                                >
                                <button id="searchButton" type="button">Search</button>
                            </div>
                            <div id="searchResults" class="search-results"></div>
                        </section>

                        <section class="panel">
                            <label for="videoUrl">YouTube or video URL</label>
                            <div class="input-row">
                                <input
                                    id="videoUrl"
                                    type="url"
                                    value="https://www.youtube.com/watch?v=jNQXAC9IVRw"
                                    placeholder="Paste a video URL"
                                >
                                <button id="infoButton" type="button">Get Info</button>
                                <button id="playButton" class="secondary" type="button">Get Stream &amp; Play</button>
                            </div>

                            <audio id="audioPlayer" controls></audio>
                            <div id="message" class="message"></div>
                        </section>

                        <section id="metadataCard" class="metadata hidden" aria-live="polite">
                            <img id="thumbnail" class="thumbnail" alt="Track thumbnail">
                            <div>
                                <div class="field">
                                    <span>Title</span>
                                    <strong id="title">-</strong>
                                </div>
                                <div class="field">
                                    <span>Artist</span>
                                    <strong id="artist">-</strong>
                                </div>
                                <div class="field">
                                    <span>Album</span>
                                    <strong id="album">-</strong>
                                </div>
                                <div class="field">
                                    <span>Duration</span>
                                    <strong id="duration">-</strong>
                                </div>
                            </div>
                        </section>
                    </main>

                    <script>
                        const searchInput = document.getElementById("searchQuery");
                        const searchButton = document.getElementById("searchButton");
                        const searchResults = document.getElementById("searchResults");
                        const urlInput = document.getElementById("videoUrl");
                        const infoButton = document.getElementById("infoButton");
                        const playButton = document.getElementById("playButton");
                        const audioPlayer = document.getElementById("audioPlayer");
                        const message = document.getElementById("message");
                        const metadataCard = document.getElementById("metadataCard");
                        const thumbnail = document.getElementById("thumbnail");
                        const title = document.getElementById("title");
                        const artist = document.getElementById("artist");
                        const album = document.getElementById("album");
                        const duration = document.getElementById("duration");

                        searchButton.addEventListener("click", searchTracks);
                        searchInput.addEventListener("keydown", function (event) {
                            if (event.key === "Enter") {
                                searchTracks();
                            }
                        });
                        infoButton.addEventListener("click", getInfo);
                        playButton.addEventListener("click", getStreamAndPlay);

                        async function searchTracks() {
                            const query = searchInput.value.trim();
                            if (!query) {
                                showError("Type a song name to search.");
                                return;
                            }
                            if (query.length > 100) {
                                showError("Search query must be 100 characters or less.");
                                return;
                            }

                            setLoading(true, "Searching YouTube...");
                            try {
                                const data = await fetchJson("/api/search?q=" + encodeURIComponent(query));
                                showSearchResults(data);
                                setMessage(data.length ? "Select a search result to fill the video URL." : "No results found.");
                            } catch (error) {
                                showError(error.message);
                            } finally {
                                setLoading(false);
                            }
                        }

                        async function getInfo() {
                            const videoUrl = readUrl();
                            if (!videoUrl) {
                                return;
                            }

                            setLoading(true, "Loading track info...");
                            try {
                                const data = await fetchJson("/api/track/info?url=" + encodeURIComponent(videoUrl));
                                showMetadata(data);
                                setMessage("Track info loaded.");
                            } catch (error) {
                                showError(error.message);
                            } finally {
                                setLoading(false);
                            }
                        }

                        async function getStreamAndPlay() {
                            const videoUrl = readUrl();
                            if (!videoUrl) {
                                return;
                            }

                            setLoading(true, "Getting fresh stream URL...");
                            try {
                                const data = await fetchJson("/api/track/stream-url?url=" + encodeURIComponent(videoUrl));
                                audioPlayer.src = data.streamUrl;
                                await audioPlayer.play();
                                setMessage("Playback started.");
                            } catch (error) {
                                showError(error.message);
                            } finally {
                                setLoading(false);
                            }
                        }

                        async function fetchJson(path) {
                            const response = await fetch(path);
                            let data = null;

                            try {
                                data = await response.json();
                            } catch (error) {
                                throw new Error("The server returned an unreadable response.");
                            }

                            if (!response.ok) {
                                throw new Error(data.error || "Request failed.");
                            }

                            return data;
                        }

                        function showSearchResults(results) {
                            searchResults.innerHTML = "";

                            if (!Array.isArray(results) || results.length === 0) {
                                const empty = document.createElement("p");
                                empty.className = "empty-results";
                                empty.textContent = "No results found.";
                                searchResults.appendChild(empty);
                                return;
                            }

                            results.forEach(function (result) {
                                const card = document.createElement("button");
                                card.className = "search-card";
                                card.type = "button";

                                const image = document.createElement("img");
                                image.alt = "";
                                if (result.thumbnail) {
                                    image.src = result.thumbnail;
                                }

                                const text = document.createElement("div");
                                const resultTitle = document.createElement("span");
                                resultTitle.className = "search-card-title";
                                resultTitle.textContent = result.title || "Untitled";

                                const resultChannel = document.createElement("span");
                                resultChannel.className = "search-card-channel";
                                resultChannel.textContent = result.channel || "Unknown channel";

                                text.appendChild(resultTitle);
                                text.appendChild(resultChannel);
                                card.appendChild(image);
                                card.appendChild(text);

                                card.addEventListener("click", function () {
                                    urlInput.value = result.url || "";
                                    audioPlayer.removeAttribute("src");
                                    setMessage("Selected: " + (result.title || result.url || "search result"));
                                });

                                searchResults.appendChild(card);
                            });
                        }

                        function readUrl() {
                            const videoUrl = urlInput.value.trim();
                            if (!videoUrl) {
                                showError("Paste a video URL first.");
                                return "";
                            }
                            if (!videoUrl.startsWith("http://") && !videoUrl.startsWith("https://")) {
                                showError("The URL must start with http:// or https://.");
                                return "";
                            }
                            return videoUrl;
                        }

                        function showMetadata(data) {
                            title.textContent = data.title || "-";
                            artist.textContent = data.artist || "-";
                            album.textContent = data.album || "-";
                            duration.textContent = formatDuration(data.duration);

                            if (data.thumbnail) {
                                thumbnail.src = data.thumbnail;
                                thumbnail.style.display = "block";
                            } else {
                                thumbnail.removeAttribute("src");
                                thumbnail.style.display = "none";
                            }

                            metadataCard.classList.remove("hidden");
                        }

                        function formatDuration(seconds) {
                            const totalSeconds = Number(seconds || 0);
                            if (!totalSeconds) {
                                return "0:00";
                            }

                            const minutes = Math.floor(totalSeconds / 60);
                            const remainingSeconds = totalSeconds % 60;
                            return minutes + ":" + String(remainingSeconds).padStart(2, "0");
                        }

                        function setLoading(isLoading, loadingMessage) {
                            searchButton.disabled = isLoading;
                            infoButton.disabled = isLoading;
                            playButton.disabled = isLoading;
                            if (isLoading) {
                                setMessage(loadingMessage);
                            }
                        }

                        function setMessage(text) {
                            message.textContent = text || "";
                            message.classList.remove("error");
                        }

                        function showError(text) {
                            message.textContent = text || "Something went wrong.";
                            message.classList.add("error");
                        }
                    </script>
                </body>
                </html>
                """;
    }
}
