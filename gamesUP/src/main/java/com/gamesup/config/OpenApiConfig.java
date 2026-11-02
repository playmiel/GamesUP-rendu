package com.gamesup.config;

import com.gamesup.security.CurrentUser;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentation interactive : /swagger-ui.html (contrat consommé par le front Angular). */
@Configuration
public class OpenApiConfig {

	private static final String BEARER = "bearerAuth";

	static {
		// CurrentUser est résolu depuis le jeton, ce n'est pas un paramètre de requête
		SpringDocUtils.getConfig().addRequestWrapperToIgnore(CurrentUser.class);
	}

	@Bean
	OpenAPI gamesUpOpenApi() {
		return new OpenAPI()
				.info(new Info()
						.title("GamesUP API")
						.description("API REST de la boutique de jeux de société GamesUP")
						.version("1.0.0"))
				.components(new Components().addSecuritySchemes(BEARER,
						new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
				.addSecurityItem(new SecurityRequirement().addList(BEARER));
	}
}
