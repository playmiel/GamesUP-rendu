package com.gamesup.user.dto;

import com.gamesup.user.Role;
import com.gamesup.user.User;
import java.time.LocalDateTime;

/** Vue publique d'un compte : le mot de passe n'est jamais exposé. */
public record UserResponse(Long id, String email, String firstName, String lastName, Role role,
		LocalDateTime createdAt) {

	public static UserResponse from(User user) {
		return new UserResponse(user.getId(), user.getEmail(), user.getFirstName(), user.getLastName(),
				user.getRole(), user.getCreatedAt());
	}
}
