# music-backend

Spring Boot backend for a music player app. It uses `yt-dlp` to search YouTube, read track metadata, and return fresh temporary audio stream URLs for content you own, have permission to use, or are testing lawfully.

This repository is backend-only. It does not include a frontend app, database, login, playlist storage, or saved downloads.

## Local Setup

Requirements:

- Java 21
- Maven
- Python 3 and pip
- `yt-dlp`
- Node.js or Deno, recommended for yt-dlp JavaScript extraction support

Install `yt-dlp` and `curl_cffi`:

```bash
python -m pip install -U yt-dlp curl_cffi
```

Check `yt-dlp`:

```bash
yt-dlp --version
```

Install Node.js if it is not already available:

```bash
node --version
```

If `node` is not found, install Node.js from your OS package manager or from `https://nodejs.org`.

## Run Locally

From this folder:

```bash
mvn spring-boot:run
```

Default URL:

```text
http://localhost:8080
```

The app uses a dynamic hosting port:

```properties
server.port=${PORT:8080}
```

## CORS

Development origins are enabled:

- `http://localhost:3000`
- `http://localhost:5173`
- `http://127.0.0.1:3000`
- `http://127.0.0.1:5173`

For hosted frontends, set:

```bash
APP_ALLOWED_ORIGINS=https://myfrontend.vercel.app,https://myapp.netlify.app
```

## API List

Health:

```bash
curl http://localhost:8080/api/health
```

yt-dlp check:

```bash
curl http://localhost:8080/api/yt/check
```

Search:

```bash
curl "http://localhost:8080/api/search?q=lofi%20beats"
```

Resolve best search match:

```bash
curl "http://localhost:8080/api/resolve?q=lofi%20beats"
```

Track metadata:

```bash
curl "http://localhost:8080/api/track/info?url=PASTE_VIDEO_URL"
```

Fresh stream URL:

```bash
curl "http://localhost:8080/api/track/stream-url?url=PASTE_VIDEO_URL"
```

Backend test player:

```text
http://localhost:8080/api/test/player
```

## Response Notes

Stream URLs are temporary. Do not cache them permanently. Request a fresh stream URL shortly before playback.

The backend caches:

- search results for 10 minutes
- track metadata for 30 minutes

The backend does not cache stream URLs.

Errors return JSON:

```json
{
  "success": false,
  "error": "Readable error message",
  "path": "/api/...",
  "timestamp": "2026-05-08T00:00:00Z"
}
```

## Docker

Build:

```bash
docker build -t music-backend .
```

Run:

```bash
docker run --rm -p 8080:8080 music-backend
```

Run with hosted frontend CORS:

```bash
docker run --rm -p 8080:8080 -e APP_ALLOWED_ORIGINS=https://myfrontend.vercel.app music-backend
```

## Hosting Notes

- Set `PORT` if your host provides a dynamic port.
- Set `APP_ALLOWED_ORIGINS` to your deployed frontend domain or domains.
- The Docker image installs Python 3, pip, `yt-dlp`, `curl_cffi`, and Node.js.
- Make sure your hosting provider allows outbound network requests required by `yt-dlp`.
- Keep `/api/health` available for platform health checks.
- Use `/api/test/player` only as a backend testing helper, not as the final frontend app.
