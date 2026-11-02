package com.gamesup.game.dto;

import com.gamesup.author.dto.AuthorResponse;
import com.gamesup.category.dto.CategoryResponse;
import com.gamesup.game.Game;
import com.gamesup.publisher.dto.PublisherResponse;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

public record GameResponse(
		Long id,
		String name,
		String description,
		BigDecimal price,
		Integer editionNumber,
		Integer minPlayers,
		Integer maxPlayers,
		Integer minAge,
		CategoryResponse category,
		PublisherResponse publisher,
		List<AuthorResponse> authors,
		int stock,
		boolean available) {

	public static GameResponse from(Game game) {
		int stock = game.getStockQuantity();
		return new GameResponse(
				game.getId(),
				game.getName(),
				game.getDescription(),
				game.getPrice(),
				game.getEditionNumber(),
				game.getMinPlayers(),
				game.getMaxPlayers(),
				game.getMinAge(),
				CategoryResponse.from(game.getCategory()),
				PublisherResponse.from(game.getPublisher()),
				game.getAuthors().stream()
						.map(AuthorResponse::from)
						.sorted(Comparator.comparing(AuthorResponse::name))
						.toList(),
				stock,
				stock > 0);
	}
}
