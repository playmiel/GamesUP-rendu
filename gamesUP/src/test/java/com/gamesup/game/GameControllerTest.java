package com.gamesup.game;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gamesup.common.exception.ResourceNotFoundException;
import com.gamesup.game.dto.GameResponse;
import com.gamesup.game.dto.GameSearchCriteria;
import com.gamesup.security.ProblemResponseWriter;
import com.gamesup.security.SecurityConfig;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Test de la couche web seule : le service est simulé, la sécurité est la configuration réelle. */
@WebMvcTest(GameController.class)
@Import({SecurityConfig.class, ProblemResponseWriter.class})
class GameControllerTest {

	@Autowired
	private MockMvc mockMvc;
	@MockitoBean
	private GameService gameService;
	@MockitoBean
	private UserDetailsService userDetailsService;

	private static GameResponse catan() {
		return new GameResponse(1L, "Catan", null, new BigDecimal("39.90"), 1, 2, 4, 10, null, null, List.of(), 3, true);
	}

	@Test
	void searchIsPublicAndBindsCriteria() throws Exception {
		when(gameService.search(any(GameSearchCriteria.class), any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of(catan())));

		mockMvc.perform(get("/api/games").param("name", "cat").param("players", "3"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].name").value("Catan"))
				.andExpect(jsonPath("$.page.totalElements").value(1));
		verify(gameService).search(eq(new GameSearchCriteria("cat", null, null, null, null, null, 3, null, null)),
				any(Pageable.class));
	}

	@Test
	void unknownGameReturnsProblemDetail() throws Exception {
		when(gameService.findById(9L)).thenThrow(new ResourceNotFoundException("Jeu", 9L));

		mockMvc.perform(get("/api/games/9"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.title").value("Not Found"))
				.andExpect(jsonPath("$.detail").value("Jeu introuvable (id = 9)"));
	}

	@Test
	void createRequiresAdminRole() throws Exception {
		String body = """
				{"name":"Azul","price":39.9,"categoryId":1,"publisherId":1}""";

		mockMvc.perform(post("/api/games").contentType("application/json").content(body))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/games").contentType("application/json").content(body)
						.with(jwt().jwt(token -> token.subject("2")).authorities(new SimpleGrantedAuthority("ROLE_CLIENT"))))
				.andExpect(status().isForbidden());
		verifyNoInteractions(gameService);

		when(gameService.create(any())).thenReturn(catan());
		mockMvc.perform(post("/api/games").contentType("application/json").content(body)
						.with(jwt().jwt(token -> token.subject("1")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
				.andExpect(status().isCreated());
	}
}
