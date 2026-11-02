package com.gamesup.user.dto;

import com.gamesup.user.Role;
import jakarta.validation.constraints.NotNull;

public record RoleUpdateRequest(@NotNull Role role) {
}
