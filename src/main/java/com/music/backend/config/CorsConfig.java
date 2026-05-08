package com.music.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private static final Set<String> LOCAL_ALLOWED_ORIGINS = Set.of(
            "http://localhost:3000",
            "http://localhost:5173",
            "http://127.0.0.1:3000",
            "http://127.0.0.1:5173"
    );

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(allowedOrigins())
                .allowedMethods("GET", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);
    }

    private String[] allowedOrigins() {
        Set<String> origins = new LinkedHashSet<>(LOCAL_ALLOWED_ORIGINS);
        String configuredOrigins = firstConfiguredOrigins();

        if (configuredOrigins != null && !configuredOrigins.isBlank()) {
            Arrays.stream(configuredOrigins.split(","))
                    .map(String::trim)
                    .filter(origin -> !origin.isBlank())
                    .forEach(origins::add);
        }

        return origins.toArray(String[]::new);
    }

    private String firstConfiguredOrigins() {
        String environmentValue = System.getenv("APP_ALLOWED_ORIGINS");
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue;
        }

        String systemPropertyValue = System.getProperty("APP_ALLOWED_ORIGINS");
        if (systemPropertyValue != null && !systemPropertyValue.isBlank()) {
            return systemPropertyValue;
        }

        return System.getProperty("app.allowed.origins", "");
    }
}
