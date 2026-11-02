package com.gamesup.review;

import com.gamesup.common.persistence.BaseEntity;
import com.gamesup.game.Game;
import com.gamesup.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Avis d'un client sur un jeu (ex classe « Avis »), une seule fois par couple client / jeu. */
@Entity
@Table(name = "reviews", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "game_id"}))
@Getter
@Setter
@NoArgsConstructor
public class Review extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "game_id", nullable = false)
	private Game game;

	/** Note de 1 à 5. */
	@Column(nullable = false)
	private int rating;

	@Column(length = 1000)
	private String comment;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	public Review(User user, Game game, int rating, String comment) {
		this.user = user;
		this.game = game;
		this.rating = rating;
		this.comment = comment;
	}

	@PrePersist
	void onCreate() {
		createdAt = LocalDateTime.now();
	}
}
