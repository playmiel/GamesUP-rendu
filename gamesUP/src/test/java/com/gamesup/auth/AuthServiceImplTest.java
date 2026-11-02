package com.gamesup.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gamesup.auth.dto.AuthResponse;
import com.gamesup.auth.dto.RegisterRequest;
import com.gamesup.common.exception.ConflictException;
import com.gamesup.security.TokenService;
import com.gamesup.security.TokenService.IssuedToken;
import com.gamesup.user.Role;
import com.gamesup.user.User;
import com.gamesup.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

	@Mock
	private UserRepository userRepository;
	@Mock
	private PasswordEncoder passwordEncoder;
	@Mock
	private AuthenticationManager authenticationManager;
	@Mock
	private TokenService tokenService;
	@InjectMocks
	private AuthServiceImpl authService;

	@Test
	void registerCreatesClientWithHashedPassword() {
		when(userRepository.existsByEmailIgnoreCase("jane@test.fr")).thenReturn(false);
		when(passwordEncoder.encode("Password1")).thenReturn("{bcrypt}hash");
		when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
		when(tokenService.issue(any(User.class))).thenReturn(new IssuedToken("jwt", 3600));

		AuthResponse response = authService.register(new RegisterRequest(" Jane@Test.fr ", "Password1", "Jane", "Doe"));

		ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
		verify(userRepository).save(saved.capture());
		assertThat(saved.getValue().getEmail()).isEqualTo("jane@test.fr");
		assertThat(saved.getValue().getPassword()).isEqualTo("{bcrypt}hash");
		assertThat(saved.getValue().getRole()).isEqualTo(Role.CLIENT);
		assertThat(response.accessToken()).isEqualTo("jwt");
		assertThat(response.tokenType()).isEqualTo("Bearer");
	}

	@Test
	void registerRejectsExistingEmail() {
		when(userRepository.existsByEmailIgnoreCase("jane@test.fr")).thenReturn(true);

		assertThatThrownBy(() -> authService.register(new RegisterRequest("jane@test.fr", "Password1", "Jane", "Doe")))
				.isInstanceOf(ConflictException.class);
		verify(userRepository, never()).save(any());
	}

	@Test
	void requestToStringNeverContainsPassword() {
		assertThat(new RegisterRequest("a@b.fr", "Secret123", "A", "B").toString()).doesNotContain("Secret123");
		assertThat(new com.gamesup.auth.dto.LoginRequest("a@b.fr", "Secret123").toString()).doesNotContain("Secret123");
	}
}
