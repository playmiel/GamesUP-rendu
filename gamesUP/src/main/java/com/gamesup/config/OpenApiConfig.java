package com.gamesup.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentation interactive : /swagger-ui.html (contrat consommé par le front Angular). */
@Configuration
public class OpenApiConfig {

	@Bean
	OpenAPI gamesUpOpenApi() {
		return new OpenAPI().info(new Info()
				.title("GamesUP API")
				.description("API REST de la boutique de jeux de société GamesUP")
				.version("1.0.0"));
	}
}
