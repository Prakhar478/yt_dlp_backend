FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /app
COPY pom.xml .
RUN mvn -B -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre

RUN apt-get update \
    && apt-get install -y --no-install-recommends python3 python3-pip nodejs ca-certificates \
    && python3 -m pip install --no-cache-dir --break-system-packages yt-dlp curl_cffi \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY --from=build /app/target/music-backend-0.0.1-SNAPSHOT.jar app.jar

ENV PORT=8080
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
