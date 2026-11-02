package com.gamesup.purchase;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gamesup.support.IntegrationTest;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Parcours complet : commande, gestion des statuts par l'admin, avis vérifié, liste de souhaits. */
class PurchaseIntegrationTest extends IntegrationTest {

	private static Map<String, Object> order(long gameId, int quantity) {
		return Map.of("lines", List.of(Map.of("gameId", gameId, "quantity", quantity)));
	}

	@Test
	void purchaseLifecycle() throws Exception {
		String admin = adminToken();
		long gameId = createGame(admin, "Catan", "39.90", 5);
		String client = registerClient("client@test.fr");

		long purchaseId = json(perform(post("/api/purchases"), client, order(gameId, 2))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("PENDING"))
				.andExpect(jsonPath("$.total").value(79.80)))
				.get("id").asLong();
		perform(get("/api/games/" + gameId), null, null).andExpect(jsonPath("$.stock").value(3));

		perform(get("/api/purchases/me"), client, null).andExpect(jsonPath("$.content", hasSize(1)));
		perform(get("/api/purchases"), client, null).andExpect(status().isForbidden());
		perform(get("/api/purchases"), admin, null).andExpect(jsonPath("$.page.totalElements").value(1));

		perform(patch("/api/purchases/" + purchaseId + "/status"), admin, Map.of("status", "PAID"))
				.andExpect(jsonPath("$.status").value("PAID"));
		perform(post("/api/purchases/" + purchaseId + "/cancel"), client, null).andExpect(status().isUnprocessableEntity());
		perform(patch("/api/purchases/" + purchaseId + "/archive"), admin, null).andExpect(status().isUnprocessableEntity());
		perform(patch("/api/purchases/" + purchaseId + "/status"), admin, Map.of("status", "DELIVERED"))
				.andExpect(jsonPath("$.status").value("DELIVERED"));
		perform(patch("/api/purchases/" + purchaseId + "/archive"), admin, null).andExpect(jsonPath("$.archived").value(true));
		perform(get("/api/purchases/" + purchaseId), admin, null).andExpect(jsonPath("$.customerEmail").value("client@test.fr"));
	}

	@Test
	void stockIsCheckedAndRestoredOnCancellation() throws Exception {
		String admin = adminToken();
		long gameId = createGame(admin, "Hanabi", "9.90", 1);
		String client = registerClient("client@test.fr");

		perform(post("/api/purchases"), client, order(gameId, 2))
				.andExpect(status().isUnprocessableEntity())
				.andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("Stock insuffisant")));
		long purchaseId = json(perform(post("/api/purchases"), client, order(gameId, 1))).get("id").asLong();
		perform(get("/api/games/" + gameId), null, null).andExpect(jsonPath("$.available").value(false));

		perform(post("/api/purchases/" + purchaseId + "/cancel"), client, null)
				.andExpect(jsonPath("$.status").value("CANCELLED"));
		perform(get("/api/games/" + gameId), null, null).andExpect(jsonPath("$.stock").value(1));
	}

	@Test
	void clientCannotSeeSomeoneElsesPurchase() throws Exception {
		long gameId = createGame(adminToken(), "Azul", "39.90", 5);
		String owner = registerClient("owner@test.fr");
		String other = registerClient("other@test.fr");
		long purchaseId = json(perform(post("/api/purchases"), owner, order(gameId, 1))).get("id").asLong();

		perform(get("/api/purchases/" + purchaseId), other, null).andExpect(status().isForbidden());
		perform(get("/api/purchases/" + purchaseId), owner, null).andExpect(status().isOk());
		perform(post("/api/purchases"), owner, Map.of("lines", List.of())).andExpect(status().isBadRequest());
		perform(post("/api/purchases"), owner, order(999, 1)).andExpect(status().isNotFound());
	}

	@Test
	void verifiedReviewsAndModeration() throws Exception {
		String admin = adminToken();
		long gameId = createGame(admin, "Dixit", "29.90", 5);
		String buyer = registerClient("buyer@test.fr");
		String visitor = registerClient("visitor@test.fr");
		perform(post("/api/purchases"), buyer, order(gameId, 1)).andExpect(status().isCreated());

		perform(post("/api/games/" + gameId + "/reviews"), visitor, Map.of("rating", 5))
				.andExpect(status().isUnprocessableEntity());
		long reviewId = json(perform(post("/api/games/" + gameId + "/reviews"), buyer,
				Map.of("rating", 4, "comment", "Très poétique"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.authorName").value("Jean D.")))
				.get("id").asLong();
		perform(post("/api/games/" + gameId + "/reviews"), buyer, Map.of("rating", 2)).andExpect(status().isConflict());
		perform(post("/api/games/" + gameId + "/reviews"), buyer, Map.of("rating", 6)).andExpect(status().isBadRequest());

		perform(get("/api/games/" + gameId + "/reviews"), null, null).andExpect(jsonPath("$.content", hasSize(1)));
		perform(put("/api/reviews/" + reviewId), visitor, Map.of("rating", 1)).andExpect(status().isForbidden());
		perform(put("/api/reviews/" + reviewId), buyer, Map.of("rating", 5)).andExpect(jsonPath("$.rating").value(5));
		perform(delete("/api/reviews/" + reviewId), visitor, null).andExpect(status().isForbidden());
		perform(delete("/api/reviews/" + reviewId), admin, null).andExpect(status().isNoContent());
		perform(get("/api/games/999/reviews"), null, null).andExpect(status().isNotFound());
	}

	@Test
	void wishlistAddAndRemoveGames() throws Exception {
		long gameId = createGame(adminToken(), "Agricola", "54.90", 2);
		String client = registerClient("client@test.fr");

		perform(get("/api/wishlist"), client, null).andExpect(jsonPath("$.games", hasSize(0)));
		perform(delete("/api/wishlist/games/" + gameId), client, null).andExpect(jsonPath("$.games", hasSize(0)));
		perform(put("/api/wishlist/games/" + gameId), client, null).andExpect(jsonPath("$.games", hasSize(1)));
		perform(put("/api/wishlist/games/" + gameId), client, null).andExpect(jsonPath("$.games", hasSize(1)));
		perform(get("/api/wishlist"), client, null).andExpect(jsonPath("$.games[0].name").value("Agricola"));
		perform(delete("/api/wishlist/games/" + gameId), client, null).andExpect(jsonPath("$.games", hasSize(0)));
		perform(put("/api/wishlist/games/999"), client, null).andExpect(status().isNotFound());
		perform(get("/api/wishlist"), null, null).andExpect(status().isUnauthorized());
	}

	@Test
	void gameAlreadyOrderedCannotBeDeleted() throws Exception {
		String admin = adminToken();
		long gameId = createGame(admin, "Agricola", "54.90", 2);
		perform(post("/api/purchases"), registerClient("client@test.fr"), order(gameId, 1));

		perform(delete("/api/games/" + gameId), admin, null).andExpect(status().isConflict());
	}
}
