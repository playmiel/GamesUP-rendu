package com.gamesup.game.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Set;

public record GameRequest(
		@NotBlank @Size(max = 150) String name,
		@Size(max = 2000) String description,
		@NotNull @DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal price,
		@Positive Integer editionNumber,
		@Positive Integer minPlayers,
		@Positive Integer maxPlayers,
		@PositiveOrZero Integer minAge,
		@NotNull Long categoryId,
		@NotNull Long publisherId,
		Set<Long> authorIds,
		@PositiveOrZero Integer initialStock) {

	@AssertTrue(message = "minPlayers doit être inférieur ou égal à maxPlayers")
	public boolean isPlayerRangeValid() {
		return minPlayers == null || maxPlayers == null || minPlayers <= maxPlayers;
	}
}
