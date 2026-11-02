package com.gamesup.user;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gamesup.support.IntegrationTest;
import java.util.Map;
import org.junit.jupiter.api.Test;

class UserIntegrationTest extends IntegrationTest {

	@Test
	void adminListsAndManagesClients() throws Exception {
		String admin = adminToken();
		registerClient("client@test.fr");
		long clientId = userRepository.findByEmailIgnoreCase("client@test.fr").orElseThrow().getId();
		long adminId = userRepository.findByEmailIgnoreCase("admin@test.fr").orElseThrow().getId();

		perform(get("/api/users"), admin, null).andExpect(jsonPath("$.page.totalElements").value(2));
		perform(get("/api/users/" + clientId), admin, null).andExpect(jsonPath("$.email").value("client@test.fr"));
		perform(put("/api/users/" + clientId + "/role"), admin, Map.of("role", "ADMIN"))
				.andExpect(jsonPath("$.role").value("ADMIN"));
		perform(put("/api/users/" + adminId + "/role"), admin, Map.of("role", "CLIENT"))
				.andExpect(status().isUnprocessableEntity());
		perform(delete("/api/users/" + adminId), admin, null).andExpect(status().isUnprocessableEntity());
		perform(delete("/api/users/" + clientId), admin, null).andExpect(status().isNoContent());
		perform(get("/api/users/" + clientId), admin, null).andExpect(status().isNotFound());
	}
}
