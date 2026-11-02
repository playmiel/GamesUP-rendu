package com.gamesup.auth;

import com.gamesup.auth.dto.AuthResponse;
import com.gamesup.auth.dto.LoginRequest;
import com.gamesup.auth.dto.RegisterRequest;
import com.gamesup.common.exception.ConflictException;
import com.gamesup.security.TokenService;
import com.gamesup.security.TokenService.IssuedToken;
import com.gamesup.user.Role;
import com.gamesup.user.User;
import com.gamesup.user.UserRepository;
import com.gamesup.user.dto.UserResponse;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final TokenService tokenService;

	@Override
	@Transactional
	public AuthResponse register(RegisterRequest request) {
		String email = normalize(request.email());
		if (userRepository.existsByEmailIgnoreCase(email)) {
			throw new ConflictException("Un compte existe déjà pour cet email");
		}
		User user = userRepository.save(new User(email, passwordEncoder.encode(request.password()),
				request.firstName().trim(), request.lastName().trim(), Role.CLIENT));
		return toResponse(user);
	}

	@Override
	@Transactional(readOnly = true)
	public AuthResponse login(LoginRequest request) {
		String email = normalize(request.email());
		// Vérification du mot de passe déléguée à Spring Security (DaoAuthenticationProvider + BCrypt)
		authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
		User user = userRepository.findByEmailIgnoreCase(email)
				.orElseThrow(() -> new BadCredentialsException("Identifiants invalides"));
		return toResponse(user);
	}

	private AuthResponse toResponse(User user) {
		IssuedToken token = tokenService.issue(user);
		return AuthResponse.bearer(token.value(), token.expiresInSeconds(), UserResponse.from(user));
	}

	private static String normalize(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}
}
