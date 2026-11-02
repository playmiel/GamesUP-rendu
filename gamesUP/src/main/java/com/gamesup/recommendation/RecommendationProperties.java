package com.gamesup.recommendation;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "gamesup.recommendation")
public record RecommendationProperties(String baseUrl, Duration connectTimeout, Duration readTimeout, String apiKey,
		int defaultLimit) {
}
