package com.gamesup.config;

import com.gamesup.user.Role;
import com.gamesup.user.User;
import com.gamesup.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Crée le premier compte administrateur (l'inscription publique ne crée que des clients).
 * Identifiants fournis par variables d'environnement : ADMIN_EMAIL / ADMIN_PASSWORD.
 */
@Component
@Order(1)
public class AdminAccountInitializer implements ApplicationRunner {

	private static final Logger LOG = LoggerFactory.getLogger(AdminAccountInitializer.class);

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final String email;
	private final String password;

	public AdminAccountInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder,
			@Value("${gamesup.admin.email}") String email, @Value("${gamesup.admin.password:}") String password) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.email = email;
		this.password = password;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (userRepository.existsByRole(Role.ADMIN)) {
			return;
		}
		if (password == null || password.isBlank()) {
			LOG.warn("Aucun administrateur : définissez ADMIN_PASSWORD pour en créer un au démarrage");
			return;
		}
		userRepository.save(new User(email, passwordEncoder.encode(password), "Admin", "GamesUP", Role.ADMIN));
		LOG.info("Compte administrateur créé : {}", email);
	}
}
