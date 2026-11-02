package com.gamesup.user;

import com.gamesup.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User extends BaseEntity {

	@Column(nullable = false, unique = true, length = 150)
	private String email;

	/** Mot de passe haché (BCrypt), jamais exposé par l'API. */
	@Column(nullable = false)
	private String password;

	@Column(nullable = false, length = 80)
	private String firstName;

	@Column(nullable = false, length = 80)
	private String lastName;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private Role role = Role.CLIENT;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	public User(String email, String password, String firstName, String lastName, Role role) {
		this.email = email;
		this.password = password;
		this.firstName = firstName;
		this.lastName = lastName;
		this.role = role;
	}

	@PrePersist
	void onCreate() {
		createdAt = LocalDateTime.now();
	}
}
