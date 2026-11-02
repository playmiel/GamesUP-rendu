package com.gamesup.game;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gamesup.support.IntegrationTest;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CatalogIntegrationTest extends IntegrationTest {

	@Test
	void adminManagesCatalogAndAnyoneCanBrowse() throws Exception {
		String admin = adminToken();
		long gameId = createGame(admin, "Azul", "39.90", 5);

		perform(get("/api/games/" + gameId), null, null)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Azul"))
				.andExpect(jsonPath("$.stock").value(5))
				.andExpect(jsonPath("$.authors", hasSize(1)));
		perform(get("/api/categories"), null, null).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
		perform(get("/api/publishers"), null, null).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
		perform(get("/api/authors"), null, null).andExpect(status().isOk()).andExpect(jsonPath("$.content", hasSize(1)));
	}

	@Test
	void clientCannotModifyCatalog() throws Exception {
		String client = registerClient("client@test.fr");

		perform(post("/api/categories"), client, Map.of("name", "Interdit")).andExpect(status().isForbidden());
		perform(post("/api/categories"), null, Map.of("name", "Interdit")).andExpect(status().isUnauthorized());
		perform(get("/api/inventory"), client, null).andExpect(status().isForbidden());
		perform(get("/api/users"), client, null).andExpect(status().isForbidden());
	}

	@Test
	void searchCombinesCriteriaWithPagination() throws Exception {
		String admin = adminToken();
		createGame(admin, "Catan", "39.90", 3);
		createGame(admin, "Catan Junior", "24.90", 0);
		createGame(admin, "Dixit", "29.90", 2);

		perform(get("/api/games").param("name", "CATAN"), null, null)
				.andExpect(jsonPath("$.page.totalElements").value(2));
		perform(get("/api/games").param("name", "catan").param("maxPrice", "30"), null, null)
				.andExpect(jsonPath("$.content[0].name").value("Catan Junior"))
				.andExpect(jsonPath("$.page.totalElements").value(1));
		perform(get("/api/games").param("inStock", "true").param("players", "3").param("age", "10")
				.param("minPrice", "25").param("sort", "price,desc"), null, null)
				.andExpect(jsonPath("$.content[*].name", contains("Catan", "Dixit")));
		perform(get("/api/games").param("players", "6"), null, null)
				.andExpect(jsonPath("$.page.totalElements").value(0));
		perform(get("/api/games").param("size", "1").param("page", "1"), null, null)
				.andExpect(jsonPath("$.content", hasSize(1)))
				.andExpect(jsonPath("$.page.totalPages").value(3));
	}

	@Test
	void searchByCategoryPublisherAndAuthor() throws Exception {
		String admin = adminToken();
		long catanId = createGame(admin, "Catan", "39.90", 3);
		createGame(admin, "Dixit", "29.90", 2);
		long categoryId = json(perform(get("/api/games/" + catanId), null, null)).get("category").get("id").asLong();
		long publisherId = json(perform(get("/api/games/" + catanId), null, null)).get("publisher").get("id").asLong();
		long authorId = json(perform(get("/api/games/" + catanId), null, null)).get("authors").get(0).get("id").asLong();

		for (String[] filter : new String[][] {
				{"categoryId", String.valueOf(categoryId)},
				{"publisherId", String.valueOf(publisherId)},
				{"authorId", String.valueOf(authorId)}}) {
			perform(get("/api/games").param(filter[0], filter[1]), null, null)
					.andExpect(jsonPath("$.page.totalElements").value(1))
					.andExpect(jsonPath("$.content[0].name").value("Catan"));
		}
	}

	@Test
	void validationAndErrorFormats() throws Exception {
		String admin = adminToken();
		createNamed(admin, "/api/categories", "Famille");

		perform(post("/api/games"), admin, Map.of("name", "", "price", -1, "minPlayers", 5, "maxPlayers", 2))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.name").exists())
				.andExpect(jsonPath("$.errors.price").exists())
				.andExpect(jsonPath("$.errors.categoryId").exists())
				.andExpect(jsonPath("$.errors.playerRangeValid").exists());
		perform(post("/api/categories"), admin, Map.of("name", "famille")).andExpect(status().isConflict());
		perform(get("/api/games/999"), null, null).andExpect(status().isNotFound());
		perform(get("/api/games/abc"), null, null).andExpect(status().isBadRequest());
		perform(get("/api/games").param("sort", "inconnu"), null, null).andExpect(status().isBadRequest());
	}

	@Test
	void updateAndDeleteEntities() throws Exception {
		String admin = adminToken();
		long gameId = createGame(admin, "Splendor", "34.90", 1);
		long categoryId = json(perform(get("/api/games/" + gameId), null, null)).get("category").get("id").asLong();
		long publisherId = json(perform(get("/api/games/" + gameId), null, null)).get("publisher").get("id").asLong();

		perform(put("/api/games/" + gameId), admin, Map.of("name", "Splendor Duel", "price", "29.90",
				"categoryId", categoryId, "publisherId", publisherId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Splendor Duel"))
				.andExpect(jsonPath("$.authors", hasSize(0)));
		perform(put("/api/categories/" + categoryId), admin, Map.of("name", "Gestion"))
				.andExpect(jsonPath("$.name").value("Gestion"));
		perform(delete("/api/categories/" + categoryId), admin, null).andExpect(status().isConflict());

		perform(delete("/api/games/" + gameId), admin, null).andExpect(status().isNoContent());
		perform(delete("/api/categories/" + categoryId), admin, null).andExpect(status().isNoContent());
		perform(delete("/api/publishers/" + publisherId), admin, null).andExpect(status().isNoContent());
		perform(get("/api/publishers/" + publisherId), null, null).andExpect(status().isNotFound());
	}

	@Test
	void authorLifecycle() throws Exception {
		String admin = adminToken();
		long authorId = createNamed(admin, "/api/authors", "Uwe Rosenberg");

		perform(put("/api/authors/" + authorId), admin, Map.of("name", "U. Rosenberg"))
				.andExpect(jsonPath("$.name").value("U. Rosenberg"));
		perform(get("/api/authors/" + authorId), null, null).andExpect(jsonPath("$.name").value("U. Rosenberg"));
		perform(delete("/api/authors/" + authorId), admin, null).andExpect(status().isNoContent());
		perform(get("/api/authors/" + authorId), null, null).andExpect(status().isNotFound());
	}

	@Test
	void createdResourceExposesLocationHeader() throws Exception {
		perform(post("/api/publishers"), adminToken(), Map.of("name", "Iello"))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", org.hamcrest.Matchers.startsWith("/api/publishers/")));
	}

	@Test
	void adminManagesStock() throws Exception {
		String admin = adminToken();
		long gameId = createGame(admin, "Hanabi", "9.90", 2);

		perform(put("/api/inventory/" + gameId), admin, Map.of("quantity", 12))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.quantity").value(12));
		perform(get("/api/inventory/" + gameId), admin, null).andExpect(jsonPath("$.gameName").value("Hanabi"));
		perform(get("/api/inventory"), admin, null).andExpect(jsonPath("$.content", hasSize(1)));
		perform(put("/api/inventory/" + gameId), admin, Map.of("quantity", -1)).andExpect(status().isBadRequest());
		perform(get("/api/inventory/999"), admin, null).andExpect(status().isNotFound());
	}
}
