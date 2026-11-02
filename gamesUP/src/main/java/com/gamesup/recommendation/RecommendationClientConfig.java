package com.gamesup.recommendation;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/** Client HTTP dédié à l'API Python : URL, délais d'attente et clé d'API configurables. */
@Configuration
@EnableConfigurationProperties(RecommendationProperties.class)
public class RecommendationClientConfig {

	@Bean
	RestClient recommendationRestClient(RestClient.Builder builder, RecommendationProperties properties) {
		SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
		requestFactory.setConnectTimeout(properties.connectTimeout());
		requestFactory.setReadTimeout(properties.readTimeout());
		RestClient.Builder configured = builder.clone()
				.baseUrl(properties.baseUrl())
				.requestFactory(requestFactory);
		if (properties.apiKey() != null && !properties.apiKey().isBlank()) {
			configured.defaultHeader("X-API-Key", properties.apiKey());
		}
		return configured.build();
	}
}
