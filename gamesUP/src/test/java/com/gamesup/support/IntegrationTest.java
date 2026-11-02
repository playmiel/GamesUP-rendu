package com.gamesup.support;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gamesup.user.Role;
import com.gamesup.user.User;
import com.gamesup.user.UserRepository;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Base des tests d'intégration : application complète (sécurité JWT réelle, Hibernate, H2),
 * requêtes HTTP simulées par MockMvc. La base est vidée après chaque test.
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class IntegrationTest {

	protected static final String PASSWORD = "Password123";

	@Autowired
	protected MockMvc mockMvc;
	@Autowired
	protected ObjectMapper objectMapper;
	@Autowired
	protected UserRepository userRepository;
	@Autowired
	private PasswordEncoder passwordEncoder;
	@Autowired
	private JdbcTemplate jdbcTemplate;

	@AfterEach
	void cleanDatabase() {
		List<String> tables = jdbcTemplate.queryForList(
				"SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = 'PUBLIC'", String.class);
		jdbcTemplate.execute("SET REFERENTIAL_INTEGRITY FALSE");
		tables.forEach(table -> jdbcTemplate.execute("TRUNCATE TABLE " + table + " RESTART IDENTITY"));
		jdbcTemplate.execute("SET REFERENTIAL_INTEGRITY TRUE");
	}

	/** Inscrit un client via l'API et renvoie son jeton. */
	protected String registerClient(String email) throws Exception {
		JsonNode body = json(perform(post("/api/auth/register"), null,
				Map.of("email", email, "password", PASSWORD, "firstName", "Jean", "lastName", "Dupont"))
				.andExpect(status().isCreated()));
		return body.get("accessToken").asText();
	}

	/** Crée un administrateur en base puis s'authentifie via l'API. */
	protected String adminToken() throws Exception {
		if (!userRepository.existsByEmailIgnoreCase("admin@test.fr")) {
			userRepository.save(new User("admin@test.fr", passwordEncoder.encode(PASSWORD), "Ada", "Admin", Role.ADMIN));
		}
		return login("admin@test.fr", PASSWORD);
	}

	protected String login(String email, String password) throws Exception {
		return json(perform(post("/api/auth/login"), null, Map.of("email", email, "password", password))
				.andExpect(status().isOk())).get("accessToken").asText();
	}

	/** Crée une catégorie, un éditeur, un auteur puis un jeu ; renvoie l'id du jeu. */
	protected long createGame(String adminToken, String name, String price, int stock) throws Exception {
		long categoryId = createNamed(adminToken, "/api/categories", "Catégorie " + name);
		long publisherId = createNamed(adminToken, "/api/publishers", "Éditeur " + name);
		long authorId = createNamed(adminToken, "/api/authors", "Auteur " + name);
		Map<String, Object> game = Map.of("name", name, "price", price, "minPlayers", 2, "maxPlayers", 4, "minAge", 8,
				"categoryId", categoryId, "publisherId", publisherId, "authorIds", List.of(authorId), "initialStock", stock);
		return json(perform(post("/api/games"), adminToken, game).andExpect(status().isCreated())).get("id").asLong();
	}

	protected long createNamed(String adminToken, String path, String name) throws Exception {
		return json(perform(post(path), adminToken, Map.of("name", name)).andExpect(status().isCreated()))
				.get("id").asLong();
	}

	protected ResultActions perform(MockHttpServletRequestBuilder request, String token, Object body) throws Exception {
		if (token != null) {
			request.header("Authorization", "Bearer " + token);
		}
		if (body != null) {
			request.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body));
		}
		return mockMvc.perform(request);
	}

	protected JsonNode json(ResultActions result) throws Exception {
		return objectMapper.readTree(result.andReturn().getResponse().getContentAsString());
	}
}
