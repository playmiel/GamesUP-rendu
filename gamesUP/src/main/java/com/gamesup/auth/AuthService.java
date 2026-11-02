package com.gamesup.auth;

import com.gamesup.auth.dto.AuthResponse;
import com.gamesup.auth.dto.LoginRequest;
import com.gamesup.auth.dto.RegisterRequest;

public interface AuthService {

	/** Crée un compte client et renvoie directement un jeton d'accès. */
	AuthResponse register(RegisterRequest request);

	AuthResponse login(LoginRequest request);
}
