package com.gamesup.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gamesup.support.IntegrationTest;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AuthIntegrationTest extends IntegrationTest {

	@Test
	void registerThenLoginThenReadOwnProfile() throws Exception {
		registerClient("jean@test.fr");
		String token = login("JEAN@test.fr", PASSWORD);

		perform(get("/api/users/me"), token, null)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("jean@test.fr"))
				.andExpect(jsonPath("$.role").value("CLIENT"))
				.andExpect(jsonPath("$.password").doesNotExist());
	}

	@Test
	void registerRejectsDuplicateEmailAndInvalidPayload() throws Exception {
		registerClient("jean@test.fr");

		perform(post("/api/auth/register"), null,
				Map.of("email", "jean@test.fr", "password", PASSWORD, "firstName", "J", "lastName", "D"))
				.andExpect(status().isConflict());
		perform(post("/api/auth/register"), null,
				Map.of("email", "pas-un-email", "password", "court", "firstName", "", "lastName", "D"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.email").exists())
				.andExpect(jsonPath("$.errors.password").exists())
				.andExpect(jsonPath("$.errors.firstName").exists());
	}

	@Test
	void loginWithWrongPasswordIsUnauthorized() throws Exception {
		registerClient("jean@test.fr");

		perform(post("/api/auth/login"), null, Map.of("email", "jean@test.fr", "password", "mauvais"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.status").value(401));
	}

	@Test
	void protectedEndpointRequiresValidToken() throws Exception {
		perform(get("/api/users/me"), null, null).andExpect(status().isUnauthorized());
		perform(get("/api/users/me"), "jeton.invalide.signature", null).andExpect(status().isUnauthorized());
	}

	@Test
	void malformedJsonIsBadRequest() throws Exception {
		mockMvc.perform(post("/api/auth/login").contentType("application/json").content("{pas du json"))
				.andExpect(status().isBadRequest());
	}
}
