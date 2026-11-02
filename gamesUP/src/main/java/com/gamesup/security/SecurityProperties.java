package com.gamesup.security;

import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "gamesup.security")
public record SecurityProperties(Jwt jwt, Cors cors) {

	public record Jwt(String secret, Duration expiration, String issuer) {
	}

	public record Cors(List<String> allowedOrigins) {
	}
}
