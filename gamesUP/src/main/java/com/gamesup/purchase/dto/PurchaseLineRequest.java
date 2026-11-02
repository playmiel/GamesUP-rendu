package com.gamesup.purchase.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PurchaseLineRequest(@NotNull Long gameId, @NotNull @Min(1) @Max(99) Integer quantity) {
}
