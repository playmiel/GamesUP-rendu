package com.gamesup.game;

import com.gamesup.game.dto.GameRequest;
import com.gamesup.game.dto.GameResponse;
import com.gamesup.game.dto.GameSearchCriteria;
import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Catalogue et recherche de jeux. Exemple :
 * GET /api/games?name=cat&amp;categoryId=2&amp;players=4&amp;maxPrice=40&amp;sort=price,asc
 */
@RestController
@RequestMapping("/api/games")
@RequiredArgsConstructor
public class GameController {

	private final GameService gameService;

	@GetMapping
	public Page<GameResponse> search(@ParameterObject GameSearchCriteria criteria,
			@ParameterObject @PageableDefault(size = 20, sort = "name") Pageable pageable) {
		return gameService.search(criteria, pageable);
	}

	@GetMapping("/{id}")
	public GameResponse findById(@PathVariable Long id) {
		return gameService.findById(id);
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<GameResponse> create(@Valid @RequestBody GameRequest request) {
		GameResponse created = gameService.create(request);
		return ResponseEntity.created(URI.create("/api/games/" + created.id())).body(created);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public GameResponse update(@PathVariable Long id, @Valid @RequestBody GameRequest request) {
		return gameService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		gameService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
