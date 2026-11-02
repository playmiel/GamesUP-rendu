package com.gamesup.purchase.dto;

import com.gamesup.purchase.PurchaseStatus;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(@NotNull PurchaseStatus status) {
}
