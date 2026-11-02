package com.gamesup.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
		@NotBlank @Email @Size(max = 150) String email,
		@NotBlank @Size(min = 8, max = 100) String password,
		@NotBlank @Size(max = 80) String firstName,
		@NotBlank @Size(max = 80) String lastName) {

	/** Le mot de passe ne doit jamais apparaître dans les journaux. */
	@Override
	public String toString() {
		return "RegisterRequest[email=" + email + "]";
	}
}
