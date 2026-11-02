package com.gamesup.purchase.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record PurchaseRequest(@NotEmpty @Size(max = 50) List<@Valid PurchaseLineRequest> lines) {
}
